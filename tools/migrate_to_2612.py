#!/usr/bin/env python3
"""Mechanical Minecraft/NeoForge 26.1.2 source rewrites."""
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


def patch_file(text: str) -> str:
    text = text.replace("software.bernie.geckolib", "com.geckolib")

    text = text.replace("net.minecraft.resources.ResourceLocation", "net.minecraft.resources.Identifier")
    text = text.replace("import net.minecraft.resources.Identifier;", "import net.minecraft.resources.Identifier;")
    # leftover short name after import rewrite
    text = re.sub(r"\bResourceLocation\b", "Identifier", text)

    text = text.replace(
        "import net.minecraft.world.level.block.state.properties.DirectionProperty;",
        "import net.minecraft.core.Direction;\nimport net.minecraft.world.level.block.state.properties.EnumProperty;",
    )
    text = re.sub(r"\bDirectionProperty\b", "EnumProperty<Direction>", text)
    # undo accidental double wrap
    text = text.replace("EnumProperty<EnumProperty<Direction>>", "EnumProperty<Direction>")
    text = text.replace("EnumProperty<Direction><Direction>", "EnumProperty<Direction>")

    text = text.replace("import net.minecraft.world.InteractionResultHolder;", "import net.minecraft.world.InteractionResult;")
    text = re.sub(
        r"InteractionResultHolder<\s*ItemStack\s*>",
        "InteractionResult",
        text,
    )
    text = re.sub(
        r"InteractionResultHolder\.sidedSuccess\(([^,]+),\s*[^)]+\)",
        r"InteractionResult.SUCCESS",
        text,
    )
    text = re.sub(
        r"InteractionResultHolder\.consume\([^)]*\)",
        "InteractionResult.SUCCESS",
        text,
    )
    text = re.sub(
        r"InteractionResultHolder\.fail\([^)]*\)",
        "InteractionResult.FAIL",
        text,
    )
    text = re.sub(
        r"InteractionResultHolder\.pass\([^)]*\)",
        "InteractionResult.PASS",
        text,
    )
    text = re.sub(
        r"InteractionResultHolder\.success\([^)]*\)",
        "InteractionResult.SUCCESS",
        text,
    )

    # appendHoverText(ItemStack, TooltipContext, List<Component>, TooltipFlag)
    text = re.sub(
        r"void appendHoverText\(\s*ItemStack (\w+)\s*,\s*Item\.TooltipContext (\w+)\s*,\s*List<Component> (\w+)\s*,\s*TooltipFlag (\w+)\s*\)",
        r"void appendHoverText(ItemStack \1, Item.TooltipContext \2, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> \3, TooltipFlag \4)",
        text,
    )
    text = re.sub(
        r"void appendHoverText\(\s*@Nonnull ItemStack (\w+)\s*,\s*Item\.TooltipContext (\w+)\s*,\s*@Nonnull List<Component> (\w+)\s*,\s*@Nonnull TooltipFlag (\w+)\s*\)",
        r"void appendHoverText(@Nonnull ItemStack \1, Item.TooltipContext \2, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> \3, @Nonnull TooltipFlag \4)",
        text,
    )
    text = re.sub(
        r"super\.appendHoverText\((\w+),\s*(\w+),\s*(\w+),\s*(\w+)\)",
        r"super.appendHoverText(\1, \2, display, \3, \4)",
        text,
    )
    # tooltip.add(x) in hover methods — keep generic .add for lists elsewhere; only convert Component adds is too broad.
    # Convert common tooltip.add(Component...) to tooltip.accept
    text = re.sub(
        r"(\btooltip)\.add\(",
        r"\1.accept(",
        text,
    )
    text = re.sub(
        r"(\boptions)\.add\(",
        r"\1.accept(",
        text,
    )

    return text


def main() -> None:
    for path in ROOT.rglob("*.java"):
        original = path.read_text(encoding="utf-8")
        text = patch_file(original)
        if "EnumProperty<Direction>" in text and "import net.minecraft.core.Direction;" not in text:
            text = ensure_import(text, "import net.minecraft.core.Direction;")
        if text != original:
            path.write_text(text, encoding="utf-8")
            print("patched", path.relative_to(ROOT))


if __name__ == "__main__":
    main()
