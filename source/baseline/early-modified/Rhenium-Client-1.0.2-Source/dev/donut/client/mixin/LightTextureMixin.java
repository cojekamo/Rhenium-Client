/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_7172
 *  net.minecraft.class_765
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.Slice
 */
package dev.donut.client.mixin;

import dev.donut.client.fullbright.FullbrightController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_7172;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_765.class})
abstract class LightTextureMixin {
    LightTextureMixin() {
    }

    @Redirect(method={"method_3313"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_7172;method_41753()Ljava/lang/Object;"), slice=@Slice(from=@At(value="INVOKE", target="Lnet/minecraft/class_315;method_42473()Lnet/minecraft/class_7172;")))
    private Object donut$fullbrightGamma(class_7172<Double> gamma) {
        return FullbrightController.effectiveGamma((Double)gamma.method_41753());
    }
}

