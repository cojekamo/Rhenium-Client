/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.staff;

import dev.donut.client.config.StaffDetectorSettings;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class StaffDetectorEngine {
    public static final int MAX_HISTORY = 128;
    public static final int MAX_NOTIFICATIONS = 32;
    private final StaffDetectorSettings settings;
    private final LongSupplier clock;
    private final Map<UUID, State> states = new LinkedHashMap<UUID, State>();
    private final ArrayDeque<Evidence> history = new ArrayDeque();
    private final ArrayDeque<Evidence> notifications = new ArrayDeque();
    private long lastCompletion = -1L;

    public StaffDetectorEngine(StaffDetectorSettings settings, LongSupplier clock) {
        this.settings = settings;
        this.clock = clock;
    }

    public void watch(Collection<StaffDetectorSettings.Member> members) {
        HashSet<UUID> retained = new HashSet<UUID>();
        for (StaffDetectorSettings.Member member : members) {
            UUID id = member.id();
            if (id == null) continue;
            retained.add(id);
            State state = this.states.computeIfAbsent(id, ignored -> new State(id, member.label()));
            if (member.name.isEmpty()) continue;
            state.name = member.name;
        }
        this.states.keySet().retainAll(retained);
        this.notifications.removeIf(event -> !retained.contains(event.id()));
    }

    public void roster(Collection<Profile> profiles) {
        long now = this.clock.getAsLong();
        HashMap<UUID, Profile> current = new HashMap<UUID, Profile>();
        for (Profile profile : profiles) {
            current.put(profile.id(), profile);
        }
        for (State state : this.states.values()) {
            Profile info = (Profile)current.get(state.id);
            if (info == null) {
                if (state.online) {
                    state.removedAt = now;
                    state.lossReported = false;
                    state.completionHits = 0;
                    state.completionAt = -1L;
                }
                state.spectator = false;
                state.listed = false;
                state.online = false;
                continue;
            }
            boolean enteredSpectator = !state.spectator && info.spectator();
            boolean becameUnlisted = !info.listed() && (!state.online || state.listed);
            state.online = true;
            state.listed = info.listed();
            state.spectator = info.spectator();
            state.lossAt = -1L;
            state.removedAt = -1L;
            state.lastObserved = now;
            if (StaffDetectorSettings.validName(info.name())) {
                state.name = info.name();
            }
            if (state.listed) {
                state.completionAt = -1L;
                state.completionHits = 0;
            }
            if (state.spectator) {
                state.lastSpectatorReport = now;
            }
            if (enteredSpectator) {
                this.spectatorReport(state);
            }
            if (!becameUnlisted) continue;
            this.emit(state, Kind.TAB_HIDDEN, "Possible hidden staff: the server retains their profile but omits them from tab; vanish, proximity and spectator mode are unconfirmed.", this.settings.vanishAlerts);
        }
    }

    public void gameModeReport(UUID id, boolean spectator) {
        State state = this.states.get(id);
        if (state == null) {
            return;
        }
        state.lastObserved = this.clock.getAsLong();
        if (spectator) {
            state.lastSpectatorReport = this.clock.getAsLong();
            this.spectatorReport(state);
        }
    }

    private void spectatorReport(State state) {
        this.emit(state, Kind.SPECTATOR, "Server reported spectator mode recently; current mode, location and viewing target are not established by this report.", this.settings.spectatorAlerts);
    }

    public void bodies(Collection<Body> bodies) {
        long now = this.clock.getAsLong();
        HashMap<UUID, Body> current = new HashMap<UUID, Body>();
        for (Body body : bodies) {
            if (!Double.isFinite(body.distance()) || !(body.distance() >= 0.0)) continue;
            current.put(body.id(), body);
        }
        for (State state : this.states.values()) {
            Body body = (Body)current.get(state.id);
            boolean nearby = body != null && body.distance() <= (double)this.settings.nearbyRange;
            boolean invisible = nearby && body.invisible();
            boolean enteredInvisible = invisible && (!state.nearby || !state.invisible);
            state.nearby = nearby;
            state.invisible = invisible;
            double d = state.distance = nearby ? body.distance() : Double.NaN;
            if (nearby) {
                state.lastObserved = now;
            }
            if (!enteredInvisible) continue;
            this.emit(state, Kind.INVISIBLE_NEARBY, "Known staff entity is invisible within " + this.settings.nearbyRange + " blocks; vanish and activity are unconfirmed.", this.settings.invisibilityAlerts);
        }
    }

    public void completions(Collection<String> names) {
        if (!this.settings.completionChecks) {
            this.clearCompletions();
            return;
        }
        long now = this.clock.getAsLong();
        if (this.lastCompletion >= 0L && now - this.lastCompletion > StaffDetectorEngine.seconds(this.settings.completionIntervalSeconds + 5)) {
            this.clearCompletions();
        }
        this.lastCompletion = now;
        HashSet<String> returned = new HashSet<String>();
        for (String name : names) {
            if (!StaffDetectorSettings.validName(name)) continue;
            returned.add(name.toLowerCase(Locale.ROOT));
        }
        for (State state : this.states.values()) {
            if (state.listed || !returned.contains(state.name.toLowerCase(Locale.ROOT))) {
                state.completionHits = 0;
                state.completionAt = -1L;
                continue;
            }
            state.completionHits = Math.min(this.settings.requiredSamples, state.completionHits + 1);
            if (state.completionHits < this.settings.requiredSamples) continue;
            boolean first = state.completionAt < 0L;
            state.completionAt = now;
            if (!first) continue;
            this.emit(state, Kind.COMPLETION_MISMATCH, "Repeated /msg suggestions include this known name while tab omits it; possible hidden presence, not proof of vanish or proximity.", true);
        }
    }

    public void clearCompletions() {
        this.lastCompletion = -1L;
        for (State state : this.states.values()) {
            state.completionHits = 0;
            state.completionAt = -1L;
        }
        this.notifications.removeIf(event -> event.kind() == Kind.COMPLETION_MISMATCH);
    }

    public void tick() {
        long now = this.clock.getAsLong();
        if (!this.settings.completionChecks) {
            this.clearCompletions();
        }
        for (State state : this.states.values()) {
            if (state.completionAt >= 0L && now - state.completionAt >= StaffDetectorEngine.seconds(this.settings.evidenceSeconds)) {
                state.completionAt = -1L;
                state.completionHits = 0;
            }
            if (state.removedAt >= 0L && !state.lossReported && now - state.removedAt >= StaffDetectorEngine.seconds(8)) {
                state.lossReported = true;
                state.lossAt = now;
                this.emit(state, Kind.ROSTER_LOSS, "Player info disappeared; logout, transfer and vanish cannot be distinguished.", this.settings.rosterAlerts);
            }
            if (state.lossAt < 0L || now - state.lossAt < StaffDetectorEngine.seconds(this.settings.evidenceSeconds)) continue;
            state.lossAt = -1L;
        }
    }

    private void emit(State state, Kind kind, String detail, boolean notify) {
        long now = this.clock.getAsLong();
        Long previous = state.notified.get((Object)kind);
        if (previous != null && now - previous < StaffDetectorEngine.seconds(this.settings.alertCooldownSeconds)) {
            return;
        }
        state.notified.put(kind, now);
        Evidence event = new Evidence(state.id, state.name, kind, now, detail);
        this.history.addFirst(event);
        while (this.history.size() > 128) {
            this.history.removeLast();
        }
        if (notify) {
            this.notifications.addLast(event);
            while (this.notifications.size() > 32) {
                this.notifications.removeFirst();
            }
        }
    }

    public List<View> views() {
        long now = this.clock.getAsLong();
        return this.states.values().stream().map(state -> new View(state.id, state.name, state.online, state.listed, state.spectator, state.nearby, state.invisible, state.distance, this.settings.completionChecks && state.completionAt >= 0L && now - state.completionAt < StaffDetectorEngine.seconds(this.settings.evidenceSeconds), state.lossAt >= 0L && now - state.lossAt < StaffDetectorEngine.seconds(this.settings.evidenceSeconds), state.lastObserved, !state.spectator && this.recentSpectator((State)state, now))).sorted(Comparator.comparingInt(View::priority).reversed().thenComparing(View::name, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    public List<Evidence> history() {
        return List.copyOf(this.history);
    }

    private boolean recentSpectator(State state, long now) {
        return state.lastSpectatorReport >= 0L && now - state.lastSpectatorReport < StaffDetectorEngine.seconds(this.settings.evidenceSeconds);
    }

    public boolean alertRelevant(Evidence event) {
        long now = this.clock.getAsLong();
        State state = this.states.get(event.id());
        if (state == null || now - event.timeNanos() >= StaffDetectorEngine.seconds(this.settings.evidenceSeconds)) {
            return false;
        }
        return switch (event.kind().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (this.settings.spectatorAlerts && (state.spectator || this.recentSpectator(state, now))) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (this.settings.invisibilityAlerts && state.invisible && state.nearby) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (this.settings.vanishAlerts && state.online && !state.listed) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (this.settings.completionChecks && state.completionAt >= 0L && now - state.completionAt < StaffDetectorEngine.seconds(this.settings.evidenceSeconds)) {
                    yield true;
                }
                yield false;
            }
            case 4 -> this.settings.rosterAlerts && !state.online && state.lossAt >= 0L && now - state.lossAt < StaffDetectorEngine.seconds(this.settings.evidenceSeconds);
        };
    }

    public List<Evidence> drainNotifications() {
        List<Evidence> result = List.copyOf(this.notifications);
        this.notifications.clear();
        return result;
    }

    public void clear() {
        this.states.clear();
        this.history.clear();
        this.notifications.clear();
        this.lastCompletion = -1L;
    }

    private static long seconds(int value) {
        return (long)value * 1000000000L;
    }

    @Environment(value=EnvType.CLIENT)
    private static final class State {
        final UUID id;
        String name;
        boolean online;
        boolean listed;
        boolean spectator;
        boolean nearby;
        boolean invisible;
        boolean lossReported;
        double distance = Double.NaN;
        long lastObserved = -1L;
        long removedAt = -1L;
        long completionAt = -1L;
        long lossAt = -1L;
        long lastSpectatorReport = -1L;
        int completionHits;
        final Map<Kind, Long> notified = new HashMap<Kind, Long>();

        State(UUID id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Profile(UUID id, String name, boolean listed, boolean spectator) {
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Kind {
        SPECTATOR,
        INVISIBLE_NEARBY,
        TAB_HIDDEN,
        COMPLETION_MISMATCH,
        ROSTER_LOSS;

    }

    @Environment(value=EnvType.CLIENT)
    public record Body(UUID id, double distance, boolean invisible) {
    }

    @Environment(value=EnvType.CLIENT)
    public record Evidence(UUID id, String name, Kind kind, long timeNanos, String detail) {
        public boolean possible() {
            return this.kind == Kind.TAB_HIDDEN || this.kind == Kind.COMPLETION_MISMATCH || this.kind == Kind.ROSTER_LOSS;
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record View(UUID id, String name, boolean online, boolean listed, boolean spectator, boolean nearby, boolean invisible, double distance, boolean possibleHidden, boolean rosterLost, long lastObservedNanos, boolean recentSpectator) {
        public String description() {
            ArrayList<Object> parts = new ArrayList<Object>();
            if (this.nearby) {
                parts.add((this.invisible ? "Invisible nearby" : "Nearby") + " (" + Math.round(this.distance) + "m)");
            }
            if (this.spectator) {
                parts.add("Reported spectator");
            } else if (this.recentSpectator) {
                parts.add("Recent spectator report");
            }
            if (this.possibleHidden) {
                parts.add("Possible hidden presence: completion mismatch");
            } else if (this.online && !this.listed) {
                parts.add("Possible vanish: profile present; unlisted in tab");
            } else if (this.online && parts.isEmpty()) {
                parts.add("Player info present");
            }
            if (this.rosterLost && !this.online && !this.possibleHidden) {
                parts.add("Roster removed; presence unknown");
            }
            return parts.isEmpty() ? "Presence unknown" : String.join((CharSequence)" | ", parts);
        }

        public int priority() {
            return this.invisible && this.nearby ? 4 : (this.spectator ? 3 : (this.recentSpectator || this.possibleHidden || this.online && !this.listed ? 2 : (this.nearby ? 1 : 0)));
        }
    }
}

