package com.y271727uy.moderndelight.item.tools;

import com.y271727uy.moderndelight.enchantment.ModEnchantments;
import com.y271727uy.moderndelight.recipe.custom.GrindingRecipe;
import com.y271727uy.moderndelight.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.SimpleContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.TooltipFlag;

public class StoneMortarItem extends Item {
    public StoneMortarItem(ToolMaterial material, Properties properties) {
        super(properties.durability(material.durability()));
    }
    
        public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.EAT;
    }

    public SoundEvent getEatingSound() {
        return ModSounds.ITEM_STONE_MORTAR_WORKING.get();
    }

    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return 40;
    }

    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof Player player && !level.isClientSide()){
            CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getElement(stack, "crafting_stack");
            if (nbt != null){
                ItemStack input = com.y271727uy.moderndelight.util.ItemNbt.loadStack(nbt);
                int grindingLevel = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                        .get(ModEnchantments.FINE_GRINDING)
                        .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                        .orElse(0);
                List<ItemStack> outputs = craft(input,level,grindingLevel);
                for (ItemStack itemStack : outputs){
                    player.getInventory().add(itemStack);
                }
            }
            com.y271727uy.moderndelight.util.ItemNbt.update(stack, tag -> tag.remove("crafting_stack"));
            stack.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return stack;
    }

    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingUseTicks) {
        if (!level.isClientSide() && user instanceof Player player){
            CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getElement(stack, "crafting_stack");
            if (nbt != null){
                ItemStack input = com.y271727uy.moderndelight.util.ItemNbt.loadStack(nbt);
                player.getInventory().add(input);
                BlockPos pos = user.blockPosition();
                level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS,1.0f,level.getRandom().nextFloat() + 0.8f);
            }
            com.y271727uy.moderndelight.util.ItemNbt.update(stack, tag -> tag.remove("crafting_stack"));
        }
        super.releaseUsing(stack, level, user, remainingUseTicks);
        return true;
    }

    private static List<ItemStack> craft(ItemStack stack, Level level, int fine_grindingLevel){
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0,stack);
        Optional<GrindingRecipe> match = level.getServer().getRecipeManager()
                .getRecipeFor(GrindingRecipe.Type.INSTANCE, new com.y271727uy.moderndelight.recipe.ContainerRecipeInput(inventory), level).map(net.minecraft.world.item.crafting.RecipeHolder::value);
        List<ItemStack> outputs = new ArrayList<>();
        if (match.isPresent()){
            float luck = fine_grindingLevel * 0.2f;
            ItemStack out1 = match.get().getOutput().copy();
            ItemStack out2 = match.get().getChancedOutput().copy();
            if (Math.random() < luck){
                int count1 = out1.getCount() + level.getRandom().nextInt(fine_grindingLevel + 1) + 1;
                int count2 = out2.getCount() + level.getRandom().nextInt(fine_grindingLevel + 1) + 1;
                out1.setCount(Math.min(count1, out1.getMaxStackSize()));
                out2.setCount(Math.min(count2, out2.getMaxStackSize()));
            }
            outputs.add(out1);
            float chance = match.get().getChance();
            if (Math.random() < chance){
                outputs.add(out2);
            }
        }
        return outputs;
    }
    private static boolean hasRecipe(ItemStack stack, Level level) {
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0,stack);
        Optional<GrindingRecipe> match = level.getServer().getRecipeManager()
                .getRecipeFor(GrindingRecipe.Type.INSTANCE, new com.y271727uy.moderndelight.recipe.ContainerRecipeInput(inventory), level).map(net.minecraft.world.item.crafting.RecipeHolder::value);
        return match.isPresent();
    }
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack thisStack = user.getItemInHand(hand);
        ItemStack cachedStack = getInsideStack(thisStack);
        if (cachedStack.isEmpty()){
            ItemStack input;
            if (hand == InteractionHand.MAIN_HAND){
                input = user.getOffhandItem();
            } else {
                input = user.getMainHandItem();
            }
            if (hasRecipe(input,level)){
                if (!level.isClientSide()){
                    ItemStack newInput = input.copy();
                    newInput.setCount(1);
                    com.y271727uy.moderndelight.util.ItemNbt.update(thisStack, tag -> tag.put("crafting_stack", com.y271727uy.moderndelight.util.ItemNbt.saveStack(newInput)));
                    input.shrink(1);
                    user.startUsingItem(hand);
                }
                return InteractionResult.SUCCESS;
            }
        } else {
            if (!level.isClientSide()){
                user.getInventory().add(cachedStack);
                com.y271727uy.moderndelight.util.ItemNbt.update(thisStack, tag -> tag.remove("crafting_stack"));
                BlockPos pos = user.blockPosition();
                level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS,1.0f,level.getRandom().nextFloat() + 0.8f);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }
    public static ItemStack getInsideStack(ItemStack stack){
        CompoundTag nbt = com.y271727uy.moderndelight.util.ItemNbt.getElement(stack, "crafting_stack");
        return com.y271727uy.moderndelight.util.ItemNbt.loadStack(nbt);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext level, net.minecraft.world.item.component.TooltipDisplay display,
                                java.util.function.Consumer<Component> tooltip, TooltipFlag context) {
        if (net.minecraft.client.Minecraft.getInstance().hasShiftDown()) {
            tooltip.accept(TextUtil.getShiftText(true));
            tooltip.accept(Component.literal(" "));
            TextUtil.generateToolTip(Component.translatable(TextUtil.STONE_MORTAR)).forEach(tooltip);
        } else {
            tooltip.accept(TextUtil.getShiftText(false));
        }
        super.appendHoverText(stack, level, display, tooltip, context);
    }
}
