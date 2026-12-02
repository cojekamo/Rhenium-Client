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
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package dev.donut.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

@Environment(value=EnvType.CLIENT)
final class SmoothGeometry {
    private SmoothGeometry() {
    }

    static void corners(class_332 g, float x, float y, float w, float h, float radius, int flags, int color) {
        if (w <= 0.0f || h <= 0.0f || color >>> 24 == 0) {
            return;
        }
        Mesh mesh = new Mesh(g);
        float r = Math.clamp(radius, 0.0f, Math.min(w, h) / 2.0f);
        int segments = SmoothGeometry.segments(r, mesh.pixel);
        float[] inner = SmoothGeometry.cornerPath(x, y, w, h, r, flags, mesh.pixel / 2.0f, segments);
        float[] outer = SmoothGeometry.cornerPath(x, y, w, h, r, flags, -mesh.pixel / 2.0f, segments);
        mesh.fill(inner, x + w / 2.0f, y + h / 2.0f, color);
        mesh.band(inner, color, outer, color & 0xFFFFFF);
        mesh.submit(g);
    }

    private static float[] cornerPath(float x, float y, float w, float h, float radius, int flags, float inset, int segments) {
        float left = x + inset;
        float top = y + inset;
        float right = x + w - inset;
        float bottom = y + h - inset;
        float[] points = new float[(segments + 1) * 8];
        int[] bits = new int[]{32, 128, 64, 16};
        int p = 0;
        for (int corner = 0; corner < 4; ++corner) {
            float r = (flags & bits[corner]) == 0 ? 0.0f : Math.max(0.0f, radius - inset);
            float cx = corner < 2 ? right - r : left + r;
            float cy = corner == 0 || corner == 3 ? top + r : bottom - r;
            for (int i = 0; i <= segments; ++i) {
                double a = ((double)(corner - 1) + (double)i / (double)segments) * Math.PI / 2.0;
                points[p++] = cx + (float)Math.cos(a) * r;
                points[p++] = cy + (float)Math.sin(a) * r;
            }
        }
        return points;
    }

    static void rounded(class_332 g, float x, float y, float w, float h, float radius, float stroke, int color) {
        if (w <= 0.0f || h <= 0.0f || color >>> 24 == 0) {
            return;
        }
        Mesh mesh = new Mesh(g);
        float r = Math.clamp(radius, 0.0f, Math.min(w, h) / 2.0f);
        int segments = SmoothGeometry.segments(r, mesh.pixel);
        float aa = mesh.pixel / 2.0f;
        if (stroke <= 0.0f || stroke * 2.0f >= Math.min(w, h)) {
            float inset = Math.min(aa, Math.min(w, h) / 2.0f);
            int covered = SmoothGeometry.opacity(color, Math.min(1.0f, Math.min(w, h) / mesh.pixel));
            float[] inner = SmoothGeometry.rectangle(x, y, w, h, r, inset, segments);
            mesh.fill(inner, x + w / 2.0f, y + h / 2.0f, covered);
            mesh.band(inner, covered, SmoothGeometry.rectangle(x, y, w, h, r, -aa, segments), color & 0xFFFFFF);
        } else {
            float middle = Math.min(stroke / 2.0f, aa);
            int covered = SmoothGeometry.opacity(color, Math.min(1.0f, stroke / mesh.pixel));
            float[] outer = SmoothGeometry.rectangle(x, y, w, h, r, middle, segments);
            float[] inner = SmoothGeometry.rectangle(x, y, w, h, r, stroke - middle, segments);
            mesh.band(outer, covered, SmoothGeometry.rectangle(x, y, w, h, r, -aa, segments), color & 0xFFFFFF);
            mesh.band(inner, covered, outer, covered);
            mesh.band(SmoothGeometry.rectangle(x, y, w, h, r, stroke + aa, segments), color & 0xFFFFFF, inner, covered);
        }
        mesh.submit(g);
    }

    static void shadow(class_332 g, float x, float y, float w, float h, float radius, int color) {
        if (w <= 0.0f || h <= 0.0f || color >>> 24 == 0) {
            return;
        }
        Mesh mesh = new Mesh(g);
        float blur = Math.max(6.0f, radius * 1.5f);
        float r = Math.clamp(radius, 0.0f, Math.min(w, h) / 2.0f);
        float innerInset = Math.min(blur * 0.45f, Math.min(w, h) * 0.4f);
        int segments = SmoothGeometry.segments(r + blur, mesh.pixel);
        float[] previous = SmoothGeometry.rectangle(x, y, w, h, r, innerInset, segments);
        mesh.fill(previous, x + w / 2.0f, y + h / 2.0f, color);
        int previousColor = color;
        for (int i = 1; i <= 12; ++i) {
            float t = (float)i / 12.0f;
            float fade = 1.0f - t * t * (3.0f - 2.0f * t);
            int nextColor = SmoothGeometry.opacity(color, fade);
            float[] next = SmoothGeometry.rectangle(x, y, w, h, r, innerInset - (innerInset + blur) * t, segments);
            mesh.band(previous, previousColor, next, nextColor);
            previous = next;
            previousColor = nextColor;
        }
        mesh.submit(g);
    }

    static void line(class_332 g, float x1, float y1, float x2, float y2, float width, int color) {
        if (width <= 0.0f || color >>> 24 == 0) {
            return;
        }
        Mesh mesh = new Mesh(g);
        float radius = width / 2.0f;
        float aa = mesh.pixel / 2.0f;
        float angle = (float)Math.atan2(y2 - y1, x2 - x1);
        int segments = SmoothGeometry.segments(radius + aa, mesh.pixel) * 2;
        float[] inner = SmoothGeometry.capsule(x1, y1, x2, y2, Math.max(0.0f, radius - aa), angle, segments);
        float[] outer = SmoothGeometry.capsule(x1, y1, x2, y2, radius + aa, angle, segments);
        int covered = SmoothGeometry.opacity(color, Math.min(1.0f, width / mesh.pixel));
        mesh.fill(inner, (x1 + x2) / 2.0f, (y1 + y2) / 2.0f, covered);
        mesh.band(inner, covered, outer, color & 0xFFFFFF);
        mesh.submit(g);
    }

    static void closedStroke(class_332 g, float[] path, float width, int color) {
        if (path.length < 6 || width <= 0.0f || color >>> 24 == 0) {
            return;
        }
        Mesh mesh = new Mesh(g);
        float half = width / 2.0f;
        float aa = Math.min(mesh.pixel / 2.0f, half);
        int covered = SmoothGeometry.opacity(color, Math.min(1.0f, width / mesh.pixel));
        float[] outer = SmoothGeometry.offset(path, half - aa);
        float[] inner = SmoothGeometry.offset(path, -half + aa);
        mesh.band(outer, covered, SmoothGeometry.offset(path, half + mesh.pixel / 2.0f), color & 0xFFFFFF);
        mesh.band(inner, covered, outer, covered);
        mesh.band(SmoothGeometry.offset(path, -half - mesh.pixel / 2.0f), color & 0xFFFFFF, inner, covered);
        mesh.submit(g);
    }

    private static int opacity(int color, float coverage) {
        return Math.round((float)(color >>> 24) * coverage) << 24 | color & 0xFFFFFF;
    }

    private static int segments(float radius, float pixel) {
        return Math.clamp((long)((int)Math.ceil(Math.sqrt(radius / pixel) * 1.4)), 4, 32);
    }

    private static float[] rectangle(float x, float y, float w, float h, float radius, float inset, int segments) {
        inset = Math.min(inset, Math.min(w, h) / 2.0f);
        float left = x + inset;
        float top = y + inset;
        float right = x + w - inset;
        float bottom = y + h - inset;
        float r = Math.max(0.0f, radius - inset);
        float[] points = new float[(segments + 1) * 8];
        int p = 0;
        for (int corner = 0; corner < 4; ++corner) {
            float cx = corner == 0 || corner == 1 ? right - r : left + r;
            float cy = corner == 0 || corner == 3 ? top + r : bottom - r;
            for (int i = 0; i <= segments; ++i) {
                double angle = ((double)(corner - 1) + (double)i / (double)segments) * Math.PI / 2.0;
                points[p++] = cx + (float)Math.cos(angle) * r;
                points[p++] = cy + (float)Math.sin(angle) * r;
            }
        }
        return points;
    }

    private static float[] capsule(float x1, float y1, float x2, float y2, float radius, float angle, int segments) {
        float[] points = new float[(segments + 1) * 4];
        int p = 0;
        for (int end = 0; end < 2; ++end) {
            float x = end == 0 ? x2 : x1;
            float y = end == 0 ? y2 : y1;
            for (int i = 0; i <= segments; ++i) {
                double theta = (double)angle - 1.5707963267948966 + Math.PI * ((double)end + (double)i / (double)segments);
                points[p++] = x + (float)Math.cos(theta) * radius;
                points[p++] = y + (float)Math.sin(theta) * radius;
            }
        }
        return points;
    }

    private static float[] offset(float[] points, float distance) {
        float[] result = new float[points.length];
        for (int i = 0; i < points.length; i += 2) {
            int previous = (i + points.length - 2) % points.length;
            int next = (i + 2) % points.length;
            float ax = points[i] - points[previous];
            float ay = points[i + 1] - points[previous + 1];
            float bx = points[next] - points[i];
            float by = points[next + 1] - points[i + 1];
            float al = (float)Math.hypot(ax, ay);
            float bl = (float)Math.hypot(bx, by);
            float nx = ay / al + by / bl;
            float ny = -ax / al - bx / bl;
            float factor = distance / Math.max(0.25f, nx * by / bl - ny * bx / bl);
            result[i] = points[i] + nx * factor;
            result[i + 1] = points[i + 1] + ny * factor;
        }
        return result;
    }

    @Environment(value=EnvType.CLIENT)
    private static final class Mesh
    implements class_11244 {
        private final Matrix3x2fc pose;
        private final class_8030 scissor;
        private final float pixel;
        private float[] positions = new float[1024];
        private int[] colors = new int[512];
        private int size;
        private float minX = Float.POSITIVE_INFINITY;
        private float minY = Float.POSITIVE_INFINITY;
        private float maxX = Float.NEGATIVE_INFINITY;
        private float maxY = Float.NEGATIVE_INFINITY;
        private class_8030 bounds;

        private Mesh(class_332 g) {
            this.pose = new Matrix3x2f((Matrix3x2fc)g.method_51448());
            this.scissor = g.field_44659.method_70863();
            double scaleX = Math.hypot(this.pose.m00(), this.pose.m01());
            double scaleY = Math.hypot(this.pose.m10(), this.pose.m11());
            double physicalScale = Math.min(scaleX, scaleY) * (double)class_310.method_1551().method_22683().method_4495();
            this.pixel = (float)(1.0 / Math.max(0.01, physicalScale));
        }

        private void vertex(float x, float y, int color) {
            if (this.size == this.colors.length) {
                this.colors = Arrays.copyOf(this.colors, this.colors.length * 2);
                this.positions = Arrays.copyOf(this.positions, this.positions.length * 2);
            }
            this.positions[this.size * 2] = x;
            this.positions[this.size * 2 + 1] = y;
            this.colors[this.size++] = color;
            this.minX = Math.min(this.minX, x);
            this.minY = Math.min(this.minY, y);
            this.maxX = Math.max(this.maxX, x);
            this.maxY = Math.max(this.maxY, y);
        }

        private void fill(float[] path, float cx, float cy, int color) {
            for (int i = 0; i < path.length; i += 2) {
                int next = (i + 2) % path.length;
                this.vertex(cx, cy, color);
                this.vertex(path[next], path[next + 1], color);
                this.vertex(path[i], path[i + 1], color);
                this.vertex(path[i], path[i + 1], color);
            }
        }

        private void band(float[] inner, int innerColor, float[] outer, int outerColor) {
            for (int i = 0; i < inner.length; i += 2) {
                int next = (i + 2) % inner.length;
                this.vertex(inner[i], inner[i + 1], innerColor);
                this.vertex(inner[next], inner[next + 1], innerColor);
                this.vertex(outer[next], outer[next + 1], outerColor);
                this.vertex(outer[i], outer[i + 1], outerColor);
            }
        }

        private void submit(class_332 g) {
            int x = (int)Math.floor(this.minX);
            int y = (int)Math.floor(this.minY);
            this.bounds = new class_8030(x, y, (int)Math.ceil(this.maxX) - x, (int)Math.ceil(this.maxY) - y).method_71523(this.pose);
            if (this.scissor != null) {
                this.bounds = this.scissor.method_49701(this.bounds);
            }
            if (this.bounds != null && this.bounds.comp_1196() > 0 && this.bounds.comp_1197() > 0) {
                g.field_59826.method_70919((class_11244)this);
            }
        }

        public void method_70917(class_4588 consumer) {
            for (int i = 0; i < this.size; ++i) {
                consumer.method_70815(this.pose, this.positions[i * 2], this.positions[i * 2 + 1]).method_39415(this.colors[i]);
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

