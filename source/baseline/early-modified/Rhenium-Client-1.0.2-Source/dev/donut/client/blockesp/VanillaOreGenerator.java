/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService
 *  com.mojang.serialization.Lifecycle
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.fabric.api.resource.v1.DataResourceStore$Key
 *  net.fabricmc.fabric.impl.resource.FabricDataResourceStoreHolder
 *  net.minecraft.class_11545
 *  net.minecraft.class_11545$class_11546
 *  net.minecraft.class_11560
 *  net.minecraft.class_11871
 *  net.minecraft.class_12086
 *  net.minecraft.class_12096
 *  net.minecraft.class_1267
 *  net.minecraft.class_156
 *  net.minecraft.class_1923
 *  net.minecraft.class_1928
 *  net.minecraft.class_1934
 *  net.minecraft.class_1937
 *  net.minecraft.class_1940
 *  net.minecraft.class_2170$class_5364
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2791
 *  net.minecraft.class_2818
 *  net.minecraft.class_2826
 *  net.minecraft.class_31
 *  net.minecraft.class_31$class_7729
 *  net.minecraft.class_32
 *  net.minecraft.class_32$class_5143
 *  net.minecraft.class_3218
 *  net.minecraft.class_3264
 *  net.minecraft.class_3283
 *  net.minecraft.class_3286
 *  net.minecraft.class_3300
 *  net.minecraft.class_3324
 *  net.minecraft.class_3551
 *  net.minecraft.class_5219
 *  net.minecraft.class_5285
 *  net.minecraft.class_5317
 *  net.minecraft.class_5321
 *  net.minecraft.class_5350
 *  net.minecraft.class_5455$class_6890
 *  net.minecraft.class_6396
 *  net.minecraft.class_6860
 *  net.minecraft.class_6861
 *  net.minecraft.class_6904
 *  net.minecraft.class_7225$class_7874
 *  net.minecraft.class_7497
 *  net.minecraft.class_7655
 *  net.minecraft.class_7659
 *  net.minecraft.class_7699
 *  net.minecraft.class_7712
 *  net.minecraft.class_7723$class_7725
 *  net.minecraft.class_7780
 *  net.minecraft.class_7924
 *  net.minecraft.class_8743
 *  net.minecraft.class_9191
 *  net.minecraft.server.MinecraftServer
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package dev.donut.client.blockesp;

import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.serialization.Lifecycle;
import dev.donut.client.blockesp.OreMarker;
import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.resource.v1.DataResourceStore;
import net.fabricmc.fabric.impl.resource.FabricDataResourceStoreHolder;
import net.minecraft.class_11545;
import net.minecraft.class_11560;
import net.minecraft.class_11871;
import net.minecraft.class_12086;
import net.minecraft.class_12096;
import net.minecraft.class_1267;
import net.minecraft.class_156;
import net.minecraft.class_1923;
import net.minecraft.class_1928;
import net.minecraft.class_1934;
import net.minecraft.class_1937;
import net.minecraft.class_1940;
import net.minecraft.class_2170;
import net.minecraft.class_2338;
import net.minecraft.class_2791;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_31;
import net.minecraft.class_32;
import net.minecraft.class_3218;
import net.minecraft.class_3264;
import net.minecraft.class_3283;
import net.minecraft.class_3286;
import net.minecraft.class_3300;
import net.minecraft.class_3324;
import net.minecraft.class_3551;
import net.minecraft.class_5219;
import net.minecraft.class_5285;
import net.minecraft.class_5317;
import net.minecraft.class_5321;
import net.minecraft.class_5350;
import net.minecraft.class_5455;
import net.minecraft.class_6396;
import net.minecraft.class_6860;
import net.minecraft.class_6861;
import net.minecraft.class_6904;
import net.minecraft.class_7225;
import net.minecraft.class_7497;
import net.minecraft.class_7655;
import net.minecraft.class_7659;
import net.minecraft.class_7699;
import net.minecraft.class_7712;
import net.minecraft.class_7723;
import net.minecraft.class_7780;
import net.minecraft.class_7924;
import net.minecraft.class_8743;
import net.minecraft.class_9191;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(value=EnvType.CLIENT)
public final class VanillaOreGenerator
implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger((String)"Donut/BlockESP");
    private final Thread owner = Thread.currentThread();
    private final Path scratch;
    private final class_3283 packs;
    private class_32.class_5143 storage;
    private class_6904 stem;
    private PredictionServer server;
    private int requests;
    private boolean closed;

    public VanillaOreGenerator(long seed, Path scratchParent) throws Exception {
        Files.createDirectories(scratchParent, new FileAttribute[0]);
        this.scratch = Files.createTempDirectory(scratchParent, "generation-", new FileAttribute[0]);
        this.packs = class_3286.method_52443();
        try {
            this.packs.method_14445();
            this.packs.method_14447(List.of("vanilla"));
            this.stem = VanillaOreGenerator.loadVanilla(seed, this.packs);
            this.storage = class_32.method_26999((Path)this.scratch).method_27002("prediction");
            this.server = new PredictionServer(this.storage, this.packs, this.stem, this.scratch);
            this.server.prepare();
        }
        catch (Error | Exception error) {
            this.close();
            throw error;
        }
    }

    private static class_6904 loadVanilla(long seed, class_3283 packs) {
        class_6861 resources = new class_6861(class_3264.field_14190, packs.method_29211());
        try {
            class_7780 layers = class_7659.method_45139();
            List staticLookups = layers.method_45935((Object)class_7659.field_39972).method_62678().toList();
            class_5455.class_6890 worldgen = class_7655.method_56515((class_3300)resources, staticLookups, (List)class_7655.field_39968);
            List lookups = Stream.concat(staticLookups.stream(), worldgen.method_62678()).toList();
            class_5455.class_6890 dimensions = class_7655.method_56515((class_3300)resources, lookups, (List)class_7655.field_39969);
            class_7723.class_7725 normal = class_5317.method_41598((class_7225.class_7874)class_7225.class_7874.method_46761(lookups.stream())).method_45518(dimensions.method_30530(class_7924.field_41224));
            class_7780 registries = layers.method_45930((Object)class_7659.field_39972, new class_5455.class_6890[]{worldgen, normal.method_45537()});
            class_7712 configuration = class_7712.field_40260;
            class_1928 rules = new class_1928(configuration.comp_1011());
            class_1940 settings = new class_1940("BlockESP prediction", class_1934.field_9219, false, class_1267.field_5801, false, rules, configuration);
            class_31 data = new class_31(settings, new class_5285(seed, true, false), class_31.class_7729.field_40373, Lifecycle.stable());
            data.method_223(true);
            class_5350 reloadable = (class_5350)class_5350.method_29466((class_3300)resources, (class_7780)registries, List.of(), (class_7699)configuration.comp_1011(), (class_2170.class_5364)class_2170.class_5364.field_25421, (class_12096)class_12086.field_63181, (Executor)class_156.method_18349(), Runnable::run).join();
            return new class_6904((class_6860)resources, reloadable, registries, (class_5219)data);
        }
        catch (Error | RuntimeException error) {
            resources.close();
            throw error;
        }
    }

    public List<OreMarker> predict(int chunkX, int chunkZ) {
        return VanillaOreGenerator.findOres(this.generateChunk(chunkX, chunkZ));
    }

    private class_2791 generateChunk(int chunkX, int chunkZ) {
        this.checkOwner();
        if (this.closed) {
            throw new IllegalStateException("Generator is closed");
        }
        class_2818 chunk = this.server.method_30002().method_8497(chunkX, chunkZ);
        if (++this.requests % 8 == 0) {
            this.server.method_30002().method_14178().method_12127(() -> true, false);
            while (this.server.method_30002().method_14178().method_19492()) {
            }
        }
        return chunk;
    }

    public static List<OreMarker> findOres(class_2791 chunk) {
        ArrayList<OreMarker> result = new ArrayList<OreMarker>();
        class_2338.class_2339 cursor = new class_2338.class_2339();
        class_2826[] sections = chunk.method_12006();
        for (int sectionIndex = 0; sectionIndex < sections.length; ++sectionIndex) {
            class_2826 section = sections[sectionIndex];
            if (section.method_38292() || !section.method_19523(state -> OreMarker.kind(state) != null)) continue;
            int bottom = chunk.method_31604(sectionIndex) * 16;
            for (int y = 0; y < 16; ++y) {
                for (int z = 0; z < 16; ++z) {
                    for (int x = 0; x < 16; ++x) {
                        OreMarker.Kind kind = OreMarker.kind(section.method_12254(x, y, z));
                        if (kind == null) continue;
                        cursor.method_10103(chunk.method_12004().method_8326() + x, bottom + y, chunk.method_12004().method_8328() + z);
                        result.add(new OreMarker(cursor.method_10062(), kind));
                    }
                }
            }
        }
        return List.copyOf(result);
    }

    public boolean shouldRecycle() {
        return this.requests >= 128;
    }

    private void checkOwner() {
        if (Thread.currentThread() != this.owner) {
            throw new IllegalStateException("World generation must stay on its owning worker");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void close() {
        this.checkOwner();
        if (this.closed) {
            return;
        }
        this.closed = true;
        try {
            if (this.server != null) {
                this.server.closePrediction();
            }
        }
        catch (Exception error) {
            LOGGER.warn("Could not close BlockESP generation world", (Throwable)error);
        }
        finally {
            if (this.stem != null) {
                this.stem.close();
            }
            if (this.storage != null) {
                try {
                    this.storage.close();
                }
                catch (IOException error) {
                    LOGGER.warn("Could not release prediction storage", (Throwable)error);
                }
            }
            try (Stream<Path> paths = Files.walk(this.scratch, new FileVisitOption[0]);){
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(path);
                }
            }
            catch (IOException error) {
                LOGGER.warn("Could not remove BlockESP scratch directory {}", (Object)this.scratch, (Object)error);
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static final class PredictionServer
    extends MinecraftServer {
        private final class_8743 samples = new class_9191(1);
        private final class_5350 dataResources;

        PredictionServer(class_32.class_5143 storage, class_3283 packs, class_6904 stem, Path scratch) {
            super(Thread.currentThread(), storage, packs, stem, Proxy.NO_PROXY, class_3551.method_15450(), class_7497.method_44143((YggdrasilAuthenticationService)new YggdrasilAuthenticationService(Proxy.NO_PROXY), (File)scratch.toFile()), (class_11545)new SilentLoadListener());
            this.dataResources = stem.comp_357();
            this.method_3846(new class_3324(this, this, stem.comp_358(), storage.method_27427(), (class_11871)this.method_74055()){});
            this.method_3760().method_14608(2);
            this.method_3760().method_38650(2);
        }

        void prepare() {
            this.method_3786();
        }

        void closePrediction() throws IOException {
            this.method_3787().method_14356();
            for (class_3218 level : this.method_3738()) {
                level.method_14178().method_66012();
                while (level.method_14178().method_19492()) {
                }
                level.close();
            }
        }

        protected boolean method_3823() {
            return false;
        }

        public class_12086 method_74994() {
            return class_12086.field_63181;
        }

        public class_12096 method_74995() {
            return class_12086.field_63181;
        }

        public boolean method_3732() {
            return false;
        }

        protected class_8743 method_56593() {
            return this.samples;
        }

        public boolean method_56626() {
            return false;
        }

        public class_6396 method_3859(class_6396 report) {
            return report;
        }

        public boolean method_3816() {
            return false;
        }

        public int method_30612() {
            return 0;
        }

        public int method_3802() {
            return 0;
        }

        public <T> T getOrThrow(DataResourceStore.Key<T> key) {
            return (T)((FabricDataResourceStoreHolder)this.dataResources).fabric$getDataResourceStore().getOrThrow(key);
        }

        public boolean method_3759() {
            return false;
        }

        public boolean method_3860() {
            return false;
        }

        public boolean method_9201() {
            return false;
        }

        public boolean method_19466(class_11560 nameAndId) {
            return false;
        }
    }

    @Environment(value=EnvType.CLIENT)
    private static final class SilentLoadListener
    implements class_11545 {
        private SilentLoadListener() {
        }

        public void method_72281(class_11545.class_11546 stage, int chunks) {
        }

        public void method_72282(class_11545.class_11546 stage, int completed, int total) {
        }

        public void method_72280(class_11545.class_11546 stage) {
        }

        public void method_72279(class_5321<class_1937> dimension, class_1923 pos) {
        }
    }
}

