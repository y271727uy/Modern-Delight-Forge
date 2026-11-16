package com.y271727uy.moderndelight.advancement;

import com.y271727uy.moderndelight.advancement.criterion.FastStoveClickCriterion;
import com.y271727uy.moderndelight.advancement.criterion.FermentCriterion;
import com.y271727uy.moderndelight.advancement.criterion.ItemProducedCriterion;
import com.y271727uy.moderndelight.advancement.criterion.SimpleActionCriterion;
import net.minecraft.advancements.CriteriaTriggers;

public class ModCriteria {
    public static final FastStoveClickCriterion FAST_STOVE_CLICK =
            CriteriaTriggers.register(new FastStoveClickCriterion());
    public static final ItemProducedCriterion WHISK =
            CriteriaTriggers.register(new ItemProducedCriterion("whisk"));
    public static final ItemProducedCriterion JUICE_EXTRACT =
            CriteriaTriggers.register(new ItemProducedCriterion("juice_extract"));
    public static final ItemProducedCriterion TRAWLER_CATCH =
            CriteriaTriggers.register(new ItemProducedCriterion("trawler_catch"));
    public static final FermentCriterion FERMENT =
            CriteriaTriggers.register(new FermentCriterion());
    public static final SimpleActionCriterion CROWBAR_PRY =
            CriteriaTriggers.register(new SimpleActionCriterion("crowbar_pry"));
    public static final SimpleActionCriterion CHERRY_BOMB_EXPLODE =
            CriteriaTriggers.register(new SimpleActionCriterion("cherry_bomb_explode"));
    public static final SimpleActionCriterion NOT_SPICY =
            CriteriaTriggers.register(new SimpleActionCriterion("not_spicy"));

    /** Forces class loading so the triggers are registered during mod construction. */
    public static void register() {
    }
}
