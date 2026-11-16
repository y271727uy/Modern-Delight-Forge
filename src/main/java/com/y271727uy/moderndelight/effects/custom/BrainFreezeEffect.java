package com.y271727uy.moderndelight.effects.custom;

import com.y271727uy.moderndelight.util.EffectScheduler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class BrainFreezeEffect extends MobEffect {
    public BrainFreezeEffect() {
        super(MobEffectCategory.HARMFUL, 0x7FB8D9);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
        if (!entity.level().isClientSide()) {
            MobEffectInstance self = entity.getEffect(this);
            if (self != null) {
                int duration = self.getDuration();
                // Deferred: adding effects while the effect map may be iterated would throw.
                EffectScheduler.schedule(server -> {
                    if (entity.isAlive()) {
                        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1));
                        entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, duration, 0));
                    }
                });
            }
        }
        super.addAttributeModifiers(entity, attributes, amplifier);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration == 1;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer player) {
            EffectScheduler.scheduleBrainFreezeFireResistance(player, 20 * 30 * (amplifier + 1));
        }
    }
}
