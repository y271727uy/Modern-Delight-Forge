package com.y271727uy.moderndelight.effects.custom;

import com.y271727uy.moderndelight.util.registry_util.ModDamageTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class MouthAfireEffect extends MobEffect {
    public MouthAfireEffect() {
        super(MobEffectCategory.HARMFUL, 0xD64524);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(net.minecraft.server.level.ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return true;
        }
        double x = entity.getX();
        double y = entity.getEyeY() - 0.15;
        double z = entity.getZ();
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 1, 0.08, 0.06, 0.08, 0.005);
        level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.06, 0.04, 0.06, 0.005);
        if (entity.tickCount % 60 == 0) {
            float damage = amplifier + 1.0F;
            entity.hurt(ModDamageTypes.of(entity.level(), ModDamageTypes.MOUTH_AFIRE), damage);
        }
        return true;
    }
}
