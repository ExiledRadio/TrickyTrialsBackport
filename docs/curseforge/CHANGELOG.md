# 1.4.3

*   Fixed: in a world hosted from a player's own game (such as Open to LAN), friends could be disconnected when a cow, pig or chicken near them got its variant.

# 1.4.2

*   Fixed: mooshrooms had no 3D snout, unlike cows. For brown ones, Village & Pillage Backport 2.11.1 is needed too.

# 1.4.1

*   Fixed: with Multi-Core, animals spawning in new land could break the server's mod packets, and a cow, pig or chicken could fail to load and be lost.
*   Needs Backport Core 1.9.1 or later. The sounds are Mojang's files, so they are no longer in this jar: a chat message offers to download them from Mojang's servers.

# 1.4.0

*   **Camel husk**: 1 in 10 husks that spawn naturally in the desert rides one, with an iron spear and a parched archer behind. It charges at its target. Defeat the riders and you can saddle and ride it. It eats rabbit's feet. Comes with a spawn egg. Setting: `mounts.camelHuskSpawn` (on).
*   The camel husk needs Trails & Tales Backport 1.3.0. Everything else works without it.
*   Data packs can add paintings and pig, cow and chicken variants, replace trial chamber loot, set up trial spawners, and grow pale oaks with a creaking heart.
*   Data pack advancements can test for the crafter, spears and wind charges.
*   Copper, iron and golden spears and nautilus armor smelt to a nugget.
*   Copper doors count as wooden doors for mobs: zombies break them on Hard, and villagers open them with Village & Pillage Backport 2.10.0.
*   Trial chambers in Caves & Cliffs' 1.18 terrain lie where 1.21 puts them for the seed, and take about half the time to generate. New chunks only.
*   Lunge uses current Java's id, `minecraft:lunge`. Spears in existing worlds keep it.
*   Copper bars, chains and lanterns, resin clumps, and pale oak leaves, stairs, slabs, fences and trapdoors can be waterlogged.
*   **Mo' Bends**: a spear in third person is held, lowered and thrust as it is without Mo' Bends. Before, the arm made an eating motion while charging.
*   With Item My Hold - Reforged, a resource pack's 3D mace is held the way the pack sets it.
*   Fixed: spears were missing from Village & Pillage's weaponsmith chests and Nether Update's bastion treasure.
*   Fixed: plants that a data pack's structure put on other blocks dropped as items. New chunks only.
*   Fixed: trial spawners in data packs' structures were empty. New chunks only: ones already generated stay empty.
*   1.21's sounds: grass is much quieter, gravel about half as loud, and chests, pistons, sand and anvils are quieter. Chests are heard from 12 blocks. Guardians and thrown eyes of ender are louder. Rain stays within Weather Effect Radius. Taking a lead off, Thorns hitting back and an angry zombie horse make a sound. Water and lava follow the Ambient slider. Setting: Core's Newer Sounds (on).
*   Needs Backport Core 1.9.0 or later.

# 1.3.1

*   Fixed: with Mo' Bends, a spear in third person kept Mo' Bends' arm (an eating motion while charging, a tool chop when jabbing) and stood upright. The arm now holds and thrusts it as without Mo' Bends, armor sleeves follow, and the spear lowers and tips with the charge and jab.
*   With Item My Hold - Reforged, a spear you are holding is now the long spear gripped near the butt, head up, as current Java holds it, instead of a sword-sized icon. Charges and jabs are unchanged.
*   Fixed a server crash (ConcurrentModificationException in PlayerAdvancements) when a world loaded or after `/reload` in large packs. Adding 1.21's potions to A Furious Cocktail no longer reloads every player's advancements.
*   Fixed: with Damage Indicators, the copper golem's portrait was a black silhouette with only its eyes showing, and the breeze's wind drew solid white. Their glowing and translucent layers now draw the same in another mod's HUD as in the world, and leave its drawing state as they found it.
*   Fixed: a lot of lag while exploring new terrain. Every block removed anywhere (leaves decaying, trees generating, mining) was checked as a possible copper golem head.
*   **Extra Golems**: its golem head builds the copper golem, as a carved pumpkin does, and a player's head placed on copper builds this mod's copper golem before Extra Golems sees it.
*   Effects and potions use current Java's `minecraft:` ids. Effects, potions and tipped arrows in existing worlds carry over.
*   Less lag when world generation places blocks next to this mod's blocks.
*   The mod list shows the mod's icon.
*   Fixed: with Village & Pillage 2.9.2, Flow, Guster, bricks and curly border were free choices at the loom. They need their banner pattern items again.
*   Needs Backport Core 1.8.0 or later.

# 1.3.0

*   Fixed: trial chambers stuck out of the ground and the sea in worlds with Caves & Cliffs' extended height, including Default, Biomes O' Plenty, RTG and OTG. They now sit underground as in 1.21. In a world without that height they no longer start in oceans or rivers, and are skipped if they cannot be hidden. Only new chunks change.
*   With Dynamic Trees - Backport, a hurt creaking grows resin on its dynamic pale oak too, drawn flat on the thick trunk's bark.
*   The creaking heart is in the Decorations tab.
*   Enchantments use current Java's `minecraft:` ids. Items in existing worlds keep their enchantments.
*   Sound effects and title panoramas shared with other backports now come from Backport Core, so the jar is smaller. Nothing sounds or looks different.
*   Fixed: with Item My Hold - Reforged, a spear you were only holding was a long stretched shaft running across the screen. It is held like a sword now, and returns to your hand smoothly after a right-click charge.
*   Fixed: with Item My Hold - Reforged, the mace was huge and off to the side in first person; it is held like a sword now.
*   Needs Backport Core 1.7.0 or later.

# 1.2.0

*   **Pale gardens where vanilla puts them**: a dark forest turns pale garden where 1.21.5's climate for the seed places it. That is about 4% of dark forest; it was about a third, in random patches. Only new chunks change.
*   **Awake creaking hearts glow** at night, with light level 6. Not in vanilla; turn off Glowing Creaking Hearts on the Pale Garden page.
*   **Bundles with Mouse Tweaks**: hold right-click with a bundle on the cursor and drag across slots to pack them.
*   **Item My Hold - Reforged**: an idle spear is held in your hand and sways like other items.
*   Zombie horses never spawn as babies, only natural spawns get a rider, and they also spawn in snowy plains.
*   Fire near players follows `fire_spread_radius_around_player`: -1 is anywhere, 0 is off.
*   **Biome weights moved to Backport Core**: the pale garden is set in the Biome Weights section at the bottom of Backport Core's Family page, or `biomes.weights` in `config/backportcore.cfg`. Your old `biomes.weights` values are copied over on first start.
*   Fixed: trial spawners with Special Mobs spawned mobs without end.
*   Fixed: with Better Animal Models, warm and cold pigs, cows and chickens showed as plain ones or not at all.
*   Fixed: trial chambers under the sea made rectangular grassy islands. Only new chunks change.
*   Less lag near trial chambers.
*   The jar is now named `Backport-TrickyTrials-1.2.0.jar`. If you install by hand, delete the old `TrickyTrialsBackport-*.jar` first, or Forge stops with a duplicate mod error.
*   For mod authors: `CreakingHeartHost.heartLight` gives another mod's heart the same light. The coremod helpers, pale oak wood set, boats, biome weights and animations use Backport Core's shared code.

Needs Backport Core 1.6.0 or newer.

# 1.1.2

*   **Biome weights**: `biomes.weights` sets how often the pale garden generates (`pale_garden=1` is the default, 2 doubles it, 0 turns it off). Only newly generated chunks change. Caves & Cliffs' 1.18 worlds place it by 1.21.4's climate instead.
*   **Trial chambers for modpacks**: packs can add trial spawner configs and loot tables in 1.21's format under `config/trickytrialsbackport/trials/`, and a new `chambers.json` decides which configs a chamber's spawners use and what its vaults give and take, per biome or dimension. Mobs can be any mod's, with NBT and gear from equipment loot tables. Loot tables gain `set_data`, `set_nbt` and `set_name` for 1.12.2 items. Every file is checked at server start and problems are logged by file and field; a broken file no longer stops a spawner. Mods get the same through `TrialChambersApi` and four events. Guide: docs/TRIAL_CHAMBERS_MODPACKS.md.
*   LittleMaidMob: fencer maids use the mace (config file only).
*   Fixed: in third person the spear stayed upright while charging. It now lowers to point forward like a lance, sways, and comes back up when the charge runs out, as in 1.21.11. A jab also thrusts the spear itself, and a charge hit jolts it.
*   A player holding a spear holds it in the spear pose, upright with the arm forward, as in 1.21.11.
*   Fixed: with Nether Update Backport installed, generating the Nether near a nether fossil crashed the game (so players couldn't enter the Nether) unless the happy ghast was turned off.
*   With Dynamic Trees - Backport: where Dynamic Trees refuses a tree's spot (its soil, no room), worldgen leaves it empty, as Dynamic Trees' own worldgen does, instead of placing a static pale oak there.

Needs Backport Core 1.5.1 or newer.

# 1.1.1

*   The locator bar steps aside for HUD mods that draw their own experience bar (Better UX, or RPG-Hud in any style but vanilla), instead of drawing over it. Backport Core's **Leave Bars to HUD Mods** switch (Look & Feel page) turns this off.

Needs Backport Core 1.5.1 or newer.

# 1.1.0

*   Fixed: with the new lead recipe on, every world load logged an error for vanilla's lead recipe advancement. The recipe now has vanilla's name.
*   Zombie horse armor no longer flashes red when the horse is hit, as horse armor does from 1.14.
*   **Flow and Bolt armor trims work**: with Trails & Tales Backport's smithing table, the Flow and Bolt templates now trim armor in any material, and the trim shows on the armor, worn and in its tooltip, and counts for Crafting a New Look.
*   **1.21.6's leads**: past 6 blocks a lead now pulls like a spring and turns the mob, as in 1.21.6, and snaps at 12 with its own sound. The rope is drawn thicker. Shears cut the leads on a fence knot, and shears in a dispenser cut the leads of the mob in front; clicking a knot takes its mobs onto you; a rocket boost while gliding lets go of every lead. Setting: Leads Between Mobs.
*   **Advancements**: Lighten Up (scrape a lit copper bulb with an axe); the bogged, breeze, creaking, parched, zombie nautilus and (with their spawning on) zombie horses count for Monster Hunter and Monsters Hunted; this mod's effects count for How Did We Get Here? and A Furious Cocktail, as in 1.21.
*   Mobs no longer spawn on copper grates; illagers keep away from creakings; the breeze aims lower, as in 1.21. A copper golem's eyes hide when it is invisible.
*   Smaller 1.21 changes: Peaceful restores saturation, redstone lamps show on maps, blindness stops sprinting, and bats spawn in any dark cave below the surface with no Halloween boost.
*   Fixed: the lead tie, shears snip and saddle, horse armor and carpet removal sounds were never registered, so they did not play.
*   **Spears in chests**, as in 1.21.11: iron and copper spears in village blacksmith chests (and Village & Pillage's weaponsmith), enchanted diamond spears in end cities, and with Nether Update and Update Aquatic, diamond spears in bastion treasure, an iron spear in buried treasure and stone spears in ocean ruins.
*   A pig struck by lightning sometimes becomes a zombie pigman with a golden spear, as in 1.21.11.
*   **Dried ghasts in the Nether** with Nether Update Backport, as in 1.21.6: half of all soul sand valley fossils hold one, and piglins sometimes barter one.
*   Woodland mansion chests can hold resin clumps, as in 1.21.4.
*   Bone meal on grass in a pale garden grows closed eyeblossoms, and with Village & Pillage, eyeblossoms go in suspicious stew (open: Blindness, closed: Nausea), as in 1.21.4.
*   **Hoppers take items out of the crafter**, top-left slot first, as in 1.21. Pipes and other mods' item transport can too.
*   **The crafter drops when mined by hand**, as in 1.21. A pickaxe is still quicker.
*   **Copper bulbs no longer conduct redstone**, as in 1.21: a powered bulb passes no power on, and redstone dust climbs past a bulb as past glass. Dust and torches still go on it, and a comparator still reads it.
*   **Creaking hearts in Dynamic Trees**: with Dynamic Trees - Backport, a pale garden's heart tree is its dynamic pale oak, with the heart in the trunk. Its creaking spawns and links as from any heart.
*   A silent mob's mace smash makes no sound, as in 26.4.
*   A smash that kills says "was smashed by", as in 1.21.2.
*   **Quieter pistons**: heard within 8 blocks instead of 16, as in 1.21. Setting: Quieter Pistons.
*   **Iron sounds**: iron blocks, iron bars, iron doors, iron trapdoors and heavy weighted pressure plates have 1.21.5's own sounds. Setting: Iron Block Sounds.
*   **Wolves eat fish and rabbit stew**, as in 1.21.2: they heal, breed, grow up and beg with them, the stew gives its bowl back, and food heals a tamed wolf twice its hunger points. Setting: Wolves Eat Fish.
*   **Experience orbs bounce** when they land, as in 1.21.4. Setting: Experience Orbs Bounce.
*   Wind charges ring Village & Pillage's bells, as in 1.21.
*   A firework rocket used on a block while gliding boosts the flight instead of being placed, as in 1.21.6. Setting: Rockets Boost on Blocks While Gliding.
*   **Ominous trial mobs' armor is trimmed** in Bolt and Flow copper, as in 1.21, with Trails & Tales Backport (which has the copper trim material).
*   With Buzzy Bees Backport, wildflowers and cactus flowers are flowers to bees and bee food, as in 1.21.5.
*   Fixed: boats picked up nautiluses and creakings, which 1.21 boats never do.
*   **Player heads on the locator bar**, an option, off by default: each player shows as their skin's face with a border in their dot's color. Players whose skin has not loaded yet keep the dot. Setting: Locator Bar > Player Heads.

Needs Backport Core 1.5.0 or newer.

# 1.0.3

*   **Dynamic pale oaks** with Dynamic Trees - Backport installed: pale gardens grow its dynamic pale oaks, and pale oak saplings grow into them.
*   **Falling leaves**: oak, birch, jungle, acacia and dark oak leaves, and other mods' leaves, Dynamic Trees' too, now and then drop a leaf in their own color, as in 1.21.5. Spruce drops none; pale oak, cherry and poplar keep their own. Switch it off with Spring Plants > Falling Leaves.

Needs Backport Core 1.4.9 or newer.

# 1.0.2

*   **1.21's look and feel is now Backport Core's**: Reduce FPS when, High Contrast Block Outlines, Invert Mouse X, Sprint Window and Save Unsent Chats, the air bubbles and their pop, chat drafts, item rarity colors, the rain and nether fog, the sunrise in rain, the loading screen, the F3 entity line, the slot highlight, music toast and ghast textures, the splashes, the startup logo and 1.21.11's wording. They look and work as before, and with any newer backport installed they stay even without this mod. Saved option values carry over.
*   This mod keeps the Mounts of Mayhem panorama, the menu music and the spawner's sounds.

Needs Backport Core 1.4.7 or newer.

# 1.0.1

*   **Realistic Terrain Generation** (and RTG Unofficial): pale gardens now generate in RTG worlds, on RTG's dark forest terrain. RTG turned them into plains. Needs Backport Core 1.4.5.
*   **Fixed: trial chambers showing at the surface.** A chamber now sits low enough to keep at least six blocks of ground over every part of it, and one too tall to fit under the ground or sea bed where it starts is not built there, so none break through into fields, oceans or Realistic Terrain Generation's low land. `/locate` and trial explorer maps only find chambers that are built. Worlds with Caves & Cliffs Backport's extended height keep 1.21's depths unchanged.
*   **The pale oak boat with chest**, with Wild Update Backport: a pale oak boat and a chest, as in 1.21.4.
*   **Boats are now Backport Core's**, one boat and one boat with chest for every backport's wood (needs Backport Core 1.4.4). Pale oak boats look, float, steer and drop as before, and boats already in your worlds are kept, with whoever rides them.
*   **Every painting in the creative inventory**: the Decoration Blocks tab and JEI list the random painting, then each painting on its own, 1.12.2's 26 and the 21 new ones, with title, artist and size in the tooltip. Such a painting hangs exactly that picture where it fits, and middle-clicking a hung painting picks that one. Paintings in survival stay random.
*   **Poplar shelves** with Game Drops Backport, made from six stripped poplar logs like every other shelf.
*   **Pale oaks at Game Drops Backport's abandoned camps** are full worldgen pale oaks, with their pale moss.
*   **Leaf litter in Game Drops Backport's dappled forest** takes 26.3's orange-brown dry foliage color.
*   **Named paintings**: a painting renamed in an anvil hangs with its name. With Game Drops Backport, as in 26.3, the name shows when you look at the painting, and the painting drops back with its name when broken.
*   **Fixed: a painting saved with a `minecraft:` variant id came back as Baroque.**
*   Trial chambers are laid out by Backport Core's shared modern jigsaw placer, block for block as before.

*   **The ominous bottle is now this mod's**, since 1.21 added it, also with Village & Pillage Backport installed. Drinking one gives Bad Omen at the bottle's level, I to V, for 100 minutes. With Village & Pillage 2.7.4, pillager captains drop it instead of giving Bad Omen, and its Bad Omen turns into Raid Omen in a village, as in 1.21.
*   **Ominous bottles from older Village & Pillage worlds become this mod's bottles**, with the same level, when Village & Pillage 2.7.4 is installed.
*   **Fixed: a spawn egg used on a cow, pig or chicken made a temperate baby.** The baby now has its parent's variant, as in 1.21.5.

Needs Backport Core 1.4.4 or newer.

# 1.0.0

First release: all of 1.21 Tricky Trials and the drops after it, through 1.21.11, on Minecraft 1.12.2.

*   **Trial chambers**, with trial spawners, vaults, trial keys, Trial Omen and ominous trials.
*   **The breeze and wind charges**, and **the bogged**.
*   **The mace**, with Density, Breach and Wind Burst.
*   **The crafter**.
*   **Copper and tuff**: copper bulbs, doors, trapdoors, grates and chiseled copper; tuff stairs, slabs, walls, polished tuff and tuff bricks; copper tools, armor, torches, lanterns, bars and chains.
*   **The copper golem**, copper chests and copper statues.
*   **The pale garden**: pale oak, pale moss, eyeblossoms, the creaking and its heart, and resin.
*   **Spring**: leaf litter, wildflowers, firefly bushes, fallen trees, bushes, dry grass, cactus flowers, and warm and cold cows, pigs and chickens.
*   **The happy ghast**, the ghastling and the dried ghast.
*   **Spears and the nautilus**, zombie nautiluses and nautilus armor.
*   **The parched and zombie horses.**
*   **Bundles, shelves, the trial explorer map**, the new effects, potions, paintings, banner patterns, music discs, pottery sherds and trim templates.
*   **The locator bar**, 1.21's smaller changes to things 1.12.2 already has, and 1.21.11's title screen, menu music and splashes.
*   **Not in Minecraft**: open eyeblossoms give off a dim light at night. Turn off **Glowing Eyeblossoms** on the Pale Garden settings page for vanilla's unlit flowers.
*   Every feature has its own setting in Backport Core's settings screen.
*   Translated into 18 languages.
*   Requires Backport Core 1.4.2 or newer.
