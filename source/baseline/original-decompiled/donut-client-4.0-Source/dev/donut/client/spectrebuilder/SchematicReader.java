/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.spectrebuilder;

import dev.donut.client.spectrebuilder.Schematic;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;
import java.util.zip.GZIPInputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class SchematicReader {
    public static final int MAX_VOLUME = 1000000;
    public static final int MAX_BYTES = 0x4000000;

    private SchematicReader() {
    }

    public static Schematic read(Path path) throws IOException {
        Map<String, Object> root;
        byte[] bytes;
        if (Files.size(path) > 0x4000000L) {
            throw new IOException("Schematic exceeds 64 MiB");
        }
        byte[] raw = Files.readAllBytes(path);
        InputStream source = new ByteArrayInputStream(raw);
        if (raw.length >= 2 && (raw[0] & 0xFF) == 31 && (raw[1] & 0xFF) == 139) {
            source = new GZIPInputStream(source);
        }
        try (ByteArrayInputStream input = source;){
            bytes = input.readNBytes(0x4000001);
        }
        if (bytes.length > 0x4000000) {
            throw new IOException("Expanded schematic exceeds 64 MiB");
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));){
            if (in.readUnsignedByte() != 10) {
                throw new IOException("NBT root must be a compound");
            }
            SchematicReader.string(in);
            root = SchematicReader.compound(in, 0);
            if (in.available() != 0) {
                throw new IOException("Trailing NBT data");
            }
        }
        String file = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (file.endsWith(".litematic")) {
            return SchematicReader.litematic(root, path.getFileName().toString());
        }
        if (file.endsWith(".schem")) {
            return SchematicReader.sponge(root, path.getFileName().toString());
        }
        throw new IOException("Supported formats: .litematic and .schem (legacy .schematic is not supported yet)");
    }

    private static Map<String, Object> map(Object value) throws IOException {
        if (!(value instanceof Map)) {
            throw new IOException("Expected NBT compound");
        }
        return (Map)value;
    }

    private static int number(Map<String, Object> m, String key) throws IOException {
        Object object = m.get(key);
        if (!(object instanceof Number)) {
            throw new IOException("Missing number: " + key);
        }
        Number n = (Number)object;
        return n.intValue();
    }

    private static Schematic.Pos pos(Map<String, Object> m) throws IOException {
        return new Schematic.Pos(SchematicReader.number(m, "x"), SchematicReader.number(m, "y"), SchematicReader.number(m, "z"));
    }

    private static int volume(int w, int h, int l) throws IOException {
        long v = (long)w * (long)h * (long)l;
        if (w <= 0 || h <= 0 || l <= 0 || w > 1000000 || h > 1000000 || l > 1000000 || v > 1000000L) {
            throw new IOException("Invalid dimensions or more than one million blocks");
        }
        return (int)v;
    }

    private static Schematic sponge(Map<String, Object> outer, String file) throws IOException {
        Map<String, Object> m = outer.containsKey("Schematic") ? SchematicReader.map(outer.get("Schematic")) : outer;
        int version = SchematicReader.number(m, "Version");
        if (version != 2 && version != 3) {
            throw new IOException("Supported Sponge versions: 2 and 3");
        }
        int w = SchematicReader.number(m, "Width") & 0xFFFF;
        int h = SchematicReader.number(m, "Height") & 0xFFFF;
        int l = SchematicReader.number(m, "Length") & 0xFFFF;
        int n = SchematicReader.volume(w, h, l);
        Map<String, Object> blocks = version == 3 ? SchematicReader.map(m.get("Blocks")) : m;
        Map<String, Object> entries = SchematicReader.map(blocks.get("Palette"));
        if (entries.isEmpty() || entries.size() > 65536) {
            throw new IOException("Invalid palette size");
        }
        HashMap<Integer, String> palette = new HashMap<Integer, String>();
        for (Map.Entry<String, Object> entry : entries.entrySet()) {
            Number value;
            Object object = entry.getValue();
            if (!(object instanceof Number) || (value = (Number)object).intValue() < 0 || value.intValue() > 1000000) {
                throw new IOException("Invalid palette index");
            }
            if (palette.put(value.intValue(), entry.getKey()) == null) continue;
            throw new IOException("Duplicate palette index");
        }
        Object object = blocks.get(version == 3 ? "Data" : "BlockData");
        if (!(object instanceof byte[])) {
            throw new IOException("Missing block data");
        }
        byte[] data = (byte[])object;
        int[] nArray = new int[n];
        int cursor = 0;
        ArrayList<String> normalized = new ArrayList<String>();
        HashMap<Integer, Integer> remap = new HashMap<Integer, Integer>();
        for (int i = 0; i < n; ++i) {
            int b;
            int value = 0;
            int shift = 0;
            do {
                if (cursor >= data.length || shift >= 35) {
                    throw new IOException("Invalid or truncated block varint");
                }
                b = data[cursor++] & 0xFF;
                if (shift == 28 && (b & 0xF0) != 0) {
                    throw new IOException("Block varint overflow");
                }
                value |= (b & 0x7F) << shift;
                shift += 7;
            } while ((b & 0x80) != 0);
            String state = (String)palette.get(value);
            if (state == null) {
                throw new IOException("Unknown block palette index " + value);
            }
            Integer index = (Integer)remap.get(value);
            if (index == null) {
                index = normalized.size();
                remap.put(value, index);
                normalized.add(state);
            }
            nArray[i] = index;
        }
        if (cursor != data.length) {
            throw new IOException("Extra block data");
        }
        Schematic.Pos offset = new Schematic.Pos(0, 0, 0);
        if (m.containsKey("Offset")) {
            int[] a;
            Object object2 = m.get("Offset");
            if (!(object2 instanceof int[]) || (a = (int[])object2).length != 3) {
                throw new IOException("Invalid schematic offset");
            }
            offset = new Schematic.Pos(a[0], a[1], a[2]);
        }
        String name = SchematicReader.map(m.getOrDefault("Metadata", Map.of())).getOrDefault("Name", file).toString();
        return new Schematic(name, SchematicReader.number(m, "DataVersion"), List.of(new Schematic.Region(name, offset, w, h, l, normalized, nArray)), outer);
    }

    private static Schematic litematic(Map<String, Object> root, String file) throws IOException {
        int version = SchematicReader.number(root, "Version");
        if (version != 6 && version != 7) {
            throw new IOException("Supported Litematica versions: 6 and 7");
        }
        ArrayList<Schematic.Region> regions = new ArrayList<Schematic.Region>();
        long total = 0L;
        for (Map.Entry<String, Object> e : SchematicReader.map(root.get("Regions")).entrySet()) {
            long[] data;
            Object state;
            List entries;
            int l;
            int h;
            Map<String, Object> r = SchematicReader.map(e.getValue());
            Schematic.Pos signed = SchematicReader.pos(SchematicReader.map(r.get("Size")));
            Schematic.Pos p = SchematicReader.pos(SchematicReader.map(r.get("Position")));
            if (signed.x() == Integer.MIN_VALUE || signed.y() == Integer.MIN_VALUE || signed.z() == Integer.MIN_VALUE) {
                throw new IOException("Region size overflow");
            }
            int w = Math.abs(signed.x());
            int n = SchematicReader.volume(w, h = Math.abs(signed.y()), l = Math.abs(signed.z()));
            if ((total += (long)n) > 1000000L) {
                throw new IOException("Combined regions exceed one million blocks");
            }
            Schematic.Pos min = new Schematic.Pos(signed.x() < 0 ? Math.addExact(p.x(), signed.x() + 1) : p.x(), signed.y() < 0 ? Math.addExact(p.y(), signed.y() + 1) : p.y(), signed.z() < 0 ? Math.addExact(p.z(), signed.z() + 1) : p.z());
            Object object = r.get("BlockStatePalette");
            if (!(object instanceof List) || (entries = (List)object).isEmpty() || entries.size() > 65536) {
                throw new IOException("Invalid Litematica palette");
            }
            ArrayList<String> palette = new ArrayList<String>();
            for (Object value : entries) {
                state = SchematicReader.map(value);
                Object object2 = state.get("Name");
                if (!(object2 instanceof String)) {
                    throw new IOException("Missing block name");
                }
                String name = (String)object2;
                Map<String, Object> props = SchematicReader.map(state.getOrDefault("Properties", Map.of()));
                StringJoiner join = new StringJoiner(",");
                new TreeMap<String, Object>(props).forEach((key, val) -> join.add(key + "=" + String.valueOf(val)));
                palette.add(name + (String)(props.isEmpty() ? "" : "[" + String.valueOf(join) + "]"));
            }
            int bits = Math.max(2, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
            state = r.get("BlockStates");
            if (!(state instanceof long[]) || (long)(data = (long[])state).length != ((long)n * (long)bits + 63L) / 64L) {
                throw new IOException("Invalid packed block array length");
            }
            int[] ids = SchematicReader.unpack(data, n, bits, palette.size());
            regions.add(new Schematic.Region(e.getKey(), min, w, h, l, palette, ids));
        }
        if (regions.isEmpty()) {
            throw new IOException("No schematic regions");
        }
        String name = SchematicReader.map(root.getOrDefault("Metadata", Map.of())).getOrDefault("Name", file).toString();
        return new Schematic(name, SchematicReader.number(root, "MinecraftDataVersion"), regions, root);
    }

    static int[] unpack(long[] data, int count, int bits, int paletteSize) throws IOException {
        int[] out = new int[count];
        long mask = (1L << bits) - 1L;
        for (int i = 0; i < count; ++i) {
            int id;
            long bit = (long)i * (long)bits;
            int word = (int)(bit >>> 6);
            int start = (int)(bit & 0x3FL);
            long value = data[word] >>> start;
            if (start + bits > 64) {
                value |= data[word + 1] << 64 - start;
            }
            if ((id = (int)(value & mask)) >= paletteSize) {
                throw new IOException("Invalid Litematica palette index");
            }
            out[i] = id;
        }
        return out;
    }

    private static String string(DataInputStream in) throws IOException {
        int length = in.readUnsignedShort();
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        try {
            return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
        }
        catch (CharacterCodingException e) {
            throw new IOException("Invalid UTF-8 NBT string", e);
        }
    }

    private static int length(DataInputStream in, int bytesPerEntry) throws IOException {
        int n = in.readInt();
        if (n < 0 || n > 0x4000000 / Math.max(1, bytesPerEntry) || n > in.available() / Math.max(1, bytesPerEntry)) {
            throw new IOException("Invalid NBT collection length");
        }
        return n;
    }

    private static Map<String, Object> compound(DataInputStream in, int depth) throws IOException {
        int tag;
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        while ((tag = in.readUnsignedByte()) != 0) {
            String key = SchematicReader.string(in);
            if (map.containsKey(key)) {
                throw new IOException("Duplicate NBT key");
            }
            if (map.size() >= 65536) {
                throw new IOException("NBT compound exceeds entry limit");
            }
            map.put(key, SchematicReader.tag(in, tag, depth + 1));
        }
        return map;
    }

    private static Object tag(DataInputStream in, int type, int depth) throws IOException {
        if (depth > 32) {
            throw new IOException("NBT nesting exceeds 32 levels");
        }
        return switch (type) {
            case 1 -> in.readByte();
            case 2 -> in.readShort();
            case 3 -> in.readInt();
            case 4 -> in.readLong();
            case 5 -> Float.valueOf(in.readFloat());
            case 6 -> in.readDouble();
            case 7 -> {
                int n = SchematicReader.length(in, 1);
                byte[] a = new byte[n];
                in.readFully(a);
                yield (ArrayList<Object>)a;
            }
            case 8 -> SchematicReader.string(in);
            case 9 -> {
                int child = in.readUnsignedByte();
                int n = SchematicReader.length(in, 1);
                if (n > 1000000) {
                    throw new IOException("NBT list exceeds entry limit");
                }
                if (child == 0 && n != 0) {
                    throw new IOException("Invalid NBT list type");
                }
                ArrayList<Object> a = new ArrayList<Object>(n);
                for (int i = 0; i < n; ++i) {
                    a.add(SchematicReader.tag(in, child, depth + 1));
                }
                yield a;
            }
            case 10 -> SchematicReader.compound(in, depth);
            case 11 -> {
                int n = SchematicReader.length(in, 4);
                int[] a = new int[n];
                for (int i = 0; i < n; ++i) {
                    a[i] = in.readInt();
                }
                yield (ArrayList<Object>)a;
            }
            case 12 -> {
                int n = SchematicReader.length(in, 8);
                long[] a = new long[n];
                for (int i = 0; i < n; ++i) {
                    a[i] = in.readLong();
                }
                yield (ArrayList<Object>)a;
            }
            default -> throw new IOException("Unsupported NBT tag " + type);
        };
    }
}

