package com.y271727uy.moderndelight.recipe.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

public class FermentingRecipe implements Recipe<SimpleContainer> {
    private final ResourceLocation id;
    private final ItemStack outputItem;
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

    public FermentingRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, Fluid inputFluid, long minFluidAmount,
                            ItemStack outputItem, Fluid outputFluid,
                            int temperature, int luminosity, int time,
                            String bacteriaInput, String bacteriaOutput, int bacteriaOutputAmount) {
        this.id = id;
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

    @Override
    public boolean matches(SimpleContainer inventory, Level level) {
        return ingredients.get(0).test(inventory.getItem(0)) &&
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

    @Override
    public ItemStack assemble(SimpleContainer inventory, RegistryAccess registryAccess) {
        return outputItem.copy();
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

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return outputItem;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(ingredients);
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return ModBlocks.INDUSTRIAL_FERMENTER_ITEM.get().getDefaultInstance();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<FermentingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "fermenting";
    }

    public static class Serializer implements RecipeSerializer<FermentingRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "fermenting";

        @Override
        public FermentingRecipe fromJson(ResourceLocation id, JsonObject json) {
            ItemStack output = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "output"));
            JsonArray ingredients = GsonHelper.getAsJsonArray(json, "ingredients");
            String fluidOutput = GsonHelper.getAsString(json, "fluid_output", "empty");
            String fluidInput = GsonHelper.getAsString(json, "fluid_input", "empty");
            long minFluidAmount = GsonHelper.getAsLong(json, "min_fluid_amount", 0);
            NonNullList<Ingredient> inputs = NonNullList.withSize(4, Ingredient.EMPTY);
            for (int i = 0; i < inputs.size(); i++) {
                inputs.set(i, Ingredient.fromJson(ingredients.get(i)));
            }
            int temperature = GsonHelper.getAsInt(json, "temperature", 25);
            int luminosity = GsonHelper.getAsInt(json, "luminosity", 7);
            int time = GsonHelper.getAsInt(json, "time", 60);
            String bacteriaInput = GsonHelper.getAsString(json, "bacteria_input", "null");
            String bacteriaOutput = GsonHelper.getAsString(json, "bacteria_output", "null");
            int bacteriaOutputAmount = GsonHelper.getAsInt(json, "bacteria_output_amount", 300);
            return new FermentingRecipe(id, inputs, FluidStack.getFluidFromString(fluidInput), minFluidAmount,
                    output, FluidStack.getFluidFromString(fluidOutput),
                    temperature, luminosity, time, bacteriaInput, bacteriaOutput, bacteriaOutputAmount);
        }

        @Override
        public FermentingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            NonNullList<Ingredient> inputs = NonNullList.withSize(buf.readInt(), Ingredient.EMPTY);
            inputs.replaceAll(ignored -> Ingredient.fromNetwork(buf));
            ItemStack output = buf.readItem();
            String inputFluid = buf.readUtf();
            long minFluidAmount = buf.readLong();
            String outputFluid = buf.readUtf();
            int temperature = buf.readInt();
            int luminosity = buf.readInt();
            int time = buf.readInt();
            String bacteriaInput = buf.readUtf();
            String bacteriaOutput = buf.readUtf();
            int bacteriaOutputAmount = buf.readInt();
            return new FermentingRecipe(id, inputs, FluidStack.getFluidFromString(inputFluid), minFluidAmount,
                    output, FluidStack.getFluidFromString(outputFluid),
                    temperature, luminosity, time, bacteriaInput, bacteriaOutput, bacteriaOutputAmount);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, FermentingRecipe recipe) {
            buf.writeInt(recipe.ingredients.size());
            for (Ingredient ingredient : recipe.ingredients) {
                ingredient.toNetwork(buf);
            }
            buf.writeItem(recipe.outputItem);
            buf.writeUtf(BuiltInRegistries.FLUID.getKey(recipe.getInputFluid()).toString());
            buf.writeLong(recipe.getMinFluidAmount());
            buf.writeUtf(BuiltInRegistries.FLUID.getKey(recipe.getOutputFluid()).toString());
            buf.writeInt(recipe.getTemperature());
            buf.writeInt(recipe.getLuminosity());
            buf.writeInt(recipe.getTime());
            buf.writeUtf(recipe.bacteriaInput);
            buf.writeUtf(recipe.bacteriaOutput);
            buf.writeInt(recipe.getBacteria_output_amount());
        }
    }
}
