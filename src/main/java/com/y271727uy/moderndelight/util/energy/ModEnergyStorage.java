package com.y271727uy.moderndelight.util.energy;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import javax.annotation.Nullable;

/**
 * FE storage used by the mod's machines. The simple {@code receiveEnergy}/{@code extractEnergy} API is kept for
 * the mod's own logic; {@link #handler()} exposes it to other mods as a transactional {@link EnergyHandler}
 * through {@code Capabilities.Energy.BLOCK}.
 */
@SuppressWarnings("removal")
public class ModEnergyStorage extends net.neoforged.neoforge.energy.EnergyStorage {
    private final Runnable onChange;
    private final Handler handler = new Handler();

    public ModEnergyStorage(int capacity, int maxTransfer, Runnable onChange) {
        this(capacity, maxTransfer, maxTransfer, onChange);
    }

    public ModEnergyStorage(int capacity, int maxReceive, int maxExtract, Runnable onChange) {
        super(capacity, maxReceive, maxExtract);
        this.onChange = onChange;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int received = super.receiveEnergy(maxReceive, simulate);
        if (received > 0 && !simulate) {
            onEnergyChanged();
        }
        return received;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int extracted = super.extractEnergy(maxExtract, simulate);
        if (extracted > 0 && !simulate) {
            onEnergyChanged();
        }
        return extracted;
    }

    public void setEnergyStored(int energy) {
        this.energy = Mth.clamp(energy, 0, this.capacity);
        onEnergyChanged();
    }

    public int getMaxReceive() {
        return maxReceive;
    }

    public int getMaxExtract() {
        return maxExtract;
    }

    protected void onEnergyChanged() {
        if (this.onChange != null) {
            this.onChange.run();
        }
    }

    /** The capability view of this storage. */
    public EnergyHandler handler() {
        return handler;
    }

    /**
     * Pushes up to {@code maxAmount} FE from {@code source} into the energy handler of the block at
     * {@code pos.relative(side)}, seen from its {@code side.getOpposite()} face.
     *
     * @return the FE that was moved
     */
    public static int pushTo(Level level, BlockPos pos, Direction side, ModEnergyStorage source, int maxAmount) {
        if (level == null || source.getEnergyStored() <= 0) {
            return 0;
        }
        EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(side), side.getOpposite());
        if (target == null || target == source.handler) {
            return 0;
        }
        int offered = source.extractEnergy(maxAmount, true);
        if (offered <= 0) {
            return 0;
        }
        int accepted;
        try (Transaction transaction = Transaction.openRoot()) {
            accepted = target.insert(offered, transaction);
            transaction.commit();
        }
        if (accepted > 0) {
            source.extractEnergy(accepted, false);
        }
        return accepted;
    }

    @Nullable
    public static EnergyHandler find(Level level, BlockPos pos, @Nullable Direction side) {
        return level == null ? null : level.getCapability(Capabilities.Energy.BLOCK, pos, side);
    }

    private final class Handler extends SnapshotJournal<Integer> implements EnergyHandler {
        @Override
        public long getAmountAsLong() {
            return energy;
        }

        @Override
        public long getCapacityAsLong() {
            return capacity;
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            int accepted = Math.min(capacity - energy, Math.min(maxReceive, Math.max(amount, 0)));
            if (accepted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            energy += accepted;
            return accepted;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            int extracted = Math.min(energy, Math.min(maxExtract, Math.max(amount, 0)));
            if (extracted <= 0) {
                return 0;
            }
            updateSnapshots(transaction);
            energy -= extracted;
            return extracted;
        }

        @Override
        protected Integer createSnapshot() {
            return energy;
        }

        @Override
        protected void revertToSnapshot(Integer snapshot) {
            energy = snapshot;
        }

        @Override
        protected void onRootCommit(Integer originalState) {
            if (originalState != energy) {
                onEnergyChanged();
            }
        }
    }
}
