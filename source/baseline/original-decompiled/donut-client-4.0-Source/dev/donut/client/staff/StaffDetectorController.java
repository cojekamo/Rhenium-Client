/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1297
 *  net.minecraft.class_1934
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_2639
 *  net.minecraft.class_2703
 *  net.minecraft.class_2703$class_2705
 *  net.minecraft.class_2703$class_5893
 *  net.minecraft.class_2805
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_640
 *  net.minecraft.class_642
 *  net.minecraft.class_742
 *  net.minecraft.class_7828
 */
package dev.donut.client.staff;

import com.mojang.authlib.GameProfile;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.StaffDetectorSettings;
import dev.donut.client.staff.StaffDetectorEngine;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1934;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_2639;
import net.minecraft.class_2703;
import net.minecraft.class_2805;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_642;
import net.minecraft.class_742;
import net.minecraft.class_7828;

@Environment(value=EnvType.CLIENT)
public final class StaffDetectorController {
    public static final int MAX_PENDING = 64;
    private static StaffDetectorController instance;
    private final ClientConfig config;
    private final Runnable save;
    private StaffDetectorSettings settings;
    private StaffDetectorEngine engine;
    private class_634 connection;
    private class_638 level;
    private String server = "singleplayer";
    private boolean active;
    private int ticks;
    private int requestSequence;
    private int pendingRequest;
    private long started;
    private long nextQuery;
    private long queryDeadline;
    private long lastChat = -1L;
    private long dropped;
    private long modeReports;
    private long spectatorReports;
    private long tabHides;
    private long removalReports;
    private String queryStatus = "Completion checks are off.";
    private final ArrayDeque<Observation> pending = new ArrayDeque();
    private boolean overflowed;
    private final ArrayDeque<StaffDetectorEngine.Evidence> alerts = new ArrayDeque();

    public StaffDetectorController(ClientConfig config, Runnable save) {
        this.config = config;
        this.save = save;
        this.settings = config.staffDetector;
        this.settings.sanitize();
        this.engine = new StaffDetectorEngine(this.settings, System::nanoTime);
        instance = this;
    }

    public static StaffDetectorController get() {
        return instance;
    }

    public boolean uses(ClientConfig candidate) {
        return candidate == this.config;
    }

    public StaffDetectorSettings settings() {
        return this.settings;
    }

    public static String serverKey(class_310 mc) {
        class_642 data = mc.method_1558();
        return StaffDetectorSettings.serverKey(data == null ? "singleplayer" : data.field_3761);
    }

    private boolean sync(class_310 mc) {
        if (this.settings != this.config.staffDetector) {
            this.disconnect();
            this.settings = this.config.staffDetector;
            this.settings.sanitize();
            this.engine = new StaffDetectorEngine(this.settings, System::nanoTime);
        }
        if (!this.settings.enabled || mc.field_1687 == null || mc.field_1724 == null || mc.method_1562() == null) {
            if (this.active) {
                this.disconnect();
            }
            return false;
        }
        if (!this.active || this.connection != mc.method_1562() || this.level != mc.field_1687 || !Objects.equals(this.server, StaffDetectorController.serverKey(mc))) {
            this.disconnect();
            this.connection = mc.method_1562();
            this.level = mc.field_1687;
            this.server = StaffDetectorController.serverKey(mc);
            this.active = true;
            this.started = System.nanoTime();
            this.nextQuery = this.started + StaffDetectorController.seconds(8);
        }
        this.engine.watch(this.members(mc));
        return true;
    }

    private List<StaffDetectorSettings.Member> members(class_310 mc) {
        return this.settings.roster(this.server).stream().filter(member -> !mc.field_1724.method_5667().equals(member.id())).toList();
    }

    private void bindIdentities(class_310 mc) {
        boolean changed = false;
        for (StaffDetectorSettings.Member member : this.settings.roster(this.server)) {
            GameProfile profile;
            class_640 info = member.id() == null ? this.connection.method_73471(member.name) : this.connection.method_2871(member.id());
            GameProfile gameProfile = profile = info == null ? null : info.method_2966();
            if (profile == null) {
                for (class_742 player : this.level.method_18456()) {
                    if (!(member.id() != null ? member.id().equals(player.method_5667()) : member.name.equalsIgnoreCase(player.method_7334().name()))) continue;
                    profile = player.method_7334();
                    break;
                }
            }
            if (profile == null) {
                profile = this.historicalProfile(member);
            }
            if (profile == null || profile.id().toString().equals(member.uuid) && profile.name().equals(member.name)) continue;
            member.uuid = profile.id().toString();
            member.name = profile.name();
            changed = true;
        }
        if (changed) {
            this.save.run();
        }
        this.engine.watch(this.members(mc));
    }

    private GameProfile historicalProfile(StaffDetectorSettings.Member member) {
        GameProfile match = null;
        for (class_640 info : this.connection.method_73234().values()) {
            GameProfile profile = info.method_2966();
            if (!(member.id() != null ? member.id().equals(profile.id()) : member.name.equalsIgnoreCase(profile.name()))) continue;
            if (match != null && !match.id().equals(profile.id())) {
                return null;
            }
            match = profile;
        }
        return match;
    }

    private void rememberProfiles(class_310 mc, class_2703 packet) {
        boolean changed = false;
        List<StaffDetectorSettings.Member> roster = this.config.staffDetector.roster(StaffDetectorController.serverKey(mc));
        for (class_2703.class_2705 entry : packet.method_46330()) {
            GameProfile profile = entry.comp_1107();
            if (profile == null || !StaffDetectorSettings.validName(profile.name())) continue;
            for (StaffDetectorSettings.Member member : roster) {
                boolean matches = member.id() == null ? member.name.equalsIgnoreCase(profile.name()) : member.id().equals(profile.id());
                if (!matches || profile.id().toString().equals(member.uuid) && profile.name().equals(member.name)) continue;
                member.uuid = profile.id().toString();
                member.name = profile.name();
                changed = true;
            }
        }
        if (changed) {
            this.save.run();
        }
    }

    private void queueRoster(class_310 mc) {
        this.bindIdentities(mc);
        HashSet<UUID> listed = new HashSet<UUID>();
        for (class_640 info : this.connection.method_45732()) {
            listed.add(info.method_2966().id());
        }
        ArrayList<StaffDetectorEngine.Profile> snapshot = new ArrayList<StaffDetectorEngine.Profile>();
        for (StaffDetectorSettings.Member member : this.members(mc)) {
            class_640 info;
            if (member.id() == null || (info = this.connection.method_2871(member.id())) == null) continue;
            snapshot.add(new StaffDetectorEngine.Profile(member.id(), info.method_2966().name(), listed.contains(member.id()), info.method_2958() == class_1934.field_9219));
        }
        this.queue(new Roster(List.copyOf(snapshot)));
    }

    private void queue(Observation observation) {
        if (this.pending.size() == 64) {
            this.pending.removeFirst();
            ++this.dropped;
            this.overflowed = true;
        }
        this.pending.addLast(observation);
    }

    public static void rosterApplied(class_634 source) {
        StaffDetectorController self = instance;
        class_310 mc = class_310.method_1551();
        if (self == null || !mc.method_18854() || source != mc.method_1562() || !self.sync(mc)) {
            return;
        }
        self.queueRoster(mc);
    }

    public static void rosterUpdated(class_634 source, class_2703 packet) {
        StaffDetectorController self = instance;
        class_310 mc = class_310.method_1551();
        if (self == null || !mc.method_18854() || source != mc.method_1562() || mc.field_1724 == null) {
            return;
        }
        self.rememberProfiles(mc, packet);
        if (!self.sync(mc)) {
            return;
        }
        EnumSet actions = packet.method_46327();
        boolean modeUpdate = actions.contains(class_2703.class_5893.field_29137);
        boolean listingUpdate = actions.contains(class_2703.class_5893.field_40700);
        if (!(modeUpdate || listingUpdate || actions.contains(class_2703.class_5893.field_29136))) {
            return;
        }
        self.queueRoster(mc);
        HashSet<UUID> watched = new HashSet<UUID>();
        for (StaffDetectorSettings.Member member : self.members(mc)) {
            if (member.id() == null) continue;
            watched.add(member.id());
        }
        ArrayList<Mode> reports = new ArrayList<Mode>();
        for (class_2703.class_2705 entry : packet.method_46329()) {
            if (!watched.contains(entry.comp_1106())) continue;
            if (listingUpdate && !entry.comp_1108()) {
                ++self.tabHides;
            }
            if (!modeUpdate || entry.comp_1110() == null) continue;
            boolean spectator = entry.comp_1110() == class_1934.field_9219;
            reports.add(new Mode(entry.comp_1106(), spectator));
            ++self.modeReports;
            if (!spectator) continue;
            ++self.spectatorReports;
        }
        if (!reports.isEmpty()) {
            self.queue(new GameModes(List.copyOf(reports)));
        }
    }

    public static void rosterRemoved(class_634 source, class_7828 packet) {
        StaffDetectorController self = instance;
        class_310 mc = class_310.method_1551();
        if (self == null || !mc.method_18854() || source != mc.method_1562() || !self.sync(mc)) {
            return;
        }
        for (StaffDetectorSettings.Member member : self.members(mc)) {
            if (member.id() == null || !packet.comp_1105().contains(member.id())) continue;
            ++self.removalReports;
        }
        self.queueRoster(mc);
    }

    public static void suggestionsApplied(class_634 source, class_2639 packet) {
        StaffDetectorController self = instance;
        class_310 mc = class_310.method_1551();
        if (self == null || !mc.method_18854() || source != mc.method_1562() || !self.sync(mc) || self.pendingRequest == 0 || packet.comp_2262() != self.pendingRequest) {
            return;
        }
        self.pendingRequest = 0;
        if (!self.settings.completionChecks || System.nanoTime() > self.queryDeadline) {
            self.engine.clearCompletions();
            return;
        }
        self.queueRoster(mc);
        self.queue(new Completions(packet.method_11397().getList().stream().limit(4096L).map(suggestion -> suggestion.getText()).toList()));
        self.queryStatus = "Matched response received; repeated discrepancies remain uncertain.";
    }

    private void drainRoster() {
        if (this.overflowed) {
            this.engine.clearCompletions();
            this.overflowed = false;
        }
        for (int count = 0; count < 64 && !this.pending.isEmpty(); ++count) {
            Observation observation = this.pending.removeFirst();
            if (observation instanceof Roster) {
                Roster roster = (Roster)observation;
                this.engine.roster(roster.profiles());
                continue;
            }
            if (observation instanceof Completions) {
                Completions completions = (Completions)observation;
                this.engine.completions(completions.names());
                continue;
            }
            if (!(observation instanceof GameModes)) continue;
            GameModes modes = (GameModes)observation;
            for (Mode report : modes.reports()) {
                this.engine.gameModeReport(report.id(), report.spectator());
            }
        }
    }

    public void tick(class_310 mc) {
        if (!this.sync(mc)) {
            return;
        }
        ++this.ticks;
        if (this.ticks % 10 == 1) {
            this.queueRoster(mc);
        }
        this.drainRoster();
        if (this.ticks % 5 == 1) {
            ArrayList<StaffDetectorEngine.Body> bodies = new ArrayList<StaffDetectorEngine.Body>();
            for (class_742 player : this.level.method_18456()) {
                if (player == mc.field_1724) continue;
                bodies.add(new StaffDetectorEngine.Body(player.method_5667(), Math.sqrt(player.method_5858((class_1297)mc.field_1724)), player.method_5767()));
            }
            this.engine.bodies(bodies);
        }
        long now = System.nanoTime();
        this.query(mc, now);
        this.engine.tick();
        for (StaffDetectorEngine.Evidence event : this.engine.drainNotifications()) {
            if (this.alerts.size() == 32) {
                this.alerts.removeFirst();
            }
            this.alerts.addLast(event);
        }
        if (!this.settings.chatAlerts) {
            this.alerts.clear();
        }
        if (this.settings.chatAlerts && mc.field_1755 == null && !mc.field_1690.field_1842 && (this.lastChat < 0L || now - this.lastChat >= StaffDetectorController.seconds(2))) {
            while (!this.alerts.isEmpty()) {
                StaffDetectorEngine.Evidence event = this.alerts.removeFirst();
                if (!this.engine.alertRelevant(event)) continue;
                String label = this.config.nameHider.enabled ? "Staff member" : event.name();
                mc.field_1705.method_1743().method_1812((class_2561)class_2561.method_43470((String)("[Staff Detector] " + label + ": " + event.detail())));
                this.lastChat = now;
                break;
            }
        }
    }

    private void query(class_310 mc, long now) {
        if (!this.settings.completionChecks) {
            this.pendingRequest = 0;
            this.engine.clearCompletions();
            this.queryStatus = "Completion checks are off.";
            return;
        }
        if (this.pendingRequest != 0 && now > this.queryDeadline) {
            this.pendingRequest = 0;
            this.engine.clearCompletions();
            this.queryStatus = "Completion request timed out; no inference made.";
        }
        if (this.pendingRequest != 0 || now < this.nextQuery || now - this.started < StaffDetectorController.seconds(8) || mc.field_1755 != null) {
            return;
        }
        this.nextQuery = now + StaffDetectorController.seconds(this.settings.completionIntervalSeconds);
        if (this.engine.views().isEmpty()) {
            this.queryStatus = "Add staff and observe their UUIDs before checking completions.";
            return;
        }
        if (this.connection.method_2886().getRoot().getChild("msg") == null) {
            this.engine.clearCompletions();
            this.queryStatus = "/msg is unavailable; no completion request sent.";
            return;
        }
        this.requestSequence = this.requestSequence + 1 & 0x3FFFFFFF;
        this.pendingRequest = Integer.MIN_VALUE + this.requestSequence;
        this.queryDeadline = now + StaffDetectorController.seconds(3);
        this.connection.method_52787((class_2596)new class_2805(this.pendingRequest, "/msg "));
        this.queryStatus = "Waiting for a matched /msg completion response.";
    }

    public List<StaffDetectorEngine.View> views() {
        return this.active ? this.engine.views() : List.of();
    }

    public List<StaffDetectorEngine.Evidence> history() {
        return this.engine.history();
    }

    public long droppedSnapshots() {
        return this.dropped;
    }

    public int pendingSnapshots() {
        return this.pending.size();
    }

    public String queryStatus() {
        return this.queryStatus;
    }

    public String diagnostics() {
        if (!this.active) {
            return "Detector inactive. Join the server and enable it to collect reports.";
        }
        long unresolved = this.settings.roster(this.server).stream().filter(member -> member.id() == null).count();
        return "Unresolved names: " + unresolved + " | Spectator reports: " + this.spectatorReports + " | All mode reports: " + this.modeReports + " | Tab hides: " + this.tabHides + " | Removals: " + this.removalReports;
    }

    public String status() {
        if (!this.active) {
            return "Enable in a world to observe staff. Hidden presence is unknown.";
        }
        int count = this.settings.roster(this.server).size();
        int bound = this.engine.views().size();
        return count == 0 ? "Add staff for this server. Hidden presence is unknown." : bound + " UUIDs tracked / " + count + " entries. Hidden presence is unknown.";
    }

    public void disconnect() {
        this.pending.clear();
        this.alerts.clear();
        this.engine.clear();
        this.overflowed = false;
        this.active = false;
        this.connection = null;
        this.level = null;
        this.pendingRequest = 0;
        this.ticks = 0;
        this.lastChat = -1L;
        this.queryDeadline = 0L;
        this.nextQuery = 0L;
        this.started = 0L;
        this.removalReports = 0L;
        this.tabHides = 0L;
        this.spectatorReports = 0L;
        this.modeReports = 0L;
        this.queryStatus = "No active completion request.";
    }

    private static long seconds(int value) {
        return (long)value * 1000000000L;
    }

    @Environment(value=EnvType.CLIENT)
    private record Roster(List<StaffDetectorEngine.Profile> profiles) implements Observation
    {
    }

    @Environment(value=EnvType.CLIENT)
    private static sealed interface Observation
    permits Roster, Completions, GameModes {
    }

    @Environment(value=EnvType.CLIENT)
    private record Mode(UUID id, boolean spectator) {
    }

    @Environment(value=EnvType.CLIENT)
    private record GameModes(List<Mode> reports) implements Observation
    {
    }

    @Environment(value=EnvType.CLIENT)
    private record Completions(List<String> names) implements Observation
    {
    }
}

