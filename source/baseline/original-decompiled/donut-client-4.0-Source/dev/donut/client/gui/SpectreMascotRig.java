/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.gui;

import dev.donut.client.gui.SpectreMascotArt;
import dev.donut.client.gui.SpectreMascotCatalog;
import dev.donut.client.gui.SpectreMascotCloth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class SpectreMascotRig {
    private static final int INK = -15986149;
    private static final int WHITE = -526086;
    private static final int CYAN = -526086;
    private final float[] weights = new float[Role.values().length];
    private final float[] start = new float[this.weights.length];
    private Role target = Role.IDLE;
    private final SpectreMascotCloth cloth = new SpectreMascotCloth();
    private long changed;
    private long origin;
    private long last = -1L;
    private final Map<String, Float> moduleWeights = new LinkedHashMap<String, Float>();
    private final Map<String, Float> moduleStart = new LinkedHashMap<String, Float>();
    private String moduleTarget = "idle";
    private long moduleChanged;
    private boolean moduleMode;

    public SpectreMascotRig() {
        this.start[Role.IDLE.ordinal()] = 1.0f;
        this.weights[Role.IDLE.ordinal()] = 1.0f;
    }

    public void drawSplash(Canvas c, long now, float progress, boolean still) {
        float gaze;
        if (this.origin == 0L) {
            this.origin = now;
        }
        float t = still ? 0.0f : (float)(now - this.origin) / 1000.0f;
        float arrival = still ? 1.0f : SpectreMascotRig.smooth(Math.min(1.0f, t / 1.3f));
        float bob = still ? 0.0f : SpectreMascotRig.sin(t * 1.7f) * 3.5f;
        float bank = still ? 0.0f : SpectreMascotRig.sin(t * 0.9f) * 0.035f;
        this.cloth.step(now, bank, still ? 0.0f : SpectreMascotRig.sin(t) * 4.0f, 0.0f, still ? 0.0f : SpectreMascotRig.sin(t * 1.7f) * 3.0f, still);
        Rotate g = new Rotate(c, 128.0f, 128.0f + bob + (1.0f - arrival) * 18.0f, 1.0f, bank);
        float[] sheet = this.cloth.deform(SpectreMascotRig.body());
        for (int i = 0; i < sheet.length; i += 2) {
            float lower = Math.max(0.0f, (sheet[i + 1] + 15.0f) / 80.0f);
            int n = i;
            sheet[n] = sheet[n] + lower * (still ? 0.0f : SpectreMascotRig.sin(t * 2.0f + sheet[i + 1] * 0.07f) * 2.0f);
            sheet[i + 1] = 62.0f + (sheet[i + 1] - 62.0f) * (0.75f + 0.25f * arrival);
        }
        int opacity = Math.round((0.2f + 0.8f * arrival) * 255.0f);
        g.polygon(sheet, opacity << 24 | 0xF7F8FA);
        float blink = still ? 1.0f : 1.0f - 0.92f * SpectreMascotRig.blink(t % 7.0f, 5.6f, 0.35f);
        float f = gaze = still ? 0.0f : SpectreMascotRig.sin(t * 0.8f) * 2.0f;
        if (arrival > 0.35f) {
            SpectreMascotRig.eye(g, -20.0f + gaze, -20.0f, 0.0f, -1, blink, 1.0f, 0.0f);
            SpectreMascotRig.eye(g, 9.0f + gaze, -20.0f, 0.0f, 1, blink, 1.0f, 0.0f);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void draw(Canvas c, String id, long now, boolean reducedMotion) {
        if (this.moduleWeights.isEmpty()) {
            this.moduleWeights.put("idle", Float.valueOf(1.0f));
            this.moduleStart.put("idle", Float.valueOf(1.0f));
            this.moduleChanged = now;
        }
        this.updateModules(now, reducedMotion);
        if (!id.equals(this.moduleTarget)) {
            this.moduleStart.clear();
            this.moduleStart.putAll(this.moduleWeights);
            this.moduleWeights.putIfAbsent(id, Float.valueOf(0.0f));
            this.moduleStart.putIfAbsent(id, Float.valueOf(0.0f));
            this.moduleTarget = id;
            this.moduleChanged = now;
            if (reducedMotion) {
                this.updateModules(now, true);
            }
        }
        this.moduleMode = true;
        try {
            this.draw(c, SpectreMascotCatalog.coreRole(id), now, reducedMotion);
        }
        finally {
            this.moduleMode = false;
        }
    }

    private void updateModules(long now, boolean instant) {
        float p = instant ? 1.0f : SpectreMascotRig.smooth(Math.min(1.0f, Math.max(0.0f, (float)(now - this.moduleChanged) / 1450.0f)));
        for (Map.Entry<String, Float> entry : this.moduleWeights.entrySet()) {
            entry.setValue(Float.valueOf(SpectreMascotRig.lerp(this.moduleStart.getOrDefault(entry.getKey(), Float.valueOf(0.0f)).floatValue(), entry.getKey().equals(this.moduleTarget) ? 1.0f : 0.0f, p)));
        }
        this.moduleWeights.entrySet().removeIf(e -> ((Float)e.getValue()).floatValue() < 1.0E-5f && !((String)e.getKey()).equals(this.moduleTarget));
    }

    public void draw(Canvas c, Role role, long now, boolean reducedMotion) {
        float lookUp;
        float running;
        float fighting;
        if (this.last < 0L) {
            this.last = now;
            this.changed = now;
            this.origin = now;
        }
        this.update(now, reducedMotion);
        if (role != this.target) {
            System.arraycopy(this.weights, 0, this.start, 0, this.weights.length);
            this.target = role;
            this.changed = now;
            if (reducedMotion) {
                this.update(now, true);
            }
        }
        this.last = now;
        float t = reducedMotion ? 0.0f : (float)(now - this.origin) / 1000.0f;
        float cam = this.weights[Role.FREECAM.ordinal()];
        float hat = this.weights[Role.BUILDER.ordinal()];
        float orders = this.weights[Role.ORDERS.ordinal()];
        float fly = this.weights[Role.FLIGHT.ordinal()];
        float evil = 1.0f - this.weights[Role.IDLE.ordinal()];
        float w = 1.5707964f;
        float drift = (SpectreMascotRig.sin(t * w) * 18.0f + SpectreMascotRig.sin(t * w * 2.0f) * 6.0f) * evil;
        float bob = (SpectreMascotRig.sin(t * w * 2.0f) * 12.0f + SpectreMascotRig.sin(t * w) * 4.0f) * evil + this.weights[Role.MUSIC.ordinal()] * SpectreMascotRig.sin(t * 3.0f) * 2.0f + this.weights[Role.MOVEMENT.ordinal()] * SpectreMascotRig.sin(t * 25.13f) * 2.6f;
        float vx = (float)Math.cos(t * w) * 18.0f * w + (float)Math.cos(t * w * 2.0f) * 12.0f * w;
        float ax = -SpectreMascotRig.sin(t * w) * 18.0f * w * w - SpectreMascotRig.sin(t * w * 2.0f) * 24.0f * w * w;
        float ay = -SpectreMascotRig.sin(t * w * 2.0f) * 48.0f * w * w - SpectreMascotRig.sin(t * w) * 4.0f * w * w;
        float bank = 0.0f;
        this.cloth.step(now, bank, reducedMotion ? 0.0f : vx * evil, reducedMotion ? 0.0f : ax * evil, reducedMotion ? 0.0f : ay * evil, reducedMotion);
        float seated = 1.0f - evil;
        if (seated > 0.001f) {
            SpectreMascotRig.ellipse(c, 128.0f, 185.0f, 49.0f, 4.0f, (int)(seated * 65.0f) << 24 | 0x506574);
        }
        Rotate g = new Rotate(c, 128.0f + drift, 137.0f + bob + 22.0f * seated, 1.0f + seated * 0.005f * SpectreMascotRig.sin((double)t * 0.8), bank);
        float propCam = SpectreMascotRig.propPhase(cam);
        float propHat = SpectreMascotRig.propPhase(hat);
        float propOrders = SpectreMascotRig.propPhase(orders);
        float armCam = SpectreMascotRig.smooth(Math.min(1.0f, Math.max(0.0f, (cam - 0.15f) / 0.35f)));
        float handX = 42.0f + armCam * (12.0f + SpectreMascotRig.sin(t * 0.7853982f) * 5.0f);
        float handY = 12.0f - armCam * (26.0f + SpectreMascotRig.sin(t * 1.5707964f) * 3.0f);
        float hatX = SpectreMascotRig.lerp(39.0f, -4.0f, propHat);
        float hatY = SpectreMascotRig.lerp(13.0f, -66.0f, propHat) - SpectreMascotRig.sin((double)propHat * Math.PI) * 23.0f;
        float lift = SpectreMascotRig.sin((double)propHat * Math.PI);
        float rightX = SpectreMascotRig.lerp(handX, hatX, lift);
        float rightY = SpectreMascotRig.lerp(handY, hatY + 10.0f, lift);
        float extra = 0.0f;
        for (Role r : new Role[]{Role.SCOUT, Role.MINING, Role.FOOD, Role.GUARD}) {
            extra = Math.max(extra, SpectreMascotRig.propPhase(this.weights[r.ordinal()]));
        }
        float reach = Math.max(extra, Math.max(armCam, Math.max(propOrders, lift)));
        if (reach > 0.001f) {
            SpectreMascotRig.arm(g, 25.0f, 1.0f, rightX, rightY, reach);
        }
        if ((fighting = SpectreMascotRig.propPhase(this.weights[Role.COMBAT.ordinal()])) > 0.001f) {
            float jab = reducedMotion ? 0.0f : SpectreMascotRig.sin(t * 2.4f);
            SpectreMascotRig.arm(g, -27.0f, 2.0f, -43.0f - Math.max(0.0f, jab) * 6.0f, -4.0f, fighting);
            SpectreMascotRig.arm(g, 25.0f, 2.0f, 43.0f + Math.max(0.0f, -jab) * 6.0f, -4.0f, fighting);
        }
        if (fly > 0.001f) {
            SpectreMascotRig.arm(g, -29.0f, 2.0f, -50.0f, -7.0f, fly);
        }
        if ((running = SpectreMascotRig.propPhase(this.weights[Role.MOVEMENT.ordinal()])) > 0.001f) {
            SpectreMascotRig.arm(g, -28.0f, 3.0f, -47.0f, 4.0f + SpectreMascotRig.sin(t * 12.57f) * 13.0f, running);
            SpectreMascotRig.arm(g, 25.0f, 3.0f, 46.0f, 4.0f - SpectreMascotRig.sin(t * 12.57f) * 13.0f, running);
        }
        float[] sheet = this.cloth.deform(SpectreMascotRig.body());
        for (int i = 0; i < sheet.length; i += 2) {
            float lower = Math.max(0.0f, Math.min(1.0f, (sheet[i + 1] + 22.0f) / 84.0f));
            int n = i;
            sheet[n] = sheet[n] * (1.0f + seated * lower * 0.24f);
            if (!(sheet[i + 1] > -22.0f)) continue;
            sheet[i + 1] = -22.0f + (sheet[i + 1] + 22.0f) * (1.0f - seated * 0.44f);
        }
        g.polygon(sheet, -526086);
        if (running > 0.001f) {
            float stride = reducedMotion ? 0.0f : SpectreMascotRig.sin(t * 12.57f);
            float[] feet = this.cloth.deform(new float[]{-18.0f, 60.0f, 11.0f, 62.0f});
            SpectreMascotRig.sneaker(g, feet[0] - stride * 10.0f, feet[1] + 4.0f - Math.max(0.0f, stride) * 9.0f, running, -1, stride * 0.22f);
            SpectreMascotRig.sneaker(g, feet[2] + stride * 10.0f, feet[3] + 4.0f - Math.max(0.0f, -stride) * 9.0f, running, 1, -stride * 0.22f);
        }
        float phone = SpectreMascotRig.propPhase(seated);
        float f = lookUp = reducedMotion ? 0.0f : SpectreMascotRig.beat(t % 10.0f, 4.0f, 6.3f);
        if (phone > 0.001f) {
            for (int i = 7; i > 0; --i) {
                SpectreMascotRig.ellipse(g, -4.0f, -6.0f, 14 + i * 2, 14 + i * 2, (int)(phone * (float)(lookUp > 0.5f ? 2 : 4)) << 24 | 0x62CFE8);
            }
            SpectreMascotRig.phone(g, -4.0f, 16.0f, phone, t, reducedMotion);
        }
        float curious = reducedMotion ? 0.0f : SpectreMascotRig.beat(t % 16.0f, 0.3f, 2.6f);
        float suspicious = reducedMotion ? 0.0f : SpectreMascotRig.beat(t % 16.0f, 8.2f, 10.5f);
        float delight = reducedMotion ? 0.0f : cam * SpectreMascotRig.beat(t % 4.0f, 2.4f, 3.5f);
        float scan = reducedMotion ? 0.0f : orders * (SpectreMascotRig.beat(t % 8.0f, 1.0f, 3.3f) - SpectreMascotRig.beat(t % 8.0f, 4.6f, 6.8f));
        float gazeX = cam * (3.0f + SpectreMascotRig.sin(t * 0.7853982f) * 2.0f) + orders * 2.0f + curious * 3.0f * (1.0f - evil) - evil * suspicious * 2.0f;
        float gazeY = orders * (4.0f + scan * 2.0f) - cam * 2.0f + seated * SpectreMascotRig.lerp(5.0f, -1.0f, lookUp);
        float blink = reducedMotion ? 1.0f : Math.max(0.055f, 1.0f - 0.96f * SpectreMascotRig.lerp(SpectreMascotRig.blink(t % 10.0f, 7.4f, 0.7f), Math.max(SpectreMascotRig.blink(t % 8.0f, 4.25f, 0.3f), SpectreMascotRig.blink(t % 8.0f, 4.72f, 0.22f) * 0.75f), evil));
        float wink = reducedMotion ? 0.0f : cam * SpectreMascotRig.blink(t % 4.0f, 3.03f, 0.55f);
        float narrow = evil * (hat * 0.17f + orders * 0.12f + suspicious * 0.2f);
        float openness = SpectreMascotRig.lerp(0.8f, 1.0f, evil) - narrow + delight * 0.12f;
        SpectreMascotRig.eye(g, -20.0f + gazeX, -19.0f + gazeY, evil, -1, blink * openness, 1.0f, suspicious * evil * 0.06f);
        SpectreMascotRig.eye(g, 9.0f + gazeX, -19.0f + gazeY, evil, 1, Math.max(0.055f, blink * (1.0f - wink * 0.94f)) * openness, 1.0f, -suspicious * evil * 0.1f);
        this.extraProps(g, t, reducedMotion);
        if (this.moduleMode) {
            for (Map.Entry<String, Float> entry : this.moduleWeights.entrySet()) {
                float amount = SpectreMascotRig.propPhase(entry.getValue().floatValue());
                if (!(amount > 0.001f) || !SpectreMascotCatalog.custom(entry.getKey())) continue;
                SpectreMascotArt.draw(g, entry.getKey(), t, amount, reducedMotion);
            }
        }
        if (propCam > 0.001f) {
            float flash;
            float extension = propCam;
            float cameraX = rightX + extension * (12.0f + SpectreMascotRig.sin(t * 0.7853982f) * 15.0f);
            float cameraY = rightY - extension * (57.0f + SpectreMascotRig.sin(t * 0.7853982f + 0.8f) * 6.0f);
            g.line(new float[]{rightX, rightY, cameraX, cameraY}, -526086, 2.7f);
            SpectreMascotRig.camera(g, cameraX, cameraY, propCam * 0.78f, -0.1f + SpectreMascotRig.sin(t * 0.7853982f) * 0.18f);
            if (!reducedMotion && cam > 0.98f && (flash = SpectreMascotRig.blink(t % 4.0f, 3.1f, 0.13f)) > 0.0f) {
                int color = (int)(flash * 255.0f) << 24 | 0xFFFFFF;
                g.line(new float[]{cameraX - 10.0f, cameraY, cameraX + 10.0f, cameraY}, color, 1.4f);
                g.line(new float[]{cameraX, cameraY - 10.0f, cameraX, cameraY + 10.0f}, color, 1.4f);
            }
        }
        if (propHat > 0.001f) {
            SpectreMascotRig.hardhat(g, hatX, hatY, propHat * 0.8f);
        }
        if (propOrders > 0.001f) {
            SpectreMascotRig.clipboard(g, SpectreMascotRig.lerp(29.0f, 38.0f, propOrders), SpectreMascotRig.lerp(0.0f, 13.0f, propOrders), propOrders * 0.78f, -0.07f + SpectreMascotRig.sin(t * 1.5707964f) * 0.025f);
        }
    }

    private void update(long now, boolean instant) {
        float p = instant ? 1.0f : SpectreMascotRig.smooth(Math.min(1.0f, Math.max(0.0f, (float)(now - this.changed) / 1450.0f)));
        for (int i = 0; i < this.weights.length; ++i) {
            this.weights[i] = SpectreMascotRig.lerp(this.start[i], i == this.target.ordinal() ? 1.0f : 0.0f, p);
        }
    }

    private static float propPhase(float weight) {
        return SpectreMascotRig.smooth(Math.min(1.0f, Math.max(0.0f, (weight - 0.55f) / 0.45f)));
    }

    private static float blink(float t, float at, float duration) {
        float p = (t - at) / duration;
        if (p < 0.0f || p > 1.0f) {
            return 0.0f;
        }
        return (float)Math.pow(Math.sin((double)p * Math.PI), 2.0);
    }

    private static float beat(float t, float from, float to) {
        if (t <= from || t >= to) {
            return 0.0f;
        }
        float edge = Math.min(0.65f, (to - from) * 0.35f);
        return SpectreMascotRig.smooth(Math.min(1.0f, (t - from) / edge)) * SpectreMascotRig.smooth(Math.min(1.0f, (to - t) / edge));
    }

    static void arm(Canvas c, float x, float y, float ex, float ey, float amount) {
        if (amount < 0.025f) {
            return;
        }
        float dx = ex - x;
        float dy = ey - y;
        float length = (float)Math.sqrt(dx * dx + dy * dy);
        if (length < 3.0f) {
            return;
        }
        float nx = -dy / length;
        float ny = dx / length;
        float bend = Math.min(4.0f, length * 0.12f);
        float mx = (x + ex) / 2.0f + nx * bend;
        float my = (y + ey) / 2.0f + ny * bend;
        float[] xy = new float[66];
        int at = 0;
        for (int side = 0; side < 2; ++side) {
            for (int i = 0; i <= 15; ++i) {
                float p = side == 0 ? (float)i / 15.0f : 1.0f - (float)i / 15.0f;
                float a = 1.0f - p;
                float px = a * a * x + 2.0f * a * p * mx + p * p * ex;
                float py = a * a * y + 2.0f * a * p * my + p * p * ey;
                float tx = 2.0f * a * (mx - x) + 2.0f * p * (ex - mx);
                float ty = 2.0f * a * (my - y) + 2.0f * p * (ey - my);
                float norm = (float)Math.sqrt(tx * tx + ty * ty);
                float width = SpectreMascotRig.lerp(Math.min(8.0f, length * 0.25f), Math.min(4.0f, length * 0.18f), p) * (float)(side == 0 ? 1 : -1);
                xy[at++] = x + (px - ty / norm * width - x) * amount;
                xy[at++] = y + (py + tx / norm * width - y) * amount;
            }
        }
        float[] out = Arrays.copyOf(xy, at);
        c.polygon(out, -526086);
        SpectreMascotRig.ellipse(c, x + (ex - x) * amount, y + (ey - y) * amount, 4.0f * amount, 4.0f * amount, -526086);
    }

    private static float[] body() {
        Path p = new Path(-4.0f, -67.0f);
        p.curve(22.0f, -67.0f, 40.0f, -48.0f, 40.0f, -22.0f);
        p.curve(40.0f, -4.0f, 38.0f, 13.0f, 43.0f, 32.0f);
        p.curve(47.0f, 43.0f, 53.0f, 45.0f, 52.0f, 51.0f);
        p.curve(51.0f, 59.0f, 43.0f, 59.0f, 37.0f, 54.0f);
        p.curve(30.0f, 49.0f, 29.0f, 47.0f, 24.0f, 48.0f);
        p.curve(18.0f, 48.0f, 20.0f, 63.0f, 11.0f, 62.0f);
        p.curve(3.0f, 62.0f, 3.0f, 50.0f, -4.0f, 50.0f);
        p.curve(-12.0f, 49.0f, -10.0f, 62.0f, -20.0f, 60.0f);
        p.curve(-32.0f, 57.0f, -36.0f, 43.0f, -39.0f, 32.0f);
        p.curve(-45.0f, 16.0f, -48.0f, -4.0f, -48.0f, -22.0f);
        p.curve(-48.0f, -48.0f, -30.0f, -67.0f, -4.0f, -67.0f);
        return p.points();
    }

    private static void eye(Canvas c, float x, float y, float evil, int side, float blink, float width, float tilt) {
        Rotate g = new Rotate(c, x, y, 1.0f, (float)side * evil * -0.12f + tilt);
        Path p = new Path(-10.0f, SpectreMascotRig.lerp(0.0f, -8.0f, evil) * blink);
        p.curve(SpectreMascotRig.lerp(-10.0f, -13.0f, evil), SpectreMascotRig.lerp(-17.0f, -13.0f, evil) * blink, 10.0f, SpectreMascotRig.lerp(-17.0f, 0.0f, evil) * blink, 11.0f, SpectreMascotRig.lerp(0.0f, 6.0f, evil) * blink);
        p.curve(SpectreMascotRig.lerp(10.0f, 5.0f, evil), SpectreMascotRig.lerp(17.0f, 15.0f, evil) * blink, -10.0f, SpectreMascotRig.lerp(17.0f, 10.0f, evil) * blink, -10.0f, SpectreMascotRig.lerp(0.0f, -8.0f, evil) * blink);
        float[] xy = p.points();
        for (int i = 0; i < xy.length; i += 2) {
            int n = i;
            xy[n] = xy[n] * (width * (float)(side == 1 ? -1 : 1));
        }
        g.polygon(xy, -15986149);
    }

    private static void camera(Canvas c, float x, float y, float scale, float angle) {
        Rotate g = new Rotate(c, x, y, scale, angle);
        SpectreMascotRig.rounded(g, -15.0f, -10.0f, 30.0f, 20.0f, 4.0f, -526086);
        SpectreMascotRig.ellipse(g, 2.0f, 0.0f, 8.0f, 8.0f, -15986149);
        SpectreMascotRig.ellipse(g, 2.0f, 0.0f, 5.0f, 5.0f, -526086);
        SpectreMascotRig.ellipse(g, 2.0f, 0.0f, 3.0f, 3.0f, -15986149);
        SpectreMascotRig.ellipse(g, 0.0f, -2.0f, 1.5f, 1.5f, -526086);
        SpectreMascotRig.rounded(g, -12.0f, -13.0f, 8.0f, 4.0f, 1.0f, -15986149);
        SpectreMascotRig.rounded(g, -10.0f, -5.0f, 4.0f, 3.0f, 1.0f, -526086);
    }

    private static void phone(Canvas c, float x, float y, float scale, float t, boolean still) {
        float tap = still ? 0.0f : SpectreMascotRig.sin(t * 7.0f) * 0.9f;
        Rotate g = new Rotate(c, x, y, scale, -0.08f + tap * 0.015f);
        SpectreMascotRig.ellipse(g, -9.0f, 7.0f + tap, 4.0f, 5.0f, -526086);
        SpectreMascotRig.ellipse(g, 9.0f, 6.0f - tap, 4.0f, 5.0f, -526086);
        SpectreMascotRig.ellipse(g, -5.0f, 3.0f + tap, 2.7f, 3.4f, -526086);
        SpectreMascotRig.ellipse(g, 5.0f, 3.0f - tap, 2.7f, 3.4f, -526086);
        SpectreMascotRig.rounded(g, -10.0f, -15.0f, 20.0f, 30.0f, 3.0f, -15986149);
        SpectreMascotRig.rounded(g, -8.5f, -13.5f, 17.0f, 27.0f, 2.0f, -13217181);
        SpectreMascotRig.rounded(g, -7.0f, -12.0f, 7.0f, 11.0f, 2.0f, -15259854);
        SpectreMascotRig.ellipse(g, -3.5f, -9.0f, 2.0f, 2.0f, -9071196);
        SpectreMascotRig.ellipse(g, -3.5f, -4.0f, 2.0f, 2.0f, -9071196);
        SpectreMascotRig.ellipse(g, 3.0f, -9.0f, 1.1f, 1.1f, -2959675);
        g.line(new float[]{-2.0f, 10.0f, 3.0f, 10.0f}, -9861998, 1.0f);
    }

    private static void sneaker(Canvas c, float x, float y, float amount, int side, float angle) {
        Rotate g = new Rotate(c, x, y, amount, angle);
        SpectreMascotRig.rounded(g, -6.0f, -10.0f, 12.0f, 9.0f, 2.0f, -526086);
        float[] outline = new float[]{-12.0f, -7.0f, 2.0f, -7.0f, 6.0f, -2.0f, 15.0f, 1.0f, 17.0f, 7.0f, -13.0f, 7.0f};
        for (int i = 0; i < outline.length; i += 2) {
            int n = i;
            outline[n] = outline[n] * (float)side;
        }
        g.polygon(outline, -15986149);
        float[] upper = new float[]{-10.0f, -5.0f, 1.0f, -5.0f, 5.0f, 0.0f, 13.0f, 3.0f, 14.0f, 4.0f, -10.0f, 4.0f};
        for (int i = 0; i < upper.length; i += 2) {
            int n = i;
            upper[n] = upper[n] * (float)side;
        }
        g.polygon(upper, -1484700);
        g.line(new float[]{-11 * side, 5.0f, 15 * side, 5.0f}, -526086, 3.0f);
        g.line(new float[]{-6 * side, -2.0f, 1 * side, 1.0f}, -526086, 3.0f);
        g.line(new float[]{-1 * side, -4.0f, 2 * side, -2.0f}, -15986149, 1.0f);
        g.line(new float[]{2 * side, -2.0f, 5 * side, 0.0f}, -15986149, 1.0f);
    }

    private static void boxingGlove(Canvas c, float x, float y, float amount, int side, float jab) {
        Rotate g = new Rotate(c, x + (float)side * jab * 6.0f, y, amount, (float)side * 0.12f);
        SpectreMascotRig.rounded(g, -8.0f, 6.0f, 16.0f, 9.0f, 2.0f, -15986149);
        SpectreMascotRig.rounded(g, -5.0f, 8.0f, 10.0f, 5.0f, 1.0f, -3945006);
        SpectreMascotRig.ellipse(g, 0.0f, -2.0f, 12.0f, 13.0f, -15986149);
        SpectreMascotRig.ellipse(g, 0.0f, -2.0f, 9.5f, 10.5f, -3188379);
        SpectreMascotRig.ellipse(g, -side * 9, 3.0f, 5.0f, 7.0f, -15986149);
        SpectreMascotRig.ellipse(g, -side * 9, 3.0f, 3.2f, 5.0f, -2000768);
        g.line(new float[]{-4.0f, -8.0f, 2.0f, -10.0f, 5.0f, -8.0f}, -1205342, 1.5f);
    }

    private void extraProps(Canvas c, float t, boolean still) {
        float wave;
        float scout = SpectreMascotRig.propPhase(this.weights[Role.SCOUT.ordinal()]);
        float mine = SpectreMascotRig.propPhase(this.weights[Role.MINING.ordinal()]);
        float combat = SpectreMascotRig.propPhase(this.weights[Role.COMBAT.ordinal()]);
        float food = SpectreMascotRig.propPhase(this.weights[Role.FOOD.ordinal()]);
        float music = SpectreMascotRig.propPhase(this.weights[Role.MUSIC.ordinal()]);
        float guard = SpectreMascotRig.propPhase(this.weights[Role.GUARD.ordinal()]);
        float fly = SpectreMascotRig.propPhase(this.weights[Role.FLIGHT.ordinal()]);
        float f = wave = still ? 0.0f : SpectreMascotRig.sin(t * 2.0f);
        if (scout > 0.001f) {
            float raised = still ? 1.0f : SpectreMascotRig.beat(t % 8.0f, 1.0f, 6.6f);
            Rotate g = new Rotate(c, -4.0f + wave * 2.0f, SpectreMascotRig.lerp(8.0f, -20.0f, raised), scout, wave * 0.035f);
            SpectreMascotRig.rounded(g, -21.0f, -13.0f, 15.0f, 25.0f, 5.0f, -15986149);
            SpectreMascotRig.rounded(g, 6.0f, -13.0f, 15.0f, 25.0f, 5.0f, -15986149);
            SpectreMascotRig.rounded(g, -18.0f, -10.0f, 9.0f, 18.0f, 3.0f, -11701142);
            SpectreMascotRig.rounded(g, 9.0f, -10.0f, 9.0f, 18.0f, 3.0f, -11701142);
            g.line(new float[]{-7.0f, -3.0f, 7.0f, -3.0f}, -15986149, 7.0f);
            SpectreMascotRig.rounded(g, -5.0f, -7.0f, 10.0f, 7.0f, 2.0f, -8282219);
            SpectreMascotRig.ellipse(g, -14.0f, 8.0f, 10.0f, 10.0f, -15986149);
            SpectreMascotRig.ellipse(g, 14.0f, 8.0f, 10.0f, 10.0f, -15986149);
            SpectreMascotRig.ellipse(g, -14.0f, 8.0f, 7.0f, 7.0f, -9393475);
            SpectreMascotRig.ellipse(g, 14.0f, 8.0f, 7.0f, 7.0f, -9393475);
            SpectreMascotRig.ellipse(g, -16.0f, 6.0f, 2.5f, 2.5f, -2952459);
            SpectreMascotRig.ellipse(g, 12.0f, 6.0f, 2.5f, 2.5f, -2952459);
            SpectreMascotRig.ellipse(g, -23.0f, 5.0f, 4.0f, 6.0f, -526086);
            SpectreMascotRig.ellipse(g, 23.0f, 5.0f, 4.0f, 6.0f, -526086);
        }
        if (mine > 0.001f) {
            Rotate g = new Rotate(c, 48.0f, -3.0f, mine, -0.3f + wave * 0.22f);
            g.line(new float[]{-7.0f, 22.0f, 5.0f, -16.0f}, -15986149, 7.0f);
            g.line(new float[]{-7.0f, 22.0f, 5.0f, -16.0f}, -5009058, 4.0f);
            Path head = new Path(-14.0f, -14.0f);
            head.curve(-3.0f, -23.0f, 17.0f, -21.0f, 25.0f, -9.0f);
            head.curve(11.0f, -15.0f, 2.0f, -14.0f, -14.0f, -10.0f);
            head.curve(-15.0f, -11.0f, -15.0f, -13.0f, -14.0f, -14.0f);
            g.polygon(head.points(), -8144439);
        }
        if (combat > 0.001f) {
            float jab = still ? 0.0f : SpectreMascotRig.sin(t * 2.4f);
            SpectreMascotRig.boxingGlove(c, -43.0f, -4.0f, combat, -1, Math.max(0.0f, jab));
            SpectreMascotRig.boxingGlove(c, 43.0f, -4.0f, combat, 1, Math.max(0.0f, -jab));
        }
        if (guard > 0.001f) {
            Rotate g = new Rotate(c, 41.0f, 9.0f, guard, wave * 0.035f);
            Path shield = new Path(-17.0f, -21.0f);
            shield.curve(-9.0f, -24.0f, 9.0f, -24.0f, 17.0f, -21.0f);
            shield.curve(18.0f, -4.0f, 13.0f, 14.0f, 0.0f, 22.0f);
            shield.curve(-13.0f, 14.0f, -18.0f, -4.0f, -17.0f, -21.0f);
            g.polygon(shield.points(), -15986149);
            Path inset = new Path(-13.0f, -18.0f);
            inset.curve(-6.0f, -20.0f, 6.0f, -20.0f, 13.0f, -18.0f);
            inset.curve(14.0f, -3.0f, 10.0f, 10.0f, 0.0f, 17.0f);
            inset.curve(-10.0f, 10.0f, -14.0f, -3.0f, -13.0f, -18.0f);
            g.polygon(inset.points(), -11301501);
            g.line(new float[]{0.0f, -12.0f, 0.0f, 9.0f}, -2240531, 3.0f);
            g.line(new float[]{-8.0f, -3.0f, 8.0f, -3.0f}, -2240531, 3.0f);
        }
        if (food > 0.001f) {
            Rotate g = new Rotate(c, 38.0f, -1.0f - wave * 4.0f, food, 0.0f);
            SpectreMascotRig.ellipse(g, 0.0f, 0.0f, 12.0f, 12.0f, -15986149);
            SpectreMascotRig.ellipse(g, 0.0f, 0.0f, 10.0f, 10.0f, -2313096);
            for (Object spot : (Path)new float[][]{{-4.0f, -4.0f}, {4.0f, -3.0f}, {0.0f, 4.0f}, {6.0f, 5.0f}, {-6.0f, 3.0f}}) {
                SpectreMascotRig.ellipse(g, (float)spot[0], (float)spot[1], 1.6f, 1.6f, -9876681);
            }
            SpectreMascotRig.ellipse(g, -8.0f, 7.0f, 4.0f, 4.0f, -526086);
        }
        if (music > 0.001f) {
            Rotate g = new Rotate(c, -4.0f, -48.0f, music, 0.0f);
            float[] arc = new float[34];
            for (int i = 0; i < 17; ++i) {
                float a = (float)Math.PI + (float)i / 16.0f * (float)Math.PI;
                arc[i * 2] = 38.0f * (float)Math.cos(a);
                arc[i * 2 + 1] = 25.0f * (float)Math.sin(a);
            }
            g.line(arc, -15986149, 7.0f);
            g.line(arc, -7701063, 4.0f);
            SpectreMascotRig.rounded(g, -42.0f, -3.0f, 12.0f, 21.0f, 4.0f, -15986149);
            SpectreMascotRig.rounded(g, 30.0f, -3.0f, 12.0f, 21.0f, 4.0f, -15986149);
            SpectreMascotRig.rounded(g, -39.0f, 0.0f, 6.0f, 15.0f, 2.0f, -4873246);
            SpectreMascotRig.rounded(g, 33.0f, 0.0f, 6.0f, 15.0f, 2.0f, -4873246);
            g.line(new float[]{48.0f, 8.0f + wave * 2.0f, 48.0f, -3.0f + wave * 2.0f, 54.0f, -5.0f + wave * 2.0f}, -4873246, 2.0f);
            SpectreMascotRig.ellipse(g, 46.0f, 9.0f + wave * 2.0f, 3.0f, 2.0f, -4873246);
        }
        if (fly > 0.001f) {
            Rotate g = new Rotate(c, -4.0f, -41.0f, fly, 0.0f);
            g.line(new float[]{-36.0f, 0.0f, 36.0f, 0.0f}, -4549016, 4.0f);
            SpectreMascotRig.rounded(g, -21.0f, -7.0f, 19.0f, 14.0f, 5.0f, -15986149);
            SpectreMascotRig.rounded(g, 2.0f, -7.0f, 19.0f, 14.0f, 5.0f, -15986149);
            SpectreMascotRig.rounded(g, -18.0f, -4.0f, 13.0f, 8.0f, 3.0f, -8339501);
            SpectreMascotRig.rounded(g, 5.0f, -4.0f, 13.0f, 8.0f, 3.0f, -8339501);
            g.line(new float[]{-2.0f, 0.0f, 2.0f, 0.0f}, -4549016, 3.0f);
        }
    }

    private static void hardhat(Canvas c, float x, float y, float scale) {
        Rotate g = new Rotate(c, x, y, scale, 0.0f);
        Path outer = new Path(-31.0f, 7.0f);
        outer.curve(-31.0f, -16.0f, -18.0f, -27.0f, 0.0f, -27.0f);
        outer.curve(19.0f, -27.0f, 31.0f, -16.0f, 31.0f, 7.0f);
        outer.curve(14.0f, 8.0f, -14.0f, 8.0f, -31.0f, 7.0f);
        g.polygon(outer.points(), -15986149);
        Path dome = new Path(-28.0f, 6.0f);
        dome.curve(-28.0f, -14.0f, -16.0f, -24.0f, 0.0f, -24.0f);
        dome.curve(17.0f, -24.0f, 28.0f, -14.0f, 28.0f, 6.0f);
        dome.curve(14.0f, 7.0f, -14.0f, 7.0f, -28.0f, 6.0f);
        g.polygon(dome.points(), -15293);
        g.line(new float[]{-4.0f, -23.0f, -4.0f, 5.0f}, -5730, 4.0f);
        g.line(new float[]{-20.0f, -12.0f, -22.0f, 4.0f}, -4359400, 2.0f);
        g.line(new float[]{20.0f, -12.0f, 22.0f, 4.0f}, -4359400, 2.0f);
        SpectreMascotRig.rounded(g, -35.0f, 5.0f, 70.0f, 11.0f, 4.0f, -15986149);
        SpectreMascotRig.rounded(g, -32.0f, 7.0f, 64.0f, 7.0f, 3.0f, -11419);
        SpectreMascotRig.rounded(g, -24.0f, -1.0f, 6.0f, 2.0f, 1.0f, -6789347);
        SpectreMascotRig.rounded(g, 18.0f, -1.0f, 6.0f, 2.0f, 1.0f, -6789347);
    }

    private static void clipboard(Canvas c, float x, float y, float scale, float angle) {
        Rotate g = new Rotate(c, x, y, scale, angle);
        SpectreMascotRig.rounded(g, -20.0f, -28.0f, 40.0f, 56.0f, 4.0f, -15986149);
        SpectreMascotRig.rounded(g, -17.5f, -25.5f, 35.0f, 51.0f, 2.0f, -3827112);
        SpectreMascotRig.rounded(g, -14.0f, -21.0f, 28.0f, 43.0f, 1.0f, -1556);
        SpectreMascotRig.rounded(g, -10.0f, -31.0f, 20.0f, 10.0f, 3.0f, -15986149);
        SpectreMascotRig.rounded(g, -7.5f, -29.0f, 15.0f, 6.0f, 2.0f, -5851710);
        for (int i = 0; i < 4; ++i) {
            float row = -11 + i * 8;
            SpectreMascotRig.rounded(g, -10.0f, row, 4.5f, 4.5f, 0.5f, -12561565);
            SpectreMascotRig.rounded(g, -9.0f, row + 1.0f, 2.5f, 2.5f, 0.2f, -1556);
            g.line(new float[]{-2.0f, row + 2.0f, 9.0f, row + 2.0f}, -12561565, 1.4f);
            if (i >= 3) continue;
            g.line(new float[]{-10.0f, row + 2.0f, -8.0f, row + 4.0f, -5.0f, row - 0.5f}, -14315650, 1.8f);
        }
    }

    private static void rounded(Canvas c, float x, float y, float w, float h, float radius, int color) {
        float[] xy = new float[80];
        int at = 0;
        for (int corner = 0; corner < 4; ++corner) {
            for (int i = 0; i < 10; ++i) {
                float a = (float)(-1.5707963267948966 + (double)corner * Math.PI / 2.0 + (double)((float)i / 9.0f) * Math.PI / 2.0);
                float cx = corner < 2 ? x + w - radius : x + radius;
                float cy = corner == 0 || corner == 3 ? y + radius : y + h - radius;
                xy[at++] = cx + radius * (float)Math.cos(a);
                xy[at++] = cy + radius * (float)Math.sin(a);
            }
        }
        c.polygon(xy, color);
    }

    private static void triangle(Canvas c, float a, float b, float d, float e, float f, float g, int color) {
        c.polygon(new float[]{a, b, d, e, f, g}, color);
    }

    private static void ellipse(Canvas c, float x, float y, float rx, float ry, int color) {
        float[] xy = new float[64];
        for (int i = 0; i < 32; ++i) {
            float a = (float)i / 32.0f * (float)Math.PI * 2.0f;
            xy[i * 2] = x + rx * (float)Math.cos(a);
            xy[i * 2 + 1] = y + ry * (float)Math.sin(a);
        }
        c.polygon(xy, color);
    }

    private static float sin(double t) {
        return (float)Math.sin(t);
    }

    private static float pulse(float t, float center, float half) {
        return Math.max(0.0f, 1.0f - Math.abs(t - center) / half);
    }

    private static float smooth(float p) {
        return p * p * p * (p * (p * 6.0f - 15.0f) + 10.0f);
    }

    private static float lerp(float a, float b, float p) {
        return a + (b - a) * p;
    }

    private static int lerpColor(int a, int b, float p) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            out |= (int)SpectreMascotRig.lerp(a >>> shift & 0xFF, b >>> shift & 0xFF, p) << shift;
        }
        return out;
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Role {
        IDLE,
        ACTIVE,
        MOVEMENT,
        MUSIC,
        FOOD,
        MINING,
        GUARD,
        COMBAT,
        SCOUT,
        BUILDER,
        ORDERS,
        FLIGHT,
        FREECAM;

    }

    @Environment(value=EnvType.CLIENT)
    private static final class Rotate
    implements Canvas {
        final Canvas canvas;
        final float x;
        final float y;
        final float s;
        final float cos;
        final float sin;

        Rotate(Canvas c, float x, float y, float s, float a) {
            this.canvas = c;
            this.x = x;
            this.y = y;
            this.s = s;
            this.cos = (float)Math.cos(a);
            this.sin = (float)Math.sin(a);
        }

        float[] map(float[] xy) {
            float[] out = (float[])xy.clone();
            for (int i = 0; i < out.length; i += 2) {
                out[i] = this.x + this.s * (xy[i] * this.cos - xy[i + 1] * this.sin);
                out[i + 1] = this.y + this.s * (xy[i] * this.sin + xy[i + 1] * this.cos);
            }
            return out;
        }

        @Override
        public void polygon(float[] xy, int color) {
            if (this.s >= 0.02f) {
                this.canvas.polygon(this.map(xy), color);
            }
        }

        @Override
        public void line(float[] xy, int color, float width) {
            if (this.s >= 0.02f) {
                this.canvas.line(this.map(xy), color, width * this.s);
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    public static interface Canvas {
        public void polygon(float[] var1, int var2);

        public void line(float[] var1, int var2, float var3);
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Path {
        final ArrayList<Float> xy = new ArrayList();
        float x;
        float y;

        Path(float x, float y) {
            this.x = x;
            this.y = y;
            this.xy.add(Float.valueOf(x));
            this.xy.add(Float.valueOf(y));
        }

        void curve(float ax, float ay, float bx, float by, float ex, float ey) {
            for (int i = 1; i <= 12; ++i) {
                float p = (float)i / 12.0f;
                float a = 1.0f - p;
                this.xy.add(Float.valueOf(a * a * a * this.x + 3.0f * a * a * p * ax + 3.0f * a * p * p * bx + p * p * p * ex));
                this.xy.add(Float.valueOf(a * a * a * this.y + 3.0f * a * a * p * ay + 3.0f * a * p * p * by + p * p * p * ey));
            }
            this.x = ex;
            this.y = ey;
        }

        float[] points() {
            float[] out = new float[this.xy.size() - 2];
            for (int i = 0; i < out.length; ++i) {
                out[i] = this.xy.get(i).floatValue();
            }
            return out;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static class Transform
    implements Canvas {
        final Canvas canvas;
        final float x;
        final float y;
        final float s;

        Transform(Canvas c, float x, float y) {
            this(c, x, y, 1.0f);
        }

        Transform(Canvas c, float x, float y, float s) {
            this.canvas = c;
            this.x = x;
            this.y = y;
            this.s = s;
        }

        float[] map(float[] xy) {
            float[] out = (float[])xy.clone();
            for (int i = 0; i < out.length; i += 2) {
                out[i] = this.s == 1.0f ? out[i] + this.x : this.x + (out[i] - this.x) * this.s;
                out[i + 1] = this.s == 1.0f ? out[i + 1] + this.y : this.y + (out[i + 1] - this.y) * this.s;
            }
            return out;
        }

        @Override
        public void polygon(float[] xy, int color) {
            if (this.s >= 0.02f) {
                this.canvas.polygon(this.map(xy), color);
            }
        }

        @Override
        public void line(float[] xy, int color, float width) {
            if (this.s >= 0.02f) {
                this.canvas.line(this.map(xy), color, width * this.s);
            }
        }
    }
}

