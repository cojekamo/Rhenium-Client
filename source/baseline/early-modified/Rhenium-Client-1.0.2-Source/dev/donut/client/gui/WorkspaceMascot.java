/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_332
 */
package dev.donut.client.gui;

import dev.donut.client.gui.SpectreMascotCanvas;
import dev.donut.client.gui.SpectreMascotRig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class WorkspaceMascot {
    private static final SpectreMascotRig RIG = new SpectreMascotRig();
    private static final SpectreMascotRig BRAND_RIG = new SpectreMascotRig();

    private WorkspaceMascot() {
    }

    public static void draw(class_332 g, float x, float y, float size, String moduleId) {
        WorkspaceMascot.draw(g, x, y, size, moduleId, false);
    }

    public static void draw(class_332 g, float x, float y, float size, String moduleId, boolean reducedMotion) {
        if (size <= 0.0f) {
            return;
        }
        SpectreMascotCanvas canvas = new SpectreMascotCanvas(g, x, y, size / 256.0f, 1.0f);
        RIG.draw((SpectreMascotRig.Canvas)canvas, moduleId == null ? "idle" : moduleId, System.nanoTime() / 1000000L, reducedMotion);
        canvas.submit(g);
    }

    public static void drawBrand(class_332 g, float cx, float cy, float size, float alpha) {
        WorkspaceMascot.drawBrand(g, cx, cy, size, alpha, false);
    }

    public static void drawBrand(class_332 g, float cx, float cy, float size, float alpha, boolean reducedMotion) {
        if (size <= 0.0f || alpha <= 0.0f) {
            return;
        }
        float scale = size / 120.0f;
        SpectreMascotCanvas canvas = new SpectreMascotCanvas(g, cx - 128.0f * scale, cy - 142.0f * scale, scale, alpha);
        BRAND_RIG.draw((SpectreMascotRig.Canvas)canvas, "idle", System.nanoTime() / 1000000L, reducedMotion);
        canvas.submit(g);
    }
}

