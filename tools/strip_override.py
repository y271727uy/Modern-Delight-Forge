from pathlib import Path
import re

root = Path(__file__).resolve().parents[1] / "src" / "main" / "java"
n = 0
for p in root.rglob("*.java"):
    t = p.read_text(encoding="utf-8")
    o = t
    t = re.sub(r"(?m)^[ \t]*@Override\r?\n", "", t)
    if t != o:
        p.write_text(t, encoding="utf-8")
        n += 1
print("changed", n)
