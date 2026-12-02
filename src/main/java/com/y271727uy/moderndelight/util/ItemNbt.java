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

    /** Stores {@code tag} as the block entity data of {@code stack} (26.1 replacement for the CompoundTag overload). */
    public static void setBlockEntityData(ItemStack stack, net.minecraft.world.level.block.entity.BlockEntityType<?> type, CompoundTag tag) {
        CompoundTag data = tag.copy();
        data.remove("id");
        stack.set(DataComponents.BLOCK_ENTITY_DATA, net.minecraft.world.item.component.TypedEntityData.of(type, data));
    }

    /** Reads an {@code Items} list written by {@link net.minecraft.world.ContainerHelper} from a plain tag. */
    public static void loadItems(CompoundTag tag, net.minecraft.core.NonNullList<ItemStack> items, net.minecraft.core.HolderLookup.Provider registries) {
        net.minecraft.world.ContainerHelper.loadAllItems(
                net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, registries, tag), items);
    }

    /** Writes {@code items} like {@link net.minecraft.world.ContainerHelper} into {@code tag}. */
    public static CompoundTag saveItems(CompoundTag tag, net.minecraft.core.NonNullList<ItemStack> items, net.minecraft.core.HolderLookup.Provider registries) {
        net.minecraft.world.level.storage.TagValueOutput output =
                net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, registries);
        net.minecraft.world.ContainerHelper.saveAllItems(output, items);
        tag.merge(output.buildResult());
        return tag;
    }

    /** Serialises one stack (with its components) to a tag; empty stacks give an empty tag. */
    public static CompoundTag saveStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return new CompoundTag();
        }
        var ops = RegistryAccessUtil.get().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
        return ItemStack.CODEC.encodeStart(ops, stack).result()
                .filter(t -> t instanceof CompoundTag).map(t -> (CompoundTag) t).orElseGet(CompoundTag::new);
    }

    /** Reads a stack written by {@link #saveStack}; empty or invalid tags give {@link ItemStack#EMPTY}. */
    public static ItemStack loadStack(@Nullable CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return ItemStack.EMPTY;
        }
        var ops = RegistryAccessUtil.get().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
        return ItemStack.CODEC.parse(ops, tag).result().orElse(ItemStack.EMPTY);
    }

    /** Loads a plain tag (e.g. item block entity data) into {@code blockEntity}, keeping its position and type. */
    public static void loadBlockEntity(net.minecraft.world.level.block.entity.BlockEntity blockEntity, CompoundTag tag,
                                       net.minecraft.core.HolderLookup.Provider registries) {
        blockEntity.loadCustomOnly(net.minecraft.world.level.storage.TagValueInput.create(
                net.minecraft.util.ProblemReporter.DISCARDING, registries, tag));
    }
}
