package com.y271727uy.moderndelight.recipe.custom;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.mojang.serialization.MapCodec;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.RecipeCodecs;
import com.y271727uy.moderndelight.recipe.RecipeStack;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

public class FermentingRecipe implements Recipe<RecipeInput> {
    private final RecipeStack outputItem;
    private final NonNullList<Ingredient> ingredients;
    private final Fluid outputFluid;
    private final long minFluidAmount;
    private final Fluid inputFluid;
    private final int temperature;
    private final int luminosity;
    private final int time;
    private final String bacteriaInput;
    private final String bacteriaOutput;
    private final int bacteriaOutputAmount;

    public FermentingRecipe(NonNullList<Ingredient> ingredients, Fluid inputFluid, long minFluidAmount,
                            RecipeStack outputItem, Fluid outputFluid,
                            int temperature, int luminosity, int time,
                            String bacteriaInput, String bacteriaOutput, int bacteriaOutputAmount) {
        this.outputItem = outputItem;
        this.minFluidAmount = minFluidAmount;
        this.ingredients = ingredients;
        this.outputFluid = outputFluid;
        this.inputFluid = inputFluid;
        this.temperature = temperature;
        this.luminosity = luminosity;
        this.time = time;
        this.bacteriaInput = bacteriaInput;
        this.bacteriaOutput = bacteriaOutput;
        this.bacteriaOutputAmount = bacteriaOutputAmount;
    }

    public boolean matches(RecipeInput inventory, Level level) {
        return inventory.size() >= 4 &&
                ingredients.get(0).test(inventory.getItem(0)) &&
                ingredients.get(1).test(inventory.getItem(1)) &&
                ingredients.get(2).test(inventory.getItem(2)) &&
                ingredients.get(3).test(inventory.getItem(3));
    }

    public int getLuminosity() {
        return luminosity;
    }

    public int getTemperature() {
        return temperature;
    }

    public BacteriaType getBacteria_input() {
        return BacteriaType.getBacteriaFromName(bacteriaInput);
    }

    public BacteriaType getBacteria_output() {
        return BacteriaType.getBacteriaFromName(bacteriaOutput);
    }

    public int getBacteria_output_amount() {
        return bacteriaOutputAmount;
    }

    public int getTime() {
        return time;
    }

    public ItemStack assemble(RecipeInput inventory) {
        return outputItem.get().copy();
    }

    public Fluid getInputFluid() {
        return inputFluid;
    }

    public long getMinFluidAmount() {
        return minFluidAmount;
    }

    public Fluid getOutputFluid() {
        return outputFluid;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputItem.get();
    }

    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(ingredients);
        return list;
    }

    public boolean isSpecial() {
        return true;
    }

    public ItemStack getToastSymbol() {
        return ModBlocks.INDUSTRIAL_FERMENTER_ITEM.get().getDefaultInstance();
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

    public static class Type implements RecipeType<FermentingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "fermenting";
    }

    public static class Serializer {
        public static final String ID = "fermenting";

        private static final MapCodec<FermentingRecipe> CODEC = RecipeCodecs.json(json -> new FermentingRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 4),
                FluidStack.getFluidFromString(GsonHelper.getAsString(json, "fluid_input", "empty")),
                GsonHelper.getAsLong(json, "min_fluid_amount", 0),
                GrindingRecipe.Serializer.outputFromJson(GsonHelper.getAsJsonObject(json, "output")),
                FluidStack.getFluidFromString(GsonHelper.getAsString(json, "fluid_output", "empty")),
                GsonHelper.getAsInt(json, "temperature", 25),
                GsonHelper.getAsInt(json, "luminosity", 7),
                GsonHelper.getAsInt(json, "time", 60),
                GsonHelper.getAsString(json, "bacteria_input", "null"),
                GsonHelper.getAsString(json, "bacteria_output", "null"),
                GsonHelper.getAsInt(json, "bacteria_output_amount", 300)));
        private static final StreamCodec<RegistryFriendlyByteBuf, FermentingRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.ingredients);
                    RecipeCodecs.writeItem(buf, recipe.outputItem);
                    buf.writeUtf(BuiltInRegistries.FLUID.getKey(recipe.inputFluid).toString());
                    buf.writeVarLong(recipe.minFluidAmount);
                    buf.writeUtf(BuiltInRegistries.FLUID.getKey(recipe.outputFluid).toString());
                    buf.writeVarInt(recipe.temperature);
                    buf.writeVarInt(recipe.luminosity);
                    buf.writeVarInt(recipe.time);
                    buf.writeUtf(recipe.bacteriaInput);
                    buf.writeUtf(recipe.bacteriaOutput);
                    buf.writeVarInt(recipe.bacteriaOutputAmount);
                },
                buf -> {
                    NonNullList<Ingredient> inputs = RecipeCodecs.readIngredients(buf);
                    RecipeStack output = RecipeCodecs.readStack(buf);
                    Fluid inputFluid = FluidStack.getFluidFromString(buf.readUtf());
                    long minFluidAmount = buf.readVarLong();
                    Fluid outputFluid = FluidStack.getFluidFromString(buf.readUtf());
                    int temperature = buf.readVarInt();
                    int luminosity = buf.readVarInt();
                    int time = buf.readVarInt();
                    return new FermentingRecipe(inputs, inputFluid, minFluidAmount, output, outputFluid,
                            temperature, luminosity, time, buf.readUtf(), buf.readUtf(), buf.readVarInt());
                });

        public static final RecipeSerializer<FermentingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<FermentingRecipe> INSTANCE = HOLDER;
    }
}
