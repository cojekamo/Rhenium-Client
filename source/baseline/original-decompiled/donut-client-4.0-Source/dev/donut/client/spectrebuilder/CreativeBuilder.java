/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1713
 *  net.minecraft.class_1747
 *  net.minecraft.class_1750
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2244
 *  net.minecraft.class_2246
 *  net.minecraft.class_2312
 *  net.minecraft.class_2320
 *  net.minecraft.class_2323
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_2374
 *  net.minecraft.class_2377
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2457
 *  net.minecraft.class_2462
 *  net.minecraft.class_2470
 *  net.minecraft.class_2665
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_4538
 *  net.minecraft.class_5321
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package dev.donut.client.spectrebuilder;

import dev.donut.client.freecam.FreecamController;
import dev.donut.client.spectrebuilder.BuilderMaterials;
import dev.donut.client.spectrebuilder.GroundNavigator;
import dev.donut.client.spectrebuilder.Schematic;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2312;
import net.minecraft.class_2320;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_2377;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2457;
import net.minecraft.class_2462;
import net.minecraft.class_2470;
import net.minecraft.class_2665;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4538;
import net.minecraft.class_5321;
import net.minecraft.class_638;
import net.minecraft.class_746;

@Environment(value=EnvType.CLIENT)
public final class CreativeBuilder {
    public static final CreativeBuilder INSTANCE = new CreativeBuilder();
    private final GroundNavigator navigator = new GroundNavigator();
    private class_2680 observed;
    private int cooldown;
    private int poseStable;
    private Approach approach;
    private List<Step> steps = List.of();
    private Map<class_2338, class_2680> expected = Map.of();
    private class_638 world;
    private int index;
    private int wait;
    private int age;
    private int settle;
    private int oldSlot;
    private int travelStage;
    private int attempts;
    private boolean running;
    private boolean paused;
    private boolean oldFlying;
    private CompletableFuture<class_2680> confirmed;
    private String status = "Ready. Creative single-player construction.";

    public boolean running() {
        return this.running;
    }

    public boolean paused() {
        return this.paused;
    }

    public String status() {
        return this.status;
    }

    public int completed() {
        return this.index;
    }

    public int total() {
        return this.steps.size();
    }

    public String diagnostic() {
        class_746 p = class_310.method_1551().field_1724;
        return "target=" + String.valueOf(this.index < this.steps.size() ? this.steps.get((int)this.index).pos : "done") + " stage=" + this.travelStage + " age=" + this.age + " attempts=" + this.attempts + " stable=" + this.poseStable + " yaw=" + p.method_36454() + " pitch=" + p.method_36455() + " observed=" + String.valueOf(this.observed) + " approach=" + String.valueOf(this.approach == null ? "none" : this.approach.position) + " " + this.navigator.diagnostic();
    }

    public void pause() {
        if (this.running) {
            this.paused = !this.paused;
            class_310.method_1551().field_1724.method_18799(class_243.field_1353);
        }
    }

    public void stop() {
        this.finish("Stopped. Placed blocks remain in the world.");
    }

    private void finish(String message) {
        class_310 mc = class_310.method_1551();
        GroundNavigator.release(mc);
        this.running = false;
        this.paused = false;
        this.status = message;
        if (mc.field_1724 != null) {
            mc.field_1724.method_18799(class_243.field_1353);
            mc.field_1724.method_31548().method_61496(this.oldSlot);
            mc.field_1724.method_31549().field_7479 = this.oldFlying;
            mc.field_1724.method_7355();
            mc.field_1690.field_1832.method_23481(false);
            mc.field_1690.field_1903.method_23481(false);
        }
    }

    public void start(List<Schematic.Block> blocks, Schematic.Pos origin, int rotation) {
        class_310 mc = class_310.method_1551();
        if (this.running) {
            throw new IllegalStateException("A build is already running");
        }
        if (mc.field_1724 == null || mc.field_1687 == null || mc.method_1576() == null || !mc.field_1724.method_31549().field_7477) {
            throw new IllegalStateException("This executor requires creative single-player");
        }
        ArrayList<Step> planned = new ArrayList<Step>();
        LinkedHashMap<class_2338, class_2680> targets = new LinkedHashMap<class_2338, class_2680>();
        class_2470 turn = class_2470.values()[Math.floorMod(rotation, 4)];
        for (Schematic.Block block : blocks) {
            class_1792 item;
            Schematic.Pos p = block.pos().rotate(rotation).add(origin);
            class_2338 pos = new class_2338(p.x(), p.y(), p.z());
            class_2680 state = BuilderMaterials.state(block.state()).method_26186(turn);
            if (!mc.field_1687.method_22340(pos) || !mc.field_1687.method_8621().method_11952(pos) || mc.field_1687.method_31606(pos)) {
                throw new IllegalArgumentException("Build position is outside loaded, buildable terrain: " + String.valueOf(pos));
            }
            targets.put(pos, state);
            if (state.method_27852(class_2246.field_10382) || state.method_27852(class_2246.field_10164)) {
                if ((Integer)state.method_11654((class_2769)class_2741.field_12538) != 0) {
                    throw new IllegalArgumentException("Flowing fluid cells must be produced by sources: " + String.valueOf(pos));
                }
                planned.add(new Step(pos, state, state.method_27852(class_2246.field_10382) ? class_1802.field_8705 : class_1802.field_8187, true));
                continue;
            }
            if (state.method_26204() instanceof class_2323 || state.method_26204() instanceof class_2244 || state.method_26204() instanceof class_2320 || state.method_27852(class_2246.field_10379) || state.method_27852(class_2246.field_10008)) {
                throw new IllegalArgumentException("Unsupported multi-block placement: " + String.valueOf(state));
            }
            class_1792 class_17922 = item = state.method_27852(class_2246.field_10091) ? class_1802.field_8725 : state.method_26204().method_8389();
            if (!(item instanceof class_1747)) {
                throw new IllegalArgumentException("No supported placement item for " + String.valueOf(state));
            }
            boolean wet = state.method_28498((class_2769)class_2741.field_12508) && (Boolean)state.method_11654((class_2769)class_2741.field_12508) != false;
            planned.add(new Step(pos, wet ? (class_2680)state.method_11657((class_2769)class_2741.field_12508, (Comparable)Boolean.valueOf(false)) : state, item, false));
            if (!wet) continue;
            planned.add(new Step(pos, state, class_1802.field_8705, true));
        }
        if (planned.isEmpty()) {
            throw new IllegalArgumentException("Schematic has no blocks");
        }
        for (Map.Entry entry : targets.entrySet()) {
            class_2680 actual = mc.field_1687.method_8320((class_2338)entry.getKey());
            if (actual.method_26215() || actual.equals(entry.getValue())) continue;
            throw new IllegalArgumentException("Occupied build cell at " + String.valueOf(entry.getKey()) + ": " + String.valueOf(actual));
        }
        for (Step step : planned) {
            if (CreativeBuilder.hasItem(step.item)) continue;
            throw new IllegalArgumentException("Missing inventory item: " + String.valueOf(step.item));
        }
        planned.sort(Comparator.comparingInt(s -> s.fluid ? 3 : (s.state.method_26204() instanceof class_2457 || s.state.method_26204() instanceof class_2312 ? 2 : (s.state.method_26204() instanceof class_2377 || s.state.method_26204() instanceof class_2665 ? 1 : 0))).thenComparingInt(s -> s.pos.method_10264()).thenComparingInt(s -> s.pos.method_10260()).thenComparingInt(s -> (s.pos.method_10260() & 1) == 0 ? s.pos.method_10263() : -s.pos.method_10263()));
        this.steps = List.copyOf(planned);
        this.expected = Map.copyOf(targets);
        this.world = mc.field_1687;
        this.attempts = 0;
        this.travelStage = 0;
        this.settle = 0;
        this.age = 0;
        this.wait = 0;
        this.index = 0;
        this.approach = null;
        this.confirmed = null;
        this.oldSlot = mc.field_1724.method_31548().method_67532();
        this.oldFlying = mc.field_1724.method_31549().field_7479;
        mc.field_1724.method_31549().field_7479 = false;
        mc.field_1724.method_7355();
        this.observed = null;
        this.cooldown = 0;
        this.running = true;
        this.paused = false;
        this.status = "Building 0 / " + this.steps.size();
        mc.method_1507(null);
    }

    private static boolean hasItem(class_1792 item) {
        class_1661 inv = class_310.method_1551().field_1724.method_31548();
        for (int i = 0; i < 36; ++i) {
            if (!inv.method_5438(i).method_31574(item)) continue;
            return true;
        }
        return false;
    }

    private boolean select(class_1792 item) {
        class_310 mc = class_310.method_1551();
        class_1661 inv = mc.field_1724.method_31548();
        if (inv.method_7391().method_31574(item)) {
            return true;
        }
        for (int i = 0; i < 36; ++i) {
            if (!inv.method_5438(i).method_31574(item)) continue;
            if (i < 9) {
                inv.method_61496(i);
            } else {
                mc.field_1761.method_2906(mc.field_1724.field_7498.field_7763, i, inv.method_67532(), class_1713.field_7791, (class_1657)mc.field_1724);
            }
            this.wait = 3;
            return false;
        }
        throw new IllegalStateException("Inventory no longer contains " + String.valueOf(item));
    }

    private static boolean configured(class_2680 wanted, class_2680 actual) {
        if (wanted.method_26204() != actual.method_26204()) {
            return false;
        }
        for (class_2769 property : wanted.method_28501()) {
            String name = property.method_11899();
            if (Set.of("powered", "power", "locked", "extended", "enabled", "delay").contains(name) || wanted.method_26204() instanceof class_2457 && Set.of("north", "south", "east", "west").contains(name) || wanted.method_11654(property).equals(actual.method_11654(property))) continue;
            return false;
        }
        return true;
    }

    public void tick(class_310 mc) {
        if (!this.running) {
            return;
        }
        if (mc.field_1687 != this.world || mc.field_1724 == null || mc.method_1576() == null || !mc.field_1724.method_31549().field_7477) {
            this.finish("Stopped: world or game mode changed");
            return;
        }
        if (FreecamController.enabled() || !mc.field_1724.method_5805() || mc.field_1724.method_5765()) {
            this.finish("Stopped: player unavailable, riding or Freecam active");
            return;
        }
        if (this.paused || mc.field_1755 != null || mc.method_1493()) {
            GroundNavigator.release(mc);
            return;
        }
        try {
            boolean interactive;
            class_2680 actual;
            if (this.cooldown > 0) {
                --this.cooldown;
            }
            if (++this.age > 1500) {
                throw new IllegalStateException("No progress: build needs a clear walking route or scaffolding");
            }
            if (this.wait-- > 0) {
                return;
            }
            if (this.index == this.steps.size()) {
                GroundNavigator.release(mc);
                if (++this.settle < 60) {
                    return;
                }
                ArrayList<CallSite> errors = new ArrayList<CallSite>();
                for (Map.Entry<class_2338, class_2680> e : this.expected.entrySet()) {
                    if (this.world.method_8320(e.getKey()).equals((Object)e.getValue())) continue;
                    errors.add((CallSite)((Object)(String.valueOf(e.getKey()) + " expected " + String.valueOf(e.getValue()) + "; got " + String.valueOf(this.world.method_8320(e.getKey())))));
                }
                this.finish(errors.isEmpty() ? "Complete: verified " + this.expected.size() + " exact block states." : "Verification failed (" + errors.size() + " cells): " + (String)errors.getFirst());
                return;
            }
            Step step = this.steps.get(this.index);
            if (this.observed == null) {
                GroundNavigator.release(mc);
                if (this.confirmed == null) {
                    class_5321 dimension = this.world.method_27983();
                    this.confirmed = mc.method_1576().method_5385(() -> mc.method_1576().method_3847(dimension).method_8320(step.pos));
                    return;
                }
                if (!this.confirmed.isDone()) {
                    return;
                }
                this.observed = this.confirmed.join();
                this.confirmed = null;
            }
            if ((actual = this.observed).equals((Object)step.state)) {
                this.advance();
                return;
            }
            if (actual.method_26215() && !this.world.method_8320(step.pos).method_26215() && this.attempts > 0) {
                this.observed = null;
                this.wait = 2;
                return;
            }
            if (!this.select(step.item)) {
                return;
            }
            if (this.approach == null) {
                if (!mc.field_1724.method_24828()) {
                    return;
                }
                this.approach = this.findApproach(mc, step);
                if (this.approach == null) {
                    throw new IllegalStateException("No visible walking approach for " + String.valueOf(step.state) + " at " + String.valueOf(step.pos) + ". Add access/scaffolding.");
                }
                this.navigator.follow(this.approach.route);
                this.travelStage = 1;
                this.poseStable = 0;
            }
            if (this.travelStage == 1) {
                if (this.navigator.tick(mc)) {
                    this.travelStage = 2;
                }
                return;
            }
            GroundNavigator.release(mc);
            if (!GroundNavigator.stopped(mc)) {
                this.poseStable = 0;
                return;
            }
            if (CreativeBuilder.configured(step.state, actual) && !step.fluid) {
                if (step.state.method_26204() instanceof class_2462 && actual.method_11654((class_2769)class_2741.field_12494) != step.state.method_11654((class_2769)class_2741.field_12494)) {
                    mc.field_1690.field_1832.method_23481(false);
                    if (!CreativeBuilder.lookAt(mc, class_243.method_24955((class_2382)step.pos).method_1031(0.0, 0.1, 0.0)) || this.cooldown > 0) {
                        return;
                    }
                    class_3965 hit = CreativeBuilder.trace(mc);
                    if (!hit.method_17777().equals((Object)step.pos)) {
                        throw new IllegalStateException("Repeater is obstructed");
                    }
                    mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
                    this.observed = null;
                    this.cooldown = 5;
                    this.wait = 3;
                    return;
                }
                this.advance();
                return;
            }
            if (!(actual.method_26215() || step.fluid && step.state.method_26204() == actual.method_26204())) {
                throw new IllegalStateException("Unexpected block at " + String.valueOf(step.pos) + ": " + String.valueOf(actual));
            }
            if (mc.field_1724.method_5829().method_994(new class_238(step.pos).method_1014(0.08))) {
                this.approach = null;
                this.travelStage = 0;
                return;
            }
            if (!mc.field_1724.method_24828() || this.cooldown > 0 || !CreativeBuilder.lookAt(mc, this.approach.aim.hit.method_17784())) {
                this.poseStable = 0;
                return;
            }
            class_3965 visible = CreativeBuilder.trace(mc);
            if (visible.method_17783() != class_239.class_240.field_1332 || !visible.method_17777().equals((Object)this.approach.aim.hit.method_17777()) || visible.method_17780() != this.approach.aim.hit.method_17780()) {
                this.approach = null;
                return;
            }
            if (!step.fluid) {
                class_1750 context = new class_1750((class_1657)mc.field_1724, class_1268.field_5808, mc.field_1724.method_6047(), visible);
                class_2680 prediction = ((class_1747)step.item).method_7711().method_9605(context);
                if (!context.method_8037().equals((Object)step.pos) || prediction == null || !CreativeBuilder.configured(step.state, prediction)) {
                    this.approach = null;
                    return;
                }
            }
            if ((interactive = this.world.method_8320(visible.method_17777()).method_31709()) && !mc.field_1724.method_5715()) {
                mc.field_1690.field_1832.method_23481(true);
                this.poseStable = 0;
                this.wait = 2;
                return;
            }
            boolean directional = step.state.method_28501().stream().anyMatch(p -> Set.of("facing", "axis", "half", "face").contains(p.method_11899()));
            if (directional && ++this.poseStable < 3) {
                return;
            }
            if (++this.attempts > 5) {
                throw new IllegalStateException("Server rejected five placement attempts at " + String.valueOf(step.pos));
            }
            if (step.fluid) {
                mc.field_1761.method_2919((class_1657)mc.field_1724, class_1268.field_5808);
            } else {
                mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, visible);
            }
            mc.field_1724.method_6104(class_1268.field_5808);
            this.observed = null;
            this.cooldown = 5;
            this.wait = 3;
        }
        catch (Exception ex) {
            this.finish("Stopped: " + ex.getMessage());
        }
    }

    private void advance() {
        ++this.index;
        this.attempts = 0;
        this.travelStage = 0;
        this.age = 0;
        this.approach = null;
        this.observed = null;
        class_310.method_1551().field_1690.field_1832.method_23481(false);
        this.status = "Building " + this.index + " / " + this.steps.size();
    }

    private static boolean lookAt(class_310 mc, class_243 point) {
        class_243 d = point.method_1020(mc.field_1724.method_33571());
        return CreativeBuilder.turn(mc, (float)Math.toDegrees(Math.atan2(-d.field_1352, d.field_1350)), (float)(-Math.toDegrees(Math.atan2(d.field_1351, Math.hypot(d.field_1352, d.field_1350)))));
    }

    private static boolean turn(class_310 mc, float yaw, float pitch) {
        float dy = class_3532.method_15393((float)(yaw - mc.field_1724.method_36454()));
        float dp = pitch - mc.field_1724.method_36455();
        mc.field_1724.method_36456(mc.field_1724.method_36454() + class_3532.method_15363((float)(dy * 0.45f), (float)-12.0f, (float)12.0f));
        mc.field_1724.method_36457(mc.field_1724.method_36455() + class_3532.method_15363((float)(dp * 0.45f), (float)-10.0f, (float)10.0f));
        return Math.abs(dy) < 0.7f && Math.abs(dp) < 0.7f;
    }

    private static class_3965 trace(class_310 mc) {
        class_243 eye = mc.field_1724.method_33571();
        return mc.field_1687.method_17742(new class_3959(eye, eye.method_1019(mc.field_1724.method_5720().method_1021(mc.field_1724.method_55754())), class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)mc.field_1724));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Approach findApproach(class_310 mc, Step step) {
        class_243 original = mc.field_1724.method_73189();
        float yaw = mc.field_1724.method_36454();
        float pitch = mc.field_1724.method_36455();
        int clear = 0;
        int visibleCount = 0;
        int predictedCount = 0;
        ArrayList<class_243> candidates = new ArrayList<class_243>();
        if (mc.field_1724.method_24828()) {
            candidates.add(original);
        }
        for (int x = -4; x <= 4; ++x) {
            for (int z = -4; z <= 4; ++z) {
                for (int y = -3; y <= 4; ++y) {
                    class_2338 feet = step.pos.method_10069(x, y, z);
                    if (!GroundNavigator.standable(mc, feet)) continue;
                    candidates.add(class_243.method_24955((class_2382)feet));
                }
            }
        }
        candidates.sort(Comparator.comparingDouble(v -> v.method_1025(original)));
        try {
            for (class_243 position : candidates) {
                class_238 body = mc.field_1724.method_5829().method_997(position.method_1020(original));
                if (body.method_994(new class_238(step.pos).method_1014(0.18)) || !this.world.method_8587((class_1297)mc.field_1724, body)) continue;
                ++clear;
                mc.field_1724.method_33574(position);
                for (class_2350 face : class_2350.values()) {
                    class_2338 support = step.pos.method_10093(face.method_10153());
                    if (step.fluid && step.state.method_28498((class_2769)class_2741.field_12508)) {
                        support = step.pos;
                    }
                    if (this.world.method_8320(support).method_26215()) continue;
                    for (double fraction : new double[]{0.5, 0.25, 0.75}) {
                        class_243 hit = class_243.method_24953((class_2382)support).method_1031((double)face.method_10148() * 0.5, (double)face.method_10164() * 0.5, (double)face.method_10165() * 0.5);
                        if (face.method_10166() != class_2350.class_2351.field_11052) {
                            hit = new class_243(hit.field_1352, (double)support.method_10264() + fraction, hit.field_1350);
                        }
                        class_243 delta = hit.method_1020(mc.field_1724.method_33571());
                        float y = (float)Math.toDegrees(Math.atan2(-delta.field_1352, delta.field_1350));
                        float p = (float)(-Math.toDegrees(Math.atan2(delta.field_1351, Math.hypot(delta.field_1352, delta.field_1350))));
                        mc.field_1724.method_36456(y);
                        mc.field_1724.method_36457(p);
                        class_3965 visible = CreativeBuilder.trace(mc);
                        if (visible.method_17783() != class_239.class_240.field_1332 || !visible.method_17777().equals((Object)support) || visible.method_17780() != face) continue;
                        ++visibleCount;
                        if (step.fluid) {
                            Approach approach;
                            mc.field_1724.method_33574(original);
                            List<class_2338> route = GroundNavigator.path(mc, class_2338.method_49638((class_2374)position));
                            mc.field_1724.method_33574(position);
                            if (position.equals((Object)original)) {
                                approach = new Approach(position, new Aim(visible, y, p), List.of());
                                return approach;
                            }
                            if (route.isEmpty()) continue;
                            approach = new Approach(position, new Aim(visible, y, p), route);
                            return approach;
                        }
                        class_1750 context = new class_1750((class_1657)mc.field_1724, class_1268.field_5808, mc.field_1724.method_6047(), visible);
                        class_2680 predicted = ((class_1747)step.item).method_7711().method_9605(context);
                        if (!context.method_8037().equals((Object)step.pos) || predicted == null || !CreativeBuilder.configured(step.state, predicted) || !predicted.method_26184((class_4538)this.world, step.pos)) continue;
                        boolean robust = true;
                        for (float[] jitter : new float[][]{{-3.0f, 0.0f}, {3.0f, 0.0f}, {0.0f, -3.0f}, {0.0f, 3.0f}}) {
                            mc.field_1724.method_36456(y + jitter[0]);
                            mc.field_1724.method_36457(p + jitter[1]);
                            class_3965 ray = CreativeBuilder.trace(mc);
                            if (ray.method_17783() != class_239.class_240.field_1332 || !ray.method_17777().equals((Object)support) || ray.method_17780() != face) {
                                robust = false;
                                break;
                            }
                            class_2680 check = ((class_1747)step.item).method_7711().method_9605(context);
                            if (check != null && CreativeBuilder.configured(step.state, check)) continue;
                            robust = false;
                            break;
                        }
                        mc.field_1724.method_36456(y);
                        mc.field_1724.method_36457(p);
                        if (!robust) continue;
                        ++predictedCount;
                        mc.field_1724.method_33574(original);
                        List<class_2338> route = GroundNavigator.path(mc, class_2338.method_49638((class_2374)position));
                        mc.field_1724.method_33574(position);
                        if (position.equals((Object)original)) {
                            Approach approach = new Approach(position, new Aim(visible, y, p), List.of());
                            return approach;
                        }
                        if (route.isEmpty()) continue;
                        Approach approach = new Approach(position, new Aim(visible, y, p), route);
                        return approach;
                    }
                }
                mc.field_1724.method_33574(original);
            }
            if (Boolean.getBoolean("spectre.smoke")) {
                System.out.println("BUILDER_APPROACH: feet=" + String.valueOf(original) + " target=" + String.valueOf(step.pos) + " candidates=" + candidates.size() + " clear=" + clear + " visible=" + visibleCount + " predicted=" + predictedCount + " startStandable=" + GroundNavigator.standable(mc, class_2338.method_49638((class_2374)original)));
            }
            Iterator iterator = null;
            return iterator;
        }
        finally {
            mc.field_1724.method_33574(original);
            mc.field_1724.method_36456(yaw);
            mc.field_1724.method_36457(pitch);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Step(class_2338 pos, class_2680 state, class_1792 item, boolean fluid) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Approach(class_243 position, Aim aim, List<class_2338> route) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Aim(class_3965 hit, float yaw, float pitch) {
    }
}

