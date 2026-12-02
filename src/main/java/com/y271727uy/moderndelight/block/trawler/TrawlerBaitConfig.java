package com.y271727uy.moderndelight.block.trawler;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import javax.annotation.Nullable;

public record TrawlerBaitConfig(@Nullable ResourceLocation baitItem, @Nullable TagKey<Item> baitTag, int intervalTicks,
                                float probabilityOfConsume, @Nullable ResourceLocation lootTable) {
    public boolean matches(Item item) {
        if (baitItem != null) {
            return BuiltInRegistries.ITEM.getKey(item).equals(baitItem);
        }
        return baitTag != null && item.builtInRegistryHolder().is(baitTag);
    }

    public static TrawlerBaitConfig forItem(ResourceLocation itemId, int intervalTicks, float probabilityOfConsume,
                                            @Nullable ResourceLocation lootTable) {
        return new TrawlerBaitConfig(itemId, null, intervalTicks, probabilityOfConsume, lootTable);
    }

    public static TrawlerBaitConfig forTag(ResourceLocation tagId, int intervalTicks, float probabilityOfConsume,
                                           @Nullable ResourceLocation lootTable) {
        return new TrawlerBaitConfig(null, TagKey.create(Registries.ITEM, tagId), intervalTicks, probabilityOfConsume, lootTable);
    }
}
