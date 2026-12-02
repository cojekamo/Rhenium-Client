/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1041
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_3675$class_307
 *  org.lwjgl.glfw.GLFW
 */
package dev.donut.client.input;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1041;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import org.lwjgl.glfw.GLFW;

@Environment(value=EnvType.CLIENT)
public final class ModuleKeybinds {
    public static final int FIRST_MODULE = 2;
    public static final int CRYSTAL_AURA = 15;
    public static final int AUTO_TOTEM = 16;
    public static final int ANCHOR_MACRO = 17;
    public static final int TRIGGERBOT = 18;
    public static final int AIM_ASSIST = 19;
    public static final int PLAYER_ESP = 20;
    public static final int TIME_CHANGER = 21;
    public static final int MODULE_COUNT = 20;
    public static final int MODULE_LIMIT = 22;
    private static final class_304[] BINDINGS = new class_304[22];
    private static final boolean[] pressed = new boolean[BINDINGS.length];
    private static final Set<class_3675.class_306> heldInputs = new HashSet<class_3675.class_306>();
    private static boolean discardNextTick;

    private ModuleKeybinds() {
    }

    public static void initialize(class_304 freecam, class_304 autoBuilder, class_304 chunkFinder, class_304 fullbright, class_304 fly, class_304 progressBar, class_304 nameHider, class_304 hotbar, class_304 amethyst, class_304 lightDebug, class_304 soundDetector, class_304 blockEsp, class_304 staffDetector, class_304 crystalAura, class_304 autoTotem, class_304 anchorMacro, class_304 triggerbot, class_304 aimAssist, class_304 playerEsp, class_304 timeChanger) {
        Arrays.fill(BINDINGS, null);
        ModuleKeybinds.BINDINGS[2] = freecam;
        ModuleKeybinds.BINDINGS[3] = autoBuilder;
        ModuleKeybinds.BINDINGS[4] = chunkFinder;
        ModuleKeybinds.BINDINGS[5] = fullbright;
        ModuleKeybinds.BINDINGS[6] = fly;
        ModuleKeybinds.BINDINGS[7] = progressBar;
        ModuleKeybinds.BINDINGS[8] = nameHider;
        ModuleKeybinds.BINDINGS[9] = hotbar;
        ModuleKeybinds.BINDINGS[10] = amethyst;
        ModuleKeybinds.BINDINGS[11] = lightDebug;
        ModuleKeybinds.BINDINGS[12] = soundDetector;
        ModuleKeybinds.BINDINGS[13] = blockEsp;
        ModuleKeybinds.BINDINGS[14] = staffDetector;
        ModuleKeybinds.BINDINGS[15] = crystalAura;
        ModuleKeybinds.BINDINGS[16] = autoTotem;
        ModuleKeybinds.BINDINGS[17] = anchorMacro;
        ModuleKeybinds.BINDINGS[18] = triggerbot;
        ModuleKeybinds.BINDINGS[19] = aimAssist;
        ModuleKeybinds.BINDINGS[20] = playerEsp;
        ModuleKeybinds.BINDINGS[21] = timeChanger;
        Arrays.fill(pressed, false);
        heldInputs.clear();
        discardNextTick = false;
    }

    public static class_304 mapping(int index) {
        return BINDINGS[index];
    }

    public static Map<String, String> profileSnapshot() {
        LinkedHashMap<String, String> keys = new LinkedHashMap<String, String>();
        for (class_304 mapping : BINDINGS) {
            if (mapping == null) continue;
            keys.put(mapping.method_1431(), mapping.method_1428());
        }
        return keys;
    }

    public static Map<class_304, class_3675.class_306> resolveProfile(Map<String, String> savedKeys) {
        LinkedHashMap<class_304, class_3675.class_306> keys = new LinkedHashMap<class_304, class_3675.class_306>();
        for (class_304 mapping : BINDINGS) {
            class_3675.class_306 key;
            block10: {
                if (mapping == null || !savedKeys.containsKey(mapping.method_1431())) continue;
                try {
                    key = class_3675.method_15981((String)savedKeys.get(mapping.method_1431()));
                }
                catch (RuntimeException e) {
                    throw new IllegalArgumentException("Invalid saved keybind for " + mapping.method_1431() + ".", e);
                }
                if (key.equals((Object)class_3675.field_16237)) break block10;
                switch (key.method_1442()) {
                    default: {
                        throw new MatchException(null, null);
                    }
                    case field_1668: {
                        if (!ModuleKeybinds.validKeySymbol(key.method_1444())) {
                            break;
                        }
                        break block10;
                    }
                    case field_1672: {
                        if (key.method_1444() < 0 || key.method_1444() > 7) {
                            break;
                        }
                        break block10;
                    }
                    case field_1671: {
                        if (key.method_1444() >= 0) break block10;
                    }
                }
                throw new IllegalArgumentException("Invalid saved keybind for " + mapping.method_1431() + ".");
            }
            keys.put(mapping, key);
        }
        return keys;
    }

    public static void applyProfile(class_310 client, Map<class_304, class_3675.class_306> keys) {
        if (keys.isEmpty()) {
            return;
        }
        ModuleKeybinds.suppressUntilReleased(client);
        keys.forEach(class_304::method_1422);
        Arrays.fill(pressed, false);
        class_304.method_1426();
        ModuleKeybinds.suppressUntilReleased(client);
        client.field_1690.method_1640();
    }

    public static void setKey(class_310 client, int index, class_3675.class_306 key) {
        class_304 mapping = ModuleKeybinds.mapping(index);
        if (mapping == null) {
            return;
        }
        mapping.method_1422(key);
        ModuleKeybinds.pressed[index] = false;
        mapping.method_23481(false);
        while (mapping.method_1436()) {
        }
        class_304.method_1426();
        client.field_1690.method_1640();
        if (!key.equals((Object)class_3675.field_16237)) {
            heldInputs.add(key);
        }
        discardNextTick = true;
    }

    public static boolean consumePress(class_310 client, int index) {
        class_304 mapping = ModuleKeybinds.mapping(index);
        if (mapping == null) {
            return false;
        }
        boolean clicked = false;
        while (mapping.method_1436()) {
            clicked = true;
        }
        boolean firstPress = clicked && !pressed[index];
        ModuleKeybinds.pressed[index] = ModuleKeybinds.isHeld(client, class_3675.method_15981((String)mapping.method_1428())) && (pressed[index] || clicked);
        return firstPress;
    }

    public static void suppressUntilReleased(class_310 client) {
        for (class_304 mapping : BINDINGS) {
            if (mapping == null) continue;
            ModuleKeybinds.rememberHeld(client, mapping);
            mapping.method_23481(false);
            while (mapping.method_1436()) {
            }
        }
        class_304 open = class_304.method_65807((String)"key.donut.open_gui");
        if (open != null) {
            ModuleKeybinds.rememberHeld(client, open);
        }
        discardNextTick = true;
    }

    private static void rememberHeld(class_310 client, class_304 mapping) {
        class_3675.class_306 key = class_3675.method_15981((String)mapping.method_1428());
        if (ModuleKeybinds.isHeld(client, key)) {
            heldInputs.add(key);
        }
    }

    public static boolean inputBlocked(class_310 client) {
        boolean blocked = client.field_1755 != null || discardNextTick || !heldInputs.isEmpty();
        discardNextTick = false;
        heldInputs.removeIf(key -> !ModuleKeybinds.isHeld(client, key));
        return blocked;
    }

    private static boolean isHeld(class_310 client, class_3675.class_306 key) {
        if (key.equals((Object)class_3675.field_16237)) {
            return false;
        }
        if (key.method_1442() == class_3675.class_307.field_1672) {
            return GLFW.glfwGetMouseButton((long)client.method_22683().method_4490(), (int)key.method_1444()) == 1;
        }
        if (key.method_1442() == class_3675.class_307.field_1668) {
            return class_3675.method_15987((class_1041)client.method_22683(), (int)key.method_1444());
        }
        for (int code = 32; code <= 348; ++code) {
            if (!ModuleKeybinds.validKeySymbol(code) || GLFW.glfwGetKeyScancode((int)code) != key.method_1444() || !class_3675.method_15987((class_1041)client.method_22683(), (int)code)) continue;
            return true;
        }
        return false;
    }

    private static boolean validKeySymbol(int code) {
        return code == 32 || code == 39 || code >= 44 && code <= 57 || code == 59 || code == 61 || code >= 65 && code <= 93 || code == 96 || code >= 161 && code <= 162 || code >= 256 && code <= 269 || code >= 280 && code <= 284 || code >= 290 && code <= 314 || code >= 320 && code <= 336 || code >= 340 && code <= 348;
    }
}

