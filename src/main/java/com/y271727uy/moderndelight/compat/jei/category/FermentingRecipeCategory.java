package com.y271727uy.moderndelight.compat.jei.category;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.recipe.custom.FermentingRecipe;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

public class FermentingRecipeCategory implements IRecipeCategory<FermentingRecipe> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "textures/gui/compats/fermenting.png");
    public static final RecipeType<FermentingRecipe> TYPE = RecipeType.create(ModernDelightMain.MOD_ID, "fermenting", FermentingRecipe.class);
    private static final int[][] INPUT_POS = {{11, 11}, {29, 11}, {11, 29}, {29, 29}};

    private final IDrawable icon;

    public FermentingRecipeCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.INDUSTRIAL_FERMENTER_ITEM.get()));
    }

    @Override public RecipeType<FermentingRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("emi.category.moderndelight.fermenting"); }
    @Override public int getWidth() { return 151; }
    @Override public int getHeight() { return 72; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FermentingRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.getIngredients();
        for (int i = 0; i < Math.min(4, ingredients.size()); i++) {
            Ingredient ingredient = ingredients.get(i);
            // A barrier ingredient means "this slot must stay empty".
            if (ingredient.test(Items.BARRIER.getDefaultInstance())) {
                continue;
            }
            builder.addSlot(RecipeIngredientRole.INPUT, INPUT_POS[i][0], INPUT_POS[i][1]).addIngredients(ingredient);
        }
        if (recipe.getInputFluid() != Fluids.EMPTY) {
            long mb = Math.max(1, FluidStack.convertDropletsToMb(recipe.getMinFluidAmount()));
            builder.addSlot(RecipeIngredientRole.INPUT, 20, 49)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, new net.neoforged.neoforge.fluids.FluidStack(recipe.getInputFluid(), (int) mb));
        }
        ItemStack output = recipe.getResultItem(Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.registryAccess() : null);
        if (!output.isEmpty() && !output.is(Items.BARRIER)) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 119, 20).addItemStack(output);
        }
        if (recipe.getOutputFluid() != Fluids.EMPTY) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 119, 49)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, new net.neoforged.neoforge.fluids.FluidStack(recipe.getOutputFluid(), 1000));
        }
    }

    @Override
    public void draw(FermentingRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 5, 5, 4, 4, 143, 64, 256, 256);
    }

    @Override
    public void getTooltip(ITooltipBuilder builder, FermentingRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        List<Component> tooltip = new ArrayList<>();
        if (in(mouseX, mouseY, 49, 6, 18, 18)) {
            tooltip.add(Component.translatable(TextUtil.FERMENTATION_TIME).append(" " + recipe.getTime() + " s"));
        } else if (in(mouseX, mouseY, 67, 6, 18, 18)) {
            tooltip.add(Component.translatable(TextUtil.FERMENTATION_LIGHT).append(" " + recipe.getLuminosity()));
        } else if (in(mouseX, mouseY, 85, 6, 18, 18)) {
            tooltip.add(Component.translatable(TextUtil.FERMENTATION_TEMP).append(" " + recipe.getTemperature() + " ℃"));
        } else if (in(mouseX, mouseY, 68, 35, 15, 15)) {
            BacteriaType input = recipe.getBacteria_input();
            tooltip.add(Component.translatable(input != null ? input.getTranslationKey() : TextUtil.NO_BACTRIA));
        } else if (in(mouseX, mouseY, 97, 36, 13, 13)) {
            BacteriaType output = recipe.getBacteria_output();
            if (output != null) {
                tooltip.add(Component.translatable(output.getTranslationKey()));
                MutableComponent cfu = Component.literal(recipe.getBacteria_output_amount() + " ").withStyle(ChatFormatting.GRAY);
                tooltip.add(cfu.append(Component.literal("CFU").withStyle(ChatFormatting.DARK_GRAY)));
            } else {
                tooltip.add(Component.translatable(TextUtil.NO_BACTRIA));
            }
        }
        builder.addAll(tooltip);
    }

    private static boolean in(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
