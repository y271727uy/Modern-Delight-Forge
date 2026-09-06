package com.y271727uy.moderndelight.recipe.custom;


import net.minecraft.core.registries.Registries;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.util.FluidStack;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

public class SqueezeRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final Identifier id;
    private final ItemStack outputItem;
    private final NonNullList<Ingredient> ingredients;
    private final FluidStack outputFluid;
    private final boolean isDanger;
    private final boolean doCreateFire;

    public SqueezeRecipe(Identifier id, NonNullList<Ingredient> ingredients, ItemStack outputItem, FluidStack outputFluid, boolean isDanger, boolean doCreateFire){
        this.id = id;
        this.outputItem = outputItem;
        this.ingredients = ingredients;
        this.outputFluid = outputFluid;
        this.isDanger = isDanger;
        this.doCreateFire = doCreateFire;
    }

    public SqueezeRecipe(NonNullList<Ingredient> ingredients, ItemStack outputItem) {
        this(Identifier.parse("moderndelight:generated"), ingredients, outputItem,
                new FluidStack(net.neoforged.neoforge.fluids.FluidStack.EMPTY, 0), false, false);
    }

    public ItemStack getOutput() {
        return outputItem;
    }

    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, Level level) {
        if (level.isClientSide()) {
            return false;
        }
        return !ingredients.isEmpty() && ingredients.get(0).test(inventory.getItem(0));
    }

    public boolean isDanger() {
        return isDanger;
    }

    public boolean doCreateFire() {
        return doCreateFire;
    }

    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory) {
        return outputItem.copy();
    }

    public FluidStack getOutputFluid() {
        return outputFluid;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider registryAccess) {
        return outputItem.copy();
    }

    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    public ItemStack getToastSymbol() {
        return ModBlocks.WOODEN_BASIN.get().asItem().getDefaultInstance();
    }


    public RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getSerializer() {
        return (RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeSerializer<?>) SqueezeRecipe.Serializer.INSTANCE;
    }

    public RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getType() {
        return SqueezeRecipe.Type.INSTANCE;
    }

    public boolean showNotification() {
        return true;
    }
    public String group() {
        return "";
    }
    public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
        return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
    }
    public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
        return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
    }
    public static class Type implements RecipeType<SqueezeRecipe>{
        private Type() {}
        public static final SqueezeRecipe.Type INSTANCE = new SqueezeRecipe.Type();
        public static final String ID  = "squeeze";
    }
    public static class Serializer {
        public static final com.mojang.serialization.MapCodec<SqueezeRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                SqueezeRecipe::getIngredients, SqueezeRecipe::getOutput, SqueezeRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, SqueezeRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        SqueezeRecipe::getIngredients, SqueezeRecipe::getOutput, SqueezeRecipe::new);
        public static final RecipeSerializer<SqueezeRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<?> INSTANCE = HOLDER;
        public static final String ID = "SqueezeRecipe";
    }
}

