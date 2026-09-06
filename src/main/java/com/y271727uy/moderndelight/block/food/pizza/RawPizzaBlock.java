package com.y271727uy.moderndelight.block.food.pizza;

import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import javax.annotation.Nullable;
import java.util.List;

public class RawPizzaBlock extends AbstractPizzaBlock {
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RawPizzaBlockEntity(pos, state);
    }

    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        BlockEntity blockEntity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof RawPizzaBlockEntity rawPizzaBlockEntity) {
            ItemStack itemStack = new ItemStack(ModBlocks.RAW_PIZZA_ITEM.get());
            CompoundTag tag = rawPizzaBlockEntity.saveWithoutMetadata(rawPizzaBlockEntity.getLevel() != null
                    ? rawPizzaBlockEntity.getLevel().registryAccess()
                    : net.minecraft.core.RegistryAccess.EMPTY);
            /* setBlockEntityData removed for 26.1.2 */;
            return List.of(itemStack);
        }
        return super.getDrops(state, builder);
    }

    public ItemStack getCloneItemStack(BlockState state, net.minecraft.world.phys.HitResult target, net.minecraft.world.level.LevelReader level, BlockPos pos, net.minecraft.world.entity.player.Player player) {
        ItemStack itemStack = new ItemStack(ModBlocks.RAW_PIZZA_ITEM.get());
        if (level.getBlockEntity(pos) instanceof RawPizzaBlockEntity blockEntity) {
            CompoundTag tag = blockEntity.saveWithoutMetadata(level instanceof net.minecraft.world.level.Level l
                    ? l.registryAccess()
                    : net.minecraft.core.RegistryAccess.EMPTY);
            /* setBlockEntityData removed for 26.1.2 */;
        }
        return itemStack;
    }
}
