"""The Phantom Crystal Dimension's fixed world routes (`worlds:` in its macro, docs/dungeon-data.md)."""
import re
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[1]
MACRO = ROOT / "macros/dungeon/phantom-crystal.yaml"

HOLD = re.compile(r"^[LR] \d+$")
SPOT = re.compile(r"^(chest|cat|portal|stairs)( 0?\.\d+ 0?\.\d+)?$")
WAIT = re.compile(r"^wait \d+(\.\d+)?$")
WALL = re.compile(r"^wall [LR]$")
WORDS = {"U", "D", "sensationalist", "moves_on"}


def worlds():
    return yaml.safe_load(MACRO.read_text(encoding="utf-8")).get("worlds")


def test_worlds_is_a_list_of_titled_routes():
    w = worlds()
    assert isinstance(w, list)
    titles = [e["title"] for e in w]
    assert all(isinstance(t, str) and t.strip() for t in titles)
    assert len(set(t.lower() for t in titles)) == len(titles), "two routes for one title"


def test_route_steps_are_known():
    for e in worlds():
        assert isinstance(e.get("route"), list) and e["route"], e["title"]
        for s in e["route"]:
            s = str(s).strip()
            assert HOLD.match(s) or SPOT.match(s) or WAIT.match(s) or WALL.match(s) or s in WORDS, f"{e['title']}: unknown step '{s}'"


def test_app_knows_every_step_word():
    kt = (ROOT / "android/app/src/main/java/anothermacro/logic/PhantomCrystal.kt").read_text(encoding="utf-8")
    words = re.search(r"STEP_WORDS = setOf\(([^)]*)\)", kt).group(1)
    for w in ["l", "r", "u", "d", "wait", "chest", "cat", "portal", "stairs", "sensationalist", "moves_on", "wall"]:
        assert f'"{w}"' in words


def test_world_places_are_whole_numbers_and_unique():
    places = [e["world"] for e in worlds() if "world" in e]
    assert all(isinstance(p, int) and p >= 1 for p in places)
    assert len(set(places)) == len(places), "two routes for one place in the run"


def test_bonus_worlds_are_known_by_a_banner_or_a_cut_title_and_have_no_place():
    for e in worlds():
        if e.get("bonus"):
            assert e.get("arrival") or e.get("cut_title"), e["title"]
            assert all(isinstance(a, str) and a.strip() for a in e.get("arrival", [])), e["title"]
            assert "world" not in e, f"{e['title']}: a bonus world has no place in the run"
        else:
            assert "arrival" not in e and "cut_title" not in e, f"{e['title']}: only a bonus world is picked this way"


def test_world_two_takes_three_chests_and_its_cat_before_the_portal():
    two = next(e for e in worlds() if e["title"] == "World II")["route"]
    assert [s.split()[0] for s in two if s.split()[0] in {"chest", "cat", "portal"}] == ["chest", "chest", "cat", "chest", "portal"]


def test_every_route_takes_as_many_rewards_as_its_world_holds():
    rewards = {r["world"]: r for r in yaml.safe_load(MACRO.read_text(encoding="utf-8"))["rewards"]}
    for e in worlds():
        r = rewards[e["title"]]
        words = [str(s).split()[0] for s in e["route"]]
        taken = words.count("chest") + (words.count("cat") if e.get("bonus") else 0)
        assert taken == r.get("count", len(r.get("items", []))), e["title"]
