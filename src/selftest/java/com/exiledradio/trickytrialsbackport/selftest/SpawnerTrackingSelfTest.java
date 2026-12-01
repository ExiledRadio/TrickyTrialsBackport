package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.TrickyTrialsBackport;
import com.exiledradio.trickytrialsbackport.trial.Omens;
import com.exiledradio.trickytrialsbackport.trial.SpawnerConfig;
import com.exiledradio.trickytrialsbackport.trial.TileEntityTrialSpawner;
import com.exiledradio.trickytrialsbackport.trial.TrialContent;
import com.exiledradio.trickytrialsbackport.trial.TrialSpawnerPhase;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Trial spawners keep count when another mod replaces a spawned mob. Special Mobs cancels the mob's world join and
 * spawns a copy (new UUID, same NBT) on a later server tick; the spawner must count the copy as its own mob, not see a
 * failed spawn and try again every tick. The first part copies Special Mobs' replacer exactly and always runs; the
 * second runs the real mod when it is installed (eclipse/mods).
 */
public final class SpawnerTrackingSelfTest implements SelfTest {

    private static final String ZOMBIE = "minecraft:trial_chamber/melee/zombie";
    private static final String SKELETON = "minecraft:trial_chamber/ranged/skeleton";
    private static final String SPIDER = "minecraft:trial_chamber/melee/spider";

    @Override
    public String name() {
        return "spawnertracking";
    }

    @Override
    public void run(Check c) {
        WorldInfo info = c.world.getWorldInfo();
        long savedTime = info.getWorldTotalTime();
        BlockPos area = c.area();
        try {
            Replacer replacer = new Replacer();
            MinecraftForge.EVENT_BUS.register(replacer);
            try {
                // With Special Mobs installed too, its replacer copies the copy: a chain of two hand-overs.
                trial(c, area.add(8, 0, 40), ZOMBIE, false, "replaced zombies", replacer, Loader.isModLoaded("specialmobs"));
            } finally {
                MinecraftForge.EVENT_BUS.unregister(replacer);
            }
            if (Loader.isModLoaded("specialmobs")) {
                trial(c, area.add(8, 0, 72), ZOMBIE, false, "Special Mobs zombies", null, true);
                trial(c, area.add(40, 0, 72), SKELETON, false, "Special Mobs skeletons", null, true);
                trial(c, area.add(72, 0, 72), SPIDER, false, "Special Mobs spiders", null, true);
                trial(c, area.add(8, 0, 104), ZOMBIE, true, "Special Mobs ominous zombies", null, true);
            }
        } finally {
            info.setWorldTotalTime(savedTime);
        }
    }

    /**
     * One trial: 600 ticks with nothing killed (the mobs near the spawner must stay at the simultaneous cap), then
     * every mob killed each 100 ticks until the trial ends (every mob it made, total cap, then the reward).
     */
    private void trial(Check c, BlockPos pos, String config, boolean ominous, String what, Replacer replacer, boolean serverTicks) {
        c.fill(pos.add(-12, -1, -12), pos.add(12, -1, 12), net.minecraft.init.Blocks.STONE.getDefaultState());
        c.fill(pos.add(-12, 0, -12), pos.add(12, 4, 12), net.minecraft.init.Blocks.AIR.getDefaultState());
        c.world.setBlockState(pos, TrialContent.trialSpawner.getDefaultState(), 3);
        TileEntityTrialSpawner te = (TileEntityTrialSpawner) c.world.getTileEntity(pos);
        te.overridePeacefulAndMobSpawnRule();
        te.configure(config + "/normal", config + "/ominous");
        EntityPlayerMP player = Players.real(c.world, "tracked" + pos.toLong());
        player.setPosition(pos.getX() + 4.5, pos.getY(), pos.getZ() + 0.5);
        if (ominous) {
            player.addPotionEffect(new PotionEffect(Omens.badOmen(), 120000, 0));
        }
        te.onlySelectPlayers(Collections.singletonList(player));
        AxisAlignedBB box = new AxisAlignedBB(pos).grow(24);
        try {
            long t = 3000000L + (pos.toLong() & 0xFFFF);
            time(c, t);
            te.update();
            t = nextScan(pos, t + 1);
            time(c, t);
            te.update();
            c.eq(TrialSpawnerPhase.ACTIVE, te.getPhase(), what + ": the trial starts");
            c.eq(ominous, te.isOminous(), what + ": ominous as set");
            SpawnerConfig cfg = te.activeConfig();
            int simultaneous = cap(cfg, "targetSimultaneousMobs");
            int total = cap(cfg, "targetTotalMobs");
            Set<UUID> seen = new HashSet<UUID>();
            int maxNear = 0;
            StringBuilder samples = new StringBuilder();
            for (int i = 1; i <= 600; i++) {
                time(c, ++t);
                step(c, te, replacer, serverTicks);
                int near = mobs(c, box, seen);
                maxNear = Math.max(maxNear, near);
                if (i % 100 == 0) {
                    samples.append(' ').append(i).append("t=").append(near);
                }
            }
            TrickyTrialsBackport.LOGGER.info("SPAWNERTRACK {} (cap {} at once, {} in all): alive near the spawner{}; max {}",
                    what, simultaneous, total, samples, maxNear);
            c.ok(maxNear <= simultaneous, what + ": at most " + simultaneous + " at once (saw " + maxNear + ")");
            boolean tracksReal = true;
            for (UUID id : te.currentMobs()) {
                Entity e = c.world.getEntityFromUuid(id);
                tracksReal &= e != null && e.isEntityAlive();
            }
            c.ok(tracksReal && te.currentMobs().size() == mobs(c, box, seen), what + ": the spawner tracks the mobs standing there");
            for (int i = 0; i < 6000 && te.getPhase() == TrialSpawnerPhase.ACTIVE; i++) {
                time(c, ++t);
                step(c, te, replacer, serverTicks);
                mobs(c, box, seen);
                if (i % 100 == 99) {
                    for (EntityMob mob : c.world.getEntitiesWithinAABB(EntityMob.class, box)) {
                        c.world.removeEntityDangerously(mob);
                    }
                }
            }
            TrickyTrialsBackport.LOGGER.info("SPAWNERTRACK {}: {} mobs in all, phase {}", what, seen.size(), te.getPhase());
            c.eq(total, seen.size(), what + ": " + total + " mobs in all");
            c.eq(TrialSpawnerPhase.WAITING_FOR_REWARD_EJECTION, te.getPhase(), what + ": all dead, the reward comes");
            for (int i = 0; i < 300 && te.getPhase() != TrialSpawnerPhase.COOLDOWN; i++) {
                time(c, ++t);
                step(c, te, replacer, serverTicks);
            }
            c.eq(TrialSpawnerPhase.COOLDOWN, te.getPhase(), what + ": reward ejected");
            int ejected = 0;
            for (EntityItem item : c.world.getEntitiesWithinAABB(EntityItem.class, new AxisAlignedBB(pos).grow(4))) {
                ejected += item.getItem().getCount();
                item.setDead();
            }
            // A key or consumables, picked at random as in 1.21.
            c.ok(ejected > 0, what + ": the reward is ejected");
        } finally {
            for (Entity e : c.world.getEntitiesWithinAABB(Entity.class, box)) {
                if (!(e instanceof EntityPlayerMP)) {
                    c.world.removeEntityDangerously(e);
                }
            }
            c.world.setBlockToAir(pos);
        }
    }

    private static void step(Check c, TileEntityTrialSpawner te, Replacer replacer, boolean serverTicks) {
        te.update();
        if (replacer != null) {
            replacer.drain(c.world);
        }
        if (serverTicks) {
            // Special Mobs replaces at the end of a server tick.
            FMLCommonHandler.instance().onPostServerTick();
        }
    }

    /** Live hostile mobs in the box; adds them to {@code seen}. */
    private static int mobs(Check c, AxisAlignedBB box, Set<UUID> seen) {
        int n = 0;
        List<EntityMob> list = c.world.getEntitiesWithinAABB(EntityMob.class, box);
        for (EntityMob mob : list) {
            if (mob.isEntityAlive()) {
                n++;
                seen.add(mob.getUniqueID());
            }
        }
        return n;
    }

    private static int cap(SpawnerConfig cfg, String method) {
        try {
            Method m = SpawnerConfig.class.getDeclaredMethod(method, int.class);
            m.setAccessible(true);
            return (Integer) m.invoke(cfg, 0);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static void time(Check c, long t) {
        c.world.getWorldInfo().setWorldTotalTime(t);
    }

    private static long nextScan(BlockPos pos, long from) {
        long t = from;
        while ((pos.toLong() + t) % 20L != 0L) {
            t++;
        }
        return t;
    }

    /** Special Mobs 1.0.4's SpecialMobReplacer, for zombies: cancel the join, copy the mob a tick later, one per tick. */
    public static final class Replacer {
        private static final String FLAG = "SelfTestReplacerInit";
        private final Deque<Entity> queue = new ArrayDeque<Entity>();

        @SubscribeEvent(priority = net.minecraftforge.fml.common.eventhandler.EventPriority.HIGHEST)
        public void join(EntityJoinWorldEvent event) {
            Entity entity = event.getEntity();
            if (entity.world.isRemote || entity.getClass() != EntityZombie.class || entity.getEntityData().getBoolean(FLAG)) {
                return;
            }
            entity.getEntityData().setBoolean(FLAG, true);
            this.queue.addLast(entity);
            event.setCanceled(true);
        }

        void drain(WorldServer world) {
            Entity old = this.queue.pollFirst();
            if (old == null) {
                return;
            }
            NBTTagCompound tag = old.writeToNBT(new NBTTagCompound());
            tag.removeTag("UUIDMost");
            tag.removeTag("UUIDLeast");
            EntityZombie copy = new EntityZombie(world);
            copy.readFromNBT(tag);
            old.setDead();
            world.spawnEntity(copy);
        }
    }
}
