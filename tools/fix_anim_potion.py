from pathlib import Path

root = Path(__file__).resolve().parents[1] / "src" / "main" / "java"
n = 0
for p in root.rglob("*.java"):
    t = p.read_text(encoding="utf-8")
    o = t
    t = t.replace("new AnimationController<>(this, ", 'new AnimationController<>("main", ')
    t = t.replace("new Potion(\n", 'new Potion("moderndelight",\n')
    t = t.replace("new Potion(new MobEffectInstance", 'new Potion("moderndelight", new MobEffectInstance')
    if t != o:
        p.write_text(t, encoding="utf-8")
        n += 1
        print(p.name)
print("changed", n)
