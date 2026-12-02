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

import dev.donut.client.config.CrystalAuraSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(value=EnvType.CLIENT)
public final class CrystalAuraFriendsScreen
extends class_437 {
    private final class_437 parent;
    private final CrystalAuraSettings settings;
    private final Runnable save;
    private String draft;

    public CrystalAuraFriendsScreen(class_437 parent, CrystalAuraSettings settings, Runnable save) {
        super((class_2561)class_2561.method_43470((String)"Combat friends"));
        this.parent = parent;
        this.settings = settings;
        this.save = save;
        this.draft = settings.friends;
    }

    protected void method_25426() {
        int w = Math.min(340, this.field_22789 - 32);
        int x = (this.field_22789 - w) / 2;
        int y = this.field_22790 / 2 - 15;
        class_342 field = (class_342)this.method_37063((class_364)new class_342(this.field_22793, x, y, w, 22, (class_2561)class_2561.method_43470((String)"Friend usernames")));
        field.method_1880(640);
        field.method_1852(this.draft);
        field.method_47404((class_2561)class_2561.method_43470((String)"Separate usernames with commas"));
        field.method_1863(value -> {
            this.draft = value;
        });
        this.method_48265((class_364)field);
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Apply friends"), button -> {
            this.settings.setFriends(this.draft);
            this.save.run();
            this.method_25419();
        }).method_46434(x, y + 34, (w - 8) / 2, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43470((String)"Cancel"), button -> this.method_25419()).method_46434(x + (w + 8) / 2, y + 34, (w - 8) / 2, 20).method_46431());
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
        graphics.method_25294(0, 0, this.field_22789, this.field_22790, -300935390);
        graphics.method_27534(this.field_22793, this.field_22785, this.field_22789 / 2, this.field_22790 / 2 - 60, -985606);
        graphics.method_25300(this.field_22793, "Scoreboard teammates are included automatically.", this.field_22789 / 2, this.field_22790 / 2 - 39, -4864040);
        super.method_25394(graphics, mouseX, mouseY, delta);
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public boolean method_25421() {
        return false;
    }
}

