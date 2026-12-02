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

public class AssemblyRecipe implements Recipe<RecipeInput> {
    private final RecipeStack output;
    private final NonNullList<Ingredient> recipeItems;
    private final int mini_game_type;
    private final int goal;

    public AssemblyRecipe(NonNullList<Ingredient> ingredients, RecipeStack output, int mini_game_type, int goal) {
        this.output = output;
        this.recipeItems = ingredients;
        this.mini_game_type = mini_game_type;
        this.goal = goal;
    }

    public ItemStack getOutput() {
        return output.get();
    }

    public boolean matches(RecipeInput inventory, Level level) {
        if (recipeItems.size() < 6 || inventory.size() < 6) {
            return false;
        }
        for (int i = 0; i < 6; i++) {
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

    public int getMiniGameType() {
        return mini_game_type;
    }

    public int getGoal() {
        return goal;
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

    public static class Type implements RecipeType<AssemblyRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "assembly";
    }

    public static class Serializer {
        public static final String ID = "assembly";

        private static final MapCodec<AssemblyRecipe> CODEC = RecipeCodecs.json(json -> new AssemblyRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 6),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output")),
                GsonHelper.getAsInt(json, "mini_game_type", 0),
                GsonHelper.getAsInt(json, "goal", 0)));
        private static final StreamCodec<RegistryFriendlyByteBuf, AssemblyRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.recipeItems);
                    RecipeCodecs.writeItem(buf, recipe.output);
                    buf.writeVarInt(recipe.mini_game_type);
                    buf.writeVarInt(recipe.goal);
                },
                buf -> new AssemblyRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readStack(buf),
                        buf.readVarInt(), buf.readVarInt()));

        public static final RecipeSerializer<AssemblyRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<AssemblyRecipe> INSTANCE = HOLDER;
    }
}
