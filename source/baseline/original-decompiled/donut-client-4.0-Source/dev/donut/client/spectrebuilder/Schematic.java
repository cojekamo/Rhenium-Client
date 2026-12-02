/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.spectrebuilder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public record Schematic(String name, int dataVersion, List<Region> regions, Map<String, Object> nbt) {
    public Schematic {
        regions = List.copyOf(regions);
        nbt = Collections.unmodifiableMap(nbt);
    }

    public long volume() {
        return this.regions.stream().mapToLong(r -> (long)r.width * (long)r.height * (long)r.length).sum();
    }

    public List<Block> blocks() {
        LinkedHashMap<Pos, String> all = new LinkedHashMap<Pos, String>();
        for (Region r : this.regions) {
            for (int y = 0; y < r.height; ++y) {
                for (int z = 0; z < r.length; ++z) {
                    for (int x = 0; x < r.width; ++x) {
                        String state = r.state(x, y, z);
                        Pos pos = r.min.add(new Pos(x, y, z));
                        String previous = all.putIfAbsent(pos, state);
                        if (previous == null || previous.equals(state)) continue;
                        throw new IllegalArgumentException("Conflicting overlapping regions at " + String.valueOf(pos));
                    }
                }
            }
        }
        return all.entrySet().stream().filter(e -> !Schematic.isAir((String)e.getValue())).map(e -> new Block((Pos)e.getKey(), (String)e.getValue())).toList();
    }

    public static boolean isAir(String state) {
        return state.equals("minecraft:air") || state.equals("minecraft:cave_air") || state.equals("minecraft:void_air");
    }

    @Environment(value=EnvType.CLIENT)
    public record Region(String name, Pos min, int width, int height, int length, List<String> palette, int[] states) {
        private final int[] states;

        public Region {
            palette = List.copyOf(palette);
            states = (int[])states.clone();
            if ((long)width * (long)height * (long)length != (long)states.length) {
                throw new IllegalArgumentException("Region size mismatch");
            }
        }

        public int[] states() {
            return (int[])this.states.clone();
        }

        public String state(int x, int y, int z) {
            return this.palette.get(this.states[x + z * this.width + y * this.width * this.length]);
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Pos(int x, int y, int z) {
        public Pos add(Pos other) {
            return new Pos(Math.addExact(this.x, other.x), Math.addExact(this.y, other.y), Math.addExact(this.z, other.z));
        }

        public Pos rotate(int quarterTurns) {
            return switch (Math.floorMod(quarterTurns, 4)) {
                case 1 -> new Pos(-this.z, this.y, this.x);
                case 2 -> new Pos(-this.x, this.y, -this.z);
                case 3 -> new Pos(this.z, this.y, -this.x);
                default -> this;
            };
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Block(Pos pos, String state) {
    }
}

