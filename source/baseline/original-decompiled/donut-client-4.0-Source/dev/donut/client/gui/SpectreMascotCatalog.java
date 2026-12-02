/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package dev.donut.client.gui;

import dev.donut.client.gui.SpectreMascotRig;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(value=EnvType.CLIENT)
final class SpectreMascotCatalog {
    private static final Map<String, Entry> entries = new LinkedHashMap<String, Entry>();

    SpectreMascotCatalog() {
    }

    private static void add(String id, String name, String prop, String action) {
        if (entries.put(id, new Entry(id, name, prop, action)) != null) {
            throw new IllegalStateException("Duplicate mascot: " + id);
        }
    }

    public static Collection<Entry> all() {
        return Collections.unmodifiableCollection(entries.values());
    }

    public static Entry get(String id) {
        return entries.get(id);
    }

    public static SpectreMascotRig.Role coreRole(String id) {
        return switch (id) {
            case "idle" -> SpectreMascotRig.Role.IDLE;
            case "freecam" -> SpectreMascotRig.Role.FREECAM;
            case "builder" -> SpectreMascotRig.Role.BUILDER;
            case "orders" -> SpectreMascotRig.Role.ORDERS;
            case "fly" -> SpectreMascotRig.Role.FLIGHT;
            case "speed" -> SpectreMascotRig.Role.MOVEMENT;
            case "kill-aura" -> SpectreMascotRig.Role.COMBAT;
            case "friend-guard" -> SpectreMascotRig.Role.GUARD;
            case "speed-mine" -> SpectreMascotRig.Role.MINING;
            case "auto-eat" -> SpectreMascotRig.Role.FOOD;
            case "spotify-hud" -> SpectreMascotRig.Role.MUSIC;
            case "sus-chunk-finder" -> SpectreMascotRig.Role.SCOUT;
            default -> SpectreMascotRig.Role.ACTIVE;
        };
    }

    public static boolean custom(String id) {
        return SpectreMascotCatalog.coreRole(id) == SpectreMascotRig.Role.ACTIVE && entries.containsKey(id);
    }

    static {
        SpectreMascotCatalog.add("aim-assist", "Aim Assist", "Dart and target", "Tracks the target, then throws a dart");
        SpectreMascotCatalog.add("anchor-macro", "Anchor Macro", "Charged anchor cube", "Loads a glowing charge into an anchor");
        SpectreMascotCatalog.add("crystal-macro", "Crystal Macro", "Crystal placement tile", "Lowers a crystal onto a marked tile");
        SpectreMascotCatalog.add("crystal-aura", "Crystal Aura", "Orbiting crystal trio", "Conducts three crystals around one hand");
        SpectreMascotCatalog.add("triggerbot", "Triggerbot", "Trigger remote", "Squeezes a trigger after its indicator lights");
        SpectreMascotCatalog.add("kill-aura", "Kill Aura", "Boxing gloves", "Alternates short left and right jabs");
        SpectreMascotCatalog.add("shield-breaker", "Shield Breaker", "Axe and cracked shield", "Taps an axe into a shield seam");
        SpectreMascotCatalog.add("mace", "Mace", "Heavy mace", "Raises the mace, then lets its weight settle");
        SpectreMascotCatalog.add("hovertotem", "Hover Totem", "Totem and pointer", "Moves a pointer onto a floating totem");
        SpectreMascotCatalog.add("fastxp", "FastXP", "Experience bottle", "Tilts a bottle and pours glowing droplets");
        SpectreMascotCatalog.add("autoinvtotem", "Auto Inventory Totem", "Totem backpack", "Pulls a spare totem out of a backpack");
        SpectreMascotCatalog.add("w-tap-recode", "W Tap Recode", "W keycap", "Presses and releases a large W key");
        SpectreMascotCatalog.add("crystal-optimizer", "Crystal Optimizer", "Crystal wrench", "Turns a wrench around a crystal");
        SpectreMascotCatalog.add("friend-guard", "Friend Guard", "Friend shield", "Raises a green shield to guard a friend");
        SpectreMascotCatalog.add("spear-swap", "Spear Swap", "Spear", "Rolls the spear grip between his hands");
        SpectreMascotCatalog.add("legit-auto-tool", "Legit Auto Tool", "Tool belt", "Selects a hammer from a compact tool belt");
        SpectreMascotCatalog.add("auto-clicker", "Auto Clicker", "Mouse", "Alternates presses on the mouse buttons");
        SpectreMascotCatalog.add("auto-eat", "Auto Eat", "Cookie", "Brings a cookie toward his face");
        SpectreMascotCatalog.add("auto-replenish", "Auto Replenish", "Refill crate", "Transfers a small cube into an open crate");
        SpectreMascotCatalog.add("auto-reconnect", "Auto Reconnect", "Disconnected plug", "Guides two cable ends back together");
        SpectreMascotCatalog.add("anti-vanish", "Anti Vanish", "Ghost detector lens", "Reveals a faint silhouette under a lens");
        SpectreMascotCatalog.add("player-detection", "Player Detection", "Antenna receiver", "Raises a receiver as its signal bars pulse");
        SpectreMascotCatalog.add("auto-relog", "Auto Relog", "Revolving doorway", "Turns a little doorway through a full cycle");
        SpectreMascotCatalog.add("anti-trap", "Anti Trap", "Chain cutters", "Closes pliers on a chain link");
        SpectreMascotCatalog.add("air-stuck", "Air Stuck", "Ice clamp", "Holds perfectly still inside an icy clamp");
        SpectreMascotCatalog.add("spawner-protect", "Spawner Protect", "Locked spawner cage", "Clicks a padlock onto the cage");
        SpectreMascotCatalog.add("staff-list", "Staff List", "Staff badge roster", "Reads a badge roster and checks its rows");
        SpectreMascotCatalog.add("player-bypass", "Player Bypass", "Visitor pass", "Slides a visitor pass through a gate");
        SpectreMascotCatalog.add("netherite-finder", "Netherite Finder", "Metal detector", "Sweeps a detector coil near the hem");
        SpectreMascotCatalog.add("render-distance-toggle", "Render Distance Toggle", "Extendable telescope", "Extends and retracts its tube");
        SpectreMascotCatalog.add("home-meta", "Home Meta", "House keychain", "Turns a key beneath its little house charm");
        SpectreMascotCatalog.add("trident-util", "Trident Util", "Trident sling", "Tightens a sling around a trident");
        SpectreMascotCatalog.add("quantum", "Quantum", "Split prism", "Separates and rejoins two halves of a prism");
        SpectreMascotCatalog.add("render-util", "Render Util", "Block caliper", "Measures a block with sliding caliper jaws");
        SpectreMascotCatalog.add("donut-nofall", "Donut NoFall", "Parachute", "Opens a small canopy above his head");
        SpectreMascotCatalog.add("speed-mine", "Donut Speed Mine", "Pickaxe", "Makes short rhythmic mining strokes");
        SpectreMascotCatalog.add("amethyst-bypass", "Amethyst Bypass", "Geode and chisel", "Chips the edge of a purple geode");
        SpectreMascotCatalog.add("freecam", "Freecam", "Selfie camera", "Extends the selfie stick, poses and winks");
        SpectreMascotCatalog.add("spam", "Spam", "Megaphone", "Pulses small speech rings from a megaphone");
        SpectreMascotCatalog.add("coord-snapper", "Coord Snapper", "GPS recorder", "Pins a position on a handheld coordinate display");
        SpectreMascotCatalog.add("chat-macro", "Chat Macro", "Speech keyboard", "Taps a key and releases a speech bubble");
        SpectreMascotCatalog.add("name-protect", "Name Protect", "Identity mask", "Draws a mask over an identification card");
        SpectreMascotCatalog.add("no-inv-leak", "No Inv Leak", "Zipped inventory pouch", "Closes a zipper and secures a small lock");
        SpectreMascotCatalog.add("fake-stats", "Fake Stats", "Score medal", "Flips a medal beside a changing score panel");
        SpectreMascotCatalog.add("weather-notifier", "Weather Notifier", "Umbrella", "Opens the umbrella beneath a tiny rain cloud");
        SpectreMascotCatalog.add("fly", "Fly", "Aviator goggles", "Adjusts the goggles and stretches an arm forward");
        SpectreMascotCatalog.add("auto-walk", "Auto Walk", "Hiking boots and trail map", "Steps slowly while checking a trail map");
        SpectreMascotCatalog.add("auto-jump", "Auto Jump", "Pogo stick", "Bounces with the pogo spring");
        SpectreMascotCatalog.add("click-tp", "Click TP", "Portal pointer", "Points a wand through a small portal");
        SpectreMascotCatalog.add("boat-fly", "Boat Fly", "Flying boat", "Banks a little boat with paper wings");
        SpectreMascotCatalog.add("boat-noclip", "Boat Noclip", "Ghost boat bottle", "Guides a tiny boat through a transparent bottle");
        SpectreMascotCatalog.add("elytra-fly", "Elytra Fly", "Elytra wings", "Opens and flaps two elytra panels");
        SpectreMascotCatalog.add("elytra-swap", "Elytra Swap", "Wing hanger", "Unhooks a wing from a clothes hanger");
        SpectreMascotCatalog.add("entity-control", "Entity Control", "Reins", "Tugs alternating sides of a pair of reins");
        SpectreMascotCatalog.add("entity-speed", "Entity Speed", "Carrot on a stick", "Dangles a carrot forward and back");
        SpectreMascotCatalog.add("jesus", "Jesus", "Surfboard", "Balances a small surfboard over ripples");
        SpectreMascotCatalog.add("sneak", "Sneak", "Soft slippers", "Makes slow alternating tiptoe steps");
        SpectreMascotCatalog.add("speed", "Speed", "Red running shoes", "Jogs rapidly with alternating foot and arm movement");
        SpectreMascotCatalog.add("spider", "Spider", "Suction cups", "Alternates attaching and peeling wall cups");
        SpectreMascotCatalog.add("sprint", "Sprint", "Relay baton and stopwatch", "Pumps a relay baton while checking a stopwatch");
        SpectreMascotCatalog.add("no-jump-delay", "No Jump Delay", "Coil spring", "Compresses a spring and releases it quickly");
        SpectreMascotCatalog.add("trident-boost", "Trident Boost", "Rocket trident", "Pulses a small jet from the trident tail");
        SpectreMascotCatalog.add("slow-swing", "Slow Swing", "Pendulum", "Guides a slow pendulum through a wide arc");
        SpectreMascotCatalog.add("swing-animation", "Swing Animation", "Conductor baton", "Conducts a smooth figure-eight gesture");
        SpectreMascotCatalog.add("hand-pose", "Hand Pose", "Pose mannequin hand", "Folds and unfolds its articulated fingers");
        SpectreMascotCatalog.add("hand-aura", "Hand Aura", "Magic gauntlet", "Rolls a glowing ring around a gauntlet");
        SpectreMascotCatalog.add("skin-change", "Skin Change", "Theater mask pair", "Alternates two small character masks");
        SpectreMascotCatalog.add("spawner-notifier", "Spawner Notifier", "Cage bell", "Rings a bell hanging from a spawner cage");
        SpectreMascotCatalog.add("sus-chunk-finder", "Sus Chunk Finder", "Binoculars", "Raises binoculars and scans for a base");
        SpectreMascotCatalog.add("chunk-scanner", "Chunk Scanner", "Sonar tablet", "Sweeps a scan line across a chunk grid");
        SpectreMascotCatalog.add("prime-chunk-finder", "Prime Chunk Finder", "Amethyst compass", "Rotates a compass needle toward an amethyst shard");
        SpectreMascotCatalog.add("block-entity-debug", "Block Entity Debug", "Block stethoscope", "Listens to a block with a stethoscope");
        SpectreMascotCatalog.add("light-debug", "Light Debug", "Bulb meter", "Turns a light bulb beside a measuring gauge");
        SpectreMascotCatalog.add("fullbright", "Fullbright", "Flashlight", "Sweeps a soft cone of light");
        SpectreMascotCatalog.add("esp", "ESP", "Tracking visor", "Tracks a little player silhouette with a visor reticle");
        SpectreMascotCatalog.add("glow-esp", "Glow ESP", "Neon frame", "Traces a glowing frame around a small silhouette");
        SpectreMascotCatalog.add("nametags", "Nametags", "Label maker", "Feeds a name strip from a label printer");
        SpectreMascotCatalog.add("spawner-nametags", "Spawner Nametags", "Cage flag", "Unrolls a name pennant above a cage");
        SpectreMascotCatalog.add("block-esp", "Block ESP", "Wire specimen cube", "Rotates a cube inside a wire outline");
        SpectreMascotCatalog.add("block-overlay", "Block Overlay", "Block stencil", "Slides a translucent stencil over a block");
        SpectreMascotCatalog.add("storage-esp", "Storage ESP", "Treasure chest", "Opens a chest and peeks inside");
        SpectreMascotCatalog.add("freelook", "Freelook", "Periscope", "Turns the periscope head while his body stays still");
        SpectreMascotCatalog.add("hole-esp", "Hole ESP", "Inspection ladder", "Lowers a tiny ladder into a marked hole");
        SpectreMascotCatalog.add("pearl-trajectory", "Pearl Trajectory", "Pearl slingshot", "Pulls back a pearl and previews its arc");
        SpectreMascotCatalog.add("trajectories", "Trajectories", "Bow and arrow", "Draws a bow along a dotted trajectory");
        SpectreMascotCatalog.add("item-esp", "Item ESP", "Loot magnet", "Pulls a small item toward a horseshoe magnet");
        SpectreMascotCatalog.add("xray", "Xray", "Xray plate", "Slides a bone silhouette into an Xray viewer");
        SpectreMascotCatalog.add("no-render", "No Render", "Eraser", "Wipes a small cube from a display");
        SpectreMascotCatalog.add("custom-fov", "Custom Fov", "Fisheye lens", "Expands and narrows the lens aperture");
        SpectreMascotCatalog.add("zoom", "Zoom", "Magnifying glass", "Moves the lens nearer and farther");
        SpectreMascotCatalog.add("custom-crosshair", "Custom Crosshair", "Reticle jig", "Adjusts four reticle arms with a small dial");
        SpectreMascotCatalog.add("custom-glint", "Custom Glint", "Polishing gem", "Buffs a jewel to reveal a traveling glint");
        SpectreMascotCatalog.add("hit-particles", "Hit Particles", "Confetti popper", "Pops short colorful bursts from a small tube");
        SpectreMascotCatalog.add("target-esp", "Target ESP", "Laser target marker", "Moves a laser dot around a target dummy");
        SpectreMascotCatalog.add("totem-spirit", "Totem Spirit", "Winged totem", "Lifts a totem as its small wings unfold");
        SpectreMascotCatalog.add("particles", "Particles", "Snow globe", "Shakes a globe and watches its motes settle");
        SpectreMascotCatalog.add("motion-blur", "Motion Blur", "Pinwheel", "Spins a pinwheel with translucent trailing spokes");
        SpectreMascotCatalog.add("atmosphere", "Atmosphere", "Cloud jar", "Turns a jar holding a tiny cloud");
        SpectreMascotCatalog.add("color-grading", "Color Grading", "Color swatch fan", "Fans colored swatches open and closed");
        SpectreMascotCatalog.add("jump-circles", "Jump Circles", "Hula hoop", "Raises and lowers a hoop beneath the hem");
        SpectreMascotCatalog.add("pharaoh-headdress", "Spectral Hood", "Ghost hood", "Pulls on a ghost hood with glowing eyes");
        SpectreMascotCatalog.add("character-3d", "3D Character", "Marionette", "Moves a tiny figure with puppet strings");
        SpectreMascotCatalog.add("floating-relics", "Spectral Wisps", "Ghost wisps", "Ghosts and stars drift around the mascot");
        SpectreMascotCatalog.add("time-changer", "Time Changer", "Pocket watch", "Turns the hands of an open pocket watch");
        SpectreMascotCatalog.add("low-health-warning", "Low Health Warning", "First-aid kit", "Opens a medical kit and lifts a bandage");
        SpectreMascotCatalog.add("hud", "HUD", "HUD monitor", "Moves small widgets around a monitor");
        SpectreMascotCatalog.add("spotify-hud", "Media Player", "Headphones", "Nods to a rhythm with a floating music note");
        SpectreMascotCatalog.add("region-map", "Region Map", "Folded map", "Unfolds a map and traces its route");
        SpectreMascotCatalog.add("hive-map", "Hive Map", "Terrain layers", "Rotates a floating chunk and peels back its underground layers");
        SpectreMascotCatalog.add("radar", "Radar", "Radar dish", "Turns a radar dish through a slow sweep");
        SpectreMascotCatalog.add("hotkeys", "Hotkeys", "Shortcut keyboard", "Presses a short sequence of three keys");
        SpectreMascotCatalog.add("builder", "Builder", "Construction hard hat", "Lifts the hard hat from his hand onto his head");
        SpectreMascotCatalog.add("tracers", "Tracers", "Thread spool", "Draws a bright thread from a spool to a marker");
        SpectreMascotCatalog.add("performance", "Performance", "Chip cooling fan", "Spins a cooling fan above a microchip");
        SpectreMascotCatalog.add("discord-presence", "Discord Presence", "Gamepad chat badge", "Taps a gamepad as a chat badge pops up");
    }

    @Environment(value=EnvType.CLIENT)
    public record Entry(String id, String name, String prop, String action) {
    }
}

