/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonParser
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_7529
 */
package dev.donut.client.gui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.SoundDetectorSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7529;

@Environment(value=EnvType.CLIENT)
public final class SoundSettingsJsonScreen
extends class_437 {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private class_7529 editor;
    private String draft;
    private String status = "Advanced: edit rules, source filters, profiles, areas, or safe text templates.";

    public SoundSettingsJsonScreen(class_437 parent, ClientConfig config, Runnable save) {
        super((class_2561)class_2561.method_43470((String)"Advanced sound preferences"));
        this.parent = parent;
        this.config = config;
        this.save = save;
        this.draft = JSON.toJson((Object)config.soundDetector);
    }

    protected void method_25426() {
        this.editor = (class_7529)this.method_37063((class_364)class_7529.method_71507().method_71508(14).method_71512(48).method_71513(true).method_71515(true).method_71509(this.field_22793, this.field_22789 - 28, Math.max(40, this.field_22790 - 106), (class_2561)class_2561.method_43470((String)"Sound preferences JSON")));
        this.editor.method_44402(60000);
        this.editor.method_44400(this.draft);
        this.editor.method_44401(v -> {
            this.draft = v;
        });
        int bw = Math.min(120, (this.field_22789 - 40) / 4);
        int left = (this.field_22789 - (bw + 4) * 4 + 4) / 2;
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Apply"), b -> this.apply()).method_46434(left, this.field_22790 - 30, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Copy"), b -> {
            this.field_22787.field_1774.method_1455(this.draft);
            this.status = "Copied preferences to clipboard.";
        }).method_46434(left + bw + 4, this.field_22790 - 30, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Paste"), b -> {
            String clipboard = this.field_22787.field_1774.method_1460();
            if (clipboard.length() <= 60000) {
                this.editor.method_44400(clipboard);
                this.status = "Review, then choose Apply.";
            } else {
                this.status = "Import is too large (maximum 60,000 characters).";
            }
        }).method_46434(left + 2 * (bw + 4), this.field_22790 - 30, bw, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Cancel"), b -> this.method_25419()).method_46434(left + 3 * (bw + 4), this.field_22790 - 30, bw, 20).method_46431());
    }

    private void apply() {
        try {
            if (this.draft.length() > 60000) {
                throw new IllegalArgumentException("Import too large");
            }
            int depth = 0;
            int max = 0;
            boolean quoted = false;
            boolean escape = false;
            for (char c : this.draft.toCharArray()) {
                if (quoted) {
                    if (escape) {
                        escape = false;
                        continue;
                    }
                    if (c == '\\') {
                        escape = true;
                        continue;
                    }
                    if (c != '\"') continue;
                    quoted = false;
                    continue;
                }
                if (c == '\"') {
                    quoted = true;
                } else if (c == '{' || c == '[') {
                    max = Math.max(++depth, max);
                } else if (c == '}' || c == ']') {
                    --depth;
                }
                if (depth >= 0 && max <= 16) continue;
                throw new IllegalArgumentException("Maximum nesting is 16");
            }
            JsonElement parsed = JsonParser.parseString((String)this.draft);
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("Expected an object");
            }
            SoundDetectorSettings result = (SoundDetectorSettings)JSON.fromJson(parsed, SoundDetectorSettings.class);
            if (result == null) {
                throw new IllegalArgumentException("Empty settings");
            }
            result.sanitize();
            this.config.soundDetector = result;
            this.save.run();
            this.status = "Applied validated preferences.";
        }
        catch (RuntimeException e) {
            this.status = "Could not apply: " + e.getMessage();
        }
    }

    public void method_25394(class_332 g, int mx, int my, float delta) {
        g.method_25294(0, 0, this.field_22789, this.field_22790, -267380958);
        g.method_25300(this.field_22793, "Advanced sound preferences", this.field_22789 / 2, 12, -920069);
        g.method_51433(this.field_22793, this.field_22793.method_27523(this.status, this.field_22789 - 28), 14, 31, -4403229, false);
        super.method_25394(g, mx, my, delta);
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }
}

