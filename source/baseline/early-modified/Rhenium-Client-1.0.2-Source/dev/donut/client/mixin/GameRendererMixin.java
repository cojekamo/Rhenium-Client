/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2374
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3965
 *  net.minecraft.class_757
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.combat.AimAssistController;
import dev.donut.client.freecam.FreecamController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2374;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_757;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_757.class})
abstract class GameRendererMixin {
    GameRendererMixin() {
    }

    @Inject(method={"method_3188"}, at={@At(value="HEAD")})
    private void donut$assistAim(class_9779 time, CallbackInfo ci) {
        AimAssistController.renderFrame(time.method_60637(false));
    }

    @Inject(method={"method_3172"}, at={@At(value="HEAD")}, cancellable=true)
    private void donut$hideHand(CallbackInfo ci) {
        if (FreecamController.enabled()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_3190"}, at={@At(value="HEAD")}, cancellable=true)
    private void donut$clearTarget(CallbackInfo ci) {
        if (!FreecamController.enabled()) {
            return;
        }
        class_310 client = class_310.method_1551();
        class_243 pos = FreecamController.getInstance().position();
        client.field_1765 = class_3965.method_17778((class_243)pos, (class_2350)class_2350.field_11033, (class_2338)class_2338.method_49638((class_2374)pos));
        client.field_1692 = null;
        ci.cancel();
    }
}

