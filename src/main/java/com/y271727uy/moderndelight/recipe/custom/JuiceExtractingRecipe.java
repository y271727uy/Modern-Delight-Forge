package com.y271727uy.moderndelight.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.RecipeCodecs;
import com.y271727uy.moderndelight.recipe.RecipeStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class JuiceExtractingRecipe implements Recipe<RecipeInput> {
    final int progress;
    final RecipeStack output;
    final NonNullList<Ingredient> input;
    final Item container;

    public JuiceExtractingRecipe(NonNullList<Ingredient> ingredients, RecipeStack itemStack, int progress, Item container) {
        this.output = itemStack;
        this.input = ingredients;
        this.progress = progress;
        this.container = container;
    }

    public ItemStack getOutput() {
        return output.get();
    }

    public boolean matches(RecipeInput inventory, Level world) {
        net.minecraft.world.entity.player.StackedItemContents recipeMatcher = new net.minecraft.world.entity.player.StackedItemContents();
        int i = 0;
        for (int j = 0; j < inventory.size(); ++j) {
            ItemStack itemStack = inventory.getItem(j);
            if (!itemStack.isEmpty()) {
                ++i;
                recipeMatcher.accountStack(itemStack, 1);
            }
        }
        return i == this.input.size() && recipeMatcher.canCraft(this.input, null);
    }

    public ItemStack assemble(RecipeInput inventory) {
        return output.get().copy();
    }

    public ItemStack getToastSymbol() {
        return ModBlocks.JUICE_EXTRACTOR.get().asItem().getDefaultInstance();
    }

    public int getProgress() {
        return progress;
    }

    public Item getContainer() {
        return container;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return output.get();
    }

    public NonNullList<Ingredient> getIngredients() {
        return input;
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

    public static class Type implements RecipeType<JuiceExtractingRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "juice_extracting";
    }

    public static class Serializer {
        public static final String ID = "juice_extracting";

        private static final MapCodec<JuiceExtractingRecipe> CODEC = RecipeCodecs.json(json -> new JuiceExtractingRecipe(
                RecipeCodecs.ingredients(json, "ingredients", 4),
                RecipeCodecs.itemStack(GsonHelper.getAsJsonObject(json, "output")),
                GsonHelper.getAsInt(json, "progress", 200),
                getItemFromString(GsonHelper.getAsString(json, "container"))));
        private static final StreamCodec<RegistryFriendlyByteBuf, JuiceExtractingRecipe> STREAM_CODEC = RecipeCodecs.stream(
                (buf, recipe) -> {
                    RecipeCodecs.writeIngredients(buf, recipe.input);
                    RecipeCodecs.writeItem(buf, recipe.output);
                    buf.writeVarInt(recipe.progress);
                    buf.writeUtf(BuiltInRegistries.ITEM.getKey(recipe.container).toString());
                },
                buf -> new JuiceExtractingRecipe(RecipeCodecs.readIngredients(buf), RecipeCodecs.readStack(buf),
                        buf.readVarInt(), getItemFromString(buf.readUtf())));

        public static Item getItemFromString(String string) {
            Item item = RecipeCodecs.item(string);
            if (item == Items.AIR) {
                ModernDelightMain.LOGGER.error("Unknown item '{}'", string);
                return Items.GLASS_BOTTLE;
            }
            return item;
        }

        public static final RecipeSerializer<JuiceExtractingRecipe> HOLDER = new RecipeSerializer<>(CODEC, STREAM_CODEC);
        public static final RecipeSerializer<JuiceExtractingRecipe> INSTANCE = HOLDER;
    }
}
