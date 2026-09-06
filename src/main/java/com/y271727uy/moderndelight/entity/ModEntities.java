package com.y271727uy.moderndelight.entity;


import net.minecraft.core.registries.Registries;
import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.entity.custom.ButterEntity;
import com.y271727uy.moderndelight.entity.custom.CherryBombEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, ModernDelightMain.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<ButterEntity>> BUTTER = ENTITY_TYPES.register("butter",
            () -> EntityType.Builder.<ButterEntity>of(ButterEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, net.minecraft.resources.Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "butter"))));
    public static final DeferredHolder<EntityType<?>, EntityType<CherryBombEntity>> CHERRY_BOMB = ENTITY_TYPES.register("cherry_bomb",
            () -> EntityType.Builder.<CherryBombEntity>of(CherryBombEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, net.minecraft.resources.Identifier.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "cherry_bomb"))));

    public static void registerModEntities(IEventBus eventBus){
        ENTITY_TYPES.register(eventBus);
        ModernDelightMain.LOGGER.info("Registering Mod Entities for " + ModernDelightMain.MOD_ID);
    }
}
