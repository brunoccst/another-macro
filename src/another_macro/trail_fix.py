"""Fallbacks of a run trail -> a draft of the spots to fix (`another-macro fix-from-trail`).

A trail (macro-forge docs/run-trails.md, saved from the connector's `read_trail`, plain or gzipped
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


def main(args) -> int:
    rows = []
    for t in args.trails:
        rows += draft(load(t), args.macro or "")
    print(render(merge(rows)), end="")
    return 0
