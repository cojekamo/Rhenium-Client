/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_12206
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1269$class_9860
 *  net.minecraft.class_1269$class_9861
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1675
 *  net.minecraft.class_1747
 *  net.minecraft.class_1750
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_4969
 *  net.minecraft.class_638
 *  net.minecraft.class_640
 *  net.minecraft.class_7202
 *  net.minecraft.class_746
 */
package dev.donut.client.combat;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.combat.AnchorGuard;
import dev.donut.client.config.AnchorMacroSettings;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.freecam.FreecamController;
import dev.donut.client.mixin.BuilderClientLevelAccessor;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12206;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1675;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_4969;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_7202;
import net.minecraft.class_746;

@Environment(value=EnvType.CLIENT)
public final class AnchorMacroController {
    private static AnchorMacroController instance;
    private final ClientConfig config;
    private class_746 player;
    private class_638 level;
    private Step step = Step.IDLE;
    private class_2338 anchor;
    private long tick;
    private long readyAt;
    private long lastUse = -1L;
    private int previousSlot = -1;
    private int ownedSlot = -1;
    private int cycles;
    private boolean fastRefill;
    private boolean totemBusy;
    private boolean pendingRestore;
    private AnchorGuard.Spot guard;
    private class_2248 guardBlock;
    private Look savedLook;
    private Look guardLook;
    private Pending pending;

    public AnchorMacroController(ClientConfig config) {
        this.config = config;
        instance = this;
    }

    public static boolean consumeUse(class_310 client) {
        return instance != null && instance.request(client);
    }

    public boolean ownsInteraction() {
        return this.step != Step.IDLE || this.lastUse == this.tick;
    }

    private boolean request(class_310 client) {
        class_2338 target;
        boolean glowstone;
        class_3965 hit;
        class_746 user = client.field_1724;
        if (!this.config.anchorMacro.enabled || this.config.crystalAura.friendNearby(client) || this.totemBusy || !AnchorMacroController.canAct(client, user)) {
            return false;
        }
        if (this.step != Step.IDLE) {
            return true;
        }
        class_239 class_2392 = client.field_1765;
        if (!(class_2392 instanceof class_3965) || (hit = (class_3965)class_2392).method_17783() != class_239.class_240.field_1332) {
            return false;
        }
        class_638 world = client.field_1687;
        class_1661 inventory = user.method_31548();
        class_2680 clicked = world.method_8320(hit.method_17777());
        boolean existing = clicked.method_27852(class_2246.field_23152);
        boolean bl = glowstone = AnchorMacroController.find(inventory, class_1802.field_8801) >= 0;
        if (existing ? AnchorMacroController.charge(clicked) == 0 && !glowstone : !user.method_6047().method_31574(class_1802.field_23141) || !glowstone) {
            return false;
        }
        class_2338 class_23382 = target = existing ? hit.method_17777() : AnchorMacroController.placementTarget(user, hit);
        if (target == null || !AnchorMacroController.canExplode(world, target)) {
            return false;
        }
        this.player = user;
        this.level = world;
        this.anchor = target.method_10062();
        this.previousSlot = inventory.method_67532();
        if (existing) {
            this.targetExisting(clicked);
        } else {
            this.schedule(Step.PLACE, 0);
        }
        client.field_1690.field_1904.method_23481(false);
        return true;
    }

    public void tick(class_310 client, boolean inventoryBusy) {
        ++this.tick;
        this.totemBusy = inventoryBusy;
        if (this.step == Step.IDLE) {
            return;
        }
        if (client.field_1724 != this.player || client.field_1687 != this.level || !this.player.method_5805()) {
            this.reset();
            return;
        }
        if (inventoryBusy) {
            this.restoreView();
            this.pendingRestore = true;
            return;
        }
        if (this.player.method_31548().method_67532() != this.expectedSlot()) {
            this.restoreView();
            this.reset();
            return;
        }
        if (this.pendingRestore || this.config.crystalAura.friendNearby(client) || !this.config.anchorMacro.enabled || !AnchorMacroController.canAct(client, this.player) || !AnchorMacroController.canExplode(this.level, this.anchor)) {
            this.stop();
            return;
        }
        for (int i = 0; i < 5 && this.step != Step.IDLE && this.tick >= this.readyAt; ++i) {
            Step previous = this.step;
            this.advance(client);
            if (this.step == previous || this.lastUse == this.tick) break;
        }
    }

    public void disconnect(class_310 client) {
        if (client.field_1724 == this.player && this.player != null) {
            this.stop();
        } else {
            this.reset();
        }
        this.totemBusy = false;
        this.config.anchorMacro.enabled = false;
    }

    private void advance(class_310 client) {
        AnchorMacroSettings settings = this.config.anchorMacro;
        class_1661 inventory = this.player.method_31548();
        switch (this.step.ordinal()) {
            case 1: {
                this.place(client);
                break;
            }
            case 2: {
                this.awaitBlock(Step.SELECT_CHARGE, settings.switchDelay);
                break;
            }
            case 3: {
                this.select(AnchorMacroController.find(inventory, class_1802.field_8801), Step.CHARGE, settings.chargeDelay);
                break;
            }
            case 4: {
                this.chargeAnchor(client);
                break;
            }
            case 5: {
                this.awaitBlock(this.afterCharge(), settings.switchDelay);
                break;
            }
            case 6: {
                this.selectGuard();
                break;
            }
            case 7: {
                this.placeGuard(client);
                break;
            }
            case 8: {
                this.awaitGuard();
                break;
            }
            case 9: {
                int anchorSlot = AnchorMacroController.find(inventory, class_1802.field_23141);
                this.fastRefill = this.cycles == 0 && settings.mode == AnchorMacroSettings.Mode.DOUBLE && settings.doubleAnchor && anchorSlot >= 0 && AnchorMacroController.find(inventory, class_1802.field_8801) >= 0;
                this.select(this.fastRefill ? anchorSlot : this.safetySlot(inventory), Step.DETONATE, settings.explodeDelay);
                break;
            }
            case 10: {
                this.detonate(client);
                break;
            }
            case 11: {
                if (this.confirmed()) {
                    this.pending = null;
                    if (settings.mode == AnchorMacroSettings.Mode.DOUBLE && this.cycles < 2) {
                        this.schedule(Step.NEXT_CYCLE, this.fastRefill ? 0 : this.delay(settings.cycleDelay));
                        break;
                    }
                    this.finish();
                    break;
                }
                if (this.tick < this.pending.deadline) break;
                this.finish();
                break;
            }
            case 12: {
                this.nextCycle();
                break;
            }
            case 13: {
                this.stop();
                break;
            }
        }
    }

    private void place(class_310 client) {
        class_3965 hit = AnchorMacroController.crosshair(this.player);
        if (hit == null || !this.player.method_6047().method_31574(class_1802.field_23141) || !this.anchor.equals((Object)AnchorMacroController.placementTarget(this.player, hit)) || AnchorMacroController.find(this.player.method_31548(), class_1802.field_8801) < 0) {
            this.finish();
            return;
        }
        this.use(client, hit, this.anchor, Step.WAIT_PLACE, class_2246.field_23152);
    }

    private void chargeAnchor(class_310 client) {
        class_3965 hit = this.anchorHit();
        if (hit == null) {
            this.finish();
        } else if (AnchorMacroController.charge(this.level.method_8320(this.anchor)) > 0) {
            this.schedule(this.afterCharge(), this.delay(this.config.anchorMacro.switchDelay));
        } else if (this.player.method_6047().method_31574(class_1802.field_8801)) {
            this.use(client, hit, this.anchor, Step.WAIT_CHARGE, class_2246.field_23152);
        } else {
            this.finish();
        }
    }

    private void detonate(class_310 client) {
        class_3965 hit = this.anchorHit();
        if (hit == null || AnchorMacroController.charge(this.level.method_8320(this.anchor)) == 0 || this.player.method_6047().method_31574(class_1802.field_8801)) {
            this.finish();
            return;
        }
        ++this.cycles;
        this.use(client, hit, this.anchor, Step.WAIT_CLEAR, null);
    }

    private void nextCycle() {
        class_2338 target;
        class_3965 hit = AnchorMacroController.crosshair(this.player);
        if (hit == null) {
            this.finish();
            return;
        }
        class_2680 aimed = this.level.method_8320(hit.method_17777());
        boolean existing = aimed.method_27852(class_2246.field_23152);
        class_2338 class_23382 = target = existing ? hit.method_17777() : AnchorMacroController.placementTarget(this.player, hit);
        if (target == null || !AnchorMacroController.canExplode(this.level, target)) {
            this.finish();
            return;
        }
        this.anchor = target.method_10062();
        if (existing) {
            this.targetExisting(aimed);
        } else {
            this.select(AnchorMacroController.find(this.player.method_31548(), class_1802.field_23141), Step.PLACE, this.config.anchorMacro.placeDelay);
        }
    }

    private void selectGuard() {
        int slot;
        class_3965 hit = this.anchorHit();
        if (hit == null) {
            this.finish();
            return;
        }
        this.guard = AnchorGuard.find(this.level, this.player, this.anchor, hit.method_17784());
        if (this.guard != null && this.guard.existing()) {
            this.finishGuard(true);
            return;
        }
        int n = slot = this.guard == null ? -1 : this.guardSlot(this.player.method_31548());
        if (slot < 0) {
            this.finishGuard(false);
            return;
        }
        this.guardBlock = ((class_1747)this.player.method_31548().method_5438(slot).method_7909()).method_7711();
        this.select(slot, Step.PLACE_GUARD, this.config.anchorMacro.placeDelay);
    }

    private void placeGuard(class_310 client) {
        class_1747 blockItem;
        if (this.guardLook == null) {
            if (this.anchorHit() == null) {
                this.finish();
                return;
            }
            this.savedLook = Look.of(this.player);
            this.guardLook = Look.toward(this.player, this.guard.aim());
            this.guardLook.apply(this.player);
            this.readyAt = this.tick + 1L;
            return;
        }
        if (!this.guardLook.matches(this.player)) {
            this.finish();
            return;
        }
        class_1792 held = this.player.method_6047().method_7909();
        class_3965 hit = AnchorGuard.currentHit(this.player, this.guard);
        if (hit == null || !(held instanceof class_1747) || (blockItem = (class_1747)held).method_7711() != this.guardBlock) {
            this.finishGuard(false);
            return;
        }
        this.use(client, hit, this.guard.position(), Step.WAIT_GUARD, this.guardBlock);
    }

    private void awaitGuard() {
        if (!this.guardLook.matches(this.player)) {
            this.finish();
        } else if (this.confirmed()) {
            this.finishGuard(true);
        } else if (this.tick >= this.pending.deadline) {
            this.finishGuard(false);
        }
    }

    private void finishGuard(boolean cover) {
        boolean lookedAway = this.savedLook != null;
        this.restoreView();
        this.guard = null;
        this.pending = null;
        if (cover || this.config.anchorMacro.ifUnguarded == AnchorMacroSettings.Unguarded.DETONATE) {
            this.schedule(Step.SELECT_DETONATE, lookedAway ? 1 : 0);
        } else {
            this.finish();
        }
    }

    private void restoreView() {
        if (this.savedLook != null && this.guardLook.matches(this.player)) {
            this.savedLook.apply(this.player);
        }
        this.guardLook = null;
        this.savedLook = null;
    }

    private void use(class_310 client, class_3965 hit, class_2338 target, Step waiting, class_2248 expected) {
        int sequence;
        class_1269.class_9860 success;
        class_7202 prediction = ((BuilderClientLevelAccessor)this.level).donut$predictionHandler();
        int before = prediction.method_41942();
        class_1269 result = client.field_1761.method_2896(this.player, class_1268.field_5808, hit);
        this.lastUse = this.tick;
        if (result instanceof class_1269.class_9860 && (success = (class_1269.class_9860)result).comp_2909() == class_1269.class_9861.field_52427) {
            this.player.method_6104(class_1268.field_5808);
        }
        if ((sequence = prediction.method_41942()) == before) {
            if (waiting == Step.WAIT_GUARD) {
                this.finishGuard(false);
            } else {
                this.finish();
            }
            return;
        }
        class_640 info = client.method_1562() == null ? null : client.method_1562().method_2871(this.player.method_5667());
        int latency = info == null ? 0 : info.method_2959();
        this.pending = new Pending(target.method_10062(), sequence, this.tick + (long)Math.clamp((long)(12 + latency / 25), 12, 40), expected);
        this.schedule(waiting, 1);
    }

    public static void blockUpdated(class_2338 pos, class_2680 state) {
        if (instance != null && AnchorMacroController.instance.pending != null && AnchorMacroController.instance.pending.position.equals((Object)pos)) {
            AnchorMacroController.instance.pending.reported = state;
        }
    }

    public static void acknowledged(int sequence) {
        if (instance != null && AnchorMacroController.instance.pending != null && sequence >= AnchorMacroController.instance.pending.sequence) {
            AnchorMacroController.instance.pending.acknowledged = true;
        }
    }

    private boolean confirmed() {
        class_2680 current = this.level.method_8320(this.pending.position);
        if (!this.expected(current)) {
            return false;
        }
        return this.pending.reported != null ? this.expected(this.pending.reported) : this.pending.acknowledged && this.step != Step.WAIT_GUARD;
    }

    private boolean expected(class_2680 state) {
        return switch (this.step.ordinal()) {
            case 2, 8 -> state.method_27852(this.pending.expected);
            case 5 -> {
                if (AnchorMacroController.charge(state) > 0) {
                    yield true;
                }
                yield false;
            }
            case 11 -> {
                if (!state.method_27852(class_2246.field_23152)) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    private void awaitBlock(Step next, int wait) {
        if (this.confirmed()) {
            this.pending = null;
            this.schedule(next, this.delay(wait));
        } else if (this.tick >= this.pending.deadline) {
            this.finish();
        }
    }

    private void targetExisting(class_2680 state) {
        this.schedule(AnchorMacroController.charge(state) > 0 ? this.afterCharge() : Step.SELECT_CHARGE, 0);
    }

    private Step afterCharge() {
        return this.config.anchorMacro.safeAnchor ? Step.SELECT_GUARD : Step.SELECT_DETONATE;
    }

    private void select(int slot, Step next, int wait) {
        if (slot < 0) {
            this.finish();
        } else if (this.player.method_31548().method_67532() == slot) {
            this.schedule(next, 0);
        } else {
            this.player.method_31548().method_61496(slot);
            this.ownedSlot = slot;
            this.schedule(next, Math.max(1, this.delay(wait)));
        }
    }

    private void finish() {
        this.restoreView();
        this.pending = null;
        if (this.shouldRestore()) {
            this.schedule(Step.SWITCH_BACK, this.delay(this.config.anchorMacro.switchBackDelay));
        } else {
            this.reset();
        }
    }

    private void stop() {
        this.restoreView();
        if (this.shouldRestore()) {
            this.player.method_31548().method_61496(this.previousSlot);
        }
        this.reset();
    }

    private boolean shouldRestore() {
        return this.config.anchorMacro.switchBack && this.ownedSlot >= 0 && this.ownedSlot != this.previousSlot && this.player.method_31548().method_67532() == this.ownedSlot;
    }

    private int expectedSlot() {
        return this.ownedSlot >= 0 ? this.ownedSlot : this.previousSlot;
    }

    private void reset() {
        this.step = Step.IDLE;
        this.player = null;
        this.level = null;
        this.anchor = null;
        this.ownedSlot = -1;
        this.previousSlot = -1;
        this.cycles = 0;
        this.pendingRestore = false;
        this.fastRefill = false;
        this.guard = null;
        this.guardBlock = null;
        this.guardLook = null;
        this.savedLook = null;
        this.pending = null;
    }

    private void schedule(Step next, int wait) {
        this.step = next;
        this.readyAt = this.tick + (long)wait;
    }

    private int delay(int ticks) {
        int jitter = this.config.anchorMacro.jitter;
        return ticks + (jitter > 0 ? ThreadLocalRandom.current().nextInt(jitter + 1) : 0);
    }

    private class_3965 anchorHit() {
        class_3965 hit = AnchorMacroController.crosshair(this.player);
        return hit != null && hit.method_17777().equals((Object)this.anchor) && this.level.method_8320(this.anchor).method_27852(class_2246.field_23152) ? hit : null;
    }

    private static class_3965 crosshair(class_746 player) {
        class_243 direction;
        class_243 end;
        class_3965 hit;
        class_239 class_2392 = player.method_5745(player.method_55754(), 1.0f, false);
        if (!(class_2392 instanceof class_3965) || (hit = (class_3965)class_2392).method_17783() != class_239.class_240.field_1332) {
            return null;
        }
        class_243 eye = player.method_33571();
        class_3966 entity = class_1675.method_18075((class_1297)player, (class_243)eye, (class_243)(end = eye.method_1019((direction = hit.method_17784().method_1020(eye)).method_1029().method_1021(Math.min(player.method_55755(), direction.method_1033())))), (class_238)player.method_5829().method_18804(end.method_1020(eye)).method_1014(1.0), candidate -> !candidate.method_7325() && candidate.method_5863(), (double)eye.method_1025(end));
        return entity == null ? hit : null;
    }

    private static boolean canAct(class_310 client, class_746 player) {
        return player != null && client.field_1687 != null && client.field_1761 != null && client.field_1755 == null && !client.method_1493() && client.method_1569() && player.method_5805() && !player.method_7325() && client.method_1560() == player && !player.method_21823() && !player.method_3144() && !player.method_6115() && !client.field_1761.method_2923() && !player.method_6079().method_31574(class_1802.field_8801) && !FreecamController.enabled() && !AutoBuilderController.get().isRunning() && !BuilderPlacement.placing();
    }

    private static boolean canExplode(class_638 world, class_2338 target) {
        return world.method_27983() != class_1937.field_25180 && world.method_8621().method_11952(target) && (Boolean)world.method_75728().method_75697(class_12206.field_63757, target) == false;
    }

    private static class_2338 placementTarget(class_746 player, class_3965 hit) {
        class_1937 world = player.method_73183();
        if (world.method_8320(hit.method_17777()).method_26196(world, hit.method_17777()) != null) {
            return null;
        }
        class_1750 context = new class_1750((class_1657)player, class_1268.field_5808, new class_1799((class_1935)class_1802.field_23141), hit);
        return context.method_7716() ? context.method_8037() : null;
    }

    private static int charge(class_2680 state) {
        return state.method_27852(class_2246.field_23152) ? (Integer)state.method_11654((class_2769)class_4969.field_23153) : 0;
    }

    private int safetySlot(class_1661 inventory) {
        int configured = this.config.anchorMacro.safetySlot - 1;
        if (!inventory.method_5438(configured).method_31574(class_1802.field_8801)) {
            return configured;
        }
        int totem = AnchorMacroController.find(inventory, class_1802.field_8288);
        if (totem >= 0) {
            return totem;
        }
        for (int slot = 0; slot < class_1661.method_7368(); ++slot) {
            if (inventory.method_5438(slot).method_31574(class_1802.field_8801)) continue;
            return slot;
        }
        return -1;
    }

    private int guardSlot(class_1661 inventory) {
        int obsidian = AnchorMacroController.find(inventory, class_1802.field_8281);
        if (obsidian >= 0) {
            return obsidian;
        }
        int configured = this.config.anchorMacro.guardSlot - 1;
        class_1799 stack = inventory.method_5438(configured);
        if (!stack.method_31574(class_1802.field_8801) && AnchorGuard.isGuardBlock(stack)) {
            return configured;
        }
        int glowstone = AnchorMacroController.find(inventory, class_1802.field_8801);
        if (glowstone < 0 || !AnchorGuard.isGuardBlock(inventory.method_5438(glowstone))) {
            return -1;
        }
        int reserved = this.cycles == 0 && this.config.anchorMacro.mode == AnchorMacroSettings.Mode.DOUBLE ? 1 : 0;
        int available = 0;
        for (int slot = 0; slot < class_1661.method_7368(); ++slot) {
            class_1799 item = inventory.method_5438(slot);
            if (!item.method_31574(class_1802.field_8801)) continue;
            available += item.method_7947();
        }
        return available > reserved ? glowstone : -1;
    }

    private static int find(class_1661 inventory, class_1792 item) {
        for (int slot = 0; slot < class_1661.method_7368(); ++slot) {
            if (!inventory.method_5438(slot).method_31574(item)) continue;
            return slot;
        }
        return -1;
    }

    @Environment(value=EnvType.CLIENT)
    private static enum Step {
        IDLE,
        PLACE,
        WAIT_PLACE,
        SELECT_CHARGE,
        CHARGE,
        WAIT_CHARGE,
        SELECT_GUARD,
        PLACE_GUARD,
        WAIT_GUARD,
        SELECT_DETONATE,
        DETONATE,
        WAIT_CLEAR,
        NEXT_CYCLE,
        SWITCH_BACK;

    }

    @Environment(value=EnvType.CLIENT)
    private static final class Pending {
        final class_2338 position;
        final int sequence;
        final long deadline;
        final class_2248 expected;
        class_2680 reported;
        boolean acknowledged;

        Pending(class_2338 position, int sequence, long deadline, class_2248 expected) {
            this.position = position;
            this.sequence = sequence;
            this.deadline = deadline;
            this.expected = expected;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Look(float yaw, float pitch) {
        static Look of(class_746 player) {
            return new Look(player.method_36454(), player.method_36455());
        }

        static Look toward(class_746 player, class_243 aim) {
            class_243 delta = aim.method_1020(player.method_33571());
            float yaw = (float)Math.toDegrees(Math.atan2(-delta.field_1352, delta.field_1350));
            float pitch = (float)(-Math.toDegrees(Math.atan2(delta.field_1351, delta.method_37267())));
            return new Look(player.method_36454() + class_3532.method_15393((float)(yaw - player.method_36454())), pitch);
        }

        boolean matches(class_746 player) {
            return Math.abs(class_3532.method_15393((float)(player.method_36454() - this.yaw))) < 0.5f && Math.abs(player.method_36455() - this.pitch) < 0.5f;
        }

        void apply(class_746 player) {
            player.method_36456(this.yaw);
            player.method_36457(this.pitch);
        }
    }
}

