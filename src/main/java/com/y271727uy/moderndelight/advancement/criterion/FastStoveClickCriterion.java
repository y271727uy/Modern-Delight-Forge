package com.y271727uy.moderndelight.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

/** Fired when a player clicks a gas cooking stove {@code required_clicks} times within {@code window_seconds}. */
public class FastStoveClickCriterion extends SimpleCriterionTrigger<FastStoveClickCriterion.Conditions> {
    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player, List<Long> clickTimestamps) {
        this.trigger(player, conditions -> conditions.matches(clickTimestamps));
    }

    public record Conditions(Optional<ContextAwarePredicate> player, int requiredClicks, double windowSeconds)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                Codec.INT.optionalFieldOf("required_clicks", 10).forGetter(Conditions::requiredClicks),
                Codec.DOUBLE.optionalFieldOf("window_seconds", 3.0).forGetter(Conditions::windowSeconds)
        ).apply(instance, Conditions::new));

        public static Conditions create(int requiredClicks, double windowSeconds) {
            return new Conditions(Optional.empty(), requiredClicks, windowSeconds);
        }

        public boolean matches(List<Long> clickTimestamps) {
            if (clickTimestamps.size() < this.requiredClicks) {
                return false;
            }
            int newest = clickTimestamps.size() - 1;
            int firstRequired = clickTimestamps.size() - this.requiredClicks;
            long elapsed = clickTimestamps.get(newest) - clickTimestamps.get(firstRequired);
            return elapsed >= 0 && elapsed <= (long) (this.windowSeconds * 1000);
        }
    }
}
