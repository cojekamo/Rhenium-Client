/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dev.donut.client.config;

import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(value=EnvType.CLIENT)
public record DonutConfigPaths(Path active, Path profiles) {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"Donut/Config");

    public static DonutConfigPaths resolve(Path fabricConfigDirectory) {
        Path directory = fabricConfigDirectory.resolve("donut-client");
        return new DonutConfigPaths(DonutConfigPaths.resolveFile(fabricConfigDirectory, directory, "donut-client.json"), DonutConfigPaths.resolveFile(fabricConfigDirectory, directory, "donut-configs.json"));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Path resolveFile(Path legacyDirectory, Path directory, String name) {
        Path legacy = legacyDirectory.resolve(name);
        Path destination = directory.resolve(name);
        if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS) || Files.notExists(legacy, LinkOption.NOFOLLOW_LINKS)) {
            return destination;
        }
        try {
            Files.createDirectories(directory, new FileAttribute[0]);
            Path staged = Files.createTempFile(directory, "donut-migration-", ".tmp", new FileAttribute[0]);
            try {
                Files.copy(legacy, staged, StandardCopyOption.REPLACE_EXISTING);
                Files.move(staged, destination, new CopyOption[0]);
            }
            finally {
                Files.deleteIfExists(staged);
            }
            return destination;
        }
        catch (FileAlreadyExistsException e) {
            if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) {
                return destination;
            }
            LOGGER.warn("Could not copy {} into {}. Using the previous file.", new Object[]{legacy, directory, e});
            return legacy;
        }
        catch (IOException e) {
            LOGGER.warn("Could not copy {} into {}. Using the previous file.", new Object[]{legacy, directory, e});
            return legacy;
        }
    }
}

