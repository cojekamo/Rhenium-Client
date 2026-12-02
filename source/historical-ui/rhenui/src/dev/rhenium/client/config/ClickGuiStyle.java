/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.rhenium.client.config;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class ClickGuiStyle {
    public double scale = 1.0;
    public double rounding = 10.0;
    public double backgroundDim = 0.25;
    public double animationSpeed = 1.0;
    public boolean liquidGlass = true;
    public int panelsColor = 0x151416;
    public int cardsColor = 0x1d1b1d;
    public int tabBarColor = 0x101013;
    public double panelsOpacity = 1.0;
    public double cardsOpacity = 1.0;
    public double tabBarOpacity = 1.0;

    public void sanitize() {
        // Migrate only the exact old default palette, leaving custom palettes untouched.
        if (panelsColor == 1842985 && cardsColor == 2435123 && tabBarColor == 1645348) { panelsColor = 0x151416; cardsColor = 0x1d1b1d; tabBarColor = 0x101013; }
        this.scale = ClickGuiStyle.clamp(this.scale, 0.75, 1.5, 1.0);
        this.rounding = ClickGuiStyle.clamp(this.rounding, 0.0, 16.0, 10.0);
        this.backgroundDim = ClickGuiStyle.clamp(this.backgroundDim, 0.0, 0.8, 0.25);
        this.animationSpeed = ClickGuiStyle.clamp(this.animationSpeed, 0.0, 2.0, 1.0);
        this.panelsOpacity = ClickGuiStyle.clamp(this.panelsOpacity, 0.2, 1.0, 1.0);
        this.cardsOpacity = ClickGuiStyle.clamp(this.cardsOpacity, 0.2, 1.0, 1.0);
        this.tabBarOpacity = ClickGuiStyle.clamp(this.tabBarOpacity, 0.2, 1.0, 1.0);
        this.panelsColor &= 0xFFFFFF;
        this.cardsColor &= 0xFFFFFF;
        this.tabBarColor &= 0xFFFFFF;
    }

    private static double clamp(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.clamp(value, min, max) : fallback;
    }
}

