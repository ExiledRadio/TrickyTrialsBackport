package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.ModConfig;
import com.exiledradio.trickytrialsbackport.TrickyTrialsBackport;
import com.exiledradio.trickytrialsbackport.common.Owners;
import com.exiledradio.trickytrialsbackport.ghast.DriedGhastSources;
import com.exiledradio.trickytrialsbackport.ghast.GhastContent;
import com.exiledradio.trickytrialsbackport.palegarden.PaleGardenContent;
import com.exiledradio.trickytrialsbackport.resin.ResinContent;
import com.exiledradio.trickytrialsbackport.spear.SpearContent;
import com.exiledradio.trickytrialsbackport.spear.SpearLoot;
import com.exiledradio.trickytrialsbackport.spear.SpearTier;

import net.minecraft.block.Block;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryEmpty;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.List;
import java.util.Random;

/**
 * Where 1.21's items come from in the world: spears in chest loot and the lightning pig's golden spear (1.21.11),
 * dried ghasts in nether fossils and piglin bartering (1.21.6), resin clumps in mansions, eyeblossoms from bone meal
 * and in suspicious stew (1.21.4). Other mods' tables are stood in for by tables of their shape, put through
 * Forge's load event.
 */
public final class SourcesSelfTest implements SelfTest {

    private static final LootCondition[] NONE = new LootCondition[0];

    @Override
    public String name() {
        return "sources";
    }

    @Override
    public void run(Check c) {
        if (SpearContent.enabled()) {
            vanillaSpearLoot(c);
            ownerSpearLoot(c);
            lootEnchanting(c);
            lightningPig(c);
        }
        if (GhastContent.enabled()) {
            barter(c);
            fossils(c);
        }
        if (ResinContent.enabled()) {
            mansion(c);
        }
        if (PaleGardenContent.enabled()) {
            boneMeal(c);
            c.ok(!Owners.present(Owners.VILLAGE_AND_PILLAGE) || PaleGardenContent.eyeblossomStew,
                    "with Village & Pillage, eyeblossoms are in its suspicious stew");
        }
    }

    // ------------------------------------------------------------------------------------------

    private static int count(Check c, LootTable table, Item item, int rolls, long seed) {
        Random r = new Random(seed);
        int n = 0;
        for (int i = 0; i < rolls; i++) {
            for (ItemStack s : table.generateLootForPools(r, new LootContext.Builder(c.world).build())) {
                if (s.getItem() == item) {
                    n++;
                }
            }
        }
        return n;
    }

    private static Item spear(SpearTier tier) {
        return SpearContent.spear(tier);
    }

    private void vanillaSpearLoot(Check c) {
        LootTable smith = c.world.getLootTableManager().getLootTableFromLocation(LootTableList.CHESTS_VILLAGE_BLACKSMITH);
        c.ok(SpearLoot.ADDED.contains("minecraft:chests/village_blacksmith"), "spears added to the village blacksmith chest");
        int iron = count(c, smith, spear(SpearTier.IRON), 400, 1L);
        int copper = count(c, smith, spear(SpearTier.COPPER), 400, 1L);
        c.ok(iron > 0 && copper > iron, "blacksmith chests hold iron and (more often) copper spears: " + iron + ", " + copper);
        LootPool main = smith.getPool("main");
        c.ok(main != null && main.getEntry(TrickyTrialsBackport.MOD_ID + ":iron_spear").getEffectiveWeight(0) == 5
                && main.getEntry(TrickyTrialsBackport.MOD_ID + ":copper_spear").getEffectiveWeight(0) == 7, "weights 5 and 7");

        LootTable end = c.world.getLootTableManager().getLootTableFromLocation(LootTableList.CHESTS_END_CITY_TREASURE);
        Random r = new Random(2L);
        int diamond = 0;
        boolean allEnchanted = true;
        for (int i = 0; i < 300; i++) {
            for (ItemStack s : end.generateLootForPools(r, new LootContext.Builder(c.world).build())) {
                if (s.getItem() == spear(SpearTier.DIAMOND)) {
                    diamond++;
                    allEnchanted &= s.isItemEnchanted();
                }
            }
        }
        c.ok(diamond > 0 && allEnchanted, "end city diamond spears, all enchanted: " + diamond);
    }

    /** Update Aquatic's, Nether Update's and Village &amp; Pillage's tables, in their own pool shapes. */
    private void ownerSpearLoot(Check c) {
        LootTable buried = load(c, Owners.UPDATE_AQUATIC + ":chests/buried_treasure", "pool3",
                item(Items.LEATHER_CHESTPLATE, 1), item(Items.IRON_SWORD, 1), new LootEntryEmpty(1, 0, NONE, "minecraft:iron_spear"));
        LootPool pool = buried.getPool("pool3");
        c.ok(pool.getEntry("minecraft:iron_spear") == null && pool.getEntry(TrickyTrialsBackport.MOD_ID + ":iron_spear") != null,
                "buried treasure: Update Aquatic's empty iron spear entry becomes the spear");
        c.eq(1, pool.getEntry(TrickyTrialsBackport.MOD_ID + ":iron_spear").getEffectiveWeight(0), "at its weight 1");
        for (String ruin : new String[] {"underwater_ruin_big", "underwater_ruin_small"}) {
            LootTable t = load(c, Owners.UPDATE_AQUATIC + ":chests/" + ruin, "pool0",
                    item(Items.COAL, 10), new LootEntryEmpty(2, 0, NONE, "minecraft:stone_spear"));
            LootEntry e = t.getPool("pool0").getEntry(TrickyTrialsBackport.MOD_ID + ":stone_spear");
            c.ok(e != null && e.getEffectiveWeight(0) == 2, ruin + ": a stone spear at weight 2");
        }
        LootTable bastion = load(c, Owners.NETHER_UPDATE + ":chests/bastion_treasure", "pool0", item(Items.DIAMOND_SWORD, 6));
        LootPool b = bastion.getPool("pool0");
        c.ok(b.getEntry(TrickyTrialsBackport.MOD_ID + ":diamond_spear") != null
                && b.getEntry(TrickyTrialsBackport.MOD_ID + ":diamond_spear_worn") != null, "bastion treasure: two diamond spears");
        int worn = 0;
        int plain = 0;
        Random r = new Random(3L);
        for (int i = 0; i < 200; i++) {
            for (ItemStack s : bastion.generateLootForPools(r, new LootContext.Builder(c.world).build())) {
                if (s.getItem() == spear(SpearTier.DIAMOND)) {
                    if (s.getItemDamage() > 0) {
                        worn++;
                        c.ok(s.getItemDamage() <= s.getMaxDamage() * 0.2F + 1 && s.isItemEnchanted(), "a worn one is 80-100% and enchanted");
                    } else {
                        plain++;
                    }
                }
            }
        }
        c.ok(worn > 0 && plain > 0, "bastion spears, worn and plain: " + worn + ", " + plain);
        LootTable smith = load(c, Owners.VILLAGE_AND_PILLAGE + ":chests/village/village_weaponsmith", "pool0", item(Items.IRON_SWORD, 5));
        c.ok(smith.getPool("pool0").getEntry(TrickyTrialsBackport.MOD_ID + ":copper_spear") != null,
                "Village & Pillage's weaponsmith chest takes spears");
    }

    /** The bastion's {@code enchant_randomly}: a spear gets the melee enchantments 1.12.2's would leave to swords. */
    private void lootEnchanting(Check c) {
        LootTable bastion = load(c, Owners.NETHER_UPDATE + ":chests/bastion_treasure", "pool0", item(Items.DIAMOND_SWORD, 6));
        LootTable onlyWorn = new LootTable(new LootPool[] {new LootPool(new LootEntry[] {
                bastion.getPool("pool0").getEntry(TrickyTrialsBackport.MOD_ID + ":diamond_spear_worn")}, NONE,
                new RandomValueRange(1.0F), new RandomValueRange(0.0F), "only")});
        Random r = new Random(4L);
        boolean sharpness = false;
        boolean sweeping = false;
        for (int i = 0; i < 400; i++) {
            for (ItemStack s : onlyWorn.generateLootForPools(r, new LootContext.Builder(c.world).build())) {
                sharpness |= EnchantmentHelper.getEnchantmentLevel(Enchantments.SHARPNESS, s) > 0;
                sweeping |= EnchantmentHelper.getEnchantmentLevel(Enchantments.SWEEPING, s) > 0;
            }
        }
        c.ok(sharpness, "random loot enchanting gives spears Sharpness");
        c.ok(!sweeping, "but never Sweeping Edge");
    }

    private static LootEntry item(Item item, int weight) {
        return new LootEntryItem(item, weight, 0, new LootFunction[0], NONE, item.getRegistryName().toString());
    }

    private static LootTable load(Check c, String name, String pool, LootEntry... entries) {
        LootTable table = new LootTable(new LootPool[] {
                new LootPool(entries, NONE, new RandomValueRange(1.0F), new RandomValueRange(0.0F), pool)});
        return ForgeEventFactory.loadLootTable(new ResourceLocation(name), table, c.world.getLootTableManager());
    }

    /** 1.21.11: a pig struck by lightning becomes a zombified piglin with its spawn weapon, 1 in 20 a golden spear. */
    private void lightningPig(Check c) {
        if (!ModConfig.spears.mobSpears) {
            return;
        }
        BlockPos area = c.area();
        int pigs = 300;
        boolean taken = true;
        for (int i = 0; i < pigs; i++) {
            EntityPig pig = new EntityPig(c.world);
            pig.setPosition(area.getX() + 4 + (i % 20), area.getY(), area.getZ() + 4 + (i / 20));
            if (i == 0) {
                pig.setCustomNameTag("Wilbur");
            }
            c.world.spawnEntity(pig);
            EntityLightningBolt bolt = new EntityLightningBolt(c.world, pig.posX, pig.posY, pig.posZ, true);
            taken &= ForgeEventFactory.onEntityStruckByLightning(pig, bolt) && pig.isDead;
        }
        c.ok(taken, "each struck pig is replaced");
        int spears = 0;
        int swords = 0;
        boolean named = false;
        AxisAlignedBB box = new AxisAlignedBB(area).grow(32, 8, 32);
        for (EntityPigZombie z : c.world.getEntitiesWithinAABB(EntityPigZombie.class, box)) {
            Item held = z.getHeldItemMainhand().getItem();
            spears += held == spear(SpearTier.GOLD) ? 1 : 0;
            swords += held == Items.GOLDEN_SWORD ? 1 : 0;
            named |= "Wilbur".equals(z.getCustomNameTag());
            z.setDead();
        }
        c.eq(pigs, spears + swords, "every pig became an armed zombie pigman");
        c.ok(spears > 3 && spears < 40, "about 1 in 20 holds a golden spear: " + spears + " of " + pigs);
        c.ok(named, "the pig's name carries over");
        for (EntityPig p : c.world.getEntitiesWithinAABB(EntityPig.class, box)) {
            p.setDead();
        }
    }

    private void barter(Check c) {
        LootTable table = load(c, DriedGhastSources.BARTERING.toString(), "barter", item(Items.STRING, 20), item(Items.QUARTZ, 20));
        LootEntry e = table.getPool("barter").getEntry(TrickyTrialsBackport.MOD_ID + ":dried_ghast");
        c.ok(e != null && e.getEffectiveWeight(0) == DriedGhastSources.BARTER_WEIGHT, "piglins barter a dried ghast at weight 10");
        int n = count(c, table, Item.getItemFromBlock(GhastContent.driedGhast), 500, 5L);
        c.ok(n > 60 && n < 160, "a fifth of barters here (10 in 50): " + n + " of 500");
    }

    /** 1.21.6's {@code placeDriedGhast} on a fossil's box: half get one, on the lowest layer, only where it is air. */
    private void fossils(Check c) {
        BlockPos area = c.area();
        Block ghast = GhastContent.driedGhast;
        int got = 0;
        int boxes = 64;
        StructureBoundingBox all = new StructureBoundingBox(area.getX(), 0, area.getZ(), area.getX() + 31, 255, area.getZ() + 31);
        for (int i = 0; i < boxes; i++) {
            int x = area.getX() + (i % 8) * 4;
            int z = area.getZ() + (i / 8) * 4;
            StructureBoundingBox box = new StructureBoundingBox(x, area.getY() + 2, z, x + 2, area.getY() + 5, z + 2);
            if (callPlace(c, box, all)) {
                got++;
                boolean found = false;
                for (BlockPos p : BlockPos.getAllInBox(new BlockPos(box.minX, box.minY, box.minZ), new BlockPos(box.maxX, box.maxY, box.maxZ))) {
                    if (c.world.getBlockState(p).getBlock() == ghast) {
                        found |= p.getY() == box.minY;
                        c.world.setBlockToAir(p);
                    }
                }
                c.ok(found, "the dried ghast is on the fossil's lowest layer");
            }
        }
        c.ok(got > boxes / 4 && got < boxes * 3 / 4, "about half the fossils: " + got + " of " + boxes);
        // A full box: no air, no ghast.
        StructureBoundingBox solid = new StructureBoundingBox(area.getX(), area.getY() + 10, area.getZ(), area.getX() + 2, area.getY() + 12, area.getZ() + 2);
        c.fill(new BlockPos(solid.minX, solid.minY, solid.minZ), new BlockPos(solid.maxX, solid.maxY, solid.maxZ), Blocks.BONE_BLOCK.getDefaultState());
        boolean any = false;
        for (int i = 0; i < 16; i++) {
            any |= callPlace(c, solid, all);
        }
        c.ok(!any, "never into a bone");
        c.fill(new BlockPos(solid.minX, solid.minY, solid.minZ), new BlockPos(solid.maxX, solid.maxY, solid.maxZ), Blocks.AIR.getDefaultState());
    }

    private static boolean callPlace(Check c, StructureBoundingBox box, StructureBoundingBox area) {
        return DriedGhastSources.place(c.world, box, area);
    }

    private void mansion(Check c) {
        LootTable table = c.world.getLootTableManager().getLootTableFromLocation(LootTableList.CHESTS_WOODLAND_MANSION);
        Item clump = Item.getItemFromBlock(ResinContent.clumps[0]);
        Random r = new Random(6L);
        int stacks = 0;
        boolean counts = true;
        for (int i = 0; i < 200; i++) {
            for (ItemStack s : table.generateLootForPools(r, new LootContext.Builder(c.world).build())) {
                if (s.getItem() == clump) {
                    stacks++;
                    counts &= s.getCount() >= 2 && s.getCount() <= 4;
                }
            }
        }
        c.ok(stacks > 50, "woodland mansion chests hold resin clumps: " + stacks + " stacks in 200");
        c.ok(counts, "2 to 4 a stack");
    }

    /** Bone meal on a pale garden's grass grows closed eyeblossoms for flowers, ticked to open at night. */
    private void boneMeal(Check c) {
        BlockPos pos = c.area().add(4, 0, 4);
        c.world.setBlockState(pos.down(), Blocks.GRASS.getDefaultState());
        PaleGardenContent.biome.plantFlower(c.world, new Random(7L), pos);
        c.eq(PaleGardenContent.closedEyeblossom, c.world.getBlockState(pos).getBlock(), "a pale garden's bone meal flower is a closed eyeblossom");
        // Not isUpdateScheduled: it asks a hash set, and with this many ticks waiting Java can miss an entry that is there.
        boolean scheduled = false;
        List<NextTickListEntry> ticks = c.world.getPendingBlockUpdates(new StructureBoundingBox(pos, pos.add(1, 1, 1)), false);
        if (ticks != null) {
            for (NextTickListEntry tick : ticks) {
                scheduled |= tick.position.equals(pos) && tick.getBlock() == PaleGardenContent.closedEyeblossom;
            }
        }
        c.ok(scheduled, "with a tick scheduled, to open at night");
        c.world.setBlockToAir(pos);
    }
}
