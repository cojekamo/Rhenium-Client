/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10055
 *  net.minecraft.class_1007
 *  net.minecraft.class_11890
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_572$class_573
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.hotbar.HotbarBlur;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_11890;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_572;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_1007.class})
abstract class AvatarItemPrivacyMixin {
    AvatarItemPrivacyMixin() {
    }

    @Inject(method={"method_62604(Lnet/minecraft/class_11890;Lnet/minecraft/class_10055;F)V"}, at={@At(value="TAIL")})
    private void donut$emptyLocalAvatar(class_11890 avatar, class_10055 state, float delta, CallbackInfo ci) {
        if (!HotbarBlur.hideHeldItems() || avatar != class_310.method_1551().field_1724) {
            return;
        }
        state.field_55305.method_65605();
        state.field_55307.method_65605();
        state.field_55317.method_65605();
        state.field_63601 = class_1799.field_8037;
        state.field_63602 = class_1799.field_8037;
        state.field_55304 = class_572.class_573.field_3409;
        state.field_55306 = class_572.class_573.field_3409;
        state.field_53414 = false;
    }
}

