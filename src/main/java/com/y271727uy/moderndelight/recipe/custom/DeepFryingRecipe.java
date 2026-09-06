package com.y271727uy.moderndelight.recipe.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

public class DeepFryingRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final Identifier id;
    private final ItemStack output;
    private final NonNullList<Ingredient> recipeItems;
        public ItemStack getOutput() { return output; }

    public DeepFryingRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack){
        this(net.minecraft.resources.Identifier.parse("moderndelight:generated"), ingredients, itemStack);
    }

    public DeepFryingRecipe(Identifier id, NonNullList<Ingredient> ingredients, ItemStack itemStack){
        this.id = id;
        this.output = itemStack;
        this.recipeItems = ingredients;
    }


    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, Level level) {
        if (level.isClientSide()){
            return false;
        }
        return !recipeItems.isEmpty() && recipeItems.get(0).test(inventory.getItem(0));
    }

    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory) {
        return output.copy();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider registryAccess) {
        return output.copy();
    }

    public NonNullList<Ingredient> getIngredients() {
        return recipeItems;
    }

    public ItemStack getToastSymbol() {
        return ModBlocks.DEEP_FRYER.get().asItem().getDefaultInstance();
    }


    public RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getSerializer() {
        return (RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeSerializer<?>) Serializer.HOLDER;
    }

    public RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getType() {
        return Type.INSTANCE;
    }

    public boolean showNotification() {
        return true;
    }
    public String group() {
        return "";
    }
    public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
        return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
    }
    public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
        return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
    }
    public static class Type implements RecipeType<DeepFryingRecipe>{
        private Type() {}
        public static final DeepFryingRecipe.Type INSTANCE = new DeepFryingRecipe.Type();
        public static final String ID  = "deep_frying";
    }
    public static class Serializer {
        public static final com.mojang.serialization.MapCodec<DeepFryingRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                DeepFryingRecipe::getIngredients, DeepFryingRecipe::getOutput, DeepFryingRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, DeepFryingRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        DeepFryingRecipe::getIngredients, DeepFryingRecipe::getOutput, DeepFryingRecipe::new);
        public static final RecipeSerializer<DeepFryingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<?> INSTANCE = HOLDER;
        public static final String ID = "DeepFryingRecipe";
    }
}

