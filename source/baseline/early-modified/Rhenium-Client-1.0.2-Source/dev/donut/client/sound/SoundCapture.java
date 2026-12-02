/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.class_11586
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_2248
 *  net.minecraft.class_2269
 *  net.minecraft.class_2281
 *  net.minecraft.class_2323
 *  net.minecraft.class_2336
 *  net.minecraft.class_2338
 *  net.minecraft.class_2349
 *  net.minecraft.class_2382
 *  net.minecraft.class_2387
 *  net.minecraft.class_2401
 *  net.minecraft.class_2428
 *  net.minecraft.class_243
 *  net.minecraft.class_2480
 *  net.minecraft.class_2533
 *  net.minecraft.class_2620
 *  net.minecraft.class_2623
 *  net.minecraft.class_2663
 *  net.minecraft.class_2664
 *  net.minecraft.class_2665
 *  net.minecraft.class_2673
 *  net.minecraft.class_2680
 *  net.minecraft.class_2745
 *  net.minecraft.class_2765
 *  net.minecraft.class_2767
 *  net.minecraft.class_2769
 *  net.minecraft.class_2770
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_3419
 *  net.minecraft.class_3708
 *  net.minecraft.class_3709
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_7714
 *  net.minecraft.class_8143
 *  net.minecraft.class_8168
 */
package dev.donut.client.sound;

import dev.donut.client.mixin.SoundEntityEventAccessor;
import dev.donut.client.sound.LocalActionTracker;
import dev.donut.client.sound.SoundCatalog;
import dev.donut.client.sound.SoundDetectorController;
import dev.donut.client.sound.SoundObservation;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11586;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2269;
import net.minecraft.class_2281;
import net.minecraft.class_2323;
import net.minecraft.class_2336;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2382;
import net.minecraft.class_2387;
import net.minecraft.class_2401;
import net.minecraft.class_2428;
import net.minecraft.class_243;
import net.minecraft.class_2480;
import net.minecraft.class_2533;
import net.minecraft.class_2620;
import net.minecraft.class_2623;
import net.minecraft.class_2663;
import net.minecraft.class_2664;
import net.minecraft.class_2665;
import net.minecraft.class_2673;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_2765;
import net.minecraft.class_2767;
import net.minecraft.class_2769;
import net.minecraft.class_2770;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3419;
import net.minecraft.class_3708;
import net.minecraft.class_3709;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_7714;
import net.minecraft.class_8143;
import net.minecraft.class_8168;

@Environment(value=EnvType.CLIENT)
public final class SoundCapture {
    private static int packetDepth;
    private static int excludedDepth;
    private static final Map<class_2338, Integer> openerCounts;
    private static final Map<Integer, MiningState> mining;
    private static final StackWalker dispatchWalker;

    private SoundCapture() {
    }

    public static void clear() {
        packetDepth = 0;
        excludedDepth = 0;
        openerCounts.clear();
        mining.clear();
        LocalActionTracker.clear();
    }

    public static void forgetChunk(int x, int z) {
        if (!class_310.method_1551().method_18854()) {
            return;
        }
        openerCounts.keySet().removeIf(pos -> pos.method_10263() >> 4 == x && pos.method_10260() >> 4 == z);
        mining.values().removeIf(state -> state.pos.method_10263() >> 4 == x && state.pos.method_10260() >> 4 == z);
    }

    public static boolean active() {
        return SoundDetectorController.enabled() && class_310.method_1551().method_18854();
    }

    public static void enterPacket() {
        if (class_310.method_1551().method_18854()) {
            ++packetDepth;
        }
    }

    public static void leavePacket() {
        if (class_310.method_1551().method_18854()) {
            packetDepth = Math.max(0, packetDepth - 1);
        }
    }

    public static void withoutCapture(Runnable action) {
        ++excludedDepth;
        try {
            action.run();
        }
        finally {
            excludedDepth = Math.max(0, excludedDepth - 1);
        }
    }

    public static void sound(class_2767 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        SoundCapture.emit(SoundObservation.Route.POSITIONAL, SoundCatalog.id((class_3414)packet.method_11894().comp_349()), packet.method_11888(), new class_243(packet.method_11890(), packet.method_11889(), packet.method_11893()), null, -1, "", null, packet.method_11891(), packet.method_11892(), packet.method_43236(), 0, 0, false);
    }

    public static void sound(class_2765 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        class_1297 entity = SoundCapture.entity(packet.method_11883());
        SoundCapture.emit(SoundObservation.Route.ENTITY_SOUND, SoundCatalog.id((class_3414)packet.method_11882().comp_349()), packet.method_11881(), entity == null ? null : entity.method_73189(), entity, packet.method_11883(), "", null, packet.method_11885(), packet.method_11880(), packet.method_43235(), 0, 0, false);
    }

    public static void clientSound(class_3414 sound, class_3419 source, class_243 position, class_1297 entity, float volume, float pitch) {
        if (!SoundCapture.active() || excludedDepth > 0) {
            return;
        }
        if (packetDepth > 0) {
            if (dispatchWalker.walk(frames -> frames.limit(48L).anyMatch(frame -> frame.getDeclaringClass() == class_634.class)).booleanValue()) {
                return;
            }
            packetDepth = 0;
        }
        SoundCapture.emit(SoundObservation.Route.CLIENT_DERIVED, SoundCatalog.id(sound), source, position, entity, entity == null ? -1 : entity.method_5628(), "", null, volume, pitch, 0L, 0, 0, false);
    }

    public static void block(class_2623 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        class_2248 block = packet.method_11295();
        class_2338 pos = packet.method_11298();
        SoundCatalog.Classification action = null;
        if ((block instanceof class_2281 || block instanceof class_2336 || block instanceof class_2480) && packet.method_11294() == 1) {
            boolean opening;
            class_2338 partner;
            class_2680 state = SoundCapture.loadedState(pos);
            if (state != null && state.method_26204() instanceof class_2281 && state.method_28498((class_2769)class_2281.field_10770) && state.method_11654((class_2769)class_2281.field_10770) != class_2745.field_12569 && (partner = class_2281.method_72581((class_2338)pos, (class_2680)state)).method_10063() < pos.method_10063()) {
                pos = partner;
            }
            Integer previous = openerCounts.put(pos.method_10062(), packet.method_11296());
            if (openerCounts.size() > 512) {
                openerCounts.clear();
                openerCounts.put(pos.method_10062(), packet.method_11296());
            }
            boolean bl = opening = packet.method_11296() > 0;
            if (previous != null && previous > 0 == opening) {
                return;
            }
            if (previous == null && !opening) {
                return;
            }
            action = SoundCapture.c("containers", opening ? "container.open" : "container.close", opening ? "Container opened" : "Container closed", 50);
        } else if (block instanceof class_2665 && packet.method_11294() >= 0 && packet.method_11294() <= 2) {
            boolean extending = packet.method_11294() == 0;
            action = SoundCapture.c("machinery", extending ? "piston.extend" : "piston.retract", extending ? "Piston extended" : "Piston retracted", 15);
        } else if (block instanceof class_2428 && packet.method_11294() == 0) {
            action = SoundCapture.c("music", "note.play", "Note block played", 15);
        } else if (block instanceof class_3709 && packet.method_11294() == 1) {
            action = SoundCapture.c("music", "bell.ring", "Bell rang", 15);
        }
        if (action == null) {
            action = SoundCapture.c("custom", "block.event", "Unclassified block event", 0);
        }
        SoundCapture.emit(SoundObservation.Route.BLOCK_EVENT, "", null, class_243.method_24953((class_2382)pos), null, -1, SoundCatalog.blockId(block), action, 0.0f, 0.0f, 0L, packet.method_11294(), packet.method_11296(), false);
    }

    public static void level(class_2673 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        int code = packet.method_11532();
        SoundCatalog.Classification action = switch (code) {
            case 1000, 1002 -> SoundCapture.c("machinery", "dispenser.dispense", "Dispenser / dropper activated", 15);
            case 1001 -> SoundCapture.c("machinery", "dispenser.fail", "Dispenser / dropper failed", 15);
            case 1049 -> SoundCapture.c("machinery", "crafter.craft", "Crafter crafted", 15);
            case 1050 -> SoundCapture.c("machinery", "crafter.fail", "Crafter failed", 15);
            case 1030 -> SoundCapture.c("workstations", "workstation.anvil_use", "Anvil used", 50);
            case 1029, 1031 -> SoundCapture.c("building", "anvil.land", "Anvil landed / broke", 25);
            case 1042 -> SoundCapture.c("workstations", "workstation.grindstone_use", "Grindstone used", 50);
            case 1044 -> SoundCapture.c("workstations", "workstation.smithing_table_use", "Smithing table used", 50);
            case 1043 -> SoundCapture.c("workstations", "lectern.page", "Lectern page turned", 30);
            case 1010 -> SoundCapture.c("music", "jukebox.play", "Jukebox started", 30);
            case 1011 -> SoundCapture.c("music", "jukebox.stop", "Jukebox stopped", 15);
            case 2001 -> SoundCapture.c("building", "building.break", "Block broken", 25);
            case 3003, 3004, 3005 -> SoundCapture.c("building", "copper.modify", "Copper waxed / scraped", 30);
            case 3008 -> SoundCapture.c("farming", "archaeology.brush", "Brushing completed", 30);
            case 1500 -> SoundCapture.c("farming", "composter.fill", "Composter filled", 15);
            case 1035 -> SoundCapture.c("machinery", "brewing.complete", "Brewing completed", 15);
            case 3007 -> SoundCapture.c("sculk", "sculk.shriek", "Sculk shriek", 0);
            case 3013, 3015, 3016, 3017, 3019 -> SoundCapture.c("sculk", "generated.activity", "Trial / vault activity", 0);
            default -> SoundCapture.c("natural", "world.effect", "World effect " + code, 0);
        };
        String blockId = "";
        if (code == 2001) {
            blockId = SoundCatalog.blockId(class_2248.method_9531((int)packet.method_11534()).method_26204());
        } else {
            class_2680 state = SoundCapture.loadedState(packet.method_11531());
            if (state != null && !state.method_26215()) {
                blockId = SoundCatalog.blockId(state.method_26204());
            }
        }
        SoundCapture.emit(SoundObservation.Route.LEVEL_EVENT, "", null, packet.method_11533() ? null : class_243.method_24953((class_2382)packet.method_11531()), null, -1, blockId, action, 0.0f, 0.0f, 0L, code, packet.method_11534(), packet.method_11533());
    }

    public static void mining(class_2620 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        if (packet.method_11278() < 0 || packet.method_11278() > 9) {
            mining.remove(packet.method_11280());
            return;
        }
        MiningState previous = mining.put(packet.method_11280(), new MiningState(packet.method_11277().method_10062(), packet.method_11278()));
        if (mining.size() > 512) {
            mining.clear();
        }
        if (previous != null && previous.pos.equals((Object)packet.method_11277()) && previous.progress <= packet.method_11278()) {
            return;
        }
        class_2680 state = SoundCapture.loadedState(packet.method_11277());
        SoundCapture.emit(SoundObservation.Route.MINING, "", null, class_243.method_24953((class_2382)packet.method_11277()), SoundCapture.entity(packet.method_11280()), packet.method_11280(), state == null ? "" : SoundCatalog.blockId(state.method_26204()), SoundCapture.c("building", "building.hit", "Block breaking", 10), 0.0f, 0.0f, 0L, packet.method_11278(), 0, false);
    }

    public static void entityEvent(class_2663 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        class_1297 entity = packet.method_11469((class_1937)class_310.method_1551().field_1687);
        int id = ((SoundEntityEventAccessor)packet).donut$soundEntityId();
        SoundCatalog.Classification action = switch (packet.method_11470()) {
            case 3 -> SoundCapture.c("combat", "combat.death", "Entity died", 25);
            case 35 -> SoundCapture.c("combat", "combat.totem", "Totem activated", 50);
            case 9 -> SoundCapture.c("farming", "item.complete", "Item use completed", 25);
            case 17 -> SoundCapture.c("explosions", "firework.explode", "Firework exploded", 15);
            default -> SoundCapture.c("custom", "entity.status", "Entity status " + packet.method_11470(), 0);
        };
        SoundCapture.emit(SoundObservation.Route.ENTITY_EVENT, "", null, entity == null ? null : entity.method_73189(), entity, id, "", action, 0.0f, 0.0f, 0L, packet.method_11470(), 0, false);
    }

    public static void damage(class_8143 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        class_1297 victim = SoundCapture.entity(packet.comp_1267());
        class_1297 cause = SoundCapture.entity(packet.comp_1269());
        if (cause != null && cause == class_310.method_1551().field_1724 && victim != null) {
            LocalActionTracker.record(victim.method_73189(), "combat");
            LocalActionTracker.record(cause.method_73189(), "combat");
        }
        SoundCapture.emit(SoundObservation.Route.DAMAGE, "", null, victim == null ? (class_243)packet.comp_1271().orElse(null) : victim.method_73189(), cause, packet.comp_1269(), "", SoundCapture.c("combat", "combat.action", "Damage event", 35), 0.0f, 0.0f, 0L, packet.comp_1267(), packet.comp_1270(), false);
    }

    public static void explosion(class_2664 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        SoundCapture.emit(SoundObservation.Route.EXPLOSION, SoundCatalog.id((class_3414)packet.comp_2886().comp_349()), null, packet.comp_2883(), null, -1, "", SoundCapture.c("explosions", "explosion", "Explosion", 55), 0.0f, 0.0f, 0L, 0, packet.comp_4595(), false);
    }

    public static void stop(class_2770 packet) {
        if (!SoundCapture.active()) {
            return;
        }
        SoundCapture.emit(SoundObservation.Route.STOP_SOUND, packet.method_11904() == null ? "" : packet.method_11904().toString(), packet.method_11903(), null, null, -1, "", SoundCapture.c("custom", "sound.stop", "Sound stopped", 0), 0.0f, 0.0f, 0L, 0, 0, false);
    }

    private static void emit(SoundObservation.Route route, String sound, class_3419 source, class_243 pos, class_1297 entity, int entityId, String blockId, SoundCatalog.Classification classification, float volume, float pitch, long seed, int eventCode, int data, boolean global) {
        SoundCatalog.Classification c;
        if (!SoundCapture.active() || excludedDepth > 0) {
            return;
        }
        SoundCatalog.Classification classification2 = c = classification == null ? SoundCatalog.classify(sound) : classification;
        SoundObservation.Actor actor = entity == null ? SoundObservation.Actor.UNKNOWN : (entity == class_310.method_1551().field_1724 ? SoundObservation.Actor.SELF : (entity instanceof class_1657 ? SoundObservation.Actor.PLAYER : SoundObservation.Actor.NON_PLAYER));
        long now = System.nanoTime();
        double x = pos == null ? Double.NaN : pos.field_1352;
        double y = pos == null ? Double.NaN : pos.field_1351;
        double z = pos == null ? Double.NaN : pos.field_1350;
        boolean probableSelf = actor != SoundObservation.Actor.PLAYER && actor != SoundObservation.Actor.SELF && pos != null && LocalActionTracker.matches(x, y, z, c.category(), now);
        SoundDetectorController.observe(new SoundObservation(now, route, sound, c.category(), c.actionKey(), c.label(), blockId, x, y, z, entityId, entity == null ? "" : entity.method_5667().toString(), entity instanceof class_1657 ? entity.method_5477().getString() : "", actor, volume, pitch, seed, eventCode, data, probableSelf, c.score(), global).withSoundSource(source == null ? "" : source.method_14840()));
    }

    private static class_1297 entity(int id) {
        return class_310.method_1551().field_1687 == null || id < 0 ? null : class_310.method_1551().field_1687.method_8469(id);
    }

    private static class_2680 loadedState(class_2338 pos) {
        class_638 level = class_310.method_1551().field_1687;
        return level != null && level.method_22340(pos) ? level.method_8320(pos) : null;
    }

    private static SoundCatalog.Classification c(String category, String action, String label, int score) {
        return SoundCatalog.c(category, action, label, score);
    }

    public static String interactionCategory(class_2248 block) {
        if (block instanceof class_2281 || block instanceof class_2336 || block instanceof class_2480 || block instanceof class_3708 || block instanceof class_7714 || block instanceof class_11586 || block instanceof class_8168) {
            return "containers";
        }
        if (block instanceof class_2323 || block instanceof class_2533 || block instanceof class_2349 || block instanceof class_2269 || block instanceof class_2401) {
            return "switches";
        }
        if (block instanceof class_2428 || block instanceof class_3709 || block instanceof class_2387) {
            return "music";
        }
        return "workstations";
    }

    static {
        openerCounts = new HashMap<class_2338, Integer>();
        mining = new HashMap<Integer, MiningState>();
        dispatchWalker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    }

    @Environment(value=EnvType.CLIENT)
    private record MiningState(class_2338 pos, int progress) {
    }
}

