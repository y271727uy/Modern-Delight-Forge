package com.y271727uy.moderndelight.compat.jei.category;

import net.minecraft.world.item.crafting.display.SlotDisplay;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.custom.AssemblyRecipe;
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
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class AssemblyRecipeCategory implements IRecipeCategory<AssemblyRecipe> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/compats/assembly.png");
    public static final RecipeType<AssemblyRecipe> TYPE = RecipeType.create(ModernDelightMain.MOD_ID, "assembly", AssemblyRecipe.class);
    private final IDrawable background;
    private final IDrawable icon;

    public AssemblyRecipeCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(150, 53);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.ELECTRICIANS_DESK.get()));
    }

    public RecipeType<AssemblyRecipe> getRecipeType() { return TYPE; }
    public Component getTitle() { return Component.translatable("emi.category.moderndelight.assembly"); }
    public IDrawable getBackground() { return background; }
    public IDrawable getIcon() { return icon; }

    public void setRecipe(IRecipeLayoutBuilder builder, AssemblyRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 13, 10)
                .addIngredients(recipe.getIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.INPUT, 31, 10)
                .addIngredients(recipe.getIngredients().get(1));
        builder.addSlot(RecipeIngredientRole.INPUT, 49, 10)
                .addIngredients(recipe.getIngredients().get(2));
        builder.addSlot(RecipeIngredientRole.INPUT, 13, 28)
                .addIngredients(recipe.getIngredients().get(3));
        builder.addSlot(RecipeIngredientRole.INPUT, 31, 28)
                .addIngredients(recipe.getIngredients().get(4));
        builder.addSlot(RecipeIngredientRole.INPUT, 49, 28)
                .addIngredients(recipe.getIngredients().get(5));
        builder.addSlot(RecipeIngredientRole.INPUT, 124, 10)
                .addItemStack(new ItemStack(Items.PAPER));
        builder.addSlot(RecipeIngredientRole.INPUT, 124, 28)
                .add(new SlotDisplay.TagSlotDisplay(TagKeys.INKS));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 103, 19)
                .addItemStack(recipe.getOutput());
    }


    @Override public int getWidth() { return 150; }
    @Override public int getHeight() { return 55; }
}
