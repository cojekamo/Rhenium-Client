/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.ExclusionStrategy
 *  com.google.gson.FieldAttributes
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class SoundDetectorSettings {
    public static final List<String> PRESETS = List.of("Balanced activity", "Players only", "Base activity", "Diagnostics");
    public static final List<String> CATEGORIES = List.of("containers", "workstations", "building", "switches", "machinery", "music", "movement", "combat", "transport", "explosions", "farming", "sculk", "natural", "custom");
    private static final Gson PROFILE_GSON = new GsonBuilder().addSerializationExclusionStrategy(new ExclusionStrategy(){

        public boolean shouldSkipField(FieldAttributes f) {
            return f.getDeclaringClass() == SoundDetectorSettings.class && f.getName().equals("profiles");
        }

        public boolean shouldSkipClass(Class<?> type) {
            return false;
        }
    }).create();
    public boolean enabled;
    public boolean favorite;
    public int settingsVersion = 1;
    public String preset = "Balanced activity";
    public double range = 128.0;
    public double minRange = 0.0;
    public double minHeight = -2048.0;
    public double maxHeight = 2048.0;
    public boolean horizontalOnly;
    public boolean playersOnly;
    public boolean includeClientDerived;
    public boolean suppressSelf = true;
    public boolean suppressProbableSelf = true;
    public boolean ignoreNonPlayers = true;
    public double selfWindowSeconds = 1.0;
    public double evidenceSeconds = 10.0;
    public double cooldownSeconds = 5.0;
    public double warmupSeconds = 2.0;
    public double groupingHorizontal = 4.0;
    public double groupingVertical = 8.0;
    public int warningThreshold = 50;
    public int criticalThreshold = 85;
    public int dedupeMillis = 150;
    public int historyLimit = 500;
    public int maxIncidents = 512;
    public int maxObservations = 4096;
    public Map<String, Boolean> categories = new LinkedHashMap<String, Boolean>();
    public List<String> trustedUuids = new ArrayList<String>();
    public List<Rule> rules = new ArrayList<Rule>();
    public List<Zone> zones = new ArrayList<Zone>();
    public Map<String, Profile> profiles = new LinkedHashMap<String, Profile>();
    public boolean autoLoadProfiles = true;
    public boolean popup = true;
    public boolean chime = true;
    public boolean chat;
    public boolean worldMarkers;
    public boolean showInMenus;
    public boolean audioWhenHidden;
    public boolean showWhenHudHidden;
    public boolean respectHud = true;
    public boolean priorityFirst = true;
    public boolean compact;
    public boolean animation = true;
    public boolean shadow = true;
    public boolean showActor = true;
    public boolean showCoordinates;
    public boolean showDirection = true;
    public boolean showDistance = true;
    public boolean showHeight = true;
    public boolean showCount = true;
    public boolean showReason = true;
    public boolean showAge = true;
    public boolean hideNames;
    public boolean hideCoordinates;
    public boolean pinCritical;
    public String material = "Glass";
    public String sound = "minecraft:block.note_block.pling";
    public String criticalSound = "minecraft:block.note_block.bell";
    public String titleTemplate = "{event}";
    public String detailTemplate = "{actor}";
    public double x = 0.5;
    public double y = 0.06;
    public double scale = 1.0;
    public double opacity = 0.94;
    public double textOpacity = 1.0;
    public double borderOpacity = 0.8;
    public double fontScale = 1.0;
    public double durationSeconds = 6.0;
    public double markerSeconds = 30.0;
    public double volume = 0.35;
    public double pitch = 1.0;
    public int repeatCount = 1;
    public int fadeInMillis = 180;
    public int fadeOutMillis = 180;
    public int slidePixels = 16;
    public double repeatIntervalSeconds = 0.5;
    public int width = 320;
    public int padding = 10;
    public int radius = 8;
    public int borderThickness = 1;
    public int maxCards = 3;
    public int topColor = 2698299;
    public int bottomColor = 1514017;
    public int textColor = 15922424;
    public int borderColor = 5858168;
    public int warningColor = 16762475;
    public int criticalColor = 16740475;

    public SoundDetectorSettings() {
        for (String category : CATEGORIES) {
            this.categories.put(category, !category.equals("natural") && !category.equals("custom"));
        }
    }

    public boolean categoryEnabled(String id) {
        return id != null && CATEGORIES.contains(id) && !Boolean.FALSE.equals(this.categories == null ? null : this.categories.get(id));
    }

    public void applyPreset(String value) {
        this.preset = value != null && PRESETS.contains(value) ? value : PRESETS.getFirst();
        this.playersOnly = this.preset.equals("Players only");
        this.warningThreshold = 50;
        this.criticalThreshold = 85;
        this.includeClientDerived = false;
        this.suppressSelf = true;
        this.suppressProbableSelf = true;
        this.ignoreNonPlayers = true;
        this.categories = new LinkedHashMap<String, Boolean>();
        for (String category : CATEGORIES) {
            this.categories.put(category, !category.equals("natural") && !category.equals("custom"));
        }
        if (this.preset.equals("Diagnostics")) {
            for (String category : CATEGORIES) {
                this.categories.put(category, true);
            }
            this.includeClientDerived = true;
            this.ignoreNonPlayers = false;
        }
    }

    public void sanitize() {
        this.sanitize(true);
    }

    private void sanitize(boolean allowProfiles) {
        this.settingsVersion = 1;
        if (this.preset == null || !PRESETS.contains(this.preset)) {
            this.preset = PRESETS.getFirst();
        }
        this.range = SoundDetectorSettings.finite(this.range, 0.0, 512.0, 128.0);
        this.minRange = SoundDetectorSettings.finite(this.minRange, 0.0, this.range, 0.0);
        this.minHeight = SoundDetectorSettings.finite(this.minHeight, -4096.0, 4096.0, -2048.0);
        this.maxHeight = SoundDetectorSettings.finite(this.maxHeight, this.minHeight, 4096.0, 2048.0);
        this.selfWindowSeconds = SoundDetectorSettings.finite(this.selfWindowSeconds, 0.25, 3.0, 1.0);
        this.evidenceSeconds = SoundDetectorSettings.finite(this.evidenceSeconds, 1.0, 60.0, 10.0);
        this.cooldownSeconds = SoundDetectorSettings.finite(this.cooldownSeconds, 0.1, 300.0, 5.0);
        this.warmupSeconds = SoundDetectorSettings.finite(this.warmupSeconds, 0.0, 10.0, 2.0);
        this.dedupeMillis = Math.clamp((long)this.dedupeMillis, 0, 1000);
        this.groupingHorizontal = SoundDetectorSettings.finite(this.groupingHorizontal, 1.0, 32.0, 4.0);
        this.groupingVertical = SoundDetectorSettings.finite(this.groupingVertical, 1.0, 64.0, 8.0);
        this.warningThreshold = Math.clamp((long)this.warningThreshold, 1, 100);
        this.criticalThreshold = Math.clamp((long)this.criticalThreshold, this.warningThreshold, 100);
        this.historyLimit = Math.clamp((long)this.historyLimit, 1, 2000);
        this.maxIncidents = Math.clamp((long)this.maxIncidents, 16, 512);
        this.maxObservations = Math.clamp((long)this.maxObservations, 64, 4096);
        if (this.categories == null) {
            this.categories = new LinkedHashMap<String, Boolean>();
        }
        this.categories.keySet().removeIf(key -> key == null || !CATEGORIES.contains(key));
        for (String category : CATEGORIES) {
            if (this.categories.get(category) != null) continue;
            this.categories.put(category, !category.equals("natural") && !category.equals("custom"));
        }
        this.trustedUuids = SoundDetectorSettings.cleanStrings(this.trustedUuids, 128, 64);
        this.rules = SoundDetectorSettings.bounded(this.rules, 64);
        this.rules.forEach(Rule::sanitize);
        this.zones = SoundDetectorSettings.bounded(this.zones, 64);
        this.zones.forEach(Zone::sanitize);
        this.x = SoundDetectorSettings.finite(this.x, 0.0, 1.0, 0.5);
        this.y = SoundDetectorSettings.finite(this.y, 0.0, 1.0, 0.06);
        this.scale = SoundDetectorSettings.finite(this.scale, 0.5, 2.0, 1.0);
        this.fontScale = SoundDetectorSettings.finite(this.fontScale, 0.75, 1.5, 1.0);
        this.opacity = SoundDetectorSettings.finite(this.opacity, 0.05, 1.0, 0.94);
        this.textOpacity = SoundDetectorSettings.finite(this.textOpacity, 0.1, 1.0, 1.0);
        this.borderOpacity = SoundDetectorSettings.finite(this.borderOpacity, 0.0, 1.0, 0.8);
        this.durationSeconds = SoundDetectorSettings.finite(this.durationSeconds, 1.0, 60.0, 6.0);
        this.markerSeconds = SoundDetectorSettings.finite(this.markerSeconds, 1.0, 120.0, 30.0);
        this.volume = SoundDetectorSettings.finite(this.volume, 0.0, 1.0, 0.35);
        this.pitch = SoundDetectorSettings.finite(this.pitch, 0.5, 2.0, 1.0);
        this.repeatCount = Math.clamp((long)this.repeatCount, 1, 3);
        this.repeatIntervalSeconds = SoundDetectorSettings.finite(this.repeatIntervalSeconds, 0.25, 2.0, 0.5);
        this.fadeInMillis = Math.clamp((long)this.fadeInMillis, 0, 2000);
        this.fadeOutMillis = Math.clamp((long)this.fadeOutMillis, 0, 2000);
        this.slidePixels = Math.clamp((long)this.slidePixels, 0, 80);
        this.width = Math.clamp((long)this.width, 160, 640);
        this.padding = Math.clamp((long)this.padding, 4, 24);
        this.radius = Math.clamp((long)this.radius, 0, 24);
        this.borderThickness = Math.clamp((long)this.borderThickness, 0, 4);
        this.maxCards = Math.clamp((long)this.maxCards, 1, 5);
        if (this.material == null || !List.of("Glass", "Solid", "Minimal").contains(this.material)) {
            this.material = "Glass";
        }
        this.sound = SoundDetectorSettings.text(this.sound, 128, "minecraft:block.note_block.pling");
        this.criticalSound = SoundDetectorSettings.text(this.criticalSound, 128, "minecraft:block.note_block.bell");
        this.titleTemplate = SoundDetectorSettings.text(this.titleTemplate, 160, "{event}");
        this.detailTemplate = SoundDetectorSettings.text(this.detailTemplate, 240, "{actor}");
        this.topColor &= 0xFFFFFF;
        this.bottomColor &= 0xFFFFFF;
        this.textColor &= 0xFFFFFF;
        this.borderColor &= 0xFFFFFF;
        this.warningColor &= 0xFFFFFF;
        this.criticalColor &= 0xFFFFFF;
        if (this.profiles == null || !allowProfiles) {
            this.profiles = new LinkedHashMap<String, Profile>();
        } else {
            LinkedHashMap<String, Profile> valid = new LinkedHashMap<String, Profile>();
            for (Map.Entry<String, Profile> entry : this.profiles.entrySet()) {
                if (valid.size() == 32) break;
                if (entry.getKey() == null || entry.getValue() == null || entry.getValue().settings == null) continue;
                Profile p = entry.getValue();
                p.name = SoundDetectorSettings.text(p.name, 80, SoundDetectorSettings.normalizeServer(entry.getKey()));
                p.settings.sanitize(false);
                valid.put(SoundDetectorSettings.normalizeServer(entry.getKey()), p);
            }
            this.profiles = valid;
        }
    }

    public SoundDetectorSettings copyWithoutProfiles() {
        SoundDetectorSettings copy = (SoundDetectorSettings)PROFILE_GSON.fromJson(PROFILE_GSON.toJson((Object)this), SoundDetectorSettings.class);
        copy.sanitize(false);
        return copy;
    }

    public void saveProfile(String serverKey) {
        String key;
        if (this.profiles == null) {
            this.profiles = new LinkedHashMap<String, Profile>();
        }
        if (!this.profiles.containsKey(key = SoundDetectorSettings.normalizeServer(serverKey)) && this.profiles.size() >= 32) {
            return;
        }
        Profile profile = new Profile();
        profile.name = key;
        profile.settings = this.copyWithoutProfiles();
        this.profiles.put(key, profile);
    }

    public boolean loadProfile(String serverKey) {
        Profile profile;
        Profile profile2 = profile = this.profiles == null ? null : this.profiles.get(SoundDetectorSettings.normalizeServer(serverKey));
        if (profile == null || profile.settings == null) {
            return false;
        }
        SoundDetectorSettings copy = profile.settings.copyWithoutProfiles();
        try {
            for (Field field : SoundDetectorSettings.class.getFields()) {
                if (Modifier.isStatic(field.getModifiers()) || List.of("enabled", "favorite", "profiles").contains(field.getName())) continue;
                field.set(this, field.get(copy));
            }
        }
        catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        return true;
    }

    public static String normalizeServer(String value) {
        return SoundDetectorSettings.text(value, 255, "singleplayer").trim().toLowerCase(Locale.ROOT);
    }

    private static <T> List<T> bounded(List<T> list, int max) {
        return list == null ? new ArrayList() : new ArrayList<Object>(list.stream().filter(Objects::nonNull).limit(max).toList());
    }

    private static List<String> cleanStrings(List<String> list, int max, int length) {
        return SoundDetectorSettings.bounded(list, max).stream().map(v -> SoundDetectorSettings.text(v, length, "")).filter(v -> !v.isEmpty()).distinct().collect(Collectors.toCollection(ArrayList::new));
    }

    public static double finite(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.clamp(value, min, max) : Math.clamp(fallback, min, max);
    }

    public static String text(String value, int length, String fallback) {
        return value == null ? fallback : value.substring(0, Math.min(length, value.length())).replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", "");
    }

    @Environment(value=EnvType.CLIENT)
    public static final class Profile {
        public String name = "Profile";
        public SoundDetectorSettings settings;
    }

    @Environment(value=EnvType.CLIENT)
    public static final class Condition {
        public String field = "category";
        public String op = "EQUALS";
        public String value = "containers";

        public void sanitize() {
            this.field = SoundDetectorSettings.text(this.field, 32, "category");
            this.op = SoundDetectorSettings.text(this.op, 16, "EQUALS");
            this.value = SoundDetectorSettings.text(this.value, 128, "");
        }
    }

    @Environment(value=EnvType.CLIENT)
    public static final class ConditionGroup {
        public String operation = "ALL";
        public List<Condition> conditions = new ArrayList<Condition>();
        public List<ConditionGroup> groups = new ArrayList<ConditionGroup>();

        private void sanitize(int depth) {
            if (this.operation == null || !List.of("ALL", "ANY").contains(this.operation)) {
                this.operation = "ALL";
            }
            this.conditions = SoundDetectorSettings.bounded(this.conditions, 16);
            this.conditions.forEach(Condition::sanitize);
            this.groups = depth >= 3 ? new ArrayList() : SoundDetectorSettings.bounded(this.groups, 4);
            this.groups.forEach(g -> g.sanitize(depth + 1));
        }
    }

    @Environment(value=EnvType.CLIENT)
    public static final class Rule {
        public String name = "Custom rule";
        public String category = "";
        public String soundPattern = "";
        public String blockPattern = "";
        public String actor = "";
        public String route = "";
        public String dimension = "";
        public String playerUuid = "";
        public String priority = "WARNING";
        public boolean enabled = true;
        public boolean exclude;
        public boolean popup = true;
        public boolean chime = true;
        public boolean chat;
        public boolean worldMarker;
        public boolean novelOnly;
        public int minCount = 1;
        public int minFamilies = 1;
        public int minScore = 0;
        public double minDistance = 0.0;
        public double maxDistance = 512.0;
        public double minHeight = -4096.0;
        public double maxHeight = 4096.0;
        public double windowSeconds = 10.0;
        public double cooldownSeconds = 5.0;
        public ConditionGroup match;

        public void sanitize() {
            this.name = SoundDetectorSettings.text(this.name, 80, "Custom rule");
            this.category = SoundDetectorSettings.text(this.category, 32, "");
            this.soundPattern = SoundDetectorSettings.text(this.soundPattern, 128, "");
            this.blockPattern = SoundDetectorSettings.text(this.blockPattern, 128, "");
            this.actor = SoundDetectorSettings.text(this.actor, 32, "");
            this.route = SoundDetectorSettings.text(this.route, 32, "");
            this.dimension = SoundDetectorSettings.text(this.dimension, 128, "");
            this.playerUuid = SoundDetectorSettings.text(this.playerUuid, 64, "");
            if (this.priority == null || !List.of("INFO", "WARNING", "CRITICAL").contains(this.priority)) {
                this.priority = "WARNING";
            }
            this.minCount = Math.clamp((long)this.minCount, 1, 1000);
            this.minFamilies = Math.clamp((long)this.minFamilies, 1, 14);
            this.minScore = Math.clamp((long)this.minScore, 0, 100);
            this.minDistance = SoundDetectorSettings.finite(this.minDistance, 0.0, 512.0, 0.0);
            this.maxDistance = SoundDetectorSettings.finite(this.maxDistance, this.minDistance, 512.0, 512.0);
            this.minHeight = SoundDetectorSettings.finite(this.minHeight, -4096.0, 4096.0, -4096.0);
            this.maxHeight = SoundDetectorSettings.finite(this.maxHeight, this.minHeight, 4096.0, 4096.0);
            this.windowSeconds = SoundDetectorSettings.finite(this.windowSeconds, 0.1, 60.0, 10.0);
            this.cooldownSeconds = SoundDetectorSettings.finite(this.cooldownSeconds, 0.1, 300.0, 5.0);
            if (this.match != null) {
                this.match.sanitize(0);
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    public static final class Zone {
        public String name = "Expected area";
        public String dimension = "";
        public double x;
        public double y;
        public double z;
        public double radius = 16.0;
        public boolean exclude;
        public boolean mute = true;

        public void sanitize() {
            this.name = SoundDetectorSettings.text(this.name, 80, "Expected area");
            this.dimension = SoundDetectorSettings.text(this.dimension, 128, "");
            this.x = SoundDetectorSettings.finite(this.x, -3.0E7, 3.0E7, 0.0);
            this.y = SoundDetectorSettings.finite(this.y, -4096.0, 4096.0, 0.0);
            this.z = SoundDetectorSettings.finite(this.z, -3.0E7, 3.0E7, 0.0);
            this.radius = SoundDetectorSettings.finite(this.radius, 1.0, 512.0, 16.0);
        }

        public boolean contains(double px, double py, double pz, String world) {
            return (this.dimension.isEmpty() || this.dimension.equals(world)) && (px - this.x) * (px - this.x) + (py - this.y) * (py - this.y) + (pz - this.z) * (pz - this.z) <= this.radius * this.radius;
        }
    }
}

