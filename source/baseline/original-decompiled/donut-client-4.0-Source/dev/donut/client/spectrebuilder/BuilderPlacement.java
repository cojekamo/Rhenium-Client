/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1297
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_638
 */
package dev.donut.client.spectrebuilder;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.autobuild.PlacementTransform;
import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_638;

@Environment(value=EnvType.CLIENT)
public final class BuilderPlacement {
    private static boolean placing;
    private static boolean hasTarget;
    private static int height;
    private static class_638 world;
    private static final ArrayDeque<Integer> keys;

    private BuilderPlacement() {
    }

    public static boolean placing() {
        return placing;
    }

    public static void begin(class_310 mc) {
        if (mc.field_1687 == null || mc.field_1724 == null || AutoBuilderController.get().schematic() == null) {
            return;
        }
        AutoBuilderController.get().cancel();
        world = mc.field_1687;
        placing = true;
        hasTarget = false;
        height = 0;
        keys.clear();
        AutoBuilderController.get().setPreviewVisible(true);
        mc.method_1507(null);
    }

    public static void stop() {
        placing = false;
        hasTarget = false;
        world = null;
        keys.clear();
    }

    public static boolean key(class_310 mc, int key, int action) {
        if (!placing || mc.field_1755 != null) {
            return false;
        }
        if (key != 82 && key != 266 && key != 267 && key != 257 && key != 256) {
            return false;
        }
        if (action == 0) {
            return false;
        }
        if (action == 1) {
            if (key == 256) {
                BuilderPlacement.stop();
                AutoBuilderController.get().setPreviewVisible(false);
            } else {
                keys.add(key);
            }
        }
        return true;
    }

    public static void tick(class_310 mc) {
        if (!placing) {
            return;
        }
        AutoBuilderController builder = AutoBuilderController.get();
        if (mc.field_1687 != world || mc.field_1724 == null || mc.field_1755 != null || builder.schematic() == null) {
            BuilderPlacement.stop();
            return;
        }
        PlacementTransform transform = builder.transform();
        int turns = transform.quarterTurns();
        boolean confirm = false;
        block6: while (!keys.isEmpty()) {
            switch (keys.removeFirst()) {
                case 82: {
                    ++turns;
                    continue block6;
                }
                case 266: {
                    ++height;
                    continue block6;
                }
                case 267: {
                    --height;
                    continue block6;
                }
                case 257: {
                    confirm = true;
                    continue block6;
                }
            }
        }
        height = Math.clamp((long)height, -256, 256);
        class_243 eye = mc.field_1724.method_33571();
        class_3965 hit = mc.field_1687.method_17742(new class_3959(eye, eye.method_1019(mc.field_1724.method_5720().method_1021(96.0)), class_3959.class_3960.field_17559, class_3959.class_242.field_1347, (class_1297)mc.field_1724));
        boolean bl = hasTarget = hit.method_17783() == class_239.class_240.field_1332;
        if (hasTarget) {
            builder.setTransform(new PlacementTransform(hit.method_17777().method_10093(hit.method_17780()).method_10086(height), turns, transform.mirrorX()));
        } else if (turns != transform.quarterTurns()) {
            builder.setTransform(new PlacementTransform(transform.origin(), turns, transform.mirrorX()));
        }
        if (confirm && hasTarget) {
            BuilderPlacement.stop();
        }
    }

    public static String hint() {
        return hasTarget ? "R rotates / Page Up or Down raises / Enter confirms" : "Aim at terrain / Esc cancels placement";
    }

    static {
        keys = new ArrayDeque();
    }
}

