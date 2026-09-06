package com.y271727uy.moderndelight.compat.jei.category;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.tag.TagKeys;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;

public class BakingTrayRecipeCategory implements IRecipeCategory<CampfireCookingRecipe> {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/compats/baking_tray.png");
    public static final RecipeType<CampfireCookingRecipe> TYPE = RecipeType.create(ModernDelightMain.MOD_ID, "baking_tray", CampfireCookingRecipe.class);
    private final IDrawable background;
    private final IDrawable icon;

    public BakingTrayRecipeCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(150, 73);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.BAKING_TRAY.get()));
    }

    public RecipeType<CampfireCookingRecipe> getRecipeType() { return TYPE; }
    public Component getTitle() { return Component.translatable("emi.category.moderndelight.stir_frying"); }
    public IDrawable getBackground() { return background; }
    public IDrawable getIcon() { return icon; }

    public void setRecipe(IRecipeLayoutBuilder builder, CampfireCookingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 38, 6)
                .addItemStack(net.minecraft.world.item.ItemStack.EMPTY);
        builder.addSlot(RecipeIngredientRole.INPUT, 38, 24)
                .addIngredients(Ingredient.of(ModBlocks.BAKING_TRAY.get()));
        builder.addSlot(RecipeIngredientRole.INPUT, 67, 44)
                .addItemStack(net.minecraft.world.item.ItemStack.EMPTY);
        builder.addSlot(RecipeIngredientRole.INPUT, 38, 53)
                .addIngredients(Ingredient.of(ModBlocks.GAS_COOKING_STOVE.get()));
        builder.addSlot(RecipeIngredientRole.INPUT, 20, 53)
                .addIngredients(Ingredient.of(ModBlocks.GAS_CANISTER.get()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 98, 6)
                .addItemStack(net.minecraft.world.item.ItemStack.EMPTY);
    }


    @Override public int getWidth() { return 150; }
    @Override public int getHeight() { return 55; }
}
