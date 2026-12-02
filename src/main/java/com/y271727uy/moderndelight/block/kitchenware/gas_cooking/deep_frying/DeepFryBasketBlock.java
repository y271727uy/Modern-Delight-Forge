package com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying;

import com.y271727uy.moderndelight.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

import java.util.List;
import java.util.Optional;
import com.y271727uy.moderndelight.item.tools.CrowbarItem;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;

public class DeepFryBasketBlock extends BaseEntityBlock implements com.y271727uy.moderndelight.util.block_util.BlockTooltipProvider {
    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
        return com.mojang.serialization.MapCodec.unit(this);
    }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public DeepFryBasketBlock() {
        super(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(Properties.ofFullCopy(Blocks.DIRT)
                .noOcclusion().destroyTime(0.0f).sound(net.minecraft.world.level.block.SoundType.LANTERN)));
    }
    private static final VoxelShape TYPE_WEST = Block.box(1,0,1,16,8,15);
    private static final VoxelShape TYPE_EAST = Block.box(0,0,1,15,8,15);
    private static final VoxelShape TYPE_SOUTH = Block.box(1,0,0,15,8,15);
    private static final VoxelShape TYPE_NORTH = Block.box(1,0,1,15,8,16);
    
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        if (direction == Direction.WEST){
            return TYPE_WEST;
        } else if (direction == Direction.EAST) {
            return TYPE_EAST;
        } else if (direction == Direction.NORTH){
            return TYPE_NORTH;
        } else {
            return TYPE_SOUTH;
        }
    }
    
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        Direction direction = state.getValue(FACING);
        if (direction == Direction.WEST){
            return TYPE_WEST;
        } else if (direction == Direction.EAST) {
            return TYPE_EAST;
        } else if (direction == Direction.NORTH){
            return TYPE_NORTH;
        } else {
            return TYPE_SOUTH;
        }
    }
    
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }
    
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext world, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag options) {
        CompoundTag nbtCompound = Optional.ofNullable(stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA)).map(d -> d.copyTagWithoutId()).orElse(null);
        if (nbtCompound != null) {
            if (nbtCompound.contains("Items")) {
                NonNullList<ItemStack> defaultedList = NonNullList.withSize(4, ItemStack.EMPTY);
                com.y271727uy.moderndelight.util.ItemNbt.loadItems(nbtCompound, defaultedList, java.util.Objects.requireNonNullElseGet(world.registries(), com.y271727uy.moderndelight.util.RegistryAccessUtil::get));
                for (ItemStack itemStack : defaultedList) {
                    if (!itemStack.isEmpty()) {
                        Component mutableText = itemStack.getHoverName().copy();
                        tooltip.accept(Component.literal(mutableText.getString() + " x" + itemStack.getCount()));
                    }
                }
            }
        }
    }

    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        BlockEntity blockEntity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof DeepFryBasketBlockEntity deepFryBasketBlockEntity) {
            ItemStack itemStack = new ItemStack(ModBlocks.DEEP_FRY_BASKET_ITEM.get());
            ;
            return List.of(itemStack);
        }
        return super.getDrops(state, builder);
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
        ItemStack itemStack = new ItemStack(ModBlocks.DEEP_FRY_BASKET_ITEM.get());
        if (level.getBlockEntity(pos) instanceof DeepFryBasketBlockEntity blockEntity) {
            ;
        }
        return itemStack;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
    
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING,rotation.rotate(state.getValue(FACING)));
    }
    
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (world.isClientSide()){
            return InteractionResult.SUCCESS;
        }
        if (CrowbarItem.isPlayerHoldingCrowbar(player)){
            Direction dir = state.getValue(FACING);
            switch (dir){
                case EAST -> world.setBlock(pos,state.setValue(FACING,Direction.SOUTH), 3);
                case SOUTH -> world.setBlock(pos,state.setValue(FACING,Direction.WEST), 3);
                case WEST -> world.setBlock(pos,state.setValue(FACING,Direction.NORTH), 3);
                case NORTH -> world.setBlock(pos,state.setValue(FACING,Direction.EAST), 3);
            }
            world.playSound(null,pos, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS,1.0f,world.getRandom().nextFloat()+0.8f);
        } else {
            if (world.getBlockEntity(pos) instanceof DeepFryBasketBlockEntity blockEntity){
                blockEntity.use(world,player,InteractionHand.MAIN_HAND);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeepFryBasketBlockEntity(pos,state);
    }
}
