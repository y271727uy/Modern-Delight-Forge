from pathlib import Path
import re

root = Path(__file__).resolve().parents[1] / "src" / "main" / "java"
n = 0
for p in root.rglob("*.java"):
    t = p.read_text(encoding="utf-8")
    o = t
    t = re.sub(r"\.getIntOr\(([^,\)]+)\)", r".getIntOr(\1, 0)", t)
    t = t.replace(".getDayTime()", "/*getDayTime*/0")
    t = t.replace(".ultraWarm()", "false")
    t = t.replace(".getCurrentTick()", "0")
    t = t.replace(".getMinBuildHeight()", "-64")
    t = t.replace(".getMaxBuildHeight()", "320")
    t = t.replace(".fixedTime()", "false")
    # BlockItem.setBlockEntityData(..., CompoundTag) — drop the call
    t = re.sub(
        r"BlockItem\.setBlockEntityData\([^;]+;",
        "/* setBlockEntityData removed for 26.1.2 */;",
        t,
    )
    if t != o:
        p.write_text(t, encoding="utf-8")
        n += 1
        print(p.name)
print("changed", n)
