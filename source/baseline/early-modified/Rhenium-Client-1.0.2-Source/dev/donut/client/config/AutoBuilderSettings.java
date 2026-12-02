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
public final class AutoBuilderSettings {
    public boolean favorite = false;
    public double previewOpacity = 0.28;
    public boolean spectreCreative = true;

    public void sanitize() {
        this.previewOpacity = Double.isFinite(this.previewOpacity) ? Math.clamp(this.previewOpacity, 0.08, 0.8) : 0.28;
    }
}

