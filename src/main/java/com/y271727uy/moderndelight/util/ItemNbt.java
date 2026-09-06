package com.y271727uy.moderndelight.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public final class ItemNbt {
    private ItemNbt() {
    }

    public static boolean has(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && !data.isEmpty();
    }

    @Nullable
    public static CompoundTag get(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || data.isEmpty() ? null : data.copyTag();
    }

    public static CompoundTag getOrCreate(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty()) {
            CompoundTag tag = new CompoundTag();
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            return tag.copy();
        }
        return data.copyTag();
    }

    public static void set(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> editor) {
        CompoundTag tag = getOrCreate(stack);
        editor.accept(tag);
        set(stack, tag);
    }

    @Nullable
    public static CompoundTag getElement(ItemStack stack, String key) {
        CompoundTag root = get(stack);
        if (root == null || !root.contains(key)) {
            return null;
        }
        return root.getCompoundOrEmpty(key);
    }

    public static CompoundTag getOrCreateElement(ItemStack stack, String key) {
        CompoundTag root = getOrCreate(stack);
        CompoundTag child = root.getCompoundOrEmpty(key);
        root.put(key, child);
        set(stack, root);
        return child;
    }

    @Nullable
    public static CompoundTag getBlockEntityData(ItemStack stack) {
        var data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? null : data.copyTagWithoutId();
    }
}
