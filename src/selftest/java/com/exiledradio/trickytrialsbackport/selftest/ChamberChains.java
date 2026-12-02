package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.backportcore.structure.JigsawPools;
import com.exiledradio.backportcore.structure.ModernTemplate;
import com.exiledradio.backportcore.structure.TemplatePlacement;
import com.exiledradio.trickytrialsbackport.chambers.ChamberPiece;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The chains a laid-out trial chamber's templates hang, checked in the world: every template chain is a chain there,
 * along y, and each template column of chains is one unbroken run.
 */
final class ChamberChains {

    /** Template chains, chains found along y, found along x or z, and positions holding something else. */
    int expected;
    int vertical;
    int sideways;
    int missing;
    /** Template chains a later piece's own block replaces, as in 1.21. */
    int overlapped;
    /** Template columns of two or more chains, and those with a break. */
    int columns;
    int broken;
    final List<String> bad = new ArrayList<String>();
    private final java.util.Set<Long> good = new java.util.HashSet<Long>();
    /** One whole column of at least four chains, top first, for a photo. */
    BlockPos longTop;
    int longLength;

    static ChamberChains check(World world, List<ChamberPiece> layout) {
        ChamberChains r = new ChamberChains();
        // Column (x, z) -> the y of every template chain in it, over all pieces.
        Map<Long, List<Integer>> cols = new LinkedHashMap<Long, List<Integer>>();
        for (ChamberPiece p : layout) {
            if (p.template() == null) {
                continue;
            }
            ModernTemplate t = ModernTemplate.load(JigsawPools.templateId(p.template()));
            TemplatePlacement placement = TemplatePlacement.of(p.rotation(), Mirror.NONE);
            t.forEachBlock(0, (local, block) -> {
                if (!block.name().endsWith("_chain")) {
                    return;
                }
                BlockPos pos = ModernTemplate.worldPos(p.position(), local, placement);
                // A later piece's block there wins, as in 1.21 (pieces are placed in layout order): a reward
                // room's pedestal stands where its upper addon's chains end.
                String last = lastPlaced(layout, pos);
                if (last != null && !last.endsWith("_chain")) {
                    r.overlapped++;
                    return;
                }
                r.expected++;
                cols.computeIfAbsent(BlockPos.ORIGIN.add(pos.getX(), 0, pos.getZ()).toLong(), k -> new ArrayList<Integer>()).add(pos.getY());
                IBlockState s = world.getBlockState(pos);
                IProperty<?> axis = null;
                for (IProperty<?> prop : s.getPropertyKeys()) {
                    if (prop.getName().equals("axis")) {
                        axis = prop;
                    }
                }
                String name = String.valueOf(s.getBlock().getRegistryName());
                if (!name.endsWith("chain") || axis == null) {
                    r.missing++;
                    if (r.bad.size() < 12) {
                        r.bad.add(block.name() + " of " + p.template() + " (piece " + layout.indexOf(p) + ") at " + pos + " is " + s
                                + " from " + placers(layout, pos));
                    }
                } else if (s.getValue(axis) == EnumFacing.Axis.Y) {
                    r.vertical++;
                    r.good.add(pos.toLong());
                } else {
                    r.sideways++;
                    if (r.bad.size() < 12) {
                        r.bad.add(block.name() + " of " + p.template() + " at " + pos + " lies along " + s.getValue(axis));
                    }
                }
            });
        }
        for (Map.Entry<Long, List<Integer>> e : cols.entrySet()) {
            BlockPos col = BlockPos.fromLong(e.getKey());
            List<Integer> ys = e.getValue();
            ys.sort(Integer::compare);
            // Each run of template chains one above another is one hanging chain.
            int from = 0;
            for (int i = 1; i <= ys.size(); i++) {
                if (i < ys.size() && ys.get(i) - ys.get(i - 1) <= 1) {
                    continue;
                }
                int low = ys.get(from), high = ys.get(i - 1);
                from = i;
                if (high == low) {
                    continue;
                }
                r.columns++;
                List<Integer> gaps = new ArrayList<Integer>();
                for (int y = low; y <= high; y++) {
                    if (!r.good.contains(new BlockPos(col.getX(), y, col.getZ()).toLong())) {
                        gaps.add(y);
                    }
                }
                if (!gaps.isEmpty()) {
                    r.broken++;
                    if (r.bad.size() < 12) {
                        r.bad.add("the chain at " + col.getX() + " " + col.getZ() + " (y " + low + "-" + high + ") breaks at y " + gaps);
                    }
                } else if (high - low + 1 > r.longLength) {
                    r.longLength = high - low + 1;
                    r.longTop = new BlockPos(col.getX(), high, col.getZ());
                }
            }
        }
        return r;
    }

    /** @return the template block name the last piece placing anything at this position puts there */
    static String lastPlaced(List<ChamberPiece> layout, BlockPos pos) {
        String[] last = {null};
        for (ChamberPiece p : layout) {
            if (p.template() == null || !p.getBoundingBox().isVecInside(pos)) {
                continue;
            }
            ModernTemplate t = ModernTemplate.load(JigsawPools.templateId(p.template()));
            TemplatePlacement placement = TemplatePlacement.of(p.rotation(), Mirror.NONE);
            t.forEachBlock(0, (local, block) -> {
                if (ModernTemplate.worldPos(p.position(), local, placement).equals(pos)) {
                    last[0] = block.name();
                }
            });
        }
        return last[0];
    }

    /** The pieces whose templates put a block at this position, by index in the layout. */
    static List<String> placers(List<ChamberPiece> layout, BlockPos pos) {
        List<String> out = new ArrayList<String>();
        for (int i = 0; i < layout.size(); i++) {
            ChamberPiece p = layout.get(i);
            if (p.template() == null || !p.getBoundingBox().isVecInside(pos)) {
                continue;
            }
            ModernTemplate t = ModernTemplate.load(JigsawPools.templateId(p.template()));
            TemplatePlacement placement = TemplatePlacement.of(p.rotation(), Mirror.NONE);
            final int index = i;
            t.forEachBlock(0, (local, block) -> {
                if (ModernTemplate.worldPos(p.position(), local, placement).equals(pos)) {
                    out.add(index + " " + p.template() + " " + block.name() + " " + p.rotation() + " box " + p.getBoundingBox());
                }
            });
        }
        return out;
    }

    @Override
    public String toString() {
        return expected + " template chains: " + vertical + " along y, " + sideways + " sideways, " + missing + " missing, " + overlapped + " under a later piece's block; "
                + columns + " columns, " + broken + " broken" + (bad.isEmpty() ? "" : " " + bad);
    }
}
