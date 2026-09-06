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

public class AssemblyRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final Identifier id;
    private final ItemStack output;
    private final Ingredient[] recipeItems;
    private final int mini_game_type;
    private final int goal;
    
    public AssemblyRecipe(Identifier id, Ingredient[] ingredients, ItemStack output, int mini_game_type, int goal){
        this.id = id;
        this.output = output;
        this.recipeItems = ingredients;
        this.mini_game_type = mini_game_type;
        this.goal = goal;
    }

    public AssemblyRecipe(NonNullList<Ingredient> ingredients, ItemStack output) {
        this(Identifier.parse("moderndelight:generated"), ingredients.toArray(Ingredient[]::new), output, 0, 0);
    }

    public ItemStack getOutput() {
        return output;
    }
    
    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, net.minecraft.world.level.Level level) {
        return recipeItems.length >= 6 &&
                recipeItems[0].test(inventory.getItem(0)) &&
                recipeItems[1].test(inventory.getItem(1)) &&
                recipeItems[2].test(inventory.getItem(2)) &&
                recipeItems[3].test(inventory.getItem(3)) &&
                recipeItems[4].test(inventory.getItem(4)) &&
                recipeItems[5].test(inventory.getItem(5));
    }

    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory) {
        return output.copy();
    }
    
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public int getMiniGameType() {
        return mini_game_type;
    }
    
    public int getGoal() {
        return goal;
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
        return (RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeSerializer<?>) AssemblyRecipe.Serializer.INSTANCE;
    }

    public RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getType() {
        return AssemblyRecipe.Type.INSTANCE;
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
    public static class Type implements RecipeType<AssemblyRecipe>{
        private Type() {}
        public static final AssemblyRecipe.Type INSTANCE = new AssemblyRecipe.Type();
        public static final String ID  = "assembly";
    }
    
    public static class Serializer {
        public static final com.mojang.serialization.MapCodec<AssemblyRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                AssemblyRecipe::getIngredients, AssemblyRecipe::getOutput, AssemblyRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, AssemblyRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        AssemblyRecipe::getIngredients, AssemblyRecipe::getOutput, AssemblyRecipe::new);
        public static final RecipeSerializer<AssemblyRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<?> INSTANCE = HOLDER;
        public static final String ID = "AssemblyRecipe";
    }
}

