/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_156
 *  net.minecraft.class_2561
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_342
 *  net.minecraft.class_7529
 *  org.lwjgl.PointerBuffer
 *  org.lwjgl.system.MemoryStack
 *  org.lwjgl.util.tinyfd.TinyFileDialogs
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.ConfigProfileStore;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.gui.WorkspacePaint;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_7529;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

@Environment(value=EnvType.CLIENT)
final class ConfigProfilesPanel {
    private static final int TEXT = -985864;
    private static final int MUTED = -5391928;
    private static final int SUBTLE = -7167051;
    private static final int SURFACE = -14867920;
    private static final int FIELD = -15394268;
    private static final int BORDER = -13024171;
    private static final int TEAL = 8577745;
    private static final int DANGER = -355163;
    private static final int[] SWATCHES = new int[]{5692619, 7316209, 11965933, 15569330, 15709304, 11062652};
    private static final Comparator<ConfigProfileStore.Profile> BY_NAME = Comparator.comparing(ConfigProfileStore.Profile::name, String.CASE_INSENSITIVE_ORDER);
    private static final String DEFAULT_STATUS = "Choose Import or drop a shared config file here.";
    private final ConfigProfileStore store;
    private final ClientConfig live;
    private final Supplier<Map<String, String>> keybinds;
    private final ProfileLoader loader;
    private List<ConfigProfileStore.Profile> profiles = List.of();
    private ConfigProfileStore.Profile selected;
    private UUID lastLoaded;
    private boolean checkedStorage;
    private boolean confirmingDelete;
    private boolean error;
    private String status = "Choose Import or drop a shared config file here.";
    private String draftName = "";
    private String draftDescription = "";
    private String draftHex = ConfigProfilesPanel.hex(SWATCHES[0]);
    private class_342 searchBox;
    private class_342 nameBox;
    private class_342 hexBox;
    private class_7529 descriptionBox;
    private class_339 focused;
    private class_339 mouseField;
    private int listX;
    private int listY;
    private int listW;
    private int listH;
    private int listOffset;
    private int listLimit;
    private int rowHeight;
    private double mouseX;
    private double mouseY;
    private float fontScale;
    private boolean interactive;

    ConfigProfilesPanel(ConfigProfileStore store, ClientConfig live, Supplier<Map<String, String>> keybinds, ProfileLoader loader) {
        this.store = store;
        this.live = live;
        this.keybinds = keybinds;
        this.loader = loader;
    }

    void activate() {
        this.refresh(false);
    }

    void deactivate() {
        this.focus(null);
        this.mouseField = null;
        this.confirmingDelete = false;
        this.interactive = false;
    }

    void render(class_332 g, class_327 font, int x, int y, int width, int height, double mouseX, double mouseY, float fontScale, HitRegistry hits) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.fontScale = fontScale;
        this.interactive = true;
        boolean compact = height < 320;
        int railW = Math.clamp((long)(width / 3), 130, 292);
        int gap = 10;
        int editorW = width - railW - gap;
        int padding = compact ? 10 : 15;
        this.ensureFields(font, Math.max(40, editorW - 2 * padding - 8));
        int headerH = compact ? 48 : 62;
        int headerButton = compact ? 89 : 114;
        int buttonH = compact ? 24 : 30;
        int newX = x + width - headerButton - 12;
        int refreshW = compact ? 57 : 76;
        int refreshX = newX - refreshW - 7;
        int importW = compact ? 59 : 76;
        int importX = refreshX - importW - 7;
        int folderW = compact ? 79 : 96;
        int folderX = importX - folderW - 7;
        int headerButtonsY = y + (compact ? 5 : 8);
        int accent = UiPaint.blend(this.live.accentColor, 8577745, 0.65);
        UiPaint.round(g, x, y, width, headerH, 10, UiPaint.blend(-14867920, accent, 0.1));
        UiPaint.outline(g, x, y, width, headerH, 10, UiPaint.alpha(accent, 0.29));
        UiPaint.chest(g, x + 15, y + (compact ? 11 : 15), accent);
        WorkspacePaint.title(g, font, "Configs", x + 41, y + (compact ? 6 : 9), -985864);
        WorkspacePaint.smallText(g, font, ConfigProfilesPanel.clipStatus(font, this.status, width - 30), x + 15, y + (compact ? 32 : 43), this.error ? -355163 : -5391928);
        this.button(g, font, hits, "configsOpenFolder", "Open folder", folderX, headerButtonsY, folderW, buttonH, 0, this::openFolder);
        this.button(g, font, hits, "configsImport", "Import", importX, headerButtonsY, importW, buttonH, 0, this::chooseImportFile);
        this.button(g, font, hits, "configsRefresh", "Refresh", refreshX, headerButtonsY, refreshW, buttonH, 0, () -> this.refresh(true));
        this.button(g, font, hits, "configsNew", "+ New profile", newX, headerButtonsY, headerButton, buttonH, accent, this::beginNew);
        int panelY = y + headerH + 10;
        int panelH = height - headerH - 10;
        this.drawList(g, font, hits, x, panelY, railW, panelH, compact, accent);
        this.drawEditor(g, font, hits, x + railW + gap, panelY, editorW, panelH, compact, accent);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawList(class_332 g, class_327 font, HitRegistry hits, int x, int y, int w, int h, boolean compact, int accent) {
        ConfigProfilesPanel.panel(g, x, y, w, h, -13024171);
        int padding = compact ? 9 : 13;
        WorkspacePaint.strong(g, font, "Saved profiles", x + padding, y + padding, -985864);
        String count = Integer.toString(this.profiles.size());
        WorkspacePaint.smallText(g, font, count, x + w - padding - WorkspacePaint.smallWidth(font, count), y + padding + 1, -7167051);
        int searchY = y + (compact ? 29 : 36);
        int searchH = compact ? 23 : 29;
        int searchX = x + padding;
        int searchW = w - padding * 2;
        this.field(g, hits, "configsSearch", (class_339)this.searchBox, searchX, searchY, searchW, searchH, accent, 21);
        UiPaint.search(g, searchX + 6, searchY + (searchH - 9) / 2, -7167051);
        this.listX = searchX;
        this.listY = searchY + searchH + 8;
        this.listW = searchW;
        this.listH = y + h - padding - this.listY;
        this.rowHeight = compact ? 36 : 53;
        String query = this.searchBox.method_1882().strip().toLowerCase(Locale.ROOT);
        List<ConfigProfileStore.Profile> visible = query.isEmpty() ? this.profiles : this.profiles.stream().filter(profile -> profile.name().toLowerCase(Locale.ROOT).contains(query) || profile.description().toLowerCase(Locale.ROOT).contains(query)).toList();
        this.listLimit = Math.max(0, visible.size() * this.rowHeight - this.listH);
        this.listOffset = Math.clamp((long)this.listOffset, 0, this.listLimit);
        if (visible.isEmpty()) {
            String empty = query.isEmpty() ? "No saved profiles" : "No matching profiles";
            WorkspacePaint.smallText(g, font, ConfigProfilesPanel.clipStatus(font, empty, this.listW - 8), this.listX + 4, this.listY + 9, -7167051);
            return;
        }
        int rowW = this.listW - (this.listLimit > 0 ? 6 : 0);
        g.method_44379(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH);
        try {
            int first;
            for (int i = first = this.listOffset / this.rowHeight; i < visible.size(); ++i) {
                int rowY = this.listY + i * this.rowHeight - this.listOffset;
                if (rowY >= this.listY + this.listH) {
                    break;
                }
                ConfigProfileStore.Profile profile2 = visible.get(i);
                this.drawProfile(g, font, hits, profile2, this.listX, rowY, rowW, this.rowHeight - 5, compact);
            }
        }
        finally {
            g.method_44380();
        }
        if (this.listLimit > 0) {
            int bar = Math.max(13, (int)((long)this.listH * (long)this.listH / (long)(this.listLimit + this.listH)));
            int top = this.listY + this.listOffset * (this.listH - bar) / this.listLimit;
            UiPaint.round(g, this.listX + this.listW - 3, this.listY, 3, this.listH, 2, -15394268);
            UiPaint.round(g, this.listX + this.listW - 3, top, 3, bar, 2, UiPaint.alpha(accent, 0.46));
        }
    }

    private void drawProfile(class_332 g, class_327 font, HitRegistry hits, ConfigProfileStore.Profile profile, int x, int y, int w, int h, boolean compact) {
        boolean chosen = this.selected != null && this.selected.id().equals(profile.id());
        boolean loaded = profile.id().equals(this.lastLoaded);
        int color = profile.color();
        double tint = chosen ? 0.17 : (this.inside(x, y, w, h) ? 0.12 : 0.05);
        UiPaint.round(g, x, y, w, h, 6, UiPaint.blend(-15394268, color, tint));
        UiPaint.outline(g, x, y, w, h, 6, chosen ? UiPaint.alpha(color, 0.62) : -13024171);
        UiPaint.round(g, x + 5, y + 6, 2, h - 12, 1, UiPaint.alpha(color, 0.96));
        int reserved = loaded ? 19 : 0;
        WorkspacePaint.strong(g, font, ConfigProfilesPanel.clip(font, profile.name(), w - 21 - reserved), x + 13, y + (compact ? 4 : 6), -985864);
        if (loaded) {
            UiPaint.round(g, x + w - 12, y + (compact ? 7 : 10), 5, 5, 3, -6495541);
        }
        String summary = loaded ? "Last loaded" : profile.description().lines().filter(value -> !value.isBlank()).findFirst().orElse("");
        WorkspacePaint.smallText(g, font, ConfigProfilesPanel.clipStatus(font, summary, w - 20), x + 13, y + (compact ? 17 : 26), -5391928);
        int top = Math.max(y, this.listY);
        int bottom = Math.min(y + h, this.listY + this.listH);
        hits.hit("configsProfile" + String.valueOf(profile.id()), x, top, w, bottom - top, () -> this.select(profile));
    }

    private void drawEditor(class_332 g, class_327 font, HitRegistry hits, int x, int y, int w, int h, boolean compact, int accent) {
        int cardColor = this.draftColor(false);
        ConfigProfilesPanel.panel(g, x, y, w, h, UiPaint.blend(-13024171, cardColor, 0.25));
        int padding = compact ? 10 : 15;
        int left = x + padding;
        int right = x + w - padding;
        int innerW = right - left;
        int buttonH = compact ? 22 : 29;
        int buttonGap = compact ? 6 : 8;
        int action = y + h - padding - buttonH;
        int primary = action - buttonH - buttonGap;
        int nameY = y + (compact ? 41 : 52);
        int nameH = compact ? 22 : 29;
        int descY = nameY + nameH + (compact ? 19 : 24);
        int paletteH = compact ? 21 : 27;
        int paletteY = primary - paletteH - (compact ? 8 : 13);
        int descH = Math.max(24, paletteY - descY - 5);
        boolean changed = this.selected != null && this.hasChanges();
        String heading = this.selected == null ? "New profile" : "Profile details";
        WorkspacePaint.strong(g, font, heading, left, y + padding, -985864);
        if (changed) {
            String hint = "Unsaved details";
            WorkspacePaint.smallText(g, font, hint, right - WorkspacePaint.smallWidth(font, hint), y + padding + 2, accent);
        }
        WorkspacePaint.smallText(g, font, "Name", left, nameY - (compact ? 13 : 16), -5391928);
        this.field(g, hits, "configsName", (class_339)this.nameBox, left, nameY, innerW, nameH, accent, 7);
        WorkspacePaint.smallText(g, font, "Description", left, descY - (compact ? 13 : 16), -5391928);
        this.field(g, hits, "configsDescription", (class_339)this.descriptionBox, left, descY, innerW, descH, accent, 4);
        this.drawPalette(g, font, hits, left, right, paletteY, paletteH, cardColor, accent, compact);
        if (this.selected == null) {
            this.button(g, font, hits, "configsSaveNew", "Save current config", left, action, innerW, buttonH, accent, this::saveNew);
            WorkspacePaint.smallText(g, font, "Captures your current settings and keybinds.", left, primary + (compact ? 5 : 7), -7167051);
            return;
        }
        int third = (innerW - 2 * buttonGap) / 3;
        this.button(g, font, hits, "configsLoad", "Load", left, primary, third, buttonH, accent, this::load);
        this.button(g, font, hits, "configsSaveDetails", "Save details", left + third + buttonGap, primary, third, buttonH, 0, () -> this.update(false));
        this.button(g, font, hits, "configsUpdate", "Update config", left + (third + buttonGap) * 2, primary, innerW - 2 * (third + buttonGap), buttonH, 0, () -> this.update(true));
        int half = (innerW - buttonGap) / 2;
        if (this.confirmingDelete) {
            this.button(g, font, hits, "configsCancelDelete", "Cancel", left, action, half, buttonH, 0, () -> {
                this.confirmingDelete = false;
            });
            this.button(g, font, hits, "configsConfirmDelete", "Confirm delete", left + half + buttonGap, action, innerW - half - buttonGap, buttonH, -355163, this::delete);
        } else {
            this.button(g, font, hits, "configsExport", "Export", left, action, third, buttonH, 0, this::exportProfile);
            this.button(g, font, hits, "configsDuplicate", "Duplicate", left + third + buttonGap, action, third, buttonH, 0, this::duplicate);
            this.button(g, font, hits, "configsDelete", "Delete", left + (third + buttonGap) * 2, action, innerW - 2 * (third + buttonGap), buttonH, 0, () -> {
                this.confirmingDelete = true;
            });
        }
    }

    private void drawPalette(class_332 g, class_327 font, HitRegistry hits, int x, int right, int y, int h, int color, int accent, boolean compact) {
        int labelW = WorkspacePaint.smallWidth(font, "Accent");
        int hexW = compact ? 53 : 71;
        WorkspacePaint.smallText(g, font, "Accent", x, y + (h - (compact ? 9 : 13)) / 2, -5391928);
        this.field(g, hits, "configsColorHex", (class_339)this.hexBox, right - hexW, y, hexW, h, accent, 6);
        int left = x + labelW + 8;
        int item = Math.min(compact ? 21 : 30, (right - hexW - 8 - left) / SWATCHES.length);
        int swatchSize = Math.min(h - 4, item - 3);
        for (int i = 0; i < SWATCHES.length; ++i) {
            int swatch = SWATCHES[i];
            int sx = left + i * item;
            int sy = y + (h - swatchSize) / 2;
            UiPaint.round(g, sx, sy, swatchSize, swatchSize, 4, UiPaint.alpha(swatch, 0.93));
            if (color == swatch || this.inside(sx, sy, swatchSize, swatchSize)) {
                UiPaint.outline(g, sx - 1, sy - 1, swatchSize + 2, swatchSize + 2, 5, -985864);
            }
            hits.hit("configsColor" + i, sx, y, swatchSize, h, () -> this.hexBox.method_1852(ConfigProfilesPanel.hex(swatch)));
        }
    }

    private void ensureFields(class_327 font, int descriptionWidth) {
        if (this.searchBox == null) {
            this.searchBox = ConfigProfilesPanel.edit(font, "Search profiles", 64);
            this.searchBox.method_1863(value -> {
                this.listOffset = 0;
            });
            this.nameBox = ConfigProfilesPanel.edit(font, "Profile name", 48);
            this.nameBox.method_1852(this.draftName);
            this.nameBox.method_1863(value -> {
                this.draftName = value;
            });
            this.hexBox = ConfigProfilesPanel.edit(font, "#RRGGBB", 7);
            this.hexBox.method_1890(value -> value.matches("(?i)#?[0-9a-f]{0,6}"));
            this.hexBox.method_1852(this.draftHex);
            this.hexBox.method_1863(value -> {
                this.draftHex = value;
            });
        }
        if (this.descriptionBox == null || this.descriptionBox.method_25368() != descriptionWidth) {
            class_7529 previous = this.descriptionBox;
            this.descriptionBox = class_7529.method_71507().method_71513(false).method_71515(false).method_71514(-985864).method_71511(false).method_71510((class_2561)class_2561.method_43470((String)"Add a description")).method_71509(font, descriptionWidth, 46, (class_2561)class_2561.method_43470((String)"Profile description"));
            this.descriptionBox.method_44402(280);
            this.descriptionBox.method_44400(this.draftDescription);
            this.descriptionBox.method_44401(value -> {
                this.draftDescription = value;
            });
            if (previous != null && this.focused == previous) {
                this.focus((class_339)this.descriptionBox);
            }
            if (this.mouseField == previous) {
                this.mouseField = null;
            }
        }
    }

    private static class_342 edit(class_327 font, String hint, int limit) {
        class_342 box = new class_342(font, 0, 0, 100, 20, (class_2561)class_2561.method_43470((String)hint));
        box.method_1858(false);
        box.method_71503(false);
        box.method_1868(-985864);
        box.method_47404((class_2561)class_2561.method_43470((String)hint).method_54663(9610165));
        box.method_1880(limit);
        return box;
    }

    private void field(class_332 g, HitRegistry hits, String id, class_339 field, int x, int y, int w, int h, int accent, int inset) {
        UiPaint.round(g, x, y, w, h, 5, -15394268);
        UiPaint.outline(g, x, y, w, h, 5, field == this.focused ? UiPaint.alpha(accent, 0.85) : -13024171);
        boolean multiline = field instanceof class_7529;
        int fieldY = y + (multiline ? 1 : (h - 9) / 2);
        int innerW = w - inset - (multiline ? 4 : 5);
        int innerH = y + h - fieldY - 1;
        if (field.method_46426() != x + inset) {
            field.method_46421(x + inset);
        }
        if (field.method_46427() != fieldY) {
            field.method_46419(fieldY);
        }
        if (field.method_25368() != innerW) {
            field.method_25358(innerW);
        }
        if (field.method_25364() != innerH) {
            field.method_53533(innerH);
            if (field instanceof class_7529) {
                class_7529 area = (class_7529)field;
                area.method_65506();
            }
        }
        field.method_25350((float)(UiPaint.withOpacity(-1) >>> 24) / 255.0f);
        field.method_25394(g, (int)this.mouseX, (int)this.mouseY, 0.0f);
        hits.hit(id, x, y, w, h, () -> this.focus(field));
    }

    private void button(class_332 g, class_327 font, HitRegistry hits, String id, String label, int x, int y, int w, int h, int accent, Runnable action) {
        boolean hover = this.inside(x, y, w, h);
        int fill = accent == 0 ? (hover ? -13286830 : -14077119) : UiPaint.blend(accent, 0xFFFFFF, hover ? 0.17 : 0.02);
        UiPaint.round(g, x, y, w, h, 6, fill);
        if (accent == 0) {
            UiPaint.outline(g, x, y, w, h, 6, -13024171);
        }
        String shown = ConfigProfilesPanel.trimToWidth(label, w - 7, value -> WorkspacePaint.width(font, value));
        int labelX = x + (w - WorkspacePaint.width(font, shown)) / 2;
        int labelY = y + (h - Math.round(16.0f * this.fontScale)) / 2;
        WorkspacePaint.text(g, font, shown, labelX, labelY, accent == 0 ? -985864 : -15523543);
        hits.hit(id, x, y, w, h, () -> {
            this.focus(null);
            action.run();
        });
    }

    private static void panel(class_332 g, int x, int y, int w, int h, int edge) {
        UiPaint.round(g, x, y, w, h, 9, -14867920);
        UiPaint.outline(g, x, y, w, h, 9, edge);
    }

    boolean mouseClicked(double x, double y, class_11909 event, boolean doubled) {
        if (!this.interactive || event.method_74245() != 0) {
            return false;
        }
        for (class_339 field : this.inputFields()) {
            if (!field.method_25405(x, y)) continue;
            this.focus(field);
            this.mouseField = field;
            field.method_25402(new class_11909(x, y, event.comp_4800()), doubled);
            return true;
        }
        this.focus(null);
        return false;
    }

    boolean mouseDragged(double x, double y, class_11909 event, double dx, double dy) {
        if (this.mouseField == null) {
            return false;
        }
        return this.mouseField.method_25403(new class_11909(x, y, event.comp_4800()), dx, dy);
    }

    boolean mouseReleased(double x, double y, class_11909 event) {
        if (this.mouseField == null) {
            return false;
        }
        class_339 released = this.mouseField;
        this.mouseField = null;
        return released.method_25406(new class_11909(x, y, event.comp_4800()));
    }

    boolean mouseScrolled(double x, double y, double vertical) {
        if (!this.interactive) {
            return false;
        }
        if (this.descriptionBox.method_25405(x, y)) {
            return this.descriptionBox.method_25401(x, y, 0.0, vertical);
        }
        if (x < (double)this.listX || x >= (double)(this.listX + this.listW) || y < (double)this.listY || y >= (double)(this.listY + this.listH)) {
            return false;
        }
        this.listOffset = Math.clamp((long)(this.listOffset - (int)Math.round(vertical * (double)this.rowHeight)), 0, this.listLimit);
        return true;
    }

    boolean keyPressed(class_11908 event) {
        if (!this.interactive) {
            return false;
        }
        if (event.comp_4795() == 256 && (this.focused != null || this.confirmingDelete)) {
            if (this.focused != null) {
                this.focus(null);
            } else {
                this.confirmingDelete = false;
            }
            return true;
        }
        if (event.comp_4795() == 70 && event.method_74240()) {
            this.focus((class_339)this.searchBox);
            this.searchBox.method_1872(false);
            this.searchBox.method_1884(0);
            return true;
        }
        if (this.focused == null) {
            return false;
        }
        if (event.comp_4795() == 258) {
            List<class_339> fields = this.inputFields();
            int index = fields.indexOf(this.focused) + ((event.comp_4797() & 1) != 0 ? -1 : 1);
            if (index < 0 || index >= fields.size()) {
                this.focus(null);
                return false;
            }
            this.focus(fields.get(index));
            return true;
        }
        if (this.focused != this.descriptionBox && (event.comp_4795() == 257 || event.comp_4795() == 335)) {
            this.focus(null);
            return true;
        }
        this.focused.method_25404(event);
        return true;
    }

    boolean charTyped(class_11905 event) {
        if (this.focused == null) {
            return false;
        }
        this.focused.method_25400(event);
        return true;
    }

    private List<class_339> inputFields() {
        return List.of(this.searchBox, this.nameBox, this.descriptionBox, this.hexBox);
    }

    private void focus(class_339 field) {
        if (this.focused != field) {
            if (this.focused != null) {
                this.focused.method_25365(false);
            }
            this.focused = field;
            if (field != null) {
                field.method_25365(true);
            }
        }
    }

    private void refresh(boolean manual) {
        try {
            ConfigProfileStore.Profile existing;
            boolean retainDraft = this.selected != null && this.hasChanges();
            UUID previous = this.selected == null ? null : this.selected.id();
            this.profiles = this.store.list().stream().sorted(BY_NAME).toList();
            ConfigProfileStore.Profile profile2 = existing = previous == null ? null : (ConfigProfileStore.Profile)this.profiles.stream().filter(profile -> profile.id().equals(previous)).findFirst().orElse(null);
            if (!this.checkedStorage || previous != null && existing == null) {
                this.select(this.profiles.isEmpty() ? null : this.profiles.getFirst());
            } else if (existing != null && !retainDraft) {
                this.select(existing);
            } else if (existing != null) {
                this.selected = existing;
            }
            this.checkedStorage = true;
            this.message(manual ? "Refreshed local profiles." : DEFAULT_STATUS, false);
        }
        catch (IOException | IllegalArgumentException failure) {
            this.failure(failure);
        }
    }

    private void beginNew() {
        this.select(null);
        this.message(DEFAULT_STATUS, false);
        this.focus((class_339)this.nameBox);
    }

    private void openFolder() {
        try {
            Path directory = Files.createDirectories(this.store.path().getParent(), new FileAttribute[0]);
            class_156.method_668().method_60932(directory);
        }
        catch (IOException | SecurityException failure) {
            this.message("Could not open the Donut config folder. Check that it is accessible.", true);
        }
    }

    private void chooseImportFile() {
        try (MemoryStack stack = MemoryStack.stackPush();){
            PointerBuffer filters = (PointerBuffer)stack.mallocPointer(1).put(stack.UTF8((CharSequence)"*.json")).flip();
            String chosen = TinyFileDialogs.tinyfd_openFileDialog((CharSequence)"Import Donut config", (CharSequence)(String.valueOf(this.store.path().getParent()) + File.separator), (PointerBuffer)filters, (CharSequence)"Donut config (*.json)", (boolean)false);
            if (chosen != null) {
                this.importFiles(List.of(Path.of(chosen, new String[0])));
            }
        }
        catch (LinkageError | RuntimeException failure) {
            this.message("Could not open the file picker. Drop a shared config file here to import it.", true);
        }
    }

    void importFiles(List<Path> files) {
        String result;
        if (files.isEmpty()) {
            return;
        }
        ArrayList<ConfigProfileStore.Profile> imported = new ArrayList<ConfigProfileStore.Profile>();
        Exception firstFailure = null;
        for (Path file : files) {
            try {
                imported.addAll(this.store.importProfiles(file));
            }
            catch (IOException | IllegalArgumentException failure) {
                if (firstFailure != null) continue;
                firstFailure = failure;
            }
        }
        if (imported.isEmpty()) {
            if (firstFailure == null) {
                this.message("No new profiles to import.", false);
            } else {
                this.failure(firstFailure);
            }
            return;
        }
        this.focus(null);
        this.remember(imported);
        String string = result = imported.size() == 1 ? "Imported " + imported.getFirst().name() + "." : "Imported " + imported.size() + " profiles.";
        if (firstFailure != null) {
            result = result + " " + firstFailure.getMessage();
        }
        this.message(result, firstFailure != null);
    }

    private void exportProfile() {
        try {
            Path file = this.store.exportProfile(this.selected.id());
            this.message("Exported to exports/" + String.valueOf(file.getFileName()), false);
        }
        catch (IOException | IllegalArgumentException failure) {
            this.failure(failure);
        }
    }

    private void select(ConfigProfileStore.Profile profile) {
        this.selected = profile;
        this.confirmingDelete = false;
        this.draftName = profile == null ? "" : profile.name();
        this.draftDescription = profile == null ? "" : profile.description();
        this.draftHex = ConfigProfilesPanel.hex(profile == null ? this.live.accentColor : profile.color());
        if (this.nameBox != null) {
            this.nameBox.method_1852(this.draftName);
            this.descriptionBox.method_44400(this.draftDescription);
            this.hexBox.method_1852(this.draftHex);
        }
    }

    private void saveNew() {
        try {
            ConfigProfileStore.Profile profile = this.store.create(this.draftName, this.draftDescription, this.draftColor(true), this.live, this.keybinds.get());
            this.remember(List.of(profile));
            this.message("Saved " + profile.name() + ".", false);
        }
        catch (IOException | IllegalArgumentException failure) {
            this.failure(failure);
        }
    }

    private void load() {
        this.confirmingDelete = false;
        try {
            this.loader.load(this.selected);
            this.lastLoaded = this.selected.id();
            this.message("Loaded " + this.selected.name() + ".", false);
        }
        catch (IOException | IllegalArgumentException failure) {
            this.failure(failure);
        }
    }

    private void update(boolean snapshot) {
        this.confirmingDelete = false;
        try {
            ConfigProfileStore.Profile profile = this.store.update(this.selected.id(), this.draftName, this.draftDescription, this.draftColor(true), snapshot ? this.live : null, snapshot ? this.keybinds.get() : null);
            this.remember(List.of(profile));
            this.message((String)(snapshot ? "Updated " + profile.name() + " from current settings." : "Saved profile details."), false);
        }
        catch (IOException | IllegalArgumentException failure) {
            this.failure(failure);
        }
    }

    private void duplicate() {
        try {
            ConfigProfileStore.Profile original = this.selected;
            String name = ConfigProfilesPanel.copyName(original.name(), " copy");
            int number = 2;
            while (this.hasName(name)) {
                name = ConfigProfilesPanel.copyName(original.name(), " copy " + number);
                ++number;
            }
            ConfigProfileStore.Profile profile = this.store.create(name, original.description(), original.color(), original.config(), original.keybinds());
            this.remember(List.of(profile));
            this.message("Created " + profile.name() + ".", false);
        }
        catch (IOException | IllegalArgumentException failure) {
            this.failure(failure);
        }
    }

    private static String copyName(String name, String suffix) {
        int end = Math.min(name.length(), 48 - suffix.length());
        if (end < name.length() && Character.isHighSurrogate(name.charAt(end - 1))) {
            --end;
        }
        return name.substring(0, end).stripTrailing() + suffix;
    }

    private boolean hasName(String name) {
        return this.profiles.stream().anyMatch(profile -> profile.name().equalsIgnoreCase(name));
    }

    private void delete() {
        try {
            ConfigProfileStore.Profile old = this.selected;
            this.store.delete(old.id());
            this.profiles = this.profiles.stream().filter(profile -> !profile.id().equals(old.id())).toList();
            if (old.id().equals(this.lastLoaded)) {
                this.lastLoaded = null;
            }
            this.select(this.profiles.isEmpty() ? null : this.profiles.getFirst());
            this.message("Deleted " + old.name() + ".", false);
        }
        catch (IOException | IllegalArgumentException failure) {
            this.failure(failure);
        }
    }

    private void remember(List<ConfigProfileStore.Profile> additions) {
        HashSet<UUID> ids = new HashSet<UUID>();
        for (ConfigProfileStore.Profile profile : additions) {
            ids.add(profile.id());
        }
        ArrayList<ConfigProfileStore.Profile> refreshed = new ArrayList<ConfigProfileStore.Profile>(this.profiles);
        refreshed.removeIf(previous -> ids.contains(previous.id()));
        refreshed.addAll(additions);
        refreshed.sort(BY_NAME);
        this.profiles = List.copyOf(refreshed);
        ConfigProfileStore.Profile first = additions.getFirst();
        this.select(first);
        if (this.searchBox != null) {
            this.searchBox.method_1852("");
        }
        this.listOffset = Math.max(0, this.profiles.indexOf(first) * this.rowHeight - this.listH + this.rowHeight);
    }

    private boolean hasChanges() {
        return !this.draftName.equals(this.selected.name()) || !this.draftDescription.equals(this.selected.description()) || !this.draftHex.equalsIgnoreCase(ConfigProfilesPanel.hex(this.selected.color()));
    }

    private int draftColor(boolean validate) {
        String color;
        String string = color = this.draftHex.startsWith("#") ? this.draftHex.substring(1) : this.draftHex;
        if (color.length() == 6) {
            return Integer.parseInt(color, 16);
        }
        if (validate) {
            throw new IllegalArgumentException("Enter an accent in #RRGGBB format.");
        }
        return this.selected == null ? this.live.accentColor : this.selected.color();
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    private void failure(Exception failure) {
        this.message(failure.getMessage() == null ? "Could not access the local profile file." : failure.getMessage(), true);
    }

    private void message(String value, boolean failed) {
        this.status = value;
        this.error = failed;
    }

    private boolean inside(int x, int y, int w, int h) {
        return this.mouseX >= (double)x && this.mouseX < (double)(x + w) && this.mouseY >= (double)y && this.mouseY < (double)(y + h);
    }

    private static String clip(class_327 font, String value, int width) {
        return ConfigProfilesPanel.trimToWidth(value, width, text -> WorkspacePaint.strongWidth(font, text));
    }

    private static String clipStatus(class_327 font, String value, int width) {
        return ConfigProfilesPanel.trimToWidth(value, width, text -> WorkspacePaint.smallWidth(font, text));
    }

    private static String trimToWidth(String value, int width, ToIntFunction<String> measure) {
        if (measure.applyAsInt(value) <= width) {
            return value;
        }
        while (!value.isEmpty()) {
            if (measure.applyAsInt((value = value.substring(0, value.offsetByCodePoints(value.length(), -1))) + "\u2026") > width) continue;
            return value + "\u2026";
        }
        return "";
    }

    @FunctionalInterface
    @Environment(value=EnvType.CLIENT)
    static interface ProfileLoader {
        public void load(ConfigProfileStore.Profile var1) throws IOException;
    }

    @FunctionalInterface
    @Environment(value=EnvType.CLIENT)
    static interface HitRegistry {
        public void hit(String var1, int var2, int var3, int var4, int var5, Runnable var6);
    }
}

