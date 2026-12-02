package com.exiledradio.trickytrialsbackport.palegarden;

import com.exiledradio.backportcore.CoreConfig;
import com.exiledradio.backportcore.worldgen.BiomeWeights;
import com.exiledradio.backportcore.worldgen.climate.ModernClimate;
import com.exiledradio.trickytrialsbackport.TrickyTrialsBackport;
import com.exiledradio.trickytrialsbackport.selftest.Check;

import net.minecraft.init.Biomes;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

/**
 * For the self-test: the pale garden on 1.12's layers follows vanilla's climate ({@link PaleGardenLayer#climate}), and
 * Backport Core's {@code biomes.weights} line {@code trickytrialsbackport:pale_garden} scales it as a world's layers read
 * it: weight 1 is the climate rule on every cell, 0 none, 0.5 a subset of about half, 2 a superset of about twice.
 */
public final class PaleWeightChecks {

    private static final int SIDE = 256;

    /**
     * Seed 12345's quarts where 1.21.5's own biome source (Caves &amp; Cliffs' port of it, at y 64) has pale garden, and
     * where it has dark forest.
     */
    private static final int[][] VANILLA_PALE = {{-780, 2740}, {811, -2098}, {1773, 977}, {1995, -1852}, {2365, 1633}, {2439, 485}};
    private static final int[][] VANILLA_DARK = {{-3000, 1305}, {-2963, 1346}, {-2889, -786}, {-2889, 1182}, {-2889, 1305}, {-2852, 1346}};

    private PaleWeightChecks() {
    }

    public static void run(Check check, long seed) {
        check.ok(BiomeWeights.registered(TrickyTrialsBackport.MOD_ID, "pale_garden") != null, "pale_garden is on Core's Biome Weights page");
        check.eq(1.0D, BiomeWeights.defaultWeight(TrickyTrialsBackport.MOD_ID, "pale_garden"), "pale_garden default weight");
        vanilla(check);
        String[] saved = CoreConfig.biomes.weights;
        try {
            weights(check, seed);
        } finally {
            CoreConfig.biomes.weights = saved;
        }
    }

    /** Seed parity: vanilla's pale garden quarts are pale on the 1.12 map's roofed forest, its dark forest ones are not. */
    private static void vanilla(Check check) {
        ModernClimate climate = new ModernClimate(12345L);
        double[] v = new double[ModernClimate.VALUES];
        int pale = 0, dark = 0;
        for (int[] q : VANILLA_PALE) {
            pale += PaleGardenLayer.climate(climate, q[0], q[1], v) ? 1 : 0;
        }
        for (int[] q : VANILLA_DARK) {
            dark += PaleGardenLayer.climate(climate, q[0], q[1], v) ? 1 : 0;
        }
        check.eq(VANILLA_PALE.length, pale, "seed 12345: vanilla 1.21.5's pale garden quarts are pale on roofed forest");
        check.eq(0, dark, "seed 12345: vanilla 1.21.5's dark forest quarts stay roofed forest");
    }

    private static void weights(Check check, long seed) {
        GenLayer all = new GenLayer(0L) {
            @Override
            public int[] getInts(int x, int z, int w, int d) {
                int[] out = IntCache.getIntCache(w * d);
                java.util.Arrays.fill(out, Biome.getIdForBiome(Biomes.ROOFED_FOREST));
                return out;
            }
        };
        ModernClimate climate = new ModernClimate(seed);
        int paleId = Biome.getIdForBiome(PaleGardenContent.biome);
        GenLayer w1 = layer(all, seed, "1"), w0 = layer(all, seed, "0"), wh = layer(all, seed, "0.5"), w2 = layer(all, seed, "2");
        // Another mod's line is not this one: the default.
        CoreConfig.biomes.weights = new String[] {"othermod:pale_garden=0"};
        GenLayer other = layer(all, seed, null);
        double[] v = new double[ModernClimate.VALUES];
        int cells = 0, same = 0, sameOther = 0, def = 0, zero = 0, half = 0, twice = 0, notSubset = 0, notSuperset = 0;
        for (int bx = -2; bx < 2; bx++) {
            for (int bz = -2; bz < 2; bz++) {
                int x = bx * SIDE, z = bz * SIDE;
                IntCache.resetIntCache();
                int[] a = w1.getInts(x, z, SIDE, SIDE).clone();
                int[] n = other.getInts(x, z, SIDE, SIDE).clone();
                int[] b = w0.getInts(x, z, SIDE, SIDE).clone();
                int[] h = wh.getInts(x, z, SIDE, SIDE).clone();
                int[] t = w2.getInts(x, z, SIDE, SIDE).clone();
                // IntCache arrays can be longer than asked for: only the tile's cells.
                for (int i = 0; i < SIDE * SIDE; i++) {
                    cells++;
                    boolean rule = PaleGardenLayer.climate(climate, x + i % SIDE, z + i / SIDE, v);
                    boolean d = a[i] == paleId;
                    same += d == rule ? 1 : 0;
                    sameOther += (n[i] == paleId) == rule ? 1 : 0;
                    def += d ? 1 : 0;
                    zero += b[i] == paleId ? 1 : 0;
                    if (h[i] == paleId) {
                        half++;
                        notSubset += d ? 0 : 1;
                    }
                    twice += t[i] == paleId ? 1 : 0;
                    notSuperset += d && t[i] != paleId ? 1 : 0;
                }
            }
        }
        IntCache.resetIntCache();
        double share = def / (double) cells;
        TrickyTrialsBackport.LOGGER.info("SELFTEST pale_garden on all-roofed-forest over {} cells: w1 {} ({}%) w0 {} w0.5 {} w2 {}",
                cells, def, String.format("%.2f", 100.0D * share), zero, half, twice);
        check.eq(cells, same, "pale_garden weight 1: vanilla's climate rule on every cell (seed parity)");
        check.eq(cells, sameOther, "pale_garden: another mod's line leaves the climate rule");
        check.ok(share > 0.02D && share < 0.10D, "pale_garden weight 1: a few percent of roofed forest (" + share + ")");
        check.eq(0, zero, "pale_garden weight 0: no cell");
        check.eq(0, notSubset, "pale_garden weight 0.5: only default cells");
        check.ok(half > def * 0.3 && half < def * 0.7, "pale_garden weight 0.5: about half (" + half + " of " + def + ")");
        check.eq(0, notSuperset, "pale_garden weight 2: every default cell");
        check.ok(twice > def * 1.5 && twice < def * 2.6, "pale_garden weight 2: about twice (" + twice + " of " + def + ")");
    }

    /** The 1:4 layer as a new world builds it under Core's list with this mod's line at {@code weight} (null: as it is). */
    private static GenLayer layer(GenLayer biomes, long seed, String weight) {
        if (weight != null) {
            CoreConfig.biomes.weights = new String[] {TrickyTrialsBackport.MOD_ID + ":pale_garden=" + weight};
        }
        double w = TrickyTrialsBackport.BIOME_WEIGHTS.get("pale_garden");
        GenLayer l = new PaleGardenLayer.Pale(biomes, ModernClimate.of(seed), w == 1.0D ? null : PaleGardenLayer.patches(), w,
                PaleGardenContent.biome);
        l.initWorldGenSeed(seed);
        return l;
    }
}
