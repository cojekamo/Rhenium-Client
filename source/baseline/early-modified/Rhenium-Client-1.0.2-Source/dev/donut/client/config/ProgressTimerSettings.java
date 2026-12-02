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
public final class ProgressTimerSettings {
    public static final int MIN_DURATION_SECONDS = 1;
    public static final int MAX_DURATION_SECONDS = 359999;
    public static final int DEFAULT_DURATION_SECONDS = 3600;
    public int durationSeconds = 3600;
    public long remainingMillis = 3600000L;

    public void sanitize() {
        this.durationSeconds = Math.clamp((long)this.durationSeconds, 1, 359999);
        this.remainingMillis = Math.clamp(this.remainingMillis, 0L, (long)this.durationSeconds * 1000L);
    }
}

