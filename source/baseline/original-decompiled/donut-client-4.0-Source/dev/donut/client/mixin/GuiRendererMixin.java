/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5595
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_11228
 *  net.minecraft.class_11244
 *  net.minecraft.class_276
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package dev.donut.client.mixin;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.donut.client.gui.GlassPanel;
import dev.donut.client.hotbar.HotbarBlur;
import dev.donut.client.namehider.ScoreboardBlur;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11228;
import net.minecraft.class_11244;
import net.minecraft.class_276;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_11228.class})
abstract class GuiRendererMixin {
    @Shadow
    @Final
    private List<?> field_60310;
    @Unique
    private int donut$hotbarDrawIndex = -1;
    @Unique
    private int donut$itemNameDrawIndex = -1;
    @Unique
    private int donut$scoreboardDrawIndex = -1;

    GuiRendererMixin() {
    }

    @Shadow
    private void method_71289(Supplier<String> name, class_276 target, GpuBufferSlice fog, GpuBufferSlice transforms, GpuBuffer indices, VertexFormat.class_5595 indexType, int start, int end) {
        throw new AssertionError();
    }

    @Inject(method={"method_70890"}, at={@At(value="HEAD")})
    private void donut$prepareGlass(GpuBufferSlice fog, CallbackInfo ci) {
        this.donut$hotbarDrawIndex = -1;
        this.donut$itemNameDrawIndex = -1;
        this.donut$scoreboardDrawIndex = -1;
        HotbarBlur.beforeRender();
        ScoreboardBlur.beforeRender();
        GlassPanel.prepareScene();
    }

    @Inject(method={"method_71287"}, at={@At(value="TAIL")})
    private void donut$recordHotbarBoundary(class_11244 state, CallbackInfo ci) {
        if (state.comp_4055() == HotbarBlur.markerPipeline()) {
            this.donut$hotbarDrawIndex = this.field_60310.size();
        } else if (state.comp_4055() == HotbarBlur.itemNameMarkerPipeline()) {
            this.donut$itemNameDrawIndex = this.field_60310.size();
        } else if (state.comp_4055() == ScoreboardBlur.markerPipeline()) {
            this.donut$scoreboardDrawIndex = this.field_60310.size();
        }
    }

    @Redirect(method={"method_71291"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11228;method_71289(Ljava/util/function/Supplier;Lnet/minecraft/class_276;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$class_5595;II)V"))
    private void donut$blurAfterHotbar(class_11228 renderer, Supplier<String> name, class_276 target, GpuBufferSlice fog, GpuBufferSlice transforms, GpuBuffer indices, VertexFormat.class_5595 indexType, int start, int end) {
        int scoreboard;
        int cursor = start;
        int hotbar = this.donut$hotbarDrawIndex;
        int itemName = this.donut$itemNameDrawIndex;
        if (hotbar >= cursor && hotbar < end) {
            if (cursor < hotbar) {
                this.method_71289(name, target, fog, transforms, indices, indexType, cursor, hotbar);
            }
            HotbarBlur.apply(false);
            this.donut$hotbarDrawIndex = -1;
            cursor = hotbar;
        }
        if (itemName >= cursor && itemName < end) {
            if (cursor < itemName) {
                this.method_71289(name, target, fog, transforms, indices, indexType, cursor, itemName);
            }
            HotbarBlur.apply(true);
            this.donut$itemNameDrawIndex = -1;
            cursor = itemName;
        }
        if ((scoreboard = this.donut$scoreboardDrawIndex) >= cursor && scoreboard < end) {
            if (cursor < scoreboard) {
                this.method_71289(name, target, fog, transforms, indices, indexType, cursor, scoreboard);
            }
            ScoreboardBlur.apply();
            this.donut$scoreboardDrawIndex = -1;
            cursor = scoreboard;
        }
        if (cursor < end) {
            this.method_71289(name, target, fog, transforms, indices, indexType, cursor, end);
        }
    }

    @Inject(method={"close"}, at={@At(value="HEAD")})
    private void donut$closeGlass(CallbackInfo ci) {
        HotbarBlur.close();
        ScoreboardBlur.close();
        GlassPanel.close();
    }
}

