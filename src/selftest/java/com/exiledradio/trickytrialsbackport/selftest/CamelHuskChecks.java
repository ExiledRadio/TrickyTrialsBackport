package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trailsandtalesbackport.camel.EntityCamel;
import com.exiledradio.trickytrialsbackport.common.Content;
import com.exiledradio.trickytrialsbackport.common.Owners;
import com.exiledradio.trickytrialsbackport.mounts.CamelHuskTestAccess;
import com.exiledradio.trickytrialsbackport.mounts.EntityCamelHusk;
import com.exiledradio.trickytrialsbackport.mounts.EntityParched;
import com.exiledradio.trickytrialsbackport.mounts.MountsContent;
import com.exiledradio.trickytrialsbackport.spear.SpearAttacks;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** {@link CamelHuskSelfTest}'s checks, in a class of their own since they name Trails &amp; Tales' camel. */
final class CamelHuskChecks {

    private final Check c;

    CamelHuskChecks(Check c) {
        this.c = c;
    }

    void run() {
        registration();
        mob();
        player();
        spawning();
        steering();
        drops();
    }

    private void registration() {
        c.eq(EntityCamelHusk.class, EntityList.getClass(Content.id("camel_husk")), "camel husk registered");
        c.eq(MountsContent.CAMEL_HUSK_ID, EntityRegistry.instance().lookupModSpawn(EntityCamelHusk.class, false).getModEntityId(),
                "camel husk entity id 66");
        c.ok(EntityList.ENTITY_EGGS.containsKey(Content.id("camel_husk")), "camel husk spawn egg");
        c.ok(c.world.getLootTableManager().getLootTableFromLocation(EntityCamelHusk.LOOT) != LootTable.EMPTY_LOOT_TABLE, "camel husk loot table");
        for (String s : new String[] {"ambient", "dash", "dash_ready", "death", "eat", "hurt", "saddle", "sit", "stand", "step", "step_sand"}) {
            c.ok(net.minecraftforge.fml.common.registry.ForgeRegistries.SOUND_EVENTS.containsKey(Content.id("entity.camel_husk." + s)),
                    "sound entity.camel_husk." + s);
        }
    }

    private EntityCamelHusk camel(BlockPos at) {
        EntityCamelHusk h = new EntityCamelHusk(c.world);
        h.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        h.onInitialSpawn(c.world.getDifficultyForLocation(at), null);
        c.world.spawnEntity(h);
        return h;
    }

    private EntityHusk husk(BlockPos at) {
        EntityHusk h = new EntityHusk(c.world);
        h.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        c.world.spawnEntity(h);
        return h;
    }

    private void tick(Entity... entities) {
        c.world.getWorldInfo().setWorldTotalTime(c.world.getTotalWorldTime() + 1);
        for (Entity e : entities) {
            c.world.updateEntity(e);
        }
    }

    private void mob() {
        BlockPos area = c.area();
        for (int i = 0; i < 30; i++) {
            EntityCamelHusk baby = camel(area.add(4, 0, 4));
            if (baby.isChild()) {
                c.fail("a camel husk spawned as a baby");
            }
            baby.setDead();
        }
        EntityCamelHusk h = camel(area.add(8, 0, 8));
        c.eq(32.0F, h.getHealth(), "32 health");
        c.eq(1.7F, h.width, "a camel's width");
        c.eq(EnumCreatureAttribute.UNDEAD, h.getCreatureAttribute(), "undead");
        c.ok(h.canBreatheUnderwater(), "does not drown");
        h.setGrowingAge(-24000);
        c.ok(!h.isChild(), "never a baby");
        c.eq(null, h.createChild(h), "no children");
        c.ok(h.isBreedingItem(new ItemStack(Items.RABBIT_FOOT)), "eats rabbit's feet");
        c.ok(!h.isBreedingItem(new ItemStack(Blocks.CACTUS)), "not cactus");
        c.ok(!h.isMobControlled(), "steered by nobody");
        EntityCamel camel = new EntityCamel(c.world);
        camel.setPosition(area.getX() + 12.5, area.getY(), area.getZ() + 12.5);
        c.world.spawnEntity(camel);
        camel.setInLove(null);
        c.ok(camel.isInLove() && !camel.canMateWith(h) && !h.canMateWith(camel), "a camel in love does not breed with it");
        camel.setDead();
        NBTTagCompound tag = new NBTTagCompound();
        h.writeToNBTOptional(tag);
        c.eq("trickytrialsbackport:camel_husk", tag.getString("id"), "saved under its id");
        Entity back = EntityList.createEntityFromNBT(tag, c.world);
        c.ok(back instanceof EntityCamelHusk, "loads back");
        h.setDead();
    }

    private void player() {
        BlockPos area = c.area();
        EntityCamelHusk h = camel(area.add(8, 0, 8));
        FakePlayer p = c.player("camelhusk", area.add(10, 0, 8));
        c.ok(!h.isNoDespawnRequired(), "despawns until used");
        h.setHealth(20.0F);
        p.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.RABBIT_FOOT, 3));
        h.processInitialInteract(p, EnumHand.MAIN_HAND);
        c.eq(22.0F, h.getHealth(), "a rabbit's foot heals 2");
        c.eq(2, p.getHeldItemMainhand().getCount(), "and is used up");
        c.ok(h.isNoDespawnRequired(), "used by a player, it stays");
        h.setHealth(32.0F);
        h.processInitialInteract(p, EnumHand.MAIN_HAND);
        c.eq(2, p.getHeldItemMainhand().getCount(), "at full health it takes none");
        c.ok(!h.isInLove(), "and never falls in love");
        p.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(Items.SADDLE));
        h.processInitialInteract(p, EnumHand.MAIN_HAND);
        c.ok(h.isHorseSaddled(), "takes a saddle");
        p.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
        h.processInitialInteract(p, EnumHand.MAIN_HAND);
        c.ok(p.getRidingEntity() == h, "a player rides it");
        c.ok(h.getControllingPassenger() == p, "and steers it saddled");
        c.ok(!h.isMobControlled(), "not mob-controlled then");
        p.dismountRidingEntity();
        EntityHusk rider = husk(area.add(8, 0, 12));
        c.ok(h.canBeLeashedTo(p), "can be leashed");
        rider.startRiding(h, true);
        c.ok(!h.canBeLeashedTo(p), "not while a mob steers");
        rider.setDead();
        h.setDead();
    }

    /** What natural spawning does: CheckSpawn, SpecialSpawn, the spawn and its first tick. */
    private EntityHusk natural(BlockPos at, boolean checked) {
        EntityHusk h = new EntityHusk(c.world);
        h.setPosition(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        if (checked) {
            MinecraftForge.EVENT_BUS.post(new LivingSpawnEvent.CheckSpawn(h, c.world, (float) h.posX, (float) h.posY, (float) h.posZ, null));
        }
        if (!MinecraftForge.EVENT_BUS.post(new LivingSpawnEvent.SpecialSpawn(h, c.world, (float) h.posX, (float) h.posY, (float) h.posZ, null))) {
            h.onInitialSpawn(c.world.getDifficultyForLocation(at), null);
        }
        c.world.spawnEntity(h);
        MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingUpdateEvent(h));
        return h;
    }

    private void clear(EntityHusk h) {
        Entity mount = h.getRidingEntity();
        if (mount != null) {
            for (Entity e : new ArrayList<Entity>(mount.getPassengers())) {
                e.setDead();
            }
            mount.setDead();
        }
        h.setDead();
    }

    private void spawning() {
        BlockPos area = c.area();
        int camels = 0;
        int tries = 2000;
        EntityHusk kept = null;
        for (int i = 0; i < tries; i++) {
            EntityHusk h = natural(area.add(4 + i % 6 * 4, 0, 4 + i / 6 % 6 * 4), true);
            c.world.unloadEntities(new ArrayList<Entity>());
            if (h.getRidingEntity() instanceof EntityCamelHusk) {
                camels++;
                if (kept == null) {
                    kept = h;
                    group(h);
                }
            }
            clear(h);
        }
        c.ok(camels > tries * 0.07 && camels < tries * 0.13, "about a tenth of wild husks bring a camel husk: " + camels + " of " + tries);
        boolean any = false;
        for (int i = 0; i < 200; i++) {
            EntityHusk h = natural(area.add(16, 0, 16), false);
            any |= h.getRidingEntity() instanceof EntityCamelHusk;
            clear(h);
        }
        c.ok(!any, "a spawn egg's, spawner's or command's husk never does");
        BlockPos low = area.add(16, 0, 16);
        c.fill(low.add(-2, 2, -2), low.add(2, 2, 2), Blocks.STONE.getDefaultState());
        EntityHusk h = husk(low);
        c.ok(!CamelHuskTestAccess.hasRoom(h), "no room for a camel under a low roof");
        h.setDead();
        c.fill(low.add(-2, 2, -2), low.add(2, 2, 2), Blocks.AIR.getDefaultState());
        h = husk(low);
        c.ok(CamelHuskTestAccess.hasRoom(h), "room in the open");
        h.setDead();
        c.world.getEntitiesWithinAABB(Entity.class, new net.minecraft.util.math.AxisAlignedBB(area, area.add(32, 20, 32))).forEach(Entity::setDead);
    }

    private void group(EntityHusk h) {
        EntityCamelHusk camel = (EntityCamelHusk) h.getRidingEntity();
        c.eq(2, camel.getPassengers().size(), "two riders");
        c.ok(camel.getPassengers().get(0) == h, "the husk in front");
        c.ok(camel.getPassengers().get(1) instanceof EntityParched, "a parched behind");
        c.eq(Items.BOW, ((EntityLiving) camel.getPassengers().get(1)).getHeldItemMainhand().getItem(), "with its bow");
        Item spear = Owners.ours("iron_spear");
        c.eq(spear, h.getHeldItemMainhand().getItem(), "an iron spear in the husk's hand");
        c.eq(4.0F, SpearAttacks.chargeSpeed(h), "charges at 4 x speed");
        c.ok(camel.isMobControlled() && camel.getControllingPassenger() == h, "the husk steers");
        c.ok(!camel.isHorseSaddled(), "no saddle");
    }

    private void steering() {
        BlockPos area = c.area();
        // An entity only ticks with 32 blocks loaded all round it.
        for (int x = -3; x <= 5; x++) {
            for (int z = -3; z <= 5; z++) {
                c.world.getChunk((area.getX() >> 4) + x, (area.getZ() >> 4) + z);
            }
        }
        EntityHusk h = husk(area.add(5, 0, 5));
        EntityCamelHusk camel = CamelHuskTestAccess.mount(h);
        EntityLiving parched = (EntityLiving) camel.getPassengers().get(1);
        h.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
        EntityIronGolem golem = new EntityIronGolem(c.world);
        golem.setPosition(area.getX() + 25.5, area.getY(), area.getZ() + 25.5);
        golem.setNoAI(true);
        c.world.spawnEntity(golem);
        double start = camel.getDistance(golem);
        double best = start;
        double fastest = 0.0;
        boolean sat = false;
        for (int i = 0; i < 400 && best > 4.0; i++) {
            h.setAttackTarget(golem);
            golem.setHealth(golem.getMaxHealth());
            double x = camel.posX;
            double z = camel.posZ;
            tick(camel); // ticks its riders too
            fastest = Math.max(fastest, Math.hypot(camel.posX - x, camel.posZ - z));
            best = Math.min(best, camel.getDistance(golem));
            sat |= camel.isCamelSitting();
        }
        c.ok(best <= 4.0, "the husk rides at its target: from " + start + " to " + best);
        c.ok(fastest > 0.15, "at a charge: " + fastest + " blocks a tick");
        c.ok(!sat, "without sitting down");
        c.ok(h.getRidingEntity() == camel && parched.getRidingEntity() == camel, "both still mounted");
        float before = golem.getHealth();
        int hits = 0;
        float worst = 0.0F;
        int still = 0;
        int stillest = 0;
        for (int i = 0; i < 1200; i++) {
            h.setAttackTarget(golem);
            tick(camel);
            golem.hurtResistantTime = 0;
            if (golem.getHealth() < before) {
                hits++;
                worst = Math.max(worst, before - golem.getHealth());
                golem.setHealth(before);
            }
            still = Math.hypot(camel.posX - camel.prevPosX, camel.posZ - camel.prevPosZ) < 0.01 ? still + 1 : 0;
            stillest = Math.max(stillest, still);
        }
        c.ok(worst < 40.0F, "for a spear's damage: at most " + worst);
        c.ok(hits >= 3, "charging at it again and again for a minute, the husk hits it: " + hits + " times");
        c.ok(stillest < 100, "never standing about for long: " + stillest + " ticks at most");
        // Hit while steered, it does not panic; with the riders gone, it does.
        camel.attackEntityFrom(DamageSource.causeMobDamage(golem), 1.0F);
        for (int i = 0; i < 40; i++) {
            tick(camel);
        }
        c.ok(!camel.isPanicking(), "no panic while a mob steers");
        h.setDead();
        parched.setDead();
        camel.removePassengers();
        camel.hurtResistantTime = 0;
        camel.attackEntityFrom(DamageSource.causeMobDamage(golem), 1.0F);
        boolean panicked = false;
        for (int i = 0; i < 60; i++) {
            tick(camel);
            panicked |= camel.isPanicking();
        }
        c.ok(panicked, "alone, it panics like a camel");
        golem.setDead();
        camel.setDead();
    }

    private void drops() {
        BlockPos area = c.area();
        LootTable table = c.world.getLootTableManager().getLootTableFromLocation(EntityCamelHusk.LOOT);
        Random r = new Random(5);
        int min = 99;
        int max = 0;
        for (int i = 0; i < 200; i++) {
            int n = 0;
            for (ItemStack s : table.generateLootForPools(r, new LootContext.Builder(c.world).build())) {
                if (s.getItem() != Items.ROTTEN_FLESH) {
                    c.fail("camel husk dropped " + s);
                }
                n += s.getCount();
            }
            min = Math.min(min, n);
            max = Math.max(max, n);
        }
        c.eq("2-3", min + "-" + max, "2-3 rotten flesh");
        EntityHusk h = husk(area.add(8, 0, 8));
        c.eq(0, feet(h), "a husk on foot drops no rabbit's foot");
        EntityCamelHusk camel = CamelHuskTestAccess.mount(h);
        int feet = feet(h);
        c.ok(feet > 60 && feet < 140, "a rider drops one about half the time: " + feet + " of 200");
        camel.getPassengers().get(1).setDead();
        h.setDead();
        camel.setDead();
    }

    private int feet(EntityHusk h) {
        int n = 0;
        for (int i = 0; i < 200; i++) {
            List<EntityItem> list = new ArrayList<EntityItem>();
            MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(h, DamageSource.GENERIC, list, 0, true));
            for (EntityItem e : list) {
                n += e.getItem().getItem() == Items.RABBIT_FOOT ? e.getItem().getCount() : 0;
            }
        }
        return n;
    }
}
