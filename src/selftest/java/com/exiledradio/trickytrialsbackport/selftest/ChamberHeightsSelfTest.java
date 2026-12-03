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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Trial chambers never show from the surface, in a world that goes below y 0 (any world type Caves &amp; Cliffs
 * extends) as in one that starts at y 0 (TT 1.3.0; a Biomes O' Plenty world with extended height had chamber boxes
 * on the grass and out of the sea).
 *
 * <p>Plan: every start within {@value #RADIUS} blocks, from the bare terrain: no piece within {@link
 * TrialChambersStructure#COVER} blocks of the ground or sea bed of any column, no shell rock over it; in a 0-255 world
 * no piece in an ocean, river or water biome. Counts biome-valid stubs, refusals and starts.
 *
 * <p>Real: the nearest starts reaching near water, and the nearest on land, are generated and read back. Over every
 * piece, the real ground (the highest block that is not air, liquid, plant or tree) is over the piece's top; and the
 * chunks the layout covers look like the chunks around them on a map: per column, the top block's map colour, whether
 * it is water, the water's surface and its depth, compared with a ring of control columns 24 to 48 blocks outside.
 */
public final class ChamberHeightsSelfTest implements SelfTest {

    static final int RADIUS = Integer.getInteger("trickytrialsbackport.chamberheights.radius", 3000);

    @Override
    public String name() {
        return "chamberheights";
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
        boolean extended = TrialChambersStructure.extended(world);
        int sp = s.placement().spacing();
        int r = RADIUS / 16 / sp + 1;
        int candidates = 0, biomeOk = 0, water = 0, tooHigh = 0, movedDown = 0, oldRule = 0, starts = 0, badPlan = 0, nearWater = 0;
        int lowest = Integer.MAX_VALUE, highest = Integer.MIN_VALUE, minCover = Integer.MAX_VALUE;
        List<ChunkPos> wetStarts = new ArrayList<ChunkPos>();
        List<ChunkPos> dryStarts = new ArrayList<ChunkPos>();
        long t0 = System.nanoTime(), decide = 0, slowest = 0;
        for (int gx = -r; gx <= r; gx++) {
            for (int gz = -r; gz <= r; gz++) {
                ChunkPos cp = s.placement().candidate(world.getSeed(), gx * sp, gz * sp);
                if (Math.abs(cp.x << 4) > RADIUS || Math.abs(cp.z << 4) > RADIUS) {
                    continue;
                }
                candidates++;
                long q0 = System.nanoTime();
                if (!TrialChambersStructure.biomeAllows(world, cp.x, cp.z)) {
                    continue;
                }
                biomeOk++;
                // 1.2.x's rule in a 0-255 world with known terrain: the start is kept unless it reaches the ground.
                boolean exposedHere = TrialChambersStructure.exposed(world, cp.x, cp.z);
                oldRule += extended || !exposedHere ? 1 : 0;
                if (TrialChambersStructure.watery(world, cp.x, cp.z)) {
                    water++;
                } else if (exposedHere) {
                    tooHigh++;
                }
                boolean startsHere = s.startsAt(world, cp.x, cp.z);
                long q = System.nanoTime() - q0;
                decide += q;
                slowest = Math.max(slowest, q);
                if (!startsHere) {
                    continue;
                }
                starts++;
                int dy = TrialChambersStructure.moved(world, cp.x, cp.z);
                int shift = TrialChambersStructure.shift(world, TrialChambersStructure.stub(world, cp.x, cp.z).startY);
                movedDown += dy < shift ? 1 : 0;
                List<ChamberPiece> layout = TrialChambersStructure.layout(world, cp.x, cp.z);
                final int[] n = new int[4]; // exposed piece columns, shell over ground, wet columns, min cover
                n[3] = Integer.MAX_VALUE;
                ChamberShell.columns(layout, null, (x, z, pieceTop, shellTop) -> {
                    int ground = th.floor(x, z) - 1;
                    if (pieceTop != Integer.MIN_VALUE) {
                        n[0] += pieceTop >= ground ? 1 : 0;
                        n[3] = Math.min(n[3], ground - pieceTop);
                    }
                    if (shellTop != Integer.MIN_VALUE && shellTop > ground && !extended) {
                        // In a world that goes below 0 the shell is under the ground only (a 1.18 cave mouth's
                        // floor is deep, and no rock is put in the open air over it); counted where it is planned.
                        n[1]++;
                    }
                    n[2] += th.isWater(x, z) ? 1 : 0;
                });
                for (ChamberPiece p : layout) {
                    lowest = Math.min(lowest, p.getBoundingBox().minY);
                    highest = Math.max(highest, p.getBoundingBox().maxY);
                }
                minCover = Math.min(minCover, n[3]);
                if (n[0] + n[1] > 0) {
                    badPlan++;
                    ChambersSelfTest.TrickyLog.info("chamberheights: chambers at block " + (cp.x << 4) + "," + (cp.z << 4) + ": " + n[0]
                            + " columns with a piece at or over the ground, " + n[1] + " with shell rock over it");
                }
                if (n[2] > 0) {
                    nearWater++;
                    wetStarts.add(cp);
                } else {
                    dryStarts.add(cp);
                }
            }
        }
        ChambersSelfTest.TrickyLog.info("chamberheights: seed " + world.getSeed() + ", " + world.getWorldType().getName() + (extended ? " (extended, min y "
                + WorldHeights.minY(world) + ")" : " (0-255)") + ": " + candidates + " grid candidates within " + RADIUS + " blocks, " + biomeOk
                + " biome-valid, " + water + " refused for water, " + tooHigh + " refused as they would show, " + starts + " starts (" + oldRule + " under 1.2's rules), " + movedDown + " of them moved down under the ground (" + (biomeOk == 0 ? 0 : (100 * (biomeOk - starts) / biomeOk))
                + "% of biome-valid refused), " + nearWater + " with a sea or lake over part of them; pieces y " + lowest + ".." + highest
                + ", least ground over a piece " + minCover + ", deciding the starts took " + decide / 1000000 + " ms (slowest " + slowest / 1000000 + " ms; whole check " + (System.nanoTime() - t0) / 1000000 + " ms)" + "; " + badPlan + " that would show");
        c.ok(starts > 0, "some trial chambers start within " + RADIUS + " blocks");
        c.eq(0, badPlan, "no planned chamber piece at or over the ground or a sea bed");
        if (extended) {
            c.ok(lowest >= WorldHeights.minY(world) + 1, "chambers stay over the world's bottom");
        }
        List<ChunkPos> pick = new ArrayList<ChunkPos>();
        sortNearest(wetStarts);
        sortNearest(dryStarts);
        pick.addAll(wetStarts.subList(0, Math.min(2, wetStarts.size())));
        pick.addAll(dryStarts.subList(0, Math.min(1, dryStarts.size())));
        for (ChunkPos cp : pick) {
            real(c, world, cp);
        }
    }

    private static void sortNearest(List<ChunkPos> l) {
        l.sort((a, b) -> Long.compare((long) a.x * a.x + (long) a.z * a.z, (long) b.x * b.x + (long) b.z * b.z));
    }

    /** One column as a map draws it. */
    private static final class Col {
        int topY = Integer.MIN_VALUE, groundY = Integer.MIN_VALUE, waterTop = Integer.MIN_VALUE;
        int mapColor;
        boolean wet;
        String ground = "";
        String waterState = "";
    }

    private static Col read(WorldServer world, int x, int z, BlockPos.MutableBlockPos q) {
        Col col = new Col();
        int min = WorldHeights.minY(world);
        for (int y = WorldHeights.maxYExclusive(world) - 1; y > min; y--) {
            IBlockState st = world.getBlockState(q.setPos(x, y, z));
            Material m = st.getMaterial();
            if (m == Material.AIR) {
                continue;
            }
            if (col.topY == Integer.MIN_VALUE) {
                col.topY = y;
                col.mapColor = st.getMapColor(world, q).colorIndex;
            }
            if (m.isLiquid()) {
                if (col.waterTop == Integer.MIN_VALUE) {
                    col.waterTop = y;
                    col.wet = true;
                    col.waterState = st.toString();
                }
                continue;
            }
            if (!m.blocksMovement() || m == Material.LEAVES || m == Material.WOOD || m == Material.CACTUS || m == Material.GOURD
                    || m == Material.ICE || m == Material.PACKED_ICE || m == Material.SNOW) {
                continue;
            }
            col.groundY = y;
            col.ground = st.getBlock().getRegistryName().toString();
            break;
        }
        return col;
    }

    private void real(Check c, WorldServer world, ChunkPos cp) {
        List<ChamberPiece> layout = TrialChambersStructure.layout(world, cp.x, cp.z);
        StructureBoundingBox all = new StructureBoundingBox(layout.get(0).getBoundingBox());
        for (ChamberPiece p : layout) {
            all.expandTo(p.getBoundingBox());
        }
        int pad = 48;
        for (int x = ((all.minX - pad) >> 4) - 1; x <= ((all.maxX + pad) >> 4) + 1; x++) {
            for (int z = ((all.minZ - pad) >> 4) - 1; z <= ((all.maxZ + pad) >> 4) + 1; z++) {
                world.getChunk(x, z);
            }
        }
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        // Over every piece: the ground is above the piece.
        int exposed = 0, pieceCols = 0;
        String first = null;
        Map<Long, Integer> tops = new HashMap<Long, Integer>();
        for (ChamberPiece p : layout) {
            StructureBoundingBox b = p.getBoundingBox();
            for (int x = b.minX; x <= b.maxX; x++) {
                for (int z = b.minZ; z <= b.maxZ; z++) {
                    long k = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
                    Integer t = tops.get(k);
                    tops.put(k, t == null ? b.maxY : Math.max(t, b.maxY));
                }
            }
        }
        // The chunks the layout covers, against a ring of control columns outside them.
        int inside = 0, insideWet = 0, control = 0, controlWet = 0;
        long insideDepth = 0, controlDepth = 0;
        int insideOdd = 0, controlOdd = 0, insideTuff = 0;
        Map<Integer, Integer> insideColors = new HashMap<Integer, Integer>(), controlColors = new HashMap<Integer, Integer>();
        int sea = world.getSeaLevel();
        final String[] firstOdd = {null};
        Map<String, Integer> tuffNames = new HashMap<String, Integer>();
        for (int x = all.minX - pad; x <= all.maxX + pad; x++) {
            for (int z = all.minZ - pad; z <= all.maxZ + pad; z++) {
                boolean in = x >= (all.minX & ~15) && x <= (all.maxX | 15) && z >= (all.minZ & ~15) && z <= (all.maxZ | 15);
                boolean ring = !in && (x < all.minX - 24 || x > all.maxX + 24 || z < all.minZ - 24 || z > all.maxZ + 24);
                if (!in && !ring) {
                    continue;
                }
                Col col = read(world, x, z, q);
                Integer pieceTop = tops.get(((long) x << 32) ^ (z & 0xFFFFFFFFL));
                if (pieceTop != null) {
                    pieceCols++;
                    if (col.groundY <= pieceTop) {
                        exposed++;
                        if (first == null) {
                            first = x + "," + col.groundY + "," + z + " (" + col.ground + ", piece top " + pieceTop + ")";
                        }
                    }
                }
                // A water surface not at the sea's (lakes count as normal), or a water block other than still water.
                boolean odd = col.wet && (col.waterTop != sea - 1 && col.waterTop < sea - 1 || !col.waterState.startsWith("minecraft:water"));
                boolean tuff = col.ground.startsWith("trickytrialsbackport:") && !col.ground.endsWith("_ore"); // copper ore is the terrain's
                if (in && tuff) {
                    tuffNames.merge(col.ground + "@" + col.groundY, 1, Integer::sum);
                }
                if (in && odd && firstOdd[0] == null) {
                    firstOdd[0] = x + "," + col.waterTop + "," + z + " " + col.waterState + " over " + col.ground + "@" + col.groundY;
                }
                if (in) {
                    inside++;
                    insideWet += col.wet ? 1 : 0;
                    insideDepth += col.wet ? col.waterTop - col.groundY : 0;
                    insideOdd += odd ? 1 : 0;
                    insideTuff += tuff ? 1 : 0;
                    insideColors.merge(col.mapColor, 1, Integer::sum);
                } else {
                    control++;
                    controlWet += col.wet ? 1 : 0;
                    controlDepth += col.wet ? col.waterTop - col.groundY : 0;
                    controlOdd += odd ? 1 : 0;
                    controlColors.merge(col.mapColor, 1, Integer::sum);
                }
            }
        }
        String where = (cp.x << 4) + "," + (cp.z << 4);
        ChambersSelfTest.TrickyLog.info("chamberheights: generated chambers at block " + where + " (pieces y " + all.minY + ".." + all.maxY
                + "): " + pieceCols + " columns over a piece, " + exposed + " with the piece at or over the ground" + (first == null ? "" : ", first " + first)
                + "; map: inside " + inside + " columns, " + insideWet + " water (avg depth " + (insideWet == 0 ? 0 : insideDepth / insideWet) + "), "
                + insideOdd + " odd water" + (firstOdd[0] == null ? "" : " (first " + firstOdd[0] + ")") + ", " + insideTuff + " " + tuffNames + " chamber blocks on top, colours " + insideColors + "; control " + control + " columns, "
                + controlWet + " water (avg depth " + (controlWet == 0 ? 0 : controlDepth / controlWet) + "), " + controlOdd + " odd water, colours " + controlColors);
        c.eq(0, exposed, "the chambers at " + where + " are under the ground");
        c.eq(0, insideTuff, "no chamber block is a column's top at " + where);
        c.ok(insideOdd * 100 <= Math.max(1, inside) * 1 + controlOdd * 100 * Math.max(1, inside) / Math.max(1, control),
                "the water over the chambers at " + where + " looks like the water around them");
    }
}
