/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1269$class_9860
 *  net.minecraft.class_1269$class_9861
 *  net.minecraft.class_1293
 *  net.minecraft.class_1294
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1511
 *  net.minecraft.class_1657
 *  net.minecraft.class_1675
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_5134
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_640
 *  net.minecraft.class_746
 *  net.minecraft.class_9285
 *  net.minecraft.class_9334
 */
package dev.donut.client.combat;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.config.CrystalAuraSettings;
import dev.donut.client.freecam.FreecamController;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1511;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_5134;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_746;
import net.minecraft.class_9285;
import net.minecraft.class_9334;

@Environment(value=EnvType.CLIENT)
final class CrystalAuraManual {
    private boolean useRequested;
    private Placement placement;
    private class_1511 lastAttacked;
    private long retryBreakAt;
    private long nextPlace;
    private long nextBreak;

    CrystalAuraManual() {
    }

    boolean requestUse(class_310 client) {
        if (this.aimedTarget(client) == null) {
            return false;
        }
        this.useRequested = true;
        return true;
    }

    boolean tick(class_310 client, CrystalAuraSettings settings, long tick) {
        Aim aim;
        boolean using = this.useRequested || client.field_1690.field_1904.method_1434();
        this.clearUseRequest();
        if (!using) {
            if (this.placement != null && this.placement.handIsEmpty(client.field_1724)) {
                this.placement = null;
            }
            return false;
        }
        if (this.placement != null) {
            if (CrystalAuraManual.crystalAt(client.field_1687, this.placement.base()) != null) {
                this.placement = this.placement.confirmed();
            } else if (tick >= this.placement.retryAt()) {
                this.placement = null;
            }
        }
        if ((aim = this.aimedTarget(client)) == null) {
            return false;
        }
        if (aim.crystal() != null) {
            this.breakCrystal(client, settings, tick, aim);
        } else if (aim.hand() != null) {
            this.placeCrystal(client, settings, tick, aim);
        }
        return true;
    }

    void clearUseRequest() {
        this.useRequested = false;
    }

    void reset() {
        this.clearUseRequest();
        this.placement = null;
        this.lastAttacked = null;
        this.nextBreak = 0L;
        this.nextPlace = 0L;
        this.retryBreakAt = 0L;
    }

    private Aim aimedTarget(class_310 client) {
        class_3965 block;
        Aim aim;
        class_1511 crystal;
        class_3966 entity;
        class_1297 class_12972;
        class_746 player = client.field_1724;
        if (!CrystalAuraManual.canAct(client, player)) {
            return null;
        }
        class_1268 hand = CrystalAuraManual.crystalHand(player);
        if (!(hand != null || this.placement != null && client.field_1690.field_1904.method_1434() && this.placement.handIsEmpty(player))) {
            return null;
        }
        class_239 hit = player.method_76762(1.0f, (class_1297)player);
        if (hit instanceof class_3966 && (class_12972 = (entity = (class_3966)hit).method_17782()) instanceof class_1511 && (crystal = (class_1511)class_12972).method_5805()) {
            aim = new Aim(null, crystal, hand);
        } else if (hit instanceof class_3965 && (block = (class_3965)hit).method_17783() == class_239.class_240.field_1332 && CrystalAuraManual.isCrystalBase(client.field_1687.method_8320(block.method_17777()))) {
            aim = new Aim(block, CrystalAuraManual.crystalAt(client.field_1687, block.method_17777()), hand);
        } else {
            return null;
        }
        return hand != null || this.placement.base().equals((Object)aim.base()) ? aim : null;
    }

    private void placeCrystal(class_310 client, CrystalAuraSettings settings, long tick, Aim aim) {
        class_1269.class_9860 success;
        class_2338 base = aim.base();
        class_2338 above = base.method_10084();
        class_638 level = client.field_1687;
        if (tick < this.nextPlace || this.placement != null && tick < this.placement.retryAt() || level.method_31606(above) || !level.method_8621().method_11952(base) || !level.method_22347(above) || !level.method_8335((class_1297)null, CrystalAuraManual.crystalSpace(base)).isEmpty()) {
            return;
        }
        class_746 player = client.field_1724;
        class_1269 result = client.field_1761.method_2896(player, aim.hand(), aim.block());
        if (result instanceof class_1269.class_9860 && (success = (class_1269.class_9860)result).comp_2909() == class_1269.class_9861.field_52427) {
            player.method_6104(aim.hand());
        }
        this.nextPlace = tick + (long)settings.placeDelay;
        long retryAt = tick + (long)CrystalAuraManual.confirmationTicks(client);
        if (result.method_23665()) {
            this.placement = new Placement(base, aim.hand(), player.method_31548().method_67532(), retryAt);
        } else {
            this.nextPlace = Math.max(this.nextPlace, retryAt);
        }
    }

    private void breakCrystal(class_310 client, CrystalAuraSettings settings, long tick, Aim aim) {
        class_1511 crystal = aim.crystal();
        class_746 player = client.field_1724;
        if (tick < this.nextBreak || crystal == this.lastAttacked && tick < this.retryBreakAt || !CrystalAuraManual.canBreakWithMainHand(player)) {
            return;
        }
        if (aim.block() != null && !CrystalAuraManual.isCrystalVisible(player, crystal)) {
            return;
        }
        client.field_1761.method_2918((class_1657)player, (class_1297)crystal);
        player.method_6104(class_1268.field_5808);
        this.lastAttacked = crystal;
        this.retryBreakAt = tick + (long)CrystalAuraManual.confirmationTicks(client);
        this.nextBreak = tick + (long)settings.breakDelay;
    }

    private static boolean canAct(class_310 client, class_746 player) {
        return player != null && client.field_1687 != null && client.field_1761 != null && client.method_1560() == player && client.field_1755 == null && !client.method_1493() && client.method_1569() && player.method_5805() && !player.method_7325() && !player.method_3144() && !player.method_6115() && !client.field_1761.method_2923() && !client.field_1690.field_1886.method_1434() && !FreecamController.enabled() && !AutoBuilderController.get().isRunning() && !BuilderPlacement.placing();
    }

    private static class_1268 crystalHand(class_746 player) {
        if (player.method_6047().method_31574(class_1802.field_8301)) {
            return class_1268.field_5808;
        }
        return player.method_6079().method_31574(class_1802.field_8301) ? class_1268.field_5810 : null;
    }

    private static class_1511 crystalAt(class_638 level, class_2338 base) {
        class_2338 above = base.method_10084();
        List crystals = level.method_8390(class_1511.class, CrystalAuraManual.crystalSpace(base), crystal -> crystal.method_5805() && crystal.method_24515().equals((Object)above));
        return crystals.isEmpty() ? null : (class_1511)crystals.getFirst();
    }

    private static boolean isCrystalBase(class_2680 state) {
        return state.method_27852(class_2246.field_10540) || state.method_27852(class_2246.field_9987);
    }

    private static class_238 crystalSpace(class_2338 base) {
        return new class_238(base.method_10084()).method_1012(0.0, 1.0, 0.0);
    }

    private static int confirmationTicks(class_310 client) {
        class_634 connection = client.method_1562();
        class_640 info = connection == null ? null : connection.method_2871(client.field_1724.method_5667());
        int latency = info == null ? 0 : Math.max(0, info.method_2959());
        return Math.clamp((long)(3 + latency / 50), 3, 20);
    }

    private static boolean canBreakWithMainHand(class_746 player) {
        class_1293 weakness = player.method_6112(class_1294.field_5911);
        if (weakness == null || player.method_68878()) {
            return true;
        }
        class_9285 modifiers = (class_9285)player.method_6047().method_58695(class_9334.field_49636, (Object)class_9285.field_49326);
        double attack = modifiers.method_57481(class_5134.field_23721, player.method_45326(class_5134.field_23721), class_1304.field_6173);
        class_1293 strength = player.method_6112(class_1294.field_5910);
        if (strength != null) {
            attack += (double)(3 * (strength.method_5578() + 1));
        }
        return attack > (double)(4 * (weakness.method_5578() + 1));
    }

    private static boolean isCrystalVisible(class_746 player, class_1511 crystal) {
        class_243[] samples;
        class_243 eye = player.method_33571();
        double reach = player.method_55755();
        class_238 box = crystal.method_5829();
        if (box.method_49271(eye) > reach * reach) {
            return false;
        }
        class_243 center = box.method_1005();
        for (class_243 sample : samples = new class_243[]{center, new class_243(center.field_1352, box.field_1325 - 0.15, center.field_1350), new class_243(center.field_1352, box.field_1322 + 0.15, center.field_1350), new class_243(box.field_1323 + 0.15, center.field_1351, center.field_1350), new class_243(box.field_1320 - 0.15, center.field_1351, center.field_1350), new class_243(center.field_1352, center.field_1351, box.field_1321 + 0.15), new class_243(center.field_1352, center.field_1351, box.field_1324 - 0.15)}) {
            class_238 search;
            class_3966 hit;
            class_243 end = eye.method_1019(sample.method_1020(eye).method_1029().method_1021(reach));
            class_243 visibleEnd = player.method_73183().method_17742(new class_3959(eye, end, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)player)).method_17784();
            if (!box.method_1006(eye) && box.method_992(eye, visibleEnd).isEmpty() || (hit = class_1675.method_18075((class_1297)player, (class_243)eye, (class_243)visibleEnd, (class_238)(search = player.method_5829().method_18804(visibleEnd.method_1020(eye)).method_1014(1.0)), entity -> !entity.method_7325() && entity.method_5863(), (double)eye.method_1025(visibleEnd))) == null || hit.method_17782() != crystal) continue;
            return true;
        }
        return false;
    }

    @Environment(value=EnvType.CLIENT)
    private record Aim(class_3965 block, class_1511 crystal, class_1268 hand) {
        class_2338 base() {
            return this.block == null ? this.crystal.method_24515().method_10074() : this.block.method_17777();
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Placement(class_2338 base, class_1268 hand, int slot, long retryAt) {
        Placement confirmed() {
            return this.retryAt == 0L ? this : new Placement(this.base, this.hand, this.slot, 0L);
        }

        boolean handIsEmpty(class_746 player) {
            return player.method_5998(this.hand).method_7960() && (this.hand == class_1268.field_5810 || player.method_31548().method_67532() == this.slot);
        }
    }
}

