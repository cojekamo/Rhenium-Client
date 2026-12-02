/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext
 *  net.minecraft.class_10799
 *  net.minecraft.class_11719
 *  net.minecraft.class_11719$class_11721
 *  net.minecraft.class_1799
 *  net.minecraft.class_1935
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_4184
 *  net.minecraft.class_5348
 *  net.minecraft.class_638
 *  org.joml.Matrix3x2fStack
 *  org.joml.Matrix4f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 */
package dev.donut.client.gui;

import dev.donut.client.chunkfinder.ChunkFinderScanner;
import dev.donut.client.chunkfinder.SuspectObjects;
import dev.donut.client.config.ChunkFinderSettings;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.gui.GlassPanel;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.mixin.BaseFinderProjectionAccessor;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToIntFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.minecraft.class_10799;
import net.minecraft.class_11719;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_5348;
import net.minecraft.class_638;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

@Environment(value=EnvType.CLIENT)
public final class BaseFinderPanel {
    private static final class_11719 PANEL_FONT = new class_11719.class_11721(class_2960.method_60655((String)"donut", (String)"workspace"));
    private static final float TYPE_SCALE = 0.5625f;
    private static Matrix4f viewProjection;
    private static class_243 cameraPosition;
    private static WeakReference<class_638> capturedLevel;

    private static class_2561 label(String text) {
        return class_2561.method_43470((String)text).method_27694(style -> style.method_27704(PANEL_FONT));
    }

    private static int panelWidth(class_327 font, String text) {
        return (int)Math.ceil((float)font.method_27525((class_5348)BaseFinderPanel.label(text)) * 0.5625f);
    }

    private static String trim(class_327 font, String text, int width) {
        while (!text.isEmpty() && BaseFinderPanel.panelWidth(font, text) > width) {
            text = text.substring(0, text.offsetByCodePoints(text.length(), -1));
        }
        return text;
    }

    private static void panelText(class_332 g, class_327 font, String text, int x, int y, int color, boolean shadow) {
        g.method_51448().pushMatrix();
        g.method_51448().translate((float)x, (float)y);
        g.method_51448().scale(0.5625f, 0.5625f);
        g.method_51439(font, BaseFinderPanel.label(text), 0, 0, color, shadow);
        g.method_51448().popMatrix();
    }

    static float fittedScale(int guiWidth, int guiHeight, int panelHeight, double guiScale, double uiScale) {
        float desired = (float)(Math.max(1.0, 2.0 / guiScale) * uiScale);
        return Math.min(desired, Math.min((float)Math.max(1, guiWidth - 16) / 254.0f, (float)Math.max(1, guiHeight - 44) / (float)panelHeight));
    }

    public static void captureProjection(WorldExtractionContext context) {
        class_310 mc = class_310.method_1551();
        float delta = context.tickCounter().method_60637(false);
        float fov = ((BaseFinderProjectionAccessor)mc.field_1773).donut$worldFov(context.camera(), delta, true);
        viewProjection = mc.field_1773.method_22973(fov).mul(context.viewMatrix());
        cameraPosition = context.camera().method_71156();
        if (capturedLevel.get() != context.world()) {
            capturedLevel = new WeakReference<class_638>(context.world());
        }
    }

    public static void render(class_332 graphics, ClientConfig config, ChunkFinderScanner scanner) {
        class_310 mc = class_310.method_1551();
        if (!config.chunkFinder.enabled || !config.chunkFinder.inspectPanel || mc.field_1687 == null || mc.field_1724 == null || mc.field_1755 != null || mc.field_1690.field_1842) {
            return;
        }
        class_4184 camera = mc.field_1773.method_19418();
        Vector3fc forward = camera.method_19335();
        SuspectObjects.Focus focus = SuspectObjects.focus(scanner.snapshot(), camera.method_71156(), new class_243((double)forward.x(), (double)forward.y(), (double)forward.z()), config.chunkFinder.objectRange);
        if (focus != null) {
            BaseFinderPanel.draw(graphics, focus, config.chunkFinder::categoryColor, scanner.detailLimited(), config);
        }
    }

    private static float[] project(class_310 mc, class_243 world, float width, float height) {
        float[] fArray;
        if (viewProjection == null || capturedLevel.get() != mc.field_1687) {
            return null;
        }
        class_243 relative = world.method_1020(cameraPosition);
        Vector4f clip = viewProjection.transform(new Vector4f((float)relative.field_1352, (float)relative.field_1351, (float)relative.field_1350, 1.0f));
        if (!Float.isFinite(clip.w) || clip.w <= 0.0f) {
            return null;
        }
        float x = (clip.x / clip.w + 1.0f) * 0.5f * width;
        float y = (1.0f - clip.y / clip.w) * 0.5f * height;
        if (Float.isFinite(x) && Float.isFinite(y) && x >= -200.0f && x <= width + 200.0f && y >= -100.0f && y <= height + 100.0f) {
            float[] fArray2 = new float[2];
            fArray2[0] = x;
            fArray = fArray2;
            fArray2[1] = y;
        } else {
            fArray = null;
        }
        return fArray;
    }

    public static void draw(class_332 g, SuspectObjects.Focus focus, ToIntFunction<SuspectObjects.Category> colors, boolean limited, ClientConfig config) {
        @Environment(value=EnvType.CLIENT)
        record Slot(SuspectObjects.Icon icon, int count, SuspectObjects.Category category) {
        }
        float y;
        float x;
        class_310 mc = class_310.method_1551();
        class_327 font = mc.field_1772;
        EnumMap<SuspectObjects.Category, Map> counts = new EnumMap<SuspectObjects.Category, Map>(SuspectObjects.Category.class);
        for (SuspectObjects.Marker marker : focus.nearby()) {
            marker.icons().forEach((item, n) -> counts.computeIfAbsent(marker.category(), k -> new HashMap()).merge(item, n, Integer::sum));
        }
        ArrayList slots = new ArrayList();
        counts.forEach((category, items) -> items.entrySet().stream().sorted(Comparator.comparing(e -> ((SuspectObjects.Icon)e.getKey()).label())).forEach(e -> slots.add(new Slot((SuspectObjects.Icon)e.getKey(), (Integer)e.getValue(), (SuspectObjects.Category)((Object)category)))));
        int width = 254;
        int columns = 7;
        int shown = Math.min(28, slots.size());
        int rows = (shown + columns - 1) / columns;
        String[] detailLines = focus.target().detail().split("\n");
        int extraDetail = (detailLines.length - 1) * 12;
        int legendRows = (counts.size() + 1) / 2;
        int height = 78 + extraDetail + rows * 32 + legendRows * 14 + 25;
        float scale = BaseFinderPanel.fittedScale(g.method_51421(), g.method_51443(), height, mc.method_22683().method_4495(), config.clickGuiStyle.scale);
        class_238 box = focus.target().bounds();
        float[] anchor = BaseFinderPanel.project(mc, new class_243(box.method_1005().field_1352, box.field_1325 + 0.35, box.method_1005().field_1350), g.method_51421(), g.method_51443());
        if (anchor == null) {
            anchor = BaseFinderPanel.project(mc, box.method_1005(), g.method_51421(), g.method_51443());
        }
        if (anchor == null) {
            class_4184 camera = mc.field_1773.method_19418();
            Vector3fc direction = camera.method_19335();
            Optional hit = box.method_992(camera.method_71156(), camera.method_71156().method_1031((double)(direction.x() * 512.0f), (double)(direction.y() * 512.0f), (double)(direction.z() * 512.0f)));
            if (hit.isPresent()) {
                anchor = BaseFinderPanel.project(mc, (class_243)hit.get(), g.method_51421(), g.method_51443());
            }
        }
        if (anchor == null) {
            return;
        }
        if (anchor[0] + 20.0f + (float)width * scale < (float)(g.method_51421() - 8)) {
            x = anchor[0] + 20.0f;
            y = anchor[1] - (float)height * scale * 0.35f;
        } else if (anchor[0] - 20.0f - (float)width * scale > 8.0f) {
            x = anchor[0] - 20.0f - (float)width * scale;
            y = anchor[1] - (float)height * scale * 0.35f;
        } else {
            x = anchor[0] - (float)width * scale * 0.5f;
            y = anchor[1] - (float)height * scale - 12.0f;
            if (y < 36.0f) {
                y = anchor[1] + 12.0f;
            }
        }
        x = Math.clamp(x, 8.0f, Math.max(8.0f, (float)g.method_51421() - (float)width * scale - 8.0f));
        y = Math.clamp(y, 36.0f, Math.max(36.0f, (float)g.method_51443() - (float)height * scale - 8.0f));
        int accent = 0xFF000000 | config.accentColor;
        int card = 1244936006;
        ChunkFinderSettings style = config.chunkFinder;
        int panelAlpha = (int)Math.round(style.panelOpacity * 255.0) << 24;
        int ax = Math.round(anchor[0]);
        int ay = Math.round(anchor[1]);
        int edgeX = Math.round(Math.clamp(anchor[0], x, x + (float)width * scale));
        int edgeY = Math.round(Math.clamp(anchor[1], y, y + (float)height * scale));
        g.method_25294(Math.min(ax, edgeX), ay, Math.max(ax, edgeX) + 1, ay + 1, accent);
        g.method_25294(edgeX, Math.min(ay, edgeY), edgeX + 1, Math.max(ay, edgeY) + 1, accent);
        g.method_25294(ax - 2, ay - 2, ax + 2, ay + 2, accent);
        Matrix3x2fStack pose = g.method_51448();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);
        int radius = 7;
        UiPaint.shadow(g, 0, 2, width, height, radius, 0x70000000);
        GlassPanel.drawGradient(g, 0.0f, 0.0f, width, height, radius, panelAlpha | style.panelTopColor, panelAlpha | style.panelBottomColor, 0.94f);
        UiPaint.outline(g, 0, 0, width, height, radius, 962289784);
        g.method_25294(12, 12, 14, 25, accent);
        BaseFinderPanel.panelText(g, font, "RHENIUM / DISCOVERIES", 21, 14, -1446667, false);
        String distance = String.format(Locale.ROOT, "%.0fm", focus.distance());
        BaseFinderPanel.panelText(g, font, distance, width - 12 - BaseFinderPanel.panelWidth(font, distance), 14, accent, false);
        String label = BaseFinderPanel.trim(font, focus.target().label(), width - 24);
        BaseFinderPanel.panelText(g, font, label, 12, 33, colors.applyAsInt(focus.target().category()), false);
        g.method_25294(12, 29, width - 12, 30, 676287076);
        for (int i = 0; i < detailLines.length; ++i) {
            BaseFinderPanel.panelText(g, font, BaseFinderPanel.trim(font, detailLines[i], width - 24), 12, 46 + i * 12, -2564632, false);
        }
        HashSet<String> signals = new HashSet<String>();
        for (SuspectObjects.Marker m : focus.nearby()) {
            signals.add(m.category() == SuspectObjects.Category.GROWTH ? m.label() : m.category().label);
        }
        BaseFinderPanel.panelText(g, font, signals.size() + " clue types together / nearby objects", 12, 60 + extraDetail, -5391159, false);
        for (int i = 0; i < shown; ++i) {
            Slot slot = (Slot)slots.get(i);
            int sx = 12 + i % columns * 33;
            int sy = 76 + extraDetail + i / columns * 32;
            BaseFinderPanel.rounded(g, sx, sy, sx + 30, sy + 29, card, 3);
            g.method_25294(sx + 3, sy + 26, sx + 27, sy + 28, colors.applyAsInt(slot.category));
            if (slot.icon.texture() != null) {
                g.method_25290(class_10799.field_56883, slot.icon.texture(), sx + 6, sy + 2, 0.0f, 0.0f, 16, 16, 16, 16);
            } else {
                g.method_51427(new class_1799((class_1935)slot.icon.item()), sx + 6, sy + 2);
            }
            String count = String.valueOf(slot.count);
            BaseFinderPanel.panelText(g, font, count, sx + 28 - BaseFinderPanel.panelWidth(font, count), sy + 16, -1, true);
        }
        int ly = 79 + extraDetail + rows * 32;
        int n2 = 0;
        for (Map.Entry entry : counts.entrySet()) {
            int lx = 12 + n2 % 2 * 118;
            int yy = ly + n2 / 2 * 14;
            ++n2;
            g.method_25294(lx, yy + 2, lx + 4, yy + 8, colors.applyAsInt(entry.getKey()));
            int count = ((Map)entry.getValue()).values().stream().mapToInt(Integer::intValue).sum();
            String text = count + " " + entry.getKey().label;
            BaseFinderPanel.panelText(g, font, BaseFinderPanel.trim(font, text, 109), lx + 8, yy, -1840142, false);
        }
        String footer = slots.size() > shown ? "+" + (slots.size() - shown) + " more item types" : (limited ? "Detail limit reached - move closer" : "Loaded objects / not proof of a base");
        g.method_25294(12, height - 22, width - 12, height - 21, 676287076);
        BaseFinderPanel.panelText(g, font, footer, 12, height - 15, -5919815, false);
        pose.popMatrix();
    }

    private static void rounded(class_332 g, int x, int y, int right, int bottom, int color, int radius) {
        UiPaint.round(g, x, y, right - x, bottom - y, radius, color);
    }

    static {
        capturedLevel = new WeakReference<Object>(null);
    }
}

