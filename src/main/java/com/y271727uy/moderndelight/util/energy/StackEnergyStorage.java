package com.y271727uy.moderndelight.util.energy;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

public abstract class StackEnergyStorage implements IEnergyStorage {
    protected final ItemStack stack;
    private final int capacity;
    private final int maxReceive;
    private final int maxExtract;

    protected StackEnergyStorage(ItemStack stack, int capacity, int maxReceive, int maxExtract) {
        this.stack = stack;
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }

    public static StackEnergyStorage of(ItemStack stack, int capacity) {
        return new StackEnergyStorage(stack, capacity, capacity, capacity) {
            protected int readEnergy() {
                var tag = com.y271727uy.moderndelight.util.ItemNbt.get(stack);
                return tag == null ? 0 : tag.getIntOr("energy", 0);
            }

            protected void writeEnergy(int energy) {
                com.y271727uy.moderndelight.util.ItemNbt.update(stack, tag -> tag.putInt("energy", energy));
            }
        };
    }

    protected abstract int readEnergy();

    protected abstract void writeEnergy(int energy);

    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (!canReceive()) {
            return 0;
        }
        int stored = getEnergyStored();
        int received = Math.min(this.capacity - stored, Math.min(this.maxReceive, maxReceive));
        if (!simulate && received > 0) {
            writeEnergy(stored + received);
        }
        return received;
    }

    public int extractEnergy(int maxExtract, boolean simulate) {
        if (!canExtract()) {
            return 0;
        }
        int stored = getEnergyStored();
        int extracted = Math.min(stored, Math.min(this.maxExtract, maxExtract));
        if (!simulate && extracted > 0) {
            writeEnergy(stored - extracted);
        }
        return extracted;
    }

    public int getEnergyStored() {
        return Mth.clamp(readEnergy(), 0, this.capacity);
    }

    public int getMaxEnergyStored() {
        return this.capacity;
    }

    public boolean canExtract() {
        return this.maxExtract > 0;
    }

    public boolean canReceive() {
        return this.maxReceive > 0;
    }
}
