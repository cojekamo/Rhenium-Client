/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import java.util.HashSet;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class CrystalAuraSettings {
    public static final int MAX_FRIENDS_TEXT_LENGTH = 640;
    private static final Pattern FRIEND_SEPARATOR = Pattern.compile("[,\\s]+");
    private static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    public transient boolean enabled;
    public boolean favorite;
    public int placeDelay;
    public int breakDelay;
    public String friends = "";

    public boolean friendNearby(net.minecraft.class_310 client) {
        if (client.field_1724 == null || client.field_1687 == null) return false;
        for (net.minecraft.class_1657 other : client.field_1687.method_18456()) {
            if (other != client.field_1724 && isFriend(other.method_7334().name()) &&
                client.field_1724.method_5858(other) <= 24.0 * 24.0) return true;
        }
        return false;
    }

    public boolean isFriend(String playerName) {
        if (this.friends == null || this.friends.isEmpty()) {
            return false;
        }
        for (String name : FRIEND_SEPARATOR.split(this.friends)) {
            if (!name.equalsIgnoreCase(playerName)) continue;
            return true;
        }
        return false;
    }

    public void setFriends(String value) {
        this.friends = CrystalAuraSettings.cleanFriends(value);
    }

    public void sanitize() {
        this.placeDelay = Math.clamp((long)this.placeDelay, 0, 20);
        this.breakDelay = Math.clamp((long)this.breakDelay, 0, 20);
        this.setFriends(this.friends);
    }

    private static String cleanFriends(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        HashSet<String> seen = new HashSet<String>();
        StringJoiner clean = new StringJoiner(", ");
        for (String name : FRIEND_SEPARATOR.split(value)) {
            int separatorLength;
            if (!PLAYER_NAME.matcher(name).matches() || !seen.add(name.toLowerCase(Locale.ROOT))) continue;
            int n = separatorLength = clean.length() == 0 ? 0 : 2;
            if (clean.length() + separatorLength + name.length() > 640) break;
            clean.add(name);
        }
        return clean.toString();
    }
}

