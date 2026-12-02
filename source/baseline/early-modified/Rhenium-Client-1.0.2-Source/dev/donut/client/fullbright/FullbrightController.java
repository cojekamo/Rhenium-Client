/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_310
 */
package dev.donut.client.fullbright;

import dev.donut.client.config.ClientConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;

@Environment(value=EnvType.CLIENT)
public final class FullbrightController
implements AutoCloseable {
    public static final double GAMMA = 1000.0;
    private static FullbrightController instance;
    private final ClientConfig config;
    private class_310 client;
    private boolean previousActive;
    private boolean closed;

    public FullbrightController(ClientConfig config) {
        this.config = config;
        instance = this;
    }

    public static FullbrightController getInstance() {
        return instance;
    }

    public boolean isActive() {
        return !this.closed && this.config.fullbright.enabled;
    }

    public static double effectiveGamma(double originalGamma) {
        return instance != null && instance.isActive() ? 1000.0 : originalGamma;
    }

    public void tick(class_310 client) {
        this.client = client;
        boolean active = this.isActive();
        if (active == this.previousActive) {
            return;
        }
        this.previousActive = active;
        client.field_1773.method_22974().method_3314();
    }

    @Override
    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        this.previousActive = false;
        if (this.client != null) {
            this.client.field_1773.method_22974().method_3314();
        }
    }
}

