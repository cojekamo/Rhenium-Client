/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.sound;

import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.sound.SoundIncident;
import dev.donut.client.sound.SoundObservation;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.LongSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class SoundEngine {
    private final SoundDetectorSettings settings;
    private final LongSupplier clock;
    private final LinkedHashMap<Long, Incident> active = new LinkedHashMap();
    private final LinkedHashMap<Long, SoundIncident> history = new LinkedHashMap();
    private final LinkedHashMap<Long, Logical> logicals = new LinkedHashMap();
    private final ArrayDeque<Long> pending = new ArrayDeque();
    private final ArrayDeque<SoundIncident> notifications = new ArrayDeque();
    private final ArrayDeque<Long> delivered = new ArrayDeque();
    private final Map<Long, Long> sourceMutes = new HashMap<Long, Long>();
    private long nextId = 1L;
    private long nextLogical = 1L;
    private long started;
    private long mutedUntil;
    private long dropped;
    private double bodyX;
    private double bodyY;
    private double bodyZ;
    private BiPredicate<String, String> blockTagMatcher = (blockId, tagId) -> false;

    public SoundEngine(SoundDetectorSettings settings, LongSupplier clock) {
        this.settings = Objects.requireNonNull(settings);
        this.clock = Objects.requireNonNull(clock);
        this.started = clock.getAsLong();
    }

    public SoundEngine(SoundDetectorSettings settings) {
        this(settings, System::nanoTime);
    }

    public void setBlockTagMatcher(BiPredicate<String, String> resolver) {
        this.blockTagMatcher = resolver == null ? (blockId, tagId) -> false : resolver;
    }

    public void accept(SoundObservation event, double bodyX, double bodyY, double bodyZ, String dimension) {
        Incident incident;
        if (!this.settings.enabled || event == null) {
            return;
        }
        long now = this.clock.getAsLong();
        this.prune(now);
        if (event.route() == SoundObservation.Route.STOP_SOUND) {
            this.stopSustained(event);
            return;
        }
        this.bodyX = bodyX;
        this.bodyY = bodyY;
        this.bodyZ = bodyZ;
        String string = dimension = dimension == null ? "" : dimension;
        if (!this.settings.categoryEnabled(event.category())) {
            return;
        }
        if (event.route() == SoundObservation.Route.CLIENT_DERIVED && !this.settings.includeClientDerived) {
            return;
        }
        if (this.settings.suppressSelf && event.actor() == SoundObservation.Actor.SELF || this.settings.suppressProbableSelf && event.probableSelf() && event.actor() != SoundObservation.Actor.PLAYER || this.settings.ignoreNonPlayers && event.actor() == SoundObservation.Actor.NON_PLAYER) {
            this.suppressMatching(event, dimension, now);
            return;
        }
        if (event.actor() == SoundObservation.Actor.PLAYER && this.settings.trustedUuids.contains(event.actorUuid())) {
            this.suppressMatching(event, dimension, now);
            return;
        }
        if ((this.settings.playersOnly || this.settings.preset.equals("Players only")) && (event.actor() != SoundObservation.Actor.PLAYER || event.baseScore() == 0)) {
            return;
        }
        double distance = SoundEngine.distance(event, bodyX, bodyY, bodyZ, this.settings.horizontalOnly);
        double height = event.y() - bodyY;
        if (event.located() && (distance < this.settings.minRange || distance > this.settings.range || height < this.settings.minHeight || height > this.settings.maxHeight)) {
            return;
        }
        boolean zoneMuted = false;
        for (SoundDetectorSettings.Zone zone : this.settings.zones) {
            if (!event.located() || !zone.contains(event.x(), event.y(), event.z(), dimension)) continue;
            if (zone.exclude) {
                return;
            }
            zoneMuted |= zone.mute;
        }
        Logical duplicate = this.findDuplicate(event, dimension, now);
        if (duplicate != null) {
            duplicate.add(event);
            incident = duplicate.owner;
        } else {
            incident = this.findIncident(event, dimension, now);
            if (incident == null) {
                incident = new Incident(this.nextId++, dimension, now, event);
                this.active.put(incident.id, incident);
                while (this.active.size() > this.settings.maxIncidents) {
                    Long id = this.active.keySet().iterator().next();
                    this.removeActive(id);
                    ++this.dropped;
                }
            }
            if (now - incident.last > SoundEngine.nanos(Math.max(this.settings.evidenceSeconds, this.maxRuleWindow()))) {
                this.clearEvents(incident);
                incident.first = now;
                incident.notified = false;
                incident.acknowledged = false;
                incident.notifiedPriority = SoundIncident.Priority.INFO;
                incident.priority = SoundIncident.Priority.INFO;
            }
            Logical logical = new Logical(this.nextLogical++, now, incident, event);
            this.logicals.put(logical.id, logical);
            incident.events.addLast(logical);
            while (this.logicals.size() > this.settings.maxObservations) {
                Map.Entry<Long, Logical> first = this.logicals.entrySet().iterator().next();
                first.getValue().owner.events.remove(first.getValue());
                this.logicals.remove(first.getKey());
                ++this.dropped;
            }
        }
        incident.last = now;
        incident.muted = zoneMuted;
        this.recompute(incident, bodyX, bodyY, bodyZ, now);
        this.remember(incident);
        if (!this.duplicateOnlyWeakens(duplicate, event)) {
            this.qualify(incident, now);
        }
        this.deliver(now);
    }

    private boolean duplicateOnlyWeakens(Logical duplicate, SoundObservation event) {
        return duplicate != null && duplicate.primary != event && duplicate.owner.notified;
    }

    private Logical findDuplicate(SoundObservation event, String dimension, long now) {
        if (this.settings.dedupeMillis <= 0) {
            return null;
        }
        Logical match = null;
        for (Logical prior : this.logicals.values()) {
            double dz;
            double dy;
            double dx;
            SoundObservation p;
            if (now - prior.time > (long)this.settings.dedupeMillis * 1000000L || !prior.owner.dimension.equals(dimension) || prior.routes.contains((Object)event.route()) || !(p = prior.primary).actionKey().equals(event.actionKey()) || !p.category().equals(event.category()) || !p.actorUuid().isEmpty() && !event.actorUuid().isEmpty() && !p.actorUuid().equals(event.actorUuid()) || (p.located() && event.located() ? (dx = p.x() - event.x()) * dx + (dy = p.y() - event.y()) * dy + (dz = p.z() - event.z()) * dz > 0.81 || !p.blockId().isEmpty() && !event.blockId().isEmpty() && !p.blockId().equals(event.blockId()) : p.entityId() < 0 || p.entityId() != event.entityId())) continue;
            match = prior;
        }
        return match;
    }

    private void suppressMatching(SoundObservation event, String dimension, long now) {
        Logical duplicate = this.findDuplicate(event, dimension, now);
        if (duplicate == null) {
            return;
        }
        Incident incident = duplicate.owner;
        incident.events.remove(duplicate);
        this.logicals.remove(duplicate.id);
        if (incident.events.isEmpty()) {
            this.removeActive(incident.id);
            this.history.remove(incident.id);
            this.pending.remove(incident.id);
            this.notifications.removeIf(e -> e.id() == incident.id);
        } else {
            this.recompute(incident, this.bodyX, this.bodyY, this.bodyZ, now);
            this.remember(incident);
        }
    }

    private void stopSustained(SoundObservation stop) {
        for (Incident incident : List.copyOf(this.active.values())) {
            boolean matches;
            if (!Set.of("music", "transport", "natural").contains(incident.primary.category()) || !(matches = incident.events.stream().flatMap(logical -> logical.evidence.stream()).anyMatch(event -> !(!stop.soundId().isEmpty() && !stop.soundId().equals(event.soundId()) || !stop.soundSource().isEmpty() && !stop.soundSource().equals(event.soundSource()))))) continue;
            this.removeActive(incident.id);
            this.pending.remove(incident.id);
            this.notifications.removeIf(event -> event.id() == incident.id);
        }
    }

    private Incident findIncident(SoundObservation event, String dimension, long now) {
        Incident found = null;
        for (Incident candidate : this.active.values()) {
            if (!candidate.dimension.equals(dimension) || now - candidate.last > SoundEngine.nanos(this.settings.markerSeconds)) continue;
            SoundObservation p = candidate.primary;
            if (event.actor() == SoundObservation.Actor.PLAYER || p.actor() == SoundObservation.Actor.PLAYER) {
                if (event.actor() != SoundObservation.Actor.PLAYER || p.actor() != SoundObservation.Actor.PLAYER || !event.actorUuid().equals(p.actorUuid()) || event.entityId() != p.entityId()) continue;
                found = candidate;
                continue;
            }
            if (p.actor() != event.actor() || !p.category().equals(event.category())) continue;
            if (p.located() && event.located()) {
                if (SoundEngine.cell(p.x(), this.settings.groupingHorizontal) != SoundEngine.cell(event.x(), this.settings.groupingHorizontal) || SoundEngine.cell(p.z(), this.settings.groupingHorizontal) != SoundEngine.cell(event.z(), this.settings.groupingHorizontal) || !(Math.abs(p.y() - event.y()) <= this.settings.groupingVertical)) continue;
                found = candidate;
                continue;
            }
            if (p.entityId() < 0 || p.entityId() != event.entityId()) continue;
            found = candidate;
        }
        return found;
    }

    private void recompute(Incident incident, double bodyX, double bodyY, double bodyZ, long now) {
        Object reason;
        double cooldown;
        boolean diagnostics;
        SoundIncident.Priority priority;
        int score;
        this.pruneEvents(incident, now);
        if (incident.events.isEmpty()) {
            incident.count = 0;
            incident.score = 0;
            incident.outputs = Outputs.NONE;
            return;
        }
        HashSet<String> families = new HashSet<String>();
        int basis = 0;
        int count = 0;
        int supportedCount = 0;
        int bestWeight = -1;
        boolean machineOnly = true;
        boolean remote = false;
        boolean probable = false;
        SoundObservation best = incident.events.getLast().primary;
        for (Logical logical : incident.events) {
            if (now - logical.time > SoundEngine.nanos(this.settings.evidenceSeconds)) continue;
            ++count;
            SoundObservation o = logical.primary;
            int weight = o.baseScore();
            if (o.global()) {
                weight = 0;
            }
            if (o.actor() == SoundObservation.Actor.PLAYER && weight > 0) {
                weight = Math.max(weight, 70);
                remote = true;
            }
            if (o.probableSelf() && o.actor() != SoundObservation.Actor.PLAYER) {
                weight = Math.max(0, weight - 25);
                probable = true;
            }
            if (weight > 0) {
                ++supportedCount;
                families.add(o.actionKey());
            }
            basis = Math.max(basis, weight);
            if (weight > 0) {
                machineOnly &= o.category().equals("machinery") || o.category().equals("music");
            }
            if (weight < bestWeight) continue;
            best = o;
            bestWeight = weight;
        }
        incident.primary = best;
        incident.count = count;
        int n = score = basis == 0 ? 0 : Math.min(100, basis + Math.min(20, (families.size() - 1) * 10) + Math.min(10, (supportedCount - 1) * 2));
        if ((machineOnly &= supportedCount > 0) && !remote) {
            score = this.settings.preset.equals("Base activity") && basis > 0 ? Math.max(50, score) : Math.min(35, score);
        }
        incident.score = score;
        SoundIncident.Priority priority2 = priority = score >= this.settings.warningThreshold ? SoundIncident.Priority.WARNING : SoundIncident.Priority.INFO;
        if (score >= this.settings.criticalThreshold && (remote || families.size() > 1)) {
            priority = SoundIncident.Priority.CRITICAL;
        }
        Outputs outputs = !(diagnostics = this.settings.preset.equals("Diagnostics")) && priority != SoundIncident.Priority.INFO ? new Outputs(this.settings.popup, this.settings.chime, this.settings.chat, this.settings.worldMarkers) : Outputs.NONE;
        double d = cooldown = outputs.any() ? this.settings.cooldownSeconds : Double.POSITIVE_INFINITY;
        Object object = remote ? "Event identifies a remote player" : (probable ? "Possible local action; reduced score" : (machineOnly ? "Operating machinery; actor unknown" : (best.baseScore() == 0 ? "Unclassified/environmental observation" : (reason = best.actor() == SoundObservation.Actor.NON_PLAYER ? "Non-player source" : "Observed interaction; actor unknown"))));
        if (best.route() == SoundObservation.Route.CLIENT_DERIVED) {
            reason = (String)reason + "; client-derived";
        }
        boolean excluded = false;
        for (SoundDetectorSettings.Rule rule : this.settings.rules) {
            if (!rule.enabled || !this.matches(rule, incident, bodyX, bodyY, bodyZ, now)) continue;
            if (rule.exclude) {
                excluded = true;
                reason = "Excluded by " + rule.name;
                continue;
            }
            SoundIncident.Priority rulePriority = SoundEngine.priority(rule.priority);
            if (rulePriority.ordinal() > priority.ordinal()) {
                priority = rulePriority;
            }
            outputs = outputs.merge(new Outputs(rule.popup, rule.chime, rule.chat, rule.worldMarker));
            cooldown = Math.min(cooldown, rule.cooldownSeconds);
            reason = (String)reason + (((String)reason).contains("Rule: ") ? ", " : "; Rule: ") + rule.name;
        }
        boolean zoneMuted = false;
        for (SoundDetectorSettings.Zone zone : this.settings.zones) {
            if (!best.located() || !zone.contains(best.x(), best.y(), best.z(), incident.dimension)) continue;
            zoneMuted |= zone.exclude || zone.mute;
        }
        boolean bl = incident.muted = excluded || zoneMuted || now < this.mutedUntil || this.sourceMutes.getOrDefault(incident.id, 0L) > now;
        if (incident.muted) {
            outputs = Outputs.NONE;
        }
        incident.priority = priority.ordinal() > incident.priority.ordinal() ? priority : incident.priority;
        incident.outputs = outputs;
        incident.reason = reason;
        incident.cooldown = Double.isFinite(cooldown) ? cooldown : this.settings.cooldownSeconds;
    }

    private boolean matches(SoundDetectorSettings.Rule rule, Incident incident, double bx, double by, double bz, long now) {
        int count = 0;
        HashSet<String> families = new HashSet<String>();
        ArrayList<SoundObservation> matching = new ArrayList<SoundObservation>();
        for (Logical logical : incident.events) {
            if (now - logical.time > SoundEngine.nanos(rule.windowSeconds)) continue;
            boolean logicalMatch = false;
            for (SoundObservation observed : logical.evidence) {
                if (!this.matchesObservation(rule, observed, incident.dimension, bx, by, bz)) continue;
                matching.add(observed);
                logicalMatch = true;
            }
            if (!logicalMatch) continue;
            ++count;
            families.add(logical.primary.actionKey());
        }
        if (count < rule.minCount || families.size() < rule.minFamilies || incident.score < rule.minScore) {
            return false;
        }
        if (rule.novelOnly && incident.notified) {
            return false;
        }
        if (rule.match == null) {
            return true;
        }
        for (SoundObservation observed : matching) {
            if (!this.matchesGroup(rule.match, incident, observed, SoundEngine.distance(observed, bx, by, bz, this.settings.horizontalOnly), observed.y() - by, count, families.size(), 0)) continue;
            return true;
        }
        return false;
    }

    private boolean matchesObservation(SoundDetectorSettings.Rule rule, SoundObservation o, String dimension, double bx, double by, double bz) {
        if (!rule.category.isEmpty() && !rule.category.equals(o.category())) {
            return false;
        }
        if (!rule.soundPattern.isEmpty() && !SoundEngine.glob(rule.soundPattern, o.soundId())) {
            return false;
        }
        if (!rule.blockPattern.isEmpty()) {
            boolean matches;
            if (o.blockId().isEmpty()) {
                return false;
            }
            boolean bl = matches = rule.blockPattern.startsWith("#") ? this.blockTagMatcher.test(o.blockId(), rule.blockPattern.substring(1)) : SoundEngine.glob(rule.blockPattern, o.blockId());
            if (!matches) {
                return false;
            }
        }
        if (!rule.actor.isEmpty() && !rule.actor.equals(o.actor().name())) {
            return false;
        }
        if (!rule.route.isEmpty() && !rule.route.equals(o.route().name())) {
            return false;
        }
        if (!rule.dimension.isEmpty() && !rule.dimension.equals(dimension)) {
            return false;
        }
        if (!rule.playerUuid.isEmpty() && !rule.playerUuid.equals(o.actorUuid())) {
            return false;
        }
        double d = SoundEngine.distance(o, bx, by, bz, this.settings.horizontalOnly);
        double h = o.y() - by;
        if (o.located() && (d < rule.minDistance || d > rule.maxDistance || h < rule.minHeight || h > rule.maxHeight)) {
            return false;
        }
        return o.located() || !(rule.minDistance > 0.0 || rule.maxDistance < 512.0 || rule.minHeight > -4096.0) && !(rule.maxHeight < 4096.0);
    }

    private boolean matchesGroup(SoundDetectorSettings.ConditionGroup group, Incident incident, SoundObservation o, double distance, double height, int count, int families, int depth) {
        if (depth > 3) {
            return false;
        }
        ArrayList<Boolean> results = new ArrayList<Boolean>();
        for (SoundDetectorSettings.Condition condition : group.conditions) {
            String value = switch (condition.field) {
                case "sound" -> o.soundId();
                case "block" -> o.blockId();
                case "category" -> o.category();
                case "actor" -> o.actor().name();
                case "route" -> o.route().name();
                case "dimension" -> incident.dimension;
                case "uuid" -> o.actorUuid();
                case "distance" -> Double.toString(distance);
                case "height" -> Double.toString(height);
                case "count" -> Integer.toString(count);
                case "families" -> Integer.toString(families);
                case "score" -> Integer.toString(incident.score);
                default -> null;
            };
            boolean match = false;
            if (value != null) {
                match = switch (condition.op) {
                    case "EQUALS" -> value.equals(condition.value);
                    case "NOT_EQUALS" -> {
                        if (!value.equals(condition.value)) {
                            yield true;
                        }
                        yield false;
                    }
                    case "MATCHES" -> SoundEngine.glob(condition.value, value);
                    case "AT_LEAST" -> SoundEngine.numeric(value, condition.value, true);
                    case "AT_MOST" -> SoundEngine.numeric(value, condition.value, false);
                    default -> false;
                };
            }
            results.add(match);
        }
        for (SoundDetectorSettings.ConditionGroup child : group.groups) {
            results.add(this.matchesGroup(child, incident, o, distance, height, count, families, depth + 1));
        }
        return group.operation.equals("ANY") ? results.stream().anyMatch(Boolean::booleanValue) : results.stream().allMatch(Boolean::booleanValue);
    }

    private static boolean numeric(String left, String right, boolean atLeast) {
        try {
            double a = Double.parseDouble(left);
            double b = Double.parseDouble(right);
            return Double.isFinite(a) && Double.isFinite(b) && (atLeast ? a >= b : a <= b);
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    private void qualify(Incident incident, long now) {
        boolean directlyAttributed;
        boolean escalation;
        if (!incident.outputs.any() || incident.acknowledged || incident.count == 0) {
            return;
        }
        boolean bl = escalation = incident.notified && incident.priority.ordinal() > incident.notifiedPriority.ordinal();
        if (incident.notified && !escalation) {
            return;
        }
        if (incident.notified && now - incident.lastNotified < SoundEngine.nanos(incident.cooldown)) {
            return;
        }
        boolean bl2 = directlyAttributed = incident.primary.actor() == SoundObservation.Actor.PLAYER && incident.primary.baseScore() > 0;
        if (now - this.started < SoundEngine.nanos(this.settings.warmupSeconds) && !directlyAttributed) {
            return;
        }
        if (incident.queued) {
            return;
        }
        if (this.pending.size() >= 32) {
            ++this.dropped;
            return;
        }
        this.pending.addLast(incident.id);
        incident.queued = true;
        incident.queuedAt = now;
    }

    private void deliver(long now) {
        while (!this.delivered.isEmpty() && now - this.delivered.peekFirst() >= 5000000000L) {
            this.delivered.removeFirst();
        }
        int attempts = this.pending.size();
        while (!this.pending.isEmpty() && this.delivered.size() < 3 && attempts-- > 0) {
            boolean immediate;
            Incident incident = this.active.get(this.pending.removeFirst());
            if (incident == null) continue;
            boolean bl = immediate = incident.primary.actor() == SoundObservation.Actor.PLAYER && incident.primary.baseScore() > 0;
            if (!immediate && now - incident.queuedAt < (long)this.settings.dedupeMillis * 1000000L) {
                this.pending.addLast(incident.id);
                continue;
            }
            incident.queued = false;
            if (incident.acknowledged || incident.muted || !incident.outputs.any() || now < this.mutedUntil || this.sourceMutes.getOrDefault(incident.id, 0L) > now || now - incident.last > SoundEngine.nanos(this.settings.durationSeconds)) continue;
            if (this.notifications.size() >= 32) {
                this.notifications.removeFirst();
                ++this.dropped;
            }
            this.notifications.addLast(this.snapshot(incident));
            this.delivered.addLast(now);
            incident.notified = true;
            incident.lastNotified = now;
            incident.notifiedPriority = incident.priority;
        }
    }

    public void tick() {
        long now = this.clock.getAsLong();
        this.prune(now);
        for (Incident incident : this.active.values()) {
            this.recompute(incident, this.bodyX, this.bodyY, this.bodyZ, now);
        }
        this.deliver(now);
    }

    private void prune(long now) {
        for (Map.Entry<Long, Long> entry : List.copyOf(this.sourceMutes.entrySet())) {
            if (entry.getValue() > now) continue;
            this.sourceMutes.remove(entry.getKey());
            Incident incident = this.active.get(entry.getKey());
            if (incident == null) continue;
            incident.muted = false;
            incident.notified = false;
        }
        for (Incident incident : List.copyOf(this.active.values())) {
            this.pruneEvents(incident, now);
            if (now - incident.last <= SoundEngine.nanos(this.settings.markerSeconds)) continue;
            this.removeActive(incident.id);
        }
    }

    private void pruneEvents(Incident incident, long now) {
        while (!incident.events.isEmpty() && now - incident.events.peekFirst().time > SoundEngine.nanos(Math.max(this.settings.evidenceSeconds, this.maxRuleWindow()))) {
            Logical logical = incident.events.removeFirst();
            this.logicals.remove(logical.id);
        }
    }

    private double maxRuleWindow() {
        double max = this.settings.evidenceSeconds;
        for (SoundDetectorSettings.Rule rule : this.settings.rules) {
            if (!rule.enabled) continue;
            max = Math.max(max, rule.windowSeconds);
        }
        return max;
    }

    private void clearEvents(Incident incident) {
        for (Logical logical : incident.events) {
            this.logicals.remove(logical.id);
        }
        incident.events.clear();
    }

    private void removeActive(long id) {
        Incident incident = (Incident)this.active.remove(id);
        if (incident != null) {
            this.clearEvents(incident);
        }
        this.sourceMutes.remove(id);
    }

    private void remember(Incident incident) {
        this.history.remove(incident.id);
        this.history.put(incident.id, this.snapshot(incident));
        while (this.history.size() > this.settings.historyLimit) {
            this.history.remove(this.history.keySet().iterator().next());
        }
    }

    private SoundIncident snapshot(Incident incident) {
        SoundObservation o = incident.primary;
        ArrayList<SoundObservation> evidence = new ArrayList<SoundObservation>();
        Iterator<Logical> descending = incident.events.descendingIterator();
        block0: while (descending.hasNext() && evidence.size() < 16) {
            for (SoundObservation event : descending.next().evidence) {
                if (evidence.size() == 16) continue block0;
                evidence.add(event);
            }
        }
        if (evidence.isEmpty()) {
            evidence.addAll(incident.lastEvidence);
        } else {
            incident.lastEvidence = List.copyOf(evidence);
        }
        return new SoundIncident(incident.id, o.actionKey(), o.label(), o.category(), o.blockId(), o.soundId(), o.global() ? Double.NaN : o.x(), o.global() ? Double.NaN : o.y(), o.global() ? Double.NaN : o.z(), o.actorUuid(), o.actorName(), o.actor(), o.probableSelf(), incident.count, incident.score, incident.priority, incident.reason, incident.first, incident.last, incident.muted, List.copyOf(evidence));
    }

    public List<SoundIncident> incidents() {
        return this.active.values().stream().map(this::snapshot).sorted(Comparator.comparingLong(SoundIncident::lastNanos).reversed()).toList();
    }

    public List<SoundIncident> history() {
        ArrayList<SoundIncident> result = new ArrayList<SoundIncident>(this.history.values());
        Collections.reverse(result);
        return List.copyOf(result);
    }

    public List<SoundIncident> drainNotifications() {
        List<SoundIncident> result = List.copyOf(this.notifications);
        this.notifications.clear();
        return result;
    }

    public Outputs outputs(long incidentId) {
        Incident incident = this.active.get(incidentId);
        return incident == null ? Outputs.NONE : incident.outputs;
    }

    public void acknowledge(long id) {
        Incident incident = this.active.get(id);
        if (incident != null) {
            incident.acknowledged = true;
            incident.queued = false;
        }
        this.pending.remove(id);
        this.notifications.removeIf(e -> e.id() == id);
    }

    public void muteSource(long id, double seconds) {
        this.sourceMutes.put(id, this.clock.getAsLong() + SoundEngine.nanos(SoundDetectorSettings.finite(seconds, 0.0, 3600.0, 60.0)));
        Incident incident = this.active.get(id);
        if (incident != null) {
            incident.muted = true;
            incident.outputs = Outputs.NONE;
            incident.queued = false;
            this.remember(incident);
        }
        this.pending.remove(id);
        this.notifications.removeIf(e -> e.id() == id);
    }

    public void mute(double seconds) {
        this.mutedUntil = this.clock.getAsLong() + SoundEngine.nanos(SoundDetectorSettings.finite(seconds, 0.0, 3600.0, 60.0));
        this.pending.clear();
        this.notifications.clear();
        for (Incident incident : this.active.values()) {
            incident.queued = false;
            incident.outputs = Outputs.NONE;
        }
    }

    public void clearHistory() {
        this.history.clear();
    }

    public void reset() {
        this.active.clear();
        this.history.clear();
        this.logicals.clear();
        this.pending.clear();
        this.notifications.clear();
        this.delivered.clear();
        this.sourceMutes.clear();
        this.mutedUntil = 0L;
        this.dropped = 0L;
        this.started = this.clock.getAsLong();
    }

    public long droppedObservations() {
        return this.dropped;
    }

    public boolean muted() {
        return this.clock.getAsLong() < this.mutedUntil;
    }

    private static long cell(double value, double width) {
        return (long)Math.floor(value / width);
    }

    private static int actorRank(SoundObservation.Actor actor) {
        return switch (actor) {
            default -> throw new MatchException(null, null);
            case SoundObservation.Actor.SELF, SoundObservation.Actor.PLAYER -> 3;
            case SoundObservation.Actor.NON_PLAYER -> 2;
            case SoundObservation.Actor.UNKNOWN -> 0;
        };
    }

    private static long nanos(double seconds) {
        return (long)(seconds * 1.0E9);
    }

    private static SoundIncident.Priority priority(String value) {
        try {
            return SoundIncident.Priority.valueOf(value);
        }
        catch (IllegalArgumentException | NullPointerException e) {
            return SoundIncident.Priority.WARNING;
        }
    }

    private static double distance(SoundObservation o, double x, double y, double z, boolean horizontal) {
        if (!o.located()) {
            return Double.NaN;
        }
        double dx = o.x() - x;
        double dy = horizontal ? 0.0 : o.y() - y;
        double dz = o.z() - z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static boolean glob(String pattern, String value) {
        if (pattern == null || value == null || pattern.length() > 128 || value.length() > 256) {
            return false;
        }
        int p = 0;
        int v = 0;
        int star = -1;
        int retry = 0;
        while (v < value.length()) {
            if (p < pattern.length() && pattern.charAt(p) == value.charAt(v)) {
                ++p;
                ++v;
                continue;
            }
            if (p < pattern.length() && pattern.charAt(p) == '*') {
                star = p++;
                retry = v;
                continue;
            }
            if (star >= 0) {
                p = star + 1;
                v = ++retry;
                continue;
            }
            return false;
        }
        while (p < pattern.length() && pattern.charAt(p) == '*') {
            ++p;
        }
        return p == pattern.length();
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Logical {
        final long id;
        final long time;
        final Incident owner;
        SoundObservation primary;
        final ArrayList<SoundObservation> evidence = new ArrayList();
        final EnumSet<SoundObservation.Route> routes = EnumSet.noneOf(SoundObservation.Route.class);

        Logical(long id, long time, Incident owner, SoundObservation event) {
            this.id = id;
            this.time = time;
            this.owner = owner;
            this.add(event);
        }

        void add(SoundObservation event) {
            this.routes.add(event.route());
            if (this.evidence.size() < 8) {
                this.evidence.add(event);
            }
            if (this.primary == null || SoundEngine.actorRank(event.actor()) > SoundEngine.actorRank(this.primary.actor()) || this.primary.actor() == event.actor() && event.baseScore() > this.primary.baseScore() || this.primary.blockId().isEmpty() && !event.blockId().isEmpty() && this.primary.actor() == event.actor()) {
                this.primary = event;
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Incident {
        final long id;
        final String dimension;
        final ArrayDeque<Logical> events = new ArrayDeque();
        long first;
        long last;
        long lastNotified;
        long queuedAt;
        SoundIncident.Priority priority = SoundIncident.Priority.INFO;
        SoundIncident.Priority notifiedPriority = SoundIncident.Priority.INFO;
        boolean notified;
        boolean queued;
        boolean acknowledged;
        boolean muted;
        SoundObservation primary;
        int count;
        int score;
        String reason = "Observed activity";
        Outputs outputs = Outputs.NONE;
        double cooldown;
        List<SoundObservation> lastEvidence = List.of();

        Incident(long id, String dimension, long now, SoundObservation event) {
            this.id = id;
            this.dimension = dimension;
            this.first = this.last = now;
            this.primary = event;
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Outputs(boolean popup, boolean chime, boolean chat, boolean worldMarker) {
        public static final Outputs NONE = new Outputs(false, false, false, false);

        Outputs merge(Outputs other) {
            return new Outputs(this.popup || other.popup, this.chime || other.chime, this.chat || other.chat, this.worldMarker || other.worldMarker);
        }

        boolean any() {
            return this.popup || this.chime || this.chat || this.worldMarker;
        }
    }
}

