package com.y271727uy.moderndelight.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.y271727uy.moderndelight.recipe.RecipeCodecs;
import com.y271727uy.moderndelight.recipe.RecipeStack;
import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class FreezingRecipe implements Recipe<RecipeInput> {
    private final RecipeStack output;
    private final NonNullList<Ingredient> recipeItems;

    public FreezingRecipe(NonNullList<Ingredient> ingredients, RecipeStack itemStack) {
        this.output = itemStack;
        this.recipeItems = ingredients;
    }

    public ItemStack getOutput() {
        return output.get();
    }

    public boolean matches(RecipeInput inventory, Level level) {
        if (level.isClientSide() || inventory.size() < 3) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (!recipeItems.get(i).test(inventory.getItem(i))) {
                return false;
            }
        }
        return true;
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

    public ItemStack getToastSymbol() {
        return ModBlocks.FREEZER.get().asItem().getDefaultInstance();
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

    public static class Type implements RecipeType<FreezingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "freezing";
    }

    public static class Serializer {
        public static final String ID = "freezing";

        private static final MapCodec<FreezingRecipe> CODEC = RecipeCodecs.json(json -> new FreezingRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 3),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output"))));
        private static final StreamCodec<RegistryFriendlyByteBuf, FreezingRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.recipeItems);
                    RecipeCodecs.writeItem(buf, recipe.output);
                },
                buf -> new FreezingRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readStack(buf)));

        public static final RecipeSerializer<FreezingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<FreezingRecipe> INSTANCE = HOLDER;
    }
}
