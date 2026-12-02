package com.y271727uy.moderndelight.effects.custom;

import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class StickyEffect extends MobEffect {
    private static final Identifier MOVEMENT_SPEED_ID =
            Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "effect.sticky");

    public StickyEffect() {
        super(MobEffectCategory.HARMFUL, 0xB4C92A);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED,
                MOVEMENT_SPEED_ID, -0.8, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(net.minecraft.server.level.ServerLevel serverLevel, LivingEntity entity, int amplifier) {
        if (entity.onGround()) {
            entity.setJumping(false);
            serverLevel.sendParticles(ParticleTypes.FALLING_HONEY, entity.getX(), entity.getY(), entity.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0);
        }
        return true;
    }
}
