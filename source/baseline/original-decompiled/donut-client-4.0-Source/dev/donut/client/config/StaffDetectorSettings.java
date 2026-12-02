/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class StaffDetectorSettings {
    public static final int MAX_SERVERS = 64;
    public static final int MAX_STAFF = 128;
    public boolean enabled;
    public boolean favorite;
    public boolean showHud = true;
    public boolean chatAlerts = true;
    public boolean spectatorAlerts = true;
    public boolean invisibilityAlerts = true;
    public boolean vanishAlerts = true;
    public boolean completionChecks;
    public boolean rosterAlerts;
    public int nearbyRange = 64;
    public int completionIntervalSeconds = 10;
    public int requiredSamples = 3;
    public int evidenceSeconds = 30;
    public int alertCooldownSeconds = 30;
    public int maxHudRows = 4;
    public Map<String, List<Member>> rosters = new LinkedHashMap<String, List<Member>>();

    public static UUID parseUuid(String value) {
        if (value == null || !value.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")) {
            return null;
        }
        return UUID.fromString(value);
    }

    public static boolean validName(String value) {
        return value != null && value.matches("[A-Za-z0-9_]{1,16}");
    }

    public static String serverKey(String server) {
        if (server == null || server.isBlank()) {
            return "singleplayer";
        }
        String value = server.trim().toLowerCase(Locale.ROOT);
        return value.length() > 255 ? value.substring(0, 255) : value;
    }

    public List<Member> roster(String server) {
        return this.rosters.getOrDefault(StaffDetectorSettings.serverKey(server), List.of());
    }

    public boolean add(String server, String input) {
        String value = input == null ? "" : input.trim();
        UUID uuid = StaffDetectorSettings.parseUuid(value);
        if (uuid == null && !StaffDetectorSettings.validName(value)) {
            throw new IllegalArgumentException("Enter a Minecraft username or a full UUID.");
        }
        String key = StaffDetectorSettings.serverKey(server);
        if (!this.rosters.containsKey(key) && this.rosters.size() >= 64) {
            throw new IllegalArgumentException("The saved server limit has been reached.");
        }
        List members = this.rosters.computeIfAbsent(key, ignored -> new ArrayList());
        if (members.stream().anyMatch(member -> uuid != null ? uuid.equals(member.id()) : value.equalsIgnoreCase(member.name))) {
            return false;
        }
        if (members.size() >= 128) {
            throw new IllegalArgumentException("The staff list is full for this server.");
        }
        members.add(new Member(uuid == null ? "" : uuid.toString(), uuid == null ? value : ""));
        return true;
    }

    public void remove(String server, Member member) {
        String key = StaffDetectorSettings.serverKey(server);
        List<Member> members = this.rosters.get(key);
        if (members != null) {
            members.remove(member);
            if (members.isEmpty()) {
                this.rosters.remove(key);
            }
        }
    }

    public void sanitize() {
        this.nearbyRange = Math.clamp((long)this.nearbyRange, 8, 256);
        this.completionIntervalSeconds = Math.clamp((long)this.completionIntervalSeconds, 6, 120);
        this.requiredSamples = Math.clamp((long)this.requiredSamples, 2, 10);
        this.evidenceSeconds = Math.clamp((long)this.evidenceSeconds, 10, 180);
        this.alertCooldownSeconds = Math.clamp((long)this.alertCooldownSeconds, 10, 300);
        this.maxHudRows = Math.clamp((long)this.maxHudRows, 1, 8);
        LinkedHashMap<String, List<Member>> clean = new LinkedHashMap<String, List<Member>>();
        if (this.rosters != null) {
            block0: for (Map.Entry<String, List<Member>> entry : this.rosters.entrySet()) {
                if (clean.size() >= 64) break;
                if (entry.getKey() == null || entry.getValue() == null) continue;
                List members = clean.computeIfAbsent(StaffDetectorSettings.serverKey(entry.getKey()), ignored -> new ArrayList());
                for (Member member : entry.getValue()) {
                    String name;
                    if (members.size() >= 128) continue block0;
                    if (member == null) continue;
                    UUID uuid = member.id();
                    String string = name = member.name == null ? "" : member.name.trim();
                    if (!StaffDetectorSettings.validName(name)) {
                        name = "";
                    }
                    if (uuid == null && name.isEmpty()) continue;
                    String candidate = name;
                    if (members.stream().anyMatch(existing -> uuid != null && uuid.equals(existing.id()) || !candidate.isEmpty() && candidate.equalsIgnoreCase(existing.name))) continue;
                    member.uuid = uuid == null ? "" : uuid.toString();
                    member.name = name;
                    members.add(member);
                }
            }
        }
        clean.values().removeIf(List::isEmpty);
        this.rosters = clean;
    }

    @Environment(value=EnvType.CLIENT)
    public static final class Member {
        public String uuid = "";
        public String name = "";

        public Member() {
        }

        public Member(String uuid, String name) {
            this.uuid = uuid;
            this.name = name;
        }

        public UUID id() {
            return StaffDetectorSettings.parseUuid(this.uuid);
        }

        public String label() {
            return this.name.isEmpty() ? this.uuid : this.name;
        }
    }
}

