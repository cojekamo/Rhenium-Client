/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.gui;

import dev.donut.client.gui.SpectreMascotRig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class SpectreMascotArt {
    private static final int INK = -15986149;
    private static final int WHITE = -526086;
    private static final int BLUE = -8668209;
    private static final int GOLD = -1721230;
    private static final int GREEN = -9393514;
    private static final int RED = -2132863;
    private static final int PURPLE = -5600311;

    private SpectreMascotArt() {
    }

    public static void draw(SpectreMascotRig.Canvas c, String id, float time, float amount, boolean still) {
        boolean head;
        if (amount < 0.02f) {
            return;
        }
        float t = still ? 0.0f : time;
        float w = (float)Math.sin((double)t * 1.7) * amount;
        float v = (float)Math.sin((double)t * 2.5) * amount;
        float q = (1.0f + w) * 0.5f;
        boolean bl = head = id.equals("esp") || id.equals("pharaoh-headdress") || id.equals("donut-nofall");
        if (!head) {
            SpectreMascotRig.arm(c, 25.0f, 1.0f, 42.0f, 12.0f, amount);
        }
        float arc = (float)Math.sin((double)amount * Math.PI) * 10.0f;
        P p = new P(c, head ? 35.0f - 39.0f * amount : 18.0f + 25.0f * amount, head ? 14.0f - 49.0f * amount - arc : 20.0f - 12.0f * amount - arc, amount, 0.0f);
        switch (id) {
            case "aim-assist": {
                SpectreMascotArt.target(p, 0.0f, 0.0f, 15.0f);
                p.line(-2132863, 2.0f, -24.0f + q * 10.0f, -13.0f, 0.0f, 0.0f);
                SpectreMascotArt.arrow(p, -20.0f + q * 8.0f, -10.0f, -0.35f, -2132863);
                break;
            }
            case "anchor-macro": {
                SpectreMascotArt.cube(p, 0.0f, 4.0f, 16.0f, -5600311);
                p.rect(-6.0f, -3.0f, 12.0f, 10.0f, -15986149);
                p.circle(0.0f, -5.0f - q * 17.0f, 4.0f, -8668209);
                p.line(-8668209, 2.0f, -4.0f, 11.0f, 4.0f, 11.0f);
                break;
            }
            case "crystal-macro": {
                p.rect(-19.0f, 14.0f, 38.0f, 7.0f, -15986149);
                p.rect(-16.0f, 15.0f, 32.0f, 3.0f, -8668209);
                SpectreMascotArt.diamond(p, 0.0f, -5.0f + q * 15.0f, 9.0f, -5600311);
                break;
            }
            case "crystal-aura": {
                for (int i = 0; i < 3; ++i) {
                    float a = t * 0.8f + (float)i * 2.094f;
                    SpectreMascotArt.diamond(p, SpectreMascotArt.cos(a) * 18.0f, SpectreMascotArt.sin(a) * 18.0f, 6.0f, -5600311);
                }
                p.circle(0.0f, 0.0f, 3.0f, -8668209);
                break;
            }
            case "triggerbot": {
                p.rect(-10.0f, -18.0f, 20.0f, 37.0f, -15986149);
                p.rect(-7.0f, -15.0f, 14.0f, 28.0f, -5600311);
                p.circle(0.0f, -9.0f, 3.0f, (double)q > 0.75 ? -9393514 : -2132863);
                p.circle(0.0f, 6.0f + q, 5.0f, -15986149);
                p.line(-526086, 4.0f, 11.0f, 3.0f, 5.0f, 6.0f + q);
                break;
            }
            case "shield-breaker": {
                SpectreMascotArt.shield(p, -6.0f, 3.0f, -8668209);
                p.line(-15986149, 2.0f, -6.0f, -9.0f, -1.0f, -3.0f, -9.0f, 3.0f, -3.0f, 13.0f);
                SpectreMascotArt.axe(p, 13.0f - q * 6.0f, -12.0f + q * 5.0f, 0.3f);
                break;
            }
            case "mace": {
                P g = p.at(0.0f, -w * 4.0f, -0.3f + w * 0.18f);
                g.line(-1721230, 5.0f, 0.0f, 19.0f, 0.0f, -12.0f);
                g.rect(-12.0f, -25.0f, 24.0f, 18.0f, -15986149);
                g.rect(-9.0f, -22.0f, 18.0f, 12.0f, -8668209);
                g.line(-526086, 2.0f, -5.0f, -21.0f, -5.0f, -12.0f);
                break;
            }
            case "hovertotem": {
                SpectreMascotArt.totem(p, -5.0f, 0.0f, -1721230);
                SpectreMascotArt.arrow(p, 15.0f - q * 14.0f, -15.0f + q * 12.0f, 0.5f, -526086);
                break;
            }
            case "fastxp": {
                P g = p.at(-3.0f, -4.0f, -q * 0.8f);
                SpectreMascotArt.bottle(g, 0.0f, 0.0f, -9393514);
                for (int i = 0; i < 3; ++i) {
                    p.circle(15 + i * 3, 8.0f + (t * 12.0f + (float)(i * 6)) % 20.0f, 2.0f, -9393514);
                }
                break;
            }
            case "autoinvtotem": {
                p.rect(-17.0f, -14.0f, 31.0f, 35.0f, -15986149);
                p.rect(-14.0f, -11.0f, 25.0f, 28.0f, -8668209);
                p.rect(-10.0f, 6.0f, 17.0f, 9.0f, -15986149);
                SpectreMascotArt.totem(p, 8.0f, -8.0f - q * 17.0f, -1721230);
                break;
            }
            case "w-tap-recode": {
                SpectreMascotArt.key(p, -13.0f, -12.0f + q * 4.0f, 26.0f, -526086);
                p.line(-15986149, 2.0f, -7.0f, -6.0f + q * 4.0f, -4.0f, 4.0f + q * 4.0f, 0.0f, -1.0f + q * 4.0f, 4.0f, 4.0f + q * 4.0f, 7.0f, -6.0f + q * 4.0f);
                break;
            }
            case "crystal-optimizer": {
                SpectreMascotArt.diamond(p, -5.0f, -5.0f, 11.0f, -5600311);
                SpectreMascotArt.wrench(p, 9.0f, 7.0f, w * 0.28f);
                break;
            }
            case "spear-swap": {
                P g = p.at(0.0f, 0.0f, w * 0.3f);
                g.line(-1721230, 4.0f, 0.0f, 25.0f, 0.0f, -20.0f);
                g.poly(-8668209, -6.0f, -16.0f, 0.0f, -30.0f, 6.0f, -16.0f);
                g.line(-526086, 3.0f, -8.0f, 7.0f, 7.0f, 7.0f);
                break;
            }
            case "legit-auto-tool": {
                p.rect(-20.0f, 6.0f, 40.0f, 14.0f, -15986149);
                p.rect(-17.0f, 8.0f, 34.0f, 8.0f, -1721230);
                SpectreMascotArt.wrench(p, -11.0f, -2.0f - q * 8.0f, -0.3f);
                SpectreMascotArt.hammer(p, 11.0f, -3.0f + (1.0f - q) * 5.0f, 0.2f);
                break;
            }
            case "auto-clicker": {
                p.rect(-13.0f, -22.0f, 26.0f, 42.0f, -15986149);
                p.rect(-10.0f, -19.0f, 20.0f, 34.0f, -526086);
                p.line(-15986149, 2.0f, 0.0f, -18.0f, 0.0f, -2.0f);
                p.circle(-5.0f, -11.0f + v, 4.0f, -2132863);
                p.circle(5.0f, -11.0f - v, 4.0f, -8668209);
                p.line(-8668209, 2.0f, 0.0f, -22.0f, 0.0f, -29.0f, 8.0f, -32.0f);
                break;
            }
            case "auto-replenish": {
                SpectreMascotArt.crate(p, 0.0f, 9.0f);
                SpectreMascotArt.cube(p, -10.0f + q * 15.0f, -20.0f + q * 17.0f, 8.0f, -9393514);
                p.line(-1721230, 2.0f, -16.0f, 2.0f, -16.0f, 15.0f, 16.0f, 15.0f);
                break;
            }
            case "auto-reconnect": {
                SpectreMascotArt.plug(p, -19.0f + q * 10.0f, 0.0f, 1);
                SpectreMascotArt.plug(p, 19.0f - q * 10.0f, 0.0f, -1);
                p.line(-8668209, 2.0f, -30.0f, 0.0f, -22.0f, 0.0f);
                p.line(-8668209, 2.0f, 22.0f, 0.0f, 30.0f, 0.0f);
                break;
            }
            case "anti-vanish": {
                SpectreMascotArt.person(p, 0.0f, 5.0f, -8220252);
                SpectreMascotArt.lens(p, -12.0f + q * 24.0f, -2.0f, 11.0f, -9393514);
                p.line(-9393514, 2.0f, -17.0f, 20.0f, 17.0f, 20.0f);
                break;
            }
            case "player-detection": {
                p.rect(-10.0f, -15.0f, 20.0f, 32.0f, -15986149);
                p.rect(-7.0f, -12.0f, 14.0f, 26.0f, -9393514);
                p.line(-15986149, 3.0f, -6.0f, -16.0f, -6.0f, -29.0f);
                for (int i = 0; i < 3; ++i) {
                    p.line(-526086, 2.0f, -4 + i * 4, 9.0f, -4 + i * 4, 4.0f - (float)(i * 3) * q);
                }
                break;
            }
            case "auto-relog": {
                p.rect(-16.0f, -23.0f, 32.0f, 44.0f, -15986149);
                p.rect(-12.0f, -20.0f, 24.0f, 37.0f, -8668209);
                P g = p.at(0.0f, 0.0f, w * 0.8f);
                g.line(-526086, 3.0f, 0.0f, -17.0f, 0.0f, 15.0f);
                g.line(-1721230, 2.0f, 0.0f, 0.0f, 14.0f, 0.0f);
                SpectreMascotArt.person(p, -5.0f + q * 10.0f, 9.0f, -9393514);
                break;
            }
            case "anti-trap": {
                SpectreMascotArt.ring(p, -9.0f, 3.0f, 8.0f, -8668209);
                SpectreMascotArt.ring(p, 8.0f, 3.0f, 8.0f, -8668209);
                p.line(-1721230, 4.0f, -12.0f, -18.0f, 0.0f, -4.0f, 12.0f, -18.0f);
                p.line(-2132863, 4.0f, -13.0f, -18.0f, -18.0f, -29.0f);
                p.line(-2132863, 4.0f, 13.0f, -18.0f, 18.0f, -29.0f + q * 5.0f);
                break;
            }
            case "air-stuck": {
                p.poly(-8668209, -15.0f, -24.0f, 15.0f, -24.0f, 23.0f, 0.0f, 13.0f, 23.0f, -13.0f, 23.0f, -23.0f, 0.0f);
                SpectreMascotArt.person(p, 0.0f, 0.0f, -526086);
                p.line(-526086, 2.0f, -16.0f, -13.0f, -7.0f, -18.0f);
                p.line(-526086, 2.0f, 8.0f, 10.0f, 15.0f, 5.0f);
                break;
            }
            case "spawner-protect": {
                SpectreMascotArt.cage(p, 0.0f, 0.0f);
                SpectreMascotArt.lock(p, 8.0f, 10.0f + q * 2.0f);
                break;
            }
            case "staff-list": {
                SpectreMascotArt.card(p, 0.0f, 1.0f, 18.0f, 24.0f, -1721230);
                SpectreMascotArt.star(p, 0.0f, -10.0f, 7.0f, -526086);
                for (int i = 0; i < 3; ++i) {
                    p.line(-15986149, 2.0f, -9.0f, 3 + i * 6, 6.0f + q * 3.0f, 3 + i * 6);
                }
                break;
            }
            case "player-bypass": {
                p.line(-8668209, 3.0f, -17.0f, -24.0f, -17.0f, 23.0f);
                p.line(-8668209, 3.0f, 17.0f, -24.0f, 17.0f, 23.0f);
                p.line(-1721230, 3.0f, -17.0f, -13.0f, 17.0f, -13.0f);
                SpectreMascotArt.card(p, -15.0f + q * 30.0f, 4.0f, 9.0f, 14.0f, -526086);
                SpectreMascotArt.person(p, -15.0f + q * 30.0f, 2.0f, -9393514);
                break;
            }
            case "netherite-finder": {
                p.line(-1721230, 4.0f, 8.0f, -19.0f, -6.0f, 12.0f);
                P g = p.at(-9.0f + w * 12.0f, 17.0f, 0.0f);
                SpectreMascotArt.ring(g, 0.0f, 0.0f, 14.0f, -5600311);
                g.line(-5600311, 3.0f, 0.0f, -13.0f, 0.0f, -22.0f);
                p.rect(1.0f, -24.0f, 15.0f, 10.0f, -15986149);
                p.circle(8.0f, -19.0f, 3.0f, -9393514);
                break;
            }
            case "render-distance-toggle": {
                P g = p.at(0.0f, 0.0f, -0.4f);
                g.rect(-22.0f, -8.0f, 21.0f + q * 15.0f, 16.0f, -15986149);
                g.rect(-18.0f, -5.0f, 17.0f + q * 15.0f, 10.0f, -1721230);
                g.rect(2.0f + q * 15.0f, -10.0f, 8.0f, 20.0f, -8668209);
                g.circle(7.0f + q * 15.0f, 0.0f, 6.0f, -526086);
                break;
            }
            case "home-meta": {
                p.line(-1721230, 4.0f, -10.0f, 4.0f, 13.0f, 4.0f);
                SpectreMascotArt.ring(p, -15.0f, 4.0f, 8.0f, -1721230);
                p.line(-1721230, 4.0f, 7.0f, 4.0f, 7.0f, 12.0f, 13.0f, 12.0f, 13.0f, 4.0f);
                SpectreMascotArt.house(p, 3.0f, -13.0f + w * 2.0f);
                break;
            }
            case "trident-util": {
                SpectreMascotArt.trident(p, -6.0f, 0.0f, -1721230);
                p.line(-8668209, 3.0f, -17.0f, -7.0f, 14.0f, 7.0f, -8.0f, 19.0f);
                p.circle(13.0f, 6.0f + w * 2.0f, 4.0f, -8668209);
                break;
            }
            case "quantum": {
                SpectreMascotArt.diamond(p, -7.0f - q * 6.0f, 0.0f, 13.0f, -5600311);
                SpectreMascotArt.diamond(p, 7.0f + q * 6.0f, 0.0f, 13.0f, -8668209);
                p.line(-526086, 1.0f, -3.0f, 0.0f, 3.0f, 0.0f);
                break;
            }
            case "render-util": {
                SpectreMascotArt.cube(p, 0.0f, 4.0f, 14.0f, -9393514);
                p.line(-15986149, 4.0f, -21.0f, -17.0f, 21.0f, -17.0f);
                p.line(-8668209, 3.0f, -18.0f, -18.0f, -18.0f, 7.0f);
                p.line(-8668209, 3.0f, 17.0f - q * 6.0f, -18.0f, 17.0f - q * 6.0f, 7.0f);
                break;
            }
            case "donut-nofall": {
                P g = p.at(0.0f, -34.0f, 0.0f);
                g.poly(-15986149, -40.0f, 9.0f, -25.0f, -10.0f, 0.0f, -18.0f, 25.0f, -10.0f, 40.0f, 9.0f);
                g.poly(-2132863, -35.0f, 6.0f, -22.0f, -7.0f, 0.0f, -14.0f, 22.0f, -7.0f, 35.0f, 6.0f);
                g.line(-526086, 2.0f, -34.0f, 7.0f, -15.0f, 43.0f);
                g.line(-526086, 2.0f, 34.0f, 7.0f, 15.0f, 43.0f);
                g.line(-526086, 2.0f, 0.0f, -14.0f, 0.0f, 8.0f);
                break;
            }
            case "amethyst-bypass": {
                SpectreMascotArt.diamond(p, -7.0f, 7.0f, 16.0f, -5600311);
                SpectreMascotArt.hammer(p, 9.0f, -12.0f + q * 6.0f, -0.4f);
                p.circle(-18.0f, -5.0f + q * 5.0f, 2.0f, -5600311);
                break;
            }
            case "spam": {
                P g = p.at(-6.0f, 0.0f, -0.2f);
                g.poly(-15986149, -10.0f, -8.0f, 10.0f, -18.0f, 10.0f, 18.0f, -10.0f, 8.0f);
                g.poly(-1721230, -6.0f, -5.0f, 6.0f, -12.0f, 6.0f, 12.0f, -6.0f, 5.0f);
                g.line(-15986149, 5.0f, -5.0f, 8.0f, -5.0f, 21.0f);
                for (int i = 0; i < 3; ++i) {
                    p.arc(14 + i * 6, 0.0f, 5 + i * 3, -0.8f, 0.8f, -8668209, 1.0f + q);
                }
                break;
            }
            case "coord-snapper": {
                SpectreMascotArt.card(p, 0.0f, 0.0f, 16.0f, 24.0f, -8668209);
                p.rect(-12.0f, -16.0f, 24.0f, 24.0f, -15986149);
                SpectreMascotArt.grid(p, -10.0f, -14.0f, 20.0f, 20.0f, 4, -8668209);
                p.circle(-5.0f + q * 10.0f, -5.0f, 3.0f, -2132863);
                p.line(-526086, 2.0f, -5.0f, 13.0f, 5.0f, 13.0f);
                break;
            }
            case "chat-macro": {
                SpectreMascotArt.keyboard(p, -1.0f, 13.0f, 3);
                SpectreMascotArt.bubble(p, 0.0f, -15.0f + q * 3.0f, -8668209);
                p.line(-15986149, 2.0f, -6.0f, -17.0f, 6.0f, -17.0f);
                break;
            }
            case "name-protect": {
                SpectreMascotArt.card(p, 0.0f, 5.0f, 19.0f, 15.0f, -526086);
                p.line(-8668209, 2.0f, -10.0f, 9.0f, 10.0f, 9.0f);
                SpectreMascotArt.mask(p, w * 5.0f, -5.0f, -5600311);
                break;
            }
            case "no-inv-leak": {
                p.rect(-18.0f, -18.0f, 36.0f, 36.0f, -15986149);
                p.rect(-14.0f, -14.0f, 28.0f, 28.0f, -8668209);
                p.line(-526086, 2.0f, -12.0f, -3.0f, 12.0f, -3.0f);
                p.circle(-12.0f + q * 24.0f, -3.0f, 2.0f, -1721230);
                SpectreMascotArt.lock(p, 0.0f, 10.0f);
                break;
            }
            case "fake-stats": {
                SpectreMascotArt.card(p, 9.0f, -8.0f, 12.0f, 16.0f, -8668209);
                for (int i = 0; i < 3; ++i) {
                    p.line(-15986149, 2.0f, 2.0f, -15 + i * 6, 10.0f + q * 5.0f, -15 + i * 6);
                }
                p.poly(-2132863, -20.0f, -19.0f, -14.0f, -2.0f, -8.0f, -19.0f);
                p.circle(-14.0f, 5.0f + w * 2.0f, 10.0f, -1721230);
                SpectreMascotArt.star(p, -14.0f, 5.0f + w * 2.0f, 5.0f, -526086);
                break;
            }
            case "weather-notifier": {
                SpectreMascotArt.cloud(p, 0.0f, -23.0f);
                for (int i = 0; i < 3; ++i) {
                    p.line(-8668209, 1.0f, -12 + i * 12, -16.0f + (t * 6.0f + (float)(i * 3)) % 9.0f, -14 + i * 12, -12.0f + (t * 6.0f + (float)(i * 3)) % 9.0f);
                }
                p.poly(-15986149, -23.0f, -2.0f, -12.0f, -15.0f, 0.0f, -20.0f, 12.0f, -15.0f, 23.0f, -2.0f);
                p.poly(-5600311, -19.0f, -4.0f, -10.0f, -12.0f, 0.0f, -16.0f, 10.0f, -12.0f, 19.0f, -4.0f);
                p.line(-1721230, 3.0f, 0.0f, -3.0f, 0.0f, 23.0f, 6.0f, 23.0f);
                break;
            }
            case "auto-walk": {
                SpectreMascotArt.shoe(p, -11.0f, 12.0f - w * 3.0f, -1721230);
                SpectreMascotArt.shoe(p, 11.0f, 12.0f + w * 3.0f, -1721230);
                SpectreMascotArt.map(p, 0.0f, -15.0f, 10.0f);
                break;
            }
            case "auto-jump": {
                p.line(-1721230, 4.0f, 0.0f, -25.0f, 0.0f, 19.0f - w * 5.0f);
                p.line(-8668209, 3.0f, -11.0f, -20.0f, 11.0f, -20.0f);
                SpectreMascotArt.spring(p, 0.0f, 7.0f, 10.0f, 12.0f + w * 4.0f);
                p.line(-526086, 3.0f, -8.0f, 22.0f, 8.0f, 22.0f);
                break;
            }
            case "click-tp": {
                SpectreMascotArt.ring(p, 5.0f, 0.0f, 20.0f, -5600311);
                p.circle(5.0f, 0.0f, 13.0f, -13949380);
                p.line(-1721230, 3.0f, -23.0f, 15.0f, -3.0f, -3.0f);
                SpectreMascotArt.star(p, -3.0f, -3.0f, 5.0f + q * 2.0f, -8668209);
                break;
            }
            case "boat-fly": {
                P g = p.at(0.0f, w * 4.0f, w * 0.1f);
                SpectreMascotArt.boat(g, 0.0f, 7.0f);
                g.poly(-526086, -9.0f, 3.0f, -26.0f, -12.0f, -10.0f, -6.0f);
                g.poly(-526086, 9.0f, 3.0f, 26.0f, -12.0f, 10.0f, -6.0f);
                break;
            }
            case "boat-noclip": {
                SpectreMascotArt.bottle(p, 0.0f, 0.0f, -11370866);
                P g = p.at(w * 5.0f, 7.0f, 0.0f);
                SpectreMascotArt.boat(g, 0.0f, 0.0f);
                p.line(-526086, 1.0f, -15.0f, -13.0f, -15.0f, 12.0f);
                break;
            }
            case "elytra-fly": {
                P g = p.at(0.0f, 0.0f, 0.0f);
                g.poly(-15986149, -2.0f, -20.0f, -25.0f + q * 5.0f, -13.0f, -23.0f, 24.0f, -3.0f, 8.0f);
                g.poly(-5600311, -5.0f, -17.0f, -21.0f + q * 5.0f, -11.0f, -20.0f, 17.0f, -6.0f, 6.0f);
                g.poly(-15986149, 2.0f, -20.0f, 25.0f - q * 5.0f, -13.0f, 23.0f, 24.0f, 3.0f, 8.0f);
                g.poly(-5600311, 5.0f, -17.0f, 21.0f - q * 5.0f, -11.0f, 20.0f, 17.0f, 6.0f, 6.0f);
                break;
            }
            case "elytra-swap": {
                p.line(-1721230, 2.0f, 0.0f, -25.0f, 0.0f, -19.0f, -20.0f, -2.0f, 20.0f, -2.0f, 0.0f, -19.0f);
                p.poly(-5600311, -17.0f, 0.0f, 0.0f, 6.0f, -8.0f, 23.0f);
                p.poly(-8668209, 17.0f, 0.0f, 0.0f, 6.0f, 8.0f, 23.0f - q * 5.0f);
                break;
            }
            case "entity-control": {
                SpectreMascotArt.ring(p, 0.0f, 0.0f, 14.0f, -1721230);
                p.line(-15986149, 3.0f, -13.0f, 0.0f, -21.0f, -18.0f - w * 4.0f);
                p.line(-15986149, 3.0f, 13.0f, 0.0f, 21.0f, -18.0f + w * 4.0f);
                p.line(-526086, 3.0f, -22.0f, -17.0f - w * 4.0f, -15.0f, -19.0f - w * 4.0f);
                p.line(-526086, 3.0f, 22.0f, -17.0f + w * 4.0f, 15.0f, -19.0f + w * 4.0f);
                break;
            }
            case "entity-speed": {
                p.line(-1721230, 3.0f, -16.0f, 21.0f, -5.0f, -22.0f);
                p.line(-526086, 1.0f, -5.0f, -22.0f, 15.0f, -5.0f + w * 5.0f);
                p.poly(-2132863, 10.0f, -3.0f + w * 5.0f, 19.0f, -3.0f + w * 5.0f, 14.0f, 12.0f + w * 5.0f);
                p.line(-9393514, 2.0f, 13.0f, -4.0f + w * 5.0f, 13.0f, -11.0f + w * 5.0f, 18.0f, -7.0f + w * 5.0f);
                break;
            }
            case "jesus": {
                P g = p.at(0.0f, w * 2.0f, w * 0.07f);
                g.poly(-15986149, -24.0f, 0.0f, -15.0f, -7.0f, 18.0f, -7.0f, 27.0f, 0.0f, 18.0f, 7.0f, -15.0f, 7.0f);
                g.poly(-8668209, -20.0f, 0.0f, -13.0f, -4.0f, 16.0f, -4.0f, 22.0f, 0.0f, 16.0f, 4.0f, -13.0f, 4.0f);
                g.line(-526086, 2.0f, -15.0f, 0.0f, 14.0f, 0.0f);
                p.arc(0.0f, 17.0f, 20.0f, 0.1f, 3.0f, -8668209, 2.0f);
                break;
            }
            case "sneak": {
                SpectreMascotArt.shoe(p, -12.0f, 12.0f - Math.max(0.0f, w) * 4.0f, -5600311);
                SpectreMascotArt.shoe(p, 12.0f, 12.0f - Math.max(0.0f, -w) * 4.0f, -5600311);
                p.line(-526086, 1.0f, -20.0f, -6.0f, -13.0f, -6.0f);
                p.line(-526086, 1.0f, 13.0f, -6.0f, 20.0f, -6.0f);
                break;
            }
            case "spider": {
                SpectreMascotArt.ring(p, -13.0f, -5.0f - w * 8.0f, 10.0f, -2132863);
                SpectreMascotArt.ring(p, 13.0f, -5.0f + w * 8.0f, 10.0f, -8668209);
                p.line(-526086, 3.0f, -13.0f, 5.0f - w * 8.0f, -13.0f, 22.0f);
                p.line(-526086, 3.0f, 13.0f, 5.0f + w * 8.0f, 13.0f, 22.0f);
                break;
            }
            case "sprint": {
                p.line(-2132863, 6.0f, -15.0f, 22.0f, -6.0f, -7.0f - w * 5.0f);
                SpectreMascotArt.watch(p, 10.0f, -9.0f, 11.0f, t * 5.0f);
                p.line(-526086, 2.0f, -18.0f, 19.0f, -13.0f, 19.0f);
                break;
            }
            case "no-jump-delay": {
                SpectreMascotArt.spring(p, 0.0f, 0.0f, 17.0f, 16.0f + v * 5.0f);
                p.line(-526086, 3.0f, -15.0f, 22.0f, 15.0f, 22.0f);
                p.circle(0.0f, -22.0f - v * 5.0f, 4.0f, -8668209);
                break;
            }
            case "trident-boost": {
                SpectreMascotArt.trident(p, 0.0f, -5.0f, -8668209);
                p.poly(-1721230, -6.0f, 20.0f, 0.0f, 28.0f + q * 10.0f, 6.0f, 20.0f);
                p.poly(-2132863, -3.0f, 20.0f, 0.0f, 26.0f + q * 6.0f, 3.0f, 20.0f);
                break;
            }
            case "slow-swing": {
                p.line(-526086, 2.0f, 0.0f, -24.0f, w * 17.0f, 14.0f);
                p.circle(w * 17.0f, 14.0f, 9.0f, -1721230);
                p.line(-8668209, 3.0f, -17.0f, -25.0f, 17.0f, -25.0f);
                break;
            }
            case "swing-animation": {
                float a = t * 0.9f;
                P g = p.at(10.0f, 0.0f, 0.0f);
                g.line(-15986149, 6.0f, -8.0f, 14.0f, SpectreMascotArt.sin(a) * 18.0f, -10.0f + SpectreMascotArt.sin(a * 2.0f) * 9.0f);
                g.line(-8668209, 3.0f, -8.0f, 14.0f, SpectreMascotArt.sin(a) * 18.0f, -10.0f + SpectreMascotArt.sin(a * 2.0f) * 9.0f);
                g.circle(-8.0f, 14.0f, 4.0f, -1721230);
                break;
            }
            case "hand-pose": {
                p.rect(-12.0f, -2.0f, 24.0f, 23.0f, -15986149);
                p.rect(-9.0f, 1.0f, 18.0f, 17.0f, -526086);
                for (int i = 0; i < 4; ++i) {
                    p.line(-15986149, 6.0f, -7 + i * 5, 0.0f, -7 + i * 5, -13.0f - q * (float)(i + 1));
                    p.line(-526086, 3.0f, -7 + i * 5, 0.0f, -7 + i * 5, -13.0f - q * (float)(i + 1));
                }
                p.line(-15986149, 6.0f, -9.0f, 5.0f, -16.0f, 1.0f - q * 5.0f);
                p.line(-526086, 3.0f, -9.0f, 5.0f, -16.0f, 1.0f - q * 5.0f);
                break;
            }
            case "hand-aura": {
                p.rect(-11.0f, -13.0f, 22.0f, 28.0f, -5600311);
                for (int i = 0; i < 3; ++i) {
                    p.line(-1721230, 2.0f, -7 + i * 7, -18.0f, -7 + i * 7, -8.0f);
                }
                P g = p.at(0.0f, 0.0f, w * 0.3f);
                SpectreMascotArt.ring(g, 0.0f, 0.0f, 21.0f, -8668209);
                break;
            }
            case "skin-change": {
                SpectreMascotArt.mask(p, -8.0f - w * 3.0f, -7.0f, -526086);
                SpectreMascotArt.mask(p, 10.0f + w * 3.0f, 9.0f, -5600311);
                break;
            }
            case "spawner-notifier": {
                SpectreMascotArt.cage(p, 0.0f, 5.0f);
                SpectreMascotArt.bell(p, 0.0f, -19.0f, w * 0.25f);
                break;
            }
            case "chunk-scanner": {
                SpectreMascotArt.card(p, 0.0f, 0.0f, 20.0f, 23.0f, -9393514);
                SpectreMascotArt.grid(p, -16.0f, -17.0f, 32.0f, 32.0f, 4, -15986149);
                p.line(-526086, 2.0f, -15.0f, -15.0f + q * 30.0f, 15.0f, -15.0f + q * 30.0f);
                break;
            }
            case "prime-chunk-finder": {
                SpectreMascotArt.watch(p, 0.0f, 4.0f, 18.0f, t * 0.7f);
                SpectreMascotArt.diamond(p, 0.0f, -20.0f, 7.0f, -5600311);
                p.line(-5600311, 2.0f, 0.0f, -14.0f, 0.0f, -7.0f);
                break;
            }
            case "block-entity-debug": {
                SpectreMascotArt.cube(p, -4.0f, -6.0f, 15.0f, -9393514);
                SpectreMascotArt.ring(p, 6.0f, 9.0f, 6.0f, -526086);
                p.line(-15986149, 3.0f, 6.0f, 15.0f, 15.0f, 21.0f, 24.0f, 12.0f, 19.0f, -11.0f);
                p.circle(18.0f, -12.0f + w * 2.0f, 4.0f, -2132863);
                break;
            }
            case "light-debug": {
                SpectreMascotArt.bulb(p, -9.0f, -9.0f);
                SpectreMascotArt.card(p, 12.0f, 9.0f, 10.0f, 13.0f, -8668209);
                p.line(-15986149, 2.0f, 5.0f, 13.0f, 13.0f - w * 4.0f, 4.0f);
                break;
            }
            case "fullbright": {
                P g = p.at(0.0f, 0.0f, w * 0.2f);
                g.rect(-9.0f, -12.0f, 18.0f, 31.0f, -15986149);
                g.rect(-6.0f, -9.0f, 12.0f, 24.0f, -1721230);
                g.rect(-12.0f, -15.0f, 24.0f, 8.0f, -8668209);
                g.poly(1442834339, -10.0f, -15.0f, -23.0f, -36.0f, 23.0f, -36.0f, 10.0f, -15.0f);
                break;
            }
            case "esp": {
                p.rect(-36.0f, -7.0f, 72.0f, 14.0f, -15986149);
                p.rect(-32.0f, -4.0f, 64.0f, 8.0f, -13544857);
                SpectreMascotArt.person(p, 5.0f + w * 8.0f, 0.0f, -9393514);
                SpectreMascotArt.target(p, 5.0f + w * 8.0f, 0.0f, 9.0f);
                break;
            }
            case "glow-esp": {
                SpectreMascotArt.person(p, 0.0f, 0.0f, -526086);
                p.rect(-15.0f, -25.0f, 30.0f, 50.0f, -8668209);
                p.rect(-12.0f, -22.0f, 24.0f, 44.0f, -15986149);
                SpectreMascotArt.person(p, 0.0f, 0.0f, -526086);
                p.circle(-14.0f, -24.0f + q * 48.0f, 3.0f, -9393514);
                break;
            }
            case "nametags": {
                p.rect(-18.0f, -10.0f, 36.0f, 29.0f, -15986149);
                p.rect(-15.0f, -7.0f, 30.0f, 22.0f, -8668209);
                p.rect(-10.0f, -24.0f, 20.0f, 17.0f + q * 9.0f, -526086);
                p.line(-15986149, 2.0f, -6.0f, -17.0f, 6.0f, -17.0f);
                p.line(-15986149, 2.0f, -6.0f, -12.0f, 3.0f, -12.0f);
                break;
            }
            case "spawner-nametags": {
                SpectreMascotArt.cage(p, 0.0f, 9.0f);
                p.line(-1721230, 2.0f, -12.0f, -24.0f, -12.0f, 0.0f);
                p.poly(-526086, -12.0f, -24.0f, 18.0f, -24.0f, 14.0f, -13.0f, -12.0f, -13.0f);
                p.line(-15986149, 2.0f, -8.0f, -19.0f, 8.0f + q * 5.0f, -19.0f);
                break;
            }
            case "block-esp": {
                P g = p.at(0.0f, 0.0f, w * 0.12f);
                SpectreMascotArt.cube(g, 0.0f, 2.0f, 14.0f, -8668209);
                g.line(-9393514, 2.0f, -23.0f, -20.0f, 23.0f, -20.0f, 23.0f, 22.0f, -23.0f, 22.0f, -23.0f, -20.0f);
                break;
            }
            case "block-overlay": {
                SpectreMascotArt.cube(p, -3.0f, 3.0f, 16.0f, -1721230);
                p.rect(-23.0f + q * 10.0f, -21.0f, 33.0f, 35.0f, -2005156913);
                p.line(-526086, 1.0f, -17.0f + q * 10.0f, -15.0f, 4.0f + q * 10.0f, 7.0f);
                break;
            }
            case "storage-esp": {
                p.rect(-21.0f, 0.0f, 42.0f, 24.0f, -15986149);
                p.rect(-17.0f, 3.0f, 34.0f, 17.0f, -1721230);
                p.line(-15986149, 2.0f, -9.0f, 3.0f, -9.0f, 20.0f, 9.0f, 20.0f, 9.0f, 3.0f);
                P g = p.at(0.0f, -2.0f, -q * 0.45f);
                g.rect(-22.0f, -10.0f, 44.0f, 11.0f, -15986149);
                g.rect(-18.0f, -7.0f, 36.0f, 5.0f, -1721230);
                p.rect(-3.0f, 4.0f, 6.0f, 8.0f, -8668209);
                break;
            }
            case "freelook": {
                p.line(-15986149, 13.0f, -6.0f, 20.0f, -6.0f, -17.0f, 15.0f, -17.0f);
                p.line(-9393514, 8.0f, -6.0f, 20.0f, -6.0f, -17.0f, 15.0f, -17.0f);
                p.circle(16.0f, -17.0f + w * 3.0f, 9.0f, -15986149);
                p.circle(16.0f, -17.0f + w * 3.0f, 6.0f, -8668209);
                break;
            }
            case "hole-esp": {
                SpectreMascotArt.ring(p, 0.0f, 14.0f, 22.0f, -15986149);
                p.line(-1721230, 3.0f, -7.0f, -20.0f + q * 9.0f, -7.0f, 18.0f);
                p.line(-1721230, 3.0f, 7.0f, -20.0f + q * 9.0f, 7.0f, 18.0f);
                for (int i = 0; i < 5; ++i) {
                    p.line(-1721230, 2.0f, -7.0f, (float)(-17 + i * 7) + q * 4.0f, 7.0f, (float)(-17 + i * 7) + q * 4.0f);
                }
                break;
            }
            case "pearl-trajectory": {
                p.line(-1721230, 4.0f, -12.0f, -17.0f, 0.0f, -3.0f, 12.0f, -17.0f);
                p.line(-1721230, 4.0f, 0.0f, -3.0f, 0.0f, 21.0f);
                p.line(-15986149, 2.0f, -12.0f, -17.0f, 0.0f, -14.0f - q * 8.0f, 12.0f, -17.0f);
                p.circle(0.0f, -14.0f - q * 8.0f, 6.0f, -9393514);
                SpectreMascotArt.dottedArc(p, 8.0f, -26.0f, 20.0f, -8668209);
                break;
            }
            case "trajectories": {
                p.arc(2.0f, 0.0f, 23.0f, -1.3f, 1.3f, -1721230, 3.0f);
                p.line(-526086, 1.0f, 8.0f, -22.0f, -10.0f - q * 5.0f, 0.0f, 8.0f, 22.0f);
                SpectreMascotArt.arrow(p, -10.0f - q * 5.0f, 0.0f, 0.0f, -8668209);
                SpectreMascotArt.dottedArc(p, 17.0f, -12.0f, 18.0f, -8668209);
                break;
            }
            case "item-esp": {
                p.arc(0.0f, 0.0f, 14.0f, 0.0f, 3.14f, -2132863, 7.0f);
                p.rect(-18.0f, -20.0f, 8.0f, 22.0f, -2132863);
                p.rect(10.0f, -20.0f, 8.0f, 22.0f, -2132863);
                p.rect(-18.0f, -20.0f, 8.0f, 7.0f, -526086);
                p.rect(10.0f, -20.0f, 8.0f, 7.0f, -526086);
                SpectreMascotArt.diamond(p, 0.0f, -26.0f + q * 11.0f, 5.0f, -1721230);
                break;
            }
            case "xray": {
                SpectreMascotArt.card(p, 0.0f, 0.0f, 18.0f, 25.0f, -8668209);
                p.rect(-13.0f, -20.0f, 26.0f, 39.0f, -15986149);
                p.line(-526086, 5.0f, -7.0f + w * 3.0f, -10.0f, 7.0f + w * 3.0f, 10.0f);
                for (int i = 0; i < 2; ++i) {
                    p.circle(-8.0f + w * 3.0f + (float)(i * 4), -12 + i * 2, 3.0f, -526086);
                    p.circle(5.0f + w * 3.0f + (float)(i * 4), 9 + i * 2, 3.0f, -526086);
                }
                break;
            }
            case "no-render": {
                SpectreMascotArt.card(p, 0.0f, 0.0f, 22.0f, 22.0f, -8668209);
                SpectreMascotArt.cube(p, -4.0f, 0.0f, 11.0f, -526086);
                P g = p.at(-15.0f + q * 30.0f, 0.0f, 0.3f);
                g.rect(-7.0f, -10.0f, 14.0f, 20.0f, -2132863);
                g.rect(-7.0f, -10.0f, 14.0f, 7.0f, -526086);
                break;
            }
            case "custom-fov": {
                SpectreMascotArt.ring(p, 0.0f, 0.0f, 23.0f, -15986149);
                SpectreMascotArt.ring(p, 0.0f, 0.0f, 18.0f, -8668209);
                for (int i = 0; i < 6; ++i) {
                    float a = (float)i * 1.047f + q;
                    p.line(-526086, 2.0f, SpectreMascotArt.cos(a) * 7.0f, SpectreMascotArt.sin(a) * 7.0f, SpectreMascotArt.cos(a + 0.4f) * 16.0f, SpectreMascotArt.sin(a + 0.4f) * 16.0f);
                }
                break;
            }
            case "zoom": {
                SpectreMascotArt.lens(p, w * 7.0f, w * 3.0f, 17.0f, -8668209);
                p.line(-1721230, 5.0f, 11.0f + w * 7.0f, 12.0f + w * 3.0f, 23.0f + w * 7.0f, 25.0f + w * 3.0f);
                break;
            }
            case "custom-crosshair": {
                SpectreMascotArt.target(p, 0.0f, 0.0f, 20.0f);
                p.circle(0.0f, 0.0f, 3.0f, -2132863);
                SpectreMascotArt.gear(p, 13.0f, 15.0f, 8.0f, t * 0.5f, -1721230);
                break;
            }
            case "custom-glint": {
                SpectreMascotArt.diamond(p, -4.0f, 0.0f, 18.0f, -8668209);
                p.line(-526086, 5.0f, -17.0f + q * 30.0f, 10.0f, -7.0f + q * 30.0f, -7.0f);
                SpectreMascotArt.star(p, -9.0f + q * 17.0f, -7.0f, 4.0f, -1721230);
                break;
            }
            case "hit-particles": {
                P g = p.at(-8.0f, 12.0f, -0.5f);
                g.rect(-6.0f, -11.0f, 12.0f, 24.0f, -15986149);
                g.rect(-3.0f, -8.0f, 6.0f, 18.0f, -5600311);
                for (int i = 0; i < 5; ++i) {
                    float a = -2.6f + (float)i * 0.3f;
                    g.circle(SpectreMascotArt.cos(a) * (14.0f + q * 17.0f), -11.0f + SpectreMascotArt.sin(a) * (14.0f + q * 17.0f), 2.0f, i % 2 == 0 ? -1721230 : -8668209);
                }
                break;
            }
            case "target-esp": {
                SpectreMascotArt.person(p, 5.0f, 0.0f, -526086);
                p.line(-2132863, 2.0f, -24.0f, 15.0f, 5.0f + w * 5.0f, -3.0f);
                p.circle(5.0f + w * 5.0f, -3.0f, 3.0f, -2132863);
                p.rect(-27.0f, 12.0f, 10.0f, 8.0f, -15986149);
                break;
            }
            case "totem-spirit": {
                SpectreMascotArt.totem(p, 0.0f, 0.0f, -1721230);
                p.poly(-526086, -8.0f, -8.0f, -25.0f, -17.0f + q * 5.0f, -22.0f, 8.0f, -10.0f, 4.0f);
                p.poly(-526086, 8.0f, -8.0f, 25.0f, -17.0f + q * 5.0f, 22.0f, 8.0f, 10.0f, 4.0f);
                SpectreMascotArt.ring(p, 0.0f, -26.0f, 8.0f, -1721230);
                break;
            }
            case "particles": {
                p.circle(0.0f, -4.0f, 22.0f, -15986149);
                p.circle(0.0f, -4.0f, 18.0f, -8668209);
                p.rect(-17.0f, 16.0f, 34.0f, 9.0f, -1721230);
                for (int i = 0; i < 6; ++i) {
                    float a = (float)i * 1.047f + t * 0.5f;
                    p.circle(SpectreMascotArt.cos(a) * 12.0f, -4.0f + SpectreMascotArt.sin(a) * 12.0f, 1.8f, -526086);
                }
                break;
            }
            case "motion-blur": {
                P g = p.at(0.0f, -5.0f, t * 2.0f);
                for (int i = 0; i < 4; ++i) {
                    P blade = g.at(0.0f, 0.0f, (float)i * 1.57f);
                    blade.poly(-8668209, 0.0f, 0.0f, 17.0f, -4.0f, 18.0f, 11.0f, 5.0f, 6.0f);
                    blade.poly(1719385039, 0.0f, 0.0f, 20.0f, 7.0f, 14.0f, 16.0f);
                }
                p.line(-1721230, 3.0f, 0.0f, -4.0f, 0.0f, 24.0f);
                p.circle(0.0f, -5.0f, 3.0f, -1721230);
                break;
            }
            case "atmosphere": {
                SpectreMascotArt.bottle(p, 0.0f, 0.0f, -11369838);
                P g = p.at(w * 3.0f, -2.0f, 0.0f);
                SpectreMascotArt.cloud(g, 0.0f, 0.0f);
                p.line(-526086, 1.0f, -15.0f, -13.0f, -15.0f, 10.0f);
                break;
            }
            case "color-grading": {
                for (int i = 0; i < 5; ++i) {
                    P g = p.at(0.0f, 14.0f, -0.65f + q * 0.3f + (float)i * (0.1f + q * 0.16f));
                    g.rect(-5.0f, -38.0f, 10.0f, 40.0f, (new int[]{-2132863, -1721230, -9393514, -8668209, -5600311})[i]);
                }
                p.circle(0.0f, 14.0f, 3.0f, -526086);
                break;
            }
            case "jump-circles": {
                p.arc(0.0f, 9.0f + w * 8.0f, 24.0f, 0.0f, 6.283f, -5600311, 3.0f);
                p.circle(-10.0f, 9.0f + w * 8.0f, 3.0f, -526086);
                break;
            }
            case "pharaoh-headdress": {
                p.poly(-526086, -34.0f, 18.0f, -30.0f, -19.0f, -17.0f, -32.0f, 17.0f, -32.0f, 30.0f, -19.0f, 34.0f, 18.0f, 24.0f, 11.0f, 13.0f, 22.0f, 0.0f, 13.0f, -13.0f, 22.0f, -24.0f, 11.0f);
                p.rect(-17.0f, -18.0f, 34.0f, 26.0f, -15986149);
                p.rect(-12.0f, -12.0f, 7.0f, 12.0f, -8668209);
                p.rect(5.0f, -12.0f, 7.0f, 12.0f, -8668209);
                break;
            }
            case "character-3d": {
                p.line(-1721230, 3.0f, -21.0f, -22.0f, 21.0f, -22.0f);
                p.line(-526086, 1.0f, -14.0f, -22.0f, -9.0f, 0.0f + w * 3.0f);
                p.line(-526086, 1.0f, 14.0f, -22.0f, 9.0f, 0.0f - w * 3.0f);
                SpectreMascotArt.person(p, 0.0f, 6.0f, -8668209);
                p.line(-526086, 2.0f, -9.0f, 0.0f + w * 3.0f, 9.0f, 0.0f - w * 3.0f);
                break;
            }
            case "floating-relics": {
                for (int i = 0; i < 3; ++i) {
                    float a = t * 0.7f + (float)i * 2.094f;
                    P g = p.at(SpectreMascotArt.cos(a) * 19.0f, SpectreMascotArt.sin(a) * 16.0f, 0.0f);
                    if (i == 0) {
                        g.poly(-526086, -7.0f, 7.0f, -7.0f, -3.0f, -3.0f, -8.0f, 3.0f, -8.0f, 7.0f, -3.0f, 7.0f, 7.0f, 3.0f, 4.0f, 0.0f, 7.0f, -3.0f, 4.0f);
                        g.rect(-4.0f, -3.0f, 2.0f, 4.0f, -15986149);
                        g.rect(2.0f, -3.0f, 2.0f, 4.0f, -15986149);
                        continue;
                    }
                    if (i == 1) {
                        SpectreMascotArt.diamond(g, 0.0f, 0.0f, 6.0f, -8668209);
                        continue;
                    }
                    SpectreMascotArt.star(g, 0.0f, 0.0f, 7.0f, -5600311);
                }
                p.circle(0.0f, 0.0f, 2.0f, -526086);
                break;
            }
            case "time-changer": {
                SpectreMascotArt.watch(p, 0.0f, 4.0f, 20.0f, t * 0.8f);
                SpectreMascotArt.ring(p, 0.0f, -22.0f, 5.0f, -1721230);
                p.arc(-22.0f, -7.0f, 10.0f, 1.8f, 4.5f, -1721230, 2.0f);
                break;
            }
            case "low-health-warning": {
                p.rect(-22.0f, -13.0f, 44.0f, 33.0f, -15986149);
                p.rect(-18.0f, -10.0f, 36.0f, 26.0f, -526086);
                p.line(-2132863, 5.0f, 0.0f, -5.0f, 0.0f, 9.0f);
                p.line(-2132863, 5.0f, -7.0f, 2.0f, 7.0f, 2.0f);
                p.rect(-9.0f, -19.0f, 18.0f, 6.0f, -15986149);
                p.rect(13.0f, -20.0f - q * 7.0f, 11.0f, 7.0f, -1721230);
                break;
            }
            case "hud": {
                SpectreMascotArt.card(p, 0.0f, -4.0f, 23.0f, 18.0f, -8668209);
                p.line(-15986149, 5.0f, 0.0f, 14.0f, 0.0f, 24.0f);
                p.line(-15986149, 3.0f, -13.0f, 24.0f, 13.0f, 24.0f);
                p.rect(-16.0f, -15.0f, 13.0f, 8.0f, -526086);
                p.rect(2.0f, -15.0f, 13.0f, 14.0f, -15986149);
                p.line(-9393514, 2.0f, -15.0f, 6.0f, -4.0f + q * 8.0f, 6.0f);
                break;
            }
            case "region-map": {
                SpectreMascotArt.map(p, 0.0f, 0.0f, 23.0f);
                p.line(-2132863, 2.0f, -14.0f, -9.0f, -3.0f, 5.0f, 9.0f, -5.0f, 16.0f, 8.0f);
                p.circle(-14.0f + q * 30.0f, -9.0f + q * 17.0f, 2.0f, -2132863);
                break;
            }
            case "hive-map": {
                for (int layer = 0; layer < 3; ++layer) {
                    float y = (float)(-10 + layer * 10) + q * (float)layer * 3.0f;
                    p.line(layer == 0 ? -9393514 : -8668209, 2.0f, -20.0f, y, 0.0f, y - 9.0f, 20.0f, y, 0.0f, y + 9.0f, -20.0f, y);
                }
                p.line(-526086, 2.0f, 0.0f, -22.0f, 0.0f, -12.0f);
                p.circle(0.0f, -23.0f, 3.0f, -2132863);
                break;
            }
            case "radar": {
                P g = p.at(0.0f, -2.0f, w * 0.35f);
                g.arc(0.0f, -8.0f, 22.0f, 0.0f, 3.14f, -8668209, 4.0f);
                g.line(-1721230, 3.0f, 0.0f, -9.0f, 0.0f, 14.0f);
                g.circle(0.0f, -10.0f, 4.0f, -1721230);
                p.line(-15986149, 4.0f, 0.0f, 10.0f, 0.0f, 25.0f, -14.0f, 25.0f, 14.0f, 25.0f);
                p.arc(0.0f, -16.0f, 16.0f, 3.8f, 5.6f, -9393514, 1.0f + q);
                break;
            }
            case "hotkeys": {
                SpectreMascotArt.keyboard(p, 0.0f, 0.0f, 4);
                p.circle(-11.0f + q * 22.0f, -3.0f, 4.0f, -2132863);
                p.line(-526086, 2.0f, -20.0f, 15.0f, 20.0f, 15.0f);
                break;
            }
            case "tracers": {
                p.rect(-14.0f, -21.0f, 28.0f, 42.0f, -15986149);
                p.rect(-18.0f, -18.0f, 36.0f, 5.0f, -1721230);
                p.rect(-18.0f, 13.0f, 36.0f, 5.0f, -1721230);
                for (int i = 0; i < 5; ++i) {
                    p.line(-2132863, 2.0f, -12.0f, -11 + i * 5, 12.0f, -11 + i * 5);
                }
                p.line(-2132863, 2.0f, 13.0f, 1.0f, 24.0f + w * 6.0f, -18.0f);
                p.circle(24.0f + w * 6.0f, -18.0f, 3.0f, -526086);
                break;
            }
            case "performance": {
                p.rect(-16.0f, -16.0f, 32.0f, 32.0f, -15986149);
                p.rect(-12.0f, -12.0f, 24.0f, 24.0f, -8668209);
                for (int i = 0; i < 4; ++i) {
                    p.line(-1721230, 2.0f, -21.0f, -10 + i * 7, -16.0f, -10 + i * 7);
                    p.line(-1721230, 2.0f, 16.0f, -10 + i * 7, 21.0f, -10 + i * 7);
                }
                P g = p.at(0.0f, 0.0f, t * 3.0f);
                for (int i = 0; i < 4; ++i) {
                    P blade = g.at(0.0f, 0.0f, (float)i * 1.57f);
                    blade.poly(-526086, 0.0f, 0.0f, 9.0f, -3.0f, 9.0f, 5.0f);
                }
                p.circle(0.0f, 0.0f, 3.0f, -1721230);
                break;
            }
            case "discord-presence": {
                p.rect(-23.0f, -4.0f, 46.0f, 24.0f, -15986149);
                p.rect(-19.0f, -1.0f, 38.0f, 17.0f, -5600311);
                p.line(-526086, 2.0f, -13.0f, 3.0f, -13.0f, 11.0f);
                p.line(-526086, 2.0f, -17.0f, 7.0f, -9.0f, 7.0f);
                p.circle(12.0f, 5.0f + w, 2.0f, -8668209);
                p.circle(16.0f, 10.0f - w, 2.0f, -2132863);
                SpectreMascotArt.bubble(p, 7.0f, -19.0f + q * 3.0f, -8668209);
                break;
            }
            default: {
                throw new IllegalArgumentException("No exact-module mascot artwork for " + id);
            }
        }
    }

    private static float sin(float t) {
        return (float)Math.sin(t);
    }

    private static float cos(float t) {
        return (float)Math.cos(t);
    }

    private static void cube(P p, float x, float y, float s, int color) {
        p.poly(-15986149, x - s, y - s * 0.6f, x, y - s, x + s, y - s * 0.6f, x + s, y + s * 0.6f, x, y + s, x - s, y + s * 0.6f);
        p.poly(color, x - s + 2.0f, y - s * 0.5f, x, y - s + 2.0f, x + s - 2.0f, y - s * 0.5f, x + s - 2.0f, y + s * 0.5f, x, y + s - 2.0f, x - s + 2.0f, y + s * 0.5f);
        p.line(-15986149, 1.5f, x - s, y - s * 0.5f, x, y, x + s, y - s * 0.5f);
        p.line(-15986149, 1.5f, x, y, x, y + s);
    }

    private static void diamond(P p, float x, float y, float s, int color) {
        p.poly(-15986149, x, y - s - 2.0f, x + s + 2.0f, y, x, y + s + 2.0f, x - s - 2.0f, y);
        p.poly(color, x, y - s, x + s, y, x, y + s, x - s, y);
        p.line(-526086, 1.0f, x, y - s + 3.0f, x + s - 3.0f, y);
    }

    private static void star(P p, float x, float y, float s, int color) {
        float[] xy = new float[20];
        for (int i = 0; i < 10; ++i) {
            float a = -1.57f + (float)i * 0.6283f;
            float r = i % 2 == 0 ? s : s * 0.43f;
            xy[i * 2] = x + SpectreMascotArt.cos(a) * r;
            xy[i * 2 + 1] = y + SpectreMascotArt.sin(a) * r;
        }
        p.poly(color, xy);
    }

    private static void ring(P p, float x, float y, float r, int color) {
        p.arc(x, y, r, 0.0f, 6.283f, color, 3.0f);
    }

    private static void target(P p, float x, float y, float r) {
        SpectreMascotArt.ring(p, x, y, r, -8668209);
        p.line(-8668209, 2.0f, x - r - 4.0f, y, x - r + 4.0f, y);
        p.line(-8668209, 2.0f, x + r - 4.0f, y, x + r + 4.0f, y);
        p.line(-8668209, 2.0f, x, y - r - 4.0f, x, y - r + 4.0f);
        p.line(-8668209, 2.0f, x, y + r - 4.0f, x, y + r + 4.0f);
    }

    private static void arrow(P p, float x, float y, float a, int color) {
        P g = p.at(x, y, a);
        g.line(color, 2.0f, -10.0f, 0.0f, 9.0f, 0.0f);
        g.poly(color, 6.0f, -4.0f, 13.0f, 0.0f, 6.0f, 4.0f);
    }

    private static void card(P p, float x, float y, float w, float h, int color) {
        p.rect(x - w - 2.0f, y - h - 2.0f, w * 2.0f + 4.0f, h * 2.0f + 4.0f, -15986149);
        p.rect(x - w, y - h, w * 2.0f, h * 2.0f, color);
    }

    private static void bottle(P p, float x, float y, int color) {
        p.rect(x - 6.0f, y - 24.0f, 12.0f, 9.0f, -15986149);
        p.rect(x - 15.0f, y - 17.0f, 30.0f, 39.0f, -15986149);
        p.rect(x - 12.0f, y - 14.0f, 24.0f, 33.0f, color);
        p.rect(x - 4.0f, y - 21.0f, 8.0f, 6.0f, -1721230);
        p.line(-526086, 1.0f, x - 8.0f, y - 10.0f, x - 8.0f, y + 9.0f);
    }

    private static void totem(P p, float x, float y, int color) {
        p.rect(x - 8.0f, y - 16.0f, 16.0f, 32.0f, -15986149);
        p.rect(x - 6.0f, y - 14.0f, 12.0f, 27.0f, color);
        p.line(color, 5.0f, x - 14.0f, y - 1.0f, x + 14.0f, y - 1.0f);
        p.circle(x - 3.0f, y - 9.0f, 1.6f, -9393514);
        p.circle(x + 3.0f, y - 9.0f, 1.6f, -9393514);
    }

    private static void wrench(P p, float x, float y, float a) {
        P g = p.at(x, y, a);
        g.line(-15986149, 7.0f, 0.0f, 19.0f, 0.0f, -12.0f);
        g.line(-8668209, 4.0f, 0.0f, 19.0f, 0.0f, -12.0f);
        g.line(-8668209, 4.0f, -8.0f, -19.0f, -6.0f, -10.0f, 6.0f, -10.0f, 8.0f, -19.0f);
    }

    private static void hammer(P p, float x, float y, float a) {
        P g = p.at(x, y, a);
        g.line(-1721230, 4.0f, 0.0f, 20.0f, 0.0f, -13.0f);
        g.rect(-12.0f, -20.0f, 24.0f, 11.0f, -15986149);
        g.rect(-9.0f, -17.0f, 18.0f, 5.0f, -8668209);
    }

    private static void axe(P p, float x, float y, float a) {
        P g = p.at(x, y, a);
        g.line(-1721230, 4.0f, 0.0f, 22.0f, 0.0f, -20.0f);
        g.poly(-8668209, 0.0f, -19.0f, 14.0f, -23.0f, 17.0f, -8.0f, 0.0f, -7.0f);
    }

    private static void crate(P p, float x, float y) {
        p.rect(x - 19.0f, y - 10.0f, 38.0f, 27.0f, -15986149);
        p.rect(x - 16.0f, y - 7.0f, 32.0f, 21.0f, -1721230);
        p.line(-15986149, 2.0f, x - 16.0f, y - 7.0f, x + 16.0f, y + 14.0f);
        p.line(-15986149, 2.0f, x + 16.0f, y - 7.0f, x - 16.0f, y + 14.0f);
    }

    private static void plug(P p, float x, float y, int side) {
        p.rect(x - 7.0f, y - 9.0f, 14.0f, 18.0f, -15986149);
        p.rect(x - 5.0f, y - 6.0f, 10.0f, 12.0f, -8668209);
        p.line(-1721230, 2.0f, x + (float)(side * 5), y - 4.0f, x + (float)(side * 11), y - 4.0f);
        p.line(-1721230, 2.0f, x + (float)(side * 5), y + 4.0f, x + (float)(side * 11), y + 4.0f);
    }

    private static void person(P p, float x, float y, int color) {
        p.circle(x, y - 11.0f, 5.0f, color);
        p.line(color, 7.0f, x, y - 3.0f, x, y + 7.0f);
        p.line(color, 3.0f, x - 9.0f, y + 1.0f, x + 9.0f, y + 1.0f);
        p.line(color, 3.0f, x, y + 6.0f, x - 7.0f, y + 17.0f);
        p.line(color, 3.0f, x, y + 6.0f, x + 7.0f, y + 17.0f);
    }

    private static void lens(P p, float x, float y, float r, int color) {
        p.circle(x, y, r + 3.0f, -15986149);
        p.circle(x, y, r, color);
        p.line(-526086, 2.0f, x - r * 0.5f, y - r * 0.3f, x - r * 0.15f, y - r * 0.6f);
    }

    private static void cage(P p, float x, float y) {
        SpectreMascotArt.cube(p, x, y, 21.0f, -8668209);
        for (int i = 0; i < 4; ++i) {
            p.line(-15986149, 2.0f, x - 15.0f + (float)(i * 10), y - 12.0f, x - 15.0f + (float)(i * 10), y + 12.0f);
        }
        p.line(-15986149, 2.0f, x - 18.0f, y, x + 18.0f, y);
    }

    private static void lock(P p, float x, float y) {
        p.arc(x, y - 7.0f, 6.0f, 3.14f, 6.283f, -15986149, 3.0f);
        p.rect(x - 9.0f, y - 7.0f, 18.0f, 15.0f, -15986149);
        p.rect(x - 6.0f, y - 4.0f, 12.0f, 9.0f, -1721230);
        p.circle(x, y, 1.5f, -15986149);
    }

    private static void house(P p, float x, float y) {
        p.poly(-15986149, x - 13.0f, y - 3.0f, x, y - 15.0f, x + 13.0f, y - 3.0f, x + 10.0f, y - 3.0f, x + 10.0f, y + 11.0f, x - 10.0f, y + 11.0f, x - 10.0f, y - 3.0f);
        p.rect(x - 7.0f, y - 3.0f, 14.0f, 11.0f, -8668209);
        p.rect(x - 2.0f, y + 1.0f, 4.0f, 7.0f, -15986149);
    }

    private static void trident(P p, float x, float y, int color) {
        p.line(-1721230, 3.0f, x, y + 25.0f, x, y - 24.0f);
        p.line(color, 3.0f, x - 10.0f, y - 27.0f, x - 10.0f, y - 12.0f, x + 10.0f, y - 12.0f, x + 10.0f, y - 27.0f);
        p.line(color, 3.0f, x, y - 29.0f, x, y - 11.0f);
    }

    private static void cloud(P p, float x, float y) {
        p.circle(x - 10.0f, y, 9.0f, -526086);
        p.circle(x, y - 6.0f, 12.0f, -526086);
        p.circle(x + 11.0f, y, 9.0f, -526086);
        p.rect(x - 12.0f, y, 26.0f, 8.0f, -526086);
    }

    private static void keyboard(P p, float x, float y, int cols) {
        p.rect(x - 22.0f, y - 12.0f, 44.0f, 24.0f, -15986149);
        p.rect(x - 19.0f, y - 9.0f, 38.0f, 18.0f, -8668209);
        for (int i = 0; i < cols; ++i) {
            for (int j = 0; j < 2; ++j) {
                p.rect(x - 16.0f + (float)i * (30.0f / (float)cols), y - 6.0f + (float)(j * 7), 5.0f, 4.0f, -526086);
            }
        }
    }

    private static void bubble(P p, float x, float y, int color) {
        p.rect(x - 13.0f, y - 9.0f, 26.0f, 17.0f, color);
        p.poly(color, x - 7.0f, y + 6.0f, x - 7.0f, y + 14.0f, x, y + 6.0f);
    }

    private static void mask(P p, float x, float y, int color) {
        p.poly(-15986149, x - 17.0f, y - 10.0f, x + 17.0f, y - 10.0f, x + 14.0f, y + 12.0f, x, y + 20.0f, x - 14.0f, y + 12.0f);
        p.poly(color, x - 14.0f, y - 7.0f, x + 14.0f, y - 7.0f, x + 11.0f, y + 10.0f, x, y + 16.0f, x - 11.0f, y + 10.0f);
        p.circle(x - 6.0f, y, 3.0f, -15986149);
        p.circle(x + 6.0f, y, 3.0f, -15986149);
    }

    private static void shoe(P p, float x, float y, int color) {
        p.poly(-15986149, x - 12.0f, y - 7.0f, x + 3.0f, y - 7.0f, x + 8.0f, y - 2.0f, x + 16.0f, y + 2.0f, x + 16.0f, y + 7.0f, x - 12.0f, y + 7.0f);
        p.poly(color, x - 9.0f, y - 4.0f, x + 2.0f, y - 4.0f, x + 7.0f, y + 1.0f, x + 12.0f, y + 3.0f, x - 9.0f, y + 3.0f);
        p.line(-526086, 2.0f, x - 10.0f, y + 5.0f, x + 14.0f, y + 5.0f);
    }

    private static void map(P p, float x, float y, float r) {
        p.poly(-15986149, x - r, y - r, x, y - r + 4.0f, x + r, y - r, x + r, y + r, x, y + r - 4.0f, x - r, y + r);
        p.poly(-9393514, x - r + 2.0f, y - r + 3.0f, x, y - r + 7.0f, x + r - 2.0f, y - r + 3.0f, x + r - 2.0f, y + r - 3.0f, x, y + r - 7.0f, x - r + 2.0f, y + r - 3.0f);
        p.line(-526086, 1.0f, x, y - r + 7.0f, x, y + r - 7.0f);
    }

    private static void boat(P p, float x, float y) {
        p.poly(-15986149, x - 22.0f, y - 7.0f, x + 22.0f, y - 7.0f, x + 15.0f, y + 7.0f, x - 15.0f, y + 7.0f);
        p.poly(-1721230, x - 17.0f, y - 4.0f, x + 17.0f, y - 4.0f, x + 12.0f, y + 4.0f, x - 12.0f, y + 4.0f);
        p.line(-15986149, 2.0f, x, y - 5.0f, x, y + 4.0f);
    }

    private static void spring(P p, float x, float y, float w, float h) {
        float[] xy = new float[18];
        for (int i = 0; i < 9; ++i) {
            xy[i * 2] = x + (i % 2 == 0 ? -w : w);
            xy[i * 2 + 1] = y - h + (float)i * h / 4.0f;
        }
        p.line(-8668209, 2.0f, xy);
    }

    private static void watch(P p, float x, float y, float r, float angle) {
        p.circle(x, y, r + 3.0f, -15986149);
        p.circle(x, y, r, -1721230);
        p.circle(x, y, r - 3.0f, -526086);
        p.line(-15986149, 2.0f, x, y, x + SpectreMascotArt.sin(angle) * r * 0.65f, y - SpectreMascotArt.cos(angle) * r * 0.65f);
        p.line(-15986149, 2.0f, x, y, x + SpectreMascotArt.sin(angle * 0.2f) * r * 0.4f, y - SpectreMascotArt.cos(angle * 0.2f) * r * 0.4f);
    }

    private static void bell(P p, float x, float y, float angle) {
        P g = p.at(x, y, angle);
        g.poly(-15986149, -11.0f, 6.0f, -8.0f, -8.0f, 0.0f, -12.0f, 8.0f, -8.0f, 11.0f, 6.0f);
        g.poly(-1721230, -8.0f, 3.0f, -6.0f, -6.0f, 0.0f, -9.0f, 6.0f, -6.0f, 8.0f, 3.0f);
        g.circle(0.0f, 8.0f, 3.0f, -1721230);
    }

    private static void bulb(P p, float x, float y) {
        p.circle(x, y, 11.0f, -15986149);
        p.circle(x, y, 8.0f, -1721230);
        p.rect(x - 5.0f, y + 8.0f, 10.0f, 9.0f, -8668209);
        p.line(-526086, 1.0f, x - 3.0f, y + 2.0f, x + 3.0f, y + 2.0f);
    }

    private static void dottedArc(P p, float x, float y, float r, int color) {
        for (int i = 0; i < 7; ++i) {
            float a = -2.7f + (float)i * 0.22f;
            p.circle(x + SpectreMascotArt.cos(a) * r, y + SpectreMascotArt.sin(a) * r, 1.0f, color);
        }
    }

    private static void gear(P p, float x, float y, float r, float t, int color) {
        SpectreMascotArt.ring(p, x, y, r * 0.6f, color);
        for (int i = 0; i < 8; ++i) {
            float a = t + (float)i * 0.785f;
            p.line(color, 3.0f, x + SpectreMascotArt.cos(a) * r * 0.5f, y + SpectreMascotArt.sin(a) * r * 0.5f, x + SpectreMascotArt.cos(a) * r, y + SpectreMascotArt.sin(a) * r);
        }
    }

    private static void grid(P p, float x, float y, float w, float h, int count, int color) {
        for (int i = 0; i <= count; ++i) {
            p.line(color, 1.0f, x + (float)i * w / (float)count, y, x + (float)i * w / (float)count, y + h);
            p.line(color, 1.0f, x, y + (float)i * h / (float)count, x + w, y + (float)i * h / (float)count);
        }
    }

    private static void shield(P p, float x, float y, int color) {
        p.poly(-15986149, x - 15.0f, y - 20.0f, x + 15.0f, y - 20.0f, x + 13.0f, y + 7.0f, x, y + 20.0f, x - 13.0f, y + 7.0f);
        p.poly(color, x - 12.0f, y - 17.0f, x + 12.0f, y - 17.0f, x + 10.0f, y + 5.0f, x, y + 15.0f, x - 10.0f, y + 5.0f);
    }

    private static void key(P p, float x, float y, float s, int color) {
        p.rect(x, y, s, s, -15986149);
        p.rect(x + 3.0f, y + 3.0f, s - 6.0f, s - 7.0f, color);
    }

    @Environment(value=EnvType.CLIENT)
    private static final class P {
        final SpectreMascotRig.Canvas c;
        final float x;
        final float y;
        final float s;
        final float cos;
        final float sin;

        P(SpectreMascotRig.Canvas c, float x, float y, float s, float a) {
            this.c = c;
            this.x = x;
            this.y = y;
            this.s = s;
            this.cos = SpectreMascotArt.cos(a);
            this.sin = SpectreMascotArt.sin(a);
        }

        P at(float x, float y, float a) {
            return new P(new SpectreMascotRig.Canvas(){

                @Override
                public void polygon(float[] xy, int col) {
                    this.poly(col, xy);
                }

                @Override
                public void line(float[] xy, int col, float w) {
                    this.line(col, w, xy);
                }
            }, x, y, 1.0f, a);
        }

        float[] map(float[] xy) {
            float[] out = (float[])xy.clone();
            for (int i = 0; i < out.length; i += 2) {
                out[i] = this.x + this.s * (xy[i] * this.cos - xy[i + 1] * this.sin);
                out[i + 1] = this.y + this.s * (xy[i] * this.sin + xy[i + 1] * this.cos);
            }
            return out;
        }

        void poly(int col, float ... xy) {
            this.c.polygon(this.map(xy), col);
        }

        void line(int col, float width, float ... xy) {
            this.c.line(this.map(xy), col, width * this.s);
        }

        void rect(float x, float y, float w, float h, int col) {
            this.poly(col, x, y, x + w, y, x + w, y + h, x, y + h);
        }

        void circle(float x, float y, float r, int col) {
            float[] xy = new float[48];
            for (int i = 0; i < 24; ++i) {
                float a = (float)i / 24.0f * 6.283185f;
                xy[i * 2] = x + SpectreMascotArt.cos(a) * r;
                xy[i * 2 + 1] = y + SpectreMascotArt.sin(a) * r;
            }
            this.poly(col, xy);
        }

        void arc(float x, float y, float r, float from, float to, int col, float width) {
            float[] xy = new float[50];
            for (int i = 0; i < 25; ++i) {
                float a = from + (to - from) * (float)i / 24.0f;
                xy[i * 2] = x + SpectreMascotArt.cos(a) * r;
                xy[i * 2 + 1] = y + SpectreMascotArt.sin(a) * r;
            }
            this.line(col, width, xy);
        }
    }
}

