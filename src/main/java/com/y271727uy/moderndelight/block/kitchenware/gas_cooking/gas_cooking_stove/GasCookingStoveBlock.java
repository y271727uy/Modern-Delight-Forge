package com.y271727uy.moderndelight.block.kitchenware.gas_cooking.gas_cooking_stove;

import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.sound.ModSounds;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;

import java.util.List;
import com.y271727uy.moderndelight.advancement.ModCriteria;
import com.y271727uy.moderndelight.advancement.util.StoveClickTracker;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.TooltipFlag;

public class GasCookingStoveBlock extends AbstractGasCookingStoveBlock implements com.y271727uy.moderndelight.util.block_util.BlockTooltipProvider {
    public GasCookingStoveBlock() {
        super(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion()));
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext world, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag options) {
        if(net.minecraft.client.Minecraft.getInstance().hasShiftDown()){
            tooltip.accept(TextUtil.getShiftText(true));
            tooltip.accept(Component.literal(" "));
            TextUtil.generateToolTip(Component.translatable(TextUtil.GAS_COOKING_STOVE)).forEach(tooltip);
        }else {
            tooltip.accept(TextUtil.getShiftText(false));
        }
    }

    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!world.isClientSide()){
            if (player instanceof ServerPlayer serverPlayer){
                ModCriteria.FAST_STOVE_CLICK.trigger(serverPlayer,
                        StoveClickTracker.recordClick(serverPlayer.getUUID()));
            }
            if (world.getRandom().nextFloat()>0.5){
                world.playSound(null, pos.getX() + .5f, pos.getY() + .5f, pos.getZ() + .5f,
                        ModSounds.BLOCK_GAS_COOKING_STOVE_IGNITE.get(), net.minecraft.sounds.SoundSource.BLOCKS,
                        2.0f, world.getRandom().nextFloat()+0.5f);
            } else {
                world.playSound(null, pos.getX() + .5f, pos.getY() + .5f, pos.getZ() + .5f,
                        net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE, net.minecraft.sounds.SoundSource.BLOCKS,
                        1.0f, world.getRandom().nextFloat()+0.5f);
                if (state.getValue(HAS_BRACKET)){
                    world.setBlock(pos, ModBlocks.BURNING_GAS_COOKING_STOVE.get().defaultBlockState().setValue(BurningGasCookingStoveBlock.HAS_BRACKET,true), 3);
                } else {
                    world.setBlock(pos, ModBlocks.BURNING_GAS_COOKING_STOVE.get().defaultBlockState(), 3);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }
}
