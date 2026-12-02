package com.y271727uy.moderndelight.recipe.custom;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.MapCodec;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.recipe.RecipeCodecs;
import com.y271727uy.moderndelight.recipe.RecipeStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class GrindingRecipe implements Recipe<RecipeInput> {
    private final RecipeStack output;
    private final RecipeStack chancedOutput;
    private final float chance;
    private final NonNullList<Ingredient> recipeItems;

    public GrindingRecipe(NonNullList<Ingredient> ingredients, RecipeStack output, RecipeStack chancedOutput, float chance) {
        this.output = output;
        this.recipeItems = ingredients;
        this.chancedOutput = chancedOutput;
        this.chance = chance;
    }

    public ItemStack getOutput() {
        return output.get();
    }

    public float getChance() {
        return chance;
    }

    public ItemStack getChancedOutput() {
        return chancedOutput.get().copy();
    }

    public boolean matches(RecipeInput inventory, Level level) {
        return inventory.size() > 0 && recipeItems.get(0).test(inventory.getItem(0));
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

    public ItemStack getToastSymbol() {
        return ModItems.STONE_MORTAR.get().getDefaultInstance();
    }

    public List<ItemStack> getOutputs() {
        List<ItemStack> list = new ArrayList<>(2);
        list.add(output.get().copy());
        list.add(chancedOutput.get().copy());
        return list;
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

    public static class Type implements RecipeType<GrindingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "grinding";
    }

    public static class Serializer {
        public static final String ID = "grinding";

        private static final MapCodec<GrindingRecipe> CODEC = RecipeCodecs.json(json -> new GrindingRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 1),
                outputFromJson(GsonHelper.getAsJsonObject(json, "output")),
                outputFromJson(GsonHelper.getAsJsonObject(json, "extra")),
                GsonHelper.getAsFloat(json, "chance")));
        private static final StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.recipeItems);
                    RecipeCodecs.writeItem(buf, recipe.output);
                    RecipeCodecs.writeItem(buf, recipe.chancedOutput);
                    buf.writeFloat(recipe.chance);
                },
                buf -> new GrindingRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readStack(buf),
                        RecipeCodecs.readStack(buf), buf.readFloat()));

        /** Like {@link RecipeCodecs#itemStack} but {@code minecraft:air} yields an empty stack instead of failing. */
        public static RecipeStack outputFromJson(JsonObject json) {
            if (json.has("data")) {
                throw new JsonParseException("Disallowed data tag found");
            }
            Item item = RecipeCodecs.item(GsonHelper.getAsString(json, json.has("item") ? "item" : "id"));
            int count = GsonHelper.getAsInt(json, "count", 1);
            if (count < 1) {
                throw new JsonSyntaxException("Invalid output count: " + count);
            }
            return item == Items.AIR ? RecipeStack.EMPTY : RecipeStack.of(item, count);
        }

        public static final RecipeSerializer<GrindingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<GrindingRecipe> INSTANCE = HOLDER;
    }
}
