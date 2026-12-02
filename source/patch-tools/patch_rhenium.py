from pathlib import Path
from PIL import Image
r=Path('/mnt/data/work/donut-client-4.0-Source'); b=r/'dev/donut/client'
def edit(f, pairs):
 p=b/f; s=p.read_text();
 for old,new in pairs:
  assert old in s,(f,old[:100]); s=s.replace(old,new)
 p.write_text(s)
# Preserve original package, mod id and resource namespace so existing resources/configs remain compatible.
edit('DonutClient.java', [('public static final String MOD_ID = "donut";', 'public static final String MOD_ID = "donut";\n    public static final String RELEASE_VERSION = "1.0.2";'), ('(String)"Donut"), button', '(String)"Rhenium"), button'), ('width - 66, height - 28, 58, 20','width - 82, height - 28, 74, 20')])
edit('gui/BaseFinderPanel.java',[('"DONUT / DISCOVERIES"','"RHENIUM / DISCOVERIES"')])
# Actual supplied image, with an icon crop for the header.
a=r/'assets/donut/textures/gui'; a.mkdir(parents=True,exist_ok=True)
im=Image.open('/mnt/data/image(20261202-141606).webp').convert('RGB'); im.save(a/'rhenium_logo.png'); im.crop((99,69,248,218)).save(a/'rhenium_icon.png')
(b/'gui/DonutLogo.java').write_text('''package dev.donut.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
final class DonutLogo {
    private static final class_2960 ICON = class_2960.method_60655("donut", "textures/gui/rhenium_icon.png");
    private static final class_2960 LOGO = class_2960.method_60655("donut", "textures/gui/rhenium_logo.png");
    private DonutLogo() {}

    // Same drawing entry point as the original rotating donut; now a static supplied image.
    static void draw(class_332 g, float x, float y, float size, double motionSpeed) {
        if (size <= 0.0f) return;
        int side = Math.max(1, Math.round(size));
        boolean small = size < 45.0f;
        int width = small ? 149 : 343;
        int height = small ? 149 : 334;
        int drawnHeight = Math.round(side * (float)height / width);
        // Same texture renderer already used by BaseFinderPanel; scale full source image.
        g.method_51448().pushMatrix();
        try {
            g.method_51448().translate(x, y + (size - drawnHeight) / 2.0f);
            g.method_51448().scale((float)side / width, (float)drawnHeight / height);
            g.method_25290(class_10799.field_56883, small ? ICON : LOGO, 0, 0, 0.0f, 0.0f,
                width, height, width, height);
        } finally {
            g.method_51448().popMatrix();
        }
    }
}
''')
# Existing workspace drawing helpers: center single-line labels in their row, preserve other text layout.
edit('gui/WorkspacePaint.java',[('    static void strong(class_332', '''    static int centerY(int y, int height) {
        return y + Math.round((height - 16.0f * fontScale) / 2.0f);
    }

    static void rowText(class_332 g, class_327 font, String value, int x, int y, int height, int color) {
        text(g, font, value, x, centerY(y, height), color);
    }

    static void strong(class_332''')])
p=b/'gui/DonutScreen.java'; s=p.read_text(); s=s.replace('"Donut Client"','"Rhenium Client"').replace('"DONUT"','"RHENIUM"').replace('"DONUT   /   YOUR WORKSPACE"','"RHENIUM   /   YOUR WORKSPACE"'); s=s.replace('UiPaint.round(g, 20, 21, 32, 32, 16, UiPaint.alpha(-3417002, 0.12));\n        ',''); s=s.replace('"MODULE CONTROL", 62,','"MODULE CONTROL  /  v1.0.2", 62,'); s=s.replace(' / 2, 30, current == i', ' / 2, WorkspacePaint.centerY(17, 42), current == i'); s=s.replace('"x", this.W - 40, 29,','"x", this.W - 44 + (22 - WorkspacePaint.width(this.field_22793, "x")) / 2, WorkspacePaint.centerY(24, 26),');
start=s.index('    private void drawCategories('); end=s.index('    private String categoryTitle()',start)
s=s[:start]+'''    private void drawCategories(class_332 g) {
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

'''+s[end:]
s=s.replace('"RHENIUM   /   YOUR WORKSPACE", 26, this.H - 25','"RHENIUM   /   YOUR WORKSPACE", 26, WorkspacePaint.centerY(this.H - 38, 38)').replace('this.W - 180, this.H - 25','this.W - 180, WorkspacePaint.centerY(this.H - 38, 38)'); s=s.replace('y + (h - this.s(16.0f)) / 2, -854792','WorkspacePaint.centerY(y, h), -854792'); s=s.replace('this.rowX, y + this.s(15.0f), -854792','this.rowX, WorkspacePaint.centerY(y, this.s(46.0f)), -854792'); s=s.replace('this.help(g, this.canUseFreecam() ? "Close this menu to fly. Disable to return."','this.controlHint(g, "Mine at player", "Hold left click", 0);\n        this.controlHint(g, "Keep sneaking", "Hold sneak when enabling", 0);\n        this.help(g, this.canUseFreecam() ? "Close this menu to fly. Disable to return."');p.write_text(s)
# Freecam: only vanilla player raycast and interaction manager; never detached camera target.
edit('freecam/FreecamController.java', [
 ('import net.minecraft.class_10185;', '''import net.minecraft.class_10185;
import net.minecraft.class_1268;
import net.minecraft.class_239;
import net.minecraft.class_3965;
import org.lwjgl.glfw.GLFW;'''),
 ('private static FreecamController instance;','private static FreecamController instance;\n    private boolean keepSneaking;\n    private boolean mining;'),
 ('this.field_54155 = class_10185.field_54098;', 'this.field_54155 = new class_10185(false, false, false, false, false, FreecamController.this.keepSneaking, false);'),
 ('new class_744(this){','new class_744(){'),
 ('this.savedInput = this.player.field_3913;','this.savedInput = this.player.field_3913;\n        this.keepSneaking = client.field_1690.field_1832.method_1434();'),
 ('if (this.active) {\n            this.suppressActions(class_310.method_1551());','if (this.active) {\n            this.stopMining(class_310.method_1551());\n            this.suppressActions(class_310.method_1551());'),
 ('this.active = false;\n        this.settings().enabled', 'this.active = false;\n        this.keepSneaking = false;\n        this.mining = false;\n        this.settings().enabled'),
 ('if (client.field_1755 != null || client.method_1493()) {\n            return;\n        }','if (client.field_1755 != null || client.method_1493() || !GLFW.glfwGetWindowAttrib(client.method_22683().method_4490(), GLFW.GLFW_FOCUSED).equals(1)) {\n            this.stopMining(client);\n            return;\n        }\n        this.mineFromPlayer(client);'),
 ('!GLFW.glfwGetWindowAttrib(client.method_22683().method_4490(), GLFW.GLFW_FOCUSED).equals(1)', 'GLFW.glfwGetWindowAttrib(client.method_22683().method_4490(), GLFW.GLFW_FOCUSED) != GLFW.GLFW_TRUE'),
 ('    public class_243 interpolatedPosition', '''    private void mineFromPlayer(class_310 client) {
        if (client.field_1761 == null || this.player.method_6115() ||
            GLFW.glfwGetMouseButton(client.method_22683().method_4490(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) {
            this.stopMining(client);
            return;
        }
        class_239 target = this.player.method_5745(this.player.method_55754(), 1.0f, false);
        if (!(target instanceof class_3965 hit) || hit.method_17783() != class_239.class_240.field_1332) {
            this.stopMining(client);
            return;
        }
        this.mining = true;
        if (client.field_1761.method_2902(hit.method_17777(), hit.method_17780())) {
            this.player.method_6104(class_1268.field_5808);
        }
    }

    private void stopMining(class_310 client) {
        if (this.mining && client.field_1761 != null && client.field_1724 == this.player && client.field_1687 == this.level) {
            client.field_1761.method_2925();
        }
        this.mining = false;
    }

    public class_243 interpolatedPosition''')])
edit('mixin/EntityRenderDispatcherMixin.java', [('if (entity.method_5829().method_1014(0.1).method_1006(camera) || entity.method_33571().method_1025(camera) < 0.42250000000000004) {','// Keep the real player visible from detached viewpoints, except when the camera is inside the body.\n        if (entity.method_5829().method_1006(camera)) {')])
# Shared existing friend list; explicit names never depend on the triggerbot teammate toggle.
edit('combat/AimAssistController.java',[('candidate != this.player && candidate.method_73183()', 'candidate != this.player && !this.config.crystalAura.isFriend(candidate.method_7334().name()) && candidate.method_73183()')])
edit('combat/TriggerbotController.java',[('(!settings.skipFriends || !player.method_5722((class_1297)other) && !this.config.crystalAura.isFriend(other.method_7334().name()))','!this.config.crystalAura.isFriend(other.method_7334().name()) && (!settings.skipFriends || !player.method_5722((class_1297)other))')])
# Conservative protection: pause automated explosive modules if a listed friend is nearby.
edit('config/CrystalAuraSettings.java',[('    public boolean isFriend(String playerName) {','''    public boolean friendNearby(net.minecraft.class_310 client) {
        if (client.field_1724 == null || client.field_1687 == null) return false;
        for (net.minecraft.class_1657 other : client.field_1687.method_18456()) {
            if (other != client.field_1724 && isFriend(other.method_7334().name()) &&
                client.field_1724.method_5858(other) <= 24.0 * 24.0) return true;
        }
        return false;
    }

    public boolean isFriend(String playerName) {''')])
edit('combat/CrystalAuraController.java',[('instance.config.crystalAura.enabled && CrystalAuraController.instance.manual.requestUse(client)','instance.config.crystalAura.enabled && !instance.config.crystalAura.friendNearby(client) && CrystalAuraController.instance.manual.requestUse(client)'), ('if (combatBusy) {','if (settings.friendNearby(client)) {\n            this.manual.reset();\n            return;\n        }\n        if (combatBusy) {')])
edit('combat/AnchorMacroController.java',[('if (!this.config.anchorMacro.enabled || this.totemBusy', 'if (!this.config.anchorMacro.enabled || this.config.crystalAura.friendNearby(client) || this.totemBusy'), ('if (this.pendingRestore || !this.config.anchorMacro.enabled','if (this.pendingRestore || this.config.crystalAura.friendNearby(client) || !this.config.anchorMacro.enabled')])
edit('gui/CrystalAuraFriendsScreen.java',[('"Combat friends"','"Rhenium friends"'), ('"Scoreboard teammates are included automatically."','"Combat modules avoid listed friends."')])
