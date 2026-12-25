# Rainbow ESP (Fabric, Minecraft 1.21.11)

See mobs through walls in your own single-player world.

## Build the jar

On your computer (needs JDK 21 and Gradle 9.2 or newer):

    gradle build

The mod is `build/libs/rainbowesp-1.0.0.jar` (not the `-sources` one).

No installs: upload this folder to a GitHub repository (keep the `.github` folder),
open the Actions tab, and download `rainbowesp-jar` from the finished run.

## Install

1. Install Fabric Loader 0.18.1 or newer for Minecraft 1.21.11.
2. Put Fabric API for 1.21.11 and the Rainbow ESP jar in your `mods` folder.

## Use

- Press the **Apps / Menu** key (next to right Ctrl) to open the menu.
- Change it in Options > Controls > Key Binds > Rainbow ESP.
- No Apps key on your keyboard? Bind any other key there.
- "Toggle ESP" is an optional second key, unbound by default.

## Limits

- Works only in single-player. It switches off on servers and when you Open to LAN.
- Range is everything inside your render distance. Unloaded chunks have no mobs to show.
- If a far mob does not appear right after enabling, walk a few blocks.
