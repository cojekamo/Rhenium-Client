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
public final class TimeChangerSettings {
    public static final int TICKS_PER_DAY = 24000;
    public boolean enabled;
    public boolean favorite;
    public int time = 6000;

    public void sanitize() {
        this.time = Math.clamp((long)this.time, 0, 23999);
    }
}

