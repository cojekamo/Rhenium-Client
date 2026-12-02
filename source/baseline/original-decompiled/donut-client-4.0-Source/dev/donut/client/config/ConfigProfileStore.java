/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.Strictness
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.config;

import com.google.gson.Gson;
import com.google.gson.Strictness;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.ConfigStore;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
public final class ConfigProfileStore {
    public static final int MAX_NAME_LENGTH = 48;
    public static final int MAX_DESCRIPTION_LENGTH = 280;
    private static final int VERSION = 1;
    private static final Gson JSON = ConfigStore.GSON.newBuilder().setStrictness(Strictness.STRICT).create();
    private static final Object WRITE_LOCK = new Object();
    private final Path path;

    public ConfigProfileStore(Path path) {
        this.path = path.toAbsolutePath().normalize();
    }

    public Path path() {
        return this.path;
    }

    public List<Profile> list() throws IOException {
        return List.copyOf(this.read());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Profile create(String name, String description, int color, ClientConfig config, Map<String, String> keybinds) throws IOException {
        if (config == null) {
            throw new IllegalArgumentException("Config settings are required.");
        }
        Profile profile = ConfigProfileStore.validate(new Profile(UUID.randomUUID(), name, description, color, ConfigStore.snapshot(config), keybinds));
        Object object = WRITE_LOCK;
        synchronized (object) {
            List<Profile> profiles = this.read();
            ConfigProfileStore.requireUniqueName(profiles, profile);
            profiles.add(profile);
            this.write(profiles);
        }
        return profile;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Profile update(UUID id, String name, String description, int color, ClientConfig config, Map<String, String> keybinds) throws IOException {
        if (config == null != (keybinds == null)) {
            throw new IllegalArgumentException("Provide both settings and keybinds to update the snapshot.");
        }
        Object object = WRITE_LOCK;
        synchronized (object) {
            List<Profile> profiles = this.read();
            int index = ConfigProfileStore.indexOf(profiles, id);
            Profile existing = profiles.get(index);
            Profile profile = ConfigProfileStore.validate(new Profile(id, name, description, color, config == null ? existing.config() : ConfigStore.snapshot(config), keybinds == null ? existing.keybinds() : keybinds));
            ConfigProfileStore.requireUniqueName(profiles, profile);
            profiles.set(index, profile);
            this.write(profiles);
            return profile;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void delete(UUID id) throws IOException {
        Object object = WRITE_LOCK;
        synchronized (object) {
            List<Profile> profiles = this.read();
            profiles.remove(ConfigProfileStore.indexOf(profiles, id));
            this.write(profiles);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Path exportProfile(UUID id) throws IOException {
        Object object = WRITE_LOCK;
        synchronized (object) {
            List<Profile> profiles = this.read();
            Profile profile = profiles.get(ConfigProfileStore.indexOf(profiles, id));
            String filename = profile.name().replaceAll("[^\\p{L}\\p{N}_-]+", "-").replaceAll("^-+|-+$", "");
            if (filename.isEmpty()) {
                filename = "profile";
            }
            Path exported = this.path.getParent().resolve("exports").resolve(filename + "-" + String.valueOf(id) + ".json");
            ConfigProfileStore.write(exported, List.of(profile));
            return exported;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public List<Profile> importProfiles(Path source) throws IOException {
        Object object = WRITE_LOCK;
        synchronized (object) {
            List<Profile> incoming = ConfigProfileStore.read(source, false);
            List<Profile> profiles = this.read();
            HashMap<UUID, Profile> profilesById = new HashMap<UUID, Profile>();
            TreeSet<String> names = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
            for (Profile profile : profiles) {
                profilesById.put(profile.id(), profile);
                names.add(profile.name());
            }
            ArrayList<Profile> added = new ArrayList<Profile>();
            for (Profile profile : incoming) {
                UUID id = ConfigProfileStore.availableImportId(profile, profilesById);
                if (id == null) continue;
                String name = ConfigProfileStore.reserveImportName(profile.name(), names);
                Profile copy = new Profile(id, name, profile.description(), profile.color(), profile.config(), profile.keybinds());
                profilesById.put(id, copy);
                profiles.add(copy);
                added.add(copy);
            }
            if (!added.isEmpty()) {
                this.write(profiles);
            }
            return List.copyOf(added);
        }
    }

    private static UUID availableImportId(Profile incoming, Map<UUID, Profile> profilesById) {
        UUID id = incoming.id();
        Profile existing = profilesById.get(id);
        if (existing == null) {
            return id;
        }
        if (ConfigProfileStore.sameSnapshot(incoming, existing)) {
            return null;
        }
        String snapshot = JSON.toJson((Object)incoming);
        int attempt = 0;
        while ((existing = profilesById.get(id = UUID.nameUUIDFromBytes((snapshot + "\n" + attempt).getBytes(StandardCharsets.UTF_8)))) != null) {
            if (ConfigProfileStore.sameSnapshot(incoming, existing)) {
                return null;
            }
            ++attempt;
        }
        return id;
    }

    private static boolean sameSnapshot(Profile first, Profile second) {
        return first.color() == second.color() && first.description().equals(second.description()) && first.keybinds().equals(second.keybinds()) && JSON.toJsonTree((Object)first.config()).equals(JSON.toJsonTree((Object)second.config()));
    }

    private static String reserveImportName(String name, Set<String> names) {
        Object candidate = name;
        int copy = 2;
        while (!names.add((String)candidate)) {
            String suffix = " (" + copy + ")";
            int end = Math.min(name.length(), 48 - suffix.length());
            if (end < name.length() && Character.isHighSurrogate(name.charAt(end - 1))) {
                --end;
            }
            candidate = name.substring(0, end).stripTrailing() + suffix;
            ++copy;
        }
        return candidate;
    }

    private List<Profile> read() throws IOException {
        return ConfigProfileStore.read(this.path, true);
    }

    private static List<Profile> read(Path file, boolean allowMissing) throws IOException {
        Library library;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8);){
            library = (Library)JSON.fromJson((Reader)reader, Library.class);
        }
        catch (NoSuchFileException e) {
            if (allowMissing) {
                return new ArrayList<Profile>();
            }
            throw new IOException("Could not find " + String.valueOf(file.getFileName()) + ". Choose an existing config file.", e);
        }
        catch (IOException e) {
            throw new IOException("Could not open " + String.valueOf(file.getFileName()) + ". Check file access.", e);
        }
        catch (RuntimeException e) {
            throw ConfigProfileStore.damagedFile(file, allowMissing, e);
        }
        if (library == null || library.profiles() == null) {
            throw ConfigProfileStore.damagedFile(file, allowMissing, null);
        }
        if (library.version() != 1) {
            throw new IOException("Unsupported profile format in " + String.valueOf(file.getFileName()) + ".");
        }
        HashSet<UUID> ids = new HashSet<UUID>();
        TreeSet<String> names = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        ArrayList<Profile> profiles = new ArrayList<Profile>();
        try {
            for (Profile entry : library.profiles()) {
                Profile profile = ConfigProfileStore.validate(entry);
                if (!ids.add(profile.id()) || !names.add(profile.name())) {
                    throw new IllegalArgumentException("Duplicate profile name or ID.");
                }
                profile.config().sanitize();
                profiles.add(profile);
            }
        }
        catch (RuntimeException e) {
            throw ConfigProfileStore.damagedFile(file, allowMissing, e);
        }
        return profiles;
    }

    private static IOException damagedFile(Path file, boolean library, Throwable cause) {
        String hint = library ? "Repair or move the file to use configs again." : "Choose a file exported from Donut Configs.";
        return new IOException("Could not read " + String.valueOf(file.getFileName()) + ". " + hint, cause);
    }

    private void write(List<Profile> profiles) throws IOException {
        ConfigProfileStore.write(this.path, profiles);
    }

    private static void write(Path file, List<Profile> profiles) throws IOException {
        try {
            ConfigStore.writeAtomically(file, JSON.toJson((Object)new Library(1, profiles)));
        }
        catch (IOException | RuntimeException e) {
            throw new IOException("Could not save " + String.valueOf(file.getFileName()) + ". Check that the config folder is writable.", e);
        }
    }

    private static Profile validate(Profile profile) {
        if (profile == null || profile.id() == null || profile.config() == null || profile.keybinds() == null) {
            throw new IllegalArgumentException("The config profile is incomplete.");
        }
        String name = Objects.toString(profile.name(), "").strip();
        if (name.isBlank() || name.length() > 48 || name.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Enter a single-line config name up to 48 characters.");
        }
        String description = Objects.toString(profile.description(), "").replace("\r\n", "\n").replace('\r', '\n').strip();
        if (description.length() > 280) {
            throw new IllegalArgumentException("Use 280 characters or fewer for the description.");
        }
        if (profile.color() < 0 || profile.color() > 0xFFFFFF) {
            throw new IllegalArgumentException("Choose a valid profile color.");
        }
        TreeMap<String, String> keybinds = new TreeMap<String, String>();
        for (Map.Entry<String, String> entry : profile.keybinds().entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank() || entry.getValue() == null || entry.getValue().isBlank()) {
                throw new IllegalArgumentException("Each keybind needs a name and binding.");
            }
            keybinds.put(entry.getKey(), entry.getValue());
        }
        return new Profile(profile.id(), name, description, profile.color(), profile.config(), Collections.unmodifiableMap(keybinds));
    }

    private static int indexOf(List<Profile> profiles, UUID id) {
        for (int i = 0; i < profiles.size(); ++i) {
            if (!profiles.get(i).id().equals(id)) continue;
            return i;
        }
        throw new IllegalArgumentException("That config no longer exists. Refresh the profile list.");
    }

    private static void requireUniqueName(List<Profile> profiles, Profile candidate) {
        for (Profile profile : profiles) {
            if (profile.id().equals(candidate.id()) || !profile.name().equalsIgnoreCase(candidate.name())) continue;
            throw new IllegalArgumentException("A config with that name already exists.");
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record Profile(UUID id, String name, String description, int color, ClientConfig config, Map<String, String> keybinds) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Library(int version, List<Profile> profiles) {
    }
}

