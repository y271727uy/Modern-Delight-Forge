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
    public static final InstantNoodlesRecipe INSTANCE = new InstantNoodlesRecipe(CraftingBookCategory.MISC);

    public InstantNoodlesRecipe(CraftingBookCategory category) {
        super(category);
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

    public ItemStack assemble(CraftingInput inv, HolderLookup.Provider registries) {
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

    public static class Serializer implements RecipeSerializer<InstantNoodlesRecipe> {
        public static final MapCodec<InstantNoodlesRecipe> CODEC =
                MapCodec.unit(InstantNoodlesRecipe.INSTANCE);
        public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, InstantNoodlesRecipe> STREAM_CODEC =
                StreamCodec.unit(InstantNoodlesRecipe.INSTANCE);
        public MapCodec<InstantNoodlesRecipe> codec() { return CODEC; }
        public StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, InstantNoodlesRecipe> streamCodec() { return STREAM_CODEC; }
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "crafting_special_packaged_instant_noodles";
    }
}
