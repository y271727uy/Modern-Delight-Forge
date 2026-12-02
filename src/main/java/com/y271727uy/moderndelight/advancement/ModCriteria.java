package com.y271727uy.moderndelight.advancement;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.advancement.criterion.FastStoveClickCriterion;
import com.y271727uy.moderndelight.advancement.criterion.FermentCriterion;
import com.y271727uy.moderndelight.advancement.criterion.ItemProducedCriterion;
import com.y271727uy.moderndelight.advancement.criterion.SimpleActionCriterion;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCriteria {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, ModernDelightMain.MOD_ID);

    public static final FastStoveClickCriterion FAST_STOVE_CLICK = register("fast_stove_click", new FastStoveClickCriterion());
    public static final ItemProducedCriterion WHISK = register("whisk", new ItemProducedCriterion());
    public static final ItemProducedCriterion JUICE_EXTRACT = register("juice_extract", new ItemProducedCriterion());
    public static final ItemProducedCriterion TRAWLER_CATCH = register("trawler_catch", new ItemProducedCriterion());
    public static final FermentCriterion FERMENT = register("ferment", new FermentCriterion());
    public static final SimpleActionCriterion CROWBAR_PRY = register("crowbar_pry", new SimpleActionCriterion());
    public static final SimpleActionCriterion CHERRY_BOMB_EXPLODE = register("cherry_bomb_explode", new SimpleActionCriterion());
    public static final SimpleActionCriterion NOT_SPICY = register("not_spicy", new SimpleActionCriterion());

    private static <T extends CriterionTrigger<?>> T register(String name, T trigger) {
        TRIGGERS.register(name, () -> trigger);
        return trigger;
    }

    public static void register(IEventBus eventBus) {
        TRIGGERS.register(eventBus);
    }
}
