package com.y271727uy.moderndelight.util.energy;

import net.neoforged.neoforge.energy.IEnergyStorage;

/** Item energy is registered via {@link ModCapabilities}. */
public final class ItemStackEnergyCapabilityProvider {
    private ItemStackEnergyCapabilityProvider() {
    }

    public static IEnergyStorage wrap(IEnergyStorage storage) {
        return storage;
    }
}
