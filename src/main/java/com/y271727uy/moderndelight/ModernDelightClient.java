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
import net.minecraft.resources.Identifier;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, value = Dist.CLIENT)
@SuppressWarnings("unused")
public class ModernDelightClient {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            NetworkHandler.registerS2CPacket();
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
    public static void registerFluidModels(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
        for (com.y271727uy.moderndelight.fluid.ModFluidTypes.ClientInfo info : com.y271727uy.moderndelight.fluid.ModFluidTypes.clientInfo()) {
            net.neoforged.neoforge.fluids.FluidType type = info.type().get();
            for (net.minecraft.world.level.material.Fluid fluid : net.minecraft.core.registries.BuiltInRegistries.FLUID) {
                if (fluid.getFluidType() == type) {
                    event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                            new net.minecraft.client.resources.model.sprite.Material(info.still()),
                            new net.minecraft.client.resources.model.sprite.Material(info.flow()),
                            null,
                            net.neoforged.neoforge.client.fluid.FluidTintSources.constant(info.tint())), fluid);
                }
            }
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
                context -> new SimpleGeoBlockEntityRenderer<>(context, "industrial_fermenter"));
        event.registerBlockEntityRenderer(ModBlockEntities.TRAWLER_BLOCK_ENTITY.get(),
                context -> new SimpleGeoBlockEntityRenderer<>(context, "trawler"));
        event.registerBlockEntityRenderer(ModBlockEntities.FOOD_DISPLAY_BLOCK_ENTITY.get(), StaticGeoBlockEntityRenderer::new);
    }

    // 26.1 picks cutout/translucent chunk layers from the textures, so no render layers are registered.

    /** 26.1 replacement for the 1.20.1 item model predicates; used by the items/*.json range_dispatch models. */
    @SubscribeEvent
    public static void registerItemModelProperties(net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "tank_state"), TankState.MAP_CODEC);
        event.register(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "pot_state"), PotState.MAP_CODEC);
        event.register(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "noodle_type"), NoodleType.MAP_CODEC);
    }

    /** The tongs draw the item they hold through this model type (items/holder.json). */
    @SubscribeEvent
    public static void registerItemModels(net.neoforged.neoforge.client.event.RegisterItemModelsEvent event) {
        event.register(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "holder_contents"),
                com.y271727uy.moderndelight.client.render.HolderContentsItemModel.Unbaked.MAP_CODEC);
    }

    private record TankState() implements net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty {
        static final com.mojang.serialization.MapCodec<TankState> MAP_CODEC = com.mojang.serialization.MapCodec.unit(new TankState());

        @Override
        public float get(ItemStack stack, net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.ItemOwner owner, int seed) {
            return FermentationTankItem.getFluidAmount(stack) != 0 ? 0.0F : 0.1F;
        }

        @Override
        public com.mojang.serialization.MapCodec<TankState> type() {
            return MAP_CODEC;
        }
    }

    private record PotState() implements net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty {
        static final com.mojang.serialization.MapCodec<PotState> MAP_CODEC = com.mojang.serialization.MapCodec.unit(new PotState());

        @Override
        public float get(ItemStack stack, net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.ItemOwner owner, int seed) {
            return hasNoodle(stack) || hasWater(stack) || hasQuicklime(stack) ? 0.1F : 0.0F;
        }

        @Override
        public com.mojang.serialization.MapCodec<PotState> type() {
            return MAP_CODEC;
        }
    }

    private record NoodleType() implements net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty {
        static final com.mojang.serialization.MapCodec<NoodleType> MAP_CODEC = com.mojang.serialization.MapCodec.unit(new NoodleType());

        @Override
        public float get(ItemStack stack, net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.ItemOwner owner, int seed) {
            SpecialIngredient specialIngredient = getNoodleType(stack);
            if (specialIngredient != null) {
                return switch (specialIngredient) {
                    case STEW_CHICKEN_NOODLE_WITH_MUSHROOM -> 0.1F;
                    case BRAISED_BEEF_NOODLE_SOUP -> 0.2F;
                    case TONKOTSU_RAMEN -> 0.3F;
                };
            }
            return isUnhealthy(stack) ? 0.9F : 0.0F;
        }

        @Override
        public com.mojang.serialization.MapCodec<NoodleType> type() {
            return MAP_CODEC;
        }
    }

    private static boolean hasNoodle(ItemStack stack) {
        return com.y271727uy.moderndelight.util.ItemNbt.has(stack) && com.y271727uy.moderndelight.util.ItemNbt.get(stack).contains("noodles_data");
    }

    private static boolean hasWater(ItemStack stack) {
        return com.y271727uy.moderndelight.util.ItemNbt.has(stack) && com.y271727uy.moderndelight.util.ItemNbt.get(stack).contains("has_water") && com.y271727uy.moderndelight.util.ItemNbt.get(stack).getBooleanOr("has_water", false);
    }

    private static boolean hasQuicklime(ItemStack stack) {
        return com.y271727uy.moderndelight.util.ItemNbt.has(stack) && com.y271727uy.moderndelight.util.ItemNbt.get(stack).contains("has_quicklime") && com.y271727uy.moderndelight.util.ItemNbt.get(stack).getBooleanOr("has_quicklime", false);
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
        net.minecraft.nbt.CompoundTag noodleTag = com.y271727uy.moderndelight.util.ItemNbt.get(stack) == null ? new net.minecraft.nbt.CompoundTag()
                : com.y271727uy.moderndelight.util.ItemNbt.get(stack).getCompoundOrEmpty("noodles_data");
        if (Minecraft.getInstance().level == null) {
            return null;
        }
        ItemStack noodles = ItemStack.OPTIONAL_CODEC.parse(Minecraft.getInstance().level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), noodleTag)
                .result().orElse(ItemStack.EMPTY);
        net.minecraft.nbt.CompoundTag noodlesData = com.y271727uy.moderndelight.util.ItemNbt.get(noodles);
        if (noodlesData == null || !noodlesData.contains("instant_noodles_ingredients")) {
            return null;
        }
        net.minecraft.nbt.CompoundTag ingredientTag = noodlesData.getCompoundOrEmpty("instant_noodles_ingredients");
        java.util.List<Item> items = new java.util.ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            if (ingredientTag.contains("ingredients_" + i)) {
                String registerKey = ingredientTag.getStringOr("ingredients_" + i, "");
                if (!registerKey.isEmpty()) {
                    Identifier id = Identifier.tryParse(registerKey);
                    if (id != null) {
                        Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(id);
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
