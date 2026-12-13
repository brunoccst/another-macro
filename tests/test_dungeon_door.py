"""The stored door list (templates/another_dungeon/known_doors.yaml) covers every dungeon macro."""
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parent.parent
DOORS = ROOT / "src/another_macro/scenarios/another_dungeon/templates/known_doors.yaml"


def doors():
    return yaml.safe_load(DOORS.read_text(encoding="utf-8"))


def test_every_dungeon_macro_has_a_door_entry():
    stored = doors()
    for f in sorted((ROOT / "macros/dungeon").glob("*.yaml")):
        block = (yaml.safe_load(f.read_text(encoding="utf-8")) or {}).get("dungeon")
        if not block:
            continue
        entry = stored.get(block["name"])
        assert entry, f"{f.name}: no entry for {block['name']} in known_doors.yaml"
        # the macro's own block is the fallback for an unlisted dungeon: it must not drift from the list
        for k in ("era", "area", "label"):
            assert entry.get(k) == block.get(k), f"{f.name}: {k} differs from known_doors.yaml"


def test_phantom_crystal_has_a_door_entry():
    e = doors()["Phantom Crystal Dimension"]
    assert e["era"] == "???" and e["continent"] == "Illusion World"


def test_every_entry_has_an_era_tab():
    for name, e in doors().items():
        assert e.get("era") in {"Antiquity", "Present", "Future", "???"}, name


def test_dungeon_door_loads_the_door_templates():
    # the door's "!" (field_interact_bubble) is in the another_dungeon folder: without it the macro crashed on the phone
    spec = yaml.safe_load((ROOT / "macros/basic/dungeon-door.yaml").read_text(encoding="utf-8"))
    assert "another_dungeon" in spec["templates"]
