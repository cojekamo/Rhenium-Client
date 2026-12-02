/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.spectrebuilder;

import dev.donut.client.spectrebuilder.Schematic;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public record MaterialPlan(List<Row> rows, List<String> unresolved, long storageSlots, long shulkers) {
    public static MaterialPlan calculate(Map<String, Long> stateCounts, Resolver resolver) {
        TreeMap<String, Row> totals = new TreeMap<String, Row>();
        ArrayList<CallSite> unresolved = new ArrayList<CallSite>();
        for (Map.Entry<String, Long> e : stateCounts.entrySet()) {
            try {
                Supply s = resolver.resolve(e.getKey());
                if (s.units == 0) continue;
                long count = Math.multiplyExact((long)e.getValue(), s.units);
                Row old = (Row)totals.get(s.item);
                if (old != null && (old.maxStack != s.maxStack || old.packable != s.packable)) {
                    throw new IllegalArgumentException("Inconsistent item properties");
                }
                totals.put(s.item, new Row(s.item, Math.addExact(old == null ? 0L : old.required, count), s.maxStack, s.packable));
            }
            catch (Exception ex) {
                unresolved.add((CallSite)((Object)(String.valueOf(e.getValue()) + " x " + e.getKey() + ": " + ex.getMessage())));
            }
        }
        long slots = totals.values().stream().filter(Row::packable).mapToLong(r -> (r.required + (long)r.maxStack - 1L) / (long)r.maxStack).sum();
        return new MaterialPlan(List.copyOf(totals.values()), List.copyOf(unresolved), slots, (slots + 26L) / 27L);
    }

    public static Map<String, Long> countStates(List<Schematic.Block> blocks) {
        TreeMap<String, Long> counts = new TreeMap<String, Long>();
        for (Schematic.Block b : blocks) {
            counts.merge(b.state(), 1L, Long::sum);
        }
        return counts;
    }

    @Environment(value=EnvType.CLIENT)
    public static interface Resolver {
        public Supply resolve(String var1) throws Exception;
    }

    @Environment(value=EnvType.CLIENT)
    public record Supply(String item, int maxStack, int units, boolean packable) {
        public Supply {
            if (maxStack < 1 || units < 0) {
                throw new IllegalArgumentException("Invalid supply");
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Row(String item, long required, int maxStack, boolean packable) {
    }
}

