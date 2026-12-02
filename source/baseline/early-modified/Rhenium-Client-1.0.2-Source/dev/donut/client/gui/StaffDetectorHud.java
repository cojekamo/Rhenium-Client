/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 */
package dev.donut.client.gui;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.StaffDetectorSettings;
import dev.donut.client.gui.UiPaint;
import dev.donut.client.staff.StaffDetectorController;
import dev.donut.client.staff.StaffDetectorEngine;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

@Environment(value=EnvType.CLIENT)
public final class StaffDetectorHud {
    private StaffDetectorHud() {
    }

    public static void render(class_332 g, ClientConfig config, StaffDetectorController controller) {
        class_310 mc = class_310.method_1551();
        StaffDetectorSettings settings = config.staffDetector;
        if (!settings.enabled || !settings.showHud || !config.showHud || mc.field_1724 == null || mc.field_1755 != null || mc.field_1690.field_1842) {
            return;
        }
        ArrayList<Object> lines = new ArrayList<Object>();
        ArrayList<Integer> colors = new ArrayList<Integer>();
        lines.add("Staff Detector | Observed presence");
        colors.add(-1708039);
        List<StaffDetectorEngine.View> views = controller.views().stream().filter(view -> view.online() || view.nearby() || view.possibleHidden() || view.rosterLost() || view.recentSpectator()).toList();
        for (StaffDetectorEngine.View view2 : views.stream().limit(settings.maxHudRows).toList()) {
            lines.add((config.nameHider.enabled ? "Staff member" : view2.name()) + " | " + view2.description());
            colors.add(view2.invisible() || view2.spectator() ? -14219 : (view2.possibleHidden() || view2.recentSpectator() || view2.online() && !view2.listed() ? -7007 : -4863526));
        }
        if (views.isEmpty()) {
            lines.add("No staff presence observed");
            colors.add(-4863526);
        }
        if (views.size() > settings.maxHudRows) {
            lines.add("+" + (views.size() - settings.maxHudRows) + " more in staff list");
            colors.add(-4863526);
        }
        lines.add("Hidden presence is unknown");
        colors.add(-6508607);
        int w = Math.min(Math.min(460, g.method_51421() - 16), lines.stream().mapToInt(arg_0 -> ((class_327)mc.field_1772).method_1727(arg_0)).max().orElse(100) + 16);
        int x = 8;
        int y = 8;
        int h = 12 + lines.size() * 12;
        UiPaint.round(g, x, y, w, h, 5, -803988441);
        for (int index = 0; index < lines.size(); ++index) {
            g.method_51433(mc.field_1772, mc.field_1772.method_27523((String)lines.get(index), Math.max(1, w - 16)), x + 8, y + 7 + index * 12, ((Integer)colors.get(index)).intValue(), false);
        }
    }
}

