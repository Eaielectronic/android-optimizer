# Android Optimizer

NeoForge 1.21.1 client mod that makes Minecraft lighter on Android (Amethyst / PojavLauncher). It stays inactive on PC unless forced in the settings.

## Features
- **Render tweaks at launch:** render distance picked from your chip (29 known SoCs), no clouds, no entity shadows, flat lighting, minimal particles, fewer mipmaps.
- **Frame budget:** measures the average frame time and lowers the draw range of block entities when the game slows down.
- **Memory guard:** lowers the load above a soft heap threshold and forces a cleanup above a critical one.
- **Heat guard:** reads the device temperature and reduces the load when it gets hot.
- **HUD:** FPS, memory, temperature and load level.
- **Update alert:** a banner on the title screen when a newer version is published (Open Modrinth, Remind me later, Don't remind me).
- **Mobile settings screen:** large touch targets, drag to scroll, switches and sliders.

## Install
Download the jar from [GitHub Releases](https://github.com/Eaielectronic/android-optimizer/releases) or Modrinth and put it in your `mods` folder.

## Build
```
./gradlew build
```
The jar is written to `build/libs/` (bump `mod_version` in `gradle.properties` to publish a GitHub release automatically).

## Update alerts
The mod reads `latest.json` at the root of this repository: `{ "version": "x.y.z", "url": "modrinth page" }`. Bump it when a version is published.

## License
MIT
