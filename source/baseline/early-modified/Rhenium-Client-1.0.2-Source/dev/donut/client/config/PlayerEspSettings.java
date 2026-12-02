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
public final class PlayerEspSettings {
    public static final int MIN_RANGE = 16;
    public static final int MAX_RANGE = 256;
    public boolean enabled;
    public boolean favorite;
    public int range = 128;
    public int color = 5692619;
    public int opacity = 255;
    public boolean throughWalls = true;

    public void sanitize() {
        this.range = Math.clamp((long)this.range, 16, 256);
        this.color &= 0xFFFFFF;
        this.opacity = Math.clamp((long)this.opacity, 0, 255);
    }
}

