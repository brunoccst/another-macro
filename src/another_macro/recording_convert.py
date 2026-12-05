"""Turn a recording of a dungeon map played by hand into a draft of the map's `dungeon:` data.

The recorder (macro-forge, `core/docs/recording.md`) keeps the user's touches, a frame every 0.5 s,
the "Obtained ..." banner lines and the area map views on the phone. Claude reads one recording
with `read_recording` and saves the JSON outside the repository; this module reads that file and
makes the layout a map needs (fields: docs/dungeon-data.md), with the rules in
docs/recording-conversion.md:

    another-macro dungeon-from-recording /tmp/<name>/recording.json --arrival 0.12 0.45 [--exit X Y]

The party's position is worked out from the holds with `walk.yaml` (and the map's `walk_scale`).
It is an estimate that drifts a little per hold (battles stop the party, walls stop it, the hold
time of a recording is from the press): the draft is checked against the recorded area map views
and fixed with one check run, and the item spots stay where a banner appeared.
"""
from __future__ import annotations

import importlib.util
import json
import re
import sys
from dataclasses import dataclass, field
from pathlib import Path

import yaml

from .dungeon_routes import WalkTable

ROOT = Path(__file__).resolve().parents[2]
RULES = Path(__file__).resolve().parent / "scenarios" / "another_dungeon" / "templates" / "recording_rules.yaml"
_TOOL = ROOT / "core" / "tools" / "macroforge_recording.py"
if not _TOOL.is_file():
    raise ImportError(f"{_TOOL} is missing: run `git submodule update --init` (and bump core to a version with the recorder)")
_spec = importlib.util.spec_from_file_location("macroforge_recording", _TOOL)
split = importlib.util.module_from_spec(_spec)
sys.modules.setdefault("macroforge_recording", split)
_spec.loader.exec_module(split)

# a stop is the same one if a banner shows again this close (in area-map units) to the one before
SAME_STOP = 0.012


@dataclass
class Draft:
    arrival: tuple[float, float]
    exit: tuple[float, float] | None
    rows: dict[int, list[float]]            # row -> [min x, max x] walked
    links: list[tuple[float, int, int]]     # (x, row from, row to)
    stops: dict[str, list[tuple[float, int, float]]] = field(default_factory=dict)  # kind -> (x, row, banner s)
    banners: list[str] = field(default_factory=list)
    notes: list[str] = field(default_factory=list)
    row_step: float = 0.12

    def y(self, row: int) -> float:
        return round(self.arrival[1] + row * self.row_step, 4)

    def as_map(self, name: str) -> dict:
        out: dict = {"names": [name]}
        out["segs"] = [[self.y(r), round(lo, 4), round(hi, 4)] for r, (lo, hi) in sorted(self.rows.items(), key=lambda kv: self.y(kv[0]))]
        if self.links:
            out["links"] = [[round(x, 4), self.y(a), self.y(b)] for x, a, b in self.links]
        out["arrival"] = [round(self.arrival[0], 4), round(self.arrival[1], 4)]
        if self.exit:
            out["exit"] = [round(self.exit[0], 4), round(self.exit[1], 4)]
        for kind in ("chests", "sparkles", "fish", "jars"):
            spots = self.stops.get(kind)
            if spots:
                out[kind] = [[round(x, 4), self.y(r)] for x, r, _ in spots]
        return out


def rules(path: Path = RULES) -> dict:
    return yaml.safe_load(path.read_text(encoding="utf-8")) or {}


def _kind(text: str, after_tap: bool, rl: dict) -> str:
    low = text.lower()
    for kind in ("fish", "jars"):
        if any(re.search(p, low) for p in rl.get(kind, [])):
            return kind
    return "chests" if after_tap else "sparkles"


def _parse_token(tok: str) -> tuple[bool, str, int | None]:
    """"+U 400" -> (turn made while walking, "U", 400); "+D" -> (True, "D", None)."""
    turn = tok.startswith("+")
    parts = tok.lstrip("+").split()
    return turn, parts[0], int(parts[1]) if len(parts) > 1 else None


def convert(rec, arrival: tuple[float, float], *, walk_scale: float = 1.0, row_step: float = 0.12,
            exit_at: tuple[float, float] | None = None, table: WalkTable | None = None, rl: dict | None = None) -> Draft:
    """The map draft from a recording ([rec] from macroforge_recording.parse/load)."""
    table = (table or WalkTable.load()).scaled(walk_scale)
    rl = rules() if rl is None else rl
    x, row = arrival[0], 0
    d = Draft(arrival=arrival, exit=exit_at, rows={0: [x, x]}, links=[], row_step=row_step)
    after_tap = False
    last_move_end = 0
    skipped = 0

    def walked(to_x: float):
        nonlocal x
        x = round(to_x, 4)
        lo, hi = d.rows.setdefault(row, [x, x])
        d.rows[row] = [min(lo, x), max(hi, x)]

    def link(direction: str):
        nonlocal row
        new = row + (-1 if direction == "U" else 1)
        d.rows.setdefault(new, [x, x])
        d.rows[new] = [min(d.rows[new][0], x), max(d.rows[new][1], x)]
        d.links.append((round(x, 4), row, new))
        row = new

    for item in split.timeline(rec):
        if item["type"] == "map_view":
            d.notes.append(f"area map open at {item['t'] / 1000:.1f}s: check the layout against it (read_recording map_view)")
            continue
        if item["type"] == "banner":
            kind = _kind(item["text"], after_tap, rl)
            spots = d.stops.setdefault(kind, [])
            if not any(abs(sx - x) < SAME_STOP and sr == row for sx, sr, _ in spots):
                spots.append((x, row, item["t"] / 1000))
                d.banners.append(f"{item['t'] / 1000:.1f}s {item['text']!r} -> {kind} at x {x:.4f}, row {row}")
            continue
        kind, tokens = item["kind"], item["tokens"]
        last_move_end = item["t"] + item["dur_ms"]
        after_tap = kind == "tap"
        if kind == "walk":
            for tok in tokens:
                turn, dr, ms = _parse_token(tok)
                if dr in "RL" and ms:
                    # a turn made while walking keeps its speed: no ramp-up
                    dist = table.distance(ms + 1000) - table.distance(1000) if turn else table.distance(ms)
                    walked(x + (dist if dr == "R" else -dist))
                elif dr in "UD":
                    link(dr)
        elif kind == "flick":
            link(item["direction"])
        elif kind in ("swipe", "long_press"):
            skipped += 1
    if skipped:
        d.notes.append(f"{skipped} swipes/long presses were not walks and were left out")
    if d.exit is None:
        d.exit = (x, d.y(row))
        d.notes.append("exit = where the recording ended; pass --exit X Y if it ended elsewhere")
    d.notes.append(f"streets' y = arrival y + row * {row_step}: read the real rows off the area map views and fix them")
    d.notes.append(f"positions come from the holds (walk.yaml, walk_scale {walk_scale}): drift is likely, fix with one check run")
    return d


def render(d: Draft, name: str) -> str:
    """The map as a YAML list item for a macro's dungeon: maps, with the draft's notes as comments."""
    body = yaml.safe_dump([d.as_map(name)], sort_keys=False, default_flow_style=None, width=100)
    notes = "".join(f"# {n}\n" for n in d.notes + d.banners)
    return notes + body


def main(args) -> int:
    rec = split.load(args.recording)
    d = convert(rec, tuple(args.arrival), walk_scale=args.walk_scale, row_step=args.row_step,
                exit_at=tuple(args.exit) if args.exit else None)
    print(render(d, args.name))
    return 0
