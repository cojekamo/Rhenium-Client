/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2248
 *  net.minecraft.class_2281
 *  net.minecraft.class_2336
 *  net.minecraft.class_2428
 *  net.minecraft.class_2480
 *  net.minecraft.class_2498
 *  net.minecraft.class_2665
 *  net.minecraft.class_2680
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3709
 *  net.minecraft.class_6880
 *  net.minecraft.class_7923
 */
package dev.donut.client.sound;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2248;
import net.minecraft.class_2281;
import net.minecraft.class_2336;
import net.minecraft.class_2428;
import net.minecraft.class_2480;
import net.minecraft.class_2498;
import net.minecraft.class_2665;
import net.minecraft.class_2680;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3709;
import net.minecraft.class_6880;
import net.minecraft.class_7923;

@Environment(value=EnvType.CLIENT)
public final class SoundCatalog {
    private static final Classification UNKNOWN = new Classification("custom", "unknown", "Unclassified sound", 0);
    private static volatile Map<String, Classification> sounds = Map.of();
    private static volatile Map<String, Set<String>> candidates = Map.of();
    private static volatile List<Coverage> coverage = List.of();

    private SoundCatalog() {
    }

    public static synchronized void rebuild() {
        HashMap<String, Classification> nextSounds = new HashMap<String, Classification>();
        HashMap<String, Set<String>> nextCandidates = new HashMap<String, Set<String>>();
        ArrayList<Coverage> nextCoverage = new ArrayList<Coverage>();
        for (class_2248 block : class_7923.field_41175) {
            String blockId = class_7923.field_41175.method_10221((Object)block).toString();
            TreeMap<String, Set<String>> actions = new TreeMap<String, Set<String>>();
            Set<class_2498> types = Collections.newSetFromMap(new IdentityHashMap());
            for (class_2680 state : block.method_9595().method_11662()) {
                types.add(state.method_26231());
            }
            for (class_2498 type : types) {
                SoundCatalog.material(nextSounds, nextCandidates, actions, blockId, "break", type.method_10595(), 25);
                SoundCatalog.material(nextSounds, nextCandidates, actions, blockId, "place", type.method_10598(), 25);
                SoundCatalog.material(nextSounds, nextCandidates, actions, blockId, "hit", type.method_10596(), 10);
                SoundCatalog.material(nextSounds, nextCandidates, actions, blockId, "step", type.method_10594(), 10);
                SoundCatalog.material(nextSounds, nextCandidates, actions, blockId, "fall", type.method_10593(), 10);
            }
            TreeMap stableActions = new TreeMap();
            actions.forEach((key, value) -> stableActions.put(key, value.stream().sorted().toList()));
            String status = block instanceof class_2281 || block instanceof class_2336 || block instanceof class_2480 || block instanceof class_2665 || block instanceof class_2428 || block instanceof class_3709 ? "Explicit block-event decoder; live-server delivery unverified" : "Material actions indexed; special/autonomous/ambient routes require individual review";
            nextCoverage.add(new Coverage(blockId, block.getClass().getName(), block.method_9595().method_11662().size(), Map.copyOf(stableActions), block.method_9564().method_26215() ? "Air: no block interaction sound inferred" : status));
        }
        for (Field field : class_3417.class.getFields()) {
            if (!Modifier.isStatic(field.getModifiers())) continue;
            try {
                Classification special;
                class_3414 sound;
                class_6880 holder;
                Object object;
                class_3414 event;
                class_3414 sound2;
                Object value2 = field.get(null);
                Object object2 = value2 instanceof class_3414 ? (sound2 = (class_3414)value2) : (event = value2 instanceof class_6880 && (object = (holder = (class_6880)value2).comp_349()) instanceof class_3414 ? (sound = (class_3414)object) : null);
                if (event == null || (special = SoundCatalog.builtin(field.getName())) == null || special.score() == 0 && nextSounds.containsKey(SoundCatalog.id(event))) continue;
                nextSounds.put(SoundCatalog.id(event), special);
            }
            catch (IllegalAccessException illegalAccessException) {
                // empty catch block
            }
        }
        HashMap stableCandidates = new HashMap();
        nextCandidates.forEach((key, value) -> stableCandidates.put(key, Set.copyOf(value)));
        sounds = Map.copyOf(nextSounds);
        candidates = Map.copyOf(stableCandidates);
        coverage = nextCoverage.stream().sorted(Comparator.comparing(Coverage::blockId)).toList();
    }

    private static void material(Map<String, Classification> target, Map<String, Set<String>> reverse, Map<String, Set<String>> actions, String block, String action, class_3414 event, int score) {
        String id = SoundCatalog.id(event);
        boolean movement = action.equals("step") || action.equals("fall");
        target.putIfAbsent(id, new Classification(movement ? "movement" : "building", "building." + action, SoundCatalog.humanize(id.substring(id.indexOf(58) + 1)), score));
        reverse.computeIfAbsent(id, key -> new HashSet()).add(block);
        actions.computeIfAbsent(action, key -> new HashSet()).add(id);
    }

    private static Classification builtin(String field) {
        if (Set.of("CHEST_OPEN", "ENDER_CHEST_OPEN", "BARREL_OPEN", "SHULKER_BOX_OPEN", "COPPER_CHEST_OPEN", "COPPER_CHEST_WEATHERED_OPEN", "COPPER_CHEST_OXIDIZED_OPEN").contains(field)) {
            return SoundCatalog.c("containers", "container.open", "Container opened", 50);
        }
        if (Set.of("CHEST_CLOSE", "ENDER_CHEST_CLOSE", "BARREL_CLOSE", "SHULKER_BOX_CLOSE", "COPPER_CHEST_CLOSE", "COPPER_CHEST_WEATHERED_CLOSE", "COPPER_CHEST_OXIDIZED_CLOSE").contains(field)) {
            return SoundCatalog.c("containers", "container.close", "Container closed", 50);
        }
        if (field.equals("PISTON_EXTEND")) {
            return SoundCatalog.c("machinery", "piston.extend", "Piston extended", 15);
        }
        if (field.equals("PISTON_CONTRACT")) {
            return SoundCatalog.c("machinery", "piston.retract", "Piston retracted", 15);
        }
        if (field.startsWith("NOTE_BLOCK_")) {
            return SoundCatalog.c("music", "note.play", "Note block played", 15);
        }
        if (field.equals("BELL_BLOCK") || field.equals("BELL_RESONATE")) {
            return SoundCatalog.c("music", "bell.ring", "Bell rang", 15);
        }
        if (Set.of("CRAFTER_CRAFT", "CRAFTER_FAIL").contains(field)) {
            return SoundCatalog.c("machinery", "crafter." + (field.endsWith("FAIL") ? "fail" : "craft"), SoundCatalog.humanize(field), 15);
        }
        if (Set.of("DISPENSER_DISPENSE", "DISPENSER_FAIL", "DISPENSER_LAUNCH").contains(field)) {
            return SoundCatalog.c("machinery", field.endsWith("FAIL") ? "dispenser.fail" : "dispenser.dispense", SoundCatalog.humanize(field), 15);
        }
        if (Set.of("ANVIL_USE", "GRINDSTONE_USE", "SMITHING_TABLE_USE", "STONECUTTER_TAKE_RESULT", "LOOM_TAKE_RESULT", "UI_CARTOGRAPHY_TABLE_TAKE_RESULT", "ENCHANTMENT_TABLE_USE").contains(field)) {
            return SoundCatalog.c("workstations", "workstation." + field.toLowerCase(Locale.ROOT), SoundCatalog.humanize(field), 50);
        }
        if (Set.of("ANVIL_LAND", "ANVIL_BREAK").contains(field)) {
            return SoundCatalog.c("building", "anvil.land", SoundCatalog.humanize(field), 25);
        }
        if (field.startsWith("CHISELED_BOOKSHELF_") && (field.contains("INSERT") || field.contains("PICKUP")) || field.startsWith("SHELF_") && Set.of("SHELF_PLACE_ITEM", "SHELF_TAKE_ITEM", "SHELF_SINGLE_SWAP", "SHELF_MULTI_SWAP").contains(field)) {
            return SoundCatalog.c("containers", "shelf.interact", SoundCatalog.humanize(field), 50);
        }
        if (Set.of("DECORATED_POT_INSERT", "DECORATED_POT_INSERT_FAIL").contains(field)) {
            return SoundCatalog.c("containers", "pot.interact", SoundCatalog.humanize(field), 50);
        }
        if ((field.contains("DOOR_") || field.contains("TRAPDOOR_") || field.contains("FENCE_GATE_")) && (field.endsWith("OPEN") || field.endsWith("CLOSE"))) {
            return SoundCatalog.c("switches", field.endsWith("OPEN") ? "door.open" : "door.close", SoundCatalog.humanize(field), 30);
        }
        if (field.equals("LEVER_CLICK") || field.endsWith("BUTTON_CLICK_ON") || field.endsWith("BUTTON_CLICK_OFF") || field.endsWith("PRESSURE_PLATE_CLICK_ON") || field.endsWith("PRESSURE_PLATE_CLICK_OFF") || field.startsWith("TRIPWIRE_") && !field.endsWith("DETACH")) {
            return SoundCatalog.c("switches", "switch.toggle", SoundCatalog.humanize(field), 25);
        }
        if (Set.of("GENERIC_EXPLODE", "RESPAWN_ANCHOR_DEPLETE").contains(field)) {
            return SoundCatalog.c("explosions", "explosion", SoundCatalog.humanize(field), 55);
        }
        if (field.startsWith("PLAYER_ATTACK_") || field.equals("PLAYER_HURT") || field.equals("PLAYER_DEATH")) {
            return SoundCatalog.c("combat", "combat.action", SoundCatalog.humanize(field), 35);
        }
        if (Set.of("ARROW_SHOOT", "CROSSBOW_SHOOT", "SHIELD_BLOCK").contains(field)) {
            return SoundCatalog.c("combat", "combat.action", SoundCatalog.humanize(field), 35);
        }
        if (Set.of("GENERIC_EAT", "GENERIC_DRINK", "PLAYER_BURP").contains(field)) {
            return SoundCatalog.c("farming", "item.consume", SoundCatalog.humanize(field), 25);
        }
        if (field.equals("FISHING_BOBBER_THROW")) {
            return SoundCatalog.c("farming", "fishing.cast", "Fishing line cast", 25);
        }
        if (field.equals("FIREWORK_ROCKET_LAUNCH")) {
            return SoundCatalog.c("transport", "firework.launch", "Firework launched", 25);
        }
        if (field.startsWith("VILLAGER_WORK_") || field.equals("VILLAGER_AMBIENT") || field.startsWith("BEE_") || field.startsWith("FURNACE_") || field.startsWith("BLASTFURNACE_") || field.equals("SMOKER_SMOKE") || field.startsWith("AMBIENT_") || field.startsWith("WEATHER_") || field.startsWith("DRIED_GHAST_") && field.contains("AMBIENT")) {
            return SoundCatalog.c("natural", "environment", SoundCatalog.humanize(field), 0);
        }
        if (Set.of("BEEHIVE_SHEAR", "BOTTLE_FILL", "BOTTLE_EMPTY", "BUCKET_FILL", "BUCKET_EMPTY", "SHEEP_SHEAR").contains(field)) {
            return SoundCatalog.c("farming", "farming.interact", SoundCatalog.humanize(field), 30);
        }
        if (field.startsWith("SCULK_SENSOR_") || field.startsWith("SCULK_SHRIEKER_") || field.startsWith("TRIAL_SPAWNER_") || field.startsWith("VAULT_")) {
            return SoundCatalog.c("sculk", "generated.activity", SoundCatalog.humanize(field), 0);
        }
        return null;
    }

    public static Classification classify(String soundId) {
        return sounds.getOrDefault(soundId, UNKNOWN);
    }

    public static Set<String> candidates(String soundId) {
        return candidates.getOrDefault(soundId, Set.of());
    }

    public static List<Coverage> coverage() {
        return coverage;
    }

    public static String id(class_3414 sound) {
        return sound.comp_3319().toString();
    }

    public static String blockId(class_2248 block) {
        return class_7923.field_41175.method_10221((Object)block).toString();
    }

    public static Classification c(String category, String action, String label, int score) {
        return new Classification(category, action, label, score);
    }

    public static String humanize(String text) {
        String plain = text.replace('_', ' ').replace('.', ' ').toLowerCase(Locale.ROOT);
        return plain.isEmpty() ? "Unknown" : Character.toUpperCase(plain.charAt(0)) + plain.substring(1);
    }

    public static void exportCoverage(Path destination) throws IOException {
        Path parent = destination.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent, new FileAttribute[0]);
        }
        Files.writeString(destination, (CharSequence)new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("gameVersion", "1.21.11", "blocks", coverage, "notes", "Material index is exhaustive for registered states; special routes and actual server delivery require fixture review.")), StandardCharsets.UTF_8, new OpenOption[0]);
    }

    @Environment(value=EnvType.CLIENT)
    public record Coverage(String blockId, String implementation, int stateCount, Map<String, List<String>> materialActions, String specialActionStatus) {
    }

    @Environment(value=EnvType.CLIENT)
    public record Classification(String category, String actionKey, String label, int score) {
    }
}

