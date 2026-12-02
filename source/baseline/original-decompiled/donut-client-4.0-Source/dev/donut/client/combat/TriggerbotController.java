/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10590
 *  net.minecraft.class_10707
 *  net.minecraft.class_12392
 *  net.minecraft.class_1268
 *  net.minecraft.class_1282
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1531
 *  net.minecraft.class_1569
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3489
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  net.minecraft.class_9334
 */
package dev.donut.client.combat;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.TriggerbotSettings;
import dev.donut.client.freecam.FreecamController;
import dev.donut.client.mixin.KeyMappingAccessor;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10590;
import net.minecraft.class_10707;
import net.minecraft.class_12392;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_9334;

@Environment(value=EnvType.CLIENT)
public final class TriggerbotController {
    private static final int MIN_ATTACK_GAP = 2;
    private static final int SMART_CRIT_WAIT = 12;
    private static int manualAttackSerial;
    private final ClientConfig config;
    private class_638 level;
    private class_746 player;
    private class_1309 trackedTarget;
    private int seenManualAttack = manualAttackSerial;
    private long tick;
    private long targetReady;
    private long chargeReady = -1L;
    private long airborneSince = -1L;
    private long lastAttack = -2L;

    public TriggerbotController(ClientConfig config) {
        this.config = config;
    }

    public static void noteManualAttack() {
        ++manualAttackSerial;
    }

    public void tick(class_310 client, boolean combatBusy) {
        class_1309 target;
        class_3966 hit;
        TriggerbotSettings settings = this.config.triggerbot;
        boolean manualAttack = this.seenManualAttack != manualAttackSerial;
        this.seenManualAttack = manualAttackSerial;
        if (client.field_1724 != this.player || client.field_1687 != this.level) {
            this.clearTiming();
            this.player = client.field_1724;
            this.level = client.field_1687;
            this.tick = 0L;
            this.lastAttack = -2L;
        }
        ++this.tick;
        if (!settings.enabled || combatBusy || !TriggerbotController.canAct(client, this.player)) {
            this.clearTiming();
            return;
        }
        if (this.player.method_7261(0.5f) < 1.0f) {
            this.chargeReady = -1L;
        } else if (this.chargeReady < 0L) {
            this.chargeReady = this.tick + (long)TriggerbotController.jitter(settings);
        }
        if (this.player.method_24828()) {
            this.airborneSince = -1L;
        } else if (this.airborneSince < 0L) {
            this.airborneSince = this.tick;
        }
        client.field_1773.method_3190(1.0f);
        class_239 class_2392 = client.field_1765;
        if (!(class_2392 instanceof class_3966 && (class_2392 = (hit = (class_3966)class_2392).method_17782()) instanceof class_1309 && this.isTarget(this.player, target = (class_1309)class_2392, settings) && TriggerbotController.clearLine(this.player, hit.method_17784()))) {
            this.trackedTarget = null;
            return;
        }
        if (target != this.trackedTarget) {
            this.trackedTarget = target;
            this.targetReady = this.tick + (long)settings.reaction + (long)TriggerbotController.jitter(settings);
        }
        if (manualAttack || ((KeyMappingAccessor)client.field_1690.field_1886).donut$queuedClicks() > 0 || client.field_1771 > 0 || this.tick < this.targetReady || this.chargeReady < 0L || this.tick < this.chargeReady || this.tick - this.lastAttack < 2L || settings.holdAttack && !client.field_1690.field_1886.method_1434()) {
            return;
        }
        class_1799 held = this.player.method_6047();
        if (!TriggerbotController.weaponAllowed(held, settings) || held.method_57826(class_9334.field_63631) || !held.method_45435(this.level.method_45162()) || this.player.method_75202(held, 0) || !TriggerbotController.inReach(this.player, hit, held) || !this.critAllows(this.player, settings.crits)) {
            return;
        }
        if (settings.skipShielding && !TriggerbotController.disablesShield(held) && TriggerbotController.shieldBlocks(target, this.player)) {
            return;
        }
        client.field_1761.method_2918((class_1657)this.player, (class_1297)target);
        this.player.method_6104(class_1268.field_5808);
        this.lastAttack = this.tick;
        this.chargeReady = -1L;
    }

    public void disconnect() {
        this.config.triggerbot.enabled = false;
        this.player = null;
        this.level = null;
        this.clearTiming();
    }

    private void clearTiming() {
        this.trackedTarget = null;
        this.airborneSince = -1L;
        this.chargeReady = -1L;
    }

    private boolean isTarget(class_746 player, class_1309 target, TriggerbotSettings settings) {
        if (target == player || target == player.method_5854() || target instanceof class_1531 || !target.method_5805() || !target.method_5732() || target.method_5767() && !settings.invisible) {
            return false;
        }
        if (target instanceof class_1657) {
            class_1657 other = (class_1657)target;
            return settings.players && !other.method_68878() && !other.method_7325() && (!settings.skipFriends || !player.method_5722((class_1297)other) && !this.config.crystalAura.isFriend(other.method_7334().name()));
        }
        return target instanceof class_1569 ? settings.hostiles : settings.passives;
    }

    private static boolean weaponAllowed(class_1799 held, TriggerbotSettings settings) {
        return settings.anyItem || settings.swords && held.method_31573(class_3489.field_42611) || settings.axes && held.method_31573(class_3489.field_42612) || settings.mace && held.method_31574(class_1802.field_49814);
    }

    private static boolean inReach(class_746 player, class_3966 hit, class_1799 held) {
        class_12392 range = (class_12392)held.method_58694(class_9334.field_64680);
        return range == null ? player.method_56092(hit.method_17782().method_5829(), 0.0) : range.method_76736((class_1309)player, hit.method_17784());
    }

    private static boolean clearLine(class_746 player, class_243 point) {
        class_243 eye = player.method_33571();
        class_3965 block = player.method_73183().method_17742(new class_3959(eye, point, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
        return block.method_17783() == class_239.class_240.field_1333 || eye.method_1025(block.method_17784()) >= eye.method_1025(point) - 0.001;
    }

    private boolean critAllows(class_746 player, TriggerbotSettings.Crits mode) {
        boolean critical;
        if (mode == TriggerbotSettings.Crits.OFF) {
            return true;
        }
        boolean stance = !player.method_24828() && !player.method_6101() && !player.method_5799() && !player.method_74025() && !player.method_5765() && !player.method_5624();
        boolean bl = critical = stance && player.field_6017 > 0.0;
        return mode == TriggerbotSettings.Crits.ONLY ? critical : critical || !stance || this.airborneSince >= 0L && this.tick - this.airborneSince >= 12L;
    }

    private static boolean shieldBlocks(class_1309 target, class_746 attacker) {
        class_243 facing;
        class_1799 blocking = target.method_62821();
        if (blocking == null) {
            return false;
        }
        class_10707 shield = (class_10707)blocking.method_58694(class_9334.field_56396);
        if (shield == null) {
            return false;
        }
        class_1282 damage = attacker.method_73183().method_48963().method_48802((class_1657)attacker);
        if (shield.comp_3637().map(arg_0 -> ((class_1282)damage).method_48789(arg_0)).orElse(false).booleanValue()) {
            return false;
        }
        class_243 towardAttacker = attacker.method_73189().method_1020(target.method_73189()).method_18805(1.0, 0.0, 1.0).method_1029();
        return shield.method_67202(damage, 1.0f, Math.acos(class_3532.method_15350((double)towardAttacker.method_1026(facing = target.method_5631(0.0f, target.method_5791())), (double)-1.0, (double)1.0))) > 0.0f;
    }

    private static boolean disablesShield(class_1799 held) {
        class_10590 weapon = (class_10590)held.method_58694(class_9334.field_55878);
        return weapon != null && weapon.comp_3602() > 0.0f;
    }

    private static boolean canAct(class_310 client, class_746 player) {
        return player != null && client.field_1687 != null && client.field_1761 != null && client.field_1755 == null && !client.method_1493() && client.method_1569() && client.method_1560() == player && player.method_5805() && !player.method_7325() && !player.method_6115() && !player.method_3144() && !client.field_1761.method_2923() && !FreecamController.enabled() && !AutoBuilderController.get().isRunning() && !BuilderPlacement.placing();
    }

    private static int jitter(TriggerbotSettings settings) {
        return settings.jitter > 0 ? ThreadLocalRandom.current().nextInt(settings.jitter + 1) : 0;
    }
}

