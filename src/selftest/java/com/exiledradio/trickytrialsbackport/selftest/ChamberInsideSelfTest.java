package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.backportcore.structure.ScatteredStructure;
import com.exiledradio.backportcore.structure.Structures;
import com.exiledradio.trickytrialsbackport.chambers.ChambersContent;
import com.exiledradio.trickytrialsbackport.chambers.TrialChambersStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * {@link TrialChambersStructure#isInsideStructure} (the per-chunk index behind 1.21's spawn overrides and the
 * {@code minecraft:location} trigger) answers as 1.12.2's own {@code MapGenStructure.getStructureAt} walk: the nearest
 * starts are laid out a few at a time, and after each step positions in and around every start's box, and far from
 * all of them, are asked both ways. Also times both.
 */
public final class ChamberInsideSelfTest implements SelfTest {

    @Override
    public String name() {
        return "chamberinside";
    }

    @Override
    public void run(Check c) throws Exception {
        WorldServer world = c.world;
        ScatteredStructure s = ScatteredStructure.of(world, Structures.TRIAL_CHAMBERS);
        if (!(s instanceof TrialChambersStructure)) {
            c.fail("no trial chambers in the overworld");
            return;
        }
        Method walk = ObfuscationReflectionHelper.findMethod(MapGenStructure.class, "func_175797_c", StructureStart.class, BlockPos.class);
        int sp = s.placement().spacing();
        int r = 3000 / 16 / sp + 1;
        List<ChunkPos> starts = new ArrayList<ChunkPos>();
        for (int gx = -r; gx <= r; gx++) {
            for (int gz = -r; gz <= r; gz++) {
                ChunkPos cp = s.placement().candidate(world.getSeed(), gx * sp, gz * sp);
                if (s.startsAt(world, cp.x, cp.z)) {
                    starts.add(cp);
                }
            }
        }
        ChambersSelfTest.TrickyLog.info("chamberinside: " + starts.size() + " starts within 3000 blocks");
        if (!c.ok(starts.size() >= 4, "at least 4 trial chamber starts within 3000 blocks")) {
            return;
        }
        Random rand = new Random(1234L);
        long asked = 0, inside = 0, mismatches = 0, newNanos = 0, oldNanos = 0;
        for (int step = 0; step < starts.size(); step += Math.max(1, starts.size() / 6)) {
            ChunkPos cp = starts.get(step);
            // Lays out every start within range of this chunk, as the populate driver does (no blocks are placed).
            s.generate(world, cp.x, cp.z, null);
            for (int n = 0; n < 40000; n++) {
                BlockPos p;
                ChunkPos around = starts.get(rand.nextInt(Math.min(starts.size(), step + 2)));
                if (n % 5 == 0) {
                    p = new BlockPos(rand.nextInt(6000) - 3000, rand.nextInt(120) - 60, rand.nextInt(6000) - 3000);
                } else {
                    p = new BlockPos(around.x * 16 + rand.nextInt(260) - 130, rand.nextInt(120) - 60, around.z * 16 + rand.nextInt(260) - 130);
                }
                long t0 = System.nanoTime();
                boolean now = s.isInsideStructure(p);
                long t1 = System.nanoTime();
                boolean was = walk.invoke(s, p) != null;
                long t2 = System.nanoTime();
                newNanos += t1 - t0;
                oldNanos += t2 - t1;
                asked++;
                if (now) {
                    inside++;
                }
                if (now != was) {
                    mismatches++;
                    if (mismatches <= 5) {
                        c.fail("at " + p + " the index says " + now + ", 1.12.2's walk " + was);
                    }
                }
            }
        }
        ChambersSelfTest.TrickyLog.info("chamberinside: " + asked + " positions, " + inside + " inside a piece, " + mismatches
                + " different; index " + (newNanos / Math.max(1, asked)) + " ns each, 1.12.2's walk " + (oldNanos / Math.max(1, asked))
                + " ns (reflective call included)");
        c.ok(mismatches == 0, "the index answers as 1.12.2's walk for every position (" + asked + ")");
        c.ok(inside > 0, "some positions are inside a piece (" + inside + ")");
        c.ok(ChambersContent.insidePiece(world, new BlockPos(0, -10000, 0)) == false, "nothing under the world");

        // ChamberShell.wrap sums only the pieces and junctions that reach each column: the same double everywhere.
        long[] shell = new long[3];
        for (int i = 0; i < Math.min(4, starts.size()); i++) {
            long[] one = com.exiledradio.trickytrialsbackport.chambers.ShellFilterCheck.compare(world, starts.get(i).x, starts.get(i).z);
            for (int k = 0; k < 3; k++) {
                shell[k] += one[k];
            }
        }
        ChambersSelfTest.TrickyLog.info("chamberinside: shell sums at " + shell[0] + " blocks of 4 layouts, " + shell[2]
                + " nonzero, " + shell[1] + " different from the whole layout's sum");
        c.ok(shell[1] == 0 && shell[2] > 0, "the shell's per-column sums equal the whole layout's (" + shell[0] + " blocks)");
    }
}
