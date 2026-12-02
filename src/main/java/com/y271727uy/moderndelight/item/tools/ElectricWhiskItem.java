package com.y271727uy.moderndelight.item.tools;

import com.y271727uy.moderndelight.block.power.batteries.BatteryBlockItem;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.item.food.PackagedItem;
import com.y271727uy.moderndelight.recipe.custom.WhiskingRecipe;
import com.y271727uy.moderndelight.sound.ModSounds;
import com.y271727uy.moderndelight.util.TextUtil;
import com.y271727uy.moderndelight.util.energy.ItemStackEnergyCapabilityProvider;
import com.y271727uy.moderndelight.util.energy.StackEnergyStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;

public class ElectricWhiskItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = com.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation WORKING = RawAnimation.begin().thenPlay("working");
    
    public ElectricWhiskItem() {
        super(com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(1));
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    public static final int MAX_ENERGY = 5000;
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private volatile boolean isWorking = false;

    public static void addStoredEnergy(ItemStack itemStack, int value){
        if (itemStack.is(ModItems.ELECTRIC_WHISK.get())){
            if (value >= 0){
                setStoredEnergy(itemStack, getStoredEnergy(itemStack) + value);
            }
        }
    }

    public static void reduceStoredEnergy(ItemStack itemStack, int value){
        if (itemStack.is(ModItems.ELECTRIC_WHISK.get())){
            if (value >= 0){
                setStoredEnergy(itemStack, getStoredEnergy(itemStack) - value);
            }
        }
    }

    public static int getStoredEnergy(ItemStack itemStack) {
        if (!itemStack.is(ModItems.ELECTRIC_WHISK.get())) {
            return 0;
        }
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(itemStack);
        if (tag.contains("energy")) {
            return Math.max(0, Math.min(tag.getIntOr("energy", 0), MAX_ENERGY));
        }
        if (tag.contains("power")) {
            int migratedEnergy = Math.max(0, Math.min((int) Math.min(Integer.MAX_VALUE, tag.getLongOr("power", 0L) * 10L), MAX_ENERGY));
            tag.putInt("energy", migratedEnergy);
            tag.putLong("power", migratedEnergy / 10L);
            com.y271727uy.moderndelight.util.ItemNbt.set(itemStack, tag);
            return migratedEnergy;
        }
        return 0;
    }

    public static void setStoredEnergy(ItemStack itemStack, int energy) {
        if (!itemStack.is(ModItems.ELECTRIC_WHISK.get())) {
            return;
        }
        CompoundTag tag = com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(itemStack);
        int clampedEnergy = Math.max(0, Math.min(energy, MAX_ENERGY));
        tag.putInt("energy", clampedEnergy);
        tag.putLong("power", clampedEnergy / 10L);
        com.y271727uy.moderndelight.util.ItemNbt.set(itemStack, tag);
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
        tooltip.accept(Component.translatable(BatteryBlockItem.TOOLTIP_TEXT).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Component.literal(getStoredEnergy(stack) + "/" + MAX_ENERGY + " FE").withStyle(ChatFormatting.GRAY));
        if (net.minecraft.client.Minecraft.getInstance().hasShiftDown()) {
            tooltip.accept(TextUtil.getShiftText(true));
            tooltip.accept(TextUtil.getAltText(false));
            tooltip.accept(Component.literal(" "));
            tooltip.accept(Component.translatable("moderndelight.tooltips.electric_whisk").withStyle(ChatFormatting.GRAY));
        } else if (net.minecraft.client.Minecraft.getInstance().hasAltDown()) {
            tooltip.accept(TextUtil.getShiftText(false));
            tooltip.accept(TextUtil.getAltText(true));
            tooltip.accept(Component.literal(" "));
            tooltip.accept(TextUtil.getDCCom("20"));
            tooltip.accept(TextUtil.getDCSto(String.valueOf(MAX_ENERGY)));
        } else {
            tooltip.accept(TextUtil.getShiftText(false));
            tooltip.accept(TextUtil.getAltText(false));
        }
        super.appendHoverText(stack, level, display, tooltip, context);
    }

    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

    public void modifyNearbyItemEntities(Player player, ItemStack stack, Level level) {
        Vec3 eyePosition = player.getEyePosition();
        Vec3 lookDirection = player.getLookAngle().normalize();
        Vec3 endVec = eyePosition.add(lookDirection.scale(5.0));
        if (level.clip(new ClipContext(eyePosition, endVec, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS) {
            return;
        }

        List<ItemEntity> itemEntities = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(5.0), ItemEntity::isAlive);
        for (ItemEntity itemEntity : itemEntities) {
            Vec3 toItem = itemEntity.position().subtract(eyePosition).normalize();
            if (lookDirection.dot(toItem) > 0.99) {
                tryModifyItemEntity(itemEntity, stack, level, player);
            }
        }
    }

    private void tryModifyItemEntity(ItemEntity itemEntity, ItemStack stack, Level level, Player player) {
        if (!stack.is(ModItems.ELECTRIC_WHISK.get())){
            return;
        }
        ItemStack oldStack = itemEntity.getItem();
        int energy = getStoredEnergy(stack);
        int count = oldStack.getCount();
        if (count * 20 > energy){
            player.sendSystemMessage(Component.translatable("moderndelight.msg.electric_whisk"));
            return;
        }
        BlockPos blockPos = itemEntity.blockPosition();
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0, oldStack);
        Optional<WhiskingRecipe> match = level.getServer().getRecipeManager().getRecipeFor(WhiskingRecipe.Type.INSTANCE, new com.y271727uy.moderndelight.recipe.ContainerRecipeInput(inventory), level).map(net.minecraft.world.item.crafting.RecipeHolder::value);
        if (match.isPresent()){
            ItemStack result = match.get().getResultItem(level.registryAccess());
            ItemStack newStack = new ItemStack(result.getItem(), count);
            if (newStack.getItem() instanceof PackagedItem){
                player.sendSystemMessage(Component.translatable("moderndelight.msg.electric_whisk.need_bowl"));
                return;
            }
            playAnimation(stack);
            level.playSound(null, blockPos.getX(), blockPos.getY(), blockPos.getZ(), ModSounds.ITEM_ELECTRIC_WHISK_WORKING.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            itemEntity.setItem(newStack);
            itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().x - 0.125 + level.getRandom().nextDouble() / 4,
                    0.2,
                    itemEntity.getDeltaMovement().z - 0.125 + level.getRandom().nextDouble() / 4);
            if (oldStack.getItem() instanceof PackagedItem packagedItem){
                level.addFreshEntity(new ItemEntity(level, blockPos.getX(), blockPos.getY(), blockPos.getZ(), new ItemStack(packagedItem.getPackageItem(), count)));
            }
            reduceStoredEnergy(stack, count * 20);
        }
    }

    public static void playAnimation(ItemStack stack){
        if (stack.getItem() instanceof ElectricWhiskItem item){
            if (!item.isWorking()){
                item.setWorking(true);
            }
            scheduler.schedule(() -> item.setWorking(false), 1, TimeUnit.SECONDS);
        }
    }

    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        if (level.isClientSide()) {
            playAnimation(user.getItemInHand(hand));
        } else {
            modifyNearbyItemEntities(user, user.getItemInHand(hand), level);
        }
        return InteractionResult.SUCCESS;
    }

    public boolean isWorking() {
        return isWorking;
    }

    public void setWorking(boolean working) {
        isWorking = working;
    }

    public int getBarWidth(ItemStack stack) {
        if (getStoredEnergy(stack) == 0){
            return 0;
        }
        return (int) Math.min(1 + 12.0 * getStoredEnergy(stack) / MAX_ENERGY, 13);
    }

    public int getBarColor(ItemStack stack) {
        float f = getStoredEnergy(stack) / (float)MAX_ENERGY;
        return 0x00FF00;
    }

    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public void createGeoRenderer(Consumer<com.geckolib.animatable.client.GeoRenderProvider> consumer) {
        consumer.accept(new com.geckolib.animatable.client.GeoRenderProvider() {
            private ElectricWhiskItemRenderer renderer;

            @Override
            public com.geckolib.renderer.GeoItemRenderer<?> getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new ElectricWhiskItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<ElectricWhiskItem>("main", state -> {
            if (isWorking) {
                return state.setAndContinue(WORKING);
            }
            return state.setAndContinue(RawAnimation.begin().thenPlay("idle"));
        }));
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
