package com.exiledradio.trickytrialsbackport.palegarden;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/**
 * A block that is a creaking heart: {@link BlockCreakingHeart}, or another mod's (Dynamic Trees - Backport's heart in a
 * dynamic pale oak's trunk). Its tile is a {@link TileCreakingHeart}; the tile, the creaking and its trail ask the block
 * through this, never by its class, so any heart wakes at night, spawns and tethers its creaking the same way.
 */
public interface CreakingHeartHost {

    /** @return the heart's state in this block state */
    BlockCreakingHeart.State heartState(IBlockState state);

    /** @return this block state with the heart in another state (the same state if it shows none) */
    IBlockState withHeartState(IBlockState state, BlockCreakingHeart.State heart);

    /** @return whether the heart has the logs it lives between ({@code CreakingHeartBlock.hasRequiredLogs}) */
    boolean hasRequiredLogs(IBlockState state, IBlockAccess world, BlockPos pos);

    /**
     * @return the light the heart gives off in this state: {@link BlockCreakingHeart#glowLight} (since 1.2.1). Another
     * mod's heart returns this from its {@code getLightValue}.
     */
    default int heartLight(IBlockState state) {
        return BlockCreakingHeart.glowLight(heartState(state));
    }
}
