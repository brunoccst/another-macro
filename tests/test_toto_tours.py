"""The Toto Secret Factory's stored medal and chest tours (src/another_macro/toto_tours.py)."""
import re

import yaml

from another_macro import toto_tours as tt

# the icon positions of docs/knowledge-base/learned/dungeons/toto-secret-factory-icons.md
KB_CHESTS = [(0.348, 0.143), (0.496, 0.208), (0.455, 0.337), (0.438, 0.401), (0.422, 0.53), (0.348, 0.659), (0.504, 0.659), (0.634, 0.853)]
KB_HANDS = [(0.341, 0.337), (0.429, 0.659), (0.518, 0.789)]


def factory_map():
    d = yaml.safe_load(tt.FILE.read_text(encoding="utf-8"))["dungeon"]
    return next(m for m in d["maps"] if m["names"][0] == tt.FACTORY)


def test_the_stored_block_is_what_the_generator_makes():
    text = tt.FILE.read_text(encoding="utf-8")
    assert tt.render() in text, "run: python -m another_macro.toto_tours --write"


def test_every_chest_of_the_wiki_map_is_a_stored_spot_and_every_hand_too():
    m = factory_map()
    close = lambda p, q: abs(p[0] - q[0]) < 0.02 and abs(p[1] - q[1]) < 0.02
    chests = [s["at"] for s in m["chest_tour"]["spots"]]
    assert len(chests) == 8 and all(any(close(c, k) for c in chests) for k in KB_CHESTS)
    hands = [s["at"] for s in m["medal_tour"]["spots"]]
    assert all(any(close(h, k) for h in hands) for k in KB_HANDS)
    # the spots found by earlier runs are stored too
    assert any(close(h, (0.660, 0.403)) for h in hands) and any(close(h, (0.464, 0.467)) for h in hands)


def test_a_leg_exists_for_every_way_the_tour_walks():
    m = factory_map()
    for key in ("medal_tour", "chest_tour", "mimic_tour", "horror_tour"):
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
        assert set(t["legs"]) == want
        assert t["entry"] in names
        assert set(t["starts"]) == set(names)


def test_every_leg_is_well_formed_and_ends_at_its_target():
    m = factory_map()
    for key in ("medal_tour", "chest_tour", "mimic_tour", "horror_tour"):
        t = m[key]
        at = {s["id"]: s["at"] for s in t["spots"]}
        at.update({f"@{s[0]}": (s[1], s[2]) for s in m["statues"]})
        for k, moves in t["legs"].items():
            a, b = k.split(">")
            toks = moves.split()
            assert len(toks) % 2 == 0 and all(re.fullmatch(r"[WUD]", toks[i]) and re.fullmatch(r"0\.\d{3}", toks[i + 1]) for i in range(0, len(toks), 2)), k
            last_walk = [float(toks[i + 1]) for i in range(0, len(toks), 2) if toks[i] == "W"][-1]
            # the last walk ends at the target's x (a statue's entry is a little left of its icon)
            assert abs(last_walk - at[b][0]) < 0.03, k


def test_legs_that_runs_proved_are_kept():
    legs = factory_map()["medal_tour"]["legs"]
    # known_legs: the spot A to B walk planned the same in 8 runs and the Northwest statue to A walked blind and reached
    assert legs["m2>m3"] == "W 0.610 D 0.610 W 0.643 D 0.643 W 0.569 U 0.569 W 0.464"
    assert legs["@Northwest>m2"] == "W 0.520 D 0.520 W 0.561 D 0.561 W 0.660"


def test_all_chests_option_is_off_by_default_and_a_chest_tour_is_stored_for_it():
    import yaml
    from pathlib import Path
    y = yaml.safe_load((Path(__file__).resolve().parent.parent / "macros/dungeon/toto-theater-world.yaml").read_text(encoding="utf-8"))
    assert y["params"]["all_chests"]["default"] is False
    assert factory_map()["chest_tour"]["spots"]


def test_every_stored_move_walks_the_street_graph():
    """A W stays on one street piece (gaps cut), a D/U sits on a stored stair of the row the party stands on (a stored walk that crosses a gap fails here, not on the phone)."""
    m, raw, _ = tt.factory()
    rows = sorted({round(s.y, 3) for s in m.segs})
    def row_of(y):
        return min(rows, key=lambda r: abs(r - y))
    def street(row, x):
        return [s for s in m.segs if abs(s.y - row) < 0.02 and s.x1 - 0.012 <= x <= s.x2 + 0.012]
    statues = {f"@{s[0]}": (s[1], s[2]) for s in raw["statues"]}
    bad = []
    for key in ("medal_tour", "chest_tour", "mimic_tour", "horror_tour"):
        t = raw[key]
        at = {s["id"]: tuple(s["at"]) for s in t["spots"]}
        at.update(statues)
        for k, moves in t["legs"].items():
            a, _, b = k.partition(">")
            x, y = at[a] if a.startswith("@") is False else tt.STARTS[a[1:]]
            row, cur = row_of(y), x
            toks = moves.split()
            for i in range(0, len(toks), 2):
                kind, v = toks[i], float(toks[i + 1])
                if kind == "W":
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
