/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.gui.SoundRuleFormScreen;
import dev.donut.client.gui.SoundSettingsJsonScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class SoundRulesScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private boolean areas;
    private int page;
    private String status = "Rules combine their filters with AND. Empty filters match any source.";

    public SoundRulesScreen(class_437 parent, ClientConfig config, Runnable save) {
        super((class_2561)class_2561.method_43470((String)"Sound rules and expected areas"));
        this.parent = parent;
        this.config = config;
        this.save = save;
    }

    private int perPage() {
        return Math.max(1, (this.field_22790 - 120) / 28);
    }

    protected void method_25426() {
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(this.areas ? "Show rules" : "Show expected areas")), b -> {
            this.areas = !this.areas;
            this.page = 0;
            this.method_41843();
        }).method_46434(14, 34, 150, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(this.areas ? "Add current area" : "Add rule")), b -> {
            if (this.areas) {
                if (this.config.soundDetector.zones.size() >= 64) {
                    this.status = "Maximum 64 areas.";
                    return;
                }
                SoundDetectorSettings.Zone z = new SoundDetectorSettings.Zone();
                if (this.field_22787.field_1724 != null) {
                    z.x = this.field_22787.field_1724.method_23317();
                    z.y = this.field_22787.field_1724.method_23318();
                    z.z = this.field_22787.field_1724.method_23321();
                }
                if (this.field_22787.field_1687 != null) {
                    z.dimension = this.field_22787.field_1687.method_27983().method_29177().toString();
                }
                this.config.soundDetector.zones.add(z);
                this.save.run();
                this.field_22787.method_1507((class_437)new SoundRuleFormScreen(this, this.config, this.save, z));
            } else {
                if (this.config.soundDetector.rules.size() >= 64) {
                    this.status = "Maximum 64 rules.";
                    return;
                }
                SoundDetectorSettings.Rule r = new SoundDetectorSettings.Rule();
                this.config.soundDetector.rules.add(r);
                this.save.run();
                this.field_22787.method_1507((class_437)new SoundRuleFormScreen(this, this.config, this.save, r));
            }
        }).method_46434(170, 34, 135, 20).method_46431());
        int count = this.areas ? this.config.soundDetector.zones.size() : this.config.soundDetector.rules.size();
        this.page = Math.clamp((long)this.page, 0, Math.max(0, (count - 1) / this.perPage()));
        for (int n = this.page * this.perPage(); n < Math.min(count, (this.page + 1) * this.perPage()); ++n) {
            int index = n;
            int y = 64 + (n - this.page * this.perPage()) * 28;
            String name = this.areas ? this.config.soundDetector.zones.get((int)n).name : this.config.soundDetector.rules.get((int)n).name;
            this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)this.field_22793.method_27523(name, this.field_22789 - 240)), b -> {
                Object entry = this.areas ? this.config.soundDetector.zones.get(index) : this.config.soundDetector.rules.get(index);
                this.field_22787.method_1507((class_437)new SoundRuleFormScreen(this, this.config, this.save, entry));
            }).method_46434(14, y, Math.max(100, this.field_22789 - 210), 22).method_46431());
            this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(this.areas ? (this.config.soundDetector.zones.get((int)n).mute ? "Muted" : "Observe") : (this.config.soundDetector.rules.get((int)n).enabled ? "Enabled" : "Disabled"))), b -> {
                if (this.areas) {
                    SoundDetectorSettings.Zone z = this.config.soundDetector.zones.get(index);
                    z.mute = !z.mute;
                } else {
                    SoundDetectorSettings.Rule r = this.config.soundDetector.rules.get(index);
                    r.enabled = !r.enabled;
                }
                this.save.run();
                this.method_41843();
            }).method_46434(this.field_22789 - 190, y, 90, 22).method_46431());
            this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Delete"), b -> {
                if (this.areas) {
                    this.config.soundDetector.zones.remove(index);
                } else {
                    this.config.soundDetector.rules.remove(index);
                }
                this.save.run();
                this.method_41843();
            }).method_46434(this.field_22789 - 96, y, 82, 22).method_46431());
        }
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Previous"), b -> {
            if (this.page > 0) {
                --this.page;
                this.method_41843();
            }
        }).method_46434(14, this.field_22790 - 30, 90, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Next"), b -> {
            if ((this.page + 1) * this.perPage() < count) {
                ++this.page;
                this.method_41843();
            }
        }).method_46434(108, this.field_22790 - 30, 90, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Advanced JSON"), b -> this.field_22787.method_1507((class_437)new SoundSettingsJsonScreen(this, this.config, this.save))).method_46434(this.field_22789 - 224, this.field_22790 - 30, 116, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), b -> this.method_25419()).method_46434(this.field_22789 - 104, this.field_22790 - 30, 90, 20).method_46431());
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, -267380958);
        g.method_25300(this.field_22793, this.areas ? "Expected sound areas" : "Custom sound rules", this.field_22789 / 2, 12, -920069);
        g.method_51433(this.field_22793, this.field_22793.method_27523(this.status, this.field_22789 - 28), 14, this.field_22790 - 46, -4994853, false);
        super.method_25394(g, mx, my, delta);
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }
}

