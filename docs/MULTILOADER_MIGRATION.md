# Migrating a Fabric mod to Architectury (Fabric + NeoForge)

Notes from converting Remote Controlled from a single-loader Fabric mod (1.20.1) to an
Architectury multiloader project (Fabric + NeoForge, 1.21.1). Written so the same recipe can
be applied to other mods.

## The mental model

Architectury is two things, used together:

1. **Architectury Plugin/Loom (build-time)** — a Gradle setup with three modules:
   - `common/` — 95%+ of the mod. Compiles against Minecraft + a "fake" loader-neutral
     environment. Cannot touch loader-specific classes.
   - `fabric/` — the Fabric entrypoints + anything Fabric-specific. Depends on `common`.
   - `neoforge/` — same for NeoForge.
   Each platform jar is built by shading the transformed `common` output into the platform
   module (`transformProductionFabric` / `transformProductionNeoForge` + Shadow plugin).
2. **Architectury API (runtime dependency)** — cross-loader abstractions for the places the
   loaders genuinely differ: registration (`DeferredRegister`), events (`ClientGuiEvent`,
   etc.), creative tabs (`CreativeTabRegistry`). Only needed where you'd otherwise write
   per-loader code; vanilla-only code needs nothing.

You keep writing against Yarn mappings in every module — Architectury Loom remaps the
NeoForge production jar (NeoForge itself runs Mojang official names at runtime).

## Project layout

```
├── settings.gradle            includes common, fabric, neoforge; plugin repos
├── build.gradle               arch plugin + loom applied to subprojects, shared config
├── gradle.properties          all versions, enabled_platforms=fabric,neoforge
├── common/
│   ├── build.gradle
│   └── src/main/
│       ├── java/              almost everything
│       └── resources/         assets/, data/, mixins json, pack.mcmeta
├── fabric/
│   ├── build.gradle
│   ├── gradle.properties      loom.platform=fabric
│   └── src/main/
│       ├── java/...fabric/    ModInitializer, ClientModInitializer, TR Energy adapter
│       └── resources/         fabric.mod.json
└── neoforge/
    ├── build.gradle
    ├── gradle.properties      loom.platform=neoforge
    └── src/main/
        ├── java/...neoforge/  @Mod entry, FE capability adapter
        └── resources/META-INF/neoforge.mods.toml
```

Use `git mv src common/src` so history is preserved, then pull loader-specific files out.

## Version matrix used here (MC 1.21.1)

| Thing | Version | Where to check |
|---|---|---|
| architectury-plugin | 3.4-SNAPSHOT | maven.architectury.dev |
| dev.architectury.loom | 1.7-SNAPSHOT | maven.architectury.dev |
| Architectury API | 13.0.11 | `dev.architectury:architectury[-fabric/-neoforge]` |
| Yarn | 1.21.1+build.3 | meta.fabricmc.net |
| Fabric Loader | 0.16.14 | meta.fabricmc.net |
| Fabric API | 0.116.15+1.21.1 | maven.fabricmc.net |
| NeoForge | 21.1.248 | maven.neoforged.net/releases |
| Forge Config API Port | 21.1.6 | Fuzs' maven (raw.githubusercontent.com/Fuzss/modresources) |
| Shadow plugin | 8.1.1 (johnrengelman) | works with Gradle 8.9 |

Architectury API major version tracks Minecraft: 13.x = 1.21/1.21.1, 12.x = 1.20.4,
9.x = 1.20.1, etc.

## What went where (entrypoint mapping)

| Concern | Common | Fabric | NeoForge |
|---|---|---|---|
| Init | `RemoteControlled.init()` (plain static) | `ModInitializer` calls it | `@Mod` constructor calls it |
| Items | Arch `DeferredRegister`/`RegistrySupplier` | — | — |
| Creative tab | Arch `CreativeTabRegistry.appendStack` (suppliers!) | — | — |
| Config spec | `ModConfigSpec` (see below) | `NeoForgeConfigRegistry.INSTANCE.register(...)` | `modContainer.registerConfig(...)` |
| HUD | Arch `ClientGuiEvent.RENDER_HUD` handler | client entrypoint calls `init()` | `if (FMLEnvironment.dist == Dist.CLIENT)` calls `init()` |
| Item energy | value stored in CUSTOM_DATA component, managed by the item | adapter implementing TR `EnergyStorage` registered on `EnergyStorage.ITEM` | adapter implementing `IEnergyStorage` registered via `RegisterCapabilitiesEvent` on `Capabilities.EnergyStorage.ITEM` |
| Mixins | classes + `*.mixins.json` | listed in fabric.mod.json | `[[mixins]]` in neoforge.mods.toml |

## Config across loaders (Forge Config API Port)

NeoForge's config system (`net.neoforged.neoforge.common.ModConfigSpec`) is the shared
surface: it exists natively on NeoForge, and Forge Config API Port (FCAP) provides the
exact same classes on Fabric. So the whole config class lives in common:

- `common`: `modCompileOnly "fuzs.forgeconfigapiport:forgeconfigapiport-common-neoforgeapi:<v>"`
  (compile-time only; provides `ModConfigSpec` to javac)
- `fabric`: `modApi "fuzs.forgeconfigapiport:forgeconfigapiport-fabric:<v>"` (real runtime impl)
- `neoforge`: nothing — NeoForge ships it
- Registration is the only per-loader line (see table above). Same
  `config/<modid>-common.toml` file format on both loaders.

FCAP artifact naming (v21.x): `forgeconfigapiport-common-neoforgeapi` (ModConfigSpec flavor),
`forgeconfigapiport-common-forgeapi` (legacy ForgeConfigSpec flavor), plus per-loader
`-fabric` / `-forge` / `-neoforge`.

## Energy across loaders

There is no cross-loader energy abstraction (Architectury API doesn't cover it). The pattern
that works:

1. Store the energy value yourself in common code (here: a long in the vanilla
   `CUSTOM_DATA` component — no custom component registration needed, and vanilla's world
   upgrader migrates pre-1.20.5 item NBT into that component automatically).
2. Write one thin adapter per loader that exposes read/write to that value through the
   loader's energy API (Team Reborn Energy on Fabric, Forge Energy/FE on NeoForge).
3. Never implement a loader-specific interface (like TR's `SimpleEnergyItem`) on a class in
   common — the interface class won't exist on the other loader and the JVM will throw
   `NoClassDefFoundError` when loading your item class.

That last point generalizes: **common classes must not extend/implement/import anything from
fabric-api, TR Energy, or NeoForge** (except the FCAP config classes, which exist on both by
design). `@Environment` annotations from fabric-loader are fine — Architectury remaps them.

## Resource/data changes that bite in 1.21

- `data/<ns>/recipes/` → `data/<ns>/recipe/` (singular; silently not loaded otherwise).
- Recipe JSON result: `{"item": "id"}` → `{"id": "id"}` (1.20.5+).
- `pack.mcmeta` at the resources root of the *common* module (pack_format 34 for 1.21.1).
- fabric.mod.json moves to the fabric module; it can still reference the mixins json that
  lives in common (resources are merged into the final jar).

## Pitfalls found during this migration

(Every item below is something that actually failed or would have failed at runtime.)

- **Yarn + NeoForge needs a mappings patch layer.** The very first Gradle sync of the
  neoforge module died with `Failed to remap minecraft ... Unfixable conflicts` from
  tiny-remapper. NeoForge's patched Minecraft jar adds methods that collide when remapped
  with plain Yarn. Fix — layer Architectury's patch over yarn in *all* modules:

  ```groovy
  mappings loom.layered {
      it.mappings("net.fabricmc:yarn:${yarn_mappings}:v2")
      it.mappings("dev.architectury:yarn-mappings-patch-neoforge:1.21+build.6")
  }
  ```

  The patch artifact lives on maven.architectury.dev and is versioned per Minecraft version
  (`1.21+build.6` covers 1.21/1.21.1), independent of the yarn build.

- **Deferred registration**: on NeoForge, `RegistrySupplier.get()` throws before the registry
  event fires. Anything that runs at init time must pass suppliers, not resolved items —
  e.g. `CreativeTabRegistry.appendStack(tab, () -> new ItemStack(ITEM.get()))`, and
  capability registration must resolve items inside the event handler, not before.
  Custom creative tabs follow the same rule — build entries lazily:

  ```java
  DeferredRegister<ItemGroup> ITEM_GROUPS = DeferredRegister.create(MOD_ID, RegistryKeys.ITEM_GROUP);
  RegistrySupplier<ItemGroup> TAB = ITEM_GROUPS.register("my_tab", () ->
      CreativeTabRegistry.create(builder -> builder
          .displayName(Text.translatable("itemGroup.my_tab"))
          .icon(() -> new ItemStack(MY_ITEM.get()))
          .entries((context, entries) -> entries.add(MY_ITEM.get()))));
  ```

  (`.icon`/`.entries` run after registration, so `.get()` is safe inside them.)

- **Client mixins work cross-loader from common.** A mixin into a client class
  (`DrawContext` here, to overlay the bound block's icon on the item) lives in common's
  mixin package and goes in the `"client"` array of the mixins json — both loaders honor
  that split, and the dedicated server never loads it. MixinExtras annotations
  (`@ModifyExpressionValue`) also work on both loaders with zero setup: Fabric Loader
  bundles MixinExtras since 0.15, NeoForge bundles it since 1.20.4.

- **Verify mixin injection targets against BOTH jars.** NeoForge patches vanilla classes, so
  a target that exists in the Fabric-mapped jar can differ in the NeoForge-patched one. The
  named (yarn) jars land in `.gradle/loom-cache/minecraftMaven/**` (fabric/common) and
  `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/neoforge-*-minecraft-merged/**`
  (neoforge). `javap -c` + grep for the target invoke beats finding out at runtime.

- **`@Environment` in common is fine; loader APIs in common are not.** The
  `net.fabricmc.api.Environment` annotation comes from fabric-loader, which common compiles
  against, and Architectury's transformer rewrites it to NeoForge's `@OnlyIn` for the
  NeoForge jar. Actual API classes (Fabric API, TR Energy, NeoForge) must stay out of
  common (see the energy section).

## Patterns added later (features on top of the port)

- **Networking**: Architectury's `NetworkManager` wraps 1.20.5+ custom payloads. Define a
  `CustomPayload` record + `PacketCodec` in common, then
  `NetworkManager.registerReceiver(Side.C2S, ID, CODEC, receiver)` from **common init on both
  sides** — registering the receiver also registers the payload type for sending. Send with
  `NetworkManager.sendToServer(payload)`. Always re-validate on the server (never trust the
  packet).
- **Raw client input**: `ClientRawInputEvent.MOUSE_SCROLLED` (client, amountX, amountY) —
  return `EventResult.interruptFalse()` to swallow the event (e.g. stop the hotbar scroll).
- **Firing loader events from common**: to make claim/protection mods see a synthetic
  interaction, common code can't touch either event bus. Install a per-loader guard through
  a tiny functional interface: Fabric sets `UseBlockCallback.EVENT.invoker().interact(...)`,
  NeoForge sets `CommonHooks.onRightClickBlock(...).isCanceled()`. Common calls the guard.
- **Advancements without custom criteria**: JSONs use `"trigger": "minecraft:impossible"`
  and code calls `player.getAdvancementTracker().grantCriterion(entry, "granted")` at the
  right moment — no per-loader criterion registration, works everywhere. Note the datapack
  folder is `advancement/` (singular) since 1.21.
- **Datapack content only loads in-world** — a title-screen boot validates models/mixins but
  not recipes/advancements. Temporarily add
  `loom { runs { client { programArgs '--quickPlaySingleplayer', '<world>' } } }` to boot
  straight into a world and grep the log for `Parsing error` / the loaded counts.

## Verification checklist that caught real issues

1. `gradlew build` — all three modules compile, both platform jars produced.
2. `javap` the mixin targets in both named Minecraft jars (fabric + neoforge flavors).
3. `gradlew :fabric:runClient` — boot to title screen, grep the log for the mod's init line,
   mixin errors, missing models/textures.
4. `gradlew :neoforge:runClient` — same. NeoForge validates the mods.toml schema and config
   registration timing at boot, which no amount of compiling checks.
