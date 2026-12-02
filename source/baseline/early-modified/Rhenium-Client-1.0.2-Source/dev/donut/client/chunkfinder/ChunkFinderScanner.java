/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
 *  it.unimi.dsi.fastutil.longs.Long2IntMap$Entry
 *  it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue
 *  it.unimi.dsi.fastutil.longs.LongIterator
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1297
 *  net.minecraft.class_1531
 *  net.minecraft.class_1533
 *  net.minecraft.class_1792
 *  net.minecraft.class_1802
 *  net.minecraft.class_1923
 *  net.minecraft.class_2246
 *  net.minecraft.class_2248
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2596
 *  net.minecraft.class_2626
 *  net.minecraft.class_2637
 *  net.minecraft.class_2666
 *  net.minecraft.class_2672
 *  net.minecraft.class_2676
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2769
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_2826
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 */
package dev.donut.client.chunkfinder;

import dev.donut.client.chunkfinder.ActivityClues;
import dev.donut.client.chunkfinder.GeodeGlowScan;
import dev.donut.client.chunkfinder.SuspectObjects;
import dev.donut.client.config.ChunkFinderSettings;
import dev.donut.client.config.ClientConfig;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.LongConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1531;
import net.minecraft.class_1533;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2596;
import net.minecraft.class_2626;
import net.minecraft.class_2637;
import net.minecraft.class_2666;
import net.minecraft.class_2672;
import net.minecraft.class_2676;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2769;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_638;

@Environment(value=EnvType.CLIENT)
public final class ChunkFinderScanner {
    private static final long SCAN_BUDGET_NANOS = 3000000L;
    private static final int MIN_SCANNED_NEIGHBOURS = 3;
    private static final int NO_PACKET_SENSITIVITY = 1;
    private static final int VISIBLE_REFRESH_TICKS = 20;
    private static final int PACKET_MIN_Y = -16;
    private static final int PACKET_MAX_Y = 30;
    private static final String METHOD_CLASSIC = "Classic";
    private static final String METHOD_ANBS = "ANBS+ Scan";
    private static final int GLOW_CELLS_PER_POINT = 12;
    private final Map<Long, ActivityClues.Summary> activityReports = new HashMap<Long, ActivityClues.Summary>();
    private final Map<Long, List<SuspectObjects.Found>> objectReports = new HashMap<Long, List<SuspectObjects.Found>>();
    private final Map<Long, List<class_2338>> lightReports = new HashMap<Long, List<class_2338>>();
    private List<SuspectObjects.Marker> markers = List.of();
    private int objectAge;
    private boolean detailLimited;
    private final GeodeGlowScan glow = new GeodeGlowScan();
    private final Long2IntOpenHashMap heat = new Long2IntOpenHashMap();
    private final Long2IntOpenHashMap vetoes = new Long2IntOpenHashMap();
    private final Long2IntOpenHashMap chunkScore = new Long2IntOpenHashMap();
    private final Long2BooleanOpenHashMap chunkUngrown = new Long2BooleanOpenHashMap();
    private final Long2BooleanOpenHashMap chunkHasPacket = new Long2BooleanOpenHashMap();
    private final LongOpenHashSet scannedChunks = new LongOpenHashSet();
    private final LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    private final LongOpenHashSet queued = new LongOpenHashSet();
    private final LongOpenHashSet pendingLight = new LongOpenHashSet();
    private Long2IntOpenHashMap visible = new Long2IntOpenHashMap();
    private boolean visibleDirty = true;
    private int visibleAge;
    private class_638 lastLevel;
    private int appliedRadius;
    private final ClientConfig config;
    private static final List<WeakReference<ChunkFinderScanner>> INSTANCES = new CopyOnWriteArrayList<WeakReference<ChunkFinderScanner>>();
    private ScanKey appliedSettings;
    private long scans;

    public ChunkFinderScanner(ClientConfig config) {
        this.config = config;
        INSTANCES.add(new WeakReference<ChunkFinderScanner>(this));
    }

    public static void packetApplied(class_2596<?> packet) {
        for (WeakReference<ChunkFinderScanner> reference : INSTANCES) {
            ChunkFinderScanner scanner = (ChunkFinderScanner)reference.get();
            if (scanner == null) {
                INSTANCES.remove(reference);
                continue;
            }
            if (!scanner.config.chunkFinder.enabled || scanner.lastLevel == null) continue;
            scanner.onPacketApplied(packet);
        }
    }

    public static void lightQueued(class_638 level, int x, int z) {
        if (level == null || INSTANCES.stream().noneMatch(reference -> {
            ChunkFinderScanner scanner = (ChunkFinderScanner)reference.get();
            return scanner != null && scanner.config.chunkFinder.enabled && scanner.config.chunkFinder.method.equals(METHOD_ANBS);
        })) {
            return;
        }
        level.method_38536(() -> {
            for (WeakReference<ChunkFinderScanner> reference : INSTANCES) {
                ChunkFinderScanner scanner = (ChunkFinderScanner)reference.get();
                if (scanner == null || scanner.lastLevel != level || !scanner.config.chunkFinder.enabled || !scanner.config.chunkFinder.method.equals(METHOD_ANBS)) continue;
                scanner.pendingLight.add(class_1923.method_8331((int)x, (int)z));
            }
        });
    }

    public List<SuspectObjects.Marker> snapshot() {
        return this.markers;
    }

    public Map<Long, Integer> visibleChunks() {
        return Map.copyOf(this.visible);
    }

    public ActivityClues.Summary activityReport(long chunk) {
        return this.activityReports.get(chunk);
    }

    public boolean detailLimited() {
        return this.detailLimited;
    }

    public long scannedChunkCount() {
        return this.scans;
    }

    public int pendingChunks() {
        return this.queue.size();
    }

    public void clear() {
        this.clearAll();
        this.lastLevel = null;
        this.appliedSettings = null;
        this.scans = 0L;
    }

    private void clearAll() {
        this.glow.clear();
        this.activityReports.clear();
        this.objectReports.clear();
        this.lightReports.clear();
        this.markers = List.of();
        this.objectAge = 0;
        this.detailLimited = false;
        this.heat.clear();
        this.vetoes.clear();
        this.chunkScore.clear();
        this.chunkUngrown.clear();
        this.chunkHasPacket.clear();
        this.scannedChunks.clear();
        this.queue.clear();
        this.queued.clear();
        this.pendingLight.clear();
        this.visible = new Long2IntOpenHashMap();
        this.visibleDirty = true;
        this.appliedRadius = this.config.chunkFinder.simulationDistance;
    }

    private static boolean isLoaded(class_638 level, int x, int z) {
        return level.method_2935().method_2857(x, z, class_2806.field_12803, false) != null;
    }

    private void queueLoadedChunks() {
        class_310 mc = class_310.method_1551();
        if (mc.field_1687 != null && mc.field_1724 != null) {
            int radius = (Integer)mc.field_1690.method_42503().method_41753() + 1;
            class_1923 center = mc.field_1724.method_31476();
            for (int x = center.field_9181 - radius; x <= center.field_9181 + radius; ++x) {
                for (int z = center.field_9180 - radius; z <= center.field_9180 + radius; ++z) {
                    if (!ChunkFinderScanner.isLoaded(mc.field_1687, x, z)) continue;
                    this.enqueue(class_1923.method_8331((int)x, (int)z));
                }
            }
        }
    }

    private void enqueue(long key) {
        if (this.queued.add(key)) {
            this.queue.enqueue(key);
        }
    }

    /*
     * Enabled aggressive block sorting
     */
    private void onPacketApplied(class_2596<?> packet) {
        if (packet instanceof class_2672) {
            class_2672 chunk = (class_2672)packet;
            this.enqueue(class_1923.method_8331((int)chunk.method_11523(), (int)chunk.method_11524()));
            return;
        }
        if (packet instanceof class_2676) {
            class_2676 light = (class_2676)packet;
            if (this.config.chunkFinder.method.equals(METHOD_ANBS)) {
                this.pendingLight.add(class_1923.method_8331((int)light.method_11558(), (int)light.method_11554()));
                return;
            }
        }
        if (packet instanceof class_2666) {
            class_2666 forget = (class_2666)packet;
            this.forgetChunk(class_1923.method_8331((int)forget.comp_1726().field_9181, (int)forget.comp_1726().field_9180));
            return;
        }
        if (packet instanceof class_2626) {
            class_2626 block = (class_2626)packet;
            this.blockChanged(block.method_11309(), block.method_11308());
            return;
        }
        if (!(packet instanceof class_2637)) return;
        class_2637 section = (class_2637)packet;
        section.method_30621(this::blockChanged);
    }

    private void forgetChunk(long key) {
        this.activityReports.remove(key);
        this.objectReports.remove(key);
        this.lightReports.remove(key);
        this.objectAge = 5;
        int oldHeat = this.chunkScore.remove(key);
        boolean oldUngrown = this.chunkUngrown.remove(key);
        int cx = class_1923.method_8325((long)key);
        int cz = class_1923.method_8332((long)key);
        if (oldHeat > 0) {
            ChunkFinderScanner.forArea(cx, cz, this.appliedRadius, area -> ChunkFinderScanner.subtract(this.heat, area, oldHeat));
        }
        if (oldUngrown) {
            ChunkFinderScanner.forArea(cx, cz, this.appliedRadius, area -> ChunkFinderScanner.subtract(this.vetoes, area, 1));
        }
        this.chunkHasPacket.remove(key);
        this.scannedChunks.remove(key);
        this.visible.remove(key);
        this.visibleDirty = true;
    }

    public void tick(class_310 mc) {
        if (!this.config.chunkFinder.enabled || mc.field_1687 == null || mc.field_1724 == null) {
            if (this.lastLevel != null) {
                this.clear();
            }
            return;
        }
        class_638 level = mc.field_1687;
        ScanKey options = ScanKey.of(this.config);
        if (level != this.lastLevel || !options.equals(this.appliedSettings)) {
            this.clearAll();
            this.lastLevel = level;
            this.appliedSettings = options;
            this.queueLoadedChunks();
        }
        if (level != null) {
            if (!this.pendingLight.isEmpty() && !level.method_22336().method_15518()) {
                LongIterator longIterator = this.pendingLight.iterator();
                while (longIterator.hasNext()) {
                    long key = (Long)longIterator.next();
                    this.enqueue(key);
                }
                this.pendingLight.clear();
            }
            if (this.config.chunkFinder.simulationDistance != this.appliedRadius) {
                this.clearAll();
                this.queueLoadedChunks();
            }
            long deadline = System.nanoTime() + 3000000L;
            while (!this.queue.isEmpty() && System.nanoTime() < deadline) {
                int cz;
                long key = this.queue.dequeueLong();
                this.queued.remove(key);
                int cx = class_1923.method_8325((long)key);
                if (!ChunkFinderScanner.isLoaded(level, cx, cz = class_1923.method_8332((long)key))) continue;
                this.updateChunk(key, level.method_8497(cx, cz), level);
                this.scannedChunks.add(key);
                this.visibleDirty = true;
            }
            if (this.visibleDirty || ++this.visibleAge >= 20) {
                this.visible = this.computeVisible(level);
                this.visibleDirty = false;
                this.visibleAge = 0;
            }
            if (++this.objectAge >= 5) {
                this.objectAge = 0;
                this.refreshObjects(level);
            }
        }
    }

    private void updateChunk(long key, class_2818 chunk, class_638 level) {
        ++this.scans;
        ArrayList<SuspectObjects.Found> found = new ArrayList<SuspectObjects.Found>();
        ActivityClues.Summary summary = new ActivityClues.Summary();
        int sectionY = chunk.method_32891();
        for (class_2826 section : chunk.method_12006()) {
            int baseY = sectionY++ * 16;
            if (section == null || section.method_38292() || !section.method_19523(s -> SuspectObjects.category(s) != null)) continue;
            for (int x = 0; x < 16; ++x) {
                for (int y = 0; y < 16; ++y) {
                    for (int z = 0; z < 16; ++z) {
                        class_2680 state = section.method_12254(x, y, z);
                        SuspectObjects.Category category = SuspectObjects.category(state);
                        if (category == null) continue;
                        if (this.selectedClue(state)) {
                            summary.add(state);
                        }
                        if (!this.config.chunkFinder.categoryEnabled(category) || category == SuspectObjects.Category.GROWTH && !this.selectedClue(state)) continue;
                        found.add(new SuspectObjects.Found(new class_2338(chunk.method_12004().method_8326() + x, baseY + y, chunk.method_12004().method_8328() + z), state, category));
                    }
                }
            }
        }
        if (found.isEmpty()) {
            this.objectReports.remove(key);
        } else {
            this.objectReports.put(key, List.copyOf(found));
        }
        if (summary.empty()) {
            this.activityReports.remove(key);
        } else {
            this.activityReports.put(key, summary);
        }
        if (this.config.chunkFinder.method.equals("Activity clues")) {
            return;
        }
        int r = this.config.chunkFinder.simulationDistance;
        int cx = class_1923.method_8325((long)key);
        int cz = class_1923.method_8332((long)key);
        int oldHeat = this.chunkScore.getOrDefault(key, 0);
        boolean oldUngrown = this.chunkUngrown.getOrDefault(key, false);
        if (oldHeat > 0) {
            ChunkFinderScanner.forArea(cx, cz, r, area -> ChunkFinderScanner.subtract(this.heat, area, oldHeat));
        }
        if (oldUngrown) {
            ChunkFinderScanner.forArea(cx, cz, r, area -> ChunkFinderScanner.subtract(this.vetoes, area, 1));
        }
        this.chunkHasPacket.put(key, ChunkFinderScanner.hasBlocksInRange(chunk, -16, 30));
        ChunkScore score = this.scoreChunk(chunk, level);
        this.chunkScore.put(key, score.selfHeat());
        this.chunkUngrown.put(key, score.hasUngrown());
        if (score.hasUngrown()) {
            ChunkFinderScanner.forArea(cx, cz, r, area -> this.vetoes.addTo(area, 1));
        }
        if (score.selfHeat() > 0) {
            ChunkFinderScanner.forArea(cx, cz, r, area -> this.heat.addTo(area, score.selfHeat()));
        }
    }

    private static void forArea(int cx, int cz, int r, LongConsumer action) {
        for (int dx = -r; dx <= r; ++dx) {
            for (int dz = -r; dz <= r; ++dz) {
                action.accept(class_1923.method_8331((int)(cx + dx), (int)(cz + dz)));
            }
        }
    }

    private static void subtract(Long2IntOpenHashMap map, long key, int amount) {
        int left = map.get(key) - amount;
        if (left > 0) {
            map.put(key, left);
        } else {
            map.remove(key);
        }
    }

    private static boolean hasBlocksInRange(class_2818 chunk, int minY, int maxY) {
        class_2826[] sections = chunk.method_12006();
        int minSectionY = chunk.method_32891();
        for (int i = 0; i < sections.length; ++i) {
            int baseY;
            class_2826 section = sections[i];
            if (section == null || section.method_38292() || (baseY = minSectionY + i << 4) + 15 < minY || baseY > maxY) continue;
            for (int y = 0; y < 16; ++y) {
                int worldY = baseY + y;
                if (worldY < minY || worldY > maxY) continue;
                for (int x = 0; x < 16; ++x) {
                    for (int z = 0; z < 16; ++z) {
                        if (section.method_12254(x, y, z).method_26215()) continue;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private ChunkScore scoreChunk(class_2818 chunk, class_638 level) {
        if (this.config.chunkFinder.method.equals(METHOD_ANBS)) {
            ArrayList hits = new ArrayList();
            int cells = this.glow.scan(level, chunk, pos -> {
                if (hits.size() < 2048) {
                    hits.add(class_2338.method_10092((long)pos));
                }
            });
            long key = class_1923.method_8331((int)chunk.method_12004().field_9181, (int)chunk.method_12004().field_9180);
            if (hits.isEmpty()) {
                this.lightReports.remove(key);
            } else {
                this.lightReports.put(key, List.copyOf(hits));
            }
            return new ChunkScore(cells / 12, false);
        }
        class_2826[] sections = chunk.method_12006();
        int minSectionY = chunk.method_32891();
        class_1923 pos2 = chunk.method_12004();
        boolean paletteOnly = ChunkFinderScanner.isDonutFolia();
        int grown = 0;
        int ungrown = 0;
        boolean sawBud = false;
        boolean sawCluster = false;
        class_2338.class_2339 cursor = new class_2338.class_2339();
        for (int i = 0; i < sections.length; ++i) {
            class_2826 section = sections[i];
            if (section == null || section.method_38292()) continue;
            if (paletteOnly) {
                if (!sawBud && section.method_19523(ChunkFinderScanner::isBud)) {
                    sawBud = true;
                }
                if (sawCluster || !section.method_19523(statex -> statex.method_27852(class_2246.field_27161))) continue;
                sawCluster = true;
                continue;
            }
            if (!section.method_19523(ChunkFinderScanner::isAmethystGrowth)) continue;
            int baseY = minSectionY + i << 4;
            for (int x = 0; x < 16; ++x) {
                for (int y = 0; y < 16; ++y) {
                    for (int z = 0; z < 16; ++z) {
                        class_2680 state = section.method_12254(x, y, z);
                        if (state.method_27852(class_2246.field_27161)) {
                            ++grown;
                            continue;
                        }
                        if (!ChunkFinderScanner.isBud(state) || !state.method_28498((class_2769)class_2741.field_12525)) continue;
                        class_2350 facing = (class_2350)state.method_11654((class_2769)class_2741.field_12525);
                        cursor.method_10103(pos2.method_8326() + x, baseY + y, pos2.method_8328() + z).method_10098(facing.method_10153());
                        if (level.method_8320((class_2338)cursor).method_27852(class_2246.field_27160)) {
                            ++ungrown;
                            continue;
                        }
                        ++grown;
                    }
                }
            }
        }
        if (paletteOnly) {
            if (sawBud) {
                ++ungrown;
            } else if (sawCluster) {
                ++grown;
            }
        }
        return new ChunkScore(grown, ungrown > 0);
    }

    private static boolean isBud(class_2680 state) {
        class_2248 block = state.method_26204();
        return block == class_2246.field_27164 || block == class_2246.field_27163 || block == class_2246.field_27162;
    }

    private static boolean isAmethystGrowth(class_2680 state) {
        return state.method_27852(class_2246.field_27161) || ChunkFinderScanner.isBud(state);
    }

    private static boolean isDonutFolia() {
        class_634 connection = class_310.method_1551().method_1562();
        if (connection == null) {
            return false;
        }
        String brand = connection.method_52790();
        return brand != null && brand.contains("DonutFolia");
    }

    private Long2IntOpenHashMap computeVisible(class_638 level) {
        if (this.config.chunkFinder.method.equals("Activity clues")) {
            Long2IntOpenHashMap result = new Long2IntOpenHashMap();
            this.activityReports.forEach((key, report) -> {
                if (ChunkFinderScanner.isLoaded(level, class_1923.method_8325((long)key), class_1923.method_8332((long)key)) && (report.score() >= this.config.chunkFinder.clueThreshold || !this.config.chunkFinder.smartAdjustment)) {
                    result.put(key.longValue(), report.score());
                }
            });
            return result;
        }
        Long2IntOpenHashMap eligible = new Long2IntOpenHashMap();
        for (Long2IntMap.Entry entry : this.heat.long2IntEntrySet()) {
            int cz;
            int cx;
            long key2 = entry.getLongKey();
            if (this.vetoes.containsKey(key2) || !ChunkFinderScanner.isLoaded(level, cx = class_1923.method_8325((long)key2), cz = class_1923.method_8332((long)key2)) || this.scannedNeighbours(cx, cz) < 3) continue;
            eligible.put(key2, entry.getIntValue());
        }
        int withPacketx = this.config.chunkFinder.sensitivity;
        int reach = this.appliedRadius;
        Long2IntOpenHashMap kept = new Long2IntOpenHashMap();
        for (Long2IntMap.Entry entry : eligible.long2IntEntrySet()) {
            int threshold;
            long key3 = entry.getLongKey();
            int value = entry.getIntValue();
            if (value < (threshold = this.chunkHasPacket.getOrDefault(key3, true) ? withPacketx : 1) || !ChunkFinderScanner.isPeak(eligible, key3, value, reach)) continue;
            kept.put(key3, value);
        }
        return kept;
    }

    private static boolean isPeak(Long2IntOpenHashMap field, long key, int value, int reach) {
        int cx = class_1923.method_8325((long)key);
        int cz = class_1923.method_8332((long)key);
        for (int dx = -reach; dx <= reach; ++dx) {
            for (int dz = -reach; dz <= reach; ++dz) {
                if (dx == 0 && dz == 0 || field.get(class_1923.method_8331((int)(cx + dx), (int)(cz + dz))) <= value) continue;
                return false;
            }
        }
        return true;
    }

    private int scannedNeighbours(int cx, int cz) {
        int count = 0;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                if (dx == 0 && dz == 0 || !this.scannedChunks.contains(class_1923.method_8331((int)(cx + dx), (int)(cz + dz)))) continue;
                ++count;
            }
        }
        return count;
    }

    private void refreshObjects(class_638 level) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null) {
            return;
        }
        class_243 eye = mc.field_1724.method_33571();
        double rangeSq = this.config.chunkFinder.objectRange * this.config.chunkFinder.objectRange;
        ArrayList<SuspectObjects.Found> candidates = new ArrayList<SuspectObjects.Found>();
        HashMap<class_2338, SuspectObjects.Found> geodes = new HashMap<class_2338, SuspectObjects.Found>();
        HashMap<class_2338, SuspectObjects.Found> plants = new HashMap<class_2338, SuspectObjects.Found>();
        for (Map.Entry<Long, List<SuspectObjects.Found>> entry : this.objectReports.entrySet()) {
            long key = entry.getKey();
            if (!ChunkFinderScanner.isLoaded(level, class_1923.method_8325((long)key), class_1923.method_8332((long)key))) continue;
            for (SuspectObjects.Found found : entry.getValue()) {
                if (class_243.method_24953((class_2382)found.pos()).method_1025(eye) > rangeSq) continue;
                if (found.category() == SuspectObjects.Category.GROWTH) {
                    ActivityClues.Kind kind2 = ActivityClues.kind(found.state());
                    if (kind2 == ActivityClues.Kind.KELP || kind2 == ActivityClues.Kind.VINES || kind2 == ActivityClues.Kind.CAVE_VINES || kind2 == ActivityClues.Kind.BAMBOO) {
                        plants.put(found.pos(), found);
                        continue;
                    }
                    ActivityClues.Summary clue = new ActivityClues.Summary();
                    clue.add(found.state());
                    ActivityClues.Summary chunkReport = this.activityReports.get(key);
                    if (this.config.chunkFinder.smartAdjustment && (clue.score() == 0 || chunkReport == null || chunkReport.score() < this.config.chunkFinder.clueThreshold)) continue;
                }
                if (found.category() == SuspectObjects.Category.GEODES) {
                    if (!this.config.chunkFinder.clueEnabled(ActivityClues.Kind.AMETHYST)) continue;
                    geodes.put(found.pos(), found);
                    continue;
                }
                candidates.add(found);
            }
        }
        candidates.sort(Comparator.comparingDouble(f -> class_243.method_24953((class_2382)f.pos()).method_1025(eye)));
        this.detailLimited = candidates.size() > 2048;
        ArrayList<SuspectObjects.Marker> next = new ArrayList<SuspectObjects.Marker>();
        for (int i = 0; i < Math.min(2048, candidates.size()); ++i) {
            next.add(SuspectObjects.block((SuspectObjects.Found)candidates.get(i), level));
        }
        next.addAll(SuspectObjects.geodes(geodes, this.config.chunkFinder.matureClusters, this.config.chunkFinder.maturePercent, !this.config.chunkFinder.smartAdjustment));
        next.addAll(SuspectObjects.plants(plants, kind -> switch (kind) {
            case ActivityClues.Kind.KELP -> this.config.chunkFinder.kelpLength;
            case ActivityClues.Kind.VINES -> this.config.chunkFinder.vineLength;
            case ActivityClues.Kind.CAVE_VINES -> this.config.chunkFinder.caveVineLength;
            case ActivityClues.Kind.BAMBOO -> this.config.chunkFinder.bambooLength;
            default -> Integer.MAX_VALUE;
        }, !this.config.chunkFinder.smartAdjustment));
        if (this.config.chunkFinder.categoryEnabled(SuspectObjects.Category.DISPLAYS)) {
            for (class_1297 entity : level.method_18112()) {
                class_1792 icon = null;
                if (entity instanceof class_1531) {
                    icon = class_1802.field_8694;
                } else if (entity instanceof class_1533) {
                    icon = class_1802.field_8143;
                }
                if (icon == null || !entity.method_5805() || !(entity.method_5707(eye) <= rangeSq)) continue;
                class_238 box = entity.method_5829();
                next.add(new SuspectObjects.Marker(box, List.of(box), SuspectObjects.Category.DISPLAYS, Map.of(SuspectObjects.Icon.item(icon), 1), icon.method_7854().method_7964().getString()));
            }
        }
        if (this.config.chunkFinder.method.equals(METHOD_ANBS) && this.config.chunkFinder.categoryEnabled(SuspectObjects.Category.ANOMALIES)) {
            for (Map.Entry<Long, List<class_2338>> entry : this.lightReports.entrySet()) {
                if (!this.visible.containsKey((Object)entry.getKey())) continue;
                for (class_2338 pos : entry.getValue()) {
                    if (!(class_243.method_24953((class_2382)pos).method_1025(eye) <= rangeSq)) continue;
                    class_238 box = new class_238(pos);
                    next.add(new SuspectObjects.Marker(box, List.of(box), SuspectObjects.Category.ANOMALIES, Map.of(SuspectObjects.Icon.item(class_1802.field_27063), 1), "Light anomaly"));
                }
            }
        }
        next.sort(Comparator.comparingDouble(m -> m.bounds().method_49271(eye)));
        if (next.size() > 2048) {
            this.detailLimited = true;
            next.subList(2048, next.size()).clear();
        }
        this.markers = List.copyOf(next);
    }

    private boolean selectedClue(class_2680 state) {
        ActivityClues.Kind kind = ActivityClues.kind(state);
        return kind != null && this.config.chunkFinder.clueEnabled(kind);
    }

    private void blockChanged(class_2338 pos, class_2680 state) {
        long key = class_1923.method_8331((int)(pos.method_10263() >> 4), (int)(pos.method_10260() >> 4));
        if (this.config.chunkFinder.method.equals("Activity clues")) {
            if (this.activityReports.containsKey(key) || this.objectReports.containsKey(key) || SuspectObjects.category(state) != null) {
                this.enqueue(key);
            }
        } else {
            this.enqueue(key);
            int cx = pos.method_10263() >> 4;
            int cz = pos.method_10260() >> 4;
            if ((pos.method_10263() & 0xF) == 0) {
                this.enqueue(class_1923.method_8331((int)(cx - 1), (int)cz));
            }
            if ((pos.method_10263() & 0xF) == 15) {
                this.enqueue(class_1923.method_8331((int)(cx + 1), (int)cz));
            }
            if ((pos.method_10260() & 0xF) == 0) {
                this.enqueue(class_1923.method_8331((int)cx, (int)(cz - 1)));
            }
            if ((pos.method_10260() & 0xF) == 15) {
                this.enqueue(class_1923.method_8331((int)cx, (int)(cz + 1)));
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record ScanKey(String method, int radius, int clues, int categories) {
        static ScanKey of(ClientConfig config) {
            ChunkFinderSettings settings = config.chunkFinder;
            int clues = 0;
            int categories = 0;
            for (ActivityClues.Kind kind : ActivityClues.Kind.values()) {
                if (!settings.clueEnabled(kind)) continue;
                clues |= 1 << kind.ordinal();
            }
            for (Enum enum_ : SuspectObjects.Category.values()) {
                if (!settings.categoryEnabled((SuspectObjects.Category)enum_)) continue;
                categories |= 1 << enum_.ordinal();
            }
            return new ScanKey(settings.method, settings.simulationDistance, clues, categories);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record ChunkScore(int selfHeat, boolean hasUngrown) {
    }
}

