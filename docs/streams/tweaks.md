# Stream 25: smaller changes (tweaks)

1.21 to 1.21.11's changes to things 1.12.2 already has. Package `tweaks`, config category `tweaks` (one switch per
change, on by default, under the stream's `enabled`), self-tests `-Pselftest=tweaks` (P4) and `-Pselftest=mechanics`
(everything below). Patches: `docs/PATCHES.md` (P4, P5-P15, P29, P30). Values were read from 1.21.11's decompiled classes
(`G:/MCDownloads/tr-mech-decomp/out`) and its data, and checked against minecraft.wiki's version pages.

## Built

| Setting | Version | What changes | How |
| --- | --- | --- | --- |
| `ridersThroughPortals` | 1.21 | A mount or vehicle with riders goes through nether and end portals; the riders follow and mount it again. Leaving the End, a player rider who has not seen the credits keeps everyone there (1.21's `canTeleport`). Nether portals take a ridden vehicle at once (1.21's transition time 0 for non-players). | `PortalTravel`: after each world's entity tick, ridden root vehicles touching `portal` / `end_portal` blocks are sent with 1.12.2's own `changeDimension`, then each rider (recursively) to the vehicle's new spot. |
| `pearlsAcrossDimensions` | 1.21 | A pearl that went through a portal still teleports its thrower, into the pearl's dimension (5 damage for a player, through the dimension change's grace as 1.21 allows; 5% endermite). | `PortalTravel`: thrower remembered by UUID and given back to the pearl's copy; `ProjectileImpactEvent.Throwable`. |
| `pearlsLoadChunks` | 1.21.2 | A player's pearl keeps its 3x3 chunks loaded and ticking; chunks it leaves stay 40 ticks (the ticket timeout). Pearls leave with their thrower on logout and come back on login. | `EnderPearlChunks`: one `ForgeChunkManager` ticket per pearl, never kept over a restart. |
| `tntThroughPortals` | 1.21 | Primed TNT goes through nether portals and, once through, cannot break portal blocks. | `PortalTravel` (1.12.2's TNT never runs the portal countdown). |
| `portalCooldowns` | 1.21.2 | Boats and minecarts 0.5 s, projectiles 0.1 s, a player-ridden mount its rider's. | P5. |
| `saddleRecipe` | 1.21.6 | 3 leather around an iron ingot make a saddle; unlocked with the first leather. | Recipe registry event, recipe advancement. Restart. |
| `saddleLoot` | 1.21.6 | Dungeon, desert and jungle temple, stronghold corridor chests: 1-5 leather (same weight) for the saddle. | `LootTableLoadEvent`. Wild Update's ancient city table already has 1.21.11's leather. |
| `shearsRemoveEquipment` | 1.21.6 | Shears cut a mob's leads (its own and those it holds), else take off horse armor or a llama's carpet, else a saddle (horses, donkeys, mules, pigs); not while ridden or sneaking. 1.21.6's unequip and snip sounds. | `EntityInteract`. |
| `horsesEatCarrots` | 1.21.6 | Horses, donkeys and mules eat carrots as apples: 3 health, 60 ticks of growth, 3 temper. | `EntityInteract`. |
| `leads` | 1.21.6 | Sneak-use a mob to tie the mobs you lead to it (within 12 blocks, center to center); leads snap at 12 blocks with 1.21.6's break sound; past 6 the lead pulls as 1.21.6's damped spring at the mob's attachment point (`Leashable` constants: axis elasticity 0.8/0.2/0.8, torsion 10, stiffness 0.11, the 0.3 when already moving that way, angular friction; four points between a happy ghast and a horse), turning the mob; closer, 1.12.2's walk to the holder. A rocket boost while gliding lets go of every lead. On a fence knot: shears cut its leads, a plain click takes its mobs onto you, sneaking does nothing. Shears in a dispenser cut the leads of the mob in front (wrapping any other mod's shears behavior). The rope is drawn 0.05 wide. | `EntityInteract`, `RightClickItem`, dispenser registry at post-init; P7, P28. |
| `leadRecipe` | 1.21.6 | 5 string make 2 leads; 1.12.2's slimeball recipe is removed. | Recipe registry event. Restart. |
| `projectileKnockback` | 1.21 | Projectiles knock back along their flight (potions and fireworks away from themselves), shot by anyone or by a dispenser. | P6. |
| `axeShield` | 1.21 | Axe in the main hand, shield in the off hand, not sneaking: use raises the shield. | `RightClickBlock` at highest priority, ahead of the family's stripping and scraping events. |
| `witchRedstone` | 1.21 | Witches always drop 4-8 redstone (Looting +0-1), in a pool of its own. | `LootTableLoadEvent`. |
| `noSpawnChunks` | 1.21.9 | No spawn chunks and no start area. With Trails & Tales, its radius is set to 0. | P15, or T&T's P10. Restart. |
| `noSpawnInvulnerability` | 1.21.4 | No 3 s of immunity after joining or respawning. | `EntityJoinWorldEvent`. |
| `waterBreathingRefillsAir` | 1.21.4 | Water Breathing (and Update Aquatic's Conduit Power) add 4 air a tick under water. | `LivingUpdateEvent`. |
| `elytraEndsSprint` | 1.21.4 | Gliding ends sprinting. | Client player tick. |
| `elytraClimbables` | 1.21.5, 1.21.11 | Gliding into a ladder or other climbable ends the flight; vines (any `*vines*`) are glided through. | `LivingUpdateEvent`. |
| `protectionStacks` | 1.21 | Fire Protection's burn time (-15% a level) and Blast Protection's knockback (-15% a level, at most 100%) sum over the armor worn. | P10. |
| `panic` | 1.21, 1.21.11 | Panic for 2 s after a panic-causing damage type (1.21's `#panic_causes`), adult polar bears only from fire, cactus, freezing and lightning; mounts steered by a mob never panic. | 1.12.2's panic goals swapped on join. |
| `crystalsFireImmune` | 1.21 | End crystals ignore fire damage. | P11. |
| `mixedDoubleDoors` | 1.21 | Doors of any two materials pair into a double door. | P8. |
| `splashDistance` | 1.21.2 | Splash strength from the potion's box (moved to the hit) to the mob's box, grown by the projectile margin. | P12. |
| `pumpkinHidesMapMarker` | 1.21.2 | A pumpkin on the head hides you from other players' maps. | P13. |
| `toolFreeDrops` | 1.21.4 | Iron doors, the four pressure plates, brewing stands, ender chests (obsidian), and the family's bells, lanterns, soul lanterns and copper doors drop when broken without the right tool. | `HarvestCheck`. |
| `saddleThorns` | 1.21.5 | Thorns on a horse's saddle hurts its attackers. | `LivingHurtEvent`. |
| `portalsDropBlocks` | 1.21 | The End's obsidian platform breaks what it replaces as if mined. | P14. |
| `fireNearPlayers` | 1.21.5 | Fire neither burns nor spreads unless a player is within 128 blocks, or `allowFireTicksAwayFromPlayer` is true. | P9. |
| `headNames` | 1.21.9 | A mob head keeps its custom name when placed and mined. | Place event and drops event; the name in the skull's Forge tile data. |
| `wolfFood` | 1.21.2 | Wolves eat `#wolf_food`: meat, cod, salmon (raw and cooked), tropical fish, pufferfish, rabbit stew. A hurt tame wolf heals twice the food's nutrition (1.21.11's `Wolf.mobInteract`, meat too); fish and stew breed, grow and are begged for; the stew leaves its bowl (`Mob.usePlayerItem`). | P29; `EntityInteract` (`MoreTweaks`). |
| `xpOrbsBounce` | 1.21.4 | An orb landing faster than its gravity bounces up at 0.4 of its fall speed (`ExperienceOrb.tick`). | P30. |
| `ironSounds` | 1.21.5 | Iron blocks, iron bars, iron doors, iron trapdoors and heavy weighted pressure plates take `SoundType.IRON` (`block.iron.*`, volume and pitch 1; `BlockSetType.IRON` gives the door, trapdoor and plate theirs). | `Block.setSoundType` by reflection at init. Restart. |
| `quietPistons` | 1.21 | `block.piston.extend` and `contract` fade out over 8 blocks (1.21's `attenuation_distance`), not 16. | Client `PlaySoundSourceEvent`, as Core's `SoundDistances`. |
| `rocketsBoostOnBlocks` | 1.21.6 | A rocket used on a block while gliding boosts instead of being placed; the block is still used first (`FireworkRocketItem.useOn` passes when `isFallFlying`). | `RightClickBlock`: item use denied. |
| `gameRules` | 1.21.5, 1.21.9 | `tntExplodes`, `allowFireTicksAwayFromPlayer`, `allowEnteringNetherUsingPortals`, `spawnMonsters`, `pvp`, `commandBlocksEnabled`, `spawnerBlocksEnabled`, with 1.21's names of the time (1.21.11's renames are out of scope). | `GameRuleTweaks`. |

| (tweaks on) | 1.21.2-1.21.11 | `SmallChanges`: Peaceful gives a saturation a second up to 20; redstone lamps show terracotta orange on maps; blindness stops sprinting; natural bat spawns follow 1.21.11's `checkBatSpawnRules` (any depth below the surface, no Halloween boost, on stone, deepslate or tuff). | `PlayerTickEvent`, `CheckSpawn`, reflection on `Block.blockMapColor` and `FoodStats`. |

## Not the same as vanilla

- `tntExplodes false`: 1.21.5 never primes the TNT block; here it primes and then fizzles (the block is used up).
- `spawnerBlocksEnabled false` stops 1.12.2's spawners; this mod's trial spawners do not read it yet.
- Saddle Thorns: Curse of Binding on a saddle and the saddle's enchantment glint on the mob are not done.
- Lead physics: 1.21.6's rope sag (`slack`) and its attachment offsets are not drawn; the rope keeps 1.12.2's curve and ends, only wider.
- A server player's motion for the lead spring is its last step (1.12.2 keeps no server-side player motion).
- The End exit portal and the eye-filled end portal (1.21.5's "drop the blocks in their radius") still overwrite blocks;
  only the obsidian platform drops them.

## Owned elsewhere or left

- 1.20 and 1.20.5 changes (player head names, hopper and mob tweaks, `enderPearlsVanishOnDeath`,
  `playersNetherPortal*Delay`, `projectilesCanBreakBlocks`): Trails & Tales.
- Copper equipment on geared mobs (1.21.9): needs stream 20's copper armor and tools.
- Mob weapon preference (1.21.4): needs a rewrite of 1.12.2's pickup decision in `EntityLiving.updateEquipmentIfNeeded`; left.
- Leashed boats (1.21): 1.12.2 leashes only `EntityLiving`; needs its own lead entity link and renderer; left.
- The world border stopping projectiles (1.21.2): left.
- `locatorBar` (1.21.6): stream 18. `disablePlayerMovementCheck` (1.21.2): server anti-cheat, technical.
- Streams 16 (farm animal variants), 22 (spear zombies) and 24 (zombie horses): their own streams.
