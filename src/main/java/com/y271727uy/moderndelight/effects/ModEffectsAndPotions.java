package com.y271727uy.moderndelight.effects;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.effects.custom.StickyEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModEffectsAndPotions {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, ModernDelightMain.MOD_ID);
    
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, ModernDelightMain.MOD_ID);
    
    public static final DeferredHolder<MobEffect, MobEffect> STICKY = EFFECTS.register("sticky", StickyEffect::new);
    
    public static final DeferredHolder<Potion, Potion> STICKY_POTION = POTIONS.register("sticky_potion",
            () -> new Potion("moderndelight", new MobEffectInstance(STICKY, 22 * 20, 0)));
    
    public static final DeferredHolder<Potion, Potion> STICKY_LONG_POTION = POTIONS.register("sticky_long_potion",
            () -> new Potion("moderndelight", new MobEffectInstance(STICKY, 42 * 20, 0)));
    
    public static final DeferredHolder<Potion, Potion> SQUID_POWER_POTION = POTIONS.register("squid_power_potion",
            () -> new Potion("moderndelight",
                    new MobEffectInstance(MobEffects.REGENERATION, 30 * 20, 0),
                    new MobEffectInstance(MobEffects.WATER_BREATHING, 120 * 20, 0)
            ));
    
    public static final DeferredHolder<Potion, Potion> SQUID_POWER_LONG_POTION = POTIONS.register("squid_power_long_potion",
            () -> new Potion("moderndelight",
                    new MobEffectInstance(MobEffects.REGENERATION, 60 * 20, 0),
                    new MobEffectInstance(MobEffects.WATER_BREATHING, 400 * 20, 0)
            ));
    
    public static final DeferredHolder<Potion, Potion> SQUID_POWER_STRONG_POTION = POTIONS.register("squid_power_strong_potion",
            () -> new Potion("moderndelight",
                    new MobEffectInstance(MobEffects.REGENERATION, 4 * 20, 3),
                    new MobEffectInstance(MobEffects.WATER_BREATHING, 90 * 20, 0)
            ));
    
    public static final DeferredHolder<Potion, Potion> GLOW_SQUID_POWER_POTION = POTIONS.register("glow_squid_power_potion",
            () -> new Potion("moderndelight",
                    new MobEffectInstance(MobEffects.REGENERATION, 22 * 20, 1),
                    new MobEffectInstance(MobEffects.WATER_BREATHING, 180 * 20, 0),
                    new MobEffectInstance(MobEffects.GLOWING, 180 * 20, 0)
            ));
    
    public static final DeferredHolder<Potion, Potion> GLOW_SQUID_POWER_LONG_POTION = POTIONS.register("glow_squid_power_long_potion",
            () -> new Potion("moderndelight",
                    new MobEffectInstance(MobEffects.REGENERATION, 60 * 20, 0),
                    new MobEffectInstance(MobEffects.WATER_BREATHING, 500 * 20, 0),
                    new MobEffectInstance(MobEffects.GLOWING, 8 * 60 * 20, 0)
            ));
    
    public static final DeferredHolder<Potion, Potion> GLOW_SQUID_POWER_STRONG_POTION = POTIONS.register("glow_squid_power_strong_potion",
            () -> new Potion("moderndelight",
                    new MobEffectInstance(MobEffects.REGENERATION, 8 * 20, 3),
                    new MobEffectInstance(MobEffects.WATER_BREATHING, 120 * 20, 0),
                    new MobEffectInstance(MobEffects.GLOWING, 10 * 60 * 20, 0)
            ));
    
    public static void register(IEventBus eventBus) {
        EFFECTS.register(eventBus);
        POTIONS.register(eventBus);
        ModernDelightMain.LOGGER.info("Registering Mod Effects and Potions for " + ModernDelightMain.MOD_ID);
    }
}
