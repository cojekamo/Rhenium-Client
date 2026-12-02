/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class AutoTotemSettings {
    public transient boolean enabled;
    public boolean favorite;
    public Mode mode = Mode.INVENTORY;
    public boolean hotbarRefill;
    public int hotbarSlot = 1;
    public int reactionDelay;
    public int swapDelay = 1;
    public int closeDelay;
    public int switchBackDelay = 2;
    public int jitter;

    public void sanitize() {
        if (this.mode == null) {
            this.mode = Mode.INVENTORY;
        }
        this.hotbarSlot = Math.clamp((long)this.hotbarSlot, 1, 9);
        this.reactionDelay = Math.clamp((long)this.reactionDelay, 0, 10);
        this.swapDelay = Math.clamp((long)this.swapDelay, 1, 10);
        this.closeDelay = Math.clamp((long)this.closeDelay, 0, 10);
        this.switchBackDelay = Math.clamp((long)this.switchBackDelay, 0, 10);
        this.jitter = Math.clamp((long)this.jitter, 0, 3);
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Mode {
        INVENTORY,
        HOTBAR_SWAP;

    }
}

