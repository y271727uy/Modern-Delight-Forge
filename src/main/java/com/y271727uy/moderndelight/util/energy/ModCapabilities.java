package com.y271727uy.moderndelight.util.energy;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlockEntity;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.AdvanceFurnaceBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.FreezerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.OvenBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.WoodenBasinBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.juice_extractor.JuiceExtractorBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.ElectricSteamerBlockEntity;
import com.y271727uy.moderndelight.block.power.ChargingPostBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.ACDCConverterBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlockEntity;
import com.y271727uy.moderndelight.block.power.batteries.BatteryBlockEntity;
import com.y271727uy.moderndelight.block.power.batteries.BatteryBlockItem;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.item.tools.ElectricWhiskItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** NeoForge replacement for the Forge {@code getCapability}/{@code initCapabilities} overrides. */
@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModCapabilities {
    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        // Item handlers
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.OVEN_BLOCK_ENTITY.get(),
                OvenBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.ADVANCE_FURNACE_BLOCK_ENTITY.get(),
                AdvanceFurnaceBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.FREEZER_ENTITY.get(),
                FreezerBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.JUICE_EXTRACTOR_BLOCK_ENTITY.get(),
                JuiceExtractorBlockEntity::getItemHandler);

        // Fluid handlers
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.GAS_CANISTER_BLOCK_ENTITY.get(),
                GasCanisterBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.INDUSTRIAL_FERMENTER_BLOCK_ENTITY.get(),
                IndustrialFermenterBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.DEEP_FRYER_BLOCK_ENTITY.get(),
                DeepFryerBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.WOODEN_BASIN_BLOCK_ENTITY.get(),
                WoodenBasinBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ModBlockEntities.ELECTRIC_STEAMER_BLOCK_ENTITY.get(),
                ElectricSteamerBlockEntity::getFluidHandler);

        // Energy (Forge Energy / FE)
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.BATTERY_BLOCK_ENTITY.get(),
                BatteryBlockEntity::getEnergyStorage);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.CHARGING_POST_BLOCK_ENTITY.get(),
                ChargingPostBlockEntity::getEnergyStorage);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.PHOTOVOLTAIC_GENERATOR_BLOCK_ENTITY.get(),
                PhotovoltaicGeneratorBlockEntity::getEnergyStorage);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.AC_DC_CONVERTER_BLOCK_ENTITY.get(),
                ACDCConverterBlockEntity::getEnergyStorage);

        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, ctx) -> ElectricWhiskItem.createEnergyStorage(stack),
                ModItems.ELECTRIC_WHISK.get());
        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, ctx) -> BatteryBlockItem.createEnergyStorage(stack),
                ModBlocks.SIMPLE_BATTERY_ITEM.get(), ModBlocks.INTERMEDIATE_BATTERY_ITEM.get(),
                ModBlocks.ADVANCE_BATTERY_ITEM.get(), ModBlocks.DIMENSION_BATTERY_ITEM.get());
    }
}
