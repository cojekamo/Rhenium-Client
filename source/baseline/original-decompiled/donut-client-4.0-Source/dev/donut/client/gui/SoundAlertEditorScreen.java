/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.gui.SoundAlertHud;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.input.ModuleKeybinds;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class SoundAlertEditorScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private boolean critical;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public SoundAlertEditorScreen(class_437 parent, ClientConfig config, Runnable save, boolean critical) {
        super((class_2561)class_2561.method_43470((String)"Sound alert preview"));
        this.parent = parent;
        this.config = config;
        this.save = save;
        this.critical = critical;
    }

    protected void method_25426() {
        this.dragging = false;
        String[] anchors = new String[]{"TL", "Top", "TR", "Left", "Center", "Right", "BL", "Bottom", "BR"};
        int aw = Math.max(24, Math.min(42, (this.field_22789 - 40) / 9));
        int ax = (this.field_22789 - (aw + 2) * 9 + 2) / 2;
        for (int n = 0; n < anchors.length; ++n) {
            int anchor = n;
            this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)anchors[n]), b -> {
                this.config.soundDetector.x = (double)(anchor % 3) / 2.0;
                this.config.soundDetector.y = (double)(anchor / 3) / 2.0;
                this.save.run();
            }).method_46434(ax + n * (aw + 2), this.field_22790 - 57, aw, 20).method_46431());
        }
        int bw = Math.min(130, (this.field_22789 - 32) / 3);
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(this.critical ? "Show warning" : "Show critical")), b -> {
            this.critical = !this.critical;
            this.method_41843();
        }).method_46434(this.field_22789 / 2 - bw * 3 / 2 - 4, this.field_22790 - 31, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Reset position"), b -> {
            this.config.soundDetector.x = 0.5;
            this.config.soundDetector.y = 0.06;
            this.save.run();
        }).method_46434(this.field_22789 / 2 - bw / 2, this.field_22790 - 31, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), b -> this.method_25419()).method_46434(this.field_22789 / 2 + bw / 2 + 4, this.field_22790 - 31, bw, 20).method_46431());
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, 805702162);
        if (this.dragging) {
            g.method_25294(this.field_22789 / 2, 0, this.field_22789 / 2 + 1, this.field_22790, 813339064);
            g.method_25294(0, this.field_22790 / 2, this.field_22789, this.field_22790 / 2 + 1, 813339064);
        }
        SoundAlertHud.preview(g, this.config, this.critical);
        SoundAlertHud.Bounds b = SoundAlertHud.layout(this.field_22789, this.field_22790, this.config);
        if (this.dragging || b.contains(mx, my)) {
            UiPaint.outline(g, b.x(), b.y(), b.width(), b.height(), 8, -1864897025);
        }
        g.method_25300(this.field_22793, "Preview only - drag / arrows adjust / choose an anchor", this.field_22789 / 2, this.field_22790 - 75, -2037775);
        super.method_25394(g, mx, my, delta);
    }

    public boolean method_25402(class_11909 e, boolean doubled) {
        if (super.method_25402(e, doubled)) {
            return true;
        }
        SoundAlertHud.Bounds b = SoundAlertHud.layout(this.field_22789, this.field_22790, this.config);
        if (e.method_74245() != 0 || !b.contains(e.comp_4798(), e.comp_4799())) {
            return false;
        }
        this.dragging = true;
        this.grabX = e.comp_4798() - (double)b.x();
        this.grabY = e.comp_4799() - (double)b.y();
        return true;
    }

    public boolean method_25403(class_11909 e, double dx, double dy) {
        if (!this.dragging) {
            return super.method_25403(e, dx, dy);
        }
        SoundAlertHud.moveTo(this.config, this.field_22789, this.field_22790, e.comp_4798() - this.grabX, e.comp_4799() - this.grabY);
        return true;
    }

    public boolean method_25406(class_11909 e) {
        if (!this.dragging) {
            return super.method_25406(e);
        }
        this.dragging = false;
        this.save.run();
        return true;
    }

    public boolean method_25404(class_11908 e) {
        int dy;
        int dx;
        int n = e.comp_4795() == 263 ? -1 : (dx = e.comp_4795() == 262 ? 1 : 0);
        int n2 = e.comp_4795() == 265 ? -1 : (dy = e.comp_4795() == 264 ? 1 : 0);
        if (dx != 0 || dy != 0) {
            int step = (e.comp_4797() & 1) != 0 ? 10 : 1;
            SoundAlertHud.Bounds b = SoundAlertHud.layout(this.field_22789, this.field_22790, this.config);
            SoundAlertHud.moveTo(this.config, this.field_22789, this.field_22790, b.x() + dx * step, b.y() + dy * step);
            this.save.run();
            return true;
        }
        return super.method_25404(e);
    }

    public void method_25419() {
        this.save.run();
        this.field_22787.method_1507(this.parent);
    }

    public void method_25432() {
        this.dragging = false;
        this.save.run();
        ModuleKeybinds.suppressUntilReleased(this.field_22787);
    }

    public boolean method_25421() {
        return false;
    }
}

