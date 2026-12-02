/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10185
 *  net.minecraft.class_241
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_3532
 *  net.minecraft.class_638
 *  net.minecraft.class_744
 *  net.minecraft.class_746
 */
package dev.donut.client.freecam;

import dev.donut.client.autobuild.AutoBuilderController;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.FreecamSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_239;
import net.minecraft.class_3965;
import org.lwjgl.glfw.GLFW;
import net.minecraft.class_241;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3532;
import net.minecraft.class_638;
import net.minecraft.class_744;
import net.minecraft.class_746;

@Environment(value=EnvType.CLIENT)
public final class FreecamController {
    private static FreecamController instance;
    private boolean keepSneaking;
    private boolean mining;
    private final ClientConfig config;
    private final class_744 neutralInput = new class_744(){

        public void method_3129() {
            this.field_54155 = new class_10185(false, false, false, false, false, FreecamController.this.keepSneaking, false);
            this.field_55868 = class_241.field_1340;
        }

        public void method_64054() {
        }
    };
    private class_746 player;
    private class_638 level;
    private class_744 savedInput;
    private boolean active;
    private class_243 position = class_243.field_1353;
    private class_243 previousPosition = class_243.field_1353;
    private float yaw;
    private float pitch;

    public FreecamController(ClientConfig config) {
        this.config = config;
        instance = this;
    }

    public static FreecamController getInstance() {
        return instance;
    }

    public static boolean enabled() {
        return instance != null && instance.isActive();
    }

    public FreecamSettings settings() {
        return this.config.freecam;
    }

    public class_243 position() {
        return this.position;
    }

    public float yaw() {
        return this.yaw;
    }

    public float pitch() {
        return this.pitch;
    }

    public boolean isActive() {
        class_310 client = class_310.method_1551();
        return this.active && client.field_1724 == this.player && client.field_1687 == this.level && this.player != null && this.player.method_5805() && !this.player.method_31481() && client.method_1560() == this.player;
    }

    public void setEnabled(boolean enabled) {
        if (!enabled) {
            this.disable();
            return;
        }
        if (this.isActive()) {
            this.settings().enabled = true;
            return;
        }
        this.disable();
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null || client.field_1687 == null || !client.field_1724.method_5805() || client.method_1560() != client.field_1724) {
            return;
        }
        if (client.field_1724.method_6115()) {
            client.field_1724.method_7353((class_2561)class_2561.method_43470((String)"Release the item before enabling Freecam."), true);
            return;
        }
        if (AutoBuilderController.get().isRunning()) {
            AutoBuilderController.get().pause();
        }
        this.settings().sanitize();
        this.player = client.field_1724;
        this.level = client.field_1687;
        this.savedInput = this.player.field_3913;
        this.keepSneaking = client.field_1690.field_1832.method_1434();
        this.neutralInput.method_3129();
        this.player.field_3913 = this.neutralInput;
        this.previousPosition = this.position = this.player.method_33571();
        this.yaw = this.player.method_36454();
        this.pitch = this.player.method_36455();
        if (client.field_1761 != null) {
            client.field_1761.method_2925();
        }
        this.suppressActions(client);
        this.active = true;
        this.settings().enabled = true;
    }

    public void disable() {
        if (this.player != null && this.player.field_3913 == this.neutralInput && this.savedInput != null) {
            this.player.field_3913 = this.savedInput;
        }
        if (this.active) {
            this.stopMining(class_310.method_1551());
            this.suppressActions(class_310.method_1551());
        }
        this.active = false;
        this.keepSneaking = false;
        this.mining = false;
        this.settings().enabled = false;
        this.player = null;
        this.level = null;
        this.savedInput = null;
    }

    public void tick(class_310 client) {
        if (this.active && !this.isActive()) {
            this.disable();
            return;
        }
        if (this.settings().enabled != this.active) {
            this.setEnabled(this.settings().enabled);
        }
        if (!this.isActive()) {
            return;
        }
        this.suppressActions(client);
        this.previousPosition = this.position;
        if (client.field_1755 != null || client.method_1493() || GLFW.glfwGetWindowAttrib(client.method_22683().method_4490(), GLFW.GLFW_FOCUSED) != GLFW.GLFW_TRUE) {
            this.stopMining(client);
            return;
        }
        this.mineFromPlayer(client);
        class_315 options = client.field_1690;
        double forward = FreecamController.axis(options.field_1894, options.field_1881);
        double strafe = FreecamController.axis(options.field_1849, options.field_1913);
        double vertical = FreecamController.axis(options.field_1903, options.field_1832);
        class_243 look = class_243.method_1030((float)this.pitch, (float)this.yaw);
        double radians = Math.toRadians(this.yaw);
        class_243 motion = look.method_1021(forward).method_1031(-Math.cos(radians) * strafe, vertical, -Math.sin(radians) * strafe);
        if (motion.method_1027() > 1.0E-8) {
            double speed = this.settings().speed * (options.field_1867.method_1434() ? this.settings().boostMultiplier : 1.0);
            class_243 next = this.position.method_1019(motion.method_1029().method_1021(speed));
            this.position = new class_243(Math.clamp(next.field_1352, -2.9999984E7, 2.9999984E7), Math.clamp(next.field_1351, -2048.0, 4096.0), Math.clamp(next.field_1350, -2.9999984E7, 2.9999984E7));
        }
    }

    private void mineFromPlayer(class_310 client) {
        if (client.field_1761 == null || this.player.method_6115() ||
            GLFW.glfwGetMouseButton(client.method_22683().method_4490(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) {
            this.stopMining(client);
            return;
        }
        class_239 target = this.player.method_5745(this.player.method_55754(), 1.0f, false);
        if (!(target instanceof class_3965 hit) || hit.method_17783() != class_239.class_240.field_1332) {
            this.stopMining(client);
            return;
        }
        this.mining = true;
        if (client.field_1761.method_2902(hit.method_17777(), hit.method_17780())) {
            this.player.method_6104(class_1268.field_5808);
        }
    }

    private void stopMining(class_310 client) {
        if (this.mining && client.field_1761 != null && client.field_1724 == this.player && client.field_1687 == this.level) {
            client.field_1761.method_2925();
        }
        this.mining = false;
    }

    public class_243 interpolatedPosition(float partialTick) {
        return this.previousPosition.method_35590(this.position, (double)Math.clamp(partialTick, 0.0f, 1.0f));
    }

    public void turn(double dx, double dy) {
        if (!this.isActive() || class_310.method_1551().field_1755 != null) {
            return;
        }
        this.yaw = class_3532.method_15393((float)(this.yaw + (float)(dx * 0.15)));
        this.pitch = Math.clamp(this.pitch + (float)(dy * 0.15), -90.0f, 90.0f);
    }

    private static double axis(class_304 positive, class_304 negative) {
        return (positive.method_1434() ? 1 : 0) - (negative.method_1434() ? 1 : 0);
    }

    public void suppressActions(class_310 client) {
        class_315 options = client.field_1690;
        FreecamController.release(options.field_1886);
        FreecamController.release(options.field_1904);
        FreecamController.release(options.field_1871);
        FreecamController.release(options.field_1869);
        FreecamController.release(options.field_1831);
        for (class_304 slot : options.field_1852) {
            FreecamController.release(slot);
        }
    }

    private static void release(class_304 key) {
        key.method_23481(false);
        while (key.method_1436()) {
        }
    }
}

