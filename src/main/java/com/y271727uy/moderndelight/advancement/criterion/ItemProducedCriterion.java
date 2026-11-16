package com.y271727uy.moderndelight.advancement.criterion;

import com.google.gson.JsonObject;
import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import javax.annotation.Nullable;

/** Fired when a machine or action produces an item; the optional {@code item} narrows it down. */
public class ItemProducedCriterion extends SimpleCriterionTrigger<ItemProducedCriterion.Conditions> {
    private final ResourceLocation id;

    public ItemProducedCriterion(String path) {
        this.id = new ResourceLocation(ModernDelightMain.MOD_ID, path);
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public void trigger(ServerPlayer player, ItemStack stack) {
        this.trigger(player, conditions -> conditions.matches(stack));
    }

    @Override
    protected Conditions createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        Item item = json.has("item")
                ? BuiltInRegistries.ITEM.get(new ResourceLocation(GsonHelper.getAsString(json, "item")))
                : null;
        return new Conditions(this.id, player, item);
    }

    public Conditions conditions(ItemLike item) {
        return new Conditions(this.id, ContextAwarePredicate.ANY, item.asItem());
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        @Nullable
        private final Item item;

        public Conditions(ResourceLocation id, ContextAwarePredicate player, @Nullable Item item) {
            super(id, player);
            this.item = item;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            if (this.item != null) {
                json.addProperty("item", BuiltInRegistries.ITEM.getKey(this.item).toString());
            }
            return json;
        }

        public boolean matches(ItemStack stack) {
            return this.item == null || stack.is(this.item);
        }
    }
}
