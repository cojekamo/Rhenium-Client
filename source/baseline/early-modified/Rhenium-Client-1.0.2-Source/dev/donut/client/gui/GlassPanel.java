/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  com.mojang.blaze3d.vertex.VertexFormatElement
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10799
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_12137
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package dev.donut.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_12137;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

@Environment(value=EnvType.CLIENT)
public final class GlassPanel {
    private static final VertexFormat FORMAT = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("Color", VertexFormatElement.COLOR).add("UV0", VertexFormatElement.UV0).add("UV1", VertexFormatElement.UV1).add("UV2", VertexFormatElement.UV2).build();
    private static final RenderPipeline GLASS = class_10799.method_67887((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56863}).withLocation(GlassPanel.id("pipeline/glass")).withVertexShader(GlassPanel.id("core/glass")).withFragmentShader(GlassPanel.id("core/glass")).withSampler("Sampler0").withVertexFormat(FORMAT, VertexFormat.class_5596.field_27382).withCull(false).withDepthWrite(false).build());
    private static final RenderPipeline BLUR_HORIZONTAL = GlassPanel.blurPipeline("glass_blur_horizontal", true);
    private static final RenderPipeline BLUR_VERTICAL = GlassPanel.blurPipeline("glass_blur_vertical", false);
    private static GpuTexture horizontal;
    private static GpuTexture blurred;
    private static GpuTextureView horizontalView;
    private static GpuTextureView blurredView;
    private static boolean requested;

    private GlassPanel() {
    }

    public static void initialize() {
    }

    public static void draw(class_332 g, float x, float y, float w, float h, float radius, int color, float frost) {
        GlassPanel.drawGradient(g, x, y, w, h, radius, color, color, frost);
    }

    public static void drawGradient(class_332 g, float x, float y, float w, float h, float radius, int topColor, int bottomColor, float frost) {
        if (w <= 0.0f || h <= 0.0f || (topColor | bottomColor) >>> 24 == 0) {
            return;
        }
        Panel state = new Panel(g, x, y, w, h, radius, topColor, bottomColor, frost);
        if (state.bounds == null || state.bounds.comp_1196() <= 0 || state.bounds.comp_1197() <= 0) {
            return;
        }
        requested = true;
        g.field_59826.method_70919((class_11244)state);
    }

    public static void prepareScene() {
        if (!requested) {
            GlassPanel.releaseTextures();
            return;
        }
        requested = false;
        RenderSystem.assertOnRenderThread();
        GpuTextureView scene = class_310.method_1551().method_1522().method_71639();
        if (scene == null) {
            return;
        }
        int w = Math.max(1, (scene.getWidth(0) + 1) / 2);
        int h = Math.max(1, (scene.getHeight(0) + 1) / 2);
        if (blurred == null || blurred.getWidth(0) != w || blurred.getHeight(0) != h) {
            GlassPanel.releaseTextures();
            int usage = 12;
            GpuDevice device = RenderSystem.getDevice();
            horizontal = device.createTexture("Donut glass horizontal", usage, TextureFormat.RGBA8, w, h, 1, 1);
            horizontalView = device.createTextureView(horizontal);
            blurred = device.createTexture("Donut glass scene", usage, TextureFormat.RGBA8, w, h, 1, 1);
            blurredView = device.createTextureView(blurred);
        }
        GlassPanel.blur(BLUR_HORIZONTAL, scene, horizontalView);
        GlassPanel.blur(BLUR_VERTICAL, horizontalView, blurredView);
    }

    public static void close() {
        requested = false;
        GlassPanel.releaseTextures();
    }

    private static void blur(RenderPipeline pipeline, GpuTextureView source, GpuTextureView destination) {
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Donut glass frost", destination, OptionalInt.empty());){
            pass.setPipeline(pipeline);
            pass.bindTexture("Sampler0", source, RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
            pass.draw(0, 3);
        }
    }

    private static void releaseTextures() {
        if (horizontalView != null) {
            horizontalView.close();
        }
        if (blurredView != null) {
            blurredView.close();
        }
        if (horizontal != null) {
            horizontal.close();
        }
        if (blurred != null) {
            blurred.close();
        }
        blurredView = null;
        horizontalView = null;
        blurred = null;
        horizontal = null;
    }

    private static RenderPipeline blurPipeline(String name, boolean horizontal) {
        return class_10799.method_67887((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(GlassPanel.id("pipeline/" + name)).withVertexShader("core/screenquad").withFragmentShader(GlassPanel.id("core/glass_blur")).withShaderDefine(horizontal ? "HORIZONTAL" : "VERTICAL").withSampler("Sampler0").withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build());
    }

    private static class_2960 id(String path) {
        return class_2960.method_60655((String)"donut", (String)path);
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Panel
    implements class_11244 {
        private final Matrix3x2fc pose;
        private final class_8030 scissor;
        private final class_8030 bounds;
        private final float x;
        private final float y;
        private final float w;
        private final float h;
        private final float fringe;
        private final int topColor;
        private final int bottomColor;
        private final int packedWidth;
        private final int packedHeight;
        private final int packedRadius;
        private final int packedFrost;

        private Panel(class_332 g, float x, float y, float w, float h, float radius, int topColor, int bottomColor, float frost) {
            this.pose = new Matrix3x2f((Matrix3x2fc)g.method_51448());
            this.scissor = g.field_44659.method_70863();
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.topColor = topColor;
            this.bottomColor = bottomColor;
            double scale = Math.min(Math.hypot(this.pose.m00(), this.pose.m01()), Math.hypot(this.pose.m10(), this.pose.m11())) * (double)class_310.method_1551().method_22683().method_4495();
            this.fringe = (float)(1.0 / Math.max(0.01, scale));
            this.packedWidth = Math.clamp((long)Math.round(w * 16.0f), 1, Short.MAX_VALUE);
            this.packedHeight = Math.clamp((long)Math.round(h * 16.0f), 1, Short.MAX_VALUE);
            this.packedRadius = Math.clamp((long)Math.round(Math.clamp(radius, 0.0f, Math.min(w, h) / 2.0f) * 64.0f), 0, Short.MAX_VALUE);
            this.packedFrost = Math.round(Math.clamp(frost, 0.0f, 1.0f) * 1024.0f);
            int left = (int)Math.floor(x - this.fringe);
            int top = (int)Math.floor(y - this.fringe);
            class_8030 box = new class_8030(left, top, (int)Math.ceil(x + w + this.fringe) - left, (int)Math.ceil(y + h + this.fringe) - top).method_71523(this.pose);
            this.bounds = this.scissor == null ? box : this.scissor.method_49701(box);
        }

        public void method_70917(class_4588 consumer) {
            this.vertex(consumer, -this.fringe, -this.fringe);
            this.vertex(consumer, -this.fringe, this.h + this.fringe);
            this.vertex(consumer, this.w + this.fringe, this.h + this.fringe);
            this.vertex(consumer, this.w + this.fringe, -this.fringe);
        }

        private void vertex(class_4588 consumer, float u, float v) {
            consumer.method_70815(this.pose, this.x + u, this.y + v).method_39415(v < this.h / 2.0f ? this.topColor : this.bottomColor).method_22913(u, v).method_60796(this.packedWidth, this.packedHeight).method_22921(this.packedRadius, this.packedFrost);
        }

        public RenderPipeline comp_4055() {
            return GLASS;
        }

        public class_11231 comp_4056() {
            return class_11231.method_70900((GpuTextureView)blurredView, (class_12137)RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
        }

        public class_8030 comp_4069() {
            return this.scissor;
        }

        public class_8030 comp_4274() {
            return this.bounds;
        }
    }
}

