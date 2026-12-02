/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_12197
 *  net.minecraft.class_12202
 *  net.minecraft.class_12211
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.donut.client.mixin;

import dev.donut.client.render.TimeChanger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12197;
import net.minecraft.class_12202;
import net.minecraft.class_12211;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_12202.class})
abstract class TimeChangerProbeMixin {
    @Shadow
    class_1937 field_63732;
    @Shadow
    class_243 field_63733;
    @Shadow
    @Final
    class_12211 field_63734;

    TimeChangerProbeMixin() {
    }

    @Inject(method={"method_75689"}, at={@At(value="HEAD")}, cancellable=true)
    private <Value> void donut$sampleVisualTime(class_12197<Value> attribute, float partialTick, CallbackInfoReturnable<Value> cir) {
        Value value = TimeChanger.sample((class_12202)this, this.field_63732, this.field_63733, this.field_63734, attribute);
        if (value != null) {
            cir.setReturnValue(value);
        }
    }
}

