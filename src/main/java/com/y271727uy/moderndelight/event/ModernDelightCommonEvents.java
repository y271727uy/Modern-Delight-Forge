package com.y271727uy.moderndelight.event;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.util.registry_util.ModBrewingRecipe;
import com.y271727uy.moderndelight.util.registry_util.ModCompostingChances;
import com.y271727uy.moderndelight.util.registry_util.ModFuels;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID)
public final class ModernDelightCommonEvents {
    private ModernDelightCommonEvents() {
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        // Register fuels, composting chances, and brewing recipes during common setup
        ModFuels.registerFuels();
        ModCompostingChances.registerCompostingChances();
        ModBrewingRecipe.registerModBrewingRecipe();
    }
}

