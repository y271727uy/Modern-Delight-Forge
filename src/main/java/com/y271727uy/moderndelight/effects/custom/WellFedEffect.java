package com.y271727uy.moderndelight.effects.custom;
import net.minecraft.resources.ResourceLocation;

import com.y271727uy.moderndelight.util.EffectScheduler;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class WellFedEffect extends MobEffect {
    private static final String MAX_HEALTH_UUID = "c5f3e4d6-7b80-4192-8c13-2d3e4f506172";

    public WellFedEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFC640);
        this.addAttributeModifier(Attributes.MAX_HEALTH, ResourceLocation.fromNamespaceAndPath("moderndelight", "effect.well_fed.max_health"), 2.0, AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide()) {
            int duration = 20 * 3 * (amplifier + 1);
            // Deferred: adding effects while the effect map may be iterated would throw.
            EffectScheduler.schedule(server -> {
                if (entity.isAlive()) {
                    entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, 0));
                }
            });
        }
        super.onEffectStarted(entity, amplifier);
    }
}
