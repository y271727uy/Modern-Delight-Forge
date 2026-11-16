package com.y271727uy.moderndelight.mixin;

import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import com.y271727uy.moderndelight.util.FoodEffectDispatcher;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /** Umami: newly gained beneficial effects last longer. */
    @ModifyVariable(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private MobEffectInstance moderndelight$extendBeneficialEffect(MobEffectInstance effect) {
        return FoodEffectDispatcher.modifyAddedEffect((LivingEntity) (Object) this, effect);
    }

    /** Sticky: no jumping at all. */
    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void moderndelight$preventStickyJump(CallbackInfo ci) {
        if (((LivingEntity) (Object) this).hasEffect(ModEffectsAndPotions.STICKY.get())) {
            ci.cancel();
        }
    }

    /** Food coma: players can't start sprinting. */
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void moderndelight$preventFoodComaSprinting(boolean sprinting, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (sprinting && entity instanceof Player && entity.hasEffect(ModEffectsAndPotions.FOOD_COMA.get())) {
            ci.cancel();
        }
    }
}
