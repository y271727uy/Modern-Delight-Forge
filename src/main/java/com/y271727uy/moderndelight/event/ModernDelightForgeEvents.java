package com.y271727uy.moderndelight.event;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.advancement.util.StoveClickTracker;
import com.y271727uy.moderndelight.block.trawler.TrawlerBaitManager;
import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import com.y271727uy.moderndelight.effects.custom.CreamCoatEffect;
import com.y271727uy.moderndelight.effects.custom.CrunchEffect;
import com.y271727uy.moderndelight.effects.custom.FrostCoatEffect;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.sound.ModSounds;
import com.y271727uy.moderndelight.util.EffectScheduler;
import com.y271727uy.moderndelight.util.FoodEffectDispatcher;
import com.y271727uy.moderndelight.util.TemperatureUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID)
public final class ModernDelightForgeEvents {
    private ModernDelightForgeEvents() {
    }

    /**
     * Seasonings and food-based effects; {@code getItem()} is the stack as it was before eating. Drinks (juice,
     * tea, portable pot) count too: the dispatcher only applies food effects when the stack has food properties.
     */
    @SubscribeEvent
    public static void onFinishUsingItem(LivingEntityUseItemEvent.Finish event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) {
            return;
        }
        FoodEffectDispatcher.applyFoodEffects(event.getItem(), entity);
    }

    /** Crowbar hit sound, Frost Coat retaliation and Crunch exhaustion. */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (player.getMainHandItem().is(ModItems.CROWBAR.get())) {
            level.playSound(null, event.getTarget().blockPosition(),
                    ModSounds.ITEM_CROWBAR_ATTACK.get(), SoundSource.PLAYERS,
                    0.4f, level.getRandom().nextFloat() / 2 + 0.8f);
        }
        if (level instanceof ServerLevel serverLevel && event.getTarget() instanceof LivingEntity target
                && target.isAlive() && !player.isSpectator()) {
            FrostCoatEffect.applyFrostCoatEffect(player, target, serverLevel);
            FrostCoatEffect.applyFrostCoatEffect(target, player, serverLevel);
            CrunchEffect.consumeHunger(player, target, serverLevel);
        }
    }

    /** Deferred status effect work runs once per server tick. */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        EffectScheduler.tick(event.getServer());
    }

    /** Taking damage interrupts food coma. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingAttack(LivingIncomingDamageEvent event) {
        if (event.getAmount() > 0.0F && event.getEntity() instanceof ServerPlayer player
                && player.hasEffect(ModEffectsAndPotions.FOOD_COMA)) {
            EffectScheduler.scheduleComaBreak(player);
        }
    }

    /** Cream Coat cushions falls. */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        MobEffectInstance effect = event.getEntity().getEffect(ModEffectsAndPotions.CREAM_COAT);
        if (effect != null) {
            float reduction = CreamCoatEffect.getFallDamageReduction(effect.getAmplifier());
            event.setDamageMultiplier(event.getDamageMultiplier() * (1.0F - reduction));
        }
    }

    /** Vitamin C blocks new poison and wither. */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || !entity.hasEffect(ModEffectsAndPotions.VITAMIN_C)) {
            return;
        }
        var type = event.getEffectInstance().getEffect();
        if (type.is(MobEffects.POISON) || type.is(MobEffects.WITHER)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(net.minecraft.resources.Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "trawler_baits"), new TrawlerBaitManager());
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        TemperatureUtil.clearCache();
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        StoveClickTracker.clear(event.getEntity().getUUID());
    }
}
