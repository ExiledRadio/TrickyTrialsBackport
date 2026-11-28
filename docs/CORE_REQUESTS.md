# Requests for Backport Core

**Status (2026-11-13):** built in Backport Core 1.2.0 on its branch `tr-core-requests` (not merged): #1, #2, #4 (the
hook), #5, #8 and most of #10; #3 and #7 were already in Core and #7 is now used here; #6 is answered below. What
is still open is marked **Open**.

What Tricky Trials Backport needs from Backport Core (`backportcore` 1.0.0) or from another family mod
through Core. Nothing here is built in Core's repo by this mod; each request says what we do meanwhile.

## 1. Caves & Cliffs' 1.17 blocks in the ownership table

**Done (Core 1.2.0):** in `BlockOwnership`'s table, with a per-name `provides`; items and effects in the new
`ItemOwnership`. `Owners.declareOlderOwners` is gone.

**Want:** `BlockOwnership`'s static table to list Caves & Cliffs (`cavesandcliffsbackport`) as the owner
of tuff and the copper set, as it lists Village & Pillage's 1.13 blocks:
`tuff`, `copper_ore`, `raw_copper_block`, and for each of `""`, `exposed_`, `weathered_`, `oxidized_`,
with and without `waxed_`: the block (`copper_block` / `<stage>copper`), `<stage>cut_copper`,
`<stage>cut_copper_stairs`, `<stage>cut_copper_slab`, `<stage>cut_copper_double_slab`.

**Meanwhile:** `common/Owners.declareOlderOwners()` declares them for Caves & Cliffs from our mod
constructor. `declare` keeps the first claim, so this is harmless once Core or the owner does it.

Also wanted: an item ownership lookup next to the block one (copper ingot, raw copper, honeycomb, the
ominous bottle), so `Owners.item` can move into Core.

## 2. Owner remapping of our copies (Rule 1, third bullet)

**Done (Core 1.2.0):** `ownership.CopyRemapping` renames a family mod's copies to the owner's on `MissingMappings`
(blocks, items, effects).

When Caves & Cliffs or Village & Pillage is added to a world that has our copies, the owner (or Core's
migration code) should remap `trickytrialsbackport:<name>` to `<owner>:<name>` in
`RegistryEvent.MissingMappings` for blocks and items. Our copies, all with the owner's states and metadata:

- Caves & Cliffs: every name in request 1, plus the items `raw_copper` and `copper_ingot`.
- Village & Pillage: the item `ominous_bottle` (metadata 0-4) and the effect `bad_omen`.

The reverse (owner removed, our copy takes over) is ours to write, in each stream that copies.

## 3. Trial chambers: structure templates and placement

**In Core already:** Core 1.1.0/1.2.0 has the modern template loader, jigsaw pools, processors, `StartRules` and
`TerrainAdaptation` (`docs/API.md`, Structures). Stream 10 can start on them; nothing more is asked of Core.

**Want:** Core's modern structure template loader (1.21 NBT structure files with block palettes,
jigsaw pools and processors read into 1.12.2 states), plus a way to place a jigsaw structure underground
from its start piece.

**Placement (decided 2026-11-07):** with Caves & Cliffs installed (real height -64 to 319), vanilla's y -40 to -20
for the start piece, read through `WorldHeights`; without it, y 16-29, the whole structure within y 1-55.
Terrain adapters are only needed to keep the entrance corridors from breaking into oceans or ravines
(`TerrainHeights.isWater`), not for the surface height. 26.3's abandoned camps (stream 32) need the same
loader, on the surface.

**Built (stream 10, `docs/streams/chambers.md`):** on Core's templates, pools, palette, `ScatteredStructure`,
`StructureLocate` and `TerrainAdaptation`. Core's `Jigsaw` is 1.16.5's; since Core 1.4.4 the 1.21 assembly
(selection and placement priorities, pool aliases) is Core's `ModernJigsaw`, `ChamberLayout` keeping only the stub
(start height, dimension padding) (**Done** in branch `core-jigsaw-26x`, with `ModernTemplate.Jigsaw` keeping
`placement_priority` and `selection_priority`). **Open, nice to have:** `ModernProcessors` reading `protected_blocks`; a public 3D noise biome query (the stream reaches C&C's by
reflection, as Wild Update's DD-1).

## 4. Lightning rods oxidize (1.21.9) - a change to Caves & Cliffs' block (Rule 2)

**Hook done (Core 1.2.0):** `copper.Oxidation` is the shared table; stream 20 can add the rods' stages to it.

1.21.9 gives the lightning rod four oxidation stages and waxed forms, like other copper. The rod is
Caves & Cliffs' block. **Want:** either Caves & Cliffs registers the eleven new rod blocks itself when
Tricky Trials is installed, or Core offers a hook such as
`Oxidation.register(Block from, Block to)` / `Oxidation.next(IBlockState)` that every family mod's copper
uses, so our copper and theirs scrape, wax and age through one table. We would then add the rods in
stream 20 only when Caves & Cliffs is installed and does not.

**Meanwhile:** nothing; stream 20 leaves rods alone.

## 5. Shared oxidation and waxing

**Done (Core 1.2.0):** `copper.Oxidation` (table and aging rule); our `copper/Weathering` delegates to it. Caves &
Cliffs enters its own copper there on its branch `cc-core-adoption` (not merged); until that ships,
`Weathering.addOwnersBlocks` also enters it by name (harmless twice).

Copper blocks come from three mods (Caves & Cliffs' 1.17 set, our 1.21 and 1.21.9 sets). **Want:** one
oxidation table in Core (block to next stage, waxed form, scraped form) so an axe, honeycomb and lightning
treat all of them alike, and the "nearby less-oxidized copper slows aging" rule counts every mod's copper.

**Meanwhile:** `copper` keeps its own table and also recognises blocks named `*copper*` under
`cavesandcliffsbackport` by name for the nearby-copper count.

## 6. Retextures for Core's modern pack

**Answered:** not Core's modern pack (that is the 1.14 Texture Update, on whatever is installed). 1.21.6's ghast is
the same layout at twice the size, so this mod replaces it by version through `replaceAsset` (stream 33). 1.21.5's
cows, mooshrooms and spawn eggs are new models, not textures: they belong with stream 16's renderers. The
iron-block and iron-door sounds are block sound types: stream 25 (tweaks), as the spawner's are in stream 33.

1.21's changes to vanilla textures 1.12.2 already has belong in Core's `modern` pack: none in 1.21 itself
that we know of; 1.21.5's new cow, mooshroom and spawn-egg textures and 1.21.6's new ghast texture are
the ones to add (`manual_map.py`), and 1.21.5's iron-block and iron-door sounds are a resound.

## 7. Waterloggable blocks (for the adapter, later)

**Done here:** Core's adapter exists; stairs, slabs (not double slabs), copper grates and trapdoors, the heavy core
and the walls (Core's `ModernWall`) implement `Waterloggable`; so do copper chests and copper golem statues (stream 19).
Later streams' blocks do the same as they come.

1.21-1.21.11 blocks that vanilla makes waterloggable, to move onto Core's `Waterloggable` adapter when it
exists (until then they are not waterloggable): copper grates and copper trapdoors; every stairs, slab
and wall (tuff, polished tuff, tuff brick, resin brick; pale oak stairs, slab, fence, trapdoor, leaves and
signs); the
heavy core; resin clumps; copper chests, copper golem statues, copper bars, chains and lanterns; shelves;
the dried ghast. Not waterloggable in vanilla: copper doors and bulbs, the crafter, trial spawner and
vault, pale moss carpet, pale hanging moss, leaf litter, copper torches.

## 8. One modern wall class for the family

**Done (Core 1.2.0):** `block.ModernWall`; tuff walls use it (1.21.11's multipart blockstates). Caves & Cliffs'
deepslate walls use it too on its branch `cc-core-adoption` (not merged).

Our tuff walls extend 1.12.2's `BlockWall` (low sides only); Caves & Cliffs has a 1.16+ wall with none,
low and tall sides (`common/BlockCCWall` in its repo, all actual state, metadata 0) and is listing it for
Core too. **Want:** that wall in Core, so tuff, deepslate, resin brick and every later wall look and join
alike. **Meanwhile:** ours stay vanilla-style; moving them is a blockstate and class swap with no change to
saved worlds (both store metadata 0).


## Decor-1. Jukebox comparator signal for discs added after 1.12.2 (stream 9)

1.12.2's `BlockJukebox.getComparatorInputOverride` counts the signal from the disc's item id, right for vanilla's
twelve discs only; any modded disc gives a number far above 15. Caves & Cliffs asks for the same (its `Mu-1`).
**Want:** Core's jukebox patch answering with the disc's own signal when the record has one:

```java
// com.exiledradio.backportcore.item.ComparatorDisc (an interface for ItemRecord subclasses)
int comparatorSignal();
```

**Meanwhile:** `decor/ItemDecorDisc` has `comparatorSignal()` under that name with 1.21.11's values (Creator 12,
Creator (Music Box) 11, Precipice 13, Tears 10, Lava Chicken 9); nothing reads it yet.

## Decor-2. Trails & Tales' smithing finds our trim templates (stream 9)

**Done (1.0.4):** Core's `smithing/ArmorTrims` answered this instead. `DecorContent` calls `ArmorTrims.registerPattern`
for `trickytrialsbackport:flow` and `:bolt`, and the textures moved to Core's `textures/trims/models/armor/<pattern>[_leggings].png`.
What follows is the original request.

Flow and Bolt (1.21) are our items; the trim is Trails & Tales' (its stream Sm, not built yet). **Want**, in its
smithing stream: a template is any item in the `armorTrimTemplate` ore name named
`<ns>:<pattern>_armor_trim_smithing_template`; the pattern's name is `<pattern>`, its English name the lang key
`trim_pattern.<ns>.<pattern>`, and its grayscale textures
`<ns>:textures/trims/entity/humanoid/<pattern>.png` and `.../humanoid_leggings/<pattern>.png` (1.21.11's, which we
ship). Our two: `trickytrialsbackport:flow_armor_trim_smithing_template`, `..:bolt_armor_trim_smithing_template`.

**Meanwhile:** the templates exist, duplicate (7 diamonds, the template and a breeze rod / copper block), and do
nothing else. Our sherds need nothing: Trails & Tales' pot takes any `potterySherd` item and draws
`<ns>:textures/entity/decorated_pot/<x>_pottery_pattern.png`, which we ship.

## Decor-3. Village & Pillage's loom: patterns that need an item (stream 9)

V&P's `block/BannerPatterns` puts every enum pattern it does not list as special on the loom's free list, so
Flow and Guster (added to the enum by us) would be free there; and 1.21.2 moved bricks and curly border behind
the Field Masoned and Bordure Indented items. **Want**, in V&P: `BannerPatterns.requireItem(BannerPattern...)`,
callable before the loom is first used, or a rule that a pattern whose item another mod registers is special.
Also wanted: a `rarity` argument on `ItemBannerPattern` (1.21's Flow and Guster items are rare).

**Meanwhile:** `decor/LoomPatterns.arrangeLoom` (post-init) reorders V&P's private `ORDER` array in place and sets
its `FREE_COUNT` through `sun.misc.Unsafe`, so the four sit with the special patterns. Every step is checked; if
V&P's class changes shape or `Unsafe` is unavailable, nothing is changed and the four stay free at its loom.

## 9. One wood set and one boat entity for the family

**Boats: done** in Core 1.4.4 (`boat/`, branch `core-boats`): pale oak is Core's wood, its boat (and, with Wild
Update, its new chest boat) Core's entities; `trickytrialsbackport:boat` saved before loads as Core's. The wood set
and signs are still open.

Pale oak (stream 12) needed a whole wood set, signs with their own tile and renderer, and a boat entity.
Trails & Tales has the same code for cherry and bamboo (`common/wood`, `boat`), Wild Update has mangrove, and
26.3's poplar (stream 30) will need it again. **Want:** Core's own wood set (blocks extending vanilla's
shapes, sign tile and renderer, axe stripping, boat and chest boat entities with the wood in their data),
so each mod registers a wood by name and every boat and sign is one entity and one tile across the family.
**Meanwhile:** `palegarden/wood` and `palegarden/boat` are copies of Trails & Tales' code under our ids
(`trickytrialsbackport:sign`, `trickytrialsbackport:boat`, entity id 30); moving onto Core's is a rename
in `MissingMappings`.

## 10. Presentation: what 1.21.x's look and feel needs from Core

**Status:** done in Core 1.2.0: 1 (volume), 2 (removal by path), 3 (Music Frequency, music while paused, Music
Toast, UI volume), 4 (volume preview), 6's Hold/Toggle for attack and use, 7 (per-value tooltips), 8 (blurred
panorama), 9 (P22), 10 (P23), 12 (snap on release), 13 (P24 sunrise, P25 clouds). **Open:** 5 (1.21.11's Video
Settings layout and presets, Cloud Distance, Chunk Fade, texture filtering), 6's moves between Accessibility and
Controls and Allow Cursor Changes, 11 (1.21.9's F3 rework and Debug key category), 12's arrow keys (1.12.2 screens
have no keyboard focus), 14 (the 1.20 logo layout, which Trails & Tales' own request #10.1 also asks for), and the
music note's color cycling in the toast (drawn white).

Stream 33 (`lookfeel`, `docs/streams/lookfeel.md`) hands Core everything its API takes. These pieces of 1.21 to
1.21.11 are Core's single slots (or need a Core hook) and are not built:

1. **Menu track volume.** `addMenuMusic` plays every track at full volume; 1.21.6's five menu tracks are `music.menu`
   entries at volume 0.4 (1.21's were 0.4 and 0.8; 1.20's 0.4). **Want:** `addMenuMusic(sound, weight, volume)`.
   **Meanwhile:** full volume.
2. **Removing another backport's menu track by its vanilla path.** Vanilla 1.21 has no 1.18, 1.19 or 1.20 tracks
   in the menu, but Core applies a version's removals only while that version is installed, so a pack of Caves &
   Cliffs and Tricky Trials would still play 1.18's. **Want:** `removeMenuMusic` matching the path whatever the
   namespace (`music/game/wending`), or `replaceMenuMusic(...)` for "the pool is exactly these". **Meanwhile:**
   `LookAndFeel.OLDER_MENU_TRACKS` removes the twelve by the names the family uses
   (`<modid>:music/game/<vanilla path>`); a backport that names them otherwise keeps them.
3. **1.21.6's music options and ticker** (Sounds screen and Core's music ticker): Music Frequency (Default 10-20
   minutes, Frequent, Constant), Music Toast (Never, Pause Menu, Toast and Pause Menu: the track's title),
   music playing on while paused, and the "UI" volume slider for button clicks (with Friendly/Hostile Mobs, now
   vanilla text). **Meanwhile:** none.
4. **1.21.9's Sounds screen**: volume sliders play a preview sound outside a world.
5. **1.21.11's Video Settings**: the Preset slider (Fast, Fancy, Fabulous! as presets) and the three sections
   (Display, Quality & Performance, Preferences), Cloud Distance (1.21.6, 2-128 chunks, Core's cloud renderer),
   Chunk Fade, texture filtering. **Meanwhile:** our Reduce FPS when sits after VSync in 1.12.2's list.
6. **1.21.9's Accessibility and Controls layout**: Auto-Jump, Toggle Sneak and Toggle Sprint leave Accessibility
   for Controls, which gains a "Controls..." button there; Attack/Destroy and Use Item/Place Block get Hold/Toggle
   (needs Core's key state handling, as Toggle Sneak); Allow Cursor Changes (LWJGL 2 has no system cursors).
7. **Per-value tooltips on `CycleOption`.** 1.21.2's Reduce FPS when explains each value. **Meanwhile:** the AFK
   value's tooltip.
8. **1.20.5's blurred panorama.** 1.21.9's loading screen (and every 1.20.5+ menu) draws the panorama blurred.
   **Want:** `PanoramaRenderer.renderBlurred(...)`. **Meanwhile:** our loading screen draws it sharp under the
   menu tile.
9. **Menus without a world at 60 frames a second** (1.21.2's `FramerateLimitTracker`; 1.12.2 holds them at 30 in
   `Minecraft.getLimitFramerate`, a patch).
10. **1.21.2's slot highlight** (`slot_highlight_back` under the item, `slot_highlight_front` over it, so the
    item stays visible): `GuiContainer.drawScreen` draws 1.12.2's white overlay; a patch or a Core-drawn slot.
11. **1.21.9's F3 rework** (F3 in menus, the Debug Options screen on F3+F6, each part off, on with F3 or always)
    and **1.21.11's Debug key category** (rebindable debug keys). Core owns F3.
12. **Slider snapping** (1.21.11: sliders snap on release, arrow keys move one value) in Core's option widgets.
13. **1.21.11's sky**: sunrise and sunset color react to rain and thunder (`WorldProvider.calcSunriseSunsetColors`
    is not in `FogPipeline.Sky`); clouds following world time. **Want:** a `sunrise(...)` step, a cloud offset.
14. **The 1.20 title logo layout** (shared with Trails & Tales): 1.21.11's `minecraft.png` and `edition.png` only
    fit 1.20's layout, which Core does not draw, so this mod does not register a title logo.

## 11. Backports' placed features in Caves & Cliffs' 1.18 generator (stream 15)

1.21.5's spring plants (`docs/streams/flora.md`) are placed features in the vegetal step, and some of them live inside
the trees' random selectors (fallen trees) and the trees' decorators (leaf litter). 1.12.2's decoration reaches them
through `DecorateBiomeEvent.Post`; Caves & Cliffs' 1.18 generator does not run 1.12.2's biome decorator, and Core's
`FeatureSource`/`DecorationSource` only tell a backport to step aside. **Want**, on `cc118-all`:

1. A registry the 1.18 generator calls in its vegetal step, per chunk and biome, after its own features of that step:
   `ModernFeatures.register(String modId, int step, BiConsumer<...>)`, or simply a call by name into each installed
   backport. Ours is one static call and needs nothing else:
   `com.exiledradio.trickytrialsbackport.flora.FloraFeatures.vegetation(World world, Random rand, BlockPos origin, String biome)`
   (`origin` = the chunk's north-west corner, `biome` = the 1.21.5 name: `meadow`, `birch_forest`, `swamp`, ...).
2. Its `patch_cactus_desert` and `patch_cactus_decorated` replaced by ours (1.21.5 added a flower to the column):
   `FloraFeatures.place(world, rand, origin, "patch_cactus_desert")`.
3. Its tree selectors given 1.21.5's entries: `FallenTrees.place(world, rand, pos, FallenTrees.Fallen.OAK)` (and
   `BIRCH`, `SUPER_BIRCH`, `SPRUCE`, `JUNGLE`) at the chances in `FallenTrees.SELECTORS`, and the forest's and dark
   forest's trees followed by `FallenTrees.leafLitter(world, rand, lowestLogs)`.

**Meanwhile:** nothing grows from this stream in 1.18-terrain worlds. Everything above is public, height-independent
(Core's `WorldHeights`) and does not depend on how the biome was placed. A hand-over note for the Caves & Cliffs
session is in the family's notes folder (`tr-flora.md`).

## 12. Palette: buttons and levers on floors and ceilings (stream 10)

**Want:** `ModernPalette` to map `face=floor|ceiling` with any `facing` for buttons (to 1.12.2's `up`/`down`) and
levers (`up_x`/`up_z`/`down_x`/`down_z` by axis). The Flattening table lists them only facing north, and the scoring
ties a floor button facing east with the wall button facing east, picking the wall button (it floats).

**Meanwhile:** `chambers.FaceAttached` registers `ModernPalette.map` for `oak_button`, `stone_button` and `lever`,
which every structure then uses.

Also nice to have from that work: `EntityMoveHelper`'s blocked strafe (patch P4 here) is family-wide behavior that could move to Core.

## 13. The nautilus shell in `ItemOwnership` (stream 23)

**Want:** Update Aquatic's `nautilus_shell` (1.13) in `ItemOwnership`'s table, so a backport that needs it can register a
copy without Update Aquatic and have it renamed when Update Aquatic is added (Rule 1). The fish buckets
(`pufferfish_bucket`, `cod_bucket`, `salmon_bucket`, `tropical_fish_bucket`) only make sense with Update Aquatic's
fish mobs, so they need no entry.

**Meanwhile:** without Update Aquatic a nautilus drops no shell (1.21.11's 5% for a player kill); the shell pool is added
in code only when Update Aquatic's shell exists, since a loot table naming a missing item fails to load in 1.12.2.
Taming takes 1.12.2's own pufferfish either way.
