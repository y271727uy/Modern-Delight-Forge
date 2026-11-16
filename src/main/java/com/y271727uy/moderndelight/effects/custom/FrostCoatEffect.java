package com.y271727uy.moderndelight.effects.custom;

import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class FrostCoatEffect extends MobEffect {
    public FrostCoatEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9FD8E8);
    }

    public static void applyFrostCoatEffect(LivingEntity effectOwner, LivingEntity target, ServerLevel level) {
        MobEffectInstance frostCoat = effectOwner.getEffect(ModEffectsAndPotions.FROST_COAT.get());
        if (frostCoat == null || !target.isAlive()) {
            return;
        }
        int duration = 40 * (frostCoat.getAmplifier() + 1);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1), effectOwner);
        level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY(0.6), target.getZ(),
                6, 0.3, 0.35, 0.3, 0.02);
    }
}
