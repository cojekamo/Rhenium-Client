/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_2415
 *  net.minecraft.class_2470
 *  net.minecraft.class_2680
 */
package dev.donut.client.autobuild;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2415;
import net.minecraft.class_2470;
import net.minecraft.class_2680;

@Environment(value=EnvType.CLIENT)
public record PlacementTransform(class_2338 origin, int quarterTurns, boolean mirrorX) {
    public PlacementTransform {
        origin = origin.method_10062();
        quarterTurns = Math.floorMod(quarterTurns, 4);
    }

    public class_2338 apply(class_2338 local) {
        int x = this.mirrorX ? -local.method_10263() : local.method_10263();
        int z = local.method_10260();
        return switch (this.quarterTurns) {
            case 1 -> this.origin.method_10069(-z, local.method_10264(), x);
            case 2 -> this.origin.method_10069(-x, local.method_10264(), -z);
            case 3 -> this.origin.method_10069(z, local.method_10264(), -x);
            default -> this.origin.method_10069(x, local.method_10264(), z);
        };
    }

    public class_2680 apply(class_2680 state) {
        if (this.mirrorX) {
            state = state.method_26185(class_2415.field_11301);
        }
        return state.method_26186(switch (this.quarterTurns) {
            case 1 -> class_2470.field_11463;
            case 2 -> class_2470.field_11464;
            case 3 -> class_2470.field_11465;
            default -> class_2470.field_11467;
        });
    }
}

