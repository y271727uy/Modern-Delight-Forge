from pathlib import Path
import re

root = Path(__file__).resolve().parents[1] / "src" / "main" / "java"

def patch(t: str) -> str:
    t = t.replace("public boolean hurtEnemy(", "public void hurtEnemy(")
    t = re.sub(r"\n(\s+)return super\.hurtEnemy\([^;]+;\n", "\n\\1super.hurtEnemy(stack, target, attacker);\n", t)
    t = re.sub(
        r"(public void hurtEnemy\([\s\S]*?)(\n\s+)return true;\n(\s+\})",
        r"\1\n\3}",
        t,
    )
    t = t.replace(
        "public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingUseTicks)",
        "public boolean releaseUsing(ItemStack stack, Level level, LivingEntity user, int remainingUseTicks)",
    )
    t = t.replace(".addCooldown(this,", ".addCooldown(new net.minecraft.world.item.ItemStack(this),")
    t = t.replace(
        "super(ModEntities.BUTTER.get(), entity, level);",
        "super(ModEntities.BUTTER.get(), entity, level, net.minecraft.world.item.ItemStack.EMPTY);",
    )
    t = t.replace(
        "super(ModEntities.BUTTER.get(), x, y, z, level);",
        "super(ModEntities.BUTTER.get(), x, y, z, level, net.minecraft.world.item.ItemStack.EMPTY);",
    )
    t = t.replace(
        "super(ModEntities.CHERRY_BOMB.get(), entity, level);",
        "super(ModEntities.CHERRY_BOMB.get(), entity, level, net.minecraft.world.item.ItemStack.EMPTY);",
    )
    t = t.replace(
        "super(ModEntities.CHERRY_BOMB.get(), x, y, z, level);",
        "super(ModEntities.CHERRY_BOMB.get(), x, y, z, level, net.minecraft.world.item.ItemStack.EMPTY);",
    )
    t = t.replace(
        "return Serializer.HOLDER;",
        "return (RecipeSerializer<? extends Recipe<net.minecraft.world.item.crafting.RecipeInput>>) (RecipeSerializer<?>) Serializer.HOLDER;",
    )
    return t


n = 0
for p in root.rglob("*.java"):
    o = p.read_text(encoding="utf-8")
    t = patch(o)
    if t != o:
        p.write_text(t, encoding="utf-8")
        n += 1
        print(p.name)
print("changed", n)
