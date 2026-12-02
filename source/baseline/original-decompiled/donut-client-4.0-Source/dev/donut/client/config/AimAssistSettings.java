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
public final class AimAssistSettings {
    public transient boolean enabled;
    public boolean favorite;
    public TargetMode targetMode = TargetMode.FOV;
    public AimPart aimPart = AimPart.TORSO;
    public double range = 3.2;
    public double fov = 90.0;
    public double speed = 0.18;
    public boolean throughWalls;
    public boolean swords = true;
    public boolean axes = true;
    public boolean mace = true;
    public boolean spearsAndTridents = true;
    public boolean everything;

    public void sanitize() {
        if (this.targetMode == null) {
            this.targetMode = TargetMode.FOV;
        }
        if (this.aimPart == null) {
            this.aimPart = AimPart.TORSO;
        }
        this.range = AimAssistSettings.bounded(this.range, 3.2, 0.0, 10.0);
        this.fov = AimAssistSettings.bounded(this.fov, 90.0, 0.0, 360.0);
        this.speed = AimAssistSettings.bounded(this.speed, 0.18, 0.01, 1.0);
    }

    private static double bounded(double value, double fallback, double min, double max) {
        return Double.isFinite(value) ? Math.clamp(value, min, max) : fallback;
    }

    @Environment(value=EnvType.CLIENT)
    public static enum TargetMode {
        FOV,
        CLOSEST;

    }

    @Environment(value=EnvType.CLIENT)
    public static enum AimPart {
        HEAD,
        TORSO,
        LEGS;

    }
}

