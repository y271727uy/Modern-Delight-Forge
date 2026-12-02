package com.y271727uy.moderndelight.util.fluid;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * Single-tank fluid storage. Amounts are kept in droplets (81 per mB) like the upstream Fabric mod,
 * so recipes, item NBT and saved block entities stay compatible; the {@link ResourceHandler} side
 * exposes the tank to other mods in mB through {@code Capabilities.Fluid.BLOCK}.
 */
public abstract class SingleVariantStorage<T extends FluidVariant> implements ResourceHandler<FluidResource> {
    public T variant = getBlankVariant();
    public long amount = 0L;

    private final Journal journal = new Journal();

    protected abstract T getBlankVariant();

    protected abstract long getCapacity(T variant);

    protected abstract void onFinalCommit();

    /** Builds the variant used when a fluid is inserted through the capability. */
    @SuppressWarnings("unchecked")
    protected T variantOf(FluidResource resource) {
        return (T) FluidVariant.of(resource.getFluid());
    }

    public T getFluid() {
        return variant;
    }

    public long getFluidAmount() {
        return amount;
    }

    public long getCapacity() {
        return getCapacity(variant);
    }

    public void setFluid(T variant) {
        this.variant = variant == null ? getBlankVariant() : variant;
        onFinalCommit();
    }

    public void setAmount(long amount) {
        this.amount = Math.max(0L, Math.min(getCapacity(variant), amount));
        if (this.amount == 0L) {
            this.variant = getBlankVariant();
        }
        onFinalCommit();
    }

    private boolean accepts(T variant) {
        return this.variant.isBlank() || this.variant.isOf(variant.getFluid());
    }

    /** Inserts up to {@code amount} droplets and returns how many were accepted. */
    public long insert(T variant, long amount) {
        long inserted = simulateInsert(variant, amount);
        if (inserted > 0L) {
            this.variant = variant;
            this.amount += inserted;
            onFinalCommit();
        }
        return inserted;
    }

    private long simulateInsert(T variant, long amount) {
        if (variant == null || variant.isBlank() || amount <= 0L || !accepts(variant)) {
            return 0L;
        }
        return Math.max(Math.min(getCapacity(variant) - this.amount, amount), 0L);
    }

    /** Extracts up to {@code amount} droplets and returns how many were removed. */
    public long extract(long amount) {
        if (variant.isBlank() || amount <= 0L) {
            return 0L;
        }
        long extracted = Math.min(this.amount, amount);
        if (extracted > 0L) {
            this.amount -= extracted;
            if (this.amount == 0L) {
                this.variant = getBlankVariant();
            }
            onFinalCommit();
        }
        return extracted;
    }

    // ---- ResourceHandler<FluidResource> (mB) ----

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return variant.isBlank() || amount <= 0L ? FluidResource.EMPTY : FluidResource.of(variant.getFluid());
    }

    @Override
    public long getAmountAsLong(int index) {
        return FluidConstants.toMb(amount);
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        if (resource.isEmpty()) {
            return FluidConstants.toMb(getCapacity());
        }
        return FluidConstants.toMb(getCapacity(variantOf(resource)));
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return !resource.isEmpty() && accepts(variantOf(resource));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || !resource.isComponentsPatchEmpty()) {
            return 0;
        }
        T inserting = variantOf(resource);
        // Only whole mB enter the tank.
        long accepted = FluidConstants.toMb(simulateInsert(inserting, FluidConstants.toDroplets(amount)));
        if (accepted <= 0L) {
            return 0;
        }
        journal.updateSnapshots(transaction);
        this.variant = inserting;
        this.amount += FluidConstants.toDroplets(accepted);
        return (int) accepted;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || variant.isBlank() || !variant.isOf(resource.getFluid())) {
            return 0;
        }
        // Only whole mB leave the tank so no droplet remainder is lost.
        long extracted = Math.min(amount, FluidConstants.toMb(this.amount));
        if (extracted <= 0L) {
            return 0;
        }
        journal.updateSnapshots(transaction);
        this.amount -= FluidConstants.toDroplets(extracted);
        if (this.amount <= 0L) {
            this.amount = 0L;
            this.variant = getBlankVariant();
        }
        return (int) extracted;
    }

    private record Snapshot<V>(V variant, long amount) {
    }

    private final class Journal extends SnapshotJournal<Snapshot<T>> {
        @Override
        protected Snapshot<T> createSnapshot() {
            return new Snapshot<>(variant, amount);
        }

        @Override
        protected void revertToSnapshot(Snapshot<T> snapshot) {
            variant = snapshot.variant();
            amount = snapshot.amount();
        }

        @Override
        protected void onRootCommit(Snapshot<T> originalState) {
            onFinalCommit();
        }
    }
}
