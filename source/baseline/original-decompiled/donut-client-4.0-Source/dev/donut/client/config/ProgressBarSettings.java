/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import dev.donut.client.config.ProgressTimerSettings;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class ProgressBarSettings {
    public static final double MIN_SCALE = 0.5;
    public static final double MAX_SCALE = 2.0;
    public static final int MAX_BASES_FOUND = 999999;
    public boolean enabled = false;
    public boolean favorite = false;
    public boolean shinyOutline = true;
    public int completedStages = 0;
    public int basesFound = 0;
    public ProgressTimerSettings[] timers = ProgressBarSettings.defaultTimers();
    public double scale = 1.0;
    public double x = 0.5;
    public double y = 0.12;

    public void sanitize() {
        this.completedStages = Math.clamp((long)this.completedStages, 0, 3);
        this.basesFound = Math.clamp((long)this.basesFound, 0, 999999);
        if (this.timers == null) {
            this.timers = ProgressBarSettings.defaultTimers();
        } else if (this.timers.length != 3) {
            this.timers = Arrays.copyOf(this.timers, 3);
        }
        for (int i = 0; i < this.timers.length; ++i) {
            if (this.timers[i] == null) {
                this.timers[i] = new ProgressTimerSettings();
            }
            this.timers[i].sanitize();
        }
        this.scale = Double.isFinite(this.scale) ? Math.clamp(this.scale, 0.5, 2.0) : 1.0;
        this.x = Double.isFinite(this.x) ? Math.clamp(this.x, 0.0, 1.0) : 0.5;
        this.y = Double.isFinite(this.y) ? Math.clamp(this.y, 0.0, 1.0) : 0.12;
    }

    private static ProgressTimerSettings[] defaultTimers() {
        return new ProgressTimerSettings[]{new ProgressTimerSettings(), new ProgressTimerSettings(), new ProgressTimerSettings()};
    }
}

