package com.y271727uy.moderndelight.mixin;

import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import com.y271727uy.moderndelight.effects.custom.GutFloraEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    /** Gut flora: less exhaustion. Forge 47 has no exhaustion event, hence the mixin. */
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float moderndelight$reduceExhaustion(float exhaustion) {
        MobEffectInstance gutFlora = ((Player) (Object) this).getEffect(ModEffectsAndPotions.GUT_FLORA.get());
        if (gutFlora == null || exhaustion <= 0.0F) {
            return exhaustion;
        }
        return exhaustion * GutFloraEffect.getExhaustionMultiplier(gutFlora.getAmplifier());
    }
}
