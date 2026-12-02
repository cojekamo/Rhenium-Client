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
import dev.donut.client.gui.SoundSettingsScreen;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class SoundRuleFormScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private final Object entry;
    private int page;
    private final List<RowLabel> labels = new ArrayList<RowLabel>();
    private String status = "Changes save automatically. Sound/block filters accept a bounded * wildcard.";

    public SoundRuleFormScreen(class_437 parent, ClientConfig config, Runnable save, Object entry) {
        super((class_2561)class_2561.method_43470((String)"Edit sound rule"));
        this.parent = parent;
        this.config = config;
        this.save = save;
        this.entry = entry;
    }

    private List<Field> fields() {
        ArrayList<Field> out = new ArrayList<Field>();
        for (Field f2 : this.entry.getClass().getFields()) {
            if (Modifier.isStatic(f2.getModifiers()) || !f2.getType().isPrimitive() && f2.getType() != String.class) continue;
            out.add(f2);
        }
        out.sort(Comparator.comparingInt(f -> f.getName().equals("name") ? 0 : (f.getName().equals("enabled") ? 1 : 2)).thenComparing(Field::getName));
        return out;
    }

    private int perPage() {
        return Math.max(1, (this.field_22790 - 100) / 28);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    protected void method_25426() {
        this.labels.clear();
        List<Field> fields = this.fields();
        this.page = Math.clamp((long)this.page, 0, Math.max(0, (fields.size() - 1) / this.perPage()));
        int controlW = Math.max(100, Math.min(260, this.field_22789 / 2 - 20));
        int n = this.page * this.perPage();
        while (true) {
            block17: {
                if (n >= Math.min(fields.size(), (this.page + 1) * this.perPage())) {
                    this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Previous"), b -> {
                        if (this.page > 0) {
                            --this.page;
                            this.method_41843();
                        }
                    }).method_46434(14, this.field_22790 - 30, 90, 20).method_46431());
                    this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Next"), b -> {
                        if ((this.page + 1) * this.perPage() < fields.size()) {
                            ++this.page;
                            this.method_41843();
                        }
                    }).method_46434(108, this.field_22790 - 30, 90, 20).method_46431());
                    this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Done"), b -> this.method_25419()).method_46434(this.field_22789 - 104, this.field_22790 - 30, 90, 20).method_46431());
                    return;
                }
                Field f = fields.get(n);
                int y = 42 + (n - this.page * this.perPage()) * 28;
                String name = SoundSettingsScreen.label(f.getName());
                this.labels.add(new RowLabel(name, y + 6));
                try {
                    if (f.getType() == Boolean.TYPE) {
                        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(f.getBoolean(this.entry) ? "On" : "Off")), b -> {
                            try {
                                f.setBoolean(this.entry, !f.getBoolean(this.entry));
                                this.changed();
                                b.method_25355((class_2561)class_2561.method_43470((String)(f.getBoolean(this.entry) ? "On" : "Off")));
                            }
                            catch (ReflectiveOperationException e) {
                                this.status = "Could not update filter.";
                            }
                        }).method_46434(this.field_22789 - controlW - 14, y, controlW, 20).method_46431());
                        break block17;
                    }
                    if (List.of("priority", "category", "actor", "route").contains(f.getName())) {
                        List<String> options = switch (f.getName()) {
                            case "priority" -> List.of("INFO", "WARNING", "CRITICAL");
                            case "category" -> {
                                ArrayList<String> all = new ArrayList<String>();
                                all.add("");
                                all.addAll(SoundDetectorSettings.CATEGORIES);
                                yield all;
                            }
                            case "actor" -> List.of("", "PLAYER", "UNKNOWN", "SELF", "NON_PLAYER");
                            default -> List.of("", "POSITIONAL", "ENTITY_SOUND", "BLOCK_EVENT", "LEVEL_EVENT", "ENTITY_EVENT", "EXPLOSION", "MINING", "DAMAGE", "CLIENT_DERIVED");
                        };
                        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)(f.get(this.entry).toString().isEmpty() ? "Any" : f.get(this.entry).toString())), b -> {
                            try {
                                String next = (String)options.get((options.indexOf(f.get(this.entry).toString()) + 1) % options.size());
                                f.set(this.entry, next);
                                this.changed();
                                b.method_25355((class_2561)class_2561.method_43470((String)(next.isEmpty() ? "Any" : next)));
                            }
                            catch (ReflectiveOperationException e) {
                                this.status = "Could not update filter.";
                            }
                        }).method_46434(this.field_22789 - controlW - 14, y, controlW, 20).method_46431());
                    } else {
                        class_342 edit = (class_342)this.method_37063((class_364)new class_342(this.field_22793, this.field_22789 - controlW - 14, y, controlW, 20, (class_2561)class_2561.method_43470((String)name)));
                        edit.method_1880(128);
                        edit.method_1852(String.valueOf(f.get(this.entry)));
                        edit.method_1863(v -> {
                            try {
                                if (f.getType() == String.class) {
                                    f.set(this.entry, v);
                                } else if (f.getType() == Integer.TYPE) {
                                    f.setInt(this.entry, Integer.parseInt(v));
                                } else {
                                    double value = Double.parseDouble(v);
                                    if (!Double.isFinite(value)) {
                                        throw new NumberFormatException();
                                    }
                                    f.setDouble(this.entry, value);
                                }
                                this.changed();
                                edit.method_1868(-1510918);
                            }
                            catch (NumberFormatException | ReflectiveOperationException e) {
                                edit.method_1868(-30317);
                                this.status = "Enter a valid value.";
                            }
                        });
                    }
                }
                catch (ReflectiveOperationException e) {
                    this.status = "Could not display a filter.";
                }
            }
            ++n;
        }
    }

    private void changed() {
        Object object = this.entry;
        if (object instanceof SoundDetectorSettings.Rule) {
            SoundDetectorSettings.Rule r = (SoundDetectorSettings.Rule)object;
            r.sanitize();
        }
        if ((object = this.entry) instanceof SoundDetectorSettings.Zone) {
            SoundDetectorSettings.Zone z = (SoundDetectorSettings.Zone)object;
            z.sanitize();
        }
        this.save.run();
        this.status = "Saved. All populated filters must match.";
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, -267380958);
        g.method_25300(this.field_22793, this.entry instanceof SoundDetectorSettings.Zone ? "Expected area" : "Custom sound rule", this.field_22789 / 2, 14, -920069);
        for (RowLabel l : this.labels) {
            g.method_51433(this.field_22793, this.field_22793.method_27523(l.text, this.field_22789 / 2 - 30), 18, l.y, -3352346, false);
        }
        g.method_51433(this.field_22793, this.field_22793.method_27523(this.status, this.field_22789 - 28), 14, this.field_22790 - 46, -4994853, false);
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
    private record RowLabel(String text, int y) {
    }
}

