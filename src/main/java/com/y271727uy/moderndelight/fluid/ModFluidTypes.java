package com.y271727uy.moderndelight.fluid;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, ModernDelightMain.MOD_ID);

    private static final ResourceLocation WATER_STILL = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final ResourceLocation WATER_FLOW = ResourceLocation.withDefaultNamespace("block/water_flow");
    private static final List<ClientInfo> CLIENT_INFO = new ArrayList<>();

    public static final DeferredHolder<FluidType, FluidType> CREAM_FLUID_TYPE = register("still_cream", 3000, 1500,
            ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "block/vegetable_oil_still"),
            ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "block/vegetable_oil_flow"), 0xFFD4D4D4);
    public static final DeferredHolder<FluidType, FluidType> VEGETABLE_OIL_FLUID_TYPE = waterLike("still_vegetable_oil", 2000, 1000, 0xFFECD67E);
    public static final DeferredHolder<FluidType, FluidType> LIQUEFIED_BIOGAS_FLUID_TYPE = waterLike("still_liquefied_biogas", 1000, 800, 0xFF5C8A4A);
    public static final DeferredHolder<FluidType, FluidType> SWEETENED_WATER_FLUID_TYPE = waterLike("still_sweetened_water", 1200, 1050, 0xFFA8D8EA);
    public static final DeferredHolder<FluidType, FluidType> VINEGAR_FLUID_TYPE = waterLike("still_vinegar", 1100, 1010, 0xFF903B0A);
    public static final DeferredHolder<FluidType, FluidType> ALCOHOL_FLUID_TYPE = waterLike("still_alcohol", 900, 790, 0xB0FFFCD7);
    public static final DeferredHolder<FluidType, FluidType> MILK_FLUID_TYPE = waterLike("still_milk", 1300, 1030, 0xFFFFFAF0);
    public static final DeferredHolder<FluidType, FluidType> SOY_MILK_FLUID_TYPE = waterLike("still_soy_milk", 1300, 1030, 0xFFFFF8DC);

    /** A non-drowning, non-source-converting fluid rendered with the tinted vanilla water textures. */
    private static DeferredHolder<FluidType, FluidType> waterLike(String name, int viscosity, int density, int tint) {
        return register(name, viscosity, density, WATER_STILL, WATER_FLOW, tint);
    }

    private static DeferredHolder<FluidType, FluidType> register(String name, int viscosity, int density,
                                                                 ResourceLocation still, ResourceLocation flow, int tint) {
        DeferredHolder<FluidType, FluidType> holder = FLUID_TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                .descriptionId("block.moderndelight." + name)
                .canDrown(false)
                .canExtinguish(false)
                .canConvertToSource(false)
                .viscosity(viscosity)
                .density(density)));
        CLIENT_INFO.add(new ClientInfo(holder, still, flow, tint));
        return holder;
    }

    /** Textures and tint per fluid type; registered on the client in {@code ModernDelightClient}. */
    public static List<ClientInfo> clientInfo() {
        return Collections.unmodifiableList(CLIENT_INFO);
    }

    public record ClientInfo(DeferredHolder<FluidType, FluidType> type, ResourceLocation still, ResourceLocation flow, int tint) {
    }
}
