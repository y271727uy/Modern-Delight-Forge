#!/usr/bin/env python3
from pathlib import Path
import re

ROOT = Path("src/main/java")

def extract_method(text, start):
    i = text.find("{", start)
    if i < 0:
        return None, None
    depth = 0
    for j in range(i, len(text)):
        if text[j] == "{":
            depth += 1
        elif text[j] == "}":
            depth -= 1
            if depth == 0:
                return text[start:j + 1], j + 1
    return None, None


def fix_use_methods(text):
    out = []
    i = 0
    sig = re.compile(r"public InteractionResult use\(Level (\w+), Player (\w+), InteractionHand (\w+)\) \{")
    changed = False
    while True:
        m = sig.search(text, i)
        if not m:
            out.append(text[i:])
            break
        out.append(text[i:m.start()])
        method, end = extract_method(text, m.start())
        if method is None:
            out.append(text[m.start():])
            break
        player = m.group(2)
        hand = m.group(3)
        method = method.replace(
            "public InteractionResult use(",
            "public InteractionResultHolder<ItemStack> use(",
        )
        method = re.sub(
            r"return InteractionResult\.(SUCCESS|PASS|FAIL|CONSUME);",
            rf"return new InteractionResultHolder<>(InteractionResult.\1, {player}.getItemInHand({hand}));",
            method,
        )
        if "import net.minecraft.world.InteractionResultHolder;" not in text and "InteractionResultHolder" in method:
            changed = True
        out.append(method)
        i = end
        changed = True
    new = "".join(out)
    if changed and "InteractionResultHolder" in new and "import net.minecraft.world.InteractionResultHolder;" not in new:
        new = new.replace(
            "import net.minecraft.world.InteractionResult;\n",
            "import net.minecraft.world.InteractionResult;\nimport net.minecraft.world.InteractionResultHolder;\n",
        )
    return new


def add_render_bg(text):
    if "renderBg(" in text:
        return text
    if "extends AbstractContainerScreen" not in text:
        return text
    stub = (
        "    protected void renderBg(net.minecraft.client.gui.GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {\n"
        "    }\n"
    )
    # insert after class opening constructor/init if possible
    m = re.search(r"protected void init\(\) \{\n(?:.*?\n)*?\s*\}\n", text)
    if m:
        return text[: m.end()] + stub + text[m.end() :]
    m = re.search(r"public class \w+ extends AbstractContainerScreen[^\{]+\{", text)
    if m:
        return text[: m.end()] + "\n" + stub + text[m.end() :]
    return text


def fix_hurt_enemy(text):
    sig = re.compile(r"public void hurtEnemy\(ItemStack (\w+), LivingEntity (\w+), LivingEntity (\w+)\) \{")
    out = []
    i = 0
    while True:
        m = sig.search(text, i)
        if not m:
            out.append(text[i:])
            break
        out.append(text[i:m.start()])
        method, end = extract_method(text, m.start())
        if method is None:
            out.append(text[m.start():])
            break
        method = method.replace("public void hurtEnemy(", "public boolean hurtEnemy(", 1)
        if not re.search(r"\n\s*return ", method):
            method = method[:-1] + "        return true;\n    }"
        out.append(method)
        i = end
    return "".join(out)


n = 0
for path in ROOT.rglob("*.java"):
    t = path.read_text(encoding="utf-8")
    o = t
    t = fix_use_methods(t)
    t = fix_hurt_enemy(t)
    t = add_render_bg(t)
    t = t.replace(
        "addCooldown(new net.minecraft.world.item.ItemStack(this),",
        "addCooldown(this,",
    )
    t = t.replace(
        "assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(input))",
        "assemble(new net.minecraft.world.item.crafting.SingleRecipeInput(input), level.registryAccess())",
    )
    if t != o:
        path.write_text(t, encoding="utf-8")
        n += 1
        print("patched", path.name)
print("files", n)
