package com.y271727uy.moderndelight.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.y271727uy.moderndelight.recipe.RecipeCodecs;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class CuisineRecipe implements Recipe<RecipeInput> {
    private final ItemStack output;
    private final NonNullList<Ingredient> recipeItems;

    public CuisineRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack) {
        this.output = itemStack;
        this.recipeItems = ingredients;
    }

    public ItemStack getOutput() {
        return output;
    }

    @Override
    public boolean matches(RecipeInput inventory, Level level) {
        return recipeItems.size() >= 2 && inventory.size() >= 2 &&
                recipeItems.get(0).test(inventory.getItem(0)) &&
                recipeItems.get(1).test(inventory.getItem(1));
    }

    @Override
    public ItemStack assemble(RecipeInput inventory, HolderLookup.Provider registries) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return output;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return recipeItems;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<CuisineRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "cuisine";
    }

    public static class Serializer implements RecipeSerializer<CuisineRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "cuisine";

        private static final MapCodec<CuisineRecipe> CODEC = RecipeCodecs.json(json -> new CuisineRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 2),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output"))));
        private static final StreamCodec<RegistryFriendlyByteBuf, CuisineRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.recipeItems);
                    RecipeCodecs.writeItem(buf, recipe.output);
                },
                buf -> new CuisineRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readItem(buf)));

        @Override
        public MapCodec<CuisineRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CuisineRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
