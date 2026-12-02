/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class SpectreMascotCloth {
    private final float[] angle = new float[3];
    private final float[] velocity = new float[3];
    private float bank;
    private long last = -1L;

    SpectreMascotCloth() {
    }

    public void step(long now, float bodyBank, float vx, float ax, float ay, boolean still) {
        this.bank = bodyBank;
        float forceX = -ax * 0.8f - vx * 0.9f;
        float forceY = Math.max(40.0f, 85.0f - ay * 0.7f);
        float forceAngle = (float)Math.atan2(forceX, forceY);
        float target = 0.48f * (float)Math.tanh(forceAngle / 0.48f);
        if (this.last < 0L || still) {
            for (int i = 0; i < 3; ++i) {
                this.angle[i] = target;
                this.velocity[i] = 0.0f;
            }
            this.last = now;
            return;
        }
        float dt = Math.min(0.1f, Math.max(0.0f, (float)(now - this.last) / 1000.0f));
        this.last = now;
        int steps = Math.max(1, (int)Math.ceil(dt * 240.0f));
        float h = dt / (float)steps;
        for (int step = 0; step < steps; ++step) {
            for (int i = 0; i < 3; ++i) {
                float equilibrium = i == 0 ? target : this.angle[i - 1];
                float stiffness = 22 - i * 6;
                float damping = 5.8f - (float)i * 0.8f;
                int n = i;
                this.velocity[n] = this.velocity[n] + (stiffness * (equilibrium - this.angle[i]) - damping * this.velocity[i]) * h;
                int n2 = i;
                this.angle[n2] = this.angle[n2] + this.velocity[i] * h;
            }
        }
    }

    public float[] deform(float[] contour) {
        int steps = 168;
        float ds = 0.5f;
        float[] nx = new float[169];
        float[] ny = new float[169];
        float[] theta = new float[169];
        ny[0] = -22.0f;
        for (int i = 1; i <= 168; ++i) {
            float desired = this.direction((float)i * 0.5f);
            float limit = 0.007f;
            theta[i] = theta[i - 1] + limit * (float)Math.tanh((desired - theta[i - 1]) / limit);
            float a = (theta[i - 1] + theta[i]) * 0.5f;
            nx[i] = nx[i - 1] + 0.5f * (float)Math.sin(a);
            ny[i] = ny[i - 1] + 0.5f * (float)Math.cos(a);
        }
        float[] xy = (float[])contour.clone();
        for (int i = 0; i < xy.length; i += 2) {
            float x = xy[i];
            float y = xy[i + 1];
            if (y <= -22.0f) continue;
            float u = (y + 22.0f) / 0.5f;
            float extra = Math.max(0.0f, u - 168.0f) * 0.5f;
            int at = Math.min(167, (int)u);
            float p = Math.min(1.0f, u - (float)at);
            float cx = nx[at] + (nx[at + 1] - nx[at]) * p;
            float cy = ny[at] + (ny[at + 1] - ny[at]) * p;
            float a = theta[at] + (theta[at + 1] - theta[at]) * p;
            float tx = (float)Math.sin(a);
            float ty = (float)Math.cos(a);
            xy[i] = cx + ty * x + tx * extra;
            xy[i + 1] = cy - tx * x + ty * extra;
        }
        return xy;
    }

    private float direction(float distance) {
        float[] knot = new float[]{0.0f, 44.0f, 68.0f, 84.0f};
        float[] a = new float[]{0.0f, this.angle[0] - this.bank, this.angle[1] - this.bank, this.angle[2] - this.bank};
        int segment = distance < 44.0f ? 0 : (distance < 68.0f ? 1 : 2);
        float p = Math.min(1.0f, (distance - knot[segment]) / (knot[segment + 1] - knot[segment]));
        p = p * p * p * (p * (p * 6.0f - 15.0f) + 10.0f);
        return a[segment] + (a[segment + 1] - a[segment]) * p;
    }

    private static float ease(float p) {
        return p * p * (3.0f - 2.0f * p);
    }
}

