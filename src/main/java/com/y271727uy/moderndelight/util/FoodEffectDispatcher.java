package com.y271727uy.moderndelight.util;

import com.y271727uy.moderndelight.advancement.ModCriteria;
import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import com.y271727uy.moderndelight.item.food.SeasoningItem;
import com.y271727uy.moderndelight.mixin.MobEffectInstanceAccessor;
import com.y271727uy.moderndelight.tag.TagKeys;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class FoodEffectDispatcher {
    private FoodEffectDispatcher() {
    }

    /** Called after an entity finishes eating {@code stack} (the stack as it was before being consumed). */
    public static void applyFoodEffects(ItemStack stack, LivingEntity targetEntity) {
        if (targetEntity.level().isClientSide()) {
            return;
        }
        Player player = targetEntity instanceof Player p ? p : null;
        for (Item item : SeasoningItem.getSeasonings(stack)) {
            if (!(item instanceof SeasoningItem seasoning)) {
                continue;
            }
            for (MobEffectInstance effect : seasoning.getEffects()) {
                if (effect == null) {
                    continue;
                }
                if (player != null && effect.getEffect() == ModEffectsAndPotions.CREAM_COAT.get()) {
                    applyCreamCoat(player, effect.getDuration(), effect.getAmplifier());
                } else {
                    targetEntity.addEffect(new MobEffectInstance(effect));
                }
            }
        }
        if (player == null) {
            return;
        }
        FoodProperties food = stack.getFoodProperties(player);
        if (food == null) {
            return;
        }
        // Umami
        boolean hadUmami = player.hasEffect(ModEffectsAndPotions.UMAMI.get());
        int umamiLevel = hadUmami ? getLevel(player, ModEffectsAndPotions.UMAMI.get()) : 0;
        int effectiveHunger = food.getNutrition() + (hadUmami ? 2 * umamiLevel : 0);
        if (hadUmami) {
            player.getFoodData().eat(2 * umamiLevel, 0.25F);
        }
        // Food coma
        if (effectiveHunger >= getHeartyMealThreshold() && !stack.is(TagKeys.NO_FOOD_COMA)) {
            if (player.hasEffect(ModEffectsAndPotions.GUT_FLORA.get())) {
                applyWellFed(player);
            } else if (!player.hasEffect(ModEffectsAndPotions.FOOD_COMA.get())) {
                player.addEffect(new MobEffectInstance(ModEffectsAndPotions.FOOD_COMA.get(), 8 * 20));
            }
        }
        // Tag -> effect
        if (stack.is(TagKeys.UMAMI)) {
            player.addEffect(new MobEffectInstance(ModEffectsAndPotions.UMAMI.get(), 180 * 20));
        }
        if (stack.is(TagKeys.SPICY)) {
            int mouthAfireLevel = Math.min(getLevel(player, ModEffectsAndPotions.MOUTH_AFIRE.get()), 4);
            if (player instanceof ServerPlayer serverPlayer && mouthAfireLevel == 4) {
                ModCriteria.NOT_SPICY.trigger(serverPlayer);
            }
            player.addEffect(new MobEffectInstance(ModEffectsAndPotions.MOUTH_AFIRE.get(), 12 * 20, mouthAfireLevel));
        }
        if (stack.is(TagKeys.WARM)) {
            player.addEffect(new MobEffectInstance(ModEffectsAndPotions.WARM_BELLY.get(), 480 * 20));
        }
        if (stack.is(TagKeys.CITRUS)) {
            player.addEffect(new MobEffectInstance(ModEffectsAndPotions.VITAMIN_C.get(), 18 * 20));
        }
        if (stack.is(TagKeys.FRIED)) {
            player.addEffect(new MobEffectInstance(ModEffectsAndPotions.CRUNCH.get(), 60 * 20));
        }
        if (stack.is(TagKeys.FERMENTED)) {
            player.addEffect(new MobEffectInstance(ModEffectsAndPotions.GUT_FLORA.get(), 480 * 20));
        }
        // Antidotes and special effects last
        if (stack.is(TagKeys.COOLS_MOUTH)) {
            if (stack.is(TagKeys.ICE_LOLLIES)) {
                if (player.hasEffect(ModEffectsAndPotions.MOUTH_AFIRE.get())) {
                    int mouthAfireLevel = getLevel(player, ModEffectsAndPotions.MOUTH_AFIRE.get());
                    int duration = 30 * 20 + (mouthAfireLevel - 1) * 15 * 20;
                    player.removeEffect(ModEffectsAndPotions.MOUTH_AFIRE.get());
                    player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration));
                } else if (player.level().dimensionType().ultraWarm() || player.level().random.nextFloat() < 0.35) {
                    player.addEffect(new MobEffectInstance(ModEffectsAndPotions.BRAIN_FREEZE.get(), 3 * 20));
                }
            } else {
                applyCreamCoat(player, 30 * 20, 0);
            }
        }
    }

    private static void applyWellFed(Player player) {
        int level = Math.min(getLevel(player, ModEffectsAndPotions.WELL_FED.get()), 4);
        player.addEffect(new MobEffectInstance(ModEffectsAndPotions.WELL_FED.get(), 120 * 20, level));
    }

    public static void applyCreamCoat(Player player, int duration, int amplifier) {
        MobEffectInstance current = player.getEffect(ModEffectsAndPotions.CREAM_COAT.get());
        if (current != null) {
            duration = Math.max(duration, current.getDuration());
            amplifier = Math.max(amplifier, current.getAmplifier());
        }
        int mouthAfireLevel = getLevel(player, ModEffectsAndPotions.MOUTH_AFIRE.get());
        if (mouthAfireLevel > 0) {
            amplifier = Math.max(amplifier, mouthAfireLevel + 1);
        }
        player.addEffect(new MobEffectInstance(ModEffectsAndPotions.CREAM_COAT.get(), duration, amplifier));
        if (mouthAfireLevel > 0 && player.hasEffect(ModEffectsAndPotions.CREAM_COAT.get())) {
            player.removeEffect(ModEffectsAndPotions.MOUTH_AFIRE.get());
        }
    }

    /** Umami: extends newly gained beneficial effects. Called from the LivingEntity#addEffect mixin. */
    public static MobEffectInstance modifyAddedEffect(LivingEntity entity, MobEffectInstance effect) {
        if (effect == null || entity.level().isClientSide() || !(entity instanceof Player player)) {
            return effect;
        }
        int umamiLevel = getLevel(player, ModEffectsAndPotions.UMAMI.get());
        if (umamiLevel <= 0) {
            return effect;
        }
        // Only non-instant beneficial effects, and only when not already active (no repeated stacking).
        if (effect.getEffect().getCategory() != MobEffectCategory.BENEFICIAL || effect.getEffect().isInstantenous()) {
            return effect;
        }
        if (player.hasEffect(effect.getEffect())) {
            return effect;
        }
        int originalDuration = effect.getDuration();
        if (originalDuration <= 0) {
            return effect;
        }
        double multiplier = 1.0 + Math.min(0.25 * umamiLevel, 1.0);
        int newDuration = (int) Math.floor(originalDuration * multiplier);
        // The copy constructor keeps hidden effects / factor data; only the duration changes.
        MobEffectInstance copy = new MobEffectInstance(effect);
        ((MobEffectInstanceAccessor) copy).moderndelight$setDuration(newDuration);
        return copy;
    }

    public static int getHeartyMealThreshold() {
        try {
            return ModConfig.getHeartyMealThreshold();
        } catch (Throwable ignored) {
            return 10;
        }
    }

    /** @return amplifier + 1, or 0 when the effect isn't active */
    public static int getLevel(LivingEntity entity, MobEffect effect) {
        MobEffectInstance instance = entity.getEffect(effect);
        return instance == null ? 0 : instance.getAmplifier() + 1;
    }
}
