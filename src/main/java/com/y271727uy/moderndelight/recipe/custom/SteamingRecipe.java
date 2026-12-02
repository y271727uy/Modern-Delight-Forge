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

public class SteamingRecipe implements Recipe<RecipeInput> {
    private final ItemStack output;
    private final NonNullList<Ingredient> recipeItems;
    private final int maxProgress;

    public SteamingRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack, int maxProgress) {
        this.output = itemStack;
        this.recipeItems = ingredients;
        this.maxProgress = maxProgress;
    }

    public ItemStack getOutput() {
        return output;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    @Override
    public boolean matches(RecipeInput inventory, Level level) {
        if (level.isClientSide || inventory.size() < 1) {
            return false;
        }
        for (int i = 0; i < 1; i++) {
            if (!recipeItems.get(i).test(inventory.getItem(i))) {
                return false;
            }
        }
        return true;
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
        return output.copy();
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

    public static class Type implements RecipeType<SteamingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "steaming";
    }

    public static class Serializer implements RecipeSerializer<SteamingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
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
                buf -> new SteamingRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readItem(buf), buf.readVarInt()));

        @Override
        public MapCodec<SteamingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SteamingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
