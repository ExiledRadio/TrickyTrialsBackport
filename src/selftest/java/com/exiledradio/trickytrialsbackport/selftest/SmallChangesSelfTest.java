package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.ModConfig;
import com.exiledradio.trickytrialsbackport.common.Content;
import com.exiledradio.trickytrialsbackport.creaking.CreakingContent;
import com.exiledradio.trickytrialsbackport.creaking.IllagersFleeCreaking;
import com.exiledradio.trickytrialsbackport.tweaks.SmallChanges;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityEvoker;
import net.minecraft.entity.monster.EntityVindicator;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.init.Blocks;
import net.minecraft.util.FoodStats;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** The audit's smaller 1.21.x changes: grates, lamps on maps, Peaceful saturation, bats, illagers and the creaking. */
public final class SmallChangesSelfTest implements SelfTest {

    @Override
    public String name() {
        return "smallchanges";
    }

    @Override
    public void run(Check c) {
        Block grate = ForgeRegistries.BLOCKS.getValue(Content.id("copper_grate"));
        if (grate != null) {
            BlockPos pos = c.area().add(2, 0, 2);
            c.world.setBlockState(pos, grate.getDefaultState());
            c.ok(!grate.canCreatureSpawn(grate.getDefaultState(), c.world, pos, EntityLiving.SpawnPlacementType.ON_GROUND),
                    "no mob spawns on a copper grate");
            c.world.setBlockToAir(pos);
        }
        if (!ModConfig.tweaks.enabled) {
            return;
        }
        c.eq(MapColor.ORANGE_STAINED_HARDENED_CLAY, Blocks.REDSTONE_LAMP.getDefaultState().getMapColor(c.world, BlockPos.ORIGIN),
                "a redstone lamp shows terracotta orange on maps");
        c.eq(MapColor.ORANGE_STAINED_HARDENED_CLAY, Blocks.LIT_REDSTONE_LAMP.getDefaultState().getMapColor(c.world, BlockPos.ORIGIN),
                "lit too");

        FoodStats food = new FoodStats();
        float before = food.getSaturationLevel();
        SmallChanges.peacefulSaturation(food);
        c.eq(before + 1.0F, food.getSaturationLevel(), "Peaceful: one saturation a second");
        for (int i = 0; i < 30; i++) {
            SmallChanges.peacefulSaturation(food);
        }
        c.eq(20.0F, food.getSaturationLevel(), "up to 20");

        bats(c);
        illagers(c);
    }

    /** Bats: dark spots below the surface on stone, at any height (1.12.2: below sea level only). */
    private void bats(Check c) {
        BlockPos area = c.area();
        // A dark box high above sea level: stone floor, stone roof.
        BlockPos floor = area.add(8, 10, 8);
        // Light the box as a player would see it a tick later: Core's light engine holds a check until the chunks
        // around it are loaded, and these test areas are far from anything loaded, so load them and work the queue.
        // They load first: a neighbor loading populates the box's chunk, and an ore vein of gravel can take its floor.
        for (int cx = (floor.getX() - 18) >> 4; cx <= (floor.getX() + 18) >> 4; cx++) {
            for (int cz = (floor.getZ() - 18) >> 4; cz <= (floor.getZ() + 18) >> 4; cz++) {
                c.world.getChunk(cx, cz);
            }
        }
        c.fill(floor.add(-2, 0, -2), floor.add(2, 4, 2), Blocks.STONE.getDefaultState());
        c.fill(floor.add(-1, 1, -1), floor.add(1, 3, 1), Blocks.AIR.getDefaultState());
        BlockPos at = floor.up();
        for (BlockPos p : BlockPos.getAllInBox(floor.add(-1, 1, -1), floor.add(1, 3, 1))) {
            c.world.checkLight(p);
        }
        com.exiledradio.backportcore.light.LightEngine.drain(c.world);
        // In a full run the engine can still hold sky light from before the roof (it settles later). A sealed box is
        // dark, and bats need light 0 to 3 (a random 0-3 against the light), so set what it settles to.
        for (BlockPos p : BlockPos.getAllInBox(floor.add(-1, 1, -1), floor.add(1, 3, 1))) {
            c.world.setLightFor(net.minecraft.world.EnumSkyBlock.SKY, p, 0);
            c.world.setLightFor(net.minecraft.world.EnumSkyBlock.BLOCK, p, 0);
        }
        c.ok(c.world.getLightFromNeighbors(at) == 0, "the box is dark inside: light " + c.world.getLightFromNeighbors(at));
        c.ok(at.getY() > c.world.getSeaLevel(), "the test spot is above sea level");
        int yes = 0;
        for (int i = 0; i < 200; i++) {
            EntityBat bat = new EntityBat(c.world);
            bat.setLocationAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            if (SmallChanges.batMaySpawn(bat)) {
                yes++;
            }
        }
        c.ok(yes > 50 && yes < 150, "under a roof above sea level, bats may spawn about half the time: " + yes + " of 200 (light "
                + c.world.getLightFromNeighbors(at) + ", height " + c.world.getHeight(at.getX(), at.getZ()) + ", below "
                + c.world.getBlockState(at.down()).getBlock().getRegistryName() + ")");
        // Open sky: never.
        BlockPos open = area.add(20, 0, 20);
        c.world.setBlockState(open.down(), Blocks.STONE.getDefaultState());
        int sky = 0;
        for (int i = 0; i < 100; i++) {
            EntityBat bat = new EntityBat(c.world);
            bat.setLocationAndAngles(open.getX() + 0.5, open.getY(), open.getZ() + 0.5, 0.0F, 0.0F);
            sky += SmallChanges.batMaySpawn(bat) ? 1 : 0;
        }
        c.eq(0, sky, "never at the surface");
        // Not on dirt.
        c.world.setBlockState(floor, Blocks.DIRT.getDefaultState());
        int dirt = 0;
        for (int i = 0; i < 100; i++) {
            EntityBat bat = new EntityBat(c.world);
            bat.setLocationAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
            dirt += SmallChanges.batMaySpawn(bat) ? 1 : 0;
        }
        c.eq(0, dirt, "only on stone, deepslate or tuff");
    }

    private void illagers(Check c) {
        if (!CreakingContent.enabled()) {
            return;
        }
        BlockPos pos = c.area().add(4, 0, 4);
        EntityVindicator vindicator = new EntityVindicator(c.world);
        vindicator.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        c.world.spawnEntity(vindicator);
        EntityEvoker evoker = new EntityEvoker(c.world);
        evoker.setLocationAndAngles(pos.getX() + 2.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        c.world.spawnEntity(evoker);
        EntityZombie zombie = new EntityZombie(c.world);
        zombie.setLocationAndAngles(pos.getX() + 4.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        c.world.spawnEntity(zombie);
        c.eq(1, avoid(vindicator), "a vindicator keeps away from creakings (priority 1)");
        c.eq(3, avoid(evoker), "an evoker too (priority 3)");
        c.eq(-1, avoid(zombie), "a zombie does not");
        vindicator.setDead();
        evoker.setDead();
        zombie.setDead();
    }

    private static int avoid(EntityLiving mob) {
        for (EntityAITasks.EntityAITaskEntry e : mob.tasks.taskEntries) {
            if (e.action instanceof IllagersFleeCreaking.Avoid) {
                return e.priority;
            }
        }
        return -1;
    }
}
