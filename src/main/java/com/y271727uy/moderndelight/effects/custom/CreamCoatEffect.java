package com.y271727uy.moderndelight.effects.custom;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class CreamCoatEffect extends MobEffect {
    private static final String ARMOR_UUID = "a3f1c2d4-5b6e-4f70-8a91-0b1c2d3e4f50";

    public CreamCoatEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF3E7D3);
        this.addAttributeModifier(Attributes.ARMOR, ResourceLocation.fromNamespaceAndPath("moderndelight", "effect.cream_coat.armor"), 1.0, AttributeModifier.Operation.ADD_VALUE);
    }

    public static float getFallDamageReduction(int amplifier) {
        return Math.min(0.80F + 0.05F * amplifier, 1.0F);
    }
}
