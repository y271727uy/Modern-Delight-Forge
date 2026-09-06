package com.y271727uy.moderndelight.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.BiFunction;
import java.util.function.Function;

public final class RecipeCodecs {
    private RecipeCodecs() {
    }

    public static <T> MapCodec<T> ingredientsAndOutput(
            Function<T, NonNullList<Ingredient>> ingredients,
            Function<T, ItemStack> output,
            BiFunction<NonNullList<Ingredient>, ItemStack, T> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(recipe -> ingredients.apply(recipe)),
                ItemStack.CODEC.fieldOf("output").forGetter(output)
        ).apply(instance, (list, stack) -> {
            NonNullList<Ingredient> nonNull = NonNullList.create();
            nonNull.addAll(list);
            return factory.apply(nonNull, stack);
        }));
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, T> stream(
            Function<T, NonNullList<Ingredient>> ingredients,
            Function<T, ItemStack> output,
            BiFunction<NonNullList<Ingredient>, ItemStack, T> factory) {
        return StreamCodec.of((buf, recipe) -> {
            NonNullList<Ingredient> list = ingredients.apply(recipe);
            buf.writeVarInt(list.size());
            for (Ingredient ingredient : list) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
            }
            ItemStack.STREAM_CODEC.encode(buf, output.apply(recipe));
        }, buf -> {
            int size = buf.readVarInt();
            NonNullList<Ingredient> list = NonNullList.withSize(size, Ingredient.EMPTY);
            for (int i = 0; i < size; i++) {
                list.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
            }
            return factory.apply(list, ItemStack.STREAM_CODEC.decode(buf));
        });
    }
}
