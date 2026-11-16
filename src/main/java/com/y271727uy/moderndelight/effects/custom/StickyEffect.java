package com.y271727uy.moderndelight.effects.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class StickyEffect extends MobEffect {
    private static final String MOVEMENT_SPEED_UUID = "d6a4f5e7-8c91-4a03-9d24-3e4f50617283";

    public StickyEffect() {
        super(MobEffectCategory.HARMFUL, 0xB4C92A);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                MOVEMENT_SPEED_UUID, -0.8, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public double getAttributeModifierValue(int amplifier, AttributeModifier modifier) {
        // Same slowdown regardless of level.
        return modifier.getAmount();
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.onGround()) {
            entity.setJumping(false);
            if (entity.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.FALLING_HONEY, entity.getX(), entity.getY(), entity.getZ(),
                        1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        super.applyEffectTick(entity, amplifier);
    }
}
