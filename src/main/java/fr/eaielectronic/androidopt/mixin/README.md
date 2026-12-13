# Mixins

All injections live here. When Minecraft or a mod updates, check the target first.
Every injector uses `require = 0`, so a missing target is skipped instead of crashing.

| Folder | Mixin | Target | Method | Effect |
|---|---|---|---|---|
| render | BlockEntityCullMixin | BlockEntityRenderDispatcher | render(BlockEntity, float, PoseStack, MultiBufferSource) | Skips distant block entities |
| render | ChunkUploadMixin | SectionRenderDispatcher | uploadAllPendingUploads | Spreads chunk uploads over frames |
| render | FrameTimeMixin | LevelRenderer | renderLevel | Measures frame time |
| render | WeatherMixin | LevelRenderer | renderSnowAndRain | Hides rain and snow |
| memory | SectionBufferMixin | SectionBufferBuilderPool | allocate(int) | Caps the chunk buffer pool |
| memory | SpriteHalveMixin | SpriteContents | constructor | Halves big block and item textures |
| compat | CreateParticleMixin | Level | addParticle | Drops Create particles |
| compat | GoggleOverlayMixin | Create GoggleOverlayRenderer | renderOverlay | Hides far goggle overlays |
| compat | SableUdpMixin | Sable ClientboundSableUDPActivationPacket | handle | Keeps Sable on TCP |
| compat | SablePhysicsMixin | Sable Rapier3D | initialize | Skips local physics on remote servers |
