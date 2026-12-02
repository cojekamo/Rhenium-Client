/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_11719
 *  net.minecraft.class_11719$class_11721
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_5348
 */
package dev.donut.client.gui;

import dev.donut.client.gui.SmoothGeometry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11719;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5348;

@Environment(value=EnvType.CLIENT)
final class UiPaint {
    private static final class_11719 UI_FONT = new class_11719.class_11721(class_2960.method_60655((String)"donut", (String)"ui"));
    private static final float SMALL_TEXT_SCALE = 0.85f;
    private static double opacity = 1.0;

    private UiPaint() {
    }

    static double pushOpacity(double factor) {
        double previous = opacity;
        opacity *= Math.clamp(factor, 0.0, 1.0);
        return previous;
    }

    static void popOpacity(double previous) {
        opacity = previous;
    }

    static int withOpacity(int color) {
        return (int)Math.round((double)(color >>> 24) * opacity) << 24 | color & 0xFFFFFF;
    }

    static class_2561 label(String value) {
        return class_2561.method_43470((String)value).method_27694(style -> style.method_27704(UI_FONT));
    }

    static void text(class_332 g, class_327 font, String text, int x, int y, int color) {
        if ((color = UiPaint.withOpacity(color)) >>> 24 < 4) {
            return;
        }
        g.method_51439(font, UiPaint.label(text), x, y, color, false);
    }

    static void strong(class_332 g, class_327 font, String text, int x, int y, int color) {
        if ((color = UiPaint.withOpacity(color)) >>> 24 < 4) {
            return;
        }
        g.method_51439(font, (class_2561)UiPaint.label(text).method_27661().method_27694(style -> style.method_10982(Boolean.valueOf(true))), x, y, color, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void smallText(class_332 g, class_327 font, String text, float x, float y, int color) {
        g.method_51448().pushMatrix();
        try {
            g.method_51448().translate(x, y);
            g.method_51448().scale(0.85f, 0.85f);
            UiPaint.text(g, font, text, 0, 0, color);
        }
        finally {
            g.method_51448().popMatrix();
        }
    }

    static int smallWidth(class_327 font, String text) {
        return (int)Math.ceil((float)UiPaint.width(font, text) * 0.85f);
    }

    static int width(class_327 font, String text) {
        return font.method_27525((class_5348)UiPaint.label(text));
    }

    static void right(class_332 g, class_327 font, String text, int right, int y, int color) {
        UiPaint.text(g, font, text, right - UiPaint.width(font, text), y, color);
    }

    static int alpha(int rgb, double alpha) {
        return (int)(Math.clamp(alpha, 0.0, 1.0) * 255.0) << 24 | rgb & 0xFFFFFF;
    }

    static int blend(int a, int b, double t) {
        t = Math.clamp(t, 0.0, 1.0);
        return 0xFF000000 | (int)((double)(a >> 16 & 0xFF) * (1.0 - t) + (double)(b >> 16 & 0xFF) * t) << 16 | (int)((double)(a >> 8 & 0xFF) * (1.0 - t) + (double)(b >> 8 & 0xFF) * t) << 8 | (int)((double)(a & 0xFF) * (1.0 - t) + (double)(b & 0xFF) * t);
    }

    static void round(class_332 g, int x, int y, int w, int h, int radius, int color) {
        UiPaint.round(g, (float)x, (float)y, (float)w, (float)h, (float)radius, color);
    }

    static void round(class_332 g, float x, float y, float w, float h, float radius, int color) {
        SmoothGeometry.rounded(g, x, y, w, h, radius, 0.0f, UiPaint.withOpacity(color));
    }

    static void outline(class_332 g, int x, int y, int w, int h, int radius, int color) {
        UiPaint.outline(g, (float)x, (float)y, (float)w, (float)h, (float)radius, color);
    }

    static void outline(class_332 g, float x, float y, float w, float h, float radius, int color) {
        SmoothGeometry.rounded(g, x, y, w, h, radius, 1.0f, UiPaint.withOpacity(color));
    }

    static void shadow(class_332 g, int x, int y, int w, int h, int radius, int color) {
        SmoothGeometry.shadow(g, x, y, w, h, radius, UiPaint.withOpacity(color));
    }

    static void line(class_332 g, int x1, int y1, int x2, int y2, int color) {
        UiPaint.line(g, (float)x1 + 0.5f, (float)y1 + 0.5f, (float)x2 + 0.5f, (float)y2 + 0.5f, color);
    }

    static void line(class_332 g, float x1, float y1, float x2, float y2, int color) {
        SmoothGeometry.line(g, x1, y1, x2, y2, 1.2f, UiPaint.withOpacity(color));
    }

    static void search(class_332 g, int x, int y, int color) {
        UiPaint.outline(g, (float)x, (float)y, 8.0f, 8.0f, 4.0f, color);
        UiPaint.line(g, (float)x + 7.0f, (float)y + 7.0f, (float)x + 10.0f, (float)y + 10.0f, color);
    }

    static void chest(class_332 g, int x, int y, int color) {
        UiPaint.outline(g, x + 1, y + 3, 15, 12, 2, color);
        UiPaint.line(g, (float)x + 2.0f, (float)y + 8.0f, (float)x + 7.0f, (float)y + 8.0f, color);
        UiPaint.line(g, (float)x + 10.0f, (float)y + 8.0f, (float)x + 15.0f, (float)y + 8.0f, color);
        UiPaint.round(g, x + 7, y + 7, 3, 4, 1, color);
    }

    static void spawner(class_332 g, int x, int y, int color) {
        UiPaint.outline(g, x + 1, y + 1, 15, 15, 2, color);
        UiPaint.line(g, (float)x + 6.0f, (float)y + 2.0f, (float)x + 6.0f, (float)y + 15.0f, color);
        UiPaint.line(g, (float)x + 11.0f, (float)y + 2.0f, (float)x + 11.0f, (float)y + 15.0f, color);
        UiPaint.line(g, (float)x + 2.0f, (float)y + 6.0f, (float)x + 15.0f, (float)y + 6.0f, color);
        UiPaint.line(g, (float)x + 2.0f, (float)y + 11.0f, (float)x + 15.0f, (float)y + 11.0f, color);
    }

    static void camera(class_332 g, int x, int y, int color) {
        UiPaint.outline(g, x, y + 4, 17, 11, 2, color);
        UiPaint.outline(g, x + 5, y + 6, 7, 7, 3, color);
        UiPaint.round(g, x + 3, y + 2, 6, 3, 1, color);
        UiPaint.round(g, x + 13, y + 6, 2, 2, 1, color);
    }

    static void star(class_332 g, int x, int y, int color) {
        UiPaint.star(g, x, y, 15.0f, color);
    }

    static void star(class_332 g, float x, float y, float size, int color) {
        if (size <= 0.0f) {
            return;
        }
        float[] path = new float[20];
        float center = size / 2.0f;
        for (int i = 0; i < 10; ++i) {
            double angle = -1.5707963267948966 + (double)i * Math.PI / 5.0;
            float radius = i % 2 == 0 ? center : size * 0.24f;
            path[i * 2] = x + center + (float)Math.cos(angle) * radius;
            path[i * 2 + 1] = y + center + (float)Math.sin(angle) * radius;
        }
        SmoothGeometry.closedStroke(g, path, 1.15f * size / 15.0f, UiPaint.withOpacity(color));
    }

    static void caution(class_332 g, int x, int y, int color) {
        float[] triangle = new float[]{(float)x + 8.5f, (float)y + 1.5f, (float)x + 16.5f, (float)y + 16.0f, (float)x + 0.5f, (float)y + 16.0f};
        SmoothGeometry.closedStroke(g, triangle, 1.15f, UiPaint.withOpacity(color));
        UiPaint.round(g, (float)x + 7.75f, (float)(y + 6), 1.5f, 5.0f, 0.75f, color);
        UiPaint.round(g, (float)x + 7.75f, (float)y + 12.5f, 1.5f, 1.5f, 0.75f, color);
    }

    static void cube(class_332 g, int x, int y, int size, int color, double outlineAlpha, double fillAlpha) {
        int dx = size / 3;
        int dy = size / 4;
        UiPaint.round(g, x, y + dy, size, size, 1, UiPaint.alpha(color, fillAlpha));
        int c = UiPaint.alpha(color, outlineAlpha);
        UiPaint.outline(g, x, y + dy, size, size, 1, c);
        UiPaint.outline(g, x + dx, y, size, size, 1, UiPaint.alpha(color, outlineAlpha * 0.45));
        UiPaint.line(g, x, y + dy, x + dx, y, c);
        UiPaint.line(g, x + size - 1, y + dy, x + size + dx - 1, y, c);
        UiPaint.line(g, x, y + size + dy - 1, x + dx, y + size - 1, c);
        UiPaint.line(g, x + size - 1, y + size + dy - 1, x + size + dx - 1, y + size - 1, c);
    }
}

