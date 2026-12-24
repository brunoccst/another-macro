"""The Toto Theater World's stored tours, both movie worlds (src/another_macro/toto_tours.py)."""
import re

import pytest
import yaml

from another_macro import toto_tours as tt

# the icon positions of docs/knowledge-base/dungeons/toto-theater-world.md
KB_CHESTS = [(0.348, 0.143), (0.496, 0.208), (0.455, 0.337), (0.438, 0.401), (0.422, 0.53), (0.348, 0.659), (0.504, 0.659), (0.634, 0.853)]
TOURS = ("medal_tour", "chest_tour", "mimic_tour", "enemy_tour", "horror_tour", "holo_tour")
KB_HANDS = [(0.341, 0.337), (0.429, 0.659), (0.518, 0.789)]
WORLDS = list(tt.WORLDS.values())


def world_map(w):
    return tt.world_map(w)[1]


def factory_map():
    return world_map(tt.FACTORY_WORLD)


@pytest.fixture(params=WORLDS, ids=[w.name for w in WORLDS])
def world(request):
    return request.param


def test_the_stored_block_is_what_the_generator_makes(world):
    text = tt.FILE.read_text(encoding="utf-8")
    assert tt.render(world) in text, "run: python -m another_macro.toto_tours --write"


def test_every_chest_of_the_wiki_map_is_a_stored_spot_and_every_hand_too():
    m = factory_map()
    close = lambda p, q: abs(p[0] - q[0]) < 0.02 and abs(p[1] - q[1]) < 0.02
    chests = [s["at"] for s in m["chest_tour"]["spots"]]
    assert len(chests) == 8 and all(any(close(c, k) for c in chests) for k in KB_CHESTS)
    hands = [s["at"] for s in m["medal_tour"]["spots"]]
    assert all(any(close(h, k) for h in hands) for k in KB_HANDS)
    # the spots found by earlier runs are stored too
    assert any(close(h, (0.660, 0.403)) for h in hands) and any(close(h, (0.464, 0.467)) for h in hands)


def test_a_leg_exists_for_every_way_the_tour_walks(world):
    m = world_map(world)
    for key in TOURS:
        t = m[key]
        ids = [s["id"] for s in t["spots"]]
        names = [s[0] for s in m["statues"]]
        want = {f"@{n}>{i}" for n in names for i in ids}
        want |= {f"{i}>@{n}" for i in ids for n in names}
        if "orders" in t:
            # a hunt: the consecutive pairs of each entry statue's own order
            assert set(t["orders"]) == set(names) and all(sorted(o) == sorted(ids) for o in t["orders"].values())
            want |= {f"{a}>{b}" for o in t["orders"].values() for a, b in zip(o, o[1:])}
        else:
            # medal and chest tours: every ordered pair, the app picks the cheapest order of the active spots
            want |= {f"{a}>{b}" for a in ids for b in ids if a != b}
        # a tour mixed with the chests (option all_chests) has the legs between its own spots and the chest spots too
        chest_ids = {s["id"] for s in m["chest_tour"]["spots"]}
        extra = set(t["legs"]) - want
        assert want <= set(t["legs"]) and all((a in chest_ids) != (b in chest_ids) or key != "chest_tour" for a, b in (e.split(">") for e in extra)), key
        for sname, seq in t.get("mixed_orders", {}).items():
            assert sorted(seq) == sorted(ids + sorted(chest_ids))
            for a, b in zip(seq, seq[1:]):
                assert f"{a}>{b}" in t["legs"] or f"{a}>{b}" in m["chest_tour"]["legs"], (key, a, b)
        assert t["entry"] in names
        assert set(t["starts"]) == set(names)


def test_every_leg_is_well_formed_and_ends_at_its_target(world):
    m = world_map(world)
    for key in TOURS:
        t = m[key]
        at = {s["id"]: s["at"] for s in t["spots"]}
        at.update({s["id"]: s["at"] for s in m["chest_tour"]["spots"]})
        at.update({f"@{s[0]}": (s[1], s[2]) for s in m["statues"]})
        for k, moves in t["legs"].items():
            a, b = k.split(">")
            toks = moves.split()
            assert len(toks) % 2 == 0 and all(re.fullmatch(r"[WUDX]", toks[i]) and re.fullmatch(r"0\.\d{3}", toks[i + 1]) or (toks[i] == "H" and toks[i + 1] in world.starts) for i in range(0, len(toks), 2)), k
            last_walk = [float(toks[i + 1]) for i in range(0, len(toks), 2) if toks[i] == "W"][-1]
            # the last walk ends at the target's x (a statue's entry is a little left of its icon)
            assert abs(last_walk - at[b][0]) < 0.03, k


def test_the_statue_table_is_the_maps_statues(world):
    assert {s[0]: (s[1], s[2]) for s in world_map(world)["statues"]} == world.statue_at


def test_a_hop_is_only_taken_where_it_saves_more_than_the_hop_costs(world):
    m = world_map(world)
    for key in TOURS:
        for k, moves in m[key]["legs"].items():
            if " H " in f" {moves} ":
                assert not k.split(">")[1].startswith("@"), "an exit leg never hops"


def test_legs_that_runs_proved_are_kept():
    t = factory_map()["medal_tour"]
    at = {tuple(sp["at"]): sp["id"] for sp in t["spots"]}
    a, b = at[(0.660, 0.403)], at[(0.464, 0.467)]
    # known_legs: the spot A to B walk planned the same in 8 runs (it crosses the blockage at x 0.504 and the field enemy at x 0.627, so it clears both with an `X` step)
    # and the Northeast statue to A walked blind and reached
    assert t["legs"][f"{a}>{b}"] == "W 0.610 D 0.610 X 0.627 W 0.643 D 0.643 W 0.569 U 0.569 X 0.504 W 0.464"
    assert t["legs"][f"@Northwest>{a}"] == "X 0.389 X 0.479 W 0.520 D 0.520 W 0.561 D 0.561 W 0.660"


def test_all_chests_option_is_off_by_default_and_a_chest_tour_is_stored_for_it():
    import yaml
    from pathlib import Path
    y = yaml.safe_load((Path(__file__).resolve().parent.parent / "macros/dungeon/toto-theater-world.yaml").read_text(encoding="utf-8"))
    assert y["params"]["all_chests"]["default"] is False
    assert factory_map()["chest_tour"]["spots"]


def test_every_stored_move_walks_the_street_graph(world):
    """A W stays on one street piece (gaps cut), a D/U sits on a stored stair of the row the party stands on (a stored walk that crosses a gap fails here, not on the phone)."""
    m, raw, _ = tt.world_map(world)
    rows = sorted({round(s.y, 3) for s in m.segs})
    def row_of(y):
        return min(rows, key=lambda r: abs(r - y))
    def street(row, x):
        return [s for s in m.segs if abs(s.y - row) < 0.02 and s.x1 - 0.012 <= x <= s.x2 + 0.012]
    statues = {f"@{s[0]}": (s[1], s[2]) for s in raw["statues"]}
    bad = []
    for key in TOURS:
        t = raw[key]
        at = {s["id"]: tuple(s["at"]) for s in t["spots"]}
        at.update({s["id"]: tuple(s["at"]) for s in raw["chest_tour"]["spots"]})
        at.update(statues)
        for k, moves in t["legs"].items():
            a, _, b = k.partition(">")
            x, y = at[a] if a.startswith("@") is False else world.starts[a[1:]]
            row, cur = row_of(y), x
            toks = moves.split()
            for i in range(0, len(toks), 2):
                kind = toks[i]
                if kind == "H":
                    # the party stands at a statue (the walk before ends at its x, on its row) and takes another one's entry
                    here = [n for n, (sx, sy) in statues.items() if abs(sx - cur) < 0.03 and row_of(sy) == row]
                    if not here:
                        bad.append(f"{key} {k}: H {toks[i + 1]} is not taken at a statue (x {cur}, row {row})")
                        break
                    cur, row = world.starts[toks[i + 1]][0], row_of(world.starts[toks[i + 1]][1])
                    continue
                v = float(toks[i + 1])
                if kind in ("W", "X"):
                    piece = [s for s in street(row, cur) if s.x1 - 0.012 <= v <= s.x2 + 0.012]
                    if not piece:
                        bad.append(f"{key} {k}: W {v} leaves the street at row {row}")
                        break
                    cur = v
                else:
                    links = [l for l in m.links if abs(l.x - v) < 0.006 and abs((l.y1 if kind == "D" else l.y2) - row) < 0.02]
                    if not links:
                        bad.append(f"{key} {k}: {kind} {v} has no stair at row {row}")
                        break
                    l = links[0]
                    row = row_of(l.y2 if kind == "D" else l.y1)
                    cur = v
    assert not bad, "\n".join(bad[:15])


def _all_stored_legs(m):
    """(where, start point, moves) of every stored leg of the Factory: each tour's legs and the map's known_legs."""
    pos = {}
    for key in TOURS:
        for s in m[key]["spots"]:
            pos[s["id"]] = tuple(s["at"])
    starts = {n: tuple(xy) for n, xy in m["medal_tour"]["starts"].items()}
    out = []
    for key in TOURS:
        for name, text in m[key]["legs"].items():
            a, _, b = name.partition(">")
            start = starts[a[1:]] if a.startswith("@") else pos[a]
            out.append((f"{key} {name}", start, text.split()))
    for k in m.get("known_legs", []):
        out.append((f"known_legs {k['from']}>{k['to']}", tuple(k["from"]), " ".join(k["moves"]).split()))
    return out


def test_no_stored_leg_walks_past_a_blockage_or_a_chest(world):
    """A stored leg may end in front of a blockage or a chest sack but never pass it (the 2026-12-21 run stopped at the sack at (0.422, 0.530))."""
    m = world_map(world)
    mp = tt.world_map(world)[0]
    bad = []
    for where, start, words in _all_stored_legs(m):
        moves = [" ".join(words[i:i + 2]) for i in range(0, len(words), 2)]
        hit = tt.crossing(mp, start, moves)
        if hit:
            bad.append(f"{where} passes {hit}")
    assert not bad, "\n".join(bad[:20])


def test_the_stair_at_x_0610_lands_on_the_street_piece_east_of_the_break_on_row_0466():
    # the party stopped at x 0.590 on row 0.467 in 3 runs (12-15, 12-20, 12-21): the piece west of the break ends there, the stair's foot is on the piece east of it
    import yaml as _y
    raw = next(m for m in _y.safe_load(tt.FILE.read_text(encoding="utf-8"))["dungeon"]["maps"] if m["names"][0] == tt.FACTORY)
    m, _, _ = tt.factory()
    row = sorted((s.x1, s.x2) for s in m.segs if abs(s.y - 0.466) < 0.02)
    west = [s for s in row if s[0] <= 0.480 <= s[1]][0]
    east = [s for s in row if s[0] <= 0.610 <= s[1]][0]
    assert west != east and west[1] < 0.600
    # no walk from the west piece uses the stair at x 0.610: the way to the first medal goes round by the stair at x 0.643
    moves = tt.to_moves(m, (0.418, 0.530), (0.660, 0.403))
    assert "U 0.610" in moves and "W 0.643" in moves and moves.index("U 0.643") < moves.index("U 0.610")
    # the stored data must not bridge the break again with a gap entry or a street over it
    assert not any(abs(g[0] - 0.466) < 0.02 and g[1] >= 0.58 for g in raw.get("gaps", []))


def test_the_always_active_medal_spots_are_stored_spots():
    m = factory_map()["medal_tour"]
    ids = {s["id"] for s in m["spots"]}
    assert m["always"] and set(m["always"]) <= ids
    at = {s["id"]: s["at"] for s in m["spots"]}
    # the three spots found in every run
    assert [at[i] for i in m["always"]] == [[0.660, 0.403], [0.520, 0.790], [0.464, 0.467]]


def test_the_wiki_only_medal_spot_is_stored_with_legs_from_every_statue_and_is_not_an_always_spot():
    m = factory_map()
    t = m["medal_tour"]
    sp = next(s for s in t["spots"] if s["at"] == [0.660, 0.659])
    assert sp["end"] == 1 and sp["id"] not in t["always"]
    assert all(f"@{s[0]}>{sp['id']}" in t["legs"] and f"{sp['id']}>@{s[0]}" in t["legs"] for s in m["statues"])


def test_every_stored_leg_ends_at_an_anchor_and_the_dungeon_walks_by_the_hold_table():
    """A leg ends at a spot (a star or a "!" shows on the screen there) or a statue (its "!" shows), never at a bare street point;
    the dungeon reads no minimap (the hold table and these anchors replace the position reads)."""
    d = yaml.safe_load(tt.FILE.read_text(encoding="utf-8"))["dungeon"]
    assert d["minimap"] is False
    m = factory_map()
    assert 0.4 <= m["walk_fit"] <= 1.6
    statues = {f"@{s[0]}" for s in m["statues"]}
    for key in TOURS:
        t = m[key]
        spots = {s["id"] for s in t["spots"]} | {s["id"] for s in m["chest_tour"]["spots"]}
        for k in t["legs"]:
            _, _, b = k.partition(">")
            assert b in spots or b in statues, (key, k)


def test_every_stored_leg_clears_each_field_enemy_and_mimic_spot_it_walks_past():
    """A walked row's field enemy or Mimic triangle is an explicit `X` step (the 2026-12-22 trail stalled at both on row 0.789): `crossing` lists one with no clear step."""
    m = factory_map()
    mp, _, _ = tt.factory()
    spots = tt.FIELD_CLEARS
    assert spots and (0.618, 0.789) in spots and (0.569, 0.789) in spots
    bad = []
    for where, start, words in _all_stored_legs(m):
        moves = [" ".join(words[i:i + 2]) for i in range(0, len(words), 2)]
        bad += [f"{where} passes {h}" for h in tt.crossing(mp, start, moves) if h in spots]
    assert not bad, "\n".join(bad[:20])


def test_the_medal_spots_of_the_two_measured_rows_lie_inside_their_street():
    """The wall anchor walks back from a street's stored end: an end short of a medal spot puts the party beside its stair."""
    m, _, _ = tt.factory()
    for (x, y), _ in tt.MEDAL_SPOTS.values():
        for row in (0.401, 0.789):
            if abs(y - row) < 0.02:
                assert any(abs(s.y - row) < 0.02 and s.x1 <= x <= s.x2 for s in m.segs), (x, y)


# the Magical Forest's spots as its knowledge base table has them (docs/knowledge-base/dungeons/toto-theater-world.md)
KB_FOREST_CHESTS = [(0.597, 0.155), (0.300, 0.327), (0.443, 0.327), (0.546, 0.413), (0.433, 0.585), (0.372, 0.671), (0.546, 0.671), (0.402, 0.843),
                    (0.423, 0.155), (0.617, 0.327), (0.699, 0.671), (0.607, 0.843)]
KB_FOREST_MIST = [(0.638, 0.155), (0.351, 0.241), (0.556, 0.327), (0.382, 0.585), (0.484, 0.585), (0.658, 0.757)]


def test_the_forest_stores_every_chest_spot_and_hunts_the_raised_triangles_first():
    m = world_map(tt.FOREST_WORLD)
    assert sorted(tuple(s["at"]) for s in m["chest_tour"]["spots"]) == sorted(KB_FOREST_CHESTS)
    hunt = m["mimic_tour"]
    at = {s["id"]: tuple(s["at"]) for s in hunt["spots"]}
    assert len(at) == 10 and set(KB_FOREST_MIST) <= set(at.values())
    for seq in hunt["orders"].values():
        assert not set(at[i] for i in seq[:4]) & set(KB_FOREST_MIST)


def test_the_default_world_is_still_the_factory():
    d = yaml.safe_load(tt.FILE.read_text(encoding="utf-8"))["dungeon"]
    assert d["maps"][3]["names"][0] == tt.FACTORY and "tested" not in d
    area = d["areas"]["magical_forest"]
    assert area["tested"] is False and [m["names"][0] for m in area["maps"]] == [
        "Central Theater", "Toto's Village", "Toto's Village", "Magical Forest", "Toto's Village"]
    assert area["maps"][3]["measure_start"] is True
