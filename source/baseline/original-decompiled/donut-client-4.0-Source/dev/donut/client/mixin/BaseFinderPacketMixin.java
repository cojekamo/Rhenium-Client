/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2626
 *  net.minecraft.class_2637
 *  net.minecraft.class_2666
 *  net.minecraft.class_2672
 *  net.minecraft.class_2676
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.amethyst.AmethystScanner;
import dev.donut.client.chunkfinder.ChunkFinderScanner;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2666;
import net.minecraft.class_2672;
import net.minecraft.class_2676;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_634.class})
abstract class BaseFinderPacketMixin {
    BaseFinderPacketMixin() {
    }

    @Inject(method={"method_11128"}, at={@At(value="RETURN")})
    private void donut$chunk(class_2672 packet, CallbackInfo ci) {
        ChunkFinderScanner.packetApplied(packet);
        AmethystScanner.packetApplied(packet);
        ChunkFinderScanner.lightQueued(class_310.method_1551().field_1687, packet.method_11523(), packet.method_11524());
    }

    @Inject(method={"method_11143"}, at={@At(value="RETURN")})
    private void donut$light(class_2676 packet, CallbackInfo ci) {
        ChunkFinderScanner.lightQueued(class_310.method_1551().field_1687, packet.method_11558(), packet.method_11554());
    }

    @Inject(method={"method_11136"}, at={@At(value="RETURN")})
    private void donut$block(class_2626 packet, CallbackInfo ci) {
        ChunkFinderScanner.packetApplied(packet);
        AmethystScanner.packetApplied(packet);
    }

    @Inject(method={"method_11100"}, at={@At(value="RETURN")})
    private void donut$section(class_2637 packet, CallbackInfo ci) {
        ChunkFinderScanner.packetApplied(packet);
        AmethystScanner.packetApplied(packet);
    }

    @Inject(method={"method_11107"}, at={@At(value="RETURN")})
    private void donut$forget(class_2666 packet, CallbackInfo ci) {
        ChunkFinderScanner.packetApplied(packet);
        AmethystScanner.packetApplied(packet);
    }
}

