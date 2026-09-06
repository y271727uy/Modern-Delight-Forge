package com.y271727uy.moderndelight.recipe.custom;


import net.minecraft.core.registries.Registries;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class JuiceExtractingRecipe implements Recipe<net.minecraft.world.item.crafting.RecipeInput> {
    private final Identifier id;
    final int progress;
    final ItemStack output;
    final NonNullList<Ingredient> input;
    final Item container;
    public JuiceExtractingRecipe(Identifier id, NonNullList<Ingredient> ingredients, ItemStack itemStack, int progress, Item container){
        this.id = id;
        this.output = itemStack;
        this.input = ingredients;
        this.progress = progress;
        this.container = container;
    }

    public JuiceExtractingRecipe(NonNullList<Ingredient> ingredients, ItemStack itemStack) {
        this(Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "juice_extracting"), ingredients, itemStack, 200, Items.GLASS_BOTTLE);
    }

    public ItemStack getOutput() {
        return output;
    }
    public boolean matches(net.minecraft.world.item.crafting.RecipeInput inventory, Level world) {
        StackedContents recipeMatcher = new StackedContents();
        int i = 0;
        for(int j = 0; j < inventory.size(); ++j) {
            ItemStack itemStack = inventory.getItem(j);
            if (!itemStack.isEmpty()) {
                ++i;
            }
        }
        return i == this.input.size();
    }
    public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput inventory) {
        return output.copy();
    }

    public ItemStack getToastSymbol() {
        return ModBlocks.JUICE_EXTRACTOR.get().asItem().getDefaultInstance();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }
    public int getProgress(){
        return progress;
    }

    public Item getContainer() {
        return container;
    }

    public ItemStack getResultItem(net.minecraft.core.HolderLookup.Provider registryManager) {
        return output;
    }
    public NonNullList<Ingredient> getIngredients() {
        return input;
    }


    public RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getSerializer() {
        return (RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeSerializer<?>) Serializer.HOLDER;
    }

    public RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getType() {
        return Type.INSTANCE;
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
    public static class Type implements RecipeType<JuiceExtractingRecipe>{
        private Type() {}
        public static final JuiceExtractingRecipe.Type INSTANCE = new JuiceExtractingRecipe.Type();
        public static final String ID  = "juice_extracting";
    }
    public static class Serializer {
        public static final com.mojang.serialization.MapCodec<JuiceExtractingRecipe> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                JuiceExtractingRecipe::getIngredients, JuiceExtractingRecipe::getOutput, JuiceExtractingRecipe::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, JuiceExtractingRecipe> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        JuiceExtractingRecipe::getIngredients, JuiceExtractingRecipe::getOutput, JuiceExtractingRecipe::new);
        public static final RecipeSerializer<JuiceExtractingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<?> INSTANCE = HOLDER;
        public static final String ID = "JuiceExtractingRecipe";
    }
}

