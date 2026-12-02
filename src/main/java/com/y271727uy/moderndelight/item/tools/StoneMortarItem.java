package com.y271727uy.moderndelight.item.tools;

import com.y271727uy.moderndelight.enchantment.ModEnchantments;
import com.y271727uy.moderndelight.recipe.ContainerRecipeInput;
import com.y271727uy.moderndelight.recipe.custom.GrindingRecipe;
import com.y271727uy.moderndelight.sound.ModSounds;
import com.y271727uy.moderndelight.util.ItemNbt;
import com.y271727uy.moderndelight.util.TextUtil;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StoneMortarItem extends Item {
    private static final String CRAFTING_STACK = "crafting_stack";

    public StoneMortarItem(Tier material, Properties properties) {
        super(properties.durability(material.getUses()));
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.is(ModEnchantments.FINE_GRINDING) || enchantment.is(Enchantments.UNBREAKING);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return supportsEnchantment(stack, enchantment);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public SoundEvent getEatingSound() {
        return ModSounds.ITEM_STONE_MORTAR_WORKING.get();
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 40;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (user instanceof Player player && !level.isClientSide) {
            ItemStack input = getInsideStack(stack, level.registryAccess());
            if (!input.isEmpty()) {
                int grindingLevel = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                        .get(ModEnchantments.FINE_GRINDING)
                        .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                        .orElse(0);
                for (ItemStack itemStack : craft(input, level, grindingLevel)) {
                    player.getInventory().add(itemStack);
                }
            }
            ItemNbt.update(stack, tag -> tag.remove(CRAFTING_STACK));
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        return stack;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingUseTicks) {
        if (!level.isClientSide && user instanceof Player player) {
            ItemStack input = getInsideStack(stack, level.registryAccess());
            if (!input.isEmpty()) {
                player.getInventory().add(input);
                BlockPos pos = user.blockPosition();
                level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS,
                        1.0f, level.getRandom().nextFloat() + 0.8f);
            }
            ItemNbt.update(stack, tag -> tag.remove(CRAFTING_STACK));
        }
        super.releaseUsing(stack, level, user, remainingUseTicks);
    }

    private static Optional<GrindingRecipe> findRecipe(ItemStack stack, Level level) {
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0, stack);
        return level.getRecipeManager()
                .getRecipeFor(GrindingRecipe.Type.INSTANCE, new ContainerRecipeInput(inventory), level)
                .map(RecipeHolder::value);
    }

    private static List<ItemStack> craft(ItemStack stack, Level level, int fineGrindingLevel) {
        Optional<GrindingRecipe> match = findRecipe(stack, level);
        List<ItemStack> outputs = new ArrayList<>();
        if (match.isPresent()) {
            float luck = fineGrindingLevel * 0.2f;
            ItemStack out1 = match.get().getOutput().copy();
            ItemStack out2 = match.get().getChancedOutput().copy();
            if (Math.random() < luck) {
                int count1 = out1.getCount() + level.getRandom().nextInt(fineGrindingLevel + 1) + 1;
                int count2 = out2.getCount() + level.getRandom().nextInt(fineGrindingLevel + 1) + 1;
                out1.setCount(Math.min(count1, out1.getMaxStackSize()));
                out2.setCount(Math.min(count2, out2.getMaxStackSize()));
            }
            outputs.add(out1);
            if (Math.random() < match.get().getChance()) {
                outputs.add(out2);
            }
        }
        return outputs;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack thisStack = user.getItemInHand(hand);
        ItemStack cachedStack = getInsideStack(thisStack, level.registryAccess());
        if (cachedStack.isEmpty()) {
            ItemStack input = hand == InteractionHand.MAIN_HAND ? user.getOffhandItem() : user.getMainHandItem();
            if (findRecipe(input, level).isPresent()) {
                if (!level.isClientSide) {
                    ItemStack newInput = input.copy();
                    newInput.setCount(1);
                    CompoundTag saved = (CompoundTag) newInput.save(level.registryAccess());
                    ItemNbt.update(thisStack, tag -> tag.put(CRAFTING_STACK, saved));
                    input.shrink(1);
                    user.startUsingItem(hand);
                }
                return InteractionResultHolder.consume(user.getItemInHand(hand));
            }
        } else {
            if (!level.isClientSide) {
                user.getInventory().add(cachedStack);
                ItemNbt.update(thisStack, tag -> tag.remove(CRAFTING_STACK));
                BlockPos pos = user.blockPosition();
                level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS,
                        1.0f, level.getRandom().nextFloat() + 0.8f);
            }
            return InteractionResultHolder.success(user.getItemInHand(hand));
        }
        return InteractionResultHolder.fail(user.getItemInHand(hand));
    }

    public static ItemStack getInsideStack(ItemStack stack, HolderLookup.Provider registries) {
        CompoundTag nbt = ItemNbt.getElement(stack, CRAFTING_STACK);
        return nbt == null || nbt.isEmpty() ? ItemStack.EMPTY : ItemStack.parseOptional(registries, nbt);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            tooltip.add(TextUtil.getShiftText(true));
            tooltip.add(Component.literal(" "));
            tooltip.addAll(TextUtil.generateToolTip(Component.translatable(TextUtil.STONE_MORTAR)));
        } else {
            tooltip.add(TextUtil.getShiftText(false));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
