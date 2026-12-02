package com.y271727uy.moderndelight.util;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;

import java.util.ArrayList;
import java.util.List;

/** Replacement for Forge's {@code IForgeRegistry#tags().getTag(key)} iteration over plain values. */
public final class TagValues {
    private TagValues() {
    }

    public static <T> List<T> of(Registry<T> registry, TagKey<T> tag) {
        List<T> values = new ArrayList<>();
        for (Holder<T> holder : registry.getTagOrEmpty(tag)) {
            values.add(holder.value());
        }
        return values;
    }
}
