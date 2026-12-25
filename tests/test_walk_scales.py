from another_macro import walk_scales


def hold(start, followed, read, battle=False, scale=1.0):
    return {"k": "position_read", "from": [start, 0.5], "followed": [followed, 0.5], "read": [read, 0.5], "battle": battle, "scale": scale}


def test_the_scale_is_read_over_followed_distance_per_map():
    events = [
        {"k": "start", "macro": "example"},
        {"k": "leg", "map": 1},
        hold(0.2, 0.3, 0.31),
        hold(0.5, 0.4, 0.39),
        hold(0.2, 0.3, 0.31),
        {"k": "leg", "map": 2},
        hold(0.2, 0.3, 0.3, scale=1.2),
    ]
    rows = walk_scales.measured(events)
    assert [(r["map"], len(r["values"])) for r in rows] == [(1, 3), (2, 1)]
    out = walk_scales.render(rows)
    assert "example map 1: walk_scale 1.10 from 3 holds (the last run used 1.00)" in out
    assert "example map 2: walk_scale 1.20 from 1 holds" in out


def test_short_holds_battles_walls_and_old_trails_are_left_out():
    events = [hold(0.2, 0.21, 0.212), hold(0.2, 0.3, 0.31, battle=True), hold(0.2, 0.3, 0.22),
              {"k": "position_read", "followed": [0.3, 0.5], "read": [0.31, 0.5], "battle": False}]
    assert walk_scales.measured(events) == []
