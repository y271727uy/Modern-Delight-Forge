package com.y271727uy.moderndelight.block.trawler;

import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.networking.packet.ItemStackSyncS2CPacket;
import com.y271727uy.moderndelight.screen.custom.TrawlerScreenHandler;
import com.y271727uy.moderndelight.util.block_util.ImplementedInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import javax.annotation.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import java.util.stream.IntStream;
import net.minecraft.world.Container;

public class TrawlerBlockEntity extends BlockEntity implements GeoBlockEntity, MenuProvider, ImplementedInventory, WorldlyContainer {
    public static final int BAIT_SLOT = 0;
    private static final int[] ALL_SLOTS = IntStream.range(0, 19).toArray();
    private static final RawAnimation STATIC = RawAnimation.begin().thenLoop("static");
    private static final RawAnimation IDLE_UP = RawAnimation.begin().thenLoop("idle_up");
    private static final RawAnimation IDLE_DOWN = RawAnimation.begin().thenLoop("idle_down");
    private static final RawAnimation DOWN = RawAnimation.begin().thenPlayAndHold("down");
    private static final RawAnimation UP = RawAnimation.begin().thenPlayAndHold("up");

    private final NonNullList<ItemStack> itemStorage = NonNullList.withSize(19, ItemStack.EMPTY);
    private final AnimatableInstanceCache cache = software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this);
    private int fallingTicker = 0;
    private int risingTicker = 0;
    private int fishingTicker = 0;
    private int intervalTick = 0;

    public TrawlerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRAWLER_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, state -> {
            BlockState cached = state.getAnimatable().getBlockState();
            Level level = state.getAnimatable().getLevel();
            BlockPos pos = state.getAnimatable().getBlockPos();
            if (level != null && cached.getBlock() instanceof TrawlerBlock
                    && level.getBlockState(pos.below()).getFluidState().is(Fluids.WATER)) {
                if (cached.getValue(TrawlerBlock.RISING)) {
                    return state.setAndContinue(UP);
                }
                if (cached.getValue(TrawlerBlock.FALLING)) {
                    return state.setAndContinue(DOWN);
                }
                return state.setAndContinue(cached.getValue(TrawlerBlock.UP) ? IDLE_UP : IDLE_DOWN);
            }
            return state.setAndContinue(STATIC);
        }));
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        ContainerHelper.saveAllItems(nbt, itemStorage, registries);
        nbt.putInt("trawler.fishingTicker", fishingTicker);
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        itemStorage.clear();
        ContainerHelper.loadAllItems(nbt, itemStorage, registries);
        fishingTicker = nbt.getInt("trawler.fishingTicker");
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return itemStorage;
    }

    @Override
    public void setChanged() {
        if (level != null && !level.isClientSide) {
            ItemStackSyncS2CPacket.send(worldPosition, getItems(), level);
        }
        super.setChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        return slot == BAIT_SLOT && !stack.isEmpty() && TrawlerBaitManager.getConfig(stack.getItem()) != null;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot != BAIT_SLOT;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public Component getDisplayName() {
        return ModBlocks.TRAWLER.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new TrawlerScreenHandler(syncId, playerInventory, this);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TrawlerBlockEntity be) {
        tickAnimation(level, pos, state, be);
        if (level instanceof ServerLevel serverLevel) {
            tickFishing(serverLevel, pos, state, be);
        }
    }

    private static void tickFishing(ServerLevel level, BlockPos pos, BlockState state, TrawlerBlockEntity be) {
        // No fishing while the net is up or moving.
        if (state.getValue(TrawlerBlock.UP) || state.getValue(TrawlerBlock.FALLING) || state.getValue(TrawlerBlock.RISING)) {
            return;
        }
        TrawlerBaitConfig config = be.getCurrentBaitConfig();
        be.intervalTick = Math.max(1, config != null ? config.intervalTicks() : TrawlerFishingLoot.getDefaultIntervalTicks());
        if (TrawlerFishingLoot.doStorageSpaceRunOut(be)) {
            return;
        }
        if (be.fishingTicker < be.intervalTick) {
            be.fishingTicker++;
            return;
        }
        TrawlerFishingLoot.tryCatch(level, pos, be, TrawlerFishingLoot.isOpenWater(level, pos), config);
        be.fishingTicker = 0;
    }

    @Nullable
    private TrawlerBaitConfig getCurrentBaitConfig() {
        ItemStack bait = itemStorage.get(BAIT_SLOT);
        return bait.isEmpty() ? null : TrawlerBaitManager.getConfig(bait.getItem());
    }

    private static void tickAnimation(Level level, BlockPos pos, BlockState state, TrawlerBlockEntity be) {
        if (state.getValue(TrawlerBlock.FALLING)) {
            be.fallingTicker++;
            if (be.fallingTicker >= 40) {
                level.setBlock(pos, state.setValue(TrawlerBlock.FALLING, false), 3);
                be.fallingTicker = 0;
            }
        }
        if (state.getValue(TrawlerBlock.RISING)) {
            be.risingTicker++;
            if (be.risingTicker >= 60) {
                level.setBlock(pos, state.setValue(TrawlerBlock.RISING, false), 3);
                be.risingTicker = 0;
            }
        }
    }

    /** Sneak + use with the net up opens the storage; otherwise use lowers or raises the net. */
    public void onUse(BlockState state, Level level, BlockPos pos, Player player) {
        boolean isUp = state.getValue(TrawlerBlock.UP);
        if (player.isShiftKeyDown() && isUp) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(this, pos);
            }
            return;
        }
        if (fallingTicker != 0 || risingTicker != 0) {
            return;
        }
        if (isUp) {
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0f, 0.6f);
            level.setBlock(pos, state.setValue(TrawlerBlock.FALLING, true).setValue(TrawlerBlock.UP, false), 3);
        } else {
            level.setBlock(pos, state.setValue(TrawlerBlock.RISING, true).setValue(TrawlerBlock.UP, true), 3);
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 0.9f);
        }
    }

    public int getFishingTicker() {
        return fishingTicker;
    }

    public int getIntervalTick() {
        return intervalTick;
    }
}
