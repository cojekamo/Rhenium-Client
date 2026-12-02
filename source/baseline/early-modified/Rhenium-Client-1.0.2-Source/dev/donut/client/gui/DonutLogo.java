package dev.donut.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
final class DonutLogo {
    private static final class_2960 ICON = class_2960.method_60655("donut", "textures/gui/rhenium_icon.png");
    private static final class_2960 LOGO = class_2960.method_60655("donut", "textures/gui/rhenium_logo.png");
    private DonutLogo() {}

    // Same drawing entry point as the original rotating donut; now a static supplied image.
    static void draw(class_332 g, float x, float y, float size, double motionSpeed) {
        if (size <= 0.0f) return;
        int side = Math.max(1, Math.round(size));
        boolean small = size < 45.0f;
        int width = small ? 149 : 343;
        int height = small ? 149 : 334;
        int drawnHeight = Math.round(side * (float)height / width);
        // Same texture renderer already used by BaseFinderPanel; scale full source image.
        g.method_51448().pushMatrix();
        try {
            g.method_51448().translate(x, y + (size - drawnHeight) / 2.0f);
            g.method_51448().scale((float)side / width, (float)drawnHeight / height);
            g.method_25290(class_10799.field_56883, small ? ICON : LOGO, 0, 0, 0.0f, 0.0f,
                width, height, width, height);
        } finally {
            g.method_51448().popMatrix();
        }
    }
}
