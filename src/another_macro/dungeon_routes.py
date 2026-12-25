"""Deterministic walking routes for the Another Dungeons (`another-macro dungeon-routes`).

The app walks each dungeon map by a fixed list of moves instead of opening the area map
to look where the party is. This module makes those lists from the map layouts in each
`dungeon:` block of each dungeon macro (`dungeons/<macro>.yaml`, fields in docs/dungeon-data.md)
and the hold-time table in `walk.yaml`, and writes them into that block as each map's `path:`.

A path is a list of legs, one per stop: every chest and boss spot (`boss 1`, a dungeon
with several bosses), in the order that takes the least time, and then the exit. A leg is its target and its moves:

    - [chest 2, R 1180, U, L 2950]
    - [exit, R 4300]

A map with `horrors:` gets a second list, `horror_path:`, planned the same way with the Horrors
as extra stops (`horror 1`, ...). The macro walks it only when its option `hunt_horrors` is on;
`path:` stays the route without them.

A map with `sparkles:` also gets `path_no_sparkles:` (and `horror_path_no_sparkles:` with Horrors), planned
without the sparkle stops: the macro walks it when sparkles are not collected.

`R 1180` / `L 2950`: hold right/left for that many ms, starting from rest.
`U` / `D`: a quick flick up/down, which takes the stairs the party stands on.

The app (AnotherDungeon.kt / Route.kt) follows the moves. When a battle interrupts a
hold it converts the time already held to a distance with the same table, fights, and
holds the rest from rest again (the party is stopped after a battle).
"""
from __future__ import annotations

import bisect
import re
from dataclasses import dataclass, field, replace
from pathlib import Path

import yaml

DATA_DIR = Path(__file__).resolve().parent / "scenarios" / "another_dungeon" / "templates"
DUNGEONS = Path(__file__).resolve().parents[2] / "dungeons"
WALK = DATA_DIR / "walk.yaml"

ROW_TOL = 0.035  # same as AreaNav.ROW_TOL
LINK_TOL = 0.02  # a link's end is on a street within this much (AreaNav.route)
STAIRS_TOL = 0.006  # a flick takes the stairs only from about this close


@dataclass(frozen=True)
class Seg:
    y: float
    x1: float
    x2: float


@dataclass(frozen=True)
class Link:
    x: float
    y1: float
    y2: float


@dataclass(frozen=True)
class Slope:
    """A sloped street from (x1, y1), the end of one street, to (x2, y2), the start of another: walked by one sideways hold."""
    x1: float
    y1: float
    x2: float
    y2: float


@dataclass
class MapData:
    name: str
    segs: list[Seg]
    links: list[Link]
    chests: list[tuple[float, float]]
    arrival: tuple[float, float]
    exit: tuple[float, float] | None
    # items to pick up from the ground (green/blue sparks): stops planned together with the chests
    sparkles: list[tuple[float, float]] = field(default_factory=list)
    # fish to harpoon (fish icons on the area map) and bait jars to empty (jar icons): stops like the sparkles
    fish: list[tuple[float, float]] = field(default_factory=list)
    jars: list[tuple[float, float]] = field(default_factory=list)
    # Horrors to fight (a map can have several): stops of the separate `horror_path:`, walked only when the macro's `hunt_horrors` is on
    horrors: list[tuple[float, float]] = field(default_factory=list)
    # boss spots of a dungeon with several bosses: stops like the chests
    bosses: list[tuple[float, float]] = field(default_factory=list)
    # this area map's zoom against walk.yaml's: the same hold walks walk_scale times the table's distance on it
    walk_scale: float = 1.0
    slopes: list[Slope] = field(default_factory=list)
    # stairs that need an item the player owns, by item: a second path, `path_<item>:`, is planned with each item's
    item_links: dict[str, list[Link]] = field(default_factory=dict)


class WalkTable:
    """Hold time from rest <-> distance walked (piecewise linear, extrapolated past the end)."""

    def __init__(self, data: dict):
        self.ms = [float(v) for v in data["hold_ms"]]
        self.dist = [float(v) for v in data["distance"]]
        assert self.ms[0] == 0 and self.dist[0] == 0, "walk table must start at 0 ms / 0 distance"
        assert all(b > a for a, b in zip(self.ms, self.ms[1:])), "hold_ms must increase"
        assert all(b > a for a, b in zip(self.dist, self.dist[1:])), "distance must increase"
        self.beyond = float(data["beyond_per_s"])
        self.flick_ms = float(data.get("flick_ms", 2650))
        self.min_walk = float(data.get("min_walk", 0.003))
        self.wall_snap = float(data.get("wall_snap", 0.012))
        self.wall_margin = float(data.get("wall_margin", 0.008))

    def scaled(self, scale: float) -> "WalkTable":
        """The table for an area map drawn [scale] times as large as walk.yaml's (same holds, other distances)."""
        if scale == 1.0:
            return self
        return WalkTable({
            "hold_ms": self.ms, "distance": [d * scale for d in self.dist], "beyond_per_s": self.beyond * scale,
            "flick_ms": self.flick_ms, "min_walk": self.min_walk, "wall_snap": self.wall_snap, "wall_margin": self.wall_margin,
        })

    @classmethod
    def load(cls, path: Path = WALK) -> "WalkTable":
        return cls(yaml.safe_load(path.read_text()))

    def distance(self, ms: float) -> float:
        if ms <= 0:
            return 0.0
        if ms >= self.ms[-1]:
            return self.dist[-1] + (ms - self.ms[-1]) / 1000 * self.beyond
        i = bisect.bisect_right(self.ms, ms)
        m0, m1, d0, d1 = self.ms[i - 1], self.ms[i], self.dist[i - 1], self.dist[i]
        return d0 + (d1 - d0) * (ms - m0) / (m1 - m0)

    def hold_ms(self, distance: float) -> float:
        if distance <= 0:
            return 0.0
        if distance >= self.dist[-1]:
            return self.ms[-1] + (distance - self.dist[-1]) / self.beyond * 1000
        i = bisect.bisect_right(self.dist, distance)
        m0, m1, d0, d1 = self.ms[i - 1], self.ms[i], self.dist[i - 1], self.dist[i]
        return m0 + (m1 - m0) * (distance - d0) / (d1 - d0)


def dungeon_files(folder: Path = DUNGEONS) -> list[Path]:
    """The data files that carry a `dungeon:` block, by name (each is its macro's name)."""
    return [f for f in sorted(folder.glob("*.yaml")) if "dungeon" in (yaml.safe_load(f.read_text(encoding="utf-8")) or {})]


def dungeons(path: Path) -> list[tuple[str, dict]]:
    """A data file's dungeon, its other chest areas and its routes' own maps in file order: (id, data); an area's or route's id is "<macro>/<name>"."""
    d = yaml.safe_load(path.read_text(encoding="utf-8"))["dungeon"]
    out = [(path.stem, d)]
    out += [(f"{path.stem}/{a}", {**{k: v for k, v in d.items() if k != "areas"}, **area}) for a, area in (d.get("areas") or {}).items()]
    out += [(f"{path.stem}/{n}", {**{k: v for k, v in d.items() if k != "routes"}, "boss": r["boss"], "maps": r["maps"]})
            for n, r in (d.get("routes") or {}).items()]
    return out


def load_maps(path: Path | None = None) -> list[tuple[str, int, MapData | None, dict]]:
    """Every map of every dungeon (of one data file [path], or of all) in file order: (dungeon id, map index, layout or None, raw)."""
    out = []
    for f in [path] if path else dungeon_files():
        for did, d in dungeons(f):
            # (a map with `starts:` is followed by its starts, as the file lists them)
            for i, m in ((i, x) for i, m in enumerate(d["maps"]) for x in (m, *m.get("starts", []))):
                layout = None
                # (a layout without an arrival is walked by area-map looks: no fixed path)
                # (nor is one in picture pixels: the run places it first and plans the walk itself, or one done by fixed steps,
                # or one with "!" pairs, which only the phone's planner walks)
                if m.get("segs") and m.get("arrival") and m.get("units") != "picture" and not m.get("steps") and not m.get("warps"):
                    layout = MapData(
                        name=m["names"][0],
                        segs=[Seg(*s) for s in m["segs"]],
                        links=[Link(*ln) for ln in m.get("links", [])],
                        chests=[tuple(c) for c in m.get("chests", [])],
                        arrival=tuple(m["arrival"]),
                        exit=tuple(m["exit"]) if m.get("exit") else None,
                        sparkles=[tuple(c) for c in m.get("sparkles", [])],
                        fish=[tuple(c) for c in m.get("fish", [])],
                        jars=[tuple(c) for c in m.get("jars", [])],
                        horrors=[tuple(c) for c in m.get("horrors", [])],
                        bosses=[tuple(c) for c in m.get("bosses", [])],
                        walk_scale=float(m.get("walk_scale") or 1.0),
                        slopes=[Slope(*s) for s in m.get("slopes", [])],
                        item_links={i: [Link(*ln) for ln in v] for i, v in m.get("item_links", {}).items()},
                    )
                out.append((did, i, layout, m))
    return out


# --- the street graph ------------------------------------------------------------------
def seg_of(m: MapData, p: tuple[float, float]) -> Seg | None:
    """The street a point is on (same rule as AreaNav.segOf)."""
    near = [s for s in m.segs if abs(s.y - p[1]) < ROW_TOL * 1.5 and s.x1 - 0.04 < p[0] < s.x2 + 0.04]
    return min(near, key=lambda s: abs(s.y - p[1]) + max(0.0, s.x1 - p[0], p[0] - s.x2), default=None)


def road(m: MapData, s: Seg) -> list[Seg]:
    """[s] and every street joined to it by slopes, west to east (AreaNav.Layout.road)."""
    out = [s]
    for a in out:  # grows while it is read
        for k in m.slopes:
            for end, other in (((k.x1, k.y1), (k.x2, k.y2)), ((k.x2, k.y2), (k.x1, k.y1))):
                here = a.x2 if end == (k.x1, k.y1) else a.x1
                if abs(a.y - end[1]) >= LINK_TOL or abs(here - end[0]) >= LINK_TOL:
                    continue
                for b in m.segs:
                    there = b.x1 if end == (k.x1, k.y1) else b.x2
                    if b not in out and abs(b.y - other[1]) < LINK_TOL and abs(there - other[0]) < LINK_TOL:
                        out.append(b)
    return sorted(out, key=lambda b: b.x1)


def span(m: MapData, s: Seg) -> tuple[float, float]:
    """How far west and east a hold on [s] can walk."""
    r = road(m, s)
    return min(b.x1 for b in r), max(b.x2 for b in r)


def y_at(m: MapData, s: Seg, x: float) -> float:
    """The height of [s]'s road at [x]: a street's row, or along a slope between two."""
    r = road(m, s)
    for b in r:
        if b.x1 <= x <= b.x2:
            return b.y
    for a, b in zip(r, r[1:]):
        if a.x2 < x < b.x1:
            return a.y + (b.y - a.y) * (x - a.x2) / (b.x1 - a.x2)
    return s.y


def _link_segs(m: MapData, ln: Link) -> tuple[Seg, Seg] | None:
    def on(y):
        return next((s for s in m.segs if abs(s.y - y) < LINK_TOL and s.x1 - LINK_TOL <= ln.x <= s.x2 + LINK_TOL), None)

    a, b = on(ln.y1), on(ln.y2)
    return (a, b) if a and b else None


def _route(m: MapData, t: WalkTable, a: tuple[float, float], b: tuple[float, float]) -> tuple[float, list]:
    """Fastest way a -> b: (time in ms, moves). Moves: ("walk", x) or ("climb", up)."""
    sa, sb = seg_of(m, a), seg_of(m, b)
    if sa is None or sb is None:
        raise ValueError(f"{m.name}: {a if sa is None else b} is on no street")
    clamp = lambda s, x: min(max(x, span(m, s)[0]), span(m, s)[1])
    nodes = [(sa, clamp(sa, a[0])), (sb, clamp(sb, b[0]))]
    climbs: dict[tuple[int, int], bool] = {}
    for ln in m.links:
        ends = _link_segs(m, ln)
        if not ends:
            continue
        nodes += [(ends[0], ln.x), (ends[1], ln.x)]
        i, j = len(nodes) - 2, len(nodes) - 1
        climbs[(i, j)] = ends[1].y < ends[0].y
        climbs[(j, i)] = ends[0].y < ends[1].y
    n = len(nodes)
    inf = float("inf")
    dist, prev, done = [inf] * n, [-1] * n, [False] * n
    dist[0] = 0.0
    for _ in range(n):
        u = min((k for k in range(n) if not done[k]), key=lambda k: dist[k], default=None)
        if u is None or dist[u] == inf:
            break
        done[u] = True
        for v in range(n):
            if done[v]:
                continue
            if (u, v) in climbs:
                w = t.flick_ms
            elif nodes[v][0] in road(m, nodes[u][0]):
                w = t.hold_ms(abs(nodes[u][1] - nodes[v][1]))
            else:
                continue
            if dist[u] + w < dist[v]:
                dist[v], prev[v] = dist[u] + w, u
    if dist[1] == inf:
        raise ValueError(f"{m.name}: no way from {a} to {b}")
    path, c = [], 1
    while c != -1:
        path.append(c)
        c = prev[c]
    path.reverse()
    moves: list = []
    for u, v in zip(path, path[1:]):
        if (u, v) in climbs:
            moves.append(("climb", climbs[(u, v)]))
        elif moves and moves[-1][0] == "walk":
            moves[-1] = ("walk", nodes[v][1])  # one hold along a street, not two
        else:
            moves.append(("walk", nodes[v][1]))
    return dist[1], moves


# --- following moves (the same rules the app uses to know where it is) -------------------
def walk(m: MapData, t: WalkTable, pos: tuple[float, float], right: bool, ms: float) -> tuple[float, float]:
    """Where a hold from rest ends: the distance from the table, stopped by the street's end."""
    s = seg_of(m, pos)
    if s is None:
        raise ValueError(f"{m.name}: {pos} is on no street")
    lo, hi = span(m, s)
    x = min(max(pos[0] + (1 if right else -1) * t.distance(ms), lo), hi)
    return (x, y_at(m, s, x))


def flick(m: MapData, pos: tuple[float, float], up: bool) -> tuple[float, float]:
    """Take the stairs at pos going up/down; ValueError if there are none that close."""
    s = seg_of(m, pos)
    for ln in m.links:
        ends = _link_segs(m, ln)
        if not ends or abs(ln.x - pos[0]) > STAIRS_TOL:
            continue
        for here, there in (ends, ends[::-1]):
            if here == s and (there.y < here.y) == up:
                return (ln.x, there.y)
    raise ValueError(f"{m.name}: no stairs {'up' if up else 'down'} at x={pos[0]:.3f} y={pos[1]:.3f}")


def run_steps(m: MapData, t: WalkTable, pos: tuple[float, float], steps: list[str]) -> tuple[float, float]:
    for st in steps:
        kind, _, arg = st.partition(" ")
        if kind in ("R", "L"):
            pos = walk(m, t, pos, kind == "R", float(arg))
        elif kind in ("U", "D"):
            pos = flick(m, pos, kind == "U")
        else:
            raise ValueError(f"unknown step '{st}'")
    return pos


# --- planning ---------------------------------------------------------------------------
def _leg_steps(m: MapData, t: WalkTable, pos, target, moves) -> tuple[list[str], tuple[float, float]]:
    steps: list[str] = []
    for k, mv in enumerate(moves):
        if mv[0] == "climb":
            steps.append("U" if mv[1] else "D")
            pos = flick(m, pos, mv[1])
            continue
        x = mv[1]
        last = k == len(moves) - 1
        s = seg_of(m, pos)
        d = x - pos[0]
        if last and s is not None:
            # the stop is by the street's end: hold into the wall, which leaves the party exactly there
            end = span(m, s)[1 if d > 0 else 0]
            if abs(end - x) <= t.wall_snap and abs(end - pos[0]) > t.min_walk:
                d = end - pos[0] + (t.wall_margin if d > 0 else -t.wall_margin)
        if abs(d) < t.min_walk:
            continue
        ms = int(round(t.hold_ms(abs(d)) / 10.0)) * 10
        steps.append(f"{'R' if d > 0 else 'L'} {ms}")
        pos = walk(m, t, pos, d > 0, ms)
    return steps, pos


def plan(m: MapData, t: WalkTable, horrors: bool = False, sparkles: bool = True) -> list[list[str]]:
    """The fastest order through every chest (and sparkle, fish, jar; with [horrors] also the Horrors) to the exit, as legs [target, step, step...]. Without [sparkles] their stops are left out."""
    stops = [(f"chest {i + 1}", c) for i, c in enumerate(m.chests)] + [(f"sparkle {i + 1}", p) for i, p in enumerate(m.sparkles if sparkles else [])]
    stops += [(f"fish {i + 1}", p) for i, p in enumerate(m.fish)] + [(f"jar {i + 1}", p) for i, p in enumerate(m.jars)]
    if horrors:
        stops += [(f"horror {i + 1}", p) for i, p in enumerate(m.horrors)]
    stops += [(f"boss {i + 1}", p) for i, p in enumerate(m.bosses)]
    # exact search over subsets of stops (cost of every hop worked out once); of all cheapest orders the one
    # that is first in stop order is taken, so a plan only changes when a cheaper order exists
    n = len(stops)
    pts = [m.arrival] + [p for _, p in stops]
    hop = [[_route(m, t, pts[i], pts[j + 1])[0] if i != j + 1 else 0.0 for j in range(n)] for i in range(n + 1)]
    tail = [_route(m, t, pts[i + 1], m.exit)[0] if m.exit else 0.0 for i in range(n)]
    full = (1 << n) - 1
    rest: dict[tuple[int, int], float] = {}  # (stops done, last stop) -> cheapest cost still to pay
    for mask in range(full, -1, -1):
        for last in range(-1, n):
            if last >= 0 and not mask >> last & 1:
                continue
            if mask == full:
                rest[mask, last] = tail[last] if last >= 0 else (_route(m, t, m.arrival, m.exit)[0] if m.exit else 0.0)
                continue
            rest[mask, last] = min(hop[last + 1][j] + rest[mask | 1 << j, j] for j in range(n) if not mask >> j & 1)
    order, mask, last = [], 0, -1
    while mask != full:
        goal = rest[mask, last]
        j = next(j for j in range(n) if not mask >> j & 1 and abs(hop[last + 1][j] + rest[mask | 1 << j, j] - goal) < 1e-6)
        order.append(j)
        mask, last = mask | 1 << j, j
    legs, pos = [], m.arrival
    targets = [stops[i] for i in order] + ([("exit", m.exit)] if m.exit else [])
    for name, goal in targets:
        _, moves = _route(m, t, pos, goal)
        steps, pos = _leg_steps(m, t, pos, goal, moves)
        legs.append([name, *steps])
    return legs


def path_time_s(m: MapData, t: WalkTable, legs: list[list[str]]) -> float:
    ms = 0.0
    for leg in legs:
        for st in leg[1:]:
            kind, _, arg = st.partition(" ")
            ms += float(arg) if kind in ("R", "L") else t.flick_ms
    return ms / 1000


# --- writing them into the macro files ----------------------------------------------------
_MAP_START = re.compile(r"^( *)- names:")
_GENERATED = "# generated by `another-macro dungeon-routes"
_PATH_KEYS = ("path", "horror_path", "path_no_sparkles", "horror_path_no_sparkles")


def _format_path(legs: list[list[str]], t: WalkTable, m: MapData, pad: str, key: str = "path") -> list[str]:
    what = " with the Horrors" if key.startswith("horror_path") else ""
    what += ", without the sparkles" if key.endswith("_no_sparkles") else ""
    lines = [f"{pad}{_GENERATED} --write` (~{path_time_s(m, t, legs):.0f}s of walking{what})\n", f"{pad}{key}:\n"]
    lines += [f"{pad}  - [{', '.join(leg)}]\n" for leg in legs]
    return lines


def render(path: Path, table: WalkTable | None = None) -> str:
    """The macro file [path] with every mapped map's `path:` (re)generated; the rest kept as written."""
    t = table or WalkTable.load()
    maps = load_maps(path)
    lines = path.read_text(encoding="utf-8").splitlines(keepends=True)
    starts = [i for i, ln in enumerate(lines) if _MAP_START.match(ln)]
    assert len(starts) == len(maps), f"{path.name}: every map entry must start with '- names:'"
    out: list[str] = lines[: starts[0]]
    for k, (did, idx, m, _) in enumerate(maps):
        pad = " " * (len(_MAP_START.match(lines[starts[k]]).group(1)) + 2)  # the map's keys
        # the map's block: its first line and every line indented further than its "- "
        end = starts[k] + 1
        nxt = starts[k + 1] if k + 1 < len(starts) else len(lines)
        while end < nxt and (lines[end].startswith(pad) or lines[end].strip() == ""):
            end += 1
        # keep the blank lines that trail it with what follows
        while end > starts[k] + 1 and lines[end - 1].strip() == "":
            end -= 1
        kept, skipping = [], False
        for ln in lines[starts[k] : end]:
            items = tuple(f"path_{i}" for i in (m.item_links if m else ()))
            keys = tuple(pad + k + ":" for k in _PATH_KEYS + items)
            if ln.startswith((*keys, pad + _GENERATED)):
                skipping = ln.startswith(keys)
                continue
            if skipping and (ln.startswith(pad + "  ") or ln.startswith(pad + "#")):
                continue
            skipping = False
            kept.append(ln)
        if m is not None:
            mt = t.scaled(m.walk_scale)
            kept += _format_path(plan(m, mt), mt, m, pad)
            for item, links in m.item_links.items():
                if m.horrors or m.sparkles:
                    raise ValueError(f"{did} {m.name}: item stairs on a map with Horrors or sparkles are not planned yet")
                kept += _format_path(plan(replace(m, links=m.links + links), mt), mt, m, pad, f"path_{item}")
            if m.horrors:
                kept += _format_path(plan(m, mt, horrors=True), mt, m, pad, "horror_path")
            if m.sparkles:
                kept += _format_path(plan(m, mt, sparkles=False), mt, m, pad, "path_no_sparkles")
                if m.horrors:
                    kept += _format_path(plan(m, mt, horrors=True, sparkles=False), mt, m, pad, "horror_path_no_sparkles")
        out += kept + lines[end:nxt]
    return "".join(out)


def main(write: bool = False, check: bool = False) -> int:
    t = WalkTable.load()
    stale = []
    for f in dungeon_files():
        new = render(f, t)
        for did, idx, m, _ in load_maps(f):
            if m is None:
                print(f"{did} map {idx + 1}: no layout (swept at run time)")
                continue
            mt = t.scaled(m.walk_scale)
            legs = plan(m, mt)
            print(f"{did} map {idx + 1} ({m.name}), ~{path_time_s(m, mt, legs):.1f}s of walking:")
            for leg in legs:
                print(f"  {leg[0]}: {', '.join(leg[1:]) or '(already there)'}")
            if m.horrors:
                hl = plan(m, mt, horrors=True)
                print(f"  with the Horrors, ~{path_time_s(m, mt, hl):.1f}s of walking:")
                for leg in hl:
                    print(f"    {leg[0]}: {', '.join(leg[1:]) or '(already there)'}")
        if new != f.read_text(encoding="utf-8"):
            stale.append(f)
            if write:
                f.write_text(new, encoding="utf-8")
                print(f"wrote {f}")
    if check and stale:
        print(f"paths out of date in {', '.join(f.name for f in stale)}: run `another-macro dungeon-routes --write`")
        return 1
    return 0
