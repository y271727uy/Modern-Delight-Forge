package com.y271727uy.moderndelight.recipe;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.recipe.custom.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = 
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ModernDelightMain.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = 
            DeferredRegister.create(Registries.RECIPE_TYPE, ModernDelightMain.MOD_ID);

    // Fermenting Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> FERMENTING_SERIALIZER = RECIPE_SERIALIZERS.register("fermenting",
            () -> FermentingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> FERMENTING_TYPE = RECIPE_TYPES.register("fermenting",
            () -> FermentingRecipe.Type.INSTANCE);

    // Baking Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> BAKING_SERIALIZER = RECIPE_SERIALIZERS.register("oven_baking", 
            () -> BakingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> BAKING_TYPE = RECIPE_TYPES.register("oven_baking",
            () -> BakingRecipe.Type.INSTANCE);

    // Whisking Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> WHISKING_SERIALIZER = RECIPE_SERIALIZERS.register("whisking",
            () -> WhiskingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> WHISKING_TYPE = RECIPE_TYPES.register("whisking",
            () -> WhiskingRecipe.Type.INSTANCE);

    // Freezing Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> FREEZING_SERIALIZER = RECIPE_SERIALIZERS.register("freezing",
            () -> FreezingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> FREEZING_TYPE = RECIPE_TYPES.register("freezing",
            () -> FreezingRecipe.Type.INSTANCE);

    // MixWithWater Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> MIX_WITH_WATER_SERIALIZER = RECIPE_SERIALIZERS.register("mix_with_water",
            () -> MixWithWaterRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> MIX_WITH_WATER_TYPE = RECIPE_TYPES.register("mix_with_water",
            () -> MixWithWaterRecipe.Type.INSTANCE);

    // DeepFrying Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> DEEP_FRYING_SERIALIZER = RECIPE_SERIALIZERS.register("deep_frying",
            () -> DeepFryingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> DEEP_FRYING_TYPE = RECIPE_TYPES.register("deep_frying",
            () -> DeepFryingRecipe.Type.INSTANCE);

    // Cuisine Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> CUISINE_SERIALIZER = RECIPE_SERIALIZERS.register("cuisine",
            () -> CuisineRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> CUISINE_TYPE = RECIPE_TYPES.register("cuisine",
            () -> CuisineRecipe.Type.INSTANCE);

    // Assembly Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> ASSEMBLY_SERIALIZER = RECIPE_SERIALIZERS.register("assembly",
            () -> AssemblyRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> ASSEMBLY_TYPE = RECIPE_TYPES.register("assembly",
            () -> AssemblyRecipe.Type.INSTANCE);

    // Steaming Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> STEAMING_SERIALIZER = RECIPE_SERIALIZERS.register("steaming",
            () -> SteamingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> STEAMING_TYPE = RECIPE_TYPES.register("steaming",
            () -> SteamingRecipe.Type.INSTANCE);

    // JuiceExtracting Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> JUICE_EXTRACTING_SERIALIZER = RECIPE_SERIALIZERS.register("juice_extracting",
            () -> JuiceExtractingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> JUICE_EXTRACTING_TYPE = RECIPE_TYPES.register("juice_extracting",
            () -> JuiceExtractingRecipe.Type.INSTANCE);

    // InstantNoodles Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> INSTANT_NOODLES_SERIALIZER = RECIPE_SERIALIZERS.register("crafting_special_packaged_instant_noodles",
            () -> InstantNoodlesRecipe.Serializer.INSTANCE);

    // Grinding Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> GRINDING_SERIALIZER = RECIPE_SERIALIZERS.register("grinding",
            () -> GrindingRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> GRINDING_TYPE = RECIPE_TYPES.register("grinding",
            () -> GrindingRecipe.Type.INSTANCE);

    // Squeeze Recipe
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> SQUEEZE_SERIALIZER = RECIPE_SERIALIZERS.register("squeeze",
            () -> SqueezeRecipe.Serializer.INSTANCE);
    public static final DeferredHolder<RecipeType<?>, RecipeType<?>> SQUEEZE_TYPE = RECIPE_TYPES.register("squeeze",
            () -> SqueezeRecipe.Type.INSTANCE);

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
        RECIPE_TYPES.register(eventBus);
    }
}
