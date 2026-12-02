package com.y271727uy.moderndelight;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.food.fish_and_chips.FishAndChipsBlockEntityRender;
import com.y271727uy.moderndelight.block.geo.SimpleGeoBlockEntityRenderer;
import com.y271727uy.moderndelight.block.geo.StaticGeoBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.GlassBowlBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.decor.KitchenUtensilHolderBlockEntityRender;
import com.y271727uy.moderndelight.block.kitchenware.decor.WoodenPlateBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.BakingTrayBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryBasketBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryerBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.FreezerBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.WoodenBasinBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlockEntityRender;
import com.y271727uy.moderndelight.block.kitchenware.juice_extractor.JuiceExtractorBlockEntityRender;
import com.y271727uy.moderndelight.block.kitchenware.steaming.BambooGrateBlockEntityRenderer;
import com.y271727uy.moderndelight.block.kitchenware.steaming.ElectricSteamerBlockEntityRenderer;
import com.y271727uy.moderndelight.block.power.ChargingPostBlockEntityRenderer;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.SterlingEngineBlockEntityRender;
import com.y271727uy.moderndelight.block.power.alternator.wind_power.FanBladeBlockEntityRender;
import com.y271727uy.moderndelight.entity.ModEntities;
import com.y271727uy.moderndelight.fluid.ModFluid;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.networking.NetworkHandler;
import com.y271727uy.moderndelight.screen.ModScreenHandlers;
import com.y271727uy.moderndelight.screen.custom.*;
import com.y271727uy.moderndelight.util.enums.SpecialIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import com.y271727uy.moderndelight.item.tools.FermentationTankItem;
import com.y271727uy.moderndelight.tag.TagKeys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
@SuppressWarnings("unused")
public class ModernDelightClient {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            NetworkHandler.registerS2CPacket();
            registerModelPredicateProviders();
            registerRenderLayers();
        });
    }

    @SubscribeEvent
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModScreenHandlers.OVEN_SCREEN_HANDLER.get(), OvenScreen::new);
        event.register(ModScreenHandlers.FREEZER_SCREEN_HANDLER.get(), FreezerScreen::new);
        event.register(ModScreenHandlers.ADVANCE_FURNACE_SCREEN_HANDLER.get(), AdvanceFurnaceScreen::new);
        event.register(ModScreenHandlers.WOODEN_BASIN_SCREEN_HANDLER.get(), WoodenBasinScreen::new);
        event.register(ModScreenHandlers.GAS_CANISTER_SCREEN_HANDLER.get(), GasCanisterScreen::new);
        event.register(ModScreenHandlers.BIOGAS_DIGESTER_CONTROLLER_SCREEN_HANDLER.get(), BiogasDigesterControllerScreen::new);
        event.register(ModScreenHandlers.BIOGAS_DIGESTER_IO_SCREEN_HANDLER.get(), BiogasDigesterIOScreen::new);
        event.register(ModScreenHandlers.DEEP_FRYER_SCREEN_HANDLER.get(), DeepFryerScreen::new);
        event.register(ModScreenHandlers.CUISINE_TABLE_SCREEN_HANDLER.get(), CuisineTableScreen::new);
        event.register(ModScreenHandlers.CABINET_SCREEN_HANDLER.get(), CabinetScreen::new);
        event.register(ModScreenHandlers.PHOTOVOLTAIC_GENERATOR_SCREEN_HANDLER.get(), PhotovoltaicGeneratorScreen::new);
        event.register(ModScreenHandlers.ACDC_CONVERTER_SCREEN_HANDLER.get(), ACDCConverterScreen::new);
        event.register(ModScreenHandlers.WIND_TURBINE_CONTROLLER_SCREEN_HANDLER.get(), WindTurbineControllerScreen::new);
        event.register(ModScreenHandlers.FARADAY_GENERATOR_SCREEN_HANDLER.get(), FaradayGeneratorScreen::new);
        event.register(ModScreenHandlers.TESLA_COIL_SCREEN_HANDLER.get(), TeslaCoilScreen::new);
        event.register(ModScreenHandlers.ELECTRICIANS_DESK_SCREEN_HANDLER.get(), ElectriciansDeskScreen::new);
        event.register(ModScreenHandlers.BAMBOO_STEAMER_SCREEN_HANDLER.get(), BambooSteamerScreen::new);
        event.register(ModScreenHandlers.ELECTRIC_STEAMER_SCREEN_HANDLER.get(), ElectricSteamerScreen::new);
        event.register(ModScreenHandlers.ICE_CREAM_MAKER_SCREEN_HANDLER.get(), IceCreamMakerScreen::new);
        event.register(ModScreenHandlers.CHARGING_POST_SCREEN_HANDLER.get(), ChargingPostScreen::new);
        event.register(ModScreenHandlers.INDUSTRIAL_FERMENTER_SCREEN_HANDLER.get(), IndustrialFermenterScreen::new);
        event.register(ModScreenHandlers.TRAWLER_SCREEN_HANDLER.get(), TrawlerScreen::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        for (com.y271727uy.moderndelight.fluid.ModFluidTypes.ClientInfo info : com.y271727uy.moderndelight.fluid.ModFluidTypes.clientInfo()) {
            event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return info.still();
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return info.flow();
                }

                @Override
                public int getTintColor() {
                    return info.tint();
                }
            }, info.type().get());
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BUTTER.get(), context -> new ThrownItemRenderer<>(context));
        event.registerEntityRenderer(ModEntities.CHERRY_BOMB.get(), context -> new ThrownItemRenderer<>(context));
        event.registerBlockEntityRenderer(ModBlockEntities.GLASS_BOWL_ENTITY.get(), GlassBowlBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FREEZER_ENTITY.get(), FreezerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BAKING_TRAY_BLOCK_ENTITY.get(), BakingTrayBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WOODEN_BASIN_BLOCK_ENTITY.get(), WoodenBasinBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DEEP_FRYER_BLOCK_ENTITY.get(), DeepFryerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FAN_BLADE_BLOCK_ENTITY.get(), FanBladeBlockEntityRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.KITCHEN_UTENSIL_HOLDER_BLOCK_ENTITY.get(), KitchenUtensilHolderBlockEntityRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.STERLING_ENGINE_BLOCK_ENTITY.get(), SterlingEngineBlockEntityRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BAMBOO_GRATE_BLOCK_ENTITY.get(), BambooGrateBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ICE_CREAM_MAKER_BLOCK_ENTITY.get(), IceCreamMakerBlockEntityRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FISH_AND_CHIPS_BLOCK_ENTITY.get(), FishAndChipsBlockEntityRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CHARGING_POST_BLOCK_ENTITY.get(), ChargingPostBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELECTRIC_STEAMER_BLOCK_ENTITY.get(), ElectricSteamerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.JUICE_EXTRACTOR_BLOCK_ENTITY.get(), JuiceExtractorBlockEntityRender::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DEEP_FRY_BASKET_BLOCK_ENTITY.get(), DeepFryBasketBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WOODEN_PLATE_BLOCK_ENTITY.get(), WoodenPlateBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.INDUSTRIAL_FERMENTER_BLOCK_ENTITY.get(),
                context -> new SimpleGeoBlockEntityRenderer<>("industrial_fermenter", true));
        event.registerBlockEntityRenderer(ModBlockEntities.TRAWLER_BLOCK_ENTITY.get(),
                context -> new SimpleGeoBlockEntityRenderer<>("trawler", true));
        event.registerBlockEntityRenderer(ModBlockEntities.FOOD_DISPLAY_BLOCK_ENTITY.get(), StaticGeoBlockEntityRenderer::new);
    }

    private static void registerRenderLayers() {
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.GLASS_BOWL.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.DEEP_FRYER.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.WOODEN_PLATE.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.BLACK_PEPPER_CROP.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.WILD_PEPPER_CROP.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.GARLIC_CROP.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.WILD_GARLIC.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHILI_CROP.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.WILD_CHILI_CROP.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.SOYBEAN_CROP.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModBlocks.WILD_SOYBEAN.get(), RenderType.cutout());
        ItemBlockRenderTypes.setRenderLayer(ModFluid.STILL_ALCOHOL.get(), RenderType.translucent());
        ItemBlockRenderTypes.setRenderLayer(ModFluid.FLOWING_ALCOHOL.get(), RenderType.translucent());
    }

    public static void registerModelPredicateProviders() {
        ItemProperties.register(ModItems.FERMENTATION_TANK.get(), ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "tank_state"),
                (itemStack, clientWorld, livingEntity, seed) ->
                        FermentationTankItem.getFluidAmount(itemStack) != 0 ? 0.0F : 0.1F);
        ItemProperties.register(ModItems.PORTABLE_POT.get(), ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "pot_state"), (itemStack, clientWorld, livingEntity, seed) -> {
            if (hasNoodle(itemStack) || hasWater(itemStack) || hasQuicklime(itemStack)){
                return 0.1F;
            }
            return 0.0F;
        });
        ItemProperties.register(ModItems.COOKED_PORTABLE_POT.get(), ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "noodle_type"), (itemStack, clientWorld, livingEntity, seed) -> {
            SpecialIngredient specialIngredient = getNoodleType(itemStack);
            if (specialIngredient != null){
                return switch (specialIngredient){
                    case STEW_CHICKEN_NOODLE_WITH_MUSHROOM -> 0.1F;
                    case BRAISED_BEEF_NOODLE_SOUP -> 0.2F;
                    case TONKOTSU_RAMEN -> 0.3F;
                };
            }
            if (isUnhealthy(itemStack)){
                return 0.9F;
            }
            return 0.0F;
        });
    }

    private static boolean hasNoodle(ItemStack stack) {
        return com.y271727uy.moderndelight.util.ItemNbt.has(stack) && com.y271727uy.moderndelight.util.ItemNbt.get(stack).contains("noodles_data");
    }

    private static boolean hasWater(ItemStack stack) {
        return com.y271727uy.moderndelight.util.ItemNbt.has(stack) && com.y271727uy.moderndelight.util.ItemNbt.get(stack).contains("has_water") && com.y271727uy.moderndelight.util.ItemNbt.get(stack).getBoolean("has_water");
    }

    private static boolean hasQuicklime(ItemStack stack) {
        return com.y271727uy.moderndelight.util.ItemNbt.has(stack) && com.y271727uy.moderndelight.util.ItemNbt.get(stack).contains("has_quicklime") && com.y271727uy.moderndelight.util.ItemNbt.get(stack).getBoolean("has_quicklime");
    }

    private static SpecialIngredient getNoodleType(ItemStack stack) {
        List<Item> ingredients = getWorldNoodleItems(stack);
        if (ingredients == null) {
            return null;
        }
        if (containsAnyTagged(ingredients, TagKeys.RAW_BEEF) && containsAnyItem(ingredients, Items.CARROT) && containsAnyTagged(ingredients, TagKeys.CROP_CABBAGE)) {
            return SpecialIngredient.BRAISED_BEEF_NOODLE_SOUP;
        }
        if (containsAnyItem(ingredients, Items.BROWN_MUSHROOM) && containsAnyItem(ingredients, Items.CHICKEN) && containsAnyTagged(ingredients, TagKeys.CROP_CABBAGE)) {
            return SpecialIngredient.STEW_CHICKEN_NOODLE_WITH_MUSHROOM;
        }
        if (containsAnyTagged(ingredients, TagKeys.RAW_PORK) && containsAnyItem(ingredients, Items.DRIED_KELP) && containsAnyItem(ingredients, Items.EGG)) {
            return SpecialIngredient.TONKOTSU_RAMEN;
        }
        return null;
    }

    private static boolean isUnhealthy(ItemStack stack) {
        if (getNoodleType(stack) != null) {
            return false;
        }
        List<Item> ingredients = getWorldNoodleItems(stack);
        if (ingredients != null) {
            for (Item item : ingredients) {
                if (!new net.minecraft.world.item.ItemStack(item).has(net.minecraft.core.component.DataComponents.FOOD)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<Item> getWorldNoodleItems(ItemStack stack) {
        if (!com.y271727uy.moderndelight.util.ItemNbt.has(stack) || !com.y271727uy.moderndelight.util.ItemNbt.get(stack).contains("noodles_data")) {
            return null;
        }
        CompoundTag noodleTag = com.y271727uy.moderndelight.util.ItemNbt.get(stack).getCompound("noodles_data");
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        ItemStack noodles = ItemStack.parseOptional(Minecraft.getInstance().level.registryAccess(), noodleTag);
        CompoundTag noodlesData = com.y271727uy.moderndelight.util.ItemNbt.get(noodles);
        if (noodlesData == null || !noodlesData.contains("instant_noodles_ingredients")) {
            return null;
        }
        CompoundTag ingredientTag = noodlesData.getCompound("instant_noodles_ingredients");
        List<Item> items = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            if (ingredientTag.contains("ingredients_" + i)) {
                String registerKey = ingredientTag.getString("ingredients_" + i);
                if (!registerKey.isEmpty()) {
                    ResourceLocation id = ResourceLocation.tryParse(registerKey);
                    if (id != null) {
                        Item item = BuiltInRegistries.ITEM.get(id);
                        if (item != Items.AIR) {
                            items.add(item);
                        }
                    }
                }
            }
        }
        return items.isEmpty() ? null : items;
    }

    private static boolean containsAnyItem(List<Item> items, Item required) {
        for (Item item : items) {
            if (item == required) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAnyTagged(List<Item> items, TagKey<Item> tag) {
        for (Item item : items) {
            if (new ItemStack(item).is(tag)) {
                return true;
            }
        }
        return false;
    }
}
