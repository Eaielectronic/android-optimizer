# Changelog

## 1.2.1
- Fixed stutters: the memory watchdog no longer forces full GC by default. Each forced GC could freeze the game for seconds.
- New option "Force memory cleanup" (off by default), only for games that crash from lack of memory.
- Tip: with big modpacks, give the game enough heap (about 2 GB for 70 mods). A heap that is too tight causes full GC pauses.

## 1.2.0
- Big modpacks fit in less RAM: tested with 70 mods in multiplayer at 1.2 GB heap (0.94 GB live, about 2.9 GB total).
- Drops duplicate copies of jars nested in other mods (about 140 MB).
- Frees NeoForge mod scan data after loading (about 75 MB).
- Freezes textures: pixels are compressed in RAM after upload and thawed on access (about 75 MB).
- Cobblemon: models and animations load on first use (about 500 MB). Athena: load cache freed.
- JEI starts about twice as fast (tooltip search turned off).
- Animated texture blending and ambient block effects run less often (less CPU on the render thread).
- Memory watchdog no longer forces full GC in a loop (fewer stutters).
- HUD: discreet style, frame time, corner and offset options, F7 to show or hide. Mod info on the right side of F3.
- Freeze counter measures the whole frame, in game only, over the last 60 seconds.
- Fixed: Sable physics tweak removed (it never applied).

## 1.1.0
- Full rewrite: smaller code base, clear files, mobile settings screen.
- Update alert on the title screen (reads latest.json, opens Modrinth).
- Removed the NativeGL engine and all options that did nothing.
- Texture halving for block and item sprites, chunk upload throttle, block entity culling.
- Create and Sable tweaks, all options can be turned off.
- Jars are published on GitHub Releases and Modrinth.
