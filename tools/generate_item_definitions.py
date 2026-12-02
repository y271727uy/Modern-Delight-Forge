"""Generate 26.1 item model definitions under assets/moderndelight/items/."""

from __future__ import annotations

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / "src" / "main" / "java" / "com" / "y271727uy" / "moderndelight"
OUT = ROOT / "src" / "main" / "generated" / "assets" / "moderndelight" / "items"
MODEL_DIRS = [
    ROOT / "src" / "main" / "resources" / "assets" / "moderndelight" / "models" / "item",
    ROOT / "src" / "main" / "generated" / "assets" / "moderndelight" / "models" / "item",
]
BLOCK_MODEL_DIRS = [
    ROOT / "src" / "main" / "resources" / "assets" / "moderndelight" / "models" / "block",
    ROOT / "src" / "main" / "generated" / "assets" / "moderndelight" / "models" / "block",
]


def collect_item_ids() -> list[str]:
    ids: set[str] = set()
    items_java = (JAVA / "item" / "ModItems.java").read_text(encoding="utf-8")
    blocks_java = (JAVA / "block" / "ModBlocks.java").read_text(encoding="utf-8")
    ids.update(re.findall(r'registerItem\("([^"]+)"', items_java))
    ids.update(re.findall(r'registerBlock\("([^"]+)"', blocks_java))
    ids.update(re.findall(r'registerExtraItem\("([^"]+)"', blocks_java))
    ids.update(re.findall(r'clayPotFood\("([^"]+)"', blocks_java))
    return sorted(ids)


def load_json(path: Path) -> dict | None:
    if not path.exists():
        return None
    return json.loads(path.read_text(encoding="utf-8"))


def find_model(name: str) -> tuple[dict | None, str]:
    for directory in MODEL_DIRS:
        data = load_json(directory / f"{name}.json")
        if data is not None:
            return data, f"moderndelight:item/{name}"
    for directory in BLOCK_MODEL_DIRS:
        data = load_json(directory / f"{name}.json")
        if data is not None:
            return data, f"moderndelight:block/{name}"
    return None, f"moderndelight:item/{name}"


def model_ref(model_id: str) -> dict:
    return {"type": "minecraft:model", "model": model_id}


GEO_ITEMS = {
    "british_breakfast",
    "electric_whisk",
    "ice_cream_maker",
    "industrial_fermenter",
    "juice_extractor",
    "sterling_engine",
    "trawler",
}

# Items drawn by a BEWLR on 1.20 that are not GeckoLib: hand-written 26.1 definitions.
HANDWRITTEN = {
    # holder_base, the held item (moderndelight:holder_contents, see HolderContentsItemModel), then holder_up;
    # the offsets are those of the 1.20 ModernDelightItemRenderer
    "holder": {
        "model": {
            "type": "minecraft:composite",
            "models": [
                model_ref("moderndelight:item/holder_base"),
                {
                    "type": "moderndelight:holder_contents",
                    "transforms_from": "moderndelight:item/holder_base",
                    "transformation": {
                        "translation": [-0.2, 0.2, 0.015],
                        "left_rotation": [0, 0, 0, 1],
                        "scale": [0.75, 0.75, 0.75],
                        "right_rotation": [0, 0, 0, 1],
                    },
                },
                {
                    "type": "minecraft:model",
                    "model": "moderndelight:item/holder_up",
                    "transformation": {
                        "translation": [0, 0, 0.03],
                        "left_rotation": [0, 0, 0, 1],
                        "scale": [1, 1, 1],
                        "right_rotation": [0, 0, 0, 1],
                    },
                },
            ],
        }
    },
}

# Item model predicates (1.20 overrides) registered as range_dispatch properties in ModernDelightClient.
CUSTOM_PROPERTIES = {"moderndelight:tank_state", "moderndelight:pot_state", "moderndelight:noodle_type"}


def definition_for(name: str) -> dict:
    if name in HANDWRITTEN:
        return HANDWRITTEN[name]
    model_json, model_id = find_model(name)
    parent = str((model_json or {}).get("parent") or "")
    if name in GEO_ITEMS or "builtin/entity" in parent:
        return {
            "model": {
                "type": "minecraft:special",
                "base": model_id,
                "model": {"type": "geckolib:geckolib"},
            }
        }

    overrides = list((model_json or {}).get("overrides") or [])
    keys = {k for o in overrides for k in (o.get("predicate") or {})}
    if len(keys) == 1 and next(iter(keys)) in CUSTOM_PROPERTIES:
        prop = next(iter(keys))
        return {
            "model": {
                "type": "minecraft:range_dispatch",
                "property": prop,
                "fallback": model_ref(model_id),
                "entries": [
                    {"threshold": float(o["predicate"][prop]), "model": model_ref(o["model"])}
                    for o in sorted(overrides, key=lambda o: o["predicate"][prop])
                ],
            }
        }
    damage_entries: list[tuple[float, str]] = []
    damage_only = bool(overrides)
    for override in overrides:
        predicate = override.get("predicate") or {}
        if set(predicate.keys()) == {"damage"}:
            damage_entries.append((float(predicate["damage"]), override["model"]))
        else:
            damage_only = False
            break
    if damage_only and damage_entries:
        return {
            "model": {
                "type": "minecraft:range_dispatch",
                "property": "minecraft:damage",
                "normalize": True,
                "fallback": model_ref(model_id),
                "entries": [
                    {"threshold": threshold, "model": model_ref(model)}
                    for threshold, model in damage_entries
                ],
            }
        }
    return {"model": model_ref(model_id)}


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    ids = collect_item_ids()
    missing_baked = []
    for item_id in ids:
        model_json, model_id = find_model(item_id)
        if model_json is None:
            missing_baked.append(item_id)
        payload = definition_for(item_id)
        (OUT / f"{item_id}.json").write_text(
            json.dumps(payload, indent=2, ensure_ascii=False) + "\n",
            encoding="utf-8",
        )
    print(f"wrote {len(ids)} item definitions to {OUT}")
    if missing_baked:
        print(f"no baked model json for {len(missing_baked)} items:")
        for name in missing_baked:
            print(f"  {name}")


if __name__ == "__main__":
    main()
