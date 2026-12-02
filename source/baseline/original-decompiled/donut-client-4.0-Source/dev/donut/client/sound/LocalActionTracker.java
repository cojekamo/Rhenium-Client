/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 */
package dev.donut.client.sound;

import dev.donut.client.sound.SoundCapture;
import dev.donut.client.sound.SoundDetectorController;
import java.util.ArrayDeque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_243;

@Environment(value=EnvType.CLIENT)
public final class LocalActionTracker {
    private static final ArrayDeque<Action> actions = new ArrayDeque();

    private LocalActionTracker() {
    }

    public static void record(class_2338 target, String category) {
        if (!SoundDetectorController.enabled() || target == null) {
            return;
        }
        LocalActionTracker.recordAt(target, category, System.nanoTime());
    }

    static void recordAt(class_2338 target, String category, long nanos) {
        while (actions.size() >= 128) {
            actions.removeFirst();
        }
        actions.addLast(new Action(nanos, (double)target.method_10263() + 0.5, (double)target.method_10264() + 0.5, (double)target.method_10260() + 0.5, category));
    }

    public static void record(class_243 target, String category) {
        if (!SoundCapture.active() || target == null) {
            return;
        }
        while (actions.size() >= 128) {
            actions.removeFirst();
        }
        actions.addLast(new Action(System.nanoTime(), target.field_1352, target.field_1351, target.field_1350, category));
    }

    public static boolean matches(double x, double y, double z, String category, long now) {
        SoundDetectorController controller = SoundDetectorController.get();
        double seconds = controller == null ? 1.0 : controller.settings().selfWindowSeconds;
        return LocalActionTracker.matches(x, y, z, category, now, seconds);
    }

    static boolean matches(double x, double y, double z, String category, long now, double seconds) {
        while (!actions.isEmpty() && now - LocalActionTracker.actions.peekFirst().nanos > 3000000000L) {
            actions.removeFirst();
        }
        long window = (long)(Math.clamp(Double.isFinite(seconds) ? seconds : 1.0, 0.25, 3.0) * 1.0E9);
        for (Action action : actions) {
            double dz;
            double dy;
            double dx;
            if (now - action.nanos > window || !action.category.equals(category) || !((dx = x - action.x) * dx + (dy = y - action.y) * dy + (dz = z - action.z) * dz <= 0.765625)) continue;
            return true;
        }
        return false;
    }

    public static void clear() {
        actions.clear();
    }

    @Environment(value=EnvType.CLIENT)
    private record Action(long nanos, double x, double y, double z, String category) {
    }
}

