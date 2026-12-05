package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.common.Owners;
import com.exiledradio.trickytrialsbackport.coppergolem.CopperGolemEvents;
import com.exiledradio.trickytrialsbackport.coppergolem.EntityCopperGolem;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Extra Golems (and its add-ons) never stop this mod's copper golem: a player puts a carved pumpkin or Extra Golems'
 * golem head on this mod's copper, through the real right-click path (Forge's RightClickBlock, where Extra Golems
 * places pumpkins itself when its "Pumpkin Builds Golems" is on, then the item's placement with block snapshots).
 * Run with Extra Golems in eclipse/mods: {@code runServer -Pselftest=extragolems}.
 */
public final class ExtraGolemsSelfTest implements SelfTest {

    @Override
    public String name() {
        return "extragolems";
    }

    @Override
    public void run(Check c) {
        if (!Loader.isModLoaded("golems")) {
            return; // nothing to test without Extra Golems (so "all" runs pass)
        }
        Block copper = Owners.block("copper_block");
        Block head = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("golems", "golem_head"));
        c.ok(head != null && head != Blocks.AIR && CopperGolemEvents.golemHead() == head, "the golem head is known");
        BlockPos a = c.area();
        int x = 0;
        for (boolean pumpkinBuilds : new boolean[] {false, true}) {
            setPumpkinBuilds(c, pumpkinBuilds);
            String cfg = " (Pumpkin Builds Golems " + pumpkinBuilds + ")";
            x += 6;
            c.ok(build(c, a.add(x, 0, 0), copper, false, new ItemStack(CopperGolemEvents.carvedPumpkin())),
                    "a carved pumpkin on one copper block builds our copper golem" + cfg);
            c.ok(build(c, a.add(x, 0, 6), copper, true, new ItemStack(CopperGolemEvents.carvedPumpkin())),
                    "a carved pumpkin on a T of copper builds our copper golem" + cfg);
            c.ok(build(c, a.add(x, 0, 12), copper, false, new ItemStack(head)),
                    "a golem head on one copper block builds our copper golem" + cfg);
            c.ok(build(c, a.add(x, 0, 18), copper, true, new ItemStack(head)),
                    "a golem head on a T of copper builds our copper golem" + cfg);
        }
        setPumpkinBuilds(c, false);
    }

    /** Copper (one block or Extra Golems' T), then a player right-clicks its top with the head item. */
    private static boolean build(Check c, BlockPos base, Block copper, boolean t, ItemStack headItem) {
        c.fill(base.add(-2, 0, -2), base.add(2, 4, 2), Blocks.AIR.getDefaultState());
        BlockPos body = base;
        if (t) {
            c.world.setBlockState(base, copper.getDefaultState(), 3);
            body = base.up();
            c.world.setBlockState(body.east(), copper.getDefaultState(), 3);
            c.world.setBlockState(body.west(), copper.getDefaultState(), 3);
        }
        c.world.setBlockState(body, copper.getDefaultState(), 3);
        FakePlayer p = c.player("eg", body.south(3));
        p.setHeldItem(EnumHand.MAIN_HAND, headItem);
        p.interactionManager.processRightClickBlock(p, c.world, headItem, EnumHand.MAIN_HAND, body, EnumFacing.UP, 0.5F, 1.0F, 0.5F);
        List<Entity> golems = c.world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(body).grow(2.0D),
                e -> e instanceof net.minecraft.entity.monster.EntityGolem || e instanceof EntityCopperGolem);
        boolean ours = false;
        for (Entity e : golems) {
            c.ok(true, "  built " + e.getClass().getName());
            ours |= e instanceof EntityCopperGolem;
            e.setDead();
        }
        if (golems.isEmpty()) {
            c.ok(true, "  built nothing; top is " + c.world.getBlockState(body.up()));
        }
        return ours;
    }

    private static void setPumpkinBuilds(Check c, boolean on) {
        try {
            Field f = Class.forName("com.golems.main.Config").getDeclaredField("pumpkinBuildsGolem");
            f.setAccessible(true);
            f.setBoolean(null, on);
        } catch (ReflectiveOperationException e) {
            c.fail("set Extra Golems' Pumpkin Builds Golems: " + e);
        }
    }
}
