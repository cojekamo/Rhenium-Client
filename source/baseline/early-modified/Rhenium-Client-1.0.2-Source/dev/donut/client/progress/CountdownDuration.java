/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.progress;

import java.util.Locale;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class CountdownDuration {
    private CountdownDuration() {
    }

    public static OptionalInt parse(String value) {
        if (value == null || !value.trim().matches("[0-9]{1,2}:[0-9]{2}:[0-9]{2}")) {
            return OptionalInt.empty();
        }
        String[] parts = value.trim().split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        int seconds = Integer.parseInt(parts[2]);
        int total = hours * 3600 + minutes * 60 + seconds;
        return minutes < 60 && seconds < 60 && total > 0 && total <= 359999 ? OptionalInt.of(total) : OptionalInt.empty();
    }

    public static String format(int seconds) {
        int value = Math.clamp((long)seconds, 0, 359999);
        return String.format(Locale.ROOT, "%02d:%02d:%02d", value / 3600, value / 60 % 60, value % 60);
    }
}

