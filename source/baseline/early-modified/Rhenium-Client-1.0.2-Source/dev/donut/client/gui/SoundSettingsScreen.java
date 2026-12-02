/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.gui.SoundAlertEditorScreen;
import dev.donut.client.gui.SoundRulesScreen;
import dev.donut.client.gui.SoundSettingsJsonScreen;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class SoundSettingsScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private String query = "";
    private String tab = "Appearance";
    private String status = "Changes save automatically.";
    private int page;
    private final List<Label> labels = new ArrayList<Label>();
    private static final List<String> TABS = List.of("Detection", "Alerts", "Appearance", "Audio", "Privacy");
    private boolean refresh;

    public SoundSettingsScreen(class_437 parent, ClientConfig config, Runnable save) {
        super((class_2561)class_2561.method_43470((String)"Sound Detector settings"));
        this.parent = parent;
        this.config = config;
        this.save = save;
    }

    private String group(String name) {
        if (List.of("hideNames", "hideCoordinates", "showActor", "showCoordinates", "showDirection", "showDistance", "showHeight", "showCount", "showReason", "showAge").contains(name)) {
            return "Privacy";
        }
        if (name.toLowerCase(Locale.ROOT).contains("sound") || List.of("chime", "volume", "pitch", "audioWhenHidden", "repeatCount", "repeatIntervalSeconds").contains(name)) {
            return "Audio";
        }
        if (List.of("x", "y", "scale", "fontScale", "width", "padding", "radius", "opacity", "topColor", "bottomColor", "textColor", "warningColor", "criticalColor", "borderColor", "borderOpacity", "textOpacity", "shadow", "borderThickness", "material", "compact", "animation", "fadeInMillis", "fadeOutMillis", "slidePixels", "priorityFirst", "titleTemplate", "detailTemplate").contains(name)) {
            return "Appearance";
        }
        if (name.toLowerCase(Locale.ROOT).contains("history") || name.toLowerCase(Locale.ROOT).contains("card") || name.toLowerCase(Locale.ROOT).contains("cooldown") || List.of("popup", "chat", "showInMenus", "showWhenHudHidden", "respectHud", "durationSeconds", "worldMarkers", "markerSeconds", "pinCritical").contains(name)) {
            return "Alerts";
        }
        return "Detection";
    }

    private List<Field> fields() {
        ArrayList<Field> fields = new ArrayList<Field>();
        for (Field field : SoundDetectorSettings.class.getFields()) {
            Class<?> type;
            if (Modifier.isStatic(field.getModifiers()) || List.of("enabled", "favorite", "preset", "settingsVersion", "maxObservations").contains(field.getName()) || (type = field.getType()) != Boolean.TYPE && type != Integer.TYPE && type != Double.TYPE && type != Long.TYPE && type != Float.TYPE && type != String.class || (!this.query.isBlank() ? !SoundSettingsScreen.label(field.getName()).toLowerCase(Locale.ROOT).contains(this.query.toLowerCase(Locale.ROOT)) : !this.group(field.getName()).equals(this.tab))) continue;
            fields.add(field);
        }
        fields.sort(Comparator.comparing(Field::getName));
        return fields;
    }

    private int perPage() {
        return Math.max(1, (this.field_22790 - 142) / 30);
    }

    protected void method_25426() {
        this.labels.clear();
        int tabWidth = Math.max(40, Math.min(100, (this.field_22789 - 28) / TABS.size()));
        int tabX = (this.field_22789 - tabWidth * TABS.size()) / 2;
        for (int n = 0; n < TABS.size(); ++n) {
            String chosen = TABS.get(n);
            this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)((this.tab.equals(chosen) ? "> " : "") + chosen)), b -> {
                this.tab = chosen;
                this.page = 0;
                this.query = "";
                this.method_41843();
            }).method_46434(tabX + n * tabWidth, 30, tabWidth - 2, 20).method_46431());
        }
        class_342 search = (class_342)this.method_37063((class_364)new class_342(this.field_22793, 14, 56, this.field_22789 - 28, 20, (class_2561)class_2561.method_43470((String)"Search settings")));
        search.method_1880(80);
        search.method_1852(this.query);
        search.method_47404((class_2561)class_2561.method_43470((String)"Search all sound preferences"));
        search.method_1863(v -> {
            this.query = v;
            this.page = 0;
            this.rebuildSettingRows();
        });
        this.buildRows();
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Previous"), b -> {
            if (this.page > 0) {
                --this.page;
                this.method_41843();
            }
        }).method_46434(14, this.field_22790 - 52, 85, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Next"), b -> {
            if ((this.page + 1) * this.perPage() < this.fields().size()) {
                ++this.page;
                this.method_41843();
            }
        }).method_46434(103, this.field_22790 - 52, 85, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Rules / areas"), b -> this.field_22787.method_1507((class_437)new SoundRulesScreen(this, this.config, this.save))).method_46434(this.field_22789 - 230, this.field_22790 - 52, 105, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Advanced JSON"), b -> this.field_22787.method_1507((class_437)new SoundSettingsJsonScreen(this, this.config, this.save))).method_46434(this.field_22789 - 121, this.field_22790 - 52, 107, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Preview / move"), b -> this.field_22787.method_1507((class_437)new SoundAlertEditorScreen(this, this.config, this.save, false))).method_46434(14, this.field_22790 - 27, 105, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)("Reset " + this.tab.toLowerCase(Locale.ROOT))), b -> this.resetGroup()).method_46434(123, this.field_22790 - 27, 120, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), b -> this.method_25419()).method_46434(this.field_22789 - 99, this.field_22790 - 27, 85, 20).method_46431());
    }

    private void rebuildSettingRows() {
        this.refresh = true;
    }

    public void method_25393() {
        if (this.refresh) {
            this.refresh = false;
            this.method_41843();
            for (class_364 child : this.method_25396()) {
                class_342 e;
                if (!(child instanceof class_342) || (e = (class_342)child).method_46427() != 56) continue;
                this.method_48265((class_364)e);
                e.method_1872(false);
                break;
            }
        }
    }

    private void buildRows() {
        List<Field> fields = this.fields();
        this.page = Math.clamp((long)this.page, 0, Math.max(0, (fields.size() - 1) / this.perPage()));
        int valueWidth = Math.max(100, Math.min(240, this.field_22789 / 2 - 20));
        for (int n = this.page * this.perPage(); n < Math.min(fields.size(), (this.page + 1) * this.perPage()); ++n) {
            Field field = fields.get(n);
            int y = 84 + (n - this.page * this.perPage()) * 30;
            this.labels.add(new Label(SoundSettingsScreen.label(field.getName()), 18, y + 6));
            try {
                if (field.getType() == Boolean.TYPE) {
                    this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(field.getBoolean(this.config.soundDetector) ? "On" : "Off")), b -> {
                        try {
                            field.setBoolean(this.config.soundDetector, !field.getBoolean(this.config.soundDetector));
                            this.changed();
                            b.method_25355((class_2561)class_2561.method_43470((String)(field.getBoolean(this.config.soundDetector) ? "On" : "Off")));
                        }
                        catch (ReflectiveOperationException e) {
                            this.status = "Unable to change preference.";
                        }
                    }).method_46434(this.field_22789 - valueWidth - 14, y, valueWidth, 20).method_46431());
                    continue;
                }
                if (field.getName().equals("material")) {
                    this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)field.get(this.config.soundDetector).toString()), b -> {
                        try {
                            List<String> options = List.of("Glass", "Solid", "Minimal");
                            String current = field.get(this.config.soundDetector).toString();
                            field.set(this.config.soundDetector, options.get((options.indexOf(current) + 1) % options.size()));
                            this.changed();
                            b.method_25355((class_2561)class_2561.method_43470((String)field.get(this.config.soundDetector).toString()));
                        }
                        catch (ReflectiveOperationException e) {
                            this.status = "Unable to change material.";
                        }
                    }).method_46434(this.field_22789 - valueWidth - 14, y, valueWidth, 20).method_46431());
                    continue;
                }
                class_342 edit = (class_342)this.method_37063((class_364)new class_342(this.field_22793, this.field_22789 - valueWidth - 14, y, valueWidth, 20, (class_2561)class_2561.method_43470((String)SoundSettingsScreen.label(field.getName()))));
                edit.method_1880(field.getType() == String.class ? 256 : 32);
                String value = field.getName().endsWith("Color") ? String.format(Locale.ROOT, "#%06X", field.getInt(this.config.soundDetector) & 0xFFFFFF) : String.valueOf(field.get(this.config.soundDetector));
                edit.method_1852(value);
                edit.method_1863(v -> {
                    try {
                        Object parsed;
                        Class<?> type = field.getType();
                        if (type == String.class) {
                            parsed = v;
                        } else if (type == Integer.TYPE) {
                            parsed = field.getName().endsWith("Color") ? Integer.parseInt(v.replace("#", ""), 16) : Integer.parseInt(v);
                        } else if (type == Long.TYPE) {
                            parsed = Long.parseLong(v);
                        } else if (type == Float.TYPE) {
                            float f = Float.parseFloat(v);
                            if (!Float.isFinite(f)) {
                                throw new NumberFormatException();
                            }
                            parsed = Float.valueOf(f);
                        } else {
                            double d = Double.parseDouble(v);
                            if (!Double.isFinite(d)) {
                                throw new NumberFormatException();
                            }
                            parsed = d;
                        }
                        field.set(this.config.soundDetector, parsed);
                        this.changed();
                        edit.method_1868(-1510918);
                    }
                    catch (NumberFormatException | ReflectiveOperationException e) {
                        edit.method_1868(-30317);
                        this.status = "Enter a valid value. Colors use #RRGGBB.";
                    }
                });
                continue;
            }
            catch (ReflectiveOperationException e) {
                this.status = "Some preferences could not be displayed.";
            }
        }
    }

    private void changed() {
        this.config.soundDetector.sanitize();
        this.save.run();
        this.status = "Saved. Numeric limits are applied automatically.";
    }

    private void resetGroup() {
        SoundDetectorSettings defaults = new SoundDetectorSettings();
        for (Field field : SoundDetectorSettings.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !this.group(field.getName()).equals(this.tab) || List.of("enabled", "favorite", "preset", "rules", "zones", "profiles", "categories").contains(field.getName())) continue;
            try {
                field.set(this.config.soundDetector, field.get(defaults));
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                // empty catch block
            }
        }
        this.changed();
        this.method_41843();
    }

    static String label(String text) {
        String spaced = text.replaceAll("([a-z])([A-Z])", "$1 $2");
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, -267380958);
        g.method_25300(this.field_22793, "Sound Detector - " + this.tab, this.field_22789 / 2, 12, -920069);
        for (Label l : this.labels) {
            g.method_51433(this.field_22793, this.field_22793.method_27523(l.text, this.field_22789 / 2 - 30), l.x, l.y, -3352346, false);
        }
        g.method_51433(this.field_22793, this.field_22793.method_27523(this.status, this.field_22789 - 28), 14, this.field_22790 - 66, -6308653, false);
        super.method_25394(g, mx, my, delta);
    }

    public void method_25419() {
        this.changed();
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }

    @Environment(value=EnvType.CLIENT)
    private record Label(String text, int x, int y) {
    }
}

