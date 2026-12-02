/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_5348
 *  org.joml.Matrix3x2fStack
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.gui.ProgressBarShader;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.progress.ProgressTimers;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5348;
import org.joml.Matrix3x2fStack;

@Environment(value=EnvType.CLIENT)
public final class ProgressBarHud {
    public static final int WIDTH = 216;
    public static final int HEX_HEIGHT = 80;
    public static final int HEIGHT = 132;
    public static final int TIMER_X = 14;
    public static final int TIMER_Y = 78;
    public static final int TIMER_WIDTH = 56;
    public static final int TIMER_HEIGHT = 18;
    public static final int TIMER_SPACING = 66;
    public static final int COUNTER_X = 15;
    public static final int COUNTER_Y = 102;
    public static final int COUNTER_WIDTH = 186;
    public static final int COUNTER_HEIGHT = 24;
    private static final int MARGIN = 4;
    private static final class_2960[] ICONS = new class_2960[]{ProgressBarHud.icon("grass_block"), ProgressBarHud.icon("netherrack"), ProgressBarHud.icon("end_portal_frame")};
    private static final int[] COLORS = new int[]{-6625614, -26497, -3953153};

    private ProgressBarHud() {
    }

    public static void initialize() {
        ProgressBarShader.initialize();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void render(class_332 graphics, ClientConfig config, int completedStages) {
        Bounds bounds = ProgressBarHud.layout(graphics.method_51421(), graphics.method_51443(), config);
        completedStages = Math.clamp((long)completedStages, 0, 3);
        graphics.method_51448().pushMatrix();
        try {
            graphics.method_51448().translate(bounds.x(), bounds.y());
            graphics.method_51448().scale(bounds.scale(), bounds.scale());
            if (config.progressBar.shinyOutline) {
                ProgressBarShader.panel(graphics, 0.0f, 0.0f, 216.0f, 132.0f, ICONS[0]);
            }
            for (int i = 0; i < ICONS.length; ++i) {
                ProgressBarShader.hexagon(graphics, 8 + i * 66, 0.0f, 68.0f, 80.0f, COLORS[i], ICONS[i], i < completedStages);
            }
            ProgressBarHud.renderTimers(graphics, config);
            ProgressBarHud.renderCounter(graphics, config);
        }
        finally {
            graphics.method_51448().popMatrix();
        }
    }

    private static void renderTimers(class_332 graphics, ClientConfig config) {
        class_327 font = class_310.method_1551().field_1772;
        float textScale = 0.8f;
        for (int i = 0; i < ICONS.length; ++i) {
            float x = 14 + i * 66;
            ProgressBarShader.timer(graphics, x, 78.0f, 56.0f, 18.0f, ICONS[0]);
            String time = ProgressTimers.formattedTime(config, i);
            int color = ProgressTimers.isExpired(config, i) ? -25953 : (ProgressTimers.isRunning(config, i) ? -1182980 : -5524026);
            float textX = x + (56.0f - (float)UiPaint.width(font, time) * textScale) / 2.0f;
            ProgressBarHud.hudText(graphics, font, time, textX, 87.0f, textScale, false, color);
        }
    }

    private static void renderCounter(class_332 graphics, ClientConfig config) {
        ProgressBarShader.counter(graphics, 15.0f, 102.0f, 186.0f, 24.0f, ICONS[0], config.progressBar.shinyOutline);
        class_327 font = class_310.method_1551().field_1772;
        String label = "Bases Found:";
        String value = Integer.toString(Math.clamp((long)config.progressBar.basesFound, 0, 999999));
        float labelScale = 0.85f;
        float valueScale = 1.05f;
        float gap = 8.0f;
        int labelWidth = font.method_27525((class_5348)UiPaint.label(label).method_27661().method_27694(style -> style.method_10982(Boolean.valueOf(true))));
        int valueWidth = font.method_27525((class_5348)UiPaint.label(value).method_27661().method_27694(style -> style.method_10982(Boolean.valueOf(true))));
        float width = (float)labelWidth * labelScale + gap + (float)valueWidth * valueScale;
        float x = 15.0f + (186.0f - width) / 2.0f;
        float centerY = 114.0f;
        ProgressBarHud.hudText(graphics, font, label, x, centerY, labelScale, true, -657409);
        ProgressBarHud.hudText(graphics, font, value, x += (float)labelWidth * labelScale + gap, centerY, valueScale, true, -43691);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void hudText(class_332 graphics, class_327 font, String text, float x, float centerY, float scale, boolean bold, int color) {
        graphics.method_51448().pushMatrix();
        try {
            Matrix3x2fStack matrix3x2fStack = graphics.method_51448();
            Objects.requireNonNull(font);
            matrix3x2fStack.translate(x, centerY - 9.0f * scale / 2.0f);
            graphics.method_51448().scale(scale, scale);
            if (bold) {
                UiPaint.strong(graphics, font, text, 0, 0, color);
            } else {
                UiPaint.text(graphics, font, text, 0, 0, color);
            }
        }
        finally {
            graphics.method_51448().popMatrix();
        }
    }

    public static Bounds layout(int guiWidth, int guiHeight, ClientConfig config) {
        float marginX = Math.min(4.0f, (float)Math.max(0, guiWidth) / 2.0f);
        float marginY = Math.min(4.0f, (float)Math.max(0, guiHeight) / 2.0f);
        float availableWidth = Math.max(0.0f, (float)guiWidth - marginX * 2.0f);
        float availableHeight = Math.max(0.0f, (float)guiHeight - marginY * 2.0f);
        double requestedScale = Double.isFinite(config.progressBar.scale) ? Math.clamp(config.progressBar.scale, 0.5, 2.0) : 1.0;
        float scale = (float)Math.max(0.0, Math.min(requestedScale, (double)Math.min(availableWidth / 216.0f, availableHeight / 132.0f)));
        float width = 216.0f * scale;
        float height = 132.0f * scale;
        double nx = ProgressBarHud.normalized(config.progressBar.x, 0.5);
        double ny = ProgressBarHud.normalized(config.progressBar.y, 0.12);
        return new Bounds(marginX + (float)((double)Math.max(0.0f, availableWidth - width) * nx), marginY + (float)((double)Math.max(0.0f, availableHeight - height) * ny), width, height, scale);
    }

    public static void moveTo(ClientConfig config, int guiWidth, int guiHeight, double x, double y) {
        Bounds bounds = ProgressBarHud.layout(guiWidth, guiHeight, config);
        float marginX = Math.min(4.0f, (float)Math.max(0, guiWidth) / 2.0f);
        float marginY = Math.min(4.0f, (float)Math.max(0, guiHeight) / 2.0f);
        double travelX = Math.max(0.0f, (float)guiWidth - marginX * 2.0f - bounds.width());
        double travelY = Math.max(0.0f, (float)guiHeight - marginY * 2.0f - bounds.height());
        config.progressBar.x = travelX > 0.0 ? ProgressBarHud.normalized((x - (double)marginX) / travelX, 0.5) : 0.5;
        config.progressBar.y = travelY > 0.0 ? ProgressBarHud.normalized((y - (double)marginY) / travelY, 0.12) : 0.12;
    }

    private static double normalized(double value, double fallback) {
        return Double.isFinite(value) ? Math.clamp(value, 0.0, 1.0) : fallback;
    }

    private static class_2960 icon(String name) {
        return class_2960.method_60655((String)"donut", (String)("textures/gui/progress/" + name + ".png"));
    }

    @Environment(value=EnvType.CLIENT)
    public record Bounds(float x, float y, float width, float height, float scale) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= (double)this.x && mouseY >= (double)this.y && mouseX < (double)(this.x + this.width) && mouseY < (double)(this.y + this.height);
        }
    }
}

