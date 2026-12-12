package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.ModConfig;
import com.exiledradio.trickytrialsbackport.asm.MechanicsTransformer;
import com.exiledradio.trickytrialsbackport.common.Content;
import com.exiledradio.trickytrialsbackport.common.VanillaAdvancements;
import com.exiledradio.trickytrialsbackport.copper.CopperBlocks;
import com.exiledradio.trickytrialsbackport.copper.CopperContent;
import com.exiledradio.trickytrialsbackport.tweaks.Leads;
import com.exiledradio.trickytrialsbackport.tweaks.Tweaks;

import net.minecraft.advancements.Advancement;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.BlockSourceImpl;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Method;
import java.util.List;

/** 1.21.6's lead rework and 1.21's vanilla advancement edits (Lighten Up, the monster and effect lists). */
public final class LeadsSelfTest implements SelfTest {

    private static final Method UPDATE_LEASHED = ReflectionHelper.findMethod(EntityLiving.class, "updateLeashedState", "func_110159_bB");

    @Override
    public String name() {
        return "leads";
    }

    @Override
    public void run(Check c) throws Exception {
        if (Tweaks.on(ModConfig.tweaks.leads)) {
            c.ok(MechanicsTransformer.APPLIED.contains("P7"), "patch P7 applied (lead physics hook)");
            c.eq(0.05D, Leads.ropeWidth(), "the rope is 1.21.6's 0.05 wide");
            for (net.minecraft.util.SoundEvent sound : Leads.SOUNDS) {
                c.ok(net.minecraft.util.SoundEvent.REGISTRY.getIDForObject(sound) >= 0, "sound registered: " + sound.getRegistryName());
            }
            BlockPos area = c.area();
            physics(c, area);
            snap(c, area);
            letGo(c, area);
            knots(c, area);
            dispenser(c, area);
        }
        advancements(c);
        lightenUp(c);
    }

    private static EntityCow cow(Check c, double x, double y, double z, float yaw) {
        EntityCow cow = new EntityCow(c.world);
        cow.setLocationAndAngles(x, y, z, yaw, 0.0F);
        c.world.spawnEntity(cow);
        return cow;
    }

    private static EntityPig post(Check c, double x, double y, double z) {
        EntityPig pig = new EntityPig(c.world);
        pig.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
        pig.setNoAI(true);
        c.world.spawnEntity(pig);
        return pig;
    }

    private static void tickLeash(EntityLiving mob) throws Exception {
        UPDATE_LEASHED.invoke(mob);
    }

    /** Past the elastic distance the spring pulls toward the holder and turns a mob held off its axis. */
    private void physics(Check c, BlockPos area) throws Exception {
        double y = area.getY();
        EntityPig holder = post(c, area.getX() + 2.5, y, area.getZ() + 2.5);
        // 9 blocks east of the holder, facing south: its attachment point (in front) is off the line, so it turns.
        EntityCow cow = cow(c, area.getX() + 11.5, y, area.getZ() + 2.5, 0.0F);
        cow.setLeashHolder(holder, false);
        cow.motionX = 0;
        cow.motionY = 0;
        cow.motionZ = 0;
        tickLeash(cow);
        c.ok(cow.getLeashed(), "9 blocks: still leashed");
        c.ok(cow.motionX < -0.05D, "the spring pulls it toward the holder: " + cow.motionX);
        c.ok(Math.abs(cow.motionY) < Math.abs(cow.motionX), "far less upward than sideways (axis elasticity 0.2 against 0.8)");
        c.ok(Leads.angularMomentum(cow) != 0.0D, "and turns it (torque on the off-axis attachment point): " + Leads.angularMomentum(cow));
        // Close by: 1.12.2's walk to the holder, no spring.
        EntityCow near = cow(c, area.getX() + 4.5, y, area.getZ() + 2.5, 0.0F);
        near.setLeashHolder(holder, false);
        near.motionX = 0;
        c.ok(!Leads.creatureLeash(near), "2 blocks: 1.12.2's close-range walk runs");
        c.eq(0.0D, near.motionX, "no spring within the elastic distance");
        cow.setDead();
        near.setDead();
        holder.setDead();
    }

    /** Past 12 blocks between centers the lead snaps and drops. */
    private void snap(Check c, BlockPos area) throws Exception {
        double y = area.getY();
        EntityPig holder = post(c, area.getX() + 2.5, y, area.getZ() + 8.5);
        EntityCow cow = cow(c, area.getX() + 15.0, y, area.getZ() + 8.5, 0.0F);
        cow.setLeashHolder(holder, false);
        tickLeash(cow);
        c.ok(!cow.getLeashed(), "12.5 blocks: the lead snaps");
        c.ok(leads(c, cow) > 0, "and drops a lead");
        cow.setDead();
        holder.setDead();
    }

    private static int leads(Check c, EntityLiving near) {
        int n = 0;
        for (EntityItem e : c.world.getEntitiesWithinAABB(EntityItem.class, near.getEntityBoundingBox().grow(3.0D))) {
            if (e.getItem().getItem() == Items.LEAD) {
                n += e.getItem().getCount();
                e.setDead();
            }
        }
        return n;
    }

    /** {@code dropAllLeashConnections}: a holder lets go of all its leads at once. */
    private void letGo(Check c, BlockPos area) {
        FakePlayer player = c.player("leads", area.add(2, 0, 14));
        EntityCow a = cow(c, area.getX() + 4.5, area.getY(), area.getZ() + 14.5, 0.0F);
        EntityCow b = cow(c, area.getX() + 5.5, area.getY(), area.getZ() + 14.5, 0.0F);
        a.setLeashHolder(player, false);
        b.setLeashHolder(player, false);
        c.ok(Leads.dropAll(player), "a holder lets go");
        c.ok(!a.getLeashed() && !b.getLeashed(), "of every lead");
        a.setDead();
        b.setDead();
    }

    private void knots(Check c, BlockPos area) {
        BlockPos fence = area.add(10, 0, 14);
        c.world.setBlockState(fence, Blocks.OAK_FENCE.getDefaultState());
        FakePlayer player = c.player("knots", fence.west(2));
        // Shears cut every lead on a knot.
        EntityLeashKnot knot = EntityLeashKnot.createKnot(c.world, fence);
        EntityCow cow = cow(c, fence.getX() + 2.5, fence.getY(), fence.getZ() + 0.5, 0.0F);
        cow.setLeashHolder(knot, false);
        player.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.SHEARS));
        PlayerInteractEvent.EntityInteract e = new PlayerInteractEvent.EntityInteract(player, EnumHand.MAIN_HAND, knot);
        MinecraftForge.EVENT_BUS.post(e);
        c.ok(e.isCanceled() && !cow.getLeashed() && knot.isDead, "shears cut a knot's leads and the knot goes");
        c.eq(1, player.getHeldItemMainhand().getItemDamage(), "the shears take one damage");
        leads(c, cow);
        // A plain click takes the knot's mobs onto the player.
        EntityLeashKnot knot2 = EntityLeashKnot.createKnot(c.world, fence);
        cow.setLeashHolder(knot2, false);
        player.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
        player.setSneaking(false);
        e = new PlayerInteractEvent.EntityInteract(player, EnumHand.MAIN_HAND, knot2);
        MinecraftForge.EVENT_BUS.post(e);
        c.ok(e.isCanceled() && cow.getLeashHolder() == player && knot2.isDead, "a click takes the knot's leads onto the player");
        cow.clearLeashed(true, false);
        cow.setDead();
        c.world.setBlockToAir(fence);
    }

    private void dispenser(Check c, BlockPos area) {
        BlockPos pos = area.add(16, 0, 14);
        c.world.setBlockState(pos, Blocks.DISPENSER.getDefaultState().withProperty(BlockDispenser.FACING, EnumFacing.EAST));
        EntityPig holder = post(c, pos.getX() + 4.5, pos.getY(), pos.getZ() + 0.5);
        EntityCow cow = cow(c, pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5, 0.0F);
        cow.setLeashHolder(holder, false);
        ItemStack shears = new ItemStack(Items.SHEARS);
        ItemStack back = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(Items.SHEARS).dispense(new BlockSourceImpl(c.world, pos), shears);
        c.ok(!cow.getLeashed(), "shears from a dispenser cut the lead of the mob in front");
        c.ok(back.getItem() == Items.SHEARS && back.getItemDamage() == 1, "and stay in it, one damage taken");
        leads(c, cow);
        cow.setDead();
        holder.setDead();
        c.world.setBlockToAir(pos);
    }

    // ------------------------------------------------------------------------------------------

    private void advancements(Check c) throws Exception {
        net.minecraft.server.MinecraftServer server = c.world.getMinecraftServer();
        List<ResourceLocation> mobs = VanillaAdvancements.mobs();
        c.ok(mobs.contains(Content.id("breeze")) && mobs.contains(Content.id("bogged")), "the breeze and the bogged are listed: " + mobs);
        c.ok(com.exiledradio.backportcore.advancement.MonsterHunter.mobs().containsAll(mobs), "Core's Monster Hunter has them all");
        Advancement all = server.getAdvancementManager().getAdvancement(com.exiledradio.backportcore.advancement.MonsterHunter.KILL_ALL_MOBS);
        Advancement any = server.getAdvancementManager().getAdvancement(com.exiledradio.backportcore.advancement.MonsterHunter.KILL_A_MOB);
        for (ResourceLocation mob : mobs) {
            c.ok(all.getCriteria().containsKey(mob.toString()), "Monsters Hunted needs " + mob);
            c.ok(any.getCriteria().containsKey(mob.toString()), "Monster Hunter takes " + mob);
        }
        for (String e : new String[] {"trial_omen", "infested", "wind_charged", "breath_of_the_nautilus"}) {
            Potion p = com.exiledradio.backportcore.advancement.AllEffects.effect(e);
            c.ok(p != null && com.exiledradio.trickytrialsbackport.common.VanillaIds.id(e).equals(p.getRegistryName()), "How Did We Get Here? takes our " + e);
        }
        Advancement effects = server.getAdvancementManager().getAdvancement(com.exiledradio.backportcore.advancement.AllEffects.ID);
        c.ok(VanillaAdvancements.effectsOf(effects).contains(com.exiledradio.trickytrialsbackport.common.VanillaIds.id("trial_omen")), "the loaded advancement asks for Trial Omen");
        VanillaAdvancements.check(server);
        Advancement potions = server.getAdvancementManager().getAdvancement(VanillaAdvancements.ALL_POTIONS);
        List<ResourceLocation> p = VanillaAdvancements.effectsOf(potions);
        c.ok(p.contains(com.exiledradio.trickytrialsbackport.common.VanillaIds.id("weaving")) && p.contains(com.exiledradio.trickytrialsbackport.common.VanillaIds.id("infested")) && !p.contains(com.exiledradio.trickytrialsbackport.common.VanillaIds.id("trial_omen"))
                && p.contains(new ResourceLocation("speed")), "A Furious Cocktail takes the 1.21 potions and keeps Speed: " + p.size());
        c.eq(1, potions.getCriteria().size(), "still one criterion: all the effects at once");
        VanillaAdvancements.check(server);
        c.eq(p.size(), VanillaAdvancements.effectsOf(potions).size(), "checking again adds nothing");
    }

    /** Lighten Up: an axe scrapes a lit exposed bulb. */
    private void lightenUp(Check c) {
        if (!CopperContent.enabled()) {
            return;
        }
        Advancement adv = c.world.getMinecraftServer().getAdvancementManager().getAdvancement(Content.id("adventure/lighten_up"));
        if (!c.ok(adv != null, "Lighten Up is loaded")) {
            return;
        }
        BlockPos pos = c.area().add(2, 0, 2);
        Block exposed = ForgeRegistries.BLOCKS.getValue(Content.id("exposed_copper_bulb"));
        EntityPlayerMP player = Players.real(c.world, "lighten_up");
        player.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 1.5);
        EntityPlayerMP mp = player;
        c.ok(!mp.getAdvancements().getProgress(adv).isDone(), "not done yet");
        // An unlit one does not count.
        c.world.setBlockState(pos, exposed.getDefaultState(), 2);
        player.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        click(player, pos);
        c.ok(!mp.getAdvancements().getProgress(adv).isDone(), "scraping an unlit bulb does not count");
        c.world.setBlockState(pos, exposed.getDefaultState().withProperty(CopperBlocks.Bulb.LIT, true), 2);
        click(player, pos);
        IBlockState now = c.world.getBlockState(pos);
        c.eq(ForgeRegistries.BLOCKS.getValue(Content.id("copper_bulb")), now.getBlock(), "the axe scraped it");
        c.ok(mp.getAdvancements().getProgress(adv).isDone(), "Lighten Up granted");
        c.world.setBlockToAir(pos);
    }

    private static void click(net.minecraft.entity.player.EntityPlayer player, BlockPos pos) {
        MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, EnumHand.MAIN_HAND, pos, EnumFacing.UP, new Vec3d(pos)));
    }
}
