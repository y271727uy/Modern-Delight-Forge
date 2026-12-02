package com.y271727uy.moderndelight.util.registry_util;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;

public class ModDamageTypes {
    public static final net.minecraft.resources.ResourceKey<DamageType> ELECTROSHOCK = net.minecraft.resources.ResourceKey.create(
            Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "electroshock"));
    public static final net.minecraft.resources.ResourceKey<DamageType> TURNED_TO_ASHES = net.minecraft.resources.ResourceKey.create(
            Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "turned_to_ashes"));
    public static final net.minecraft.resources.ResourceKey<DamageType> SCALDED = net.minecraft.resources.ResourceKey.create(
            Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "scalded"));
    public static final net.minecraft.resources.ResourceKey<DamageType> MOUTH_AFIRE = net.minecraft.resources.ResourceKey.create(
            Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "mouth_afire"));
    public static DamageSource of(Level world, net.minecraft.resources.ResourceKey<DamageType> key) {
        return new DamageSource(world.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
    }
}
