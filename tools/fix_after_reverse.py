#!/usr/bin/env python3
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src" / "main" / "java"

# BlockEntityType.Builder.of(..., block.get()).build(null)
be = ROOT / "com/y271727uy/moderndelight/block/ModBlockEntities.java"
text = be.read_text(encoding="utf-8")
text = text.replace(".get().build(null)", ".get()")
text = text.replace(".get()));", ".get()).build(null));")
be.write_text(text, encoding="utf-8")
print("fixed ModBlockEntities")

# ModItems Tiers + durability
items = ROOT / "com/y271727uy/moderndelight/item/ModItems.java"
text = items.read_text(encoding="utf-8")
text = text.replace("net.minecraft.world.item.Tier.IRON", "net.minecraft.world.item.Tiers.IRON")
text = text.replace("net.minecraft.world.item.Tier.WOOD", "net.minecraft.world.item.Tiers.WOOD")
text = text.replace("ModToolMaterials.STRING.durability()", "ModToolMaterials.STRING.getUses()")
text = text.replace(".forEach(tooltip)", ".forEach(tooltip::add)")
items.write_text(text, encoding="utf-8")
print("fixed ModItems")

# EventBusSubscriber bus = MOD
bus_files = [
    "com/y271727uy/moderndelight/ModernDelightClient.java",
    "com/y271727uy/moderndelight/ModernDelightDataGenerator.java",
    "com/y271727uy/moderndelight/networking/NetworkHandler.java",
    "com/y271727uy/moderndelight/util/energy/ModCapabilities.java",
]
for rel in bus_files:
    p = ROOT / rel
    t = p.read_text(encoding="utf-8")
    t2 = t.replace(
        '@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, value = Dist.CLIENT)',
        '@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)',
    )
    t2 = t2.replace(
        '@EventBusSubscriber(modid = ModernDelightMain.MOD_ID)',
        '@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = EventBusSubscriber.Bus.MOD)',
    )
    if t2 != t:
        p.write_text(t2, encoding="utf-8")
        print("bus", rel)

# MapCodec import for recipe serializers
for p in (ROOT / "com/y271727uy/moderndelight/recipe/custom").glob("*.java"):
    t = p.read_text(encoding="utf-8")
    if "MapCodec<" in t and "import com.mojang.serialization.MapCodec;" not in t:
        t = t.replace(
            "import net.minecraft.world.item.crafting.*;",
            "import com.mojang.serialization.MapCodec;\nimport net.minecraft.world.item.crafting.*;",
        )
        if "import com.mojang.serialization.MapCodec;" not in t:
            t = t.replace(
                "package com.y271727uy.moderndelight.recipe.custom;\n",
                "package com.y271727uy.moderndelight.recipe.custom;\n\nimport com.mojang.serialization.MapCodec;\n",
            )
        p.write_text(t, encoding="utf-8")
        print("mapcodec", p.name)

# forEach(tooltip) globally
for p in ROOT.rglob("*.java"):
    t = p.read_text(encoding="utf-8")
    t2 = t.replace(".forEach(tooltip)", ".forEach(tooltip::add)")
    if t2 != t:
        p.write_text(t2, encoding="utf-8")
        print("foreach", p.name)

print("done")
