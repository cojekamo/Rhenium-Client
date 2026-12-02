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
import dev.donut.client.gui.SoundAlertHud;
import dev.donut.client.sound.SoundIncident;
import dev.donut.client.sound.SoundObservation;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class SoundIncidentScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final SoundIncident incident;
    private int page;

    public SoundIncidentScreen(class_437 parent, ClientConfig config, SoundIncident incident) {
        super((class_2561)class_2561.method_43470((String)"Sound evidence"));
        this.parent = parent;
        this.config = config;
        this.incident = incident;
    }

    private int perPage() {
        return Math.max(1, (this.field_22790 - 82) / 12);
    }

    private List<String> lines() {
        ArrayList<String> out = new ArrayList<String>(SoundAlertHud.lines(this.incident, this.config));
        out.add("Priority: " + String.valueOf((Object)this.incident.priority()) + " / score: " + this.incident.score() + " heuristic points");
        out.add("Category: " + this.incident.category() + " / logical action: " + this.incident.actionKey());
        out.add("Known block: " + (this.incident.blockId().isEmpty() ? "unknown or shared material" : this.incident.blockId()));
        out.add("Sound: " + (this.incident.soundId().isEmpty() ? "event-derived" : this.incident.soundId()));
        out.add("Logical actions: " + this.incident.count() + " / retained observations: " + this.incident.evidence().size());
        for (int n = 0; n < this.incident.evidence().size(); ++n) {
            SoundObservation e = this.incident.evidence().get(n);
            out.add("");
            out.add("Observation " + (n + 1) + " - " + String.valueOf((Object)e.route()) + " / " + String.valueOf((Object)e.actor()));
            out.add("Action: " + e.actionKey() + " / " + e.label());
            out.add("Sound ID: " + (e.soundId().isEmpty() ? "none" : e.soundId()));
            out.add("Block ID: " + (e.blockId().isEmpty() ? "unknown" : e.blockId()));
            out.add("Event code: " + e.eventCode() + " / payload: " + e.data() + " / entity ID: " + e.entityId());
            out.add(String.format(Locale.ROOT, "Volume %.2f / pitch %.2f / variant seed %d", Float.valueOf(e.volume()), Float.valueOf(e.pitch()), e.seed()));
            if (e.global()) {
                out.add("Global effect - no localized source is claimed.");
            } else if (e.located() && !this.config.soundDetector.hideCoordinates) {
                out.add(String.format(Locale.ROOT, "Received position: %.3f / %.3f / %.3f", e.x(), e.y(), e.z()));
            }
            out.add("Probable self: " + e.probableSelf() + " / base evidence points: " + e.baseScore());
            if (this.config.soundDetector.hideNames || this.config.nameHider.enabled || e.actorName().isEmpty()) continue;
            out.add("Identified actor: " + e.actorName() + " / " + e.actorUuid());
        }
        return out;
    }

    protected void method_25426() {
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Previous"), b -> {
            if (this.page > 0) {
                --this.page;
            }
        }).method_46434(14, this.field_22790 - 30, 90, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Next"), b -> {
            if ((this.page + 1) * this.perPage() < this.lines().size()) {
                ++this.page;
            }
        }).method_46434(108, this.field_22790 - 30, 90, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), b -> this.method_25419()).method_46434(this.field_22789 - 104, this.field_22790 - 30, 90, 20).method_46431());
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, -267380958);
        g.method_25300(this.field_22793, "Sound event evidence - page " + (this.page + 1), this.field_22789 / 2, 12, -920069);
        List<String> lines = this.lines();
        this.page = Math.clamp((long)this.page, 0, Math.max(0, (lines.size() - 1) / this.perPage()));
        for (int n = this.page * this.perPage(); n < Math.min(lines.size(), (this.page + 1) * this.perPage()); ++n) {
            g.method_51433(this.field_22793, this.field_22793.method_27523(lines.get(n).replaceAll("[\\p{Cntrl}\u00a7]", ""), this.field_22789 - 28), 14, 38 + (n - this.page * this.perPage()) * 12, -3352346, false);
        }
        super.method_25394(g, mx, my, delta);
    }

    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        this.page = Math.clamp((long)(this.page - (int)Math.signum(vertical)), 0, Math.max(0, (this.lines().size() - 1) / this.perPage()));
        return true;
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }
}

