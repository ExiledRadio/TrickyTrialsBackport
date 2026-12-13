package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.TrickyTrialsBackport;
import com.exiledradio.trickytrialsbackport.common.Content;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Runs the headless self-tests on a dedicated dev server, then stops it.
 *
 * <pre>    ./gradlew runServer -Pselftest=all      (or a stream name: tuff, copper, ...)</pre>
 *
 * <p>Waits a second after the server starts, runs each requested test, logs one line per failure and
 * {@code SELFTEST DONE pass=N fail=M}, and writes for {@code tools/check_assets.py}:
 * <ul>
 *   <li>{@code eclipse/selftest-states.txt}: every valid state of every block of this mod, as
 *       {@code registry<TAB>variant<TAB>kind}, where variant is vanilla's state string (properties
 *       sorted by name) and kind is {@code variants} or {@code multipart};</li>
 *   <li>{@code eclipse/selftest-items.txt}: every item model request and the item's translation key.</li>
 * </ul>
 * This class and its tests are compiled in only with {@code -Pselftest} and never reach a release jar.
 */
public final class SelfTestRunner {

    /** Every stream's test. A stream adds its own line. */
    private static final SelfTest[] TESTS = {
            new ScaffoldSelfTest(),
            new CopperSelfTest(),
            new CrafterSelfTest(),
            new MaceSelfTest(),
            new LittleMaidSelfTest(),
            new BoggedSelfTest(),
            new BreezeSelfTest(),
            new TuffSelfTest(),
            new TrialSelfTest(),
            new OminousBottleSelfTest(),
            new OminousMigrationSelfTest(true),
            new OminousMigrationSelfTest(false),
            new BundleSelfTest(),
            new EffectsSelfTest(),
            new DecorSelfTest(),
            new PaleGardenSelfTest(),
            new CreakingSelfTest(),
            new ResinSelfTest(),
            new FloraSelfTest(),
            new AnimalsSelfTest(),
            new GhastSelfTest(),
            new ShelvesSelfTest(),
            new LookfeelSelfTest(),
            new ChambersSelfTest(),
            new ChamberShellSelfTest(),
            new ChamberOceanSelfTest(),
            new ChamberHeightsSelfTest(),
            new ChamberInsideSelfTest(),
            new JigsawDumpSelfTest(),
            new ExplorerMapSelfTest(),
            new TweaksSelfTest(),
            new LocatorSelfTest(),
            new MechanicsSelfTest(),
            new FlatSelfTest(),
            new CopperGearSelfTest(),
            new CopperGolemSelfTest(),
            new ExtraGolemsSelfTest(),
            new SpearsSelfTest(),
            new MountsSelfTest(),
            new CamelHuskSelfTest(),
            new NautilusSelfTest(),
            new SourcesSelfTest(),
            new LeadsSelfTest(),
            new SmallChangesSelfTest(),
            new TrialPacksSelfTest(),
            new SpawnerTrackingSelfTest(),
    };

    private final List<String> wanted;
    private int ticks;

    private SelfTestRunner(List<String> wanted) {
        this.wanted = wanted;
    }

    public static void start(String which) {
        TrickyTrialsBackport.LOGGER.info("SELFTEST requested: {}", which);
        MinecraftForge.EVENT_BUS.register(new SelfTestRunner(Arrays.asList(which.split(","))));
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++this.ticks != 20) {
            return;
        }
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        WorldServer world = server.getWorld(0);
        Check check = new Check(world);
        spawnArea(world);
        try {
            dumpStates(server.getFile("selftest-states.txt"));
            dumpItems(server.getFile("selftest-items.txt"));
        } catch (Exception e) {
            check.fail("dump: " + e);
        }
        for (SelfTest test : TESTS) {
            // The jigsaw dump builds structures far out and writes large files, and the bottle migration needs two
            // runs over one world with different Village & Pillage jars: only when asked for by name.
            boolean inAll = !(test instanceof JigsawDumpSelfTest) && !(test instanceof OminousMigrationSelfTest);
            if ((inAll && this.wanted.contains("all")) || this.wanted.contains(test.name())) {
                check.section(test.name());
                try {
                    test.run(check);
                } catch (Throwable t) {
                    TrickyTrialsBackport.LOGGER.error("SELFTEST {} threw", test.name(), t);
                    check.fail(test.name() + " threw " + t);
                }
            }
        }
        TrickyTrialsBackport.LOGGER.info("SELFTEST DONE pass={} fail={}", check.passed(), check.failed());
        try {
            PrintWriter out = new PrintWriter(server.getFile("selftest-report.txt"), "UTF-8");
            out.println("pass=" + check.passed() + " fail=" + check.failed());
            for (String line : check.failures()) {
                out.println(line);
            }
            out.close();
        } catch (Exception ignored) {
        }
        server.initiateShutdown();
    }

    /**
     * Without spawn chunks (1.21.9, stream 25) nothing around the spawn was generated at start; the world-generation
     * tests read that area, so it is generated here, 13 by 13 chunks (populated inside), as 1.12.2's start did.
     */
    private static void spawnArea(WorldServer world) {
        BlockPos spawn = world.getSpawnPoint();
        if (world.isSpawnChunk(spawn.getX() >> 4, spawn.getZ() >> 4)) {
            return;
        }
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                world.getChunkProvider().provideChunk((spawn.getX() >> 4) + dx, (spawn.getZ() >> 4) + dz);
            }
        }
    }

    private static void dumpStates(File file) throws Exception {
        PrintWriter out = new PrintWriter(file, "UTF-8");
        for (Block block : ForgeRegistries.BLOCKS) {
            if (!TrickyTrialsBackport.MOD_ID.equals(block.getRegistryName().getNamespace())) {
                continue;
            }
            String kind = Content.multipartFiles().contains(block) ? "multipart" : "variants";
            for (IBlockState state : block.getBlockState().getValidStates()) {
                out.println(block.getRegistryName() + "\t" + variant(state) + "\t" + kind);
            }
        }
        out.close();
    }

    /** Vanilla's DefaultStateMapper string: properties sorted by name, name=value joined by commas. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static String variant(IBlockState state) {
        Map<String, String> sorted = new TreeMap<String, String>();
        IProperty<?>[] ignored = Content.ignoredProperties().get(state.getBlock());
        java.util.List<IProperty<?>> skip = ignored == null ? java.util.Collections.<IProperty<?>>emptyList() : Arrays.asList(ignored);
        for (Map.Entry<IProperty<?>, Comparable<?>> e : state.getProperties().entrySet()) {
            if (skip.contains(e.getKey())) {
                continue;
            }
            IProperty p = e.getKey();
            sorted.put(p.getName(), p.getName((Comparable) e.getValue()));
        }
        if (sorted.isEmpty()) {
            return "normal";
        }
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (b.length() > 0) {
                b.append(',');
            }
            b.append(e.getKey()).append('=').append(e.getValue());
        }
        return b.toString();
    }

    private static void dumpItems(File file) throws Exception {
        PrintWriter out = new PrintWriter(file, "UTF-8");
        List<Item> seen = new ArrayList<Item>();
        for (Map.Entry<Item, Map<Integer, String>> e : Content.itemModels().entrySet()) {
            seen.add(e.getKey());
            for (Map.Entry<Integer, String> m : e.getValue().entrySet()) {
                ItemStack stack = new ItemStack(e.getKey(), 1, m.getKey());
                out.println(e.getKey().getRegistryName() + "\t" + m.getKey() + "\t" + m.getValue() + "\t"
                        + e.getKey().getTranslationKey(stack) + ".name");
            }
        }
        for (Item item : ForgeRegistries.ITEMS) {
            if (TrickyTrialsBackport.MOD_ID.equals(item.getRegistryName().getNamespace()) && !seen.contains(item)) {
                out.println(item.getRegistryName() + "\t-\tNO_MODEL_REQUEST\t-");
            }
        }
        out.close();
    }
}
