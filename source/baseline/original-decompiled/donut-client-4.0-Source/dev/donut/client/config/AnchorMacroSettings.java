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
public final class AnchorMacroSettings {
    public transient boolean enabled;
    public boolean favorite;
    public Mode mode = Mode.SINGLE;
    public int safetySlot = 1;
    public int switchDelay = 1;
    public int chargeDelay = 1;
    public int explodeDelay = 1;
    public int cycleDelay = 2;
    public int placeDelay = 1;
    public boolean doubleAnchor;
    public boolean safeAnchor;
    public int guardSlot = 9;
    public Unguarded ifUnguarded = Unguarded.DETONATE;
    public boolean switchBack;
    public int switchBackDelay = 2;
    public int jitter;

    public void sanitize() {
        if (this.mode == null) {
            this.mode = Mode.SINGLE;
        }
        if (this.ifUnguarded == null) {
            this.ifUnguarded = Unguarded.DETONATE;
        }
        this.safetySlot = Math.clamp((long)this.safetySlot, 1, 9);
        this.switchDelay = Math.clamp((long)this.switchDelay, 0, 10);
        this.chargeDelay = Math.clamp((long)this.chargeDelay, 1, 10);
        this.explodeDelay = Math.clamp((long)this.explodeDelay, 1, 10);
        this.cycleDelay = Math.clamp((long)this.cycleDelay, 0, 20);
        this.placeDelay = Math.clamp((long)this.placeDelay, 1, 10);
        this.guardSlot = Math.clamp((long)this.guardSlot, 1, 9);
        this.switchBackDelay = Math.clamp((long)this.switchBackDelay, 0, 10);
        this.jitter = Math.clamp((long)this.jitter, 0, 3);
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Mode {
        SINGLE,
        DOUBLE;

    }

    @Environment(value=EnvType.CLIENT)
    public static enum Unguarded {
        DETONATE,
        CANCEL;

    }
}

