# Mixins

All injections live here. When Minecraft or a mod updates, check the target first.
Most injectors use `require = 0`, so a missing target is skipped instead of crashing.

| Folder | Mixin | Target | Method | Effect |
|---|---|---|---|---|
| render | BlockEntityCullMixin | BlockEntityRenderDispatcher | render(BlockEntity, float, PoseStack, MultiBufferSource) | Skips distant block entities |
| render | AmbientTickMixin | ClientLevel | animateTick | Runs ambient block effects less often |
| render | AnimationBlendMixin | SpriteContents$InterpolationData | uploadInterpolatedFrame | Blends animated textures less often |
| render | ChunkUploadMixin | SectionRenderDispatcher | uploadAllPendingUploads | Spreads chunk uploads over frames |
| render | FrameTimeMixin | LevelRenderer | renderLevel | Measures frame time |
| render | WeatherMixin | LevelRenderer | renderSnowAndRain | Hides rain and snow |
| memory | SectionBufferMixin | SectionBufferBuilderPool | allocate(int) | Caps the chunk buffer pool |
| memory | SpriteHalveMixin | SpriteContents | constructor | Halves big block and item textures |
| memory | AtlasFreezeMixin | TextureAtlas | upload | Freezes static sprites after upload |
| memory | SpriteFreezeMixin | SpriteContents | (interface) | Freezes all mip levels of a sprite |
| memory | NativeImageFreezeMixin | NativeImage | every `pixels` read, close | Compresses pixels, thaws on access |
| compat | CobblemonAnimMixin | Cobblemon BedrockAnimationRepository | loadAnimations | Indexes animations, parses on use |
| compat | CobblemonModelMixin | Cobblemon VaryingModelRepository | registerModels | Indexes models, bakes on use |
| compat | CobblemonResolverMixin | Cobblemon VaryingRenderableResolver | initialize | Keeps lazy models lazy |
| compat | CreateParticleMixin | Level | addParticle | Drops Create particles |
| compat | GoggleOverlayMixin | Create GoggleOverlayRenderer | renderOverlay | Hides far goggle overlays |
| compat | SableUdpMixin | Sable ClientboundSableUDPActivationPacket | handle | Keeps Sable on TCP |
