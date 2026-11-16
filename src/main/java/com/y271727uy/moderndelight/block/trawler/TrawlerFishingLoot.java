package com.y271727uy.moderndelight.block.trawler;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.advancement.ModCriteria;
import com.y271727uy.moderndelight.util.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class TrawlerFishingLoot {
    private static final int INVENTORY_START = 1;
    private static final int INVENTORY_END = 18;
    private static final ResourceLocation FISH_LOOT = BuiltInLootTables.FISHING_FISH;
    private static final ResourceLocation JUNK_LOOT = BuiltInLootTables.FISHING_JUNK;

    private TrawlerFishingLoot() {
    }

    public static int getDefaultIntervalTicks() {
        try {
            int value = ModConfig.getBaseFishingIntervals();
            return value > 0 ? value : 1200;
        } catch (Throwable e) {
            return 1200;
        }
    }

    /** Generates one catch and stores it, only if all of it fits. */
    public static void tryCatch(ServerLevel level, BlockPos pos, TrawlerBlockEntity be,
                                boolean openWater, @Nullable TrawlerBaitConfig baitConfig) {
        ItemStack baitStack = be.getItem(TrawlerBlockEntity.BAIT_SLOT);
        List<ItemStack> loot = null;
        // A bait with its own loot table takes priority.
        if (baitConfig != null) {
            ResourceLocation customTable = openWater ? baitConfig.lootTable() : JUNK_LOOT;
            if (customTable != null) {
                loot = generateFromTable(level, pos, baitStack, customTable);
            }
        }
        // No config, missing table or a failure: fall back to vanilla fishing.
        if (loot == null) {
            loot = generateDefaultLoot(level, pos, baitStack, openWater);
        }
        if (loot == null || loot.stream().allMatch(ItemStack::isEmpty)) {
            return;
        }
        // Simulate on a copy first so nothing is lost when storage is nearly full.
        List<ItemStack> simulated = copyStorage(be);
        for (ItemStack stack : loot) {
            if (!stack.isEmpty() && !insertStack(simulated, stack.copy())) {
                return;
            }
        }
        for (int slot = INVENTORY_START; slot <= INVENTORY_END; slot++) {
            be.setItem(slot, simulated.get(slot));
        }
        be.setChanged();
        // Bait is only consumed after a successful catch.
        float probabilityOfConsume = baitConfig != null ? baitConfig.probabilityOfConsume() : 0;
        if (level.random.nextFloat() < probabilityOfConsume) {
            ItemStack currentBait = be.getItem(TrawlerBlockEntity.BAIT_SLOT);
            if (!currentBait.isEmpty()) {
                currentBait.shrink(1);
                be.setChanged();
            }
        }
        Player nearbyPlayer = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16.0, false);
        if (nearbyPlayer instanceof ServerPlayer serverPlayer) {
            for (ItemStack stack : loot) {
                if (!stack.isEmpty()) {
                    ModCriteria.TRAWLER_CATCH.trigger(serverPlayer, stack);
                }
            }
        }
    }

    /**
     * Open water rolls vanilla fish and junk 85:10; enclosed water only rolls junk.
     * The treasure table is never used.
     */
    @Nullable
    private static List<ItemStack> generateDefaultLoot(ServerLevel level, BlockPos pos, ItemStack tool, boolean openWater) {
        ResourceLocation tableId;
        if (!openWater) {
            tableId = JUNK_LOOT;
        } else {
            tableId = level.random.nextInt(95) < 85 ? FISH_LOOT : JUNK_LOOT;
        }
        return generateFromTable(level, pos, tool, tableId);
    }

    /**
     * Rolls a loaded loot table. {@code null} means the table doesn't exist or rolling failed; an empty list means
     * the roll succeeded without results.
     */
    @Nullable
    private static List<ItemStack> generateFromTable(ServerLevel level, BlockPos pos, ItemStack tool, ResourceLocation tableId) {
        try {
            LootDataManager lootData = level.getServer().getLootData();
            if (!lootData.getKeys(LootDataType.TABLE).contains(tableId)) {
                return null;
            }
            LootTable table = lootData.getLootTable(tableId);
            FishingHook hook = new FishingHook(EntityType.FISHING_BOBBER, level);
            hook.setPos(Vec3.atCenterOf(pos));
            LootParams params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, tool.isEmpty() ? ItemStack.EMPTY : tool.copy())
                    .withParameter(LootContextParams.THIS_ENTITY, hook)
                    .withLuck(0.0F)
                    .create(LootContextParamSets.FISHING);
            List<ItemStack> generated = new ArrayList<>();
            table.getRandomItems(params, level.random.nextLong(), stack -> {
                if (!stack.isEmpty()) {
                    generated.add(stack.copy());
                }
            });
            return generated;
        } catch (Exception e) {
            ModernDelightMain.LOGGER.error("[{}] Failed to generate loot from {}: {}", ModernDelightMain.MOD_ID, tableId, e.getMessage());
            return null;
        }
    }

    public static boolean doStorageSpaceRunOut(TrawlerBlockEntity be) {
        for (int slot = INVENTORY_START; slot <= INVENTORY_END; slot++) {
            ItemStack current = be.getItem(slot);
            if (current.isEmpty() || current.getCount() < current.getMaxStackSize()) {
                return false;
            }
        }
        return true;
    }

    private static List<ItemStack> copyStorage(TrawlerBlockEntity be) {
        List<ItemStack> copy = new ArrayList<>(19);
        for (int slot = 0; slot < 19; slot++) {
            copy.add(be.getItem(slot).copy());
        }
        return copy;
    }

    /** Inserts into slots 1-18 of a storage copy, merging first and splitting over empty slots. */
    private static boolean insertStack(List<ItemStack> storage, ItemStack input) {
        for (int slot = INVENTORY_START; slot <= INVENTORY_END && !input.isEmpty(); slot++) {
            ItemStack existing = storage.get(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, input)) {
                int space = existing.getMaxStackSize() - existing.getCount();
                if (space > 0) {
                    int moved = Math.min(space, input.getCount());
                    existing.grow(moved);
                    input.shrink(moved);
                }
            }
        }
        for (int slot = INVENTORY_START; slot <= INVENTORY_END && !input.isEmpty(); slot++) {
            if (!storage.get(slot).isEmpty()) {
                continue;
            }
            int moved = Math.min(input.getCount(), input.getMaxStackSize());
            ItemStack part = input.copy();
            part.setCount(moved);
            storage.set(slot, part);
            input.shrink(moved);
        }
        return input.isEmpty();
    }

    /** Approximate open water: a 5x5x3 body of water under the trawler with sky light >= 12. */
    public static boolean isOpenWater(ServerLevel level, BlockPos trawlerPos) {
        BlockPos center = trawlerPos.below();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -2; y <= 0; y++) {
                    if (!level.getBlockState(center.offset(x, y, z)).getFluidState().is(FluidTags.WATER)) {
                        return false;
                    }
                }
            }
        }
        return level.getBrightness(LightLayer.SKY, trawlerPos.above()) >= 12;
    }
}
