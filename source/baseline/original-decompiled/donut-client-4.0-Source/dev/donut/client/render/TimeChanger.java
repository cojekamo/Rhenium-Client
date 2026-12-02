/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_12197
 *  net.minecraft.class_12202
 *  net.minecraft.class_12205
 *  net.minecraft.class_12205$class_12314
 *  net.minecraft.class_12206
 *  net.minecraft.class_12211
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  net.minecraft.class_2874
 *  net.minecraft.class_2874$class_12326
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package dev.donut.client.render;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.mixin.TimeChangerClientLevelAccessor;
import java.util.Set;
import java.util.function.LongSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12197;
import net.minecraft.class_12202;
import net.minecraft.class_12205;
import net.minecraft.class_12206;
import net.minecraft.class_12211;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2874;
import net.minecraft.class_310;
import net.minecraft.class_638;

@Environment(value=EnvType.CLIENT)
public final class TimeChanger {
    private static final Set<class_12197<?>> VISUAL_ATTRIBUTES = Set.of(class_12206.field_64340, class_12206.field_64341, class_12206.field_64342, class_12206.field_64344, class_12206.field_64339, class_12206.field_63746, class_12206.field_64126, class_12206.field_63742, class_12206.field_64345, class_12206.field_64346);
    private static TimeChanger instance;
    private final ClientConfig config;
    private class_638 world;
    private class_12205 environment;
    private long gameTime;
    private long visualDayTime;

    private TimeChanger(ClientConfig config) {
        this.config = config;
    }

    public static TimeChanger install(ClientConfig config) {
        instance = new TimeChanger(config);
        return instance;
    }

    public static <Value> Value sample(class_12202 probe, class_1937 level, class_243 position, class_12211 biomes, class_12197<Value> attribute) {
        class_638 clientLevel;
        block5: {
            block4: {
                if (instance == null || !TimeChanger.instance.config.timeChanger.enabled || !VISUAL_ATTRIBUTES.contains(attribute) || !(level instanceof class_638)) break block4;
                clientLevel = (class_638)level;
                if (position != null) break block5;
            }
            return null;
        }
        class_310 client = class_310.method_1551();
        class_2874 dimension = level.method_8597();
        if (client.field_1687 != level || client.field_1773.method_19418().method_75756() != probe || dimension.comp_5219() || dimension.comp_5220() != class_2874.class_12326.field_64386) {
            return null;
        }
        return (Value)instance.environment(clientLevel).method_75696(attribute, position, biomes);
    }

    private class_12205 environment(class_638 level) {
        long nextGameTime = level.method_75260();
        long dayTime = level.method_8532();
        long nextVisualDayTime = dayTime - (long)Math.floorMod(dayTime, 24000) + (long)this.config.timeChanger.time;
        if (level != this.world) {
            this.visualDayTime = nextVisualDayTime;
            class_12205.class_12314 builder = class_12205.method_76394();
            ((TimelineClock)builder).donut$setTimelineClock(() -> this.visualDayTime);
            this.environment = ((TimeChangerClientLevelAccessor)level).donut$addEnvironmentLayers(builder).method_76410();
            this.world = level;
        } else if (nextGameTime != this.gameTime || nextVisualDayTime != this.visualDayTime) {
            this.visualDayTime = nextVisualDayTime;
            this.environment.method_76405();
        }
        this.gameTime = nextGameTime;
        return this.environment;
    }

    public void disconnect() {
        this.environment = null;
        this.world = null;
    }

    @Environment(value=EnvType.CLIENT)
    public static interface TimelineClock {
        public void donut$setTimelineClock(LongSupplier var1);
    }
}

