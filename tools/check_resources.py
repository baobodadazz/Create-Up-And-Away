#!/usr/bin/env python3
"""Dependency-free JSON, PNG and recipe checks (not a Java compile test)."""
import json, gzip
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ID = "create_up_and_away"
MAIN = ROOT / "src/main/resources"
ASSET = MAIN / "assets" / ID
DATA = MAIN / "data" / ID / "recipe"
def read(p): return json.loads(p.read_text(encoding="utf-8"))
json_files = list(MAIN.rglob("*.json")) + list(MAIN.rglob("*.mcmeta"))
for p in json_files:
    read(p)
assert read(MAIN / "pack.mcmeta")["pack"]["pack_format"] == 34
crush = read(DATA / "crushing/netherite_dust.json")
assert crush["ingredients"][0]["item"] == "minecraft:netherite_ingot"
assert [round(o["chance"], 4) for o in crush["results"]] == [0.02, 0.98]
seq = read(DATA / "sequenced_assembly/levitation_core.json")["sequence"]
assert [s["type"] for s in seq] == [
    "create:filling", "create:filling", "create:pressing",
    "create:pressing", "create:deploying"]
assert all(s["ingredients"][1]["fluid"] == "aeronautics:levitite_blend"
           for s in seq[:2])
assert read(DATA / "torsion_spring.json")["pattern"] == [" C "," C "," C "]
assert read(DATA / "spring_motor.json")["pattern"] == ["CSC","CTC","CBC"]
assert read(DATA / "flight_suit.json")["pattern"] == [
    " ede ", "eecee", "eb#be", "eaeae", "     "]
lang = read(ASSET / "lang/zh_cn.json")
for name in ("netherite_dust","levitation_core","incomplete_core",
             "torsion_spring","hook_boots","flight_suit"):
    assert f"item.{ID}.{name}" in lang
    assert (ASSET / f"textures/item/{name}.png").exists()
for name in ("wire_mesh","spring_motor","flight_dock"):
    assert f"block.{ID}.{name}" in lang
    assert (ASSET / f"models/block/{name}.json").exists()
    assert (ASSET / f"blockstates/{name}.json").exists()
for name in ("hook","flight_suit"):
    assert (ASSET / f"equipment/{name}.json").exists()
    assert (ASSET / f"textures/entity/equipment/humanoid/{name}.png").exists()
for p in (ASSET / "ponder").rglob("*.nbt"):
    blob = gzip.decompress(p.read_bytes())
    assert blob[:1] == b'\x0a'
assert len(list((ASSET / "ponder").rglob("*.nbt"))) == 2
print(f"OK - validated {len(json_files)} JSON/metadata files, assets, "
      f"crafting and assembly recipes, Ponder NBT header.")
