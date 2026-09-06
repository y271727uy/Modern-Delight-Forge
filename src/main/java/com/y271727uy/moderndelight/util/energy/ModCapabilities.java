package com.y271727uy.moderndelight.util.energy;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.item.ModItems;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModCapabilities {
    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        registerItemHandler(event, ModBlockEntities.OVEN_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.FREEZER_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.ADVANCE_FURNACE_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.JUICE_EXTRACTOR_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.WOODEN_BASIN_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.DEEP_FRYER_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.CUISINE_TABLE_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.CABINET_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.ELECTRIC_STEAMER_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.BAMBOO_GRATE_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.ICE_CREAM_MAKER_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.GAS_CANISTER_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.BIOGAS_DIGESTER_CONTROLLER_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.BIOGAS_DIGESTER_IO_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.ELECTRICIANS_DESK_BLOCK_ENTITY.get());

        registerEnergy(event, ModBlockEntities.BATTERY_BLOCK_ENTITY.get());
        registerEnergy(event, ModBlockEntities.CHARGING_POST_BLOCK_ENTITY.get());
        registerEnergy(event, ModBlockEntities.TESLA_COIL_BLOCK_ENTITY.get());
        registerEnergy(event, ModBlockEntities.PHOTOVOLTAIC_GENERATOR_BLOCK_ENTITY.get());
        registerEnergy(event, ModBlockEntities.AC_DC_CONVERTER_BLOCK_ENTITY.get());
        registerEnergy(event, ModBlockEntities.WIND_TURBINE_CONTROLLER_BLOCK_ENTITY.get());
        registerEnergy(event, ModBlockEntities.FARADAY_GENERATOR_BLOCK_ENTITY.get());

        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, ctx) -> null, ModItems.ELECTRIC_WHISK.get());
    }

    private static <T extends BlockEntity> void registerItemHandler(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> null);
    }

    private static <T extends BlockEntity> void registerEnergy(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (be, side) -> null);
    }
}
