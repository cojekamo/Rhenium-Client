/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_332
 */
package dev.donut.client.gui;

import dev.donut.client.gui.UiPaint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
final class ClickGuiParticles {
    private static final int COUNT = 24;
    private static final double TAU = Math.PI * 2;
    private final float[] along = new float[24];
    private final float[] depth = new float[24];
    private final float[] size = new float[24];
    private final double[] phase = new double[24];
    private final double[] speed = new double[24];
    private double seconds;

    ClickGuiParticles() {
        for (int i = 0; i < 24; ++i) {
            this.along[i] = ((float)(i / 4) + 0.5f) / 6.0f + (ClickGuiParticles.sample(i, 1) - 0.5f) * 0.07f;
            this.depth[i] = 0.2f + ClickGuiParticles.sample(i, 2) * 0.6f;
            this.size[i] = 0.85f + ClickGuiParticles.sample(i, 3) * 0.7f;
            this.phase[i] = (double)ClickGuiParticles.sample(i, 4) * (Math.PI * 2);
            this.speed[i] = 0.1 + (double)ClickGuiParticles.sample(i, 5) * 0.1;
        }
    }

    void render(class_332 g, int viewportWidth, int viewportHeight, float panelX, float panelY, float panelW, float panelH, int accent, double frameSeconds) {
        this.seconds += Math.clamp(frameSeconds, 0.0, 0.1);
        if (viewportWidth <= 0 || viewportHeight <= 0 || panelW <= 0.0f || panelH <= 0.0f) {
            return;
        }
        double entrance = Math.min(1.0, this.seconds / 0.8);
        entrance = entrance * entrance * (3.0 - 2.0 * entrance);
        int tint = UiPaint.blend(15327685, accent, 0.22);
        float rightMargin = Math.max(0.0f, (float)viewportWidth - panelX - panelW);
        float bottomMargin = Math.max(0.0f, (float)viewportHeight - panelY - panelH);
        for (int i = 0; i < 24; ++i) {
            float x;
            double angle = this.phase[i] + this.seconds * this.speed[i];
            float drift = (float)Math.sin(angle) * 5.0f;
            float lift = (float)Math.cos(angle * 0.73) * 7.0f;
            float y = switch (i % 4) {
                case 0 -> {
                    x = panelX * this.depth[i] + drift;
                    yield panelY + panelH * this.along[i] + lift;
                }
                case 1 -> {
                    x = panelX + panelW + rightMargin * this.depth[i] + drift;
                    yield panelY + panelH * this.along[i] + lift;
                }
                case 2 -> {
                    x = panelX + panelW * this.along[i] + drift;
                    yield panelY * this.depth[i] + lift;
                }
                default -> {
                    x = panelX + panelW * this.along[i] + drift;
                    yield panelY + panelH + bottomMargin * this.depth[i] + lift;
                }
            };
            if (x < 3.0f || y < 3.0f || x > (float)(viewportWidth - 3) || y > (float)(viewportHeight - 3) || x > panelX - 8.0f && x < panelX + panelW + 8.0f && y > panelY - 8.0f && y < panelY + panelH + 8.0f) continue;
            double opacity = entrance * (0.09 + 0.035 * Math.sin(angle * 0.61));
            float diameter = this.size[i];
            UiPaint.round(g, x - 2.0f, y - 2.0f, 4.0f, 4.0f, 2.0f, UiPaint.alpha(tint, opacity * 0.15));
            UiPaint.round(g, x - diameter / 2.0f, y - diameter / 2.0f, diameter, diameter, diameter / 2.0f, UiPaint.alpha(tint, opacity));
        }
    }

    private static float sample(int index, int channel) {
        int bits = (index + 1) * 73244475 ^ channel * 295559667;
        bits = (bits ^ bits >>> 16) * 73244475;
        bits ^= bits >>> 16;
        return (float)(bits & 0xFFFFFF) / 1.6777216E7f;
    }
}

