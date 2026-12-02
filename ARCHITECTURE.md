# Architecture

Tricky Trials Backport puts 1.21 Tricky Trials and the drops after it, through 1.21.11, on 1.12.2. The plan is
[docs/PLAN.md](docs/PLAN.md); this file only says where things are.

Code: `src/main/java/com/exiledradio/trickytrialsbackport/`. Entry points: `TrickyTrialsBackport` (the `@Mod` class)
and `ModConfig` (`config/trickytrialsbackport.cfg`). Trial spawner and chamber JSON for packs goes in
`config/trickytrialsbackport/trials/` ([docs/TRIAL_CHAMBERS_MODPACKS.md](docs/TRIAL_CHAMBERS_MODPACKS.md)).

## Layout

| Class | Path | What it does |
| --- | --- | --- |
| `ModConfig` | `ModConfig.java` | One category per stream, each with an `enabled` switch (category list written by `tools/common/streams.py`) |
| `Content` | `common/Content.java` | Registration helpers and creative placement for every block and item |
| `ClientSetup` | `client/ClientSetup.java` | Client registration |
| `Owners` | `common/Owners.java` | Looks up other streams' and family owners' content by name |
| `NetworkHandler` | `network/NetworkHandler.java` | The packet channel; each stream has its own id block |
| `LookAndFeel` | `lookfeel/LookAndFeel.java` | 1.21's non-content changes through Core's presentation system |

Other top-level classes:

- `PatchCheck`: the release-jar check behind `tools/release/boot-server.sh`; loads every patched class with
  `-Dtrickytrialsbackport.loadPatched=true`.
- `TrickyTrialsBackport.BIOME_WEIGHTS`: registers this mod's biomes with Backport Core's one `biomes.weights` list and reads
  them (Core 1.6.0 `worldgen.BiomeWeights`, set on Core's Biome Weights page).

Shared classes in `common/` besides `Content` and `Owners`: `Guis` (the mod's one GUI handler), `WindBurst` and
`GustMessage` (wind charge bursts, used by breeze, mace and effects), `ItemTrigger` and `ValueTrigger` (advancement
triggers), `VanillaAdvancements` (1.21's additions to vanilla advancements), `building/` (shaped stairs and slabs).
`client/FallingLeafParticle` is the falling-leaves particle.

## Features

Each stream owns one package, one config category and one block of packet and entity ids ([docs/PLAN.md](docs/PLAN.md),
"Streams"). Stream notes are in [docs/streams/](docs/streams/).

| Package | What it is | Vanilla version |
| --- | --- | --- |
| `tuff` | Tuff sets | 1.21 |
| `copper` | 1.21's copper blocks, with copies of Caves & Cliffs' copper when it is missing | 1.21 |
| `breeze` | Breeze and wind charges | 1.21 |
| `bogged` | Bogged | 1.21 |
| `mace` | Mace, heavy core and the mace enchantments | 1.21 |
| `crafter` | Crafter | 1.21 |
| `trial` | Trial spawner, vault, trial keys, omens | 1.21 |
| `effects` | New effects and potions | 1.21 |
| `decor` | Paintings, banner patterns, music discs, sherds, trim templates | 1.21-1.21.7 |
| `chambers` | Trial chambers | 1.21 |
| `api` | `TrialChambersApi` and the trial spawner, vault and chamber events | - |
| `bundle` | Bundles | 1.21.2 |
| `palegarden` | Pale garden: pale oak wood set (`wood/`), boats (`boat/`), moss, eyeblossoms, creaking heart, the biome | 1.21.4 |
| `creaking` | Creaking | 1.21.4 |
| `resin` | Resin | 1.21.4 |
| `flora` | Spring plants: bush, firefly bush, cactus flower, dry grass, leaf litter, wildflowers | 1.21.5 |
| `animals` | Farm animal variants | 1.21.5 |
| `ghast` | Happy ghast, dried ghast, harnesses | 1.21.6 |
| `locator` | Locator bar | 1.21.6 |
| `coppergolem` | Copper golem, copper chests, statues | 1.21.9 |
| `coppergear` | Copper tools, armor, nugget, torch, bars, chains, lanterns | 1.21.9 |
| `shelf` | Shelves | 1.21.9 |
| `spear` | Spears and Lunge | 1.21.11 |
| `nautilus` | Nautilus and zombie nautilus | 1.21.11 |
| `mounts` | Mounts: parched, netherite horse armor, zombie horse | 1.21.11 |
| `tweaks` | Smaller changes to vanilla 1.12.2 things | 1.21-1.21.11 |
| `lookfeel` | Look and feel | - |
| `asm` | The coremod | - |
| `client` | Client setup | - |
| `common` | Shared registration and helpers | - |
| `network` | Packets | - |

Streams 26-32 of the plan (26.x) belong to Game Drops Backport, not this repo.

## What comes from Backport Core

From the imports of `com.exiledradio.backportcore` in `src/`:

- ownership: `ownership.BlockOwnership`, `ownership.ItemOwnership`
- structures (trial chambers): `structure.*` (jigsaw pools and pieces, templates, palettes, scattered placement,
  terrain adaptation), `locate.StructureLocate`, `terrain.TerrainHeights`, `terrain.WorldHeights`
- waterlogging: `waterlog.Waterloggable`, `waterlog.Waterlogging`
- copper: `copper.Oxidation`
- smithing: `smithing.ArmorTrims`, `smithing.SmithingTemplates`, `smithing.SmithingUpgrades`
- look system: `presentation.*` (`Presentation`, `Contribution`, `GameVersion`, `LoadingRevision`, `MenuMusic`,
  `Splashes`, `option.PresentationOption`)
- settings screen: `settings.Setting`
- creative tabs: `creative.CreativePlacement` ([docs/CREATIVE_TABS.md](docs/CREATIVE_TABS.md))
- boats: `boat.Boats`, `boat.ItemWoodBoat`, `boat.EntityWoodChestBoat`
- game events: `gameevent.*` (shelves)
- HUD: `hud.HudCompat` (locator bar)
- worldgen: `worldgen.FlatWorlds`, `compat.DynamicTrees`
- other: `block.ModernWall`, `trade.TradeRegistry`, `map.MapIcons`, `advancement.AllEffects`,
  `advancement.MonsterHunter`

[Core's API](https://github.com/ExiledRadio/BackportCore/blob/main/docs/API.md)

## Moving into Core 1.6.0

- Q1, mob-model and animation library (still testing, branch `claude/q1-model-lib`): the two copies of the
  keyframe animation code, `coppergolem/client/anim/` (with scale support) and `creaking/client/anim/` (adds
  `Posable` and the server-safe `PartPose`), move to Core's `client.anim`.
- Q2, coremod helpers (merged into Core's `release-1128`; this repo's `claude/q2-asm-helpers` not merged yet):
  `asm/Asm` is deleted and the transformers use Core's `asm.AsmUtil`; its `FLORA_HOOKS` moves to `TrickyTrialsCore`.
  `PatchCheck` calls Core's `util.PatchCheck.verifyPatchedClasses`.
- Q3, helpers (merged into Core's `release-1128`; this repo's `claude/q3-helpers` not merged yet): the pale oak set
  becomes a Core `wood.WoodSet` (`palegarden/wood/` `WoodSet`, `WoodKind`, `WoodBlocks`, `WoodSign`,
  `VanillaWoodRecipes` and `client/WoodSignRenderer` go); `palegarden/boat/BoatWood` goes and `BoatContent` uses
  Core's `boat.BoatItems`; `BiomeWeights` becomes Core's `worldgen.BiomeWeights`.

## Coremod

`asm/TrickyTrialsCore` is the loading plugin (named in the jar manifest, and by `-Dfml.coreMods.load` in the dev run
tasks). No MixinBooter. 11 transformers in `asm/` (`*Transformer.java`), sharing `asm/Asm`. Every patch is in
[docs/PATCHES.md](docs/PATCHES.md); a new target also goes into `PatchCheck`.

## Self-tests

Tests live in `src/selftest/java/com/exiledradio/trickytrialsbackport/selftest/` and are compiled in only when
`-Pselftest` has a value. The value is a stream name, a comma list, or `all`:

    ./gradlew runServer -Pselftest=all
    ./gradlew runServer -Pselftest=tuff
    ./gradlew runClient -Pselftest=client     (the client suite: ClientSelfTest, ClientScenes)

Then `python -I tools/check_assets.py` (0 errors). A run task rewrites `build/libs`, so `./gradlew build` comes after
the last test run; the release jar has no `/selftest/` entries.

- `tools/flat/selftest.sh [default|stone|decoration]`: the `flat` group in a fresh superflat world.
- `tools/release/boot-server.sh <server dir> <log> <jar>...`: boots release jars on a plain Forge server and checks
  `PATCHCHECK ok`.

## tools/

| Folder/script | What it does |
| --- | --- |
| `tuff/`, `copper/`, `breeze/`, `bogged/`, `mace/`, `crafter/`, `trial/`, `effects/`, `decor/`, `bundle/`, `palegarden/`, `creaking/`, `resin/`, `flora/`, `animals/`, `ghast/`, `locator/`, `coppergolem/`, `coppergear/`, `shelf/`, `spear/`, `nautilus/`, `mounts/`, `tweaks/`, `lookfeel/` | `generate.py`: asset generators for each stream, from the 1.21.11 jar |
| `chambers/` | `generate.py`: vanilla's trial chamber structures, pools, loot and names; `oracle/` and `oracle121.txt`: vanilla's chamber layout for a seed, to compare against |
| `coppergolem/animations.py` | Writes `CopperGolemAnimations.java` from 1.21.11's decompiled animation |
| `shelf/poplar.py` | Game Drops Backport's poplar shelf, from the 26.3 jar |
| `common/` | `streams.py`: the stream table behind `ModConfig`'s categories; `generate.py`: the shared lang lines |
| `lang/` | `build_langs.py` (the family's 18 languages), `vanilla_keys.py`, `vanilla_text.py`, translations |
| `assets.py` | Shared helpers for the generators: textures, sounds and names from modern Minecraft |
| `check_assets.py` | Checks every block state and item has a model, texture and name, from a self-test's dump |
| `png_rgba.py` | Rewrites keyed-transparency PNGs as RGBA so 1.12.2 does not draw them black |
| `flat/selftest.sh` | The superflat self-test |
| `release/boot-server.sh` | Boots release jars on a plain Forge server and checks the patched classes |

## docs/

Plain Markdown: hand-written plans, API notes, patch notes and checklists, read on GitHub and in the editor and diffed
with the code. Nothing generated.

- [PLAN.md](docs/PLAN.md): scope, streams, owners, build and test
- [PATCHES.md](docs/PATCHES.md): every bytecode patch
- [streams/](docs/streams/): notes per stream
- [TRIAL_CHAMBERS_MODPACKS.md](docs/TRIAL_CHAMBERS_MODPACKS.md): trial spawner configs, loot and chamber rules for packs and mods
- [CREATIVE_TABS.md](docs/CREATIVE_TABS.md): where items go in the vanilla tabs
- [CORE_REQUESTS.md](docs/CORE_REQUESTS.md): what this mod asked Backport Core for
- [SESSION_BRIEFS.md](docs/SESSION_BRIEFS.md): briefs for building streams in separate sessions
- [curseforge/](docs/curseforge/): the CurseForge description, changelog, photos and screenshot scenes
- [CHANGELOG.md](CHANGELOG.md): release history
