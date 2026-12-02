package com.y271727uy.moderndelight.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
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
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Bridges the 1.20.1 JSON recipe format onto 26.1 {@link MapCodec}/{@link StreamCodec}, so the mod's recipe
 * files keep loading unchanged. Legacy ingredients ({@code {"item": ...}}, {@code {"tag": ...}}) and results
 * ({@code {"item": ..., "count": n}}) are accepted next to the 26.1 forms.
 */
public final class RecipeCodecs {
    /** JSON ops carrying the registry lookup of the recipe being decoded (26.1 ingredients need it). */
    private static final ThreadLocal<DynamicOps<JsonElement>> JSON_OPS = new ThreadLocal<>();

    private RecipeCodecs() {
    }

    private static DynamicOps<JsonElement> jsonOps() {
        DynamicOps<JsonElement> ops = JSON_OPS.get();
        return ops != null ? ops : JsonOps.INSTANCE;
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
                DynamicOps<JsonElement> previous = JSON_OPS.get();
                if (ops instanceof net.minecraft.resources.RegistryOps<U> registryOps) {
                    JSON_OPS.set(registryOps.withParent(JsonOps.INSTANCE));
                }
                try {
                    return DataResult.success(parser.apply(json));
                } catch (RuntimeException e) {
                    return DataResult.error(() -> "Failed to parse recipe: " + e.getMessage());
                } finally {
                    if (previous != null) {
                        JSON_OPS.set(previous);
                    } else {
                        JSON_OPS.remove();
                    }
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

    /** Recipes made of an {@code ingredients} array and an {@code output} stack. */
    public static <T> MapCodec<T> ingredientsAndOutput(
            Function<T, NonNullList<Ingredient>> ingredients,
            Function<T, RecipeStack> output,
            BiFunction<NonNullList<Ingredient>, RecipeStack, T> factory) {
        return json(json -> factory.apply(
                ingredients(json, "ingredients", -1),
                itemStack(GsonHelper.getAsJsonObject(json, "output"))));
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, T> stream(
            Function<T, NonNullList<Ingredient>> ingredients,
            Function<T, RecipeStack> output,
            BiFunction<NonNullList<Ingredient>, RecipeStack, T> factory) {
        return stream((buf, recipe) -> {
            writeIngredients(buf, ingredients.apply(recipe));
            writeItem(buf, output.apply(recipe));
        }, buf -> factory.apply(readIngredients(buf), readStack(buf)));
    }

    // ---- JSON helpers ----

    /** Converts a 1.20.1 ingredient to its 26.1 JSON form ({@code "id"}, {@code "#tag"} or a list). */
    public static JsonElement modernIngredient(JsonElement json) {
        if (json.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement element : json.getAsJsonArray()) {
                out.add(modernIngredient(element));
            }
            return out.size() == 1 ? out.get(0) : out;
        }
        if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            if (object.has("item") && object.size() == 1) {
                return new JsonPrimitive(GsonHelper.getAsString(object, "item"));
            }
            if (object.has("tag") && object.size() == 1) {
                return new JsonPrimitive("#" + GsonHelper.getAsString(object, "tag"));
            }
        }
        return json;
    }

    public static Ingredient ingredient(JsonElement json) {
        return Ingredient.CODEC.parse(jsonOps(), modernIngredient(json)).getOrThrow(JsonParseException::new);
    }

    /**
     * Reads {@code size} ingredients from the array {@code key}; a negative size reads the whole array.
     */
    public static NonNullList<Ingredient> ingredients(JsonObject json, String key, int size) {
        JsonArray array = GsonHelper.getAsJsonArray(json, key);
        int count = size < 0 ? array.size() : size;
        if (array.size() < count) {
            throw new JsonSyntaxException("Expected " + count + " ingredients in '" + key + "', found " + array.size());
        }
        NonNullList<Ingredient> list = NonNullList.create();
        for (int i = 0; i < count; i++) {
            list.add(ingredient(array.get(i)));
        }
        return list;
    }

    /** Accepts {@code {"item": ..., "count": n}} (1.20.1) and {@code {"id": ..., "count": n}} (26.1). */
    public static RecipeStack itemStack(JsonObject json) {
        String key = json.has("item") ? "item" : "id";
        String name = GsonHelper.getAsString(json, key);
        Item item = item(name);
        if (item == Items.AIR) {
            if (Identifier.tryParse(name) != null && Identifier.parse(name).equals(BuiltInRegistries.ITEM.getKey(Items.AIR))) {
                return RecipeStack.EMPTY;
            }
            throw new JsonSyntaxException("Unknown item '" + name + "'");
        }
        return RecipeStack.of(item, GsonHelper.getAsInt(json, "count", 1));
    }

    public static Item item(String name) {
        Identifier id = Identifier.tryParse(name);
        return id == null ? Items.AIR : BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
    }

    public static Fluid fluid(String name) {
        Identifier id = Identifier.tryParse(name);
        if (id == null || !BuiltInRegistries.FLUID.containsKey(id)) {
            throw new JsonSyntaxException("Unknown fluid '" + name + "'");
        }
        return BuiltInRegistries.FLUID.getValue(id);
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
        NonNullList<Ingredient> list = NonNullList.create();
        for (int i = 0; i < size; i++) {
            list.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        return list;
    }

    public static void writeItem(RegistryFriendlyByteBuf buf, ItemStack stack) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
    }

    public static ItemStack readItem(RegistryFriendlyByteBuf buf) {
        return ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
    }

    public static RecipeStack readStack(RegistryFriendlyByteBuf buf) {
        return RecipeStack.of(readItem(buf));
    }

    public static void writeItem(RegistryFriendlyByteBuf buf, RecipeStack stack) {
        writeItem(buf, stack.get());
    }
}
