/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.spectrebuilder;

import dev.donut.client.spectrebuilder.MaterialPlan;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public record SupplyDepotPlan(List<Slot> slots, List<MaterialPlan.Row> carrySeparately, int boxes) {
    public static SupplyDepotPlan pack(MaterialPlan materials) {
        ArrayList<Slot> slots = new ArrayList<Slot>();
        ArrayList<MaterialPlan.Row> loose = new ArrayList<MaterialPlan.Row>();
        for (MaterialPlan.Row row : materials.rows()) {
            int count;
            if (row.required() < 0L) {
                throw new IllegalArgumentException("Negative material count");
            }
            if (!row.packable()) {
                loose.add(row);
                continue;
            }
            for (long remaining = row.required(); remaining > 0L; remaining -= (long)count) {
                count = (int)Math.min((long)row.maxStack(), remaining);
                int index = slots.size();
                slots.add(new Slot(index / 27, index % 27, row.item(), count));
            }
        }
        return new SupplyDepotPlan(List.copyOf(slots), List.copyOf(loose), (slots.size() + 26) / 27);
    }

    @Environment(value=EnvType.CLIENT)
    public record Slot(int box, int slot, String item, int count) {
    }
}

