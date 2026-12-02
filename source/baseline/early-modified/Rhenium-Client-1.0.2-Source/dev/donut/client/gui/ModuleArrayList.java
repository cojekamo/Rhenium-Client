/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 */
package dev.donut.client.gui;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.fly.FlyController;
import dev.donut.client.gui.SmoothGeometry;
import dev.donut.client.gui.SpectreMascotCanvas;
import dev.donut.client.gui.WorkspacePaint;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class ModuleArrayList {
    private static final String[] NAMES = new String[]{"Freecam", "AutoBuilder", "Base Finder", "Fullbright", "Fly", "Progress Bar", "Name Hider", "Hotbar", "Amethyst Scanner", "Light Debug", "Sound Detector", "BlockESP", "Staff Detector", "Crystal Aura", "Auto Totem", "Anchor Macro", "Triggerbot", "Aim Assist", "Player ESP", "Time Changer"};
    private static final float[] animation = new float[NAMES.length];
    private static long lastFrame;
    private static List<Row> rows;

    private ModuleArrayList() {
    }

    public static void reset() {
        lastFrame = 0L;
        Arrays.fill(animation, 0.0f);
        rows = List.of();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void render(class_332 g, class_327 font, int ignored, ClientConfig config, boolean freecamActive) {
        if (!config.showHud) {
            ModuleArrayList.reset();
            return;
        }
        class_310 client = class_310.method_1551();
        float guiScale = client.method_22683().method_4495();
        float s = (float)((double)Math.round(Math.clamp((double)client.method_22683().method_4506() / 1080.0 * config.clickGuiStyle.scale, 0.6, 3.5) * 20.0) / 20.0);
        long now = System.nanoTime();
        float dt = lastFrame == 0L ? 0.016666668f : Math.clamp((float)(now - lastFrame) / 1.0E9f, 0.0f, 0.1f);
        lastFrame = now;
        boolean[] enabled = new boolean[]{freecamActive, AutoBuilderController.get().isRunning(), config.chunkFinder.enabled, config.fullbright.enabled, FlyController.getInstance() != null && FlyController.getInstance().isActive(), config.progressBar.enabled, config.nameHider.enabled, config.hotbar.enabled, config.amethyst.enabled, config.lightDebug.enabled, config.soundDetector.enabled, config.blockEsp.enabled, config.staffDetector.enabled, config.crystalAura.enabled, config.autoTotem.enabled, config.anchorMacro.enabled, config.triggerbot.enabled, config.aimAssist.enabled, config.playerEsp.enabled, config.timeChanger.enabled};
        float k = config.clickGuiStyle.animationSpeed == 0.0 ? 1.0f : 1.0f - (float)Math.exp((double)(-12.0f * dt) * config.clickGuiStyle.animationSpeed);
        float previousFontScale = WorkspacePaint.pushScale(s);
        g.method_51448().pushMatrix();
        try {
            g.method_51448().scale(1.0f / guiScale, 1.0f / guiScale);
            ArrayList<Row> ordered = new ArrayList<Row>();
            for (int i = 0; i < NAMES.length; ++i) {
                float target = enabled[i] ? 1.0f : 0.0f;
                int n = i;
                animation[n] = animation[n] + (target - animation[i]) * k;
                if (Math.abs(animation[i] - target) < 0.005f) {
                    ModuleArrayList.animation[i] = target;
                }
                if (!(animation[i] > 0.0f)) continue;
                ordered.add(new Row(i, NAMES[i], WorkspacePaint.strongWidth(font, NAMES[i]), animation[i]));
            }
            ordered.sort(Comparator.comparingDouble(row -> -row.nameWidth).thenComparing(Row::name));
            rows = List.copyOf(ordered);
            float right = client.method_22683().method_4489() - Math.round(10.0f * s);
            float y = Math.round(10.0f * s);
            float fullHeight = 18.0f * s;
            float radius = 6.0f * s;
            ArrayList<Step> steps = new ArrayList<Step>();
            for (Row row2 : ordered) {
                float open = row2.animation * row2.animation * (3.0f - 2.0f * row2.animation);
                float w = Math.round(12.0f * s + row2.nameWidth);
                float top = Math.round(y);
                float bottom = Math.round(y + fullHeight * open);
                y += fullHeight * open;
                if (!(bottom > top)) continue;
                float slide = Math.round(w * (1.0f - open));
                steps.add(new Step(row2, right - w + slide, top, right + slide, bottom, Math.min(1.0f, row2.animation * 1.5f)));
            }
            ModuleArrayList.drawBackground(g, steps, radius, s);
            for (Step step : steps) {
                float x = Math.round(step.right - 6.0f * s - step.row.nameWidth);
                float textY = Math.round((double)step.top + Math.floor((fullHeight - 17.0f * s) / 2.0f) - (double)((fullHeight - step.height()) / 2.0f));
                g.method_44379((int)Math.floor(step.left), (int)step.top, (int)Math.ceil(step.right), (int)step.bottom);
                float alpha = step.row.animation * step.row.animation;
                WorkspacePaint.strong(g, font, step.row.name, (int)x + 1, (int)textY + 1, ModuleArrayList.scaleAlpha(-1946157056, alpha));
                WorkspacePaint.strong(g, font, step.row.name, (int)x, (int)textY, ModuleArrayList.scaleAlpha(-1, alpha));
                g.method_44380();
            }
        }
        finally {
            g.method_51448().popMatrix();
            WorkspacePaint.popScale(previousFontScale);
        }
    }

    private static void drawBackground(class_332 g, List<Step> steps, float radius, float s) {
        for (int k = 3; k >= 1; --k) {
            float spread = (float)k * Math.max(1.0f, s);
            for (int i = 0; i < steps.size(); ++i) {
                Step q = steps.get(i);
                float t = q.top - (i == 0 ? spread : 0.0f);
                float b = q.bottom + (i == steps.size() - 1 ? spread + Math.max(1.0f, s) : 0.0f);
                SmoothGeometry.corners(g, q.left - spread, t, q.width() + spread * 2.0f, b - t, radius + spread, ModuleArrayList.corners(steps, i), ModuleArrayList.scaleAlpha(0xD000000, q.alpha));
            }
        }
        for (int i = 0; i < steps.size(); ++i) {
            Step q = steps.get(i);
            Step up = i > 0 ? steps.get(i - 1) : null;
            Step down = i + 1 < steps.size() ? steps.get(i + 1) : null;
            int color = ModuleArrayList.scaleAlpha(-1726605283, q.alpha);
            SmoothGeometry.corners(g, q.left, q.top, q.width(), q.height(), radius, ModuleArrayList.corners(steps, i), color);
            if (up != null && up.left < q.left - 0.5f) {
                ModuleArrayList.fillet(g, q.left, q.top, -1, 1, Math.min(radius, Math.min(q.left - up.left, q.height())), color);
            }
            if (up != null && up.right > q.right + 0.5f) {
                ModuleArrayList.fillet(g, q.right, q.top, 1, 1, Math.min(radius, Math.min(up.right - q.right, q.height())), color);
            }
            if (down != null && down.left < q.left - 0.5f) {
                ModuleArrayList.fillet(g, q.left, q.bottom, -1, -1, Math.min(radius, Math.min(q.left - down.left, q.height())), color);
            }
            if (down == null || !(down.right > q.right + 0.5f)) continue;
            ModuleArrayList.fillet(g, q.right, q.bottom, 1, -1, Math.min(radius, Math.min(down.right - q.right, q.height())), color);
        }
    }

    private static int corners(List<Step> rows, int i) {
        Step q = rows.get(i);
        Step up = i > 0 ? rows.get(i - 1) : null;
        Step dn = i + 1 < rows.size() ? rows.get(i + 1) : null;
        int mask = 0;
        if (up == null || up.left > q.left + 0.5f) {
            mask |= 0x10;
        }
        if (up == null || up.right < q.right - 0.5f) {
            mask |= 0x20;
        }
        if (dn == null || dn.left > q.left + 0.5f) {
            mask |= 0x40;
        }
        if (dn == null || dn.right < q.right - 0.5f) {
            mask |= 0x80;
        }
        return mask;
    }

    private static void fillet(class_332 g, float px, float py, int dx, int dy, float r, int color) {
        double a0;
        if (r < 1.0f) {
            return;
        }
        float cx = px + (float)dx * r;
        float cy = py + (float)dy * r;
        double d = a0 = dx < 0 ? 0.0 : Math.PI;
        double a1 = dy > 0 ? (dx < 0 ? -1.5707963267948966 : 4.71238898038469) : 1.5707963267948966;
        float[] path = new float[20];
        path[0] = px;
        path[1] = py;
        for (int i = 0; i <= 8; ++i) {
            double a = a0 + (a1 - a0) * (double)i / 8.0;
            path[2 + i * 2] = cx + (float)Math.cos(a) * r;
            path[3 + i * 2] = cy + (float)Math.sin(a) * r;
        }
        SpectreMascotCanvas canvas = new SpectreMascotCanvas(g, 0.0f, 0.0f, 1.0f, 1.0f);
        canvas.polygon(path, color);
        canvas.submit(g);
    }

    private static int scaleAlpha(int color, float alpha) {
        return Math.round((float)(color >>> 24) * alpha) << 24 | color & 0xFFFFFF;
    }

    static {
        rows = List.of();
    }

    @Environment(value=EnvType.CLIENT)
    private record Row(int module, String name, float nameWidth, float animation) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Step(Row row, float left, float top, float right, float bottom, float alpha) {
        float width() {
            return this.right - this.left;
        }

        float height() {
            return this.bottom - this.top;
        }
    }
}

