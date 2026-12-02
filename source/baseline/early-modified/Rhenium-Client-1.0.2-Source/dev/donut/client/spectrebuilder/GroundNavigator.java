/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1297
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 */
package dev.donut.client.spectrebuilder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;

@Environment(value=EnvType.CLIENT)
final class GroundNavigator {
    private final ArrayDeque<class_2338> route = new ArrayDeque();
    private int arrivalTicks;

    GroundNavigator() {
    }

    static boolean standable(class_310 mc, class_2338 feet) {
        if (!mc.field_1687.method_22340(feet) || !mc.field_1687.method_8316(feet).method_15769()) {
            return false;
        }
        return mc.field_1687.method_8320(feet.method_10074()).method_26206((class_1922)mc.field_1687, feet.method_10074(), class_2350.field_11036) && mc.field_1687.method_8587((class_1297)mc.field_1724, new class_238((double)feet.method_10263() + 0.19, (double)feet.method_10264() + 0.01, (double)feet.method_10260() + 0.19, (double)feet.method_10263() + 0.81, (double)feet.method_10264() + 1.81, (double)feet.method_10260() + 0.81));
    }

    static List<class_2338> path(class_310 mc, class_2338 goal) {
        class_2338 start = class_2338.method_49637((double)mc.field_1724.method_23317(), (double)(mc.field_1724.method_23318() + 0.01), (double)mc.field_1724.method_23321());
        for (int d = 0; d < 3 && !GroundNavigator.standable(mc, start); ++d) {
            start = start.method_10074();
        }
        if (!GroundNavigator.standable(mc, start) || !GroundNavigator.standable(mc, goal)) {
            return List.of();
        }
        ArrayDeque<class_2338> queue = new ArrayDeque<class_2338>();
        HashMap<class_2338, class_2338> parent = new HashMap<class_2338, class_2338>();
        queue.add(start);
        parent.put(start, start);
        while (!queue.isEmpty() && parent.size() < 2400) {
            class_2338 p = (class_2338)queue.remove();
            if (p.equals((Object)goal)) {
                ArrayList<class_2338> result = new ArrayList<class_2338>();
                class_2338 n = p;
                while (!n.equals((Object)start)) {
                    result.add(n);
                    n = (class_2338)parent.get(n);
                }
                Collections.reverse(result);
                return result.isEmpty() ? List.of(goal) : result;
            }
            block3: for (class_2350 direction : List.of(class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039)) {
                for (int dy : new int[]{0, 1, -1}) {
                    class_2338 n = p.method_10093(direction).method_10069(0, dy, 0);
                    if (parent.containsKey(n) || Math.abs(n.method_10263() - start.method_10263()) > 24 || Math.abs(n.method_10260() - start.method_10260()) > 24 || !GroundNavigator.standable(mc, n) || dy > 0 && !mc.field_1687.method_8587((class_1297)mc.field_1724, new class_238((double)p.method_10263() + 0.19, (double)(p.method_10264() + 1), (double)p.method_10260() + 0.19, (double)p.method_10263() + 0.81, (double)p.method_10264() + 2.81, (double)p.method_10260() + 0.81))) continue;
                    parent.put(n, p);
                    queue.add(n);
                    continue block3;
                }
            }
        }
        return List.of();
    }

    void follow(List<class_2338> path) {
        this.route.clear();
        this.route.addAll(path);
        this.arrivalTicks = 0;
    }

    static boolean stopped(class_310 mc) {
        return mc.field_1724.method_24828() && mc.field_1724.method_18798().method_37267() < 0.004;
    }

    String diagnostic() {
        return "next=" + String.valueOf(this.route.peek()) + " remaining=" + this.route.size();
    }

    boolean tick(class_310 mc) {
        while (!this.route.isEmpty()) {
            class_2338 next = this.route.peek();
            class_243 center = class_243.method_24955((class_2382)next);
            class_243 delta = center.method_1020(mc.field_1724.method_73189());
            boolean last = this.route.size() == 1;
            double d = delta.method_37267();
            double d2 = last ? 0.1 : 0.16;
            if (d < d2 && Math.abs(delta.field_1351) < 0.2) {
                if (last) {
                    GroundNavigator.release(mc);
                    mc.field_1690.field_1832.method_23481(true);
                    if (!GroundNavigator.stopped(mc)) {
                        return false;
                    }
                }
                this.route.remove();
                continue;
            }
            mc.field_1690.field_1832.method_23481(last && delta.method_37267() < 0.8 && Math.abs(delta.field_1351) < 0.2);
            if (delta.method_37267() < 0.1 && !mc.field_1724.method_24828()) {
                GroundNavigator.release(mc);
                return false;
            }
            float desired = (float)Math.toDegrees(Math.atan2(-delta.field_1352, delta.field_1350));
            float angle = class_3532.method_15393((float)(desired - mc.field_1724.method_36454()));
            if (Math.abs(angle) > 25.0f && !GroundNavigator.stopped(mc)) {
                GroundNavigator.release(mc);
                return false;
            }
            mc.field_1724.method_36456(mc.field_1724.method_36454() + class_3532.method_15363((float)(angle * 0.4f), (float)-12.0f, (float)12.0f));
            mc.field_1724.method_36457(mc.field_1724.method_36455() + class_3532.method_15363((float)((15.0f - mc.field_1724.method_36455()) * 0.25f), (float)-6.0f, (float)6.0f));
            mc.field_1690.field_1894.method_23481(Math.abs(angle) < 25.0f);
            mc.field_1690.field_1881.method_23481(false);
            mc.field_1690.field_1849.method_23481(false);
            mc.field_1690.field_1913.method_23481(false);
            mc.field_1690.field_1903.method_23481(delta.field_1351 > 0.35 && mc.field_1724.method_24828() && Math.abs(angle) < 25.0f);
            return false;
        }
        GroundNavigator.release(mc);
        if (!GroundNavigator.stopped(mc)) {
            this.arrivalTicks = 0;
            return false;
        }
        if (++this.arrivalTicks < 2) {
            return false;
        }
        mc.field_1690.field_1832.method_23481(false);
        return true;
    }

    static void release(class_310 mc) {
        mc.field_1690.field_1894.method_23481(false);
        mc.field_1690.field_1881.method_23481(false);
        mc.field_1690.field_1913.method_23481(false);
        mc.field_1690.field_1849.method_23481(false);
        mc.field_1690.field_1903.method_23481(false);
    }
}

