package com.y271727uy.moderndelight.advancement.criterion;

import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** An action trigger without extra conditions. */
public class SimpleActionCriterion extends SimpleCriterionTrigger<SimpleActionCriterion.Conditions> {
    private final ResourceLocation id;

    public SimpleActionCriterion(String path) {
        this.id = new ResourceLocation(ModernDelightMain.MOD_ID, path);
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, conditions -> true);
    }

    @Override
    protected Conditions createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new Conditions(this.id, player);
    }

    public Conditions conditions() {
        return new Conditions(this.id, ContextAwarePredicate.ANY);
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        public Conditions(ResourceLocation id, ContextAwarePredicate player) {
            super(id, player);
        }
    }
}
