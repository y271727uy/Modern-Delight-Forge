package com.y271727uy.moderndelight.block;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.biogas.*;
import com.y271727uy.moderndelight.block.crops.BlackPepperCropBlock;
import com.y271727uy.moderndelight.block.crops.ChiliCropBlock;
import com.y271727uy.moderndelight.block.crops.GarlicCropBlock;
import com.y271727uy.moderndelight.block.crops.SoybeanCropBlock;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlock;
import com.y271727uy.moderndelight.block.food.clay_pot.ClayPotFoodBlock;
import com.y271727uy.moderndelight.block.geo.SimpleGeoBlockItem;
import com.y271727uy.moderndelight.block.kitchenware.decor.clay_pot.ClayPotBlock;
import com.y271727uy.moderndelight.block.trawler.TrawlerBlock;
import com.y271727uy.moderndelight.block.trawler.TrawlerBlockItem;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import javax.annotation.Nullable;
import java.util.List;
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
    public static final DeferredHolder<Block, Block> CHILI_CROP = registerBlockWithoutItem("chili_crop",
            () -> new ChiliCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POTATOES)));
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
    public static final DeferredHolder<Block, Block> FISH_AND_CHIPS = registerBlockWithoutItem("fish_and_chips", FishAndChipsBlock::new);
    public static final DeferredHolder<Block, Block> WILD_PEPPER_CROP = registerBlock("wild_pepper_crop", () -> new PlantBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noOcclusion().noCollision()
    ));
    public static final DeferredHolder<Block, Block> WILD_CHILI_CROP = registerBlock("wild_chili_crop", () -> new PlantBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noOcclusion().noCollision()
    ));
    public static final DeferredHolder<Block, Block> SOYBEAN_CROP = registerBlockWithoutItem("soybean_crop",
            () -> new SoybeanCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POTATOES)));
    public static final DeferredHolder<Block, Block> GARLIC_CROP = registerBlockWithoutItem("garlic_crop",
            () -> new GarlicCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POTATOES)));
    public static final DeferredHolder<Block, Block> WILD_GARLIC = registerBlock("wild_garlic", () -> new PlantBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION).noOcclusion().noCollision()
    ));
    public static final DeferredHolder<Block, Block> WILD_SOYBEAN = registerBlock("wild_soybean", () -> new PlantBlock(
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
    public static final DeferredHolder<Block, Block> VINEGAR_FLUID_BLOCK = registerBlockWithoutItem("vinegar_fluid",
            () -> new LiquidBlock(ModFluid.STILL_VINEGAR.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));
    public static final DeferredHolder<Block, Block> ALCOHOL_FLUID_BLOCK = registerBlockWithoutItem("alcohol_fluid",
            () -> new LiquidBlock(ModFluid.STILL_ALCOHOL.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));
    public static final DeferredHolder<Block, Block> SOY_MILK_FLUID_BLOCK = registerBlockWithoutItem("soy_milk_fluid",
            () -> new LiquidBlock(ModFluid.STILL_SOY_MILK.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));
    public static final DeferredHolder<Block, Block> MILK_FLUID_BLOCK = registerBlockWithoutItem("milk_fluid",
            () -> new LiquidBlock(ModFluid.STILL_MILK.get(), com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER))));
    public static final DeferredHolder<Block, Block> INDUSTRIAL_FERMENTER = registerBlockWithoutItem("industrial_fermenter",
            IndustrialFermenterBlock::new);
    public static final DeferredHolder<Block, Block> CLAY_POT = registerBlockWithoutItem("clay_pot", ClayPotBlock::new);

    public static final DeferredHolder<Block, Block> BRITISH_BREAKFAST = registerBlockWithoutItem("british_breakfast", () -> new WoodenPlateFoodBlock(12, 0.8F));
    public static final DeferredHolder<Block, Block> MARSHALA_CHEESE_BALL = registerBlockWithoutItem("marshala_cheese_ball", () -> new ClayPotFoodBlock(10, 1.0F));
    public static final DeferredHolder<Block, Block> CHICKEN_RICE = registerBlockWithoutItem("chicken_rice", () -> new ClayPotFoodBlock(14, 0.6F));
    public static final DeferredHolder<Block, Block> CHILI_FISH = registerBlockWithoutItem("chili_fish", () -> new ClayPotFoodBlock(14, 0.3F));
    public static final DeferredHolder<Block, Block> CRAB_SAUSAGE_VEGETABLE = registerBlockWithoutItem("crab_sausage_vegetable", () -> new ClayPotFoodBlock(13, 0.5F));
    public static final DeferredHolder<Block, Block> CREAM_OF_MUSHROOM_SOUP = registerBlockWithoutItem("cream_mushroom_soup", () -> new ClayPotFoodBlock(12, 0.5F));
    public static final DeferredHolder<Block, Block> FRENCH_ONION_SOUP = registerBlockWithoutItem("french_onion_soup", () -> new ClayPotFoodBlock(12, 0.9F));
    public static final DeferredHolder<Block, Block> PORK_NOODLE = registerBlockWithoutItem("pork_noodle", () -> new ClayPotFoodBlock(14, 0.8F));
    public static final DeferredHolder<Block, Block> PEPPER_BEEF_RICE = registerBlockWithoutItem("pepper_beef_rice", () -> new ClayPotFoodBlock(14, 0.9F));
    public static final DeferredHolder<Block, Block> VEGETABLE_NOODLE = registerBlockWithoutItem("vegetable_noodle", () -> new ClayPotFoodBlock(9, 0.8F));

    public static final DeferredHolder<Block, Block> TRAWLER = registerBlockWithoutItem("trawler", TrawlerBlock::new);

    // Block Items
    public static final DeferredHolder<Item, Item> FISH_AND_CHIPS_ITEM = registerExtraItem("fish_and_chips",
            () -> new PackagedFoodBlockItem(FISH_AND_CHIPS.get(), 20, 0.6F, WOODEN_PLATE.get().asItem()));
    public static final DeferredHolder<Item, Item> CLAY_POT_ITEM = registerExtraItem("clay_pot",
            () -> new BlockItem(CLAY_POT.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16)) {
                @Override
                public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
                    tooltip.accept(Component.translatable(TextUtil.CAN_PLACE).withStyle(ChatFormatting.GRAY));
                    super.appendHoverText(stack, level, display, tooltip, context);
                }
            });
    public static final DeferredHolder<Item, Item> BRITISH_BREAKFAST_ITEM = registerExtraItem("british_breakfast",
            () -> new BritishBreakfastBlockItem(BRITISH_BREAKFAST.get(), 12, 0.8F, WOODEN_PLATE.get().asItem()));
    public static final DeferredHolder<Item, Item> MARSHALA_CHEESE_BALL_ITEM = clayPotFood("marshala_cheese_ball", MARSHALA_CHEESE_BALL, 10, 1.0F);
    public static final DeferredHolder<Item, Item> CHICKEN_RICE_ITEM = clayPotFood("chicken_rice", CHICKEN_RICE, 14, 0.6F);
    public static final DeferredHolder<Item, Item> CHILI_FISH_ITEM = clayPotFood("chili_fish", CHILI_FISH, 14, 0.3F);
    public static final DeferredHolder<Item, Item> CRAB_SAUSAGE_VEGETABLE_ITEM = clayPotFood("crab_sausage_vegetable", CRAB_SAUSAGE_VEGETABLE, 13, 0.8F);
    public static final DeferredHolder<Item, Item> CREAM_OF_MUSHROOM_SOUP_ITEM = clayPotFood("cream_mushroom_soup", CREAM_OF_MUSHROOM_SOUP, 12, 0.5F);
    public static final DeferredHolder<Item, Item> FRENCH_ONION_SOUP_ITEM = clayPotFood("french_onion_soup", FRENCH_ONION_SOUP, 12, 0.9F);
    public static final DeferredHolder<Item, Item> PORK_NOODLE_ITEM = clayPotFood("pork_noodle", PORK_NOODLE, 14, 0.8F);
    public static final DeferredHolder<Item, Item> PEPPER_BEEF_RICE_ITEM = clayPotFood("pepper_beef_rice", PEPPER_BEEF_RICE, 14, 0.9F);
    public static final DeferredHolder<Item, Item> VEGETABLE_NOODLE_ITEM = clayPotFood("vegetable_noodle", VEGETABLE_NOODLE, 9, 0.8F);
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
                            .build())) {
                @Override
                public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
                    tooltip.accept(Component.translatable(TextUtil.CAN_PLACE).withStyle(ChatFormatting.GRAY));
                    super.appendHoverText(stack, level, display, tooltip, context);
                }
            });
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
    public static final DeferredHolder<Item, Item> INDUSTRIAL_FERMENTER_ITEM = registerExtraItem("industrial_fermenter",
            () -> new SimpleGeoBlockItem(INDUSTRIAL_FERMENTER.get(), com.y271727uy.moderndelight.util.RegistryIds.itemProps(), "industrial_fermenter", "idle"));
    public static final DeferredHolder<Item, Item> TRAWLER_ITEM = registerExtraItem("trawler",
            () -> new TrawlerBlockItem(TRAWLER.get()));

    private static DeferredHolder<Item, Item> clayPotFood(String name, DeferredHolder<Block, Block> block, int hunger, float saturation) {
        return registerExtraItem(name, () -> new PackagedFoodBlockItem(block.get(), hunger, saturation, CLAY_POT_ITEM.get()));
    }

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
            com.y271727uy.moderndelight.util.RegistryIds.pushBlockItem(name);
            try {
                return supplier.get();
            } finally {
                com.y271727uy.moderndelight.util.RegistryIds.popItem();
            }
        });
    }

    private static DeferredHolder<Item, Item> registerBlockItem(String name, DeferredHolder<Block, Block> block) {
        return ITEMS.register(name, () -> {
            com.y271727uy.moderndelight.util.RegistryIds.pushBlockItem(name);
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

