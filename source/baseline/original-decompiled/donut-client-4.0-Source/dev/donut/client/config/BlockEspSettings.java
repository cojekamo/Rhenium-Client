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
public final class BlockEspSettings {
    public static final String DEFAULT_SEED = "6608149111735331168";
    public boolean enabled;
    public boolean favorite;
    public String seed = "6608149111735331168";
    public boolean emerald = true;
    public boolean coal = true;
    public boolean tracers;
    public boolean showHud = true;
    public int radius = 4;
    public int emeraldColor = 0x55EE88;
    public int coalColor = 10991563;
    public int opacity = 210;

    public static long parseSeed(String text) {
        if (text == null || !text.trim().matches("-?[0-9]{1,19}")) {
            throw new IllegalArgumentException("Enter a signed 64-bit numeric world seed.");
        }
        try {
            return Long.parseLong(text.trim());
        }
        catch (NumberFormatException error) {
            throw new IllegalArgumentException("Seed is outside the signed 64-bit range.");
        }
    }

    public void sanitize() {
        if (this.seed == null) {
            this.seed = "";
        }
        this.seed = this.seed.trim();
        if (this.seed.length() > 64) {
            this.seed = this.seed.substring(0, 64);
        }
        this.radius = Math.clamp((long)this.radius, 1, 8);
        this.opacity = Math.clamp((long)this.opacity, 0, 255);
        this.emeraldColor &= 0xFFFFFF;
        this.coalColor &= 0xFFFFFF;
    }
}

