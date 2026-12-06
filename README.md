# Peand (v1.0.0 — Fabric 1.21.11)

Client-side Fabric mod for Minecraft 1.21.11.

## Behavior
1. Hold right-click (`key.use`) to throw an **Ender Pearl**.
2. Switch hotbar slots to a **Wind Charge** while still holding right-click.
3. The first Wind Charge is thrown immediately with `rightClickDelay = 0` (no 4-tick held-use delay).
4. After that 1 Wind Charge is thrown (or if right-click is released), normal Minecraft tick delay (`4` ticks) resumes.

## Building
Requires **Java 21** and **Gradle 9.2+**:

```bash
gradle build
```

The compiled mod JAR will be in `build/libs/peand-1.0.0.jar`. Copy it into your `.minecraft/mods/` folder alongside Fabric API for 1.21.11.
