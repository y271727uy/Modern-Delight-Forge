package com.y271727uy.moderndelight.util.registry_util;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

public class ModDamageTypes {
    public static final ResourceKey<DamageType> ELECTROSHOCK = ResourceKey.create(
            Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "electroshock"));
    public static final ResourceKey<DamageType> TURNED_TO_ASHES = ResourceKey.create(
            Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "turned_to_ashes"));
    public static final ResourceKey<DamageType> SCALDED = ResourceKey.create(
            Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "scalded"));
    public static final ResourceKey<DamageType> MOUTH_AFIRE = ResourceKey.create(
            Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "mouth_afire"));
    public static DamageSource of(Level world, ResourceKey<DamageType> key) {
        return new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
    }
}
