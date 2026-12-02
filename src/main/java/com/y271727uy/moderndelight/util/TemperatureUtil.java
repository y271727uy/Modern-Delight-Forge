package com.y271727uy.moderndelight.util;

import com.y271727uy.moderndelight.block.kitchenware.AdvanceFurnaceBlock;
import com.y271727uy.moderndelight.block.kitchenware.OvenBlock;
import com.y271727uy.moderndelight.tag.TagKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TemperatureUtil {
    private static final Map<TagKey<Block>, Integer> TEMPERATURE_TAGS = new LinkedHashMap<>();

    static {
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_MINUS_20, -20);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_MINUS_10, -10);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_0, 0);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_40, 40);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_60, 60);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_80, 80);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_100, 100);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_300, 300);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_600, 600);
        TEMPERATURE_TAGS.put(TagKeys.TEMPERATURE_1000, 1000);
    }

    private static final Map<Block, Integer> TEMP_CACHE = new ConcurrentHashMap<>();

    public static int getBiomeTemperature(BlockPos pos, Level level) {
        Biome biome = level.getBiome(pos).value();
        float baseTemp = biome.getBaseTemperature();
        // Height correction: above Y=80 add a little noise and cool down block by block.
        if (pos.getY() > 80) {
            double noise = Math.sin((pos.getX() * 0.5 + pos.getZ() * 0.7) * 0.1) * 0.01;
            baseTemp += (float) noise;
            if (pos.getY() > 81) {
                baseTemp -= (pos.getY() - 81) * 0.00125f;
            }
        }
        // Map the vanilla temperature to degrees Celsius.
        return Math.round(baseTemp * 20 + 5);
    }

    public static int getTemperature(BlockPos pos, Level level) {
        if (level.isClientSide()) return 25;
        record HeatSource(double delta, double attenuation) {}
        List<HeatSource> sources = new ArrayList<>();
        int baseTemperature = getBiomeTemperature(pos, level);
        for (int i = -3; i <= 3; i++) {
            for (int j = -3; j <= 3; j++) {
                for (int k = -3; k <= 3; k++) {
                    if (i == 0 && j == 0 && k == 0) continue;
                    int blockTemp = getBlockTemperature(level.getBlockState(pos.offset(i, j, k)));
                    if (blockTemp == 25) continue;
                    double delta = blockTemp - baseTemperature;
                    double distanceSq = i * i + j * j + k * k;
                    sources.add(new HeatSource(delta, 1.0 / (distanceSq + 1.0)));
                }
            }
        }
        if (sources.isEmpty()) return baseTemperature;
        // Nearest source dominates; the others only contribute 20%.
        sources.sort((a, b) -> Double.compare(b.attenuation, a.attenuation));
        double totalDelta = sources.get(0).delta * sources.get(0).attenuation;
        for (int i = 1; i < sources.size(); i++) {
            totalDelta += sources.get(i).delta * sources.get(i).attenuation * 0.2;
        }
        int result = baseTemperature + (int) Math.round(totalDelta);
        // Never exceed the most extreme source in range.
        int maxTemp = baseTemperature, minTemp = baseTemperature;
        for (BlockPos currentPos : BlockPos.betweenClosed(pos.offset(-3, -3, -3), pos.offset(3, 3, 3))) {
            int t = getBlockTemperature(level.getBlockState(currentPos));
            if (t > maxTemp) maxTemp = t;
            if (t < minTemp) minTemp = t;
        }
        return Mth.clamp(result, minTemp, maxTemp);
    }

    public static int getBlockTemperature(BlockState state) {
        Block block = state.getBlock();
        // Tag-based temperatures don't depend on the state, so they can be cached.
        Integer cached = TEMP_CACHE.get(block);
        if (cached != null) return cached;
        for (Map.Entry<TagKey<Block>, Integer> entry : TEMPERATURE_TAGS.entrySet()) {
            if (state.is(entry.getKey())) {
                TEMP_CACHE.put(block, entry.getValue());
                return entry.getValue();
            }
        }
        if (block instanceof FurnaceBlock) {
            return state.getValue(FurnaceBlock.LIT) ? 60 : 25;
        } else if (block instanceof SmokerBlock) {
            return state.getValue(SmokerBlock.LIT) ? 50 : 25;
        } else if (block instanceof BlastFurnaceBlock) {
            return state.getValue(BlastFurnaceBlock.LIT) ? 80 : 25;
        } else if (block instanceof OvenBlock) {
            return state.getValue(OvenBlock.OVEN_BURNING) ? 40 : 25;
        } else if (block instanceof AdvanceFurnaceBlock) {
            return state.getValue(AdvanceFurnaceBlock.BURNING) ? 70 : 25;
        } else if (block instanceof CampfireBlock) {
            return state.getValue(CampfireBlock.LIT) ? 50 : 25;
        }
        return 25;
    }

    public static void clearCache() {
        TEMP_CACHE.clear();
    }
}
