/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_1923
 *  net.minecraft.class_1937
 *  net.minecraft.class_2374
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dev.donut.client.blockesp;

import dev.donut.client.blockesp.OreMarker;
import dev.donut.client.blockesp.VanillaOreGenerator;
import dev.donut.client.config.BlockEspSettings;
import dev.donut.client.config.ClientConfig;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2374;
import net.minecraft.class_310;
import net.minecraft.class_638;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(value=EnvType.CLIENT)
public final class BlockEspController
implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"Donut/BlockESP");
    private static final int MAX_CACHED_CHUNKS = 512;
    private static BlockEspController instance;
    private final ClientConfig config;
    private final Path scratchParent;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(Thread.ofPlatform().name("Donut BlockESP generation").daemon(true).factory());
    private final AtomicLong revision = new AtomicLong();
    private final LinkedHashMap<Long, List<OreMarker>> cache = new LinkedHashMap();
    private CompletableFuture<Result> pending;
    private long pendingRevision;
    private class_638 lastLevel;
    private long seed;
    private boolean active;
    private boolean failed;
    private boolean closed;
    private int centerX;
    private int centerZ;
    private int completed;
    private int total;
    private List<OreMarker> markers = List.of();
    private String status = "Disabled";
    private VanillaOreGenerator generator;
    private long generatorSeed;

    public BlockEspController(ClientConfig config) {
        this(config, FabricLoader.getInstance().getGameDir().resolve(".cache/donut-blockesp"));
        instance = this;
    }

    public BlockEspController(ClientConfig config, Path scratchParent) {
        this.config = config;
        this.scratchParent = scratchParent;
    }

    public static BlockEspController get() {
        return instance;
    }

    public List<OreMarker> snapshot() {
        return this.markers;
    }

    public String status() {
        return this.status;
    }

    public int completedChunks() {
        return this.completed;
    }

    public int totalChunks() {
        return this.total;
    }

    public void tick(class_310 client) {
        class_1923 next;
        long nextSeed;
        if (this.closed) {
            return;
        }
        this.collect();
        BlockEspSettings settings = this.config.blockEsp;
        if (!settings.enabled || client.field_1687 == null || client.field_1724 == null) {
            this.deactivate(settings.enabled ? "Join a world to predict ores" : "Disabled");
            return;
        }
        if (!client.field_1687.method_27983().equals(class_1937.field_25179)) {
            this.deactivate("Overworld only");
            return;
        }
        if (!settings.emerald && !settings.coal) {
            this.deactivate("Select an ore in BlockESP settings");
            return;
        }
        try {
            nextSeed = BlockEspSettings.parseSeed(settings.seed);
        }
        catch (IllegalArgumentException error) {
            this.deactivate(error.getMessage());
            return;
        }
        if (!this.active || client.field_1687 != this.lastLevel || nextSeed != this.seed) {
            this.invalidate();
            this.lastLevel = client.field_1687;
            this.seed = nextSeed;
            this.active = true;
        }
        class_1923 center = client.field_1724.method_31476();
        this.centerX = center.field_9181;
        this.centerZ = center.field_9180;
        this.total = (settings.radius * 2 + 1) * (settings.radius * 2 + 1);
        this.publish(client);
        if (this.failed) {
            return;
        }
        if (this.pending == null && (next = BlockEspController.nextChunk(this.centerX, this.centerZ, settings.radius, this.cache.keySet())) != null) {
            long token = this.revision.get();
            long requestedSeed = this.seed;
            this.pendingRevision = token;
            this.pending = CompletableFuture.supplyAsync(() -> this.generate(token, requestedSeed, next), this.worker);
        }
        this.status = this.completed == this.total ? "Ready - original ore positions" : "Predicting " + this.completed + " / " + this.total + " chunks";
    }

    private Result generate(long token, long requestedSeed, class_1923 chunk) {
        try {
            if (token != this.revision.get()) {
                Result result = null;
                return result;
            }
            if (this.generator != null && (this.generatorSeed != requestedSeed || this.generator.shouldRecycle())) {
                this.releaseGenerator();
            }
            if (this.generator == null) {
                this.generator = new VanillaOreGenerator(requestedSeed, this.scratchParent);
                this.generatorSeed = requestedSeed;
            }
            if (token != this.revision.get()) {
                Result result = null;
                return result;
            }
            Result result = new Result(token, chunk.method_8324(), this.generator.predict(chunk.field_9181, chunk.field_9180));
            return result;
        }
        catch (Exception error) {
            if (token != this.revision.get()) {
                Result result = null;
                return result;
            }
            throw new CompletionException(error);
        }
        finally {
            if (token != this.revision.get()) {
                this.releaseGenerator();
            }
        }
    }

    private void collect() {
        if (this.pending == null || !this.pending.isDone()) {
            return;
        }
        try {
            Result result = this.pending.join();
            if (result != null && result.revision == this.revision.get()) {
                this.cache.put(result.chunk, result.markers);
                while (this.cache.size() > 512) {
                    this.cache.remove(this.cache.keySet().iterator().next());
                }
            }
        }
        catch (RuntimeException error) {
            if (this.pendingRevision == this.revision.get()) {
                this.failed = true;
                this.status = "Prediction failed - Rescan to retry (see latest.log)";
                LOGGER.error("BlockESP could not generate vanilla ore predictions", (Throwable)error);
                this.worker.execute(this::releaseGenerator);
            }
        }
        finally {
            this.pending = null;
        }
    }

    private void publish(class_310 client) {
        BlockEspSettings settings = this.config.blockEsp;
        ArrayList<OreMarker> found = new ArrayList<OreMarker>();
        this.completed = 0;
        for (Map.Entry<Long, List<OreMarker>> entry : this.cache.entrySet()) {
            class_1923 chunk = new class_1923(entry.getKey().longValue());
            if (Math.abs(chunk.field_9181 - this.centerX) > settings.radius || Math.abs(chunk.field_9180 - this.centerZ) > settings.radius) continue;
            ++this.completed;
            for (OreMarker marker2 : entry.getValue()) {
                if (marker2.kind() != OreMarker.Kind.EMERALD ? !settings.coal : !settings.emerald) continue;
                if (client.field_1687.method_22340(marker2.pos()) && client.field_1687.method_8320(marker2.pos()).method_26215()) continue;
                found.add(marker2);
            }
        }
        found.sort(Comparator.comparingDouble(marker -> marker.pos().method_19770((class_2374)client.field_1724.method_73189())));
        this.markers = List.copyOf(found);
    }

    static class_1923 nextChunk(int centerX, int centerZ, int radius, Set<Long> cached) {
        class_1923 nearest = null;
        int distance = Integer.MAX_VALUE;
        for (int z = -radius; z <= radius; ++z) {
            for (int x = -radius; x <= radius; ++x) {
                int squared;
                int cx = centerX + x;
                int cz = centerZ + z;
                if (Math.abs((long)cx) > 1874999L || Math.abs((long)cz) > 1874999L || cached.contains(class_1923.method_8331((int)cx, (int)cz)) || (squared = x * x + z * z) >= distance) continue;
                nearest = new class_1923(cx, cz);
                distance = squared;
            }
        }
        return nearest;
    }

    public void rescan() {
        if (!this.closed) {
            this.invalidate();
            this.active = false;
            this.status = "Waiting to predict";
        }
    }

    public void disconnect() {
        if (!this.closed) {
            this.deactivate("Join a world to predict ores");
        }
    }

    private void deactivate(String message) {
        if (this.active) {
            this.invalidate();
        }
        this.active = false;
        this.lastLevel = null;
        this.status = message;
    }

    private void invalidate() {
        this.revision.incrementAndGet();
        this.cache.clear();
        this.markers = List.of();
        this.total = 0;
        this.completed = 0;
        this.failed = false;
        this.worker.execute(this::releaseGenerator);
    }

    private void releaseGenerator() {
        if (this.generator != null) {
            this.generator.close();
            this.generator = null;
        }
    }

    @Override
    public void close() {
        if (this.closed) {
            return;
        }
        this.invalidate();
        this.closed = true;
        this.active = false;
        this.lastLevel = null;
        this.worker.shutdown();
        if (instance == this) {
            instance = null;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Result(long revision, long chunk, List<OreMarker> markers) {
    }
}

