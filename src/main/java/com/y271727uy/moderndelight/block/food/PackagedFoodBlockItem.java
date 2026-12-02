package com.y271727uy.moderndelight.block.food;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** A placeable dish that can also be eaten directly, giving its container (plate, clay pot...) back. */
public class PackagedFoodBlockItem extends BlockItem {
    private final Item packageItem;

    public PackagedFoodBlockItem(Block block, int hunger, float saturation, Item packageItem) {
        super(block, properties(hunger, saturation, packageItem));
        this.packageItem = packageItem;
    }

    public static Item.Properties properties(int hunger, float saturation, Item packageItem) {
        return com.y271727uy.moderndelight.util.RegistryIds.itemProps().stacksTo(16)
                .food(new FoodProperties.Builder().nutrition(hunger).saturationModifier(saturation).build())
                .craftRemainder(packageItem);
    }

    public Item getPackageItem() {
        return packageItem;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        returnPackage(stack, user, packageItem);
        return super.finishUsingItem(stack, level, user);
    }

    public static void returnPackage(ItemStack stack, LivingEntity user, Item packageItem) {
        if (user instanceof Player player) {
            if (stack.getCount() == 1) {
                player.setItemInHand(player.getUsedItemHand(), packageItem.getDefaultInstance());
            } else if (!player.getInventory().add(packageItem.getDefaultInstance())) {
                player.drop(packageItem.getDefaultInstance(), false);
            }
        }
    }
}
