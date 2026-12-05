"""Recording -> map draft (recording_convert.py): made-up recordings, no phone, no images."""
import json

import pytest
import yaml

from another_macro import cli, recording_convert as rc

split = rc.split


def _tap(i, x, y, down, label=None):
    g = {"i": i, "down_ms": down, "gap_ms": 500, "dur_ms": 70, "points": [[0, x, y], [70, x, y]]}
    if label:
        g["label"] = label
    return g


def _hold(i, direction, ms, down):
    dx = 0.1 if direction == "R" else -0.1
    return {"i": i, "down_ms": down, "gap_ms": 500, "dur_ms": ms, "points": [[0, 0.5, 0.65], [150, 0.5 + dx, 0.65], [ms, 0.5 + dx, 0.65]]}


def _flick(i, direction, down):
    y1 = 0.5 if direction == "U" else 0.8
    return {"i": i, "down_ms": down, "gap_ms": 500, "dur_ms": 180, "points": [[0, 0.5, 0.65], [180, 0.5, y1]]}


def _rec(gestures, **extra):
    return split.parse({"version": 2, "name": "demo", "screen": [2400, 1080], "end_ms": 60000, "gestures": gestures, **extra})


@pytest.fixture(scope="module")
def table():
    return rc.WalkTable.load()


def test_walks_move_the_party_by_the_hold_table(table):
    rec = _rec([_hold(0, "R", 1000, 0), _hold(1, "L", 500, 3000)])
    d = rc.convert(rec, (0.2, 0.4), table=table)
    assert d.rows[0][1] == pytest.approx(0.2 + table.distance(1000), abs=1e-4)
    assert d.rows[0][0] == pytest.approx(0.2)  # the arrival
    assert d.exit[0] == pytest.approx(0.2 + table.distance(1000) - table.distance(500), abs=1e-4)  # where it ended


def test_a_flick_is_a_link_and_a_new_street():
    rec = _rec([_hold(0, "R", 1000, 0), _flick(1, "U", 3000)])
    d = rc.convert(rec, (0.2, 0.5), row_step=0.1)
    assert len(d.links) == 1 and d.links[0][1:] == (0, -1)
    m = d.as_map("Test Hall")
    assert m["links"][0][1:] == [0.5, 0.4]
    assert [s[0] for s in m["segs"]] == [0.4, 0.5]


def test_banner_after_a_tap_is_a_chest_else_a_sparkle():
    rec = _rec([_hold(0, "R", 1000, 0), _tap(1, 0.5, 0.5, 2500), _hold(2, "R", 1500, 6000)],
               lines=[{"ms": 2900, "text": "Obtained a Potion", "x": 0.5, "y": 0.3},
                      {"ms": 8000, "text": "Obtained Star Dust", "x": 0.5, "y": 0.3}])
    d = rc.convert(rec, (0.2, 0.5))
    assert len(d.stops["chests"]) == 1 and len(d.stops["sparkles"]) == 1
    assert d.stops["sparkles"][0][0] > d.stops["chests"][0][0]


def test_fish_and_jars_come_from_the_rules():
    rec = _rec([_tap(0, 0.5, 0.5, 100), _hold(1, "R", 1000, 3000), _tap(2, 0.5, 0.5, 5000)],
               lines=[{"ms": 400, "text": "Obtained Shrimp", "x": 0.5, "y": 0.3},
                      {"ms": 5400, "text": "Obtained a Jar of bait", "x": 0.5, "y": 0.3}])
    d = rc.convert(rec, (0.2, 0.5))
    assert "fish" in d.stops and "jars" in d.stops


def test_the_same_banner_twice_at_one_spot_is_one_stop():
    rec = _rec([_tap(0, 0.5, 0.5, 100)], lines=[{"ms": 400, "text": "Obtained A", "x": 0, "y": 0}, {"ms": 5000, "text": "Obtained A", "x": 0, "y": 0}])
    assert len(rc.convert(rec, (0.2, 0.5)).stops["chests"]) == 1


def test_exit_defaults_to_the_end_and_can_be_given():
    rec = _rec([_hold(0, "R", 1000, 0)])
    d = rc.convert(rec, (0.2, 0.5))
    assert d.exit[0] == pytest.approx(d.rows[0][1])
    assert rc.convert(rec, (0.2, 0.5), exit_at=(0.9, 0.5)).exit == (0.9, 0.5)


def test_the_draft_is_a_valid_map_for_the_route_planner():
    from another_macro import dungeon_routes as dr

    rec = _rec([_hold(0, "R", 3000, 0), _tap(1, 0.5, 0.5, 5000), _hold(2, "R", 1000, 8000)],
               lines=[{"ms": 5400, "text": "Obtained a Potion", "x": 0.5, "y": 0.3}])
    d = rc.convert(rec, (0.2, 0.5))
    m = yaml.safe_load(rc.render(d, "Test Hall"))[0]
    layout = dr.MapData(name=m["names"][0], segs=[dr.Seg(*s) for s in m["segs"]], links=[dr.Link(*ln) for ln in m.get("links", [])],
                        chests=[tuple(c) for c in m.get("chests", [])], arrival=tuple(m["arrival"]), exit=tuple(m["exit"]))
    legs = dr.plan(layout, dr.WalkTable.load())
    assert legs and legs[-1][0] == "exit"


def test_cli_prints_a_draft(tmp_path, capsys):
    f = tmp_path / "recording.json"
    f.write_text(json.dumps({"version": 2, "name": "demo", "screen": [2400, 1080], "end_ms": 9000,
                             "gestures": [_hold(0, "R", 1000, 0)], "lines": [], "map_views": []}))
    assert cli.main(["dungeon-from-recording", str(f), "--arrival", "0.2", "0.5", "--name", "Test Hall"]) == 0
    out = capsys.readouterr().out
    assert "Test Hall" in yaml.safe_load(out)[0]["names"]
