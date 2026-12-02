package com.y271727uy.moderndelight.util;


import net.minecraft.core.registries.Registries;import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluids;

/**
 * Originally by Flandre923
 **/
public class FluidStack {
    public net.neoforged.neoforge.fluids.FluidStack stack;
    public long amount_droplets;

    public FluidStack(net.neoforged.neoforge.fluids.FluidStack stack, long amount_droplets){
        this.stack = stack;
        this.amount_droplets = amount_droplets;
    }

    public FluidStack(FluidVariant variant, long amount_droplets) {
        this(new net.neoforged.neoforge.fluids.FluidStack(variant.getFluid(), (int) convertDropletsToMb(amount_droplets)), amount_droplets);
    }

    public Fluid getFluid() {
        return stack.getFluid();
    }

    public FluidVariant getVariant() {
        return FluidVariant.of(stack.getFluid());
    }

    public FluidVariant getFluidVariant() {
        return getVariant();
    }

    public static Fluid getFluidFromString(String fluidString) {
        ResourceLocation id = ResourceLocation.tryParse(fluidString);
        if (id == null) {
            return Fluids.EMPTY;
        }
        return BuiltInRegistries.FLUID.getOptional(id)
                .orElse(Fluids.EMPTY);
    }

    public void setFluidVariant(net.neoforged.neoforge.fluids.FluidStack stack) {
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
