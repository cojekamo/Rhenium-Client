/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package dev.donut.client.combat;

import dev.donut.client.combat.CrystalAuraManual;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.CrystalAuraSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_746;

@Environment(value=EnvType.CLIENT)
public final class CrystalAuraController {
    private static CrystalAuraController instance;
    private final ClientConfig config;
    private final CrystalAuraManual manual = new CrystalAuraManual();
    private class_746 player;
    private class_638 level;
    private long tick;
    private boolean ownsInteraction;

    private CrystalAuraController(ClientConfig config) {
        this.config = config;
    }

    public static CrystalAuraController install(ClientConfig config) {
        instance = new CrystalAuraController(config);
        return instance;
    }

    public static boolean consumeUse(class_310 client) {
        return instance != null && CrystalAuraController.instance.config.crystalAura.enabled && !instance.config.crystalAura.friendNearby(client) && CrystalAuraController.instance.manual.requestUse(client);
    }

    public void tick(class_310 client, boolean combatBusy) {
        this.ownsInteraction = false;
        CrystalAuraSettings settings = this.config.crystalAura;
        if (client.field_1724 != this.player || client.field_1687 != this.level) {
            this.clearSession();
            this.player = client.field_1724;
            this.level = client.field_1687;
        }
        if (this.player == null || this.level == null || client.field_1761 == null) {
            return;
        }
        ++this.tick;
        if (settings.friendNearby(client)) {
            this.manual.reset();
            return;
        }
        if (combatBusy) {
            this.manual.clearUseRequest();
            return;
        }
        if (settings.enabled) {
            this.ownsInteraction = this.manual.tick(client, settings, this.tick);
        } else {
            this.manual.reset();
        }
    }

    public void disconnect() {
        this.config.crystalAura.enabled = false;
        this.clearSession();
    }

    public boolean ownsInteraction() {
        return this.ownsInteraction;
    }

    private void clearSession() {
        this.player = null;
        this.level = null;
        this.tick = 0L;
        this.ownsInteraction = false;
        this.manual.reset();
    }
}

