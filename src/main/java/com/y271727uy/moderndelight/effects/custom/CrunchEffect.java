package com.y271727uy.moderndelight.effects.custom;
import net.minecraft.resources.ResourceLocation;

import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import com.y271727uy.moderndelight.util.FoodEffectDispatcher;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class CrunchEffect extends MobEffect {
    private static final String ATTACK_DAMAGE_UUID = "b4e2d3c5-6a7f-4081-9b02-1c2d3e4f5061";

    public CrunchEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xD9A441);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("moderndelight", "effect.crunch.attack_damage"), 2.0, AttributeModifier.Operation.ADD_VALUE);
    }

    public static void consumeHunger(LivingEntity attacker, LivingEntity target, Level level) {
        int crunchLevel = FoodEffectDispatcher.getLevel(attacker, ModEffectsAndPotions.CRUNCH);
        if (crunchLevel <= 0) {
            return;
        }
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 0.8F, 0.6F);
        if (attacker instanceof Player player) {
            player.causeFoodExhaustion(2.0F * crunchLevel);
        }
    }
}
