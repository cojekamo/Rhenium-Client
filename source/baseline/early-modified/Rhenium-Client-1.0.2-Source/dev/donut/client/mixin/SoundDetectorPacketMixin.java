/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2620
 *  net.minecraft.class_2623
 *  net.minecraft.class_2663
 *  net.minecraft.class_2664
 *  net.minecraft.class_2666
 *  net.minecraft.class_2672
 *  net.minecraft.class_2673
 *  net.minecraft.class_2765
 *  net.minecraft.class_2767
 *  net.minecraft.class_2770
 *  net.minecraft.class_634
 *  net.minecraft.class_8143
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.sound.SoundCapture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2620;
import net.minecraft.class_2623;
import net.minecraft.class_2663;
import net.minecraft.class_2664;
import net.minecraft.class_2666;
import net.minecraft.class_2672;
import net.minecraft.class_2673;
import net.minecraft.class_2765;
import net.minecraft.class_2767;
import net.minecraft.class_2770;
import net.minecraft.class_634;
import net.minecraft.class_8143;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_634.class})
abstract class SoundDetectorPacketMixin {
    SoundDetectorPacketMixin() {
    }

    @Inject(method={"method_11146", "method_11125", "method_11158", "method_11098", "method_11116", "method_11148", "method_49034", "method_11124", "method_11082"}, at={@At(value="HEAD")})
    private void donut$soundEnter(CallbackInfo ci) {
        SoundCapture.enterPacket();
    }

    @Inject(method={"method_11146"}, at={@At(value="RETURN")})
    private void donut$sound(class_2767 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.sound(packet);
    }

    @Inject(method={"method_11125"}, at={@At(value="RETURN")})
    private void donut$entitySound(class_2765 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.sound(packet);
    }

    @Inject(method={"method_11158"}, at={@At(value="RETURN")})
    private void donut$blockSound(class_2623 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.block(packet);
    }

    @Inject(method={"method_11098"}, at={@At(value="RETURN")})
    private void donut$levelSound(class_2673 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.level(packet);
    }

    @Inject(method={"method_11116"}, at={@At(value="RETURN")})
    private void donut$miningSound(class_2620 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.mining(packet);
    }

    @Inject(method={"method_11148"}, at={@At(value="RETURN")})
    private void donut$statusSound(class_2663 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.entityEvent(packet);
    }

    @Inject(method={"method_49034"}, at={@At(value="RETURN")})
    private void donut$damageSound(class_8143 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.damage(packet);
    }

    @Inject(method={"method_11124"}, at={@At(value="RETURN")})
    private void donut$explosionSound(class_2664 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.explosion(packet);
    }

    @Inject(method={"method_11082"}, at={@At(value="RETURN")})
    private void donut$stopSound(class_2770 packet, CallbackInfo ci) {
        SoundCapture.leavePacket();
        SoundCapture.stop(packet);
    }

    @Inject(method={"method_11107"}, at={@At(value="RETURN")})
    private void donut$soundForget(class_2666 packet, CallbackInfo ci) {
        SoundCapture.forgetChunk(packet.comp_1726().field_9181, packet.comp_1726().field_9180);
    }

    @Inject(method={"method_11128"}, at={@At(value="RETURN")})
    private void donut$soundChunk(class_2672 packet, CallbackInfo ci) {
        SoundCapture.forgetChunk(packet.method_11523(), packet.method_11524());
    }
}

