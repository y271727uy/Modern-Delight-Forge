package com.y271727uy.moderndelight.item.tools;

import com.y271727uy.moderndelight.tag.TagKeys;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class WhiskItem extends Item {
    private static final UUID BASE_ATTACK_DAMAGE_UUID = UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");
    private static final UUID BASE_ATTACK_SPEED_UUID = UUID.fromString("22653B89-116E-49DC-9B6B-9971489B5BE5");
    private final Multimap<Attribute, AttributeModifier> attributeModifiers;
    public WhiskItem(float attackDamage, float attackSpeed, ToolMaterial material, Item.Properties properties) {
        super(properties.durability(material.durability()).attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(net.minecraft.resources.Identifier.fromNamespaceAndPath("moderndelight", "attack_damage"), attackDamage + material.attackDamageBonus(), AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(net.minecraft.resources.Identifier.fromNamespaceAndPath("moderndelight", "attack_speed"), attackSpeed, AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build()));
        this.attributeModifiers = ImmutableMultimap.of();
    }
    public static final Set<Enchantment> ALLOWED_ENCHANTMENTS = Set.of();
        public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return ALLOWED_ENCHANTMENTS.contains(enchantment);
    }

        public boolean isCorrectToolForDrops(BlockState state) {
        return state.is(TagKeys.WHISK_MINEABLE);
    }

    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag context){
        if(net.minecraft.client.Minecraft.getInstance().hasShiftDown()){
            tooltip.accept(TextUtil.getShiftText(true));
            tooltip.accept(Component.literal(" "));
            tooltip.accept(Component.translatable("moderndelight.tooltips.whisk").withStyle(ChatFormatting.GRAY));
        }else {
            tooltip.accept(TextUtil.getShiftText(false));
        }
        super.appendHoverText(stack, level, display, tooltip, context);
    }

}
