/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_3419
 *  net.minecraft.class_638
 *  net.minecraft.class_6880
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.sound.SoundCapture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_638;
import net.minecraft.class_6880;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_638.class})
abstract class SoundDetectorClientSoundMixin {
    SoundDetectorClientSoundMixin() {
    }

    @Inject(method={"method_55116(Lnet/minecraft/class_1297;Lnet/minecraft/class_3414;Lnet/minecraft/class_3419;FF)V"}, at={@At(value="HEAD")})
    private void donut$soundEntityEnter(class_1297 entity, class_3414 sound, class_3419 source, float volume, float pitch, CallbackInfo ci) {
        if (SoundCapture.active() && entity != null) {
            SoundCapture.clientSound(sound, source, entity.method_73189(), entity, volume, pitch);
        }
    }

    @Inject(method={"method_8449(Lnet/minecraft/class_1297;Lnet/minecraft/class_1297;Lnet/minecraft/class_6880;Lnet/minecraft/class_3419;FFJ)V"}, at={@At(value="HEAD")})
    private void donut$soundSeedEntityEnter(class_1297 excluded, class_1297 emitter, class_6880<class_3414> sound, class_3419 source, float volume, float pitch, long seed, CallbackInfo ci) {
        if (SoundCapture.active() && excluded == class_310.method_1551().field_1724 && emitter != null) {
            SoundCapture.clientSound((class_3414)sound.comp_349(), source, emitter.method_73189(), emitter, volume, pitch);
        }
    }

    @Inject(method={"method_67392"}, at={@At(value="HEAD")})
    private void donut$soundLocalPlayer(class_3414 sound, class_3419 source, float volume, float pitch, CallbackInfo ci) {
        if (SoundCapture.active() && class_310.method_1551().field_1724 != null) {
            class_746 player = class_310.method_1551().field_1724;
            SoundCapture.clientSound(sound, source, player.method_73189(), (class_1297)player, volume, pitch);
        }
    }

    @Inject(method={"method_8465(Lnet/minecraft/class_1297;DDDLnet/minecraft/class_6880;Lnet/minecraft/class_3419;FFJ)V"}, at={@At(value="HEAD")})
    private void donut$soundPredicted(class_1297 excluded, double x, double y, double z, class_6880<class_3414> sound, class_3419 source, float volume, float pitch, long seed, CallbackInfo ci) {
        if (SoundCapture.active() && excluded == class_310.method_1551().field_1724) {
            SoundCapture.clientSound((class_3414)sound.comp_349(), source, new class_243(x, y, z), excluded, volume, pitch);
        }
    }

    @Inject(method={"method_8486(DDDLnet/minecraft/class_3414;Lnet/minecraft/class_3419;FFZ)V"}, at={@At(value="HEAD")})
    private void donut$soundDispatch(double x, double y, double z, class_3414 sound, class_3419 source, float volume, float pitch, boolean delay, CallbackInfo ci) {
        SoundCapture.clientSound(sound, source, new class_243(x, y, z), null, volume, pitch);
    }
}

