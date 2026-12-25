"""Fallbacks of a run trail -> a draft of the spots to fix (`another-macro fix-from-trail`).

A trail (macro-forge docs/recording.md, saved from the connector's `read_trail`, plain or gzipped
JSON lines; keep it outside the repository) holds every fallback the run made: where the macro left its
fixed path and looked around. This reads them and writes, for each spot, a draft of what to fix:

    another-macro fix-from-trail trail.jsonl [more trails ...]

Per fallback key: how often, the macro, the dungeon and map, the spot it was meant for (its fields),
and where the run really was right after it (the next leg end, pickup or arrival), so the stored
chest, exit, junction or cat spot can be corrected. It writes a draft for review, never into the
macro files: the corrected values are then added to the macro's `dungeon:` block, the cat spot list
or the teleport place list by a person or a thread, and a run of the fixed path closes the fallback.
"""
from __future__ import annotations

import gzip
import json
from pathlib import Path

from . import dungeon_routes


def load(path) -> list[dict]:
    p = Path(path)
    opener = gzip.open if p.suffix == ".gz" else open
    out = []
    with opener(p, "rt", encoding="utf-8") as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            try:
                out.append(json.loads(line))
            except ValueError:
                continue
    return out


def draft(events: list[dict], macro: str = "") -> list[dict]:
    """The fallbacks of one trail, with where the run was right after each (None when nothing followed)."""
    start = next((e for e in events if e.get("k") == "start"), {})
    name = macro or start.get("macro", "")
    rows = []
    for i, e in enumerate(events):
        if e.get("k") != "fallback":
            continue
        found = None
        for nxt in events[i + 1:]:
            k = nxt.get("k")
            if k == "leg_end" and nxt.get("pos"):
                found = {"after": "leg_end", "map": nxt.get("map"), "pos": nxt["pos"]}
                break
            if k in ("pickup", "arrival", "exit"):
                found = {"after": k, **{x: nxt[x] for x in ("map", "items", "title", "exit") if x in nxt}}
                break
        fields = {k: v for k, v in e.items() if k not in ("t", "k", "what", "key")}
        rows.append({"macro": name, "what": e.get("what"), "key": e.get("key", e.get("what")), "at_ms": e.get("t"),
                     "fields": fields, "found": found})
    return rows


def merge(rows: list[dict]) -> list[dict]:
    """The same fallback over runs becomes one entry with a count; most often first."""
    by: dict[tuple, dict] = {}
    for r in rows:
        k = (r["macro"], r["key"])
        if k in by:
            by[k]["runs"] += 1
            by[k]["found"] = r["found"] or by[k]["found"]
        else:
            by[k] = {**r, "runs": 1}
    return sorted(by.values(), key=lambda r: -r["runs"])


def render(entries: list[dict]) -> str:
    if not entries:
        return "no fallbacks in these trails: nothing to fix\n"
    lines = ["# Draft: spots to fix from run trails (review before changing any macro, cat spot or place list)"]
    for e in entries:
        lines.append(f"- macro: {e['macro']}")
        lines.append(f"  spot: {json.dumps(e['key'])}")
        lines.append(f"  runs: {e['runs']}")
        lines.append(f"  fields: {json.dumps(e['fields'], sort_keys=True)}")
        lines.append(f"  found_next: {json.dumps(e['found'], sort_keys=True)}")
    return "\n".join(lines) + "\n"


# --- the first runs of unchecked maps -------------------------------------------------------
def fitted(m: dict, fit: list) -> dict:
    """A stored map's positions drawn where the phone drew them: fit = [zoom (about the middle), dx, dy], or
    [scale, dx, dy, y ratio] from the corner for a map in picture pixels (the values printed are screen fractions:
    store them without `units: picture`)."""
    scale, dx, dy, *ratio = fit
    center, ratio = (0.0, ratio[0]) if ratio else (0.5, 1.0)
    x = lambda v: round(center + scale * (v - center) + dx, 3)
    y = lambda v: round(center + scale * ratio * (v - center) + dy, 3)
    out = {}
    if "segs" in m:
        out["segs"] = [[y(a), x(b), x(c)] for a, b, c in m["segs"]]
    if "links" in m:
        out["links"] = [[x(a), y(b), y(c)] for a, b, c in m["links"]]
    if "slopes" in m:
        out["slopes"] = [[x(a), y(b), x(c), y(d)] for a, b, c, d in m["slopes"]]
    for k in ("chests", "horrors", "ways", "choice"):
        if k in m:
            out[k] = [[x(a), y(b)] for a, b in m[k]]
    for k in ("arrival", "exit"):
        if k in m:
            out[k] = [x(m[k][0]), y(m[k][1])]
    if m.get("units") != "picture" and abs(scale - 1) >= 0.01:
        out["walk_scale"] = round((m.get("walk_scale") or 1) * scale, 2)
    return out


def learned(events: list[dict], macro: str = "") -> list[dict]:
    """One entry per unchecked map a trail went through: the values to store, and what the run confirmed."""
    name = macro or next((e.get("macro", "") for e in events if e.get("k") == "start"), "")
    path = dungeon_routes.DUNGEONS / f"{name}.yaml"
    if not path.is_file():
        return []
    dungeons = {d["name"]: d for i, d in dungeon_routes.dungeons(path) if "/" not in i}
    # a route's maps follow the shared ones: the route the run took is in its line-up events
    taken = next((e["route"] for e in events if e.get("route")), None)
    for k, d in dungeons.items():
        route = (d.get("routes") or {}).get(taken)
        if route:
            dungeons[k] = {**d, "maps": d["maps"] + route["maps"]}
    maps: dict[tuple, dict] = {}
    for e in events:
        if e.get("k") not in ("fit", "stop", "exit_taken", "boss_spot") or e.get("dungeon") not in dungeons:
            continue
        n = int(e["map"])
        row = maps.setdefault((e["dungeon"], n), {"macro": name, "map": n, "stops": [], "values": None, "lined_up": None})
        if e["k"] == "fit":
            row["title"] = e.get("title")
            row["party_at_arrival"] = e.get("party")
            row["lined_up"] = bool(e.get("fit"))
            if e.get("fit"):
                row["values"] = fitted(dungeons[e["dungeon"]]["maps"][n - 1], e["fit"])
        elif e["k"] == "stop":
            row["stops"].append({"target": e.get("target"), "opened": e.get("opened"), "party": e.get("party"),
                                  **({"party_from": e["party_from"]} if e.get("party_from") else {})})
        else:
            row[e["k"]] = e.get("party")
            if e.get("party_from"):
                row[e["k"] + "_from"] = e["party_from"]
    return [maps[k] for k in sorted(maps)]


def render_learned(rows: list[dict]) -> str:
    """What the first runs saw, as values to check against the macro's `dungeon:` block and the page."""
    if not rows:
        return ""
    lines = ["# Draft: unchecked maps as the runs saw them (check before storing; then drop the map's `unchecked: true`)"]
    for r in rows:
        lines.append(f"- macro: {r['macro']}")
        for k in ("map", "title", "lined_up", "party_at_arrival", "exit_taken", "exit_taken_from", "boss_spot"):
            if k in r:
                lines.append(f"  {k}: {json.dumps(r[k])}")
        for st in r["stops"]:
            lines.append(f"  stop: {json.dumps(st)}")
        for k, v in (r["values"] or {}).items():
            lines.append(f"  {k}: {json.dumps(v)}")
    return "\n".join(lines) + "\n"


# --- ways found through the doors of free maps -----------------------------------------------
def ways(events: list[dict], macro: str = "") -> list[dict]:
    """The `way_found` events of one trail: which door of which free map leads where."""
    name = macro or next((e.get("macro", "") for e in events if e.get("k") == "start"), "")
    return [{"macro": name, "dungeon": e.get("dungeon"), "map": e.get("map"), "at": e.get("door"), "to": e.get("to")}
            for e in events if e.get("k") == "way_found"]


def render_ways(rows: list[dict]) -> str:
    """The `doors:` values to store, one line per door (the last run wins)."""
    if not rows:
        return ""
    last = {(r["macro"], r["map"], json.dumps(r["at"])): r for r in rows}
    lines = ["# Draft: ways found through free maps' doors (store each as the door's `to:` in the map's `doors:`)"]
    for r in last.values():
        lines.append(f"- macro: {r['macro']}")
        lines.append(f"  map: {json.dumps(r['map'])}")
        lines.append(f"  door: {{at: {json.dumps(r['at'])}, to: {json.dumps(r['to'])}}}")
    return "\n".join(lines) + "\n"


def main(args) -> int:
    rows, maps, found = [], [], []
    for t in args.trails:
        events = load(t)
        rows += draft(events, args.macro or "")
        maps += learned(events, args.macro or "")
        found += ways(events, args.macro or "")
    print(render(merge(rows)), end="")
    print(render_learned(maps), end="")
    print(render_ways(found), end="")
    return 0
