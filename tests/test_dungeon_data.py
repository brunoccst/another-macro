"""Each dungeon's data lives in its own macro file (`dungeon:` block, docs/dungeon-data.md)."""
from pathlib import Path

import pytest
import yaml

from another_macro import dungeon_routes as dr
from another_macro.dungeon_draft import PICTURE

ROOT = Path(__file__).resolve().parents[1]
MACROS = ROOT / "macros/dungeon"
KEYS = {"name", "era", "area", "label", "requires", "boss", "maps", "area_map_scrolls", "camera_lags", "key_cost", "areas", "minimap", "minimap_jump", "tested", "very_hard_key", "ticket_cost", "routes", "pick", "currency", "portal", "ship", "decline_boxes", "layouts", "clock", "trader"}
MAP_KEYS = {"warps", "chests_unknown", "starts", "names", "segs", "links", "slopes", "chests", "arrival", "exit", "path", "boss", "enemies", "steps", "chests_count",
            "sparkles", "fish", "jars", "sparkle_icons", "exit_walk", "exit_sign", "area_map_scrolls", "camera_edge", "walk_scale", "walk_fit", "portal",
            "par", "choice", "choice_count", "sparkle_icon", "exit_steps", "exit_moves", "mission_sparkles", "gaps", "lone_icons", "statues", "known_legs", "medal_tour", "chest_tour", "mimic_tour", "enemy_tour", "horror_tour", "holo_tour", "bag_icon", "sam_tour", "horrors", "horror_path",
            "path_no_sparkles", "horror_path_no_sparkles", "unchecked", "ways", "search_ways", "units", "bosses",
            "group", "exits", "boss_name", "free", "doors", "door_ends",
            "side_rooms", "measure_start", "trap_room", "door"}


def specs():
    return {f.stem: yaml.safe_load(f.read_text(encoding="utf-8")) for f in sorted(MACROS.glob("*.yaml"))}


def steps(spec):
    """Every another_dungeon step's argument in a macro (handlers and unknown)."""
    out = []

    def walk(v):
        if isinstance(v, dict):
            if "another_dungeon" in v:
                out.append(v["another_dungeon"])
            for x in v.values():
                walk(x)
        elif isinstance(v, list):
            for x in v:
                walk(x)
    walk(spec.get("handlers"))
    walk(spec.get("unknown"))
    return out


def test_every_dungeon_macro_runs_its_own_data():
    """A macro with an another_dungeon step names itself, and carries the dungeon it runs."""
    found = 0
    for name, spec in specs().items():
        args = steps(spec)
        if not args:
            assert "dungeon" not in spec, name
            continue
        found += 1
        assert set(args) == {name}, f"{name}: another_dungeon must name the macro itself, got {args}"
        assert isinstance(spec.get("dungeon"), dict), f"{name}: no dungeon: block"
    assert found >= 5


@pytest.mark.parametrize("name", [n for n, s in specs().items() if "dungeon" in s])
def test_dungeon_block_keys(name):
    d = specs()[name]["dungeon"]
    for did, data in dr.dungeons(MACROS / f"{name}.yaml"):
        assert set(data) - {"areas"} <= KEYS, (did, set(data) - KEYS)
        assert data["name"] and data["era"] and data["maps"], did
        for m in data["maps"]:
            assert set(m) <= MAP_KEYS, (did, set(m) - MAP_KEYS)
            assert m["names"], did
            for start in m.get("starts", []):
                assert set(start) <= MAP_KEYS - {"starts"}, (did, set(start) - MAP_KEYS)
                assert start["names"] == m["names"] and start.get("arrival"), (did, m["names"])
        # (a dungeon without a boss, like Toto Theater World, has no boss map and an empty boss name)
        bosses = sum(1 for m in data["maps"] if m.get("boss"))
        if "pick" not in data:
            assert bosses == 1 if data.get("boss") else bosses <= 1, f"{did}: one boss map when the dungeon names a boss"
    for a, area in (d.get("areas") or {}).items():
        assert set(area) <= {"boss", "maps", "tested"}, (name, a)
    for r, route in (d.get("routes") or {}).items():
        assert set(route) - {"enter", "level", "search", "entry", "needs", "score"} == {"boss", "words", "maps"}, (name, r)


def test_side_rooms_belong_to_a_chest():
    """A side room is a stored chest plus its door's x, on the same street."""
    for f in dr.dungeon_files():
        for did, data in dr.dungeons(f):
            for m in data["maps"]:
                for x, y, door, *side in m.get("side_rooms", []):
                    assert side in ([], [1]), (did, m["names"], side)
                    assert [x, y] in m["chests"], (did, m["names"], x, y)
                    assert abs(door - x) <= 0.05, (did, m["names"], x, door)
                    assert any(sy == y and a <= door <= b for sy, a, b in m["segs"]), (did, m["names"], door)


def test_unchecked_maps_only_in_untested_dungeons():
    """A map no run has confirmed makes its dungeon untested; unlabelled ways come in two or more and only on such maps."""
    for f in dr.dungeon_files():
        for did, data in dr.dungeons(f):
            for m in data["maps"]:
                assert not m.get("search_ways") or "ways" in m, did
                if m.get("unchecked"):
                    assert data.get("tested") is False, f"{did}: an unchecked map needs tested: false"
                if "units" in m:
                    assert m["units"] == "picture" and m.get("unchecked") and "path" not in m, did
                if "ways" in m:
                    assert m.get("unchecked") and len(m["ways"]) >= 2 and "arrival" not in m and "exit" not in m, did


def test_picked_maps():
    """Maps picked at random (`pick:`): every map has its group, a way on has two doors, a boss map its boss."""
    for f in dr.dungeon_files():
        for did, data in dr.dungeons(f):
            picked = "pick" in data
            if picked:
                assert data["pick"]["maps"] >= 1 and data.get("tested") is False or not any(m.get("unchecked") for m in data["maps"]), did
                assert any(m.get("boss") for m in data["maps"]) and any(m.get("group") == "start" for m in data["maps"]), did
            for m in data["maps"]:
                assert picked or not {"group", "exits", "boss_name"} & set(m), did
                if not picked:
                    continue
                assert m.get("group") in {"start", "chest", "sparkle", "safe", "boss"}, (did, m["names"])
                assert (m["group"] == "boss") == bool(m.get("boss")), (did, m["names"])
                if m.get("boss"):
                    assert m.get("boss_name") and "exits" not in m, (did, m["names"])
                elif m["group"] in ("start", "safe") and "segs" not in m:
                    # a map no picture draws: nothing stored to walk
                    assert not {"exits", "links", "chests"} & set(m) and m.get("enemies") is False, (did, m["names"])
                else:
                    assert len(m.get("exits", [])) == 2 and m.get("segs") and m.get("enemies") is False, (did, m["names"])
                    assert not {"exit", "ways", "arrival", "path"} & set(m), (did, m["names"])


def test_unmapped_start_map_spends_no_key():
    """A run that enters stands on the start map: with no streets stored there, the macro must refuse before entering."""
    for f in dr.dungeon_files():
        for did, data in dr.dungeons(f):
            if "pick" in data and any(m["group"] == "start" and "segs" not in m for m in data["maps"]):
                assert "stopped before any key" in f.read_text(encoding="utf-8"), did


def test_free_maps():
    """Maps walked back and forth (`free:`): never cleared, never fixed, sparkles only over stored streets."""
    for f in dr.dungeon_files():
        for did, data in dr.dungeons(f):
            for m in data["maps"]:
                if not m.get("free"):
                    assert not {"doors", "door_ends"} & set(m), (did, m["names"])
                    continue
                assert "pick" not in data, did
                assert m.get("enemies") is False and not m.get("boss"), (did, m["names"])
                assert not {"chests", "exit", "exits", "ways", "arrival", "path", "steps"} & set(m), (did, m["names"])
                assert not (m.get("sparkles") or m.get("sparkle_icons")) or m.get("segs"), (did, m["names"])
                assert m.get("door_ends") in (None, "left", "right", "both"), (did, m["names"])
                for door in m.get("doors", []):
                    assert set(door) <= {"at", "to"} and len(door["at"]) == 2, (did, m["names"])


def test_known_dungeons_load_as_before():
    """The routes each macro runs (spot checks of the data moved out of the old shared file)."""
    # (drafted dungeons no run has confirmed are checked against their pages: test_dungeon_draft.py)
    loaded = {did: d for f in dr.dungeon_files() for did, d in dr.dungeons(f) if d.get("tested", True)}
    assert set(loaded) == {"dogma-tower", "burning-beast-kings-castle", "sea-of-ice", "moonlight-forest", "underworld",
                           "underworld/cathedral", "underworld/tomb", "underworld/ark", "toto-theater-world"}
    assert {did: len(d["maps"]) for did, d in loaded.items()} == {
        "dogma-tower": 4, "burning-beast-kings-castle": 5, "sea-of-ice": 4, "moonlight-forest": 4,
        "underworld": 4, "underworld/cathedral": 6, "underworld/tomb": 4, "underworld/ark": 4, "toto-theater-world": 5}
    assert loaded["dogma-tower"]["requires"] == ["Poporo"]
    assert loaded["burning-beast-kings-castle"]["requires"] == ["Deirdre"]
    assert loaded["dogma-tower"]["maps"][0]["path"][0] == ["chest 2", "L 5250", "U", "L 1320", "U", "R 1970"]
    # an area keeps the dungeon's own keys and sets its boss and maps
    cathedral = loaded["underworld/cathedral"]
    assert (cathedral["name"], cathedral["era"], cathedral["key_cost"]) == ("Underworld", "???", 2)
    assert cathedral["boss"] == "Haunted Queen Himika"
    assert cathedral["maps"][4]["path"][-1] == ["exit", "R 1320", "U", "L 2010"]
    assert loaded["underworld"]["boss"] == "Titan Ogre"


def test_sam_tour_is_a_fixed_path_from_the_stair_wall():
    """A `sam_tour:` has the first hold to the stair wall, stops with holds the parser accepts (50 to 4000 ms) for 4 Sams, and both door holds."""
    found = 0
    for name, spec in specs().items():
        d = spec.get("dungeon") or {}
        areas = d.get("areas") or {}
        for area in [d] + list(areas.values() if isinstance(areas, dict) else areas):
            for m in area.get("maps") or []:
                t = m.get("sam_tour")
                if t is None:
                    continue
                found += 1
                assert "sams" in m.get("steps", []), name
                assert 0 < t["wall"] <= 6000, name
                assert 0 < t["to_door"] <= 6000, name
                assert 0 < t["from_west"] <= 6000, name
                assert sum(st["sams"] for st in t["stops"]) == 4, name
                for s in t["stops"]:
                    assert 50 <= s["hold"] <= 4000 and len(s["at"]) == 2, name
    assert found >= 1


# (dungeon id, map index): stops no stored street joins to the others, each said on the dungeon's page
CUT_OFF: dict[tuple[str, int], set] = {}


@pytest.mark.parametrize("did, idx, m", [pytest.param(did, i, m, id=f"{did}-{i + 1}")
                                         for f in dr.dungeon_files() for did, data in dr.dungeons(f)
                                         for i, m in enumerate(data["maps"]) if m.get("segs")])
def test_stored_streets_join_every_stop(did, idx, m):
    """A map without a stored path is planned on the phone only, so a street graph with a hole in it would
    show after the key is spent: every stair meets two streets and every stored spot is on joined streets."""
    scale = PICTURE if m.get("units") == "picture" else 1
    spot = lambda p: (p[0] / scale, p[1] / scale)
    layout = dr.MapData(m["names"][0], [dr.Seg(y / scale, a / scale, b / scale) for y, a, b in m["segs"]],
                        [dr.Link(*(v / scale for v in ln)) for ln in m.get("links", [])], [], (0, 0), None,
                        slopes=[dr.Slope(*(v / scale for v in k)) for k in m.get("slopes", [])])
    joined = {s: {s} for s in layout.segs}
    for ln in layout.links:
        ends = dr._link_segs(layout, ln)
        assert ends, f"the stair at x {ln.x} between {ln.y1} and {ln.y2} meets no street"
        both = joined[ends[0]] | joined[ends[1]]
        for s in both:
            joined[s] = both
    for k in layout.slopes:
        ends = [s for s in layout.segs if (abs(s.y - k.y1) < dr.LINK_TOL and abs(s.x2 - k.x1) < dr.LINK_TOL)
                or (abs(s.y - k.y2) < dr.LINK_TOL and abs(s.x1 - k.x2) < dr.LINK_TOL)]
        assert len(ends) == 2, f"the slope from x {k.x1} to {k.x2} does not join two streets' ends"
        both = joined[ends[0]] | joined[ends[1]]
        for s in both:
            joined[s] = both
    for w in m.get("warps", []):
        ends = [dr.seg_of(layout, spot(p)) for p in (w[:2], w[2:])]
        assert all(ends), f"the \"!\" pair {w} stands on no street"
        both = joined[ends[0]] | joined[ends[1]]
        for s in both:
            joined[s] = both
    stops = [m[k] for k in ("arrival", "exit") if m.get(k)] + [d["at"] for d in m.get("doors", [])]
    for key in ("ways", "exits", "chests", "sparkles", "fish", "jars", "bosses", "horrors", "choice"):
        stops += m.get(key, [])
    groups: list[tuple[set, list]] = []
    for p in stops:
        if tuple(p) in CUT_OFF.get((did, idx), ()):
            continue
        seg = dr.seg_of(layout, spot(p))
        assert seg, f"{p} is on no street"
        group = next((g for g in groups if seg in g[0]), None)
        if group:
            group[1].append(p)
        else:
            groups.append((joined[seg], [p]))
    assert len(groups) <= 1, f"no stored way between {[g[1] for g in groups]}"
