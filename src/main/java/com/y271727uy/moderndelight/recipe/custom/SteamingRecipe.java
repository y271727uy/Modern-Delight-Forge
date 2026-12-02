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

public class SteamingRecipe implements Recipe<RecipeInput> {
    private final RecipeStack output;
    private final NonNullList<Ingredient> recipeItems;
    private final int maxProgress;

    public SteamingRecipe(NonNullList<Ingredient> ingredients, RecipeStack itemStack, int maxProgress) {
        this.output = itemStack;
        this.recipeItems = ingredients;
        this.maxProgress = maxProgress;
    }

    public ItemStack getOutput() {
        return output.get();
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public boolean matches(RecipeInput inventory, Level level) {
        if (level.isClientSide() || inventory.size() < 1) {
            return false;
        }
        for (int i = 0; i < 1; i++) {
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
        return output.get().copy();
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

    public static class Type implements RecipeType<SteamingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "steaming";
    }

    public static class Serializer {
        public static final String ID = "steaming";

        private static final MapCodec<SteamingRecipe> CODEC = RecipeCodecs.json(json -> new SteamingRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 1),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output")),
                GsonHelper.getAsInt(json, "maxProgress", 10)));
        private static final StreamCodec<RegistryFriendlyByteBuf, SteamingRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.recipeItems);
                    RecipeCodecs.writeItem(buf, recipe.output);
                    buf.writeVarInt(recipe.maxProgress);
                },
                buf -> new SteamingRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readStack(buf), buf.readVarInt()));

        public static final RecipeSerializer<SteamingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<SteamingRecipe> INSTANCE = HOLDER;
    }
}
