package com.y271727uy.moderndelight.fluid;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.fluid.custom.*;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class ModFluid {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, ModernDelightMain.MOD_ID);

    public static final DeferredHolder<Fluid, FlowingFluid> STILL_CREAM = registerFluid("still_cream", CreamFluid.Still::new);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_CREAM = registerFluid("flowing_cream", CreamFluid.Flowing::new);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_VEGETABLE_OIL = registerFluid("flowing_vegetable_oil", VegetableOilFluid.Flowing::new);
    public static final DeferredHolder<Fluid, FlowingFluid> STILL_VEGETABLE_OIL = registerFluid("still_vegetable_oil", VegetableOilFluid.Still::new);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_LIQUEFIED_BIOGAS = registerFluid("flowing_liquefied_biogas", LiquefiedBiogasFluid.Flowing::new);
    public static final DeferredHolder<Fluid, FlowingFluid> STILL_LIQUEFIED_BIOGAS = registerFluid("still_liquefied_biogas", LiquefiedBiogasFluid.Still::new);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SWEETENED_WATER = registerFluid("flowing_sweetened_water", SweetenedWaterFluid.Flowing::new);
    public static final DeferredHolder<Fluid, FlowingFluid> STILL_SWEETENED_WATER = registerFluid("still_sweetened_water", SweetenedWaterFluid.Still::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> FLOWING_VINEGAR = registerFluid("flowing_vinegar", VinegarFluid.Flowing::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> STILL_VINEGAR = registerFluid("still_vinegar", VinegarFluid.Still::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> FLOWING_ALCOHOL = registerFluid("flowing_alcohol", AlcoholFluid.Flowing::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> STILL_ALCOHOL = registerFluid("still_alcohol", AlcoholFluid.Still::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> FLOWING_MILK = registerFluid("flowing_milk", MilkFluid.Flowing::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> STILL_MILK = registerFluid("still_milk", MilkFluid.Still::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> FLOWING_SOY_MILK = registerFluid("flowing_soy_milk", SoyMilkFluid.Flowing::new);
    public static final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> STILL_SOY_MILK = registerFluid("still_soy_milk", SoyMilkFluid.Still::new);

    private static DeferredHolder<Fluid, FlowingFluid> registerFluid(String name, Supplier<? extends FlowingFluid> fluidSupplier) {
        return FLUIDS.register(name, fluidSupplier);
    }

    public static void registerModFluid(IEventBus eventBus) {
        FLUIDS.register(eventBus);
         ModernDelightMain.LOGGER.info("Registering Mod Fluid for " + ModernDelightMain.MOD_ID);
    }
}
