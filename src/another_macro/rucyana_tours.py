"""Stored chest orders of Ruins of Rucyana (`python -m another_macro.rucyana_tours`).

The dungeon is one large map with three layouts (docs/knowledge-base/dungeons/ruins-of-rucyana.md). Each layout in
macros/dungeon/ruins-of-rucyana.yaml lists its streets, its four corner teleporters (`gears:`) and its outer chests
(`chests:`). This module finds, for each corner the party can land in, the fastest order over every chest that ends at
that corner's teleporter again (walk and climbs, no battles) and prints it as the layout's `tours:` (chest numbers
from 1, one list per gear).
"""
from __future__ import annotations

import re
import sys

import yaml

from .dungeon_routes import MACROS, Link, MapData, Seg, WalkTable, _route

FILE = MACROS / "ruins-of-rucyana.yaml"


def layouts(text: str | None = None) -> list[dict]:
    return yaml.safe_load(text or FILE.read_text(encoding="utf-8"))["dungeon"]["layouts"]


def layout_map(lay: dict) -> MapData:
    return MapData(name=f"layout {lay['id']}", segs=[Seg(*s) for s in lay["segs"]], links=[Link(*ln) for ln in lay["links"]],
                   chests=[], arrival=(0.5, 0.5), exit=None)


def distances(lay: dict, table: WalkTable) -> tuple[list[list[float]], list[list[float]], list[list[float]]]:
    """(chest to chest, gear to chest, chest to gear) walking times in ms."""
    m, t = layout_map(lay), table.scaled(lay["walk_scale"])
    chests, gears = lay["chests"], lay["gears"]
    way = lambda a, b: _route(m, t, tuple(a), tuple(b))[0]
    return ([[way(a, b) if a != b else 0.0 for b in chests] for a in chests],
            [[way(g, c) for c in chests] for g in gears],
            [[way(c, g) for g in gears] for c in chests])


def best_order(between: list[list[float]], out: list[float], back: list[float]) -> tuple[float, list[int]]:
    """The fastest order over every stop, from the start (`out`: start to stop) back to it (`back`: stop to start)."""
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


def tours(lay: dict, table: WalkTable) -> list[list[int]]:
    between, out, back = distances(lay, table)
    return [[c + 1 for c in best_order(between, out[g], [b[g] for b in back])[1]] for g in range(len(lay["gears"]))]


def render(text: str) -> str:
    """The macro file with every layout's `tours:` filled in again."""
    table = WalkTable.load()
    lines = iter(f"tours: [{', '.join(str(o) for o in tours(lay, table))}]" for lay in layouts(text))
    return re.sub(r"tours: \[.*\]$", lambda _: next(lines), text, flags=re.M)


def main(argv: list[str]) -> int:
    text = FILE.read_text(encoding="utf-8")
    new = render(text)
    if "--write" in argv:
        FILE.write_text(new, encoding="utf-8")
    else:
        sys.stdout.write("\n".join(ln for ln in new.splitlines() if "tours: [" in ln) + "\n")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
