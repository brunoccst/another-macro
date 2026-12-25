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


def distances(lay: dict, table: WalkTable, item: str | None = None) -> tuple[list[list[float]], list[list[float]], list[list[float]]]:
    """(chest to chest, gear to chest, chest to gear) walking times in ms."""
    m, t = layout_map(lay, item), table.scaled(lay["walk_scale"])
    chests, gears = lay["chests"], lay["gears"]
    def way(a, b):
        ms, moves = _route(m, t, tuple(a), tuple(b))
        return ms + FIGHT_MS * blocked(m, tuple(a), moves, lay.get("blockers", []))
    return ([[way(a, b) if a != b else 0.0 for b in chests] for a in chests],
            [[way(g, c) for c in chests] for g in gears],
            [[way(c, g) for g in gears] for c in chests])


def best_order(between: list[list[float]], out: list[float], back: list[float]) -> tuple[float, list[int]]:
    """The fastest order over every stop, from the start (`out`: start to stop) to the end (`back`: stop to the end)."""
    n = len(out)
    full = (1 << n) - 1
    rest = [[0.0] * n for _ in range(full + 1)]
    nxt = [[-1] * n for _ in range(full + 1)]
    rest[full] = list(back)
    for mask in range(full - 1, 0, -1):
        for last in range(n):
            if not mask >> last & 1:
                continue
            rest[mask][last], nxt[mask][last] = min(
                (between[last][j] + rest[mask | 1 << j][j], j) for j in range(n) if not mask >> j & 1)
    total, first = min((out[j] + rest[1 << j][j], j) for j in range(n))
    order, mask = [first], 1 << first
    while mask != full:
        order.append(nxt[mask][order[-1]])
        mask |= 1 << order[-1]
    return total, order


def tours(lay: dict, table: WalkTable, item: str | None = None) -> list[list[int]]:
    between, out, back = distances(lay, table, item)
    nearest = [min(b) for b in back]  # the tour may end at any corner's teleporter
    return [[c + 1 for c in best_order(between, out[g], nearest)[1]] for g in range(len(lay["gears"]))]


def render(text: str) -> str:
    """The macro file with every layout's `tours:` and `tours_<item>:` filled in again."""
    table = WalkTable.load()
    lays = layouts(text)

    def line(key: str, lay: dict, item: str | None) -> str:
        return f"{key}: [{', '.join(str(o) for o in tours(lay, table, item))}]"

    plain = iter(lays)
    text = re.sub(r"\btours: \[.*\]$", lambda _: line("tours", next(plain), None), text, flags=re.M)
    for item in sorted({i for lay in lays for i in lay.get("item_links", {})}):
        with_item = iter(lay for lay in lays if item in lay.get("item_links", {}))
        text = re.sub(rf"\btours_{item}: \[.*\]$", lambda _: line(f"tours_{item}", next(with_item), item), text, flags=re.M)
    return text


def main(argv: list[str]) -> int:
    text = FILE.read_text(encoding="utf-8")
    new = render(text)
    if "--write" in argv:
        FILE.write_text(new, encoding="utf-8")
    else:
        sys.stdout.write("\n".join(ln for ln in new.splitlines() if re.match(r"\s*tours\w*: \[", ln)) + "\n")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
