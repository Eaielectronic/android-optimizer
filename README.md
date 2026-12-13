# Android Optimizer

**Boost Minecraft Java on Android.**

> This mod is under development. Please report bugs and useful feedback in the [issue tracker](https://github.com/Eaielectronic/android-optimizer/issues).

Android Optimizer is a client-side NeoForge 1.21.1 mod that improves performance on ARM64 Android devices (PojavLauncher, Amethyst). It stays inactive on PC unless forced in the settings.

## How it works

The mod detects an ARM64 Android environment. When detected, it applies optimizations tailored to mobile SoCs and to Android's memory constraints.

## Key features

- **ARM64 detection:** mobile optimizations are enabled only on Android.
- **SoC profiles:** render distance and frame rate targets picked from your chip (29 known Snapdragon and other mobile SoCs).
- **Render tweaks at launch:** no clouds, no entity shadows, flat lighting, minimal particles, fewer mipmaps.
- **Frame budget:** measures the average frame time and lowers the draw range of block entities when the game slows down.
- **Memory guard:** watches heap usage, lowers the load above a soft threshold and forces a cleanup above a critical one, to avoid GC spikes and Android killing the app.
- **Heat guard:** reads the device temperature and reduces the load when it gets hot.
- **Texture halving:** reduces the resolution of block and item textures to save memory.
- **Compatibility tweaks:** reduced client-side load for Create and Sable.
- **HUD:** FPS, memory, temperature and load level.
- **Update alert:** a banner on the title screen when a newer version is published (Open Modrinth, Remind me later, Don't remind me).
- **Mobile settings screen:** tabs, large touch targets, drag to scroll, switches and sliders.

## Configuration

Every feature can be changed in the in-game settings screen or in `config/androidopt-client.toml`.

## Compatibility and recommendations

- **Loader:** NeoForge 1.21.1.
- **Recommended additions:** works best alongside [ModernFix](https://modrinth.com/mod/modernfix) and [FerriteCore](https://modrinth.com/mod/ferrite-core).

## Install

Download the jar from [Modrinth](https://modrinth.com/mod/android-optimizer) or [GitHub Releases](https://github.com/Eaielectronic/android-optimizer/releases) and put it in your `mods` folder.

## Disclaimer

Performance gains vary a lot depending on your device, Android version and modpack.

## Build

```
./gradlew build
```

The jar is written to `build/libs/`. Bump `mod_version` in `gradle.properties` and push to main to publish a GitHub release automatically.

## Update alerts

The mod reads `latest.json` at the root of this repository: `{ "version": "x.y.z", "url": "modrinth page" }`. Bump it once the new version is published on Modrinth.

## License

All Rights Reserved.
