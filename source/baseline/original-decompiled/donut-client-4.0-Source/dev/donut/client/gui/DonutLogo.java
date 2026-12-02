/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_10799
 *  net.minecraft.class_11231
 *  net.minecraft.class_11244
 *  net.minecraft.class_2960
 *  net.minecraft.class_332
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package dev.donut.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.donut.client.gui.UiPaint;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

@Environment(value=EnvType.CLIENT)
final class DonutLogo {
    private static final long EPOCH = System.nanoTime();
    private static final RenderPipeline PIPELINE = class_10799.method_67887((RenderPipeline)RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[]{class_10799.field_56863}).withLocation(class_2960.method_60655((String)"donut", (String)"pipeline/donut_logo")).withCull(false).build());
    private static final List<Face> LARGE = DonutLogo.model(96, 36, 74);
    private static final List<Face> SMALL = DonutLogo.model(48, 24, 25);

    private DonutLogo() {
    }

    static void draw(class_332 g, float x, float y, float size, double motionSpeed) {
        if (size <= 0.0f) {
            return;
        }
        double t = motionSpeed == 0.0 ? 0.0 : (double)(System.nanoTime() - EPOCH) / 1.0E9 * motionSpeed;
        double angle = t * 0.7 - 0.38;
        Rotation rotation = new Rotation(angle, 0.38, 0.13 * Math.sin(angle * 0.7));
        List<Face> model = size >= 45.0f ? LARGE : SMALL;
        ArrayList<Projected> faces = new ArrayList<Projected>(model.size());
        for (Face face : model) {
            float[] xy = new float[8];
            int[] colors = new int[4];
            float depth = 0.0f;
            for (int i = 0; i < 4; ++i) {
                Vertex vertex = face.vertices[i];
                Vec point = rotation.apply(vertex.point);
                Vec normal = rotation.apply(vertex.normal);
                float perspective = 4.0f / (4.0f - point.z);
                xy[i * 2] = x + size * (0.5f + point.x * 0.46f * perspective);
                xy[i * 2 + 1] = y + size * (0.47f - point.y * 0.46f * perspective);
                colors[i] = DonutLogo.shade(vertex.color, normal, vertex.glaze);
                depth += point.z;
            }
            faces.add(new Projected(xy, colors, depth));
        }
        faces.sort(Comparator.comparingDouble(Projected::depth));
        UiPaint.round(g, x + size * 0.2f, y + size * 0.89f, size * 0.6f, size * 0.06f, size * 0.03f, UiPaint.alpha(0, 0.15));
        g.field_59826.method_70919((class_11244)new Mesh(g, x, y, size, faces));
    }

    private static int shade(int color, Vec n, boolean glaze) {
        float light = Math.max(0.0f, -0.36f * n.x + 0.48f * n.y + 0.8f * n.z);
        float diffuse = 0.33f + 0.68f * light;
        float spec = Math.max(0.0f, -0.2f * n.x + 0.3f * n.y + 0.9327f * n.z);
        spec *= spec;
        spec *= spec;
        spec *= spec;
        spec *= spec;
        spec *= spec;
        float gloss = spec * (glaze ? 0.8f : 0.12f);
        float rim = 1.0f - Math.abs(n.z);
        rim = rim * rim * rim * 0.08f;
        int r = Math.clamp((long)Math.round((float)(color >> 16 & 0xFF) * (diffuse + rim) + 255.0f * gloss), 0, 255);
        int gr = Math.clamp((long)Math.round((float)(color >> 8 & 0xFF) * (diffuse + rim) + 240.0f * gloss), 0, 255);
        int b = Math.clamp((long)Math.round((float)(color & 0xFF) * (diffuse + rim) + 231.0f * gloss), 0, 255);
        return UiPaint.withOpacity(0xFF000000 | r << 16 | gr << 8 | b);
    }

    private static List<Face> model(int around, int tube, int sprinkleCount) {
        ArrayList<Face> faces = new ArrayList<Face>();
        for (int u = 0; u < around; ++u) {
            for (int v = 0; v < tube; ++v) {
                faces.add(new Face(new Vertex[]{DonutLogo.pastry((double)u * (Math.PI * 2) / (double)around, (double)v * (Math.PI * 2) / (double)tube), DonutLogo.pastry((double)(u + 1) * (Math.PI * 2) / (double)around, (double)v * (Math.PI * 2) / (double)tube), DonutLogo.pastry((double)(u + 1) * (Math.PI * 2) / (double)around, (double)(v + 1) * (Math.PI * 2) / (double)tube), DonutLogo.pastry((double)u * (Math.PI * 2) / (double)around, (double)(v + 1) * (Math.PI * 2) / (double)tube)}));
            }
        }
        for (int i = 0; i < sprinkleCount; ++i) {
            double u = Math.PI * 2 * DonutLogo.fraction((double)i * 0.61803398875 + 0.07);
            double v = Math.PI * (0.2 + 0.6 * DonutLogo.fraction((double)i * 0.754877666 + 0.3));
            Vertex surface = DonutLogo.pastry(u, v);
            Vec n = surface.normal;
            Vec alongRing = new Vec((float)(-Math.sin(u)), (float)Math.cos(u), 0.0f);
            Vec alongTube = new Vec((float)(-Math.cos(u) * Math.sin(v)), (float)(-Math.sin(u) * Math.sin(v)), (float)Math.cos(v));
            double direction = (double)i * 2.39996323;
            Vec axis = alongRing.mul((float)Math.cos(direction)).add(alongTube.mul((float)Math.sin(direction)));
            Vec side = axis.cross(n);
            Vec center = surface.point.add(n.mul(0.018f));
            int color = DonutLogo.sprinkleColor(i);
            for (int j = 0; j < 6; ++j) {
                double a = Math.PI * 2 * (double)j / 6.0;
                double b = Math.PI * 2 * (double)(j + 1) / 6.0;
                Vec na = n.mul((float)Math.cos(a)).add(side.mul((float)Math.sin(a)));
                Vec nb = n.mul((float)Math.cos(b)).add(side.mul((float)Math.sin(b)));
                faces.add(new Face(new Vertex[]{new Vertex(center.add(axis.mul(-0.035f)).add(na.mul(0.01f)), na, color, true), new Vertex(center.add(axis.mul(0.035f)).add(na.mul(0.01f)), na, color, true), new Vertex(center.add(axis.mul(0.035f)).add(nb.mul(0.01f)), nb, color, true), new Vertex(center.add(axis.mul(-0.035f)).add(nb.mul(0.01f)), nb, color, true)}));
            }
        }
        return List.copyOf(faces);
    }

    private static int sprinkleColor(int i) {
        int[] palette = new int[]{16773297, 8054223, 11968757, 0xFFF5F0, 0x77BFFF, 16307290};
        return palette[i % palette.length];
    }

    private static Vertex pastry(double u, double v) {
        float cu = (float)Math.cos(u);
        float su = (float)Math.sin(u);
        float cv = (float)Math.cos(v);
        float sv = (float)Math.sin(v);
        boolean glaze = (double)sv > 0.1 + 0.14 * Math.sin(9.0 * u) + 0.08 * Math.sin(13.0 * u + 0.7);
        float tube = 0.265f + 0.009f * (float)Math.sin(5.0 * u) + (glaze ? 0.012f : 0.0f);
        float radius = 0.58f + tube * cv;
        Vec normal = new Vec(cu * cv, su * cv, sv);
        float baked = (float)(0.5 + 0.3 * Math.sin(3.0 * v) + 0.06 * Math.sin(31.0 * u + 7.0 * v));
        int color = glaze ? UiPaint.blend(13592206, 16098748, 0.45 + 0.35 * (double)sv) : UiPaint.blend(11098917, 15908723, Math.clamp(baked, 0.0f, 1.0f));
        return new Vertex(new Vec(cu * radius, su * radius, tube * sv), normal, color, glaze);
    }

    private static double fraction(double v) {
        return v - Math.floor(v);
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Rotation {
        private final float cy;
        private final float sy;
        private final float cx;
        private final float sx;
        private final float cz;
        private final float sz;

        Rotation(double y, double x, double z) {
            this.cy = (float)Math.cos(y);
            this.sy = (float)Math.sin(y);
            this.cx = (float)Math.cos(x);
            this.sx = (float)Math.sin(x);
            this.cz = (float)Math.cos(z);
            this.sz = (float)Math.sin(z);
        }

        Vec apply(Vec p) {
            float y = p.y * this.cx - p.z * this.sx;
            float z = p.y * this.sx + p.z * this.cx;
            float x = p.x * this.cy + z * this.sy;
            z = z * this.cy - p.x * this.sy;
            return new Vec(x * this.cz - y * this.sz, x * this.sz + y * this.cz, z);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Face(Vertex[] vertices) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Vertex(Vec point, Vec normal, int color, boolean glaze) {
    }

    @Environment(value=EnvType.CLIENT)
    private record Vec(float x, float y, float z) {
        Vec add(Vec b) {
            return new Vec(this.x + b.x, this.y + b.y, this.z + b.z);
        }

        Vec mul(float s) {
            return new Vec(this.x * s, this.y * s, this.z * s);
        }

        Vec cross(Vec b) {
            return new Vec(this.y * b.z - this.z * b.y, this.z * b.x - this.x * b.z, this.x * b.y - this.y * b.x);
        }
    }

    @Environment(value=EnvType.CLIENT)
    private record Projected(float[] xy, int[] colors, float depth) {
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Mesh
    implements class_11244 {
        private final Matrix3x2fc pose;
        private final class_8030 scissor;
        private final class_8030 bounds;
        private final List<Projected> faces;

        Mesh(class_332 g, float x, float y, float size, List<Projected> faces) {
            this.pose = new Matrix3x2f((Matrix3x2fc)g.method_51448());
            this.scissor = g.field_44659.method_70863();
            class_8030 rectangle = new class_8030((int)Math.floor(x), (int)Math.floor(y), (int)Math.ceil(size), (int)Math.ceil(size)).method_71523(this.pose);
            this.bounds = this.scissor == null ? rectangle : this.scissor.method_49701(rectangle);
            this.faces = faces;
        }

        public void method_70917(class_4588 consumer) {
            for (Projected face : this.faces) {
                for (int i = 0; i < 4; ++i) {
                    consumer.method_70815(this.pose, face.xy[i * 2], face.xy[i * 2 + 1]).method_39415(face.colors[i]);
                }
            }
        }

        public RenderPipeline comp_4055() {
            return PIPELINE;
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

