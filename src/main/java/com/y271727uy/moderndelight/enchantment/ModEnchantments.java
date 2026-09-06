package com.y271727uy.moderndelight.enchantment;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

public class ModEnchantments {
    public static final ResourceKey<Enchantment> FINE_GRINDING = ResourceKey.create(
            Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "fine_grinding"));

    public static void registerModEnchantments() {
        ModernDelightMain.LOGGER.info("Registering Mod Enchantments for {}", ModernDelightMain.MOD_ID);
    }
}
