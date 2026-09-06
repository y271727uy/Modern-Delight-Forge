#!/usr/bin/env python3
"""Mechanical 1.21.1 compile-error cleanup."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"


def ensure_import(text: str, import_line: str) -> str:
    if import_line in text:
        return text
    match = re.search(r"(package [^;]+;\s*)", text)
    if not match:
        return text
    return text[: match.end()] + "\n" + import_line + text[match.end() :]


def patch_all(text: str) -> str:
    text = text.replace("Properties.copy(", "Properties.ofFullCopy(")
    text = text.replace("BlockBehaviour.Properties.copy(", "BlockBehaviour.Properties.ofFullCopy(")

    text = re.sub(
        r"public int getUseDuration\(ItemStack stack\)",
        "public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity)",
        text,
    )

    text = text.replace(
        "BuiltInRegistries.ITEM.tags().getTag(",
        "BuiltInRegistries.ITEM.getTagOrEmpty(",
    )
    text = text.replace(
        "net.minecraft.core.registries.BuiltInRegistries.ITEM.tags().getTag(",
        "net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(",
    )
    text = text.replace(
        "BuiltInRegistries.FLUID.tags().getTag(",
        "BuiltInRegistries.FLUID.getTagOrEmpty(",
    )
    text = text.replace(
        "net.minecraft.core.registries.BuiltInRegistries.FLUIDS.tags().getTag(",
        "net.minecraft.core.registries.BuiltInRegistries.FLUID.getTagOrEmpty(",
    )
    text = text.replace(
        "BuiltInRegistries.FLUIDS.tags().getTag(",
        "BuiltInRegistries.FLUID.getTagOrEmpty(",
    )

    text = re.sub(
        r"\.setSecondsOnFire\(",
        ".igniteForSeconds(",
        text,
    )
    text = re.sub(
        r"\.setHoverName\(([^)]+)\)",
        r".set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, \1)",
        text,
    )

    text = text.replace(
        "new net.minecraft.resources.ResourceLocation(",
        "net.minecraft.resources.ResourceLocation.parse(",
    )
    text = text.replace("new ResourceLocation(", "ResourceLocation.parse(")

    text = text.replace(
        "BlockItem.getBlockEntityData(",
        "com.y271727uy.moderndelight.util.ItemNbt.getBlockEntityData(",
    )

    text = text.replace(
        "HitResult target, BlockGetter level",
        "HitResult target, net.minecraft.world.level.LevelReader level",
    )
    text = text.replace(
        "net.minecraft.world.phys.HitResult target, net.minecraft.world.level.BlockGetter level",
        "net.minecraft.world.phys.HitResult target, net.minecraft.world.level.LevelReader level",
    )

    text = text.replace(
        "RecipeHolder::value.map(net.minecraft.world.item.crafting.RecipeHolder::value)",
        "RecipeHolder::value",
    )

    text = re.sub(
        r"hurtAndBreak\((\d+),\s*\(LivingEntity\)\s*player,\s*p\s*->\s*p\.broadcastBreakEvent\(InteractionHand\.MAIN_HAND\)\)",
        r"hurtAndBreak(\1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND)",
        text,
    )

    text = text.replace(
        "DeferredHolder<?> registryObject",
        "DeferredHolder<?, ?> registryObject",
    )

    # ContainerHelper 2-arg -> 3-arg with EMPTY registries
    text = re.sub(
        r"(ContainerHelper\.(?:save|load)AllItems\([^,()\n]+,\s*[^,()\n]+)\)",
        r"\1, net.minecraft.core.RegistryAccess.EMPTY)",
        text,
    )

    text = text.replace(
        "stack.getItem().getFoodProperties()",
        "stack.getItem().getFoodProperties(stack, null)",
    )

    return text


def patch_emi_recipe(text: str, path: Path) -> str:
    if "compat" not in str(path).replace("\\", "/") or "EMI" not in path.name:
        return text
    if "this.id = recipe.getId();" in text:
        text = re.sub(
            r"public (EMI\w+)\((\w+) recipe\) \{\s*this\.id = recipe\.getId\(\);",
            (
                r"public \1(net.minecraft.world.item.crafting.RecipeHolder<\2> holder) {\n"
                r"        \2 recipe = holder.value();\n"
                r"        this.id = holder.id();"
            ),
            text,
            count=1,
        )
    if "recipe.getId().getNamespace()" in text:
        text = re.sub(
            r"public (EMI\w+)\((\w+) recipe\) \{",
            (
                r"public \1(net.minecraft.world.item.crafting.RecipeHolder<\2> holder) {\n"
                r"        \2 recipe = holder.value();"
            ),
            text,
            count=1,
        )
        text = text.replace("recipe.getId().getNamespace()", "holder.id().getNamespace()")
        text = text.replace("recipe.getId().getPath()", "holder.id().getPath()")
    return text


def main() -> None:
    for path in ROOT.rglob("*.java"):
        original = path.read_text(encoding="utf-8")
        text = patch_all(original)
        text = patch_emi_recipe(text, path)
        if text != original:
            path.write_text(text, encoding="utf-8")
            print("patched", path.relative_to(ROOT.parent.parent.parent))


if __name__ == "__main__":
    main()
