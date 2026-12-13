# Contributing

Java 21, NeoForge 1.21.1. Build with `./gradlew build`.

```
src/main/java/fr/eaielectronic/androidopt/
├── AndroidOptMod.java   entry point
├── Config.java          every option
├── Device.java          Android and chip detection
├── client/              budget, memory, heat, HUD, tweaks, settings, updates
└── mixin/               block entity culling, frame timing, weather
```

Keep files short, functions small, comments rare. Language files are generated, not hand-edited.
