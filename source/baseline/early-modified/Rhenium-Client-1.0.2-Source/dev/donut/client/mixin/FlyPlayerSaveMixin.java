/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1656
 *  net.minecraft.class_1656$class_11347
 *  net.minecraft.class_1657
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package dev.donut.client.mixin;

import dev.donut.client.fly.FlyController;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1656;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_1657.class})
abstract class FlyPlayerSaveMixin {
    FlyPlayerSaveMixin() {
    }

    @Redirect(method={"method_5652"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1656;method_71387()Lnet/minecraft/class_1656$class_11347;"))
    private class_1656.class_11347 donut$saveNormalFlightAbilities(class_1656 abilities) {
        return FlyController.abilitiesForSave((class_1657)this, abilities);
    }
}

