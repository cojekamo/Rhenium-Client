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
 *  net.minecraft.class_5481
 */
package dev.donut.client.gui;

import dev.donut.client.gui.UiPaint;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11719;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5348;
import net.minecraft.class_5481;

@Environment(value=EnvType.CLIENT)
final class WorkspacePaint {
    private static final class_11719 BODY = WorkspacePaint.resource("workspace");
    private static final class_11719 SEMIBOLD = WorkspacePaint.resource("workspace_semibold");
    private static final class_11719 SMALL = WorkspacePaint.resource("workspace_small");
    private static final class_11719 TITLE = WorkspacePaint.resource("workspace_title");
    private static float fontScale = 1.0f;

    private WorkspacePaint() {
    }

    static float pushScale(float scale) {
        float previous = fontScale;
        fontScale = Float.isFinite(scale) && scale > 0.0f ? scale : 1.0f;
        return previous;
    }

    static void popScale(float previous) {
        fontScale = previous;
    }

    static void text(class_332 g, class_327 font, String value, int x, int y, int color) {
        WorkspacePaint.draw(g, font, value, x, y, color, BODY, 16);
    }

    static int centerY(int y, int height) {
        return y + Math.round((height - 16.0f * fontScale) / 2.0f);
    }

    static void rowText(class_332 g, class_327 font, String value, int x, int y, int height, int color) {
        text(g, font, value, x, centerY(y, height), color);
    }

    static void strong(class_332 g, class_327 font, String value, int x, int y, int color) {
        WorkspacePaint.draw(g, font, value, x, y, color, SEMIBOLD, 17);
    }

    static void smallText(class_332 g, class_327 font, String value, float x, float y, int color) {
        WorkspacePaint.draw(g, font, value, x, y, color, SMALL, 13);
    }

    static void title(class_332 g, class_327 font, String value, float x, float y, int color) {
        WorkspacePaint.draw(g, font, value, x, y, color, TITLE, 24);
    }

    static int width(class_327 font, String value) {
        return WorkspacePaint.scaledWidth(font, value, BODY);
    }

    static int strongWidth(class_327 font, String value) {
        return WorkspacePaint.scaledWidth(font, value, SEMIBOLD);
    }

    static int smallWidth(class_327 font, String value) {
        return WorkspacePaint.scaledWidth(font, value, SMALL);
    }

    static int titleWidth(class_327 font, String value) {
        return WorkspacePaint.scaledWidth(font, value, TITLE);
    }

    static void right(class_332 g, class_327 font, String value, int right, int y, int color) {
        WorkspacePaint.text(g, font, value, right - WorkspacePaint.width(font, value), y, color);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static int wrapped(class_332 g, class_327 font, String value, int x, int y, int maxWidth, int color) {
        if (value.isEmpty() || maxWidth <= 0) {
            return 0;
        }
        int unscaledWidth = Math.max(1, (int)Math.floor((float)maxWidth / fontScale));
        List lines = font.method_1728((class_5348)WorkspacePaint.label(value, BODY), unscaledWidth);
        int faded = UiPaint.withOpacity(color);
        if (faded >>> 24 >= 4) {
            g.method_51448().pushMatrix();
            try {
                g.method_51448().translate((float)x, (float)y);
                g.method_51448().scale(fontScale, fontScale);
                g.method_51448().translate(0.0f, WorkspacePaint.baselineOffset(16));
                for (int i = 0; i < lines.size(); ++i) {
                    g.method_51430(font, (class_5481)lines.get(i), 0, i * 16, faded, false);
                }
            }
            finally {
                g.method_51448().popMatrix();
            }
        }
        return (int)Math.ceil((float)(lines.size() * 16) * fontScale);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void draw(class_332 g, class_327 font, String value, float x, float y, int color, class_11719 face, int size) {
        int faded = UiPaint.withOpacity(color);
        if (value.isEmpty() || faded >>> 24 < 4) {
            return;
        }
        g.method_51448().pushMatrix();
        try {
            g.method_51448().translate(x, y);
            g.method_51448().scale(fontScale, fontScale);
            g.method_51448().translate(0.0f, WorkspacePaint.baselineOffset(size));
            g.method_51439(font, WorkspacePaint.label(value, face), 0, 0, faded, false);
        }
        finally {
            g.method_51448().popMatrix();
        }
    }

    private static int scaledWidth(class_327 font, String value, class_11719 face) {
        return (int)Math.ceil((float)font.method_27525((class_5348)WorkspacePaint.label(value, face)) * fontScale);
    }

    private static float baselineOffset(int size) {
        return (float)Math.ceil((double)size * 1.005) - 7.0f;
    }

    private static class_2561 label(String value, class_11719 face) {
        return class_2561.method_43470((String)value).method_27694(style -> style.method_27704(face));
    }

    private static class_11719 resource(String name) {
        return new class_11719.class_11721(class_2960.method_60655((String)"donut", (String)name));
    }
}

