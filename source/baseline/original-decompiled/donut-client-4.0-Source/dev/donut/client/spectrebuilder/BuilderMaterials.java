/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2480
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_2960
 *  net.minecraft.class_7923
 */
package dev.donut.client.spectrebuilder;

import dev.donut.client.spectrebuilder.MaterialPlan;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2480;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

@Environment(value=EnvType.CLIENT)
public final class BuilderMaterials {
    public static class_2680 state(String text) {
        int open = text.indexOf(91);
        String id = open < 0 ? text : text.substring(0, open);
        class_2248 block = (class_2248)class_7923.field_41175.method_17966(class_2960.method_60654((String)id)).orElseThrow(() -> new IllegalArgumentException("Unknown block"));
        class_2680 state = block.method_9564();
        if (open >= 0) {
            if (!text.endsWith("]")) {
                throw new IllegalArgumentException("Invalid block properties");
            }
            HashSet<String> seen = new HashSet<String>();
            String props = text.substring(open + 1, text.length() - 1);
            for (String pair : props.isEmpty() ? new String[]{} : props.split(",")) {
                String[] kv = pair.split("=", -1);
                if (kv.length != 2 || !seen.add(kv[0])) {
                    throw new IllegalArgumentException("Invalid property");
                }
                class_2769 property = block.method_9595().method_11663(kv[0]);
                if (property == null) {
                    throw new IllegalArgumentException("Unknown property " + kv[0]);
                }
                state = BuilderMaterials.apply(state, property, kv[1]);
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> class_2680 apply(class_2680 state, class_2769<T> p, String value) {
        return (class_2680)state.method_11657(p, (Comparable)p.method_11900(value).orElseThrow(() -> new IllegalArgumentException("Unsupported property value")));
    }

    public static MaterialPlan.Supply supply(String text) {
        class_2680 state = BuilderMaterials.state(text);
        class_1792 item = state.method_26204().method_8389();
        int units = 1;
        if (state.method_27852(class_2246.field_10382) || state.method_27852(class_2246.field_10164)) {
            if ((Integer)state.method_11654((class_2769)class_2741.field_12538) != 0) {
                throw new IllegalArgumentException("Flowing fluid must be supplied by a source");
            }
            class_1792 bucket = state.method_27852(class_2246.field_10382) ? class_1802.field_8705 : class_1802.field_8187;
            return new MaterialPlan.Supply(class_7923.field_41178.method_10221((Object)bucket).toString(), 1, 1, true);
        }
        String id = class_7923.field_41175.method_10221((Object)state.method_26204()).toString();
        switch (id) {
            case "minecraft:redstone_wire": {
                class_1792 class_17922 = class_1802.field_8725;
                break;
            }
            case "minecraft:wall_torch": {
                class_1792 class_17922 = class_1802.field_8810;
                break;
            }
            case "minecraft:redstone_wall_torch": {
                class_1792 class_17922 = class_1802.field_8530;
                break;
            }
            case "minecraft:soul_wall_torch": {
                class_1792 class_17922 = class_1802.field_22001;
                break;
            }
            default: {
                class_1792 class_17922 = item = item;
            }
        }
        if (text.contains("half=upper") || text.contains("part=head")) {
            units = 0;
        }
        if (text.contains("type=double") && text.substring(0, text.indexOf(91)).endsWith("_slab")) {
            units = 2;
        }
        for (String property : List.of("candles", "pickles", "layers", "eggs")) {
            Comparable comparable;
            class_2769 p = state.method_26204().method_9595().method_11663(property);
            if (p == null || !((comparable = state.method_11654(p)) instanceof Integer)) continue;
            Integer n = (Integer)comparable;
            units = n;
        }
        if (item == class_1802.field_8162 && units != 0) {
            throw new IllegalArgumentException("Needs a placement recipe or manual setup");
        }
        return new MaterialPlan.Supply(class_7923.field_41178.method_10221((Object)item).toString(), item.method_7854().method_7914(), units, !(state.method_26204() instanceof class_2480));
    }
}

