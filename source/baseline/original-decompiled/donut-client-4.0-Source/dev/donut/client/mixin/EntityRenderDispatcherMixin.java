/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_4604
 *  net.minecraft.class_898
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.donut.client.mixin;

import dev.donut.client.freecam.FreecamController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4604;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_898.class})
abstract class EntityRenderDispatcherMixin {
    EntityRenderDispatcherMixin() {
    }

    @Inject(method={"method_3950"}, at={@At(value="HEAD")}, cancellable=true)
    private void donut$hideBodyAroundCamera(class_1297 entity, class_4604 frustum, double cameraX, double cameraY, double cameraZ, CallbackInfoReturnable<Boolean> cir) {
        if (!FreecamController.enabled() || entity != class_310.method_1551().field_1724) {
            return;
        }
        class_243 camera = new class_243(cameraX, cameraY, cameraZ);
        if (entity.method_5829().method_1014(0.1).method_1006(camera) || entity.method_33571().method_1025(camera) < 0.42250000000000004) {
            cir.setReturnValue((Object)false);
        }
    }
}

