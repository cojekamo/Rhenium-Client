/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1041
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_304
 *  net.minecraft.class_332
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_437
 */
package dev.donut.client.gui;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.blockesp.BlockEspController;
import dev.donut.client.chunkfinder.SuspectObjects;
import dev.donut.client.config.AimAssistSettings;
import dev.donut.client.config.AmethystSettings;
import dev.donut.client.config.AnchorMacroSettings;
import dev.donut.client.config.AutoTotemSettings;
import dev.donut.client.config.BlockEspSettings;
import dev.donut.client.config.ChunkFinderSettings;
import dev.donut.client.config.ClickGuiStyle;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.ConfigProfileStore;
import dev.donut.client.config.ConfigStore;
import dev.donut.client.config.CrystalAuraSettings;
import dev.donut.client.config.DonutConfigPaths;
import dev.donut.client.config.FreecamSettings;
import dev.donut.client.config.LightDebugSettings;
import dev.donut.client.config.PlayerEspSettings;
import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.config.StaffDetectorSettings;
import dev.donut.client.config.TimeChangerSettings;
import dev.donut.client.config.TriggerbotSettings;
import dev.donut.client.fly.FlyController;
import dev.donut.client.gui.AutoBuilderScreen;
import dev.donut.client.gui.BlockEspSeedScreen;
import dev.donut.client.gui.ClickGuiParticles;
import dev.donut.client.gui.ConfigProfilesPanel;
import dev.donut.client.gui.CrystalAuraFriendsScreen;
import dev.donut.client.gui.DonutLogo;
import dev.donut.client.gui.GlassPanel;
import dev.donut.client.gui.ProgressBarEditorScreen;
import dev.donut.client.gui.SoundAlertEditorScreen;
import dev.donut.client.gui.SoundHistoryScreen;
import dev.donut.client.gui.SoundRulesScreen;
import dev.donut.client.gui.SoundSettingsJsonScreen;
import dev.donut.client.gui.SoundSettingsScreen;
import dev.donut.client.gui.StaffRosterScreen;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.gui.WorkspacePaint;
import dev.donut.client.input.ModuleKeybinds;
import dev.donut.client.progress.CountdownDuration;
import dev.donut.client.progress.ProgressTimers;
import dev.donut.client.sound.SoundDetectorController;
import dev.donut.client.staff.StaffDetectorController;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1041;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_332;
import net.minecraft.class_3675;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class DonutScreen
extends class_437 {
    private int W = 1320;
    private int H = 830;
    private static final int TEXT = -1578254;
    private static final int MUTED = -3881005;
    private static final int DIM = -6972499;
    private static final int PANEL = -15131868;
    private static final int RAIL = -14934231;
    private static final int CARD = -14342093;
    private static final int BORDER = -12433835;
    private static final int FIELD = -15395042;
    private static final int BRAND = -8729100;
    private static final int LIME = -3417002;
    private static final int SAGE = -5185929;
    private static final int CONTROL = -14012874;
    private static final int CONTROL_HOVER = -13354683;
    private static final int CONTROL_TEXT = -854792;
    private static final int CONTROL_MUTED = -5722438;
    private static final int COMBAT_TAB = 7;
    private static final int CONFIGS_TAB = 8;
    private int CX = 210;
    private int CW = 728;
    private int TOP = 273;
    private int BOTTOM = 785;
    private static final int CARD_HEADER = 78;
    private int railW;
    private int bodyX;
    private int bodyW;
    private int columns;
    private int detailX;
    private int detailW;
    private int detailTop;
    private int detailBottom;
    private int detailContentHeight;
    private double detailScroll;
    private double detailScrollTarget;
    private double detailProgress;
    private int selectedModule = -1;
    private int previewModule = -1;
    private int hoveredModule = -1;
    private float fontScale = 1.0f;
    private int lastCategory = 5;
    private double tabIndicator;
    private double layoutUiScale = -1.0;
    private int appearanceSurface;
    private static final int[] PALETTE = new int[]{5015295, 6862079, 7199429, 8314254, 13360214, 16762475, 16750431, 16740475, 15499445, 12225791, 13160936, 0xFFFFFF};
    private final ClientConfig config;
    private final Runnable save;
    private final ConfigStore activeStore;
    private final ConfigProfilesPanel profiles;
    private final ClickGuiParticles particles = new ClickGuiParticles();
    private final List<Hit> hits = new ArrayList<Hit>();
    private final Map<String, Double> animations = new HashMap<String, Double>();
    private double screenProgress;
    private double contentProgress;
    private double modalProgress;
    private boolean closing;
    private class_3675.class_306 openingKey;
    private float scale = 1.0f;
    private float originX;
    private float originY;
    private double mouseX;
    private double mouseY;
    private int tab = 5;
    private double scroll;
    private double scrollTarget;
    private long lastFrame;
    private double frameSeconds;
    private int contentHeight;
    private String query = "";
    private boolean searchFocused;
    private boolean enabledOnly;
    private boolean dirty;
    private String basesFoundDraft;
    private boolean replaceBasesFound;
    private int editingTimer = -1;
    private String timerDurationDraft;
    private boolean replaceTimerDuration;
    private int timerError = -1;
    private Hit dragging;
    private String keyboardFocus;
    private ColorEditor colorEditor;
    private boolean scannerMethodMenu;
    private int modeX;
    private int modeY;
    private int modeW;
    private boolean collectingClip;
    private boolean contentInteractive = true;
    private int clipLeft;
    private int clipRight;
    private int clipTop;
    private int clipBottom;
    private int binding = -1;
    private int hoveredBinding = -1;
    private class_3675.class_306 capturedKey;
    private int rowX;
    private int rowW;
    private String rowPrefix = "";
    private int settingsCursor;
    private String soundStatus = "Capture received activity. Range does not request distant sounds.";

    public DonutScreen(ClientConfig config, Runnable save) {
        this(config, save, null, new ConfigProfileStore(DonutConfigPaths.resolve(FabricLoader.getInstance().getConfigDir()).profiles()));
    }

    public DonutScreen(ClientConfig config, ConfigStore activeStore, ConfigProfileStore profiles) {
        this(config, () -> activeStore.save(config), activeStore, profiles);
    }

    private DonutScreen(ClientConfig config, Runnable save, ConfigStore activeStore, ConfigProfileStore profileStore) {
        super((class_2561)class_2561.method_43470((String)"Rhenium Client"));
        this.config = config;
        this.save = save;
        this.activeStore = activeStore;
        this.profiles = new ConfigProfilesPanel(profileStore, config, () -> {
            ProgressTimers.tick(config);
            return ModuleKeybinds.profileSnapshot();
        }, this::loadProfile);
    }

    private void loadProfile(ConfigProfileStore.Profile profile) throws IOException {
        Map<class_304, class_3675.class_306> keys = ModuleKeybinds.resolveProfile(profile.keybinds());
        ClientConfig next = ConfigStore.snapshot(profile.config());
        if (this.activeStore != null) {
            try {
                this.activeStore.saveOrThrow(next);
            }
            catch (IOException e) {
                throw new IOException("Could not save the active settings. Check that the config folder is writable.", e);
            }
        }
        ProgressTimers.captureAndPause(this.config);
        this.config.applyProfile(next);
        if (this.activeStore == null) {
            this.save.run();
        }
        this.dirty = false;
        ModuleKeybinds.applyProfile(this.field_22787, keys);
    }

    protected void method_25426() {
        class_3675.class_306 key;
        float guiScale = this.field_22787.method_22683().method_4495();
        float displayW = (float)this.field_22789 * guiScale;
        float displayH = (float)this.field_22790 * guiScale;
        float fit = Math.min(1.0f, Math.min(displayW / 960.0f, displayH / 620.0f));
        float canvasW = displayW / fit;
        float canvasH = displayH / fit;
        this.layoutUiScale = this.config.clickGuiStyle.scale;
        this.fontScale = (float)((double)Math.round(Math.clamp((double)(canvasH / 1080.0f) * this.layoutUiScale, 0.6, 3.5) * 20.0) / 20.0);
        float workspaceScale = Math.min(this.fontScale, Math.min(canvasW / 1000.0f, canvasH / 620.0f));
        float zoom = Math.max(1.0f, this.fontScale);
        this.W = Math.round(Math.min(canvasW - 32.0f, 1320.0f * workspaceScale) / zoom);
        this.H = Math.round(Math.min(canvasH - 32.0f, 830.0f * workspaceScale) / zoom);
        this.scale = fit * zoom / guiScale;
        this.fontScale /= zoom;
        this.originX = ((float)this.field_22789 - (float)this.W * this.scale) / 2.0f;
        this.originY = ((float)this.field_22790 - (float)this.H * this.scale) / 2.0f;
        this.railW = Math.round(Math.min(178.0f, (float)this.W * 0.17f));
        this.detailW = Math.round(Math.min(350.0f, (float)this.W * 0.32f));
        this.bodyX = this.railW + 28;
        this.bodyW = this.W - this.railW - this.detailW - 56;
        this.detailX = this.W - this.detailW - 16;
        this.CX = this.bodyX + 4;
        this.CW = this.bodyW - 8;
        this.TOP = 273;
        this.BOTTOM = this.H - 45;
        this.detailTop = 274;
        this.detailBottom = this.H - 46;
        this.columns = this.bodyW >= 500 ? 2 : 1;
        this.dragging = null;
        this.hits.clear();
        class_304 open = class_304.method_65807((String)"key.donut.open_gui");
        if (this.lastFrame == 0L && open != null && (key = class_3675.method_15981((String)open.method_1428())).method_1442() == class_3675.class_307.field_1668 && class_3675.method_15987((class_1041)this.field_22787.method_22683(), (int)key.method_1444())) {
            this.openingKey = key;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void method_25394(class_332 g, int mx, int my, float delta) {
        if (this.layoutUiScale != this.config.clickGuiStyle.scale && this.dragging == null) {
            this.method_25426();
        }
        if (this.tab != 2 && this.tab != 6) {
            this.detailW = Math.round(Math.min(350.0f, (float)this.W * 0.32f));
            this.detailX = this.W - this.detailW - 16;
        }
        long now = System.nanoTime();
        this.frameSeconds = this.lastFrame == 0L ? 0.016666666666666666 : Math.min(0.1, (double)(now - this.lastFrame) / 1.0E9);
        this.lastFrame = now;
        this.screenProgress = this.advance(this.screenProgress, !this.closing, this.closing ? 0.16 : 0.24);
        this.contentProgress = this.advance(this.contentProgress, true, 0.28);
        this.detailProgress = this.advance(this.detailProgress, true, 0.18);
        this.modalProgress = this.advance(this.modalProgress, this.colorEditor != null, 0.18);
        if (this.closing && this.screenProgress == 0.0) {
            return;
        }
        this.scroll = this.ease(this.scroll, this.scrollTarget, 18.0);
        this.detailScroll = this.ease(this.detailScroll, this.detailScrollTarget, 18.0);
        float open = (float)this.easeOut(this.screenProgress);
        this.originY = ((float)this.field_22790 - (float)this.H * this.scale) / 2.0f + 12.0f * (1.0f - open) * this.scale;
        this.mouseX = ((float)mx - this.originX) / this.scale;
        this.mouseY = ((float)my - this.originY) / this.scale;
        this.hoveredBinding = -1;
        this.hoveredModule = -1;
        this.hits.clear();
        double previousOpacity = UiPaint.pushOpacity(open);
        float previousFontScale = WorkspacePaint.pushScale(this.fontScale);
        g.method_51448().pushMatrix();
        try {
            g.method_25294(0, 0, this.field_22789, this.field_22790, UiPaint.withOpacity(UiPaint.alpha(0, this.config.clickGuiStyle.backgroundDim)));
            if (this.config.clickGuiParticles) {
                this.particles.render(g, this.field_22789, this.field_22790, this.originX, this.originY, (float)this.W * this.scale, (float)this.H * this.scale, 13360214, this.frameSeconds * this.config.clickGuiStyle.animationSpeed);
            }
            g.method_51448().translate(this.originX, this.originY);
            g.method_51448().scale(this.scale, this.scale);
            this.drawFrame(g);
            if (this.tab == 2) {
                this.drawAppearance(g);
            } else if (this.tab == 6) {
                this.drawHudWorkspace(g);
            } else if (this.tab == 8) {
                this.drawCategories(g);
                int x = this.bodyX + 4;
                this.profiles.render(g, this.field_22793, x, 92, this.W - x - 16, this.H - 138, this.mouseX, this.mouseY, this.fontScale, this::hit);
            } else {
                this.drawCategories(g);
                this.drawWorkspaceHeader(g);
                this.drawOverview(g);
                if (this.colorEditor == null && this.dragging == null && this.binding < 0 && this.hoveredModule >= 0 && this.hoveredModule != this.previewModule) {
                    this.previewModule = this.hoveredModule;
                    this.detailProgress = 0.0;
                    this.detailScrollTarget = 0.0;
                    this.detailScroll = 0.0;
                }
                this.drawDetails(g);
            }
            this.drawFooter(g);
            if (this.scannerMethodMenu && this.colorEditor == null) {
                this.drawModeMenu(g);
            }
            if (this.colorEditor != null) {
                double modalOpacity = UiPaint.pushOpacity(this.easeOut(this.modalProgress));
                try {
                    this.drawColorEditor(g);
                }
                finally {
                    UiPaint.popOpacity(modalOpacity);
                }
            }
            if (this.keyboardFocus != null) {
                this.hits.stream().filter(h -> h.id.equals(this.keyboardFocus)).findFirst().ifPresent(h -> UiPaint.outline(g, h.x - 1, h.y - 1, h.w + 2, h.h + 2, 5, UiPaint.alpha(this.config.accentColor, 0.85)));
            }
        }
        finally {
            g.method_51448().popMatrix();
            WorkspacePaint.popScale(previousFontScale);
            UiPaint.popOpacity(previousOpacity);
        }
    }

    private void drawFrame(class_332 g) {
        for (int i = 8; i >= 1; --i) {
            float spread = 2.5f * this.fontScale * (float)i;
            UiPaint.round(g, -spread, -spread + 4.0f * this.fontScale, (float)this.W + spread * 2.0f, (float)this.H + spread * 2.0f, 18.0f + spread, 0x14000000);
        }
        this.surface(g, 0.0f, 0.0f, this.W, this.H, this.corner(18.0f), -15131868, 0.94f);
        g.method_44379(0, 0, this.W, 76);
        this.surface(g, 0.0f, 0.0f, this.W, this.H, this.corner(18.0f), UiPaint.alpha(this.config.clickGuiStyle.tabBarColor, this.config.clickGuiStyle.tabBarOpacity), 0.9f);
        g.method_44380();
        UiPaint.outline(g, 0.0f, 0.0f, (float)this.W, (float)this.H, this.corner(18.0f), this.chromeBorder());
        UiPaint.line(g, 1, 76, this.W - 1, 76, this.chromeBorder());
        UiPaint.line(g, 1, this.H - 38, this.W - 1, this.H - 38, this.chromeBorder());
        DonutLogo.draw(g, 22.0f, 23.0f, 28.0f, this.config.clickGuiStyle.animationSpeed);
        WorkspacePaint.text(g, this.field_22793, "RHENIUM", 62, 21, -8729100);
        WorkspacePaint.text(g, this.field_22793, "MODULE CONTROL  /  v" + dev.donut.client.DonutClient.RELEASE_VERSION, 62, Math.max(41, 21 + this.s(20.0f)), -6972499);
        String[] labels = new String[]{"Modules", "HUD", "Appearance"};
        int[] destinations = new int[]{this.lastCategory, 6, 2};
        int current = this.tab == 2 ? 2 : (this.tab == 6 ? 1 : 0);
        int navW = Math.max(96, this.s(96.0f));
        int navX = this.W - 24 - navW * labels.length - 34;
        for (int i = 0; i < labels.length; ++i) {
            int x = 12 + navX + i * navW;
            int target = destinations[i];
            double h = this.animate("topNav" + i, current == i || this.inside(x, 17, navW - 4, 42) ? 1.0 : 0.0);
            UiPaint.round(g, x, 17, navW - 4, 42, 9, UiPaint.alpha(-3417002, h * 0.09));
            WorkspacePaint.text(g, this.field_22793, labels[i], x + (navW - 4 - WorkspacePaint.width(this.field_22793, labels[i])) / 2, WorkspacePaint.centerY(17, 42), current == i ? -1578254 : -3881005);
            String id = i == 0 ? "workspaceModules" : (i == 1 ? "tab6" : "tab2");
            this.hit(id, x, 17, navW - 4, 42, () -> this.switchTab(target));
        }
        this.tabIndicator = this.ease(this.tabIndicator, current, 18.0);
        UiPaint.round(g, (float)((double)(12 + navX) + this.tabIndicator * (double)navW + 20.0), 60.0f, (float)(navW - 44), 2.0f, 2.0f, -3417002);
        WorkspacePaint.text(g, this.field_22793, "x", this.W - 44 + (22 - WorkspacePaint.width(this.field_22793, "x")) / 2, WorkspacePaint.centerY(24, 26), -3881005);
        this.hit("close", this.W - 44, 24, 22, 26, this::method_25419);
    }

    private void switchTab(int target) {
        if (this.tab == target && this.query.isEmpty()) {
            return;
        }
        this.commitBasesFound();
        if (!this.commitTimerDuration()) {
            this.cancelTimerDuration();
        }
        if (this.tab == 8) {
            this.profiles.deactivate();
        }
        this.tab = target;
        if (this.tab == 8) {
            this.profiles.activate();
        }
        this.query = "";
        if (target != 2 && target != 6) {
            this.lastCategory = target;
        }
        this.contentProgress = 0.0;
        this.scrollTarget = 0.0;
        this.scroll = 0.0;
        this.detailScrollTarget = 0.0;
        this.detailScroll = 0.0;
        this.searchFocused = false;
        this.keyboardFocus = null;
        this.dragging = null;
    }

    private void drawCategories(class_332 g) {
        // Leave an eight-pixel gap between the rail and footer divider.
        this.surface(g, 12.0f, 86.0f, this.railW, this.H - 132, this.corner(9.0f), UiPaint.alpha(this.config.clickGuiStyle.panelsColor, this.config.clickGuiStyle.panelsOpacity), 0.9f);
        WorkspacePaint.text(g, this.field_22793, "WORKSPACE", 26, 99, -8729100);
        int toolY = this.H - 110;
        int rowStep = Math.max(19, Math.min(43, (toolY - 128 - 10) / 7));
        int rowHeight = Math.min(38, rowStep - 2);
        String[] names = {"All modules", "Visual", "Blatant", "Combat", "Streaming", "Favorites", "Configs"};
        int[] tabs = {5, 0, 3, 7, 4, 1, 8};
        for (int i = 0; i < names.length; i++) {
            this.category(g, names[i], 128 + i * rowStep, rowHeight, tabs[i]);
        }
        if (this.tab != 8) {
            UiPaint.round(g, 29, toolY + 10, 6, 6, 3, this.enabledOnly ? -5185929 : -9939130);
            WorkspacePaint.rowText(g, this.field_22793, "Enabled only", 46, toolY, 26, this.enabledOnly ? -2493496 : -3881005);
            this.hit("enabledOnly", 24, toolY, this.railW - 24, 26, () -> {
                this.enabledOnly = !this.enabledOnly;
                this.contentProgress = 0.0;
                this.scrollTarget = 0.0;
                this.scroll = 0.0;
            });
        }
        this.railTools(g, toolY + 27);
    }

    private void railTools(class_332 g, int y) {
        int gap = 4;
        int w = (this.railW - 24 - 2 * gap) / 3;
        String[] names = {"Friends", "Debugging", "Updates"};
        Runnable[] actions = {
            () -> { this.flush(); this.field_22787.method_1507(new CrystalAuraFriendsScreen(this, this.config.crystalAura, this.save)); },
            () -> { this.flush(); this.field_22787.method_1507(new ReleaseToolsScreen(this, false)); },
            () -> { this.flush(); this.field_22787.method_1507(new ReleaseToolsScreen(this, true)); }
        };
        for (int i = 0; i < 3; i++) {
            int x = 24 + i * (w + gap);
            boolean hovered = this.inside(x, y, w, 23);
            int tint = hovered ? -1578254 : -3881005;
            this.surface(g, x, y, w, 23, 5, -14012874, hovered ? 0.95f : 0.55f);
            int cx = x + w / 2;
            int cy = y + 11;
            if (i == 0) {
                UiPaint.outline(g, cx - 3, cy - 7, 6, 6, 3, tint);
                UiPaint.outline(g, cx - 7, cy + 1, 14, 6, 3, tint);
            } else if (i == 1) {
                UiPaint.outline(g, cx - 4, cy - 5, 8, 11, 3, tint);
                for (int dy = -3; dy <= 3; dy += 3) {
                    UiPaint.line(g, cx - 7, cy + dy, cx - 4, cy + dy, tint);
                    UiPaint.line(g, cx + 4, cy + dy, cx + 7, cy + dy, tint);
                }
            } else {
                UiPaint.line(g, cx, cy - 7, cx, cy + 2, tint);
                UiPaint.line(g, cx - 4, cy - 2, cx, cy + 2, tint);
                UiPaint.line(g, cx, cy + 2, cx + 4, cy - 2, tint);
                UiPaint.line(g, cx - 6, cy + 6, cx + 6, cy + 6, tint);
            }
            if (hovered) {
                String label = names[i];
                WorkspacePaint.smallText(g, this.field_22793, label, 12 + (this.railW - WorkspacePaint.smallWidth(this.field_22793, label)) / 2, y + 24, tint);
            }
            this.hit("railTool" + i, x, y, w, 23, actions[i]);
        }
    }

    private void category(class_332 g, String label, int y, int height, int target) {
        boolean chosen = this.tab == target;
        double hover = this.animate("category" + target, chosen || this.inside(18, y, this.railW - 12, height) ? 1.0 : 0.0);
        UiPaint.round(g, 18, y, this.railW - 12, height, 8, UiPaint.alpha(-3417002, hover * 0.08));
        int center = y + height / 2;
        if (chosen) {
            UiPaint.round(g, 18, center - 8, 3, 16, 2, -3417002);
        }
        int tint = chosen ? UiPaint.alpha(this.config.accentColor, 1.0) : -8747892;
        if (target == 5) {
            UiPaint.outline(g, 32, center - 5, 11, 11, 3, tint);
        } else if (target == 0) {
            UiPaint.camera(g, 30, center - 9, tint);
        } else if (target == 3) {
            UiPaint.caution(g, 30, center - 9, tint);
        } else if (target == 7) {
            this.crystalIcon(g, 30, center - 9, tint);
        } else if (target == 1) {
            UiPaint.star(g, 31, center - 9, tint);
        } else if (target == 8) {
            UiPaint.line(g, 33, center - 9, 45, center - 9, tint);
            UiPaint.outline(g, 31, center - 6, 16, 14, 3, tint);
            UiPaint.line(g, 35, center - 1, 43, center - 1, tint);
            UiPaint.line(g, 35, center + 3, 41, center + 3, tint);
        } else {
            UiPaint.outline(g, 31, center - 6, 14, 12, 3, tint);
        }
        WorkspacePaint.rowText(g, this.field_22793, label, 54, y, height, chosen ? -1578254 : -3881005);
        this.hit("tab" + target, 18, y, this.railW - 12, height, () -> this.switchTab(target));
    }

    private String categoryTitle() {
        return DonutScreen.categoryTitle(this.tab);
    }

    private String moduleCategory(int index) {
        return DonutScreen.categoryTitle(DonutScreen.moduleCategoryTab(index));
    }

    private static String categoryTitle(int category) {
        return switch (category) {
            case 0 -> "Visual";
            case 1 -> "Favorites";
            case 3 -> "Blatant";
            case 4 -> "Streaming";
            case 7 -> "Combat";
            default -> "All modules";
        };
    }

    private static int moduleCategoryTab(int index) {
        return switch (index) {
            case 3, 6 -> 3;
            case 7, 8, 9 -> 4;
            case 15, 16, 17, 18, 19 -> 7;
            default -> 0;
        };
    }

    private void drawWorkspaceHeader(class_332 g) {
        String shown;
        this.surface(g, this.bodyX + 4, 92.0f, this.bodyW - 8, 110.0f, this.corner(10.0f), -14342089, 0.78f);
        UiPaint.outline(g, (float)(this.bodyX + 4), 92.0f, (float)(this.bodyW - 8), 110.0f, this.corner(10.0f), this.config.clickGuiStyle.liquidGlass ? 905966294 : -11187924);
        WorkspacePaint.text(g, this.field_22793, "YOUR MODULE DESK", this.bodyX + 20, 107, -3417002);
        WorkspacePaint.title(g, this.field_22793, this.categoryTitle(), this.bodyX + 20, 130.0f, -1578254);
        WorkspacePaint.text(g, this.field_22793, "Hover to explore. Select to configure.", this.bodyX + 20, 160, -3881005);
        DonutLogo.draw(g, this.bodyX + this.bodyW - 108, 95.0f, 100.0f, this.config.clickGuiStyle.animationSpeed);
        int x = this.bodyX + 4;
        int y = 220;
        int w = this.bodyW - 8;
        int h = Math.round(30.0f * this.fontScale);
        this.surface(g, x, y, w, h, 7.0f * this.fontScale, -14012874, 0.82f);
        if (this.searchFocused) {
            UiPaint.outline(g, (float)x, (float)y, (float)w, (float)h, 7.0f * this.fontScale, UiPaint.alpha(this.config.accentColor, 0.55));
        }
        String string = this.query.isEmpty() && !this.searchFocused ? "Search modules..." : (shown = this.query + (this.searchFocused && System.currentTimeMillis() % 1000L < 500L ? "|" : ""));
        while (WorkspacePaint.width(this.field_22793, shown) > w - 22 && !shown.isEmpty()) {
            shown = this.removeFirstCharacter(shown);
        }
        WorkspacePaint.text(g, this.field_22793, shown, x + Math.round(10.0f * this.fontScale), y + Math.round(7.0f * this.fontScale), this.query.isEmpty() ? -5722438 : -854792);
        this.hit("search", x, y, w, h, () -> {
            this.searchFocused = true;
        });
    }

    private String mascotModule() {
        int index = this.selectedModule >= 0 ? this.selectedModule : this.previewModule;
        return switch (index) {
            case 2 -> "freecam";
            case 3 -> "builder";
            case 4 -> "sus-chunk-finder";
            case 5 -> "fullbright";
            case 6 -> "fly";
            case 7 -> "hud";
            case 8 -> "name-protect";
            case 9 -> "no-inv-leak";
            default -> "idle";
        };
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawOverview(class_332 g) {
        int count = 0;
        for (int index = 2; index < 22; ++index) {
            if (!this.matches(index)) continue;
            ++count;
        }
        this.contentHeight = (count + this.columns - 1) / this.columns * 92 + 10;
        this.clampScroll();
        this.beginContent(g);
        int ordinal = 0;
        int tileW = (this.bodyW - 8 - 12 * (this.columns - 1)) / this.columns;
        for (int index = 2; index < 22; ++index) {
            if (!this.matches(index)) continue;
            double phase = this.easeOut(Math.clamp((this.easeOut(this.contentProgress) - (double)Math.min(ordinal, 8) * 0.025) / 0.8, 0.0, 1.0));
            int x = this.CX + ordinal % this.columns * (tileW + 12);
            int y = this.TOP + ordinal / this.columns * 92 - (int)this.scroll + (int)((1.0 - phase) * 12.0);
            double opacity = UiPaint.pushOpacity(phase);
            try {
                this.moduleTile(g, index, x, y, tileW);
            }
            finally {
                UiPaint.popOpacity(opacity);
            }
            ++ordinal;
        }
        if (count == 0) {
            WorkspacePaint.text(g, this.field_22793, "No modules found", this.bodyX + 14, this.TOP + 26, -854792);
            WorkspacePaint.text(g, this.field_22793, this.enabledOnly ? "Try disabling Enabled only." : "Try another name or category.", this.bodyX + 14, this.TOP + 53, -5722438);
        }
        this.endContent(g);
    }

    private void moduleTile(class_332 g, int index, int x, int y, int w) {
        boolean hovered;
        boolean bl = hovered = this.colorEditor == null && this.inside(x, y, w, 78) && this.mouseY >= (double)this.TOP && this.mouseY < (double)this.BOTTOM;
        if (hovered) {
            this.hoveredModule = index;
        }
        double hover = this.animate("tile" + index, hovered || this.selectedModule == index ? 1.0 : 0.0);
        this.surface(g, x, y, w, 78.0f, this.corner(11.0f), UiPaint.alpha(this.config.clickGuiStyle.cardsColor, this.config.clickGuiStyle.cardsOpacity), 0.86f);
        UiPaint.round(g, (float)x, (float)y, (float)w, 78.0f, this.corner(11.0f), UiPaint.alpha(-3417002, hover * 0.055));
        UiPaint.outline(g, (float)x, (float)y, (float)w, 78.0f, this.corner(11.0f), this.selectedModule == index ? -3417002 : this.chromeBorder());
        if (this.enabled(index)) {
            UiPaint.round(g, x + 1, y + 16, 2, 46, 2, -3417002);
        }
        WorkspacePaint.text(g, this.field_22793, this.ellipsize(this.name(index), w - 70), x + 14, y + 16, -1578254);
        WorkspacePaint.text(g, this.field_22793, index == 3 ? "ACTION" : (this.enabled(index) ? "ACTIVE" : "INACTIVE"), x + 14, y + 46, this.enabled(index) ? -5185929 : -6972499);
        this.hit("module" + index, x, y, w - 48, 78, () -> this.selectModule(index), () -> this.selectModule(index));
        if (index == 3) {
            WorkspacePaint.text(g, this.field_22793, "+", x + w - 27, y + 29, -3417002);
        } else {
            double on = this.animate("tileEnabled" + index, this.enabled(index) ? 1.0 : 0.0);
            UiPaint.round(g, x + w - 39, y + 25, 30, 17, 9, on > 0.5 ? -5185929 : -10926795);
            UiPaint.round(g, (float)(x + w) - 36.5f + (float)on * 13.0f, (float)(y + 28), 11.0f, 11.0f, 5.5f, -1578254);
        }
        this.hit("enable" + index, x + w - 42, y + 13, 32, 52, () -> this.toggleEnabled(index));
    }

    private void selectModule(int index) {
        this.commitBasesFound();
        if (!this.commitTimerDuration()) {
            this.cancelTimerDuration();
        }
        if (this.selectedModule != index || this.previewModule != index) {
            this.detailProgress = 0.0;
            this.detailScrollTarget = 0.0;
            this.detailScroll = 0.0;
        }
        this.selectedModule = this.previewModule = index;
        this.dragging = null;
        this.keyboardFocus = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void drawDetails(class_332 g) {
        int x = this.detailX;
        int y = 88;
        int w = this.detailW;
        int h = this.H - 122;
        this.surface(g, x, y, w, h, this.corner(12.0f), UiPaint.alpha(this.config.clickGuiStyle.panelsColor, this.config.clickGuiStyle.panelsOpacity), 0.93f);
        UiPaint.outline(g, (float)x, (float)y, (float)w, (float)h, this.corner(12.0f), this.chromeBorder());
        WorkspacePaint.text(g, this.field_22793, this.selectedModule == this.previewModule && this.previewModule >= 0 ? "MODULE SETTINGS" : "MODULE PREVIEW", x + 20, y + 20, -6972499);
        if (this.previewModule < 0) {
            WorkspacePaint.text(g, this.field_22793, "Explore your modules", x + 20, y + 76, -1578254);
            WorkspacePaint.wrapped(g, this.field_22793, "Hover over a module to see its details here. Select a module to edit its settings.", x + 20, y + 108, w - 40, -5722438);
            return;
        }
        int index = this.previewModule;
        double opacity = UiPaint.pushOpacity(Math.max(0.03, this.easeOut(this.detailProgress)));
        try {
            Hit favoriteHit;
            int rise = (int)((1.0 - this.easeOut(this.detailProgress)) * 6.0);
            WorkspacePaint.text(g, this.field_22793, this.name(index), x + 20, y + 58 + rise, -854792);
            WorkspacePaint.text(g, this.field_22793, this.moduleCategory(index), x + 20, y + 86, -5722438);
            int descriptionH = WorkspacePaint.wrapped(g, this.field_22793, this.description(index), x + 20, y + 119, w - 40, -854792);
            this.detailTop = y + Math.max(186, 119 + descriptionH + 24);
            this.detailBottom = y + h - 12;
            UiPaint.line(g, x + 20, this.detailTop - 10, x + w - 20, this.detailTop - 10, this.chromeBorder());
            if (index != this.selectedModule) {
                this.button(g, "configureModule", "Configure module", x + 20, this.detailTop, w - 40, this.s(34.0f), () -> this.selectModule(index));
                return;
            }
            this.clampDetailScroll();
            this.beginRegion(g, x + 1, this.detailTop, w - 2, this.detailBottom - this.detailTop);
            this.rowX = x + 20;
            this.rowW = w - 40;
            this.rowPrefix = "m" + index + ".";
            this.settingsCursor = this.detailTop + 8 - (int)this.detailScroll;
            this.button(g, "detailEnable", index == 3 ? "Open AutoBuilder" : (this.enabled(index) ? "Disable module" : "Enable module"), this.rowX, this.settingsCursor, this.rowW, this.s(32.0f), () -> this.toggleEnabled(index));
            this.settingsCursor += this.s(52.0f);
            this.drawModuleSettings(g, index);
            if (ModuleKeybinds.mapping(index) != null) {
                this.section(g, "Keybind", 0);
                this.keybindButton(g, "keybind" + index, index, this.rowX, this.settingsCursor, this.rowW, this.s(30.0f));
                this.settingsCursor += this.s(46.0f);
            }
            this.section(g, "Configuration", 0);
            this.settingToggle(g, "favorite", "Favorite", 0, () -> this.favorite(index), () -> this.toggleFavorite(index));
            Hit hit = favoriteHit = this.hits.isEmpty() ? null : this.hits.getLast();
            if (favoriteHit != null && favoriteHit.id.equals(this.rowPrefix + "favorite")) {
                this.hits.set(this.hits.size() - 1, new Hit("favorite" + index, favoriteHit.x, favoriteHit.y, favoriteHit.w, favoriteHit.h, favoriteHit.action, null, null, false, null));
            }
            this.detailContentHeight = this.settingsCursor + this.s(20.0f) - this.detailTop + (int)this.detailScroll;
            this.endRegion(g);
            this.clampDetailScroll();
            this.drawDetailScrollbar(g);
        }
        finally {
            UiPaint.popOpacity(opacity);
        }
    }

    private int s(float size) {
        return Math.round(size * this.fontScale);
    }

    private float corner(float size) {
        return (float)((double)size * this.config.clickGuiStyle.rounding / 10.0);
    }

    private boolean matches(int index) {
        if (this.enabledOnly && !this.enabled(index)) {
            return false;
        }
        if ((this.tab == 0 || this.tab == 3 || this.tab == 4 || this.tab == 7) && this.tab != DonutScreen.moduleCategoryTab(index)) {
            return false;
        }
        if (this.tab == 1 && !this.favorite(index)) {
            return false;
        }
        String words = switch (index) {
            case 2 -> "freecam free camera fly perspective spectator";
            case 4 -> "base finder basefinder chunk finder chunkfinder geode amethyst activity kelp cave vines bamboo cocoa bee nest";
            case 5 -> "fullbright full bright brightness gamma night dark lighting";
            case 6 -> "fly flight vanilla singleplayer single player multiplayer multi player lan server movement creative";
            case 7 -> "progress bar progressbar streaming stream overlay hud hexagon milestone overworld grass nether netherrack end portal";
            case 8 -> "name hider namehider hide username account privacy streamer streaming sidebar scoreboard";
            case 9 -> "hotbar hot bar blur items inventory privacy streamer streaming hud";
            case 11 -> "light debug detector artificial underground denoise lighting";
            case 10 -> "amethyst scanner bypass geode anti-xray palette light anbs crystals";
            case 12 -> "sound detector sounddetector audio player activity alarm warning chest piston machine machinery";
            case 13 -> "blockesp block esp ore ores seed predictor prediction deepslate emerald coal rare";
            case 14 -> "staff detector staffdetector moderator admin spectator invisible vanish presence roster";
            case 15 -> "crystal aura crystal-aura crystalaura auto crystal autocrystal combat end crystal pvp";
            case 16 -> "auto totem auto-totem autototem auto inventory totem autoinvtotem combat offhand hotbar swap totem of undying";
            case 17 -> "anchor macro anchor-macro anchormacro auto anchor auto-anchor autoanchor respawn anchor glowstone combat pvp";
            case 18 -> "triggerbot trigger bot trigger-bot auto attack autoattack crosshair critical hits melee combat pvp";
            case 19 -> "aim assist aim-assist aimassist tracking player crosshair angle fov combat pvp";
            case 20 -> "player esp playeresp player-esp player outline box highlight";
            case 21 -> "time changer timechanger time-changer day night sunrise noon sunset midnight sky";
            default -> "autobuilder auto builder schematic litematic building materials navigation";
        };
        return words.contains(this.query.toLowerCase(Locale.ROOT).trim());
    }

    private void drawModuleSettings(class_332 g, int index) {
        if (index == 21) {
            this.drawTimeChangerSettings(g);
        } else if (index == 20) {
            this.drawPlayerEspSettings(g);
        } else if (index == 19) {
            this.drawAimAssistSettings(g);
        } else if (index == 18) {
            this.drawTriggerbotSettings(g);
        } else if (index == 17) {
            this.drawAnchorMacroSettings(g);
        } else if (index == 16) {
            this.drawAutoTotemSettings(g);
        } else if (index == 15) {
            this.drawCrystalAuraSettings(g);
        } else if (index == 14) {
            this.drawStaffDetectorSettings(g);
        } else if (index == 13) {
            this.drawBlockEspSettings(g);
        } else if (index == 12) {
            this.drawSoundDetectorSettings(g);
        } else if (index == 11) {
            this.drawLightDebugSettings(g);
        } else if (index == 10) {
            this.drawAmethystSettings(g);
        } else if (index == 9) {
            this.drawHotbarSettings(g, 0);
        } else if (index == 8) {
            this.drawNameHiderSettings(g, 0);
        } else if (index == 7) {
            this.drawProgressBarSettings(g, 0);
        } else if (index == 6) {
            this.drawFlySettings(g, 0);
        } else if (index == 5) {
            this.drawFullbrightSettings(g, 0);
        } else if (index == 4) {
            this.drawChunkFinderSettings(g, 0);
        } else if (index == 3) {
            this.drawAutoBuilderSettings(g, 0);
        } else if (index == 2) {
            this.drawFreecamSettings(g, 0);
        }
    }

    private void help(class_332 g, String value) {
        this.settingsCursor += this.s(6.0f);
        this.settingsCursor += WorkspacePaint.wrapped(g, this.field_22793, value, this.rowX, this.settingsCursor, this.rowW, -5722438) + this.s(12.0f);
    }

    private void clampDetailScroll() {
        int max = Math.max(0, this.detailContentHeight - (this.detailBottom - this.detailTop));
        this.detailScroll = Math.clamp(this.detailScroll, 0.0, (double)max);
        this.detailScrollTarget = Math.clamp(this.detailScrollTarget, 0.0, (double)max);
    }

    private void beginRegion(class_332 g, int x, int y, int w, int h) {
        g.method_44379(x, y, x + w, y + Math.max(0, h));
        this.collectingClip = true;
        this.clipLeft = x;
        this.clipRight = x + w;
        this.clipTop = y;
        this.clipBottom = y + Math.max(0, h);
    }

    private void endRegion(class_332 g) {
        this.collectingClip = false;
        g.method_44380();
    }

    private void drawDetailScrollbar(class_332 g) {
        this.scrollbar(g, "detailScrollbar", this.detailX + this.detailW - 8, this.detailTop, this.detailBottom - this.detailTop, this.detailContentHeight, this.detailScroll, value -> {
            this.detailScroll = this.detailScrollTarget = value;
        });
    }

    private void scrollbar(class_332 g, String id, int x, int y, int viewHeight, int total, double position, DoubleConsumer move) {
        int max = Math.max(0, total - viewHeight);
        if (max <= 0 || viewHeight <= 0) {
            return;
        }
        int thumbHeight = Math.max(this.s(22.0f), viewHeight * viewHeight / total);
        int thumbY = y + (int)(position / (double)max * (double)(viewHeight - thumbHeight));
        UiPaint.round(g, x, thumbY, Math.max(2, this.s(3.0f)), thumbHeight, this.s(2.0f), 0x50FFFFFF);
        this.dragHit(id, x - 3, y, 8, viewHeight, value -> move.accept(Math.clamp(value, 0.0, 1.0) * (double)max), true);
    }

    private void drawModeMenu(class_332 g) {
        this.hits.clear();
        int rowH = this.s(32.0f);
        int h = rowH * 3;
        int y = Math.clamp((long)this.modeY, 82, this.H - 42 - h);
        UiPaint.shadow(g, this.modeX, y, this.modeW, h, this.s(7.0f), Integer.MIN_VALUE);
        this.surface(g, this.modeX, y, this.modeW, h, this.s(7.0f), -14012874, 0.9f);
        UiPaint.outline(g, this.modeX, y, this.modeW, h, this.s(7.0f), 0x30FFFFFF);
        if (this.scannerMethodMenu) {
            List<String> methods = this.selectedModule == 10 ? AmethystSettings.METHODS : ChunkFinderSettings.METHODS;
            for (int i = 0; i < methods.size(); ++i) {
                String method = methods.get(i);
                int top = y + i * rowH;
                if (this.inside(this.modeX, top, this.modeW, rowH)) {
                    UiPaint.round(g, this.modeX, top, this.modeW, rowH, this.s(5.0f), -13354683);
                }
                WorkspacePaint.text(g, this.field_22793, method, this.modeX + this.s(10.0f), top + this.s(8.0f), -854792);
                this.hit("m" + this.selectedModule + ".method" + i, this.modeX, top, this.modeW, rowH, () -> {
                    this.change(() -> {
                        if (this.selectedModule == 10) {
                            this.config.amethyst.method = method;
                        } else {
                            this.config.chunkFinder.method = method;
                        }
                    });
                    this.scannerMethodMenu = false;
                });
            }
            return;
        }
    }

    private void button(class_332 g, String id, String label, int x, int y, int w, int h, Runnable action) {
        double hover = this.animate("button" + id, this.inside(x, y, w, h) ? 1.0 : 0.0);
        this.surface(g, x, y, w, h, this.s(7.0f), UiPaint.blend(-14012874, -13354683, hover), 0.78f);
        String shown = this.ellipsize(label, w - this.s(12.0f));
        WorkspacePaint.text(g, this.field_22793, shown, x + (w - WorkspacePaint.width(this.field_22793, shown)) / 2, WorkspacePaint.centerY(y, h), -854792);
        this.hit(id, x, y, w, h, action);
    }

    private void drawHudWorkspace(class_332 g) {
        int[] modules;
        this.detailW = Math.round(Math.min(360.0f * this.fontScale, 0.43f * (float)this.W));
        this.detailX = this.W - this.detailW - 16;
        int previewW = this.W - this.detailW - 48;
        int pad = this.s(20.0f);
        int h = this.H - 114;
        this.surface(g, 16.0f, 88.0f, previewW, h, this.s(12.0f), -15722461, 0.9f);
        this.surface(g, this.detailX, 88.0f, this.detailW, h, this.s(22.0f), -15722461, 0.93f);
        UiPaint.outline(g, this.detailX, 88, this.detailW, h, this.s(22.0f), 0x12FFFFFF);
        WorkspacePaint.title(g, this.field_22793, "HUD", this.detailX + pad, 88 + pad, -854792);
        WorkspacePaint.smallText(g, this.field_22793, "Choose an element to edit it.", this.detailX + pad, 88 + pad + this.s(34.0f), -5722438);
        WorkspacePaint.smallText(g, this.field_22793, "HUD ELEMENTS", 16 + pad, 88 + pad, -5722438);
        int cardW = previewW - pad * 2;
        int y = 88 + this.s(64.0f);
        for (int module : modules = new int[]{7, 9}) {
            this.surface(g, 16 + pad, y, cardW, this.s(84.0f), this.s(10.0f), -15195600, 0.84f);
            WorkspacePaint.text(g, this.field_22793, this.name(module), 16 + pad * 2, y + this.s(16.0f), -854792);
            WorkspacePaint.text(g, this.field_22793, this.ellipsize(this.description(module), cardW - pad * 2), 16 + pad * 2, y + this.s(45.0f), -5722438);
            this.hit("hudModule" + module, 16 + pad, y, cardW, this.s(84.0f), () -> {
                this.switchTab(4);
                this.selectModule(module);
            });
            y += this.s(100.0f);
        }
        this.detailTop = 88 + this.s(90.0f);
        this.detailBottom = 88 + h - pad;
        this.clampDetailScroll();
        this.beginRegion(g, this.detailX + pad, this.detailTop, this.detailW - pad * 2, this.detailBottom - this.detailTop);
        this.rowX = this.detailX + pad;
        this.rowW = this.detailW - pad * 2;
        this.rowPrefix = "";
        this.settingsCursor = this.detailTop - (int)this.detailScroll;
        this.section(g, "General settings", 0);
        this.settingToggle(g, "hud", "Array list", 0, () -> this.config.showHud, () -> {
            this.config.showHud = !this.config.showHud;
        });
        this.section(g, "Progress bar", 0);
        this.settingToggle(g, "hudProgress", "Show progress bar", 0, () -> this.config.progressBar.enabled, () -> {
            this.config.progressBar.enabled = !this.config.progressBar.enabled;
        });
        this.button(g, "hudMoveOverlay", "Edit position & size", this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new ProgressBarEditorScreen(this, this.config, this.save));
        });
        this.settingsCursor += this.s(48.0f);
        this.help(g, "Drag the progress overlay in the editor to choose its position.");
        this.detailContentHeight = this.settingsCursor + this.s(20.0f) - this.detailTop + (int)this.detailScroll;
        this.endRegion(g);
        this.drawDetailScrollbar(g);
    }

    private void surface(class_332 g, float x, float y, float w, float h, float radius, int tint, float frost) {
        if (this.config.clickGuiStyle.liquidGlass) {
            GlassPanel.draw(g, x, y, w, h, radius, UiPaint.withOpacity(tint), frost);
        } else {
            UiPaint.round(g, x, y, w, h, radius, tint);
        }
    }

    private int chromeBorder() {
        return this.config.clickGuiStyle.liquidGlass ? 0x26FFFFFF : -12433835;
    }

    private double easeOut(double value) {
        return 1.0 - Math.pow(1.0 - Math.clamp(value, 0.0, 1.0), 3.0);
    }

    private String description(int index) {
        return switch (index) {
            case 2 -> "Explore freely with a detached camera";
            case 3 -> "Preview schematics and automate building";
            case 4 -> "Inspect objects, growth formations and light clues";
            case 5 -> "Keep dark places bright and clear";
            case 7 -> "Three manual milestones for your stream";
            case 8 -> "Hide your username in the sidebar scoreboard";
            case 9 -> "Adjust hotbar blur to obscure items";
            case 10 -> "Find amethyst from palette and lighting clues";
            case 11 -> "Highlight underground artificial light";
            case 12 -> "Warn about nearby interactions, players and machinery";
            case 13 -> "Predict deepslate emerald and coal from your world seed";
            case 14 -> "Observe known staff and possible hidden presence";
            case 15 -> "Repeat end crystal placement and breaking where you aim";
            case 16 -> "Refill an equipped offhand totem with a spare";
            case 17 -> "Place, charge, and detonate respawn anchors where you aim";
            case 18 -> "Attack entities under your crosshair when your swing is charged";
            case 19 -> "Gently turn your view toward nearby players";
            case 20 -> "Draw boxes around nearby players";
            case 21 -> "Set the time of day you see";
            default -> "Move through your world with vanilla flight";
        };
    }

    private void moduleIcon(class_332 g, int index, int x, int y, int tint) {
        if (index == 14) {
            UiPaint.outline(g, x, y + 4, 18, 10, 5, tint);
            UiPaint.outline(g, x + 7, y + 7, 4, 4, 2, tint);
        } else if (index == 12) {
            UiPaint.outline(g, x, y + 6, 5, 7, 1, tint);
            UiPaint.line(g, x + 5, y + 6, x + 10, y + 2, tint);
            UiPaint.line(g, x + 10, y + 2, x + 10, y + 17, tint);
            UiPaint.line(g, x + 10, y + 17, x + 5, y + 13, tint);
            UiPaint.line(g, x + 13, y + 5, x + 17, y + 8, tint);
            UiPaint.line(g, x + 17, y + 8, x + 13, y + 13, tint);
        } else if (index == 18) {
            UiPaint.outline(g, x + 2, y + 2, 14, 14, 6, tint);
            UiPaint.line(g, x + 9, y, x + 9, y + 5, tint);
            UiPaint.line(g, x + 9, y + 13, x + 9, y + 18, tint);
            UiPaint.line(g, x, y + 9, x + 5, y + 9, tint);
            UiPaint.line(g, x + 13, y + 9, x + 18, y + 9, tint);
        } else if (index == 2) {
            UiPaint.camera(g, x, y, tint);
        } else if (index == 3 || index == 4 || index == 13) {
            UiPaint.cube(g, x, y, 12, tint, 0.85, 0.14);
        } else if (index == 5) {
            UiPaint.outline(g, x + 4, y + 4, 9, 9, 4, tint);
            UiPaint.line(g, x + 8, y, x + 8, y + 2, tint);
            UiPaint.line(g, x + 8, y + 15, x + 8, y + 17, tint);
            UiPaint.line(g, x, y + 8, x + 2, y + 8, tint);
            UiPaint.line(g, x + 15, y + 8, x + 17, y + 8, tint);
        } else if (index == 9) {
            UiPaint.outline(g, x - 1, y + 5, 19, 10, 2, tint);
            for (int slot = 0; slot < 3; ++slot) {
                UiPaint.round(g, x + 2 + slot * 5, y + 8, 3, 4, 1, tint);
            }
            UiPaint.line(g, x + 1, y + 17, x + 16, y + 1, tint);
        } else if (index == 8) {
            UiPaint.outline(g, x, y + 4, 17, 10, 5, tint);
            UiPaint.outline(g, x + 6, y + 7, 5, 5, 2, tint);
            UiPaint.line(g, x + 1, y + 17, x + 16, y + 1, tint);
        } else if (index == 7) {
            UiPaint.line(g, x + 8, y, x + 16, y + 4, tint);
            UiPaint.line(g, x + 16, y + 4, x + 16, y + 13, tint);
            UiPaint.line(g, x + 16, y + 13, x + 8, y + 17, tint);
            UiPaint.line(g, x + 8, y + 17, x, y + 13, tint);
            UiPaint.line(g, x, y + 13, x, y + 4, tint);
            UiPaint.line(g, x, y + 4, x + 8, y, tint);
        } else {
            UiPaint.line(g, x + 1, y + 14, x + 8, y + 3, tint);
            UiPaint.line(g, x + 8, y + 3, x + 16, y + 14, tint);
            UiPaint.line(g, x + 8, y + 3, x + 8, y + 17, tint);
        }
    }

    private void crystalIcon(class_332 g, int x, int y, int tint) {
        UiPaint.line(g, x + 8, y, x + 16, y + 8, tint);
        UiPaint.line(g, x + 16, y + 8, x + 8, y + 16, tint);
        UiPaint.line(g, x + 8, y + 16, x, y + 8, tint);
        UiPaint.line(g, x, y + 8, x + 8, y, tint);
        UiPaint.round(g, x + 7, y + 7, 3, 3, 1, tint);
    }

    private boolean enabled(int index) {
        if (index == 21) {
            return this.config.timeChanger.enabled;
        }
        if (index == 20) {
            return this.config.playerEsp.enabled;
        }
        if (index == 19) {
            return this.config.aimAssist.enabled;
        }
        if (index == 18) {
            return this.config.triggerbot.enabled;
        }
        if (index == 17) {
            return this.config.anchorMacro.enabled;
        }
        if (index == 16) {
            return this.config.autoTotem.enabled;
        }
        if (index == 15) {
            return this.config.crystalAura.enabled;
        }
        return index == 14 ? this.config.staffDetector.enabled : (index == 13 ? this.config.blockEsp.enabled : (index == 12 ? this.config.soundDetector.enabled : (index == 11 ? this.config.lightDebug.enabled : (index == 10 ? this.config.amethyst.enabled : (index == 9 ? this.config.hotbar.enabled : (index == 8 ? this.config.nameHider.enabled : (index == 7 ? this.config.progressBar.enabled : (index == 6 ? FlyController.enabled() : (index == 5 ? this.config.fullbright.enabled : (index == 4 ? this.config.chunkFinder.enabled : (index == 3 ? AutoBuilderController.get().isRunning() : (index == 2 ? this.config.freecam.enabled : false))))))))))));
    }

    private boolean favorite(int index) {
        if (index == 21) {
            return this.config.timeChanger.favorite;
        }
        if (index == 20) {
            return this.config.playerEsp.favorite;
        }
        if (index == 19) {
            return this.config.aimAssist.favorite;
        }
        if (index == 18) {
            return this.config.triggerbot.favorite;
        }
        if (index == 17) {
            return this.config.anchorMacro.favorite;
        }
        if (index == 16) {
            return this.config.autoTotem.favorite;
        }
        if (index == 15) {
            return this.config.crystalAura.favorite;
        }
        return index == 14 ? this.config.staffDetector.favorite : (index == 13 ? this.config.blockEsp.favorite : (index == 12 ? this.config.soundDetector.favorite : (index == 11 ? this.config.lightDebug.favorite : (index == 10 ? this.config.amethyst.favorite : (index == 9 ? this.config.hotbar.favorite : (index == 8 ? this.config.nameHider.favorite : (index == 7 ? this.config.progressBar.favorite : (index == 6 ? this.config.fly.favorite : (index == 5 ? this.config.fullbright.favorite : (index == 4 ? this.config.chunkFinder.favorite : (index == 3 ? this.config.autoBuilder.favorite : (index == 2 ? this.config.freecam.favorite : false))))))))))));
    }

    private void toggleFavorite(int index) {
        if (index == 21) {
            this.config.timeChanger.favorite = !this.config.timeChanger.favorite;
        } else if (index == 20) {
            this.config.playerEsp.favorite = !this.config.playerEsp.favorite;
        } else if (index == 19) {
            this.config.aimAssist.favorite = !this.config.aimAssist.favorite;
        } else if (index == 18) {
            this.config.triggerbot.favorite = !this.config.triggerbot.favorite;
        } else if (index == 17) {
            this.config.anchorMacro.favorite = !this.config.anchorMacro.favorite;
        } else if (index == 16) {
            this.config.autoTotem.favorite = !this.config.autoTotem.favorite;
        } else if (index == 15) {
            this.config.crystalAura.favorite = !this.config.crystalAura.favorite;
        } else if (index == 14) {
            this.config.staffDetector.favorite = !this.config.staffDetector.favorite;
        } else if (index == 13) {
            this.config.blockEsp.favorite = !this.config.blockEsp.favorite;
        } else if (index == 12) {
            this.config.soundDetector.favorite = !this.config.soundDetector.favorite;
        } else if (index == 11) {
            this.config.lightDebug.favorite = !this.config.lightDebug.favorite;
        } else if (index == 10) {
            this.config.amethyst.favorite = !this.config.amethyst.favorite;
        } else if (index == 9) {
            this.config.hotbar.favorite = !this.config.hotbar.favorite;
        } else if (index == 8) {
            this.config.nameHider.favorite = !this.config.nameHider.favorite;
        } else if (index == 7) {
            this.config.progressBar.favorite = !this.config.progressBar.favorite;
        } else if (index == 6) {
            this.config.fly.favorite = !this.config.fly.favorite;
        } else if (index == 5) {
            this.config.fullbright.favorite = !this.config.fullbright.favorite;
        } else if (index == 4) {
            this.config.chunkFinder.favorite = !this.config.chunkFinder.favorite;
        } else if (index == 3) {
            this.config.autoBuilder.favorite = !this.config.autoBuilder.favorite;
        } else if (index == 2) {
            boolean bl = this.config.freecam.favorite = !this.config.freecam.favorite;
        }
        if (this.tab == 1) {
            this.contentProgress = 0.0;
        }
    }

    private void toggleEnabled(int index) {
        if (index == 21) {
            this.change(() -> {
                this.config.timeChanger.enabled = !this.config.timeChanger.enabled;
            });
        } else if (index == 20) {
            this.change(() -> {
                this.config.playerEsp.enabled = !this.config.playerEsp.enabled;
            });
        } else if (index == 19) {
            this.change(() -> {
                this.config.aimAssist.enabled = !this.config.aimAssist.enabled;
            });
        } else if (index == 18) {
            this.change(() -> {
                this.config.triggerbot.enabled = !this.config.triggerbot.enabled;
            });
        } else if (index == 17) {
            this.change(() -> {
                this.config.anchorMacro.enabled = !this.config.anchorMacro.enabled;
            });
        } else if (index == 16) {
            this.change(() -> {
                this.config.autoTotem.enabled = !this.config.autoTotem.enabled;
            });
        } else if (index == 15) {
            this.change(() -> {
                this.config.crystalAura.enabled = !this.config.crystalAura.enabled;
            });
        } else if (index == 14) {
            this.change(() -> {
                this.config.staffDetector.enabled = !this.config.staffDetector.enabled;
            });
        } else if (index == 13) {
            this.change(() -> {
                this.config.blockEsp.enabled = !this.config.blockEsp.enabled;
            });
        } else if (index == 12) {
            this.change(() -> {
                this.config.soundDetector.enabled = !this.config.soundDetector.enabled;
            });
        } else if (index == 11) {
            this.change(() -> {
                this.config.lightDebug.enabled = !this.config.lightDebug.enabled;
            });
        } else if (index == 10) {
            this.change(() -> {
                this.config.amethyst.enabled = !this.config.amethyst.enabled;
            });
        } else if (index == 9) {
            this.change(() -> {
                this.config.hotbar.enabled = !this.config.hotbar.enabled;
            });
        } else if (index == 8) {
            this.change(() -> {
                this.config.nameHider.enabled = !this.config.nameHider.enabled;
            });
        } else if (index == 7) {
            this.change(() -> {
                this.config.progressBar.enabled = !this.config.progressBar.enabled;
            });
        } else if (index == 6) {
            FlyController controller = FlyController.getInstance();
            if (controller != null) {
                controller.setEnabled(!FlyController.enabled());
            }
        } else if (index == 5) {
            this.change(() -> {
                this.config.fullbright.enabled = !this.config.fullbright.enabled;
            });
        } else if (index == 4) {
            this.change(() -> {
                this.config.chunkFinder.enabled = !this.config.chunkFinder.enabled;
            });
        } else if (index == 3) {
            if (AutoBuilderController.get().isRunning()) {
                AutoBuilderController.get().pause();
            }
            this.flush();
            this.field_22787.method_1507((class_437)new AutoBuilderScreen(this, this.config, this.save));
        } else if (index == 2 && (this.config.freecam.enabled || this.canUseFreecam())) {
            this.config.freecam.enabled = !this.config.freecam.enabled;
        }
    }

    private String name(int index) {
        if (index == 21) {
            return "Time Changer";
        }
        if (index == 20) {
            return "Player ESP";
        }
        if (index == 19) {
            return "Aim Assist";
        }
        if (index == 18) {
            return "Triggerbot";
        }
        if (index == 17) {
            return "Anchor Macro";
        }
        if (index == 16) {
            return "Auto Totem";
        }
        if (index == 15) {
            return "Crystal Aura";
        }
        return switch (index) {
            case 2 -> "Freecam";
            case 4 -> "Base Finder";
            case 5 -> "Fullbright";
            case 6 -> "Fly";
            case 7 -> "Progress Bar";
            case 8 -> "Name Hider";
            case 9 -> "Hotbar";
            case 10 -> "Amethyst Scanner";
            case 11 -> "Light Debug";
            case 12 -> "Sound Detector";
            case 13 -> "BlockESP";
            case 14 -> "Staff Detector";
            default -> "AutoBuilder";
        };
    }

    private void drawAimAssistSettings(class_332 g) {
        AimAssistSettings settings = this.config.aimAssist;
        this.section(g, "Targeting", 0);
        String mode = settings.targetMode == AimAssistSettings.TargetMode.FOV ? "FOV" : "Closest";
        this.button(g, this.rowPrefix + "targetMode", "Target mode \u00b7 " + mode, this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.change(() -> {
            settings.targetMode = settings.targetMode == AimAssistSettings.TargetMode.FOV ? AimAssistSettings.TargetMode.CLOSEST : AimAssistSettings.TargetMode.FOV;
        }));
        this.settingsCursor += this.s(40.0f);
        String aimPart = switch (settings.aimPart) {
            default -> throw new MatchException(null, null);
            case AimAssistSettings.AimPart.HEAD -> "Head";
            case AimAssistSettings.AimPart.TORSO -> "Torso";
            case AimAssistSettings.AimPart.LEGS -> "Legs";
        };
        this.button(g, this.rowPrefix + "aimPart", "Aim part \u00b7 " + aimPart, this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.change(() -> {
            settings.aimPart = switch (settings.aimPart) {
                default -> throw new MatchException(null, null);
                case AimAssistSettings.AimPart.HEAD -> AimAssistSettings.AimPart.TORSO;
                case AimAssistSettings.AimPart.TORSO -> AimAssistSettings.AimPart.LEGS;
                case AimAssistSettings.AimPart.LEGS -> AimAssistSettings.AimPart.HEAD;
            };
        }));
        this.settingsCursor += this.s(40.0f);
        this.slider(g, "range", "Range", 0, () -> settings.range, value -> {
            settings.range = value;
        }, 0.0, 10.0, 0.1, " blocks");
        this.slider(g, "fov", "Target FOV", 0, () -> settings.fov, value -> {
            settings.fov = value;
        }, 0.0, 360.0, 1.0, "\u00b0");
        this.slider(g, "speed", "Turn strength", 0, () -> settings.speed, value -> {
            settings.speed = value;
        }, 0.01, 1.0, 0.01, "");
        this.settingToggle(g, "throughWalls", "Through walls", 0, () -> settings.throughWalls, () -> {
            settings.throughWalls = !settings.throughWalls;
        });
        this.section(g, "Weapons", 0);
        this.settingToggle(g, "everything", "Everything", 0, () -> settings.everything, () -> {
            settings.everything = !settings.everything;
        });
        if (!settings.everything) {
            this.settingToggle(g, "swords", "Swords", 0, () -> settings.swords, () -> {
                settings.swords = !settings.swords;
            });
            this.settingToggle(g, "axes", "Axes", 0, () -> settings.axes, () -> {
                settings.axes = !settings.axes;
            });
            this.settingToggle(g, "mace", "Mace", 0, () -> settings.mace, () -> {
                settings.mace = !settings.mace;
            });
            this.settingToggle(g, "spearsAndTridents", "Spears and tridents", 0, () -> settings.spearsAndTridents, () -> {
                settings.spearsAndTridents = !settings.spearsAndTridents;
            });
        }
    }

    private void drawTriggerbotSettings(class_332 g) {
        TriggerbotSettings settings = this.config.triggerbot;
        this.section(g, "Timing", 0);
        this.slider(g, "reaction", "Reaction delay", 0, () -> settings.reaction, value -> {
            settings.reaction = (int)value;
        }, 0.0, 10.0, 1.0, " ticks");
        this.slider(g, "jitter", "Random extra delay", 0, () -> settings.jitter, value -> {
            settings.jitter = (int)value;
        }, 0.0, 4.0, 1.0, " ticks");
        String crits = switch (settings.crits) {
            default -> throw new MatchException(null, null);
            case TriggerbotSettings.Crits.OFF -> "Off";
            case TriggerbotSettings.Crits.SMART -> "Smart";
            case TriggerbotSettings.Crits.ONLY -> "Only";
        };
        this.button(g, this.rowPrefix + "crits", "Critical hits \u00b7 " + crits, this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.change(() -> {
            settings.crits = switch (settings.crits) {
                default -> throw new MatchException(null, null);
                case TriggerbotSettings.Crits.OFF -> TriggerbotSettings.Crits.SMART;
                case TriggerbotSettings.Crits.SMART -> TriggerbotSettings.Crits.ONLY;
                case TriggerbotSettings.Crits.ONLY -> TriggerbotSettings.Crits.OFF;
            };
        }));
        this.settingsCursor += this.s(40.0f);
        if (settings.crits == TriggerbotSettings.Crits.SMART) {
            this.help(g, "Waits briefly for a falling critical hit when possible and attacks normally on the ground.");
        }
        this.settingToggle(g, "holdAttack", "Hold Attack to trigger", 0, () -> settings.holdAttack, () -> {
            settings.holdAttack = !settings.holdAttack;
        });
        this.section(g, "Targets", 0);
        this.settingToggle(g, "players", "Players", 0, () -> settings.players, () -> {
            settings.players = !settings.players;
        });
        this.settingToggle(g, "hostiles", "Hostile mobs", 0, () -> settings.hostiles, () -> {
            settings.hostiles = !settings.hostiles;
        });
        this.settingToggle(g, "passives", "Other mobs", 0, () -> settings.passives, () -> {
            settings.passives = !settings.passives;
        });
        this.settingToggle(g, "invisible", "Invisible targets", 0, () -> settings.invisible, () -> {
            settings.invisible = !settings.invisible;
        });
        this.settingToggle(g, "skipShielding", "Skip shielding", 0, () -> settings.skipShielding, () -> {
            settings.skipShielding = !settings.skipShielding;
        });
        this.settingToggle(g, "skipFriends", "Skip friends", 0, () -> settings.skipFriends, () -> {
            settings.skipFriends = !settings.skipFriends;
        });
        if (settings.skipFriends) {
            this.combatFriendsButton(g);
        }
        this.section(g, "Weapons", 0);
        this.settingToggle(g, "anyItem", "Any item", 0, () -> settings.anyItem, () -> {
            settings.anyItem = !settings.anyItem;
        });
        if (!settings.anyItem) {
            this.settingToggle(g, "swords", "Swords", 0, () -> settings.swords, () -> {
                settings.swords = !settings.swords;
            });
            this.settingToggle(g, "axes", "Axes", 0, () -> settings.axes, () -> {
                settings.axes = !settings.axes;
            });
            this.settingToggle(g, "mace", "Mace", 0, () -> settings.mace, () -> {
                settings.mace = !settings.mace;
            });
        }
    }

    private void combatFriendsButton(class_332 g) {
        this.button(g, this.rowPrefix + "friends", "Edit combat friends", this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new CrystalAuraFriendsScreen(this, this.config.crystalAura, this.save));
        });
        this.settingsCursor += this.s(40.0f);
    }

    private void drawAnchorMacroSettings(class_332 g) {
        AnchorMacroSettings settings = this.config.anchorMacro;
        boolean twoCycles = settings.mode == AnchorMacroSettings.Mode.DOUBLE;
        this.button(g, this.rowPrefix + "mode", "Mode \u00b7 " + (twoCycles ? "Double" : "Single"), this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.change(() -> {
            settings.mode = twoCycles ? AnchorMacroSettings.Mode.SINGLE : AnchorMacroSettings.Mode.DOUBLE;
        }));
        this.settingsCursor += this.s(40.0f);
        this.help(g, "Press Use on a placed anchor, or hold one and aim at a surface. Keep glowstone in your hotbar.");
        if (twoCycles) {
            this.settingToggle(g, "doubleAnchor", "Double anchor", 0, () -> settings.doubleAnchor, () -> {
                settings.doubleAnchor = !settings.doubleAnchor;
            });
            this.help(g, "Tries to replace the first anchor sooner.");
        }
        this.section(g, "Hotbar and cover", 0);
        this.slider(g, "safetySlot", "Safety slot", 0, () -> settings.safetySlot, value -> {
            settings.safetySlot = (int)value;
        }, 1.0, 9.0, 1.0, "");
        this.settingToggle(g, "safeAnchor", "Safe anchor", 0, () -> settings.safeAnchor, () -> {
            settings.safeAnchor = !settings.safeAnchor;
        });
        if (settings.safeAnchor) {
            this.help(g, "Uses existing cover or tries to place a guard block.");
            this.slider(g, "guardSlot", "Guard slot", 0, () -> settings.guardSlot, value -> {
                settings.guardSlot = (int)value;
            }, 1.0, 9.0, 1.0, "");
            boolean cancel = settings.ifUnguarded == AnchorMacroSettings.Unguarded.CANCEL;
            this.button(g, this.rowPrefix + "ifUnguarded", "If unguarded \u00b7 " + (cancel ? "Cancel" : "Detonate"), this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.change(() -> {
                settings.ifUnguarded = cancel ? AnchorMacroSettings.Unguarded.DETONATE : AnchorMacroSettings.Unguarded.CANCEL;
            }));
            this.settingsCursor += this.s(40.0f);
        }
        this.settingToggle(g, "switchBack", "Switch back", 0, () -> settings.switchBack, () -> {
            settings.switchBack = !settings.switchBack;
        });
        if (settings.switchBack) {
            this.slider(g, "switchBackDelay", "Switch back delay", 0, () -> settings.switchBackDelay, value -> {
                settings.switchBackDelay = (int)value;
            }, 0.0, 10.0, 1.0, " ticks");
        }
        this.section(g, "Timing", 0);
        this.slider(g, "switchDelay", "Switch delay", 0, () -> settings.switchDelay, value -> {
            settings.switchDelay = (int)value;
        }, 0.0, 10.0, 1.0, " ticks");
        this.slider(g, "chargeDelay", "Charge delay", 0, () -> settings.chargeDelay, value -> {
            settings.chargeDelay = (int)value;
        }, 1.0, 10.0, 1.0, " ticks");
        this.slider(g, "explodeDelay", "Explode delay", 0, () -> settings.explodeDelay, value -> {
            settings.explodeDelay = (int)value;
        }, 1.0, 10.0, 1.0, " ticks");
        if (twoCycles || settings.safeAnchor) {
            this.slider(g, "placeDelay", "Place delay", 0, () -> settings.placeDelay, value -> {
                settings.placeDelay = (int)value;
            }, 1.0, 10.0, 1.0, " ticks");
        }
        if (twoCycles) {
            this.slider(g, "cycleDelay", "Cycle delay", 0, () -> settings.cycleDelay, value -> {
                settings.cycleDelay = (int)value;
            }, 0.0, 20.0, 1.0, " ticks");
        }
        this.slider(g, "jitter", "Random extra delay", 0, () -> settings.jitter, value -> {
            settings.jitter = (int)value;
        }, 0.0, 3.0, 1.0, " ticks");
    }

    private void drawAutoTotemSettings(class_332 g) {
        AutoTotemSettings settings = this.config.autoTotem;
        boolean inventory = settings.mode == AutoTotemSettings.Mode.INVENTORY;
        String modeName = inventory ? "Inventory" : "Hotbar Swap";
        this.button(g, this.rowPrefix + "mode", "Mode \u00b7 " + modeName, this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.change(() -> {
            settings.mode = inventory ? AutoTotemSettings.Mode.HOTBAR_SWAP : AutoTotemSettings.Mode.INVENTORY;
        }));
        this.settingsCursor += this.s(40.0f);
        this.help(g, "Equip a totem in your offhand once to arm refilling.");
        if (inventory) {
            this.settingToggle(g, "hotbarRefill", "Hotbar refill", 0, () -> settings.hotbarRefill, () -> {
                settings.hotbarRefill = !settings.hotbarRefill;
            });
            if (settings.hotbarRefill) {
                this.slider(g, "hotbarSlot", "Reserve hotbar slot", 0, () -> settings.hotbarSlot, value -> {
                    settings.hotbarSlot = (int)value;
                }, 1.0, 9.0, 1.0, "");
            }
            this.slider(g, "closeDelay", "Close delay", 0, () -> settings.closeDelay, value -> {
                settings.closeDelay = (int)value;
            }, 0.0, 10.0, 1.0, " ticks");
        } else {
            this.help(g, "Keep a spare totem in your hotbar.");
            this.slider(g, "switchBackDelay", "Switch back delay", 0, () -> settings.switchBackDelay, value -> {
                settings.switchBackDelay = (int)value;
            }, 0.0, 10.0, 1.0, " ticks");
        }
        this.section(g, "Timing", 0);
        this.slider(g, "reactionDelay", "Reaction delay", 0, () -> settings.reactionDelay, value -> {
            settings.reactionDelay = (int)value;
        }, 0.0, 10.0, 1.0, " ticks");
        this.slider(g, "swapDelay", "Swap delay", 0, () -> settings.swapDelay, value -> {
            settings.swapDelay = (int)value;
        }, 1.0, 10.0, 1.0, " ticks");
        this.slider(g, "jitter", "Random extra delay", 0, () -> settings.jitter, value -> {
            settings.jitter = (int)value;
        }, 0.0, 3.0, 1.0, " ticks");
    }

    private void drawCrystalAuraSettings(class_332 g) {
        CrystalAuraSettings settings = this.config.crystalAura;
        this.help(g, "Hold Use Item with end crystals in hand and aim at obsidian, bedrock, or an existing crystal.");
        this.section(g, "Timing", 0);
        this.slider(g, "placeDelay", "Place delay", 0, () -> settings.placeDelay, value -> {
            settings.placeDelay = (int)value;
        }, 0.0, 20.0, 1.0, " ticks");
        this.slider(g, "breakDelay", "Break delay", 0, () -> settings.breakDelay, value -> {
            settings.breakDelay = (int)value;
        }, 0.0, 20.0, 1.0, " ticks");
    }

    private void drawHotbarSettings(class_332 g, int ignored) {
        this.section(g, "Hotbar privacy", 0);
        this.settingToggle(g, "hideHeldItems", "Hide held items", 0, () -> this.config.hotbar.hideHeldItems, () -> {
            this.config.hotbar.hideHeldItems = !this.config.hotbar.hideHeldItems;
        });
        this.help(g, "Show empty hands in first person and on your local avatar. Item use stays normal.");
        this.help(g, "Local display only. Other players still see your real equipment.");
        this.slider(g, "blurAmount", "Blur amount", 0, () -> this.config.hotbar.blurPercent, value -> {
            this.config.hotbar.blurPercent = (int)Math.round(value);
        }, 0.0, 140.0, 1.0, "%");
        this.help(g, "Choose 0% for a clear hotbar or 140% for the strongest blur.");
        this.help(g, "Blurs item names, hotbar items, counts and the offhand slot.");
    }

    private void drawNameHiderSettings(class_332 g, int ignored) {
        this.section(g, "Sidebar privacy", 0);
        this.settingToggle(g, "blurScoreboard", "Blur entire scoreboard", 0, () -> this.config.nameHider.blurScoreboard, () -> {
            this.config.nameHider.blurScoreboard = !this.config.nameHider.blurScoreboard;
        });
        this.help(g, this.config.nameHider.blurScoreboard ? "Blurs the whole sidebar, including every name, title and score." : "Hides your username in sidebar titles, rows and scores.");
        this.help(g, "Disable the module to restore the original scoreboard.");
    }

    private void drawProgressBarSettings(class_332 g, int ignored) {
        this.section(g, "Overlay style", 0);
        this.slider(g, "overlayScale", "Overlay size", 0, () -> this.config.progressBar.scale, value -> {
            this.config.progressBar.scale = value;
        }, 0.5, 2.0, 0.05, "%");
        this.settingToggle(g, "shinyOutline", "Shiny outline", 0, () -> this.config.progressBar.shinyOutline, () -> {
            this.config.progressBar.shinyOutline = !this.config.progressBar.shinyOutline;
        });
        this.help(g, "Animated frame on; empty background off.");
        this.section(g, "Base counter", 0);
        this.basesFoundRow(g, 0);
        this.section(g, "Countdowns", 0);
        for (int stage = 0; stage < 3; ++stage) {
            this.timerRow(g, stage, 0);
        }
        this.help(g, this.timerError >= 0 ? "Use HH:MM:SS, from 00:00:01 to 99:59:59." : "Set HH:MM:SS, for example 01:00:00 for one hour.");
        this.section(g, "Manual progress", 0);
        String[] labels = new String[]{"Overworld", "Nether", "End"};
        for (int i = 0; i < 3; ++i) {
            int stage = i + 1;
            this.settingToggle(g, "stage" + stage, stage + "  " + labels[i], 0, () -> this.config.progressBar.completedStages >= stage, () -> {
                this.config.progressBar.completedStages = this.config.progressBar.completedStages >= stage ? stage - 1 : stage;
            });
        }
        this.help(g, "Select a milestone; select a marked one to undo it.");
        this.button(g, "m7.moveOverlay", "Move overlay", this.rowX, this.settingsCursor, this.rowW, this.s(32.0f), () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new ProgressBarEditorScreen(this, this.config, this.save));
        });
        this.settingsCursor += this.s(42.0f);
        this.button(g, "m7.resetProgress", "Reset progress", this.rowX, this.settingsCursor, this.rowW, this.s(32.0f), () -> this.change(() -> {
            this.config.progressBar.completedStages = 0;
        }));
        this.settingsCursor += this.s(42.0f);
    }

    private void timerRow(class_332 g, int stage, int ignored) {
        Object value;
        String[] names = new String[]{"Overworld", "Nether", "End"};
        boolean running = ProgressTimers.isRunning(this.config, stage);
        long remaining = ProgressTimers.remainingMillis(this.config, stage);
        int y = this.settingsCursor;
        WorkspacePaint.text(g, this.field_22793, names[stage], this.rowX, y, -854792);
        WorkspacePaint.right(g, this.field_22793, ProgressTimers.formattedTime(this.config, stage), this.rowX + this.rowW, y, remaining == 0L ? -32374 : -5722438);
        y += this.s(24.0f);
        int x = this.rowX;
        int durationW = Math.min(this.s(116.0f), this.rowW * 38 / 100);
        int gap = this.s(8.0f);
        int actionW = (this.rowW - durationW - gap * 2) / 2;
        boolean focused = this.editingTimer == stage;
        this.surface(g, x, y, durationW, this.s(30.0f), this.s(7.0f), -14012874, 0.78f);
        UiPaint.outline(g, x, y, durationW, this.s(30.0f), this.s(7.0f), UiPaint.alpha(this.timerError == stage ? 16744842 : this.config.accentColor, focused ? 0.8 : 0.15));
        if (focused && this.replaceTimerDuration) {
            UiPaint.round(g, x + this.s(6.0f), y + this.s(4.0f), durationW - this.s(12.0f), this.s(21.0f), this.s(3.0f), UiPaint.alpha(this.config.accentColor, 0.25));
        }
        Object object = value = focused ? this.timerDurationDraft : CountdownDuration.format(this.config.progressBar.timers[stage].durationSeconds);
        if (focused && !this.replaceTimerDuration && System.currentTimeMillis() % 1000L < 500L) {
            value = (String)value + "|";
        }
        WorkspacePaint.text(g, this.field_22793, (String)value, x + this.s(8.0f), y + this.s(7.0f), -854792);
        this.hit("m7.timerDuration" + stage, x, y, durationW, this.s(30.0f), () -> {
            this.editingTimer = stage;
            this.timerDurationDraft = CountdownDuration.format(this.config.progressBar.timers[stage].durationSeconds);
            this.replaceTimerDuration = true;
            this.timerError = -1;
            this.keyboardFocus = "m7.timerDuration" + stage;
        });
        String action = running ? "Pause" : (remaining == 0L ? "Restart" : (remaining < (long)this.config.progressBar.timers[stage].durationSeconds * 1000L ? "Resume" : "Start"));
        this.button(g, "m7.timerStart" + stage, action, x + durationW + gap, y, actionW, this.s(30.0f), () -> this.change(() -> {
            if (ProgressTimers.isRunning(this.config, stage)) {
                ProgressTimers.pause(this.config, stage);
            } else {
                ProgressTimers.start(this.config, stage);
            }
        }));
        this.button(g, "m7.timerReset" + stage, "Reset", x + durationW + actionW + gap * 2, y, actionW, this.s(30.0f), () -> this.change(() -> ProgressTimers.reset(this.config, stage)));
        this.settingsCursor += this.s(74.0f);
    }

    private boolean commitTimerDuration() {
        if (this.editingTimer < 0) {
            return true;
        }
        OptionalInt duration = CountdownDuration.parse(this.timerDurationDraft);
        if (duration.isEmpty()) {
            this.timerError = this.editingTimer;
            return false;
        }
        int stage = this.editingTimer;
        int seconds = duration.getAsInt();
        this.cancelTimerDuration();
        this.timerError = -1;
        if (this.config.progressBar.timers[stage].durationSeconds != seconds) {
            this.change(() -> ProgressTimers.setDurationSeconds(this.config, stage, seconds));
        }
        return true;
    }

    private void cancelTimerDuration() {
        this.editingTimer = -1;
        this.timerDurationDraft = null;
        this.replaceTimerDuration = false;
    }

    private void basesFoundRow(class_332 g, int ignored) {
        Object shown;
        int y = this.settingsCursor;
        WorkspacePaint.text(g, this.field_22793, "Bases found", this.rowX, y, -854792);
        y += this.s(24.0f);
        int side = this.s(30.0f);
        int gap = this.s(8.0f);
        int valueX = this.rowX + side + gap;
        int valueW = this.rowW - 2 * (side + gap);
        for (int direction : new int[]{-1, 1}) {
            int x = direction < 0 ? this.rowX : this.rowX + this.rowW - side;
            this.button(g, "m7.basesFound" + (direction < 0 ? "Minus" : "Plus"), direction < 0 ? "-" : "+", x, y, side, side, () -> this.change(() -> {
                this.config.progressBar.basesFound = Math.clamp((long)(this.config.progressBar.basesFound + direction), 0, 999999);
            }));
        }
        boolean focused = this.basesFoundDraft != null;
        this.surface(g, valueX, y, valueW, side, this.s(7.0f), -14012874, 0.78f);
        if (focused) {
            UiPaint.outline(g, valueX, y, valueW, side, this.s(7.0f), UiPaint.alpha(this.config.accentColor, 0.85));
        }
        Object object = shown = focused ? this.basesFoundDraft : Integer.toString(this.config.progressBar.basesFound);
        if (focused && this.replaceBasesFound) {
            UiPaint.round(g, valueX + this.s(6.0f), y + this.s(4.0f), valueW - this.s(12.0f), this.s(21.0f), this.s(3.0f), UiPaint.alpha(this.config.accentColor, 0.25));
        }
        shown = this.ellipsize((String)shown, valueW - this.s(22.0f));
        if (focused && !this.replaceBasesFound && System.currentTimeMillis() % 1000L < 500L) {
            shown = (String)shown + "|";
        }
        WorkspacePaint.text(g, this.field_22793, (String)shown, valueX + this.s(10.0f), y + this.s(7.0f), -854792);
        this.hit("m7.basesFound", valueX, y, valueW, side, () -> {
            this.basesFoundDraft = Integer.toString(this.config.progressBar.basesFound);
            this.replaceBasesFound = true;
            this.keyboardFocus = "m7.basesFound";
        });
        this.settingsCursor += this.s(70.0f);
    }

    private int enteredBasesFound() {
        if (this.basesFoundDraft == null || this.basesFoundDraft.isEmpty()) {
            return 0;
        }
        return Math.clamp(Long.parseLong(this.basesFoundDraft), 0, 999999);
    }

    private void commitBasesFound() {
        if (this.basesFoundDraft == null) {
            return;
        }
        int next = this.enteredBasesFound();
        this.basesFoundDraft = null;
        this.replaceBasesFound = false;
        if (this.config.progressBar.basesFound != next) {
            this.change(() -> {
                this.config.progressBar.basesFound = next;
            });
        }
    }

    private void drawFlySettings(class_332 g, int ignored) {
        this.section(g, "Vanilla flight", 0);
        this.help(g, "Vanilla flight");
        this.section(g, "Your controls", 0);
        this.controlHint(g, "Move", this.keyName(this.field_22787.field_1690.field_1894) + " / " + this.keyName(this.field_22787.field_1690.field_1913) + " / " + this.keyName(this.field_22787.field_1690.field_1881) + " / " + this.keyName(this.field_22787.field_1690.field_1849), 0);
        this.controlHint(g, "Up / down", this.keyName(this.field_22787.field_1690.field_1903) + " / " + this.keyName(this.field_22787.field_1690.field_1832), 0);
        this.controlHint(g, "Sprint", this.keyName(this.field_22787.field_1690.field_1867), 0);
        this.help(g, "Server rules may restrict flight.");
    }

    private void drawFullbrightSettings(class_332 g, int ignored) {
        this.section(g, "Brightness", 0);
        this.controlHint(g, "Gamma", "1000", 0);
    }

    private void soundButton(class_332 g, String id, String label, Runnable action) {
        this.button(g, "m12." + id, label, this.rowX, this.settingsCursor, this.rowW, this.s(32.0f), action);
        this.settingsCursor += this.s(40.0f);
    }

    private void drawSoundDetectorSettings(class_332 g) {
        SoundDetectorSettings value = this.config.soundDetector;
        this.section(g, "Detection", 0);
        this.soundButton(g, "preset", "Preset: " + value.preset, () -> this.change(() -> {
            List<String> presets = SoundDetectorSettings.PRESETS;
            value.applyPreset(presets.get((presets.indexOf(value.preset) + 1) % presets.size()));
        }));
        this.slider(g, "range", "Received-event range", 0, () -> value.range, next -> {
            value.range = next;
        }, 0.0, 512.0, 1.0, " blocks");
        this.help(g, "Filters received events only. Villager sounds are normally nearby; block events can reach farther.");
        this.slider(g, "threshold", "Warning threshold", 0, () -> value.warningThreshold, next -> {
            value.warningThreshold = (int)next;
            value.criticalThreshold = Math.max(value.criticalThreshold, value.warningThreshold);
        }, 1.0, 100.0, 1.0, " points");
        if (value.warningThreshold < 100) {
            this.slider(g, "critical", "Critical threshold", 0, () -> value.criticalThreshold, next -> {
                value.criticalThreshold = (int)next;
            }, value.warningThreshold, 100.0, 1.0, " points");
        } else {
            this.help(g, "Critical threshold: 100 points.");
        }
        this.settingToggle(g, "playersOnly", "Require identified player", 0, () -> value.playersOnly, () -> {
            value.playersOnly = !value.playersOnly;
        });
        this.settingToggle(g, "self", "Filter own actions", 0, () -> value.suppressSelf, () -> {
            value.suppressSelf = !value.suppressSelf;
        });
        this.settingToggle(g, "probableSelf", "Filter probable own actions", 0, () -> value.suppressProbableSelf, () -> {
            value.suppressProbableSelf = !value.suppressProbableSelf;
        });
        this.settingToggle(g, "nonPlayers", "Filter known mobs", 0, () -> value.ignoreNonPlayers, () -> {
            value.ignoreNonPlayers = !value.ignoreNonPlayers;
        });
        this.settingToggle(g, "clientDerived", "Include client-derived sounds", 0, () -> value.includeClientDerived, () -> {
            value.includeClientDerived = !value.includeClientDerived;
        });
        this.help(g, "An unknown sound never receives a player name based on proximity.");
        this.section(g, "Sources", 0);
        for (String category : SoundDetectorSettings.CATEGORIES) {
            this.settingToggle(g, "source." + category, SoundSettingsScreen.label(category), 0, () -> value.categoryEnabled(category), () -> value.categories.put(category, !value.categoryEnabled(category)));
        }
        this.section(g, "Warning delivery", 0);
        this.settingToggle(g, "popup", "Warning cards", 0, () -> value.popup, () -> {
            value.popup = !value.popup;
        });
        this.settingToggle(g, "chime", "Local warning chime", 0, () -> value.chime, () -> {
            value.chime = !value.chime;
        });
        this.settingToggle(g, "chat", "Chat notices", 0, () -> value.chat, () -> {
            value.chat = !value.chat;
        });
        this.settingToggle(g, "markers", "World markers", 0, () -> value.worldMarkers, () -> {
            value.worldMarkers = !value.worldMarkers;
        });
        this.slider(g, "duration", "Card duration", 0, () -> value.durationSeconds, next -> {
            value.durationSeconds = next;
        }, 1.0, 60.0, 1.0, " sec");
        this.slider(g, "maxCards", "Visible cards", 0, () -> value.maxCards, next -> {
            value.maxCards = (int)next;
        }, 1.0, 5.0, 1.0, "");
        this.slider(g, "cooldown", "Source cooldown", 0, () -> value.cooldownSeconds, next -> {
            value.cooldownSeconds = next;
        }, 0.1, 60.0, 0.1, " sec");
        this.settingToggle(g, "menus", "Show while in menus", 0, () -> value.showInMenus, () -> {
            value.showInMenus = !value.showInMenus;
        });
        this.settingToggle(g, "respectHud", "Respect global HUD toggle", 0, () -> value.respectHud, () -> {
            value.respectHud = !value.respectHud;
        });
        this.section(g, "Preview and appearance", 0);
        this.soundButton(g, "previewWarning", "Preview warning / move alert", () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new SoundAlertEditorScreen(this, this.config, this.save, false));
        });
        this.soundButton(g, "previewCritical", "Preview critical alert", () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new SoundAlertEditorScreen(this, this.config, this.save, true));
        });
        this.slider(g, "scale", "Card scale", 0, () -> value.scale, next -> {
            value.scale = next;
        }, 0.5, 2.0, 0.05, "%");
        this.slider(g, "opacity", "Background opacity", 0, () -> value.opacity, next -> {
            value.opacity = next;
        }, 0.05, 1.0, 0.01, "%");
        this.colorRow(g, "Warning accent", 0, () -> value.warningColor, next -> {
            value.warningColor = next;
        });
        this.colorRow(g, "Critical accent", 0, () -> value.criticalColor, next -> {
            value.criticalColor = next;
        });
        this.colorRow(g, "Card top", 0, () -> value.topColor, next -> {
            value.topColor = next;
        });
        this.colorRow(g, "Card bottom", 0, () -> value.bottomColor, next -> {
            value.bottomColor = next;
        });
        this.slider(g, "volume", "Chime volume", 0, () -> value.volume, next -> {
            value.volume = next;
        }, 0.0, 1.0, 0.01, "%");
        this.soundButton(g, "allSettings", "All appearance, audio and behavior controls", () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new SoundSettingsScreen(this, this.config, this.save));
        });
        this.section(g, "Rules, history and profiles", 0);
        this.soundButton(g, "rules", "Custom rules / expected areas", () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new SoundRulesScreen(this, this.config, this.save));
        });
        this.soundButton(g, "history", "Activity history and evidence", () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new SoundHistoryScreen(this, this.config));
        });
        this.soundButton(g, "mute", "Mute notifications for 60 seconds", () -> {
            SoundDetectorController controller = SoundDetectorController.get();
            if (controller != null) {
                controller.mute(60.0);
                this.soundStatus = "Notifications muted for 60 seconds. Observation continues.";
            }
        });
        this.soundButton(g, "saveProfile", "Save current server profile", () -> {
            SoundDetectorController controller = SoundDetectorController.get();
            if (controller != null) {
                controller.saveProfile();
                this.save.run();
                this.soundStatus = "Saved current server preferences.";
            }
        });
        this.soundButton(g, "loadProfile", "Load current server profile", () -> {
            SoundDetectorController controller = SoundDetectorController.get();
            if (controller != null) {
                boolean loaded = controller.loadProfile();
                this.save.run();
                this.soundStatus = loaded ? "Loaded this server's saved preferences." : "No saved preferences for this server.";
            }
        });
        this.section(g, "Diagnostics", 0);
        this.soundButton(g, "exportCatalog", "Export full block / sound coverage", () -> {
            SoundDetectorController controller = SoundDetectorController.get();
            if (controller != null) {
                try {
                    this.soundStatus = "Exported " + String.valueOf(controller.exportCatalog().getFileName());
                }
                catch (Exception e) {
                    this.soundStatus = "Export failed: " + e.getMessage();
                }
            }
        });
        this.soundButton(g, "advanced", "Advanced preferences / import / export", () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new SoundSettingsJsonScreen(this, this.config, this.save));
        });
        this.help(g, this.soundStatus);
    }

    private void drawStaffDetectorSettings(class_332 g) {
        StaffDetectorSettings value = this.config.staffDetector;
        this.section(g, "Staff identity", 0);
        this.button(g, "m14.roster", "Staff list / evidence", this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new StaffRosterScreen(this, this.config, this.save));
        });
        this.settingsCursor += this.s(44.0f);
        this.help(g, "Add usernames or UUIDs for the current server. Usernames bind to UUIDs when observed.");
        this.section(g, "Observations", 0);
        this.settingToggle(g, "spectatorAlerts", "Spectator alerts", 0, () -> value.spectatorAlerts, () -> {
            value.spectatorAlerts = !value.spectatorAlerts;
        });
        this.settingToggle(g, "vanishAlerts", "Vanish / tab alerts", 0, () -> value.vanishAlerts, () -> {
            value.vanishAlerts = !value.vanishAlerts;
        });
        this.help(g, "Alerts when known staff are hidden from tab. Recent spectator reports survive removal for the hint lifetime. Fully filtered vanish can leave no signal.");
        this.settingToggle(g, "invisibilityAlerts", "Invisible nearby alerts", 0, () -> value.invisibilityAlerts, () -> {
            value.invisibilityAlerts = !value.invisibilityAlerts;
        });
        this.slider(g, "nearbyRange", "Nearby range", 0, () -> value.nearbyRange, next -> {
            value.nearbyRange = (int)next;
        }, 8.0, 256.0, 1.0, " blocks");
        this.settingToggle(g, "completionChecks", "Check /msg completions", 0, () -> value.completionChecks, () -> {
            value.completionChecks = !value.completionChecks;
        });
        this.help(g, "Sends completion requests only. Repeated tab discrepancies suggest possible hidden presence. Suggestions can be filtered or stale.");
        if (value.completionChecks) {
            this.slider(g, "completionIntervalSeconds", "Check interval", 0, () -> value.completionIntervalSeconds, next -> {
                value.completionIntervalSeconds = (int)next;
            }, 6.0, 120.0, 1.0, "s");
            this.slider(g, "requiredSamples", "Matching samples", 0, () -> value.requiredSamples, next -> {
                value.requiredSamples = (int)next;
            }, 2.0, 10.0, 1.0, "");
        }
        this.settingToggle(g, "rosterAlerts", "Roster removal alerts", 0, () -> value.rosterAlerts, () -> {
            value.rosterAlerts = !value.rosterAlerts;
        });
        this.help(g, "Removal hints wait 8 seconds. Logouts, transfers and vanish remain indistinguishable.");
        this.section(g, "Display", 0);
        this.settingToggle(g, "showHud", "Presence HUD", 0, () -> value.showHud, () -> {
            value.showHud = !value.showHud;
        });
        this.settingToggle(g, "chatAlerts", "Chat alerts", 0, () -> value.chatAlerts, () -> {
            value.chatAlerts = !value.chatAlerts;
        });
        this.slider(g, "maxHudRows", "HUD staff rows", 0, () -> value.maxHudRows, next -> {
            value.maxHudRows = (int)next;
        }, 1.0, 8.0, 1.0, "");
        this.slider(g, "evidenceSeconds", "Hint lifetime", 0, () -> value.evidenceSeconds, next -> {
            value.evidenceSeconds = (int)next;
        }, 10.0, 180.0, 1.0, "s");
        this.slider(g, "alertCooldownSeconds", "Alert cooldown", 0, () -> value.alertCooldownSeconds, next -> {
            value.alertCooldownSeconds = (int)next;
        }, 10.0, 300.0, 1.0, "s");
        StaffDetectorController controller = StaffDetectorController.get();
        this.help(g, controller != null && controller.uses(this.config) ? controller.status() : "Hidden presence is unknown. No signal proves someone is watching you.");
        if (controller != null && controller.uses(this.config)) {
            this.help(g, controller.diagnostics());
            this.help(g, controller.queryStatus());
            this.button(g, "m14.diagnostics", "Copy detection diagnostics", this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.field_22787.field_1774.method_1455(controller.status() + "\n" + controller.diagnostics() + "\n" + controller.queryStatus()));
            this.settingsCursor += this.s(44.0f);
        }
    }

    private void drawBlockEspSettings(class_332 g) {
        BlockEspSettings value = this.config.blockEsp;
        this.section(g, "World seed", 0);
        this.button(g, "m13.seed", "Edit world seed", this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> {
            this.flush();
            this.field_22787.method_1507((class_437)new BlockEspSeedScreen(this, this.config, this.save));
        });
        this.settingsCursor += this.s(44.0f);
        this.help(g, value.seed + " | Vanilla Java 1.21.11");
        this.section(g, "Targets", 0);
        this.settingToggle(g, "emerald", "Deepslate emerald", 0, () -> value.emerald, () -> {
            value.emerald = !value.emerald;
        });
        this.colorRow(g, "Emerald color", 0, () -> value.emeraldColor, next -> {
            value.emeraldColor = next;
        });
        this.settingToggle(g, "coal", "Deepslate coal", 0, () -> value.coal, () -> {
            value.coal = !value.coal;
        });
        this.colorRow(g, "Coal color", 0, () -> value.coalColor, next -> {
            value.coalColor = next;
        });
        this.section(g, "Display", 0);
        this.slider(g, "radius", "Prediction radius", 0, () -> value.radius, next -> {
            value.radius = (int)next;
        }, 1.0, 8.0, 1.0, " chunks");
        this.slider(g, "opacity", "Opacity", 0, () -> value.opacity, next -> {
            value.opacity = (int)next;
        }, 0.0, 255.0, 1.0, "");
        this.settingToggle(g, "tracers", "Tracers", 0, () -> value.tracers, () -> {
            value.tracers = !value.tracers;
        });
        this.settingToggle(g, "showHud", "Coordinates / distance HUD", 0, () -> value.showHud, () -> {
            value.showHud = !value.showHud;
        });
        this.section(g, "Predictions", 0);
        BlockEspController controller = BlockEspController.get();
        this.help(g, controller == null ? "Enable BlockESP in a world to predict ores." : controller.status());
        this.button(g, "m13.rescan", "Rescan predictions", this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> {
            BlockEspController current = BlockEspController.get();
            if (current != null) {
                current.rescan();
            }
        });
        this.settingsCursor += this.s(44.0f);
        this.help(g, "Predicts original ore positions in the Overworld. Match the version that generated the chunks. Ores may already be mined; larger radii take longer.");
    }

    private void drawPlayerEspSettings(class_332 g) {
        PlayerEspSettings value = this.config.playerEsp;
        this.slider(g, "range", "Range", 0, () -> value.range, next -> {
            value.range = (int)next;
        }, 16.0, 256.0, 1.0, " blocks");
        this.settingToggle(g, "throughWalls", "Through walls", 0, () -> value.throughWalls, () -> {
            value.throughWalls = !value.throughWalls;
        });
        this.colorRow(g, "Outline color", 0, () -> value.color, next -> {
            value.color = next;
        });
        this.slider(g, "opacity", "Opacity", 0, () -> value.opacity, next -> {
            value.opacity = (int)next;
        }, 0.0, 255.0, 1.0, "");
    }

    private void drawTimeChangerSettings(class_332 g) {
        TimeChangerSettings value = this.config.timeChanger;
        this.slider(g, "time", "Local time", () -> value.time, next -> {
            value.time = (int)next;
        }, 0.0, 23999.0, 1.0, DonutScreen::timeOfDayLabel);
        int gap = this.s(8.0f);
        int buttonWidth = (this.rowW - gap) / 2;
        int rightX = this.rowX + buttonWidth + gap;
        this.button(g, this.rowPrefix + "sunrise", "Sunrise", this.rowX, this.settingsCursor, buttonWidth, this.s(34.0f), () -> this.change(() -> {
            value.time = 0;
        }));
        this.button(g, this.rowPrefix + "noon", "Noon", rightX, this.settingsCursor, buttonWidth, this.s(34.0f), () -> this.change(() -> {
            value.time = 6000;
        }));
        this.settingsCursor += this.s(40.0f);
        this.button(g, this.rowPrefix + "sunset", "Sunset", this.rowX, this.settingsCursor, buttonWidth, this.s(34.0f), () -> this.change(() -> {
            value.time = 12000;
        }));
        this.button(g, this.rowPrefix + "midnight", "Midnight", rightX, this.settingsCursor, buttonWidth, this.s(34.0f), () -> this.change(() -> {
            value.time = 18000;
        }));
        this.settingsCursor += this.s(40.0f);
    }

    private static String timeOfDayLabel(double ticks) {
        int minuteOfDay = ((int)ticks * 1440 / 24000 + 360) % 1440;
        return String.format(Locale.ROOT, "%02d:%02d", minuteOfDay / 60, minuteOfDay % 60);
    }

    private void drawLightDebugSettings(class_332 g) {
        LightDebugSettings value = this.config.lightDebug;
        this.section(g, "Underground light", 0);
        this.slider(g, "radius", "Render radius", 0, () -> value.radius, next -> {
            value.radius = (int)next;
        }, 1.0, 16.0, 1.0, " chunks");
        this.slider(g, "minLight", "Minimum light", 0, () -> value.minLight, next -> {
            value.minLight = (int)next;
        }, 1.0, 15.0, 1.0, "");
        this.settingToggle(g, "denoise", "Denoise", 0, () -> value.denoise, () -> {
            value.denoise = !value.denoise;
        });
        this.colorRow(g, "Highlight color", 0, () -> value.color & 0xFFFFFF, next -> {
            value.color = value.color & 0xFF000000 | next & 0xFFFFFF;
        });
        this.slider(g, "opacity", "Opacity", 0, () -> value.color >>> 24, next -> {
            value.color = (int)next << 24 | value.color & 0xFFFFFF;
        }, 0.0, 255.0, 1.0, "");
        this.help(g, "Spectre Light Debug: block light below Y 0, brighter than skylight. Denoise removes weak isolated light fields.");
    }

    private void drawAmethystSettings(class_332 g) {
        AmethystSettings value = this.config.amethyst;
        this.section(g, "Amethyst detection", 0);
        int y = this.settingsCursor;
        int x = this.rowX + this.s(88.0f);
        int w = this.rowW - this.s(88.0f);
        WorkspacePaint.text(g, this.field_22793, "Method", this.rowX, y + this.s(10.0f), -854792);
        this.button(g, "m10.method", value.method + "  v", x, y, w, this.s(34.0f), () -> {
            this.scannerMethodMenu = !this.scannerMethodMenu;
            this.modeX = x;
            this.modeY = y + this.s(38.0f);
            this.modeW = w;
        });
        this.settingsCursor += this.s(44.0f);
        if (value.method.equals("ANBS+ Scan")) {
            this.slider(g, "minCells", "Min Cells", 0, () -> value.minCells, next -> {
                value.minCells = (int)next;
            }, 1.0, 100.0, 1.0, "");
        }
        this.settingToggle(g, "tracer", "Tracer", 0, () -> value.tracer, () -> {
            value.tracer = !value.tracer;
        });
        this.help(g, value.method.equals("Bypass") ? "Uses received chunk palettes to mark possible hidden geodes." : (value.method.equals("Light") ? "Looks for hidden-bud lighting beside amethyst blocks." : "Finds the ANBS+ block-light signature in loaded chunks."));
    }

    private void drawChunkFinderSettings(class_332 g, int ignored) {
        ChunkFinderSettings s = this.config.chunkFinder;
        this.section(g, "Detection", 0);
        int y = this.settingsCursor;
        int x = this.rowX + this.s(88.0f);
        int w = this.rowW - this.s(88.0f);
        WorkspacePaint.text(g, this.field_22793, "Method", this.rowX, y + this.s(10.0f), -854792);
        this.button(g, "m4.method", s.method + "  v", x, y, w, this.s(34.0f), () -> {
            this.scannerMethodMenu = !this.scannerMethodMenu;
            this.modeX = x;
            this.modeY = y + this.s(38.0f);
            this.modeW = w;
        });
        this.settingsCursor += this.s(44.0f);
        if (!s.method.equals("Activity clues")) {
            this.slider(g, "simulationDistance", "Simulation distance", 0, () -> s.simulationDistance, value -> {
                s.simulationDistance = (int)value;
            }, 2.0, 16.0, 1.0, " chunks");
            this.slider(g, "sensitivity", "Sensitivity", 0, () -> s.sensitivity, value -> {
                s.sensitivity = (int)value;
            }, 1.0, 20.0, 1.0, "");
            this.help(g, "Minimum clue points. Lower values are more sensitive.");
        } else {
            this.slider(g, "clueThreshold", "Bee clue points", 0, () -> s.clueThreshold, value -> {
                s.clueThreshold = (int)value;
            }, 1.0, 8.0, 1.0, "");
        }
        this.slider(g, "objectRange", "Object / inspect range", 0, () -> s.objectRange, value -> {
            s.objectRange = (int)value;
        }, 16.0, 256.0, 16.0, " blocks");
        this.settingToggle(g, "inspectPanel", "Look-to-inspect panel", 0, () -> s.inspectPanel, () -> {
            s.inspectPanel = !s.inspectPanel;
        });
        this.section(g, "Discovery panel", 0);
        this.colorRow(g, "Panel top color", 0, () -> s.panelTopColor, value -> {
            s.panelTopColor = value;
        });
        this.colorRow(g, "Panel bottom color", 0, () -> s.panelBottomColor, value -> {
            s.panelBottomColor = value;
        });
        this.slider(g, "panelOpacity", "Panel opacity", 0, () -> s.panelOpacity, value -> {
            s.panelOpacity = value;
        }, 0.2, 1.0, 0.05, "%");
        this.section(g, "Object outlines", 0);
        this.slider(g, "alpha", "Outline opacity", 0, () -> s.alpha, value -> {
            s.alpha = (int)value;
        }, 0.0, 255.0, 1.0, "");
        this.section(g, "Growth and geodes", 0);
        this.settingToggle(g, "smartAdjustment", "Include short / immature growth", 0, () -> !s.smartAdjustment, () -> {
            s.smartAdjustment = !s.smartAdjustment;
        });
        this.slider(g, "kelpLength", "Minimum kelp length", 0, () -> s.kelpLength, value -> {
            s.kelpLength = (int)value;
        }, 2.0, 64.0, 1.0, "");
        this.slider(g, "vineLength", "Minimum vine length", 0, () -> s.vineLength, value -> {
            s.vineLength = (int)value;
        }, 2.0, 64.0, 1.0, "");
        this.slider(g, "caveVineLength", "Minimum cave vine length", 0, () -> s.caveVineLength, value -> {
            s.caveVineLength = (int)value;
        }, 2.0, 64.0, 1.0, "");
        this.slider(g, "bambooLength", "Minimum bamboo height", 0, () -> s.bambooLength, value -> {
            s.bambooLength = (int)value;
        }, 2.0, 32.0, 1.0, "");
        this.slider(g, "matureClusters", "Minimum mature crystals", 0, () -> s.matureClusters, value -> {
            s.matureClusters = (int)value;
        }, 2.0, 128.0, 1.0, "");
        this.slider(g, "maturePercent", "Minimum mature crystal %", 0, () -> s.maturePercent, value -> {
            s.maturePercent = (int)value;
        }, 10.0, 100.0, 5.0, "%");
        this.section(g, "Clue filters", 0);
        this.settingToggle(g, "kelp", "Kelp", 0, () -> s.kelp, () -> {
            s.kelp = !s.kelp;
        });
        this.settingToggle(g, "caveVines", "Cave vines", 0, () -> s.caveVines, () -> {
            s.caveVines = !s.caveVines;
        });
        this.settingToggle(g, "vines", "Vines", 0, () -> s.vines, () -> {
            s.vines = !s.vines;
        });
        this.settingToggle(g, "amethyst", "Amethyst", 0, () -> s.amethyst, () -> {
            s.amethyst = !s.amethyst;
        });
        this.settingToggle(g, "bamboo", "Bamboo", 0, () -> s.bamboo, () -> {
            s.bamboo = !s.bamboo;
        });
        this.settingToggle(g, "cocoa", "Cocoa", 0, () -> s.cocoa, () -> {
            s.cocoa = !s.cocoa;
        });
        this.settingToggle(g, "beeNest", "Bee nests / hives", 0, () -> s.beeNest, () -> {
            s.beeNest = !s.beeNest;
        });
        this.section(g, "Objects and colors", 0);
        for (SuspectObjects.Category category : SuspectObjects.Category.values()) {
            this.settingToggle(g, "objects-" + category.id(), category.label, 0, () -> s.categoryEnabled(category), () -> s.objects.put(category.id(), !s.categoryEnabled(category)));
            this.colorRow(g, category.label + " color", 0, () -> s.categoryColor(category), value -> s.objectColors.put(category.id(), value & 0xFFFFFF));
        }
        this.help(g, "Loaded objects and natural growth are clues, not proof of a base.");
    }

    private void drawAutoBuilderSettings(class_332 g, int ignored) {
        this.section(g, "Schematics", 0);
        this.help(g, ".litematic + .schem previews and automatic building");
        this.help(g, "Select a file, position it, then choose Start.");
        this.button(g, "openAutoBuilder", "Open AutoBuilder", this.rowX, this.settingsCursor, this.rowW, this.s(34.0f), () -> this.toggleEnabled(3));
        this.settingsCursor += this.s(44.0f);
        this.settingToggle(g, "spectreCreative", "Spectre Creative engine", 0, () -> this.config.autoBuilder.spectreCreative, () -> {
            this.config.autoBuilder.spectreCreative = !this.config.autoBuilder.spectreCreative;
        });
        this.help(g, "Spectre Creative is single-player only. Turn it off to use the existing Survival and multiplayer engine.");
        this.help(g, "Includes material and shulker plans, saved placements, world ghosts and walking navigation.");
    }

    private boolean canUseFreecam() {
        return this.field_22787.field_1687 != null && this.field_22787.field_1724 != null;
    }

    private void freecamToggle(class_332 g, String id, int x, int y) {
        if (!this.config.freecam.enabled && !this.canUseFreecam()) {
            UiPaint.round(g, x, y, 23, 12, 6, -12433835);
            UiPaint.round(g, x + 2, y + 2, 8, 8, 4, -6972499);
            return;
        }
        this.toggle(g, id, x, y, this.config.freecam.enabled, () -> this.toggleEnabled(2));
    }

    private void drawFreecamSettings(class_332 g, int ignored) {
        FreecamSettings value = this.config.freecam;
        this.section(g, "Movement", 0);
        this.slider(g, "freecamSpeed", "Camera speed", 0, () -> value.speed, v -> {
            value.speed = v;
        }, 0.1, 5.0, 0.1, " blocks/tick");
        this.slider(g, "freecamBoost", "Sprint boost", 0, () -> value.boostMultiplier, v -> {
            value.boostMultiplier = v;
        }, 1.0, 10.0, 0.1, "x");
        this.section(g, "Your controls", 0);
        this.controlHint(g, "Move", this.keyName(this.field_22787.field_1690.field_1894) + " / " + this.keyName(this.field_22787.field_1690.field_1913) + " / " + this.keyName(this.field_22787.field_1690.field_1881) + " / " + this.keyName(this.field_22787.field_1690.field_1849), 0);
        this.controlHint(g, "Up / down", this.keyName(this.field_22787.field_1690.field_1903) + " / " + this.keyName(this.field_22787.field_1690.field_1832), 0);
        this.controlHint(g, "Speed boost", this.keyName(this.field_22787.field_1690.field_1867), 0);
        this.controlHint(g, "Mine at player", "Hold left click", 0);
        this.controlHint(g, "Keep sneaking", "Hold sneak when enabling", 0);
        this.help(g, this.canUseFreecam() ? "Close this menu to fly. Disable to return." : "Join a world to enable Freecam.");
    }

    private String keyName(class_304 key) {
        return key.method_16007().getString();
    }

    private void keybindButton(class_332 g, String id, int index, int x, int y, int w, int h) {
        boolean hovered;
        class_304 mapping = ModuleKeybinds.mapping(index);
        if (mapping == null) {
            return;
        }
        boolean capturing = this.binding == index;
        w = Math.min(w, this.s(180.0f));
        boolean bl = hovered = this.inside(x, y, w, h) && (!this.collectingClip || this.mouseY >= (double)this.clipTop && this.mouseY < (double)this.clipBottom);
        if (hovered) {
            this.hoveredBinding = index;
        }
        boolean conflict = !this.conflicts(index).isEmpty();
        this.surface(g, x, y, w, h, this.s(7.0f), capturing ? UiPaint.alpha(this.config.accentColor, 0.55) : (hovered ? -13354683 : -14012874), 0.78f);
        String value = capturing ? "Press a key..." : (conflict ? "! " : "") + (mapping.method_1415() ? "None" : this.keyName(mapping));
        WorkspacePaint.text(g, this.field_22793, this.ellipsize(value, w - this.s(16.0f)), x + this.s(8.0f), y + this.s(7.0f), capturing ? -854792 : (conflict ? -14741 : -854792));
        this.hit(id, x, y, w, h, () -> {
            this.binding = index;
            this.dragging = null;
            this.searchFocused = false;
            this.keyboardFocus = null;
        });
    }

    private String conflicts(int index) {
        class_304 mapping = ModuleKeybinds.mapping(index);
        if (mapping == null || mapping.method_1415()) {
            return "";
        }
        ArrayList<String> names = new ArrayList<String>();
        for (class_304 other : this.field_22787.field_1690.field_1839) {
            if (other == mapping || !mapping.method_1435(other)) continue;
            names.add(class_2561.method_43471((String)other.method_1431()).getString());
        }
        return String.join((CharSequence)", ", names);
    }

    private void drawFooter(class_332 g) {
        Object message;
        WorkspacePaint.text(g, this.field_22793, "RHENIUM   /   YOUR WORKSPACE", 26, WorkspacePaint.centerY(this.H - 38, 38), -6972499);
        if (this.tab == 8) {
            return;
        }
        int active = 0;
        for (int index = 2; index < 22; ++index) {
            if (!this.enabled(index)) continue;
            ++active;
        }
        WorkspacePaint.text(g, this.field_22793, active + " modules active", this.W - 180, WorkspacePaint.centerY(this.H - 38, 38), -6972499);
        Object object = message = this.binding >= 0 ? "Press a key. Delete clears. ESC cancels." : "";
        if (this.hoveredBinding >= 0 && this.binding < 0) {
            String conflict = this.conflicts(this.hoveredBinding);
            Object object2 = message = conflict.isEmpty() ? "Click to assign a key or mouse button." : "Also used by: " + conflict;
        }
        if (!((String)message).isEmpty()) {
            WorkspacePaint.smallText(g, this.field_22793, this.ellipsize((String)message, this.W - 520), 310.0f, this.H - 23, -5722438);
        }
    }

    private String ellipsize(String value, int maxWidth) {
        if (WorkspacePaint.width(this.field_22793, value) <= maxWidth) {
            return value;
        }
        while (!value.isEmpty() && WorkspacePaint.width(this.field_22793, value + "...") > maxWidth) {
            value = this.removeLastCharacter(value);
        }
        return value + "...";
    }

    private void controlHint(class_332 g, String label, String keys, int ignored) {
        int y = this.settingsCursor;
        WorkspacePaint.text(g, this.field_22793, label, this.rowX, y + this.s(10.0f), -854792);
        int labelW = WorkspacePaint.width(this.field_22793, label);
        WorkspacePaint.right(g, this.field_22793, this.ellipsize(keys, Math.max(this.s(60.0f), this.rowW - labelW - this.s(16.0f))), this.rowX + this.rowW, y + this.s(10.0f), -5722438);
        this.settingsCursor += this.s(38.0f);
    }

    private void clampScroll() {
        int maxScroll = Math.max(0, this.contentHeight - (this.BOTTOM - this.TOP));
        this.scroll = Math.clamp(this.scroll, 0.0, (double)maxScroll);
        this.scrollTarget = Math.clamp(this.scrollTarget, 0.0, (double)maxScroll);
    }

    private void beginContent(class_332 g) {
        this.beginRegion(g, this.CX, this.TOP, this.CW, this.BOTTOM - this.TOP);
    }

    private Clip pushClip(class_332 g, int x, int y, int w, int h) {
        Clip previous = new Clip(this.clipLeft, this.clipRight, this.clipTop, this.clipBottom);
        this.clipLeft = Math.max(this.clipLeft, x);
        this.clipRight = Math.min(this.clipRight, x + w);
        this.clipTop = Math.max(this.clipTop, y);
        this.clipBottom = Math.min(this.clipBottom, y + h);
        g.method_44379(x, y, x + w, y + Math.max(0, h));
        return previous;
    }

    private void popClip(class_332 g, Clip previous) {
        g.method_44380();
        this.clipLeft = previous.left;
        this.clipRight = previous.right;
        this.clipTop = previous.top;
        this.clipBottom = previous.bottom;
    }

    private void endContent(class_332 g) {
        this.endRegion(g);
        this.scrollbar(g, "scrollbar", this.CX + this.CW + 1, this.TOP, this.BOTTOM - this.TOP, this.contentHeight, this.scroll, value -> {
            this.scroll = this.scrollTarget = value;
        });
    }

    private void section(class_332 g, String title, int ignored) {
        this.settingsCursor += this.s(16.0f);
        WorkspacePaint.smallText(g, this.field_22793, title, this.rowX, this.settingsCursor, -5722438);
        this.settingsCursor += this.s(17.0f);
    }

    private void group(class_332 g, String id, String title, int ignored, boolean open, Runnable action) {
        int y = this.settingsCursor;
        WorkspacePaint.smallText(g, this.field_22793, title, this.rowX, y + this.s(16.0f), -5722438);
        WorkspacePaint.text(g, this.field_22793, open ? "-" : "+", this.rowX + this.rowW - this.s(14.0f), y + this.s(12.0f), -5722438);
        this.hit(this.rowPrefix + id, this.rowX, y, this.rowW, this.s(40.0f), action);
        this.settingsCursor += this.s(40.0f);
    }

    private void slider(class_332 g, String id, String label, int ignored, DoubleSupplier getter, DoubleConsumer setter, double min, double max, double step, String unit) {
        this.slider(g, id, label, getter, setter, min, max, step, value -> unit.equals("%") ? Math.round(value * (double)(step < 1.0 ? 100 : 1)) + "%" : (step >= 1.0 ? Math.round(value) + unit : String.format(Locale.ROOT, "%.1f%s", value, unit)));
    }

    private void slider(class_332 g, String id, String label, DoubleSupplier getter, DoubleConsumer setter, double min, double max, double step, DoubleFunction<String> format) {
        int y = this.settingsCursor;
        double value = getter.getAsDouble();
        String display = format.apply(value);
        int pillW = WorkspacePaint.smallWidth(this.field_22793, display) + this.s(16.0f);
        int pillH = this.s(21.0f);
        WorkspacePaint.text(g, this.field_22793, this.ellipsize(label, this.rowW - pillW - this.s(8.0f)), this.rowX, y + this.s(10.0f), -854792);
        this.surface(g, this.rowX + this.rowW - pillW, y + this.s(7.0f), pillW, pillH, (float)pillH / 2.0f, -14012874, 0.78f);
        WorkspacePaint.smallText(g, this.field_22793, display, this.rowX + this.rowW - pillW + this.s(8.0f), y + this.s(11.0f), -5722438);
        int trackX = this.rowX + this.s(7.0f);
        int trackW = this.rowW - this.s(14.0f);
        int trackY = y + this.s(45.0f);
        double t = Math.clamp((value - min) / (max - min), 0.0, 1.0);
        boolean hovered = this.inside(this.rowX, y + this.s(36.0f), this.rowW, this.s(18.0f));
        float r = (hovered ? 8.0f : 6.5f) * this.fontScale;
        float knobX = (float)trackX + (float)((double)trackW * t);
        UiPaint.round(g, trackX, trackY - this.s(2.0f), trackW, this.s(4.0f), this.s(2.0f), -12959926);
        UiPaint.round(g, trackX, trackY - this.s(2.0f), Math.max(this.s(4.0f), (int)((double)trackW * t)), this.s(4.0f), this.s(2.0f), UiPaint.alpha(this.config.accentColor, 1.0));
        if (hovered) {
            UiPaint.round(g, knobX - r - (float)this.s(4.0f), (float)trackY - r - (float)this.s(4.0f), 2.0f * (r + (float)this.s(4.0f)), 2.0f * (r + (float)this.s(4.0f)), r + (float)this.s(4.0f), UiPaint.alpha(this.config.accentColor, 0.25));
        }
        UiPaint.round(g, knobX - r, (float)trackY - r, r * 2.0f, r * 2.0f, r, -657672);
        this.dragHit(this.rowPrefix + id, trackX, y + this.s(36.0f), trackW, this.s(18.0f), position -> {
            double next = (double)Math.round((min + Math.clamp(position, 0.0, 1.0) * (max - min)) / step) * step;
            setter.accept(Math.clamp(next, min, max));
            this.dirty = true;
        }, false, direction -> {
            setter.accept(Math.clamp(getter.getAsDouble() + (double)direction * step, min, max));
            this.dirty = true;
            this.flush();
        });
        this.settingsCursor += this.s(64.0f);
    }

    private void settingToggle(class_332 g, String id, String label, int ignored, BooleanSupplier value, Runnable action) {
        int y = this.settingsCursor;
        int x = this.rowX + this.rowW - this.s(40.0f);
        double hover = this.animate("settingHover" + this.rowPrefix + id, this.inside(this.rowX, y, this.rowW, this.s(46.0f)) ? 1.0 : 0.0);
        UiPaint.round(g, this.rowX - this.s(6.0f), y, this.rowW + this.s(12.0f), this.s(46.0f), this.s(6.0f), UiPaint.alpha(0xFFFFFF, 0.04 * hover));
        WorkspacePaint.text(g, this.field_22793, this.ellipsize(label, this.rowW - this.s(52.0f)), this.rowX, WorkspacePaint.centerY(y, this.s(46.0f)), -854792);
        double on = this.animate("settingToggle" + this.rowPrefix + id, value.getAsBoolean() ? 1.0 : 0.0);
        this.surface(g, x, y + this.s(12.0f), this.s(40.0f), this.s(22.0f), this.s(11.0f), UiPaint.blend(-12959926, this.config.accentColor, on), 0.62f);
        float knobX = (float)(x + this.s(11.0f)) + (float)on * (float)this.s(18.0f);
        float knobY = y + this.s(23.0f);
        float r = 8.5f * this.fontScale;
        UiPaint.round(g, knobX - r, knobY - r + this.fontScale, r * 2.0f, r * 2.0f, r, 0x30000000);
        UiPaint.round(g, knobX - r, knobY - r, r * 2.0f, r * 2.0f, r, -657672);
        this.hit(this.rowPrefix + id, this.rowX, y, this.rowW, this.s(46.0f), () -> this.change(action));
        UiPaint.line(g, this.rowX, y + this.s(46.0f) - 1, this.rowX + this.rowW, y + this.s(46.0f) - 1, 0xFFFFFFF);
        this.settingsCursor += this.s(46.0f);
    }

    private void toggle(class_332 g, String id, int x, int y, boolean on, Runnable action) {
        double position = this.animate("toggle" + id, on ? 1.0 : 0.0);
        UiPaint.round(g, x, y, 23, 12, 6, UiPaint.blend(-12433835, this.config.accentColor, position));
        UiPaint.round(g, (float)(x + 2) + (float)(11.0 * position), (float)(y + 2), 8.0f, 8.0f, 4.0f, UiPaint.blend(-6972499, -1, position));
        this.hit(id, x - 3, y - 4, 29, 20, action);
    }

    private void colorRow(class_332 g, String label, int ignored, IntSupplier getter, IntConsumer setter) {
        int y = this.settingsCursor;
        int x = this.rowX + this.rowW - this.s(44.0f);
        WorkspacePaint.text(g, this.field_22793, this.ellipsize(label, this.rowW - this.s(60.0f)), this.rowX, WorkspacePaint.centerY(y, this.s(46.0f)), -854792);
        UiPaint.round(g, x, y + this.s(11.0f), this.s(44.0f), this.s(24.0f), this.s(7.0f), UiPaint.alpha(getter.getAsInt(), 1.0));
        UiPaint.outline(g, x, y + this.s(11.0f), this.s(44.0f), this.s(24.0f), this.s(7.0f), UiPaint.alpha(0xFFFFFF, this.inside(x, y, this.s(44.0f), this.s(46.0f)) ? 0.4 : 0.15));
        this.hit(this.rowPrefix + "color" + label, x, y + this.s(11.0f), this.s(44.0f), this.s(24.0f), () -> {
            this.colorEditor = new ColorEditor(label, getter, setter);
            this.modalProgress = 0.0;
            this.keyboardFocus = null;
            this.scannerMethodMenu = false;
        });
        this.settingsCursor += this.s(46.0f);
    }

    private void drawAppearance(class_332 g) {
        int sampleColor;
        ClickGuiStyle style = this.config.clickGuiStyle;
        this.detailW = Math.round(Math.min(360.0f * this.fontScale, 0.43f * (float)this.W));
        this.detailX = this.W - this.detailW - 16;
        int previewW = this.W - this.detailW - 48;
        int panelH = this.H - 114;
        this.surface(g, 16.0f, 88.0f, previewW, panelH, 12.0f, -15722461, 0.9f);
        this.surface(g, this.detailX, 88.0f, this.detailW, panelH, this.s(22.0f), -15722461, 0.93f);
        UiPaint.outline(g, this.detailX, 88, this.detailW, panelH, this.s(22.0f), 0x12FFFFFF);
        int pad = this.s(20.0f);
        WorkspacePaint.title(g, this.field_22793, "Appearance", this.detailX + pad, 88 + pad, -854792);
        WorkspacePaint.smallText(g, this.field_22793, "Make the workspace yours.", this.detailX + pad, 88 + pad + this.s(34.0f), -5722438);
        String[] surfaces = new String[]{"Global", "Panels", "Cards", "Tab bar"};
        int segmentY = 88 + pad + this.s(65.0f);
        int segmentW = (this.detailW - pad * 2) / 4;
        for (int i = 0; i < surfaces.length; ++i) {
            int item = i;
            int sx = this.detailX + pad + segmentW * i;
            this.surface(g, sx, segmentY, segmentW - this.s(2.0f), this.s(32.0f), this.s(6.0f), this.appearanceSurface == i ? UiPaint.alpha(this.config.accentColor, 0.25) : -14012874, 0.78f);
            WorkspacePaint.smallText(g, this.field_22793, surfaces[i], (float)sx + (float)(segmentW - WorkspacePaint.smallWidth(this.field_22793, surfaces[i])) / 2.0f, segmentY + this.s(10.0f), -854792);
            this.hit("surface" + i, sx, segmentY, segmentW, this.s(32.0f), () -> {
                this.appearanceSurface = item;
                this.detailScrollTarget = 0.0;
                this.detailScroll = 0.0;
            });
        }
        int sampleW = Math.min(this.s(440.0f), previewW - this.s(48.0f));
        int sampleH = this.s(this.appearanceSurface == 3 ? 92.0f : 250.0f);
        int sampleX = 16 + (previewW - sampleW) / 2;
        int sampleY = 88 + (panelH - sampleH) / 2;
        int n = this.appearanceSurface == 1 ? style.panelsColor : (sampleColor = this.appearanceSurface == 3 ? style.tabBarColor : style.cardsColor);
        double sampleOpacity = this.appearanceSurface == 1 ? style.panelsOpacity : (this.appearanceSurface == 3 ? style.tabBarOpacity : style.cardsOpacity);
        UiPaint.shadow(g, sampleX, sampleY, sampleW, sampleH, this.s((float)style.rounding), 0x70000000);
        this.surface(g, sampleX, sampleY, sampleW, sampleH, this.s((float)style.rounding), UiPaint.alpha(sampleColor, sampleOpacity), 0.88f);
        UiPaint.outline(g, sampleX, sampleY, sampleW, sampleH, this.s((float)style.rounding), 0x26FFFFFF);
        WorkspacePaint.text(g, this.field_22793, this.appearanceSurface == 3 ? "Modules     HUD     Appearance" : "Module preview", sampleX + this.s(20.0f), sampleY + this.s(20.0f), -854792);
        if (this.appearanceSurface != 3) {
            WorkspacePaint.text(g, this.field_22793, "A live preview of your theme", sampleX + this.s(20.0f), sampleY + this.s(52.0f), -5722438);
            UiPaint.round(g, sampleX + this.s(12.0f), sampleY + this.s(90.0f), sampleW - this.s(24.0f), this.s(34.0f), this.s(7.0f), UiPaint.alpha(this.config.accentColor, 0.14));
            WorkspacePaint.text(g, this.field_22793, "Selected module", sampleX + this.s(22.0f), sampleY + this.s(99.0f), -854792);
            WorkspacePaint.text(g, this.field_22793, "Inactive module", sampleX + this.s(22.0f), sampleY + this.s(146.0f), -5722438);
            UiPaint.round(g, sampleX + this.s(22.0f), sampleY + sampleH - this.s(37.0f), sampleW - this.s(44.0f), this.s(3.0f), this.s(2.0f), -14012874);
            UiPaint.round(g, (float)(sampleX + this.s(22.0f)), (float)(sampleY + sampleH - this.s(37.0f)), (float)(sampleW - this.s(44.0f)) * 0.6f, (float)this.s(3.0f), (float)this.s(2.0f), UiPaint.alpha(this.config.accentColor, 1.0));
            UiPaint.round(g, (float)(sampleX + this.s(22.0f)) + (float)(sampleW - this.s(44.0f)) * 0.6f - (float)this.s(5.0f), (float)(sampleY + sampleH - this.s(41.0f)), (float)this.s(10.0f), (float)this.s(10.0f), (float)this.s(5.0f), -854792);
        }
        WorkspacePaint.smallText(g, this.field_22793, "LIVE PREVIEW", 16 + this.s(24.0f), 88 + this.s(24.0f), -5722438);
        this.detailTop = segmentY + this.s(46.0f);
        this.detailBottom = 88 + panelH - pad;
        this.clampDetailScroll();
        this.beginRegion(g, this.detailX + pad - 2, this.detailTop, this.detailW - pad * 2 + 4, this.detailBottom - this.detailTop);
        this.rowX = this.detailX + pad;
        this.rowW = this.detailW - pad * 2;
        this.rowPrefix = "";
        this.settingsCursor = this.detailTop - (int)this.detailScroll;
        if (this.appearanceSurface == 0) {
            this.section(g, "Presets", 0);
            int[] accents = new int[]{5692619, 7907583, 12294903, 15961000, 16429959, 13360214};
            int stride = Math.min(this.s(40.0f), this.rowW / accents.length);
            for (int i = 0; i < accents.length; ++i) {
                int accent = accents[i];
                int px = this.rowX + i * stride;
                UiPaint.round(g, px + this.s(3.0f), this.settingsCursor + this.s(3.0f), this.s(22.0f), this.s(22.0f), this.s(11.0f), UiPaint.alpha(accent, 1.0));
                if (this.config.accentColor == accent) {
                    UiPaint.outline(g, px, this.settingsCursor, this.s(28.0f), this.s(28.0f), this.s(14.0f), -854792);
                }
                this.hit("preset" + i, px, this.settingsCursor, this.s(28.0f), this.s(28.0f), () -> this.change(() -> {
                    this.config.accentColor = accent;
                }));
            }
            this.settingsCursor += this.s(38.0f);
            this.section(g, "Colors", 0);
            this.colorRow(g, "Accent color", 0, () -> this.config.accentColor, value -> {
                this.config.accentColor = value;
            });
            this.section(g, "Layout", 0);
            this.slider(g, "rounding", "Corner radius", 0, () -> style.rounding, value -> {
                style.rounding = value;
            }, 0.0, 16.0, 1.0, "");
            this.slider(g, "backgroundDim", "Background dim", 0, () -> style.backgroundDim, value -> {
                style.backgroundDim = value;
            }, 0.0, 0.8, 0.05, "%");
            this.section(g, "Interface", 0);
            this.settingToggle(g, "liquidGlass", "Frosted liquid glass", 0, () -> style.liquidGlass, () -> {
                style.liquidGlass = !style.liquidGlass;
            });
            this.slider(g, "uiScale", "UI scale", 0, () -> style.scale, value -> {
                style.scale = value;
            }, 0.75, 1.5, 0.05, "%");
            this.slider(g, "animationSpeed", "Animation speed", 0, () -> style.animationSpeed, value -> {
                style.animationSpeed = value;
            }, 0.0, 2.0, 0.1, "x");
            this.settingToggle(g, "particles", "Ambient particles", 0, () -> this.config.clickGuiParticles, () -> {
                this.config.clickGuiParticles = !this.config.clickGuiParticles;
            });
        } else {
            this.section(g, surfaces[this.appearanceSurface], 0);
            this.colorRow(g, "Color", 0, () -> this.appearanceSurface == 1 ? style.panelsColor : (this.appearanceSurface == 2 ? style.cardsColor : style.tabBarColor), value -> {
                if (this.appearanceSurface == 1) {
                    style.panelsColor = value;
                } else if (this.appearanceSurface == 2) {
                    style.cardsColor = value;
                } else {
                    style.tabBarColor = value;
                }
            });
            this.slider(g, "surfaceOpacity", "Opacity", 0, () -> this.appearanceSurface == 1 ? style.panelsOpacity : (this.appearanceSurface == 2 ? style.cardsOpacity : style.tabBarOpacity), value -> {
                if (this.appearanceSurface == 1) {
                    style.panelsOpacity = value;
                } else if (this.appearanceSurface == 2) {
                    style.cardsOpacity = value;
                } else {
                    style.tabBarOpacity = value;
                }
            }, 0.2, 1.0, 0.05, "%");
        }
        this.detailContentHeight = this.settingsCursor + this.s(20.0f) - this.detailTop + (int)this.detailScroll;
        this.endRegion(g);
        this.clampDetailScroll();
        this.drawDetailScrollbar(g);
    }

    private void drawColorEditor(class_332 g) {
        this.hits.clear();
        UiPaint.round(g, 0.0f, 0.0f, (float)this.W, (float)this.H, this.corner(18.0f), -1340994295);
        int w = 318;
        int h = 252;
        int x = (this.W - w) / 2;
        int y = (this.H - h) / 2;
        UiPaint.shadow(g, x, y, w, h, 14, 0x70000000);
        this.surface(g, x, y, w, h, 14.0f, -15722461, 1.0f);
        UiPaint.outline(g, x, y, w, h, 14, this.chromeBorder());
        WorkspacePaint.strong(g, this.field_22793, this.colorEditor.title, x + 18, y + 17, -1578254);
        WorkspacePaint.text(g, this.field_22793, "Choose a color", x + 18, y + 35, -3881005);
        UiPaint.round(g, x + w - 53, y + 16, 33, 33, 8, UiPaint.alpha(this.colorEditor.getter.getAsInt(), 1.0));
        for (int i = 0; i < PALETTE.length; ++i) {
            int px = x + 18 + i * 24;
            int color = PALETTE[i];
            UiPaint.round(g, px, y + 61, 18, 18, 5, UiPaint.alpha(color, 1.0));
            if (this.colorEditor.getter.getAsInt() == color) {
                UiPaint.outline(g, px - 2, y + 59, 22, 22, 6, -1578254);
            }
            this.hit("swatch" + i, px - 2, y + 59, 22, 22, () -> {
                this.colorEditor.set(color);
                this.flush();
            });
        }
        this.colorChannel(g, "Red", 16, -952186, x, y + 99);
        this.colorChannel(g, "Green", 8, -8069965, x, y + 133);
        this.colorChannel(g, "Blue", 0, -8278273, x, y + 167);
        this.surface(g, x + 18, y + 210, 141.0f, 27.0f, 6.0f, this.colorEditor.hexFocused ? -12433835 : -14342093, 0.8f);
        String value = "#" + this.colorEditor.hex + (this.colorEditor.hexFocused && System.currentTimeMillis() % 1000L < 500L ? "|" : "");
        WorkspacePaint.text(g, this.field_22793, value, x + 29, y + 220, this.colorEditor.hex.length() == 6 ? -1578254 : -14741);
        this.hit("hex", x + 18, y + 210, 141, 27, () -> {
            this.colorEditor.hexFocused = true;
            this.colorEditor.replaceHex = true;
        });
        this.surface(g, x + w - 111, y + 210, 93.0f, 27.0f, 6.0f, UiPaint.alpha(this.config.accentColor, 1.0), 0.62f);
        int accent = this.config.accentColor;
        int ink = this.config.clickGuiStyle.liquidGlass ? -1578254 : ((double)(accent >> 16 & 0xFF) * 0.2126 + (double)(accent >> 8 & 0xFF) * 0.7152 + (double)(accent & 0xFF) * 0.0722 > 150.0 ? -15131868 : -1578254);
        WorkspacePaint.text(g, this.field_22793, "Done", x + w - 80, y + 220, ink);
        this.hit("colorDone", x + w - 111, y + 210, 93, 27, this::closeColor);
    }

    private void colorChannel(class_332 g, String label, int shift, int tint, int x, int y) {
        int value = this.colorEditor.getter.getAsInt() >> shift & 0xFF;
        WorkspacePaint.text(g, this.field_22793, label, x + 18, y, tint);
        WorkspacePaint.right(g, this.field_22793, Integer.toString(value), x + 298, y, -3881005);
        int sx = x + 76;
        int sw = 181;
        UiPaint.round(g, sx, y + 3, sw, 4, 2, -12433835);
        UiPaint.round(g, sx, y + 3, Math.max(4, (int)((double)(sw * value) / 255.0)), 4, 2, tint);
        UiPaint.round(g, sx + (int)((double)(sw * value) / 255.0) - 4, y, 9, 10, 4, -1578254);
        this.dragHit("rgb" + shift, sx, y - 5, sw, 20, t -> {
            int channel = (int)Math.round(Math.clamp(t, 0.0, 1.0) * 255.0);
            int next = this.colorEditor.getter.getAsInt() & ~(255 << shift) | channel << shift;
            this.colorEditor.set(next);
        }, false, direction -> {
            int channel = Math.clamp((long)((this.colorEditor.getter.getAsInt() >> shift & 0xFF) + direction), 0, 255);
            this.colorEditor.set(this.colorEditor.getter.getAsInt() & ~(255 << shift) | channel << shift);
            this.flush();
        });
    }

    private void closeColor() {
        this.colorEditor = null;
        this.dragging = null;
        this.keyboardFocus = null;
        this.flush();
    }

    private String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    private double ease(double current, double target, double speed) {
        if (this.config.clickGuiStyle.animationSpeed == 0.0) {
            return target;
        }
        double result = current + (target - current) * (1.0 - Math.exp(-speed * this.frameSeconds * this.config.clickGuiStyle.animationSpeed));
        return Math.abs(result - target) < 0.001 ? target : result;
    }

    private double advance(double value, boolean showing, double duration) {
        if (this.config.clickGuiStyle.animationSpeed == 0.0) {
            return showing ? 1.0 : 0.0;
        }
        return Math.clamp(value + (double)(showing ? 1 : -1) * this.frameSeconds * this.config.clickGuiStyle.animationSpeed / duration, 0.0, 1.0);
    }

    private static double smooth(double value) {
        return value * value * (3.0 - 2.0 * value);
    }

    private double animate(String id, double target) {
        double result = this.ease(this.animations.getOrDefault(id, target), target, 16.0);
        this.animations.put(id, result);
        return result;
    }

    private boolean inside(int x, int y, int w, int h) {
        return this.mouseX >= (double)x && this.mouseX < (double)(x + w) && this.mouseY >= (double)y && this.mouseY < (double)(y + h);
    }

    private void hit(String id, int x, int y, int w, int h, Runnable action) {
        this.hit(id, x, y, w, h, action, null);
    }

    private void hit(String id, int x, int y, int w, int h, Runnable action, Runnable secondary) {
        int right;
        if (!this.contentInteractive || this.closing) {
            return;
        }
        int top = this.collectingClip ? Math.max(y, this.clipTop) : y;
        int bottom = this.collectingClip ? Math.min(y + h, this.clipBottom) : y + h;
        int left = this.collectingClip ? Math.max(x, this.clipLeft) : x;
        int n = right = this.collectingClip ? Math.min(x + w, this.clipRight) : x + w;
        if (top >= bottom || left >= right) {
            return;
        }
        this.hits.add(new Hit(id, left, top, right - left, bottom - top, action, secondary, null, false, null));
    }

    private void dragHit(String id, int x, int y, int w, int h, DoubleConsumer action, boolean vertical) {
        this.dragHit(id, x, y, w, h, action, vertical, null);
    }

    private void dragHit(String id, int x, int y, int w, int h, DoubleConsumer action, boolean vertical, IntConsumer nudge) {
        int right;
        if (!this.contentInteractive || this.closing) {
            return;
        }
        int top = this.collectingClip ? Math.max(y, this.clipTop) : y;
        int bottom = this.collectingClip ? Math.min(y + h, this.clipBottom) : y + h;
        int left = this.collectingClip ? Math.max(x, this.clipLeft) : x;
        int n = right = this.collectingClip ? Math.min(x + w, this.clipRight) : x + w;
        if (top >= bottom || left >= right) {
            return;
        }
        this.hits.add(new Hit(id, left, top, right - left, bottom - top, null, null, action, vertical, nudge));
    }

    public boolean method_25402(class_11909 event, boolean doubled) {
        boolean rightClick;
        if (this.closing) {
            return true;
        }
        if (this.binding >= 0) {
            ModuleKeybinds.setKey(this.field_22787, this.binding, class_3675.class_307.field_1672.method_1447(event.method_74245()));
            this.binding = -1;
            return true;
        }
        boolean bl = rightClick = event.method_74245() == 1;
        if (event.method_74245() != 0 && !rightClick) {
            return false;
        }
        this.commitBasesFound();
        if (!this.commitTimerDuration()) {
            this.cancelTimerDuration();
        }
        double x = (event.comp_4798() - (double)this.originX) / (double)this.scale;
        double y = (event.comp_4799() - (double)this.originY) / (double)this.scale;
        this.keyboardFocus = null;
        this.searchFocused = false;
        if (this.colorEditor != null) {
            this.colorEditor.hexFocused = false;
        }
        if (this.tab == 8 && this.profiles.mouseClicked(x, y, event, doubled)) {
            return true;
        }
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            Hit h = this.hits.get(i);
            if (!h.contains(x, y)) continue;
            if (rightClick) {
                if (h.secondary == null) continue;
                h.secondary.run();
            } else if (h.drag != null) {
                this.dragging = h;
                h.move(x, y);
            } else {
                h.action.run();
            }
            return true;
        }
        this.scannerMethodMenu = false;
        return true;
    }

    public boolean method_25403(class_11909 event, double dx, double dy) {
        if (this.closing) {
            return true;
        }
        if (this.tab == 8 && this.profiles.mouseDragged((event.comp_4798() - (double)this.originX) / (double)this.scale, (event.comp_4799() - (double)this.originY) / (double)this.scale, event, dx / (double)this.scale, dy / (double)this.scale)) {
            return true;
        }
        if (this.dragging == null) {
            return false;
        }
        this.dragging.move((event.comp_4798() - (double)this.originX) / (double)this.scale, (event.comp_4799() - (double)this.originY) / (double)this.scale);
        return true;
    }

    public boolean method_25406(class_11909 event) {
        if (this.tab == 8 && this.profiles.mouseReleased((event.comp_4798() - (double)this.originX) / (double)this.scale, (event.comp_4799() - (double)this.originY) / (double)this.scale, event)) {
            return true;
        }
        if (this.dragging != null) {
            this.dragging = null;
            this.flush();
            return true;
        }
        return false;
    }

    public void method_29638(List<Path> files) {
        if (!this.closing && this.tab == 8) {
            this.profiles.importFiles(files);
        }
    }

    public boolean method_25401(double x, double y, double horizontal, double vertical) {
        if (this.closing || this.colorEditor != null || this.scannerMethodMenu || this.binding >= 0) {
            return true;
        }
        double localX = (x - (double)this.originX) / (double)this.scale;
        double localY = (y - (double)this.originY) / (double)this.scale;
        if (this.tab == 8) {
            return this.profiles.mouseScrolled(localX, localY, vertical);
        }
        if (localX >= (double)this.detailX && localX <= (double)(this.detailX + this.detailW) && localY >= (double)this.detailTop && localY <= (double)this.detailBottom) {
            this.commitBasesFound();
            if (!this.commitTimerDuration()) {
                this.cancelTimerDuration();
            }
            this.detailScrollTarget = Math.clamp(this.detailScrollTarget - vertical * (double)this.s(40.0f), 0.0, (double)Math.max(0, this.detailContentHeight - (this.detailBottom - this.detailTop)));
            this.keyboardFocus = null;
            return true;
        }
        if (this.tab != 2 && this.tab != 6 && localX >= (double)this.CX && localX <= (double)(this.CX + this.CW) && localY >= (double)this.TOP && localY <= (double)this.BOTTOM) {
            this.commitBasesFound();
            if (!this.commitTimerDuration()) {
                this.cancelTimerDuration();
            }
            this.scrollTarget = Math.clamp(this.scrollTarget - vertical * 31.0, 0.0, (double)Math.max(0, this.contentHeight - (this.BOTTOM - this.TOP)));
            this.keyboardFocus = null;
            return true;
        }
        return false;
    }

    public boolean method_25404(class_11908 event) {
        class_304 open;
        if (this.closing) {
            return true;
        }
        class_3675.class_306 pressed = class_3675.method_15985((class_11908)event);
        if (pressed.equals((Object)this.openingKey)) {
            return true;
        }
        if (pressed.equals((Object)this.capturedKey)) {
            return true;
        }
        if (this.tab == 8 && this.profiles.keyPressed(event)) {
            return true;
        }
        if (this.binding >= 0) {
            this.capturedKey = pressed;
            if (event.comp_4795() != 256) {
                class_3675.class_306 key = event.comp_4795() == 261 || event.comp_4795() == 259 ? class_3675.field_16237 : pressed;
                ModuleKeybinds.setKey(this.field_22787, this.binding, key);
            }
            this.binding = -1;
            return true;
        }
        if (this.editingTimer >= 0) {
            if (event.comp_4795() == 256) {
                this.capturedKey = pressed;
                this.cancelTimerDuration();
                this.timerError = -1;
                this.keyboardFocus = null;
                return true;
            }
            if (event.comp_4795() == 257 || event.comp_4795() == 335) {
                if (this.commitTimerDuration()) {
                    this.keyboardFocus = null;
                }
                return true;
            }
            if (event.comp_4795() == 258) {
                if (!this.commitTimerDuration()) {
                    return true;
                }
            } else {
                if (event.comp_4795() == 65 && event.method_74240()) {
                    this.replaceTimerDuration = true;
                } else if (event.comp_4795() == 86 && event.method_74240()) {
                    String pasted = this.field_22787.field_1774.method_1460().trim();
                    if (pasted.matches("[0-9:]{1,8}")) {
                        String next = (this.replaceTimerDuration ? "" : this.timerDurationDraft) + pasted;
                        if (next.length() <= 8) {
                            this.timerDurationDraft = next;
                            this.replaceTimerDuration = false;
                            this.timerError = -1;
                        }
                    } else {
                        this.timerError = this.editingTimer;
                    }
                } else if (event.comp_4795() == 259 || event.comp_4795() == 261) {
                    this.timerDurationDraft = this.replaceTimerDuration ? "" : this.removeLastCharacter(this.timerDurationDraft);
                    this.replaceTimerDuration = false;
                    this.timerError = -1;
                }
                return true;
            }
        }
        if (this.basesFoundDraft != null) {
            if (event.comp_4795() == 256) {
                this.capturedKey = pressed;
                this.basesFoundDraft = null;
                this.replaceBasesFound = false;
                this.keyboardFocus = null;
                return true;
            }
            if (event.comp_4795() == 257 || event.comp_4795() == 335) {
                this.commitBasesFound();
                this.keyboardFocus = null;
                return true;
            }
            if (event.comp_4795() == 258) {
                this.commitBasesFound();
            } else {
                if (event.comp_4795() == 65 && event.method_74240()) {
                    this.replaceBasesFound = true;
                } else if (event.comp_4795() == 86 && event.method_74240()) {
                    String pasted = this.field_22787.field_1774.method_1460().trim();
                    if (pasted.matches("[0-9]+")) {
                        Object next = (this.replaceBasesFound ? "" : this.basesFoundDraft) + pasted;
                        next = ((String)next).replaceFirst("^0+(?!$)", "");
                        this.basesFoundDraft = ((String)next).length() > 18 ? Integer.toString(999999) : next;
                        this.replaceBasesFound = false;
                    }
                } else if (event.comp_4795() == 259 || event.comp_4795() == 261) {
                    this.basesFoundDraft = this.replaceBasesFound ? "" : this.removeLastCharacter(this.basesFoundDraft);
                    this.replaceBasesFound = false;
                }
                return true;
            }
        }
        if ((open = class_304.method_65807((String)"key.donut.open_gui")) != null && !open.method_1415() && pressed.equals((Object)class_3675.method_15981((String)open.method_1428()))) {
            this.method_25419();
            return true;
        }
        if (event.comp_4795() == 256) {
            if (this.scannerMethodMenu) {
                this.scannerMethodMenu = false;
            } else if (this.colorEditor != null) {
                this.closeColor();
            } else if (this.searchFocused) {
                this.searchFocused = false;
                this.query = "";
                this.contentProgress = 0.0;
            } else {
                this.method_25419();
            }
            return true;
        }
        if (this.colorEditor == null && !this.scannerMethodMenu && this.tab != 2 && this.tab != 6 && this.tab != 8 && event.comp_4795() == 70 && event.method_74240()) {
            this.searchFocused = true;
            this.keyboardFocus = null;
            return true;
        }
        if (this.colorEditor != null && this.colorEditor.hexFocused) {
            if (event.comp_4795() == 86 && event.method_74240()) {
                String pasted = this.field_22787.field_1774.method_1460().trim().replaceFirst("^#", "");
                if (pasted.matches("(?i)[0-9a-f]{6}")) {
                    this.colorEditor.set(Integer.parseInt(pasted, 16));
                    this.flush();
                }
                return true;
            }
            if (event.comp_4795() == 67 && event.method_74240()) {
                this.field_22787.field_1774.method_1455("#" + this.colorEditor.hex);
                return true;
            }
            if (event.comp_4795() == 259) {
                this.colorEditor.hex = this.colorEditor.replaceHex ? "" : this.colorEditor.hex.substring(0, Math.max(0, this.colorEditor.hex.length() - 1));
                this.colorEditor.replaceHex = false;
                return true;
            }
            if (event.comp_4795() == 257) {
                this.closeColor();
                return true;
            }
            if (event.comp_4795() == 65 && (event.comp_4797() & 2) != 0) {
                this.colorEditor.replaceHex = true;
                return true;
            }
        }
        if (this.searchFocused) {
            if (event.comp_4795() == 86 && event.method_74240()) {
                String pasted = this.field_22787.field_1774.method_1460().replaceAll("[\\p{Cntrl}]", "");
                this.query = (this.query + pasted).substring(0, Math.min(64, this.query.length() + pasted.length()));
                this.contentProgress = 0.0;
                return true;
            }
            if (event.comp_4795() == 259) {
                this.query = this.removeLastCharacter(this.query);
                this.contentProgress = 0.0;
                return true;
            }
            if (event.comp_4795() == 257) {
                this.searchFocused = false;
                return true;
            }
            if (event.comp_4795() == 65 && (event.comp_4797() & 2) != 0) {
                this.query = "";
                this.contentProgress = 0.0;
                return true;
            }
        }
        if (event.comp_4795() == 258 && !this.hits.isEmpty()) {
            int index = -1;
            for (int i = 0; i < this.hits.size(); ++i) {
                if (!this.hits.get((int)i).id.equals(this.keyboardFocus)) continue;
                index = i;
            }
            int direction = (event.comp_4797() & 1) != 0 ? -1 : 1;
            this.keyboardFocus = this.hits.get((int)Math.floorMod((int)(index + direction), (int)this.hits.size())).id;
            this.searchFocused = false;
            return true;
        }
        if (this.keyboardFocus != null && (event.comp_4795() == 257 || event.comp_4795() == 32)) {
            this.hits.stream().filter(h -> h.id.equals(this.keyboardFocus)).findFirst().ifPresent(h -> {
                if (h.secondary != null && (event.comp_4797() & 1) != 0) {
                    h.secondary.run();
                } else if (h.action != null) {
                    h.action.run();
                }
            });
            if (this.binding >= 0) {
                this.capturedKey = pressed;
            }
            return true;
        }
        if (this.keyboardFocus != null && (event.comp_4795() == 263 || event.comp_4795() == 262)) {
            this.hits.stream().filter(h -> h.id.equals(this.keyboardFocus)).findFirst().ifPresent(h -> {
                if (h.nudge != null) {
                    h.nudge.accept(event.comp_4795() == 262 ? 1 : -1);
                }
            });
            return true;
        }
        if (this.colorEditor == null && !this.scannerMethodMenu && !this.searchFocused) {
            if (event.comp_4795() == 267 || event.comp_4795() == 266) {
                if (this.selectedModule >= 0 || this.tab == 2 || this.tab == 6) {
                    this.detailScrollTarget = Math.clamp(this.detailScrollTarget + (double)(event.comp_4795() == 267 ? this.s(170.0f) : -this.s(170.0f)), 0.0, (double)Math.max(0, this.detailContentHeight - (this.detailBottom - this.detailTop)));
                } else {
                    this.scrollTarget = Math.clamp(this.scrollTarget + (double)(event.comp_4795() == 267 ? 170 : -170), 0.0, (double)Math.max(0, this.contentHeight - (this.BOTTOM - this.TOP)));
                }
                this.keyboardFocus = null;
                return true;
            }
            if (event.comp_4795() == 268) {
                if (this.selectedModule >= 0 || this.tab == 2 || this.tab == 6) {
                    this.detailScrollTarget = 0.0;
                } else {
                    this.scrollTarget = 0.0;
                }
                return true;
            }
            if (event.comp_4795() == 269) {
                if (this.selectedModule >= 0 || this.tab == 2 || this.tab == 6) {
                    this.detailScrollTarget = Math.max(0, this.detailContentHeight - (this.detailBottom - this.detailTop));
                } else {
                    this.scrollTarget = Math.max(0, this.contentHeight - (this.BOTTOM - this.TOP));
                }
                return true;
            }
        }
        return false;
    }

    public boolean method_16803(class_11908 event) {
        if (class_3675.method_15985((class_11908)event).equals((Object)this.openingKey)) {
            this.openingKey = null;
        }
        if (class_3675.method_15985((class_11908)event).equals((Object)this.capturedKey)) {
            this.capturedKey = null;
        }
        return super.method_16803(event);
    }

    public boolean method_25400(class_11905 event) {
        if (this.closing || this.binding >= 0 || this.capturedKey != null) {
            return true;
        }
        if (this.tab == 8) {
            return this.profiles.charTyped(event);
        }
        if (this.editingTimer >= 0) {
            if (event.comp_4793() >= 48 && event.comp_4793() <= 57 || event.comp_4793() == 58) {
                if (this.replaceTimerDuration) {
                    this.timerDurationDraft = "";
                    this.replaceTimerDuration = false;
                }
                if (this.timerDurationDraft.length() < 8) {
                    this.timerDurationDraft = this.timerDurationDraft + event.method_74226();
                }
                this.timerError = -1;
            }
            return true;
        }
        if (this.basesFoundDraft != null) {
            if (event.comp_4793() >= 48 && event.comp_4793() <= 57) {
                if (this.replaceBasesFound) {
                    this.basesFoundDraft = "";
                    this.replaceBasesFound = false;
                }
                if (this.basesFoundDraft.length() < 18) {
                    this.basesFoundDraft = this.basesFoundDraft + event.method_74226();
                }
            }
            return true;
        }
        if (this.colorEditor != null && this.colorEditor.hexFocused) {
            int c = event.comp_4793();
            if (Character.digit(c, 16) >= 0 && c < 128) {
                if (this.colorEditor.replaceHex) {
                    this.colorEditor.hex = "";
                    this.colorEditor.replaceHex = false;
                }
                if (this.colorEditor.hex.length() < 6) {
                    this.colorEditor.hex = this.colorEditor.hex + Character.toString(c).toUpperCase(Locale.ROOT);
                }
                if (this.colorEditor.hex.length() == 6) {
                    this.colorEditor.setter.accept(Integer.parseInt(this.colorEditor.hex, 16));
                    this.dirty = true;
                    this.flush();
                }
            }
            return true;
        }
        if (this.searchFocused && event.method_74227() && this.query.length() < 64) {
            this.query = this.query + event.method_74226();
            this.contentProgress = 0.0;
            return true;
        }
        return false;
    }

    private void change(Runnable action) {
        action.run();
        this.dirty = true;
        this.flush();
    }

    private void flush() {
        if (this.dirty) {
            this.save.run();
            this.dirty = false;
        }
    }

    private String removeFirstCharacter(String value) {
        return value.isEmpty() ? value : value.substring(value.offsetByCodePoints(0, 1));
    }

    private String removeLastCharacter(String value) {
        return value.isEmpty() ? value : value.substring(0, value.offsetByCodePoints(value.length(), -1));
    }

    public void method_25393() {
        if (this.closing && this.screenProgress == 0.0 && this.field_22787.field_1755 == this) {
            this.field_22787.method_1507(null);
        }
    }

    public void method_25419() {
        if (this.closing) {
            return;
        }
        this.commitBasesFound();
        if (!this.commitTimerDuration()) {
            this.cancelTimerDuration();
        }
        this.flush();
        this.closing = true;
        this.dragging = null;
        this.binding = -1;
        this.keyboardFocus = null;
        this.searchFocused = false;
    }

    public void method_25432() {
        this.profiles.deactivate();
        this.commitBasesFound();
        if (!this.commitTimerDuration()) {
            this.cancelTimerDuration();
        }
        this.binding = -1;
        this.capturedKey = null;
        ModuleKeybinds.suppressUntilReleased(this.field_22787);
        this.flush();
    }

    public boolean method_25421() {
        return false;
    }

    @Environment(value=EnvType.CLIENT)
    private record Hit(String id, int x, int y, int w, int h, Runnable action, Runnable secondary, DoubleConsumer drag, boolean vertical, IntConsumer nudge) {
        boolean contains(double mx, double my) {
            return mx >= (double)this.x && my >= (double)this.y && mx < (double)(this.x + this.w) && my < (double)(this.y + this.h);
        }

        void move(double mx, double my) {
            this.drag.accept(this.vertical ? (my - (double)this.y) / (double)this.h : (mx - (double)this.x) / (double)this.w);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private final class ColorEditor {
        final String title;
        final IntSupplier getter;
        final IntConsumer setter;
        String hex;
        boolean hexFocused;
        boolean replaceHex;

        ColorEditor(String title, IntSupplier getter, IntConsumer setter) {
            this.title = title;
            this.getter = getter;
            this.setter = setter;
            this.hex = DonutScreen.this.hex(getter.getAsInt()).substring(1);
        }

        void set(int color) {
            this.setter.accept(color & 0xFFFFFF);
            this.hex = DonutScreen.this.hex(color).substring(1);
            DonutScreen.this.dirty = true;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Clip(int left, int right, int top, int bottom) {
    }
}

