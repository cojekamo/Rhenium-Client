/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3489
 *  net.minecraft.class_3532
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  org.lwjgl.glfw.GLFW
 */
package dev.donut.client.combat;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.config.AimAssistSettings;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.freecam.FreecamController;
import dev.donut.client.spectrebuilder.BuilderPlacement;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

@Environment(value=EnvType.CLIENT)
public final class AimAssistController {
    private static final double RETAIN_RANGE_MARGIN = 1.0;
    private static final double DEAD_ZONE = 0.45;
    private static final double REFERENCE_FPS = 60.0;
    private static final double MAX_FRAME_SECONDS = 0.05;
    private static final double TURN_INPUT_TO_DEGREES = 0.15;
    private static AimAssistController instance;
    private final ClientConfig config;
    private class_638 level;
    private class_746 player;
    private class_1657 target;
    private long lastFrame;
    private boolean combatBusy;

    private AimAssistController(ClientConfig config) {
        this.config = config;
    }

    public static AimAssistController install(ClientConfig config) {
        instance = new AimAssistController(config);
        return instance;
    }

    public static void renderFrame(float partialTick) {
        if (instance != null) {
            instance.update(class_310.method_1551(), partialTick);
        }
    }

    public void setCombatBusy(boolean busy) {
        this.combatBusy = busy;
    }

    public void preferTarget(class_310 client, class_1657 opponent) {
        if (!this.config.aimAssist.enabled || client.field_1724 == null || client.field_1687 == null) {
            return;
        }
        this.updateWorld(client);
        this.target = opponent;
    }

    public void disconnect() {
        this.config.aimAssist.enabled = false;
        this.combatBusy = false;
        this.level = null;
        this.player = null;
        this.clearTracking();
    }

    private void update(class_310 client, float partialTick) {
        AimDelta aim;
        this.updateWorld(client);
        AimAssistSettings settings = this.config.aimAssist;
        if (!settings.enabled || this.level == null || this.player == null || !this.player.method_5805() || this.player.method_7325()) {
            this.clearTracking();
            return;
        }
        if (this.combatBusy || FreecamController.enabled() || AutoBuilderController.get().isRunning() || BuilderPlacement.placing() || client.method_1560() != this.player || client.field_1755 != null || client.method_1493() || !client.method_1569()) {
            this.lastFrame = 0L;
            return;
        }
        if (this.player.method_6115() || client.field_1690.field_1904.method_1434() || GLFW.glfwGetMouseButton((long)client.method_22683().method_4490(), (int)1) == 1 || !AimAssistController.allowsItem(this.player.method_6047(), settings) || settings.range <= 0.0) {
            this.clearTracking();
            return;
        }
        long now = System.nanoTime();
        double seconds = this.lastFrame == 0L ? 0.016666666666666666 : Math.clamp((double)(now - this.lastFrame) / 1.0E9, 0.0, 0.05);
        this.lastFrame = now;
        class_243 eye = this.player.method_5836(partialTick);
        double retainRange = settings.range + 1.0;
        AimDelta aimDelta = aim = this.eligible(this.target, retainRange * retainRange) ? this.aimDelta(this.target, eye, partialTick, settings) : null;
        if (aim == null) {
            aim = this.acquire(eye, partialTick, settings);
        }
        if (aim == null || aim.angle() <= 0.45) {
            return;
        }
        double nearTarget = Math.pow(Math.min(aim.angle() / 12.0, 1.0), 2.2);
        double fractionAt60Fps = settings.speed * 0.18 * nearTarget;
        double fraction = -Math.expm1(Math.log1p(-fractionAt60Fps) * 60.0 * seconds);
        this.player.method_5872((double)aim.yaw() * fraction / 0.15, (double)aim.pitch() * fraction / 0.15);
    }

    private AimDelta acquire(class_243 eye, float partialTick, AimAssistSettings settings) {
        this.target = null;
        AimDelta best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        double rangeSquared = settings.range * settings.range;
        for (class_1657 candidate : this.level.method_18456()) {
            AimDelta aim;
            if (!this.eligible(candidate, rangeSquared) || (aim = this.aimDelta(candidate, eye, partialTick, settings)) == null) continue;
            double d = settings.targetMode == AimAssistSettings.TargetMode.FOV ? aim.angle() : this.player.method_5858((class_1297)candidate);
            double score = d;
            if (!(score < bestScore)) continue;
            best = aim;
            this.target = candidate;
            bestScore = score;
        }
        return best;
    }

    private boolean eligible(class_1657 candidate, double rangeSquared) {
        return candidate != null && candidate != this.player && !this.config.crystalAura.isFriend(candidate.method_7334().name()) && candidate.method_73183() == this.level && !candidate.method_31481() && candidate.method_5805() && this.player.method_5858((class_1297)candidate) <= rangeSquared;
    }

    private AimDelta aimDelta(class_1657 target, class_243 eye, float partialTick, AimAssistSettings settings) {
        float pitch;
        double heightFraction = switch (settings.aimPart) {
            default -> throw new MatchException(null, null);
            case AimAssistSettings.AimPart.HEAD -> 0.83;
            case AimAssistSettings.AimPart.TORSO -> 0.56;
            case AimAssistSettings.AimPart.LEGS -> 0.22;
        };
        class_243 point = target.method_30950(partialTick).method_1031(0.0, (double)target.method_17682() * heightFraction, 0.0);
        class_243 offset = point.method_1020(eye);
        if (offset.method_1027() < 1.0E-8) {
            return null;
        }
        float yaw = class_3532.method_15393((float)((float)Math.toDegrees(Math.atan2(-offset.field_1352, offset.field_1350)) - this.player.method_36454()));
        double angle = Math.hypot(yaw, pitch = (float)(-Math.toDegrees(Math.atan2(offset.field_1351, offset.method_37267()))) - this.player.method_36455());
        if (angle > settings.fov * 0.5) {
            return null;
        }
        if (!settings.throughWalls && this.level.method_17742(new class_3959(eye, point, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)this.player)).method_17783() != class_239.class_240.field_1333) {
            return null;
        }
        return new AimDelta(yaw, pitch, angle);
    }

    private void updateWorld(class_310 client) {
        if (client.field_1724 != this.player || client.field_1687 != this.level) {
            this.player = client.field_1724;
            this.level = client.field_1687;
            this.clearTracking();
        }
    }

    private void clearTracking() {
        this.target = null;
        this.lastFrame = 0L;
    }

    private static boolean allowsItem(class_1799 item, AimAssistSettings settings) {
        return settings.everything || settings.swords && item.method_31573(class_3489.field_42611) || settings.axes && item.method_31573(class_3489.field_42612) || settings.mace && item.method_31574(class_1802.field_49814) || settings.spearsAndTridents && (item.method_31573(class_3489.field_63257) || item.method_31574(class_1802.field_8547));
    }

    @Environment(value=EnvType.CLIENT)
    private record AimDelta(float yaw, float pitch, double angle) {
    }
}

