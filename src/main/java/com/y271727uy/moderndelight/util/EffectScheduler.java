package com.y271727uy.moderndelight.util;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Deferred resolution of status effect side effects.
 *
 * <p>In 1.20.1 {@code LivingEntity#tickEffects} iterates the active effect map directly, so adding or removing
 * effects from inside an effect tick throws a ConcurrentModificationException. Everything like "grant another
 * effect when this one ends" or "taking damage interrupts food coma" is queued here and run at the end of the
 * server tick instead.</p>
 *
 * <p>It also handles two per-tick player checks, so they don't need their own mixins.</p>
 */
public final class EffectScheduler {
    private static final List<Consumer<MinecraftServer>> TASKS = new ArrayList<>();
    private static final Set<UUID> COMA_INTERRUPTED = new HashSet<>();

    private EffectScheduler() {
    }

    public static synchronized void schedule(Consumer<MinecraftServer> task) {
        TASKS.add(task);
    }

    /** Taking damage interrupts food coma; removal is deferred and the interruption blocks Well Fed this tick. */
    public static synchronized void scheduleComaBreak(ServerPlayer player) {
        UUID uuid = player.getUUID();
        MobEffectInstance coma = player.getEffect(ModEffectsAndPotions.FOOD_COMA.get());
        COMA_INTERRUPTED.add(uuid);
        TASKS.add(server -> {
            ServerPlayer current = server.getPlayerList().getPlayer(uuid);
            if (current != null && current.getEffect(ModEffectsAndPotions.FOOD_COMA.get()) == coma
                    && current.hurtTime > 0) {
                current.removeEffect(ModEffectsAndPotions.FOOD_COMA.get());
            } else {
                // Damage was cancelled/blocked by another mod, or a new coma started this tick: don't remove it.
                COMA_INTERRUPTED.remove(uuid);
            }
        });
    }

    /** Grants Well Fed when food coma ends naturally, unless the player was hurt in the same tick. */
    public static synchronized void scheduleComaWellFed(ServerPlayer player) {
        UUID uuid = player.getUUID();
        TASKS.add(server -> {
            if (COMA_INTERRUPTED.contains(uuid)) {
                return;
            }
            ServerPlayer current = server.getPlayerList().getPlayer(uuid);
            if (current != null && !current.hasEffect(ModEffectsAndPotions.FOOD_COMA.get())) {
                int level = Math.min(FoodEffectDispatcher.getLevel(current, ModEffectsAndPotions.WELL_FED.get()), 4);
                current.addEffect(new MobEffectInstance(ModEffectsAndPotions.WELL_FED.get(), 120 * 20, level));
            }
        });
    }

    /** Grants Fire Resistance when brain freeze ends naturally. */
    public static synchronized void scheduleBrainFreezeFireResistance(ServerPlayer player, int duration) {
        UUID uuid = player.getUUID();
        TASKS.add(server -> {
            ServerPlayer current = server.getPlayerList().getPlayer(uuid);
            if (current != null && !current.hasEffect(ModEffectsAndPotions.BRAIN_FREEZE.get())) {
                current.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration, 0));
            }
        });
    }

    public static synchronized void clearComaInterrupted(UUID uuid) {
        COMA_INTERRUPTED.remove(uuid);
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.hasEffect(ModEffectsAndPotions.FOOD_COMA.get()) && player.isSprinting()) {
                player.setSprinting(false);
            }
            if (player.hasEffect(ModEffectsAndPotions.WARM_BELLY.get())) {
                player.setTicksFrozen(0);
            }
        }
        List<Consumer<MinecraftServer>> tasks;
        synchronized (EffectScheduler.class) {
            if (TASKS.isEmpty()) {
                COMA_INTERRUPTED.clear();
                return;
            }
            tasks = new ArrayList<>(TASKS);
            TASKS.clear();
        }
        for (Consumer<MinecraftServer> task : tasks) {
            try {
                task.accept(server);
            } catch (Exception e) {
                ModernDelightMain.LOGGER.error("Failed to run a deferred status effect task", e);
            }
        }
        // Cleared only after every task ran, so a coma interruption also covers a Well Fed task of the same tick.
        synchronized (EffectScheduler.class) {
            COMA_INTERRUPTED.clear();
        }
    }
}
