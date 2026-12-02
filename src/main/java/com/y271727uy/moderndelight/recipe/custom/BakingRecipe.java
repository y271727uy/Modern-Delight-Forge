package com.y271727uy.moderndelight.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.y271727uy.moderndelight.recipe.RecipeCodecs;
import com.y271727uy.moderndelight.recipe.RecipeStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class BakingRecipe implements Recipe<RecipeInput> {
    private final RecipeStack output;
    private final NonNullList<Ingredient> recipeItems;

    public BakingRecipe(NonNullList<Ingredient> ingredients, RecipeStack itemStack) {
        this.output = itemStack;
        this.recipeItems = ingredients;
    }

    public ItemStack getOutput() {
        return output.get();
    }

    public boolean matches(RecipeInput inventory, Level world) {
        if (world.isClientSide()) {
            return false;
        }
        if (inventory.size() < 4) return false;
        return recipeItems.get(0).test(inventory.getItem(0)) &&
                recipeItems.get(1).test(inventory.getItem(1)) &&
                recipeItems.get(2).test(inventory.getItem(2)) &&
                recipeItems.get(3).test(inventory.getItem(3));
    }

    public ItemStack assemble(RecipeInput inventory) {
        return output.get().copy();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return output.get();
    }

    public NonNullList<Ingredient> getIngredients() {
        return recipeItems;
    }

    public boolean isSpecial() {
        return true;
    }

    public RecipeSerializer<? extends Recipe<RecipeInput>> getSerializer() {
        return Serializer.HOLDER;
    }

    public RecipeType<? extends Recipe<RecipeInput>> getType() {
        return Type.INSTANCE;
    }

    public boolean showNotification() {
        return true;
    }

    public String group() {
        return "";
    }

    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public static class Type implements RecipeType<BakingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "oven_baking";
    }

    public static class Serializer {
        public static final String ID = "oven_baking";

        private static final MapCodec<BakingRecipe> CODEC = RecipeCodecs.json(json -> new BakingRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 4),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output"))));
        private static final StreamCodec<RegistryFriendlyByteBuf, BakingRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.recipeItems);
                    RecipeCodecs.writeItem(buf, recipe.output);
                },
                buf -> new BakingRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readStack(buf)));

        public static final RecipeSerializer<BakingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<BakingRecipe> INSTANCE = HOLDER;
    }
}
