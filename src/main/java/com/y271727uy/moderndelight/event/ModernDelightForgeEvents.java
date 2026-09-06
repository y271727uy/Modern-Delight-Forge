package com.y271727uy.moderndelight.event;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.util.MiscUtil;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID)
public final class ModernDelightForgeEvents {
    private ModernDelightForgeEvents() {
    }

    @SubscribeEvent
    public static void onFinishUsingItem(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        MiscUtil.applyFoodEffects(event.getItem(), event.getEntity());
    }
}
