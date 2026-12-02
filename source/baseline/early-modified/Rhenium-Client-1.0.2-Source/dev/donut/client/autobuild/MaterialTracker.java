/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1661
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_2244
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2320
 *  net.minecraft.class_2323
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_2362
 *  net.minecraft.class_2482
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2742
 *  net.minecraft.class_2756
 *  net.minecraft.class_2758
 *  net.minecraft.class_2769
 *  net.minecraft.class_2771
 *  net.minecraft.class_2806
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_5545
 *  net.minecraft.class_5546
 *  net.minecraft.class_5553
 *  net.minecraft.class_5556
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  net.minecraft.class_7923
 */
package dev.donut.client.autobuild;

import dev.donut.client.autobuild.PlacementTransform;
import dev.donut.client.autobuild.Schematic;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1661;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2320;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2362;
import net.minecraft.class_2482;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2742;
import net.minecraft.class_2756;
import net.minecraft.class_2758;
import net.minecraft.class_2769;
import net.minecraft.class_2771;
import net.minecraft.class_2806;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5545;
import net.minecraft.class_5546;
import net.minecraft.class_5553;
import net.minecraft.class_5556;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_7923;

@Environment(value=EnvType.CLIENT)
public final class MaterialTracker {
    private static final class_2758[] COUNTS = new class_2758[]{class_2741.field_12536, class_2741.field_27220, class_2741.field_12543, class_2741.field_12509, class_2741.field_42835, class_2741.field_55829};

    private MaterialTracker() {
    }

    public static boolean matches(class_2680 desired, class_2680 actual) {
        return desired.equals((Object)actual);
    }

    public static boolean isLoaded(class_638 level, class_2338 pos) {
        return level != null && level.method_2935().method_2857(pos.method_10263() >> 4, pos.method_10260() >> 4, class_2806.field_12803, false) != null;
    }

    public static boolean isSecondary(class_2680 state) {
        class_2248 block = state.method_26204();
        return (block instanceof class_2323 || block instanceof class_2320) && state.method_11654((class_2769)class_2741.field_12533) == class_2756.field_12609 || block instanceof class_2244 && state.method_11654((class_2769)class_2244.field_9967) == class_2742.field_12560;
    }

    public static Requirement requirement(class_2680 state) {
        int count;
        class_1792 item = MaterialTracker.placementItem(state);
        int n = count = MaterialTracker.isSecondary(state) || state.method_26215() ? 0 : 1;
        if (count != 0) {
            if (state.method_26204() instanceof class_2482 && state.method_11654((class_2769)class_2482.field_11501) == class_2771.field_12682) {
                count = 2;
            }
            for (class_2758 property : COUNTS) {
                if (!state.method_28498((class_2769)property)) continue;
                count = (Integer)state.method_11654((class_2769)property);
            }
        }
        return new Requirement(item, count);
    }

    public static Requirement remaining(class_2680 desired, class_2680 actual) {
        Requirement all = MaterialTracker.requirement(desired);
        if (MaterialTracker.matches(desired, actual)) {
            return new Requirement(all.item(), 0);
        }
        if (all.item() == class_1802.field_8638 && (actual.method_26204() instanceof class_5546 || actual.method_26204() instanceof class_5556 || actual.method_26204() instanceof class_5553)) {
            return new Requirement(all.item(), 0);
        }
        if (desired.method_26204() instanceof class_5545 && (actual.method_26204() instanceof class_5545 || actual.method_27852(class_2246.field_10183) && (Integer)actual.method_11654((class_2769)class_2741.field_12505) == 0)) {
            return new Requirement(all.item(), 0);
        }
        if (desired.method_26204() instanceof class_2362 && actual.method_26204() instanceof class_2362) {
            return new Requirement(all.item(), 0);
        }
        if (desired.method_26204() != actual.method_26204()) {
            return all;
        }
        boolean onlyConfiguration = true;
        String blockName = class_7923.field_41175.method_10221((Object)desired.method_26204()).method_12832();
        for (class_2769 property : desired.method_28501()) {
            if (desired.method_11654(property).equals(actual.method_11654(property))) continue;
            String name = property.method_11899();
            if (blockName.equals("repeater") && name.equals("delay") || blockName.equals("comparator") && name.equals("mode") || blockName.equals("note_block") && name.equals("note") || property == class_2741.field_12508) continue;
            onlyConfiguration = false;
        }
        if (onlyConfiguration) {
            return new Requirement(all.item(), 0);
        }
        if (desired.method_26204() instanceof class_2482 && desired.method_11654((class_2769)class_2482.field_11501) == class_2771.field_12682 && actual.method_11654((class_2769)class_2482.field_11501) != class_2771.field_12682) {
            return new Requirement(all.item(), 1);
        }
        for (class_2758 count : COUNTS) {
            if (!desired.method_28498((class_2769)count)) continue;
            boolean compatible = true;
            for (class_2769 property : desired.method_28501()) {
                if (property == count || desired.method_11654(property).equals(actual.method_11654(property))) continue;
                compatible = false;
            }
            if (!compatible || (Integer)actual.method_11654((class_2769)count) >= (Integer)desired.method_11654((class_2769)count)) continue;
            return new Requirement(all.item(), (Integer)desired.method_11654((class_2769)count) - (Integer)actual.method_11654((class_2769)count));
        }
        return all;
    }

    public static Snapshot snapshot(class_310 client, Schematic schematic, PlacementTransform transform) {
        Scan scan = MaterialTracker.beginSnapshot(client, schematic, transform);
        while (!scan.advance(client, Integer.MAX_VALUE, Long.MAX_VALUE)) {
            if (!scan.cancelled()) continue;
            throw new IllegalStateException("World changed during material scan");
        }
        return scan.result();
    }

    public static Scan beginSnapshot(class_310 client, Schematic schematic, PlacementTransform transform) {
        return new Scan(client, schematic, transform);
    }

    private static boolean canCompleteInPlace(class_2680 desired, class_2680 actual) {
        return MaterialTracker.remaining(desired, actual).count() < MaterialTracker.requirement(desired).count();
    }

    private static class_2338 pairedPosition(class_2338 pos, class_2680 state) {
        if (MaterialTracker.isSecondary(state)) {
            return null;
        }
        if ((state.method_26204() instanceof class_2323 || state.method_26204() instanceof class_2320) && state.method_28498((class_2769)class_2741.field_12533)) {
            return pos.method_10084();
        }
        if (state.method_26204() instanceof class_2244) {
            return pos.method_10093((class_2350)state.method_11654((class_2769)class_2244.field_11177));
        }
        return null;
    }

    public static boolean isPaired(class_2680 state) {
        return state.method_26204() instanceof class_2323 || state.method_26204() instanceof class_2320 || state.method_26204() instanceof class_2244;
    }

    public static class_2338 primaryPosition(class_2338 pos, class_2680 secondary) {
        if (secondary.method_26204() instanceof class_2244) {
            return pos.method_10093(((class_2350)secondary.method_11654((class_2769)class_2244.field_11177)).method_10153());
        }
        return pos.method_10074();
    }

    private static class_1792 placementItem(class_2680 state) {
        String name;
        class_2248 block = state.method_26204();
        return switch (name = class_7923.field_41175.method_10221((Object)block).method_12832()) {
            case "redstone_wire" -> class_1802.field_8725;
            case "tripwire" -> class_1802.field_8276;
            case "water", "bubble_column" -> class_1802.field_8705;
            case "lava" -> class_1802.field_8187;
            case "powder_snow" -> class_1802.field_27876;
            case "water_cauldron", "lava_cauldron", "powder_snow_cauldron" -> class_1802.field_8638;
            case "wheat" -> class_1802.field_8317;
            case "carrots" -> class_1802.field_8179;
            case "potatoes" -> class_1802.field_8567;
            case "beetroots" -> class_1802.field_8309;
            case "cocoa" -> class_1802.field_8116;
            case "sweet_berry_bush" -> class_1802.field_16998;
            case "cave_vines", "cave_vines_plant" -> class_1802.field_28659;
            case "kelp_plant" -> class_1802.field_17532;
            case "bamboo_sapling" -> class_1802.field_8648;
            case "pumpkin_stem", "attached_pumpkin_stem" -> class_1802.field_46249;
            case "melon_stem", "attached_melon_stem" -> class_1802.field_46250;
            case "pitcher_crop" -> class_1802.field_43195;
            case "torchflower_crop" -> class_1802.field_42711;
            default -> block instanceof class_5545 ? class_1802.field_17534 : (block instanceof class_2362 ? class_1802.field_8074 : block.method_8389());
        };
    }

    private static String displayName(class_1792 item, class_2680 desired) {
        return item == class_1802.field_8162 ? "Blocks with no placement item" : item.method_63680().getString();
    }

    private static List<Requirement> supplemental(class_2680 state) {
        class_2362 pot;
        String name = class_7923.field_41175.method_10221((Object)state.method_26204()).method_12832();
        if (state.method_26204() instanceof class_5545) {
            String candle = name.substring(0, name.length() - "_cake".length());
            return List.of(new Requirement((class_1792)class_7923.field_41178.method_63535(class_2960.method_60656((String)candle)), 1));
        }
        class_2248 class_22482 = state.method_26204();
        if (class_22482 instanceof class_2362 && !(pot = (class_2362)class_22482).method_16231().method_9564().method_26215()) {
            return List.of(MaterialTracker.requirement(pot.method_16231().method_9564()));
        }
        if (name.equals("water_cauldron") || state.method_28498((class_2769)class_2741.field_12508) && ((Boolean)state.method_11654((class_2769)class_2741.field_12508)).booleanValue()) {
            return List.of(new Requirement(class_1802.field_8705, 1));
        }
        if (name.equals("lava_cauldron")) {
            return List.of(new Requirement(class_1802.field_8187, 1));
        }
        if (name.equals("powder_snow_cauldron")) {
            return List.of(new Requirement(class_1802.field_27876, 1));
        }
        return List.of();
    }

    private static boolean hasSupplement(class_2680 desired, class_2680 actual, class_1792 item) {
        if (MaterialTracker.matches(desired, actual)) {
            return true;
        }
        if (item == class_1802.field_8705 && actual.method_28498((class_2769)class_2741.field_12508)) {
            return actual.method_26204() == desired.method_26204() && (Boolean)actual.method_11654((class_2769)class_2741.field_12508) != false;
        }
        return actual.method_26204() == desired.method_26204() && (desired.method_26204() instanceof class_5545 || desired.method_26204() instanceof class_2362);
    }

    @Environment(value=EnvType.CLIENT)
    public record Requirement(class_1792 item, int count) {
    }

    @Environment(value=EnvType.CLIENT)
    public static final class Scan {
        private final Schematic schematic;
        private final PlacementTransform transform;
        private final class_638 world;
        private final class_746 player;
        private Map<class_1792, Totals> totals = new HashMap<class_1792, Totals>();
        private Map<class_2338, Schematic.Block> byPosition = new HashMap<class_2338, Schematic.Block>();
        private int indexPosition;
        private int blockPosition;
        private int correct;
        private int remaining;
        private int unknown;
        private int conflicts;
        private boolean cancelled;
        private Snapshot result;

        private Scan(class_310 client, Schematic schematic, PlacementTransform transform) {
            this.schematic = schematic;
            this.transform = transform;
            this.world = client.field_1687;
            this.player = client.field_1724;
            if (schematic == null) {
                this.result = new Snapshot(List.of(), 0, 0, 0, 0, 0);
            }
        }

        public Snapshot result() {
            return this.result;
        }

        public boolean cancelled() {
            return this.cancelled;
        }

        public int processedCells() {
            return this.indexPosition + this.blockPosition;
        }

        public double progress() {
            return this.schematic == null || this.schematic.blocks().isEmpty() ? 1.0 : (double)this.processedCells() / (double)(2L * (long)this.schematic.blocks().size());
        }

        public boolean matches(class_310 client, Schematic value, PlacementTransform placement) {
            return !this.cancelled && this.world == client.field_1687 && this.player == client.field_1724 && this.schematic == value && this.transform.equals(placement);
        }

        public void cancel() {
            this.cancelled = true;
            this.result = null;
            this.byPosition = Map.of();
            this.totals = Map.of();
        }

        public boolean advance(class_310 client, int maxCells, long maxNanos) {
            if (maxCells < 1 || maxNanos < 1L) {
                throw new IllegalArgumentException("Material scan budget must be positive");
            }
            if (this.cancelled) {
                return false;
            }
            if (this.world != client.field_1687 || this.player != client.field_1724) {
                this.cancel();
                return false;
            }
            if (this.result != null) {
                return true;
            }
            long started = System.nanoTime();
            int size = this.schematic.blocks().size();
            for (int visited = 0; visited < maxCells && System.nanoTime() - started < maxNanos; ++visited) {
                if (this.indexPosition < size) {
                    Schematic.Block block = this.schematic.blocks().get(this.indexPosition++);
                    if (!MaterialTracker.isPaired(block.state())) continue;
                    this.byPosition.put(block.pos(), block);
                    continue;
                }
                if (this.blockPosition >= size) break;
                this.accumulate(client, this.schematic.blocks().get(this.blockPosition++));
            }
            if (this.indexPosition == size && this.blockPosition == size) {
                this.result = this.finish(client);
                this.byPosition = Map.of();
                this.totals = Map.of();
            }
            return this.result != null;
        }

        private void accumulate(class_310 client, Schematic.Block block) {
            class_2680 actual;
            class_2338 pos = this.transform.apply(block.pos());
            class_2680 desired = this.transform.apply(block.state());
            boolean loaded = MaterialTracker.isLoaded(client.field_1687, pos);
            class_2680 class_26802 = actual = loaded ? client.field_1687.method_8320(pos) : null;
            if (!loaded) {
                ++this.unknown;
            } else if (MaterialTracker.matches(desired, actual)) {
                ++this.correct;
            } else {
                ++this.remaining;
                if (!actual.method_45474() && !MaterialTracker.canCompleteInPlace(desired, actual)) {
                    ++this.conflicts;
                }
            }
            Requirement required = MaterialTracker.requirement(desired);
            boolean orphanSecondary = false;
            if (required.count() == 0) {
                if (!MaterialTracker.isSecondary(block.state())) {
                    return;
                }
                class_2338 primaryPos = MaterialTracker.primaryPosition(block.pos(), block.state());
                Schematic.Block primary = this.byPosition.get(primaryPos);
                if (primary != null && primary.state().method_26204() == block.state().method_26204() && !MaterialTracker.isSecondary(primary.state()) && block.pos().equals((Object)MaterialTracker.pairedPosition(primary.pos(), primary.state()))) {
                    return;
                }
                required = new Requirement(required.item(), 1);
                orphanSecondary = true;
            }
            class_2338 otherLocal = MaterialTracker.pairedPosition(block.pos(), block.state());
            boolean pairMatches = true;
            if (otherLocal != null && this.byPosition.containsKey(otherLocal)) {
                class_2338 otherWorld = this.transform.apply(otherLocal);
                boolean otherLoaded = MaterialTracker.isLoaded(client.field_1687, otherWorld);
                loaded &= otherLoaded;
                pairMatches = otherLoaded && MaterialTracker.matches(this.transform.apply(this.byPosition.get(otherLocal).state()), client.field_1687.method_8320(otherWorld));
            }
            Totals row = this.totals.computeIfAbsent(required.item(), item -> new Totals((class_1792)item, MaterialTracker.displayName(item, desired)));
            row.total += required.count();
            if (!loaded) {
                row.unknown += required.count();
            } else {
                int need = orphanSecondary ? (MaterialTracker.matches(desired, actual) ? 0 : 1) : (pairMatches ? MaterialTracker.remaining(desired, actual).count() : required.count());
                row.remaining += need;
                row.correct += required.count() - need;
            }
            for (Requirement extra : MaterialTracker.supplemental(desired)) {
                Totals extraRow = this.totals.computeIfAbsent(extra.item(), item -> new Totals((class_1792)item, item.method_63680().getString()));
                extraRow.total += extra.count();
                if (!loaded) {
                    extraRow.unknown += extra.count();
                    continue;
                }
                if (MaterialTracker.hasSupplement(desired, actual, extra.item())) {
                    extraRow.correct += extra.count();
                    continue;
                }
                extraRow.remaining += extra.count();
            }
        }

        private Snapshot finish(class_310 client) {
            if (client.field_1724 != null) {
                class_1661 inventory = client.field_1724.method_31548();
                for (int slot = 0; slot < 36; ++slot) {
                    class_1799 stack = inventory.method_5438(slot);
                    Totals row = this.totals.get(stack.method_7909());
                    if (row == null || stack.method_7960()) continue;
                    if (slot < 9) {
                        row.hotbar += stack.method_7947();
                        continue;
                    }
                    row.inventory += stack.method_7947();
                }
            }
            ArrayList<Row> rows = new ArrayList<Row>();
            for (Totals row : this.totals.values()) {
                rows.add(new Row(row.item, row.name, row.total, row.correct, row.remaining, row.hotbar, row.inventory, Math.max(0, row.remaining - row.hotbar - row.inventory), row.unknown));
            }
            rows.sort(Comparator.comparing(Row::name, String.CASE_INSENSITIVE_ORDER));
            return new Snapshot(rows, this.schematic.blocks().size(), this.correct, this.remaining, this.unknown, this.conflicts);
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Snapshot(List<Row> rows, int totalBlocks, int correctBlocks, int remainingBlocks, int unknownBlocks, int conflicts) {
        public Snapshot {
            rows = List.copyOf(rows);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Totals {
        final class_1792 item;
        final String name;
        int total;
        int correct;
        int remaining;
        int hotbar;
        int inventory;
        int unknown;

        Totals(class_1792 item, String name) {
            this.item = item;
            this.name = name;
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Row(class_1792 item, String name, int total, int correct, int remaining, int hotbar, int inventory, int missing, int unknown) {
    }
}

