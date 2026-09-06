package com.y271727uy.moderndelight.block;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.biogas.*;
import com.y271727uy.moderndelight.block.crops.BlackPepperCropBlock;
import com.y271727uy.moderndelight.block.crops.GarlicCropBlock;
import com.y271727uy.moderndelight.block.food.*;
import com.y271727uy.moderndelight.block.food.fish_and_chips.FishAndChipsBlock;
import com.y271727uy.moderndelight.block.food.pizza.*;
import com.y271727uy.moderndelight.block.kitchenware.*;
import com.y271727uy.moderndelight.block.kitchenware.decor.*;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.BakingTrayBlock;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.*;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.gas_cooking_stove.*;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.*;
import com.y271727uy.moderndelight.block.kitchenware.juice_extractor.*;
import com.y271727uy.moderndelight.block.kitchenware.steaming.*;
import com.y271727uy.moderndelight.block.power.*;
import com.y271727uy.moderndelight.block.power.alternator.*;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.*;
import com.y271727uy.moderndelight.block.power.alternator.wind_power.*;
import com.y271727uy.moderndelight.block.power.batteries.*;
import com.y271727uy.moderndelight.fluid.ModFluid;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, ModernDelightMain.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, ModernDelightMain.MOD_ID);

    public static final DeferredHolder<Block, Block> SILICON_BLOCK = registerBlock("silicon_block",
            () -> new Block(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK))));
    public static final DeferredHolder<Block, Block> MASHED_POTATO_BLOCK = registerBlock("mashed_potato_block",
            () -> new MashedPotatoBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).sound(SoundType.SAND)
                    .mapColor(MapColor.COLOR_YELLOW).speedFactor(0.6f).jumpFactor(0.5f)));
    public static final DeferredHolder<Block, Block> GLASS_BOWL = registerBlockWithoutItem("glass_bowl",
            () -> new GlassBowlBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(0)
                    .mapColor(MapColor.SNOW).noOcclusion()));
    public static final DeferredHolder<Block, Block> BLACK_PEPPER_CROP = registerBlockWithoutItem("black_pepper_crop",
            () -> new BlackPepperCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POTATOES)));
    public static final DeferredHolder<Block, Block> OVEN = registerBlock("oven",
            () -> new OvenBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)
                    .lightLevel(state -> state.getValue(OvenBlock.OVEN_BURNING) ? 15 : 0)));
    public static final DeferredHolder<Block, Block> FREEZER = registerBlock("freezer",
            () -> new FreezerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion()));
    public static final DeferredHolder<Block, Block> WHEAT_DOUGH = registerBlockWithoutItem("wheat_dough",
            () -> new WheatDoughBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REPEATER).sound(SoundType.HONEY_BLOCK)
                    .jumpFactor(0.5f).mapColor(MapColor.SNOW).noOcclusion()));
    public static final DeferredHolder<Block, Block> PIZZA_WIP = registerBlockWithoutItem("pizza_wip", PizzaWIPBlock::new);
    public static final DeferredHolder<Block, Block> RAW_PIZZA = registerBlockWithoutItem("raw_pizza", RawPizzaBlock::new);
    public static final DeferredHolder<Block, Block> PIZZA = registerBlockWithoutItem("pizza", PizzaBlock::new);
    public static final DeferredHolder<Block, Block> BAKING_TRAY = registerBlock("baking_tray", BakingTrayBlock::new);
    public static final DeferredHolder<Block, Block> DEEP_FRYER = registerBlock("deep_fryer", DeepFryerBlock::new);
    public static final DeferredHolder<Block, Block> ADVANCE_FURNACE = registerBlock("advance_furnace", AdvanceFurnaceBlock::new);
    public static final DeferredHolder<Block, Block> CREAM_FLUID_BLOCK = registerBlockWithoutItem("cream_fluid",
            () -> new LiquidBlock(ModFluid.STILL_CREAM.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));
    public static final DeferredHolder<Block, Block> WOODEN_BASIN = registerBlock("wooden_basin",
            WoodenBasinBlock::new);
    public static final DeferredHolder<Block, Block> VEGETABLE_OIL_FLUID_BLOCK = registerBlockWithoutItem("vegetable_oil_fluid",
            () -> new LiquidBlock(ModFluid.STILL_VEGETABLE_OIL.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));
    public static final DeferredHolder<Block, Block> GAS_CANISTER = registerBlockWithoutItem("gas_canister",
            GasCanisterBlock::new);
    public static final DeferredHolder<Block, Block> BIOGAS_DIGESTER_CONTROLLER = registerBlock("biogas_digester_controller",
            BiogasDigesterControllerBlock::new);
    public static final DeferredHolder<Block, Block> BIOGAS_DIGESTER_IO = registerBlock("biogas_digester_io",
            BiogasDigesterIOBlock::new);
    public static final DeferredHolder<Block, Block> BURNING_GAS_COOKING_STOVE = registerBlock("burning_gas_cooking_stove",
            BurningGasCookingStoveBlock::new);
    public static final DeferredHolder<Block, Block> GAS_COOKING_STOVE = registerBlock("gas_cooking_stove",
            GasCookingStoveBlock::new);
    public static final DeferredHolder<Block, Block> DEEP_FRY_BASKET = registerBlockWithoutItem("deep_fry_basket",
            DeepFryBasketBlock::new);
    public static final DeferredHolder<Block, Block> KITCHEN_UTENSIL_HOLDER = registerBlock("kitchen_utensil_holder",
            () -> new KitchenUtensilHolderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(0)
                    .sound(SoundType.STONE).mapColor(MapColor.SNOW).strength(5.0f).noOcclusion()));
    public static final DeferredHolder<Block, Block> CUISINE_TABLE = registerBlock("cuisine_table", CuisineTableBlock::new);
    public static final DeferredHolder<Block, Block> ANDESITE_CABINET = registerBlock("andesite_cabinet", CabinetBlock::new);
    public static final DeferredHolder<Block, Block> DIORITE_CABINET = registerBlock("diorite_cabinet", CabinetBlock::new);
    public static final DeferredHolder<Block, Block> GRANITE_CABINET = registerBlock("granite_cabinet", CabinetBlock::new);
    public static final DeferredHolder<Block, Block> DEEPSLATE_CABINET = registerBlock("deepslate_cabinet", () -> new CabinetBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).noOcclusion()
    ));
    public static final DeferredHolder<Block, Block> BLACKSTONE_CABINET = registerBlock("blackstone_cabinet", () -> new CabinetBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.BLACKSTONE).noOcclusion()
    ));
    public static final DeferredHolder<Block, Block> BASALT_CABINET = registerBlock("basalt_cabinet", () -> new CabinetBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.BASALT).noOcclusion()
    ));
    public static final DeferredHolder<Block, Block> OBSIDIAN_CABINET = registerBlock("obsidian_cabinet", () -> new CabinetBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).noOcclusion()
    ));
    public static final DeferredHolder<Block, Block> PHOTOVOLTAIC_GENERATOR = registerBlock("photovoltaic_generator", PhotovoltaicGeneratorBlock::new);
    public static final DeferredHolder<Block, Block> AC_DC_CONVERTER = registerBlock("ac_dc_converter", ACDCConverterBlock::new);
    public static final DeferredHolder<Block, Block> FAN_BLADE = registerBlockWithoutItem("fan_blade", FanBladeBlock::new);
    public static final DeferredHolder<Block, Block> WIND_TURBINE_CONTROLLER = registerBlock("wind_turbine_controller", WindTurbineControllerBlock::new);
    public static final DeferredHolder<Block, Block> SIMPLE_BATTERY = registerBlockWithoutItem("simple_battery", () -> new SimpleBatteryBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
    public static final DeferredHolder<Block, Block> INTERMEDIATE_BATTERY = registerBlockWithoutItem("intermediate_battery", () -> new IntermediateBatteryBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
    public static final DeferredHolder<Block, Block> ADVANCE_BATTERY = registerBlockWithoutItem("advance_battery", () -> new AdvanceBatteryBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)));
    public static final DeferredHolder<Block, Block> DIMENSION_BATTERY = registerBlockWithoutItem("dimension_battery", () -> new DimensionBatteryBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).lightLevel(state -> 8)));
    public static final DeferredHolder<Block, Block> STERLING_ENGINE = registerBlockWithoutItem("sterling_engine", SterlingEngineBlock::new);
    public static final DeferredHolder<Block, Block> FARADAY_GENERATOR = registerBlock("faraday_generator", FaradayGeneratorBlock::new);
    public static final DeferredHolder<Block, Block> TESLA_COIL = registerBlock("tesla_coil", TeslaCoilBlock::new);
    public static final DeferredHolder<Block, Block> ELECTRICIANS_DESK = registerBlock("electricians_desk", ElectriciansDeskBlock::new);
    public static final DeferredHolder<Block, Block> BOXED_CHERRIES = registerBlock("boxed_cherries", BoxedCherriesBlock::new);
    public static final DeferredHolder<Block, Block> BAMBOO_GRATE = registerBlock("bamboo_grate", BambooGrateBlock::new);
    public static final DeferredHolder<Block, Block> BAMBOO_COVER = registerBlock("bamboo_cover", BambooCoverBlock::new);
    public static final DeferredHolder<Block, Block> ELECTRIC_STEAMER = registerBlock("electric_steamer", ElectricSteamerBlock::new);
    public static final DeferredHolder<Block, Block> ICE_CREAM_MAKER = registerBlockWithoutItem("ice_cream_maker", IceCreamMakerBlock::new);
    public static final DeferredHolder<Block, Block> CARAMEL_PUDDING = registerBlockWithoutItem("caramel_pudding", CaramelPuddingBlock::new);
    public static final DeferredHolder<Block, Block> FISH_AND_CHIPS = registerBlockWithoutItem("fish_and_chips", FishAndChipsBlock::new);
    public static final DeferredHolder<Block, Block> WILD_PEPPER_CROP = registerBlock("wild_pepper_crop", () -> new PlantBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noOcclusion().noCollision()
    ));
    public static final DeferredHolder<Block, Block> GARLIC_CROP = registerBlockWithoutItem("garlic_crop",
            () -> new GarlicCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POTATOES)));
    public static final DeferredHolder<Block, Block> WILD_GARLIC = registerBlock("wild_garlic", () -> new PlantBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noOcclusion().noCollision()
    ));
    public static final DeferredHolder<Block, Block> CHARGING_POST = registerBlock("charging_post", ChargingPostBlock::new);
    public static final DeferredHolder<Block, Block> JUICE_EXTRACTOR = registerBlockWithoutItem("juice_extractor",
            () -> new JuiceExtractorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion()));
    public static final DeferredHolder<Block, Block> GLASS_CUP = registerBlockWithoutItem("glass_cup", GlassCupBlock::new);
    public static final DeferredHolder<Block, Block> CHERRY_MILK_TEA = registerBlockWithoutItem("cherry_milk_tea",
            () -> new GlassCupOfTeaBlock(5,0.3f,
                    new MobEffectInstance(MobEffects.STRENGTH,10 * 20,0),
                    new MobEffectInstance(MobEffects.HASTE,60 * 20,0)));
    public static final DeferredHolder<Block, Block> ROSE_ICE_TEA = registerBlockWithoutItem("rose_ice_tea",
            () -> new GlassCupOfTeaBlock(5,0.3f,
                    new MobEffectInstance(MobEffects.RESISTANCE,20 * 20,0),
                    new MobEffectInstance(MobEffects.SPEED,60 * 20,0)));
    public static final DeferredHolder<Block, Block> LIQUEFIED_BIOGAS_FLUID_BLOCK = registerBlockWithoutItem("liquefied_biogas_fluid",
            () -> new LiquidBlock(ModFluid.STILL_LIQUEFIED_BIOGAS.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));
    public static final DeferredHolder<Block, Block> WOODEN_PLATE = registerBlock("wooden_plate",
            WoodenPlateBlock::new);
    public static final DeferredHolder<Block, Block> STEAMED_PUMPKIN = registerBlockWithoutItem("steamed_pumpkin",
            SteamedPumpkinBlock::new);
    public static final DeferredHolder<Block, Block> SWEENTENED_WATER_FLUID_BLOCK = registerBlockWithoutItem("sweetened_water_fluid",
            () -> new LiquidBlock(ModFluid.STILL_SWEETENED_WATER.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));

    // Block Items
    public static final DeferredHolder<Item, Item> FISH_AND_CHIPS_ITEM = registerExtraItem("fish_and_chips",
            () -> new BlockItem(FISH_AND_CHIPS.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16).food(
                    new FoodProperties.Builder().nutrition(20).saturationModifier(0.6f).build()
            )){
                public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
                    if (user instanceof Player player){
                        if (stack.getCount() == 1){
                            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(WOODEN_PLATE.get()));
                        } else {
                            player.getInventory().add(new ItemStack(WOODEN_PLATE.get()));
                            stack.shrink(1);
                        }
                    }
                    return super.finishUsingItem(stack, world, user);
                }
            });
    public static final DeferredHolder<Item, Item> ICE_CREAM_MAKER_ITEM = registerExtraItem("ice_cream_maker",
            () -> new IceCreamMakerBlockItem(ICE_CREAM_MAKER.get()));
    public static final DeferredHolder<Item, Item> STERLING_ENGINE_ITEM = registerExtraItem("sterling_engine",
            () -> new SterlingEngineBlockItem(STERLING_ENGINE.get()));
    public static final DeferredHolder<Item, Item> FAN_BLADE_ITEM = registerExtraItem("fan_blade",
            () -> new BlockItem(FAN_BLADE.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16)));
    public static final DeferredHolder<Item, Item> SIMPLE_BATTERY_ITEM = registerExtraItem("simple_battery",
            () -> new BatteryBlockItem((AbstractBatteryBlock) SIMPLE_BATTERY.get()));
    public static final DeferredHolder<Item, Item> INTERMEDIATE_BATTERY_ITEM = registerExtraItem("intermediate_battery",
            () -> new BatteryBlockItem((AbstractBatteryBlock) INTERMEDIATE_BATTERY.get()));
    public static final DeferredHolder<Item, Item> ADVANCE_BATTERY_ITEM = registerExtraItem("advance_battery",
            () -> new BatteryBlockItem((AbstractBatteryBlock) ADVANCE_BATTERY.get()));
    public static final DeferredHolder<Item, Item> DIMENSION_BATTERY_ITEM = registerExtraItem("dimension_battery",
            () -> new BatteryBlockItem((AbstractBatteryBlock) DIMENSION_BATTERY.get()));
    public static final DeferredHolder<Item, Item> DEEP_FRY_BASKET_ITEM = registerExtraItem("deep_fry_basket",
            () -> new BlockItem(DEEP_FRY_BASKET.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(1)));
    public static final DeferredHolder<Item, Item> GAS_CANISTER_ITEM = registerExtraItem("gas_canister",
            () -> new GasCanisterBlockItem(GAS_CANISTER.get()));
    public static final DeferredHolder<Item, Item> PIZZA_ITEM = registerExtraItem("pizza",
            () -> new BlockItem(PIZZA.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(1)));
    public static final DeferredHolder<Item, Item> RAW_PIZZA_ITEM = registerExtraItem("raw_pizza",
            () -> new BlockItem(RAW_PIZZA.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps()
                    .food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.1f)
                            .build()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> PIZZA_WIP_ITEM = registerExtraItem("pizza_wip",
            () -> new BlockItem(PIZZA_WIP.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps()
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.1f)
                            .build()).stacksTo(1)));
    public static final DeferredHolder<Item, Item> WHEAT_DOUGH_ITEM = registerExtraItem("wheat_dough",
            () -> new BlockItem(WHEAT_DOUGH.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps()
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1f)
                            .build())));
    public static final DeferredHolder<Item, Item> JUICE_EXTRACTOR_ITEM = registerExtraItem("juice_extractor",
            () -> new JuiceExtractorBlockItem(JUICE_EXTRACTOR.get()));
    public static final DeferredHolder<Item, Item> CHERRY_MILK_TEA_ITEM = registerExtraItem("cherry_milk_tea",
            () -> new GlassCupOfTeaBlockItem(CHERRY_MILK_TEA.get()));
    public static final DeferredHolder<Item, Item> ROSE_ICE_TEA_TEA_ITEM = registerExtraItem("rose_ice_tea",
            () -> new GlassCupOfTeaBlockItem(ROSE_ICE_TEA.get()));
    public static final DeferredHolder<Item, Item> STEAMED_PUMPKIN_ITEM = registerExtraItem("steamed_pumpkin",
            () -> new BlockItem(STEAMED_PUMPKIN.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16).craftRemainder(WOODEN_PLATE.get().asItem())));
    public static final DeferredHolder<Item, Item> GLASS_BOWL_ITEM = registerExtraItem("glass_bowl",
            () -> new BlockItem(GLASS_BOWL.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(1)));
    public static final DeferredHolder<Item, Item> GLASS_CUP_ITEM = registerExtraItem("glass_cup",
            () -> new BlockItem(GLASS_CUP.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16)));

    private static DeferredHolder<Block, Block> registerBlockWithoutItem(String name, Supplier<? extends Block> block) {
        return BLOCKS.register(name, () -> {
            com.y271727uy.moderndelight.util.RegistryIds.pushBlock(name);
            try {
                return block.get();
            } finally {
                com.y271727uy.moderndelight.util.RegistryIds.popBlock();
            }
        });
    }

    private static DeferredHolder<Block, Block> registerBlock(String name, Supplier<? extends Block> block) {
        DeferredHolder<Block, Block> toReturn = registerBlockWithoutItem(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static DeferredHolder<Item, Item> registerExtraItem(String name, Supplier<? extends Item> supplier) {
        return ITEMS.register(name, () -> {
            com.y271727uy.moderndelight.util.RegistryIds.pushItem(name);
            try {
                return supplier.get();
            } finally {
                com.y271727uy.moderndelight.util.RegistryIds.popItem();
            }
        });
    }

    private static DeferredHolder<Item, Item> registerBlockItem(String name, DeferredHolder<Block, Block> block) {
        return ITEMS.register(name, () -> {
            com.y271727uy.moderndelight.util.RegistryIds.pushItem(name);
            try {
                return new BlockItem(block.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps());
            } finally {
                com.y271727uy.moderndelight.util.RegistryIds.popItem();
            }
        });
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        ITEMS.register(eventBus);
    }
}

