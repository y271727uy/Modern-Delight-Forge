#!/usr/bin/env python3
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"

CAP_IMPORTS = [
    "import net.neoforged.neoforge.common.capabilities.Capability;\n",
    "import net.neoforged.neoforge.common.capabilities.ICapabilityProvider;\n",
    "import net.neoforged.neoforge.common.capabilities.ICapabilitySerializable;\n",
    "import net.neoforged.neoforge.common.util.LazyOptional;\n",
    "import net.neoforged.neoforge.capabilities.Capabilities;\n",
]

GET_CAP_BLOCK = re.compile(
    r"\s*(@Override\s*)?(public\s+)?<T>\s*(@Nonnull\s+)?LazyOptional<T>\s+getCapability\s*\([^)]*\)\s*\{.*?\n\s*\}",
    re.S,
)
INVALIDATE_BLOCK = re.compile(
    r"\s*(@Override\s*)?public void invalidateCaps\(\)\s*\{.*?\n\s*\}",
    re.S,
)
HANDLERS_FIELD = re.compile(
    r"\s*(private\s+final\s+|protected\s+|public\s+)?LazyOptional<\? extends IItemHandler>\[\] handlers\s*=\s*SidedInvWrapper\.create\([^;]+;\n"
)
ENERGY_HANDLER_FIELD = re.compile(
    r"\s*(private\s+final\s+|protected\s+|public\s+)?LazyOptional<IEnergyStorage>\s+\w+\s*=\s*LazyOptional\.of\([^;]+;\n"
)
HURT = re.compile(
    r"([A-Za-z0-9_]+)\.hurtAndBreak\(([^,]+),\s*([^,]+),\s*\([^)]*\)\s*->\s*[^.]+\.broadcastBreakEvent\(([^)]+)\)\)"
)


def transform(text: str) -> str:
    text = text.replace(
        "DeferredHolder<MenuType<",
        "DeferredHolder<MenuType<?>, MenuType<",
    )
    # The above is too naive if already converted. Fix double.
    text = text.replace(
        "DeferredHolder<MenuType<?>, MenuType<?>, MenuType<",
        "DeferredHolder<MenuType<?>, MenuType<",
    )
    text = re.sub(
        r"DeferredHolder<MenuType<([^>]+)>, MenuType<\1>>",
        r"DeferredHolder<MenuType<?>, MenuType<\1>>",
        text,
    )
    text = re.sub(
        r"DeferredHolder<BlockEntityType<([^>]+)>, BlockEntityType<\1>>",
        r"DeferredHolder<BlockEntityType<?>, BlockEntityType<\1>>",
        text,
    )
    text = re.sub(
        r"DeferredHolder<EntityType<([^>]+)>, EntityType<\1>>",
        r"DeferredHolder<EntityType<?>, EntityType<\1>>",
        text,
    )
    text = re.sub(
        r"DeferredHolder<RecipeSerializer<([^>]+)>, RecipeSerializer<\1>>",
        r"DeferredHolder<RecipeSerializer<?>, RecipeSerializer<\1>>",
        text,
    )
    text = re.sub(
        r"DeferredHolder<RecipeType<([^>]+)>, RecipeType<\1>>",
        r"DeferredHolder<RecipeType<?>, RecipeType<\1>>",
        text,
    )

    text = GET_CAP_BLOCK.sub("\n", text)
    text = INVALIDATE_BLOCK.sub("\n", text)
    text = HANDLERS_FIELD.sub("\n", text)
    text = ENERGY_HANDLER_FIELD.sub("\n", text)
    text = HURT.sub(r"\1.hurtAndBreak(\2, \3, \4)", text)

    text = text.replace(
        "net.minecraft.client.gui.screens.net.minecraft.client.gui.screens.MenuScreens.register",
        "net.minecraft.client.gui.screens.MenuScreens.register",
    )

    text = text.replace(
        "stack.getCapability(ForgeCapabilities.ENERGY).resolve().orElse(null)",
        "stack.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ITEM)",
    )
    text = text.replace("ForgeCapabilities.ENERGY", "net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK")
    text = text.replace("ForgeCapabilities.ITEM_HANDLER", "net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK")

    text = text.replace(".getOrCreateTag()", ".get(net.minecraft.core.component.DataComponents.CUSTOM_DATA) == null ? new net.minecraft.nbt.CompoundTag() : java.util.Optional.ofNullable(com.y271727uy.moderndelight.util.ItemNbt.get(this instanceof net.minecraft.world.item.ItemStack ? (net.minecraft.world.item.ItemStack)this : null)).orElseGet(net.minecraft.nbt.CompoundTag::new)")

    # The above getOrCreateTag replacement is too broken. Revert that approach.
    return text


def transform_safe(text: str) -> str:
    text = re.sub(
        r"DeferredHolder<MenuType<([^>]+)>, MenuType<\1>>",
        r"DeferredHolder<MenuType<?>, MenuType<\1>>",
        text,
    )
    text = re.sub(
        r"DeferredHolder<BlockEntityType<([^>]+)>, BlockEntityType<\1>>",
        r"DeferredHolder<BlockEntityType<?>, BlockEntityType<\1>>",
        text,
    )
    text = re.sub(
        r"DeferredHolder<EntityType<([^>]+)>, EntityType<\1>>",
        r"DeferredHolder<EntityType<?>, EntityType<\1>>",
        text,
    )
    text = GET_CAP_BLOCK.sub("\n", text)
    text = INVALIDATE_BLOCK.sub("\n", text)
    text = HANDLERS_FIELD.sub("\n", text)
    text = ENERGY_HANDLER_FIELD.sub("\n", text)
    text = HURT.sub(r"\1.hurtAndBreak(\2, \3, \4)", text)
    text = text.replace(
        "net.minecraft.client.gui.screens.net.minecraft.client.gui.screens.MenuScreens.register",
        "net.minecraft.client.gui.screens.MenuScreens.register",
    )
    text = text.replace(
        "stack.getCapability(ForgeCapabilities.ENERGY).resolve().orElse(null)",
        "stack.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ITEM)",
    )
    text = text.replace("ForgeCapabilities.ENERGY", "net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK")
    text = text.replace("ForgeCapabilities.ITEM_HANDLER", "net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK")

    # Item NBT
    text = re.sub(r"(\w+)\.getOrCreateTag\(\)", r"com.y271727uy.moderndelight.util.ItemNbt.getOrCreate(\1)", text)
    text = re.sub(r"(\w+)\.getTag\(\)", r"com.y271727uy.moderndelight.util.ItemNbt.get(\1)", text)
    text = re.sub(r"(\w+)\.hasTag\(\)", r"com.y271727uy.moderndelight.util.ItemNbt.has(\1)", text)
    text = re.sub(
        r"(\w+)\.getOrCreateTagElement\(([^)]+)\)",
        r"com.y271727uy.moderndelight.util.ItemNbt.getOrCreateElement(\1, \2)",
        text,
    )
    text = re.sub(
        r"(\w+)\.getTagElement\(([^)]+)\)",
        r"com.y271727uy.moderndelight.util.ItemNbt.getElement(\1, \2)",
        text,
    )

    for imp in CAP_IMPORTS:
        text = text.replace(imp, "")
    text = text.replace("import net.neoforged.neoforge.common.capabilities.Capability;\n", "")
    text = text.replace("import net.neoforged.neoforge.common.util.LazyOptional;\n", "")

    text = text.replace("implements Recipe<Container>", "implements Recipe<net.minecraft.world.item.crafting.RecipeInput>")
    text = text.replace("matches(Container ", "matches(net.minecraft.world.item.crafting.RecipeInput ")
    text = text.replace("assemble(Container ", "assemble(net.minecraft.world.item.crafting.RecipeInput ")
    text = text.replace("RegistryAccess registryManager", "net.minecraft.core.HolderLookup.Provider registryManager")
    text = text.replace("RegistryAccess registries", "net.minecraft.core.HolderLookup.Provider registries")
    return text


def main() -> None:
    n = 0
    for path in ROOT.rglob("*.java"):
        original = path.read_text(encoding="utf-8")
        updated = transform_safe(original)
        if updated != original:
            path.write_text(updated, encoding="utf-8")
            n += 1
            print("updated", path.name)
    print("changed", n)


if __name__ == "__main__":
    main()
