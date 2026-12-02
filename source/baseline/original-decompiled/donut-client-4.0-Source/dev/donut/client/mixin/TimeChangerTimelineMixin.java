/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_12205$class_12314
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package dev.donut.client.mixin;

import dev.donut.client.render.TimeChanger;
import java.util.function.LongSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_12205;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Environment(value=EnvType.CLIENT)
@Mixin(value={class_12205.class_12314.class})
abstract class TimeChangerTimelineMixin
implements TimeChanger.TimelineClock {
    @Unique
    private LongSupplier donut$timelineClock;

    TimeChangerTimelineMixin() {
    }

    @Override
    public void donut$setTimelineClock(LongSupplier clock) {
        this.donut$timelineClock = clock;
    }

    @ModifyVariable(method={"method_76420"}, at=@At(value="HEAD"), argsOnly=true, ordinal=0)
    private LongSupplier donut$useVisualClock(LongSupplier clock) {
        return this.donut$timelineClock == null ? clock : this.donut$timelineClock;
    }
}

