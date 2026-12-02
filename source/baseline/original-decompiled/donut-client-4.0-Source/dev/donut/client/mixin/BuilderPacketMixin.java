/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_2626
 *  net.minecraft.class_2637
 *  net.minecraft.class_2680
 *  net.minecraft.class_2708
 *  net.minecraft.class_4463
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.combat.AnchorMacroController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2680;
import net.minecraft.class_2708;
import net.minecraft.class_4463;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_634.class})
abstract class BuilderPacketMixin {
    BuilderPacketMixin() {
    }

    @Inject(method={"method_11136"}, at={@At(value="RETURN")})
    private void donut$block(class_2626 packet, CallbackInfo ci) {
        AutoBuilderController.get().serverBlockUpdate(packet.method_11309(), packet.method_11308());
        AnchorMacroController.blockUpdated(packet.method_11309(), packet.method_11308());
    }

    @Inject(method={"method_11100"}, at={@At(value="RETURN")})
    private void donut$section(class_2637 packet, CallbackInfo ci) {
        AutoBuilderController builder = AutoBuilderController.get();
        packet.method_30621((pos, state) -> {
            builder.serverBlockUpdate((class_2338)pos, (class_2680)state);
            AnchorMacroController.blockUpdated(pos, state);
        });
    }

    @Inject(method={"method_21707"}, at={@At(value="RETURN")})
    private void donut$ack(class_4463 packet, CallbackInfo ci) {
        AutoBuilderController.get().serverAcknowledged(packet.comp_633());
        AnchorMacroController.acknowledged(packet.comp_633());
    }

    @Inject(method={"method_11157"}, at={@At(value="RETURN")})
    private void donut$correction(class_2708 packet, CallbackInfo ci) {
        AutoBuilderController.get().positionCorrected();
    }
}

