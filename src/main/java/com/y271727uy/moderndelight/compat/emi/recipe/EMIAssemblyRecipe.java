package com.y271727uy.moderndelight.compat.emi.recipe;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.custom.AssemblyRecipe;
import com.y271727uy.moderndelight.tag.TagKeys;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EMIAssemblyRecipe implements EmiRecipe {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/compats/assembly.png");
    public static final EmiStack WORKSTATION = EmiStack.of(ModBlocks.ELECTRICIANS_DESK.get());
    public static final EmiRecipeCategory CATEGORY
            = new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "assembly"), WORKSTATION);

    private final ResourceLocation id;
    private final List<EmiIngredient> input;
    private final List<EmiStack> output;

    public EMIAssemblyRecipe(net.minecraft.world.item.crafting.RecipeHolder<AssemblyRecipe> holder) {
        AssemblyRecipe recipe = holder.value();
        this.id = holder.id();
        List<EmiIngredient> inputs = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()){
            inputs.add(EmiIngredient.of(ingredient));
        }
        inputs.add(EmiIngredient.of(Ingredient.of(Items.PAPER)));
        inputs.add(EmiIngredient.of(Ingredient.of(Items.INK_SAC,Items.GLOW_INK_SAC,Items.BLACK_DYE)));
        this.input = inputs;
        this.output = List.of(EmiStack.of(recipe.getResultItem(null)));
    }
    @Override
    public EmiRecipeCategory getCategory() {
        return CATEGORY;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return input;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return output;
    }

    @Override
    public int getDisplayWidth() {
        return 150;
    }

    @Override
    public int getDisplayHeight() {
        return 53;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 72,18);
        widgets.addSlot(input.get(0), 12, 9);
        widgets.addSlot(input.get(1), 30, 9);
        widgets.addSlot(input.get(2), 48, 9);
        widgets.addSlot(input.get(3), 12, 27);
        widgets.addSlot(input.get(4), 30, 27);
        widgets.addSlot(input.get(5), 48, 27);
        widgets.addSlot(EmiIngredient.of(Ingredient.of(Items.PAPER)), 123, 9);
        widgets.addSlot(EmiIngredient.of(TagKeys.INKS), 123, 27);

        widgets.addSlot(output.get(0), 102, 18).recipeContext(this);
    }

}
