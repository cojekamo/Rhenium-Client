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

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.gui.GlassPanel;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.sound.SoundDetectorController;
import dev.donut.client.sound.SoundIncident;
import dev.donut.client.sound.SoundObservation;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class SoundAlertHud {
    private SoundAlertHud() {
    }

    public static Bounds layout(int screenW, int screenH, ClientConfig config) {
        SoundDetectorSettings s = config.soundDetector;
        double scale = Math.min(s.scale, Math.max(0.25, ((double)screenW - 12.0) / (double)Math.max(160, s.width)));
        int width = Math.min(screenW - 12, (int)Math.round((double)s.width * scale));
        scale = (double)width / (double)s.width;
        int lines = 1 + (s.showActor ? 1 : 0) + (s.showDistance || s.showDirection || s.showHeight ? 1 : 0) + (s.showCoordinates && !s.hideCoordinates ? 1 : 0) + (s.showReason ? 1 : 0) + (s.showAge ? 1 : 0);
        if (s.compact || s.material.equals("Minimal")) {
            lines = Math.min(2, lines);
        }
        int height = Math.min(screenH - 12, (int)Math.ceil(((double)(s.padding * 2) + (double)(15 + lines * 12) * s.fontScale) * scale));
        return new Bounds(6 + (int)Math.round((double)Math.max(0, screenW - width - 12) * s.x), 6 + (int)Math.round((double)Math.max(0, screenH - height - 12) * s.y), width, height);
    }

    public static void moveTo(ClientConfig config, int w, int h, double x, double y) {
        Bounds b = SoundAlertHud.layout(w, h, config);
        config.soundDetector.x = Math.clamp((x - 6.0) / Math.max(1.0, (double)(w - b.width) - 12.0), 0.0, 1.0);
        config.soundDetector.y = Math.clamp((y - 6.0) / Math.max(1.0, (double)(h - b.height) - 12.0), 0.0, 1.0);
    }

    public static void render(class_332 g, ClientConfig config, List<SoundIncident> incidents) {
        if (incidents.isEmpty()) {
            return;
        }
        class_310 mc = class_310.method_1551();
        SoundDetectorSettings s = config.soundDetector;
        ArrayList<SoundIncident> ordered = new ArrayList<SoundIncident>(incidents);
        if (s.priorityFirst) {
            ordered.sort(Comparator.comparingInt(i -> i.priority().ordinal()).reversed().thenComparing(Comparator.comparingLong(SoundIncident::lastNanos).reversed()));
        }
        Bounds b = SoundAlertHud.layout(mc.method_22683().method_4486(), mc.method_22683().method_4502(), config);
        double scale = (double)b.width() / (double)s.width;
        int gap = Math.max(3, (int)Math.round(6.0 * scale));
        int fit = Math.max(1, (mc.method_22683().method_4502() - 12 + gap) / (b.height() + gap));
        int shown = Math.min(Math.min(s.maxCards, fit), ordered.size());
        int total = shown * b.height() + Math.max(0, shown - 1) * gap;
        int top = Math.max(6, Math.min(b.y(), mc.method_22683().method_4502() - total - 6));
        for (int n = 0; n < shown; ++n) {
            SoundIncident incident = (SoundIncident)ordered.get(n);
            List<String> lines = SoundAlertHud.lines(incident, config);
            SoundDetectorController controller = SoundDetectorController.get();
            SoundAlertHud.draw(g, mc.field_1772, config, b.x(), top + n * (b.height() + gap), b.width(), b.height(), incident.priority().name(), lines, incident.priority() == SoundIncident.Priority.CRITICAL, (String)(s.showCount && incident.count() > 1 ? "x" + incident.count() : ""), controller == null ? incident.firstNanos() : controller.shownAt(incident.id()), controller == null ? Long.MAX_VALUE : controller.expiresAt(incident.id()));
        }
        if (ordered.size() > shown) {
            UiPaint.smallText(g, mc.field_1772, "+" + (ordered.size() - shown) + " more in history", b.x() + 8, Math.min(mc.method_22683().method_4502() - 12, top + total + 2), -3814183);
        }
    }

    public static void preview(class_332 g, ClientConfig config, boolean critical) {
        class_310 mc = class_310.method_1551();
        Bounds b = SoundAlertHud.layout(mc.method_22683().method_4486(), mc.method_22683().method_4502(), config);
        long time = System.nanoTime() - 400000000L;
        double px = mc.field_1724 == null ? 0.0 : mc.field_1724.method_23317();
        double py = mc.field_1724 == null ? 72.0 : mc.field_1724.method_23318();
        double pz = mc.field_1724 == null ? 0.0 : mc.field_1724.method_23321();
        SoundObservation.Actor actor = critical ? SoundObservation.Actor.PLAYER : SoundObservation.Actor.UNKNOWN;
        SoundObservation observation = new SoundObservation(time, SoundObservation.Route.BLOCK_EVENT, "minecraft:block.chest.open", "containers", "container.open", critical ? "Block breaking - stone material" : "Chest opened", "minecraft:chest", px + 16.0, py - 8.0, pz - 16.0, -1, critical ? "00000000-0000-0000-0000-000000000001" : "", critical ? "Alex" : "", actor, 0.5f, 1.0f, 0L, 1, 1, false, critical ? 85 : 50);
        SoundIncident incident = new SoundIncident(-1L, observation.actionKey(), observation.label(), observation.category(), observation.blockId(), observation.soundId(), observation.x(), observation.y(), observation.z(), observation.actorUuid(), observation.actorName(), actor, false, 3, critical ? 85 : 50, critical ? SoundIncident.Priority.CRITICAL : SoundIncident.Priority.WARNING, "Preview only - no detection is recorded", time, time, false, List.of(observation));
        SoundAlertHud.draw(g, mc.field_1772, config, b.x(), b.y(), b.width(), b.height(), critical ? "CRITICAL" : "WARNING", SoundAlertHud.lines(incident, config), critical, config.soundDetector.showCount ? "x3" : "", 0L, Long.MAX_VALUE);
    }

    public static List<String> lines(SoundIncident i, ClientConfig config) {
        SoundDetectorSettings s = config.soundDetector;
        class_310 mc = class_310.method_1551();
        ArrayList<String> result = new ArrayList<String>();
        String actor = SoundAlertHud.hideNames(config) ? SoundAlertHud.actorLabel(i) : SoundAlertHud.actorLabel(i) + (String)(i.actorName() == null || i.actorName().isBlank() ? "" : " - " + SoundAlertHud.clean(i.actorName()));
        result.add(SoundAlertHud.template(s.titleTemplate, i, actor, config));
        if (s.showActor) {
            result.add(SoundAlertHud.template(s.detailTemplate, i, actor, config));
        }
        if (i.located() && mc.field_1724 != null) {
            double dx = i.x() - mc.field_1724.method_23317();
            double dz = i.z() - mc.field_1724.method_23321();
            double dy = i.y() - mc.field_1724.method_23318();
            ArrayList<String> location = new ArrayList<String>();
            if (s.showDistance) {
                location.add(String.format(Locale.ROOT, "%.0f m", Math.sqrt(dx * dx + dy * dy + dz * dz)));
            }
            if (s.showDirection) {
                location.add(SoundAlertHud.direction(dx, dz));
            }
            if (s.showHeight) {
                location.add(Math.abs(dy) < 2.0 ? "same height" : String.format(Locale.ROOT, "%.0f m %s", Math.abs(dy), dy < 0.0 ? "below" : "above"));
            }
            if (!location.isEmpty()) {
                result.add(String.join((CharSequence)" - ", location));
            }
            if (s.showCoordinates && !s.hideCoordinates) {
                result.add(String.format(Locale.ROOT, "XYZ %.1f / %.1f / %.1f", i.x(), i.y(), i.z()));
            }
        }
        if (s.showReason) {
            result.add(SoundAlertHud.clean(i.reason()));
        }
        if (s.showAge) {
            result.add(String.format(Locale.ROOT, "Last seen %.1f s ago", (double)Math.max(0L, System.nanoTime() - i.lastNanos()) / 1.0E9));
        }
        return result;
    }

    private static String actorLabel(SoundIncident i) {
        String string;
        if (i.probableSelf()) {
            string = "Probable local action";
        } else {
            switch (i.actor()) {
                default: {
                    throw new MatchException(null, null);
                }
                case PLAYER: {
                    string = "Identified player";
                    break;
                }
                case SELF: {
                    string = "Local action";
                    break;
                }
                case NON_PLAYER: {
                    string = "Non-player entity";
                    break;
                }
                case UNKNOWN: {
                    string = "Actor unknown";
                }
            }
        }
        return string;
    }

    private static String template(String pattern, SoundIncident i, String actor, ClientConfig config) {
        SoundDetectorSettings s = config.soundDetector;
        class_310 mc = class_310.method_1551();
        String distance = "unknown";
        String height = "unknown";
        String direction = "unknown";
        if (i.located() && mc.field_1724 != null) {
            double dx = i.x() - mc.field_1724.method_23317();
            double dz = i.z() - mc.field_1724.method_23321();
            double dy = i.y() - mc.field_1724.method_23318();
            distance = String.format(Locale.ROOT, "%.0f m", Math.sqrt(dx * dx + dy * dy + dz * dz));
            height = Math.abs(dy) < 2.0 ? "same height" : String.format(Locale.ROOT, "%.0f m %s", Math.abs(dy), dy < 0.0 ? "below" : "above");
            direction = SoundAlertHud.direction(dx, dz);
        }
        return SoundAlertHud.clean(pattern.replace("{event}", SoundAlertHud.clean(i.label())).replace("{actor}", s.showActor ? actor : "").replace("{distance}", s.showDistance ? distance : "").replace("{direction}", s.showDirection ? direction : "").replace("{height}", s.showHeight ? height : "").replace("{count}", s.showCount ? String.valueOf(i.count()) : "").replace("{reason}", s.showReason ? SoundAlertHud.clean(i.reason()) : ""));
    }

    private static boolean hideNames(ClientConfig c) {
        return c.soundDetector.hideNames || c.nameHider.enabled;
    }

    private static String direction(double dx, double dz) {
        if (Math.hypot(dx, dz) < 0.5) {
            return "here";
        }
        String[] names = new String[]{"E", "SE", "S", "SW", "W", "NW", "N", "NE"};
        return names[Math.floorMod((int)Math.round(Math.atan2(dz, dx) * 4.0 / Math.PI), 8)];
    }

    private static String clean(String text) {
        return text == null ? "" : text.replaceAll("[\\p{Cntrl}\u00a7]", "");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void draw(class_332 g, class_327 font, ClientConfig config, int x, int y, int w, int h, String priority, List<String> content, boolean critical, String badge, long first, long expires) {
        SoundDetectorSettings s = config.soundDetector;
        float scale = (float)w / (float)s.width;
        int color = critical ? s.criticalColor : s.warningColor;
        long now = System.nanoTime();
        double fade = 1.0;
        if (first != 0L && s.animation && config.clickGuiStyle.animationSpeed != 0.0) {
            double in = s.fadeInMillis == 0 ? 1.0 : Math.clamp((double)(now - first) / ((double)s.fadeInMillis * 1000000.0), 0.0, 1.0);
            double out = s.fadeOutMillis == 0 || expires == Long.MAX_VALUE ? 1.0 : Math.clamp((double)(expires - now) / ((double)s.fadeOutMillis * 1000000.0), 0.0, 1.0);
            fade = Math.min(in, out);
        }
        double previous = UiPaint.pushOpacity(fade);
        g.method_51448().pushMatrix();
        try {
            g.method_51448().translate((float)x + (float)((1.0 - fade) * (double)s.slidePixels * (double)scale), (float)y);
            g.method_51448().scale(scale, scale);
            float localH = (float)h / scale;
            int alpha = (int)Math.round(s.opacity * 255.0);
            if (s.shadow) {
                UiPaint.shadow(g, 0, 2, s.width, (int)Math.ceil(localH), s.radius, UiPaint.withOpacity(0x60000000));
            }
            if (s.material.equals("Glass") && config.clickGuiStyle.liquidGlass) {
                GlassPanel.drawGradient(g, 0.0f, 0.0f, s.width, localH, s.radius, UiPaint.withOpacity(alpha << 24 | s.topColor & 0xFFFFFF), UiPaint.withOpacity(alpha << 24 | s.bottomColor & 0xFFFFFF), 0.9f);
            } else {
                UiPaint.round(g, 0.0f, 0.0f, (float)s.width, localH, (float)s.radius, alpha << 24 | s.topColor & 0xFFFFFF);
            }
            for (int border = 0; border < s.borderThickness; ++border) {
                UiPaint.outline(g, (float)border, (float)border, (float)(s.width - border * 2), localH - (float)(border * 2), (float)Math.max(0, s.radius - border), (int)(s.borderOpacity * 255.0) << 24 | s.borderColor & 0xFFFFFF);
            }
            g.method_25294(0, s.radius, 3, (int)(localH - (float)s.radius), UiPaint.withOpacity(0xFF000000 | color & 0xFFFFFF));
            int pad = s.padding;
            float fs = (float)s.fontScale;
            SoundAlertHud.scaledText(g, font, priority, pad, pad, 0xFF000000 | color & 0xFFFFFF, fs, true);
            if (!badge.isEmpty()) {
                SoundAlertHud.scaledText(g, font, badge, (float)(s.width - pad) - (float)UiPaint.width(font, badge) * fs, pad, 0xFF000000 | s.textColor & 0xFFFFFF, fs, false);
            }
            float lineY = (float)pad + 15.0f * fs;
            int textColor = (int)(s.textOpacity * 255.0) << 24 | s.textColor & 0xFFFFFF;
            int lineLimit = s.compact || s.material.equals("Minimal") ? 2 : Math.max(1, (int)((localH - lineY - (float)pad) / (12.0f * fs)));
            for (int n = 0; n < content.size() && n < lineLimit; ++n) {
                String line = font.method_27523(content.get(n), Math.max(20, (int)((float)(s.width - pad * 2) / fs)));
                SoundAlertHud.scaledText(g, font, line, pad, lineY + (float)(n * 12) * fs, textColor, fs, false);
            }
        }
        finally {
            g.method_51448().popMatrix();
            UiPaint.popOpacity(previous);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void scaledText(class_332 g, class_327 font, String text, float x, float y, int color, float scale, boolean bold) {
        g.method_51448().pushMatrix();
        try {
            g.method_51448().translate(x, y);
            g.method_51448().scale(scale, scale);
            if (bold) {
                UiPaint.strong(g, font, text, 0, 0, color);
            } else {
                UiPaint.text(g, font, text, 0, 0, color);
            }
        }
        finally {
            g.method_51448().popMatrix();
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Bounds(int x, int y, int width, int height) {
        public boolean contains(double px, double py) {
            return px >= (double)this.x && py >= (double)this.y && px < (double)(this.x + this.width) && py < (double)(this.y + this.height);
        }
    }
}

