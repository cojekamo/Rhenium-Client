/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10789
 *  net.minecraft.class_10799
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package dev.donut.client.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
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
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10789;
import net.minecraft.class_10799;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class GuiBlurRegion {
    private static final RenderPipeline HORIZONTAL = GuiBlurRegion.pipeline("hotbar_horizontal", "HORIZONTAL", false);
    private static final RenderPipeline VERTICAL = GuiBlurRegion.pipeline("hotbar_vertical", "VERTICAL", false);
    private static final RenderPipeline EXTRA_HORIZONTAL = GuiBlurRegion.pipeline("hotbar_horizontal_extra", "HORIZONTAL", false, true);
    private static final RenderPipeline EXTRA_VERTICAL = GuiBlurRegion.pipeline("hotbar_vertical_extra", "VERTICAL", false, true);
    private static final RenderPipeline COMPOSITE = GuiBlurRegion.pipeline("hotbar_composite", "COMPOSITE", true);
    private final String name;
    private GpuTexture horizontal;
    private GpuTexture blurred;
    private GpuTextureView horizontalView;
    private GpuTextureView blurredView;
    private GpuBuffer information;
    private int left;
    private int bottom;
    private int width;
    private int height;
    private int guiWidth;
    private int guiHeight;
    private boolean active;

    public boolean isActive() {
        return this.active;
    }

    public void clear() {
        this.active = false;
    }

    public GuiBlurRegion(String name) {
        this.name = name;
    }

    public void setBounds(class_332 graphics, int x, int y, int w, int h) {
        int x1 = Math.max(0, x);
        int y1 = Math.max(0, y);
        int x2 = Math.min(graphics.method_51421(), x + w);
        int y2 = Math.min(graphics.method_51443(), y + h);
        this.guiWidth = x2 - x1;
        this.guiHeight = y2 - y1;
        this.active = this.guiWidth > 0 && this.guiHeight > 0;
        int scale = class_310.method_1551().method_22683().method_4495();
        this.left = x1 * scale;
        this.bottom = (graphics.method_51443() - y2) * scale;
        this.width = this.guiWidth * scale;
        this.height = this.guiHeight * scale;
    }

    public void apply(GpuTextureView scene, float amount) {
        this.width = Math.min(this.width, scene.getWidth(0) - this.left);
        this.height = Math.min(this.height, scene.getHeight(0) - this.bottom);
        if (!this.active || this.width <= 0 || this.height <= 0) {
            return;
        }
        this.allocate();
        ByteBuffer data = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder());
        float extraRadius = (float)Math.sqrt(Math.max(0.0f, amount * amount - 1.0f));
        data.putFloat((float)this.left / (float)scene.getWidth(0)).putFloat((float)this.bottom / (float)scene.getHeight(0)).putFloat((float)this.width / (float)scene.getWidth(0)).putFloat((float)this.height / (float)scene.getHeight(0)).putFloat(1.0f / (float)this.guiWidth).putFloat(1.0f / (float)this.guiHeight).putFloat(Math.min(1.0f, amount)).putFloat(extraRadius).flip();
        RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.information.slice(), data);
        this.pass(HORIZONTAL, scene, this.horizontalView, false);
        this.pass(VERTICAL, this.horizontalView, this.blurredView, false);
        if (amount > 1.0f) {
            this.pass(EXTRA_HORIZONTAL, this.blurredView, this.horizontalView, false);
            this.pass(EXTRA_VERTICAL, this.horizontalView, this.blurredView, false);
        }
        this.pass(COMPOSITE, this.blurredView, scene, true);
    }

    private void allocate() {
        if (this.horizontal != null && this.horizontal.getWidth(0) == this.guiWidth && this.horizontal.getHeight(0) == this.guiHeight) {
            return;
        }
        this.release();
        GpuDevice device = RenderSystem.getDevice();
        int usage = 12;
        this.horizontal = device.createTexture("Donut " + this.name + " horizontal", usage, TextureFormat.RGBA8, this.guiWidth, this.guiHeight, 1, 1);
        this.horizontalView = device.createTextureView(this.horizontal);
        this.blurred = device.createTexture("Donut " + this.name + " blurred", usage, TextureFormat.RGBA8, this.guiWidth, this.guiHeight, 1, 1);
        this.blurredView = device.createTextureView(this.blurred);
        this.information = device.createBuffer(() -> "Donut " + this.name + " bounds", 136, 32L);
    }

    private void pass(RenderPipeline pipeline, GpuTextureView source, GpuTextureView target, boolean composite) {
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Donut " + this.name + " blur", target, OptionalInt.empty());){
            pass.setPipeline(pipeline);
            pass.setUniform("HotbarInfo", this.information);
            pass.bindTexture("Sampler0", source, RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
            if (composite) {
                pass.enableScissor(this.left, this.bottom, this.width, this.height);
            }
            pass.draw(0, 3);
        }
    }

    public void release() {
        if (this.horizontalView != null) {
            this.horizontalView.close();
        }
        if (this.blurredView != null) {
            this.blurredView.close();
        }
        if (this.horizontal != null) {
            this.horizontal.close();
        }
        if (this.blurred != null) {
            this.blurred.close();
        }
        if (this.information != null) {
            this.information.close();
        }
        this.blurredView = null;
        this.horizontalView = null;
        this.blurred = null;
        this.horizontal = null;
        this.information = null;
    }

    private static RenderPipeline pipeline(String name, String define, boolean composite) {
        return GuiBlurRegion.pipeline(name, define, composite, false);
    }

    private static RenderPipeline pipeline(String name, String define, boolean composite, boolean extra) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(GuiBlurRegion.id("pipeline/" + name)).withVertexShader("core/screenquad").withFragmentShader(GuiBlurRegion.id("core/hotbar_blur")).withShaderDefine(define).withSampler("Sampler0").withUniform("HotbarInfo", class_10789.field_60031).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false);
        if (extra) {
            builder.withShaderDefine("EXTRA_BLUR").withShaderDefine("LOCAL_SOURCE");
        }
        if (composite) {
            builder.withBlend(BlendFunction.TRANSLUCENT);
        }
        return class_10799.method_67887((RenderPipeline)builder.build());
    }

    private static class_2960 id(String path) {
        return class_2960.method_60655((String)"donut", (String)path);
    }
}

