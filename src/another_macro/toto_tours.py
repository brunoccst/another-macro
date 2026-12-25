"""Stored tours of the Toto Theater World's two movie worlds (`python -m another_macro.toto_tours`).

The spots of the medal and chest missions are the same every run (docs/knowledge-base/dungeons/toto-theater-world.md),
so the party walks stored moves to them. This module computes those moves from each world's street graph (the map's `segs:` and
`links:` in macros/dungeon/toto-theater-world.yaml) and prints the `legs:` of its tours.

A move list is the format of the dungeon data's `known_legs:`: `W x` walk to x, `D x` / `U x` climb down / up at x.
"""
from __future__ import annotations

import itertools
import sys
from dataclasses import dataclass, field
from pathlib import Path

import yaml

from .dungeon_routes import DUNGEONS, ROW_TOL, Link, MapData, Seg

FILE = DUNGEONS / "toto-theater-world.yaml"
FACTORY = "Secret Factory"

# the medal spots (docs/knowledge-base/dungeons/toto-theater-world.md: 6, of which F is read from the wiki's map only) with the side of the
# street end the sparkle shows on (1 right, -1 left), and the chest sacks of the area map: positions on the phone's area map
MEDAL_SPOTS = {"A": ((0.660, 0.403), 1), "B": ((0.464, 0.467), -1), "C": ((0.520, 0.790), -1), "D": ((0.429, 0.659), -1), "E": ((0.341, 0.337), -1), "F": ((0.660, 0.659), 1)}
CHEST_SPOTS = {"a": ((0.348, 0.143), 0), "b": ((0.496, 0.208), 0), "c": ((0.455, 0.337), 0), "d": ((0.438, 0.401), 0), "e": ((0.422, 0.530), 0),
               "f": ((0.348, 0.659), 0), "g": ((0.504, 0.659), 0), "h": ((0.634, 0.853), 0)}
# the Mimic hunt: every triangle spot of the area map (a Mimic can be any of them and moves from run to run), and the enemy mission: every field-enemy spot (white star with "!")
MIMIC_SPOTS = {f"t{k}": (p, 0) for k, p in enumerate([(0.406, 0.208), (0.479, 0.272), (0.594, 0.337), (0.537, 0.401), (0.586, 0.466), (0.544, 0.595), (0.447, 0.595), (0.618, 0.659), (0.561, 0.724), (0.569, 0.789)])}
ENEMY_SPOTS = {f"e{k}": (p, 0) for k, p in enumerate([(0.455, 0.208), (0.389, 0.272), (0.504, 0.337), (0.627, 0.466), (0.455, 0.530), (0.381, 0.595), (0.578, 0.595), (0.496, 0.724), (0.618, 0.789)])}
# the Horror mission: points of the streets the Horrors patrol (a fight comes where the party meets one)
HORROR_SPOTS = {f"r{k}": (p, 0) for k, p in enumerate([(0.620, 0.337), (0.634, 0.337), (0.416, 0.466), (0.447, 0.466), (0.592, 0.530)])}
# the hologram mission: the 4 hologram spots (the user, 2026-12-15; every other lone "!" is a blockage opened by a tool); one works per run (the log names each answer); walked like a hunt
HOLO_SPOTS = {f"h{k}": (p, 0) for k, p in enumerate([(0.561, 0.855), (0.439, 0.144), (0.659, 0.466), (0.341, 0.530)])}
# what stands on the Factory's streets (docs/knowledge-base/dungeons/toto-theater-world.md).
# BLOCKAGES: the lone "!" that are not holograms; a tool (the Sabre) opens them. The fastest walk goes through one when that is shortest (user,
# 2026-12-21): the leg then has an explicit clear step `X x` (walk to x, press the "!", answer the tool prompt) and pays OPEN_COST map widths.
# CHESTS: a chest sack stays in the street after it is opened (2026-12-21: the party stopped at x 0.418 in front of the sack at (0.422, 0.530)
# although its "!" was pressed), so a walk may end in front of one but never passes it.
BLOCKAGES = [(0.553, 0.272), (0.364, 0.466), (0.504, 0.466), (0.504, 0.595), (0.609, 0.595), (0.430, 0.724), (0.504, 0.401)]
# a field enemy (white star "!") and a Mimic triangle on a walked street are cleared the same way (a battle, or a "!" that shows only when it is there): an
# explicit `X x` step, its time in the cost (user 2026-12-21 / plan 2026-12-22: the stalls at an unmarked enemy or Mimic on row 0.789 were these)
FIELD_CLEARS = [p for p, _ in ENEMY_SPOTS.values()] + [p for p, _ in MIMIC_SPOTS.values()]
BLOCKAGES = BLOCKAGES + FIELD_CLEARS
OPENABLE = BLOCKAGES
OBSTACLES = [p for p, _ in CHEST_SPOTS.values()]
OPEN_COST = 0.15
# the distance within which an obstacle counts as the walk's own end (the party stands in front of it)
OBSTACLE_REACH = 0.005
# where the party stands after a statue's entry (measured on the phone for the north ones; the south ones: the statue's own spot until measured)
STATUE_AT = {"Northwest": (0.341, 0.272), "Northeast": (0.569, 0.272), "Southwest": (0.415, 0.724), "Southeast": (0.659, 0.724)}
STARTS = {"Northeast": (0.550, 0.274), "Northwest": (0.340, 0.272), "Southeast": (0.659, 0.724), "Southwest": (0.415, 0.724)}
# the tours whose spots are all walked in the order that is cheapest for the active ones (legs between every pair, both ways) and the hunts, whose
# stored order is the cheapest one per entry statue (`orders:`)
PAIR_TOURS = ("medal_tour", "chest_tour")
# the medal spots (names in MEDAL_SPOTS) the tour walks first without a look at the area map (`always:`): the ones runs found active. When
# they leave the mission short, the app takes one look and adds the other stored spots that show their icon
ALWAYS = {"medal_tour": ("A", "B", "C")}
# a hop from one warp statue to another costs this many map widths (the app's HOP_SAVES: a hop is taken when it saves more than this)
HOP_COST = 0.3
# the tours whose legs also reach the chest spots (the option all_chests mixes the chests into the mission's one route)
MIXED_TOURS = ("medal_tour", "mimic_tour", "enemy_tour", "horror_tour", "holo_tour")
BEGIN, END = "# BEGIN generated tours (python -m another_macro.toto_tours --write)", "# END generated tours"


@dataclass(frozen=True)
class World:
    """One movie world's tables: where its spots are, what stands on its streets and where its tours are stored."""

    name: str
    spots: dict                      # tour key -> {name: ((x, y), sparkle side)}
    openable: list                   # spots a walk goes through with a clear step `X x`
    obstacles: list                  # spots a walk may end at but never passes
    statue_at: dict                  # where the party stands at a statue
    starts: dict                     # where each statue's entry puts the party
    entries: dict                    # tour key -> the entry statue
    begin: str = BEGIN
    end: str = END
    area: str | None = None          # the dungeon's `areas:` key (None: its own maps)
    indent: int = 6
    always: dict = field(default_factory=dict)
    first_group: dict = field(default_factory=dict)   # tour key -> spot names walked before all others


TOUR_PREFIXES = (("medal_tour", "m"), ("chest_tour", "c"), ("mimic_tour", "t"), ("enemy_tour", "e"), ("horror_tour", "r"), ("holo_tour", "h"))

FACTORY_WORLD = World(
    name=FACTORY,
    spots={"medal_tour": MEDAL_SPOTS, "chest_tour": CHEST_SPOTS, "mimic_tour": MIMIC_SPOTS, "enemy_tour": ENEMY_SPOTS,
           "horror_tour": HORROR_SPOTS, "holo_tour": HOLO_SPOTS},
    openable=OPENABLE, obstacles=OBSTACLES, statue_at=STATUE_AT, starts=STARTS, always=ALWAYS,
    entries={"medal_tour": "Northeast", "chest_tour": "Northwest", "mimic_tour": "Northwest", "enemy_tour": "Northwest",
             "horror_tour": "Northwest", "holo_tour": "Southeast"},
)

# The Magical Forest (spots and streets: docs/knowledge-base/dungeons/toto-theater-world.md, "Magical Forest map"), read from a picture of its
# area map: nothing is measured on the phone. A sparkle spot's side is the street end where it shows
FOREST = "Magical Forest"
FOREST_MEDALS = {"A": ((0.310, 0.241), -1), "B": ((0.493, 0.241), -1), "C": ((0.402, 0.499), 1), "D": ((0.587, 0.499), -1),
                 "E": ((0.504, 0.757), 1), "F": ((0.699, 0.757), 1)}


def _plain(prefix: str, points: list) -> dict:
    return {f"{prefix}{k}": (p, 0) for k, p in enumerate(points)}


FOREST_BAGS = _plain("s", [(0.597, 0.155), (0.300, 0.327), (0.443, 0.327), (0.546, 0.413), (0.433, 0.585), (0.372, 0.671), (0.546, 0.671), (0.402, 0.843)])
# the 4 triangles drawn raised like the sacks (chest spots that can hold a Mimic) and the 6 drawn on the street (poison mist)
FOREST_RAISED = _plain("u", [(0.423, 0.155), (0.617, 0.327), (0.699, 0.671), (0.607, 0.843)])
FOREST_MIST = _plain("v", [(0.638, 0.155), (0.351, 0.241), (0.556, 0.327), (0.382, 0.585), (0.484, 0.585), (0.658, 0.757)])
FOREST_ENEMIES = _plain("e", [(0.433, 0.241), (0.586, 0.241), (0.362, 0.413), (0.504, 0.413), (0.658, 0.413), (0.331, 0.585), (0.628, 0.585), (0.443, 0.671), (0.566, 0.757)])
FOREST_HOLOS = _plain("h", [(0.525, 0.155), (0.300, 0.499), (0.689, 0.499), (0.464, 0.843)])
FOREST_HORRORS = _plain("r", [(0.368, 0.327), (0.404, 0.327), (0.606, 0.671), (0.659, 0.671), (0.361, 0.757)])
FOREST_BLOCKAGES = [(0.505, 0.155), (0.638, 0.327), (0.403, 0.413), (0.586, 0.585), (0.351, 0.757), (0.484, 0.843)]
# True once a run shows that the mist opens with a tool: a walk then goes through it with a clear step. Until then it is a wall
FOREST_MIST_OPENS = False
_FOREST_STATUES = {"Northwest": (0.321, 0.155), "Northeast": (0.699, 0.155), "Southwest": (0.300, 0.843), "Southeast": (0.689, 0.843)}
_MIST = [p for p, _ in FOREST_MIST.values()]

FOREST_WORLD = World(
    name=FOREST,
    spots={"medal_tour": FOREST_MEDALS, "chest_tour": {**FOREST_BAGS, **FOREST_RAISED}, "mimic_tour": {**FOREST_RAISED, **FOREST_MIST},
           "enemy_tour": FOREST_ENEMIES, "horror_tour": FOREST_HORRORS, "holo_tour": FOREST_HOLOS},
    openable=FOREST_BLOCKAGES + [p for p, _ in FOREST_ENEMIES.values()] + (_MIST if FOREST_MIST_OPENS else []),
    obstacles=[p for p, _ in {**FOREST_BAGS, **FOREST_RAISED}.values()] + ([] if FOREST_MIST_OPENS else _MIST),
    statue_at=_FOREST_STATUES, starts=_FOREST_STATUES,
    entries={key: "Southwest" for key, _ in TOUR_PREFIXES},
    begin="# BEGIN generated Forest tours (python -m another_macro.toto_tours --write)", end="# END generated Forest tours",
    area="magical_forest", indent=10,
    first_group={"mimic_tour": tuple(FOREST_RAISED)},
)
WORLDS = {w.name: w for w in (FACTORY_WORLD, FOREST_WORLD)}


def cut_gaps(segs: list[Seg], links: list[Link], gaps: list) -> list[Seg]:
    """The streets without the map's `gaps:` (a port of AnotherDungeon.cutGaps): a stair inside a gap keeps a short stub that joins both sides."""
    out = list(segs)
    for y, x1, x2 in gaps:
        nxt = []
        for sg in out:
            if abs(sg.y - y) > ROW_TOL or sg.x2 <= x1 or sg.x1 >= x2:
                nxt.append(sg)
                continue
            if x1 - sg.x1 > 0.005:
                nxt.append(Seg(sg.y, sg.x1, x1))
            if sg.x2 - x2 > 0.005:
                nxt.append(Seg(sg.y, x2, sg.x2))
        out = nxt
    stubs = []
    for y, x1, x2 in gaps:
        for k in links:
            if x1 <= k.x <= x2 and (abs(k.y1 - y) <= ROW_TOL or abs(k.y2 - y) <= ROW_TOL):
                stubs.append(Seg(k.y1 if abs(k.y1 - y) <= ROW_TOL else k.y2, k.x - 0.012, k.x + 0.012))
    for st in stubs:
        hit = [s for s in out if abs(s.y - st.y) < ROW_TOL and s.x2 >= st.x1 - 0.002 and s.x1 <= st.x2 + 0.002]
        joined = Seg(st.y, min([st.x1] + [s.x1 for s in hit]), max([st.x2] + [s.x2 for s in hit]))
        out = [s for s in out if s not in hit] + [joined]
    return out


def world_map(w: World) -> tuple[MapData, dict, list]:
    """(the streets of the world's exploration map, its data, all maps of its area)."""
    d = yaml.safe_load(FILE.read_text(encoding="utf-8"))["dungeon"]
    maps = d["areas"][w.area]["maps"] if w.area else d["maps"]
    raw = next(m for m in maps if m["names"][0] == w.name)
    links = [Link(*ln) for ln in raw["links"]]
    segs = cut_gaps([Seg(*s) for s in raw["segs"]], links, raw.get("gaps", []))
    m = MapData(name=w.name, segs=segs, links=links, chests=[],
                arrival=(0.5, 0.5), exit=None)
    return m, raw, maps


def factory() -> tuple[MapData, dict, list]:
    return world_map(FACTORY_WORLD)


def open_cost(w: World, y: float, x1: float, x2: float) -> float:
    """The cost of the openable blockages a walk along row [y] from x1 to x2 crosses."""
    lo, hi = min(x1, x2), max(x1, x2)
    return OPEN_COST * sum(1 for ox, oy in w.openable if abs(oy - y) < ROW_TOL and lo + OBSTACLE_REACH < ox < hi - OBSTACLE_REACH)


def passes_obstacle(w: World, y: float, x1: float, x2: float) -> bool:
    """True when a walk along the street row [y] from x1 to x2 goes past a chest (ending in front of one is fine); a blockage is cleared on the way and costs time instead."""
    lo, hi = min(x1, x2), max(x1, x2)
    return any(abs(oy - y) < ROW_TOL and lo + OBSTACLE_REACH < ox < hi - OBSTACLE_REACH for ox, oy in w.obstacles)


def crossing(m: MapData, a: tuple[float, float], moves: list[str]) -> list[tuple[float, float]]:
    """The obstacles a stored leg from [a] walks past without clearing (a chest, or a blockage with no `X` step at it; empty = the leg is fine). Climbs change the row through the map's stairs; a hop restarts at its statue."""
    w = WORLDS[m.name]
    x, y = a
    hit = []
    for mv in moves:
        k, _, v = mv.partition(" ")
        if k in ("W", "X"):
            nx = float(v)
            if k == "X" and not any(abs(oy - y) < ROW_TOL and abs(ox - nx) < 0.01 for ox, oy in w.openable):
                hit.append((nx, y))  # a clear step with nothing to clear
            hit += [(ox, oy) for ox, oy in w.openable if abs(oy - y) < ROW_TOL and min(x, nx) + OBSTACLE_REACH < ox < max(x, nx) - OBSTACLE_REACH]
            hit += [(ox, oy) for ox, oy in w.obstacles if abs(oy - y) < ROW_TOL and min(x, nx) + OBSTACLE_REACH < ox < max(x, nx) - OBSTACLE_REACH]
            x = nx
        elif k == "H":
            x, y = w.starts[v]
        else:
            cx = float(v)
            ln = next((ln for ln in m.links if abs(ln.x - cx) < 0.012 and (abs(ln.y1 - y) < ROW_TOL or abs(ln.y2 - y) < ROW_TOL)), None)
            if ln is not None:
                y = ln.y2 if abs(ln.y1 - y) < abs(ln.y2 - y) else ln.y1
            x = cx
    return hit


def _route(m: MapData, a: tuple[float, float], b: tuple[float, float]) -> list[tuple[str, float]]:
    """Shortest way a -> b over the streets and stairs (cost in map widths, a climb 0.06: the app's own measure): ("walk", x) / ("up"|"down", x)."""
    w = WORLDS[m.name]

    def seg_of(p):
        near = [s for s in m.segs if abs(s.y - p[1]) < ROW_TOL * 1.5 and s.x1 - 0.04 < p[0] < s.x2 + 0.04]
        return min(near, key=lambda s: abs(s.y - p[1]) + max(0.0, s.x1 - p[0], p[0] - s.x2))

    nodes = [(seg_of(a), a[0]), (seg_of(b), b[0])]
    nodes = [(sg, min(max(x, sg.x1), sg.x2)) for sg, x in nodes]
    climbs = {}
    for ln in m.links:
        def landing(y):
            c = [s for s in m.segs if abs(s.y - y) < 0.02 and s.x1 - 0.02 <= ln.x <= s.x2 + 0.02]
            return min(c, key=lambda s: max(0.0, s.x1 - ln.x, ln.x - s.x2), default=None)
        s1, s2 = landing(ln.y1), landing(ln.y2)
        if s1 is None or s2 is None:
            continue
        nodes += [(s1, ln.x), (s2, ln.x)]
        i, j = len(nodes) - 2, len(nodes) - 1
        climbs[(i, j)] = "up" if s2.y < s1.y else "down"
        climbs[(j, i)] = "up" if s1.y < s2.y else "down"
    n = len(nodes)
    dist, prev, done = [float("inf")] * n, [-1] * n, [False] * n
    dist[0] = 0.0
    for _ in range(n):
        u = min((k for k in range(n) if not done[k]), key=lambda k: dist[k])
        if dist[u] == float("inf"):
            break
        done[u] = True
        for v in range(n):
            if done[v]:
                continue
            cost = 0.06 if (u, v) in climbs else abs(nodes[u][1] - nodes[v][1]) + open_cost(w, nodes[u][0].y, nodes[u][1], nodes[v][1]) if nodes[u][0] == nodes[v][0] and not passes_obstacle(w, nodes[u][0].y, nodes[u][1], nodes[v][1]) else None
            if cost is not None and dist[u] + cost < dist[v]:
                dist[v], prev[v] = dist[u] + cost, u
    if dist[1] == float("inf"):
        raise ValueError(f"no way from {a} to {b}")
    path, c = [], 1
    while c != -1:
        path.append(c)
        c = prev[c]
    path.reverse()
    out: list[tuple[str, float]] = []
    for u, v in zip(path, path[1:]):
        if (u, v) in climbs:
            out.append((climbs[(u, v)], nodes[u][1]))
            continue
        xu, xv, y = nodes[u][1], nodes[v][1], nodes[u][0].y
        lo, hi = min(xu, xv), max(xu, xv)
        clears = sorted((ox for ox, oy in w.openable if abs(oy - y) < ROW_TOL and lo + OBSTACLE_REACH < ox < hi - OBSTACLE_REACH), reverse=xv < xu)
        out += [("clear", ox) for ox in clears]
        if out and out[-1][0] == "walk" and not clears:
            out[-1] = ("walk", xv)
        else:
            out.append(("walk", xv))
    return out


def to_moves(m: MapData, a: tuple[float, float], b: tuple[float, float]) -> list[str]:
    """The moves a -> b as `W x` / `D x` / `U x` (3 decimals)."""
    route = _route(m, a, b)
    # a spot at a street's end sits a little beyond the street as the area map reads it: the last walk goes to the spot itself
    if route and route[-1][0] == "walk" and abs(route[-1][1] - b[0]) <= 0.015:
        route[-1] = ("walk", b[0])
    return [f"W {v:.3f}" if k == "walk" else f"X {v:.3f}" if k == "clear" else f"{'U' if k == 'up' else 'D'} {v:.3f}" for k, v in route]


def leg_cost(w: World, a: tuple[float, float], moves: list[str]) -> float:
    """Map widths a leg walks (a climb counts 0.06): the same measure the app uses to pick the nearest statue."""
    x, c = a[0], 0.0
    for mv in moves:
        k, _, v = mv.partition(" ")
        if k in ("W", "X"):
            c += abs(float(v) - x) + (OPEN_COST if k == "X" else 0.0)
            x = float(v)
        elif k == "H":
            c += HOP_COST
            x = w.starts[v][0]
        else:
            c += 0.06
    return c


def proven(raw: dict) -> dict[tuple[tuple[float, float], tuple[float, float]], str]:
    """The map's `known_legs:` (walked or planned the same in several runs): they win over the computed leg between the same two points."""
    return {(tuple(k["from"]), tuple(k["to"])): " ".join(k["moves"]) for k in raw.get("known_legs", [])}


def near(p: tuple[float, float], q: tuple[float, float]) -> bool:
    return abs(p[0] - q[0]) < 0.015 and abs(p[1] - q[1]) < 0.03


_MEMO: dict = {}


def leg(m: MapData, known: dict, a: tuple[float, float], b: tuple[float, float], hop: bool = True) -> list[str]:
    key = (m.name, a, b, hop)
    if key not in _MEMO:
        _MEMO[key] = _leg(m, known, a, b, hop)
    return list(_MEMO[key])


def _walk(m: MapData, a: tuple[float, float], b: tuple[float, float]) -> list[str]:
    key = ("walk", m.name, a, b)
    if key not in _MEMO:
        _MEMO[key] = to_moves(m, a, b)
    return list(_MEMO[key])


def _leg(m: MapData, known: dict, a: tuple[float, float], b: tuple[float, float], hop: bool) -> list[str]:
    """The moves a -> b: a stored known leg, else the shortest walk, else (when it saves more than HOP_COST) a walk to a statue, `H <statue>` and the walk on from there."""
    for (ka, kb), moves in known.items():
        if near(ka, a) and near(kb, b) and not crossing(m, a, pairs(moves.split())):
            return pairs(moves.split())
    direct = _walk(m, a, b)
    if not hop:
        return direct
    w = WORLDS[m.name]
    best, best_cost = direct, leg_cost(w, a, direct)
    for sa, pa in w.statue_at.items():
        for sb, pb in w.starts.items():
            if sa == sb:
                continue
            try:
                first, second = _walk(m, a, pa), _walk(m, pb, b)
            except ValueError:
                continue
            moves = first + [f"H {sb}"] + second
            if leg_cost(w, a, moves) < best_cost:
                best, best_cost = moves, leg_cost(w, a, moves)
    return best


def pairs(a: list[str]) -> list[str]:
    return [f"{a[i]} {a[i + 1]}" for i in range(0, len(a), 2)]


def order(m: MapData, known: dict, spots: dict, start: tuple[float, float]) -> list[str]:
    """The names of [spots] in the order that walks every one of them the shortest from [start] (every order tried)."""
    w = WORLDS[m.name]
    names = list(spots)
    cost = {(i, j): leg_cost(w, spots[i][0], leg(m, known, spots[i][0], spots[j][0])) for i in names for j in names if i != j}
    first = {i: leg_cost(w, start, leg(m, known, start, spots[i][0])) for i in names}
    best = min(itertools.permutations(names), key=lambda o: first[o[0]] + sum(cost[a, b] for a, b in zip(o, o[1:])))
    return list(best)


def order_exact(m: MapData, known: dict, spots: dict, start: tuple[float, float]) -> list[str]:
    """The same as [order] for many spots: the shortest order over all spots (Held-Karp), the start included."""
    w = WORLDS[m.name]
    names = list(spots)
    n = len(names)
    c = [[0.0 if i == j else leg_cost(w, spots[names[i]][0], leg(m, known, spots[names[i]][0], spots[names[j]][0])) for j in range(n)] for i in range(n)]
    first = [leg_cost(w, start, leg(m, known, start, spots[x][0])) for x in names]
    inf = float("inf")
    dp = {(1 << i, i): (first[i], -1) for i in range(n)}
    for mask in range(1, 1 << n):
        for i in range(n):
            if (mask, i) not in dp:
                continue
            base = dp[mask, i][0]
            for j in range(n):
                if mask & (1 << j):
                    continue
                key = (mask | 1 << j, j)
                if base + c[i][j] < dp.get(key, (inf, 0))[0]:
                    dp[key] = (base + c[i][j], i)
    full = (1 << n) - 1
    last = min(range(n), key=lambda i: dp[full, i][0])
    seq, mask = [], full
    while last != -1:
        seq.append(names[last])
        mask, last = mask & ~(1 << last), dp[mask, last][1]
    return seq[::-1]


def walking_order(m: MapData, known: dict, spots: dict, start: tuple[float, float], first: tuple = ()) -> list[str]:
    """The shortest order over [spots] from [start]; the [first] names (if any) are all walked before the others."""
    groups = [{n: s for n, s in spots.items() if n in first}, {n: s for n, s in spots.items() if n not in first}]
    out: list[str] = []
    for group in filter(None, groups):
        at = spots[out[-1]][0] if out else start
        out += (order_exact if len(group) > 7 else order)(m, known, group, at)
    return out


def tour(m: MapData, known: dict, spots: dict, prefix: str, entry: str, statues: dict, pairs_both: bool,
         first: tuple = ()) -> tuple[list[tuple[str, tuple, int]], dict, dict]:
    """(the spots as (id, at, end) in walking order from [entry], every stored leg, the walking order of each statue's entry as ids).

    Legs: each statue to each spot, each spot to each statue, and either every ordered pair of spots ([pairs_both]: the app picks the
    cheapest order of the active ones) or the consecutive pairs of every entry's own order (a hunt walks all spots, in that order).
    """
    starts = WORLDS[m.name].starts
    orders_by_name = {sname: walking_order(m, known, spots, starts[sname], first) for sname in statues}
    names = orders_by_name[entry]
    ids = {n: f"{prefix}{k + 1}" for k, n in enumerate(names)}
    listed = [(ids[n], spots[n][0], spots[n][1]) for n in names]
    at_of = {i: p for i, p, _ in listed}
    legs: dict[str, str] = {}
    for sname, at in statues.items():
        for i, p, _ in listed:
            legs[f"@{sname}>{i}"] = " ".join(leg(m, known, starts[sname], p))
    for i, p, _ in listed:
        for sname, at in statues.items():
            legs[f"{i}>@{sname}"] = " ".join(leg(m, known, p, at, hop=False))
    if pairs_both:
        for i, p, _ in listed:
            for j, q, _ in listed:
                if i != j:
                    legs[f"{i}>{j}"] = " ".join(leg(m, known, p, q))
    else:
        for sname, nm in orders_by_name.items():
            for a_, b_ in zip(nm, nm[1:]):
                i, j = ids[a_], ids[b_]
                legs.setdefault(f"{i}>{j}", " ".join(leg(m, known, at_of[i], at_of[j])))
    orders = {sname: [ids[n] for n in nm] for sname, nm in orders_by_name.items()}
    return listed, legs, orders


def mix_in(m: MapData, known: dict, hunt: dict, chests: dict, start: tuple[float, float], base: list[str]) -> list[str]:
    """[base] (ids of the hunt spots in walking order) with every chest id put where it adds the least walking (cheapest insertion)."""
    w = WORLDS[m.name]
    at = {**{i: p for i, (p, _) in hunt.items()}, **{i: p for i, (p, _) in chests.items()}}

    def cost(seq: list[str]) -> float:
        pts = [start] + [at[i] for i in seq]
        return sum(leg_cost(w, a, leg(m, known, a, b)) for a, b in zip(pts, pts[1:]))

    seq = list(base)
    for cid in sorted(chests, key=lambda c: cost(base + [c])):
        seq = min((seq[:k] + [cid] + seq[k:] for k in range(len(seq) + 1)), key=cost)
    return seq


def build(w: World = FACTORY_WORLD) -> dict:
    m, raw, _ = world_map(w)
    _MEMO.clear()
    known = proven(raw)
    statues = {s[0]: (s[1], s[2]) for s in raw["statues"]}
    out = {}
    for key, prefix in TOUR_PREFIXES:
        entry = w.entries[key]
        out[key] = (entry,) + tour(m, known, w.spots[key], prefix, entry, statues, key in PAIR_TOURS, w.first_group.get(key, ()))
    # the chest ids (as the chest tour numbers them) and their spots
    chests = {i: (p, e) for i, p, e in out["chest_tour"][1]}
    mixed: dict[str, dict] = {}
    for key in MIXED_TOURS:
        entry, spots, legs, orders = out[key]
        hunt = {i: (p, e) for i, p, e in spots}
        extra: dict[str, str] = {}
        if key in PAIR_TOURS:
            for i, (p, _) in hunt.items():
                for c, (q, _) in chests.items():
                    extra[f"{i}>{c}"] = " ".join(leg(m, known, p, q))
                    extra[f"{c}>{i}"] = " ".join(leg(m, known, q, p))
            mixed[key] = {}
        else:
            mixed[key] = {}
            for sname in statues:
                seq = mix_in(m, known, hunt, chests, w.starts[sname], orders[sname])
                mixed[key][sname] = seq
                pos = {**{i: p for i, (p, _) in hunt.items()}, **{c: p for c, (p, _) in chests.items()}}
                for a_, b_ in zip(seq, seq[1:]):
                    if f"{a_}>{b_}" not in legs:
                        extra[f"{a_}>{b_}"] = " ".join(leg(m, known, pos[a_], pos[b_]))
        out[key] = (entry, spots, {**legs, **extra}, orders, mixed[key])
    out["chest_tour"] = out["chest_tour"] + ({},)
    return out


def render(w: World = FACTORY_WORLD) -> str:
    """The generated YAML block (at the world's indent: it sits in its exploration map)."""
    pad = " " * w.indent
    out = [pad + w.begin]
    built = build(w)
    for key, (entry, spots, legs, orders, mixed) in built.items():
        sx, sy = w.starts[entry]
        out += [f"{pad}{key}:", f"{pad}  entry: {entry}", f"{pad}  start: [{sx:.3f}, {sy:.3f}]"]
        out.append(f"{pad}  starts: {{" + ", ".join(f"{n}: [{x:.3f}, {y:.3f}]" for n, (x, y) in w.starts.items()) + "}")
        if key not in PAIR_TOURS:
            out.append(f"{pad}  orders:")
            out += [f"{pad}    {n}: [{', '.join(ids)}]" for n, ids in orders.items()]
        if mixed:
            out.append(f"{pad}  mixed_orders:")
            out += [f"{pad}    {n}: [{', '.join(ids)}]" for n, ids in mixed.items()]
        if key in w.always:
            wanted = [w.spots[key][n][0] for n in w.always[key]]
            out.append(f"{pad}  always: [{', '.join(i for i, p, _ in spots if p in wanted)}]")
        out.append(f"{pad}  spots:")
        for i, p, e in spots:
            out.append(f"{pad}    - {{id: {i}, at: [{p[0]:.3f}, {p[1]:.3f}]{f', end: {e}' if e else ''}}}")
        out.append(f"{pad}  legs:")
        out += [f'{pad}    "{k}": "{v}"' for k, v in legs.items()]
    out.append(pad + w.end)
    return "\n".join(out) + "\n"


def write() -> None:
    for w in WORLDS.values():
        text = FILE.read_text(encoding="utf-8")
        a, b = text.index(w.begin), text.index(w.end) + len(w.end) + 1
        FILE.write_text(text[:a].rsplit("\n", 1)[0] + "\n" + render(w) + text[b:], encoding="utf-8")


if __name__ == "__main__":
    if "--write" in sys.argv:
        write()
    else:
        sys.stdout.write("".join(render(w) for w in WORLDS.values()))
