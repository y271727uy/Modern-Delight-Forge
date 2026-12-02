package com.y271727uy.moderndelight.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.Optional;

/** Fired when a machine or action produces an item; the optional {@code item} narrows it down. */
public class ItemProducedCriterion extends SimpleCriterionTrigger<ItemProducedCriterion.Conditions> {
    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player, ItemStack stack) {
        this.trigger(player, conditions -> conditions.matches(stack));
    }

    public Conditions conditions(ItemLike item) {
        return new Conditions(Optional.empty(), Optional.of(item.asItem()));
    }

    public record Conditions(Optional<ContextAwarePredicate> player, Optional<Item> item)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("item").forGetter(Conditions::item)
        ).apply(instance, Conditions::new));

        public boolean matches(ItemStack stack) {
            return this.item.isEmpty() || stack.is(this.item.get());
        }
    }
}
