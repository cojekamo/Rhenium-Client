/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 */
package dev.donut.client.gui;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_327;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class AutoBuilderHud {
    private AutoBuilderHud() {
    }

    public static void render(class_332 g, class_327 font, int height, ClientConfig config) {
        Object reason;
        AutoBuilderController builder = AutoBuilderController.get();
        if (builder.schematic() == null || !builder.previewVisible() && builder.status() != AutoBuilderController.Status.RUNNING && builder.status() != AutoBuilderController.Status.PAUSED) {
            return;
        }
        int y = 12;
        String status = "AutoBuilder  " + builder.status().name().toLowerCase(Locale.ROOT) + "  " + Math.round(builder.progress() * 100.0) + "%";
        Object object = reason = BuilderPlacement.placing() ? BuilderPlacement.hint() : builder.reason();
        while (UiPaint.width(font, (String)reason) > 300 && ((String)reason).length() > 4) {
            reason = ((String)reason).substring(0, ((String)reason).length() - 4) + "...";
        }
        int w = Math.max(210, Math.max(UiPaint.width(font, status), UiPaint.width(font, (String)reason)) + 20);
        UiPaint.round(g, 9, y, w, 45, 7, -636481257);
        UiPaint.text(g, font, status, 19, y + 8, -986378);
        UiPaint.smallText(g, font, (String)reason, 19.0f, y + 22, -4934456);
        UiPaint.round(g, 19, y + 36, w - 20, 2, 1, -13619136);
        UiPaint.round(g, 19, y + 36, (int)((double)(w - 20) * Math.clamp(builder.progress(), 0.0, 1.0)), 2, 1, 0xFF000000 | config.accentColor);
    }
}

