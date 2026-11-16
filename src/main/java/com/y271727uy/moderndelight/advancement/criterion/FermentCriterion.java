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
import net.minecraft.world.level.material.Fluid;
import javax.annotation.Nullable;

/** Fired when an industrial fermenter finishes a batch; can be narrowed by output item or fluid. */
public class FermentCriterion extends SimpleCriterionTrigger<FermentCriterion.Conditions> {
    public static final ResourceLocation ID = new ResourceLocation(ModernDelightMain.MOD_ID, "ferment");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public void trigger(ServerPlayer player, @Nullable Fluid outputFluid, ItemStack outputStack) {
        this.trigger(player, conditions -> conditions.matches(outputFluid, outputStack));
    }

    @Override
    protected Conditions createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        Item item = json.has("item")
                ? BuiltInRegistries.ITEM.get(new ResourceLocation(GsonHelper.getAsString(json, "item")))
                : null;
        ResourceLocation fluidId = json.has("fluid")
                ? new ResourceLocation(GsonHelper.getAsString(json, "fluid"))
                : null;
        return new Conditions(player, item, fluidId);
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        @Nullable
        private final Item item;
        @Nullable
        private final ResourceLocation fluidId;

        public Conditions(ContextAwarePredicate player, @Nullable Item item, @Nullable ResourceLocation fluidId) {
            super(ID, player);
            this.item = item;
            this.fluidId = fluidId;
        }

        public static Conditions item(ItemLike item) {
            return new Conditions(ContextAwarePredicate.ANY, item.asItem(), null);
        }

        public static Conditions fluid(Fluid fluid) {
            return new Conditions(ContextAwarePredicate.ANY, null, BuiltInRegistries.FLUID.getKey(fluid));
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            if (this.item != null) {
                json.addProperty("item", BuiltInRegistries.ITEM.getKey(this.item).toString());
            }
            if (this.fluidId != null) {
                json.addProperty("fluid", this.fluidId.toString());
            }
            return json;
        }

        public boolean matches(@Nullable Fluid outputFluid, ItemStack outputStack) {
            if (this.item != null && !outputStack.is(this.item)) {
                return false;
            }
            if (this.fluidId != null) {
                return outputFluid != null && this.fluidId.equals(BuiltInRegistries.FLUID.getKey(outputFluid));
            }
            return true;
        }
    }
}
