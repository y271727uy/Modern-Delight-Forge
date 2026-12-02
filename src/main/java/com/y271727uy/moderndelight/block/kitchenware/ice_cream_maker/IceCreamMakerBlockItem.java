package com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker;

import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import javax.annotation.Nullable;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.item.TooltipFlag;

public class IceCreamMakerBlockItem extends BlockItem implements GeoItem {
    public IceCreamMakerBlockItem(Block block) {
        super(block, com.y271727uy.moderndelight.util.RegistryIds.itemProps());
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }
    private final AnimatableInstanceCache cache = com.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation START = RawAnimation.begin().thenLoop("idle");

    public void appendHoverText(ItemStack stack, Item.TooltipContext world, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
        if(net.minecraft.client.Minecraft.getInstance().hasShiftDown()){
            tooltip.accept(TextUtil.getShiftText(true));
            tooltip.accept(TextUtil.getAltText(false));
            tooltip.accept(Component.literal(" "));
            TextUtil.generateToolTip(Component.translatable(TextUtil.ICE_CREAM_MAKER)).forEach(tooltip);

        } else if (net.minecraft.client.Minecraft.getInstance().hasAltDown()) {
            tooltip.accept(TextUtil.getShiftText(false));
            tooltip.accept(TextUtil.getAltText(true));
            tooltip.accept(Component.literal(" "));
            tooltip.accept(TextUtil.getACCom("20"));
        } else {
            tooltip.accept(TextUtil.getShiftText(false));
            tooltip.accept(TextUtil.getAltText(false));
        }
        super.appendHoverText(stack, world, display, tooltip, context);
    }

    @Override
    public void createGeoRenderer(Consumer<com.geckolib.animatable.client.GeoRenderProvider> consumer) {
        consumer.accept(new com.geckolib.animatable.client.GeoRenderProvider() {
            private IceCreamMakerBlockItemRenderer renderer;

            @Override
            public com.geckolib.renderer.GeoItemRenderer<?> getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new IceCreamMakerBlockItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<IceCreamMakerBlockItem>("main", state -> state.setAndContinue(START)));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
