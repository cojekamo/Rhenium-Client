# SeedCrackerX for Minecraft 26.4.1

This folder contains the reproducible build recipe for a Minecraft 26.4.1 / Java 25 port of [19MisterX98/SeedcrackerX](https://github.com/19MisterX98/SeedcrackerX).

The upstream project currently targets Minecraft 26.3. The workflow checks out the upstream source, updates the Fabric toolchain and dependency versions for 26.4.1, updates the mod's Minecraft version constraint, and compiles it with Java 25.

## Build

Open **Actions → SeedCrackerX 26.4.1 build → Run workflow**. The resulting `seedcrackerX-*.jar` is uploaded as the `seedcrackerx-mc-26.4.1` workflow artifact.

## Target toolchain

- Minecraft: 26.4.1
- Java: 25
- Fabric Loader: 0.20.1
- Fabric API: 0.170.1+26.4.1
- Fabric Loom: 1.19
- Cloth Config: 26.4.173

This is an isolated build recipe; it does not replace or modify the Rhenium Client release or its existing source archive. The build workflow is the compatibility test: a successful Gradle build confirms compilation, not in-game runtime behavior. Test the produced JAR in a disposable 26.4.1 Fabric instance before using it on a live world/server.


## Latest build

The Java 25 / Minecraft 26.4.1 Gradle build passed in GitHub Actions on 2026-12-29.

- [Successful build and downloadable artifact](https://github.com/cojekamo/Rhenium-Client/actions/runs/52583176822)
- Artifact: `seedcrackerx-mc-26.4.1`

## Important 26.4 protocol/API changes

Minecraft 26.4 no longer includes the hashed world seed in `CommonPlayerSpawnInfo`. This port therefore removes the old automatic hashed-seed capture and database lookup rather than pretending the packet still contains it. The old custom no-depth marker renderer also depends on render-pipeline APIs removed from this target; marker drawing is currently disabled in this compile-first port. Finder processing and the core cracking sources compile, but these two features need a proper 26.4-specific implementation and in-game testing before calling the port feature-complete.
