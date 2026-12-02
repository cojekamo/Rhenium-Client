/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  com.mojang.blaze3d.vertex.VertexFormatElement
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10799
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_12137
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
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_12137;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

@Environment(value=EnvType.CLIENT)
final class ProgressBarShader {
    private static final VertexFormat FORMAT = VertexFormat.builder().add("Position", VertexFormatElement.POSITION).add("Color", VertexFormatElement.COLOR).add("UV0", VertexFormatElement.UV0).add("UV1", VertexFormatElement.UV1).add("UV2", VertexFormatElement.UV2).build();
    private static final RenderPipeline PIPELINE = class_10799.method_67887((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56863}).withLocation(ProgressBarShader.id("pipeline/progress_bar")).withVertexShader(ProgressBarShader.id("core/progress_bar")).withFragmentShader(ProgressBarShader.id("core/progress_bar")).withSampler("Sampler0").withVertexFormat(FORMAT, VertexFormat.class_5596.field_27382).withCull(false).withDepthWrite(false).build());

    private ProgressBarShader() {
    }

    static void initialize() {
    }

    static void panel(class_332 graphics, float x, float y, float width, float height, class_2960 texture) {
        ProgressBarShader.submit(graphics, x, y, width, height, -1, texture, 1);
    }

    static void hexagon(class_332 graphics, float x, float y, float width, float height, int color, class_2960 texture, boolean completed) {
        ProgressBarShader.submit(graphics, x, y, width, height, color, texture, completed ? 2 : 0);
    }

    static void counter(class_332 graphics, float x, float y, float width, float height, class_2960 texture, boolean shinyOutline) {
        ProgressBarShader.submit(graphics, x, y, width, height, -1, texture, shinyOutline ? 12 : 4);
    }

    static void timer(class_332 graphics, float x, float y, float width, float height, class_2960 texture) {
        ProgressBarShader.submit(graphics, x, y, width, height, -1, texture, 16);
    }

    private static void submit(class_332 graphics, float x, float y, float width, float height, int color, class_2960 texture, int flags) {
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        Element element = new Element(graphics, x, y, width, height, color, texture, flags);
        if (element.bounds != null && element.bounds.comp_1196() > 0 && element.bounds.comp_1197() > 0) {
            graphics.field_59826.method_70919((class_11244)element);
        }
    }

    private static class_2960 id(String path) {
        return class_2960.method_60655((String)"donut", (String)path);
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Element
    implements class_11244 {
        private final Matrix3x2fc pose;
        private final class_8030 scissor;
        private final class_8030 bounds;
        private final class_11231 texture;
        private final float x;
        private final float y;
        private final float width;
        private final float height;
        private final float fringe;
        private final int color;
        private final int packedWidth;
        private final int packedHeight;
        private final int animation;
        private final int flags;

        private Element(class_332 graphics, float x, float y, float width, float height, int color, class_2960 texture, int flags) {
            this.pose = new Matrix3x2f((Matrix3x2fc)graphics.method_51448());
            this.scissor = graphics.field_44659.method_70863();
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.color = color;
            this.flags = flags;
            double scale = Math.min(Math.hypot(this.pose.m00(), this.pose.m01()), Math.hypot(this.pose.m10(), this.pose.m11())) * (double)class_310.method_1551().method_22683().method_4495();
            this.fringe = (float)(1.0 / Math.max(0.01, scale));
            this.packedWidth = Math.clamp((long)Math.round(width * 16.0f), 1, Short.MAX_VALUE);
            this.packedHeight = Math.clamp((long)Math.round(height * 16.0f), 1, Short.MAX_VALUE);
            this.animation = (int)(Math.floorMod(System.nanoTime(), 16000000000L) * 1024L / 1000000000L);
            GpuTextureView view = class_310.method_1551().method_1531().method_4619(texture).method_71659();
            this.texture = class_11231.method_70900((GpuTextureView)view, (class_12137)RenderSystem.getSamplerCache().method_75294(FilterMode.NEAREST));
            int left = (int)Math.floor(x - this.fringe);
            int top = (int)Math.floor(y - this.fringe);
            class_8030 box = new class_8030(left, top, (int)Math.ceil(x + width + this.fringe) - left, (int)Math.ceil(y + height + this.fringe) - top).method_71523(this.pose);
            this.bounds = this.scissor == null ? box : this.scissor.method_49701(box);
        }

        public void method_70917(class_4588 consumer) {
            this.vertex(consumer, -this.fringe, -this.fringe);
            this.vertex(consumer, -this.fringe, this.height + this.fringe);
            this.vertex(consumer, this.width + this.fringe, this.height + this.fringe);
            this.vertex(consumer, this.width + this.fringe, -this.fringe);
        }

        private void vertex(class_4588 consumer, float u, float v) {
            consumer.method_70815(this.pose, this.x + u, this.y + v).method_39415(this.color).method_22913(u, v).method_60796(this.packedWidth, this.packedHeight).method_22921(this.animation, this.flags);
        }

        public RenderPipeline comp_4055() {
            return PIPELINE;
        }

        public class_11231 comp_4056() {
            return this.texture;
        }

        public class_8030 comp_4069() {
            return this.scissor;
        }

        public class_8030 comp_4274() {
            return this.bounds;
        }
    }
}

