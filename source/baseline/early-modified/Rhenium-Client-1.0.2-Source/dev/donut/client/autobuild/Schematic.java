/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_2487
 *  net.minecraft.class_2680
 */
package dev.donut.client.autobuild;

import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2487;
import net.minecraft.class_2680;

@Environment(value=EnvType.CLIENT)
public record Schematic(String name, List<Block> blocks, class_2338 dimensions, int regionCount, List<String> warnings) {
    public Schematic {
        name = Objects.requireNonNull(name);
        blocks = List.copyOf(blocks);
        dimensions = dimensions.method_10062();
        warnings = List.copyOf(warnings);
        if (dimensions.method_10263() < 1 || dimensions.method_10264() < 1 || dimensions.method_10260() < 1 || regionCount < 1) {
            throw new IllegalArgumentException("Schematic dimensions and region count must be positive");
        }
        for (Block block : blocks) {
            class_2338 pos = block.pos();
            if (pos.method_10263() >= 0 && pos.method_10264() >= 0 && pos.method_10260() >= 0 && pos.method_10263() < dimensions.method_10263() && pos.method_10264() < dimensions.method_10264() && pos.method_10260() < dimensions.method_10260() && !block.state().method_26215()) continue;
            throw new IllegalArgumentException("Schematic blocks must be non-air and inside its bounds");
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Block(class_2338 pos, class_2680 state, class_2487 blockEntity) {
        public Block {
            pos = pos.method_10062();
            Objects.requireNonNull(state);
            blockEntity = blockEntity == null ? null : blockEntity.method_10553();
        }
    }
}

