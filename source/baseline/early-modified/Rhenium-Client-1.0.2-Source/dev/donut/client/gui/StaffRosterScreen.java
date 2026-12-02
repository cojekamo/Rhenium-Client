/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.StaffDetectorSettings;
import dev.donut.client.staff.StaffDetectorController;
import dev.donut.client.staff.StaffDetectorEngine;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class StaffRosterScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private final String server;
    private class_342 input;
    private class_4185 remove;
    private String draft = "";
    private String message = "Usernames bind to UUIDs when their server profile is observed.";
    private StaffDetectorSettings.Member selected;
    private boolean evidence;
    private int offset;

    public StaffRosterScreen(class_437 parent, ClientConfig config, Runnable save) {
        super((class_2561)class_2561.method_43470((String)"Staff list / evidence"));
        this.parent = parent;
        this.config = config;
        this.save = save;
        this.server = StaffDetectorController.serverKey(class_310.method_1551());
    }

    private StaffDetectorController controller() {
        StaffDetectorController current = StaffDetectorController.get();
        return current != null && current.uses(this.config) ? current : null;
    }

    private List<StaffDetectorSettings.Member> members() {
        return this.config.staffDetector.roster(this.server);
    }

    private List<StaffDetectorEngine.Evidence> events() {
        return this.controller() == null ? List.of() : this.controller().history();
    }

    private int rows() {
        return Math.max(1, (this.field_22790 - 158) / 46);
    }

    private int total() {
        return this.evidence ? this.events().size() : this.members().size();
    }

    private int maxOffset() {
        return Math.max(0, this.total() - this.rows());
    }

    protected void method_25426() {
        this.input = (class_342)this.method_37063((class_364)new class_342(this.field_22793, 14, 44, Math.max(100, this.field_22789 - 116), 20, (class_2561)class_2561.method_43470((String)"Staff username or UUID")));
        this.input.method_1880(36);
        this.input.method_1852(this.draft);
        this.input.method_47404((class_2561)class_2561.method_43470((String)"Minecraft username or full UUID"));
        this.input.method_1863(value -> {
            this.draft = value;
        });
        this.input.field_22764 = !this.evidence;
        class_4185 add = (class_4185)this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Add staff"), button -> this.add()).method_46434(this.field_22789 - 96, 44, 82, 20).method_46431());
        add.field_22764 = !this.evidence;
        add.field_22763 = this.field_22787.field_1687 != null;
        int bw = Math.max(50, Math.min(116, (this.field_22789 - 40) / 4));
        int x = (this.field_22789 - (bw * 4 + 12)) / 2;
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Previous"), button -> {
            this.offset = Math.max(0, this.offset - this.rows());
        }).method_46434(x, this.field_22790 - 58, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Next"), button -> {
            this.offset = Math.min(this.maxOffset(), this.offset + this.rows());
        }).method_46434(x + bw + 4, this.field_22790 - 58, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(this.evidence ? "Staff list" : "Evidence")), button -> {
            this.evidence = !this.evidence;
            this.offset = 0;
            this.selected = null;
            this.method_41843();
        }).method_46434(x + (bw + 4) * 2, this.field_22790 - 58, bw, 20).method_46431());
        this.remove = (class_4185)this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Remove selected"), button -> {
            if (this.selected != null) {
                this.config.staffDetector.remove(this.server, this.selected);
                this.save.run();
                this.selected = null;
                this.message = "Staff entry removed.";
            }
        }).method_46434(x + (bw + 4) * 3, this.field_22790 - 58, bw, 20).method_46431());
        this.remove.field_22763 = false;
        this.remove.field_22764 = !this.evidence;
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), button -> this.method_25419()).method_46434(this.field_22789 / 2 - 50, this.field_22790 - 26, 100, 20).method_46431());
        if (!this.evidence) {
            this.method_48265((class_364)this.input);
        }
    }

    private void add() {
        if (this.field_22787.field_1687 == null) {
            this.message = "Join a world to edit that server's staff list.";
            return;
        }
        try {
            boolean added = this.config.staffDetector.add(this.server, this.draft);
            if (added) {
                this.save.run();
                this.input.method_1852("");
                this.message = "Added. Identity resolves from received server profiles.";
            } else {
                this.message = "That staff entry is already saved.";
            }
        }
        catch (IllegalArgumentException failure) {
            this.message = failure.getMessage();
        }
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, -267380958);
        g.method_25300(this.field_22793, this.evidence ? "Staff evidence history" : "Staff list for this server", this.field_22789 / 2, 10, -1708039);
        g.method_25300(this.field_22793, this.field_22793.method_27523(this.server, this.field_22789 - 28), this.field_22789 / 2, 27, -5586219);
        this.offset = Math.clamp((long)this.offset, 0, this.maxOffset());
        int y = 74;
        boolean privacy = this.config.nameHider.enabled;
        List views = this.controller() == null ? List.of() : this.controller().views();
        for (int index = this.offset; index < Math.min(this.total(), this.offset + this.rows()); ++index) {
            String observation;
            Object detail;
            Object name;
            boolean chosen = !this.evidence && this.members().get(index) == this.selected;
            g.method_25294(14, y, this.field_22789 - 14, y + 43, chosen ? -13613741 : -14931657);
            if (this.evidence) {
                StaffDetectorEngine.Evidence event = this.events().get(index);
                name = (privacy ? "Staff member" : event.name()) + " | " + String.valueOf((Object)event.kind());
                long age = Math.max(0L, (System.nanoTime() - event.timeNanos()) / 1000000000L);
                detail = (event.possible() ? "Possible / uncertain" : "Direct observation") + " | " + age + "s ago";
                observation = event.detail();
            } else {
                StaffDetectorSettings.Member member = this.members().get(index);
                Object object = name = privacy ? "Staff member" : member.label();
                detail = member.id() == null ? "Awaiting profile: identity unverified" : (privacy ? "UUID bound" : member.uuid);
                StaffDetectorEngine.View view = views.stream().filter(value -> value.id().equals(member.id())).findFirst().orElse(null);
                observation = view == null ? "Presence unknown" : view.description();
            }
            g.method_51433(this.field_22793, this.field_22793.method_27523((String)name, this.field_22789 - 48), 22, y + 5, -1905162, false);
            g.method_51433(this.field_22793, this.field_22793.method_27523((String)detail, this.field_22789 - 48), 22, y + 17, -6506031, false);
            g.method_51433(this.field_22793, this.field_22793.method_27523(observation, this.field_22789 - 48), 22, y + 29, -2766172, false);
            y += 46;
        }
        if (this.total() == 0) {
            g.method_25300(this.field_22793, this.evidence ? "No observations recorded in this session." : "Add the staff you want to track on this server.", this.field_22789 / 2, 84, -5586219);
        }
        String footer = this.evidence ? "History records observations. It cannot establish who is watching you." : this.message;
        g.method_51433(this.field_22793, this.field_22793.method_27523(footer, this.field_22789 - 28), 14, this.field_22790 - 85, -4929575, false);
        String status = this.controller() == null ? "Enable Staff Detector in this world to observe presence." : this.controller().diagnostics();
        g.method_51433(this.field_22793, this.field_22793.method_27523(status, this.field_22789 - 28), 14, this.field_22790 - 73, -6639677, false);
        this.remove.field_22763 = !this.evidence && this.selected != null && this.members().contains(this.selected);
        super.method_25394(g, mx, my, delta);
    }

    public boolean method_25402(class_11909 event, boolean doubled) {
        int index;
        if (super.method_25402(event, doubled)) {
            return true;
        }
        if (!this.evidence && event.method_74245() == 0 && event.comp_4798() >= 14.0 && event.comp_4798() < (double)(this.field_22789 - 14) && event.comp_4799() >= 74.0 && event.comp_4799() < (double)(74 + this.rows() * 46) && (index = this.offset + (int)((event.comp_4799() - 74.0) / 46.0)) < this.members().size()) {
            this.selected = this.members().get(index);
            this.remove.field_22763 = true;
            return true;
        }
        return false;
    }

    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        this.offset = Math.clamp((long)(this.offset - (int)Math.signum(vertical)), 0, this.maxOffset());
        return true;
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }
}

