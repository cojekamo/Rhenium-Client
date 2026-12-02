/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_155
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_2487
 *  net.minecraft.class_2499
 *  net.minecraft.class_2505
 *  net.minecraft.class_2507
 *  net.minecraft.class_2520
 *  net.minecraft.class_2591
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_2960
 *  net.minecraft.class_7923
 */
package dev.donut.client.autobuild;

import dev.donut.client.autobuild.MaterialTracker;
import dev.donut.client.autobuild.Schematic;
import java.io.BufferedInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_155;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_2520;
import net.minecraft.class_2591;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_2960;
import net.minecraft.class_7923;

@Environment(value=EnvType.CLIENT)
public final class LitematicLoader {
    public static final int MAX_BLOCKS = 1000000;
    public static final int MAX_VOLUME = 4000000;
    public static final long MAX_FILE_BYTES = 0x2000000L;
    public static final long MAX_NBT_BYTES = 0x8000000L;
    private static final int MAX_REGIONS = 512;
    private static final int MAX_AXIS = 8192;
    private static final int MAX_SPAN = 65536;

    private LitematicLoader() {
    }

    public static Schematic load(Path file) throws IOException {
        if (!file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".litematic")) {
            throw LitematicLoader.invalid("Choose a .litematic file");
        }
        if (!Files.isRegularFile(file, new LinkOption[0])) {
            throw LitematicLoader.invalid("Schematic file is missing");
        }
        long length = Files.size(file);
        if (length <= 0L || length > 0x2000000L) {
            throw LitematicLoader.invalid("File must be between 1 byte and 32 MiB");
        }
        try {
            class_2487 root;
            try (BufferedInputStream input = new BufferedInputStream(Files.newInputStream(file, new OpenOption[0]));){
                input.mark(2);
                int first = input.read();
                int second = input.read();
                input.reset();
                class_2505 account = new class_2505(0x8000000L, 64);
                root = first == 31 && second == 139 ? class_2507.method_10629((InputStream)input, (class_2505)account) : class_2507.method_10625((DataInput)new DataInputStream(input), (class_2505)account);
            }
            return LitematicLoader.read(root, file.getFileName().toString().replaceFirst("(?i)\\.litematic$", ""));
        }
        catch (IOException e) {
            throw e;
        }
        catch (RuntimeException e) {
            throw new IOException("Invalid or oversized .litematic: " + LitematicLoader.concise(e), e);
        }
    }

    public static Schematic read(class_2487 root, String fallbackName) throws IOException {
        String name;
        if (root == null) {
            throw LitematicLoader.invalid("Schematic has no root compound");
        }
        int version = LitematicLoader.integer(root, "Version");
        if (version < 4 || version > 7) {
            throw LitematicLoader.invalid("Unsupported Litematica version " + version + "; re-save using a current Litematica version");
        }
        int dataVersion = LitematicLoader.integer(root, "MinecraftDataVersion");
        if (dataVersion < 1451) {
            throw LitematicLoader.invalid("Pre-1.13 schematics must be converted in Litematica first");
        }
        if (dataVersion > class_155.method_16673().comp_4026().comp_4038()) {
            throw LitematicLoader.invalid("Schematic was saved by a newer Minecraft version");
        }
        class_2487 regionTags = LitematicLoader.compound(root, "Regions");
        if (regionTags.method_33133() || regionTags.method_10546() > 512) {
            throw LitematicLoader.invalid("Schematic must have 1\u2013512 regions");
        }
        LinkedHashSet<Object> warnings = new LinkedHashSet<Object>();
        if (dataVersion != class_155.method_16673().comp_4026().comp_4038()) {
            warnings.add("Older Minecraft data: block names and properties are validated; re-save in current Litematica if conversion is needed.");
        }
        ArrayList<Region> regions = new ArrayList<Region>();
        long totalVolume = 0L;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (String key : regionTags.method_10541().stream().sorted().toList()) {
            int bits;
            long needed;
            int sz;
            int sy;
            class_2487 tag = LitematicLoader.compound(regionTags, key);
            class_2338 position = LitematicLoader.position(LitematicLoader.compound(tag, "Position"));
            class_2338 signedSize = LitematicLoader.position(LitematicLoader.compound(tag, "Size"));
            int sx = LitematicLoader.axis(signedSize.method_10263());
            long volume = (long)sx * (long)(sy = LitematicLoader.axis(signedSize.method_10264())) * (long)(sz = LitematicLoader.axis(signedSize.method_10260()));
            if ((totalVolume += volume) > 4000000L) {
                throw LitematicLoader.invalid("Schematic exceeds 4,000,000 region cells");
            }
            class_2338 min = new class_2338(LitematicLoader.minimum(position.method_10263(), signedSize.method_10263()), LitematicLoader.minimum(position.method_10264(), signedSize.method_10264()), LitematicLoader.minimum(position.method_10260(), signedSize.method_10260()));
            minX = Math.min(minX, min.method_10263());
            minY = Math.min(minY, min.method_10264());
            minZ = Math.min(minZ, min.method_10260());
            maxX = Math.max(maxX, Math.addExact(min.method_10263(), sx - 1));
            maxY = Math.max(maxY, Math.addExact(min.method_10264(), sy - 1));
            maxZ = Math.max(maxZ, Math.addExact(min.method_10260(), sz - 1));
            class_2499 paletteNbt = LitematicLoader.list(tag, "BlockStatePalette");
            if (paletteNbt.isEmpty() || paletteNbt.size() > 65536) {
                throw LitematicLoader.invalid("Invalid palette in region " + key);
            }
            ArrayList<class_2680> palette = new ArrayList<class_2680>(paletteNbt.size());
            for (class_2520 entry : paletteNbt) {
                if (!(entry instanceof class_2487)) {
                    throw LitematicLoader.invalid("Non-compound palette entry in " + key);
                }
                class_2487 state = (class_2487)entry;
                palette.add(LitematicLoader.readState(state));
            }
            long[] packed = (long[])tag.method_10565("BlockStates").orElseThrow(() -> LitematicLoader.invalid("Missing BlockStates in " + key));
            if ((long)packed.length != (needed = (volume * (long)(bits = LitematicLoader.bitsForPalette(palette.size())) + 63L) / 64L)) {
                throw LitematicLoader.invalid("Wrong packed BlockStates length in " + key + ": expected " + needed);
            }
            HashMap<class_2338, class_2487> entities = new HashMap<class_2338, class_2487>();
            if (tag.method_10545("TileEntities")) {
                class_2499 tileTags = LitematicLoader.list(tag, "TileEntities");
                if ((long)tileTags.size() > volume) {
                    throw LitematicLoader.invalid("More block entities than region cells in " + key);
                }
                for (class_2520 entry : tileTags) {
                    if (!(entry instanceof class_2487)) {
                        throw LitematicLoader.invalid("Invalid block entity in " + key);
                    }
                    class_2487 entity = (class_2487)entry;
                    class_2338 local = LitematicLoader.position(entity);
                    if (local.method_10263() < 0 || local.method_10263() >= sx || local.method_10264() < 0 || local.method_10264() >= sy || local.method_10260() < 0 || local.method_10260() >= sz) {
                        throw LitematicLoader.invalid("Block entity outside region " + key);
                    }
                    if (entities.put(local, entity) == null) continue;
                    throw LitematicLoader.invalid("Duplicate block entity in region " + key);
                }
            }
            if (!entities.isEmpty()) {
                warnings.add("Stored block-entity data is retained but cannot be restored by ordinary block placement.");
            }
            if (!LitematicLoader.optionalCompoundList(tag, "Entities").isEmpty()) {
                warnings.add("Entities are not built automatically.");
            }
            if (!LitematicLoader.optionalCompoundList(tag, "PendingBlockTicks").isEmpty() || !LitematicLoader.optionalCompoundList(tag, "PendingFluidTicks").isEmpty()) {
                warnings.add("Scheduled redstone and fluid ticks are not restored.");
            }
            regions.add(new Region(key, min, sx, sy, sz, (int)volume, palette, packed, bits, entities));
        }
        class_2338 dimensions = new class_2338(LitematicLoader.span(minX, maxX), LitematicLoader.span(minY, maxY), LitematicLoader.span(minZ, maxZ));
        class_2338 minimum = new class_2338(minX, minY, minZ);
        HashMap<class_2338, Schematic.Block> blocks = new HashMap<class_2338, Schematic.Block>();
        int identicalOverlaps = 0;
        for (Region region : regions) {
            for (int index = 0; index < region.volume; ++index) {
                Schematic.Block placed;
                Schematic.Block previous;
                int id = LitematicLoader.packedIndex(region.packed, region.bits, index);
                if (id >= region.palette.size()) {
                    throw LitematicLoader.invalid("Out-of-range palette index in region " + region.name);
                }
                class_2680 state = region.palette.get(id);
                int x = index % region.sx;
                int y = index / (region.sx * region.sz);
                int z = index / region.sx % region.sz;
                class_2338 local = new class_2338(x, y, z);
                class_2487 entity = region.entities.get(local);
                if (entity != null) {
                    LitematicLoader.validateBlockEntity(state, entity, region.name);
                }
                if (state.method_26215()) continue;
                class_2338 normalized = region.minimum.method_10081((class_2382)local).method_10059((class_2382)minimum);
                if (entity != null) {
                    entity = entity.method_10553();
                    entity.method_10569("x", normalized.method_10263());
                    entity.method_10569("y", normalized.method_10264());
                    entity.method_10569("z", normalized.method_10260());
                }
                if ((previous = blocks.putIfAbsent(normalized, placed = new Schematic.Block(normalized, state, entity))) != null) {
                    if (previous.state() != state || !Objects.equals(previous.blockEntity(), entity)) {
                        throw LitematicLoader.invalid("Conflicting overlapping regions at " + normalized.method_23854());
                    }
                    ++identicalOverlaps;
                }
                if (blocks.size() <= 1000000) continue;
                throw LitematicLoader.invalid("Schematic exceeds 1,000,000 non-air blocks");
            }
        }
        if (blocks.isEmpty()) {
            throw LitematicLoader.invalid("Schematic contains no non-air blocks");
        }
        if (identicalOverlaps > 0) {
            warnings.add("Identical overlapping blocks were counted once (" + identicalOverlaps + ").");
        }
        for (Schematic.Block block2 : blocks.values()) {
            Schematic.Block primary;
            if (!MaterialTracker.isSecondary(block2.state()) || (primary = (Schematic.Block)blocks.get(MaterialTracker.primaryPosition(block2.pos(), block2.state()))) != null && primary.state().method_26204() == block2.state().method_26204() && !MaterialTracker.isSecondary(primary.state())) continue;
            warnings.add("Some door, bed or plant secondary halves have no base in the schematic and require manual attention.");
            break;
        }
        if ((name = root.method_68568("Metadata").method_68564("Name", fallbackName).strip()).isEmpty()) {
            name = fallbackName;
        }
        if (name.length() > 160) {
            name = name.substring(0, 160);
        }
        ArrayList<Schematic.Block> ordered = new ArrayList<Schematic.Block>(blocks.values());
        ordered.sort(Comparator.comparingInt(block -> block.pos().method_10264()).thenComparingInt(block -> block.pos().method_10260()).thenComparingInt(block -> block.pos().method_10263()));
        return new Schematic(name, ordered, dimensions, regions.size(), List.copyOf(warnings));
    }

    public static int bitsForPalette(int size) {
        if (size < 1 || size > 65536) {
            throw new IllegalArgumentException("Palette size out of range");
        }
        return Math.max(2, 32 - Integer.numberOfLeadingZeros(size - 1));
    }

    public static int packedIndex(long[] packed, int bits, int index) {
        if (bits < 2 || bits > 16 || index < 0) {
            throw new IllegalArgumentException("Invalid packed block index");
        }
        long start = (long)index * (long)bits;
        int word = (int)(start >>> 6);
        int offset = (int)(start & 0x3FL);
        if (word >= packed.length || offset + bits > 64 && word + 1 >= packed.length) {
            throw new IllegalArgumentException("Packed block index exceeds backing array");
        }
        long value = packed[word] >>> offset;
        if (offset + bits > 64) {
            value |= packed[word + 1] << 64 - offset;
        }
        return (int)(value & (1L << bits) - 1L);
    }

    private static class_2680 readState(class_2487 tag) throws IOException {
        String name = (String)tag.method_10558("Name").orElseThrow(() -> LitematicLoader.invalid("Palette block has no Name"));
        class_2960 id = class_2960.method_12829((String)name);
        if (id == null || !class_7923.field_41175.method_10250(id)) {
            throw LitematicLoader.invalid("Unknown block: " + name);
        }
        class_2248 block = (class_2248)class_7923.field_41175.method_63535(id);
        class_2680 state = block.method_9564();
        if (tag.method_10545("Properties")) {
            class_2487 properties = LitematicLoader.compound(tag, "Properties");
            for (String key : properties.method_10541()) {
                class_2769 property = block.method_9595().method_11663(key);
                if (property == null) {
                    throw LitematicLoader.invalid("Unknown property " + key + " on " + name);
                }
                String value = (String)properties.method_10558(key).orElseThrow(() -> LitematicLoader.invalid("Invalid property value " + key));
                state = LitematicLoader.setProperty(state, property, value);
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> class_2680 setProperty(class_2680 state, class_2769<T> property, String text) throws IOException {
        Comparable value = (Comparable)property.method_11900(text).orElseThrow(() -> LitematicLoader.invalid("Invalid " + property.method_11899() + "=" + text));
        return (class_2680)state.method_11657(property, value);
    }

    private static int integer(class_2487 tag, String key) throws IOException {
        if (tag.method_10580(key) == null || tag.method_10580(key).method_10711() != 3) {
            throw LitematicLoader.invalid("Missing integer " + key);
        }
        return (Integer)tag.method_10550(key).orElseThrow(() -> LitematicLoader.invalid("Missing integer " + key));
    }

    private static class_2487 compound(class_2487 tag, String key) throws IOException {
        return (class_2487)tag.method_10562(key).orElseThrow(() -> LitematicLoader.invalid("Missing compound " + key));
    }

    private static class_2499 list(class_2487 tag, String key) throws IOException {
        return (class_2499)tag.method_10554(key).orElseThrow(() -> LitematicLoader.invalid("Missing list " + key));
    }

    private static class_2499 optionalCompoundList(class_2487 tag, String key) throws IOException {
        if (!tag.method_10545(key)) {
            return new class_2499();
        }
        class_2499 result = LitematicLoader.list(tag, key);
        for (class_2520 entry : result) {
            if (entry instanceof class_2487) continue;
            throw LitematicLoader.invalid("Non-compound " + key + " entry");
        }
        return result;
    }

    private static void validateBlockEntity(class_2680 state, class_2487 tag, String region) throws IOException {
        if (!state.method_31709()) {
            throw LitematicLoader.invalid("Block entity attached to a non-entity block in " + region);
        }
        String name = (String)tag.method_10558("id").orElseThrow(() -> LitematicLoader.invalid("Block entity has no id in " + region));
        class_2960 id = class_2960.method_12829((String)name);
        if (id == null || !class_7923.field_41181.method_10250(id) || !((class_2591)class_7923.field_41181.method_63535(id)).method_20526(state)) {
            throw LitematicLoader.invalid("Invalid block entity " + name + " for " + String.valueOf(class_7923.field_41175.method_10221((Object)state.method_26204())));
        }
    }

    private static class_2338 position(class_2487 tag) throws IOException {
        return new class_2338(LitematicLoader.integer(tag, "x"), LitematicLoader.integer(tag, "y"), LitematicLoader.integer(tag, "z"));
    }

    private static int axis(int signed) throws IOException {
        long value = Math.abs((long)signed);
        if (value < 1L || value > 8192L) {
            throw LitematicLoader.invalid("Each region axis must contain 1\u20138192 blocks");
        }
        return (int)value;
    }

    private static int minimum(int position, int signedSize) throws IOException {
        long value = (long)position + (long)Math.min(0, signedSize + 1);
        if (Math.abs(value) > 30000000L) {
            throw LitematicLoader.invalid("Region coordinates are outside supported bounds");
        }
        return (int)value;
    }

    private static int span(int minimum, int maximum) throws IOException {
        long span = (long)maximum - (long)minimum + 1L;
        if (span > 65536L) {
            throw LitematicLoader.invalid("Schematic bounds exceed 65,536 blocks on one axis");
        }
        return (int)span;
    }

    private static IOException invalid(String message) {
        return new IOException(message);
    }

    private static String concise(Exception exception) {
        String message = exception.getMessage();
        return message == null ? exception.getClass().getSimpleName() : message.substring(0, Math.min(message.length(), 240));
    }

    @Environment(value=EnvType.CLIENT)
    private record Region(String name, class_2338 minimum, int sx, int sy, int sz, int volume, List<class_2680> palette, long[] packed, int bits, Map<class_2338, class_2487> entities) {
    }
}

