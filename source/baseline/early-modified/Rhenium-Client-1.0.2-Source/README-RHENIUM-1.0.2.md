# Rhenium-Client v1.0.2 — final test release (source patch)

This archive is based on the supplied `donut-client-4.0-Source.zip` CFR 0.152 decompiled Java tree. It is not a runnable Fabric mod or a complete Gradle project. The original source package, config paths, internal mod/resource ID (`donut`), keybinding identifiers, and unrelated modules are retained for compatibility. No external update server or report endpoint is included.

## Changes
- Existing workspace rebranded to Rhenium, with version 1.0.2 in its header and the supplied static logo in place of the spinning donut. The small header icon is cropped from the same supplied image. The original UI layout and palette are retained.
- Centered category, navigation, footer, button and toggle labels using the existing workspace font scale. Shortened the left sidebar by 10 layout pixels to leave an 8-pixel gap above the footer. Category row spacing responds to available height; the new icon row has hover labels.
- Freecam preserves the original player view direction; a held physical left mouse button mines through the real player's normal block raycast and interaction manager, using vanilla interaction reach. The detached camera's target remains blocked. Mining stops on mouse release, focus loss, GUI, pause, or Freecam exit. Sneak held when enabling Freecam is latched until exit; normal input is restored afterward. The existing camera rendering is preserved, with body culling limited to when the camera is inside the player bounds.
- Friends icon uses the existing persistent Crystal Aura friends editor. Aim Assist, Triggerbot and Player ESP skip explicitly listed players. Crystal Aura and Anchor Macro pause while a listed friend is within 24 blocks of the real player (conservative local safeguard, not guaranteed explosion immunity; manual vanilla actions are unchanged). Triggerbot's separate teammate option remains available.
- Debugging icon saves a local text report to `rhenium-reports/`, including version, Java version, Minecraft version, time and user-entered reproduction notes. Nothing is sent remotely.
- Updates icon displays the v1.0.2 changelog and opens the instance mods folder for manual installation. No automatic download, release discovery or live JAR replacement is implemented because no trusted release URL or update service was provided.

## Integrate into the original build
1. Start with the original complete Fabric project and its exact Minecraft version, mappings, Java toolchain and dependencies. This dump uses intermediary class and method names rather than ordinary mapped source. A source project using named mappings must remap the changes or port them to its corresponding names. Decompiled code may also need repair.
2. Merge the changed Java sources into the existing Java source root and merge `assets/donut/textures/gui/rhenium_logo.png` and `rhenium_icon.png` into the existing resources root. Keep the existing fonts, shaders, language files, mixin configuration, and other resources. Do not replace them with only the supplied two PNGs.
3. In the original `fabric.mod.json`, set `name` to `Rhenium-Client` and `version` to `1.0.2` (or its existing Gradle version substitution). Keep the existing mod ID, entrypoint and mixin declarations. Set the build artifact name to `Rhenium-Client` and version to `1.0.2` in the original build configuration; target output is `Rhenium-Client-1.0.2.jar`.
4. Build using the original Gradle wrapper, and run in a private test world. The uploaded archive does not include that wrapper, Gradle build files, `fabric.mod.json`, mixin JSONs, original textures/fonts/shaders or the original compiled JAR. Consequently no runnable JAR or in-game verification is supplied here.

## Suggested acceptance tests
- Open the existing menu with its current bind. Verify branding, static logo, category and control alignment, sidebar gap and hover labels at several resolutions and UI scales.
- In a private test world, face a reachable block, enable Freecam, look elsewhere and hold left click: only the block in front of the real player should mine. Out-of-reach blocks must not mine. Release left click, open a screen, lose focus or disable Freecam and verify mining stops. Test normal mining afterward.
- Hold sneak while toggling Freecam, release the key, check that the real player remains sneaking. Fly away from the player and verify the body is visible; disable and verify normal movement/sneak control is restored.
- Add/remove a friend, reopen the screen, check persistence, test targeting and visual exclusions and the explosive-module pause using a consenting player in a private world.
- Save a sample bug report, inspect its contents and confirm no automatic upload. Check Updates changelog and the mods-folder button.
