/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonParseException
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.spectrebuilder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.donut.client.spectrebuilder.MaterialPlan;
import dev.donut.client.spectrebuilder.Schematic;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class BuildJobStore {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();

    public static Job create(Path schematic, String world, Schematic.Pos origin, int rotation, MaterialPlan materials) throws IOException {
        return new Job(1, UUID.randomUUID().toString(), schematic.getFileName().toString(), BuildJobStore.hash(schematic), world, origin, Math.floorMod(rotation, 4), materials, "PLANNED", false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void save(Path directory, Job job) throws IOException {
        Files.createDirectories(directory, new FileAttribute[0]);
        UUID.fromString(job.id());
        Path target = directory.resolve(job.id() + ".json");
        Path temp = Files.createTempFile(directory, "build-", ".tmp", new FileAttribute[0]);
        try {
            Files.writeString(temp, (CharSequence)JSON.toJson((Object)job), StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(temp);
        }
    }

    public static Job load(Path path, Path schematics) throws IOException {
        if (Files.size(path) > 0x400000L) {
            throw new IOException("Build job exceeds size limit");
        }
        try {
            Job j = (Job)JSON.fromJson(Files.readString(path), Job.class);
            if (j == null || j.schema() != 1 || j.id() == null || j.origin() == null || j.materials() == null || j.world() == null || !"PLANNED".equals(j.state()) || j.rotation() < 0 || j.rotation() > 3) {
                throw new IOException("Unsupported or incomplete build job");
            }
            UUID.fromString(j.id());
            Path root = schematics.toRealPath(new LinkOption[0]);
            Path source = root.resolve(j.schematicFile()).normalize().toRealPath(new LinkOption[0]);
            if (!source.getParent().equals(root) || !BuildJobStore.hash(source).equals(j.sha256())) {
                throw new IOException("Schematic has changed or is outside the schematic folder");
            }
            return j;
        }
        catch (JsonParseException | IllegalArgumentException | NullPointerException e) {
            throw new IOException("Invalid build job", e);
        }
    }

    public static String hash(Path path) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(path, new OpenOption[0]);){
                int n;
                byte[] b = new byte[8192];
                while ((n = in.read(b)) != -1) {
                    digest.update(b, 0, n);
                }
            }
            return HexFormat.of().formatHex(digest.digest());
        }
        catch (NoSuchAlgorithmException e) {
            throw new AssertionError((Object)e);
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Job(int schema, String id, String schematicFile, String sha256, String world, Schematic.Pos origin, int rotation, MaterialPlan materials, String state, boolean mirrorX) {
    }
}

