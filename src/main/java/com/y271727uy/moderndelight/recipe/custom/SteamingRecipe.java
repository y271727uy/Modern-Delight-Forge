package com.y271727uy.moderndelight.recipe.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class SteamingRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final Identifier id;
    private final ItemStack output;
    private final NonNullList<Ingredient> recipeItems;
    private final int maxProgress;
    
    public SteamingRecipe(Identifier id, NonNullList<Ingredient> ingredients, ItemStack itemStack, int maxProgress){
        this.id = id;
        this.output = itemStack;
        this.recipeItems = ingredients;
        this.maxProgress = maxProgress;
    }

    public SteamingRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack) {
        this(Identifier.parse("moderndelight:generated"), ingredients, itemStack, 200);
    }

    public ItemStack getOutput() {
        return output;
    }

    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, Level world) {
        if (world.isClientSide()){
            return false;
        }
        return recipeItems.get(0).test(inventory.getItem(0));
    }
    
    public int getMaxProgress(){
        return this.maxProgress;
    }
    
    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory) {
        return output.copy();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider registryManager) {
        return output.copy();
    }

    public NonNullList<Ingredient> getIngredients() {
        return recipeItems;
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
    public static class Type implements RecipeType<SteamingRecipe>{
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "steaming";
    }
    
    public static class Serializer {
        public static final com.mojang.serialization.MapCodec<SteamingRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                SteamingRecipe::getIngredients, SteamingRecipe::getOutput, SteamingRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, SteamingRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        SteamingRecipe::getIngredients, SteamingRecipe::getOutput, SteamingRecipe::new);
        public static final RecipeSerializer<SteamingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<?> INSTANCE = HOLDER;
        public static final String ID = "SteamingRecipe";
    }
}

