package com.exiledradio.trickytrialsbackport.mounts;

import net.minecraft.entity.monster.EntityHusk;

/** The self-test's way into {@link CamelHusks}; touched only while Trails &amp; Tales is installed. */
public final class CamelHuskTestAccess {

    public static final String CHECKED = CamelHusks.CHECKED;
    public static final String TRY = CamelHusks.TRY;

    private CamelHuskTestAccess() {
    }

    public static boolean hasRoom(EntityHusk husk) {
        return CamelHusks.hasRoom(husk);
    }

    public static EntityCamelHusk mount(EntityHusk husk) {
        return CamelHusks.mount(husk);
    }
}
