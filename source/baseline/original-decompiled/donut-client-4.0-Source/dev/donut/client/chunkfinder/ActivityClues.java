/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2246
 *  net.minecraft.class_2680
 *  net.minecraft.class_2769
 *  net.minecraft.class_4481
 */
package dev.donut.client.chunkfinder;

import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.EnumMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2246;
import net.minecraft.class_2680;
import net.minecraft.class_2769;
import net.minecraft.class_4481;

@Environment(value=EnvType.CLIENT)
public final class ActivityClues {
    public static Kind kind(class_2680 state) {
        if (state.method_27852(class_2246.field_9993) || state.method_27852(class_2246.field_10463)) {
            return Kind.KELP;
        }
        if (state.method_27852(class_2246.field_28675) || state.method_27852(class_2246.field_28676)) {
            return Kind.CAVE_VINES;
        }
        if (state.method_27852(class_2246.field_10597)) {
            return Kind.VINES;
        }
        if (state.method_27852(class_2246.field_27161) || state.method_27852(class_2246.field_27164) || state.method_27852(class_2246.field_27163) || state.method_27852(class_2246.field_27162)) {
            return Kind.AMETHYST;
        }
        if (state.method_27852(class_2246.field_10211) || state.method_27852(class_2246.field_10108)) {
            return Kind.BAMBOO;
        }
        if (state.method_27852(class_2246.field_10302)) {
            return Kind.COCOA;
        }
        if (state.method_27852(class_2246.field_20421) || state.method_27852(class_2246.field_20422)) {
            return Kind.BEES;
        }
        return null;
    }

    @Environment(value=EnvType.CLIENT)
    public static enum Kind {
        KELP("Kelp"),
        CAVE_VINES("Cave vines"),
        VINES("Vines"),
        AMETHYST("Amethyst"),
        BAMBOO("Bamboo"),
        COCOA("Cocoa"),
        BEES("Bee nests / hives");

        public final String label;

        private Kind(String label) {
            this.label = label;
        }
    }

    @Environment(value=EnvType.CLIENT)
    public static final class Summary {
        private final EnumMap<Kind, Integer> counts = new EnumMap(Kind.class);
        private int honeyNests;
        private int hives;

        public void add(class_2680 state) {
            Kind kind = ActivityClues.kind(state);
            if (kind == null) {
                return;
            }
            this.counts.merge(kind, 1, Integer::sum);
            if (state.method_27852(class_2246.field_20421) && (Integer)state.method_11654((class_2769)class_4481.field_20420) > 0) {
                ++this.honeyNests;
            }
            if (state.method_27852(class_2246.field_20422)) {
                ++this.hives;
            }
        }

        public int score() {
            return Math.min(4, this.honeyNests * 2) + Math.min(4, this.hives * 4);
        }

        public boolean empty() {
            return this.counts.isEmpty();
        }

        public int count(Kind kind) {
            return this.counts.getOrDefault((Object)kind, 0);
        }

        public String evidence() {
            ArrayList<CallSite> lines = new ArrayList<CallSite>();
            if (this.honeyNests > 0) {
                lines.add((CallSite)((Object)("Nests with honey: " + this.honeyNests)));
            }
            if (this.hives > 0) {
                lines.add((CallSite)((Object)("Crafted beehives: " + this.hives)));
            }
            return lines.isEmpty() ? "Natural growth alone is inconclusive" : String.join((CharSequence)" | ", lines);
        }

        public String context() {
            ArrayList lines = new ArrayList();
            this.counts.forEach((kind, count) -> lines.add(kind.label + ": " + count));
            return String.join((CharSequence)" / ", lines);
        }
    }
}

