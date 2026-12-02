/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_327
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.hotbar.HotbarBlur;
import dev.donut.client.namehider.ScoreboardBlur;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_329.class})
abstract class HotbarMixin {
    HotbarMixin() {
    }

    @Inject(method={"method_1753"}, at={@At(value="HEAD")})
    private void donut$beginHotbarFrame(class_332 graphics, class_9779 delta, CallbackInfo ci) {
        HotbarBlur.beginFrame();
        ScoreboardBlur.beginFrame();
    }

    @Inject(method={"method_1759"}, at={@At(value="RETURN")})
    private void donut$markHotbar(class_332 graphics, class_9779 delta, CallbackInfo ci) {
        HotbarBlur.mark(graphics);
    }

    @Redirect(method={"method_1749"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_60649(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIII)V"))
    private void donut$includeItemName(class_332 graphics, class_327 font, class_2561 name, int x, int y, int width, int color) {
        graphics.method_60649(font, name, x, y, width, color);
        HotbarBlur.markSelectedItemName(graphics, x, y, width);
    }
}

