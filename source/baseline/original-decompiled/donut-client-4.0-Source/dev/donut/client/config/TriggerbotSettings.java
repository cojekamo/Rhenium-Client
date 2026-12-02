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
public final class TriggerbotSettings {
    public transient boolean enabled;
    public boolean favorite;
    public int reaction = 2;
    public int jitter = 1;
    public Crits crits = Crits.SMART;
    public boolean holdAttack;
    public boolean skipShielding = true;
    public boolean players = true;
    public boolean hostiles;
    public boolean passives;
    public boolean invisible;
    public boolean skipFriends = true;
    public boolean anyItem;
    public boolean swords = true;
    public boolean axes = true;
    public boolean mace = true;

    public void sanitize() {
        this.reaction = Math.clamp((long)this.reaction, 0, 10);
        this.jitter = Math.clamp((long)this.jitter, 0, 4);
        if (this.crits == null) {
            this.crits = Crits.SMART;
        }
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Crits {
        OFF,
        SMART,
        ONLY;

    }
}

