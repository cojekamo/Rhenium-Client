/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_5321
 *  net.minecraft.class_638
 *  net.minecraft.class_642
 *  net.minecraft.class_6862
 *  net.minecraft.class_7923
 *  net.minecraft.class_7924
 */
package dev.donut.client.sound;

import com.google.gson.GsonBuilder;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.sound.SoundCapture;
import dev.donut.client.sound.SoundCatalog;
import dev.donut.client.sound.SoundEngine;
import dev.donut.client.sound.SoundIncident;
import dev.donut.client.sound.SoundObservation;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_5321;
import net.minecraft.class_638;
import net.minecraft.class_642;
import net.minecraft.class_6862;
import net.minecraft.class_7923;
import net.minecraft.class_7924;

@Environment(value=EnvType.CLIENT)
public final class SoundDetectorController {
    private static SoundDetectorController instance;
    private final ClientConfig config;
    private final ArrayDeque<SoundObservation> pending = new ArrayDeque();
    private final LinkedHashMap<Long, Card> cards = new LinkedHashMap();
    private final PriorityQueue<AudioCue> audio = new PriorityQueue<AudioCue>(Comparator.comparingLong(AudioCue::due));
    private SoundDetectorSettings settings;
    private SoundEngine engine;
    private class_638 level;
    private class_243 lastBody;
    private boolean active;
    private long dropped;
    private long lastChime;
    private String profileServer;

    public SoundDetectorController(ClientConfig config) {
        this.config = config;
        instance = this;
        this.settings = config.soundDetector;
        this.settings.sanitize();
        this.engine = new SoundEngine(this.settings, System::nanoTime);
        this.configureTags();
        SoundCatalog.rebuild();
    }

    public static SoundDetectorController get() {
        return instance;
    }

    public static SoundDetectorController getInstance() {
        return instance;
    }

    public SoundDetectorSettings settings() {
        return this.settings;
    }

    public static boolean enabled() {
        return instance != null && SoundDetectorController.instance.config.soundDetector.enabled && class_310.method_1551().field_1687 != null;
    }

    public static void observe(SoundObservation observation) {
        SoundDetectorController self = instance;
        class_310 mc = class_310.method_1551();
        if (self == null || !SoundDetectorController.enabled() || !mc.method_18854() || mc.field_1724 == null) {
            return;
        }
        self.syncWorld(mc);
        int limit = self.settings.maxObservations;
        if (self.pending.size() >= limit) {
            if (observation.baseScore() == 0) {
                ++self.dropped;
                return;
            }
            self.pending.removeFirst();
            ++self.dropped;
        }
        self.pending.addLast(observation);
    }

    private void syncWorld(class_310 mc) {
        if (this.settings != this.config.soundDetector) {
            this.settings = this.config.soundDetector;
            this.settings.sanitize();
            this.engine = new SoundEngine(this.settings, System::nanoTime);
            this.configureTags();
            this.resetRuntime();
        }
        if (mc.field_1687 != this.level) {
            this.resetRuntime();
            this.level = mc.field_1687;
            if (this.level != null && !Objects.equals(this.profileServer, this.serverKey())) {
                this.profileServer = this.serverKey();
                if (this.settings.autoLoadProfiles) {
                    this.settings.loadProfile(this.profileServer);
                }
            }
            this.active = this.settings.enabled && this.level != null;
        }
    }

    private void configureTags() {
        this.engine.setBlockTagMatcher((block, tag) -> {
            class_2960 blockId = class_2960.method_12829((String)block);
            class_2960 tagId = class_2960.method_12829((String)tag);
            return blockId != null && tagId != null && class_7923.field_41175.method_17966(blockId).map(value -> value.method_40142().method_40220(class_6862.method_40092((class_5321)class_7924.field_41254, (class_2960)tagId))).orElse(false) != false;
        });
    }

    public void tick(class_310 mc) {
        this.syncWorld(mc);
        if (!this.settings.enabled || mc.field_1687 == null || mc.field_1724 == null) {
            if (this.active || !this.pending.isEmpty() || !this.cards.isEmpty()) {
                this.resetRuntime();
            }
            return;
        }
        if (!this.active) {
            this.engine.reset();
            this.active = true;
        }
        class_243 body = mc.field_1724.method_73189();
        if (this.lastBody != null && body.method_1025(this.lastBody) > 16384.0) {
            this.pending.clear();
            this.cards.clear();
            this.audio.clear();
            this.engine.reset();
            SoundCapture.clear();
        }
        this.lastBody = body;
        String world = mc.field_1687.method_27983().method_29177().toString();
        long deadline = System.nanoTime() + 1000000L;
        for (int processed = 0; processed < 256 && !this.pending.isEmpty(); ++processed) {
            this.engine.accept(this.pending.removeFirst(), body.field_1352, body.field_1351, body.field_1350, world);
            if (System.nanoTime() >= deadline) break;
        }
        this.engine.tick();
        long now = System.nanoTime();
        HashMap<Long, SoundIncident> live = new HashMap<Long, SoundIncident>();
        for (SoundIncident incident : this.engine.incidents()) {
            live.put(incident.id(), incident);
        }
        this.cards.entrySet().removeIf(entry -> ((Card)entry.getValue()).expires() <= now || !live.containsKey(entry.getKey()) || ((SoundIncident)live.get(entry.getKey())).muted());
        this.cards.replaceAll((id, card) -> {
            SoundIncident latest = (SoundIncident)live.get(id);
            boolean pinnedEscalation = this.settings.pinCritical && latest.priority() == SoundIncident.Priority.CRITICAL && card.incident().priority() != SoundIncident.Priority.CRITICAL;
            return new Card(latest, card.shown(), pinnedEscalation ? now + 60000000000L : card.expires());
        });
        for (SoundIncident incident : this.engine.drainNotifications()) {
            this.notify(mc, incident, now);
        }
        while (!this.audio.isEmpty() && this.audio.peek().due() <= now) {
            class_2960 id2;
            AudioCue cue = (AudioCue)this.audio.remove();
            if (!this.visible(mc) && !this.settings.audioWhenHidden || !this.engine.outputs(cue.incidentId()).chime() || (id2 = class_2960.method_12829((String)cue.id())) == null) continue;
            class_3414 sound = class_7923.field_41172.method_17966(id2).orElseGet(() -> class_3414.method_47908((class_2960)id2));
            SoundCapture.withoutCapture(() -> mc.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)sound, (float)cue.pitch(), (float)cue.volume())));
        }
    }

    private boolean visible(class_310 mc) {
        return !(mc.field_1724 == null || mc.field_1755 != null && !this.settings.showInMenus || mc.field_1690.field_1842 && !this.settings.showWhenHudHidden || this.settings.respectHud && !this.config.showHud && !this.settings.showWhenHudHidden);
    }

    private void notify(class_310 mc, SoundIncident incident, long now) {
        SoundEngine.Outputs outputs = this.engine.outputs(incident.id());
        boolean visible = this.visible(mc);
        if (visible && outputs.popup()) {
            long duration = (long)(this.settings.durationSeconds * 1.0E9);
            if (this.settings.pinCritical && incident.priority() == SoundIncident.Priority.CRITICAL) {
                duration = 60000000000L;
            }
            Card previous = this.cards.get(incident.id());
            this.cards.put(incident.id(), new Card(incident, previous == null ? now : previous.shown(), previous == null ? now + duration : previous.expires()));
            while (this.cards.size() > this.settings.maxCards) {
                this.cards.remove(this.cards.keySet().iterator().next());
            }
        }
        if (outputs.chat() && visible) {
            mc.field_1705.method_1743().method_1812((class_2561)class_2561.method_43470((String)("[Sound Detector] " + this.description(incident))));
        }
        if (outputs.chime() && (visible || this.settings.audioWhenHidden) && now - this.lastChime >= 2000000000L) {
            this.lastChime = now;
            String soundId = incident.priority() == SoundIncident.Priority.CRITICAL ? this.settings.criticalSound : this.settings.sound;
            for (int repeat = 0; repeat < this.settings.repeatCount && this.audio.size() < 32; ++repeat) {
                this.audio.add(new AudioCue(incident.id(), soundId, (float)this.settings.pitch, (float)this.settings.volume, now + (long)((double)repeat * this.settings.repeatIntervalSeconds * 1.0E9)));
            }
        }
    }

    private String description(SoundIncident incident) {
        String actor = incident.actor() == SoundObservation.Actor.PLAYER ? (this.hiddenNames() ? "Identified player" : incident.actorName()) : "Actor unknown";
        return incident.label() + " \u00b7 " + actor + " \u00b7 " + incident.reason();
    }

    public boolean hiddenNames() {
        return this.settings.hideNames || this.config.nameHider.enabled;
    }

    public List<SoundIncident> history() {
        return this.engine.history();
    }

    public List<SoundIncident> incidents() {
        return this.engine.incidents();
    }

    public List<SoundIncident> alerts() {
        if (!this.settings.enabled || !this.visible(class_310.method_1551())) {
            return List.of();
        }
        ArrayList<SoundIncident> result = new ArrayList<SoundIncident>(this.cards.values().stream().map(Card::incident).toList());
        if (this.settings.priorityFirst) {
            result.sort(Comparator.comparing(SoundIncident::priority).reversed());
        }
        return List.copyOf(result);
    }

    public List<SoundIncident> markers() {
        if (!SoundDetectorController.enabled()) {
            return List.of();
        }
        long cutoff = System.nanoTime() - (long)(this.settings.markerSeconds * 1.0E9);
        return this.engine.incidents().stream().filter(i -> i.located() && !i.muted() && i.lastNanos() >= cutoff && i.priority() != SoundIncident.Priority.INFO && this.engine.outputs(i.id()).worldMarker()).limit(128L).toList();
    }

    public long shownAt(long id) {
        Card card = this.cards.get(id);
        return card == null ? System.nanoTime() : card.shown();
    }

    public long expiresAt(long id) {
        Card card = this.cards.get(id);
        return card == null ? Long.MAX_VALUE : card.expires();
    }

    public long droppedObservations() {
        return this.dropped + this.engine.droppedObservations();
    }

    public void acknowledge() {
        this.alerts().stream().findFirst().ifPresent(i -> this.acknowledge(i.id()));
    }

    public void acknowledge(long id) {
        this.cards.remove(id);
        this.audio.removeIf(cue -> cue.incidentId() == id);
        this.engine.acknowledge(id);
    }

    public void muteSource(long id, double seconds) {
        this.cards.remove(id);
        this.audio.removeIf(cue -> cue.incidentId() == id);
        this.engine.muteSource(id, seconds);
    }

    public void mute(double seconds) {
        this.cards.clear();
        this.audio.clear();
        this.engine.mute(seconds);
    }

    public void clearHistory() {
        this.engine.clearHistory();
    }

    public String serverKey() {
        class_642 server = class_310.method_1551().method_1558();
        return SoundDetectorSettings.normalizeServer(server == null ? "singleplayer" : server.field_3761);
    }

    public void saveProfile() {
        this.settings.saveProfile(this.serverKey());
    }

    public boolean loadProfile() {
        boolean loaded = this.settings.loadProfile(this.serverKey());
        if (loaded) {
            this.engine.reset();
            this.cards.clear();
            this.audio.clear();
            this.pending.clear();
        }
        return loaded;
    }

    public void disconnect() {
        this.resetRuntime();
        this.profileServer = null;
    }

    private void resetRuntime() {
        this.pending.clear();
        this.cards.clear();
        this.audio.clear();
        this.engine.reset();
        SoundCapture.clear();
        this.level = null;
        this.lastBody = null;
        this.active = false;
        this.lastChime = 0L;
    }

    public Path exportHistory() throws IOException {
        Path directory = class_310.method_1551().field_1697.toPath().resolve("sound-detector");
        Files.createDirectories(directory, new FileAttribute[0]);
        Path output = directory.resolve("history-" + System.currentTimeMillis() + ".json");
        List<Map> redacted = this.history().stream().map(i -> {
            LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("id", i.id());
            row.put("action", i.actionKey());
            row.put("label", i.label());
            row.put("category", i.category());
            row.put("block", i.blockId());
            row.put("sound", i.soundId());
            row.put("attribution", (Object)i.actor());
            if (!this.hiddenNames()) {
                row.put("actorUuid", i.actorUuid());
                row.put("actorName", i.actorName());
            }
            if (!this.settings.hideCoordinates && i.located()) {
                row.put("position", List.of(Double.valueOf(i.x()), Double.valueOf(i.y()), Double.valueOf(i.z())));
            }
            row.put("count", i.count());
            row.put("score", i.score());
            row.put("priority", (Object)i.priority());
            row.put("reason", i.reason());
            row.put("firstNanos", i.firstNanos());
            row.put("lastNanos", i.lastNanos());
            return row;
        }).toList();
        Files.writeString(output, (CharSequence)new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("formatVersion", 1, "incidents", redacted, "droppedObservations", this.droppedObservations())), StandardCharsets.UTF_8, new OpenOption[0]);
        return output;
    }

    public Path exportCatalog() throws IOException {
        Path output = class_310.method_1551().field_1697.toPath().resolve("sound-detector/block-coverage.json");
        SoundCatalog.exportCoverage(output);
        return output;
    }

    @Environment(value=EnvType.CLIENT)
    private record AudioCue(long incidentId, String id, float pitch, float volume, long due) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Card(SoundIncident incident, long shown, long expires) {
    }
}

