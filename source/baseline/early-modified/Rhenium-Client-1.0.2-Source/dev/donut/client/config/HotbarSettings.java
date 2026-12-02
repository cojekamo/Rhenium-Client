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
public final class HotbarSettings {
    public static final int MAX_BLUR_PERCENT = 140;
    public boolean enabled = false;
    public boolean favorite = false;
    public int blurPercent = 90;
    public boolean hideHeldItems = false;

    public void sanitize() {
        this.blurPercent = Math.clamp((long)this.blurPercent, 0, 140);
    }
}

