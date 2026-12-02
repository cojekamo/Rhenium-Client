package dev.donut.client.gui;

import dev.donut.client.DonutClient;
import java.awt.Desktop;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7529;

/** Uses the same screen, text editor and buttons as SoundSettingsJsonScreen. */
@Environment(EnvType.CLIENT)
final class ReleaseToolsScreen extends class_437 {
    private static final String VERSION = DonutClient.RELEASE_VERSION;
    private final class_437 parent;
    private final boolean updates;
    private String notes = "";
    private String status = "";

    ReleaseToolsScreen(class_437 parent, boolean updates) {
        super(class_2561.method_43470(updates ? "Rhenium updates" : "Rhenium debugging"));
        this.parent = parent;
        this.updates = updates;
    }

    protected void method_25426() {
        int width = Math.min(310, this.field_22789 - 24);
        int x = (this.field_22789 - width) / 2;
        int y = this.field_22790 - 30;
        if (!this.updates) {
            class_7529 editor = (class_7529)this.method_37063((class_364)class_7529.method_71507()
                .method_71508(x).method_71512(58).method_71513(true).method_71515(true)
                .method_71509(this.field_22793, width, Math.max(25, y - 90), class_2561.method_43470("Describe the bug")));
            editor.method_44402(4000);
            editor.method_44400(this.notes);
            editor.method_44401(value -> this.notes = value);
        }
        String label = this.updates ? "Open mods folder" : "Save bug report";
        this.method_37063((class_364)class_4185.method_46430(class_2561.method_43470(label), button -> {
            if (this.updates) this.openMods(); else this.saveReport();
        }).method_46434(x, y, (width - 6) / 2, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430(class_2561.method_43470("Back"), button -> this.method_25419())
            .method_46434(x + (width + 6) / 2, y, (width - 6) / 2, 20).method_46431());
    }

    private void saveReport() {
        try {
            Path dir = FabricLoader.getInstance().getGameDir().resolve("rhenium-reports");
            Files.createDirectories(dir);
            Path file = Files.createTempFile(dir, "bug-", ".txt");
            String minecraft = FabricLoader.getInstance().getModContainer("minecraft")
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("Unknown");
            String report = "Rhenium Client " + VERSION + "\nCreated: " + Instant.now()
                + "\nMinecraft: " + minecraft + "\nJava: " + System.getProperty("java.version")
                + "\n\nBug description:\n" + this.notes + "\n";
            Files.writeString(file, report, StandardCharsets.UTF_8);
            this.status = "Saved: rhenium-reports/" + file.getFileName();
        } catch (Exception ex) {
            this.status = "Could not save report: " + ex.getClass().getSimpleName();
        }
    }

    private void openMods() {
        try {
            Path dir = FabricLoader.getInstance().getGameDir().resolve("mods");
            Files.createDirectories(dir);
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                this.status = "Open the instance's mods folder manually.";
                return;
            }
            Desktop.getDesktop().open(dir.toFile());
            this.status = "Close Minecraft before replacing the old JAR.";
        } catch (Exception ex) {
            this.status = "Open the instance's mods folder manually.";
        }
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
        graphics.method_25294(0, 0, this.field_22789, this.field_22790, 0xED14161A);
        int center = this.field_22789 / 2;
        graphics.method_27534(this.field_22793, this.field_22785, center, 14, 0xFFE7E3DC);
        if (this.updates) {
            String[] lines = {"v" + VERSION + " - Final test release", "New Rhenium logo and centered workspace rows.",
                "Freecam: player mining, visible body, sneak latch.", "Shared friends and local bug reports.",
                "No update server configured.", "Install a trusted release JAR manually:", "Close Minecraft, replace the old JAR, restart."};
            for (int i = 0; i < lines.length; i++) {
                graphics.method_25300(this.field_22793, lines[i], center, 35 + 12 * i, 0xFFC5C2BC);
            }
        } else {
            graphics.method_25300(this.field_22793, "Describe the issue and how to reproduce it.", center, 30, 0xFFC5C2BC);
            graphics.method_25300(this.field_22793, "Saved locally; nothing is sent automatically.", center, 42, 0xFFC5C2BC);
        }
        super.method_25394(graphics, mouseX, mouseY, delta);
        graphics.method_25300(this.field_22793, this.status, center, this.field_22790 - 44, 0xFFC6D9A5);
    }

    public void method_25419() { this.field_22787.method_1507(this.parent); }
    public boolean method_25421() { return false; }
}
