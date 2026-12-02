package com.y271727uy.moderndelight.block.food;

import com.y271727uy.moderndelight.block.geo.SimpleGeoBlockItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** The British breakfast plate: GeckoLib-rendered, edible, and gives the wooden plate back. */
public class BritishBreakfastBlockItem extends SimpleGeoBlockItem {
    private final Item packageItem;

    public BritishBreakfastBlockItem(Block block, int hunger, float saturation, Item packageItem) {
        super(block, PackagedFoodBlockItem.properties(hunger, saturation, packageItem), "british_breakfast", null);
        this.packageItem = packageItem;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        PackagedFoodBlockItem.returnPackage(stack, user, packageItem);
        return super.finishUsingItem(stack, level, user);
    }
}
