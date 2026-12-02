/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongArrayList
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1923
 *  net.minecraft.class_1944
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_2596
 *  net.minecraft.class_2626
 *  net.minecraft.class_2637
 *  net.minecraft.class_2666
 *  net.minecraft.class_2672
 *  net.minecraft.class_2680
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_2826
 *  net.minecraft.class_2841
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package dev.donut.client.amethyst;

import dev.donut.client.chunkfinder.GeodeGlowScan;
import dev.donut.client.config.ClientConfig;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1923;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2596;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2666;
import net.minecraft.class_2672;
import net.minecraft.class_2680;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_2841;
import net.minecraft.class_310;
import net.minecraft.class_638;

@Environment(value=EnvType.CLIENT)
public final class AmethystScanner {
    public static final int COLOR = -3636481;
    private static final float LINE_WIDTH = 1.5f;
    private static final int RESCAN_TICKS = 20;
    private static final long BUDGET_NANOS = 2000000L;
    private static final String ANBS_SCAN = "ANBS+ Scan";
    private static final int MAX_GLOW_MARKS = 200;
    private final ArrayDeque<class_1923> queue = new ArrayDeque();
    private final LongOpenHashSet found = new LongOpenHashSet();
    private final LongOpenHashSet bypassScanned = new LongOpenHashSet();
    private final Long2ObjectOpenHashMap<class_2338> bypassMarkers = new Long2ObjectOpenHashMap();
    private final GeodeGlowScan glow = new GeodeGlowScan();
    private final LongArrayList glowCells = new LongArrayList();
    private long[] hits = new long[0];
    private int tick;
    private final ClientConfig config;
    private class_638 lastLevel;
    private String appliedMethod;
    private int appliedMinCells;
    private List<class_2338> markers = List.of();
    private static final List<WeakReference<AmethystScanner>> INSTANCES = new CopyOnWriteArrayList<WeakReference<AmethystScanner>>();

    public AmethystScanner(ClientConfig config) {
        this.config = config;
        INSTANCES.add(new WeakReference<AmethystScanner>(this));
    }

    public List<class_2338> snapshot() {
        return this.markers;
    }

    public int pendingChunks() {
        return this.queue.size();
    }

    public void clear() {
        this.restart();
        this.lastLevel = null;
        this.appliedMethod = null;
    }

    private void setHits(long[] next) {
        this.hits = next;
        this.markers = Arrays.stream(next).mapToObj(class_2338::method_10092).toList();
    }

    public static void packetApplied(class_2596<?> packet) {
        for (WeakReference<AmethystScanner> reference : INSTANCES) {
            AmethystScanner scanner = (AmethystScanner)reference.get();
            if (scanner == null) {
                INSTANCES.remove(reference);
                continue;
            }
            if (!scanner.config.amethyst.enabled || scanner.lastLevel == null) continue;
            scanner.onPacketApplied(packet);
        }
    }

    private static boolean isLoaded(class_638 level, int x, int z) {
        return level.method_2935().method_2857(x, z, class_2806.field_12803, false) != null;
    }

    private void restart() {
        this.queue.clear();
        this.found.clear();
        this.bypassScanned.clear();
        this.bypassMarkers.clear();
        this.setHits(new long[0]);
        this.glow.clear();
        this.tick = 0;
    }

    public void tick(class_310 mc) {
        if (!this.config.amethyst.enabled || mc.field_1687 == null || mc.field_1724 == null) {
            if (this.lastLevel != null) {
                this.clear();
            }
            return;
        }
        class_638 level = mc.field_1687;
        if (level != this.lastLevel || !this.config.amethyst.method.equals(this.appliedMethod) || this.config.amethyst.minCells != this.appliedMinCells) {
            this.restart();
            this.lastLevel = level;
            this.appliedMethod = this.config.amethyst.method;
            this.appliedMinCells = this.config.amethyst.minCells;
            this.tick = 19;
        }
        if (level != null && mc.field_1724 != null) {
            boolean bypass = this.config.amethyst.method.equals("Bypass");
            if (this.queue.isEmpty()) {
                if (++this.tick < 20) {
                    return;
                }
                this.tick = 0;
                class_1923 center = mc.field_1724.method_31476();
                int radius = (Integer)mc.field_1690.method_42503().method_41753();
                if (bypass) {
                    this.bypassScanned.removeIf(keyx -> !AmethystScanner.inRange(keyx, center, radius) || !AmethystScanner.isLoaded(level, class_1923.method_8325((long)keyx), class_1923.method_8332((long)keyx)));
                    this.bypassMarkers.keySet().removeIf(keyx -> !this.bypassScanned.contains(keyx));
                    for (x = center.field_9181 - radius; x <= center.field_9181 + radius; ++x) {
                        for (int z = center.field_9180 - radius; z <= center.field_9180 + radius; ++z) {
                            long key = class_1923.method_8331((int)x, (int)z);
                            if (!AmethystScanner.isLoaded(level, x, z) || this.bypassScanned.contains(key)) continue;
                            this.queue.add(new class_1923(x, z));
                        }
                    }
                } else {
                    this.found.clear();
                    for (x = center.field_9181 - radius; x <= center.field_9181 + radius; ++x) {
                        for (int zx = center.field_9180 - radius; zx <= center.field_9180 + radius; ++zx) {
                            if (!AmethystScanner.isLoaded(level, x, zx)) continue;
                            this.queue.add(new class_1923(x, zx));
                        }
                    }
                }
            }
            long deadline = System.nanoTime() + 2000000L;
            while (!this.queue.isEmpty() && System.nanoTime() < deadline) {
                class_1923 pos = this.queue.poll();
                if (!AmethystScanner.isLoaded(level, pos.field_9181, pos.field_9180)) continue;
                class_2818 chunk = level.method_8497(pos.field_9181, pos.field_9180);
                if (bypass) {
                    AmethystScanner.collectPaletteLeak(chunk, this.bypassMarkers);
                    this.bypassScanned.add(pos.method_8324());
                    continue;
                }
                if (this.config.amethyst.method.equals(ANBS_SCAN)) {
                    this.collectGlow(level, chunk);
                    continue;
                }
                AmethystScanner.collectHiddenBuds(level, chunk, this.found);
            }
            if (this.queue.isEmpty()) {
                this.setHits(bypass ? AmethystScanner.markersToLongArray(this.bypassMarkers) : this.found.toLongArray());
            }
        }
    }

    private void collectGlow(class_638 level, class_2818 chunk) {
        this.glowCells.clear();
        if (this.glow.scan(level, chunk, arg_0 -> ((LongArrayList)this.glowCells).add(arg_0)) >= this.config.amethyst.minCells) {
            int marks = Math.min(this.glowCells.size(), 200);
            for (int i = 0; i < marks; ++i) {
                this.found.add(this.glowCells.getLong(i));
            }
        }
    }

    private static boolean inRange(long chunkKey, class_1923 center, int radius) {
        int x = class_1923.method_8325((long)chunkKey);
        int z = class_1923.method_8332((long)chunkKey);
        return Math.abs(x - center.field_9181) <= radius && Math.abs(z - center.field_9180) <= radius;
    }

    private static long[] markersToLongArray(Long2ObjectOpenHashMap<class_2338> markers) {
        long[] out = new long[markers.size()];
        int i = 0;
        for (class_2338 marker : markers.values()) {
            out[i++] = marker.method_10063();
        }
        return out;
    }

    private void onPacketApplied(class_2596<?> packet) {
        if (packet instanceof class_2666) {
            class_2666 forget = (class_2666)packet;
            long key = forget.comp_1726().method_8324();
            this.bypassScanned.remove(key);
            this.bypassMarkers.remove(key);
            this.found.removeIf(pos -> class_1923.method_8331((int)(class_2338.method_10061((long)pos) >> 4), (int)(class_2338.method_10083((long)pos) >> 4)) == key);
            this.setHits(this.config.amethyst.method.equals("Bypass") ? AmethystScanner.markersToLongArray(this.bypassMarkers) : this.found.toLongArray());
        }
        if (this.config.amethyst.method.equals("Bypass")) {
            if (packet instanceof class_2672) {
                class_2672 chunk = (class_2672)packet;
                this.dirtyBypassChunk(chunk.method_11523(), chunk.method_11524());
            } else if (packet instanceof class_2626) {
                class_2626 update = (class_2626)packet;
                this.dirtyBypassChunk(update.method_11309().method_10263() >> 4, update.method_11309().method_10260() >> 4);
            } else if (packet instanceof class_2637) {
                class_2637 sectionUpdate = (class_2637)packet;
                sectionUpdate.method_30621((pos, state) -> this.dirtyBypassChunk(pos.method_10263() >> 4, pos.method_10260() >> 4));
            }
        }
    }

    private void dirtyBypassChunk(int chunkX, int chunkZ) {
        long key = class_1923.method_8331((int)chunkX, (int)chunkZ);
        if (this.bypassScanned.remove(key)) {
            this.bypassMarkers.remove(key);
        }
    }

    private static void collectPaletteLeak(class_2818 chunk, Long2ObjectOpenHashMap<class_2338> out) {
        class_2826[] sections = chunk.method_12006();
        int minSectionY = chunk.method_32891();
        class_1923 pos = chunk.method_12004();
        for (int i = 0; i < sections.length; ++i) {
            class_2841 states;
            class_2826 section = sections[i];
            if (section == null || (states = section.method_12265()).method_19526(state -> false) || !states.method_19526(AmethystScanner::isBud)) continue;
            int baseY = (minSectionY + i) * 16;
            class_2338 marker = AmethystScanner.pickMarker(chunk, section, baseY, pos);
            out.put(pos.method_8324(), (Object)(marker != null ? marker : new class_2338(pos.method_8326() + 8, baseY + 8, pos.method_8328() + 8)));
            return;
        }
    }

    private static class_2338 pickMarker(class_2818 chunk, class_2826 section, int baseY, class_1923 pos) {
        class_2338.class_2339 neighbour = new class_2338.class_2339();
        class_2338 best = null;
        int bestScore = Integer.MAX_VALUE;
        for (int y = 0; y < 16; ++y) {
            int worldY = baseY + y;
            for (int z = 0; z < 16; ++z) {
                for (int x = 0; x < 16; ++x) {
                    int score;
                    if (!section.method_12254(x, y, z).method_26215()) continue;
                    int worldX = pos.method_8326() + x;
                    int worldZ = pos.method_8328() + z;
                    boolean touchesGeode = false;
                    for (class_2350 direction : class_2350.values()) {
                        int nx = worldX + direction.method_10148();
                        int nz = worldZ + direction.method_10165();
                        if (nx >> 4 != pos.field_9181 || nz >> 4 != pos.field_9180) continue;
                        neighbour.method_10103(nx, worldY + direction.method_10164(), nz);
                        class_2248 block = chunk.method_8320((class_2338)neighbour).method_26204();
                        if (block != class_2246.field_27159 && block != class_2246.field_27160) continue;
                        touchesGeode = true;
                        break;
                    }
                    if (!touchesGeode || (score = AmethystScanner.scatter(worldX, worldY, worldZ)) >= bestScore) continue;
                    bestScore = score;
                    best = new class_2338(worldX, worldY, worldZ);
                }
            }
        }
        return best;
    }

    static int scatter(int x, int y, int z) {
        long h = (long)x * -7046029254386353131L ^ (long)y * -4417276706812531889L ^ (long)z * 1609587929392839161L;
        h ^= h >>> 29;
        h *= -4658895280553007687L;
        h ^= h >>> 32;
        return Math.floorMod(h, 100);
    }

    private static void collectHiddenBuds(class_638 level, class_2818 chunk, LongOpenHashSet out) {
        class_2826[] sections = chunk.method_12006();
        int minSectionY = chunk.method_32891();
        class_1923 pos = chunk.method_12004();
        class_2338.class_2339 cursor = new class_2338.class_2339();
        for (int i = 0; i < sections.length; ++i) {
            class_2826 section = sections[i];
            if (section == null || section.method_38292() || !section.method_12265().method_19526(AmethystScanner::isGeode)) continue;
            int baseY = (minSectionY + i) * 16;
            for (int y = 0; y < 16; ++y) {
                for (int z = 0; z < 16; ++z) {
                    for (int x = 0; x < 16; ++x) {
                        if (section.method_12254(x, y, z).method_26213() > 0) continue;
                        cursor.method_10103(pos.method_8326() + x, baseY + y, pos.method_8328() + z);
                        int light = level.method_8314(class_1944.field_9282, (class_2338)cursor);
                        if (!AmethystScanner.isBudLight(light) || !AmethystScanner.touchesGeode(level, (class_2338)cursor) || !AmethystScanner.isLocalMaximum(level, (class_2338)cursor, light)) continue;
                        out.add(cursor.method_10063());
                    }
                }
            }
        }
    }

    private static boolean isBudLight(int light) {
        return light == 1 || light == 2 || light == 4 || light == 5;
    }

    private static boolean touchesGeode(class_638 level, class_2338 pos) {
        for (class_2350 direction : class_2350.values()) {
            if (!AmethystScanner.isGeode(level.method_8320(pos.method_10093(direction)))) continue;
            return true;
        }
        return false;
    }

    private static boolean isLocalMaximum(class_638 level, class_2338 pos, int light) {
        for (class_2350 direction : class_2350.values()) {
            if (level.method_8314(class_1944.field_9282, pos.method_10093(direction)) < light) continue;
            return false;
        }
        return true;
    }

    private static boolean isBud(class_2680 state) {
        class_2248 block = state.method_26204();
        return block == class_2246.field_27164 || block == class_2246.field_27163 || block == class_2246.field_27162;
    }

    private static boolean isGeode(class_2680 state) {
        return state.method_27852(class_2246.field_27159) || state.method_27852(class_2246.field_27160);
    }
}

