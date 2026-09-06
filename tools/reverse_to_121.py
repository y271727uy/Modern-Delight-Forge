#!/usr/bin/env python3
"""Mechanical 26.1.2 API -> 1.21.1 NeoForge source rewrites."""
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"


def patch_file(text: str) -> str:
    text = text.replace("com.geckolib", "software.bernie.geckolib")

    text = text.replace("net.minecraft.resources.Identifier", "net.minecraft.resources.ResourceLocation")
    text = re.sub(r"\bIdentifier\b", "ResourceLocation", text)

    text = re.sub(
        r"GeoBlockRenderer<([^,>]+),\s*net\.minecraft\.client\.renderer\.blockentity\.state\.BlockEntityRenderState>",
        r"GeoBlockRenderer<\1>",
        text,
    )
    text = re.sub(
        r"super\(\s*(\w+)\s*,\s*(new \w+\(\))\s*\)",
        r"super(\2)",
        text,
    )

    text = text.replace("import net.minecraft.world.item.ToolMaterial;", "import net.minecraft.world.item.Tier;")
    text = re.sub(r"\bToolMaterial\b", "Tier", text)
    text = text.replace("material.durability()", "material.getUses()")
    text = text.replace("tier.durability()", "tier.getUses()")
    text = text.replace("material.attackDamageBonus()", "material.getAttackDamageBonus()")
    text = text.replace("tier.attackDamageBonus()", "tier.getAttackDamageBonus()")

    text = re.sub(
        r"protected void saveAdditional\(net\.minecraft\.world\.level\.storage\.ValueOutput output\)",
        "protected void saveAdditional(net.minecraft.nbt.CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries)",
        text,
    )
    text = re.sub(
        r"protected void loadAdditional\(net\.minecraft\.world\.level\.storage\.ValueInput input\)",
        "protected void loadAdditional(net.minecraft.nbt.CompoundTag nbt, net.minecraft.core.HolderLookup.Provider registries)",
        text,
    )
    text = text.replace("super.saveAdditional(output)", "super.saveAdditional(nbt, registries)")
    text = text.replace("super.loadAdditional(input)", "super.loadAdditional(nbt, registries)")
    text = text.replace("ContainerHelper.saveAllItems(output, ", "ContainerHelper.saveAllItems(nbt, ")
    text = text.replace("ContainerHelper.loadAllItems(input, ", "ContainerHelper.loadAllItems(nbt, ")
    text = re.sub(r"\boutput\.(putInt|putString|putBoolean|putLong|putFloat|putDouble|putByte|putShort)\(", r"nbt.\1(", text)
    text = re.sub(r"\binput\.getIntOr\(([^,]+),\s*[^)]+\)", r"nbt.getInt(\1)", text)
    text = re.sub(r"\binput\.getStringOr\(([^,]+),\s*[^)]+\)", r"nbt.getString(\1)", text)
    text = re.sub(r"\binput\.getBooleanOr\(([^,]+),\s*[^)]+\)", r"nbt.getBoolean(\1)", text)
    text = re.sub(r"\binput\.getLongOr\(([^,]+),\s*[^)]+\)", r"nbt.getLong(\1)", text)
    text = re.sub(r"\binput\.getCompoundOrEmpty\(([^)]+)\)", r"nbt.getCompound(\1)", text)

    text = re.sub(r"\.getIntOr\(([^,]+),\s*[^)]+\)", r".getInt(\1)", text)
    text = re.sub(r"\.getStringOr\(([^,]+),\s*[^)]+\)", r".getString(\1)", text)
    text = re.sub(r"\.getBooleanOr\(([^,]+),\s*[^)]+\)", r".getBoolean(\1)", text)
    text = re.sub(r"\.getLongOr\(([^,]+),\s*[^)]+\)", r".getLong(\1)", text)
    text = re.sub(r"\.getCompoundOrEmpty\(([^)]+)\)", r".getCompound(\1)", text)

    text = re.sub(
        r"protected void affectNeighborsAfterRemoval\(BlockState state, net\.minecraft\.server\.level\.ServerLevel level, BlockPos pos, boolean movedByPiston\) \{[^}]*\}",
        "public void onRemove(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {\n        super.onRemove(state, level, pos, newState, movedByPiston);\n    }",
        text,
    )

    text = text.replace(".isClientSide()", ".isClientSide")

    text = re.sub(
        r"void appendHoverText\(ItemStack (\w+), Item\.TooltipContext (\w+), net\.minecraft\.world\.item\.component\.TooltipDisplay display, java\.util\.function\.Consumer<Component> (\w+), TooltipFlag (\w+)\)",
        r"void appendHoverText(ItemStack \1, Item.TooltipContext \2, java.util.List<Component> \3, TooltipFlag \4)",
        text,
    )
    text = re.sub(
        r"super\.appendHoverText\((\w+),\s*(\w+),\s*display,\s*(\w+),\s*(\w+)\)",
        r"super.appendHoverText(\1, \2, \3, \4)",
        text,
    )
    text = re.sub(r"(\btooltip)\.accept\(", r"\1.add(", text)
    text = re.sub(r"(\boptions)\.accept\(", r"\1.add(", text)
    text = text.replace("net.minecraft.client.Minecraft.getInstance().hasShiftDown()", "net.minecraft.client.gui.screens.Screen.hasShiftDown()")

    text = re.sub(
        r"new BlockEntityType<>\(([^,]+),\s*([^)]+)\)",
        r"net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(\1, \2).build(null)",
        text,
    )

    text = re.sub(
        r"public ItemStack assemble\(net\.minecraft\.world\.item\.crafting\.RecipeInput (\w+)\)",
        r"public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput \1, net.minecraft.core.HolderLookup.Provider registries)",
        text,
    )

    text = re.sub(
        r"\n    public String group\(\) \{\n        return \"\";\n    \}\n    public net\.minecraft\.world\.item\.crafting\.PlacementInfo placementInfo\(\) \{\n        return net\.minecraft\.world\.item\.crafting\.PlacementInfo\.NOT_PLACEABLE;\n    \}\n    public net\.minecraft\.world\.item\.crafting\.RecipeBookCategory recipeBookCategory\(\) \{\n        return net\.minecraft\.world\.item\.crafting\.RecipeBookCategories\.CRAFTING_MISC;\n    \}",
        "",
        text,
    )

    text = re.sub(
        r"public static final RecipeSerializer<(\w+)> HOLDER = new RecipeSerializer<>\(CODEC, STREAM_CODEC\);\n        public static final RecipeSerializer<\?> INSTANCE = HOLDER;",
        r"public MapCodec<\1> codec() { return CODEC; }\n        public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, \1> streamCodec() { return STREAM_CODEC; }\n        public static final Serializer INSTANCE = new Serializer();",
        text,
    )
    text = re.sub(
        r"public static class Serializer \{",
        "public static class Serializer implements RecipeSerializer<\1> {" if False else "public static class Serializer implements net.minecraft.world.item.crafting.RecipeSerializer<",
        text,
    )
    # Serializer implements is handled per-file below if the naive replace is messy.
    text = text.replace("Serializer.HOLDER", "Serializer.INSTANCE")

    text = re.sub(
        r"\.build\(net\.minecraft\.resources\.ResourceKey\.create\(Registries\.ENTITY_TYPE,\s*net\.minecraft\.resources\.ResourceLocation\.fromNamespaceAndPath\(([^,]+),\s*([^)]+)\)\)\)",
        r".build(\2)",
        text,
    )

    text = text.replace("Ingredient.of()", "Ingredient.EMPTY")

    return text


def fix_serializer_header(text: str, class_name: str) -> str:
    text = text.replace(
        "public static class Serializer implements net.minecraft.world.item.crafting.RecipeSerializer<",
        f"public static class Serializer implements net.minecraft.world.item.crafting.RecipeSerializer<{class_name}> {{",
    )
    # undo double braces if the original `{` remained
    text = text.replace(
        f"public static class Serializer implements net.minecraft.world.item.crafting.RecipeSerializer<{class_name}> {{ {{",
        f"public static class Serializer implements net.minecraft.world.item.crafting.RecipeSerializer<{class_name}> {{",
    )
    return text


def main() -> None:
    for path in ROOT.rglob("*.java"):
        original = path.read_text(encoding="utf-8")
        text = patch_file(original)
        # Recipe class name from filename
        if path.name.endswith("Recipe.java") and "class Serializer" in text:
            text = fix_serializer_header(text, path.stem)
        if text != original:
            path.write_text(text, encoding="utf-8")
            print("patched", path)


if __name__ == "__main__":
    main()
