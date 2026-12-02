/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.gui;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class SpectreMascotMesh {
    private SpectreMascotMesh() {
    }

    public static int[] triangles(float[] xy) {
        int count = xy.length / 2;
        if (count < 3) {
            return new int[0];
        }
        int[] vertices = new int[count];
        int n = 0;
        for (int i = 0; i < count; ++i) {
            if (n != 0 && !(SpectreMascotMesh.distance(xy, vertices[n - 1], i) > 1.0E-10)) continue;
            vertices[n++] = i;
        }
        if (n > 1 && SpectreMascotMesh.distance(xy, vertices[0], vertices[n - 1]) <= 1.0E-10) {
            --n;
        }
        if (n < 3) {
            return new int[0];
        }
        double area = 0.0;
        for (int i = 1; i < n - 1; ++i) {
            area += SpectreMascotMesh.cross(xy, vertices[0], vertices[i], vertices[i + 1]);
        }
        if (Math.abs(area) < 1.0E-10) {
            return new int[0];
        }
        double sign = area >= 0.0 ? 1.0 : -1.0;
        int[] out = new int[(n - 2) * 3];
        int at = 0;
        int left = n;
        while (left > 3) {
            boolean found = false;
            for (int i = 0; i < left; ++i) {
                int a = vertices[(i + left - 1) % left];
                int b = vertices[i];
                int c = vertices[(i + 1) % left];
                double bend = sign * SpectreMascotMesh.cross(xy, a, b, c);
                if (Math.abs(bend) < 1.0E-10) {
                    System.arraycopy(vertices, i + 1, vertices, i, left - i - 1);
                    --left;
                    found = true;
                    break;
                }
                if (bend < 0.0) continue;
                boolean occupied = false;
                for (int j = 0; j < left; ++j) {
                    int v = vertices[j];
                    if (v == a || v == b || v == c || !(sign * SpectreMascotMesh.cross(xy, a, b, v) >= -1.0E-10) || !(sign * SpectreMascotMesh.cross(xy, b, c, v) >= -1.0E-10) || !(sign * SpectreMascotMesh.cross(xy, c, a, v) >= -1.0E-10)) continue;
                    occupied = true;
                    break;
                }
                if (occupied) continue;
                out[at++] = a;
                out[at++] = b;
                out[at++] = c;
                System.arraycopy(vertices, i + 1, vertices, i, left - i - 1);
                --left;
                found = true;
                break;
            }
            if (found) continue;
            throw new IllegalArgumentException("Ghost contour cannot be triangulated");
        }
        if (left == 3) {
            out[at++] = vertices[0];
            out[at++] = vertices[1];
            out[at++] = vertices[2];
        }
        return Arrays.copyOf(out, at);
    }

    private static double cross(float[] xy, int a, int b, int c) {
        return ((double)xy[b * 2] - (double)xy[a * 2]) * ((double)xy[c * 2 + 1] - (double)xy[a * 2 + 1]) - ((double)xy[b * 2 + 1] - (double)xy[a * 2 + 1]) * ((double)xy[c * 2] - (double)xy[a * 2]);
    }

    private static double distance(float[] xy, int a, int b) {
        double dx = (double)xy[a * 2] - (double)xy[b * 2];
        double dy = (double)xy[a * 2 + 1] - (double)xy[b * 2 + 1];
        return dx * dx + dy * dy;
    }
}

