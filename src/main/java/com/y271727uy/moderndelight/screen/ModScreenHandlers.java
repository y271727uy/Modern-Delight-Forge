package com.y271727uy.moderndelight.screen;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.screen.custom.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.item.ItemStack;

public class ModScreenHandlers {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, ModernDelightMain.MOD_ID);
    
    public static class PlaceholderMenu extends AbstractContainerMenu {
        protected PlaceholderMenu(int syncId) {
            super(null, syncId);
        }

        public boolean stillValid(Player player) {
            return true;
        }

        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }
    }

    public static final DeferredHolder<MenuType<?>, MenuType<OvenScreenHandler>> OVEN_SCREEN_HANDLER =
            MENU_TYPES.register("oven_screen", () -> IMenuTypeExtension.create(OvenScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FreezerScreenHandler>> FREEZER_SCREEN_HANDLER =
            MENU_TYPES.register("freezing_screen", () -> IMenuTypeExtension.create(FreezerScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<AdvanceFurnaceScreenHandler>> ADVANCE_FURNACE_SCREEN_HANDLER =
            MENU_TYPES.register("advance_furnace_screen", () -> IMenuTypeExtension.create(AdvanceFurnaceScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<WoodenBasinScreenHandler>> WOODEN_BASIN_SCREEN_HANDLER =
            MENU_TYPES.register("wooden_basin_screen", () -> IMenuTypeExtension.create(WoodenBasinScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<GasCanisterScreenHandler>> GAS_CANISTER_SCREEN_HANDLER =
            MENU_TYPES.register("gas_canister_screen", () -> IMenuTypeExtension.create(GasCanisterScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BiogasDigesterControllerScreenHandler>> BIOGAS_DIGESTER_CONTROLLER_SCREEN_HANDLER =
            MENU_TYPES.register("biogas_digester_controller_screen", () -> IMenuTypeExtension.create(BiogasDigesterControllerScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BiogasDigesterIOScreenHandler>> BIOGAS_DIGESTER_IO_SCREEN_HANDLER =
            MENU_TYPES.register("biogas_digester_io_screen", () -> IMenuTypeExtension.create(BiogasDigesterIOScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<DeepFryerScreenHandler>> DEEP_FRYER_SCREEN_HANDLER =
            MENU_TYPES.register("deep_fryer_screen", () -> IMenuTypeExtension.create(DeepFryerScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<CuisineTableScreenHandler>> CUISINE_TABLE_SCREEN_HANDLER =
            MENU_TYPES.register("cuisine_table_screen", () -> IMenuTypeExtension.create(CuisineTableScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<CabinetScreenHandler>> CABINET_SCREEN_HANDLER =
            MENU_TYPES.register("cabinet_screen", () -> IMenuTypeExtension.create(CabinetScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<PhotovoltaicGeneratorScreenHandler>> PHOTOVOLTAIC_GENERATOR_SCREEN_HANDLER =
            MENU_TYPES.register("photovoltaic_generator_screen", () -> IMenuTypeExtension.create(PhotovoltaicGeneratorScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ACDCConverterScreenHandler>> ACDC_CONVERTER_SCREEN_HANDLER =
            MENU_TYPES.register("gas_pump_screen", () -> IMenuTypeExtension.create(ACDCConverterScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<WindTurbineControllerScreenHandler>> WIND_TURBINE_CONTROLLER_SCREEN_HANDLER =
            MENU_TYPES.register("wind_turbine_controller_screen", () -> IMenuTypeExtension.create(WindTurbineControllerScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FaradayGeneratorScreenHandler>> FARADAY_GENERATOR_SCREEN_HANDLER =
            MENU_TYPES.register("faraday_generator_screen", () -> IMenuTypeExtension.create(FaradayGeneratorScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<TeslaCoilScreenHandler>> TESLA_COIL_SCREEN_HANDLER =
            MENU_TYPES.register("tesla_coil_screen", () -> IMenuTypeExtension.create(TeslaCoilScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ElectriciansDeskScreenHandler>> ELECTRICIANS_DESK_SCREEN_HANDLER =
            MENU_TYPES.register("electric_desk_screen", () -> IMenuTypeExtension.create(ElectriciansDeskScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BambooSteamerScreenHandler>> BAMBOO_STEAMER_SCREEN_HANDLER =
            MENU_TYPES.register("bamboo_steamer_screen", () -> IMenuTypeExtension.create(BambooSteamerScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ElectricSteamerScreenHandler>> ELECTRIC_STEAMER_SCREEN_HANDLER =
            MENU_TYPES.register("electric_steamer_screen", () -> IMenuTypeExtension.create(ElectricSteamerScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<IceCreamMakerScreenHandler>> ICE_CREAM_MAKER_SCREEN_HANDLER =
            MENU_TYPES.register("ice_cream_maker_screen", () -> IMenuTypeExtension.create(IceCreamMakerScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ChargingPostScreenHandler>> CHARGING_POST_SCREEN_HANDLER =
            MENU_TYPES.register("charging_post_screen", () -> IMenuTypeExtension.create(ChargingPostScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<IndustrialFermenterScreenHandler>> INDUSTRIAL_FERMENTER_SCREEN_HANDLER =
            MENU_TYPES.register("industrial_fermenter_screen", () -> IMenuTypeExtension.create(IndustrialFermenterScreenHandler::new));
    public static final DeferredHolder<MenuType<?>, MenuType<TrawlerScreenHandler>> TRAWLER_SCREEN_HANDLER =
            MENU_TYPES.register("trawler_screen", () -> IMenuTypeExtension.create(TrawlerScreenHandler::new));

    public static void registerScreenHandlers(){
        ModernDelightMain.LOGGER.info("Registering Screen Handlers for " + ModernDelightMain.MOD_ID);
        MENU_TYPES.register(ModernDelightMain.EVENT_BUS);
    }
}
