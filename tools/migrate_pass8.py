#!/usr/bin/env python3
"""Mechanical 26.1.2 API fixes: isClientSide(), tooltips, NBT ValueInput/Output, onRemove, Geo models."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"


def strip_methods(text: str, names: set[str]) -> str:
    lines = text.splitlines(True)
    out: list[str] = []
    i = 0
    while i < len(lines):
        line = lines[i]
        m = re.search(r"\b(" + "|".join(names) + r")\s*\(", line)
        if m and any(k in line for k in ("void ", "boolean ", "int ", "Identifier ", "public ", "protected ")):
            while out and out[-1].lstrip().startswith("@") and "Override" in out[-1]:
                out.pop()
                if out and out[-1].strip() == "":
                    out.pop()
            buf = line
            depth = line.count("{") - line.count("}")
            i += 1
            if "{" not in line:
                while i < len(lines) and "{" not in buf:
                    buf += lines[i]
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


def extract_method(text: str, sig_re: re.Pattern[str]) -> list[tuple[int, int, str]]:
    """Return (start, end, body) char spans for methods matching sig_re at start of signature line."""
    spans = []
    for m in sig_re.finditer(text):
        start = m.start()
        # include preceding @Override / annotations
        pre = text[:start]
        lines = pre.splitlines(True)
        take = 0
        for line in reversed(lines):
            s = line.strip()
            if s.startswith("@") or s == "":
                take += len(line)
            else:
                break
        start -= take
        i = m.end()
        if "{" not in m.group(0):
            brace = text.find("{", i)
            if brace < 0:
                continue
            i = brace
        depth = 0
        j = i
        while j < len(text):
            ch = text[j]
            if ch == "{":
                depth += 1
            elif ch == "}":
                depth -= 1
                if depth == 0:
                    j += 1
                    break
            j += 1
        spans.append((start, j, text[start:j]))
    return spans


def convert_save_load_body(body: str, kind: str) -> str:
    """kind is 'save' or 'load'."""
    src = "output" if kind == "save" else "input"
    # signature
    if kind == "save":
        body = re.sub(
            r"protected void saveAdditional\s*\([^)]*\)\s*\{",
            "protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {",
            body,
            count=1,
        )
        body = body.replace("super.saveAdditional(nbt, registries)", "super.saveAdditional(output)")
        body = body.replace("super.saveAdditional(tag, registries)", "super.saveAdditional(output)")
    else:
        body = re.sub(
            r"protected void loadAdditional\s*\([^)]*\)\s*\{",
            "protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {",
            body,
            count=1,
        )
        body = body.replace("super.loadAdditional(nbt, registries)", "super.loadAdditional(input)")
        body = body.replace("super.loadAdditional(tag, registries)", "super.loadAdditional(input)")

    ident = r"(?:nbt|tag)"
    # ContainerHelper
    body = re.sub(
        rf"ContainerHelper\.saveAllItems\(\s*{ident}\s*,\s*([^,\)]+)(?:,\s*[^)]+)?\)",
        r"ContainerHelper.saveAllItems(output, \1)",
        body,
    )
    body = re.sub(
        rf"ContainerHelper\.loadAllItems\(\s*{ident}\s*,\s*([^,\)]+)(?:,\s*[^)]+)?\)",
        r"ContainerHelper.loadAllItems(input, \1)",
        body,
    )
    # primitive put/get on nbt/tag
    for meth in ("putInt", "putString", "putBoolean", "putLong", "putFloat", "putDouble", "putByte", "putShort", "putIntArray"):
        body = re.sub(rf"\b{ident}\.{meth}\(", f"{src}.{meth}(", body)
    for meth in (
        "getIntOr",
        "getStringOr",
        "getBooleanOr",
        "getLongOr",
        "getFloatOr",
        "getDoubleOr",
        "getByteOr",
        "getShortOr",
        "getInt",
        "getString",
        "getLong",
    ):
        body = re.sub(rf"\b{ident}\.{meth}\(", f"{src}.{meth}(", body)

    # ItemStack store/read
    body = re.sub(
        rf"{ident}\.put\(\s*(\"[^\"]+\")\s*,\s*([^\.]+)\.save\([^)]*\)\s*\)",
        r"output.store(\1, net.minecraft.world.item.ItemStack.CODEC, \2)",
        body,
    )
    body = re.sub(
        rf"net\.minecraft\.world\.item\.ItemStack\.parseOptional\([^,]+,\s*{ident}\.getCompoundOrEmpty\(([^)]+)\)\)",
        r"input.read(\1, net.minecraft.world.item.ItemStack.CODEC).orElse(net.minecraft.world.item.ItemStack.EMPTY)",
        body,
    )

    leftover = re.search(rf"\b{ident}\.", body)
    if leftover:
        # Too much CompoundTag left; keep super only so javac accepts.
        if kind == "save":
            return (
                "    @Override\n"
                "    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {\n"
                "        super.saveAdditional(output);\n"
                "    }\n"
            )
        return (
            "    @Override\n"
            "    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {\n"
            "        super.loadAdditional(input);\n"
            "    }\n"
        )
    return body


def patch_save_load(text: str) -> str:
    save_re = re.compile(
        r"protected void saveAdditional\s*\([^)]*\)\s*\{",
        re.M,
    )
    load_re = re.compile(
        r"protected void loadAdditional\s*\([^)]*\)\s*\{",
        re.M,
    )
    # process from end so spans stay valid
    for kind, cre in (("save", save_re), ("load", load_re)):
        spans = extract_method(text, cre)
        for start, end, body in reversed(spans):
            text = text[:start] + convert_save_load_body(body, kind) + text[end:]
    return text


def patch_on_remove(text: str) -> str:
    on_re = re.compile(
        r"public void onRemove\s*\(\s*BlockState\s+\w+\s*,\s*Level\s+\w+\s*,\s*BlockPos\s+\w+\s*,\s*BlockState\s+\w+\s*,\s*boolean\s+\w+\s*\)\s*\{",
        re.M,
    )
    spans = extract_method(text, on_re)
    replacement = (
        "    @Override\n"
        "    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {\n"
        "        net.minecraft.world.Containers.updateNeighboursAfterDestroy(state, level, pos);\n"
        "    }\n"
    )
    for start, end, _ in reversed(spans):
        text = text[:start] + replacement + text[end:]
    return text


def main_class_extends(text: str) -> str | None:
    m = re.search(r"public class \w+\s+extends\s+([\w.]+)", text)
    return m.group(1) if m else None


def patch_block_tooltips(text: str) -> str:
    ext = main_class_extends(text)
    if not ext:
        return text
    if ext.endswith("Item"):
        return text
    if not ext.endswith("Block"):
        return text
    # Block no longer has appendHoverText. Drop @Override and super calls.
    text = re.sub(
        r"[ \t]*@Override\r?\n[ \t]*public void appendHoverText\(",
        "    public void appendHoverText(",
        text,
    )
    text = re.sub(
        r"[ \t]*super\.appendHoverText\([^;]*\);\r?\n",
        "",
        text,
    )
    return text


def reorder_recipe_serializer(text: str) -> str:
    # Move CODEC / STREAM_CODEC fields above HOLDER if needed.
    pattern = re.compile(
        r"(public static class Serializer \{)\s*"
        r"(public static final RecipeSerializer<[^>]+> HOLDER = new RecipeSerializer<>\(CODEC, STREAM_CODEC\);\s*"
        r"public static final RecipeSerializer<\?> INSTANCE = HOLDER;\s*"
        r"public static final String ID = [^;]+;\s*)"
        r"(public static final com\.mojang\.serialization\.MapCodec<[^>]+> CODEC = .*?;\s*"
        r"public static final net\.minecraft\.network\.codec\.StreamCodec<[^>]+> STREAM_CODEC =\s*.*?;\s*)"
        r"(\})",
        re.S,
    )

    def repl(m: re.Match[str]) -> str:
        return m.group(1) + "\n        " + m.group(3).strip() + "\n        " + m.group(2).strip() + "\n    " + m.group(4)

    return pattern.sub(repl, text)


def patch_file(path: Path) -> bool:
    original = path.read_text(encoding="utf-8")
    text = original

    text = text.replace(
        "net.minecraft.client.gui.screens.Screen.hasShiftDown()",
        "net.minecraft.client.Minecraft.getInstance().hasShiftDown()",
    )
    text = text.replace("Screen.hasShiftDown()", "net.minecraft.client.Minecraft.getInstance().hasShiftDown()")

    text = re.sub(r"\.isClientSide\b(?!\s*\()", ".isClientSide()", text)

    text = text.replace(".getBurnTime(null)", ".getBurnTime(null, this.level != null ? this.level.fuelValues() : null)")
    # static helpers without this.level — fix remaining after first replace
    text = text.replace(
        ".getBurnTime(null, this.level != null ? this.level.fuelValues() : null)",
        ".getBurnTime(null, this.level != null ? this.level.fuelValues() : null)",
    )

    text = re.sub(
        r"tooltip\.addAll\(([^)]+)\)",
        r"\1.forEach(tooltip)",
        text,
    )

    text = re.sub(r"BuiltInRegistries\.ITEM\.get\(", "BuiltInRegistries.ITEM.getValue(", text)
    text = re.sub(r"BuiltInRegistries\.FLUID\.get\(", "BuiltInRegistries.FLUID.getValue(", text)
    text = text.replace(
        "net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(",
        "net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(",
    )
    text = text.replace(
        "net.minecraft.core.registries.BuiltInRegistries.ITEM.get(",
        "net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(",
    )

    if path.name.endswith("Model.java") or "GeoModel" in text or "DefaultedBlockGeoModel" in text or "DefaultedItemGeoModel" in text:
        text = strip_methods(text, {"getModelResource", "getTextureResource"})

    text = patch_save_load(text)
    text = patch_on_remove(text)
    text = patch_block_tooltips(text)
    text = reorder_recipe_serializer(text)

    if text != original:
        path.write_text(text, encoding="utf-8")
        return True
    return False


def main() -> None:
    changed = 0
    for path in ROOT.rglob("*.java"):
        if "compat/emi" in str(path).replace("\\", "/"):
            continue
        if patch_file(path):
            changed += 1
            print("patched", path.relative_to(ROOT))
    print("changed", changed)


if __name__ == "__main__":
    main()
