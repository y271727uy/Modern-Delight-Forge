package com.y271727uy.moderndelight.util.fluid;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Single-tank fluid storage. Amounts are kept in droplets (81 per mB) like the upstream Fabric mod,
 * so recipes, item NBT and saved block entities stay compatible; the {@link IFluidHandler} side
 * exposes the tank to other Forge mods in mB.
 */
public abstract class SingleVariantStorage<T extends FluidVariant> implements IFluidHandler {
    public T variant = getBlankVariant();
    public long amount = 0L;

    protected abstract T getBlankVariant();

    protected abstract long getCapacity(T variant);

    protected abstract void onFinalCommit();

    /** Builds the variant used when a Forge fluid is inserted. */
    @SuppressWarnings("unchecked")
    protected T variantOf(FluidStack stack) {
        return (T) FluidVariant.of(stack.getFluid());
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
        return insert(variant, amount, false);
    }

    private long insert(T variant, long amount, boolean simulate) {
        if (variant == null || variant.isBlank() || amount <= 0L || !accepts(variant)) {
            return 0L;
        }
        long inserted = Math.min(getCapacity(variant) - this.amount, amount);
        if (inserted > 0L && !simulate) {
            this.variant = variant;
            this.amount += inserted;
            onFinalCommit();
        }
        return Math.max(inserted, 0L);
    }

    /** Extracts up to {@code amount} droplets and returns how many were removed. */
    public long extract(long amount) {
        return extract(amount, false);
    }

    private long extract(long amount, boolean simulate) {
        if (variant.isBlank() || amount <= 0L) {
            return 0L;
        }
        long extracted = Math.min(this.amount, amount);
        if (extracted > 0L && !simulate) {
            this.amount -= extracted;
            if (this.amount == 0L) {
                this.variant = getBlankVariant();
            }
            onFinalCommit();
        }
        return extracted;
    }

    // ---- IFluidHandler (mB) ----

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        if (variant.isBlank() || amount <= 0L) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(variant.getFluid(), (int) Math.min(Integer.MAX_VALUE, FluidConstants.toMb(amount)));
    }

    @Override
    public int getTankCapacity(int tank) {
        return (int) Math.min(Integer.MAX_VALUE, FluidConstants.toMb(getCapacity()));
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return !stack.isEmpty() && accepts(variantOf(stack));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !resource.getComponentsPatch().isEmpty()) {
            return 0;
        }
        long accepted = insert(variantOf(resource), FluidConstants.toDroplets(resource.getAmount()), action.simulate());
        return (int) FluidConstants.toMb(accepted);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !variant.isOf(resource.getFluid())) {
            return FluidStack.EMPTY;
        }
        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (variant.isBlank() || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        T drained = variant;
        // Only whole mB leave the tank so no droplet remainder is lost.
        long droplets = FluidConstants.toDroplets(Math.min(maxDrain, FluidConstants.toMb(amount)));
        long extracted = extract(droplets, action.simulate());
        return extracted > 0L ? new FluidStack(drained.getFluid(), (int) FluidConstants.toMb(extracted)) : FluidStack.EMPTY;
    }
}
