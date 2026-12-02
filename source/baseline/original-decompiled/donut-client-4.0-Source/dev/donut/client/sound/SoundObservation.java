/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public record SoundObservation(long timeNanos, Route route, String soundId, String category, String actionKey, String label, String blockId, double x, double y, double z, int entityId, String actorUuid, String actorName, Actor actor, float volume, float pitch, long seed, int eventCode, int data, boolean probableSelf, int baseScore, boolean global, String soundSource) {
    public SoundObservation {
        route = route == null ? Route.POSITIONAL : route;
        soundId = SoundObservation.clean(soundId);
        category = SoundObservation.clean(category);
        actionKey = SoundObservation.clean(actionKey);
        label = SoundObservation.clean(label);
        blockId = SoundObservation.clean(blockId);
        actorUuid = SoundObservation.clean(actorUuid);
        actorName = SoundObservation.clean(actorName);
        soundSource = SoundObservation.clean(soundSource);
        actor = actor == null ? Actor.UNKNOWN : actor;
        baseScore = Math.clamp((long)baseScore, 0, 100);
        if (actor == Actor.PLAYER && actorUuid.isEmpty()) {
            actor = Actor.UNKNOWN;
            actorName = "";
        }
        if (actor != Actor.PLAYER && actor != Actor.SELF) {
            actorName = "";
            actorUuid = "";
        }
    }

    public SoundObservation(long timeNanos, Route route, String soundId, String category, String actionKey, String label, String blockId, double x, double y, double z, int entityId, String actorUuid, String actorName, Actor actor, float volume, float pitch, long seed, int eventCode, int data, boolean probableSelf, int baseScore) {
        this(timeNanos, route, soundId, category, actionKey, label, blockId, x, y, z, entityId, actorUuid, actorName, actor, volume, pitch, seed, eventCode, data, probableSelf, baseScore, false, "");
    }

    public SoundObservation(long timeNanos, Route route, String soundId, String category, String actionKey, String label, String blockId, double x, double y, double z, int entityId, String actorUuid, String actorName, Actor actor, float volume, float pitch, long seed, int eventCode, int data, boolean probableSelf, int baseScore, boolean global) {
        this(timeNanos, route, soundId, category, actionKey, label, blockId, x, y, z, entityId, actorUuid, actorName, actor, volume, pitch, seed, eventCode, data, probableSelf, baseScore, global, "");
    }

    private static String clean(String value) {
        return value == null ? "" : value.substring(0, Math.min(256, value.length())).replaceAll("[\\p{Cntrl}]", "");
    }

    public boolean located() {
        return !this.global && Double.isFinite(this.x) && Double.isFinite(this.y) && Double.isFinite(this.z);
    }

    public SoundObservation withProbableSelf(boolean value) {
        return new SoundObservation(this.timeNanos, this.route, this.soundId, this.category, this.actionKey, this.label, this.blockId, this.x, this.y, this.z, this.entityId, this.actorUuid, this.actorName, this.actor, this.volume, this.pitch, this.seed, this.eventCode, this.data, value, this.baseScore, this.global, this.soundSource);
    }

    public SoundObservation withActor(Actor value, String uuid, String name) {
        return new SoundObservation(this.timeNanos, this.route, this.soundId, this.category, this.actionKey, this.label, this.blockId, this.x, this.y, this.z, this.entityId, uuid, name, value, this.volume, this.pitch, this.seed, this.eventCode, this.data, this.probableSelf, this.baseScore, this.global, this.soundSource);
    }

    public SoundObservation withSoundSource(String value) {
        return new SoundObservation(this.timeNanos, this.route, this.soundId, this.category, this.actionKey, this.label, this.blockId, this.x, this.y, this.z, this.entityId, this.actorUuid, this.actorName, this.actor, this.volume, this.pitch, this.seed, this.eventCode, this.data, this.probableSelf, this.baseScore, this.global, value);
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Route {
        POSITIONAL,
        ENTITY_SOUND,
        BLOCK_EVENT,
        LEVEL_EVENT,
        ENTITY_EVENT,
        EXPLOSION,
        MINING,
        DAMAGE,
        CLIENT_DERIVED,
        STOP_SOUND;

    }

    @Environment(value=EnvType.CLIENT)
    public static enum Actor {
        SELF,
        PLAYER,
        NON_PLAYER,
        UNKNOWN;

    }
}

