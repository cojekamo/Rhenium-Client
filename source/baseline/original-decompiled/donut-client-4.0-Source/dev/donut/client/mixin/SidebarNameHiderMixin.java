/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_266
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_5348
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import dev.donut.client.namehider.NameHiderController;
import dev.donut.client.namehider.ScoreboardBlur;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_5348;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_329.class})
abstract class SidebarNameHiderMixin {
    SidebarNameHiderMixin() {
    }

    @Inject(method={"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"}, at={@At(value="HEAD")})
    private void donut$beginSidebar(class_332 graphics, class_266 objective, CallbackInfo ci) {
        ScoreboardBlur.beginSidebar();
    }

    @Redirect(method={"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_25294(IIIII)V"), require=2)
    private void donut$recordSidebarBounds(class_332 graphics, int x1, int y1, int x2, int y2, int color) {
        graphics.method_25294(x1, y1, x2, y2, color);
        ScoreboardBlur.include(x1, y1, x2, y2);
    }

    @Inject(method={"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"}, at={@At(value="RETURN")})
    private void donut$blurSidebar(class_332 graphics, class_266 objective, CallbackInfo ci) {
        ScoreboardBlur.mark(graphics);
    }

    @ModifyArg(method={"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_51439(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;IIIZ)V"), index=1, require=3, expect=3, allow=3)
    private class_2561 donut$hideSidebarName(class_2561 text) {
        return NameHiderController.sanitize(text);
    }

    @ModifyArg(method={"method_1757(Lnet/minecraft/class_332;Lnet/minecraft/class_266;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_327;method_27525(Lnet/minecraft/class_5348;)I"), index=0, require=2, expect=2, allow=2)
    private class_5348 donut$measureSanitizedSidebar(class_5348 text) {
        class_5348 class_53482;
        if (text instanceof class_2561) {
            class_2561 component = (class_2561)text;
            class_53482 = NameHiderController.sanitize(component);
        } else {
            class_53482 = text;
        }
        return class_53482;
    }

    @ModifyArg(method={"method_55439(Lnet/minecraft/class_269;Lnet/minecraft/class_9022;Lnet/minecraft/class_9011;)Lnet/minecraft/class_329$class_9016;"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_327;method_27525(Lnet/minecraft/class_5348;)I"), index=0, require=1, expect=1, allow=1)
    private class_5348 donut$measureSanitizedSidebarScore(class_5348 text) {
        class_5348 class_53482;
        if (text instanceof class_2561) {
            class_2561 component = (class_2561)text;
            class_53482 = NameHiderController.sanitize(component);
        } else {
            class_53482 = text;
        }
        return class_53482;
    }
}

