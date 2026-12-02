/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import dev.donut.client.chunkfinder.ActivityClues;
import dev.donut.client.chunkfinder.SuspectObjects;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class ChunkFinderSettings {
    public static final List<String> METHODS = List.of("Classic", "ANBS+ Scan", "Activity clues");
    public boolean enabled = false;
    public boolean favorite = false;
    public String method = "Classic";
    public int simulationDistance = 5;
    public int sensitivity = 6;
    public boolean smartAdjustment = true;
    public int alpha = 255;
    public int objectRange = 128;
    public boolean inspectPanel = true;
    public int panelTopColor = 2698299;
    public int panelBottomColor = 1514017;
    public double panelOpacity = 0.96;
    public int clueThreshold = 2;
    public int kelpLength = 16;
    public int vineLength = 16;
    public int caveVineLength = 20;
    public int bambooLength = 14;
    public int matureClusters = 12;
    public int maturePercent = 75;
    public Map<String, Boolean> objects = new LinkedHashMap<String, Boolean>();
    public Map<String, Integer> objectColors = new LinkedHashMap<String, Integer>();
    public boolean kelp = true;
    public boolean caveVines = true;
    public boolean vines = true;
    public boolean amethyst = true;
    public boolean bamboo = true;
    public boolean cocoa = true;
    public boolean beeNest = true;
    public int color = 12863487;

    public boolean clueEnabled(ActivityClues.Kind kind) {
        return switch (kind) {
            default -> throw new MatchException(null, null);
            case ActivityClues.Kind.KELP -> this.kelp;
            case ActivityClues.Kind.CAVE_VINES -> this.caveVines;
            case ActivityClues.Kind.VINES -> this.vines;
            case ActivityClues.Kind.AMETHYST -> this.amethyst;
            case ActivityClues.Kind.BAMBOO -> this.bamboo;
            case ActivityClues.Kind.COCOA -> this.cocoa;
            case ActivityClues.Kind.BEES -> this.beeNest;
        };
    }

    public boolean categoryEnabled(SuspectObjects.Category category) {
        return this.objects == null || !Boolean.FALSE.equals(this.objects.get(category.id()));
    }

    public int categoryColor(SuspectObjects.Category category) {
        Integer saved = this.objectColors == null ? null : this.objectColors.get(category.id());
        return 0xFF000000 | (saved == null ? category.color : saved) & 0xFFFFFF;
    }

    public void sanitize() {
        if (this.method == null || !METHODS.contains(this.method)) {
            this.method = "Classic";
        }
        this.simulationDistance = Math.clamp((long)this.simulationDistance, 2, 16);
        this.sensitivity = Math.clamp((long)this.sensitivity, 1, 20);
        this.alpha = Math.clamp((long)this.alpha, 0, 255);
        this.objectRange = Math.clamp((long)this.objectRange, 16, 256);
        this.panelTopColor &= 0xFFFFFF;
        this.panelBottomColor &= 0xFFFFFF;
        this.panelOpacity = Double.isFinite(this.panelOpacity) ? Math.clamp(this.panelOpacity, 0.2, 1.0) : 0.96;
        this.clueThreshold = Math.clamp((long)this.clueThreshold, 1, 8);
        this.kelpLength = Math.clamp((long)this.kelpLength, 2, 64);
        this.vineLength = Math.clamp((long)this.vineLength, 2, 64);
        this.caveVineLength = Math.clamp((long)this.caveVineLength, 2, 64);
        this.bambooLength = Math.clamp((long)this.bambooLength, 2, 32);
        this.matureClusters = Math.clamp((long)this.matureClusters, 2, 128);
        this.maturePercent = Math.clamp((long)this.maturePercent, 10, 100);
        if (this.objects == null) {
            this.objects = new LinkedHashMap<String, Boolean>();
        }
        if (this.objectColors == null) {
            this.objectColors = new LinkedHashMap<String, Integer>();
        }
        for (SuspectObjects.Category category : SuspectObjects.Category.values()) {
            this.objects.putIfAbsent(category.id(), true);
            this.objectColors.compute(category.id(), (key, value) -> (value == null ? category.color : value) & 0xFFFFFF);
        }
        this.color &= 0xFFFFFF;
    }
}

