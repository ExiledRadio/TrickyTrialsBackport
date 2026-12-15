# 1.4.1

*   Fixed: with Multi-Core, a pig, cow or chicken given its variant while land was being generated could corrupt the server's mod packet channel, and an animal could then fail to load and be lost ("Loading entity NBT"). The variant is now sent from the server thread (`FarmAnimals.tell`).

# 1.3.1

*   Copper, iron and golden spears and nautilus armor smelt to a nugget, as in 1.21.11.
*   Trial chambers in Caves & Cliffs' 1.18 worlds and in worlds made by data packs lie where the seed puts them: their ground is sealed as 1.21 does, without moving the layout. Land not explored yet can get its chambers at another height. This also takes about half the time when new land is made.
*   **1.21's sounds**: grass is much quieter, gravel about half as loud, and chests, pistons, sand and anvils are quieter too. Chests are heard from 12 blocks. Guardians are much louder, as in current Java, and a thrown eye of ender is louder. Rain is heard from no farther than Weather Effect Radius. Taking a lead off has a sound, Thorns is heard when it hits back, and an angry zombie horse neighs. Water and lava follow the Ambient slider. Needs Backport Core 1.9.0. Switch: Newer Sounds, in Core's Look and Feel settings (on).

# 1.3.0

*   Fixed: trial chambers broke through the ground and the sea in worlds with Caves & Cliffs' extended height (y -64 to 319), including Default, Biomes O' Plenty, RTG and OTG. They now start at 1.21's heights (y -40 to -20) and are moved down if a tall layout would still show, or refused if it cannot be buried (`WorldHeights.minY`, `TrialChambersStructure.bury` / `exposed`). In a world that starts at y 0 they no longer start in an ocean, river or other water biome (Forge's `OCEAN` / `RIVER` / `WATER` types), and a layout that would still show is refused. Encapsulate rock is placed under the ground only, so the sea and the map stay unchanged. Self-test `chamberheights`.
*   Fixed: a ravine (or cave mouth) cut through a buried trial chamber's rock showed its roof from the surface. 1.12's carvers run after the shell is laid in the chunk primer; where a dry column's ground was carved below the bare terrain's, the shell is closed again up to the bare ground before the pieces are placed (`ChamberShell.reclose`, and in extended worlds' `wrap`). Seed 1013, chambers at 832,1232.
*   A creaking heart from another mod (`CreakingHeartHost`) can say which of its blocks are wood the resin walks (`resinWood`), where a clump may sit (`resinFace`) and how far it walks (`resinDepth`, vanilla's 2). Wood whose bark stands back from the block's edge registers a `ResinBark` (`BlockResinClump.registerBark`): a clump on it is held and drawn, aimed at and hit flat on the bark, `inset` pixels in (an extended state, `INSETS`, read by `ResinClient`'s wrapping model; full faces unchanged). Used by Dynamic Trees - Backport's creaking pale oak.
*   Music now uses Mojang's current vanilla audio files, about half the size, same tracks.
*   Title panorama faces (1.21.11) come from Backport Core's identical copies (`backportcore:look/<version>/`); the overlay stays this mod's.
*   188 sound files identical to another backport's now come from Backport Core (`backportcore:shared/...` or Core's own copy); sound event names unchanged.
*   Requires Backport Core 1.7.0 or later.

# 1.2.1

*   Item My Hold - Reforged: `mace.client.MaceClient` gives the mace an iron sword's first-person transform (its own
    display, scale 0.9 and centered, was made for the plain hand). `SpearClient.beginReturn`/`endReturn` ease Item My
    Hold's pose in from a pointed-out offset over 7 ticks after a right-click charge (a left-click jab is left to Item My Hold's own swing).
*   Item My Hold - Reforged: outside our own charge and jab drawing, a spear in first person uses the icon with
    vanilla's `item/handheld` transform (new `<tier>_spear_handheld` models, `SpearClient.ByPerspective`). The long
    `_in_hand` model's 1.21 offsets on top of Item My Hold's tool pose were the stretched shaft.

# 0.1.0 (unreleased)

*   **Fixed: trial chambers broke through the ground.** Mapped to a world that starts at y 0, 1.21's start heights
    (y 16 to 29) keep the layout's full height, so tops reached y 64 to 87: 122 of 169 layouts on seed 1144 met the
    ground or sea bed on vanilla terrain, 156 of 289 on RTG. The layout now moves down until the bare terrain
    (`TerrainHeights.floor`) is 6 blocks over every piece column, never below y 1; a layout that still reaches the
    ground is refused in `canStartAt`, which generation, `/locate` and the explorer map share. Extended worlds keep
    1.21's heights. Self-test `chambers`: no start within six regions reaches the ground.
*   **Fixed: trial chambers stood bare in the sea or a cave.** As in 1.21 (`encapsulate`), rock now wraps every piece
    that meets water or open air, about five blocks thick: in Caves & Cliffs' extended worlds, which keep 1.21's
    heights, a tall layout can still reach the sea bed.

*   **Open eyeblossoms glow**: at night an open eyeblossom, planted or potted, gives off a dim light level 5, and the
    light goes out when it closes at dawn. Not in Minecraft; turn off **Glowing Eyeblossoms** on the Pale Garden
    settings page for vanilla's unlit flowers.
*   **Fixed: waxing or scraping a copper door broke it with Caves & Cliffs installed.** Backport Core's copper table is
    shared, so Caves & Cliffs' own right-click also took this mod's copper and changed only the clicked half; the other
    half then broke. This mod now handles its own copper first, both halves together.
*   **Fixed: copper doors and the pale oak door vanished in water.** Placed in water, or with water spreading next to
    them, Fluidlogged API's flow replaced them. Now, as in vanilla, a door pushes the water out and water stops at it
    (patch P25).
*   **1.21's changes to existing things** (stream 25, each with its own setting under Smaller Changes): mounts and
    vehicles go through nether and end portals with their riders; ender pearls teleport across dimensions, load the
    chunks around them and leave with their thrower; primed TNT uses nether portals; 1.21.2's portal cooldowns; the
    1.21.6 saddle and lead recipes, leather for saddles in chest loot, shears taking off saddles, horse armor, carpets
    and leads, carrots for horses, leads between mobs that snap at 12 blocks; projectile knockback along the flight
    (dispensers too); axe and shield; 4-8 redstone from witches; no spawn chunks (with Trails & Tales, its radius
    set to 0); no spawn invulnerability; Water Breathing refills air; elytra ending sprints and stopping at ladders;
    Fire and Blast Protection adding up; 1.21's panic rules; fire-immune end crystals; mixed double doors; splash
    potion distance; pumpkins hiding map markers; tool-free drops; saddle Thorns; the End platform dropping what it
    replaces; fire only near players; head names; and the 1.21.5 and 1.21.9 game rules. `docs/streams/tweaks.md`,
    patches P5-P15.
*   **The trial explorer map** (1.21): journeyman cartographers sell it for 12 emeralds and a compass. It points at
    the nearest trial chambers, with 1.21's trial chambers marker and map color. With Village & Pillage Backport, its
    current cartographer table already sells the map; with its 1.14 table, this mod adds it there. Setting
    `chambers.explorerMap` (on). Backport Core 1.4.0 is now required.
*   **Superflat worlds** generate only what 1.12 does for their preset: never trial chambers, and copper ore and tuff
    only with `decoration` (Backport Core 1.3.0's `FlatWorlds`; Core 1.3.0 is now required).
