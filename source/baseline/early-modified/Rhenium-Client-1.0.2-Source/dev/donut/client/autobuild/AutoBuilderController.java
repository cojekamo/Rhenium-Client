/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1747
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_1935
 *  net.minecraft.class_2244
 *  net.minecraft.class_2320
 *  net.minecraft.class_2323
 *  net.minecraft.class_2338
 *  net.minecraft.class_2346
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2353
 *  net.minecraft.class_2382
 *  net.minecraft.class_2397
 *  net.minecraft.class_243
 *  net.minecraft.class_2482
 *  net.minecraft.class_2510
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2742
 *  net.minecraft.class_2756
 *  net.minecraft.class_2760
 *  net.minecraft.class_2769
 *  net.minecraft.class_2771
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_4538
 *  net.minecraft.class_5544
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package dev.donut.client.autobuild;

import dev.donut.client.autobuild.BuilderNavigator;
import dev.donut.client.autobuild.MaterialTracker;
import dev.donut.client.autobuild.PlacementPlanner;
import dev.donut.client.autobuild.PlacementTransform;
import dev.donut.client.autobuild.Schematic;
import dev.donut.client.freecam.FreecamController;
import dev.donut.client.mixin.BuilderClientLevelAccessor;
import dev.donut.client.mixin.BuilderLocalPlayerAccessor;
import dev.donut.client.spectrebuilder.BuilderBridge;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import dev.donut.client.spectrebuilder.CreativeBuilder;
import dev.donut.client.spectrebuilder.Schematic;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_2244;
import net.minecraft.class_2320;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2397;
import net.minecraft.class_243;
import net.minecraft.class_2482;
import net.minecraft.class_2510;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2742;
import net.minecraft.class_2756;
import net.minecraft.class_2760;
import net.minecraft.class_2769;
import net.minecraft.class_2771;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4538;
import net.minecraft.class_5544;
import net.minecraft.class_638;
import net.minecraft.class_746;

@Environment(value=EnvType.CLIENT)
public final class AutoBuilderController {
    private static final AutoBuilderController INSTANCE = new AutoBuilderController();
    private final BuilderNavigator navigator = new BuilderNavigator();
    private Schematic schematic;
    private PlacementTransform transform = new PlacementTransform(class_2338.field_10980, 0, false);
    private boolean previewVisible;
    private Status status = Status.IDLE;
    private String reason = "Choose a schematic.";
    private class_638 session;
    private List<Target> targets = List.of();
    private Target[] byIndex = new Target[0];
    private final NavigableSet<Target> work = new TreeSet<Target>(Comparator.comparingInt(t -> t.pos.method_10264()).thenComparingInt(Target::index));
    private final Map<class_2338, Integer> indices = new HashMap<class_2338, Integer>();
    private final BitSet correct = new BitSet();
    private final Map<class_2338, Integer> failures = new HashMap<class_2338, Integer>();
    private final Set<class_2338> deferred = new HashSet<class_2338>();
    private final Set<class_2338> supportBlocks = new HashSet<class_2338>();
    private final Map<class_2338, Integer> unconfirmed = new HashMap<class_2338, Integer>();
    private class_638 predictionLevel;
    private Target current;
    private Prepared prepared;
    private Pending pending;
    private int tick;
    private int scanIndex;
    private int cooldown;
    private int noProgress;
    private int revalidateIndex;
    private int finalCheckIndex;
    private int originalSlot = -1;
    private boolean scanned;
    private String lastFailure = "";
    private boolean spectreExecution;
    private final CreativeBuilder creative = CreativeBuilder.INSTANCE;

    private AutoBuilderController() {
    }

    public static AutoBuilderController get() {
        return INSTANCE;
    }

    public Schematic schematic() {
        return this.schematic;
    }

    public PlacementTransform transform() {
        return this.transform;
    }

    public boolean previewVisible() {
        return this.previewVisible;
    }

    public void setPreviewVisible(boolean value) {
        this.previewVisible = value && this.schematic != null;
    }

    public Status status() {
        return this.spectreExecution ? (this.creative.running() ? (this.creative.paused() ? Status.PAUSED : Status.RUNNING) : (this.creative.status().startsWith("Complete:") ? Status.COMPLETED : Status.READY)) : this.status;
    }

    public String reason() {
        return this.spectreExecution ? this.creative.status() : this.reason;
    }

    public boolean isRunning() {
        return this.status() == Status.RUNNING;
    }

    public int confirmedBlocks() {
        return this.spectreExecution ? this.creative.completed() : this.correct.cardinality();
    }

    public double progress() {
        return this.spectreExecution ? (this.creative.total() == 0 ? 0.0 : (double)this.creative.completed() / (double)this.creative.total()) : (this.targets.isEmpty() ? 0.0 : (double)this.correct.cardinality() / (double)this.targets.size());
    }

    public int supportsPlaced() {
        return this.supportBlocks.size();
    }

    public void setSchematic(Schematic value) {
        this.cancel();
        this.schematic = value;
        this.rebuildTargets();
        this.previewVisible = value != null;
        this.status = value == null ? Status.IDLE : Status.READY;
        this.reason = value == null ? "Choose a schematic." : "Position the preview, then Start.";
    }

    public void setTransform(PlacementTransform value) {
        if (this.transform.equals(value)) {
            return;
        }
        this.cancel();
        this.transform = Objects.requireNonNull(value);
        this.rebuildTargets();
        this.status = this.schematic == null ? Status.IDLE : Status.READY;
        this.reason = "Position updated.";
    }

    private void rebuildTargets() {
        this.indices.clear();
        this.correct.clear();
        this.failures.clear();
        this.deferred.clear();
        this.supportBlocks.clear();
        this.scanIndex = 0;
        this.scanned = false;
        this.work.clear();
        this.revalidateIndex = 0;
        this.finalCheckIndex = 0;
        if (this.schematic == null) {
            this.targets = List.of();
            this.byIndex = new Target[0];
            return;
        }
        ArrayList<Target> values = new ArrayList<Target>(this.schematic.blocks().size());
        for (Schematic.Block block : this.schematic.blocks()) {
            class_2338 pos = this.transform.apply(block.pos());
            int index = values.size();
            values.add(new Target(pos, this.transform.apply(block.state()), index, false));
            this.indices.put(pos, index);
        }
        values.sort(Comparator.comparingInt(t -> t.pos.method_10264()).thenComparingInt(t -> MaterialTracker.isSecondary(t.state) ? 2 : (t.state.method_26204() instanceof class_2346 ? 1 : 0)));
        this.targets = List.copyOf(values);
        this.byIndex = new Target[values.size()];
        Iterator<Schematic.Block> iterator = values.iterator();
        while (iterator.hasNext()) {
            Target target;
            this.byIndex[target.index] = target = (Target)((Object)iterator.next());
        }
        this.work.addAll(values);
    }

    public void start() {
        if (this.creative.running()) {
            this.creative.stop();
        }
        this.spectreExecution = false;
        class_310 client = class_310.method_1551();
        if (this.schematic == null || this.targets.isEmpty()) {
            this.reason = "Load a schematic containing blocks.";
            return;
        }
        if (!this.canRun(client)) {
            return;
        }
        if (this.predictionLevel != client.field_1687) {
            this.unconfirmed.clear();
            this.predictionLevel = client.field_1687;
        }
        this.correct.clear();
        this.failures.clear();
        this.deferred.clear();
        this.scanIndex = 0;
        this.scanned = false;
        this.work.clear();
        this.work.addAll(this.targets);
        this.revalidateIndex = 0;
        this.finalCheckIndex = 0;
        this.session = client.field_1687;
        this.tick = 0;
        this.noProgress = 0;
        this.lastFailure = "";
        this.current = null;
        this.pending = null;
        this.prepared = null;
        this.originalSlot = client.field_1724.method_31548().method_67532();
        this.status = Status.RUNNING;
        this.previewVisible = true;
        this.reason = "Checking loaded blocks...";
    }

    public void startSpectre() {
        this.cancel();
        BuilderPlacement.stop();
        class_310 client = class_310.method_1551();
        if (this.schematic == null || this.targets.isEmpty()) {
            this.reason = "Load a schematic containing blocks.";
            return;
        }
        if (!this.canRun(client)) {
            return;
        }
        try {
            ArrayList<Schematic.Block> blocks = new ArrayList<Schematic.Block>();
            for (Target target : this.targets) {
                blocks.add(new Schematic.Block(new Schematic.Pos(target.pos.method_10263(), target.pos.method_10264(), target.pos.method_10260()), BuilderBridge.stateText(target.state)));
            }
            this.creative.start(List.copyOf(blocks), new Schematic.Pos(0, 0, 0), 0);
            this.spectreExecution = true;
            this.previewVisible = true;
        }
        catch (IllegalArgumentException | IllegalStateException e) {
            this.reason = e.getMessage();
        }
    }

    public void pause() {
        if (this.spectreExecution) {
            if (this.creative.running() && !this.creative.paused()) {
                this.creative.pause();
            }
        } else {
            this.pauseWith("Paused by you.");
        }
    }

    private void pauseWith(String message) {
        if (this.status != Status.RUNNING && this.status != Status.PAUSED) {
            this.reason = message;
            return;
        }
        this.status = Status.PAUSED;
        this.reason = message;
        this.prepared = null;
        this.navigator.release();
        this.restoreSlot();
    }

    public void resume() {
        if (this.spectreExecution) {
            if (this.creative.running() && this.creative.paused()) {
                this.creative.pause();
            } else {
                this.startSpectre();
            }
            return;
        }
        if (this.status != Status.PAUSED) {
            this.start();
            return;
        }
        class_310 client = class_310.method_1551();
        if (!this.canRun(client)) {
            return;
        }
        if (this.session != client.field_1687) {
            this.start();
            return;
        }
        this.failures.clear();
        this.deferred.clear();
        this.lastFailure = "";
        this.noProgress = 0;
        this.current = null;
        this.prepared = null;
        this.navigator.reset();
        this.work.clear();
        for (Target target : this.targets) {
            if (this.correct.get(target.index)) continue;
            this.work.add(target);
        }
        this.originalSlot = client.field_1724.method_31548().method_67532();
        this.status = Status.RUNNING;
        this.reason = "Resuming...";
    }

    private boolean canRun(class_310 client) {
        if (client.field_1687 == null || client.field_1724 == null || client.field_1761 == null) {
            this.reason = "Join a world before starting.";
            return false;
        }
        if (FreecamController.enabled()) {
            this.reason = "Disable Freecam before resuming AutoBuilder.";
            return false;
        }
        if (client.field_1761.method_2928()) {
            this.reason = "Spectator mode cannot place blocks.";
            return false;
        }
        if (client.field_1724.method_5765()) {
            this.reason = "Leave the vehicle before starting AutoBuilder.";
            return false;
        }
        if (client.field_1755 != null) {
            this.reason = "Close the open menu before resuming.";
            return false;
        }
        return true;
    }

    public void cancel() {
        if (this.creative.running()) {
            this.creative.stop();
        }
        this.spectreExecution = false;
        this.navigator.reset();
        this.restoreSlot();
        this.current = null;
        this.prepared = null;
        this.pending = null;
        this.session = null;
        this.failures.clear();
        this.deferred.clear();
        this.cooldown = 0;
        this.status = this.schematic == null ? Status.IDLE : Status.READY;
        this.reason = "Build cancelled.";
    }

    public void disconnect() {
        BuilderPlacement.stop();
        if (this.creative.running()) {
            this.creative.stop();
        }
        this.spectreExecution = false;
        if (this.isRunning() || this.status == Status.PAUSED) {
            this.pauseWith("Disconnected. Rejoin, check the position, then Resume.");
        }
        this.navigator.reset();
        this.restoreSlot();
        this.session = null;
        this.pending = null;
        this.prepared = null;
        this.current = null;
        this.correct.clear();
        this.scanIndex = 0;
        this.scanned = false;
        this.unconfirmed.clear();
        this.predictionLevel = null;
        this.previewVisible = false;
    }

    private void restoreSlot() {
        class_746 player = class_310.method_1551().field_1724;
        if (player != null && this.originalSlot >= 0) {
            player.method_31548().method_61496(this.originalSlot);
        }
        this.originalSlot = -1;
    }

    public void tick(class_310 client) {
        int slot;
        Target target;
        if (this.spectreExecution || this.status != Status.RUNNING) {
            return;
        }
        ++this.tick;
        for (class_304 key : List.of(client.field_1690.field_1886, client.field_1690.field_1904, client.field_1690.field_1869, client.field_1690.field_1831)) {
            key.method_23481(false);
            while (key.method_1436()) {
            }
        }
        if (client.field_1687 == null || client.field_1724 == null || client.field_1761 == null || client.field_1687 != this.session) {
            this.disconnect();
            return;
        }
        if (FreecamController.enabled()) {
            this.pauseWith("Freecam is active. Disable it, then Resume.");
            return;
        }
        if (client.field_1755 != null || client.method_1493()) {
            this.pauseWith("An open menu paused construction. Close it, then Resume.");
            return;
        }
        if (!client.field_1724.method_5805() || client.field_1724.method_31481()) {
            this.pauseWith("Player unavailable. Resume after respawning.");
            return;
        }
        if (client.field_1724.method_5765()) {
            this.pauseWith("Leave the vehicle, then Resume.");
            return;
        }
        if (client.field_1724.method_6115()) {
            this.pauseWith("Finish using the held item, then Resume.");
            return;
        }
        if (this.scanned) {
            this.revalidate(client, 256);
        }
        if (this.pending != null) {
            this.navigator.hold(client, false);
            if (this.pending.acknowledged || this.tick - this.pending.sentTick > 60) {
                this.finishPending(client);
            }
            return;
        }
        if (this.prepared != null) {
            this.navigator.hold(client, AutoBuilderController.shouldSneak(client, this.prepared.target, this.prepared.plan));
            AutoBuilderController.aim(client, this.prepared.plan);
            if (this.tick >= this.prepared.readyTick) {
                this.sendPrepared(client);
            }
            return;
        }
        if (this.cooldown > 0) {
            --this.cooldown;
            return;
        }
        if (!this.scanned) {
            int end = Math.min(this.targets.size(), this.scanIndex + 2048);
            while (this.scanIndex < end) {
                target = this.targets.get(this.scanIndex);
                if (client.field_1687.method_31606(target.pos)) {
                    this.pauseWith("Outside world build height at " + AutoBuilderController.coordinates(target.pos) + ". Reposition the schematic.");
                    return;
                }
                if (!client.field_1687.method_8621().method_11952(target.pos)) {
                    this.pauseWith("Outside the world border at " + AutoBuilderController.coordinates(target.pos) + ". Reposition the schematic.");
                    return;
                }
                if (!this.unconfirmed.containsKey(target.pos) && MaterialTracker.isLoaded(client.field_1687, target.pos) && MaterialTracker.matches(target.state, client.field_1687.method_8320(target.pos))) {
                    this.markCorrect(target);
                }
                ++this.scanIndex;
            }
            if (this.scanIndex < this.targets.size()) {
                return;
            }
            this.scanned = true;
        }
        if (this.correct.cardinality() == this.targets.size()) {
            this.navigator.release();
            this.reason = "Verifying the completed structure...";
            int end = Math.min(this.targets.size(), this.finalCheckIndex + 2048);
            while (this.finalCheckIndex < end) {
                target = this.targets.get(this.finalCheckIndex);
                if (this.unconfirmed.containsKey(target.pos) || !MaterialTracker.isLoaded(client.field_1687, target.pos) || !MaterialTracker.matches(target.state, client.field_1687.method_8320(target.pos))) {
                    this.correct.clear(target.index);
                    this.work.add(target);
                    this.finalCheckIndex = 0;
                    return;
                }
                ++this.finalCheckIndex;
            }
            if (this.finalCheckIndex == this.targets.size()) {
                this.complete();
            }
            return;
        }
        this.finalCheckIndex = 0;
        if (this.current == null) {
            this.current = this.chooseTarget(client);
        }
        if (this.current == null) {
            this.pauseWith(this.lastFailure.isEmpty() ? "No placeable blocks remain. Check unloaded areas, supports and occupied positions." : this.lastFailure);
            return;
        }
        if (client.field_1687.method_31606(this.current.pos)) {
            this.pauseWith("Outside world build height at " + AutoBuilderController.coordinates(this.current.pos) + ". Reposition the schematic.");
            return;
        }
        if (!client.field_1687.method_8621().method_11952(this.current.pos)) {
            this.pauseWith("Outside the world border at " + AutoBuilderController.coordinates(this.current.pos) + ". Reposition the schematic.");
            return;
        }
        if (!MaterialTracker.isLoaded(client.field_1687, this.current.pos)) {
            this.defer("Area is unloaded at " + AutoBuilderController.coordinates(this.current.pos) + ". Move closer, then Resume.");
            return;
        }
        if (this.unconfirmed.containsKey(this.current.pos)) {
            this.pauseWith("Still waiting for server confirmation at " + AutoBuilderController.coordinates(this.current.pos) + ". Resume after the connection recovers.");
            return;
        }
        class_2680 actual = client.field_1687.method_8320(this.current.pos);
        if (MaterialTracker.matches(this.current.state, actual)) {
            this.markCorrect(this.current);
            this.current = null;
            return;
        }
        if (MaterialTracker.isSecondary(this.current.state)) {
            this.defer("Paired block is missing at " + AutoBuilderController.coordinates(this.current.pos) + ". Check its door, bed or plant base.");
            return;
        }
        String manual = AutoBuilderController.manualStateReason(this.current.state, actual);
        if (manual != null) {
            this.defer(manual + " at " + AutoBuilderController.coordinates(this.current.pos) + ". Complete it manually, then Resume.");
            return;
        }
        if (!PlacementPlanner.canAdd(this.current.state, actual) && !PlacementPlanner.needsConfiguration(this.current.state, actual)) {
            this.defer("Occupied or incorrect block at " + AutoBuilderController.coordinates(this.current.pos) + ". Correct it manually, then Resume.");
            return;
        }
        MaterialTracker.Requirement requirement = MaterialTracker.requirement(this.current.state);
        if (requirement.item() == class_1802.field_8162 || !(requirement.item() instanceof class_1747)) {
            this.defer("This block requires manual placement: " + this.current.state.method_26204().method_9518().getString() + " at " + AutoBuilderController.coordinates(this.current.pos));
            return;
        }
        if (!this.current.state.method_26184((class_4538)client.field_1687, this.current.pos) || !AutoBuilderController.hasNeighborSupport(client, this.current.pos)) {
            Target support = this.necessarySupport(client, this.current);
            if (support != null) {
                this.current = support;
                return;
            }
            this.defer("Missing support at " + AutoBuilderController.coordinates(this.current.pos) + ". Provide solid supports or access, then Resume.");
            return;
        }
        boolean configuring = PlacementPlanner.needsConfiguration(this.current.state, actual);
        int n = slot = configuring ? client.field_1724.method_31548().method_67532() : AutoBuilderController.findSlot(client, requirement.item());
        if (slot < 0) {
            this.pauseWith("Missing " + requirement.item().method_63680().getString() + ". Add materials, then Resume.");
            return;
        }
        if (slot >= 9) {
            int selected = client.field_1724.method_31548().method_67532();
            client.field_1761.method_2906(client.field_1724.field_7498.field_7763, slot, selected, class_1713.field_7791, (class_1657)client.field_1724);
            this.cooldown = 2;
            this.reason = "Moving material into the hotbar...";
            return;
        }
        client.field_1724.method_31548().method_61496(slot);
        PlacementPlanner.Plan plan = PlacementPlanner.plan(client, this.current.pos, this.current.state, client.field_1724.method_6047());
        if (plan != null) {
            this.navigator.hold(client, AutoBuilderController.shouldSneak(client, this.current, plan));
            AutoBuilderController.aim(client, plan);
            this.prepared = new Prepared(this.current, plan, this.tick + 2);
            this.reason = (this.current.support ? "Placing a temporary support" : (plan.configure() ? "Setting block state" : "Placing block")) + " at " + AutoBuilderController.coordinates(this.current.pos);
            this.noProgress = 0;
            return;
        }
        Target lateral = this.lateralSupport(client, this.current);
        if (lateral != null) {
            this.current = lateral;
            return;
        }
        Target access = this.accessSupport(client, this.current);
        if (access != null) {
            this.current = access;
            return;
        }
        BuilderNavigator.Result movement = this.navigator.moveTo(client, this.current.pos);
        if (movement == BuilderNavigator.Result.ARRIVED) {
            this.navigator.rejectCurrent(client);
            ++this.noProgress;
        } else {
            if (movement == BuilderNavigator.Result.NO_PATH) {
                this.defer("No walking route to " + AutoBuilderController.coordinates(this.current.pos) + ". Provide a path or stairs, then Resume.");
                return;
            }
            this.noProgress = movement == BuilderNavigator.Result.STUCK ? (this.noProgress += 30) : ++this.noProgress;
        }
        this.reason = "Walking to " + AutoBuilderController.coordinates(this.current.pos) + " / " + this.navigator.routeLength() + " steps";
        if (this.noProgress > 300) {
            this.defer("Cannot reach a valid placement face or orientation at " + AutoBuilderController.coordinates(this.current.pos) + ". Provide access, then Resume.");
        }
    }

    private Target chooseTarget(class_310 client) {
        Target best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        if (this.work.isEmpty()) {
            return null;
        }
        int minimumY = ((Target)this.work.first()).pos.method_10264();
        int examined = 0;
        for (Target target : this.work) {
            if (++examined > 256 || target.pos.method_10264() > minimumY + 1) break;
            double d = client.field_1724.method_73189().method_1025(class_243.method_24953((class_2382)target.pos)) + (double)((target.pos.method_10264() - minimumY) * 64);
            int n = MaterialTracker.isSecondary(target.state) ? 512 : 0;
            double score = d + (double)n;
            if (!(score < bestScore)) continue;
            bestScore = score;
            best = target;
        }
        return best;
    }

    private void revalidate(class_310 client, int budget) {
        for (int checked = 0; checked < Math.min(budget, this.targets.size()); ++checked) {
            boolean matches;
            if (this.revalidateIndex >= this.targets.size()) {
                this.revalidateIndex = 0;
            }
            Target target = this.targets.get(this.revalidateIndex++);
            if (this.unconfirmed.containsKey(target.pos) || this.pending != null && this.pending.target.pos.equals((Object)target.pos)) continue;
            boolean bl = matches = MaterialTracker.isLoaded(client.field_1687, target.pos) && MaterialTracker.matches(target.state, client.field_1687.method_8320(target.pos));
            if (matches) {
                this.markCorrect(target);
                continue;
            }
            if (!this.correct.get(target.index)) continue;
            this.correct.clear(target.index);
            if (this.deferred.contains(target.pos)) continue;
            this.work.add(target);
        }
    }

    private void sendPrepared(class_310 client) {
        Prepared action = this.prepared;
        this.prepared = null;
        if (!action.target.equals(this.current)) {
            return;
        }
        PlacementPlanner.Plan plan = PlacementPlanner.plan(client, this.current.pos, this.current.state, client.field_1724.method_6047());
        if (plan == null) {
            this.navigator.rejectCurrent(client);
            return;
        }
        boolean sneak = AutoBuilderController.shouldSneak(client, this.current, plan);
        this.navigator.hold(client, sneak);
        AutoBuilderController.aim(client, plan);
        BuilderLocalPlayerAccessor sent = (BuilderLocalPlayerAccessor)client.field_1724;
        if (Math.abs(class_3532.method_15393((float)(sent.donut$lastSentYaw() - plan.yaw()))) > 0.001f || Math.abs(sent.donut$lastSentPitch() - plan.pitch()) > 0.001f || sent.donut$lastSentInput() == null || sent.donut$lastSentInput().comp_3164() != sneak) {
            this.prepared = new Prepared(this.current, plan, this.tick + 1);
            this.reason = "Aligning for placement at " + AutoBuilderController.coordinates(this.current.pos);
            return;
        }
        class_2680 before = client.field_1687.method_8320(this.current.pos);
        class_1269 result = client.field_1761.method_2896(client.field_1724, class_1268.field_5808, plan.hit());
        int sequence = ((BuilderClientLevelAccessor)client.field_1687).donut$predictionHandler().method_41942();
        this.unconfirmed.put(this.current.pos, sequence);
        class_2338 secondary = AutoBuilderController.secondaryPosition(this.current);
        if (secondary != null) {
            this.unconfirmed.put(secondary, sequence);
        }
        this.pending = new Pending(this.current, before, plan.prediction(), this.tick, sequence);
        if (result.method_23665()) {
            client.field_1724.method_6104(class_1268.field_5808);
        }
        this.reason = "Waiting for the server at " + AutoBuilderController.coordinates(this.current.pos);
    }

    private static void aim(class_310 client, PlacementPlanner.Plan plan) {
        client.field_1724.method_36456(plan.yaw());
        client.field_1724.method_36457(plan.pitch());
    }

    public void serverBlockUpdate(class_2338 pos, class_2680 state) {
        this.unconfirmed.remove(pos);
        if (this.session == null) {
            return;
        }
        Integer index = this.indices.get(pos);
        if (index != null) {
            class_2680 desired = this.transform.apply(this.schematic.blocks().get(index).state());
            if (MaterialTracker.matches(desired, state)) {
                this.markCorrect(this.byIndex[index]);
                this.deferred.remove(pos);
            } else {
                this.correct.clear(index);
                if (!this.deferred.contains(pos)) {
                    this.work.add(this.byIndex[index]);
                }
                this.finalCheckIndex = 0;
            }
        }
        if (this.pending != null && this.pending.target.pos.equals((Object)pos)) {
            this.pending.observed = state;
        }
    }

    public void serverAcknowledged(int sequence) {
        this.unconfirmed.entrySet().removeIf(entry -> (Integer)entry.getValue() <= sequence);
        if (this.pending != null && sequence >= this.pending.sequence) {
            this.pending.acknowledged = true;
        }
    }

    public void positionCorrected() {
        if (this.isRunning()) {
            this.navigator.replan();
            this.prepared = null;
            this.reason = "Server corrected the position. Replanning...";
        }
    }

    private void finishPending(class_310 client) {
        boolean changed;
        Pending action = this.pending;
        if (!action.acknowledged && action.observed == null) {
            this.pauseWith("No server confirmation at " + AutoBuilderController.coordinates(action.target.pos) + ". Check the connection, then Resume.");
            return;
        }
        this.pending = null;
        class_2680 actual = action.observed == null ? client.field_1687.method_8320(action.target.pos) : action.observed;
        boolean bl = changed = action.acknowledged && !actual.equals((Object)action.before);
        if (action.observed != null && !action.observed.equals((Object)action.before)) {
            changed = true;
        }
        if (MaterialTracker.matches(action.target.state, actual) && changed) {
            this.markCorrect(action.target);
            this.failures.remove(action.target.pos);
            for (class_2338 pos : this.deferred) {
                Integer index = this.indices.get(pos);
                if (index == null || this.correct.get(index)) continue;
                this.work.add(this.byIndex[index]);
            }
            this.deferred.clear();
            this.current = null;
            this.noProgress = 0;
            this.cooldown = 2;
        } else if (changed && actual.method_26204() == action.target.state.method_26204() && (PlacementPlanner.canAdd(action.target.state, actual) || PlacementPlanner.needsConfiguration(action.target.state, actual))) {
            this.failures.remove(action.target.pos);
            this.cooldown = 2;
        } else {
            int attempts = this.failures.merge(action.target.pos, 1, Integer::sum);
            this.navigator.rejectCurrent(client);
            this.cooldown = 4;
            this.reason = "Server rejected placement at " + AutoBuilderController.coordinates(action.target.pos) + " (" + attempts + "/3). Replanning...";
            if (attempts >= 3) {
                this.pauseWith("Server rejected or changed the requested state at " + AutoBuilderController.coordinates(action.target.pos) + ". Check build permissions, supports and state compatibility, then Resume.");
            }
        }
    }

    private void markCorrect(Target target) {
        if (target.support) {
            this.supportBlocks.add(target.pos);
        } else {
            this.correct.set(target.index);
            this.work.remove(target);
        }
    }

    private void defer(String message) {
        this.lastFailure = message;
        if (this.current.support) {
            this.pauseWith(message);
            this.current = null;
            return;
        }
        this.deferred.add(this.current.pos);
        this.work.remove(this.current);
        this.current = null;
        this.noProgress = 0;
        this.navigator.reset();
    }

    private void complete() {
        this.status = Status.COMPLETED;
        this.navigator.reset();
        this.restoreSlot();
        this.current = null;
        this.reason = "Complete: " + this.correct.cardinality() + " blocks confirmed." + (String)(this.supportBlocks.isEmpty() ? "" : " " + this.supportBlocks.size() + " temporary supports remain.");
        if (this.schematic.blocks().stream().anyMatch(block -> block.blockEntity() != null)) {
            this.reason = this.reason + " Stored block-entity data needs server support.";
        }
    }

    private static String coordinates(class_2338 pos) {
        return pos.method_10263() + ", " + pos.method_10264() + ", " + pos.method_10260();
    }

    private static int findSlot(class_310 client, class_1792 item) {
        for (int i = 0; i < 36; ++i) {
            if (!client.field_1724.method_31548().method_5438(i).method_31574(item)) continue;
            return i;
        }
        return -1;
    }

    private static class_2338 secondaryPosition(Target target) {
        if ((target.state.method_26204() instanceof class_2323 || target.state.method_26204() instanceof class_2320) && target.state.method_11654((class_2769)class_2741.field_12533) == class_2756.field_12607) {
            return target.pos.method_10084();
        }
        if (target.state.method_26204() instanceof class_2244 && target.state.method_11654((class_2769)class_2244.field_9967) == class_2742.field_12557) {
            return target.pos.method_10093((class_2350)target.state.method_11654((class_2769)class_2244.field_11177));
        }
        return null;
    }

    private static boolean shouldSneak(class_310 client, Target target, PlacementPlanner.Plan plan) {
        return !plan.configure() && client.field_1687.method_8320(target.pos).method_26204() != target.state.method_26204();
    }

    private static String manualStateReason(class_2680 desired, class_2680 actual) {
        if (desired.method_28498((class_2769)class_2741.field_12508) && ((Boolean)desired.method_11654((class_2769)class_2741.field_12508)).booleanValue() && (desired.method_26204() != actual.method_26204() || !((Boolean)actual.method_11654((class_2769)class_2741.field_12508)).booleanValue())) {
            return "Waterlogged blocks require water placement";
        }
        for (class_2769 property : desired.method_28501()) {
            Integer age;
            Comparable comparable;
            if (!property.method_11899().equals("age") && !property.method_11899().equals("stage") || !((comparable = desired.method_11654(property)) instanceof Integer) || (age = (Integer)comparable) <= 0) continue;
            return "This grown block state requires growth or server support";
        }
        if (desired.method_26204() instanceof class_5544 && ((Boolean)desired.method_11654((class_2769)class_2741.field_12548)).booleanValue()) {
            return "Lit candles require ignition";
        }
        if (desired.method_26204() instanceof class_2397 && !((Boolean)desired.method_11654((class_2769)class_2741.field_12514)).booleanValue()) {
            return "Natural leaf persistence requires server state support";
        }
        return null;
    }

    private static boolean hasNeighborSupport(class_310 client, class_2338 pos) {
        class_2680 actual = client.field_1687.method_8320(pos);
        if (!actual.method_26215()) {
            return true;
        }
        for (class_2350 direction : class_2350.values()) {
            class_2680 state;
            class_2338 neighbor = pos.method_10093(direction);
            if (!MaterialTracker.isLoaded(client.field_1687, neighbor) || (state = client.field_1687.method_8320(neighbor)).method_45474() || state.method_26220((class_1922)client.field_1687, neighbor).method_1110()) continue;
            return true;
        }
        return false;
    }

    private Target necessarySupport(class_310 client, Target target) {
        class_2338 below = target.pos.method_10074();
        if (this.indices.containsKey(below)) {
            return null;
        }
        class_1792 material = null;
        for (class_1792 candidate : List.of(class_1802.field_8831, class_1802.field_20412, class_1802.field_20391, class_1802.field_8328)) {
            if (AutoBuilderController.findSlot(client, candidate) < 0) continue;
            material = candidate;
            break;
        }
        if (!(material instanceof class_1747)) {
            return null;
        }
        class_1747 item = (class_1747)material;
        class_2338 base = below;
        int depth = 0;
        while (depth < 12) {
            if (!MaterialTracker.isLoaded(client.field_1687, base) || this.indices.containsKey(base) || !client.field_1687.method_8320(base).method_45474()) {
                return null;
            }
            class_2338 foundation = base.method_10074();
            if (!MaterialTracker.isLoaded(client.field_1687, foundation)) {
                return null;
            }
            if (client.field_1687.method_8320(foundation).method_26234((class_1922)client.field_1687, foundation)) {
                return new Target(base, item.method_7711().method_9564(), -1, true);
            }
            ++depth;
            base = base.method_10074();
        }
        return null;
    }

    private Target lateralSupport(class_310 client, Target target) {
        boolean topStair;
        boolean topSlab = target.state.method_26204() instanceof class_2482 && target.state.method_11654((class_2769)class_2482.field_11501) == class_2771.field_12679;
        boolean bl = topStair = target.state.method_26204() instanceof class_2510 && target.state.method_11654((class_2769)class_2510.field_11572) == class_2760.field_12619;
        if (target.support || !topSlab && !topStair) {
            return null;
        }
        ArrayList directions = new ArrayList();
        if (topStair) {
            Iterator facing = (class_2350)target.state.method_11654((class_2769)class_2510.field_11571);
            directions.add(facing);
            directions.add(facing.method_10170());
            directions.add(facing.method_10160());
        } else {
            for (class_2350 class_23502 : class_2350.class_2353.field_11062) {
                directions.add(class_23502);
            }
            directions.sort(Comparator.comparingDouble(direction -> -client.field_1724.method_73189().method_1025(class_243.method_24953((class_2382)target.pos.method_10093(direction)))));
        }
        for (class_2350 class_23503 : directions) {
            class_2338 neighbor = target.pos.method_10093(class_23503);
            if (!MaterialTracker.isLoaded(client.field_1687, neighbor)) continue;
            class_2680 class_26802 = client.field_1687.method_8320(neighbor);
            class_265 shape = class_26802.method_26220((class_1922)client.field_1687, neighbor);
            if (class_26802.method_45474() || shape.method_1110() || !(shape.method_1107().field_1325 > 0.65)) continue;
            return null;
        }
        class_1792 material = null;
        for (class_1792 candidate : List.of(class_1802.field_8831, class_1802.field_20412, class_1802.field_20391, class_1802.field_8328)) {
            if (AutoBuilderController.findSlot(client, candidate) < 0) continue;
            material = candidate;
            break;
        }
        if (!(material instanceof class_1747)) {
            return null;
        }
        class_1747 class_17472 = (class_1747)material;
        for (class_2350 class_23504 : directions) {
            class_2338 neighbor = target.pos.method_10093(class_23504);
            if (this.indices.containsKey(neighbor) || !MaterialTracker.isLoaded(client.field_1687, neighbor) || !MaterialTracker.isLoaded(client.field_1687, neighbor.method_10074()) || !client.field_1687.method_8320(neighbor).method_45474() || !client.field_1687.method_8320(neighbor.method_10074()).method_26234((class_1922)client.field_1687, neighbor.method_10074())) continue;
            return new Target(neighbor, class_17472.method_7711().method_9564(), -1, true);
        }
        return null;
    }

    private Target accessSupport(class_310 client, Target target) {
        class_2338 step;
        if (target.support || (double)target.pos.method_10264() - client.field_1724.method_23318() < 1.6) {
            return null;
        }
        class_1792 material = null;
        for (class_1792 candidate : List.of(class_1802.field_8831, class_1802.field_20412, class_1802.field_20391, class_1802.field_8328)) {
            if (AutoBuilderController.findSlot(client, candidate) < 0) continue;
            material = candidate;
            break;
        }
        if (!(material instanceof class_1747)) {
            return null;
        }
        class_1747 item = (class_1747)material;
        Target nearest = null;
        double distance = Double.POSITIVE_INFINITY;
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            step = target.pos.method_10087(2).method_10093(direction);
            if (!MaterialTracker.isLoaded(client.field_1687, step) || !client.field_1687.method_8320(step).method_26234((class_1922)client.field_1687, step)) continue;
            return null;
        }
        for (class_2350 direction : class_2350.class_2353.field_11062) {
            double candidate;
            step = target.pos.method_10087(2).method_10093(direction);
            if (this.indices.containsKey(step) || !MaterialTracker.isLoaded(client.field_1687, step) || !client.field_1687.method_8320(step).method_45474() || !client.field_1687.method_8320(step.method_10074()).method_26234((class_1922)client.field_1687, step.method_10074()) || !((candidate = client.field_1724.method_73189().method_1025(class_243.method_24953((class_2382)step))) < distance)) continue;
            distance = candidate;
            nearest = new Target(step, item.method_7711().method_9564(), -1, true);
        }
        return nearest;
    }

    public void getMaterials(class_310 client) {
        if (this.schematic == null || client.field_1724 == null || client.field_1687 == null || client.field_1761 == null) {
            return;
        }
        if (!client.field_1724.method_31549().field_7477 || !client.field_1761.method_2920().method_8386()) {
            this.reason = "Get Materials requires Creative access.";
            return;
        }
        if (client.field_1724.field_7512 != client.field_1724.field_7498) {
            this.reason = "Close the container before getting materials.";
            return;
        }
        MaterialTracker.Snapshot snapshot = MaterialTracker.snapshot(client, this.schematic, this.transform);
        int added = 0;
        int omitted = 0;
        for (MaterialTracker.Row row : snapshot.rows()) {
            if (row.item() == class_1802.field_8162) continue;
            int need = Math.max(0, row.remaining() - row.hotbar() - row.inventory());
            for (int slot = 0; slot < 36 && need > 0; ++slot) {
                class_1799 existing = client.field_1724.method_31548().method_5438(slot);
                if (!existing.method_7960() && !existing.method_31574(row.item())) continue;
                int room = row.item().method_7854().method_7914() - (existing.method_7960() ? 0 : existing.method_7947());
                if (room <= 0) continue;
                int count = Math.min(room, need);
                class_1799 stack = existing.method_7960() ? new class_1799((class_1935)row.item(), count) : existing.method_46651(existing.method_7947() + count);
                client.field_1724.method_31548().method_5447(slot, stack);
                client.field_1761.method_2909(stack, slot < 9 ? slot + 36 : slot);
                need -= count;
                added += count;
            }
            omitted += need;
        }
        this.reason = "Added " + added + " items." + (String)(omitted > 0 ? " Inventory full: " + omitted + " items still missing." : "");
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Status {
        IDLE,
        READY,
        RUNNING,
        PAUSED,
        COMPLETED;

    }

    @Environment(value=EnvType.CLIENT)
    private record Target(class_2338 pos, class_2680 state, int index, boolean support) {
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Pending {
        final Target target;
        final class_2680 before;
        final class_2680 predicted;
        final int sentTick;
        final int sequence;
        boolean acknowledged;
        class_2680 observed;

        Pending(Target target, class_2680 before, class_2680 predicted, int sentTick, int sequence) {
            this.target = target;
            this.before = before;
            this.predicted = predicted;
            this.sentTick = sentTick;
            this.sequence = sequence;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Prepared(Target target, PlacementPlanner.Plan plan, int readyTick) {
    }
}

