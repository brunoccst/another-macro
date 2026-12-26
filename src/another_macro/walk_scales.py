"""Measured walk scales per map, from the `position_read` events of run trails.

Each event gives where a hold started, where the macro followed it to and where the party was then read, with
the map scale the hold used. Read distance over followed distance, times that scale, is what `walk_scale` should be.
"""

from __future__ import annotations

from statistics import median

# a hold followed for less than this (map widths) is too short to tell a scale from
MIN_WALK = 0.015
# a ratio outside this is a wall, a misread or a stop, not the map's scale
RATIOS = (0.55, 1.4)


def measured(events: list[dict], macro: str = "") -> list[dict]:
    """One entry per map of a trail with a usable hold: macro, map, the scale the run used and the measured ones."""
    name = macro or next((e.get("macro", "") for e in events if e.get("k") == "start"), "")
    rows: dict = {}
    current = None
    for e in events:
        if e.get("k") == "leg":
            current = e.get("map")
        if e.get("k") != "position_read" or e.get("battle") or "from" not in e:
            continue
        followed = e["followed"][0] - e["from"][0]
        if abs(followed) < MIN_WALK:
            continue
        ratio = (e["read"][0] - e["from"][0]) / followed
        if not RATIOS[0] <= ratio <= RATIOS[1]:
            continue
        row = rows.setdefault((name, current), {"macro": name, "map": current, "used": e["scale"], "values": []})
        row["values"].append(e["scale"] * ratio)
    return list(rows.values())


def render(rows: list[dict]) -> str:
    """One line per macro and map over all trails: the median measured scale and how many holds it rests on."""
    merged: dict = {}
    for r in rows:
        m = merged.setdefault((r["macro"], str(r["map"])), {"used": r["used"], "values": []})
        m["used"] = r["used"]
        m["values"] += r["values"]
    if not merged:
        return "no hold long enough to measure a scale from\n"
    return "".join(
        f"{macro} map {n}: walk_scale {median(m['values']):.2f} from {len(m['values'])} holds (the last run used {m['used']:.2f})\n"
        for (macro, n), m in sorted(merged.items())
    )


def main(args) -> int:
    from .trail_fix import load

    rows: list[dict] = []
    for t in args.trails:
        rows += measured(load(t), args.macro or "")
    print(render(rows), end="")
    return 0
