package com.y271727uy.moderndelight.compat.emi.recipe;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.custom.CuisineRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EMICuisineRecipe implements EmiRecipe {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/compats/cuisine.png");
    public static final EmiStack WORKSTATION = EmiStack.of(ModBlocks.CUISINE_TABLE.get());
    public static final EmiRecipeCategory CATEGORY
            = new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "cuisine"), WORKSTATION);

    private final ResourceLocation id;
    private final List<EmiIngredient> input;
    private final List<EmiStack> output;

    public EMICuisineRecipe(net.minecraft.world.item.crafting.RecipeHolder<CuisineRecipe> holder) {
        CuisineRecipe recipe = holder.value();
        this.id = holder.id();
        List<EmiIngredient> inputs = new ArrayList<>();
        for (net.minecraft.world.item.crafting.Ingredient ingredient : recipe.getIngredients()){
            inputs.add(EmiIngredient.of(ingredient));
        }
        this.input = inputs;
        this.output = List.of(EmiStack.of(recipe.getOutput()));
    }
    public EmiRecipeCategory getCategory() {
        return CATEGORY;
    }

    public @Nullable ResourceLocation getId() {
        return id;
    }

    public List<EmiIngredient> getInputs() {
        return input;
    }

    public List<EmiStack> getOutputs() {
        return output;
    }

    public int getDisplayWidth() {
        return 150;
    }

    public int getDisplayHeight() {
        return 51;
    }

    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 63,27);
        widgets.addSlot(input.get(0), 39, 28);
        widgets.addSlot(input.get(1), 39, 7);

        widgets.addSlot(output.get(0), 94, 28).recipeContext(this);
    }

}
