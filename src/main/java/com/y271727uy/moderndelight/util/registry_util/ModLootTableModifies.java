package com.y271727uy.moderndelight.util.registry_util;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.item.ModItems;
import net.minecraft.resources.Identifier;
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

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID)
public class ModLootTableModifies {
    public static final Identifier SQUID_ID = Identifier.fromNamespaceAndPath("minecraft", "entities/squid");
    public static final Identifier GLOW_SQUID_ID = Identifier.fromNamespaceAndPath("minecraft", "entities/glow_squid");
    public static final Identifier PODZOL_ID = Identifier.fromNamespaceAndPath("minecraft", "blocks/podzol");
    public static final Identifier CHERRY_LEAVES_ID = Identifier.fromNamespaceAndPath("minecraft", "blocks/cherry_leaves");
    public static final Identifier SHIPWRECK_SUPPLY_ID = Identifier.fromNamespaceAndPath("minecraft", "chests/shipwreck_supply");
    public static final Identifier VILLAGE_DESERT_HOUSE_ID = Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_desert_house");
    public static final Identifier VILLAGE_SAVANNA_HOUSE_ID = Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_savanna_house");
    public static final Identifier ABANDONED_MINESHAFT_ID = Identifier.fromNamespaceAndPath("minecraft", "chests/abandoned_mineshaft");
    public static final Identifier FISH_ID = Identifier.fromNamespaceAndPath("minecraft", "gameplay/fishing/fish");
    public static final Identifier BLUE_ICE_ID = Identifier.fromNamespaceAndPath("minecraft", "blocks/blue_ice");
    public static final Identifier ICE_ID = Identifier.fromNamespaceAndPath("minecraft", "blocks/ice");
    public static final Identifier PACKED_ICE_ID = Identifier.fromNamespaceAndPath("minecraft", "blocks/packed_ice");
    public static final Identifier VILLAGE_BUTCHER_ID = Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_butcher");
    public static final Identifier VILLAGE_PLAINS_HOUSE_ID = Identifier.fromNamespaceAndPath("minecraft", "chests/village/village_plains_house");
    public static final Identifier PILLAGER_OUTPOST_ID = Identifier.fromNamespaceAndPath("minecraft", "chests/pillager_outpost");

    public static void modifyLootTables() {
        ModernDelightMain.LOGGER.info("Registering loot table modifiers for " + ModernDelightMain.MOD_ID);
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        modifyLootTable(event.getName(), event.getTable());
    }

    private static void modifyLootTable(Identifier id, LootTable table) {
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
        if (ICE_ID.equals(id)) {
            addPool(table, 0.30F, ModItems.ICE_BRICK.get(), UniformGenerator.between(1.0F, 2.0F));
        }
        if (PACKED_ICE_ID.equals(id)) {
            addPool(table, 0.50F, ModItems.ICE_BRICK.get(), UniformGenerator.between(2.0F, 3.0F));
        }
        if (BLUE_ICE_ID.equals(id)) {
            addPool(table, 0.70F, ModItems.ICE_BRICK.get(), UniformGenerator.between(6.0F, 10.0F));
        }
        if (CHERRY_LEAVES_ID.equals(id)) {
            addPool(table, 0.10F, ModItems.CHERRY.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (SHIPWRECK_SUPPLY_ID.equals(id)) {
            addChoicePool(table, 1.0F, 2, ModItems.BLACK_PEPPER_CORN.get(), ModItems.BUTTER.get());
        }
        if (VILLAGE_SAVANNA_HOUSE_ID.equals(id)) {
            addChoicePool(table, 0.80F, 1, ModItems.BLACK_PEPPER_CORN.get(), ModItems.GARLIC.get(), ModItems.BUTTER.get());
        }
        if (VILLAGE_DESERT_HOUSE_ID.equals(id)) {
            addChoicePool(table, 0.80F, 1, ModItems.BLACK_PEPPER_CORN.get(), ModItems.BUTTER.get());
        }
        if (ABANDONED_MINESHAFT_ID.equals(id)) {
            addPool(table, 0.40F, ModItems.IRON_WHISK.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (FISH_ID.equals(id)) {
            addPool(table, 0.40F, ModItems.PRAWN.get(), UniformGenerator.between(1.0F, 1.0F));
        }
        if (VILLAGE_BUTCHER_ID.equals(id)) {
            addChoicePool(table, 0.80F, 1, ModItems.GARLIC.get(), ModItems.BUTTER.get());
        }
        if (VILLAGE_PLAINS_HOUSE_ID.equals(id)) {
            addChoicePool(table, 0.70F, 1, ModItems.GARLIC.get(), ModItems.GARLIC_PETAL.get(), ModItems.BUTTER.get());
        }
        if (PILLAGER_OUTPOST_ID.equals(id)) {
            addChoicePool(table, 0.50F, 2, ModItems.REDSTONE_COMPONENT.get(), ModItems.GARLIC_PETAL.get(), ModItems.SILICON_INGOT.get());
        }
    }

    private static void addPool(LootTable table, float chance, net.minecraft.world.level.ItemLike item, UniformGenerator count) {
        table.addPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .add(LootItem.lootTableItem(item))
                .apply(SetItemCountFunction.setCount(count))
                .build());
    }

    private static void addChoicePool(LootTable table, float chance, float rolls, net.minecraft.world.level.ItemLike... items) {
        LootPool.Builder builder = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(rolls))
                .when(LootItemRandomChanceCondition.randomChance(chance));
        for (net.minecraft.world.level.ItemLike item : items) {
            builder.add(LootItem.lootTableItem(item));
        }
        table.addPool(builder.build());
    }
}
