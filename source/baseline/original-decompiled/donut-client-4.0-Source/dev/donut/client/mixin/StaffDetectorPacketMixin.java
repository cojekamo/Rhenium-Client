/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2639
 *  net.minecraft.class_2703
 *  net.minecraft.class_634
 *  net.minecraft.class_7828
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.staff.StaffDetectorController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2639;
import net.minecraft.class_2703;
import net.minecraft.class_634;
import net.minecraft.class_7828;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_634.class})
abstract class StaffDetectorPacketMixin {
    StaffDetectorPacketMixin() {
    }

    @Inject(method={"method_11113"}, at={@At(value="RETURN")})
    private void donut$staffRoster(class_2703 packet, CallbackInfo ci) {
        StaffDetectorController.rosterUpdated((class_634)this, packet);
    }

    @Inject(method={"method_45725"}, at={@At(value="RETURN")})
    private void donut$staffRemove(class_7828 packet, CallbackInfo ci) {
        StaffDetectorController.rosterRemoved((class_634)this, packet);
    }

    @Inject(method={"method_11081"}, at={@At(value="RETURN")})
    private void donut$staffSuggestions(class_2639 packet, CallbackInfo ci) {
        StaffDetectorController.suggestionsApplied((class_634)this, packet);
    }
}

