/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.donut.client.mixin;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.combat.AnchorMacroController;
import dev.donut.client.combat.CrystalAuraController;
import dev.donut.client.combat.TriggerbotController;
import dev.donut.client.freecam.FreecamController;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_310.class})
abstract class MinecraftMixin {
    MinecraftMixin() {
    }

    @Inject(method={"method_1508"}, at={@At(value="HEAD")})
    private void donut$clearActions(CallbackInfo ci) {
        if (FreecamController.enabled()) {
            FreecamController.getInstance().suppressActions((class_310)this);
        }
    }

    @Inject(method={"method_1583"}, at={@At(value="HEAD")}, cancellable=true)
    private void donut$useItem(CallbackInfo ci) {
        class_310 client = (class_310)this;
        if (MinecraftMixin.donut$automationBlocksInput() || AnchorMacroController.consumeUse(client) || CrystalAuraController.consumeUse(client)) {
            ci.cancel();
        }
    }

    @Inject(method={"method_1511", "method_1590"}, at={@At(value="HEAD")}, cancellable=true)
    private void donut$blockInteractions(CallbackInfo ci) {
        if (MinecraftMixin.donut$automationBlocksInput()) {
            ci.cancel();
        }
    }

    @Inject(method={"method_1536"}, at={@At(value="HEAD")}, cancellable=true)
    private void donut$blockAttack(CallbackInfoReturnable<Boolean> cir) {
        if (MinecraftMixin.donut$automationBlocksInput()) {
            cir.setReturnValue((Object)false);
        } else {
            TriggerbotController.noteManualAttack();
        }
    }

    private static boolean donut$automationBlocksInput() {
        return FreecamController.enabled() || AutoBuilderController.get().isRunning() || BuilderPlacement.placing();
    }
}

