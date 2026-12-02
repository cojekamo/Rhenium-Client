/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import dev.donut.client.config.AimAssistSettings;
import dev.donut.client.config.AmethystSettings;
import dev.donut.client.config.AnchorMacroSettings;
import dev.donut.client.config.AutoBuilderSettings;
import dev.donut.client.config.AutoTotemSettings;
import dev.donut.client.config.BlockEspSettings;
import dev.donut.client.config.ChunkFinderSettings;
import dev.donut.client.config.ClickGuiStyle;
import dev.donut.client.config.CrystalAuraSettings;
import dev.donut.client.config.FlySettings;
import dev.donut.client.config.FreecamSettings;
import dev.donut.client.config.FullbrightSettings;
import dev.donut.client.config.HotbarSettings;
import dev.donut.client.config.LightDebugSettings;
import dev.donut.client.config.NameHiderSettings;
import dev.donut.client.config.PlayerEspSettings;
import dev.donut.client.config.ProgressBarSettings;
import dev.donut.client.config.SoundDetectorSettings;
import dev.donut.client.config.StaffDetectorSettings;
import dev.donut.client.config.TimeChangerSettings;
import dev.donut.client.config.TriggerbotSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class ClientConfig {
    public int schemaVersion = 1;
    public FreecamSettings freecam = new FreecamSettings();
    public AutoBuilderSettings autoBuilder = new AutoBuilderSettings();
    public ChunkFinderSettings chunkFinder = new ChunkFinderSettings();
    public LightDebugSettings lightDebug = new LightDebugSettings();
    public SoundDetectorSettings soundDetector = new SoundDetectorSettings();
    public StaffDetectorSettings staffDetector = new StaffDetectorSettings();
    public BlockEspSettings blockEsp = new BlockEspSettings();
    public PlayerEspSettings playerEsp = new PlayerEspSettings();
    public TimeChangerSettings timeChanger = new TimeChangerSettings();
    public AmethystSettings amethyst = new AmethystSettings();
    public FullbrightSettings fullbright = new FullbrightSettings();
    public FlySettings fly = new FlySettings();
    public CrystalAuraSettings crystalAura = new CrystalAuraSettings();
    public AutoTotemSettings autoTotem = new AutoTotemSettings();
    public AnchorMacroSettings anchorMacro = new AnchorMacroSettings();
    public TriggerbotSettings triggerbot = new TriggerbotSettings();
    public AimAssistSettings aimAssist = new AimAssistSettings();
    public ProgressBarSettings progressBar = new ProgressBarSettings();
    public NameHiderSettings nameHider = new NameHiderSettings();
    public HotbarSettings hotbar = new HotbarSettings();
    public int accentColor = 5692619;
    public ClickGuiStyle clickGuiStyle = new ClickGuiStyle();
    public boolean clickGuiParticles = true;
    public boolean showHud = true;

    public void applyProfile(ClientConfig snapshot) {
        this.schemaVersion = snapshot.schemaVersion;
        this.freecam = snapshot.freecam;
        this.autoBuilder = snapshot.autoBuilder;
        this.chunkFinder = snapshot.chunkFinder;
        this.lightDebug = snapshot.lightDebug;
        this.soundDetector = snapshot.soundDetector;
        this.staffDetector = snapshot.staffDetector;
        this.blockEsp = snapshot.blockEsp;
        this.playerEsp = snapshot.playerEsp;
        this.timeChanger = snapshot.timeChanger;
        this.amethyst = snapshot.amethyst;
        this.fullbright = snapshot.fullbright;
        this.fly = snapshot.fly;
        this.crystalAura = snapshot.crystalAura;
        this.autoTotem = snapshot.autoTotem;
        this.anchorMacro = snapshot.anchorMacro;
        this.triggerbot = snapshot.triggerbot;
        this.aimAssist = snapshot.aimAssist;
        this.progressBar = snapshot.progressBar;
        this.nameHider = snapshot.nameHider;
        this.hotbar = snapshot.hotbar;
        this.accentColor = snapshot.accentColor;
        this.clickGuiStyle = snapshot.clickGuiStyle;
        this.clickGuiParticles = snapshot.clickGuiParticles;
        this.showHud = snapshot.showHud;
    }

    public void sanitize() {
        if (this.clickGuiStyle == null) {
            this.clickGuiStyle = new ClickGuiStyle();
        }
        this.clickGuiStyle.sanitize();
        if (this.freecam == null) {
            this.freecam = new FreecamSettings();
        }
        if (this.autoBuilder == null) {
            this.autoBuilder = new AutoBuilderSettings();
        }
        if (this.chunkFinder == null) {
            this.chunkFinder = new ChunkFinderSettings();
        }
        if (this.amethyst == null) {
            this.amethyst = new AmethystSettings();
        }
        if (this.fullbright == null) {
            this.fullbright = new FullbrightSettings();
        }
        if (this.fly == null) {
            this.fly = new FlySettings();
        }
        if (this.progressBar == null) {
            this.progressBar = new ProgressBarSettings();
        }
        if (this.nameHider == null) {
            this.nameHider = new NameHiderSettings();
        }
        if (this.hotbar == null) {
            this.hotbar = new HotbarSettings();
        }
        this.freecam.sanitize();
        this.autoBuilder.sanitize();
        this.chunkFinder.sanitize();
        this.amethyst.sanitize();
        if (this.lightDebug == null) {
            this.lightDebug = new LightDebugSettings();
        }
        this.lightDebug.sanitize();
        if (this.soundDetector == null) {
            this.soundDetector = new SoundDetectorSettings();
        }
        this.soundDetector.sanitize();
        if (this.staffDetector == null) {
            this.staffDetector = new StaffDetectorSettings();
        }
        this.staffDetector.sanitize();
        if (this.blockEsp == null) {
            this.blockEsp = new BlockEspSettings();
        }
        this.blockEsp.sanitize();
        if (this.playerEsp == null) {
            this.playerEsp = new PlayerEspSettings();
        }
        this.playerEsp.sanitize();
        if (this.timeChanger == null) {
            this.timeChanger = new TimeChangerSettings();
        }
        this.timeChanger.sanitize();
        if (this.crystalAura == null) {
            this.crystalAura = new CrystalAuraSettings();
        }
        this.crystalAura.sanitize();
        if (this.autoTotem == null) {
            this.autoTotem = new AutoTotemSettings();
        }
        this.autoTotem.sanitize();
        if (this.anchorMacro == null) {
            this.anchorMacro = new AnchorMacroSettings();
        }
        this.anchorMacro.sanitize();
        if (this.triggerbot == null) {
            this.triggerbot = new TriggerbotSettings();
        }
        this.triggerbot.sanitize();
        if (this.aimAssist == null) {
            this.aimAssist = new AimAssistSettings();
        }
        this.aimAssist.sanitize();
        this.progressBar.sanitize();
        this.hotbar.sanitize();
        this.accentColor &= 0xFFFFFF;
    }
}

