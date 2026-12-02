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
 *  net.minecraft.class_342
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.gui.SoundAlertHud;
import dev.donut.client.gui.SoundIncidentScreen;
import dev.donut.client.sound.SoundDetectorController;
import dev.donut.client.sound.SoundIncident;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class SoundHistoryScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private class_342 search;
    private int offset;
    private long selectedId = -1L;
    private String message = "Select an incident to inspect its evidence.";
    private String query = "";

    public SoundHistoryScreen(class_437 parent, ClientConfig config) {
        super((class_2561)class_2561.method_43470((String)"Sound activity history"));
        this.parent = parent;
        this.config = config;
    }

    private SoundDetectorController controller() {
        return SoundDetectorController.get();
    }

    protected void method_25426() {
        this.search = (class_342)this.method_37063((class_364)new class_342(this.field_22793, 14, 34, Math.max(100, this.field_22789 - 28), 20, (class_2561)class_2561.method_43470((String)"Filter history")));
        this.search.method_1880(100);
        this.search.method_1852(this.query);
        this.search.method_47404((class_2561)class_2561.method_43470((String)"Filter event, category, priority, or reason"));
        this.search.method_1863(v -> {
            this.query = v;
            this.offset = 0;
            this.selectedId = -1L;
        });
        int count = 7;
        int bw = Math.max(40, Math.min(112, (this.field_22789 - 28 - 4 * (count - 1)) / count));
        int x = (this.field_22789 - (bw + 4) * count + 4) / 2;
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Acknowledge"), b -> {
            SoundIncident i = this.selected();
            if (i != null && this.controller() != null) {
                this.controller().acknowledge(i.id());
            }
        }).method_46434(x, this.field_22790 - 28, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Snooze 60s"), b -> {
            SoundIncident i = this.selected();
            if (i != null && this.controller() != null) {
                this.controller().muteSource(i.id(), 60.0);
                this.message = "Source snoozed for 60 seconds.";
            }
        }).method_46434(x + (bw + 4), this.field_22790 - 28, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Copy position"), b -> {
            SoundIncident i = this.selected();
            if (i != null && i.located() && !this.config.soundDetector.hideCoordinates) {
                this.field_22787.field_1774.method_1455(String.format(Locale.ROOT, "%.1f %.1f %.1f", i.x(), i.y(), i.z()));
                this.message = "Position copied.";
            } else {
                this.message = "Position unavailable or hidden.";
            }
        }).method_46434(x + 2 * (bw + 4), this.field_22790 - 28, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Export"), b -> {
            try {
                this.message = this.controller() == null ? "Detector not initialized." : "Saved " + String.valueOf(this.controller().exportHistory().getFileName());
            }
            catch (Exception e) {
                this.message = "Could not export: " + e.getMessage();
            }
        }).method_46434(x + 3 * (bw + 4), this.field_22790 - 28, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Clear"), b -> {
            if (this.controller() != null) {
                this.controller().clearHistory();
            }
            this.selectedId = -1L;
            this.offset = 0;
        }).method_46434(x + 4 * (bw + 4), this.field_22790 - 28, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Inspect"), b -> {
            SoundIncident i = this.selected();
            if (i != null) {
                this.field_22787.method_1507((class_437)new SoundIncidentScreen(this, this.config, i));
            }
        }).method_46434(x + 5 * (bw + 4), this.field_22790 - 28, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), b -> this.method_25419()).method_46434(x + 6 * (bw + 4), this.field_22790 - 28, bw, 20).method_46431());
    }

    private List<SoundIncident> rows() {
        if (this.controller() == null) {
            return List.of();
        }
        String q = this.query.toLowerCase(Locale.ROOT);
        return this.controller().history().stream().filter(i -> (i.label() + " " + i.category() + " " + i.reason() + " " + String.valueOf((Object)i.priority()) + " " + String.valueOf((Object)i.actor())).toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    private int rowCount() {
        return Math.max(1, (this.field_22790 - 190) / 28);
    }

    private SoundIncident selected() {
        return this.rows().stream().filter(i -> i.id() == this.selectedId).findFirst().orElse(null);
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, -317713121);
        g.method_25300(this.field_22793, "Sound activity history", this.field_22789 / 2, 12, -985861);
        List<SoundIncident> rows = this.rows();
        this.offset = Math.clamp((long)this.offset, 0, Math.max(0, rows.size() - this.rowCount()));
        int y = 62;
        for (int n = this.offset; n < Math.min(rows.size(), this.offset + this.rowCount()); ++n) {
            SoundIncident i = rows.get(n);
            int color = i.priority() == SoundIncident.Priority.CRITICAL ? this.config.soundDetector.criticalColor : this.config.soundDetector.warningColor;
            g.method_25294(14, y, this.field_22789 - 14, y + 25, i.id() == this.selectedId ? -13417388 : -14866635);
            g.method_25294(14, y, 17, y + 25, 0xFF000000 | color & 0xFFFFFF);
            String text = String.valueOf((Object)i.priority()) + "  " + i.label() + "  x" + i.count() + "  [" + i.category() + "]";
            g.method_51433(this.field_22793, this.field_22793.method_27523(text, this.field_22789 - 48), 23, y + 8, -1709327, false);
            y += 28;
        }
        if (rows.isEmpty()) {
            g.method_25300(this.field_22793, "No matching incidents. Received activity appears here while enabled.", this.field_22789 / 2, 76, -4997172);
        }
        int detailY = this.field_22790 - 116;
        g.method_25294(14, detailY - 4, this.field_22789 - 14, this.field_22790 - 40, -15261395);
        SoundIncident selected = this.selected();
        if (selected != null) {
            List<String> lines = SoundAlertHud.lines(selected, this.config);
            int lineY = detailY;
            for (String line : lines) {
                if (lineY > this.field_22790 - 56) break;
                g.method_51433(this.field_22793, this.field_22793.method_27523(line, this.field_22789 - 48), 22, lineY, -3023383, false);
                lineY += 12;
            }
            String evidence = "Evidence: " + selected.evidence().size() + " observations / score " + selected.score() + " points";
            g.method_51433(this.field_22793, this.field_22793.method_27523(evidence, this.field_22789 - 48), 22, this.field_22790 - 51, -7359791, false);
        } else {
            g.method_51433(this.field_22793, this.field_22793.method_27523(this.message, this.field_22789 - 48), 22, detailY, -4404518, false);
        }
        g.method_51433(this.field_22793, this.field_22793.method_27523(this.message, this.field_22789 - 28), 14, this.field_22790 - 40, -6308653, false);
        super.method_25394(g, mx, my, delta);
    }

    public boolean method_25402(class_11909 e, boolean doubled) {
        if (super.method_25402(e, doubled)) {
            return true;
        }
        if (e.method_74245() == 0 && e.comp_4798() >= 14.0 && e.comp_4798() < (double)(this.field_22789 - 14) && e.comp_4799() >= 62.0 && e.comp_4799() < (double)(62 + this.rowCount() * 28)) {
            int index = this.offset + (int)(e.comp_4799() - 62.0) / 28;
            if (index < this.rows().size()) {
                this.selectedId = this.rows().get(index).id();
            }
            return true;
        }
        return false;
    }

    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        this.offset = Math.clamp((long)(this.offset - (int)(vertical * 3.0)), 0, Math.max(0, this.rows().size() - this.rowCount()));
        return true;
    }

    public boolean method_25404(class_11908 e) {
        if (e.comp_4795() == 264 || e.comp_4795() == 265) {
            List<SoundIncident> entries = this.rows();
            if (entries.isEmpty()) {
                return true;
            }
            int current = -1;
            for (int n = 0; n < entries.size(); ++n) {
                if (entries.get(n).id() != this.selectedId) continue;
                current = n;
            }
            int next = Math.clamp((long)(current + (e.comp_4795() == 264 ? 1 : -1)), 0, entries.size() - 1);
            this.selectedId = entries.get(next).id();
            this.offset = Math.clamp((long)(next - this.rowCount() + 1), 0, Math.max(0, entries.size() - this.rowCount()));
            return true;
        }
        return super.method_25404(e);
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }
}

