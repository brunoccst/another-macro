"""AGENTS.md 6.11a: a macro made of several parts has `from` and `to` options inside the same macro."""
from pathlib import Path

import yaml

from another_macro import macro_pack

ROOT = Path(__file__).resolve().parents[1]
# macros made of several parts that are not dungeons
MULTI_PART = ["macros/daily/cat-scratchbook.yaml", "macros/items/list-items.yaml",
              "macros/other/calibrate-walk.yaml"]


def params(path):
    return (yaml.safe_load(path.read_text(encoding="utf-8")) or {}).get("params") or {}


def test_every_dungeon_macro_has_from_and_to():
    for name, macro in macro_pack.dungeon_macros().items():
        got = macro.get("params") or {}
        assert "from" in got and "to" in got, f"{name}: a dungeon macro needs `from` and `to` (AGENTS.md 6.11a)"


def test_other_multi_part_macros_have_from_and_to():
    for rel in MULTI_PART:
        got = params(ROOT / rel)
        assert "from" in got and "to" in got, f"{rel}: needs `from` and `to` (AGENTS.md 6.11a)"


def test_phantom_bonus_worlds_are_callable_parts():
    kt = (ROOT / "android/app/src/main/java/anothermacro/logic/PhantomCrystal.kt").read_text(encoding="utf-8")
    assert "partRoutes(r.routes)" in kt, "bonus worlds must be in the part list"
