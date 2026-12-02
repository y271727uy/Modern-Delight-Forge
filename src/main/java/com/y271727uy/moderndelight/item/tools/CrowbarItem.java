package com.y271727uy.moderndelight.item.tools;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.y271727uy.moderndelight.sound.ModSounds;
import com.y271727uy.moderndelight.tag.TagKeys;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.UUID;
import com.y271727uy.moderndelight.advancement.ModCriteria;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class CrowbarItem extends Item {
    public static final java.util.Set<net.minecraft.resources.ResourceKey<Enchantment>> ALLOWED_ENCHANTMENTS = java.util.Set.of(
            Enchantments.SHARPNESS,
            Enchantments.SMITE,
            Enchantments.BANE_OF_ARTHROPODS,
            Enchantments.KNOCKBACK,
            Enchantments.FIRE_ASPECT,
            Enchantments.LOOTING,
            Enchantments.UNBREAKING);

    public CrowbarItem(Tier material, float attackDamage, float attackSpeed) {
        super(new Item.Properties().durability(material.getUses()).attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID,
                        attackDamage + material.getAttackDamageBonus(), AttributeModifier.Operation.ADD_VALUE),
                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID,
                        attackSpeed, AttributeModifier.Operation.ADD_VALUE),
                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build()));
    }

    public static boolean isPlayerHoldingCrowbar(Player player) {
        return player != null && player.getMainHandItem().is(TagKeys.CROWBARS);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, net.minecraft.core.Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey().map(ALLOWED_ENCHANTMENTS::contains).orElse(false);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, net.minecraft.core.Holder<Enchantment> enchantment) {
        return supportsEnchantment(stack, enchantment);
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, java.util.List<Component> tooltip, TooltipFlag context){
        if(net.minecraft.client.gui.screens.Screen.hasShiftDown()){
            tooltip.add(TextUtil.getShiftText(true));
            tooltip.add(Component.literal(" "));
            tooltip.add(Component.translatable("moderndelight.tooltips.crowbar").withStyle(ChatFormatting.GRAY));
        }else {
            tooltip.add(TextUtil.getShiftText(false));
        }
        super.appendHoverText(stack, level, tooltip, context);
    }
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide){
            return InteractionResult.SUCCESS;
        }
        BlockPos blockPos = context.getClickedPos();
        BlockState targetState = level.getBlockState(blockPos);
        if (context.getPlayer() == null) {
            return InteractionResult.PASS;
        }
        context.getItemInHand().hurtAndBreak(1, context.getPlayer(),
                context.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND
                        : EquipmentSlot.OFFHAND);
        if (targetState.is(BlockTags.NEEDS_IRON_TOOL) || targetState.is(BlockTags.NEEDS_DIAMOND_TOOL)) {
            level.playSound(null, blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                    ModSounds.ITEM_CROWBAR_HIT.get(),
                    SoundSource.BLOCKS,
                    1.0f, level.getRandom().nextFloat()+1.0f);
            return InteractionResult.CONSUME;
        }
        if (targetState.is(TagKeys.CROWBAR_DESTROYABLE)){
            if (level.getRandom().nextDouble() < 0.35){
                level.playSound(null, blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                        ModSounds.ITEM_CROWBAR_HIT.get(),
                        SoundSource.BLOCKS,
                        0.3f, level.getRandom().nextFloat()+2.0f);
                level.destroyBlock(blockPos, true, context.getPlayer());
                if (context.getPlayer() instanceof ServerPlayer serverPlayer) {
                    ModCriteria.CROWBAR_PRY.trigger(serverPlayer);
                }
            } else {
                level.playSound(null, blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                        ModSounds.ITEM_CROWBAR_HIT.get(),
                        SoundSource.BLOCKS,
                        0.6f, level.getRandom().nextFloat()+1.0f);
            }
        }
        return InteractionResult.CONSUME;
    }

    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(3, attacker, EquipmentSlot.MAINHAND);
            return true;
    }

    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }
}
