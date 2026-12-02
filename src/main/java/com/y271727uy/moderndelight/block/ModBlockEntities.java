package com.y271727uy.moderndelight.block;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.biogas.BiogasDigesterControllerBlockEntity;
import com.y271727uy.moderndelight.block.biogas.BiogasDigesterIOBlockEntity;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlockEntity;
import com.y271727uy.moderndelight.block.food.fish_and_chips.FishAndChipsBlockEntity;
import com.y271727uy.moderndelight.block.food.pizza.PizzaBlockEntity;
import com.y271727uy.moderndelight.block.food.pizza.PizzaWIPBlockEntity;
import com.y271727uy.moderndelight.block.food.pizza.RawPizzaBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.*;
import com.y271727uy.moderndelight.block.kitchenware.decor.CabinetBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.decor.KitchenUtensilHolderBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.decor.WoodenPlateBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.BakingTrayBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryBasketBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.WoodenBasinBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.gas_cooking_stove.BurningGasCookingStoveBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.juice_extractor.JuiceExtractorBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.BambooGrateBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.ElectricSteamerBlockEntity;
import com.y271727uy.moderndelight.block.power.ChargingPostBlockEntity;
import com.y271727uy.moderndelight.block.power.ElectriciansDeskBlockEntity;
import com.y271727uy.moderndelight.block.power.TeslaCoilBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.ACDCConverterBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.FaradayGeneratorBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.SterlingEngineBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.wind_power.FanBladeBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.wind_power.WindTurbineControllerBlockEntity;
import com.y271727uy.moderndelight.block.power.batteries.BatteryBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.block.geo.StaticGeoBlockEntity;
import com.y271727uy.moderndelight.block.trawler.TrawlerBlockEntity;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ModernDelightMain.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OvenBlockEntity>> OVEN_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("oven_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(OvenBlockEntity::new, ModBlocks.OVEN.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GlassBowlBlockEntity>> GLASS_BOWL_ENTITY =
            BLOCK_ENTITIES.register("glass_bowl_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(GlassBowlBlockEntity::new, ModBlocks.GLASS_BOWL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FreezerBlockEntity>> FREEZER_ENTITY =
            BLOCK_ENTITIES.register("freezer_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(FreezerBlockEntity::new, ModBlocks.FREEZER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PizzaWIPBlockEntity>> PIZZA_WIP_ENTITY =
            BLOCK_ENTITIES.register("pizza_wip_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(PizzaWIPBlockEntity::new, ModBlocks.PIZZA_WIP.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BakingTrayBlockEntity>> BAKING_TRAY_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("baking_tray_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(BakingTrayBlockEntity::new, ModBlocks.BAKING_TRAY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvanceFurnaceBlockEntity>> ADVANCE_FURNACE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("advance_furnace_block_entity", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(AdvanceFurnaceBlockEntity::new, ModBlocks.ADVANCE_FURNACE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenBasinBlockEntity>> WOODEN_BASIN_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("wooden_basin_block_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(WoodenBasinBlockEntity::new, ModBlocks.WOODEN_BASIN.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasCanisterBlockEntity>> GAS_CANISTER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("gas_canister_block_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(GasCanisterBlockEntity::new, ModBlocks.GAS_CANISTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BiogasDigesterControllerBlockEntity>> BIOGAS_DIGESTER_CONTROLLER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("biogas_digester_controller_block_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(BiogasDigesterControllerBlockEntity::new, ModBlocks.BIOGAS_DIGESTER_CONTROLLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BiogasDigesterIOBlockEntity>> BIOGAS_DIGESTER_IO_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("biogas_digester_io_block_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(BiogasDigesterIOBlockEntity::new, ModBlocks.BIOGAS_DIGESTER_IO.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BurningGasCookingStoveBlockEntity>> BURNING_GAS_COOKING_STOVE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("gas_cooking_stove_block_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(BurningGasCookingStoveBlockEntity::new, ModBlocks.BURNING_GAS_COOKING_STOVE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeepFryerBlockEntity>> DEEP_FRYER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("deep_fryer_block_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(DeepFryerBlockEntity::new, ModBlocks.DEEP_FRYER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KitchenUtensilHolderBlockEntity>> KITCHEN_UTENSIL_HOLDER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("kitchen_utensil_holder_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(KitchenUtensilHolderBlockEntity::new, ModBlocks.KITCHEN_UTENSIL_HOLDER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CuisineTableBlockEntity>> CUISINE_TABLE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("cuisine_table_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(CuisineTableBlockEntity::new, ModBlocks.CUISINE_TABLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RawPizzaBlockEntity>> RAW_PIZZA_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("raw_pizza_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(RawPizzaBlockEntity::new, ModBlocks.RAW_PIZZA.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PizzaBlockEntity>> PIZZA_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("pizza_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(PizzaBlockEntity::new, ModBlocks.PIZZA.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CabinetBlockEntity>> CABINET_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("cabinet_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(CabinetBlockEntity::new, ModBlocks.ANDESITE_CABINET.get(),
                            ModBlocks.BLACKSTONE_CABINET.get(), ModBlocks.BASALT_CABINET.get(), ModBlocks.DEEPSLATE_CABINET.get(),
                            ModBlocks.DIORITE_CABINET.get(), ModBlocks.GRANITE_CABINET.get(), ModBlocks.OBSIDIAN_CABINET.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PhotovoltaicGeneratorBlockEntity>> PHOTOVOLTAIC_GENERATOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("photovoltaic_generator_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(PhotovoltaicGeneratorBlockEntity::new, ModBlocks.PHOTOVOLTAIC_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ACDCConverterBlockEntity>> AC_DC_CONVERTER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("ac_dc_converter_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(ACDCConverterBlockEntity::new, ModBlocks.AC_DC_CONVERTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FanBladeBlockEntity>> FAN_BLADE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("fan_blade_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(FanBladeBlockEntity::new, ModBlocks.FAN_BLADE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindTurbineControllerBlockEntity>> WIND_TURBINE_CONTROLLER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("wind_turbine_controller_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(WindTurbineControllerBlockEntity::new, ModBlocks.WIND_TURBINE_CONTROLLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryBlockEntity>> BATTERY_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("battery_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(BatteryBlockEntity::new, ModBlocks.SIMPLE_BATTERY.get(),
                            ModBlocks.INTERMEDIATE_BATTERY.get(),
                            ModBlocks.ADVANCE_BATTERY.get(),
                            ModBlocks.DIMENSION_BATTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SterlingEngineBlockEntity>> STERLING_ENGINE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("sterling_engine_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(SterlingEngineBlockEntity::new, ModBlocks.STERLING_ENGINE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FaradayGeneratorBlockEntity>> FARADAY_GENERATOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("faraday_generator_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(FaradayGeneratorBlockEntity::new, ModBlocks.FARADAY_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeslaCoilBlockEntity>> TESLA_COIL_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("tesla_coil_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(TeslaCoilBlockEntity::new, ModBlocks.TESLA_COIL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectriciansDeskBlockEntity>> ELECTRICIANS_DESK_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("electricians_desk_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(ElectriciansDeskBlockEntity::new, ModBlocks.ELECTRICIANS_DESK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BambooGrateBlockEntity>> BAMBOO_GRATE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("bamboo_grate_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(BambooGrateBlockEntity::new, ModBlocks.BAMBOO_GRATE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricSteamerBlockEntity>> ELECTRIC_STEAMER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("electric_steamer_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(ElectricSteamerBlockEntity::new, ModBlocks.ELECTRIC_STEAMER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IceCreamMakerBlockEntity>> ICE_CREAM_MAKER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("ice_cream_maker_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(IceCreamMakerBlockEntity::new, ModBlocks.ICE_CREAM_MAKER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishAndChipsBlockEntity>> FISH_AND_CHIPS_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("fish_and_chips_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(FishAndChipsBlockEntity::new, ModBlocks.FISH_AND_CHIPS.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChargingPostBlockEntity>> CHARGING_POST_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("charging_post_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(ChargingPostBlockEntity::new, ModBlocks.CHARGING_POST.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<JuiceExtractorBlockEntity>> JUICE_EXTRACTOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("juice_extractor_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(JuiceExtractorBlockEntity::new, ModBlocks.JUICE_EXTRACTOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeepFryBasketBlockEntity>> DEEP_FRY_BASKET_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("deep_fry_basket_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(DeepFryBasketBlockEntity::new, ModBlocks.DEEP_FRY_BASKET.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenPlateBlockEntity>> WOODEN_PLATE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("wooden_plate_be", () ->
                    net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(WoodenPlateBlockEntity::new, ModBlocks.WOODEN_PLATE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialFermenterBlockEntity>> INDUSTRIAL_FERMENTER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("industrial_fermenter_be", () ->
                    BlockEntityType.Builder.of(IndustrialFermenterBlockEntity::new,
                            ModBlocks.INDUSTRIAL_FERMENTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrawlerBlockEntity>> TRAWLER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("trawler_be", () ->
                    BlockEntityType.Builder.of(TrawlerBlockEntity::new,
                            ModBlocks.TRAWLER.get()).build(null));

    /** One unanimated GeckoLib block entity type shared by the clay pot and every display-only dish. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StaticGeoBlockEntity>> FOOD_DISPLAY_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("food_display_be", () ->
                    BlockEntityType.Builder.of(StaticGeoBlockEntity::new,
                            ModBlocks.CLAY_POT.get(), ModBlocks.BRITISH_BREAKFAST.get(),
                            ModBlocks.MARSHALA_CHEESE_BALL.get(), ModBlocks.CHICKEN_RICE.get(), ModBlocks.CHILI_FISH.get(),
                            ModBlocks.CRAB_SAUSAGE_VEGETABLE.get(), ModBlocks.CREAM_OF_MUSHROOM_SOUP.get(),
                            ModBlocks.FRENCH_ONION_SOUP.get(), ModBlocks.PORK_NOODLE.get(), ModBlocks.PEPPER_BEEF_RICE.get(),
                            ModBlocks.VEGETABLE_NOODLE.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}

