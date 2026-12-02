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
public final class LightDebugSettings {
    public boolean enabled;
    public boolean favorite;
    public int radius = 8;
    public int minLight = 5;
    public int color = -2130771968;
    public boolean denoise = true;

    public void sanitize() {
        this.radius = Math.clamp((long)this.radius, 1, 16);
        this.minLight = Math.clamp((long)this.minLight, 1, 15);
    }
}

