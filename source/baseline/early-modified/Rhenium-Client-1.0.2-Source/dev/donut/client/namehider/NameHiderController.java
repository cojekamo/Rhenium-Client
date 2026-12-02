/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 */
package dev.donut.client.namehider;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.namehider.SidebarTextSanitizer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_310;

@Environment(value=EnvType.CLIENT)
public final class NameHiderController {
    private static NameHiderController instance;
    private final ClientConfig config;

    public NameHiderController(ClientConfig config) {
        this.config = config;
        instance = this;
    }

    public static boolean isEnabled() {
        return instance != null && NameHiderController.instance.config.nameHider.enabled;
    }

    public static class_2561 sanitize(class_2561 original) {
        if (!NameHiderController.isEnabled() || NameHiderController.blurScoreboard()) {
            return original;
        }
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null) {
            return original;
        }
        return SidebarTextSanitizer.replaceUsername(original, client.field_1724.method_5820());
    }

    public static boolean blurScoreboard() {
        return NameHiderController.isEnabled() && NameHiderController.instance.config.nameHider.blurScoreboard;
    }
}

