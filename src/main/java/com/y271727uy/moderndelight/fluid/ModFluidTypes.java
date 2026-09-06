package com.y271727uy.moderndelight.fluid;



import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Consumer;

public class ModFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, ModernDelightMain.MOD_ID);

    public static final DeferredHolder<FluidType, FluidType> CREAM_FLUID_TYPE = FLUID_TYPES.register("still_cream",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.moderndelight.still_cream")
                    .canDrown(false)
                    .canExtinguish(false)
                    .canConvertToSource(false)
                    .viscosity(3000)
                    .density(1500)));

    public static final DeferredHolder<FluidType, FluidType> VEGETABLE_OIL_FLUID_TYPE = FLUID_TYPES.register("still_vegetable_oil",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.moderndelight.still_vegetable_oil")
                    .canDrown(false)
                    .canExtinguish(false)
                    .canConvertToSource(false)
                    .viscosity(2000)
                    .density(1000)));

    public static final DeferredHolder<FluidType, FluidType> LIQUEFIED_BIOGAS_FLUID_TYPE = FLUID_TYPES.register("still_liquefied_biogas",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.moderndelight.still_liquefied_biogas")
                    .canDrown(false)
                    .canExtinguish(false)
                    .canConvertToSource(false)
                    .viscosity(1000)
                    .density(800)));

    public static final DeferredHolder<FluidType, FluidType> SWEETENED_WATER_FLUID_TYPE = FLUID_TYPES.register("still_sweetened_water",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.moderndelight.still_sweetened_water")
                    .canDrown(false)
                    .canExtinguish(false)
                    .canConvertToSource(false)
                    .viscosity(1200)
                    .density(1050)));
}
