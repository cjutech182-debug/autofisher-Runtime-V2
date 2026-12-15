# AutoFisher (Fabric, Minecraft Java 26.3)

Client-side only. Hold a rod, press **O**, cast once. It reels in on the bite and recasts.
Rebind the key under Options > Controls > Key Binds > Miscellaneous.

## Build
Needs JDK 25.

    ./gradlew build        (Windows: gradlew.bat build)

The jar is in `build/libs/` (use the one WITHOUT `-sources`). Put it in `.minecraft/mods`
with Fabric Loader 0.20.1+ and Fabric API for 26.3.

## Tuning
Reaction delays are constants at the top of `AutoFisherClient.java`.

## If the build fails
These are the three spots most likely to differ between 26.x snapshots:
- `player.swing(hand, SwingAnimation.DEFAULT, false)`: delete the line, the mod works without the arm swing.
- `mc.gui.setOverlayMessage(...)`: delete it or use `player.sendSystemMessage(...)`.
- `@Accessor("biting")`: the private field in `FishingHook`.

Many servers ban auto-fishing. Check the rules before using it online.
