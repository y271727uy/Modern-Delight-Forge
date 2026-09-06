package com.y271727uy.moderndelight.recipe.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.crafting.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;

public class CuisineRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final ResourceLocation id;
    private final ItemStack output;
    private final Ingredient[] recipeItems;
    
    public CuisineRecipe(ResourceLocation id, Ingredient[] ingredients, ItemStack itemStack){
        this.id = id;
        this.output = itemStack;
        this.recipeItems = ingredients;
    }

    public CuisineRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack) {
        this(ResourceLocation.parse("moderndelight:generated"), ingredients.toArray(Ingredient[]::new), itemStack);
    }

    public ItemStack getOutput() {
        return output;
    }

    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, net.minecraft.world.level.Level level) {
        return recipeItems.length >= 2 &&
                recipeItems[0].test(inventory.getItem(0)) &&
                recipeItems[1].test(inventory.getItem(1));
    }

    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory, net.minecraft.core.HolderLookup.Provider registries) {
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
        return (RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeSerializer<?>) Serializer.INSTANCE;
    }

    public RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getType() {
        return Type.INSTANCE;
    }
    

    public boolean showNotification() {
        return true;
    }
    public static class Type implements RecipeType<CuisineRecipe>{
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID  = "cuisine";
    }
    
    public static class Serializer implements net.minecraft.world.item.crafting.RecipeSerializer<CuisineRecipe> {
        public static final com.mojang.serialization.MapCodec<CuisineRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                CuisineRecipe::getIngredients, CuisineRecipe::getOutput, CuisineRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CuisineRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        CuisineRecipe::getIngredients, CuisineRecipe::getOutput, CuisineRecipe::new);
        public MapCodec<CuisineRecipe> codec() { return CODEC; }
        public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, CuisineRecipe> streamCodec() { return STREAM_CODEC; }
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "CuisineRecipe";
    }
}

