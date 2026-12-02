package com.y271727uy.moderndelight.compat.emi.recipe;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.custom.FermentingRecipe;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class EMIFermentingRecipe implements EmiRecipe {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/compats/fermenting.png");
    public static final EmiStack WORKSTATION = EmiStack.of(ModBlocks.INDUSTRIAL_FERMENTER_ITEM.get());
    public static final EmiRecipeCategory CATEGORY =
            new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "fermenting"), WORKSTATION);

    private final List<EmiIngredient> input;
    private final List<EmiStack> output;
    private final ResourceLocation id;
    private final int time;
    private final int luminosity;
    private final int temperature;
    private final BacteriaType inputBacteria;
    private final BacteriaType outputBacteria;
    private final int outputBacteriaCFU;

    public EMIFermentingRecipe(net.minecraft.world.item.crafting.RecipeHolder<FermentingRecipe> holder) {
        FermentingRecipe recipe = holder.value();
        List<EmiIngredient> inputs = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            // A barrier ingredient means "this slot must stay empty".
            inputs.add(ingredient.test(Items.BARRIER.getDefaultInstance()) ? EmiStack.EMPTY : EmiIngredient.of(ingredient));
        }
        while (inputs.size() < 4) {
            inputs.add(EmiStack.EMPTY);
        }
        Fluid inputFluid = recipe.getInputFluid();
        inputs.add(inputFluid == Fluids.EMPTY ? EmiStack.EMPTY
                : EmiStack.of(inputFluid, Math.max(1, FluidStack.convertDropletsToMb(recipe.getMinFluidAmount()))));
        this.input = inputs;

        ItemStack outputItem = recipe.getResultItem(null);
        Fluid outputFluid = recipe.getOutputFluid();
        this.output = List.of(
                outputItem.isEmpty() || outputItem.is(Items.BARRIER) ? EmiStack.EMPTY : EmiStack.of(outputItem),
                outputFluid == Fluids.EMPTY ? EmiStack.EMPTY : EmiStack.of(outputFluid, 1000));
        this.id = holder.id();
        this.time = recipe.getTime();
        this.luminosity = recipe.getLuminosity();
        this.temperature = recipe.getTemperature();
        this.inputBacteria = recipe.getBacteria_input();
        this.outputBacteria = recipe.getBacteria_output();
        this.outputBacteriaCFU = recipe.getBacteria_output_amount();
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
        return 151;
    }

    @Override
    public int getDisplayHeight() {
        return 72;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(TEXTURE, 5, 5, 143, 64, 4, 4);
        widgets.addSlot(input.get(0), 11, 11);
        widgets.addSlot(input.get(1), 29, 11);
        widgets.addSlot(input.get(2), 11, 29);
        widgets.addSlot(input.get(3), 29, 29);
        widgets.addSlot(input.get(4), 20, 49);

        widgets.addTooltipText(List.of(Component.translatable(TextUtil.FERMENTATION_TIME).append(" " + time + " s")), 49, 6, 18, 18);
        widgets.addTooltipText(List.of(Component.translatable(TextUtil.FERMENTATION_LIGHT).append(" " + luminosity)), 67, 6, 18, 18);
        widgets.addTooltipText(List.of(Component.translatable(TextUtil.FERMENTATION_TEMP).append(" " + temperature + " ℃")), 85, 6, 18, 18);
        widgets.addTooltipText(List.of(Component.translatable(inputBacteria != null ? inputBacteria.getTranslationKey() : TextUtil.NO_BACTRIA)),
                68, 35, 15, 15);
        if (outputBacteria != null) {
            MutableComponent cfu = Component.literal(outputBacteriaCFU + " ").withStyle(ChatFormatting.GRAY);
            cfu.append(Component.literal("CFU").withStyle(ChatFormatting.DARK_GRAY));
            widgets.addTooltipText(List.of(Component.translatable(outputBacteria.getTranslationKey()), cfu), 97, 36, 13, 13);
        } else {
            widgets.addTooltipText(List.of(Component.translatable(TextUtil.NO_BACTRIA)), 97, 36, 15, 15);
        }
        widgets.addSlot(output.get(0), 119, 20).recipeContext(this);
        widgets.addSlot(output.get(1), 119, 49).recipeContext(this);
    }
}
