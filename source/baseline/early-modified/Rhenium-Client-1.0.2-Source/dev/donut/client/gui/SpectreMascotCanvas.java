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
 *  net.minecraft.class_332
 *  net.minecraft.class_4588
 *  net.minecraft.class_8030
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package dev.donut.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.donut.client.gui.SpectreMascotMesh;
import dev.donut.client.gui.SpectreMascotRig;
import dev.donut.client.gui.UiPaint;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_11231;
import net.minecraft.class_11244;
import net.minecraft.class_332;
import net.minecraft.class_4588;
import net.minecraft.class_8030;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

@Environment(value=EnvType.CLIENT)
final class SpectreMascotCanvas
implements SpectreMascotRig.Canvas,
class_11244 {
    private final Matrix3x2fc pose;
    private final class_8030 scissor;
    private final float x;
    private final float y;
    private final float scale;
    private final float alpha;
    private float[] positions = new float[8192];
    private int[] colors = new int[4096];
    private int size;
    private float minX = Float.POSITIVE_INFINITY;
    private float minY = Float.POSITIVE_INFINITY;
    private float maxX = Float.NEGATIVE_INFINITY;
    private float maxY = Float.NEGATIVE_INFINITY;
    private class_8030 bounds;

    SpectreMascotCanvas(class_332 g, float x, float y, float scale, float alpha) {
        this.pose = new Matrix3x2f((Matrix3x2fc)g.method_51448());
        this.scissor = g.field_44659.method_70863();
        this.x = x;
        this.y = y;
        this.scale = scale;
        this.alpha = Math.clamp(alpha, 0.0f, 1.0f);
    }

    @Override
    public void polygon(float[] xy, int argb) {
        int color = this.color(argb);
        if (color >>> 24 == 0) {
            return;
        }
        int[] triangles = SpectreMascotMesh.triangles(xy);
        for (int i = 0; i < triangles.length; i += 3) {
            int a = triangles[i] * 2;
            int b = triangles[i + 1] * 2;
            int c = triangles[i + 2] * 2;
            this.triangle(xy[a], xy[a + 1], xy[b], xy[b + 1], xy[c], xy[c + 1], color);
        }
    }

    @Override
    public void line(float[] xy, int argb, float width) {
        int color = this.color(argb);
        if (color >>> 24 == 0 || width <= 0.0f) {
            return;
        }
        for (int i = 0; i < xy.length; i += 2) {
            float ey;
            float dy;
            float ex;
            float dx;
            float length;
            float cx = xy[i];
            float cy = xy[i + 1];
            float r = width / 2.0f;
            for (int j = 0; j < 12; ++j) {
                double a = (double)j * Math.PI / 6.0;
                double b = (double)(j + 1) * Math.PI / 6.0;
                this.triangle(cx, cy, cx + (float)Math.cos(a) * r, cy + (float)Math.sin(a) * r, cx + (float)Math.cos(b) * r, cy + (float)Math.sin(b) * r, color);
            }
            if (i + 2 >= xy.length || (length = (float)Math.hypot(dx = (ex = xy[i + 2]) - cx, dy = (ey = xy[i + 3]) - cy)) < 1.0E-4f) continue;
            float nx = -dy / length * r;
            float ny = dx / length * r;
            this.vertex(cx + nx, cy + ny, color);
            this.vertex(ex + nx, ey + ny, color);
            this.vertex(ex - nx, ey - ny, color);
            this.vertex(cx - nx, cy - ny, color);
        }
    }

    private int color(int argb) {
        return UiPaint.withOpacity(Math.round((float)(argb >>> 24) * this.alpha) << 24 | argb & 0xFFFFFF);
    }

    private void triangle(float ax, float ay, float bx, float by, float cx, float cy, int color) {
        if ((bx - ax) * (cy - ay) - (by - ay) * (cx - ax) > 0.0f) {
            float swapX = bx;
            float swapY = by;
            bx = cx;
            by = cy;
            cx = swapX;
            cy = swapY;
        }
        this.vertex(ax, ay, color);
        this.vertex(bx, by, color);
        this.vertex(cx, cy, color);
        this.vertex(cx, cy, color);
    }

    private void vertex(float px, float py, int color) {
        if (this.size == this.colors.length) {
            this.colors = Arrays.copyOf(this.colors, this.colors.length * 2);
            this.positions = Arrays.copyOf(this.positions, this.positions.length * 2);
        }
        px = this.x + px * this.scale;
        py = this.y + py * this.scale;
        this.positions[this.size * 2] = px;
        this.positions[this.size * 2 + 1] = py;
        this.colors[this.size++] = color;
        this.minX = Math.min(this.minX, px);
        this.minY = Math.min(this.minY, py);
        this.maxX = Math.max(this.maxX, px);
        this.maxY = Math.max(this.maxY, py);
    }

    void submit(class_332 g) {
        if (this.size == 0) {
            return;
        }
        int bx = (int)Math.floor(this.minX);
        int by = (int)Math.floor(this.minY);
        this.bounds = new class_8030(bx, by, (int)Math.ceil(this.maxX) - bx, (int)Math.ceil(this.maxY) - by).method_71523(this.pose);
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

