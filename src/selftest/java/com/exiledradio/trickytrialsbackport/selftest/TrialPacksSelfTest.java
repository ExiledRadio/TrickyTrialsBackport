package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.backportcore.locate.StructureLocate;
import com.exiledradio.trickytrialsbackport.api.ChamberSpawnerEvent;
import com.exiledradio.trickytrialsbackport.api.ChamberVaultEvent;
import com.exiledradio.trickytrialsbackport.api.TrialChambersApi;
import com.exiledradio.trickytrialsbackport.api.TrialSpawnerMobEvent;
import com.exiledradio.trickytrialsbackport.api.VaultRewardEvent;
import com.exiledradio.trickytrialsbackport.chambers.ChamberPiece;
import com.exiledradio.trickytrialsbackport.chambers.TrialChambersStructure;
import com.exiledradio.trickytrialsbackport.trial.BlockVault;
import com.exiledradio.trickytrialsbackport.trial.ChamberRules;
import com.exiledradio.trickytrialsbackport.trial.ModernLoot;
import com.exiledradio.trickytrialsbackport.trial.SpawnerConfig;
import com.exiledradio.trickytrialsbackport.trial.TileEntityTrialSpawner;
import com.exiledradio.trickytrialsbackport.trial.TileEntityVault;
import com.exiledradio.trickytrialsbackport.trial.TrialContent;
import com.exiledradio.trickytrialsbackport.trial.TrialData;
import com.exiledradio.trickytrialsbackport.trial.TrialDataCheck;
import com.exiledradio.trickytrialsbackport.trial.TrialSpawnerPhase;
import com.exiledradio.trickytrialsbackport.trial.VaultPhase;
import com.exiledradio.trickytrialsbackport.trial.VaultSettings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.io.File;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map;
import java.util.UUID;

/**
 * A pack's trial files (docs/TRIAL_CHAMBERS_MODPACKS.md): custom spawner configs with equipment, a custom vault table
 * and key, chambers.json rules on a freshly built chamber, bad files reported and never thrown, and the code API.
 * Writes its files into config/trickytrialsbackport/trials/ and removes them afterwards.
 */
public final class TrialPacksSelfTest implements SelfTest {

    private static final String NS = "selftestpack";
    private static final String KNIGHT = NS + ":diamond_zombie/normal";
    private static final String KNIGHT_OMINOUS = NS + ":diamond_zombie/ominous";

    private final List<String> written = new ArrayList<String>();
    private int mobEvents;
    private String mobConfig;
    private final Set<String> chamberTemplates = new HashSet<String>();
    private int vaultEvents;
    private int rewardEvents;

    @Override
    public String name() {
        return "trialpacks";
    }

    @Override
    public void run(Check c) throws Exception {
        File dir = TrialData.folder();
        File chambers = new File(dir, ChamberRules.FILE);
        c.ok(!chambers.exists(), "no chambers.json in the test run's config before the test");
        MinecraftForge.EVENT_BUS.register(this);
        long savedTime = c.world.getWorldInfo().getWorldTotalTime();
        try {
            writeFiles(dir);
            checks(c);
            api(c);
            spawner(c);
            dataPack(c);
            ominousTable(c);
            vault(c);
            chamber(c);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(this);
            c.world.getWorldInfo().setWorldTotalTime(savedTime);
            for (String rel : this.written) {
                new File(dir, rel).delete();
            }
            deleteTree(new File(dir, NS));
            List<String> after = TrialDataCheck.run();
            c.ok(ChamberRules.counts()[0] == 1 && ChamberRules.counts()[1] == 0, "files removed: only the API's rule is left");
            c.ok(after.isEmpty(), "files removed: no problems left (" + after + ")");
        }
    }

    // ------------------------------------------------------------------------------------------

    private void write(File dir, String rel, String text) throws Exception {
        File f = new File(dir, rel);
        f.getParentFile().mkdirs();
        Writer w = new OutputStreamWriter(new java.io.FileOutputStream(f), StandardCharsets.UTF_8);
        try {
            w.write(text.replace('\'', '"'));
        } finally {
            w.close();
        }
        this.written.add(rel);
    }

    private static void deleteTree(File f) {
        File[] list = f.listFiles();
        if (list != null) {
            for (File g : list) {
                deleteTree(g);
            }
        }
        f.delete();
    }

    private void writeFiles(File dir) throws Exception {
        write(dir, NS + "/trial_spawner/diamond_zombie/normal.json", "{"
                + "'spawn_range': 3, 'total_mobs': 2, 'simultaneous_mobs': 2, 'total_mobs_added_per_player': 1,"
                + "'simultaneous_mobs_added_per_player': 0, 'ticks_between_spawn': 20,"
                + "'spawn_potentials': [{'weight': 1, 'data': {'entity': {'id': 'minecraft:zombie', 'CustomName': 'Knight'},"
                + "  'equipment': {'loot_table': 'selftestpack:equipment/knight', 'slot_drop_chances': {'mainhand': 0.0}}}}],"
                + "'loot_tables_to_eject': [{'weight': 1, 'data': 'minecraft:spawners/trial_chamber/key'}]}");
        write(dir, NS + "/trial_spawner/diamond_zombie/ominous.json", "{"
                + "'total_mobs': 4, 'simultaneous_mobs': 2,"
                + "'spawn_potentials': [{'weight': 1, 'data': {'entity': {'id': 'minecraft:zombie'},"
                + "  'equipment': {'loot_table': 'selftestpack:equipment/knight_ominous', 'slot_drop_chances': 0.0}}}],"
                + "'loot_tables_to_eject': [{'weight': 1, 'data': 'minecraft:spawners/ominous/trial_chamber/key'}]}");
        write(dir, NS + "/loot_table/equipment/knight.json", "{'type': 'minecraft:equipment', 'pools': [{'rolls': 1, 'entries': ["
                + "{'type': 'minecraft:item', 'name': 'minecraft:diamond_sword', 'functions': [{'function': 'minecraft:set_name', 'name': 'Trial Blade'}]}]}]}");
        write(dir, NS + "/loot_table/equipment/knight_ominous.json", "{'pools': ["
                + "{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:diamond_sword'}]},"
                + "{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:diamond_helmet', 'functions': ["
                + "  {'function': 'minecraft:set_enchantments', 'enchantments': {'minecraft:protection': 4}}]}]}]}");
        write(dir, NS + "/loot_table/vault/emeralds.json", "{'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:emerald',"
                + "'functions': [{'function': 'minecraft:set_count', 'count': 3}]}]},"
                + "{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:wool', 'functions': [{'function': 'minecraft:set_data', 'data': 14}]}]}]}");
        // Broken on purpose.
        write(dir, NS + "/trial_spawner/broken/normal.json", "{ 'spawn_potentials': [ {");
        write(dir, NS + "/trial_spawner/typo/normal.json", "{'total_mob': 3, 'spawn_potentials': [{'weight': 1, 'data': {'entity': {'id': 'selftestpack:nope'}}}]}");
        write(dir, ChamberRules.FILE, "{'spawners': ["
                + "{'comment': 'never: the Nether has no chambers', 'biomes': ['minecraft:hell', '#NOT_A_TYPE'], 'configs': ['minecraft:trial_chamber/breeze/normal']},"
                + "{'replace': ['minecraft:trial_chamber/melee/*', 'trial_chamber/small_melee/*', 'minecraft:trial_chamber/ranged/*',"
                + "  'minecraft:trial_chamber/slow_ranged/*', 'minecraft:trial_chamber/breeze/normal'],"
                + "  'configs': [{'normal': '" + KNIGHT + "', 'weight': 1}, {'normal': 'selftestpack:missing/normal'}],"
                + "  'target_cooldown_length': 1200, 'required_player_range': 20}],"
                + "'vaults': [{'ominous': false, 'loot_table': 'selftestpack:vault/emeralds', 'key_item': {'id': 'minecraft:diamond', 'count': 2}}]}");
    }

    private void checks(Check c) {
        // The API's rule, given before this start's check, as a mod gives it in init.
        TrialChambersApi.addChamberRules("selftest", new JsonParser().parse("{\"spawners\": [{\"replace\": \"selftestapi:none\", "
                + "\"target_cooldown_length\": 5}]}").getAsJsonObject());
        List<String> problems = TrialDataCheck.run();
        c.ok(has(problems, "broken/normal.json", "not valid JSON"), "a broken file is reported by name: " + problems);
        c.ok(has(problems, "typo/normal.json", "unknown field \"total_mob\""), "an unknown field is reported");
        c.ok(has(problems, "typo/normal.json", "selftestpack:nope is not in this game"), "a missing entity is reported");
        c.ok(has(problems, "chambers.json", "selftestpack:missing/normal has no trial_spawner file"), "a rule's missing config is reported");
        for (String p : problems) {
            c.ok(!p.contains("diamond_zombie") && !p.contains("equipment/knight") && !p.contains("vault/emeralds"),
                    "the good files raise nothing: " + p);
        }
        c.ok(has(problems, "chambers.json", "#NOT_A_TYPE"), "an unknown biome type is reported");
        c.eq(5, problems.size(), "five problems in all");
        c.ok(ChamberRules.counts()[0] == 3 && ChamberRules.counts()[1] == 1, "3 spawner rules (2 pack, 1 mod) and 1 vault rule read: "
                + ChamberRules.counts()[0] + "/" + ChamberRules.counts()[1]);

        c.ok(SpawnerConfig.named(NS + ":broken/normal") == null, "a broken config is missing, not thrown");
        TileEntityTrialSpawner te = new TileEntityTrialSpawner();
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("normal_config", NS + ":broken/normal");
        tag.setString("ominous_config", NS + ":broken/ominous");
        te.readFromNBT(tag);
        c.ok((NS + ":broken/normal").equals(te.writeToNBT(new NBTTagCompound()).getString("normal_config")), "a spawner naming a broken config loads, keeping the name");
        c.ok(SpawnerConfig.named(KNIGHT) != null && SpawnerConfig.named(KNIGHT_OMINOUS) != null, "the custom configs load");
    }

    private static boolean has(List<String> problems, String file, String text) {
        for (String p : problems) {
            if (p.contains(file) && p.contains(text)) {
                return true;
            }
        }
        return false;
    }

    private void api(Check c) {
        c.ok(!TrialChambersApi.hasSpawnerConfig("selftestapi:husk_knight/normal"), "an unregistered config is missing");
        TrialChambersApi.registerSpawnerConfig(new ResourceLocation("selftestapi:husk_knight/normal"), new JsonParser().parse(
                "{\"spawn_potentials\": [{\"weight\": 1, \"data\": {\"entity\": {\"id\": \"minecraft:husk\"}}}]}").getAsJsonObject());
        c.ok(TrialChambersApi.hasSpawnerConfig("selftestapi:husk_knight/normal"), "a config registered in code is found");
        JsonObject table = new JsonParser().parse("{\"pools\": [{\"rolls\": 1, \"entries\": [{\"type\": \"minecraft:item\", "
                + "\"name\": \"minecraft:golden_apple\"}]}]}").getAsJsonObject();
        TrialChambersApi.registerLootTable(new ResourceLocation("selftestapi:apple"), table);
        List<ItemStack> apple = ModernLoot.roll(c.world, "selftestapi:apple", new Random(1), 0.0F);
        c.ok(apple.size() == 1 && apple.get(0).getItem() == Items.GOLDEN_APPLE, "a loot table registered in code rolls");
    }

    // ------------------------------------------------------------------------------------------

    @SubscribeEvent
    public void mob(TrialSpawnerMobEvent event) {
        this.mobEvents++;
        this.mobConfig = event.getConfig();
    }

    @SubscribeEvent
    public void chamberSpawner(ChamberSpawnerEvent event) {
        this.chamberTemplates.add(event.getTemplateConfig());
    }

    @SubscribeEvent
    public void chamberVault(ChamberVaultEvent event) {
        this.vaultEvents++;
    }

    @SubscribeEvent
    public void reward(VaultRewardEvent event) {
        this.rewardEvents++;
        event.getItems().add(new ItemStack(Items.APPLE));
    }

    private static long nextScan(BlockPos pos, long from) {
        long t = from;
        while ((pos.toLong() + t) % 20L != 0L) {
            t++;
        }
        return t;
    }

    /** A data pack's own trial_spawner files, in today's NBT; and a spawner whose pack is missing keeps its name. */
    private void dataPack(Check c) throws Exception {
        File pack = new File(com.exiledradio.backportcore.datapack.PackRepository.globalFolder(), "trialselftest");
        String id = "trialselftest:silverfish/normal";
        try {
            c.ok(SpawnerConfig.named(id) == null, "no such config before the pack");
            com.google.common.io.Files.createParentDirs(new File(pack, "data/trialselftest/trial_spawner/silverfish/normal.json"));
            com.google.common.io.Files.write("{\"pack\": {\"pack_format\": 94, \"min_format\": 94, \"max_format\": 200, \"description\": \"t\"}}",
                    new File(pack, "pack.mcmeta"), StandardCharsets.UTF_8);
            com.google.common.io.Files.write(("{'spawn_range': 3, 'total_mobs': 1, 'simultaneous_mobs': 1, 'ticks_between_spawn': 20,"
                    + "'spawn_potentials': [{'weight': 1, 'data': {'entity': {'id': 'silverfish', 'Health': 30.0,"
                    + "'attributes': [{'id': 'max_health', 'base': 30.0}], 'Passengers': [{'id': 'minecraft:silverfish', 'Tags': ['rider']}]}}}]}")
                    .replace('\'', '"'), new File(pack, "data/trialselftest/trial_spawner/silverfish/normal.json"), StandardCharsets.UTF_8);
            com.exiledradio.backportcore.structure.DataPacks.scanDropIns();
            c.ok(SpawnerConfig.named(id) != null, "a data pack's trial_spawner file is found");
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("normal_config", id);
            tag.setString("ominous_config", id);
            BlockPos pos = c.area().add(8, 0, 20);
            c.world.setBlockState(pos, TrialContent.trialSpawner.getDefaultState(), 3);
            TileEntityTrialSpawner te = (TileEntityTrialSpawner) c.world.getTileEntity(pos);
            NBTTagCompound full = te.writeToNBT(new NBTTagCompound());
            full.merge(tag);
            te.readFromNBT(full);
            te.overridePeacefulAndMobSpawnRule();
            EntityPlayerMP player = Players.real(c.world, "packtrialist2");
            player.setPosition(pos.getX() + 3.5, pos.getY(), pos.getZ() + 0.5);
            te.onlySelectPlayers(Collections.singletonList(player));
            long t = 6000000L;
            Entity mob = null;
            for (int i = 0; i < 400 && mob == null; i++) {
                c.world.getWorldInfo().setWorldTotalTime(++t);
                te.update();
                for (UUID u : te.currentMobs()) {
                    mob = c.world.getEntityFromUuid(u);
                }
            }
            c.ok(mob instanceof net.minecraft.entity.monster.EntitySilverfish, "the spawner spawns the pack's silverfish: " + mob);
            if (mob != null) {
                c.eq(30.0F, ((net.minecraft.entity.EntityLivingBase) mob).getMaxHealth(), "with the pack's max_health");
                c.ok(mob.getPassengers().size() == 1 && mob.getPassengers().get(0).getTags().contains("rider"), "and its rider");
                for (Entity rider : mob.getPassengers()) {
                    rider.setDead();
                }
                mob.setDead();
            }
            c.world.setBlockToAir(pos);
        } finally {
            deleteTree(pack);
            com.exiledradio.backportcore.structure.DataPacks.scanDropIns();
        }
        TileEntityTrialSpawner lost = new TileEntityTrialSpawner();
        NBTTagCompound named = new NBTTagCompound();
        named.setString("normal_config", id);
        lost.readFromNBT(named);
        c.eq(id, lost.writeToNBT(new NBTTagCompound()).getString("normal_config"), "without the pack, the spawner keeps its config's name");
    }

    private void spawner(Check c) {
        BlockPos pos = c.area().add(8, 0, 8);
        c.world.setBlockState(pos, TrialContent.trialSpawner.getDefaultState(), 3);
        TileEntityTrialSpawner te = (TileEntityTrialSpawner) c.world.getTileEntity(pos);
        te.overridePeacefulAndMobSpawnRule();
        c.ok(te.configure(KNIGHT, KNIGHT_OMINOUS), "a spawner takes the pack's configs by name");
        EntityPlayerMP player = Players.real(c.world, "packtrialist");
        player.setPosition(pos.getX() + 3.5, pos.getY(), pos.getZ() + 0.5);
        te.onlySelectPlayers(Collections.singletonList(player));
        long t = 5000000L;
        c.world.getWorldInfo().setWorldTotalTime(t);
        te.update();
        t = nextScan(pos, t + 1);
        c.world.getWorldInfo().setWorldTotalTime(t);
        te.update();
        c.eq(TrialSpawnerPhase.ACTIVE, te.getPhase(), "the custom spawner sees the player");
        Set<UUID> spawned = new HashSet<UUID>();
        EntityZombie knight = null;
        for (int i = 0; i < 400 && te.getPhase() == TrialSpawnerPhase.ACTIVE; i++) {
            c.world.getWorldInfo().setWorldTotalTime(++t);
            te.update();
            for (UUID id : te.currentMobs()) {
                Entity e = c.world.getEntityFromUuid(id);
                if (spawned.add(id) && e instanceof EntityZombie) {
                    knight = (EntityZombie) e;
                }
            }
            if (spawned.size() >= 2) {
                break;
            }
        }
        c.eq(2, spawned.size(), "total_mobs 2: two knights");
        c.ok(knight != null, "the knight is a zombie");
        if (knight != null) {
            ItemStack sword = knight.getItemStackFromSlot(EntityEquipmentSlot.MAINHAND);
            c.eq(Items.DIAMOND_SWORD, sword.getItem(), "equipment table: a diamond sword in the main hand");
            c.eq("Trial Blade", sword.getDisplayName(), "set_name names the sword");
            c.eq("Knight", knight.getCustomNameTag(), "entity NBT: the custom name");
            NBTTagCompound nbt = knight.writeToNBT(new NBTTagCompound());
            c.ok(nbt.getTagList("HandDropChances", 5).getFloatAt(0) == 0.0F, "slot_drop_chances: the sword never drops");
            c.ok(knight.isNoDespawnRequired(), "trial mobs never despawn");
        }
        c.ok(this.mobEvents >= 2 && KNIGHT.equals(this.mobConfig), "TrialSpawnerMobEvent names the config: " + this.mobConfig);
        for (UUID id : te.currentMobs()) {
            Entity e = c.world.getEntityFromUuid(id);
            if (e != null) {
                c.world.removeEntityDangerously(e);
            }
        }
    }

    private void ominousTable(Check c) {
        boolean sword = false;
        boolean helmet = false;
        for (ItemStack s : ModernLoot.roll(c.world, NS + ":equipment/knight_ominous", new Random(3), 0.0F)) {
            sword |= s.getItem() == Items.DIAMOND_SWORD;
            helmet |= s.getItem() == Items.DIAMOND_HELMET && EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, s) == 4;
        }
        c.ok(sword && helmet, "the ominous equipment: a sword and a Protection IV helmet");
        List<ItemStack> reward = ModernLoot.roll(c.world, NS + ":vault/emeralds", new Random(3), 0.0F);
        boolean wool = false;
        int emeralds = 0;
        for (ItemStack s : reward) {
            emeralds += s.getItem() == Items.EMERALD ? s.getCount() : 0;
            wool |= s.getItem() == item("wool") && s.getMetadata() == 14;
        }
        c.eq(3, emeralds, "vault table: three emeralds");
        c.ok(wool, "set_data: red wool (metadata 14)");
    }

    private static net.minecraft.item.Item item(String name) {
        return net.minecraft.item.Item.getByNameOrId("minecraft:" + name);
    }

    private void vault(Check c) {
        BlockPos pos = c.area().add(16, 0, 16);
        c.world.setBlockState(pos, TrialContent.vault.getDefaultState().withProperty(BlockVault.FACING, EnumFacing.NORTH), 3);
        TileEntityVault te = (TileEntityVault) c.world.getTileEntity(pos);
        te.setConfig(new VaultSettings(NS + ":vault/emeralds", 4.0, 4.5, new ItemStack(Items.DIAMOND, 2), null));
        EntityPlayerMP player = Players.real(c.world, "packvaulter");
        player.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() - 2.5);
        c.world.spawnEntity(player);
        te.onlySelectPlayers(Collections.singletonList(player));
        try {
            for (int i = 0; i < 22; i++) {
                c.world.getWorldInfo().setWorldTotalTime(c.world.getTotalWorldTime() + 1);
                te.update();
            }
            c.eq(VaultPhase.ACTIVE, c.world.getBlockState(pos).getValue(BlockVault.STATE), "the custom vault lights up");
            ItemStack key = new ItemStack(Items.DIAMOND, 3);
            player.setHeldItem(EnumHand.MAIN_HAND, key);
            IBlockState state = c.world.getBlockState(pos);
            state.getBlock().onBlockActivated(c.world, pos, state, player, EnumHand.MAIN_HAND, EnumFacing.NORTH, 0.5F, 0.5F, 0.0F);
            c.eq(1, key.getCount(), "the custom key takes two diamonds");
            c.eq(1, this.rewardEvents, "VaultRewardEvent fires once");
            boolean apple = false;
            for (ItemStack s : te.getItemsToEject()) {
                apple |= s.getItem() == Items.APPLE;
            }
            c.ok(apple, "an item added in VaultRewardEvent is ejected");
        } finally {
            c.world.removeEntityDangerously(player);
        }
    }

    // ------------------------------------------------------------------------------------------

    private void chamber(Check c) throws Exception {
        // A chamber no earlier run built: far out, somewhere new each run.
        int x = 300000 + (int) (System.currentTimeMillis() / 1000L % 2000L) * 1500;
        BlockPos from = new BlockPos(x, 0, -300000);
        StructureLocate.Found found = StructureLocate.nearest(c.world, from, "minecraft:trial_chambers");
        c.ok(found != null && found.pos != null, "chambers near " + from);
        if (found == null || found.pos == null) {
            return;
        }
        int cx = found.pos.getX() >> 4;
        int cz = found.pos.getZ() >> 4;
        List<ChamberPiece> layout = TrialChambersStructure.layout(c.world, cx, cz);
        StructureBoundingBox all = new StructureBoundingBox(layout.get(0).getBoundingBox());
        for (ChamberPiece p : layout) {
            all.expandTo(p.getBoundingBox());
        }
        for (int i = (all.minX >> 4) - 1; i <= (all.maxX >> 4) + 2; i++) {
            for (int j = (all.minZ >> 4) - 1; j <= (all.maxZ >> 4) + 2; j++) {
                c.world.getChunk(i, j);
            }
        }
        Block spawnerBlock = TrialContent.trialSpawner;
        Block vaultBlock = TrialContent.vault;
        Map<String, Integer> configs = new TreeMap<String, Integer>();
        int spawners = 0;
        int ruled = 0;
        int normalVaults = 0;
        int customVaults = 0;
        int ominousVaults = 0;
        int ominousKept = 0;
        for (BlockPos p : BlockPos.getAllInBoxMutable(new BlockPos(all.minX, all.minY, all.minZ), new BlockPos(all.maxX, all.maxY, all.maxZ))) {
            Block b = c.world.getBlockState(p).getBlock();
            if (b == spawnerBlock) {
                spawners++;
                NBTTagCompound tag = c.world.getTileEntity(p).writeToNBT(new NBTTagCompound());
                String n = tag.getString("normal_config");
                configs.merge(n, 1, Integer::sum);
                ruled += KNIGHT.equals(n) && KNIGHT_OMINOUS.equals(tag.getString("ominous_config"))
                        && tag.getInteger("target_cooldown_length") == 1200 && tag.getInteger("required_player_range") == 20 ? 1 : 0;
            } else if (b == vaultBlock) {
                TileEntityVault te = (TileEntityVault) c.world.getTileEntity(p);
                NBTTagCompound config = te.writeToNBT(new NBTTagCompound()).getCompoundTag("config");
                if (te.ominousFlag()) {
                    ominousVaults++;
                    ominousKept += "minecraft:chests/trial_chambers/reward_ominous".equals(config.getString("loot_table")) ? 1 : 0;
                } else {
                    normalVaults++;
                    ItemStack key = new ItemStack(config.getCompoundTag("key_item"));
                    customVaults += (NS + ":vault/emeralds").equals(config.getString("loot_table")) && key.getItem() == Items.DIAMOND
                            && key.getCount() == 2 ? 1 : 0;
                }
            }
        }
        com.exiledradio.trickytrialsbackport.TrickyTrialsBackport.LOGGER.info("SELFTEST trialpacks: chamber at {}: {} spawners {}, {} normal vaults ({} custom), {} ominous",
                found.pos, spawners, configs, normalVaults, customVaults, ominousVaults);
        c.ok(spawners > 0, "the chamber has trial spawners (" + spawners + ")");
        c.eq(spawners, ruled, "every chamber spawner follows the rule: the knight, 1200 ticks, 20 blocks " + configs);
        c.ok(this.chamberTemplates.size() > 0, "ChamberSpawnerEvent fires with the template's config: " + this.chamberTemplates);
        for (String t : this.chamberTemplates) {
            c.ok(t.startsWith("minecraft:trial_chamber/"), "the event's template config is vanilla's: " + t);
        }
        c.ok(normalVaults > 0, "the chamber has normal vaults (" + normalVaults + ")");
        c.eq(normalVaults, customVaults, "every normal vault gives the pack's table for two diamonds");
        c.eq(ominousVaults, ominousKept, "ominous vaults keep vanilla's table (the rule is for normal vaults)");
        c.ok(this.vaultEvents >= normalVaults + ominousVaults, "ChamberVaultEvent fires for every vault");
    }
}
