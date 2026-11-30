# Trial chambers for modpacks

Tricky Trials Backport reads trial spawner configs and loot tables from JSON files in 1.21's own format. A pack can change any of them, add new ones, and decide which spawners and vaults a trial chamber gets. No code is needed. Mods can do the same in code (see [For mod authors](#for-mod-authors)).

Everything lives in `config/trickytrialsbackport/trials/`:

```
config/trickytrialsbackport/trials/
  chambers.json                                   which configs and loot chambers use
  <namespace>/trial_spawner/<path>.json           spawner configs
  <namespace>/loot_table/<path>.json              loot tables (rewards, equipment, vault loot)
```

Files are read when a world loads (each server start). Edit, then reload the world.

Only newly generated chambers follow `chambers.json`. Spawners already in the world keep the config names they have, but those names are read again on load, so editing a config file changes existing spawners too.

## Checking your files

At each server start every file in the folder is checked. Problems go to the log, one line each, naming the file and the field:

```
[trickytrialsbackport]: Trial data: config/trickytrialsbackport/trials/mypack/trial_spawner/knight/normal.json: spawn_potentials[0].data: entity mymod:knight is not in this game (a mod not installed?): nothing spawns from this entry
[trickytrialsbackport]: Trial data: 3 pack file(s), 2 spawner rule(s), 1 vault rule(s), 1 problem(s)
```

A broken file never crashes the game. A spawner whose config can't be read uses an empty config and spawns nothing. A loot entry whose item is missing is left out.

## Replacing vanilla's files

Vanilla's files are in the mod jar under `assets/trickytrialsbackport/trials/minecraft/`. Copy one into the config folder at the same path to replace it. For example, to make every normal trial spawner's zombie wave bigger:

`config/trickytrialsbackport/trials/minecraft/trial_spawner/trial_chamber/melee/zombie/normal.json`

The vanilla names:

| What | Name |
|---|---|
| Spawner configs | `minecraft:trial_chamber/<pool>/<mob>/normal` and `.../ominous`. Pools: `melee` (zombie, husk, spider), `small_melee` (slime, cave_spider, silverfish, baby_zombie), `ranged` and `slow_ranged` (skeleton, stray, poison_skeleton), `breeze` (no mob folder: `minecraft:trial_chamber/breeze/normal`) |
| Vault loot | `minecraft:chests/trial_chambers/reward`, `minecraft:chests/trial_chambers/reward_ominous` |
| Spawner rewards | `minecraft:spawners/trial_chamber/consumables`, `.../key`; ominous: `minecraft:spawners/ominous/trial_chamber/consumables`, `.../key` |
| Items dropped during ominous trials | `minecraft:spawners/trial_chamber/items_to_drop_when_ominous` |
| Ominous mob gear | `minecraft:equipment/trial_chamber`, `minecraft:equipment/trial_chamber_melee`, `minecraft:equipment/trial_chamber_ranged` |
| Chest, barrel, dispenser and pot loot | `minecraft:chests/trial_chambers/<corridor, entrance, intersection, intersection_barrel, supply>`, `minecraft:dispensers/trial_chambers/<chamber, corridor, water>`, `minecraft:pots/trial_chambers/corridor` |

## Spawner configs

1.21.2's `trial_spawner` format. Every field is optional; the defaults are vanilla's.

| Field | Default | Meaning |
|---|---|---|
| `spawn_range` | 4 | How far from the spawner mobs appear (1 to 128) |
| `total_mobs` | 6 | Mobs in a trial for one player |
| `simultaneous_mobs` | 2 | Mobs alive at once for one player |
| `total_mobs_added_per_player` | 2 | Added for each extra player |
| `simultaneous_mobs_added_per_player` | 1 | Added for each extra player |
| `ticks_between_spawn` | 40 | Ticks between spawns (20 ticks = 1 second) |
| `spawn_potentials` | none | Weighted list of mobs |
| `loot_tables_to_eject` | consumables 1, key 1 | Weighted list of loot tables; one is picked per trial and rolled once per player |
| `items_to_drop_when_ominous` | vanilla's | The table ominous item spawners drop from |

Each `spawn_potentials` entry:

```json
{
  "weight": 1,
  "data": {
    "entity": { "id": "minecraft:zombie", "CustomName": "Knight" },
    "equipment": {
      "loot_table": "mypack:equipment/knight",
      "slot_drop_chances": { "mainhand": 0.0, "head": 0.5 }
    },
    "custom_spawn_rules": { "block_light_limit": [0, 15], "sky_light_limit": [0, 15] }
  }
}
```

- `entity` is the mob's NBT. `id` is required; any mod's mob works. 1.21 names like `minecraft:breeze` and `minecraft:bogged` find this mod's mobs. With only an `id`, the mob gets its normal random gear first, as a natural spawn does.
- `equipment` is a loot table. Each item it gives goes into the slot it belongs in (a sword to the main hand, a helmet to the head). It may be just the table's name.
- `slot_drop_chances` is one number for all slots, or per slot: `mainhand`, `offhand`, `head`, `chest`, `legs`, `feet`. Left out, gear drops at the mob's usual chance (8.5%).

Trial mobs never despawn.

## Loot tables

1.21's format. Supported:

- Entries: `item`, `loot_table` (a name or a whole table inline), `empty`; `weight`, `quality`.
- Pools: `rolls`, `bonus_rolls`.
- Numbers: a constant, `uniform` (`min`, `max`), `binomial` (`n`, `p`).
- Conditions: `random_chance` only.
- Functions: `set_count`, `set_damage`, `set_potion`, `set_enchantments`, `enchant_randomly`, `enchant_with_levels`, `set_ominous_bottle_amplifier`, `set_components` (armor trims only), and three for 1.12.2 items:
  - `set_data`: the item's metadata (`"data": 14` for red wool, or a modded item's variant).
  - `set_nbt` or `set_custom_data`: NBT merged into the item (`"tag": "{Unbreakable:1b}"`).
  - `set_name`: `"name": "Trial Blade"` or a text component.

An item this game doesn't have (a mod not installed) is left out of its pool. A table name with no file here is rolled as a 1.12.2 loot table of that name, so any mod's or world's loot table works.

## chambers.json

Decides what a trial chamber puts in its spawners and vaults. In 1.21 the chamber's templates name each spawner's configs; here a rule swaps those names as the chamber generates.

```json
{
  "spawners": [ { ...rule... } ],
  "vaults":   [ { ...rule... } ]
}
```

For each spawner and vault, the first rule that matches decides. A rule picks once per chamber: every spawner in one chamber that started with the same config gets the same new one, the way vanilla picks one mob per chamber.

Spawner rule fields:

| Field | Meaning |
|---|---|
| `replace` | Which spawners: the normal config the chamber gave them. A name, or a list. A trailing `*` matches the start: `minecraft:trial_chamber/melee/*`. Left out, every spawner. |
| `configs` | Weighted list: `{"normal": "...", "ominous": "...", "weight": 1}`, or just a normal config's name. Left out `ominous` means the file next to `normal` named `ominous`, if there is one, else the normal config again. |
| `keep_weight` | Weight of keeping the chamber's own choice. Use it to add a mob to the mix. Default 0. |
| `target_cooldown_length` | Ticks a spawner rests after its trial. Vanilla: 36000 (30 minutes). |
| `required_player_range` | Blocks within which it sees players. Vanilla: 14. |
| `biomes` | Only in these biomes (at the spawner). Biome names (`minecraft:desert`) or Forge biome types (`#SANDY`, `#COLD`). |
| `dimensions` | Only in these dimension ids. |
| `chance` | Chance a chamber uses this rule, 0 to 1. A chamber that misses moves on to the next rule. |
| `comment` | Ignored. |

Vault rule fields:

| Field | Meaning |
|---|---|
| `ominous` | `true` for ominous vaults only, `false` for normal ones only. Left out, both. |
| `loot_table` | What it gives. |
| `key_item` | What opens it: `{"id": "minecraft:diamond", "count": 2}` (count is how many one opening uses), 1.12.2's form with `Count` and `Damage`, or just a name. |
| `override_loot_table_to_display` | The table the vault shows items from, if not `loot_table`. |
| `activation_range`, `deactivation_range` | Blocks at which it lights up and goes out. Vanilla: 4 and 4.5. |
| `biomes`, `dimensions`, `chance`, `comment` | As for spawners. |

## Examples

### A zombie with a diamond sword

`config/trickytrialsbackport/trials/mypack/trial_spawner/knight/normal.json`

```json
{
  "total_mobs": 6,
  "simultaneous_mobs": 2,
  "total_mobs_added_per_player": 2,
  "simultaneous_mobs_added_per_player": 1,
  "ticks_between_spawn": 40,
  "spawn_potentials": [
    {
      "weight": 1,
      "data": {
        "entity": { "id": "minecraft:zombie", "CustomName": "Knight" },
        "equipment": {
          "loot_table": "mypack:equipment/knight",
          "slot_drop_chances": 0.0
        }
      }
    }
  ],
  "loot_tables_to_eject": [
    { "weight": 1, "data": "minecraft:spawners/trial_chamber/consumables" },
    { "weight": 1, "data": "minecraft:spawners/trial_chamber/key" }
  ]
}
```

`config/trickytrialsbackport/trials/mypack/loot_table/equipment/knight.json`

```json
{
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "minecraft:diamond_sword",
          "functions": [ { "function": "minecraft:set_name", "name": "Knight's Blade" } ]
        }
      ]
    },
    {
      "rolls": 1,
      "entries": [ { "type": "minecraft:item", "name": "minecraft:iron_chestplate" } ]
    }
  ]
}
```

### Its ominous version

`config/trickytrialsbackport/trials/mypack/trial_spawner/knight/ominous.json`

```json
{
  "total_mobs": 8,
  "simultaneous_mobs": 3,
  "total_mobs_added_per_player": 2,
  "simultaneous_mobs_added_per_player": 0.5,
  "ticks_between_spawn": 20,
  "spawn_potentials": [
    {
      "weight": 1,
      "data": {
        "entity": { "id": "minecraft:zombie", "CustomName": "Dread Knight" },
        "equipment": { "loot_table": "mypack:equipment/knight_ominous", "slot_drop_chances": 0.0 }
      }
    }
  ],
  "loot_tables_to_eject": [
    { "weight": 3, "data": "minecraft:spawners/ominous/trial_chamber/key" },
    { "weight": 7, "data": "minecraft:spawners/ominous/trial_chamber/consumables" }
  ]
}
```

`config/trickytrialsbackport/trials/mypack/loot_table/equipment/knight_ominous.json`

```json
{
  "pools": [
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "minecraft:diamond_sword",
          "functions": [ { "function": "minecraft:set_enchantments", "enchantments": { "minecraft:sharpness": 3 } } ]
        }
      ]
    },
    {
      "rolls": 1,
      "entries": [
        {
          "type": "minecraft:item",
          "name": "minecraft:diamond_helmet",
          "functions": [ { "function": "minecraft:enchant_with_levels", "levels": 20 } ]
        }
      ]
    }
  ]
}
```

### Putting the knight in chambers

`config/trickytrialsbackport/trials/chambers.json`

```json
{
  "spawners": [
    {
      "comment": "Desert chambers: always knights in place of melee mobs",
      "replace": "minecraft:trial_chamber/melee/*",
      "biomes": ["#SANDY"],
      "configs": ["mypack:knight/normal"]
    },
    {
      "comment": "Elsewhere: knights are a fourth choice next to zombie, husk and spider",
      "replace": "minecraft:trial_chamber/melee/*",
      "configs": [ { "normal": "mypack:knight/normal", "ominous": "mypack:knight/ominous", "weight": 1 } ],
      "keep_weight": 3
    },
    {
      "comment": "Every breeze spawner rests 10 minutes and sees players from 20 blocks",
      "replace": "minecraft:trial_chamber/breeze/normal",
      "target_cooldown_length": 12000,
      "required_player_range": 20
    }
  ]
}
```

### Custom vault loot and keys

Change what every normal vault gives by replacing vanilla's table: `config/trickytrialsbackport/trials/minecraft/loot_table/chests/trial_chambers/reward.json`.

Or give vaults a table and key of their own:

`config/trickytrialsbackport/trials/mypack/loot_table/vault/treasure.json`

```json
{
  "pools": [
    {
      "rolls": { "type": "minecraft:uniform", "min": 2, "max": 4 },
      "entries": [
        { "type": "minecraft:item", "name": "minecraft:emerald", "weight": 5,
          "functions": [ { "function": "minecraft:set_count", "count": { "type": "minecraft:uniform", "min": 2, "max": 6 } } ] },
        { "type": "minecraft:item", "name": "minecraft:diamond", "weight": 2 },
        { "type": "minecraft:item", "name": "minecraft:wool", "weight": 1,
          "functions": [ { "function": "minecraft:set_data", "data": 14 } ] }
      ]
    }
  ]
}
```

In `chambers.json`, next to `"spawners"`:

```json
  "vaults": [
    {
      "ominous": false,
      "biomes": ["#SANDY"],
      "loot_table": "mypack:vault/treasure",
      "key_item": { "id": "minecraft:gold_ingot", "count": 3 }
    }
  ]
```

Players then need three gold ingots to open a normal vault in a desert chamber. The trial key still drops from spawners; change `minecraft:spawners/trial_chamber/key` if the key should drop too.

## Placing your own spawner or vault

A spawner's config is block-entity data, so a custom spawner is the normal block with other data. In a structure, or by command:

```
/setblock ~ ~ ~ trickytrialsbackport:trial_spawner 0 replace {normal_config:"mypack:knight/normal",ominous_config:"mypack:knight/ominous",target_cooldown_length:12000,required_player_range:20}
/setblock ~ ~ ~ trickytrialsbackport:vault 0 replace {config:{loot_table:"mypack:vault/treasure",key_item:{id:"minecraft:gold_ingot",count:3}}}
```

A spawner can also hold a config written out in full in `normal_config` instead of a name. Using a spawn egg on a trial spawner in creative replaces its mobs with the egg's, as in 1.21.

## For mod authors

`com.exiledradio.trickytrialsbackport.api.TrialChambersApi`, called in pre-init, init or post-init:

```java
TrialChambersApi.registerSpawnerConfig(new ResourceLocation("mymod", "trial_chamber/knight/normal"), configJson);
TrialChambersApi.registerLootTable(new ResourceLocation("mymod", "equipment/knight"), tableJson);
TrialChambersApi.addChamberRules("mymod", rulesJson); // chambers.json's format
```

A pack's file of the same name replaces yours, and the pack's `chambers.json` rules are asked before yours.

Events on `MinecraftForge.EVENT_BUS`:

| Event | When | What you can do |
|---|---|---|
| `ChamberSpawnerEvent` | A chamber places a trial spawner, after the rules | Set its configs, cooldown and player range |
| `ChamberVaultEvent` | A chamber places a vault, after the rules | Set its loot table and key |
| `TrialSpawnerMobEvent` | A spawner is about to add a mob (geared, not yet in the world) | Change the mob; cancel to skip this spawn |
| `VaultRewardEvent` | A vault was unlocked and its loot rolled | Change the item list |

`ChamberSpawnerEvent` and `ChamberVaultEvent` fire during world generation: only read the world near the block.
