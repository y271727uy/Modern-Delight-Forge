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
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import javax.annotation.Nullable;

public class BakingRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final Identifier id;
    private final ItemStack output;
    private final NonNullList<Ingredient> recipeItems;
        public ItemStack getOutput() { return output; }

    public BakingRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack){
        this(net.minecraft.resources.Identifier.parse("moderndelight:generated"), ingredients, itemStack);
    }

    public BakingRecipe(Identifier id, NonNullList<Ingredient> ingredients, ItemStack itemStack){
        this.id = id;
        this.output = itemStack;
        this.recipeItems = ingredients;
    }

    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, Level world) {
        if (world.isClientSide()){
            return false;
        }
        if (inventory.size() < 4) return false;
        return recipeItems.get(0).test(inventory.getItem(0)) &&
                recipeItems.get(1).test(inventory.getItem(1)) &&
                recipeItems.get(2).test(inventory.getItem(2)) &&
                recipeItems.get(3).test(inventory.getItem(3));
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
    public static class Type implements RecipeType<BakingRecipe>{
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID  = "oven_baking";
    }
    public static class Serializer {
        public static final com.mojang.serialization.MapCodec<BakingRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                BakingRecipe::getIngredients, BakingRecipe::getOutput, BakingRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, BakingRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        BakingRecipe::getIngredients, BakingRecipe::getOutput, BakingRecipe::new);
        public static final RecipeSerializer<BakingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<?> INSTANCE = HOLDER;
        public static final String ID = "BakingRecipe";
    }
}

