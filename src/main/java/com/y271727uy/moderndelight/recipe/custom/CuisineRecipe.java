package com.y271727uy.moderndelight.recipe.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;

public class CuisineRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final Identifier id;
    private final ItemStack output;
    private final Ingredient[] recipeItems;
    
    public CuisineRecipe(Identifier id, Ingredient[] ingredients, ItemStack itemStack){
        this.id = id;
        this.output = itemStack;
        this.recipeItems = ingredients;
    }

    public CuisineRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack) {
        this(Identifier.parse("moderndelight:generated"), ingredients.toArray(Ingredient[]::new), itemStack);
    }

    public ItemStack getOutput() {
        return output;
    }

    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, net.minecraft.world.level.Level level) {
        return recipeItems.length >= 2 &&
                recipeItems[0].test(inventory.getItem(0)) &&
                recipeItems[1].test(inventory.getItem(1));
    }

    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory) {
        return output.copy();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider registryManager) {
        return output;
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Ingredient ingredient : recipeItems) {
            list.add(ingredient);
        }
        return list;
    }

    public boolean isSpecial() {
        return true;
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
    public static class Type implements RecipeType<CuisineRecipe>{
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID  = "cuisine";
    }
    
    public static class Serializer {
        public static final com.mojang.serialization.MapCodec<CuisineRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                CuisineRecipe::getIngredients, CuisineRecipe::getOutput, CuisineRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CuisineRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        CuisineRecipe::getIngredients, CuisineRecipe::getOutput, CuisineRecipe::new);
        public static final RecipeSerializer<CuisineRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<?> INSTANCE = HOLDER;
        public static final String ID = "CuisineRecipe";
    }
}

