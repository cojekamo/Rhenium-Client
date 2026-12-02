/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1923
 *  net.minecraft.class_2338
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 */
package dev.donut.client.render;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.autobuild.PlacementTransform;
import dev.donut.client.autobuild.Schematic;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2680;

@Environment(value=EnvType.CLIENT)
final class SchematicGhosts {
    private CompletableFuture<Index> pending;
    private Index current;
    private Schematic requested;
    private PlacementTransform requestedTransform;
    private final AtomicInteger generation = new AtomicInteger();

    SchematicGhosts() {
    }

    List<Ghost> nearby(class_243 camera) {
        AutoBuilderController builder = AutoBuilderController.get();
        Schematic schematic = builder.schematic();
        if (!builder.previewVisible() || schematic == null) {
            this.current = null;
            this.requested = null;
            if (this.pending != null) {
                this.generation.incrementAndGet();
                this.pending.cancel(false);
            }
            this.pending = null;
            return List.of();
        }
        PlacementTransform transform = builder.transform();
        if (schematic != this.requested || !transform.equals(this.requestedTransform)) {
            if (this.pending != null) {
                this.pending.cancel(false);
            }
            this.requested = schematic;
            this.requestedTransform = transform;
            this.current = null;
            int request = this.generation.incrementAndGet();
            this.pending = CompletableFuture.supplyAsync(() -> this.index(schematic, transform, request));
        }
        if (this.pending != null && this.pending.isDone()) {
            if (!this.pending.isCompletedExceptionally()) {
                this.current = this.pending.join();
            }
            this.pending = null;
        }
        if (this.current == null || this.current.schematic != schematic || !this.current.transform.equals(transform)) {
            return List.of();
        }
        int cx = (int)Math.floor(camera.field_1352) >> 4;
        int cz = (int)Math.floor(camera.field_1350) >> 4;
        ArrayList<Ghost> visible = new ArrayList<Ghost>();
        ArrayList<class_1923> columns = new ArrayList<class_1923>(169);
        for (int x = cx - 6; x <= cx + 6; ++x) {
            for (int z = cz - 6; z <= cz + 6; ++z) {
                columns.add(new class_1923(x, z));
            }
        }
        columns.sort(Comparator.comparingInt(p -> (p.field_9181 - cx) * (p.field_9181 - cx) + (p.field_9180 - cz) * (p.field_9180 - cz)));
        for (class_1923 column : columns) {
            for (Ghost ghost : this.current.columns.getOrDefault(column.method_8324(), List.of())) {
                if (class_243.method_24953((class_2382)ghost.pos).method_1025(camera) > 9216.0) continue;
                visible.add(ghost);
                if (visible.size() < 8192) continue;
                return visible;
            }
        }
        return visible;
    }

    private Index index(Schematic schematic, PlacementTransform transform, int request) {
        HashMap<Long, List<Ghost>> columns = new HashMap<Long, List<Ghost>>();
        for (Schematic.Block block : schematic.blocks()) {
            if (request != this.generation.get()) {
                throw new CancellationException();
            }
            class_2338 pos = transform.apply(block.pos());
            columns.computeIfAbsent(class_1923.method_8331((int)(pos.method_10263() >> 4), (int)(pos.method_10260() >> 4)), key -> new ArrayList()).add(new Ghost(pos, transform.apply(block.state())));
        }
        return new Index(schematic, transform, columns);
    }

    @Environment(value=EnvType.CLIENT)
    private record Index(Schematic schematic, PlacementTransform transform, Map<Long, List<Ghost>> columns) {
    }

    @Environment(value=EnvType.CLIENT)
    record Ghost(class_2338 pos, class_2680 state) {
    }
}

