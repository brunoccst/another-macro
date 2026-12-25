"""The macros drafted from dungeon pages (`another-macro dungeon-draft`) and their not-tested marks."""
import re
import shutil
from pathlib import Path

import pytest
import yaml

from another_macro import dungeon_draft as dd
from another_macro import dungeon_routes as dr
from another_macro import macro_pack

ROOT = Path(__file__).resolve().parents[1]
MACROS = ROOT / "macros/dungeon"


def full(tmp_path, data, dungeon_id="made-up-cave"):
    """The drafted macro as the phone gets it: its two files written and expanded."""
    for d in ("macros/dungeon", "dungeons", "macro-bases"):
        (tmp_path / d).mkdir(parents=True, exist_ok=True)
    shutil.copy(dd.BASE, tmp_path / "macro-bases")
    f = tmp_path / "macros/dungeon" / f"{dungeon_id}.yaml"
    f.write_text(dd.macro_text(dungeon_id, data), encoding="utf-8")
    (tmp_path / "dungeons" / f"{dungeon_id}.yaml").write_text(dd.data_text(dungeon_id, data), encoding="utf-8")
    return macro_pack.full(f, tmp_path)

PAGE = """# Made Up Cave

## From the wiki

Source: made up.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Very Hard 60 |
| Required character | none listed |
| Cat Express Ticket | yes (Skip) |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Cave Mouth | Odd Mouth | 2 | - |
| 2 | Cave End (boss) | - | 1 | - |

### Fights

| Enemy | Type |
|---|---|
| Big Bat | Boss |

## Icons on the area maps

### Map 1, Cave Mouth

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Blue box | arrival, east end of the bottom row | (0.650, 0.611) | no macro yet |
| Red box | exit, above the west end of the top row | (0.340, 0.355) | no macro yet |
| Chest | top row | (0.600, 0.391) | no macro yet |
| Chest beside a "!" | above the bottom row; the "!" is at (0.400, 0.560) | (0.420, 0.560) | no macro yet |
| Party marker | bottom row | (0.500, 0.610) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.391 | 0.335? to 0.600 |
| 0.610 | 0.380 to 0.500; 0.520 to 0.660 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.391 and 0.610 | 0.450, 0.550 |
"""


def draft(tmp_path, page=PAGE, choices="", door="Made Up Cave: {era: Present}"):
    (tmp_path / "made-up-cave.md").write_text(page, encoding="utf-8")
    (tmp_path / "choices.yaml").write_text(choices, encoding="utf-8")
    (tmp_path / "doors.yaml").write_text(door, encoding="utf-8")
    return dd.draft("made-up-cave", tmp_path, tmp_path / "choices.yaml", tmp_path / "doors.yaml")


def test_page_in_data_out(tmp_path):
    data = draft(tmp_path)
    assert data["difficulties"] == ["very_hard"] and data["ticket"]
    d = data["dungeon"]
    assert (d["name"], d["era"], d["tested"], d["boss"]) == ("Made Up Cave", "Present", False, "Big Bat")
    first, last = d["maps"]
    assert first == {
        "names": ["Cave Mouth", "Odd Mouth"],
        "segs": [[0.391, 0.335, 0.6], [0.61, 0.38, 0.5], [0.61, 0.52, 0.66]],
        "links": [[0.45, 0.391, 0.61], [0.55, 0.391, 0.61]],
        "chests": [[0.6, 0.391], [0.4, 0.61]],
        "arrival": [0.65, 0.61], "exit": [0.34, 0.391],
        "unchecked": True,
    }
    assert last == {"names": ["Cave End"], "boss": True, "chests_count": 1, "unchecked": True}
    spec = full(tmp_path, data)
    assert spec["dungeon"]["maps"] == d["maps"]
    assert spec["description"].startswith(dd.NOT_TESTED)
    assert "red_key" in spec["params"] and "green_key" not in spec["params"]
    assert spec["params"]["red_key"]["default"] is True and "cat_ticket" in spec["params"]


@pytest.mark.parametrize("old, new, say", [
    ("| 0.391 | 0.335? to 0.600 |", "| top | 0.335 to 0.600 |", "street row 'top'"),
    ("0.450, 0.550", "0.450, 0.900", "stairs at 0.900"),
    ("| Party marker |", "| Green thing |", "Green thing"),
    ("| 1 | Cave Mouth | Odd Mouth | 2 |", "| 1 | Cave Mouth | Odd Mouth | 3 |", "2 chest icons"),
    ("exit, above", "gate, above", "unknown icon"),
    ("| none listed |", "| someone with a sword |", "Required character"),
])
def test_an_unclear_row_stops_and_names_it(tmp_path, old, new, say):
    with pytest.raises(dd.DraftError, match=re.escape(say)) as e:
        draft(tmp_path, PAGE.replace(old, new))
    assert "made-up-cave.md" in str(e.value)


def test_a_choice_answers_what_the_page_cannot(tmp_path):
    page = PAGE.replace("| none listed |", "| someone with a sword |")
    assert draft(tmp_path, page, "made-up-cave: {requires: [Ada]}")["dungeon"]["requires"] == ["Ada"]


def test_random_sparkles_are_read_by_the_run_not_stored(tmp_path):
    page = PAGE.replace("| Party marker |", '| Sack with "!" | most likely a sparkling point | (0.450, 0.610) | no macro yet |\n| Party marker |')
    with pytest.raises(dd.DraftError, match="unknown icon"):
        draft(tmp_path, page)
    data = draft(tmp_path, page, "made-up-cave: {random_sparkles: true}")
    first, boss = data["dungeon"]["maps"]
    assert first["sparkle_icons"] and "sparkles" not in first and "sparkle_icons" not in boss
    assert "\noptions: [sparkles]\n" in dd.macro_text("made-up-cave", data)


def test_two_unlabelled_ways(tmp_path):
    page = PAGE.replace("| arrival, east", "| way, east").replace("| exit, above", "| way, above")
    first = draft(tmp_path, page)["dungeon"]["maps"][0]
    assert first["ways"] == [[0.65, 0.61], [0.34, 0.391]] and "arrival" not in first and "exit" not in first


def test_three_ways_are_all_stored(tmp_path):
    page = PAGE.replace("| arrival, east", "| way, east").replace("| exit, above", "| way, above").replace(
        "| Party marker |", "| Rising bars in a box | another way, east | (0.550, 0.611) | no macro yet |\n| Party marker |")
    assert len(draft(tmp_path, page)["dungeon"]["maps"][0]["ways"]) == 3


def test_a_way_the_page_only_reads_is_left_to_the_run(tmp_path):
    page = PAGE.replace("| arrival, east", "| arrival (our reading), east").replace("| exit, above", "| way on (our reading), above")
    first = draft(tmp_path, page)["dungeon"]["maps"][0]
    assert len(first["ways"]) == 2 and "arrival" not in first and "exit" not in first


def test_a_map_with_no_arrival_drawn_has_none(tmp_path):
    page = PAGE.replace("| Blue box | arrival, east end of the bottom row | (0.650, 0.611) | no macro yet |\n", "")
    first = draft(tmp_path, page)["dungeon"]["maps"][0]
    assert "arrival" not in first and first["exit"] == [0.34, 0.391]


def test_one_door_on_the_first_map_is_its_way_on(tmp_path):
    page = PAGE.replace("| Blue box | arrival, east end of the bottom row | (0.650, 0.611) | no macro yet |\n", "").replace(
        "| Red box | exit, above the west end of the top row |", "| Double arrow | above the west end of the top row |")
    first = draft(tmp_path, page)["dungeon"]["maps"][0]
    assert first["exit"] == [0.34, 0.391] and "arrival" not in first and "ways" not in first


def test_a_blue_arrow_is_not_a_way_beside_two_others(tmp_path):
    page = PAGE.replace("arrival, east end of the bottom row", "a walk-through way").replace(
        "exit, above the west end of the top row", "a walk-through way").replace("| Blue box |", "| White double arrow in a box |").replace(
        "| Red box |", "| Double arrow |").replace(
        "| Party marker |", "| Blue double arrow in a box | another way on | (0.550, 0.611) | no macro yet |\n| Party marker |")
    assert len(draft(tmp_path, page)["dungeon"]["maps"][0]["ways"]) == 2


def test_several_bosses_are_stops_and_very_hard_takes_green_keys(tmp_path):
    page = (PAGE.replace("Very Hard 60", "Hard 40, Very Hard 60")
            .replace("| Cat Express Ticket | yes (Skip) |", "| Cat Express Ticket | yes (Skip) |\n| Entry cost | 2 green keys |")
            .replace("Cave End (boss)", "Cave End").replace("| Big Bat | Boss |", "| Big Bat | Boss |\n| Old Bat | Boss |")
            .replace("| Party marker | bottom row | (0.500, 0.610) | not a stop |",
                     '| Banner with "!" | boss spot | (0.550, 0.391) | no macro yet |\n'
                     '| White "!" in a grey circle | something to press | (0.360, 0.391) | no macro yet |'))
    page += """
### Map 2, Cave End

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow in a box | walk-through exit (or the door) | (0.340, 0.391) | no macro yet |
| Chest | chest | (0.600, 0.391) | no macro yet |
| Banner with "!" | boss spot | (0.400, 0.610) | no macro yet |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.391 | 0.335 to 0.600 |
| 0.610 | 0.380 to 0.660 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.391 and 0.610 | 0.450 |
"""
    data = draft(tmp_path, page)
    d = data["dungeon"]
    assert "boss" not in d and (d["key_cost"], d["very_hard_key"]) == (2, "green")
    first, last = d["maps"]
    assert first["bosses"] == [[0.55, 0.391]] and last["bosses"] == [[0.4, 0.61]]
    # the last map's one door is where the party comes in: the way out has no stored spot
    assert last["arrival"] == [0.34, 0.391] and "exit" not in last
    params = full(tmp_path, data)["params"]
    assert "very_hard" in params and "red_key" not in params and params["green_key"]["default"] is True
    with pytest.raises(dd.DraftError, match="boss spots"):
        draft(tmp_path, page.replace("| Old Bat | Boss |", "| Old Bat | Boss |\n| Third Bat | Boss |"))


def test_a_route_choice_adds_each_route_its_own_maps(tmp_path):
    page = PAGE.replace("| Blue box | arrival, east", "| Double arrow | east").replace(
        "| Red box | exit, above the west end of the top row | (0.340, 0.355) | no macro yet |\n", "")
    choices = """made-up-cave:
  route_after: 1
  maps:
    1: {choice: [[0.34, 0.391]], choice_count: 2}
  routes:
    bat: {boss: Big Bat, words: [Bat], maps: [{names: [Bat Hall], boss: true, chests_count: 1}]}
    rat: {boss: Big Rat, words: [Rat], maps: [{names: [Rat Hall], boss: true, chests_count: 1}]}
"""
    d = draft(tmp_path, page, choices)["dungeon"]
    assert "boss" not in d and list(d["routes"]) == ["bat", "rat"]
    assert [m["names"] for m in d["maps"]] == [["Cave Mouth", "Odd Mouth"]]
    assert d["maps"][0]["arrival"] == [0.65, 0.61] and "exit" not in d["maps"][0]
    assert d["routes"]["rat"]["maps"][0]["names"] == ["Rat Hall"]
    loaded = full(tmp_path, {"dungeon": d, "difficulties": ["hard"], "ticket": False})
    assert loaded["dungeon"] == d and loaded["params"]["route"]["choices"] == ["bat", "rat"]


def test_one_difficulty_told_by_its_own_row(tmp_path):
    page = PAGE.replace("| Very Hard 60 |", "| 60 |\n| Difficulties | Hard only |")
    assert draft(tmp_path, page)["difficulties"] == ["hard"]


PICKED = """# Made Up Cave

## From the wiki

### Overview

| Fact | Value |
|---|---|
| Recommended level | Hard 80 |
| Required character | none listed |
| Entry cost | 2 green keys |
| Cat Express Ticket | no |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| - | Gull Rock | - | - | Junk maps |
| - | Harbour (start) | - | - | Safe maps |
| - | Big Bat | - | 1 | Boss rooms |

## Icons on the area maps

### Map 1, Gull Rock

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Exit (double arrow) | exit | (0.340, 0.355) | no macro yet |
| Exit (double arrow) | exit | (0.650, 0.355) | no macro yet |
| Sparkle point | sparkle point | (0.450, 0.364) | no macro yet |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.391 | 0.335 to 0.660 |
| 0.502 | 0.335 to 0.660 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.391 and 0.502 | 0.450 |
"""


def test_maps_picked_at_random(tmp_path):
    choices = """made-up-cave:
  pick: {maps: 2}
  currency: [Shell]
  maps:
    2: {segs: [[0.391, 0.335, 0.66]], links: [], exits: [[0.34, 0.391], [0.65, 0.391]]}
"""
    harbour = PICKED + """
### Map 2, Harbour

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Exit (double arrow) | exit | (0.340, 0.391) | no macro yet |
| Exit (double arrow) | exit | (0.650, 0.391) | no macro yet |
"""
    data = draft(tmp_path, harbour, choices)
    d = data["dungeon"]
    assert d["pick"] == {"maps": 2} and d["currency"] == ["Shell"] and "boss" not in d
    rock, start, bat = d["maps"]
    assert rock["group"] == "sparkle" and rock["sparkles"] == [[0.45, 0.391]] and rock["sparkle_icons"]
    assert rock["exits"] == [[0.34, 0.391], [0.65, 0.391]] and rock["enemies"] is False and "exit" not in rock
    assert start["group"] == "start" and start["names"] == ["Harbour"]
    assert bat["boss_name"] == "Big Bat" and bat["chests_count"] == 1
    spec = full(tmp_path, data)
    assert spec["dungeon"] == d and "defeat_all" not in spec["params"] and "sparkles" in spec["params"]
    assert "2 maps picked" in spec["description"]
    with pytest.raises(dd.DraftError, match="two doors"):
        draft(tmp_path, harbour.replace("| Exit (double arrow) | exit | (0.650, 0.355) | no macro yet |\n", ""), choices)


def specs():
    return macro_pack.dungeon_macros()


UNTESTED = [n for n, s in specs().items() if s.get("dungeon", {}).get("tested") is False]
# a dungeon with `layouts:` is one map in several variations, which the draft tool can't build: its page is
# held against its data by tests/test_rucyana_tours.py. A dungeon with `trader:` is written by hand (a hub and one
# route per painting, the maps read off the page's pictures): the draft tool can't build it either
DRAFTED = [n for n in UNTESTED if "layouts" not in specs()[n]["dungeon"] and not specs()[n]["dungeon"].get("trader")]


@pytest.mark.parametrize("name", DRAFTED)
def test_unchecked_maps_still_equal_their_page(name):
    """Until a run confirms a map, the page is the truth: a change to one goes with the other."""
    stored = specs()[name]["dungeon"]
    drafted = dd.draft(name)["dungeon"]
    own = ("maps", "areas", "routes")
    assert {k: v for k, v in stored.items() if k not in own} == {k: v for k, v in drafted.items() if k not in own}
    routes, pages = stored.get("routes", {}), drafted.get("routes", {})
    assert {k: (r["boss"], r["words"]) for k, r in routes.items()} == {k: (r["boss"], r["words"]) for k, r in pages.items()}
    pairs = list(zip(stored["maps"], drafted["maps"], strict=True))
    areas, drawn = stored.get("areas", {}), drafted.get("areas", {})
    assert {k: a["boss"] for k, a in areas.items()} == {k: a["boss"] for k, a in drawn.items()}
    pairs += [p for k, a in areas.items() for p in zip(a["maps"], drawn[k]["maps"], strict=True)]
    pairs += [p for k, r in routes.items() for p in zip(r["maps"], pages[k]["maps"], strict=True)]
    for have, page in pairs:
        if have.get("unchecked"):
            assert {k: v for k, v in have.items() if not k.endswith("path") and not k.startswith(("path", "horror_path"))} == page


def test_not_tested_marks_agree():
    """Data flag, description, both rows of docs/macros.md, progress.md and the daily routine say the same."""
    macros_md = (ROOT / "docs/macros.md").read_text(encoding="utf-8")
    progress_md = (ROOT / "docs/progress.md").read_text(encoding="utf-8")
    params = yaml.safe_load((ROOT / "macros/daily/daily-routine.yaml").read_text(encoding="utf-8"))["params"]
    offered = {c for colour in ("red", "green") for c in params[f"{colour}_dungeon"]["choices"]}
    for name, spec in specs().items():
        if "dungeon" not in spec:
            continue
        untested = spec["dungeon"].get("tested") is False
        assert spec["description"].startswith(dd.NOT_TESTED) == untested, name
        assert (f"{name}.yaml), not tested |" in macros_md) == untested, name
        assert bool(re.search(rf"\| \[{name}\]\([^)]*\) \| [^|]* Not tested yet\. \|", macros_md)) == untested, name
        assert (f"| {spec['dungeon']['name']} | built, not tested |" in progress_md) == untested, name
        assert not (untested and name in offered), name


def test_marking_tested_removes_every_mark(tmp_path, monkeypatch):
    assert UNTESTED, "nothing to try it on"
    name = UNTESTED[0]
    for attr, path in (("MACROS", MACROS), ("DUNGEONS", dd.DUNGEONS), ("LIST", dd.LIST), ("ROUTINE", dd.ROUTINE)):
        copy = tmp_path / path.relative_to(ROOT)
        copy.parent.mkdir(parents=True, exist_ok=True)
        (shutil.copytree if path.is_dir() else shutil.copy)(path, copy)
        monkeypatch.setattr(dd, attr, copy)
    shutil.copytree(ROOT / "macro-bases", tmp_path / "macro-bases")
    monkeypatch.setattr(dd.progress, "main", lambda write: 0)
    dd.mark_tested(name)
    path, block = tmp_path / "macros/dungeon" / f"{name}.yaml", tmp_path / "dungeons" / f"{name}.yaml"
    text = path.read_text(encoding="utf-8") + block.read_text(encoding="utf-8")
    assert "tested: false" not in text and "unchecked" not in text and "not tested" not in text.lower()
    spec = macro_pack.full(path, tmp_path)
    assert dr.load_maps(block)
    assert f"{name}.yaml), not tested" not in (tmp_path / "docs/macros.md").read_text(encoding="utf-8")
    routine = yaml.safe_load((tmp_path / "macros/daily/daily-routine.yaml").read_text(encoding="utf-8"))["params"]
    colours = [c for c in ("red", "green") if f"{c}_key" in spec["params"]]
    assert colours and all(name in routine[f"{c}_dungeon"]["choices"] for c in colours)


def open_points(tmp_path, page=PAGE, door="Made Up Cave: {era: Present}"):
    (tmp_path / "made-up-cave.md").write_text(page, encoding="utf-8")
    (tmp_path / "doors.yaml").write_text(door, encoding="utf-8")
    return dd.questions("made-up-cave", tmp_path, tmp_path / "choices.yaml", tmp_path / "doors.yaml")


def test_questions_lists_every_gap_by_question_and_writes_nothing(tmp_path):
    page = (PAGE.replace("| none listed |", "| someone with a sword |").replace("| Party marker |", "| Green thing |")
            .replace("exit, above", "gate, above") + "\n### Open questions\n\n- Which door\n  leads on?\n")
    found = open_points(tmp_path, page, "Made Up Cave: {}")
    assert set(found) == {2, 3, 4}
    assert "no era tab" in found[2][0] and "Required character" in found[3][0]
    assert any("gate, above" in g for g in found[4]) and any("Green thing" in g for g in found[4])
    assert found[4][-1] == "open on the page: Which door leads on?"
    assert sorted(p.name for p in tmp_path.iterdir()) == ["doors.yaml", "made-up-cave.md"]
    assert dd._GAPS is None  # the draft stops at the first gap again


def test_questions_asks_nothing_of_a_clear_page(tmp_path):
    assert open_points(tmp_path) == {}


def test_questions_without_a_page(tmp_path):
    (tmp_path / "doors.yaml").write_text("", encoding="utf-8")
    assert list(dd.questions("nowhere", tmp_path, tmp_path / "choices.yaml", tmp_path / "doors.yaml")) == [1]
