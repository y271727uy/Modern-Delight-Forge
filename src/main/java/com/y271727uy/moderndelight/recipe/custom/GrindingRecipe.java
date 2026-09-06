package com.y271727uy.moderndelight.recipe.custom;

import com.mojang.serialization.MapCodec;


import net.minecraft.core.registries.Registries;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.y271727uy.moderndelight.item.ModItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.core.NonNullList;

import java.util.ArrayList;
import java.util.List;

public class GrindingRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final ResourceLocation id;
    private final ItemStack output;
    private final ItemStack chancedOutput;
    private final float chance;
    private final NonNullList<Ingredient> recipeItems;
    public GrindingRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack output, ItemStack chancedOutput, float chance){
        this.id = id;
        this.output = output;
        this.recipeItems = ingredients;
        this.chancedOutput = chancedOutput;
        this.chance = chance;
    }

    public GrindingRecipe(NonNullList<Ingredient> ingredients, ItemStack output) {
        this(ResourceLocation.parse("moderndelight:generated"), ingredients, output, ItemStack.EMPTY, 0.0f);
    }

    public ItemStack getOutput() {
        return output;
    }

    public float getChance() {
        return chance;
    }

    public ItemStack getChancedOutput() {
        return chancedOutput.copy();
    }

    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, Level level) {
        return recipeItems.get(0).test(inventory.getItem(0));
    }

    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory, net.minecraft.core.HolderLookup.Provider registries) {
        return output.copy();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider registryAccess) {
        return output.copy();
    }

    public ItemStack getToastSymbol() {
        return ModItems.STONE_MORTAR.get().getDefaultInstance();
    }


    public List<ItemStack> getOutputs(){
        List<ItemStack> list = new ArrayList<>(2);
        list.add(output.copy());
        list.add(chancedOutput.copy());
        return list;
    }
    public NonNullList<Ingredient> getIngredients() {
        return recipeItems;
    }


    public RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getSerializer() {
        return (RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeSerializer<?>) Serializer.INSTANCE;
    }

    public RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getType() {
        return Type.INSTANCE;
    }

    public boolean showNotification() {
        return true;
    }
    public static class Type implements RecipeType<GrindingRecipe>{
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID  = "grinding";
    }
    public static class Serializer implements net.minecraft.world.item.crafting.RecipeSerializer<GrindingRecipe> {
        public static final com.mojang.serialization.MapCodec<GrindingRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                GrindingRecipe::getIngredients, GrindingRecipe::getOutput, GrindingRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, GrindingRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        GrindingRecipe::getIngredients, GrindingRecipe::getOutput, GrindingRecipe::new);
        public MapCodec<GrindingRecipe> codec() { return CODEC; }
        public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, GrindingRecipe> streamCodec() { return STREAM_CODEC; }
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "GrindingRecipe";
    }
}

