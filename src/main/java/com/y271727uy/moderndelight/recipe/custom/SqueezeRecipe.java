package com.y271727uy.moderndelight.recipe.custom;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.MapCodec;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.RecipeCodecs;
import com.y271727uy.moderndelight.recipe.RecipeStack;
import com.y271727uy.moderndelight.util.FluidStack;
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

public class SqueezeRecipe implements Recipe<RecipeInput> {
    private final RecipeStack outputItem;
    private final NonNullList<Ingredient> ingredients;
    private final FluidStack outputFluid;
    private final boolean isDanger;
    private final boolean doCreateFire;
    private final float chance;

    public SqueezeRecipe(NonNullList<Ingredient> ingredients, RecipeStack outputItem, FluidStack outputFluid,
                         boolean isDanger, boolean doCreateFire, float chance) {
        this.outputItem = outputItem;
        this.ingredients = ingredients;
        this.outputFluid = outputFluid;
        this.isDanger = isDanger;
        this.doCreateFire = doCreateFire;
        this.chance = chance;
    }

    public ItemStack getOutput() {
        return outputItem.get();
    }

    /** Probability that the byproduct item is produced. */
    public float getChance() {
        return chance;
    }

    public boolean matches(RecipeInput inventory, Level level) {
        if (level.isClientSide()) {
            return false;
        }
        return !ingredients.isEmpty() && inventory.size() > 0 && ingredients.get(0).test(inventory.getItem(0));
    }

    public boolean isDanger() {
        return isDanger;
    }

    public boolean doCreateFire() {
        return doCreateFire;
    }

    public ItemStack assemble(RecipeInput inventory) {
        return outputItem.get().copy();
    }

    public FluidStack getOutputFluid() {
        return outputFluid;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputItem.get().copy();
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    public ItemStack getToastSymbol() {
        return ModBlocks.WOODEN_BASIN.get().asItem().getDefaultInstance();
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

    public static class Type implements RecipeType<SqueezeRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "squeeze";
    }

    public static class Serializer {
        public static final String ID = "squeeze";

        private static final MapCodec<SqueezeRecipe> CODEC = RecipeCodecs.json(json -> new SqueezeRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 1),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output")),
                getFluidFromJson(GsonHelper.getAsJsonObject(json, "fluid_output")),
                GsonHelper.getAsBoolean(json, "is_danger", false),
                GsonHelper.getAsBoolean(json, "do_create_fire", false),
                GsonHelper.getAsFloat(json, "chance", 1.0f)));
        private static final StreamCodec<RegistryFriendlyByteBuf, SqueezeRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.ingredients);
                    RecipeCodecs.writeItem(buf, recipe.outputItem);
                    buf.writeUtf(BuiltInRegistries.FLUID.getKey(recipe.outputFluid.getFluid()).toString());
                    buf.writeVarInt((int) recipe.outputFluid.getAmount());
                    buf.writeBoolean(recipe.isDanger);
                    buf.writeBoolean(recipe.doCreateFire);
                    buf.writeFloat(recipe.chance);
                },
                buf -> {
                    NonNullList<Ingredient> inputs = RecipeCodecs.readIngredients(buf);
                    RecipeStack output = RecipeCodecs.readStack(buf);
                    Fluid fluid = RecipeCodecs.fluid(buf.readUtf());
                    int amount = buf.readVarInt();
                    return new SqueezeRecipe(inputs, output, fluidStack(fluid, amount),
                            buf.readBoolean(), buf.readBoolean(), buf.readFloat());
                });

        /** Amounts in recipe files are in droplets, as on Fabric (81 droplets = 1 mB). */
        public static FluidStack getFluidFromJson(JsonObject json) {
            Fluid fluid = RecipeCodecs.fluid(GsonHelper.getAsString(json, "fluid"));
            int amount = GsonHelper.getAsInt(json, "amount", 9000);
            if (amount < 1) {
                throw new JsonSyntaxException("Invalid fluid amount count: " + amount);
            }
            return fluidStack(fluid, amount);
        }

        private static FluidStack fluidStack(Fluid fluid, int amount) {
            return new FluidStack(fluid, amount);
        }

        public static final RecipeSerializer<SqueezeRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<SqueezeRecipe> INSTANCE = HOLDER;
    }
}
