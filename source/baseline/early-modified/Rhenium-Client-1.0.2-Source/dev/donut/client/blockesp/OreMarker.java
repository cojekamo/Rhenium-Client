/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 */
package dev.donut.client.blockesp;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;

@Environment(value=EnvType.CLIENT)
public record OreMarker(class_2338 pos, Kind kind) {
    public static Kind kind(class_2680 state) {
        if (state.method_27852(class_2246.field_29220)) {
            return Kind.EMERALD;
        }
        if (state.method_27852(class_2246.field_29219)) {
            return Kind.COAL;
        }
        return null;
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Kind {
        EMERALD,
        COAL;

    }
}

