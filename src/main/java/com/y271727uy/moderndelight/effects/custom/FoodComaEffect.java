package com.y271727uy.moderndelight.effects.custom;

import com.y271727uy.moderndelight.util.EffectScheduler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

public class FoodComaEffect extends MobEffect {
    public FoodComaEffect() {
        super(MobEffectCategory.HARMFUL, 0x6B5B95);
    }

    @Override
    public void addAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
        if (!entity.level().isClientSide() && entity instanceof ServerPlayer player) {
            player.setSprinting(false);
            // A new coma starts: clear any "interrupted" mark left over from the previous one.
            EffectScheduler.clearComaInterrupted(player.getUUID());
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
            EffectScheduler.scheduleComaWellFed(player);
        }
    }
}
