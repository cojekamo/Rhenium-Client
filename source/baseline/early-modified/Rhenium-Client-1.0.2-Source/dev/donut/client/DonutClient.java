/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.Screens
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
 *  net.fabricmc.fabric.api.event.player.AttackEntityCallback
 *  net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1269
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_2960
 *  net.minecraft.class_304
 *  net.minecraft.class_304$class_11900
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 */
package dev.donut.client;

import dev.donut.client.amethyst.AmethystScanner;
import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.blockesp.BlockEspController;
import dev.donut.client.chunkfinder.ChunkFinderScanner;
import dev.donut.client.combat.AimAssistController;
import dev.donut.client.combat.AnchorMacroController;
import dev.donut.client.combat.AutoTotemController;
import dev.donut.client.combat.CrystalAuraController;
import dev.donut.client.combat.TriggerbotController;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.ConfigProfileStore;
import dev.donut.client.config.ConfigStore;
import dev.donut.client.config.DonutConfigPaths;
import dev.donut.client.fly.FlyController;
import dev.donut.client.freecam.FreecamController;
import dev.donut.client.fullbright.FullbrightController;
import dev.donut.client.gui.AutoBuilderHud;
import dev.donut.client.gui.AutoBuilderScreen;
import dev.donut.client.gui.BaseFinderPanel;
import dev.donut.client.gui.BlockEspHud;
import dev.donut.client.gui.DonutScreen;
import dev.donut.client.gui.GlassPanel;
import dev.donut.client.gui.ModuleArrayList;
import dev.donut.client.gui.ProgressBarHud;
import dev.donut.client.gui.SoundAlertHud;
import dev.donut.client.gui.SoundHistoryScreen;
import dev.donut.client.gui.StaffDetectorHud;
import dev.donut.client.hotbar.HotbarBlur;
import dev.donut.client.input.ModuleKeybinds;
import dev.donut.client.light.LightDebugScanner;
import dev.donut.client.namehider.NameHiderController;
import dev.donut.client.progress.ProgressTimers;
import dev.donut.client.render.HighlightRenderer;
import dev.donut.client.render.TimeChanger;
import dev.donut.client.sound.SoundDetectorController;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import dev.donut.client.spectrebuilder.CreativeBuilder;
import dev.donut.client.staff.StaffDetectorController;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_442;

@Environment(value=EnvType.CLIENT)
public final class DonutClient
implements ClientModInitializer {
    public static final String MOD_ID = "donut";
    public static final String RELEASE_VERSION = "1.0.2";
    private ConfigStore store;
    private ClientConfig config;
    private ChunkFinderScanner chunkScanner;
    private AmethystScanner amethystScanner;
    private LightDebugScanner lightDebug;
    private SoundDetectorController soundDetector;
    private BlockEspController blockEsp;
    private StaffDetectorController staffDetector;

    public void onInitializeClient() {
        GlassPanel.initialize();
        ProgressBarHud.initialize();
        DonutConfigPaths configPaths = DonutConfigPaths.resolve(FabricLoader.getInstance().getConfigDir());
        this.store = new ConfigStore(configPaths.active());
        ConfigProfileStore profiles = new ConfigProfileStore(configPaths.profiles());
        this.config = this.store.load();
        new HotbarBlur(this.config);
        new NameHiderController(this.config);
        this.chunkScanner = new ChunkFinderScanner(this.config);
        this.amethystScanner = new AmethystScanner(this.config);
        this.lightDebug = new LightDebugScanner(this.config);
        this.soundDetector = new SoundDetectorController(this.config);
        this.blockEsp = new BlockEspController(this.config);
        this.staffDetector = new StaffDetectorController(this.config, this::save);
        CrystalAuraController crystalAura = CrystalAuraController.install(this.config);
        AutoTotemController autoTotem = new AutoTotemController(this.config);
        AnchorMacroController anchorMacro = new AnchorMacroController(this.config);
        TriggerbotController triggerbot = new TriggerbotController(this.config);
        AimAssistController aimAssist = AimAssistController.install(this.config);
        AttackEntityCallback.EVENT.register((attacker, level, hand, entity, hit) -> {
            if (level.method_8608() && entity instanceof class_1657) {
                class_1657 opponent = (class_1657)entity;
                class_310 client = class_310.method_1551();
                if (attacker == client.field_1724) {
                    aimAssist.preferTarget(client, opponent);
                }
            }
            return class_1269.field_5811;
        });
        ClientTickEvents.END_CLIENT_TICK.register(auto -> {
            BuilderPlacement.tick(auto);
            CreativeBuilder.INSTANCE.tick(auto);
        });
        FullbrightController fullbright = new FullbrightController(this.config);
        ClientTickEvents.START_CLIENT_TICK.register(fullbright::tick);
        FreecamController freecam = new FreecamController(this.config);
        ClientTickEvents.START_CLIENT_TICK.register(freecam::tick);
        FlyController fly = new FlyController(this.config);
        ClientTickEvents.START_CLIENT_TICK.register(fly::tick);
        ServerTickEvents.START_SERVER_TICK.register(fly::serverTick);
        ServerLifecycleEvents.SERVER_STOPPING.register(fly::serverStopping);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> fly.serverDisconnected(server, handler.field_14140));
        AutoBuilderController autoBuilder = AutoBuilderController.get();
        ClientTickEvents.START_CLIENT_TICK.register(autoBuilder::tick);
        HighlightRenderer renderer = new HighlightRenderer(this.config, this.chunkScanner, this.amethystScanner, this.lightDebug, this.blockEsp);
        renderer.register();
        TimeChanger timeChanger = TimeChanger.install(this.config);
        class_304.class_11900 category = class_304.class_11900.method_74698((class_2960)class_2960.method_60655((String)MOD_ID, (String)"client"));
        class_304 open = this.bind("open_gui", 344, category);
        class_304 camera = this.bind("toggle_freecam", 295, category);
        class_304 builder = this.bind("open_autobuilder", class_3675.field_16237.method_1444(), category);
        class_304 chunks = this.bind("toggle_chunk_finder", class_3675.field_16237.method_1444(), category);
        class_304 bright = this.bind("toggle_fullbright", class_3675.field_16237.method_1444(), category);
        class_304 flight = this.bind("toggle_fly", class_3675.field_16237.method_1444(), category);
        class_304 progress = this.bind("toggle_progress_bar", class_3675.field_16237.method_1444(), category);
        class_304 names = this.bind("toggle_name_hider", class_3675.field_16237.method_1444(), category);
        class_304 hotbar = this.bind("toggle_hotbar", class_3675.field_16237.method_1444(), category);
        class_304 amethyst = this.bind("toggle_amethyst", class_3675.field_16237.method_1444(), category);
        class_304 light = this.bind("toggle_light_debug", class_3675.field_16237.method_1444(), category);
        class_304 sounds = this.bind("toggle_sound_detector", class_3675.field_16237.method_1444(), category);
        class_304 blocks = this.bind("toggle_block_esp", class_3675.field_16237.method_1444(), category);
        class_304 staff = this.bind("toggle_staff_detector", class_3675.field_16237.method_1444(), category);
        class_304 crystalAuraToggle = this.bind("toggle_crystal_aura", class_3675.field_16237.method_1444(), category);
        class_304 autoTotemToggle = this.bind("toggle_auto_totem", class_3675.field_16237.method_1444(), category);
        class_304 anchorMacroToggle = this.bind("toggle_anchor_macro", class_3675.field_16237.method_1444(), category);
        class_304 triggerbotToggle = this.bind("toggle_triggerbot", class_3675.field_16237.method_1444(), category);
        class_304 aimAssistToggle = this.bind("toggle_aim_assist", class_3675.field_16237.method_1444(), category);
        class_304 playerEspToggle = this.bind("toggle_player_esp", class_3675.field_16237.method_1444(), category);
        class_304 timeChangerToggle = this.bind("toggle_time_changer", class_3675.field_16237.method_1444(), category);
        class_304 acknowledgeSound = this.bind("acknowledge_sound", class_3675.field_16237.method_1444(), category);
        class_304 muteSound = this.bind("mute_sound", class_3675.field_16237.method_1444(), category);
        class_304 soundHistory = this.bind("sound_history", class_3675.field_16237.method_1444(), category);
        ModuleKeybinds.initialize(camera, builder, chunks, bright, flight, progress, names, hotbar, amethyst, light, sounds, blocks, staff, crystalAuraToggle, autoTotemToggle, anchorMacroToggle, triggerbotToggle, aimAssistToggle, playerEspToggle, timeChangerToggle);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ProgressTimers.tick(this.config);
            boolean inputBlocked = ModuleKeybinds.inputBlocked(client);
            while (open.method_1436()) {
                if (inputBlocked || client.field_1755 != null) continue;
                client.method_1507((class_437)new DonutScreen(this.config, this.store, profiles));
            }
            if (ModuleKeybinds.consumePress(client, 2) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                freecam.setEnabled(!freecam.isActive());
            }
            if (ModuleKeybinds.consumePress(client, 3) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                client.method_1507((class_437)new AutoBuilderScreen(null, this.config, this::save));
            }
            if (ModuleKeybinds.consumePress(client, 4) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.chunkFinder.enabled = !this.config.chunkFinder.enabled;
                this.save();
            }
            if (ModuleKeybinds.consumePress(client, 5) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.fullbright.enabled = !this.config.fullbright.enabled;
                this.save();
            }
            if (ModuleKeybinds.consumePress(client, 6) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                fly.setEnabled(!fly.isActive());
            }
            if (ModuleKeybinds.consumePress(client, 7) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.progressBar.enabled = !this.config.progressBar.enabled;
                this.save();
            }
            if (ModuleKeybinds.consumePress(client, 8) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.nameHider.enabled = !this.config.nameHider.enabled;
                this.save();
            }
            if (ModuleKeybinds.consumePress(client, 9) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.hotbar.enabled = !this.config.hotbar.enabled;
                this.save();
            }
            fly.tick(client);
            this.chunkScanner.tick(client);
            if (ModuleKeybinds.consumePress(client, 10) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.amethyst.enabled = !this.config.amethyst.enabled;
                this.save();
            }
            this.amethystScanner.tick(client);
            if (ModuleKeybinds.consumePress(client, 11) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.lightDebug.enabled = !this.config.lightDebug.enabled;
                this.save();
            }
            this.lightDebug.tick(client);
            if (ModuleKeybinds.consumePress(client, 12) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.soundDetector.enabled = !this.config.soundDetector.enabled;
                this.save();
            }
            while (acknowledgeSound.method_1436()) {
                if (inputBlocked) continue;
                this.soundDetector.acknowledge();
            }
            while (muteSound.method_1436()) {
                if (inputBlocked) continue;
                this.soundDetector.mute(60.0);
            }
            while (soundHistory.method_1436()) {
                if (inputBlocked || client.field_1755 != null || client.field_1724 == null) continue;
                client.method_1507((class_437)new SoundHistoryScreen(null, this.config));
            }
            this.soundDetector.tick(client);
            if (ModuleKeybinds.consumePress(client, 13) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.blockEsp.enabled = !this.config.blockEsp.enabled;
                this.save();
            }
            this.blockEsp.tick(client);
            if (ModuleKeybinds.consumePress(client, 20) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.playerEsp.enabled = !this.config.playerEsp.enabled;
                this.save();
            }
            if (ModuleKeybinds.consumePress(client, 21) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.timeChanger.enabled = !this.config.timeChanger.enabled;
                this.save();
            }
            if (ModuleKeybinds.consumePress(client, 14) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.staffDetector.enabled = !this.config.staffDetector.enabled;
                this.save();
            }
            this.staffDetector.tick(client);
            if (ModuleKeybinds.consumePress(client, 15) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                boolean bl = this.config.crystalAura.enabled = !this.config.crystalAura.enabled;
            }
            if (ModuleKeybinds.consumePress(client, 16) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                boolean bl = this.config.autoTotem.enabled = !this.config.autoTotem.enabled;
            }
            if (ModuleKeybinds.consumePress(client, 17) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                boolean bl = this.config.anchorMacro.enabled = !this.config.anchorMacro.enabled;
            }
            if (ModuleKeybinds.consumePress(client, 18) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                boolean bl = this.config.triggerbot.enabled = !this.config.triggerbot.enabled;
            }
            if (ModuleKeybinds.consumePress(client, 19) && !inputBlocked && client.field_1755 == null && client.field_1724 != null) {
                this.config.aimAssist.enabled = !this.config.aimAssist.enabled;
            }
            autoTotem.tick(client);
            boolean inventoryBusy = autoTotem.ownsInventory();
            anchorMacro.tick(client, inventoryBusy);
            boolean combatBusy = inventoryBusy || anchorMacro.ownsInteraction();
            crystalAura.tick(client, combatBusy);
            combatBusy = combatBusy || crystalAura.ownsInteraction();
            aimAssist.setCombatBusy(combatBusy);
            triggerbot.tick(client, combatBusy);
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof class_442) {
                Screens.getButtons((class_437)screen).add(class_4185.method_46430((class_2561)class_2561.method_43470((String)"Rhenium"), button -> client.method_1507((class_437)new DonutScreen(this.config, this.store, profiles))).method_46434(width - 82, height - 28, 74, 20).method_46431());
            }
        });
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)MOD_ID, (String)"status"), (graphics, delta) -> {
            class_310 client = class_310.method_1551();
            if (!this.config.showHud || client.field_1724 == null || client.field_1755 != null || client.field_1690.field_1842) {
                ModuleArrayList.reset();
                return;
            }
            ModuleArrayList.render(graphics, client.field_1772, client.method_22683().method_4486(), this.config, freecam.isActive());
            AutoBuilderHud.render(graphics, client.field_1772, client.method_22683().method_4502(), this.config);
        });
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)MOD_ID, (String)"progress_bar"), (graphics, delta) -> {
            class_310 client = class_310.method_1551();
            if (!this.config.progressBar.enabled || client.field_1724 == null || client.field_1755 != null || client.field_1690.field_1842) {
                return;
            }
            ProgressBarHud.render(graphics, this.config, this.config.progressBar.completedStages);
        });
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)MOD_ID, (String)"base_finder_inspect"), (graphics, delta) -> BaseFinderPanel.render(graphics, this.config, this.chunkScanner));
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)MOD_ID, (String)"sound_alerts"), (graphics, delta) -> SoundAlertHud.render(graphics, this.config, this.soundDetector.alerts()));
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)MOD_ID, (String)"block_esp"), (graphics, delta) -> BlockEspHud.render(graphics, this.config, this.blockEsp));
        HudElementRegistry.addLast((class_2960)class_2960.method_60655((String)MOD_ID, (String)"staff_detector"), (graphics, delta) -> StaffDetectorHud.render(graphics, this.config, this.staffDetector));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            this.staffDetector.disconnect();
            this.blockEsp.disconnect();
            this.soundDetector.disconnect();
            this.chunkScanner.clear();
            this.amethystScanner.clear();
            this.lightDebug.clear();
            freecam.disable();
            fly.clientDisconnected(handler, client);
            autoBuilder.disconnect();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            autoTotem.disconnect(client);
            anchorMacro.disconnect(client);
            crystalAura.disconnect();
            triggerbot.disconnect();
            aimAssist.disconnect();
            timeChanger.disconnect();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ProgressTimers.captureAndPause(this.config);
            fullbright.close();
            freecam.disable();
            fly.disable();
            autoBuilder.disconnect();
            autoTotem.disconnect(client);
            anchorMacro.disconnect(client);
            crystalAura.disconnect();
            triggerbot.disconnect();
            aimAssist.disconnect();
            this.save();
            this.lightDebug.close();
            this.blockEsp.close();
            this.soundDetector.disconnect();
            this.staffDetector.disconnect();
            renderer.close();
        });
    }

    private class_304 bind(String name, int key, class_304.class_11900 category) {
        return KeyBindingHelper.registerKeyBinding((class_304)new class_304("key.donut." + name, class_3675.class_307.field_1668, key, category));
    }

    private void save() {
        this.store.save(this.config);
    }
}

