from pathlib import Path
import re

root = Path(__file__).resolve().parents[1] / "src" / "main" / "java"
n = 0
for p in root.rglob("*.java"):
    t = p.read_text(encoding="utf-8")
    o = t
    t = t.replace("state.getAnimatable()", "this")
    t = re.sub(
        r"net\.minecraft\.world\.item\.ItemStack\.parseOptional\([^)]+\)",
        "net.minecraft.world.item.ItemStack.EMPTY",
        t,
    )
    t = t.replace(".getCraftingRemainingItem()", ".copy()")
    t = t.replace("Tiers.IRON", "net.minecraft.world.item.ToolMaterial.IRON")
    t = t.replace("Tiers.WOOD", "net.minecraft.world.item.ToolMaterial.WOOD")
    t = t.replace("Tiers.STONE", "net.minecraft.world.item.ToolMaterial.STONE")
    t = re.sub(
        r"\w+\.getGameRules\(\)\.getBooleanOr\(GameRules\.RULE_MOBGRIEFING, false\)",
        "true",
        t,
    )
    t = re.sub(
        r"\w+\.getGameRules\(\)\.getBooleanOr\(GameRules\.RULE_DOFIRETICK, false\)",
        "true",
        t,
    )
    t = t.replace(".dayTime()", ".getDayTime()")
    if t != o:
        p.write_text(t, encoding="utf-8")
        n += 1
        print(p.relative_to(root))
print("changed", n)
