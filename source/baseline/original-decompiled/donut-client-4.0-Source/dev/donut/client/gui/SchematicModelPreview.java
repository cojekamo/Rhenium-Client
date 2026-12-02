/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10799
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2682
 *  net.minecraft.class_332
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package dev.donut.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.donut.client.autobuild.Schematic;
import dev.donut.client.gui.UiPaint;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2682;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

@Environment(value=EnvType.CLIENT)
final class SchematicModelPreview {
    private static final int MAX_VOXELS = 6000;
    private final List<Voxel> voxels = new ArrayList<Voxel>();
    private Schematic schematic;
    private double yaw = 0.7853981633974483;
    private double pitch = 0.48;
    private double zoom = 1.0;
    private boolean sampled;

    SchematicModelPreview() {
    }

    void setSchematic(Schematic value) {
        int stride;
        if (this.schematic == value) {
            return;
        }
        this.schematic = value;
        this.voxels.clear();
        this.sampled = false;
        this.yaw = 0.7853981633974483;
        this.pitch = 0.48;
        this.zoom = 1.0;
        if (value == null) {
            return;
        }
        List<Schematic.Block> candidates = value.blocks();
        if (candidates.size() <= 250000) {
            HashSet<class_2338> occupied = new HashSet<class_2338>();
            for (Schematic.Block block2 : candidates) {
                occupied.add(block2.pos());
            }
            candidates = candidates.stream().filter(block -> {
                class_2338 p = block.pos();
                return !occupied.contains(p.method_10084()) || !occupied.contains(p.method_10074()) || !occupied.contains(p.method_10095()) || !occupied.contains(p.method_10072()) || !occupied.contains(p.method_10078()) || !occupied.contains(p.method_10067());
            }).toList();
        }
        this.sampled = (stride = Math.max(1, (candidates.size() + 6000 - 1) / 6000)) > 1;
        for (int i = 0; i < candidates.size(); i += stride) {
            Schematic.Block block2;
            block2 = candidates.get(i);
            int rgb = block2.state().method_26205((class_1922)class_2682.field_12294, (class_2338)block2.pos()).field_16011;
            if (rgb == 0) {
                rgb = 8954558;
            }
            this.voxels.add(new Voxel(block2.pos(), rgb));
        }
    }

    boolean sampled() {
        return this.sampled;
    }

    void rotate(double dx, double dy) {
        this.yaw += dx * 0.012;
        this.pitch = Math.clamp(this.pitch + dy * 0.009, 0.12, 1.3);
    }

    void zoom(double scroll) {
        this.zoom = Math.clamp(this.zoom * Math.pow(1.12, scroll), 0.25, 5.0);
    }

    void reset() {
        this.yaw = 0.7853981633974483;
        this.pitch = 0.48;
        this.zoom = 1.0;
    }

    void render(class_332 g, int x, int y, int width, int height) {
        int[][] nArrayArray;
        int[][] nArrayArray2;
        if (this.schematic == null || this.voxels.isEmpty()) {
            return;
        }
        class_2338 d = this.schematic.dimensions();
        double cy = Math.cos(this.yaw);
        double sy = Math.sin(this.yaw);
        double cp = Math.cos(this.pitch);
        double sp = Math.sin(this.pitch);
        double spanX = Math.abs(cy) * (double)d.method_10263() + Math.abs(sy) * (double)d.method_10260();
        double spanY = Math.abs(sp * sy) * (double)d.method_10263() + cp * (double)d.method_10264() + Math.abs(sp * cy) * (double)d.method_10260();
        double unit = Math.min((double)(width - 30) / Math.max(1.0, spanX), (double)(height - 26) / Math.max(1.0, spanY)) * this.zoom;
        ArrayList<Face> faces = new ArrayList<Face>(this.voxels.size() * 3);
        int[][][] nArrayArray3 = new int[3][][];
        nArrayArray3[0] = new int[][]{{0, 1, 0}, {1, 1, 0}, {1, 1, 1}, {0, 1, 1}};
        if (sy >= 0.0) {
            int[][] nArrayArray4 = new int[4][];
            nArrayArray4[0] = new int[]{1, 0, 0};
            nArrayArray4[1] = new int[]{1, 0, 1};
            nArrayArray4[2] = new int[]{1, 1, 1};
            nArrayArray2 = nArrayArray4;
            nArrayArray4[3] = new int[]{1, 1, 0};
        } else {
            int[][] nArrayArray5 = new int[4][];
            nArrayArray5[0] = new int[]{0, 0, 1};
            nArrayArray5[1] = new int[]{0, 0, 0};
            nArrayArray5[2] = new int[]{0, 1, 0};
            nArrayArray2 = nArrayArray5;
            nArrayArray5[3] = new int[]{0, 1, 1};
        }
        nArrayArray3[1] = nArrayArray2;
        if (cy >= 0.0) {
            int[][] nArrayArray6 = new int[4][];
            nArrayArray6[0] = new int[]{1, 0, 1};
            nArrayArray6[1] = new int[]{0, 0, 1};
            nArrayArray6[2] = new int[]{0, 1, 1};
            nArrayArray = nArrayArray6;
            nArrayArray6[3] = new int[]{1, 1, 1};
        } else {
            int[][] nArrayArray7 = new int[4][];
            nArrayArray7[0] = new int[]{0, 0, 0};
            nArrayArray7[1] = new int[]{1, 0, 0};
            nArrayArray7[2] = new int[]{1, 1, 0};
            nArrayArray = nArrayArray7;
            nArrayArray7[3] = new int[]{0, 1, 0};
        }
        nArrayArray3[2] = nArrayArray;
        int[][][] templates = nArrayArray3;
        for (Voxel voxel : this.voxels) {
            int[] colors = new int[]{this.shade(voxel.color, 1.08), this.shade(voxel.color, 0.72), this.shade(voxel.color, 0.88)};
            for (int face = 0; face < 3; ++face) {
                float[] points = new float[8];
                double depth = 0.0;
                for (int i = 0; i < 4; ++i) {
                    double px = (double)(voxel.pos.method_10263() + templates[face][i][0]) - (double)d.method_10263() / 2.0;
                    double py = (double)(voxel.pos.method_10264() + templates[face][i][1]) - (double)d.method_10264() / 2.0;
                    double pz = (double)(voxel.pos.method_10260() + templates[face][i][2]) - (double)d.method_10260() / 2.0;
                    double horizontal = cy * px - sy * pz;
                    double forward = sy * px + cy * pz;
                    points[i * 2] = (float)((double)x + (double)width / 2.0 + horizontal * unit);
                    points[i * 2 + 1] = (float)((double)y + (double)height / 2.0 + (forward * sp - py * cp) * unit);
                    depth += forward * cp + py * sp;
                }
                faces.add(new Face(points, UiPaint.withOpacity(colors[face]), depth));
            }
        }
        faces.sort(Comparator.comparingDouble(Face::depth));
        g.field_59826.method_70919((class_11244)new ModelMesh(g, x, y, width, height, faces));
    }

    private int shade(int rgb, double amount) {
        return 0xFF000000 | Math.min(255, (int)((double)(rgb >> 16 & 0xFF) * amount)) << 16 | Math.min(255, (int)((double)(rgb >> 8 & 0xFF) * amount)) << 8 | Math.min(255, (int)((double)(rgb & 0xFF) * amount));
    }

    @Environment(value=EnvType.CLIENT)
    private record Voxel(class_2338 pos, int color) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Face(float[] points, int color, double depth) {
    }

    @Environment(value=EnvType.CLIENT)
    private static final class ModelMesh
    implements class_11244 {
        private final Matrix3x2fc pose;
        private final class_8030 scissor;
        private final class_8030 bounds;
        private final List<Face> faces;

        ModelMesh(class_332 g, int x, int y, int width, int height, List<Face> faces) {
            this.pose = new Matrix3x2f((Matrix3x2fc)g.method_51448());
            this.scissor = g.field_44659.method_70863();
            class_8030 transformed = new class_8030(x, y, width, height).method_71523(this.pose);
            this.bounds = this.scissor == null ? transformed : transformed.method_49701(this.scissor);
            this.faces = faces;
        }

        public void method_70917(class_4588 consumer) {
            for (Face face : this.faces) {
                for (int i = 3; i >= 0; --i) {
                    consumer.method_70815(this.pose, face.points[i * 2], face.points[i * 2 + 1]).method_39415(face.color);
                }
            }
        }

        public RenderPipeline comp_4055() {
            return class_10799.field_56879;
        }

        public class_11231 comp_4056() {
            return class_11231.method_70899();
        }

        public class_8030 comp_4069() {
            return this.scissor;
        }

        public class_8030 comp_4274() {
            return this.bounds;
        }
    }
}

