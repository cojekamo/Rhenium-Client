/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1799
 *  net.minecraft.class_759
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package dev.donut.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.donut.client.hotbar.HotbarBlur;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1799;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_759.class})
abstract class HeldItemPrivacyMixin {
    HeldItemPrivacyMixin() {
    }

    @ModifyVariable(method={"method_3228"}, at=@At(value="HEAD"), argsOnly=true)
    private class_1799 donut$emptyHand(class_1799 original) {
        return HotbarBlur.hideHeldItems() ? class_1799.field_8037 : original;
    }

    @ModifyExpressionValue(method={"method_22976"}, at={@At(value="FIELD", target="Lnet/minecraft/class_759$class_5773;field_28387:Z")})
    private boolean donut$showFist(boolean original) {
        return HotbarBlur.hideHeldItems() || original;
    }

    @ModifyExpressionValue(method={"method_22976"}, at={@At(value="FIELD", target="Lnet/minecraft/class_759$class_5773;field_28388:Z")})
    private boolean donut$hideOffhand(boolean original) {
        return !HotbarBlur.hideHeldItems() && original;
    }

    @ModifyExpressionValue(method={"method_3228"}, at={@At(value="INVOKE", target="Lnet/minecraft/class_742;method_31550()Z")})
    private boolean donut$keepEmptyArmVisible(boolean original) {
        return !HotbarBlur.hideHeldItems() && original;
    }
}

