/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package dev.donut.client.gui;

import dev.donut.client.config.BlockEspSettings;
import dev.donut.client.config.ClientConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class BlockEspSeedScreen
extends class_437 {
    private final class_437 parent;
    private final ClientConfig config;
    private final Runnable save;
    private class_342 field;
    private String draft;
    private String error = "";

    public BlockEspSeedScreen(class_437 parent, ClientConfig config, Runnable save) {
        super((class_2561)class_2561.method_43470((String)"BlockESP world seed"));
        this.parent = parent;
        this.config = config;
        this.save = save;
        this.draft = config.blockEsp.seed;
    }

    protected void method_25426() {
        int w = Math.min(330, this.field_22789 - 32);
        int x = (this.field_22789 - w) / 2;
        int y = this.field_22790 / 2 - 25;
        this.field = (class_342)this.method_37063((class_364)new class_342(this.field_22793, x, y, w, 22, (class_2561)class_2561.method_43470((String)"Numeric world seed")));
        this.field.method_1880(20);
        this.field.method_1852(this.draft);
        this.field.method_1863(value -> {
            this.draft = value;
        });
        this.method_48265((class_364)this.field);
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Apply seed"), button -> this.apply()).method_46434(x, y + 55, (w - 8) / 2, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Cancel"), button -> this.method_25419()).method_46434(x + (w + 8) / 2, y + 55, (w - 8) / 2, 20).method_46431());
    }

    private void apply() {
        try {
            long value = BlockEspSettings.parseSeed(this.draft);
            this.config.blockEsp.seed = Long.toString(value);
            this.save.run();
            this.method_25419();
        }
        catch (IllegalArgumentException failure) {
            this.error = failure.getMessage();
        }
    }

    public void method_25394(class_332 graphics, int mx, int my, float delta) {
        graphics.method_25294(0, 0, this.field_22789, this.field_22790, -300935390);
        graphics.method_27534(this.field_22793, this.field_22785, this.field_22789 / 2, this.field_22790 / 2 - 76, -985606);
        graphics.method_25300(this.field_22793, "Vanilla Java 1.21.11 - original generated ore positions", this.field_22789 / 2, this.field_22790 / 2 - 54, -4864040);
        graphics.method_25300(this.field_22793, this.field_22793.method_27523(this.error, this.field_22789 - 24), this.field_22789 / 2, this.field_22790 / 2 + 8, -31344);
        super.method_25394(graphics, mx, my, delta);
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }
}

