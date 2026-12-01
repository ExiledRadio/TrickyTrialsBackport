package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.backportcore.structure.ScatteredStructure;
import com.exiledradio.backportcore.structure.Structures;
import com.exiledradio.backportcore.terrain.TerrainHeights;
import com.exiledradio.backportcore.terrain.WorldHeights;
import com.exiledradio.trickytrialsbackport.chambers.ChamberPiece;
import com.exiledradio.trickytrialsbackport.chambers.ChamberShell;
import com.exiledradio.trickytrialsbackport.chambers.TrialChambersStructure;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Trial chambers under the sea never show: in 1.21 they sit at y -40 to -20, far under any sea bed, so no chamber
 * block and no {@code encapsulate} rock is ever above the sea bed of an ocean column, let alone above the sea.
 *
 * <p>Two parts. Every start within {@value #RADIUS} blocks, from the bare terrain: the highest piece block and the
 * highest shell rock per column ({@link ChamberShell#columns}) against the sea bed ({@link TerrainHeights#floor}) of
 * each wet column, and against the ground of each dry one. Then the nearest chambers that reach an ocean are generated
 * and the real blocks read: no column there may rise above its bare sea bed, or out of the sea. A map of that area is
 * written to {@code chamberocean-<seed>.png} (map colors, shaded by height).
 *
 * <p>Seeds 1013, 1718, 1144 and 2026 (Default), before the fix (TT 1.1.2): see {@code tools/chambers/ocean.sh}.
 */
public final class ChamberOceanSelfTest implements SelfTest {

    static final int RADIUS = 4000;

    @Override
    public String name() {
        return "chamberocean";
    }

    @Override
    public void run(Check c) throws Exception {
        WorldServer world = c.world;
        ScatteredStructure s = ScatteredStructure.of(world, Structures.TRIAL_CHAMBERS);
        TerrainHeights th = TerrainHeights.forWorld(world);
        if (!(s instanceof TrialChambersStructure) || th == null) {
            c.fail("trial chambers and terrain heights in this world");
            return;
        }
        int sea = world.getSeaLevel();
        boolean extended = WorldHeights.minY(world) < 0;
        int sp = s.placement().spacing();
        int r = RADIUS / 16 / sp + 1;
        int candidates = 0, starts = 0, oceanStarts = 0;
        int wetPiece = 0, wetShell = 0, aboveSea = 0, dryShell = 0;
        List<ChunkPos> wetStarts = new ArrayList<ChunkPos>();
        List<ChunkPos> badStarts = new ArrayList<ChunkPos>();
        for (int gx = -r; gx <= r; gx++) {
            for (int gz = -r; gz <= r; gz++) {
                ChunkPos cp = s.placement().candidate(world.getSeed(), gx * sp, gz * sp);
                if (Math.abs(cp.x << 4) > RADIUS || Math.abs(cp.z << 4) > RADIUS) {
                    continue;
                }
                candidates++;
                if (!s.startsAt(world, cp.x, cp.z)) {
                    continue;
                }
                starts++;
                List<ChamberPiece> layout = TrialChambersStructure.layout(world, cp.x, cp.z);
                final int[] n = new int[6]; // wet columns, wet piece, wet shell, above sea, dry shell, wet over a piece
                ChamberShell.columns(layout, null, (x, z, pieceTop, shellTop) -> {
                    int floor = th.floor(x, z);
                    int top = Math.max(pieceTop, shellTop);
                    if (th.isWater(x, z)) {
                        n[0]++;
                        n[1] += pieceTop >= floor ? 1 : 0;
                        n[2] += shellTop >= floor ? 1 : 0;
                        n[3] += top >= sea ? 1 : 0;
                        n[5] += pieceTop != Integer.MIN_VALUE ? 1 : 0;
                    } else if (shellTop >= floor) {
                        n[4]++;
                    }
                });
                if (n[5] > 0) {
                    oceanStarts++;
                }
                boolean bad = n[1] + n[2] + n[3] > 0;
                wetPiece += n[1] > 0 ? 1 : 0;
                wetShell += n[2] > 0 ? 1 : 0;
                aboveSea += n[3] > 0 ? 1 : 0;
                dryShell += n[4] > 0 ? 1 : 0;
                if (bad) {
                    badStarts.add(cp);
                    ChambersSelfTest.TrickyLog.info("chamberocean: chambers at block " + (cp.x << 4) + "," + (cp.z << 4) + ": " + n[0]
                            + " wet columns, " + n[1] + " with a piece over the sea bed, " + n[2] + " with shell rock over it, " + n[3]
                            + " out of the sea; " + n[4] + " dry columns with shell rock over the ground");
                }
                if (n[0] > 0) {
                    wetStarts.add(cp);
                }
            }
        }
        ChambersSelfTest.TrickyLog.info("chamberocean: seed " + world.getSeed() + (extended ? " (extended)" : "") + ", " + candidates
                + " grid candidates within " + RADIUS + " blocks, " + starts + " starts, " + oceanStarts + " with pieces under a sea, "
                + wetStarts.size() + " reaching one; over the sea bed: " + wetPiece + " by a piece, " + wetShell + " by the shell, "
                + aboveSea + " out of the sea; " + dryShell + " with shell rock over dry ground");
        c.eq(0, aboveSea, "no chamber or shell out of the sea");
        if (extended) {
            // 1.21's own heights: a tall layout started high can reach a deep sea bed there, as in 1.21, where its
            // encapsulate (Caves & Cliffs' Beardifier) wraps it. Measured, not asserted. Its terrain prediction is not
            // block-exact either (frozen seas, surface rules), so the generated check is for 0-255 worlds.
            return;
        }
        c.eq(0, wetPiece, "no chamber piece over a sea bed");
        c.eq(0, wetShell, "no chamber shell over a sea bed");
        // The real world: the nearest chambers that reach a sea (a bad one first, where there is one), then where
        // 1.1.2 made islands (a start then; now buried deeper, or refused).
        List<ChunkPos> pick = new ArrayList<ChunkPos>(badStarts.isEmpty() ? wetStarts : badStarts);
        pick.sort((a, b) -> Long.compare((long) a.x * a.x + (long) a.z * a.z, (long) b.x * b.x + (long) b.z * b.z));
        List<ChunkPos> places = new ArrayList<ChunkPos>(pick.subList(0, Math.min(2, pick.size())));
        for (long[] k : ISLANDS_112) {
            ChunkPos at = new ChunkPos((int) k[1], (int) k[2]);
            if (k[0] == world.getSeed() && !places.contains(at)) {
                places.add(at);
            }
        }
        for (ChunkPos at : places) {
            real(c, world, th, at);
        }
    }

    /** Seed and start chunk of chambers whose shell 1.1.2 raised out of the sea (Default, before the fix). */
    private static final long[][] ISLANDS_112 = {{1718, 21, -66}, {1144, 36, 5}, {2026, 39, -17}, {1013, 49, 55}};

    private void real(Check c, WorldServer world, TerrainHeights th, ChunkPos cp) throws Exception {
        List<ChamberPiece> layout = TrialChambersStructure.layout(world, cp.x, cp.z);
        StructureBoundingBox all = new StructureBoundingBox(layout.get(0).getBoundingBox());
        for (ChamberPiece p : layout) {
            all.expandTo(p.getBoundingBox());
        }
        // Read the bare terrain first: it is sampled, not generated, and must be the same afterwards.
        int x0 = all.minX - 24, z0 = all.minZ - 24, x1 = all.maxX + 24, z1 = all.maxZ + 24;
        int w = x1 - x0 + 1, h = z1 - z0 + 1;
        int[] floor = new int[w * h];
        boolean[] wet = new boolean[w * h];
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                floor[(x - x0) * h + (z - z0)] = th.floor(x, z);
                wet[(x - x0) * h + (z - z0)] = th.isWater(x, z);
            }
        }
        for (int x = (x0 >> 4) - 1; x <= (x1 >> 4) + 1; x++) {
            for (int z = (z0 >> 4) - 1; z <= (z1 >> 4) + 1; z++) {
                world.getChunk(x, z);
            }
        }
        int sea = world.getSeaLevel();
        int wetCols = 0, raised = 0, out = 0;
        String first = null;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int y = 255;
                IBlockState top = null, seen = null;
                int waterTop = -1, seenY = -1;
                for (; y > 0; y--) {
                    IBlockState st = world.getBlockState(q.setPos(x, y, z));
                    Material m = st.getMaterial();
                    if (m == Material.AIR) {
                        continue;
                    }
                    if (m.isLiquid()) {
                        if (waterTop < 0) {
                            waterTop = y;
                        }
                        continue;
                    }
                    if (seen == null) {
                        seen = st;
                        seenY = y;
                    }
                    // A shore tree's leaves over the water, a plant, are not the sea bed.
                    if (!m.blocksMovement() || m == Material.LEAVES || m == Material.WOOD || m == Material.CACTUS || m == Material.GOURD
                            || m == Material.ICE || m == Material.PACKED_ICE) {
                        continue;
                    }
                    top = st;
                    break;
                }
                int i = (x - x0) * h + (z - z0);
                // The map: the top block's map color, or water's, darker with depth; land shaded by height.
                int rgb;
                if (waterTop > seenY) {
                    int depth = waterTop - y;
                    rgb = shade(0x4040FF, depth > 10 ? 0.55 : depth > 4 ? 0.7 : 0.86);
                } else {
                    rgb = seen == null ? 0 : shade(seen.getMapColor(world, q.setPos(x, seenY, z)).colorValue, 0.6 + Math.min(0.4, Math.max(0, (seenY - 50) / 60.0)));
                }
                img.setRGB(x - x0, z - z0, rgb);
                if (!wet[i]) {
                    continue;
                }
                wetCols++;
                // Only what the shell or a piece leaves counts: rock and its surface, a piece's own blocks (other
                // mods' decoration, as Caves & Cliffs' geodes, stays theirs).
                if (y + 1 > floor[i] && ours(top)) {
                    raised++;
                    if (first == null) {
                        first = x + "," + (y) + "," + z + " (" + top.getBlock().getRegistryName() + ", sea bed was " + (floor[i] - 1) + ")";
                    }
                }
                if (y >= sea && ours(top)) {
                    out++;
                }
            }
        }
        File file = new File("chamberocean-" + world.getSeed() + "-" + (cp.x << 4) + "_" + (cp.z << 4) + ".png");
        BufferedImage big = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < w * 2; x++) {
            for (int z = 0; z < h * 2; z++) {
                big.setRGB(x, z, img.getRGB(x / 2, z / 2));
            }
        }
        ImageIO.write(big, "png", file);
        ChambersSelfTest.TrickyLog.info("chamberocean: generated chambers at block " + (cp.x << 4) + "," + (cp.z << 4) + " (y " + all.minY + "-"
                + all.maxY + ", x " + all.minX + ".." + all.maxX + ", z " + all.minZ + ".." + all.maxZ + "): " + wetCols + " sea columns around them, "
                + raised + " over the bare sea bed, " + out + " out of the sea" + (first == null ? "" : ", first " + first) + "; map " + file.getAbsolutePath());
        c.eq(0, raised, "the sea bed around the chambers at " + (cp.x << 4) + "," + (cp.z << 4) + " is the bare terrain's");
        c.eq(0, out, "nothing around the chambers at " + (cp.x << 4) + "," + (cp.z << 4) + " rises out of the sea");
    }

    private static boolean ours(IBlockState s) {
        if (s == null) {
            return false;
        }
        String ns = s.getBlock().getRegistryName().getNamespace();
        return ns.equals("minecraft") || ns.equals(com.exiledradio.trickytrialsbackport.TrickyTrialsBackport.MOD_ID);
    }

    private static int shade(int rgb, double f) {
        int r = (int) (((rgb >> 16) & 255) * f), g = (int) (((rgb >> 8) & 255) * f), b = (int) ((rgb & 255) * f);
        return r << 16 | g << 8 | b;
    }
}
