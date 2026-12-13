**THIS MOD IS UNDER DEVELOPMENT. PLEASE REPORT BUGS AND USEFUL FEEDBACK.**

# Android Optimizer

**Android Optimizer** is a client-side NeoForge 1.21.1 mod that makes Minecraft lighter on ARM64 Android devices (PojavLauncher, Amethyst). It stays inactive on PC unless you force it in the settings.

## What's new in 1.1.0

The mod was rewritten from scratch.

- New mobile settings screen with tabs, large touch targets, drag to scroll, switches and sliders.
- Texture halving for block and item sprites to save memory.
- Chunk upload throttle and section buffer limit to avoid stutter and memory spikes.
- Block entity culling and an adaptive frame budget.
- Fixes and load reduction for Create and Sable.
- Update alert on the title screen.
- Every option can be turned off.

## Features

- **Android detection:** optimizations are enabled only on ARM64 Android.
- **SoC profiles:** render distance picked from your chip (29 known SoCs). You can also choose a chip manually.
- **Render tweaks at launch:** no clouds, no entity shadows, flat lighting, minimal particles, fewer mipmaps, no rain or snow.
- **Frame budget:** measures the average frame time and lowers the draw range of block entities when the game slows down.
- **Memory guard:** watches heap usage against a soft and a critical threshold and reduces the load before the system kills the app.
- **Heat guard:** reads the device temperature and reduces the load when it gets hot.
- **Texture halving:** halves the resolution of block and item textures.
- **Chunk upload throttle:** limits the number of chunk uploads per frame.
- **Big core affinity:** keeps the game threads on the fast cores of the chip.
- **Freeze monitor:** detects and reports long freezes.
- **Create and Sable tweaks:** goggle overlay culling, fewer Create particles and ambient effects, Sable physics and network fixes.
- **HUD:** FPS, memory, temperature, load level and chip.

## Configuration

Everything can be changed in the in-game settings screen or in `config/androidopt-client.toml`.

## Compatibility and recommendations

- **Loader:** NeoForge 1.21.1.
- Works best alongside [ModernFix](https://modrinth.com/mod/modernfix) and [FerriteCore](https://modrinth.com/mod/ferrite-core).

## Disclaimer

Gains vary a lot depending on your device, Android version and modpack.

## License

All Rights Reserved.
