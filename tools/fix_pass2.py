#!/usr/bin/env python3
from pathlib import Path
import re

ROOT = Path("src/main/java")

UPDATE_SHAPE_SIG = re.compile(
    r"protected BlockState updateShape\(BlockState (\w+), "
    r"net\.minecraft\.world\.level\.LevelReader (\w+), "
    r"net\.minecraft\.world\.level\.ScheduledTickAccess \w+, "
    r"BlockPos (\w+), Direction (\w+), BlockPos (\w+), BlockState (\w+), "
    r"net\.minecraft\.util\.RandomSource \w+\)"
)

UPDATE_SHAPE_SUPER = re.compile(
    r"super\.updateShape\((\w+),\s*(\w+),\s*\w+,\s*(\w+),\s*(\w+),\s*(\w+),\s*(\w+),\s*\w+\)"
)

MOUSE = re.compile(
    r"\n\s*public boolean mouseClicked\(net\.minecraft\.client\.input\.MouseButtonEvent event, boolean doubleClick\) \{\n"
    r"\s*return super\.mouseClicked\(event, doubleClick\);\n"
    r"\s*\}\n"
)

nfiles = 0
for path in ROOT.rglob("*.java"):
    t = path.read_text(encoding="utf-8")
    o = t

    t = t.replace("import net.minecraft.world.level.ScheduledTickAccess;\n", "")
    t = t.replace("net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile",
                  "net.minecraft.world.entity.projectile.ThrowableItemProjectile")
    t = t.replace("net.minecraft.world.level.gamerules.GameRules", "net.minecraft.world.level.GameRules")
    t = t.replace("copyTagWithoutId()", "copyTag()")
    t = t.replace("BuiltInRegistries.ITEM.getValue(", "BuiltInRegistries.ITEM.get(")
    t = t.replace("BuiltInRegistries.FLUID.getValue(", "BuiltInRegistries.FLUID.get(")
    t = t.replace("BuiltInRegistries.BLOCK.getValue(", "BuiltInRegistries.BLOCK.get(")
    t = t.replace("Capabilities.Energy.ITEM", "Capabilities.EnergyStorage.ITEM")
    t = t.replace("Capabilities.Energy.BLOCK", "Capabilities.EnergyStorage.BLOCK")
    t = t.replace("Capabilities.Item.BLOCK", "Capabilities.ItemHandler.BLOCK")
    t = t.replace("Capabilities.Item.ITEM", "Capabilities.ItemHandler.ITEM")
    t = t.replace("Capabilities.Fluid.BLOCK", "Capabilities.FluidHandler.BLOCK")
    t = t.replace("ItemTags.WOODEN_TOOL_MATERIALS", "ItemTags.PLANKS")
    t = t.replace("getBurnTime(null, null)", "getBurnTime(null)")
    t = t.replace(".noCollision()", ".noCollission()")
    t = t.replace("SoundEvents.ITEM_BREAK.value()", "SoundEvents.ITEM_BREAK")
    t = t.replace("SoundEvents.GENERIC_EAT.value()", "SoundEvents.GENERIC_EAT")
    t = t.replace("MobEffects.MINING_FATIGUE", "MobEffects.DIG_SLOWDOWN")
    t = t.replace("MobEffects.NAUSEA", "MobEffects.CONFUSION")
    t = t.replace("MobEffects.RESISTANCE", "MobEffects.DAMAGE_RESISTANCE")
    t = t.replace("MobEffects.SPEED", "MobEffects.MOVEMENT_SPEED")
    t = t.replace("MobEffects.STRENGTH", "MobEffects.DAMAGE_BOOST")
    t = t.replace("MobEffects.HASTE", "MobEffects.DIG_SPEED")
    t = t.replace("MobEffects.JUMP_BOOST", "MobEffects.JUMP")
    t = t.replace("new AnimationController<>(\"main\"", "new AnimationController<>(this, \"main\"")
    t = t.replace("new AnimationController<>(\"Activation\"", "new AnimationController<>(this, \"Activation\"")
    t = t.replace(".getIntArray(\"", "PLACEHOLDER_GETINTARRAY(\"")
    # restore after orElse strip
    t = re.sub(r'PLACEHOLDER_GETINTARRAY\((\"[^\"]+\")\)\.orElse\([^)]+\)', r'getIntArray(\1)', t)
    t = t.replace("PLACEHOLDER_GETINTARRAY(", "getIntArray(")

    t = UPDATE_SHAPE_SIG.sub(
        r"protected BlockState updateShape(BlockState \1, Direction \4, BlockState \6, "
        r"net.minecraft.world.level.LevelAccessor \2, BlockPos \3, BlockPos \5)",
        t,
    )
    t = UPDATE_SHAPE_SUPER.sub(
        r"super.updateShape(\1, \4, \6, \2, \3, \5)",
        t,
    )

    t = MOUSE.sub("\n", t)

    if t != o:
        path.write_text(t, encoding="utf-8")
        nfiles += 1
        print("patched", path.relative_to(ROOT))

print("files", nfiles)
