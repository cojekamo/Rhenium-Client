/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package dev.donut.client.namehider;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.donut.client.namehider.NameHiderController;
import dev.donut.client.render.GuiBlurRegion;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class ScoreboardBlur {
    private static final RenderPipeline MARKER = class_10799.method_67887((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56863}).withLocation(class_2960.method_60655((String)"donut", (String)"pipeline/scoreboard_boundary")).build());
    private static final GuiBlurRegion region = new GuiBlurRegion("scoreboard");
    private static boolean requested;
    private static int left;
    private static int top;
    private static int right;
    private static int bottom;

    private ScoreboardBlur() {
    }

    public static RenderPipeline markerPipeline() {
        return MARKER;
    }

    public static void beginFrame() {
        requested = false;
        region.clear();
    }

    public static void beginSidebar() {
        top = Integer.MAX_VALUE;
        left = Integer.MAX_VALUE;
        bottom = Integer.MIN_VALUE;
        right = Integer.MIN_VALUE;
    }

    public static void include(int x1, int y1, int x2, int y2) {
        if (!NameHiderController.blurScoreboard()) {
            return;
        }
        left = Math.min(left, Math.min(x1, x2));
        right = Math.max(right, Math.max(x1, x2));
        top = Math.min(top, Math.min(y1, y2));
        bottom = Math.max(bottom, Math.max(y1, y2));
    }

    public static void mark(class_332 graphics) {
        if (!NameHiderController.blurScoreboard() || right <= left || bottom <= top) {
            return;
        }
        region.setBounds(graphics, left, top, right - left, bottom - top);
        requested = region.isActive();
        if (requested) {
            graphics.method_71048();
            graphics.method_48196(MARKER, 0, 0, 1, 1, 0);
            graphics.method_71048();
        }
    }

    public static void beforeRender() {
        if (!requested) {
            region.release();
        }
    }

    public static void apply() {
        if (!requested) {
            return;
        }
        requested = false;
        GpuTextureView scene = class_310.method_1551().method_1522().method_71639();
        if (scene != null) {
            region.apply(scene, 1.4f);
        }
    }

    public static void close() {
        requested = false;
        region.release();
    }
}

