package com.y271727uy.moderndelight.effects.custom;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class GutFloraEffect extends MobEffect {
    public GutFloraEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9CCB86);
    }

    public static float getExhaustionMultiplier(int amplifier) {
        int level = amplifier + 1;
        return Math.max(0.5F, 0.75F - 0.05F * (level - 1));
    }
}
