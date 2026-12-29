# Sodium Client (Fabric 1.21.1)

A lightweight, client-side utility and HUD mod for **Minecraft 1.21.1 (Fabric)** designed to work seamlessly alongside **Sodium 0.6.x**.

## Features
- **HUD Overlay (`H` to toggle):** Shows FPS, XYZ coordinates, and whether Sodium is active. Automatically hides when F3 debug screen is open.
- **Fullbright (`G` to toggle):** Raises/resets client gamma.
- **Zoom (`C` to hold):** Smooth FOV zoom implemented via `GameRendererMixin` (Sodium-compatible).
- **JSON Config:** Saved automatically to `config/sodiumclient.json`.

## Project Structure
- `build.gradle` / `gradle.properties` — Fabric Loom 1.8, Java 21, Minecraft 1.21.1, Fabric API, and `modCompileOnly` Sodium 0.6.0.
- `src/main/java/com/example/sodiumclient/SodiumClientMod.java` — Client entrypoint, keybindings, and Sodium detection.
- `src/main/java/com/example/sodiumclient/hud/HudOverlay.java` — On-screen HUD renderer.
- `src/main/java/com/example/sodiumclient/config/ClientConfig.java` — Config loader/saver.
- `src/main/java/com/example/sodiumclient/mixin/GameRendererMixin.java` — FOV zoom mixin.

## Build
```bash
./gradlew build
```
The compiled JAR will be written to `build/libs/sodium-client-1.0.0.jar`. Place it in your Minecraft `mods/` folder alongside Fabric API and Sodium 0.6.x.
