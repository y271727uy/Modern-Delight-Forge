#!/usr/bin/env python3
from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"
CODEC_SNIPPET = '''
    @Override
    protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
        return com.mojang.serialization.MapCodec.unit(this);
    }
'''

USE_RE = re.compile(
    r'(public|protected) InteractionResult use\((BlockState \w+), (Level \w+), (BlockPos \w+), (Player \w+), InteractionHand \w+, (BlockHitResult \w+)\)'
)

APPEND_ITEM = re.compile(
    r'appendHoverText\(ItemStack (\w+),\s*(?:@Nullable\s+)?(?:Level|net\.minecraft\.world\.level\.Level) (\w+),\s*List<Component> (\w+),\s*(?:net\.minecraft\.world\.item\.)?TooltipFlag (\w+)\)'
)
APPEND_BLOCK = re.compile(
    r'appendHoverText\(ItemStack (\w+),\s*(?:@Nullable\s+)?(?:BlockGetter|net\.minecraft\.world\.level\.BlockGetter) (\w+),\s*List<Component> (\w+),\s*(?:net\.minecraft\.world\.item\.)?TooltipFlag (\w+)\)'
)


def insert_codec(text: str) -> str:
    if 'extends BaseEntityBlock' not in text:
        return text
    if 'protected com.mojang.serialization.MapCodec' in text or 'protected MapCodec<? extends BaseEntityBlock> codec(' in text:
        return text
    return re.sub(
        r'(public (?:abstract )?class \w+ extends BaseEntityBlock[^{]*\{)',
        r'\1' + CODEC_SNIPPET,
        text,
        count=1,
    )


def transform(text: str) -> str:
    text = insert_codec(text)
    text = USE_RE.sub(
        r'protected InteractionResult useWithoutItem(\2, \3, \4, \5, \6)',
        text,
    )
    text = APPEND_ITEM.sub(
        r'appendHoverText(ItemStack \1, Item.TooltipContext \2, List<Component> \3, TooltipFlag \4)',
        text,
    )
    text = APPEND_BLOCK.sub(
        r'appendHoverText(ItemStack \1, Item.TooltipContext \2, List<Component> \3, TooltipFlag \4)',
        text,
    )
    text = text.replace(
        'net.neoforged.neoforge.common.CommonHooks.getBurnTime(originalStack, null)',
        'originalStack.getBurnTime(null)',
    )
    text = text.replace(
        'ContainerHelper.saveAllItems(nbt, inventory)',
        'ContainerHelper.saveAllItems(nbt, inventory, registries)',
    )
    text = text.replace(
        'ContainerHelper.loadAllItems(nbt, inventory)',
        'ContainerHelper.loadAllItems(nbt, inventory, registries)',
    )
    text = text.replace('BuiltInRegistries.ITEM.getValue(', 'BuiltInRegistries.ITEM.get(')
    text = text.replace('BlockItem.getBlockEntityData(stack)', 'stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA)')
    text = text.replace('.isEdible()', '.has(net.minecraft.core.component.DataComponents.FOOD)')
    text = text.replace('.getNutrition()', '.nutrition()')
    text = text.replace('.getSaturationModifier()', '.saturation()')
    text = text.replace(
        'item.getFoodProperties()',
        'stack.get(net.minecraft.core.component.DataComponents.FOOD)',
    )
    return text


def patch_recipes(text: str, class_name: str) -> str:
    if class_name == 'InstantNoodlesRecipe':
        return text
    if 'implements Recipe<' not in text:
        return text
    if f'public {class_name}(NonNullList<Ingredient> ingredients, ItemStack itemStack)' in text:
        return text
    ctor = re.search(
        rf'public {class_name}\(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack itemStack\)\s*\{{',
        text,
    )
    if ctor:
        insert = (
            f'    public ItemStack getOutput() {{ return output; }}\n\n'
            f'    public {class_name}(NonNullList<Ingredient> ingredients, ItemStack itemStack){{\n'
            f'        this(net.minecraft.resources.ResourceLocation.parse("moderndelight:generated"), ingredients, itemStack);\n'
            f'    }}\n\n    '
        )
        text = text[:ctor.start()] + insert + text[ctor.start():]
    text = text.replace('inventory.getContainerSize()', 'inventory.size()')
    text = re.sub(r'\n\s*@Override\s*public ResourceLocation getId\(\) \{\s*return id;\s*\}', '\n', text)
    serializer = f'''    public static class Serializer implements RecipeSerializer<{class_name}> {{
        public static final Serializer INSTANCE = new Serializer();
        public static final String ID = "{class_name}";
        public static final com.mojang.serialization.MapCodec<{class_name}> CODEC = com.y271727uy.moderndelight.recipe.RecipeCodecs.ingredientsAndOutput(
                {class_name}::getIngredients, {class_name}::getOutput, {class_name}::new);
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, {class_name}> STREAM_CODEC =
                com.y271727uy.moderndelight.recipe.RecipeCodecs.stream(
                        {class_name}::getIngredients, {class_name}::getOutput, {class_name}::new);

        @Override
        public com.mojang.serialization.MapCodec<{class_name}> codec() {{
            return CODEC;
        }}

        @Override
        public net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, {class_name}> streamCodec() {{
            return STREAM_CODEC;
        }}
    }}
'''
    text = re.sub(
        r'    public static class Serializer implements RecipeSerializer<\w+> \{.*?\n    \}\n\}',
        serializer + '}\n',
        text,
        count=1,
        flags=re.S,
    )
    return text


def patch_recipe_lookups(text: str) -> str:
    if 'ContainerRecipeInput' in text and 'RecipeHolder::value' in text:
        return text
    text = re.sub(
        r'\.getRecipeFor\(([^,]+),\s*new net\.minecraft\.world\.SimpleContainer\(([^)]+)\),\s*([^)]+)\)',
        r'.getRecipeFor(\1, new net.minecraft.world.item.crafting.SingleRecipeInput(\2), \3).map(net.minecraft.world.item.crafting.RecipeHolder::value)',
        text,
    )
    text = re.sub(
        r'\.getRecipeFor\(([^,]+),\s*\(Container\)\s*([^,]+),\s*([^)]+)\)',
        r'.getRecipeFor(\1, new com.y271727uy.moderndelight.recipe.ContainerRecipeInput(\2), \3).map(net.minecraft.world.item.crafting.RecipeHolder::value)',
        text,
    )
    text = re.sub(
        r'\.getRecipeFor\(([^,]+),\s*(?!new )([^,]+),\s*([^)]+)\)',
        r'.getRecipeFor(\1, new com.y271727uy.moderndelight.recipe.ContainerRecipeInput(\2), \3).map(net.minecraft.world.item.crafting.RecipeHolder::value)',
        text,
    )
    if 'RecipeHolder::value).toList()' not in text:
        text = re.sub(
            r'\.getAllRecipesFor\(([^)]+)\)',
            r'.getAllRecipesFor(\1).stream().map(net.minecraft.world.item.crafting.RecipeHolder::value).toList()',
            text,
        )
    return text


def main() -> None:
    n = 0
    recipe_dir = ROOT / 'com/y271727uy/moderndelight/recipe/custom'
    skip = {'RecipeCodecs.java', 'ContainerRecipeInput.java'}
    for path in ROOT.rglob('*.java'):
        if path.name in skip:
            continue
        original = path.read_text(encoding='utf-8')
        updated = transform(original)
        if path.parent == recipe_dir:
            updated = patch_recipes(updated, path.stem)
        updated = patch_recipe_lookups(updated)
        if updated != original:
            path.write_text(updated, encoding='utf-8')
            n += 1
            print('updated', path.relative_to(ROOT))
    print('changed', n)


if __name__ == '__main__':
    main()
