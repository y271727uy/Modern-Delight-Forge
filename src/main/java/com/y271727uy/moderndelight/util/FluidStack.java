package com.y271727uy.moderndelight.util;


import net.minecraft.core.registries.Registries;import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluids;

/**
 * Originally by Flandre923
 **/
public class FluidStack {
    // The NeoForge stack is made on first use: recipes build these while parsing, before components are bound.
    private Fluid fluid;
    private net.neoforged.neoforge.fluids.FluidStack stack;
    public long amount_droplets;

    public FluidStack(net.neoforged.neoforge.fluids.FluidStack stack, long amount_droplets){
        this.fluid = stack.getFluid();
        this.stack = stack;
        this.amount_droplets = amount_droplets;
    }

    public FluidStack(FluidVariant variant, long amount_droplets) {
        this.fluid = variant.getFluid();
        this.amount_droplets = amount_droplets;
    }

    public FluidStack(Fluid fluid, long amount_droplets) {
        this.fluid = fluid;
        this.amount_droplets = amount_droplets;
    }

    /** The NeoForge stack (amount in mB at creation time). */
    public net.neoforged.neoforge.fluids.FluidStack getStack() {
        if (stack == null) {
            stack = fluid == Fluids.EMPTY ? net.neoforged.neoforge.fluids.FluidStack.EMPTY
                    : new net.neoforged.neoforge.fluids.FluidStack(fluid, (int) convertDropletsToMb(amount_droplets));
        }
        return stack;
    }

    public Fluid getFluid() {
        return fluid;
    }

    public FluidVariant getVariant() {
        return FluidVariant.of(fluid);
    }

    public FluidVariant getFluidVariant() {
        return getVariant();
    }

    public static Fluid getFluidFromString(String fluidString) {
        Identifier id = Identifier.tryParse(fluidString);
        if (id == null) {
            return Fluids.EMPTY;
        }
        return BuiltInRegistries.FLUID.getOptional(id)
                .orElse(Fluids.EMPTY);
    }

    public void setFluidVariant(net.neoforged.neoforge.fluids.FluidStack stack) {
        this.fluid = stack.getFluid();
        this.stack = stack;
    }

    public long getAmount() {
        return amount_droplets;
    }

    public void setAmount(long amount_droplets) {
        this.amount_droplets = amount_droplets;
    }

    public static long convertDropletsToMb(long droplets){
        return droplets/81;
    }

    public static long convertMbToDroplets(long mb){
        return mb*81;
    }
}
