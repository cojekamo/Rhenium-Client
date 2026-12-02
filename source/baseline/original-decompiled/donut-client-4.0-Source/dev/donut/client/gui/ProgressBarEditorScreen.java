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
import dev.donut.client.gui.ProgressBarHud;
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
public final class ProgressBarEditorScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private boolean dragging;
    private boolean dirty;
    private double grabX;
    private double grabY;

    public ProgressBarEditorScreen(class_437 parent, ClientConfig config, Runnable save) {
        super((class_2561)class_2561.method_43470((String)"Move Progress Bar"));
        this.parent = parent;
        this.config = config;
        this.save = save;
    }

    protected void method_25426() {
        this.dragging = false;
        int buttonWidth = Math.min(132, Math.max(60, (this.field_22789 - 32) / 2));
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Reset position"), button -> {
            this.config.progressBar.x = 0.5;
            this.config.progressBar.y = 0.12;
            this.dirty = true;
            this.flush();
        }).method_46434(this.field_22789 / 2 - buttonWidth - 4, this.field_22790 - 32, buttonWidth, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), button -> this.method_25419()).method_46434(this.field_22789 / 2 + 4, this.field_22790 - 32, buttonWidth, 20).method_46431());
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, 671484434);
        if (this.dragging) {
            g.method_25294(this.field_22789 / 2, 0, this.field_22789 / 2 + 1, this.field_22790, 813339064);
            g.method_25294(0, this.field_22790 / 2, this.field_22789, this.field_22790 / 2 + 1, 813339064);
        }
        ProgressBarHud.render(g, this.config, this.config.progressBar.completedStages);
        ProgressBarHud.Bounds bounds = ProgressBarHud.layout(this.field_22789, this.field_22790, this.config);
        if (this.dragging || bounds.contains(mx, my)) {
            UiPaint.outline(g, bounds.x(), bounds.y(), bounds.width(), bounds.height(), 10.0f, 1893722367);
        }
        String hint = "Drag to move  /  Arrow keys to adjust  /  Esc to return";
        UiPaint.smallText(g, this.field_22793, hint, Math.max(6.0f, (float)(this.field_22789 - UiPaint.smallWidth(this.field_22793, hint)) / 2.0f), this.field_22790 - 49, -2958870);
        if (!this.config.progressBar.enabled) {
            String preview = "Progress Bar preview - enable the module to show it in game";
            UiPaint.smallText(g, this.field_22793, preview, Math.max(6.0f, (float)(this.field_22789 - UiPaint.smallWidth(this.field_22793, preview)) / 2.0f), this.field_22790 - 64, -5852985);
        }
        super.method_25394(g, mx, my, delta);
    }

    public boolean method_25402(class_11909 event, boolean doubled) {
        if (super.method_25402(event, doubled)) {
            return true;
        }
        if (event.method_74245() != 0) {
            return false;
        }
        ProgressBarHud.Bounds bounds = ProgressBarHud.layout(this.field_22789, this.field_22790, this.config);
        if (!bounds.contains(event.comp_4798(), event.comp_4799())) {
            return false;
        }
        this.dragging = true;
        this.grabX = event.comp_4798() - (double)bounds.x();
        this.grabY = event.comp_4799() - (double)bounds.y();
        return true;
    }

    public boolean method_25403(class_11909 event, double dx, double dy) {
        if (!this.dragging) {
            return super.method_25403(event, dx, dy);
        }
        ProgressBarHud.moveTo(this.config, this.field_22789, this.field_22790, event.comp_4798() - this.grabX, event.comp_4799() - this.grabY);
        this.dirty = true;
        return true;
    }

    public boolean method_25406(class_11909 event) {
        if (!this.dragging) {
            return super.method_25406(event);
        }
        this.dragging = false;
        this.flush();
        return true;
    }

    public boolean method_25404(class_11908 event) {
        int dy;
        int dx;
        int n = event.comp_4795() == 263 ? -1 : (dx = event.comp_4795() == 262 ? 1 : 0);
        int n2 = event.comp_4795() == 265 ? -1 : (dy = event.comp_4795() == 264 ? 1 : 0);
        if (dx != 0 || dy != 0) {
            int step = (event.comp_4797() & 1) != 0 ? 10 : 1;
            ProgressBarHud.Bounds bounds = ProgressBarHud.layout(this.field_22789, this.field_22790, this.config);
            ProgressBarHud.moveTo(this.config, this.field_22789, this.field_22790, bounds.x() + (float)(dx * step), bounds.y() + (float)(dy * step));
            this.dirty = true;
            this.flush();
            return true;
        }
        return super.method_25404(event);
    }

    private void flush() {
        if (this.dirty) {
            this.save.run();
            this.dirty = false;
        }
    }

    public void method_25419() {
        this.flush();
        this.field_22787.method_1507(this.parent);
    }

    public void method_25432() {
        this.dragging = false;
        this.flush();
        ModuleKeybinds.suppressUntilReleased(this.field_22787);
    }

    public boolean method_25421() {
        return false;
    }
}

