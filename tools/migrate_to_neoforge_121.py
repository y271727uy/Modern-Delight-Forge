#!/usr/bin/env python3
"""Mechanical 1.20.1 Forge -> 1.21.1 NeoForge source replacements."""
from __future__ import annotations

import os
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA_ROOT = ROOT / "src" / "main" / "java"

IMPORT_REPLACEMENTS = [
    ("net.minecraftforge.api.distmarker", "net.neoforged.api.distmarker"),
    ("net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext", "net.neoforged.bus.api.IEventBus"),
    ("net.minecraftforge.fml.common.Mod", "net.neoforged.fml.common.Mod"),
    ("net.minecraftforge.fml.event.lifecycle", "net.neoforged.fml.event.lifecycle"),
    ("net.minecraftforge.fml.ModLoadingContext", "net.neoforged.fml.ModLoadingContext"),
    ("net.minecraftforge.fml.config.ModConfig", "net.neoforged.fml.config.ModConfig"),
    ("net.minecraftforge.eventbus.api.IEventBus", "net.neoforged.bus.api.IEventBus"),
    ("net.minecraftforge.eventbus.api.SubscribeEvent", "net.neoforged.bus.api.SubscribeEvent"),
    ("net.minecraftforge.common.MinecraftForge", "net.neoforged.neoforge.common.NeoForge"),
    ("net.minecraftforge.common.ForgeConfigSpec", "net.neoforged.neoforge.common.ModConfigSpec"),
    ("net.minecraftforge.common.ForgeHooks", "net.neoforged.neoforge.common.CommonHooks"),
    ("net.minecraftforge.common.extensions.IForgeMenuType", "net.neoforged.neoforge.common.extensions.IMenuTypeExtension"),
    ("net.minecraftforge.common.capabilities.Capability", "net.neoforged.neoforge.common.capabilities.Capability"),
    ("net.minecraftforge.common.capabilities.ForgeCapabilities", "net.neoforged.neoforge.capabilities.Capabilities"),
    ("net.minecraftforge.common.capabilities.ICapabilityProvider", "net.neoforged.neoforge.common.capabilities.ICapabilityProvider"),
    ("net.minecraftforge.common.capabilities.ICapabilitySerializable", "net.neoforged.neoforge.common.capabilities.ICapabilitySerializable"),
    ("net.minecraftforge.common.util.LazyOptional", "net.neoforged.neoforge.common.util.LazyOptional"),
    ("net.minecraftforge.common.brewing.BrewingRecipeRegistry", "net.neoforged.neoforge.common.brewing.BrewingRecipeRegistry"),
    ("net.minecraftforge.common.brewing.IBrewingRecipe", "net.neoforged.neoforge.common.brewing.IBrewingRecipe"),
    ("net.minecraftforge.registries.DeferredRegister", "net.neoforged.neoforge.registries.DeferredRegister"),
    ("net.minecraftforge.registries.RegistryObject", "net.neoforged.neoforge.registries.DeferredHolder"),
    ("net.minecraftforge.registries.ForgeRegistries", "net.minecraft.core.registries.BuiltInRegistries"),
    ("net.minecraftforge.network.PacketDistributor", "net.neoforged.neoforge.network.PacketDistributor"),
    ("net.minecraftforge.items.IItemHandler", "net.neoforged.neoforge.items.IItemHandler"),
    ("net.minecraftforge.items.SlotItemHandler", "net.neoforged.neoforge.items.SlotItemHandler"),
    ("net.minecraftforge.items.wrapper.SidedInvWrapper", "net.neoforged.neoforge.items.wrapper.SidedInvWrapper"),
    ("net.minecraftforge.energy.IEnergyStorage", "net.neoforged.neoforge.energy.IEnergyStorage"),
    ("net.minecraftforge.energy.EnergyStorage", "net.neoforged.neoforge.energy.EnergyStorage"),
    ("net.minecraftforge.fluids.FluidType", "net.neoforged.neoforge.fluids.FluidType"),
    ("net.minecraftforge.fluids.FluidStack", "net.neoforged.neoforge.fluids.FluidStack"),
    ("net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions", "net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions"),
    ("net.minecraftforge.client.extensions.common.IClientItemExtensions", "net.neoforged.neoforge.client.extensions.common.IClientItemExtensions"),
    ("net.minecraftforge.client.event.EntityRenderersEvent", "net.neoforged.neoforge.client.event.EntityRenderersEvent"),
    ("net.minecraftforge.event.entity.player.ItemTooltipEvent", "net.neoforged.neoforge.event.entity.player.ItemTooltipEvent"),
    ("net.minecraftforge.event.entity.living.LivingEntityUseItemEvent", "net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent"),
    ("net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent", "net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent"),
    ("net.minecraftforge.event.LootTableLoadEvent", "net.neoforged.neoforge.event.LootTableLoadEvent"),
    ("net.minecraftforge.event.OnDatapackSyncEvent", "net.neoforged.neoforge.event.OnDatapackSyncEvent"),
    ("net.minecraftforge.event.server.ServerAboutToStartEvent", "net.neoforged.neoforge.event.server.ServerAboutToStartEvent"),
    ("net.minecraftforge.data.event.GatherDataEvent", "net.neoforged.neoforge.data.event.GatherDataEvent"),
    ("net.minecraftforge.event.", "net.neoforged.neoforge.event."),
    ("software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache", "software.bernie.geckolib.animatable.instance.AnimatableInstanceCache"),
    ("software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache", "software.bernie.geckolib.animatable.instance.AnimatableInstanceCache"),
    ("software.bernie.geckolib.core.animation", "software.bernie.geckolib.animation"),
    ("software.bernie.geckolib.util.RenderUtils", "software.bernie.geckolib.util.RenderUtil"),
]

TEXT_REPLACEMENTS = [
    ("MinecraftForge.EVENT_BUS", "NeoForge.EVENT_BUS"),
    ("ForgeConfigSpec", "ModConfigSpec"),
    ("IForgeMenuType.create", "IMenuTypeExtension.create"),
    ("ForgeHooks.getBurnTime", "net.neoforged.neoforge.common.CommonHooks.getBurnTime"),
    ("BlockBehaviour.Properties.copy", "BlockBehaviour.Properties.ofFullCopy"),
    (".saturationMod(", ".saturationModifier("),
    (".alwaysEat()", ".alwaysEdible()"),
    ("AttributeModifier.Operation.ADDITION", "AttributeModifier.Operation.ADD_VALUE"),
    ("AttributeModifier.Operation.MULTIPLY_BASE", "AttributeModifier.Operation.ADD_MULTIPLIED_BASE"),
    ("AttributeModifier.Operation.MULTIPLY_TOTAL", "AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL"),
    ("net.minecraft.core.BlockSource", "net.minecraft.core.dispenser.BlockSource"),
    ("MenuScreens.register", "net.minecraft.client.gui.screens.MenuScreens.register"),
    ("FMLJavaModLoadingContext.get().getModEventBus()", "modEventBus"),
    ("new SingletonAnimatableInstanceCache(this)", "software.bernie.geckolib.util.GeckoLibUtil.createInstanceCache(this)"),
    ("ForgeRegistries.Keys.FLUID_TYPES", "NeoForgeRegistries.Keys.FLUID_TYPES"),
    ("ForgeRegistries.Keys.RECIPE_SERIALIZERS", "Registries.RECIPE_SERIALIZER"),
    ("ForgeRegistries.Keys.RECIPE_TYPES", "Registries.RECIPE_TYPE"),
    ("net.minecraftforge.fluids.FluidStack", "net.neoforged.neoforge.fluids.FluidStack"),
    ("net.minecraftforge.fluids.FluidType", "net.neoforged.neoforge.fluids.FluidType"),
    ("net.minecraftforge.registries.ForgeRegistries", "net.minecraft.core.registries.BuiltInRegistries"),
    ("net.minecraftforge.registries.RegistryObject", "net.neoforged.neoforge.registries.DeferredHolder"),
    ("Mod.EventBusSubscriber.Bus.FORGE", "Mod.EventBusSubscriber.Bus.GAME"),
    ("broadcastBreakEvent(", "broadcastBreakEvent("),  # placeholder, handled later
]

FORGE_REGISTRIES = [
    ("ForgeRegistries.ITEMS", "BuiltInRegistries.ITEM"),
    ("ForgeRegistries.BLOCKS", "BuiltInRegistries.BLOCK"),
    ("ForgeRegistries.FLUIDS", "BuiltInRegistries.FLUID"),
    ("ForgeRegistries.SOUND_EVENTS", "BuiltInRegistries.SOUND_EVENT"),
    ("ForgeRegistries.BLOCK_ENTITY_TYPES", "BuiltInRegistries.BLOCK_ENTITY_TYPE"),
    ("ForgeRegistries.ENTITY_TYPES", "BuiltInRegistries.ENTITY_TYPE"),
    ("ForgeRegistries.MENU_TYPES", "BuiltInRegistries.MENU"),
    ("ForgeRegistries.ENCHANTMENTS", "BuiltInRegistries.ENCHANTMENT"),
    ("ForgeRegistries.MOB_EFFECTS", "BuiltInRegistries.MOB_EFFECT"),
    ("ForgeRegistries.POTIONS", "BuiltInRegistries.POTION"),
    ("ForgeRegistries.RECIPE_SERIALIZERS", "BuiltInRegistries.RECIPE_SERIALIZER"),
    ("ForgeRegistries.RECIPE_TYPES", "BuiltInRegistries.RECIPE_TYPE"),
    ("ForgeRegistries.PARTICLE_TYPES", "BuiltInRegistries.PARTICLE_TYPE"),
    ("ForgeRegistries.ATTRIBUTES", "BuiltInRegistries.ATTRIBUTE"),
]

DEFERRED_CREATE = [
    ("DeferredRegister.create(BuiltInRegistries.ITEM,", "DeferredRegister.create(Registries.ITEM,"),
    ("DeferredRegister.create(BuiltInRegistries.BLOCK,", "DeferredRegister.create(Registries.BLOCK,"),
    ("DeferredRegister.create(BuiltInRegistries.FLUID,", "DeferredRegister.create(Registries.FLUID,"),
    ("DeferredRegister.create(BuiltInRegistries.SOUND_EVENT,", "DeferredRegister.create(Registries.SOUND_EVENT,"),
    ("DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE,", "DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"),
    ("DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE,", "DeferredRegister.create(Registries.ENTITY_TYPE,"),
    ("DeferredRegister.create(BuiltInRegistries.MENU,", "DeferredRegister.create(Registries.MENU,"),
    ("DeferredRegister.create(BuiltInRegistries.ENCHANTMENT,", "DeferredRegister.create(Registries.ENCHANTMENT,"),
    ("DeferredRegister.create(BuiltInRegistries.MOB_EFFECT,", "DeferredRegister.create(Registries.MOB_EFFECT,"),
    ("DeferredRegister.create(BuiltInRegistries.POTION,", "DeferredRegister.create(Registries.POTION,"),
    ("DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER,", "DeferredRegister.create(Registries.RECIPE_SERIALIZER,"),
    ("DeferredRegister.create(BuiltInRegistries.RECIPE_TYPE,", "DeferredRegister.create(Registries.RECIPE_TYPE,"),
    ("DeferredRegister.create(ForgeRegistries.ITEMS,", "DeferredRegister.create(Registries.ITEM,"),
    ("DeferredRegister.create(ForgeRegistries.BLOCKS,", "DeferredRegister.create(Registries.BLOCK,"),
    ("DeferredRegister.create(ForgeRegistries.FLUIDS,", "DeferredRegister.create(Registries.FLUID,"),
    ("DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,", "DeferredRegister.create(Registries.SOUND_EVENT,"),
    ("DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,", "DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE,"),
    ("DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,", "DeferredRegister.create(Registries.ENTITY_TYPE,"),
    ("DeferredRegister.create(ForgeRegistries.MENU_TYPES,", "DeferredRegister.create(Registries.MENU,"),
    ("DeferredRegister.create(ForgeRegistries.ENCHANTMENTS,", "DeferredRegister.create(Registries.ENCHANTMENT,"),
    ("DeferredRegister.create(ForgeRegistries.MOB_EFFECTS,", "DeferredRegister.create(Registries.MOB_EFFECT,"),
    ("DeferredRegister.create(ForgeRegistries.POTIONS,", "DeferredRegister.create(Registries.POTION,"),
]


def match_generic_args(text: str, start: int) -> tuple[str, int] | None:
    if start >= len(text) or text[start] != "<":
        return None
    depth = 0
    i = start
    while i < len(text):
        ch = text[i]
        if ch == "<":
            depth += 1
        elif ch == ">":
            depth -= 1
            if depth == 0:
                return text[start + 1:i], i + 1
        i += 1
    return None


def replace_registry_object(text: str) -> str:
    out = []
    i = 0
    token = "RegistryObject"
    while True:
        idx = text.find(token, i)
        if idx < 0:
            out.append(text[i:])
            break
        out.append(text[i:idx])
        after = idx + len(token)
        generic = match_generic_args(text, after)
        if generic is None:
            out.append("DeferredHolder")
            i = after
            continue
        inner, end = generic
        out.append(f"DeferredHolder<{inner}, {inner}>")
        i = end
    return "".join(out)


RESOURCE_TWO = re.compile(r"new\s+ResourceLocation\(([^,\n]+),\s*([^)\n]+)\)")
RESOURCE_ONE = re.compile(r"new\s+ResourceLocation\(([^,\n)]+)\)")
NETWORK_OPEN_POS = re.compile(
    r"NetworkHooks\.openScreen\(\s*([^,]+),\s*([^,]+),\s*([^)]+)\)"
)
LOAD_METHOD = re.compile(
    r"public void load\(CompoundTag ([A-Za-z0-9_]+)\)"
)
SAVE_METHOD = re.compile(
    r"protected void saveAdditional\(CompoundTag ([A-Za-z0-9_]+)\)"
)
GET_UPDATE_TAG = re.compile(r"public CompoundTag getUpdateTag\(\)")
HURT_AND_BREAK = re.compile(
    r"([A-Za-z0-9_]+)\.hurtAndBreak\((\d+),\s*([^,]+),\s*\(([^)]*)\)\s*->\s*\4\.broadcastBreakEvent\(([^)]+)\)\)"
)


def ensure_import(text: str, import_line: str) -> str:
    if import_line in text:
        return text
    match = re.search(r"(package [^;]+;\s*)", text)
    if not match:
        return text
    insert_at = match.end()
    return text[:insert_at] + f"\n{import_line}" + text[insert_at:]


def transform_java(text: str) -> str:
    original = text
    for old, new in IMPORT_REPLACEMENTS:
        text = text.replace(old, new)

    # Fix a mistaken replacement: BuiltInRegistries import path
    text = text.replace(
        "import net.neoforged.neoforge.registries.BuiltInRegistries;",
        "import net.minecraft.core.registries.BuiltInRegistries;",
    )

    text = replace_registry_object(text)

    for old, new in DEFERRED_CREATE:
        text = text.replace(old, new)
    for old, new in FORGE_REGISTRIES:
        text = text.replace(old, new)
    for old, new in TEXT_REPLACEMENTS:
        text = text.replace(old, new)

    text = RESOURCE_TWO.sub(r"ResourceLocation.fromNamespaceAndPath(\1, \2)", text)
    text = RESOURCE_ONE.sub(r"ResourceLocation.parse(\1)", text)

    text = NETWORK_OPEN_POS.sub(r"\1.openMenu(\2, \3)", text)
    text = re.sub(r"^import net\.minecraftforge\.network\.[^\n]+\n", "", text, flags=re.M)
    text = re.sub(r"^import net\.neoforged\.neoforge\.network\.NetworkHooks;\n", "", text, flags=re.M)
    text = re.sub(r"^import net\.minecraft\.client\.gui\.screens\.MenuScreens;\n", "", text, flags=re.M)

    text = LOAD_METHOD.sub(
        r"protected void loadAdditional(CompoundTag \1, net.minecraft.core.HolderLookup.Provider registries)",
        text,
    )
    text = SAVE_METHOD.sub(
        r"protected void saveAdditional(CompoundTag \1, net.minecraft.core.HolderLookup.Provider registries)",
        text,
    )
    text = text.replace("super.load(nbt);", "super.loadAdditional(nbt, registries);")
    text = text.replace("super.load(tag);", "super.loadAdditional(tag, registries);")
    text = text.replace("super.saveAdditional(nbt);", "super.saveAdditional(nbt, registries);")
    text = text.replace("super.saveAdditional(tag);", "super.saveAdditional(tag, registries);")
    text = GET_UPDATE_TAG.sub(
        "public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries)",
        text,
    )

    # CommonHooks / Registries imports if needed
    if "Registries." in text and "import net.minecraft.core.registries.Registries;" not in text:
        text = ensure_import(text, "import net.minecraft.core.registries.Registries;")
    if "BuiltInRegistries." in text and "import net.minecraft.core.registries.BuiltInRegistries;" not in text:
        text = ensure_import(text, "import net.minecraft.core.registries.BuiltInRegistries;")
    if "NeoForge.EVENT_BUS" in text and "import net.neoforged.neoforge.common.NeoForge;" not in text:
        text = ensure_import(text, "import net.neoforged.neoforge.common.NeoForge;")
    if "NeoForgeRegistries." in text and "import net.neoforged.neoforge.registries.NeoForgeRegistries;" not in text:
        text = ensure_import(text, "import net.neoforged.neoforge.registries.NeoForgeRegistries;")
    if "DeferredHolder<" in text and "import net.neoforged.neoforge.registries.DeferredHolder;" not in text:
        text = ensure_import(text, "import net.neoforged.neoforge.registries.DeferredHolder;")

    return text


def iter_java_files() -> list[Path]:
    return [p for p in JAVA_ROOT.rglob("*.java") if p.is_file()]


DATAPACK_RENAMES = [
    ("recipes", "recipe"),
    ("advancements", "advancement"),
    ("loot_tables", "loot_table"),
    ("structures", "structure"),
    ("functions", "function"),
    ("tags/items", "tags/item"),
    ("tags/blocks", "tags/block"),
    ("tags/fluids", "tags/fluid"),
    ("tags/entity_types", "tags/entity_type"),
]


def rename_datapack_dirs() -> None:
    data_roots = [
        ROOT / "src" / "main" / "resources" / "data",
        ROOT / "src" / "main" / "generated" / "data",
        ROOT / "src" / "generated" / "resources" / "data",
    ]
    for data_root in data_roots:
        if not data_root.exists():
            continue
        for ns_dir in data_root.iterdir():
            if not ns_dir.is_dir():
                continue
            for old, new in DATAPACK_RENAMES:
                src = ns_dir / Path(old)
                dst = ns_dir / Path(new)
                if src.exists() and src != dst:
                    dst.parent.mkdir(parents=True, exist_ok=True)
                    if dst.exists():
                        # Merge files into destination.
                        for item in src.rglob("*"):
                            if item.is_file():
                                rel = item.relative_to(src)
                                target = dst / rel
                                target.parent.mkdir(parents=True, exist_ok=True)
                                if not target.exists():
                                    item.replace(target)
                        # Best-effort cleanup
                        try:
                            for dirpath, dirnames, filenames in os.walk(src, topdown=False):
                                if not filenames and not dirnames:
                                    Path(dirpath).rmdir()
                            if src.exists() and not any(src.iterdir()):
                                src.rmdir()
                        except OSError:
                            pass
                    else:
                        src.rename(dst)


def main() -> None:
    changed = 0
    for path in iter_java_files():
        original = path.read_text(encoding="utf-8")
        updated = transform_java(original)
        if updated != original:
            path.write_text(updated, encoding="utf-8")
            changed += 1
            print(f"updated {path.relative_to(ROOT)}")
    rename_datapack_dirs()
    print(f"java files changed: {changed}")


if __name__ == "__main__":
    main()
