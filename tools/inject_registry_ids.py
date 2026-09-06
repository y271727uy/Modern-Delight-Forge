#!/usr/bin/env python3
"""Inject 26.1.2 Block/Item registry ids via RegistryIds helpers."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"


def match_paren(text: str, open_idx: int) -> int:
    depth = 0
    i = open_idx
    while i < len(text):
        ch = text[i]
        if ch == "(":
            depth += 1
        elif ch == ")":
            depth -= 1
            if depth == 0:
                return i
        i += 1
    return -1


def wrap_super_properties(text: str) -> str:
    out = []
    i = 0
    while True:
        m = re.search(r"super\(", text[i:])
        if not m:
            out.append(text[i:])
            break
        start = i + m.start()
        open_idx = i + m.end() - 1
        close = match_paren(text, open_idx)
        if close < 0:
            out.append(text[i:])
            break
        inner = text[open_idx + 1 : close]
        stripped = inner.strip()
        if stripped.startswith("RegistryIds.applyBlock(") or stripped.startswith(
            "com.y271727uy.moderndelight.util.RegistryIds.applyBlock("
        ):
            out.append(text[i : close + 1])
            i = close + 1
            continue
        needs = (
            "Properties" in inner
            or "settings" in inner
            or "properties" in inner
            or "BlockBehaviour" in inner
        )
        if needs and "Item.Properties" not in inner:
            wrapped = f"super(com.y271727uy.moderndelight.util.RegistryIds.applyBlock({inner}))"
            out.append(text[i:start])
            out.append(wrapped)
            i = close + 1
        else:
            out.append(text[i : close + 1])
            i = close + 1
    return "".join(out)


def patch_file(path: Path, text: str) -> str:
    text = text.replace("new Item.Properties()", "com.y271727uy.moderndelight.util.RegistryIds.itemProps()")
    if path.name.endswith("Block.java") or path.name == "ModBlocks.java":
        text = wrap_super_properties(text)
        text = text.replace(
            "new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK))",
            "new Block(com.y271727uy.moderndelight.util.RegistryIds.applyBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)))",
        )
        text = re.sub(
            r"new LiquidBlock\(([^,]+),\s*(BlockBehaviour\.Properties\.[^)]*(?:\([^)]*\))?[^)]*)\)",
            r"new LiquidBlock(\1, com.y271727uy.moderndelight.util.RegistryIds.applyBlock(\2))",
            text,
        )
    return text


def wrap_items_register(text: str) -> str:
    # Keep the real DeferredRegister call inside registerItem.
    return re.sub(
        r"(?<!public static DeferredHolder<Item, Item> registerItem\(String name, java.util.function.Supplier<Item> itemSupplier\)\{\n        return )ITEMS\.register\(",
        "registerItem(",
        text,
    )


def wrap_modblocks_item_register(text: str) -> str:
    def repl(m: re.Match[str]) -> str:
        name = m.group(1)
        rest = m.group(2)
        return (
            f'ITEMS.register("{name}", () -> {{\n'
            f"            com.y271727uy.moderndelight.util.RegistryIds.pushItem(\"{name}\");\n"
            f"            try {{\n"
            f"                return {rest.strip()}\n"
            f"            }} finally {{\n"
            f"                com.y271727uy.moderndelight.util.RegistryIds.popItem();\n"
            f"            }}\n"
            f"        }})"
        )

    return re.sub(
        r'ITEMS\.register\("([^"]+)",\s*\(\) -> ([^;]+?)(?=\);)',
        repl,
        text,
    )


def main() -> None:
    for path in ROOT.rglob("*.java"):
        original = path.read_text(encoding="utf-8")
        text = patch_file(path, original)
        if path.name == "ModItems.java":
            text = text.replace("ITEMS.register(", "registerItem(")
            text = text.replace(
                "return registerItem(name, () -> {",
                "return ITEMS.register(name, () -> {",
            )
        if path.name == "ModBlocks.java":
            # Extra BlockItem lines still use ITEMS.register("name", () -> new BlockItem(...))
            pass
        if text != original:
            path.write_text(text, encoding="utf-8")
            print("patched", path.relative_to(ROOT))


if __name__ == "__main__":
    main()
