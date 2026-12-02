package com.y271727uy.moderndelight.block.trawler;


import net.minecraft.core.registries.Registries;import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.y271727uy.moderndelight.ModernDelightMain;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Item;
import javax.annotation.Nullable;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Loads {@code data/<namespace>/trawler_baits/*.json} on every data pack (re)load. */
public class TrawlerBaitManager implements ResourceManagerReloadListener {
    private static volatile List<TrawlerBaitConfig> CONFIGS = List.of();

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        List<TrawlerBaitConfig> loaded = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> entry
                : manager.listResources("trawler_baits", id -> id.getPath().endsWith(".json")).entrySet()) {
            ResourceLocation fileId = entry.getKey();
            try (Reader reader = entry.getValue().openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                JsonObject bait = json.getAsJsonObject("bait");
                String type = bait.get("type").getAsString();
                ResourceLocation id = ResourceLocation.tryParse(bait.get("id").getAsString());
                int interval = json.get("interval_ticks").getAsInt();
                float probabilityOfConsume = json.has("probability_of_consume")
                        ? json.get("probability_of_consume").getAsFloat() : 0.75F;
                ResourceLocation lootTable = json.has("loot_table")
                        ? ResourceLocation.tryParse(json.get("loot_table").getAsString()) : null;
                if (id == null) {
                    throw new IllegalArgumentException("Invalid bait id");
                }
                if (interval < 1) {
                    throw new IllegalArgumentException("interval_ticks must be greater than 0");
                }
                TrawlerBaitConfig config = switch (type) {
                    case "item" -> {
                        if (BuiltInRegistries.ITEM.getOptional(id).isEmpty()) {
                            throw new IllegalArgumentException("Unknown bait item: " + id);
                        }
                        yield TrawlerBaitConfig.forItem(id, interval, probabilityOfConsume, lootTable);
                    }
                    case "tag" -> TrawlerBaitConfig.forTag(id, interval, probabilityOfConsume, lootTable);
                    default -> throw new IllegalArgumentException("bait.type must be 'item' or 'tag'");
                };
                loaded.add(config);
            } catch (Exception e) {
                ModernDelightMain.LOGGER.error("[{}] Failed to load trawler bait {}: {}",
                        ModernDelightMain.MOD_ID, fileId, e.getMessage());
            }
        }
        // Exact item entries win over tag entries.
        loaded.sort(Comparator.comparing(config -> config.baitItem() == null));
        CONFIGS = List.copyOf(loaded);
        ModernDelightMain.LOGGER.info("[{}] Loaded {} trawler bait configurations.", ModernDelightMain.MOD_ID, CONFIGS.size());
    }

    public static List<TrawlerBaitConfig> getConfigs() {
        return CONFIGS;
    }

    @Nullable
    public static TrawlerBaitConfig getConfig(Item item) {
        for (TrawlerBaitConfig config : CONFIGS) {
            if (config.matches(item)) {
                return config;
            }
        }
        return null;
    }
}
