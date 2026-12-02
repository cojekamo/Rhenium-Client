/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1747
 *  net.minecraft.class_1750
 *  net.minecraft.class_1799
 *  net.minecraft.class_1922
 *  net.minecraft.class_2286
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2428
 *  net.minecraft.class_243
 *  net.minecraft.class_2462
 *  net.minecraft.class_2482
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_2771
 *  net.minecraft.class_310
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 */
package dev.donut.client.autobuild;

import dev.donut.client.autobuild.MaterialTracker;
import dev.donut.client.mixin.BlockItemAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_1799;
import net.minecraft.class_1922;
import net.minecraft.class_2286;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_239;
import net.minecraft.class_2428;
import net.minecraft.class_243;
import net.minecraft.class_2462;
import net.minecraft.class_2482;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2771;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;

@Environment(value=EnvType.CLIENT)
public final class PlacementPlanner {
    private static final Set<String> DERIVED = Set.of("powered", "power", "lit", "locked", "in_wall", "snowy", "distance", "north", "east", "south", "west", "up", "down");

    private PlacementPlanner() {
    }

    public static boolean compatible(class_2680 desired, class_2680 predicted) {
        if (predicted == null || desired.method_26204() != predicted.method_26204()) {
            return false;
        }
        for (class_2769 property : desired.method_28501()) {
            if (DERIVED.contains(property.method_11899()) || property == class_2741.field_12503 || property == class_2741.field_12506 || PlacementPlanner.isConfigurable(desired, property) || property == class_2482.field_11501 && desired.method_11654((class_2769)class_2482.field_11501) == class_2771.field_12682 || PlacementPlanner.isStackCount(property) && (Integer)predicted.method_11654(property) <= (Integer)desired.method_11654(property) || desired.method_11654(property).equals(predicted.method_11654(property))) continue;
            return false;
        }
        return true;
    }

    private static boolean isStackCount(class_2769<?> property) {
        return property == class_2741.field_12536 || property == class_2741.field_27220 || property == class_2741.field_12543 || property == class_2741.field_12509 || property == class_2741.field_42835 || property == class_2741.field_55829;
    }

    private static boolean isConfigurable(class_2680 state, class_2769<?> property) {
        return state.method_26204() instanceof class_2462 && property == class_2741.field_12494 || state.method_26204() instanceof class_2286 && property == class_2741.field_12534 || state.method_26204() instanceof class_2428 && property == class_2741.field_12524;
    }

    public static boolean needsConfiguration(class_2680 expected, class_2680 actual) {
        if (expected.method_26204() != actual.method_26204()) {
            return false;
        }
        for (class_2769 property : expected.method_28501()) {
            if (!PlacementPlanner.isConfigurable(expected, property) || expected.method_11654(property).equals(actual.method_11654(property))) continue;
            return true;
        }
        return false;
    }

    public static boolean canAdd(class_2680 expected, class_2680 actual) {
        if (actual.method_45474()) {
            return true;
        }
        if (expected.method_26204() != actual.method_26204()) {
            return false;
        }
        if (expected.method_28498((class_2769)class_2482.field_11501)) {
            return expected.method_11654((class_2769)class_2482.field_11501) == class_2771.field_12682 && actual.method_11654((class_2769)class_2482.field_11501) != class_2771.field_12682;
        }
        for (class_2769 property : expected.method_28501()) {
            if (!PlacementPlanner.isStackCount(property) || (Integer)expected.method_11654(property) <= (Integer)actual.method_11654(property)) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Plan plan(class_310 client, class_2338 target, class_2680 desired, class_1799 stack) {
        if (client.field_1687 == null || client.field_1724 == null) {
            return null;
        }
        class_2680 actual = client.field_1687.method_8320(target);
        boolean configure = PlacementPlanner.needsConfiguration(desired, actual);
        if (!configure && !(stack.method_7909() instanceof class_1747)) {
            return null;
        }
        ArrayList<class_3965> hits = new ArrayList<class_3965>();
        if (!actual.method_26215() && actual.method_26204() == desired.method_26204()) {
            PlacementPlanner.addFaces(hits, target, actual, client);
        } else {
            for (class_2350 face : new class_2350[]{class_2350.field_11036, class_2350.field_11043, class_2350.field_11035, class_2350.field_11039, class_2350.field_11034, class_2350.field_11033}) {
                class_2680 supportState;
                class_2338 support = target.method_10093(face.method_10153());
                if (!MaterialTracker.isLoaded(client.field_1687, support) || (supportState = client.field_1687.method_8320(support)).method_26215() || supportState.method_45474() || supportState.method_26220((class_1922)client.field_1687, support).method_1110()) continue;
                PlacementPlanner.addFace(hits, support, face, supportState, client);
            }
        }
        class_243 eye = client.field_1724.method_33571();
        double reach = client.field_1724.method_55754() - 0.05;
        float oldYaw = client.field_1724.method_36454();
        float oldPitch = client.field_1724.method_36455();
        try {
            for (class_3965 hit : hits) {
                class_243 inside;
                class_3965 visible;
                class_243 point = hit.method_17784();
                if (eye.method_1025(point) > reach * reach || (visible = client.field_1687.method_17742(new class_3959(eye, inside = point.method_1020(class_243.method_24954((class_2382)hit.method_17780().method_62675()).method_1021(0.002)), class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)client.field_1724))).method_17783() != class_239.class_240.field_1332 || !visible.method_17777().equals((Object)hit.method_17777()) || visible.method_17780() != hit.method_17780()) continue;
                class_243 delta = point.method_1020(eye);
                float yaw = (float)Math.toDegrees(Math.atan2(-delta.field_1352, delta.field_1350));
                float pitch = (float)Math.toDegrees(Math.atan2(-delta.field_1351, Math.hypot(delta.field_1352, delta.field_1350)));
                client.field_1724.method_36456(yaw);
                client.field_1724.method_36457(pitch);
                if (configure) {
                    class_2680 predicted = actual;
                    if (actual.method_26204() instanceof class_2462) {
                        predicted = (class_2680)actual.method_28493((class_2769)class_2741.field_12494);
                    } else if (actual.method_26204() instanceof class_2286) {
                        predicted = (class_2680)actual.method_28493((class_2769)class_2741.field_12534);
                    } else if (actual.method_26204() instanceof class_2428) {
                        predicted = (class_2680)actual.method_28493((class_2769)class_2741.field_12524);
                    }
                    Plan plan = new Plan(hit, predicted, yaw, pitch, true);
                    return plan;
                }
                class_1747 item = (class_1747)stack.method_7909();
                class_1750 context = item.method_16356(new class_1750((class_1657)client.field_1724, class_1268.field_5808, stack, hit));
                if (context == null || !context.method_8037().equals((Object)target) || !context.method_7716()) continue;
                class_2680 predicted = ((BlockItemAccessor)item).donut$getPlacementState(context);
                if (!PlacementPlanner.compatible(desired, predicted)) continue;
                Plan plan = new Plan(hit, predicted, yaw, pitch, false);
                return plan;
            }
        }
        finally {
            client.field_1724.method_36456(oldYaw);
            client.field_1724.method_36457(oldPitch);
        }
        return null;
    }

    private static void addFaces(List<class_3965> hits, class_2338 pos, class_2680 state, class_310 client) {
        for (class_2350 face : class_2350.values()) {
            PlacementPlanner.addFace(hits, pos, face, state, client);
        }
    }

    private static void addFace(List<class_3965> hits, class_2338 pos, class_2350 face, class_2680 state, class_310 client) {
        class_265 shape = state.method_26218((class_1922)client.field_1687, pos);
        if (shape.method_1110()) {
            return;
        }
        class_238 bounds = shape.method_1107();
        for (double level : new double[]{0.5, 0.25, 0.75}) {
            double x = (bounds.field_1323 + bounds.field_1320) / 2.0;
            double y = bounds.field_1322 + (bounds.field_1325 - bounds.field_1322) * level;
            double z = (bounds.field_1321 + bounds.field_1324) / 2.0;
            switch (face) {
                case field_11036: {
                    y = bounds.field_1325;
                    break;
                }
                case field_11033: {
                    y = bounds.field_1322;
                    break;
                }
                case field_11034: {
                    x = bounds.field_1320;
                    break;
                }
                case field_11039: {
                    x = bounds.field_1323;
                    break;
                }
                case field_11035: {
                    z = bounds.field_1324;
                    break;
                }
                case field_11043: {
                    z = bounds.field_1321;
                }
            }
            hits.add(new class_3965(new class_243((double)pos.method_10263() + x, (double)pos.method_10264() + y, (double)pos.method_10260() + z), face, pos, false));
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Plan(class_3965 hit, class_2680 prediction, float yaw, float pitch, boolean configure) {
    }
}

