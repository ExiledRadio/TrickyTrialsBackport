package com.exiledradio.trickytrialsbackport.chambers;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.util.ArrayList;
import java.util.List;

/**
 * For the self-test: {@link ChamberShell}'s per-column source lists give the very same double as the whole layout's
 * lists, at every block within the shell's reach of a layout (every second column, every height).
 */
public final class ShellFilterCheck {

    private ShellFilterCheck() {
    }

    /** @return {blocks compared, blocks whose sum differs, blocks with a nonzero sum} */
    public static long[] compare(World world, int chunkX, int chunkZ) {
        List<ChamberPiece> layout = TrialChambersStructure.layout(world, chunkX, chunkZ);
        List<int[]> rigids = new ArrayList<int[]>();
        List<int[]> junctions = new ArrayList<int[]>();
        ChamberShell.sources(layout, rigids, junctions);
        long[] out = new long[3];
        if (layout.isEmpty()) {
            return out;
        }
        StructureBoundingBox all = new StructureBoundingBox(layout.get(0).getBoundingBox());
        for (ChamberPiece p : layout) {
            all.expandTo(p.getBoundingBox());
        }
        List<int[]> colR = new ArrayList<int[]>();
        List<int[]> colJ = new ArrayList<int[]>();
        for (int x = all.minX - 13; x <= all.maxX + 13; x += 2) {
            for (int z = all.minZ - 13; z <= all.maxZ + 13; z += 2) {
                ChamberShell.column(rigids, junctions, x, z, colR, colJ);
                for (int y = all.minY - 13; y <= all.maxY + 13; y++) {
                    double full = ChamberShell.compute(rigids, junctions, x, y, z);
                    double part = ChamberShell.compute(colR, colJ, x, y, z);
                    out[0]++;
                    if (Double.doubleToRawLongBits(full) != Double.doubleToRawLongBits(part)) {
                        out[1]++;
                    }
                    if (full != 0.0D) {
                        out[2]++;
                    }
                }
            }
        }
        return out;
    }
}
