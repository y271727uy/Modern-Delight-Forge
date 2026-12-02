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

public class BakingRecipe implements Recipe<RecipeInput> {
    private final ItemStack output;
    private final NonNullList<Ingredient> recipeItems;

    public BakingRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack) {
        this.output = itemStack;
        this.recipeItems = ingredients;
    }

    public ItemStack getOutput() {
        return output;
    }

    @Override
    public boolean matches(RecipeInput inventory, Level world) {
        if (world.isClientSide) {
            return false;
        }
        if (inventory.size() < 4) return false;
        return recipeItems.get(0).test(inventory.getItem(0)) &&
                recipeItems.get(1).test(inventory.getItem(1)) &&
                recipeItems.get(2).test(inventory.getItem(2)) &&
                recipeItems.get(3).test(inventory.getItem(3));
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

    public static class Type implements RecipeType<BakingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "oven_baking";
    }

    public static class Serializer implements RecipeSerializer<BakingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "oven_baking";

        private static final MapCodec<BakingRecipe> CODEC = RecipeCodecs.json(json -> new BakingRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 4),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output"))));
        private static final StreamCodec<RegistryFriendlyByteBuf, BakingRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.recipeItems);
                    RecipeCodecs.writeItem(buf, recipe.output);
                },
                buf -> new BakingRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readItem(buf)));

        @Override
        public MapCodec<BakingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BakingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
