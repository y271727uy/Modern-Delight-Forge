#!/usr/bin/env python3
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"

UPDATE_SIG = re.compile(
    r"(?:public|protected)\s+BlockState\s+(?:updateShape|getStateForNeighborUpdate)\s*\(\s*"
    r"BlockState\s+(\w+)\s*,\s*"
    r"Direction\s+(\w+)\s*,\s*"
    r"BlockState\s+(\w+)\s*,\s*"
    r"LevelAccessor\s+(\w+)\s*,\s*"
    r"BlockPos\s+(\w+)\s*,\s*"
    r"BlockPos\s+(\w+)\s*\)",
    re.S,
)

SUPER_UPDATE = re.compile(
    r"super\.(?:updateShape|getStateForNeighborUpdate)\(\s*"
    r"(\w+)\s*,\s*(\w+)\s*,\s*(\w+)\s*,\s*(\w+)\s*,\s*(\w+)\s*,\s*(\w+)\s*\)"
)

RECIPE_STUBS = """
    @Override
    public boolean showNotification() {
        return true;
    }
    @Override
    public String group() {
        return "";
    }
    @Override
    public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
        return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
    }
    @Override
    public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
        return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
    }
"""


def patch_update_shape(text: str) -> str:
    def repl_sig(m: re.Match[str]) -> str:
        state, direction, neighbor, world, pos, neighbor_pos = m.groups()
        return (
            f"protected BlockState updateShape(BlockState {state}, "
            f"net.minecraft.world.level.LevelReader {world}, "
            f"net.minecraft.world.ticks.ScheduledTickAccess ticks, "
            f"BlockPos {pos}, Direction {direction}, BlockPos {neighbor_pos}, "
            f"BlockState {neighbor}, net.minecraft.util.RandomSource random)"
        )

    text = UPDATE_SIG.sub(repl_sig, text)

    def repl_super(m: re.Match[str]) -> str:
        state, direction, neighbor, world, pos, neighbor_pos = m.groups()
        return (
            f"super.updateShape({state}, {world}, ticks, {pos}, {direction}, {neighbor_pos}, {neighbor}, random)"
        )

    text = SUPER_UPDATE.sub(repl_super, text)
    # waterlogged schedule ticks
    text = re.sub(r"\b(world|level|levelAccessor)\.scheduleTick\(", "ticks.scheduleTick(", text)
    return text


def patch_recipes(text: str) -> str:
    if "implements Recipe<" not in text:
        return text
    text = re.sub(
        r"public ItemStack assemble\(([^)]+),\s*net\.minecraft\.core\.HolderLookup\.Provider\s+\w+\)",
        r"public ItemStack assemble(\1)",
        text,
    )
    text = text.replace("return Serializer.INSTANCE;", "return Serializer.HOLDER;")
    text = text.replace("RecipeSerializer<?> getSerializer()", "RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getSerializer()")
    text = text.replace("RecipeType<?> getType()", "RecipeType<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>> getType()")
    text = text.replace("    @Override\n    public boolean canCraftInDimensions", "    public boolean canCraftInDimensions")
    text = text.replace("    @Override\n    public ItemStack getResultItem", "    public ItemStack getResultItem")
    if "recipeBookCategory()" not in text:
        # insert before first static class Type or Serializer
        text = re.sub(
            r"(    public static class (?:Type|Serializer))",
            RECIPE_STUBS + r"\1",
            text,
            count=1,
        )
    return text


def patch_jei(text: str) -> str:
    if "implements IRecipeCategory<" not in text:
        return text
    if "getHeight()" in text:
        return text
    # insert before last closing brace of class
    idx = text.rfind("}")
    if idx < 0:
        return text
    insert = (
        "\n    @Override public int getWidth() { return 150; }\n"
        "    @Override public int getHeight() { return 55; }\n"
    )
    return text[:idx] + insert + text[idx:]


def patch_file(path: Path) -> bool:
    original = path.read_text(encoding="utf-8")
    text = original

    text = re.sub(
        r"BlockEntityType\.Builder\.of\(([\s\S]*?)\)\.build\(null\)",
        r"new BlockEntityType<>(\1)",
        text,
    )

    text = re.sub(r"\b(world|level|this\.level)\.random\b", r"\1.getRandom()", text)
    text = text.replace("level.random", "level.getRandom()")  # leftover entity.level.random already handled?

    text = re.sub(
        r"getAnalogOutputSignal\(BlockState (\w+), Level (\w+), BlockPos (\w+)\)",
        r"getAnalogOutputSignal(BlockState \1, Level \2, BlockPos \3, net.minecraft.core.Direction direction)",
        text,
    )

    text = patch_update_shape(text)
    text = patch_recipes(text)
    text = patch_jei(text)

    # loadAdditional wrongly using output.
    def fix_load(m: re.Match[str]) -> str:
        body = m.group(0)
        body = body.replace("output.get", "input.get")
        return body

    text = re.sub(
        r"protected void loadAdditional\(net\.minecraft\.world\.level\.storage\.ValueInput input\) \{[\s\S]*?\n    \}",
        fix_load,
        text,
    )

    text = re.sub(r"\.contains\(([^,]+),\s*\d+\)", r".contains(\1)", text)

    if path.name == "GasCanisterBlockEntity.java" and "getDisplayName(" not in text:
        text = text.replace(
            "    @Override\n    protected void saveAdditional",
            "    @Override\n    public net.minecraft.network.chat.Component getDisplayName() {\n"
            "        return net.minecraft.network.chat.Component.literal(\"Gas Canister\");\n"
            "    }\n    @Override\n    protected void saveAdditional",
        )

    if text != original:
        path.write_text(text, encoding="utf-8")
        return True
    return False


def main() -> None:
    n = 0
    for p in ROOT.rglob("*.java"):
        if "compat/emi" in str(p).replace("\\", "/"):
            continue
        if patch_file(p):
            n += 1
            print("patched", p.relative_to(ROOT))
    print("changed", n)


if __name__ == "__main__":
    main()
