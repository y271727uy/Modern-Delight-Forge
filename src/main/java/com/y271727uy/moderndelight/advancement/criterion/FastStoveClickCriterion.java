package com.y271727uy.moderndelight.advancement.criterion;

import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;

import java.util.List;

public class FastStoveClickCriterion extends SimpleCriterionTrigger<FastStoveClickCriterion.Conditions> {
    public static final ResourceLocation ID = new ResourceLocation(ModernDelightMain.MOD_ID, "fast_stove_click");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public void trigger(ServerPlayer player, List<Long> clickTimestamps) {
        this.trigger(player, conditions -> conditions.matches(clickTimestamps));
    }

    @Override
    protected Conditions createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        int requiredClicks = GsonHelper.getAsInt(json, "required_clicks", 10);
        double windowSeconds = GsonHelper.getAsFloat(json, "window_seconds", 3.0f);
        return new Conditions(player, requiredClicks, (long) (windowSeconds * 1000));
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        private final int requiredClicks;
        private final long windowMillis;

        public Conditions(ContextAwarePredicate player, int requiredClicks, long windowMillis) {
            super(ID, player);
            this.requiredClicks = requiredClicks;
            this.windowMillis = windowMillis;
        }

        public static Conditions create(int requiredClicks, double windowSeconds) {
            return new Conditions(ContextAwarePredicate.ANY, requiredClicks, (long) (windowSeconds * 1000));
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.addProperty("required_clicks", this.requiredClicks);
            json.addProperty("window_seconds", this.windowMillis / 1000.0);
            return json;
        }

        public boolean matches(List<Long> clickTimestamps) {
            if (clickTimestamps.size() < this.requiredClicks) {
                return false;
            }
            int newest = clickTimestamps.size() - 1;
            int firstRequired = clickTimestamps.size() - this.requiredClicks;
            long elapsed = clickTimestamps.get(newest) - clickTimestamps.get(firstRequired);
            return elapsed >= 0 && elapsed <= this.windowMillis;
        }
    }
}
