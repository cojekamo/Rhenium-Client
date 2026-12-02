/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package dev.donut.client.light;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.LightDebugSettings;
import dev.donut.client.light.LightSnapshot;
import dev.donut.client.light.SessionWorker;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_310;
import net.minecraft.class_638;

@Environment(value=EnvType.CLIENT)
public final class LightDebugScanner
implements AutoCloseable {
    private final ClientConfig config;
    private final SessionWorker<Map<Integer, List<class_238>>> worker = new SessionWorker("Donut-Light-Debug");
    private class_638 world;
    private LightSnapshot collecting;
    private long lastScan;
    private int radius = -1;
    private int minLight = -1;
    private boolean denoise;
    private Map<Integer, List<class_238>> data = Map.of();

    public LightDebugScanner(ClientConfig config) {
        this.config = config;
    }

    public Map<Integer, List<class_238>> snapshot() {
        return this.config.lightDebug.enabled ? this.data : Map.of();
    }

    public void clear() {
        this.worker.close();
        this.world = null;
        this.collecting = null;
        this.data = Map.of();
        this.lastScan = 0L;
    }

    @Override
    public void close() {
        this.clear();
    }

    public void tick(class_310 mc) {
        LightDebugSettings s = this.config.lightDebug;
        if (!s.enabled || mc.field_1687 == null || mc.field_1724 == null) {
            if (this.world != null || this.collecting != null || this.worker.busy() || !this.data.isEmpty()) {
                this.clear();
            }
            return;
        }
        if (this.world != mc.field_1687 || this.radius != s.radius || this.minLight != s.minLight || this.denoise != s.denoise) {
            this.clear();
            this.world = mc.field_1687;
            this.radius = s.radius;
            this.minLight = s.minLight;
            this.denoise = s.denoise;
        }
        this.worker.poll(result -> {
            this.data = result;
        });
        if (this.worker.busy()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (this.collecting == null) {
            if (now - this.lastScan < 1000L) {
                return;
            }
            this.collecting = new LightSnapshot(mc.field_1724.method_31476(), this.radius, this.minLight);
        }
        if (this.collecting.collect(mc.field_1687)) {
            Map<class_2338, Integer> hits = this.collecting.hits();
            boolean filter = this.denoise;
            int minimum = this.minLight;
            this.collecting = null;
            this.lastScan = now;
            this.worker.submit(() -> LightDebugScanner.buildBoxes(hits, filter, minimum));
        }
    }

    public static int fillColor(int base, int light) {
        float t = Math.clamp((float)light / 15.0f, 0.0f, 1.0f);
        int r = LightDebugScanner.lerp(base >>> 16 & 0xFF, 255, t);
        int g = LightDebugScanner.lerp(base >>> 8 & 0xFF, 255, t);
        int b = LightDebugScanner.lerp(base & 0xFF, 255, t);
        return Math.round((float)(base >>> 24) * (0.5f + 0.5f * t)) << 24 | r << 16 | g << 8 | b;
    }

    public static int strokeColor(int fill) {
        return 0xFF000000 | Math.round((float)(fill >>> 16 & 0xFF) * 0.45f) << 16 | Math.round((float)(fill >>> 8 & 0xFF) * 0.45f) << 8 | Math.round((float)(fill & 0xFF) * 0.45f);
    }

    private static int lerp(int a, int b, float t) {
        return Math.round((float)a + (float)(b - a) * t);
    }

    static Map<Integer, List<class_238>> buildBoxes(Map<class_2338, Integer> hits, boolean denoise, int minLight) {
        HashSet<class_2338> skip = new HashSet<class_2338>();
        if (denoise) {
            for (Map.Entry<class_2338, Integer> entry : hits.entrySet()) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new CancellationException();
                }
                class_2338 source = entry.getKey();
                int light2 = entry.getValue();
                if (light2 < minLight + 1 || light2 > minLight + 2 || skip.contains(source)) continue;
                boolean stronger = false;
                for (int x = -1; x <= 1 && !stronger; ++x) {
                    block2: for (int y = -1; y <= 1 && !stronger; ++y) {
                        for (int z = -1; z <= 1; ++z) {
                            if (hits.getOrDefault(source.method_10069(x, y, z), 0) <= light2) continue;
                            stronger = true;
                            continue block2;
                        }
                    }
                }
                if (stronger) continue;
                ArrayDeque<class_2338> queue = new ArrayDeque<class_2338>();
                queue.add(source);
                skip.add(source);
                while (!queue.isEmpty()) {
                    if (Thread.currentThread().isInterrupted()) {
                        throw new CancellationException();
                    }
                    class_2338 pos = (class_2338)queue.removeFirst();
                    class_2350[] class_2350Array = class_2350.values();
                    int n = class_2350Array.length;
                    for (int i = 0; i < n; ++i) {
                        class_2350 dir = class_2350Array[i];
                        class_2338 next = pos.method_10093(dir);
                        int value = hits.getOrDefault(next, 0);
                        if (value < minLight || value > light2 || !skip.add(next)) continue;
                        queue.addLast(next);
                    }
                }
            }
        }
        HashMap<Integer, List> built = new HashMap<Integer, List>();
        int count = 0;
        for (Map.Entry<class_2338, Integer> entry : hits.entrySet()) {
            if (Thread.currentThread().isInterrupted()) {
                throw new CancellationException();
            }
            class_2338 pos = entry.getKey();
            if (skip.contains(pos)) continue;
            boolean exposed = false;
            for (class_2350 dirx : class_2350.values()) {
                class_2338 next = pos.method_10093(dirx);
                if (hits.containsKey(next) && !skip.contains(next)) continue;
                exposed = true;
                break;
            }
            if (!exposed) continue;
            built.computeIfAbsent(entry.getValue(), k -> new ArrayList()).add(new class_238(pos));
            if (++count < 12000) continue;
            break;
        }
        built.replaceAll((light, boxes) -> List.copyOf(boxes));
        return Map.copyOf(built);
    }
}

