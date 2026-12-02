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
public final class FreecamSettings {
    public transient boolean enabled = false;
    public boolean favorite = false;
    public double speed = 1.0;
    public double boostMultiplier = 3.0;

    public void sanitize() {
        this.speed = Double.isFinite(this.speed) ? Math.clamp(this.speed, 0.1, 5.0) : 1.0;
        this.boostMultiplier = Double.isFinite(this.boostMultiplier) ? Math.clamp(this.boostMultiplier, 1.0, 10.0) : 3.0;
    }
}

