/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class AmethystSettings {
    public static final List<String> METHODS = List.of("Bypass", "Light", "ANBS+ Scan");
    public boolean enabled = false;
    public boolean favorite = false;
    public String method = "Bypass";
    public int minCells = 12;
    public boolean tracer = false;

    public void sanitize() {
        if (this.method == null || !METHODS.contains(this.method)) {
            this.method = "Bypass";
        }
        this.minCells = Math.clamp((long)this.minCells, 1, 100);
    }
}

