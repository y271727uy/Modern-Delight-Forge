package com.y271727uy.moderndelight.recipe.custom;

import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.util.ItemNbt;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;

public class InstantNoodlesRecipe extends CustomRecipe {
    public static final InstantNoodlesRecipe INSTANCE = new InstantNoodlesRecipe();

    public InstantNoodlesRecipe() {
        super();
    }

    public InstantNoodlesRecipe(CraftingBookCategory category) {
        this();
    }

    public boolean matches(CraftingInput inv, Level world) {
        boolean hasPackage = false;
        boolean hasFriedNoodles = false;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.MULTIFUNCTIONAL_WRAPPING_PAPER.get())) {
                hasPackage = true;
            } else if (stack.is(ModItems.FRIED_NOODLES.get())) {
                hasFriedNoodles = true;
            }
        }
        return hasPackage && hasFriedNoodles;
    }

    public ItemStack assemble(CraftingInput inv) {
        ItemStack result = new ItemStack(ModItems.PACKAGED_INSTANT_NOODLES.get());
        CompoundTag nbt = ItemNbt.getOrCreateElement(result, "instant_noodles_ingredients");
        int counter = 1;
        boolean hasPackage = false;
        boolean hasFriedNoodles = false;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ModItems.MULTIFUNCTIONAL_WRAPPING_PAPER.get()) && !hasPackage) {
                hasPackage = true;
            } else if (stack.is(ModItems.FRIED_NOODLES.get()) && !hasFriedNoodles) {
                hasFriedNoodles = true;
            } else {
                nbt.putString("ingredients_" + counter, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
                counter++;
            }
        }
        ItemNbt.update(result, tag -> tag.put("instant_noodles_ingredients", nbt));
        return result;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    public RecipeSerializer<InstantNoodlesRecipe> getSerializer() {
        return Serializer.INSTANCE;
    }

    public static class Serializer {
        public static final RecipeSerializer<InstantNoodlesRecipe> INSTANCE =
                new RecipeSerializer<>(
                        MapCodec.unit(InstantNoodlesRecipe.INSTANCE),
                        StreamCodec.unit(InstantNoodlesRecipe.INSTANCE));
        public static final String ID = "crafting_special_packaged_instant_noodles";
    }
}
