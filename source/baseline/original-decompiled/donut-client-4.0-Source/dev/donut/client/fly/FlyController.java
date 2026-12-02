/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_1132
 *  net.minecraft.class_1656
 *  net.minecraft.class_1656$class_11347
 *  net.minecraft.class_1657
 *  net.minecraft.class_1934
 *  net.minecraft.class_2696
 *  net.minecraft.class_310
 *  net.minecraft.class_3222
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  net.minecraft.server.MinecraftServer
 */
package dev.donut.client.fly;

import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.FlySettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1132;
import net.minecraft.class_1656;
import net.minecraft.class_1657;
import net.minecraft.class_1934;
import net.minecraft.class_2696;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.server.MinecraftServer;

@Environment(value=EnvType.CLIENT)
public final class FlyController {
    private static FlyController instance;
    private final ClientConfig config;
    private volatile Session session;
    private Session serverSession;

    public FlyController(ClientConfig config) {
        this.config = config;
        instance = this;
    }

    public static FlyController getInstance() {
        return instance;
    }

    public static boolean enabled() {
        return instance != null && instance.isActive();
    }

    public FlySettings settings() {
        return this.config.fly;
    }

    public boolean isActive() {
        Session current = this.session;
        class_310 client = class_310.method_1551();
        return current != null && !current.closed && current.matches(client);
    }

    public void setEnabled(boolean enabled) {
        Session created;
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
        class_1132 server = client.method_1576();
        if (client.field_1724 == null || client.field_1687 == null || client.field_1761 == null) {
            return;
        }
        if (!client.field_1724.method_5805() || client.field_1724.method_31481()) {
            return;
        }
        this.session = created = new Session(client, server);
        this.settings().enabled = true;
        if (server == null) {
            created.applyClient(client);
        } else {
            server.execute(() -> this.serverTick((MinecraftServer)server));
        }
    }

    public void disable() {
        Session previous = this.session;
        this.session = null;
        this.settings().enabled = false;
        if (previous == null) {
            return;
        }
        previous.closed = true;
        previous.restoreClient(class_310.method_1551());
        if (previous.server != null) {
            previous.server.execute(() -> this.serverTick((MinecraftServer)previous.server));
        }
    }

    public void clientDisconnected(class_634 handler, class_310 client) {
        Session captured = this.session;
        if (captured == null || captured.player.field_3944 != handler) {
            return;
        }
        captured.disconnecting = true;
        captured.closed = true;
        client.execute(() -> {
            if (this.session == captured) {
                this.disable();
            }
        });
    }

    public void tick(class_310 client) {
        Session current = this.session;
        if (current != null && (current.closed || !current.matches(client))) {
            this.disable();
            return;
        }
        if (this.settings().enabled != (current != null)) {
            this.setEnabled(this.settings().enabled);
        }
        if ((current = this.session) != null && !current.closed && current.serverReady) {
            current.applyClient(client);
        }
    }

    public static void onServerAbilities(class_2696 packet) {
        Session current;
        FlyController controller = instance;
        Session session = current = controller == null ? null : controller.session;
        if (current == null || current.closed || current.server != null) {
            return;
        }
        class_310 client = class_310.method_1551();
        if (!current.matches(client)) {
            return;
        }
        current.clientMode = client.field_1761.method_2920();
        current.clientFlags = new FlightFlags(packet.method_11699(), packet.method_11698());
    }

    public void serverTick(MinecraftServer server) {
        Session desired = this.session;
        if (desired != null && (desired.closed || desired.server != server)) {
            desired = null;
        }
        if (this.serverSession != null && this.serverSession.server == server && this.serverSession != desired) {
            this.serverSession.restoreServer();
            this.serverSession = null;
        }
        if (desired == null) {
            return;
        }
        class_3222 player = server.method_3760().method_14602(desired.player.method_5667());
        if (player == null || !player.method_5805() || player.method_31481() || desired.serverPlayer != null && desired.serverPlayer != player) {
            desired.closed = true;
            if (this.serverSession != null) {
                this.serverSession.restoreServer();
                this.serverSession = null;
            }
            return;
        }
        if (this.serverSession == null) {
            desired.serverPlayer = player;
            desired.serverMode = player.method_68876();
            desired.serverFlags = FlightFlags.of(player.method_31549());
            this.serverSession = desired;
        }
        desired.applyServer();
        desired.serverReady = true;
    }

    public void serverDisconnected(MinecraftServer server, class_3222 player) {
        Session current = this.session;
        if (current != null && current.server == server && current.player.method_5667().equals(player.method_5667())) {
            current.closed = true;
        }
        server.execute(() -> this.serverTick(server));
    }

    public void serverStopping(MinecraftServer server) {
        Session current = this.session;
        if (current != null && current.server == server) {
            current.closed = true;
        }
        if (this.serverSession != null && this.serverSession.server == server) {
            this.serverSession.restoreServer();
            this.serverSession = null;
        }
    }

    public static class_1656.class_11347 abilitiesForSave(class_1657 player, class_1656 abilities) {
        Session current;
        FlyController controller = instance;
        Session session = current = controller == null ? null : controller.serverSession;
        if (current == null || current.serverPlayer != player) {
            return abilities.method_71387();
        }
        class_1656 saved = new class_1656();
        saved.method_71386(abilities.method_71387());
        current.serverBaseline().restore(saved);
        return saved.method_71387();
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Session {
        final class_1132 server;
        final class_746 player;
        final class_638 level;
        volatile boolean disconnecting;
        volatile boolean closed;
        volatile boolean serverReady;
        class_1934 clientMode;
        FlightFlags clientFlags;
        class_3222 serverPlayer;
        class_1934 serverMode;
        FlightFlags serverFlags;

        Session(class_310 client, class_1132 server) {
            this.server = server;
            this.serverReady = server == null;
            this.player = client.field_1724;
            this.level = client.field_1687;
            this.clientMode = client.field_1761.method_2920();
            this.clientFlags = FlightFlags.of(this.player.method_31549());
        }

        boolean matches(class_310 client) {
            return client.field_1724 == this.player && client.field_1687 == this.level && client.field_1761 != null && client.method_1576() == this.server && this.player.method_5805() && !this.player.method_31481();
        }

        void applyClient(class_310 client) {
            class_1934 mode = client.field_1761.method_2920();
            if (this.clientMode != mode) {
                this.clientMode = mode;
                this.clientFlags = FlightFlags.forMode(mode);
            }
            class_1656 abilities = this.player.method_31549();
            boolean changed = !abilities.field_7478 || !abilities.field_7479;
            abilities.field_7478 = true;
            abilities.field_7479 = true;
            if (changed) {
                this.player.method_7355();
            }
        }

        void restoreClient(class_310 client) {
            if (client.field_1724 != this.player || client.field_1687 != this.level || client.field_1761 == null) {
                return;
            }
            class_1934 mode = client.field_1761.method_2920();
            (this.clientMode == mode ? this.clientFlags : FlightFlags.forMode(mode)).restore(this.player.method_31549());
            if (!this.disconnecting) {
                this.player.method_7355();
            }
        }

        FlightFlags serverBaseline() {
            class_1934 mode = this.serverPlayer.method_68876();
            return this.serverMode == mode ? this.serverFlags : FlightFlags.forMode(mode);
        }

        void applyServer() {
            class_1934 mode = this.serverPlayer.method_68876();
            if (this.serverMode != mode) {
                this.serverMode = mode;
                this.serverFlags = FlightFlags.forMode(mode);
            }
            class_1656 abilities = this.serverPlayer.method_31549();
            boolean changed = !abilities.field_7478 || !abilities.field_7479;
            abilities.field_7478 = true;
            abilities.field_7479 = true;
            if (changed) {
                this.serverPlayer.method_7355();
            }
        }

        void restoreServer() {
            if (this.serverPlayer == null) {
                return;
            }
            this.serverBaseline().restore(this.serverPlayer.method_31549());
            this.serverPlayer.method_7355();
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record FlightFlags(boolean mayfly, boolean flying) {
        static FlightFlags of(class_1656 abilities) {
            return new FlightFlags(abilities.field_7478, abilities.field_7479);
        }

        static FlightFlags forMode(class_1934 mode) {
            class_1656 abilities = new class_1656();
            mode.method_8382(abilities);
            return FlightFlags.of(abilities);
        }

        void restore(class_1656 abilities) {
            abilities.field_7478 = this.mayfly;
            abilities.field_7479 = this.flying;
        }
    }
}

