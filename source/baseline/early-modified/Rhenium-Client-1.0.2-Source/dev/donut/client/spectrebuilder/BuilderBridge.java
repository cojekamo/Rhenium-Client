/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_7923
 */
package dev.donut.client.spectrebuilder;

import dev.donut.client.autobuild.LitematicLoader;
import dev.donut.client.autobuild.Schematic;
import dev.donut.client.spectrebuilder.BuilderMaterials;
import dev.donut.client.spectrebuilder.MaterialPlan;
import dev.donut.client.spectrebuilder.Schematic;
import dev.donut.client.spectrebuilder.SchematicReader;
import dev.donut.client.spectrebuilder.SupplyDepotPlan;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.TreeMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_7923;

@Environment(value=EnvType.CLIENT)
public final class BuilderBridge {
    private BuilderBridge() {
    }

    public static String stateText(class_2680 state) {
        String id = class_7923.field_41175.method_10221((Object)state.method_26204()).toString();
        StringJoiner props = new StringJoiner(",");
        state.method_28501().stream().sorted(Comparator.comparing(class_2769::method_11899)).forEach(p -> props.add(p.method_11899() + "=" + BuilderBridge.propertyName(state, p)));
        return id + (String)(state.method_28501().isEmpty() ? "" : "[" + String.valueOf(props) + "]");
    }

    private static <T extends Comparable<T>> String propertyName(class_2680 state, class_2769<T> property) {
        return property.method_11901(state.method_11654(property));
    }

    public static dev.donut.client.autobuild.Schematic load(Path file) throws IOException {
        if (file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".litematic")) {
            return LitematicLoader.load(file);
        }
        try {
            int maxX;
            int minX;
            Schematic source = SchematicReader.read(file);
            int minY = minX = Integer.MAX_VALUE;
            int minZ = minX;
            int maxY = maxX = Integer.MIN_VALUE;
            int maxZ = maxX;
            for (Schematic.Region region : source.regions()) {
                minX = Math.min(minX, region.min().x());
                minY = Math.min(minY, region.min().y());
                minZ = Math.min(minZ, region.min().z());
                maxX = Math.max(maxX, Math.addExact(region.min().x(), region.width()));
                maxY = Math.max(maxY, Math.addExact(region.min().y(), region.height()));
                maxZ = Math.max(maxZ, Math.addExact(region.min().z(), region.length()));
            }
            int w = Math.subtractExact(maxX, minX);
            int h = Math.subtractExact(maxY, minY);
            int l = Math.subtractExact(maxZ, minZ);
            if (w > 65536 || h > 65536 || l > 65536) {
                throw new IOException("Schematic bounds exceed 65536 blocks");
            }
            ArrayList<Schematic.Block> blocks = new ArrayList<Schematic.Block>();
            for (Schematic.Block block : source.blocks()) {
                class_2680 state = BuilderMaterials.state(block.state());
                if (state.method_26215()) continue;
                blocks.add(new Schematic.Block(new class_2338(Math.subtractExact(block.pos().x(), minX), Math.subtractExact(block.pos().y(), minY), Math.subtractExact(block.pos().z(), minZ)), state, null));
            }
            if (blocks.isEmpty()) {
                throw new IOException("Schematic contains no non-air blocks");
            }
            return new dev.donut.client.autobuild.Schematic(source.name(), blocks, new class_2338(w, h, l), source.regions().size(), List.of("Sponge offset normalized to the minimum corner. Position the preview before starting.", "Block states are preserved. Container contents, entities and scheduled ticks are not constructed."));
        }
        catch (ArithmeticException | IllegalArgumentException e) {
            throw new IOException("Invalid schematic: " + e.getMessage(), e);
        }
    }

    public static MaterialPlan materials(dev.donut.client.autobuild.Schematic schematic) {
        TreeMap<String, Long> counts = new TreeMap<String, Long>();
        for (Schematic.Block block : schematic.blocks()) {
            counts.merge(BuilderBridge.stateText(block.state()), 1L, Long::sum);
        }
        return MaterialPlan.calculate(counts, BuilderMaterials::supply);
    }

    public static String packingSummary(dev.donut.client.autobuild.Schematic schematic) {
        MaterialPlan materials = BuilderBridge.materials(schematic);
        SupplyDepotPlan packing = SupplyDepotPlan.pack(materials);
        StringBuilder text = new StringBuilder("SPECTRE MATERIAL PLAN\n\n");
        text.append(materials.storageSlots()).append(" storage slots / ").append(packing.boxes()).append(" shulker boxes\n");
        text.append("Full schematic quantities, before inventory credit. Boxes travel separately. Waterlogged blocks need a reusable water bucket.\n\n");
        for (MaterialPlan.Row row : materials.rows()) {
            text.append(row.required()).append(" x ").append(row.item()).append(" / ").append((row.required() + (long)row.maxStack() - 1L) / (long)row.maxStack()).append(" stacks\n");
        }
        text.append("\nSHULKER PACKING\n");
        int shown = 0;
        for (SupplyDepotPlan.Slot slot : packing.slots()) {
            if (shown++ == 500) {
                text.append("Further slots omitted from this preview. Save the plan to retain all quantities.\n");
                break;
            }
            text.append("Box ").append(slot.box() + 1).append(" / slot ").append(slot.slot() + 1).append(": ").append(slot.count()).append(" x ").append(slot.item()).append('\n');
        }
        if (!packing.carrySeparately().isEmpty()) {
            text.append("\nCARRY SEPARATELY\n");
            for (MaterialPlan.Row row : packing.carrySeparately()) {
                text.append(row.required()).append(" x ").append(row.item()).append('\n');
            }
        }
        if (!materials.unresolved().isEmpty()) {
            text.append("\nMANUAL SETUP\n").append(String.join((CharSequence)"\n", materials.unresolved()));
        }
        return text.toString();
    }
}

