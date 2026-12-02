/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2338
 *  net.minecraft.class_2374
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 */
package dev.donut.client.gui;

import dev.donut.client.blockesp.BlockEspController;
import dev.donut.client.blockesp.OreMarker;
import dev.donut.client.config.BlockEspSettings;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.gui.UiPaint;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_2374;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class BlockEspHud {
    private BlockEspHud() {
    }

    public static void render(class_332 graphics, ClientConfig config, BlockEspController controller) {
        class_310 client = class_310.method_1551();
        BlockEspSettings settings = config.blockEsp;
        if (!settings.enabled || !settings.showHud || !config.showHud || client.field_1690.field_1842 || client.field_1724 == null || client.field_1755 != null) {
            return;
        }
        ArrayList<Object> text = new ArrayList<Object>();
        ArrayList<Integer> colors = new ArrayList<Integer>();
        text.add("BlockESP | Predicted");
        colors.add(-1708039);
        text.add(controller.status());
        colors.add(-4996141);
        for (OreMarker.Kind kind : OreMarker.Kind.values()) {
            if (kind == OreMarker.Kind.EMERALD ? !settings.emerald : !settings.coal) continue;
            List<OreMarker> hits = controller.snapshot().stream().filter(marker -> marker.kind() == kind).toList();
            String label = (kind == OreMarker.Kind.EMERALD ? "Emerald" : "Coal") + ": " + hits.size();
            if (!hits.isEmpty()) {
                class_2338 pos = hits.getFirst().pos();
                int distance = (int)Math.round(Math.sqrt(pos.method_19770((class_2374)client.field_1724.method_73189())));
                label = label + " | " + pos.method_10263() + ", " + pos.method_10264() + ", " + pos.method_10260() + " | " + distance + "m";
            }
            text.add(label);
            colors.add(0xFF000000 | (kind == OreMarker.Kind.EMERALD ? settings.emeraldColor : settings.coalColor));
        }
        int maxWidth = Math.max(80, graphics.method_51421() - 24);
        int w = text.stream().mapToInt(arg_0 -> ((class_327)client.field_1772).method_1727(arg_0)).max().orElse(100) + 16;
        w = Math.min(w, maxWidth);
        int h = text.size() * 12 + 12;
        int x = 8;
        int y = graphics.method_51443() - h - 8;
        UiPaint.round(graphics, x, y, w, h, 5, -1072423897);
        for (int i = 0; i < text.size(); ++i) {
            graphics.method_51433(client.field_1772, client.field_1772.method_27523((String)text.get(i), w - 16), x + 8, y + 7 + i * 12, ((Integer)colors.get(i)).intValue(), false);
        }
    }
}

