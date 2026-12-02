package com.y271727uy.moderndelight.advancement.criterion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

import javax.annotation.Nullable;
import java.util.Optional;

/** Fired when an industrial fermenter finishes a batch; can be narrowed by output item or fluid. */
public class FermentCriterion extends SimpleCriterionTrigger<FermentCriterion.Conditions> {
    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer player, @Nullable Fluid outputFluid, ItemStack outputStack) {
        this.trigger(player, conditions -> conditions.matches(outputFluid, outputStack));
    }

    public record Conditions(Optional<ContextAwarePredicate> player, Optional<Item> item, Optional<ResourceLocation> fluid)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("item").forGetter(Conditions::item),
                ResourceLocation.CODEC.optionalFieldOf("fluid").forGetter(Conditions::fluid)
        ).apply(instance, Conditions::new));

        public static Conditions item(ItemLike item) {
            return new Conditions(Optional.empty(), Optional.of(item.asItem()), Optional.empty());
        }

        public static Conditions fluid(Fluid fluid) {
            return new Conditions(Optional.empty(), Optional.empty(), Optional.of(BuiltInRegistries.FLUID.getKey(fluid)));
        }

        public boolean matches(@Nullable Fluid outputFluid, ItemStack outputStack) {
            if (this.item.isPresent() && !outputStack.is(this.item.get())) {
                return false;
            }
            if (this.fluid.isPresent()) {
                return outputFluid != null && this.fluid.get().equals(BuiltInRegistries.FLUID.getKey(outputFluid));
            }
            return true;
        }
    }
}
