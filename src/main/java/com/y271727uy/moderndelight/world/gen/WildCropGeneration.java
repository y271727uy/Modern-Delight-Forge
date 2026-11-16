package com.y271727uy.moderndelight.world.gen;

import com.y271727uy.moderndelight.ModernDelightMain;

public class WildCropGeneration {
    public static void generate(){
        // Wild crops are data driven on Forge:
        // - features: data/moderndelight/worldgen/{configured,placed}_feature/wild_*.json (src/generated/resources)
        // - biomes:   data/moderndelight/forge/biome_modifier/add_wild_*.json (src/main/resources)

        ModernDelightMain.LOGGER.info("World generation setup for {} (use JSON files or BiomeModifiers)", ModernDelightMain.MOD_ID);
    }
}
