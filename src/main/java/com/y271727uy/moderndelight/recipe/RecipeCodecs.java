package com.y271727uy.moderndelight.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Bridges the 1.20.1 JSON recipe format ({@code fromJson}/{@code toNetwork}/{@code fromNetwork}) onto
 * 1.21.1 {@link MapCodec}/{@link StreamCodec}, so the existing recipe files keep loading unchanged.
 */
public final class RecipeCodecs {
    private RecipeCodecs() {
    }

    /** A decode-only map codec that hands the whole recipe object to a JSON parser. */
    public static <T> MapCodec<T> json(Function<JsonObject, T> parser) {
        return new MapCodec<>() {
            @Override
            public <U> Stream<U> keys(DynamicOps<U> ops) {
                return Stream.empty();
            }

            @Override
            public <U> DataResult<T> decode(DynamicOps<U> ops, MapLike<U> input) {
                JsonObject json = new JsonObject();
                input.entries().forEach(pair -> ops.getStringValue(pair.getFirst()).result().ifPresent(key ->
                        json.add(key, ops.convertTo(JsonOps.INSTANCE, pair.getSecond()))));
                try {
                    return DataResult.success(parser.apply(json));
                } catch (RuntimeException e) {
                    return DataResult.error(() -> "Failed to parse recipe: " + e.getMessage());
                }
            }

            @Override
            public <U> RecordBuilder<U> encode(T input, DynamicOps<U> ops, RecordBuilder<U> prefix) {
                return prefix.withErrorsFrom(DataResult.error(() -> "Encoding recipes to JSON is not supported"));
            }
        };
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, T> stream(BiConsumer<RegistryFriendlyByteBuf, T> writer,
                                                                     Function<RegistryFriendlyByteBuf, T> reader) {
        return StreamCodec.of(writer::accept, reader::apply);
    }

    // ---- JSON helpers ----

    public static Ingredient ingredient(JsonElement json) {
        return Ingredient.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
    }

    public static NonNullList<Ingredient> ingredients(JsonObject json, String key, int size) {
        var array = GsonHelper.getAsJsonArray(json, key);
        NonNullList<Ingredient> list = NonNullList.withSize(size, Ingredient.EMPTY);
        for (int i = 0; i < size; i++) {
            list.set(i, ingredient(array.get(i)));
        }
        return list;
    }

    /** Accepts both {@code {"item": ..., "count": n}} (1.20.1) and {@code {"id": ..., "count": n}} (1.21.1). */
    public static ItemStack itemStack(JsonObject json) {
        String key = json.has("item") ? "item" : "id";
        String name = GsonHelper.getAsString(json, key);
        Item item = item(name);
        if (item == Items.AIR) {
            throw new JsonSyntaxException("Unknown item '" + name + "'");
        }
        return new ItemStack(item, GsonHelper.getAsInt(json, "count", 1));
    }

    public static Item item(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null ? Items.AIR : BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
    }

    public static Fluid fluid(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        if (id == null || !BuiltInRegistries.FLUID.containsKey(id)) {
            throw new JsonSyntaxException("Unknown fluid '" + name + "'");
        }
        return BuiltInRegistries.FLUID.get(id);
    }

    // ---- network helpers ----

    public static void writeIngredients(RegistryFriendlyByteBuf buf, NonNullList<Ingredient> list) {
        buf.writeVarInt(list.size());
        for (Ingredient ingredient : list) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
    }

    public static NonNullList<Ingredient> readIngredients(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        NonNullList<Ingredient> list = NonNullList.withSize(size, Ingredient.EMPTY);
        for (int i = 0; i < size; i++) {
            list.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        return list;
    }

    public static void writeItem(RegistryFriendlyByteBuf buf, ItemStack stack) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
    }

    public static ItemStack readItem(RegistryFriendlyByteBuf buf) {
        return ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
    }
}
