package com.y271727uy.moderndelight.util.registry_util;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.minecraft.world.level.ItemLike;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID)
public class ModLootTableModifies {
    public static final ResourceLocation SQUID_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "entities/squid");
    public static final ResourceLocation GLOW_SQUID_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "entities/glow_squid");
    public static final ResourceLocation PODZOL_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "blocks/podzol");
    public static final ResourceLocation CHERRY_LEAVES_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "blocks/cherry_leaves");
    public static final ResourceLocation SHIPWRECK_SUPPLY_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/shipwreck_supply");
    public static final ResourceLocation VILLAGE_DESERT_HOUSE_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_desert_house");
    public static final ResourceLocation VILLAGE_SAVANNA_HOUSE_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_savanna_house");
    public static final ResourceLocation ABANDONED_MINESHAFT_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/abandoned_mineshaft");
    public static final ResourceLocation SPRUCE_LEAVES_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "blocks/spruce_leaves");
    public static final ResourceLocation ACACIA_LEAVES_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "blocks/acacia_leaves");
    public static final ResourceLocation JUNGLE_LEAVES_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "blocks/jungle_leaves");
    public static final ResourceLocation BIRCH_LEAVES_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "blocks/birch_leaves");
    public static final ResourceLocation DARK_OAK_LEAVES_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "blocks/dark_oak_leaves");
    public static final ResourceLocation VILLAGE_BUTCHER_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_butcher");
    public static final ResourceLocation VILLAGE_PLAINS_HOUSE_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/village/village_plains_house");
    public static final ResourceLocation PILLAGER_OUTPOST_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "chests/pillager_outpost");

    public static void modifyLootTables() {
        ModernDelightMain.LOGGER.info("Registering loot table modifiers for " + ModernDelightMain.MOD_ID);
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        modifyLootTable(event.getName(), event.getTable());
    }

    private static void modifyLootTable(ResourceLocation id, LootTable table) {
        if (SQUID_ID.equals(id)) {
            addPool(table, 1.0F, ModItems.SQUID.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (SQUID_ID.equals(id)) {
            addPool(table, 0.20F, ModItems.CUTTLEBONE.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (GLOW_SQUID_ID.equals(id)) {
            addPool(table, 1.0F, ModItems.GLOW_SQUID.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (GLOW_SQUID_ID.equals(id)) {
            addPool(table, 0.20F, ModItems.GLOW_CUTTLEBONE.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (PODZOL_ID.equals(id)) {
            addPool(table, 0.10F, ModItems.BLACK_TRUFFLE.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (PODZOL_ID.equals(id)) {
            addPool(table, 0.03F, ModItems.WHITE_TRUFFLE.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (CHERRY_LEAVES_ID.equals(id)) {
            addPool(table, 0.10F, ModItems.CHERRY.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (SPRUCE_LEAVES_ID.equals(id)) {
            addPool(table, 0.15F, ModItems.PINECONE.get(), UniformGenerator.between(1.0F, 2.0F));
        }
        if (DARK_OAK_LEAVES_ID.equals(id)) {
            addPool(table, 0.10F, ModItems.ORANGE.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (BIRCH_LEAVES_ID.equals(id)) {
            addPool(table, 0.08F, ModItems.PEAR.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (ACACIA_LEAVES_ID.equals(id)) {
            addPool(table, 0.12F, ModItems.LEMON.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (JUNGLE_LEAVES_ID.equals(id)) {
            addPool(table, 0.05F, ModItems.MANGO.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (SHIPWRECK_SUPPLY_ID.equals(id)) {
            addChoicePool(table, 1.0F, 2, ModItems.BLACK_PEPPER_CORN.get(), ModItems.BUTTER.get(), ModItems.SOYBEAN.get());
        }
        if (VILLAGE_SAVANNA_HOUSE_ID.equals(id)) {
            addChoicePool(table, 0.80F, 1, ModItems.BLACK_PEPPER_CORN.get(), ModItems.GARLIC.get(), ModItems.BUTTER.get(),
                    ModItems.CHILI_SEEDS.get());
        }
        if (VILLAGE_DESERT_HOUSE_ID.equals(id)) {
            addChoicePool(table, 0.80F, 1, ModItems.BLACK_PEPPER_CORN.get(), ModItems.BUTTER.get());
        }
        if (ABANDONED_MINESHAFT_ID.equals(id)) {
            addPool(table, 0.40F, ModItems.IRON_WHISK.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (VILLAGE_BUTCHER_ID.equals(id)) {
            addChoicePool(table, 0.80F, 1, ModItems.GARLIC.get(), ModItems.BUTTER.get());
        }
        if (VILLAGE_PLAINS_HOUSE_ID.equals(id)) {
            addChoicePool(table, 0.70F, 1, ModItems.GARLIC.get(), ModItems.GARLIC_PETAL.get(), ModItems.BUTTER.get(),
                    ModItems.SOYBEAN.get());
        }
        if (PILLAGER_OUTPOST_ID.equals(id)) {
            addChoicePool(table, 0.50F, 2, ModItems.REDSTONE_COMPONENT.get(), ModItems.GARLIC_PETAL.get(), ModItems.SILICON_INGOT.get(),
                    ModItems.CHILI_PEPPER.get());
        }
    }

    private static void addPool(LootTable table, float chance, ItemLike item, UniformGenerator count) {
        table.addPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(item))
                .apply(SetItemCountFunction.setCount(count))
                .build());
    }

    private static void addChoicePool(LootTable table, float chance, float rolls, ItemLike... items) {
        LootPool.Builder builder = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(rolls))
                .when(LootItemRandomChanceCondition.randomChance(chance));
        for (ItemLike item : items) {
            builder.add(LootItem.lootTableItem(item));
        }
        table.addPool(builder.build());
    }
}
