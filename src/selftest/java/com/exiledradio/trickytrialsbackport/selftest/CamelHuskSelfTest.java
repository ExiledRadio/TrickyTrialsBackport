package com.exiledradio.trickytrialsbackport.selftest;

import com.exiledradio.trickytrialsbackport.common.Content;
import com.exiledradio.trickytrialsbackport.common.VanillaAdvancements;
import com.exiledradio.trickytrialsbackport.mounts.MountsContent;

import net.minecraft.entity.EntityList;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.fml.common.Loader;

/**
 * The camel husk (1.21.11), an optional part of the mounts stream. With {@code -PwithTrails=true} Trails &amp; Tales is on the
 * run's classpath and {@link CamelHuskChecks} runs; without it this checks that the mob is simply not there.
 */
public final class CamelHuskSelfTest implements SelfTest {

    @Override
    public String name() {
        return "camelhusk";
    }

    @Override
    public void run(Check c) throws Exception {
        boolean trails = Loader.isModLoaded("trailsandtalesbackport");
        c.eq(trails, MountsContent.camelHusks(), "camel husks exist exactly while Trails & Tales is installed");
        c.eq(trails, EntityList.getClass(Content.id("camel_husk")) != null, "registered exactly then");
        c.eq(trails, VanillaAdvancements.mobs().contains(Content.id("camel_husk")), "counts for Monster Hunter exactly then");
        if (!trails) {
            return;
        }
        long time = c.world.getWorldTime();
        EnumDifficulty difficulty = c.world.getDifficulty();
        try {
            c.world.getWorldInfo().setDifficulty(EnumDifficulty.NORMAL);
            c.world.setWorldTime(18000);
            new CamelHuskChecks(c).run();
        } finally {
            c.world.setWorldTime(time);
            c.world.getWorldInfo().setDifficulty(difficulty);
        }
    }
}
