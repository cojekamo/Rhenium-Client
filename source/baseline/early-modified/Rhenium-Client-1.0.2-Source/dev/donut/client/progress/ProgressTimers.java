/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.progress;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.ProgressTimerSettings;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.function.LongSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class ProgressTimers {
    private static final Engine ENGINE = new Engine(System::nanoTime);

    private ProgressTimers() {
    }

    public static long remainingMillis(ClientConfig config, int index) {
        return ENGINE.remainingMillis(config, index);
    }

    public static String formattedTime(ClientConfig config, int index) {
        return ENGINE.formattedTime(config, index);
    }

    public static boolean isRunning(ClientConfig config, int index) {
        return ENGINE.isRunning(config, index);
    }

    public static boolean isExpired(ClientConfig config, int index) {
        return ProgressTimers.remainingMillis(config, index) == 0L;
    }

    public static void start(ClientConfig config, int index) {
        ENGINE.start(config, index);
    }

    public static void pause(ClientConfig config, int index) {
        ENGINE.pause(config, index);
    }

    public static void reset(ClientConfig config, int index) {
        ENGINE.reset(config, index);
    }

    public static void setDurationSeconds(ClientConfig config, int index, int duration) {
        ENGINE.setDurationSeconds(config, index, duration);
    }

    public static void tick(ClientConfig config) {
        ENGINE.tick(config);
    }

    public static void captureAndPause(ClientConfig config) {
        ENGINE.captureAndPause(config);
    }

    @Environment(value=EnvType.CLIENT)
    static final class Engine {
        private final LongSupplier nanoTime;
        private final Map<ProgressTimerSettings, ClockState> running = new WeakHashMap<ProgressTimerSettings, ClockState>();

        Engine(LongSupplier nanoTime) {
            this.nanoTime = Objects.requireNonNull(nanoTime);
        }

        synchronized long remainingMillis(ClientConfig config, int index) {
            ProgressTimerSettings timer = this.timer(config, index);
            ClockState state = this.running.get(timer);
            if (state == null) {
                return timer.remainingMillis;
            }
            long elapsedMillis = Math.max(0L, (this.nanoTime.getAsLong() - state.startedNanos()) / 1000000L);
            timer.remainingMillis = Math.max(0L, state.remainingAtStart() - elapsedMillis);
            if (timer.remainingMillis == 0L) {
                this.running.remove(timer);
            }
            return timer.remainingMillis;
        }

        synchronized String formattedTime(ClientConfig config, int index) {
            long seconds = (this.remainingMillis(config, index) + 999L) / 1000L;
            return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600L, seconds / 60L % 60L, seconds % 60L);
        }

        synchronized boolean isRunning(ClientConfig config, int index) {
            this.remainingMillis(config, index);
            return this.running.containsKey(this.timer(config, index));
        }

        synchronized void start(ClientConfig config, int index) {
            ProgressTimerSettings timer = this.timer(config, index);
            this.remainingMillis(config, index);
            if (this.running.containsKey(timer)) {
                return;
            }
            if (timer.remainingMillis == 0L) {
                timer.remainingMillis = (long)timer.durationSeconds * 1000L;
            }
            this.running.put(timer, new ClockState(this.nanoTime.getAsLong(), timer.remainingMillis));
        }

        synchronized void pause(ClientConfig config, int index) {
            this.remainingMillis(config, index);
            this.running.remove(this.timer(config, index));
        }

        synchronized void reset(ClientConfig config, int index) {
            ProgressTimerSettings timer = this.timer(config, index);
            this.running.remove(timer);
            timer.remainingMillis = (long)timer.durationSeconds * 1000L;
        }

        synchronized void setDurationSeconds(ClientConfig config, int index, int duration) {
            ProgressTimerSettings timer = this.timer(config, index);
            timer.durationSeconds = Math.clamp((long)duration, 1, 359999);
            this.reset(config, index);
        }

        synchronized void tick(ClientConfig config) {
            for (int i = 0; i < 3; ++i) {
                this.remainingMillis(config, i);
            }
        }

        synchronized void captureAndPause(ClientConfig config) {
            for (int i = 0; i < 3; ++i) {
                this.pause(config, i);
            }
        }

        private ProgressTimerSettings timer(ClientConfig config, int index) {
            Objects.checkIndex(index, 3);
            Objects.requireNonNull(config);
            if (config.progressBar == null) {
                config.sanitize();
            } else {
                config.progressBar.sanitize();
            }
            return config.progressBar.timers[index];
        }

        @Environment(value=EnvType.CLIENT)
        private record ClockState(long startedNanos, long remainingAtStart) {
        }
    }
}

