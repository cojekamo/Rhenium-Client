/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.buffers.GpuBufferSlice
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5595
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.class_10789
 *  net.minecraft.class_10799
 *  net.minecraft.class_11285
 *  net.minecraft.class_11658
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1922
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_2382
 *  net.minecraft.class_243
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_276
 *  net.minecraft.class_287
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_638
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 *  net.minecraft.class_9799
 *  net.minecraft.class_9801
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 *  org.lwjgl.system.MemoryUtil
 */
package dev.donut.client.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.donut.client.amethyst.AmethystScanner;
import dev.donut.client.autobuild.MaterialTracker;
import dev.donut.client.blockesp.BlockEspController;
import dev.donut.client.blockesp.OreMarker;
import dev.donut.client.chunkfinder.ChunkFinderScanner;
import dev.donut.client.chunkfinder.SuspectObjects;
import dev.donut.client.config.BlockEspSettings;
import dev.donut.client.config.ChunkFinderSettings;
import dev.donut.client.config.ClientConfig;
import dev.donut.client.config.PlayerEspSettings;
import dev.donut.client.gui.BaseFinderPanel;
import dev.donut.client.light.LightDebugScanner;
import dev.donut.client.render.SchematicGhosts;
import dev.donut.client.sound.SoundDetectorController;
import dev.donut.client.sound.SoundIncident;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.class_10789;
import net.minecraft.class_10799;
import net.minecraft.class_11285;
import net.minecraft.class_11658;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1922;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_276;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_638;
import net.minecraft.class_742;
import net.minecraft.class_746;
import net.minecraft.class_9799;
import net.minecraft.class_9801;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryUtil;

@Environment(value=EnvType.CLIENT)
public final class HighlightRenderer
implements AutoCloseable {
    private final RenderStateDataKey<List<DrawBox>> frame = RenderStateDataKey.create(() -> "Donut finder highlights");
    private static final RenderPipeline FILL_VISIBLE = HighlightRenderer.pipeline("fill_visible", false, false);
    private static final RenderPipeline FILL_THROUGH = HighlightRenderer.pipeline("fill_through", false, true);
    private static final RenderPipeline LINE_VISIBLE = HighlightRenderer.pipeline("line_visible", true, false);
    private static final RenderPipeline LINE_THROUGH = HighlightRenderer.pipeline("line_through", true, true);
    private static final Vector4f WHITE = new Vector4f(1.0f, 1.0f, 1.0f, 1.0f);
    private static final Vector3f ZERO = new Vector3f();
    private static final Matrix4f IDENTITY = new Matrix4f();
    private static final int[][] FACES = new int[][]{{0, 4, 6, 2}, {5, 1, 3, 7}, {4, 0, 1, 5}, {2, 6, 7, 3}, {1, 0, 2, 3}, {4, 5, 7, 6}};
    private final ClientConfig config;
    private final ChunkFinderScanner chunkScanner;
    private final AmethystScanner amethystScanner;
    private final LightDebugScanner lightDebug;
    private final BlockEspController blockEsp;
    private final RenderStateDataKey<List<DrawLine>> tracers = RenderStateDataKey.create(() -> "Donut finder tracers");
    private final SchematicGhosts ghosts = new SchematicGhosts();
    private final Batch fillVisible = new Batch(FILL_VISIBLE);
    private final Batch fillThrough = new Batch(FILL_THROUGH);
    private final Batch lineVisible = new Batch(LINE_VISIBLE);
    private final Batch lineThrough = new Batch(LINE_THROUGH);
    private boolean registered;
    private boolean closed;

    public HighlightRenderer(ClientConfig config) {
        this(config, null);
    }

    public HighlightRenderer(ClientConfig config, ChunkFinderScanner chunkScanner) {
        this(config, chunkScanner, null);
    }

    public HighlightRenderer(ClientConfig config, ChunkFinderScanner chunkScanner, AmethystScanner amethystScanner) {
        this(config, chunkScanner, amethystScanner, null);
    }

    public HighlightRenderer(ClientConfig config, ChunkFinderScanner chunkScanner, AmethystScanner amethystScanner, LightDebugScanner lightDebug) {
        this(config, chunkScanner, amethystScanner, lightDebug, null);
    }

    public HighlightRenderer(ClientConfig config, ChunkFinderScanner chunkScanner, AmethystScanner amethystScanner, LightDebugScanner lightDebug, BlockEspController blockEsp) {
        this.lightDebug = lightDebug;
        this.blockEsp = blockEsp;
        this.config = config;
        this.chunkScanner = chunkScanner;
        this.amethystScanner = amethystScanner;
    }

    public void register() {
        if (this.registered) {
            return;
        }
        this.registered = true;
        WorldRenderEvents.END_EXTRACTION.register(this::extract);
        WorldRenderEvents.END_MAIN.register(this::draw);
    }

    private static RenderPipeline pipeline(String name, boolean lines, boolean throughWalls) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)"donut", (String)("pipeline/" + name))).withVertexShader(lines ? "core/rendertype_lines" : "core/position_color").withFragmentShader("core/position_color").withUniform("DynamicTransforms", class_10789.field_60031).withUniform("Projection", class_10789.field_60031).withVertexFormat(lines ? class_290.field_63455 : class_290.field_1576, lines ? VertexFormat.class_5596.field_27377 : VertexFormat.class_5596.field_27382).withBlend(BlendFunction.TRANSLUCENT).withCull(!lines).withDepthWrite(false).withDepthTestFunction(throughWalls ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST);
        if (lines) {
            builder.withUniform("Globals", class_10789.field_60031).withUniform("Fog", class_10789.field_60031);
        }
        return class_10799.method_67887((RenderPipeline)builder.build());
    }

    private void extract(WorldExtractionContext context) {
        SoundDetectorController soundDetector;
        Object settings;
        class_11658 state = context.worldState();
        if (this.closed) {
            state.setData(this.frame, List.of());
            state.setData(this.tracers, List.of());
            return;
        }
        class_243 camera = context.worldState().field_63082.field_63078;
        if (this.chunkScanner != null && this.config.chunkFinder.enabled) {
            BaseFinderPanel.captureProjection(context);
        }
        ArrayList<DrawBox> boxes = new ArrayList<DrawBox>();
        ArrayList<DrawLine> lines = new ArrayList<DrawLine>();
        if (this.chunkScanner != null && this.config.chunkFinder.enabled && this.config.chunkFinder.alpha > 0) {
            settings = this.config.chunkFinder;
            for (SuspectObjects.Marker marker : this.chunkScanner.snapshot()) {
                if (marker.bounds().method_49271(camera) > (double)(((ChunkFinderSettings)settings).objectRange * ((ChunkFinderSettings)settings).objectRange)) continue;
                int color = ((ChunkFinderSettings)settings).alpha << 24 | ((ChunkFinderSettings)settings).categoryColor(marker.category()) & 0xFFFFFF;
                for (class_238 shape : marker.shapes()) {
                    class_238 bounds = shape.method_1014(0.008);
                    if (!context.frustum().method_23093(bounds)) continue;
                    boxes.add(new DrawBox(bounds.method_989(-camera.field_1352, -camera.field_1351, -camera.field_1350), 0, color, 1.8f, true));
                }
            }
        }
        if (this.amethystScanner != null && this.config.amethyst.enabled) {
            Vector3fc forward = context.camera().method_19335();
            class_243 class_2432 = new class_243((double)forward.x(), (double)forward.y(), (double)forward.z()).method_1021(0.1);
            for (class_2338 pos : this.amethystScanner.snapshot()) {
                if (!context.world().method_22340(pos)) continue;
                class_238 bounds = new class_238(pos);
                if (context.frustum().method_23093(bounds)) {
                    boxes.add(new DrawBox(bounds.method_989(-camera.field_1352, -camera.field_1351, -camera.field_1350), -3636481, -3636481, 1.5f, true));
                }
                if (!this.config.amethyst.tracer) continue;
                lines.add(new DrawLine(class_2432, class_243.method_24953((class_2382)pos).method_1020(camera), -3636481));
            }
        }
        if (this.lightDebug != null && this.config.lightDebug.enabled) {
            for (Map.Entry entry : this.lightDebug.snapshot().entrySet()) {
                int n = LightDebugScanner.fillColor(this.config.lightDebug.color, (Integer)entry.getKey());
                int stroke = LightDebugScanner.strokeColor(n);
                for (class_238 bounds : (List)entry.getValue()) {
                    if (!context.world().method_2935().method_12123((int)bounds.field_1323 >> 4, (int)bounds.field_1321 >> 4) || !context.frustum().method_23093(bounds)) continue;
                    boxes.add(new DrawBox(bounds.method_989(-camera.field_1352, -camera.field_1351, -camera.field_1350), n, stroke, 1.5f, true));
                }
            }
        }
        if (this.blockEsp != null && this.config.blockEsp.enabled && this.config.blockEsp.opacity > 0 && context.world().method_27983().equals(class_1937.field_25179)) {
            settings = this.config.blockEsp;
            for (OreMarker oreMarker : this.blockEsp.snapshot()) {
                class_238 bounds;
                int rgb = oreMarker.kind() == OreMarker.Kind.EMERALD ? ((BlockEspSettings)settings).emeraldColor : ((BlockEspSettings)settings).coalColor;
                int outline = ((BlockEspSettings)settings).opacity << 24 | rgb;
                bounds = new class_238(oreMarker.pos()).method_1014(0.003);
                if (context.frustum().method_23093(bounds)) {
                    boxes.add(new DrawBox(bounds.method_989(-camera.field_1352, -camera.field_1351, -camera.field_1350), HighlightRenderer.argb(rgb, (double)((BlockEspSettings)settings).opacity / 255.0 * 0.12), outline, 1.8f, true));
                }
                if (!((BlockEspSettings)settings).tracers) continue;
                lines.add(new DrawLine(class_243.field_1353, class_243.method_24953((class_2382)oreMarker.pos()).method_1020(camera), outline, true));
            }
        }
        if (this.config.playerEsp.enabled && this.config.playerEsp.opacity > 0) {
            this.addPlayerOutlines(context, camera, boxes);
        }
        if ((soundDetector = SoundDetectorController.get()) != null) {
            for (SoundIncident soundIncident : soundDetector.markers()) {
                class_238 bounds = new class_238(soundIncident.x() - 0.3, soundIncident.y(), soundIncident.z() - 0.3, soundIncident.x() + 0.3, soundIncident.y() + 0.6, soundIncident.z() + 0.3);
                if (!context.frustum().method_23093(bounds)) continue;
                int color = soundIncident.priority() == SoundIncident.Priority.CRITICAL ? this.config.soundDetector.criticalColor : this.config.soundDetector.warningColor;
                boxes.add(new DrawBox(bounds.method_989(-camera.field_1352, -camera.field_1351, -camera.field_1350), HighlightRenderer.argb(color, 0.12), HighlightRenderer.argb(color, 0.85), 1.5f, true));
            }
        }
        for (SchematicGhosts.Ghost ghost : this.ghosts.nearby(camera)) {
            class_265 shape;
            int color;
            boolean conflict;
            class_2680 actual;
            boolean loaded = MaterialTracker.isLoaded(context.world(), ghost.pos());
            class_2680 class_26802 = actual = loaded ? context.world().method_8320(ghost.pos()) : null;
            if (actual != null && actual.equals((Object)ghost.state())) continue;
            boolean bl = conflict = actual != null && !actual.method_45474() && !actual.method_27852(ghost.state().method_26204());
            int n = !loaded ? 12028159 : (color = conflict ? 16737659 : ghost.state().method_26205((class_1922)context.world(), (class_2338)ghost.pos()).field_16011);
            if (color == 0) {
                color = this.config.accentColor;
            }
            class_238 bounds = ((shape = ghost.state().method_26218((class_1922)context.world(), ghost.pos())).method_1110() ? new class_238(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.method_1107()).method_996(ghost.pos()).method_1014(0.002);
            if (!context.frustum().method_23093(bounds)) continue;
            boxes.add(new DrawBox(bounds.method_989(-camera.field_1352, -camera.field_1351, -camera.field_1350), HighlightRenderer.argb(color, this.config.autoBuilder.previewOpacity), HighlightRenderer.argb(color, 0.8), 1.3f, false));
        }
        state.setData(this.frame, List.copyOf(boxes));
        state.setData(this.tracers, List.copyOf(lines));
    }

    private void addPlayerOutlines(WorldExtractionContext context, class_243 camera, List<DrawBox> boxes) {
        class_746 viewer = class_310.method_1551().field_1724;
        if (viewer == null) {
            return;
        }
        PlayerEspSettings settings = this.config.playerEsp;
        int outline = settings.opacity << 24 | settings.color;
        double rangeSquared = (double)settings.range * (double)settings.range;
        class_638 world = context.world();
        class_1297 cameraEntity = context.camera().method_19331();
        for (class_742 player : world.method_18456()) {
            if (player == viewer || player == cameraEntity || this.config.crystalAura.isFriend(player.method_7334().name()) || !player.method_5805() || player.method_7325() || player.method_5756((class_1657)viewer)) continue;
            float partialTick = context.tickCounter().method_60637(!world.method_54719().method_54746((class_1297)player));
            double x = class_3532.method_16436((double)partialTick, (double)player.field_6038, (double)player.method_23317());
            double y = class_3532.method_16436((double)partialTick, (double)player.field_5971, (double)player.method_23318());
            double z = class_3532.method_16436((double)partialTick, (double)player.field_5989, (double)player.method_23321());
            class_238 bounds = player.method_5829().method_989(x - player.method_23317(), y - player.method_23318(), z - player.method_23321()).method_1014(0.025);
            if (bounds.method_49271(camera) > rangeSquared || !context.frustum().method_23093(bounds)) continue;
            boxes.add(new DrawBox(bounds.method_989(-camera.field_1352, -camera.field_1351, -camera.field_1350), 0, outline, 1.8f, settings.throughWalls));
        }
    }

    private static int argb(int rgb, double opacity) {
        return (int)Math.round(Math.clamp(opacity, 0.0, 1.0) * 255.0) << 24 | rgb & 0xFFFFFF;
    }

    private void draw(WorldRenderContext context) {
        if (this.closed) {
            return;
        }
        List boxes = (List)context.worldState().getData(this.frame);
        List lines = (List)context.worldState().getData(this.tracers);
        if ((boxes == null || boxes.isEmpty()) && (lines == null || lines.isEmpty())) {
            return;
        }
        class_4587.class_4665 pose = context.matrices().method_23760();
        for (DrawBox box : boxes) {
            if (box.fill >>> 24 != 0) {
                HighlightRenderer.filled((box.throughWalls ? this.fillThrough : this.fillVisible).begin(), (Matrix4fc)pose.method_23761(), box.bounds, box.fill);
            }
            if (box.outline >>> 24 == 0) continue;
            HighlightRenderer.outlined((box.throughWalls ? this.lineThrough : this.lineVisible).begin(), pose, box.bounds, box.outline, box.width);
        }
        if (lines != null && !lines.isEmpty()) {
            Vector3f anchor = new Matrix4f((Matrix4fc)RenderSystem.getModelViewMatrix()).mul((Matrix4fc)pose.method_23761()).invert().transformPosition(new Vector3f(0.0f, 0.0f, -1.0f));
            class_243 crosshair = new class_243((double)anchor.x, (double)anchor.y, (double)anchor.z);
            for (DrawLine line : lines) {
                class_243 from = line.crosshair ? crosshair : line.from;
                class_243 normal = line.to.method_1020(from).method_1029();
                class_287 buffer = this.lineThrough.begin();
                for (class_243 point : List.of(from, line.to)) {
                    buffer.method_22918((Matrix4fc)pose.method_23761(), (float)point.field_1352, (float)point.field_1351, (float)point.field_1350).method_39415(line.color).method_60831(pose, (float)normal.field_1352, (float)normal.field_1351, (float)normal.field_1350).method_75298(1.5f);
                }
            }
        }
        this.fillVisible.flush();
        this.fillThrough.flush();
        this.lineVisible.flush();
        this.lineThrough.flush();
    }

    private static void filled(class_287 buffer, Matrix4fc pose, class_238 bounds, int color) {
        int[][] nArray = FACES;
        int n = nArray.length;
        for (int i = 0; i < n; ++i) {
            int[] face;
            for (int corner : face = nArray[i]) {
                buffer.method_22918(pose, HighlightRenderer.x(bounds, corner), HighlightRenderer.y(bounds, corner), HighlightRenderer.z(bounds, corner)).method_39415(color);
            }
        }
    }

    private static void outlined(class_287 buffer, class_4587.class_4665 pose, class_238 bounds, int color, float width) {
        for (int corner = 0; corner < 8; ++corner) {
            for (int axis = 1; axis <= 4; axis *= 2) {
                if ((corner & axis) != 0) continue;
                int other = corner | axis;
                float normalX = axis == 1 ? 1.0f : 0.0f;
                float normalY = axis == 2 ? 1.0f : 0.0f;
                float normalZ = axis == 4 ? 1.0f : 0.0f;
                buffer.method_56824(pose, HighlightRenderer.x(bounds, corner), HighlightRenderer.y(bounds, corner), HighlightRenderer.z(bounds, corner)).method_39415(color).method_60831(pose, normalX, normalY, normalZ).method_75298(width);
                buffer.method_56824(pose, HighlightRenderer.x(bounds, other), HighlightRenderer.y(bounds, other), HighlightRenderer.z(bounds, other)).method_39415(color).method_60831(pose, normalX, normalY, normalZ).method_75298(width);
            }
        }
    }

    private static float x(class_238 box, int corner) {
        return (float)((corner & 1) == 0 ? box.field_1323 : box.field_1320);
    }

    private static float y(class_238 box, int corner) {
        return (float)((corner & 2) == 0 ? box.field_1322 : box.field_1325);
    }

    private static float z(class_238 box, int corner) {
        return (float)((corner & 4) == 0 ? box.field_1321 : box.field_1324);
    }

    @Override
    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        this.fillVisible.close();
        this.fillThrough.close();
        this.lineVisible.close();
        this.lineThrough.close();
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Batch
    implements AutoCloseable {
        private final RenderPipeline pipeline;
        private final class_9799 allocator = new class_9799(65536);
        private class_287 builder;
        private class_11285 vertices;

        private Batch(RenderPipeline pipeline) {
            this.pipeline = pipeline;
        }

        private class_287 begin() {
            if (this.builder == null) {
                this.builder = new class_287(this.allocator, this.pipeline.getVertexFormatMode(), this.pipeline.getVertexFormat());
            }
            return this.builder;
        }

        private void flush() {
            if (this.builder == null) {
                return;
            }
            class_9801 mesh = this.builder.method_60800();
            this.builder = null;
            try (class_9801 class_98012 = mesh;){
                VertexFormat.class_5595 indexType;
                GpuBuffer indices;
                int bytes = mesh.method_60818().remaining();
                if (this.vertices == null || this.vertices.method_71312() < bytes) {
                    if (this.vertices != null) {
                        this.vertices.close();
                    }
                    this.vertices = new class_11285(() -> "Donut highlights", 34, bytes);
                }
                try (GpuBuffer.MappedView mapped = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.vertices.method_71119().slice(0L, (long)bytes), false, true);){
                    MemoryUtil.memCopy((ByteBuffer)mesh.method_60818(), (ByteBuffer)mapped.data());
                }
                if (this.pipeline.getVertexFormatMode() == VertexFormat.class_5596.field_27382) {
                    mesh.method_60819(this.allocator, RenderSystem.getProjectionType().method_65045());
                    indices = this.pipeline.getVertexFormat().uploadImmediateIndexBuffer(mesh.method_60821());
                    indexType = mesh.method_60822().comp_753();
                } else {
                    RenderSystem.class_5590 sequential = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)this.pipeline.getVertexFormatMode());
                    indices = sequential.method_68274(mesh.method_60822().comp_751());
                    indexType = sequential.method_31924();
                }
                GpuBufferSlice transform = RenderSystem.getDynamicUniforms().method_71106((Matrix4fc)RenderSystem.getModelViewMatrix(), (Vector4fc)WHITE, (Vector3fc)ZERO, (Matrix4fc)IDENTITY);
                class_276 target = class_310.method_1551().method_1522();
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Donut finder overlay", target.method_71639(), OptionalInt.empty(), target.method_71640(), OptionalDouble.empty());){
                    pass.setPipeline(this.pipeline);
                    RenderSystem.bindDefaultUniforms((RenderPass)pass);
                    pass.setUniform("DynamicTransforms", transform);
                    pass.setVertexBuffer(0, this.vertices.method_71119());
                    pass.setIndexBuffer(indices, indexType);
                    pass.drawIndexed(0, 0, mesh.method_60822().comp_751(), 1);
                }
                this.vertices.method_71121();
            }
        }

        @Override
        public void close() {
            this.builder = null;
            this.allocator.close();
            if (this.vertices != null) {
                this.vertices.close();
                this.vertices = null;
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record DrawBox(class_238 bounds, int fill, int outline, float width, boolean throughWalls) {
    }

    @Environment(value=EnvType.CLIENT)
    private record DrawLine(class_243 from, class_243 to, int color, boolean crosshair) {
        private DrawLine(class_243 from, class_243 to, int color) {
            this(from, to, color, false);
        }
    }
}

