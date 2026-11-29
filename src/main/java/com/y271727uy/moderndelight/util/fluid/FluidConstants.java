package com.y271727uy.moderndelight.util.fluid;

/** Fluid amounts are stored in droplets like on Fabric: 1 bucket = 81000 droplets = 1000 mB. */
public final class FluidConstants {
    private FluidConstants() {}

    public static final long BUCKET = 81_000L;
    public static final long BOTTLE = 27_000L;
    public static final long DROPLETS_PER_MB = 81L;

    public static long toMb(long droplets) {
        return droplets / DROPLETS_PER_MB;
    }

    public static long toDroplets(long mb) {
        return mb * DROPLETS_PER_MB;
    }
}
