/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.sound;

import dev.donut.client.sound.SoundObservation;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public record SoundIncident(long id, String actionKey, String label, String category, String blockId, String soundId, double x, double y, double z, String actorUuid, String actorName, SoundObservation.Actor actor, boolean probableSelf, int count, int score, Priority priority, String reason, long firstNanos, long lastNanos, boolean muted, List<SoundObservation> evidence) {
    public SoundIncident {
        evidence = List.copyOf(evidence);
    }

    public boolean located() {
        return Double.isFinite(this.x) && Double.isFinite(this.y) && Double.isFinite(this.z) && this.evidence.stream().anyMatch(SoundObservation::located);
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Priority {
        INFO,
        WARNING,
        CRITICAL;

    }
}

