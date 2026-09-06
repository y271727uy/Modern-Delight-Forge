#!/usr/bin/env python3
"""Second-wave 26.1.2 mechanical fixes for NBT, tools, screens, and renderers."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"


def strip_methods_named(text: str, names: set[str]) -> str:
    lines = text.splitlines(True)
    out = []
    i = 0
    while i < len(lines):
        line = lines[i]
        # detect method start including optional @Override on previous already flushed
        m = re.search(r"\b(" + "|".join(names) + r")\s*\(", line)
        if m and ("void " in line or "boolean " in line or "int " in line or "protected " in line or "public " in line):
            # include preceding @Override / annotations
            while out and out[-1].strip() in ("@Override", "@Override\n") or (out and out[-1].lstrip().startswith("@")):
                if out[-1].lstrip().startswith("@") and "Override" in out[-1]:
                    out.pop()
                    continue
                if out[-1].strip() == "" or out[-1].lstrip().startswith("@"):
                    # keep non-override annotations? drop Override only
                    if "Override" in out[-1]:
                        out.pop()
                        continue
                break
            # consume until braces balanced
            buf = line
            depth = line.count("{") - line.count("}")
            i += 1
            if "{" not in line:
                # signature split across lines
                while i < len(lines) and "{" not in buf:
                    buf += lines[i]
                    depth = buf.count("{") - buf.count("}")
                    i += 1
                depth = buf.count("{") - buf.count("}")
            while i < len(lines) and depth > 0:
                buf += lines[i]
                depth += lines[i].count("{") - lines[i].count("}")
                i += 1
            continue
        out.append(line)
        i += 1
    return "".join(out)


def patch_nbt(text: str) -> str:
    text = re.sub(r"\.getInt\(([^)]+)\)", r".getIntOr(\1, 0)", text)
    text = re.sub(r"\.getLong\(([^)]+)\)", r".getLongOr(\1, 0L)", text)
    text = re.sub(r"\.getBoolean\(([^)]+)\)", r".getBooleanOr(\1, false)", text)
    text = re.sub(r"\.getString\(([^)]+)\)", r".getStringOr(\1, \"\")", text)
    text = re.sub(r"\.getCompound\(([^)]+)\)", r".getCompoundOrEmpty(\1)", text)
    text = text.replace("getIntOrOr", "getIntOr")
    text = text.replace("getLongOrOr", "getLongOr")
    text = text.replace("getBooleanOrOr", "getBooleanOr")
    text = text.replace("getStringOrOr", "getStringOr")
    text = text.replace("getCompoundOrEmptyOrEmpty", "getCompoundOrEmpty")
    return text


def main() -> None:
    for path in ROOT.rglob("*.java"):
        original = path.read_text(encoding="utf-8")
        text = original
        text = text.replace("net.minecraft.world.item.UseAnim", "net.minecraft.world.item.ItemUseAnimation")
        text = re.sub(r"\bUseAnim\b", "ItemUseAnimation", text)
        text = text.replace("net.minecraft.world.level.GameRules", "net.minecraft.world.level.gamerules.GameRules")
        text = text.replace(".registryOrThrow(", ".lookupOrThrow(")
        text = text.replace("Capabilities.EnergyStorage", "Capabilities.Energy")
        text = text.replace("Capabilities.ItemHandler", "Capabilities.Item")
        text = text.replace("net.minecraft.world.item.Tier", "net.minecraft.world.item.ToolMaterial")
        text = re.sub(r"\bTier\b", "ToolMaterial", text)
        text = text.replace("material.getUses()", "material.durability()")
        text = text.replace("tier.getUses()", "tier.durability()")
        text = text.replace("material.getAttackDamageBonus()", "material.attackDamageBonus()")
        text = text.replace("tier.getAttackDamageBonus()", "tier.attackDamageBonus()")

        text = patch_nbt(text)

        # Geo block renderer arity
        text = re.sub(
            r"extends GeoBlockRenderer<([A-Za-z0-9_]+)>",
            r"extends GeoBlockRenderer<\1, net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState>",
            text,
        )

        rel = str(path).replace("\\", "/")
        if rel.endswith("Screen.java") and "AbstractContainerScreen" in text:
            text = strip_methods_named(text, {"renderBg", "renderBackground", "renderLabels", "renderTooltip", "render"})
            # old mouseClicked(double, double, int)
            text = re.sub(
                r"public boolean mouseClicked\(double [^,]+, double [^,]+, int [^)]+\)",
                "public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick)",
                text,
            )

        if "implements BlockEntityRenderer<" in text and "CompatBlockEntityRenderer" not in text:
            text = re.sub(
                r"implements BlockEntityRenderer<([A-Za-z0-9_]+)\s*>",
                r"extends com.y271727uy.moderndelight.client.CompatBlockEntityRenderer<\1>",
                text,
            )
            text = strip_methods_named(text, {"render", "getViewDistance", "shouldRenderOffScreen"})

        if text != original:
            path.write_text(text, encoding="utf-8")
            print("patched", path.relative_to(ROOT))


if __name__ == "__main__":
    main()
