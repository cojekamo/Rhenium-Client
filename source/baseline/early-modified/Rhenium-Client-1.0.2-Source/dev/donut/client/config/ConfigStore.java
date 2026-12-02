/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dev.donut.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.donut.client.config.ClientConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(value=EnvType.CLIENT)
public final class ConfigStore {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"Donut/Config");
    static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path path;

    public ConfigStore(Path path) {
        this.path = path;
    }

    public ClientConfig load() {
        ClientConfig clientConfig;
        block12: {
            if (!Files.exists(this.path, new LinkOption[0])) {
                return new ClientConfig();
            }
            BufferedReader reader = Files.newBufferedReader(this.path, StandardCharsets.UTF_8);
            try {
                ClientConfig result = (ClientConfig)GSON.fromJson((Reader)reader, ClientConfig.class);
                if (result == null) {
                    throw new IllegalArgumentException("Empty configuration");
                }
                result.sanitize();
                clientConfig = result;
                if (reader == null) break block12;
            }
            catch (Throwable result) {
                try {
                    if (reader != null) {
                        try {
                            reader.close();
                        }
                        catch (Throwable throwable) {
                            result.addSuppressed(throwable);
                        }
                    }
                    throw result;
                }
                catch (IOException | RuntimeException e) {
                    LOGGER.warn("Cannot read Donut config; using defaults", (Throwable)e);
                    try {
                        Files.copy(this.path, this.path.resolveSibling(String.valueOf(this.path.getFileName()) + ".invalid-" + System.currentTimeMillis()), StandardCopyOption.REPLACE_EXISTING);
                    }
                    catch (IOException backupError) {
                        LOGGER.warn("Could not back up invalid configuration", (Throwable)backupError);
                    }
                    return new ClientConfig();
                }
            }
            reader.close();
        }
        return clientConfig;
    }

    public void save(ClientConfig config) {
        try {
            this.saveOrThrow(config);
        }
        catch (IOException e) {
            LOGGER.error("Could not save Donut configuration to {}", (Object)this.path, (Object)e);
        }
    }

    public void saveOrThrow(ClientConfig config) throws IOException {
        config.sanitize();
        ConfigStore.writeAtomically(this.path, GSON.toJson((Object)config));
    }

    public static ClientConfig snapshot(ClientConfig config) {
        ClientConfig copy = (ClientConfig)GSON.fromJson(GSON.toJsonTree((Object)config), ClientConfig.class);
        copy.sanitize();
        return copy;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void writeAtomically(Path path, String text) throws IOException {
        Path directory = Files.createDirectories(path.toAbsolutePath().getParent(), new FileAttribute[0]);
        Path temporary = Files.createTempFile(directory, "donut-config-", ".tmp", new FileAttribute[0]);
        try {
            Files.writeString(temporary, (CharSequence)text, StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(temporary);
        }
    }
}

