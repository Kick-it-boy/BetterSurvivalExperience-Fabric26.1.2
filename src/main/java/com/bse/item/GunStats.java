package com.bse.item;

/** Distances in blocks, spread cone half-angle in degrees, durations in ticks (20 ticks = 1 second). */
public record GunStats(float damage, double range, int shotIntervalTicks,
                       int magazineCapacity, int reloadTicks, float spreadDegrees) {
    public GunStats {
        if (!Float.isFinite(damage) || damage <= 0 || !Double.isFinite(range) || range <= 0
                || shotIntervalTicks < 1 || magazineCapacity < 1 || reloadTicks < 1
                || !Float.isFinite(spreadDegrees) || spreadDegrees < 0 || spreadDegrees > 180) {
            throw new IllegalArgumentException("Invalid gun parameters");
        }
    }
}
