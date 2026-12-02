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
import net.minecraft.world.item.ToolMaterial;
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
    private static final UUID BASE_ATTACK_DAMAGE_UUID = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");
    private static final UUID BASE_ATTACK_SPEED_UUID = UUID.fromString("22653B89-116E-49DC-9B6B-9971489B5BE5");
    private final Multimap<Attribute, AttributeModifier> attributeModifiers;
    public static final java.util.Set<net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment>> ALLOWED_ENCHANTMENTS = java.util.Set.of(
            net.minecraft.world.item.enchantment.Enchantments.SHARPNESS,
            net.minecraft.world.item.enchantment.Enchantments.SMITE,
            net.minecraft.world.item.enchantment.Enchantments.BANE_OF_ARTHROPODS,
            net.minecraft.world.item.enchantment.Enchantments.KNOCKBACK,
            net.minecraft.world.item.enchantment.Enchantments.FIRE_ASPECT,
            net.minecraft.world.item.enchantment.Enchantments.LOOTING,
            net.minecraft.world.item.enchantment.Enchantments.UNBREAKING);
    public CrowbarItem(ToolMaterial material, float attackDamage, float attackSpeed) {
        super(com.y271727uy.moderndelight.util.RegistryIds.itemProps().durability(material.durability()).attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(net.minecraft.resources.Identifier.fromNamespaceAndPath("moderndelight", "attack_damage"), attackDamage + material.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(net.minecraft.resources.Identifier.fromNamespaceAndPath("moderndelight", "attack_speed"), attackSpeed, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build()));
        this.attributeModifiers = ImmutableMultimap.of();
    }

    public static boolean isPlayerHoldingCrowbar(Player player) {
        return player != null && player.getMainHandItem().is(TagKeys.CROWBARS);
    }

    public boolean canApplyAtEnchantingTable(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
        return enchantment.unwrapKey().map(ALLOWED_ENCHANTMENTS::contains).orElse(false);
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context){
        if(net.minecraft.client.Minecraft.getInstance().hasShiftDown()){
            tooltip.accept(TextUtil.getShiftText(true));
            tooltip.accept(Component.literal(" "));
            tooltip.accept(Component.translatable("moderndelight.tooltips.crowbar").withStyle(ChatFormatting.GRAY));
        }else {
            tooltip.accept(TextUtil.getShiftText(false));
        }
        super.appendHoverText(stack, level, display, tooltip, context);
    }
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()){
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

    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(3, attacker, EquipmentSlot.MAINHAND);
    }

    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(2, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }

}
