package com.y271727uy.moderndelight.util.energy;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlockEntity;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.WoodenBasinBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.ElectricSteamerBlockEntity;
import com.y271727uy.moderndelight.block.power.ChargingPostBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.ACDCConverterBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlockEntity;
import com.y271727uy.moderndelight.block.power.batteries.BatteryBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

/** NeoForge 26.1 replacement for the Forge {@code getCapability} overrides of the 1.20.1 version. */
@EventBusSubscriber(modid = ModernDelightMain.MOD_ID)
public final class ModCapabilities {
    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        // Item handlers: every container block entity, sided where it is a WorldlyContainer.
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
        registerItemHandler(event, ModBlockEntities.BIOGAS_DIGESTER_IO_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.ELECTRICIANS_DESK_BLOCK_ENTITY.get());
        registerItemHandler(event, ModBlockEntities.TRAWLER_BLOCK_ENTITY.get());

        // Fluid handlers (exposed in mB, stored in droplets).
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.GAS_CANISTER_BLOCK_ENTITY.get(),
                (be, side) -> be.fluidStorage);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.INDUSTRIAL_FERMENTER_BLOCK_ENTITY.get(),
                (be, side) -> be.fluidStorage);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.DEEP_FRYER_BLOCK_ENTITY.get(),
                (be, side) -> be.fluidStorage);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.WOODEN_BASIN_BLOCK_ENTITY.get(),
                (be, side) -> be.fluidStorage);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.ELECTRIC_STEAMER_BLOCK_ENTITY.get(),
                (be, side) -> be.fluidStorage);

        // Energy (FE)
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.BATTERY_BLOCK_ENTITY.get(),
                (be, side) -> be.energyStorage.handler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.CHARGING_POST_BLOCK_ENTITY.get(),
                (be, side) -> be.energyStorage.handler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PHOTOVOLTAIC_GENERATOR_BLOCK_ENTITY.get(),
                (be, side) -> be.energyStorage.handler());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.AC_DC_CONVERTER_BLOCK_ENTITY.get(),
                (be, side) -> be.energyStorage.handler());
    }

    private static <T extends BlockEntity> void registerItemHandler(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, type, (be, side) -> {
            if (be instanceof WorldlyContainer worldly && side != null) {
                return new WorldlyContainerWrapper(worldly, side);
            }
            if (be instanceof Container container) {
                return VanillaContainerWrapper.of(container);
            }
            return null;
        });
    }
}
