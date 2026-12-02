package com.y271727uy.moderndelight.compat.emi;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.compat.emi.recipe.*;
import com.y271727uy.moderndelight.recipe.custom.*;
import com.y271727uy.moderndelight.screen.ModScreenHandlers;
import com.y271727uy.moderndelight.screen.custom.*;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;

@EmiEntrypoint
public class ModernDelightEMIPlugin implements EmiPlugin {

    public void register(EmiRegistry registry) {
        registry.addCategory(EMIMixWithWaterRecipe.CATEGORY);
        registry.addCategory(EMIWhiskingRecipe.CATEGORY);
        registry.addCategory(EMIAssemblyRecipe.CATEGORY);
        registry.addCategory(EMIBakingTrayRecipe.CATEGORY);
        registry.addCategory(EMIBiogasFermentationRecipe.CATEGORY);
        registry.addCategory(EMICuisineRecipe.CATEGORY);
        registry.addCategory(EMIDeepFryingRecipe.CATEGORY);
        registry.addCategory(EMIFreezingRecipe.CATEGORY);
        registry.addCategory(EMIBakingRecipe.CATEGORY);
        registry.addCategory(EMIPizzaRecipe.CATEGORY);
        registry.addCategory(EMISteamingRecipe.CATEGORY);
        registry.addCategory(EMISteamingElectricRecipe.CATEGORY);
        registry.addCategory(EMIAdvanceFurnaceRecipe.CATEGORY);
        registry.addCategory(EMIOvenRecipe.CATEGORY);
        registry.addCategory(EMIWoodenBasinRecipe.CATEGORY);
        registry.addCategory(EMIIceCreamRecipe.CATEGORY);
        registry.addCategory(EMIJuiceExtractingRecipe.CATEGORY);
        registry.addCategory(EMIInstantNoodlesMakingRecipe.CATEGORY);
        registry.addCategory(EMIGrindingRecipe.CATEGORY);
        registry.addCategory(EMIFermentingRecipe.CATEGORY);

        registry.addWorkstation(EMIMixWithWaterRecipe.CATEGORY, EMIMixWithWaterRecipe.WORKSTATION);
        registry.addWorkstation(EMIWhiskingRecipe.CATEGORY, EMIWhiskingRecipe.WORKSTATION);
        registry.addWorkstation(EMIAssemblyRecipe.CATEGORY, EMIAssemblyRecipe.WORKSTATION);

        registry.addWorkstation(EMIBakingTrayRecipe.CATEGORY, EMIBakingTrayRecipe.WORKSTATION);
        registry.addWorkstation(EMIBakingTrayRecipe.CATEGORY, EmiStack.of(ModBlocks.GAS_CANISTER.get()));
        registry.addWorkstation(EMIBakingTrayRecipe.CATEGORY, EmiStack.of(ModBlocks.GAS_COOKING_STOVE.get()));

        registry.addWorkstation(EMIBiogasFermentationRecipe.CATEGORY, EMIBiogasFermentationRecipe.WORKSTATION);
        registry.addWorkstation(EMIBiogasFermentationRecipe.CATEGORY, EmiStack.of(ModBlocks.BIOGAS_DIGESTER_IO.get()));

        registry.addWorkstation(EMICuisineRecipe.CATEGORY, EMICuisineRecipe.WORKSTATION);

        registry.addWorkstation(EMIDeepFryingRecipe.CATEGORY, EMIDeepFryingRecipe.WORKSTATION);
        registry.addWorkstation(EMIDeepFryingRecipe.CATEGORY, EmiStack.of(ModBlocks.GAS_CANISTER.get()));

        registry.addWorkstation(EMIFreezingRecipe.CATEGORY, EMIFreezingRecipe.WORKSTATION);

        registry.addWorkstation(EMIBakingRecipe.CATEGORY, EMIBakingRecipe.WORKSTATION);
        registry.addWorkstation(EMIBakingRecipe.CATEGORY, EmiStack.of(ModBlocks.GAS_CANISTER.get()));
        registry.addWorkstation(EMIBakingRecipe.CATEGORY, EmiStack.of(ModBlocks.GAS_COOKING_STOVE.get()));

        registry.addWorkstation(EMISteamingElectricRecipe.CATEGORY, EmiStack.of(ModBlocks.ELECTRIC_STEAMER.get()));
        registry.addWorkstation(EMISteamingRecipe.CATEGORY, EmiStack.of(ModBlocks.BAMBOO_COVER.get()));
        registry.addWorkstation(EMISteamingRecipe.CATEGORY, EMISteamingRecipe.WORKSTATION);
        registry.addWorkstation(EMISteamingRecipe.CATEGORY, EmiStack.of(Blocks.CAULDRON));
        registry.addWorkstation(EMISteamingRecipe.CATEGORY, EmiStack.of(ModBlocks.GAS_CANISTER.get()));
        registry.addWorkstation(EMISteamingRecipe.CATEGORY, EmiStack.of(ModBlocks.GAS_COOKING_STOVE.get()));

        registry.addWorkstation(EMIWoodenBasinRecipe.CATEGORY, EMIWoodenBasinRecipe.WORKSTATION);
        registry.addWorkstation(EMIIceCreamRecipe.CATEGORY, EMIIceCreamRecipe.WORKSTATION);
        registry.addWorkstation(EMIJuiceExtractingRecipe.CATEGORY, EMIJuiceExtractingRecipe.WORKSTATION);
        registry.addWorkstation(EMIInstantNoodlesMakingRecipe.CATEGORY, EMIInstantNoodlesMakingRecipe.WORKSTATION);
        registry.addWorkstation(EMIFermentingRecipe.CATEGORY, EMIFermentingRecipe.WORKSTATION);

        registry.addRecipeHandler(ModScreenHandlers.ELECTRICIANS_DESK_SCREEN_HANDLER.get(), new StandardMenuRecipeHandler<>(EMIAssemblyRecipe.CATEGORY, 8, 0, 1, 2, 3, 4, 5, 6, 7));
        registry.addRecipeHandler(ModScreenHandlers.CUISINE_TABLE_SCREEN_HANDLER.get(), new StandardMenuRecipeHandler<>(EMICuisineRecipe.CATEGORY, 2, 0, 1));
        registry.addRecipeHandler(ModScreenHandlers.FREEZER_SCREEN_HANDLER.get(), new StandardMenuRecipeHandler<>(EMIFreezingRecipe.CATEGORY, 4, 0, 1, 2));
        registry.addRecipeHandler(ModScreenHandlers.OVEN_SCREEN_HANDLER.get(), new StandardMenuRecipeHandler<>(EMIBakingRecipe.CATEGORY, 5, 0, 1, 2, 3));
        registry.addRecipeHandler(ModScreenHandlers.ELECTRIC_STEAMER_SCREEN_HANDLER.get(), new StandardMenuRecipeHandler<>(EMISteamingElectricRecipe.CATEGORY, 12, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11));

        RecipeManager manager = registry.getServer().getRecipeManager();
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == MixWithWaterRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIMixWithWaterRecipe(holder));
        }
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == WhiskingRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIWhiskingRecipe(holder));
        }
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == AssemblyRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIAssemblyRecipe(holder));
        }
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == RecipeType.CAMPFIRE_COOKING).toList()) {
            registry.addRecipe(new EMIBakingTrayRecipe(holder.value()));
        }
        registry.addRecipe(new EMIBiogasFermentationRecipe());
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == CuisineRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMICuisineRecipe(holder));
        }
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == DeepFryingRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIDeepFryingRecipe(holder));
        }
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == FreezingRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIFreezingRecipe(holder));
        }
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == BakingRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIBakingRecipe(holder));
        }
        registry.addRecipe(new EMIPizzaRecipe());
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == SteamingRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMISteamingRecipe(holder));
            registry.addRecipe(new EMISteamingElectricRecipe(holder));
        }
        registry.addRecipe(new EMIAdvanceFurnaceRecipe());
        registry.addRecipe(new EMIOvenRecipe());
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == SqueezeRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIWoodenBasinRecipe(holder));
        }
        registry.addRecipe(new EMIIceCreamRecipe());
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == JuiceExtractingRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIJuiceExtractingRecipe(holder));
        }
        registry.addRecipe(new EMIInstantNoodlesMakingRecipe());
        for (var holder : manager.getRecipes().stream().filter(h -> h.value().getType() == GrindingRecipe.Type.INSTANCE).toList()) {
            registry.addRecipe(new EMIGrindingRecipe(holder));
        }
        for (FermentingRecipe recipe
                : manager.getAllRecipesFor(FermentingRecipe.Type.INSTANCE)) {
            registry.addRecipe(new EMIFermentingRecipe(recipe));
        }
    }
}
