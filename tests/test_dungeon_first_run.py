"""Faults a dungeon's first run would only show after the key is spent: every dungeon macro held against its page."""
import re
from pathlib import Path

import pytest
import yaml

ROOT = Path(__file__).resolve().parents[1]
PAGES = ROOT / "docs/knowledge-base/dungeons"

# (macro, map): the page's maps table and its icon table disagree; a run has to count them
CHESTS_DISPUTED = {("temporal-surveillance-ship-kairos-ruins-of-glory", "Ruins of Glory - Unflinching Underground")}


def macros():
    out = {}
    for f in sorted((ROOT / "macros/dungeon").glob("*.yaml")):
        macro = yaml.safe_load(f.read_text(encoding="utf-8"))
        if "dungeon" in macro:
            out[f.stem] = macro
    return out


MACROS = macros()


def page(name):
    return (PAGES / f"{name}.md").read_text(encoding="utf-8")


def fact(name, key):
    """A row of the page's Overview table."""
    m = re.search(rf"^\| {key} \| (.*?) \|$", page(name), re.MULTILINE)
    return m.group(1) if m else ""


def norm(text):
    return re.sub(r"[^a-z0-9]+", " ", re.sub(r"\(boss\)", "", text.lower())).strip()


def all_maps(dungeon):
    """The dungeon's maps with those of its areas and routes."""
    extra = [a for group in ("areas", "routes") for a in (dungeon.get(group) or {}).values()]
    return list(dungeon["maps"]) + [m for a in extra for m in a.get("maps", [])]


@pytest.mark.parametrize("name", MACROS)
def test_a_run_takes_the_keys_the_page_says(name):
    m = re.match(r"(\d+)\b.*\bkeys?\b", fact(name, "Entry cost"), re.IGNORECASE)
    assert MACROS[name]["dungeon"].get("key_cost", 1) == (int(m.group(1)) if m else 1), fact(name, "Entry cost")


@pytest.mark.parametrize("name", MACROS)
def test_key_options_match_the_pages_difficulties(name):
    level, params = fact(name, "Recommended level"), MACROS[name]["params"]
    very_hard = "very hard" in level.lower().replace("no very hard", "")
    hard = bool(re.match(r"(Hard )?\d", level))
    assert very_hard == ("red_key" in params or "very_hard" in params), level
    assert hard == ("green_key" in params and "Very Hard only" not in level) or "very_hard" in params, level


@pytest.mark.parametrize("name", MACROS)
def test_required_characters_are_stored(name):
    """The run names the missing one before any key: a page that asks for characters has them in `requires`."""
    listed, stored = fact(name, "Required character"), MACROS[name]["dungeon"].get("requires", [])
    if listed.startswith(("-", "none", "different")) or not listed:
        return
    assert stored, listed
    assert not [c for c in stored if c not in listed], listed


@pytest.mark.parametrize("name", MACROS)
def test_every_chest_of_the_page_is_stored_or_searched(name):
    table = re.search(r"^### Maps\n(.*?)(?=^##)", page(name), re.MULTILINE | re.DOTALL)
    rows = [[c.strip() for c in line.split("|")[1:-1]] for line in table.group(1).splitlines() if line.startswith("|")][2:]
    counts = {norm(r[1]): int(r[3].split()[0]) for r in rows if r[3][:1].isdigit() and norm(r[1])}
    for m in all_maps(MACROS[name]["dungeon"]):
        want = next((counts[n] for n in map(norm, m["names"]) if n in counts), None)
        # a boss room's chest is taken after the fight, and a map walked by its own tour stores its spots there
        counted_only = m.get("chests_count") and not m.get("chests") and not m.get("chests_unknown")
        if want is None or m.get("boss") or counted_only or m.get("chest_tour") or (name, m["names"][0]) in CHESTS_DISPUTED:
            continue
        if m.get("chests_unknown"):
            assert m.get("chests_count") == want and m.get("segs") and m.get("unchecked"), (m["names"][0], "can't be searched")
        else:
            assert len(m.get("chests", [])) == want, (m["names"][0], want)
