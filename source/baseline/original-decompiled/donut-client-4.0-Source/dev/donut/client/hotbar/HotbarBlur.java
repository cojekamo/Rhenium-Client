/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10799
 *  net.minecraft.class_1297
 *  net.minecraft.class_1306
 *  net.minecraft.class_1657
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package dev.donut.client.hotbar;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.render.GuiBlurRegion;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_1297;
import net.minecraft.class_1306;
import net.minecraft.class_1657;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class HotbarBlur {
    private static final RenderPipeline MARKER = class_10799.method_67887((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56863}).withLocation(HotbarBlur.id("pipeline/hotbar_boundary")).build());
    private static final RenderPipeline NAME_MARKER = class_10799.method_67887((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56863}).withLocation(HotbarBlur.id("pipeline/item_name_boundary")).build());
    private static HotbarBlur instance;
    private final ClientConfig config;
    private static final GuiBlurRegion hotbar;
    private static final GuiBlurRegion itemName;
    private static boolean requested;
    private static float amount;

    public HotbarBlur(ClientConfig config) {
        this.config = config;
        instance = this;
    }

    public static boolean isEnabled() {
        return instance != null && HotbarBlur.instance.config.hotbar.enabled;
    }

    public static boolean hideHeldItems() {
        return HotbarBlur.isEnabled() && HotbarBlur.instance.config.hotbar.hideHeldItems;
    }

    public static RenderPipeline markerPipeline() {
        return MARKER;
    }

    public static RenderPipeline itemNameMarkerPipeline() {
        return NAME_MARKER;
    }

    public static void beginFrame() {
        requested = false;
        hotbar.clear();
        itemName.clear();
    }

    public static void mark(class_332 graphics) {
        class_1297 class_12972;
        class_310 client = class_310.method_1551();
        if (!HotbarBlur.isEnabled() || client.field_1690.field_1842 || !((class_12972 = client.method_1560()) instanceof class_1657)) {
            return;
        }
        class_1657 player = (class_1657)class_12972;
        amount = (float)Math.clamp((long)HotbarBlur.instance.config.hotbar.blurPercent, 0, 140) / 100.0f;
        if (amount == 0.0f) {
            return;
        }
        int center = graphics.method_51421() / 2;
        int x1 = center - 92;
        int x2 = center + 92;
        if (!player.method_6079().method_7960()) {
            if (player.method_6068() == class_1306.field_6183) {
                x1 = center - 121;
            } else {
                x2 = center + 121;
            }
        }
        hotbar.setBounds(graphics, x1, graphics.method_51443() - 28, x2 - x1, 28);
        requested = hotbar.isActive();
        if (requested) {
            HotbarBlur.boundary(graphics, MARKER);
        }
    }

    public static void markSelectedItemName(class_332 graphics, int x, int y, int textWidth) {
        if (!requested) {
            return;
        }
        itemName.setBounds(graphics, x - 4, y - 2, textWidth + 8, 13);
        if (itemName.isActive()) {
            HotbarBlur.boundary(graphics, NAME_MARKER);
        }
    }

    private static void boundary(class_332 graphics, RenderPipeline marker) {
        graphics.method_71048();
        graphics.method_48196(marker, 0, 0, 1, 1, 0);
        graphics.method_71048();
    }

    public static void beforeRender() {
        if (!requested) {
            HotbarBlur.close();
        } else if (!itemName.isActive()) {
            itemName.release();
        }
    }

    public static void apply(boolean selectedItemName) {
        if (!requested) {
            return;
        }
        RenderSystem.assertOnRenderThread();
        GpuTextureView scene = class_310.method_1551().method_1522().method_71639();
        if (scene == null) {
            return;
        }
        (selectedItemName ? itemName : hotbar).apply(scene, amount);
        if (selectedItemName || !itemName.isActive()) {
            requested = false;
        }
    }

    public static void close() {
        requested = false;
        hotbar.release();
        itemName.release();
    }

    private static class_2960 id(String path) {
        return class_2960.method_60655((String)"donut", (String)path);
    }

    static {
        hotbar = new GuiBlurRegion("hotbar");
        itemName = new GuiBlurRegion("selected item name");
    }
}

