package com.y271727uy.moderndelight.effects.custom;

import com.y271727uy.moderndelight.util.EffectScheduler;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class VitaminCEffect extends MobEffect {
    public VitaminCEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF4C542);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
        if (!entity.level().isClientSide()) {
            // Deferred: removing effects while the effect map may be iterated would throw.
            EffectScheduler.schedule(server -> {
                entity.removeEffect(MobEffects.POISON);
                entity.removeEffect(MobEffects.WITHER);
            });
        }
        super.addAttributeModifiers(entity, attributes, amplifier);
    }
}
