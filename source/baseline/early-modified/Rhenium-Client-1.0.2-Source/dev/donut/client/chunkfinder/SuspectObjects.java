/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_1922
 *  net.minecraft.class_2231
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2260
 *  net.minecraft.class_2269
 *  net.minecraft.class_2312
 *  net.minecraft.class_2315
 *  net.minecraft.class_2336
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2363
 *  net.minecraft.class_2377
 *  net.minecraft.class_238
 *  net.minecraft.class_2401
 *  net.minecraft.class_2426
 *  net.minecraft.class_243
 *  net.minecraft.class_2457
 *  net.minecraft.class_2459
 *  net.minecraft.class_2480
 *  net.minecraft.class_2496
 *  net.minecraft.class_2537
 *  net.minecraft.class_265
 *  net.minecraft.class_2665
 *  net.minecraft.class_2680
 *  net.minecraft.class_2960
 *  net.minecraft.class_3708
 *  net.minecraft.class_4739
 *  net.minecraft.class_638
 *  net.minecraft.class_8886
 *  net.minecraft.class_8960
 */
package dev.donut.client.chunkfinder;

import dev.donut.client.chunkfinder.ActivityClues;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToIntFunction;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_2231;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2260;
import net.minecraft.class_2269;
import net.minecraft.class_2312;
import net.minecraft.class_2315;
import net.minecraft.class_2336;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2363;
import net.minecraft.class_2377;
import net.minecraft.class_238;
import net.minecraft.class_2401;
import net.minecraft.class_2426;
import net.minecraft.class_243;
import net.minecraft.class_2457;
import net.minecraft.class_2459;
import net.minecraft.class_2480;
import net.minecraft.class_2496;
import net.minecraft.class_2537;
import net.minecraft.class_265;
import net.minecraft.class_2665;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3708;
import net.minecraft.class_4739;
import net.minecraft.class_638;
import net.minecraft.class_8886;
import net.minecraft.class_8960;

@Environment(value=EnvType.CLIENT)
public final class SuspectObjects {
    public static final Icon CAVE_VINES_ICON = new Icon(null, class_2960.method_60656((String)"textures/block/cave_vines.png"), "Cave vines");

    public static Category category(class_2680 state) {
        class_2248 b = state.method_26204();
        if (b instanceof class_2336) {
            return Category.ENDER_STORAGE;
        }
        if (b instanceof class_4739 || b instanceof class_3708 || b instanceof class_2480) {
            return Category.CONTAINERS;
        }
        if (b instanceof class_2377) {
            return Category.HOPPERS;
        }
        if (b instanceof class_2665 || b instanceof class_2363 || b instanceof class_2315 || b instanceof class_2426 || b instanceof class_8886 || b instanceof class_2260) {
            return Category.MACHINES;
        }
        if (b instanceof class_2457 || b instanceof class_2312 || b instanceof class_2459 || b instanceof class_2401 || b instanceof class_2269 || b instanceof class_2231 || b instanceof class_2537 || b == class_2246.field_10002 || b == class_2246.field_10524 || b == class_2246.field_10429 || b == class_2246.field_22422) {
            return Category.REDSTONE;
        }
        if (b instanceof class_2496 || b instanceof class_8960) {
            return Category.SPAWNERS;
        }
        if (b == class_2246.field_27159 || b == class_2246.field_27160 || ActivityClues.kind(state) == ActivityClues.Kind.AMETHYST) {
            return Category.GEODES;
        }
        if (ActivityClues.kind(state) != null) {
            return Category.GROWTH;
        }
        return null;
    }

    public static Icon icon(class_2680 state) {
        if (state.method_27852(class_2246.field_10091)) {
            return Icon.item(class_1802.field_8725);
        }
        if (state.method_27852(class_2246.field_28675) || state.method_27852(class_2246.field_28676)) {
            return CAVE_VINES_ICON;
        }
        if (state.method_27852(class_2246.field_10463)) {
            return Icon.item(class_1802.field_17532);
        }
        if (state.method_27852(class_2246.field_10302)) {
            return Icon.item(class_1802.field_8116);
        }
        class_1792 item = state.method_26204().method_8389();
        return Icon.item(item == class_1802.field_8162 ? class_1802.field_27063 : item);
    }

    public static Marker block(Found found, class_638 level) {
        class_265 shape = found.state.method_26218((class_1922)level, found.pos);
        List<class_238> boxes = shape.method_1110() ? List.of(new class_238(found.pos)) : shape.method_1090().stream().map(b -> b.method_996(found.pos)).toList();
        class_238 bounds = boxes.getFirst();
        for (class_238 b2 : boxes) {
            bounds = bounds.method_991(b2);
        }
        Icon icon = SuspectObjects.icon(found.state);
        return new Marker(bounds, List.of(bounds), found.category, Map.of(icon, 1), icon.label());
    }

    public static List<Marker> geodes(Map<class_2338, Found> cells, int minimumClusters, int minimumMaturity, boolean includeImmature) {
        HashMap<class_2338, Found> remaining = new HashMap<class_2338, Found>(cells);
        ArrayList<Marker> result = new ArrayList<Marker>();
        ArrayDeque<class_2338> todo = new ArrayDeque<class_2338>();
        while (!remaining.isEmpty()) {
            int maturity;
            class_2338 start = remaining.keySet().iterator().next();
            todo.add(start);
            class_238 bounds = null;
            HashMap<Icon, Integer> counts = new HashMap<Icon, Integer>();
            int mature = 0;
            int small = 0;
            int medium = 0;
            int large = 0;
            int budding = 0;
            while (!todo.isEmpty()) {
                class_2338 pos = (class_2338)todo.removeFirst();
                Found cell = remaining.remove(pos);
                if (cell == null) continue;
                if (cell.state.method_27852(class_2246.field_27161)) {
                    ++mature;
                } else if (cell.state.method_27852(class_2246.field_27164)) {
                    ++small;
                } else if (cell.state.method_27852(class_2246.field_27163)) {
                    ++medium;
                } else if (cell.state.method_27852(class_2246.field_27162)) {
                    ++large;
                }
                if (cell.state.method_27852(class_2246.field_27160)) {
                    ++budding;
                }
                bounds = bounds == null ? new class_238(pos) : bounds.method_991(new class_238(pos));
                counts.merge(SuspectObjects.icon(cell.state), 1, Integer::sum);
                for (class_2350 d : class_2350.values()) {
                    class_2338 neighbor = pos.method_10093(d);
                    if (!remaining.containsKey(neighbor)) continue;
                    todo.addLast(neighbor);
                }
            }
            int buds = small + medium + large;
            int n = maturity = mature + buds == 0 ? 0 : 100 * mature / (mature + buds);
            if (!includeImmature && (budding <= 0 || mature < minimumClusters || maturity < minimumMaturity)) continue;
            result.add(new Marker(bounds, List.of(bounds), Category.GEODES, Map.copyOf(counts), "Amethyst formation", mature + " mature / " + buds + " buds - " + maturity + "% mature\n" + small + " small / " + medium + " medium / " + large + " large"));
        }
        return result;
    }

    public static List<Marker> plants(Map<class_2338, Found> cells, ToIntFunction<ActivityClues.Kind> threshold, boolean includeShort) {
        ArrayList<Marker> result = new ArrayList<Marker>();
        for (Map.Entry<class_2338, Found> entry : cells.entrySet()) {
            Found cell;
            ActivityClues.Kind kind = ActivityClues.kind(entry.getValue().state);
            Found below = cells.get(entry.getKey().method_10074());
            if (below != null && ActivityClues.kind(below.state) == kind) continue;
            HashMap<Icon, Integer> counts = new HashMap<Icon, Integer>();
            int length = 0;
            class_2338 cursor = entry.getKey();
            while ((cell = cells.get(cursor)) != null && ActivityClues.kind(cell.state) == kind) {
                counts.merge(SuspectObjects.icon(cell.state), 1, Integer::sum);
                ++length;
                cursor = cursor.method_10084();
            }
            if (!includeShort && length < threshold.applyAsInt(kind)) continue;
            class_238 box = new class_238(entry.getKey()).method_991(new class_238(cursor.method_10074()));
            result.add(new Marker(box, List.of(box), Category.GROWTH, Map.copyOf(counts), kind.label + " growth", length + " blocks long - threshold " + threshold.applyAsInt(kind)));
        }
        return result;
    }

    public static Focus focus(List<Marker> markers, class_243 eye, class_243 direction, double range) {
        Marker best = null;
        double bestDistance = Double.MAX_VALUE;
        boolean exactBest = false;
        class_243 end = eye.method_1019(direction.method_1021(range));
        for (Marker marker : markers) {
            Optional close;
            if (marker.bounds.method_49271(eye) > range * range) continue;
            Optional exact = marker.bounds.method_992(eye, end);
            boolean hit = exact.isPresent() || marker.bounds.method_1006(eye);
            Optional optional = close = hit ? exact : marker.bounds.method_1014(Math.min(2.0, Math.sqrt(marker.bounds.method_49271(eye)) * 0.035) + 0.15).method_992(eye, end);
            if (!hit && close.isEmpty()) continue;
            double distance = close.map(arg_0 -> ((class_243)eye).method_1022(arg_0)).orElse(0.0);
            if (best != null && (!hit || exactBest) && (hit != exactBest || !(distance < bestDistance))) continue;
            best = marker;
            bestDistance = distance;
            exactBest = hit;
        }
        if (best == null) {
            return null;
        }
        ArrayList<Marker> nearby = new ArrayList<Marker>();
        class_238 neighborhood = best.bounds.method_1014(12.0);
        for (Marker marker : markers) {
            if (!marker.bounds.method_994(neighborhood) || !(marker.bounds.method_49271(eye) <= range * range)) continue;
            nearby.add(marker);
        }
        return new Focus(best, List.copyOf(nearby), Math.sqrt(best.bounds.method_49271(eye)));
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Category {
        CONTAINERS("Containers", -13740),
        ENDER_STORAGE("Ender chests", -4748545),
        HOPPERS("Hoppers", -11409921),
        MACHINES("Machines", -27571),
        REDSTONE("Redstone", -43907),
        SPAWNERS("Spawners", -39951),
        DISPLAYS("Armor / displays", -9394433),
        GEODES("Amethyst", -3040257),
        GROWTH("Growth / bees", -7211669),
        ANOMALIES("Light anomalies", -854659);

        public final String label;
        public final int color;

        private Category(String label, int color) {
            this.label = label;
            this.color = color;
        }

        public String id() {
            return this.name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Icon(class_1792 item, class_2960 texture, String label) {
        public static Icon item(class_1792 item) {
            return new Icon(item, null, item.method_7854().method_7964().getString());
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Found(class_2338 pos, class_2680 state, Category category) {
    }

    @Environment(value=EnvType.CLIENT)
    public record Marker(class_238 bounds, List<class_238> shapes, Category category, Map<Icon, Integer> icons, String label, String detail) {
        public Marker(class_238 bounds, List<class_238> shapes, Category category, Map<Icon, Integer> icons, String label) {
            this(bounds, shapes, category, icons, label, "");
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Focus(Marker target, List<Marker> nearby, double distance) {
    }
}

