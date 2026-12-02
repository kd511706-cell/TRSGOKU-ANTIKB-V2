ANTI-KB - Fabric 1.21.1

Client-side Fabric mod.
Keybinds:
- N: Toggle Anti-KB
- Numpad +: Open settings

Slider:
- 0% = remove the received local velocity impulse
- 100% = keep normal received velocity

Settings are saved to config/anti-kb.properties.

Install:
1. Install Fabric Loader for Minecraft 1.21.1.
2. Install Fabric API for 1.21.1.
3. Put the built JAR in .minecraft/mods.

This is client-side velocity scaling. Multiplayer servers remain authoritative and may correct movement,
so behavior can vary by server. This mod does not add server plugins or bypass server-side checks.
Build with Java 21: ./gradlew build
