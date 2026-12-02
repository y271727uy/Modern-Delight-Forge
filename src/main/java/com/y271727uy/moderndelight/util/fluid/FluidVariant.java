package com.y271727uy.moderndelight.util.fluid;


import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class FluidVariant {
    private final Fluid fluid;

    private FluidVariant(Fluid fluid) {
        this.fluid = fluid == null ? Fluids.EMPTY : fluid;
    }

    public static FluidVariant blank() {
        return new FluidVariant(Fluids.EMPTY);
    }

    public static FluidVariant of(Fluid fluid) {
        return new FluidVariant(fluid);
    }

    public static FluidVariant fromNbt(CompoundTag nbt) {
        if (nbt == null || !nbt.contains("fluid")) {
            return blank();
        }
        Identifier id = Identifier.tryParse(nbt.getStringOr("fluid", ""));
        if (id == null) {
            return blank();
        }
        Fluid fluid = BuiltInRegistries.FLUID.getValue(id);
        return fluid == Fluids.EMPTY ? blank() : of(fluid);
    }

    public CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();
        Identifier id = BuiltInRegistries.FLUID.getKey(fluid);
        if (id != null) {
            nbt.putString("fluid", id.toString());
        }
        return nbt;
    }

    public void save(net.minecraft.world.level.storage.ValueOutput output, String key) {
        output.store(key, CompoundTag.CODEC, toNbt());
    }

    public static FluidVariant load(net.minecraft.world.level.storage.ValueInput input, String key) {
        return input.read(key, CompoundTag.CODEC).map(FluidVariant::fromNbt).orElseGet(FluidVariant::blank);
    }

    public boolean isBlank() {
        return fluid == Fluids.EMPTY;
    }

    public boolean isOf(Fluid other) {
        return !isBlank() && fluid == other;
    }

    public Fluid getFluid() {
        return fluid;
    }
}

