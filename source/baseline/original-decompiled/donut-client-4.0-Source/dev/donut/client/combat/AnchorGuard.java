/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1675
 *  net.minecraft.class_1747
 *  net.minecraft.class_1750
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_1935
 *  net.minecraft.class_1937
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2343
 *  net.minecraft.class_2346
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_2350$class_2352
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_2682
 *  net.minecraft.class_3532
 *  net.minecraft.class_3726
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package dev.donut.client.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1675;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2682;
import net.minecraft.class_3532;
import net.minecraft.class_3726;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_746;

@Environment(value=EnvType.CLIENT)
final class AnchorGuard {
    private static final int MIN_BLOCKED_SAMPLES = 7;
    private static final double FACE_INSET = 0.002;
    private static final class_2350[] SUPPORT_FACES = new class_2350[]{class_2350.field_11036, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11033};

    private AnchorGuard() {
    }

    static Spot find(class_638 level, class_746 player, class_2338 anchor, class_243 anchorAim) {
        class_243 eye = player.method_33571();
        class_243 blast = class_243.method_24953((class_2382)anchor);
        class_238 body = player.method_5829();
        class_2338 feet = player.method_24515();
        Spot best = null;
        int bestShade = 6;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (int x = -1; x <= 1; ++x) {
            for (int z = -1; z <= 1; ++z) {
                Spot spot;
                if (x == 0 && z == 0) continue;
                class_2338 position = feet.method_10069(x, 0, z);
                class_238 box = new class_238(position);
                if (position.equals((Object)anchor) || box.method_994(body) || box.method_992(eye, anchorAim).isPresent()) continue;
                int shade = AnchorGuard.shade(box, body, blast);
                double distance = player.method_73189().method_1025(box.method_1005());
                if (shade < 7 || shade < bestShade || shade == bestShade && distance >= bestDistance) continue;
                class_2680 state = level.method_8320(position);
                Spot spot2 = spot = state.method_26234((class_1922)level, position) ? new Spot(position, null, null, null) : AnchorGuard.placement(level, player, position, state);
                if (spot == null) continue;
                best = spot;
                bestShade = shade;
                bestDistance = distance;
            }
        }
        return best;
    }

    static boolean isGuardBlock(class_1799 stack) {
        class_1792 class_17922 = stack.method_7909();
        if (!(class_17922 instanceof class_1747)) {
            return false;
        }
        class_1747 item = (class_1747)class_17922;
        class_2248 block = item.method_7711();
        return !(block instanceof class_2343) && !(block instanceof class_2346) && block != class_2246.field_23152 && block != class_2246.field_10375 && block.method_9564().method_26234((class_1922)class_2682.field_12294, class_2338.field_10980);
    }

    static class_3965 currentHit(class_746 player, Spot spot) {
        class_1799 stack = player.method_6047();
        if (spot.existing() || !AnchorGuard.isGuardBlock(stack)) {
            return null;
        }
        class_1937 level = player.method_73183();
        if (!AnchorGuard.canFill(level, player, spot.position(), level.method_8320(spot.position())) || spot.face() != null && !AnchorGuard.canUseSupport(level, spot.support(), spot.face())) {
            return null;
        }
        class_243 eye = player.method_33571();
        class_243 end = eye.method_1019(player.method_5720().method_1021(player.method_55754()));
        class_3965 hit = AnchorGuard.trace(player, end);
        return AnchorGuard.validHit(player, spot, hit, stack) ? hit : null;
    }

    private static Spot placement(class_638 level, class_746 player, class_2338 position, class_2680 state) {
        Spot direct;
        if (!AnchorGuard.canFill((class_1937)level, player, position, state)) {
            return null;
        }
        class_1799 sample = new class_1799((class_1935)class_1802.field_8281);
        class_265 targetOutline = state.method_26218((class_1922)level, position);
        if (!targetOutline.method_1110() && AnchorGuard.canAimAt(player, direct = new Spot(position, targetOutline.method_1107().method_996(position).method_1005(), position, null), sample)) {
            return direct;
        }
        for (class_2350 face : SUPPORT_FACES) {
            class_265 outline;
            class_2338 support = position.method_10093(face.method_10153());
            if (!AnchorGuard.canUseSupport((class_1937)level, support, face) || (outline = level.method_8320(support).method_26218((class_1922)level, support)).method_1110()) continue;
            class_238 box = outline.method_1107().method_996(support);
            class_2350.class_2351 axis = face.method_10166();
            boolean positive = face.method_10171() == class_2350.class_2352.field_11056;
            double coordinate = positive ? box.method_990(axis) - 0.002 : box.method_1001(axis) + 0.002;
            Spot supported = new Spot(position, box.method_1005().method_38499(axis, coordinate), support, face);
            if (!AnchorGuard.canAimAt(player, supported, sample)) continue;
            return supported;
        }
        return null;
    }

    private static boolean canFill(class_1937 level, class_746 player, class_2338 position, class_2680 state) {
        return state.method_45474() && level.method_8621().method_11952(position) && level.method_8628(class_2246.field_10540.method_9564(), position, class_3726.method_16195((class_1297)player));
    }

    private static boolean canUseSupport(class_1937 level, class_2338 position, class_2350 face) {
        class_2680 state = level.method_8320(position);
        return !state.method_45474() && !state.method_31709() && !state.method_27852(class_2246.field_23152) && !state.method_27852(class_2246.field_10179) && !state.method_27852(class_2246.field_10081) && state.method_26196(level, position) == null && state.method_26206((class_1922)level, position, face);
    }

    private static boolean canAimAt(class_746 player, Spot spot, class_1799 stack) {
        double reach = player.method_55754();
        return player.method_33571().method_1025(spot.aim()) <= reach * reach && AnchorGuard.validHit(player, spot, AnchorGuard.trace(player, spot.aim()), stack);
    }

    private static boolean validHit(class_746 player, Spot spot, class_3965 hit, class_1799 stack) {
        if (hit.method_17783() != class_239.class_240.field_1332 || !spot.support().equals((Object)hit.method_17777()) || spot.face() != null && spot.face() != hit.method_17780()) {
            return false;
        }
        class_1750 context = new class_1750((class_1657)player, class_1268.field_5808, stack, hit);
        if (!context.method_7716() || !context.method_8037().equals((Object)spot.position())) {
            return false;
        }
        class_243 eye = player.method_33571();
        class_243 direction = hit.method_17784().method_1020(eye);
        class_238 search = player.method_5829().method_18804(direction).method_1014(1.0);
        return class_1675.method_18075((class_1297)player, (class_243)eye, (class_243)hit.method_17784(), (class_238)search, entity -> !entity.method_7325() && entity.method_5863(), (double)direction.method_1027()) == null;
    }

    private static class_3965 trace(class_746 player, class_243 end) {
        return player.method_73183().method_17742(new class_3959(player.method_33571(), end, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)player));
    }

    private static int shade(class_238 cover, class_238 body, class_243 blast) {
        int blocked = 0;
        for (int x = 0; x < 3; ++x) {
            for (int y = 0; y < 5; ++y) {
                for (int z = 0; z < 3; ++z) {
                    class_243 sample = new class_243(class_3532.method_16436((double)((double)x / 2.0), (double)body.field_1323, (double)body.field_1320), class_3532.method_16436((double)((double)y / 4.0), (double)body.field_1322, (double)body.field_1325), class_3532.method_16436((double)((double)z / 2.0), (double)body.field_1321, (double)body.field_1324));
                    if (!cover.method_992(blast, sample).isPresent()) continue;
                    ++blocked;
                }
            }
        }
        return blocked;
    }

    @Environment(value=EnvType.CLIENT)
    record Spot(class_2338 position, class_243 aim, class_2338 support, class_2350 face) {
        boolean existing() {
            return this.support == null;
        }
    }
}

