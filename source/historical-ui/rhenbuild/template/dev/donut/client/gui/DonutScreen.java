package dev.donut.client.gui;
import net.minecraft.*;
import dev.donut.client.config.*;
public final class DonutScreen extends class_437 {
private int H, railW, tab; private boolean enabledOnly; private double contentProgress,scrollTarget,scroll;
private ClientConfig config; private Runnable save;
private DonutScreen(){super(null);}
private void surface(class_332 g,float x,float y,float w,float h,float corner,int color,float opacity){}
private float corner(float f){return f;} private void hit(String s,int x,int y,int w,int h,Runnable r){}
private boolean inside(int x,int y,int w,int h){return false;} private double animate(String s,double d){return d;}
private void switchTab(int t){} private void crystalIcon(class_332 g,int x,int y,int c){} private void flush(){}
    private void drawCategories(class_332 g) {
        // Leave an eight-pixel gap between the rail and footer divider.
        this.surface(g, 12.0f, 86.0f, this.railW, this.H - 132, this.corner(9.0f), UiPaint.alpha(this.config.clickGuiStyle.panelsColor, this.config.clickGuiStyle.panelsOpacity), 0.9f);
        WorkspacePaint.text(g, this.field_22793, "WORKSPACE", 26, 99, -8729100);
        int toolY = this.H - 110;
        int rowStep = Math.max(19, Math.min(43, (toolY - 128 - 10) / 7));
        int rowHeight = Math.min(38, rowStep - 2);
        String[] names = {"All modules", "Visual", "Blatant", "Combat", "Streaming", "Favorites", "Configs"};
        int[] tabs = {5, 0, 3, 7, 4, 1, 8};
        for (int i = 0; i < names.length; i++) {
            this.category(g, names[i], 128 + i * rowStep, rowHeight, tabs[i]);
        }
        if (this.tab != 8) {
            UiPaint.round(g, 29, toolY + 10, 6, 6, 3, this.enabledOnly ? -5185929 : -9939130);
            WorkspacePaint.rowText(g, this.field_22793, "Enabled only", 46, toolY, 26, this.enabledOnly ? -2493496 : -3881005);
            this.hit("enabledOnly", 24, toolY, this.railW - 24, 26, () -> {
                this.enabledOnly = !this.enabledOnly;
                this.contentProgress = 0.0;
                this.scrollTarget = 0.0;
                this.scroll = 0.0;
            });
        }
        this.railTools(g, toolY + 27);
    }

    private void railTools(class_332 g, int y) {
        int gap = 4;
        int w = (this.railW - 24 - 2 * gap) / 3;
        String[] names = {"Friends", "Debugging", "Updates"};
        Runnable[] actions = {
            () -> { this.flush(); this.field_22787.method_1507(new CrystalAuraFriendsScreen(this, this.config.crystalAura, this.save)); },
            () -> { this.flush(); this.field_22787.method_1507(new ReleaseToolsScreen(this, false)); },
            () -> { this.flush(); this.field_22787.method_1507(new ReleaseToolsScreen(this, true)); }
        };
        for (int i = 0; i < 3; i++) {
            int x = 24 + i * (w + gap);
            boolean hovered = this.inside(x, y, w, 23);
            int tint = hovered ? -1578254 : -3881005;
            this.surface(g, x, y, w, 23, 5, -14012874, hovered ? 0.95f : 0.55f);
            int cx = x + w / 2;
            int cy = y + 11;
            if (i == 0) {
                UiPaint.outline(g, cx - 3, cy - 7, 6, 6, 3, tint);
                UiPaint.outline(g, cx - 7, cy + 1, 14, 6, 3, tint);
            } else if (i == 1) {
                UiPaint.outline(g, cx - 4, cy - 5, 8, 11, 3, tint);
                for (int dy = -3; dy <= 3; dy += 3) {
                    UiPaint.line(g, cx - 7, cy + dy, cx - 4, cy + dy, tint);
                    UiPaint.line(g, cx + 4, cy + dy, cx + 7, cy + dy, tint);
                }
            } else {
                UiPaint.line(g, cx, cy - 7, cx, cy + 2, tint);
                UiPaint.line(g, cx - 4, cy - 2, cx, cy + 2, tint);
                UiPaint.line(g, cx, cy + 2, cx + 4, cy - 2, tint);
                UiPaint.line(g, cx - 6, cy + 6, cx + 6, cy + 6, tint);
            }
            if (hovered) {
                String label = names[i];
                WorkspacePaint.smallText(g, this.field_22793, label, 12 + (this.railW - WorkspacePaint.smallWidth(this.field_22793, label)) / 2, y + 24, tint);
            }
            this.hit("railTool" + i, x, y, w, 23, actions[i]);
        }
    }

    private void category(class_332 g, String label, int y, int height, int target) {
        boolean chosen = this.tab == target;
        double hover = this.animate("category" + target, chosen || this.inside(18, y, this.railW - 12, height) ? 1.0 : 0.0);
        UiPaint.round(g, 18, y, this.railW - 12, height, 8, UiPaint.alpha(-3417002, hover * 0.08));
        int center = y + height / 2;
        if (chosen) {
            UiPaint.round(g, 18, center - 8, 3, 16, 2, -3417002);
        }
        int tint = chosen ? UiPaint.alpha(this.config.accentColor, 1.0) : -8747892;
        if (target == 5) {
            UiPaint.outline(g, 32, center - 5, 11, 11, 3, tint);
        } else if (target == 0) {
            UiPaint.camera(g, 30, center - 9, tint);
        } else if (target == 3) {
            UiPaint.caution(g, 30, center - 9, tint);
        } else if (target == 7) {
            this.crystalIcon(g, 30, center - 9, tint);
        } else if (target == 1) {
            UiPaint.star(g, 31, center - 9, tint);
        } else if (target == 8) {
            UiPaint.line(g, 33, center - 9, 45, center - 9, tint);
            UiPaint.outline(g, 31, center - 6, 16, 14, 3, tint);
            UiPaint.line(g, 35, center - 1, 43, center - 1, tint);
            UiPaint.line(g, 35, center + 3, 41, center + 3, tint);
        } else {
            UiPaint.outline(g, 31, center - 6, 14, 12, 3, tint);
        }
        WorkspacePaint.rowText(g, this.field_22793, label, 54, y, height, chosen ? -1578254 : -3881005);
        this.hit("tab" + target, 18, y, this.railW - 12, height, () -> this.switchTab(target));
    }


}