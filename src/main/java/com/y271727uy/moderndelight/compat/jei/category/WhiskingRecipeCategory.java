package com.y271727uy.moderndelight.compat.jei.category;

import net.minecraft.world.item.crafting.display.SlotDisplay;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.custom.WhiskingRecipe;
import com.y271727uy.moderndelight.tag.TagKeys;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class WhiskingRecipeCategory implements IRecipeCategory<WhiskingRecipe> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/compats/glass_bowl.png");
    public static final RecipeType<WhiskingRecipe> TYPE = RecipeType.create(ModernDelightMain.MOD_ID, "whisking", WhiskingRecipe.class);
    private final IDrawable background;
    private final IDrawable icon;

    public WhiskingRecipeCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(150, 55);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.GLASS_BOWL.get()));
    }

    public RecipeType<WhiskingRecipe> getRecipeType() { return TYPE; }
    public Component getTitle() { return Component.translatable("emi.category.moderndelight.whisking"); }
    public IDrawable getBackground() { return background; }
    public IDrawable getIcon() { return icon; }

    public void setRecipe(IRecipeLayoutBuilder builder, WhiskingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 28, 6)
                .add(new SlotDisplay.TagSlotDisplay(TagKeys.WHISKS));
        builder.addSlot(RecipeIngredientRole.INPUT, 47, 24)
                .addIngredients(recipe.getIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 102, 21)
                .addItemStack(recipe.getOutput());
    }


    @Override public int getWidth() { return 150; }
    @Override public int getHeight() { return 55; }
}
