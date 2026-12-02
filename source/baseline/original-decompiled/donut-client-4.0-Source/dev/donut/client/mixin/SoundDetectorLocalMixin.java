/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1268
 *  net.minecraft.class_1269
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1747
 *  net.minecraft.class_2281
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2680
 *  net.minecraft.class_2745
 *  net.minecraft.class_2769
 *  net.minecraft.class_310
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_636
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.donut.client.mixin;

import dev.donut.client.sound.LocalActionTracker;
import dev.donut.client.sound.SoundCapture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_2769;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_636.class})
abstract class SoundDetectorLocalMixin {
    SoundDetectorLocalMixin() {
    }

    @Inject(method={"method_2896"}, at={@At(value="RETURN")})
    private void donut$soundUse(class_746 player, class_1268 hand, class_3965 hit, CallbackInfoReturnable<class_1269> ci) {
        if (!SoundCapture.active() || !((class_1269)ci.getReturnValue()).method_23665()) {
            return;
        }
        class_638 level = class_310.method_1551().field_1687;
        if (level == null || !level.method_22340(hit.method_17777())) {
            return;
        }
        class_2680 target = level.method_8320(hit.method_17777());
        LocalActionTracker.record(hit.method_17777(), SoundCapture.interactionCategory(target.method_26204()));
        if (target.method_26204() instanceof class_2281 && target.method_28498((class_2769)class_2281.field_10770) && target.method_11654((class_2769)class_2281.field_10770) != class_2745.field_12569) {
            LocalActionTracker.record(class_2281.method_72581((class_2338)hit.method_17777(), (class_2680)target), "containers");
        }
        if (player.method_5998(hand).method_7909() instanceof class_1747) {
            LocalActionTracker.record(hit.method_17777(), "building");
            LocalActionTracker.record(hit.method_17777().method_10093(hit.method_17780()), "building");
        }
    }

    @Inject(method={"method_2910"}, at={@At(value="RETURN")})
    private void donut$soundStartBreak(class_2338 pos, class_2350 direction, CallbackInfoReturnable<Boolean> ci) {
        if (Boolean.TRUE.equals(ci.getReturnValue())) {
            LocalActionTracker.record(pos, "building");
        }
    }

    @Inject(method={"method_2902"}, at={@At(value="RETURN")})
    private void donut$soundContinueBreak(class_2338 pos, class_2350 direction, CallbackInfoReturnable<Boolean> ci) {
        if (Boolean.TRUE.equals(ci.getReturnValue())) {
            LocalActionTracker.record(pos, "building");
        }
    }

    @Inject(method={"method_2905"}, at={@At(value="RETURN")})
    private void donut$soundInteract(class_1657 player, class_1297 target, class_1268 hand, CallbackInfoReturnable<class_1269> ci) {
        if (SoundCapture.active() && ((class_1269)ci.getReturnValue()).method_23665()) {
            LocalActionTracker.record(target.method_73189(), "farming");
        }
    }

    @Inject(method={"method_2917"}, at={@At(value="RETURN")})
    private void donut$soundInteractAt(class_1657 player, class_1297 target, class_3966 hit, class_1268 hand, CallbackInfoReturnable<class_1269> ci) {
        if (SoundCapture.active() && ((class_1269)ci.getReturnValue()).method_23665()) {
            LocalActionTracker.record(target.method_73189(), "farming");
        }
    }
}

