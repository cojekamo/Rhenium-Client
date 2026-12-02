/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1713
 *  net.minecraft.class_1723
 *  net.minecraft.class_1802
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2596
 *  net.minecraft.class_2846
 *  net.minecraft.class_2846$class_2847
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  net.minecraft.class_490
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_640
 *  net.minecraft.class_746
 */
package dev.donut.client.combat;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.config.AutoTotemSettings;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.freecam.FreecamController;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2596;
import net.minecraft.class_2846;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_490;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_746;

@Environment(value=EnvType.CLIENT)
public final class AutoTotemController {
    private static final int MAX_INVENTORY_SWAPS = 2;
    private static final int RETRY_COOLDOWN = 4;
    private final ClientConfig config;
    private class_746 player;
    private class_638 level;
    private AutoTotemSettings.Mode activeMode;
    private Step step = Step.IDLE;
    private class_490 openedInventory;
    private boolean armed;
    private boolean inventoryBusy;
    private long tick;
    private long reactionAt = -1L;
    private long readyAt;
    private long nextPass;
    private long confirmUntil;
    private int swaps;
    private int previousSlot = -1;
    private int totemSlot = -1;

    public AutoTotemController(ClientConfig config) {
        this.config = config;
    }

    public boolean ownsInventory() {
        return this.inventoryBusy;
    }

    public void tick(class_310 client) {
        AutoTotemSettings settings = this.config.autoTotem;
        this.inventoryBusy = false;
        if (client.field_1724 != this.player || client.field_1687 != this.level) {
            this.reset();
            this.player = client.field_1724;
            this.level = client.field_1687;
        }
        if (!settings.enabled || this.player == null || !this.player.method_5805() || this.player.method_7325()) {
            this.cancel(client);
            this.armed = false;
            this.confirmUntil = 0L;
            this.nextPass = 0L;
            return;
        }
        if (client.field_1761 == null || this.level == null || client.method_1562() == null) {
            return;
        }
        ++this.tick;
        if (this.hasOffhandTotem()) {
            this.armed = true;
            this.confirmUntil = 0L;
        }
        if (FreecamController.enabled() || AutoBuilderController.get().isRunning()) {
            this.cancel(client);
            return;
        }
        if (this.step != Step.IDLE && this.activeMode != settings.mode) {
            this.cancel(client);
        }
        if (!client.method_1569() || client.method_1493()) {
            this.inventoryBusy = this.step != Step.IDLE;
            return;
        }
        if (this.step == Step.IDLE) {
            this.tryStart(client, settings);
        }
        if (this.step == Step.IDLE) {
            return;
        }
        this.inventoryBusy = true;
        if (this.tick < this.readyAt) {
            return;
        }
        switch (this.step.ordinal()) {
            case 1: {
                this.inventorySwap(client, settings);
                break;
            }
            case 3: {
                this.hotbarSwap(client, settings);
                break;
            }
        }
        if (this.step == Step.INVENTORY_CLOSE && this.tick >= this.readyAt) {
            this.finish(client);
        }
        if (this.step == Step.HOTBAR_RETURN && this.tick >= this.readyAt && client.field_1755 == null) {
            this.finish(client);
        }
    }

    public void disconnect(class_310 client) {
        if (client.field_1724 == this.player) {
            this.cancel(client);
        }
        this.config.autoTotem.enabled = false;
        this.reset();
    }

    private void tryStart(class_310 client, AutoTotemSettings settings) {
        boolean canStart;
        boolean hotbar;
        boolean bl = hotbar = settings.mode == AutoTotemSettings.Mode.HOTBAR_SWAP;
        boolean bl2 = hotbar ? client.field_1755 == null && this.needsOffhand() && this.hotbarTotem() >= 0 : (canStart = !this.player.method_68878() && this.player.field_7512 == this.player.field_7498 && (client.field_1755 == null || client.field_1755 instanceof class_490) && this.player.field_7498.method_34255().method_7960() && this.inventoryAction(settings) != null);
        if (!canStart || this.tick < this.confirmUntil) {
            this.reactionAt = -1L;
            return;
        }
        if (hotbar) {
            this.inventoryBusy = true;
        }
        if (this.reactionAt < 0L) {
            this.reactionAt = this.tick + (long)AutoTotemController.delay(settings.reactionDelay, settings);
        }
        if (this.tick < this.reactionAt || this.tick < this.nextPass) {
            return;
        }
        this.activeMode = settings.mode;
        if (hotbar) {
            class_1661 inventory = this.player.method_31548();
            this.previousSlot = inventory.method_67532();
            this.totemSlot = this.hotbarTotem();
            inventory.method_61496(this.totemSlot);
            this.schedule(Step.HOTBAR_SWAP, settings.swapDelay, settings);
        } else {
            if (client.field_1755 == null) {
                this.openedInventory = new class_490((class_1657)this.player);
                client.method_1507((class_437)this.openedInventory);
            }
            this.schedule(Step.INVENTORY_SWAP, settings.swapDelay, settings);
        }
    }

    private void inventorySwap(class_310 client, AutoTotemSettings settings) {
        class_490 screen;
        class_437 class_4372 = client.field_1755;
        if (!(class_4372 instanceof class_490) || (screen = (class_490)class_4372).method_17577() != this.player.field_7498 || this.player.field_7512 != this.player.field_7498) {
            this.finish(client);
            return;
        }
        class_1723 menu = this.player.field_7498;
        InventoryAction action = this.inventoryAction(settings);
        if (action != null && menu.method_34255().method_7960()) {
            int source = action.source();
            int menuSlot = class_1661.method_7380((int)source) ? 36 + source : source;
            client.field_1761.method_2906(menu.field_7763, menuSlot, action.button(), class_1713.field_7791, (class_1657)this.player);
            ++this.swaps;
            if (this.swaps < 2 && this.inventoryAction(settings) != null) {
                this.schedule(Step.INVENTORY_SWAP, settings.swapDelay, settings);
                return;
            }
        }
        this.schedule(Step.INVENTORY_CLOSE, settings.closeDelay, settings);
    }

    private InventoryAction inventoryAction(AutoTotemSettings settings) {
        boolean refillReserve;
        class_1661 inventory = this.player.method_31548();
        int reserve = settings.hotbarRefill ? settings.hotbarSlot - 1 : -1;
        boolean refillOffhand = this.needsOffhand();
        boolean bl = refillReserve = reserve >= 0 && !inventory.method_5438(reserve).method_31574(class_1802.field_8288);
        if (!refillOffhand && !refillReserve) {
            return null;
        }
        int main = AutoTotemController.mainInventoryTotem(inventory);
        if (refillOffhand) {
            if (main >= 0) {
                return new InventoryAction(main, 40);
            }
            for (int slot = 0; slot < class_1661.method_7368(); ++slot) {
                if (slot == reserve || !inventory.method_5438(slot).method_31574(class_1802.field_8288)) continue;
                return new InventoryAction(slot, 40);
            }
            if (reserve >= 0 && inventory.method_5438(reserve).method_31574(class_1802.field_8288)) {
                return new InventoryAction(reserve, 40);
            }
        }
        if (refillReserve && main >= 0) {
            return new InventoryAction(main, reserve);
        }
        return null;
    }

    private void hotbarSwap(class_310 client, AutoTotemSettings settings) {
        if (client.field_1755 != null) {
            return;
        }
        class_1661 inventory = this.player.method_31548();
        if (!this.needsOffhand() || inventory.method_67532() != this.totemSlot || !this.player.method_6047().method_31574(class_1802.field_8288)) {
            this.finish(client);
            return;
        }
        class_634 connection = client.method_1562();
        connection.method_52787((class_2596)new class_2846(class_2846.class_2847.field_12969, class_2338.field_10980, class_2350.field_11033));
        class_640 info = connection.method_2871(this.player.method_5667());
        int latency = info == null ? 0 : info.method_2959();
        this.confirmUntil = this.tick + (long)Math.clamp((long)(latency / 25 + 4), 10, 40);
        this.schedule(Step.HOTBAR_RETURN, settings.switchBackDelay, settings);
    }

    private void finish(class_310 client) {
        this.cancel(client);
        this.nextPass = this.tick + 4L;
    }

    private void cancel(class_310 client) {
        if (this.player != null) {
            if (this.openedInventory != null && client.field_1755 == this.openedInventory && this.player.field_7498.method_34255().method_7960()) {
                this.player.method_7346();
            }
            class_1661 inventory = this.player.method_31548();
            if (this.previousSlot >= 0 && inventory.method_67532() == this.totemSlot) {
                inventory.method_61496(this.previousSlot);
            }
        }
        this.clearSequence();
    }

    private void reset() {
        this.player = null;
        this.level = null;
        this.armed = false;
        this.inventoryBusy = false;
        this.confirmUntil = 0L;
        this.nextPass = 0L;
        this.tick = 0L;
        this.clearSequence();
    }

    private void clearSequence() {
        this.step = Step.IDLE;
        this.activeMode = null;
        this.openedInventory = null;
        this.reactionAt = -1L;
        this.swaps = 0;
        this.totemSlot = -1;
        this.previousSlot = -1;
    }

    private boolean needsOffhand() {
        return this.armed && !this.hasOffhandTotem();
    }

    private boolean hasOffhandTotem() {
        return this.player.method_6079().method_31574(class_1802.field_8288);
    }

    private int hotbarTotem() {
        class_1661 inventory = this.player.method_31548();
        if (this.player.method_6047().method_31574(class_1802.field_8288)) {
            return inventory.method_67532();
        }
        for (int slot = 0; slot < class_1661.method_7368(); ++slot) {
            if (!inventory.method_5438(slot).method_31574(class_1802.field_8288)) continue;
            return slot;
        }
        return -1;
    }

    private static int mainInventoryTotem(class_1661 inventory) {
        for (int slot = class_1661.method_7368(); slot < 36; ++slot) {
            if (!inventory.method_5438(slot).method_31574(class_1802.field_8288)) continue;
            return slot;
        }
        return -1;
    }

    private void schedule(Step next, int ticks, AutoTotemSettings settings) {
        this.step = next;
        this.readyAt = this.tick + (long)AutoTotemController.delay(ticks, settings);
    }

    private static int delay(int ticks, AutoTotemSettings settings) {
        return ticks + (settings.jitter > 0 ? ThreadLocalRandom.current().nextInt(settings.jitter + 1) : 0);
    }

    @Environment(value=EnvType.CLIENT)
    private static enum Step {
        IDLE,
        INVENTORY_SWAP,
        INVENTORY_CLOSE,
        HOTBAR_SWAP,
        HOTBAR_RETURN;

    }

    @Environment(value=EnvType.CLIENT)
    private record InventoryAction(int source, int button) {
    }
}

