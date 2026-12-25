"""Stored chest orders of Ruins of Rucyana (`python -m another_macro.rucyana_tours`).

The dungeon is one large map with three layouts (docs/knowledge-base/dungeons/ruins-of-rucyana.md). Each layout in
macros/dungeon/ruins-of-rucyana.yaml lists its streets, its four corner teleporters (`gears:`) and its outer chests
(`chests:`) and the enemies standing in a street until fought (`blockers:`). This module finds, for each corner the party
can land in, the fastest order over every chest that ends at any corner's teleporter (the app walks to the one nearest to where
the party then stands: each leads back to the middle) and prints it as the layout's
`tours:` (chest numbers from 1, one list per gear). A leg costs its walk and climbs, plus FIGHT_MS for each enemy the
shortest way runs into: the app walks the shortest way and fights what is on it, so the order is chosen with that cost.
An enemy fought on an earlier leg is counted again (the order of the fights is not followed). `item_links:` are
stairs that need an item the player owns; each item gets a second set of orders, `tours_<item>:`, planned with them.
`picture_tours:` are the orders that also pass the four `statues:` (numbers past the last chest).
"""
from __future__ import annotations

import re
import sys

import yaml

from .dungeon_routes import DUNGEONS, Link, MapData, Seg, WalkTable, _route, seg_of

FILE = DUNGEONS / "ruins-of-rucyana.yaml"


def layouts(text: str | None = None) -> list[dict]:
    return yaml.safe_load(text or FILE.read_text(encoding="utf-8"))["dungeon"]["layouts"]


def layout_map(lay: dict, item: str | None = None) -> MapData:
    links = lay["links"] + (lay["item_links"][item] if item else [])
    return MapData(name=f"layout {lay['id']}", segs=[Seg(*s) for s in lay["segs"]], links=[Link(*ln) for ln in links],
                   chests=[], arrival=(0.5, 0.5), exit=None)


# an enemy in the way: walking up to it and the battle
FIGHT_MS = 12000


def blocked(m: MapData, a: tuple[float, float], moves: list, blockers: list) -> int:
    """How many of the enemies the walk `moves` from a runs into (the same rule as Rucyana.blocking)."""
    pos, met = a, set()
    for mv in moves:
        if mv[0] == "climb":
            pos = _climbed(m, pos, mv[1])
            continue
        lo, hi = sorted((pos[0], mv[1]))
        met |= {tuple(b) for b in blockers if abs(b[1] - pos[1]) < 0.02 and lo + 0.004 < b[0] < hi + 0.004}
        pos = (mv[1], pos[1])
    return len(met)


def _climbed(m: MapData, pos: tuple[float, float], up: bool) -> tuple[float, float]:
    """The far end of the stairs at pos going up or down."""
    s = seg_of(m, pos)
    for ln in m.links:
        if abs(ln.x - pos[0]) > 0.02:
            continue
        for here, there in ((ln.y1, ln.y2), (ln.y2, ln.y1)):
            if abs(here - s.y) < 0.02 and (there < here) == up:
                return (ln.x, there)
    raise ValueError(f"{m.name}: no stairs at {pos}")


def distances(lay: dict, table: WalkTable, item: str | None = None, statues: bool = False) -> tuple[list[list[float]], list[list[float]], list[list[float]]]:
    """(stop to stop, gear to stop, stop to gear) walking times in ms; the stops are the chests, then (`statues`) the statues."""
    m, t = layout_map(lay, item), table.scaled(lay["walk_scale"])
    stops, gears = lay["chests"] + (lay["statues"] if statues else []), lay["gears"]
    def way(a, b):
        ms, moves = _route(m, t, tuple(a), tuple(b))
        return ms + FIGHT_MS * blocked(m, tuple(a), moves, lay.get("blockers", []))
    return ([[way(a, b) if a != b else 0.0 for b in stops] for a in stops],
            [[way(g, c) for c in stops] for g in gears],
            [[way(c, g) for g in gears] for c in stops])


def best_orders(between: list[list[float]], outs: list[list[float]], back: list[float]) -> list[tuple[float, list[int]]]:
    """Per start (`out`: start to stop), the fastest order over every stop to the end (`back`: stop to the end)."""
    n = len(back)
    full = (1 << n) - 1
    rest = [None] * (full + 1)
    nxt = [None] * (full + 1)
    rest[full] = list(back)
    for mask in range(full - 1, 0, -1):
        row, ahead = [0.0] * n, [-1] * n
        left = [(j, rest[mask | 1 << j][j]) for j in range(n) if not mask >> j & 1]
        for last in range(n):
            if mask >> last & 1:
                legs = between[last]
                best, pick = None, -1
                for j, more in left:
                    cost = legs[j] + more
                    if best is None or cost < best:
                        best, pick = cost, j
                row[last], ahead[last] = best, pick
        rest[mask], nxt[mask] = row, ahead
    found = []
    for out in outs:
        total, first = min((out[j] + rest[1 << j][j], j) for j in range(n))
        order, mask = [first], 1 << first
        while mask != full:
            order.append(nxt[mask][order[-1]])
            mask |= 1 << order[-1]
        found.append((total, order))
    return found


def best_order(between: list[list[float]], out: list[float], back: list[float]) -> tuple[float, list[int]]:
    """The fastest order over every stop from one start (see `best_orders`)."""
    return best_orders(between, [out], back)[0]


def tours(lay: dict, table: WalkTable, item: str | None = None, statues: bool = False) -> list[list[int]]:
    between, out, back = distances(lay, table, item, statues)
    nearest = [min(b) for b in back]  # the tour may end at any corner's teleporter
    return [[c + 1 for c in order] for _, order in best_orders(between, out, nearest)]


def render(text: str) -> str:
    """The macro file with every layout's `tours:`, `picture_tours:` and their `_<item>` ones filled in again."""
    table = WalkTable.load()
    lays = layouts(text)

    def fill(text: str, key: str, having: list[dict], item: str | None, statues: bool) -> str:
        each = iter(having)
        return re.sub(rf"\b{key}: \[.*\]$", lambda _: f"{key}: [{', '.join(str(o) for o in tours(next(each), table, item, statues))}]",
                      text, flags=re.M)

    items = sorted({i for lay in lays for i in lay.get("item_links", {})})
    for prefix, statues in (("tours", False), ("picture_tours", True)):
        text = fill(text, prefix, lays, None, statues)
        for item in items:
            text = fill(text, f"{prefix}_{item}", [lay for lay in lays if item in lay.get("item_links", {})], item, statues)
    return text


def main(argv: list[str]) -> int:
    text = FILE.read_text(encoding="utf-8")
    new = render(text)
    if "--write" in argv:
        FILE.write_text(new, encoding="utf-8")
    else:
        sys.stdout.write("\n".join(ln for ln in new.splitlines() if re.match(r"\s*(picture_)?tours\w*: \[", ln)) + "\n")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
