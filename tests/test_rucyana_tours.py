"""Ruins of Rucyana's layouts and stored chest orders (src/another_macro/rucyana_tours.py)."""
import re

from another_macro import rucyana_tours as rt
from another_macro.dungeon_routes import DUNGEONS, seg_of

PAGE = DUNGEONS.parents[1] / "docs/knowledge-base/dungeons/ruins-of-rucyana.md"


def test_layouts_equal_their_page():
    """Until a run confirms them, the page is the truth: its streets, stairs and corner teleporters are the data's."""
    text = PAGE.read_text(encoding="utf-8")
    for lay in rt.layouts():
        section = text.split(f"### Extra: Map variation {lay['id']}")[1].split("### Extra")[0]
        rows = re.findall(r"^\| (0\.\d+) \| (.*?) \| (.*?) \|$", section, re.M)
        segs = [[float(y), float(a), float(b)] for y, parts, _ in rows
                for a, b in (p.split(" to ") for p in parts.split("; "))]
        assert sorted(lay["segs"]) == sorted(segs), lay["id"]
        links = [[float(x), float(y), float(rows[i + 1][0])] for i, (y, _, xs) in enumerate(rows) if xs != "-"
                 for x in xs.split(", ")]
        # (a drawn stair with no street under it is left out of the data)
        left_out = [ln for ln in links if ln not in lay["links"]]
        assert all(ln in links for ln in lay["links"]), lay["id"]
        assert left_out == ([[0.527, 0.272, 0.337]] if lay["id"] == 3 else []), lay["id"]
        gear_row = next(ln for ln in section.splitlines() if ln.startswith("| Gear |"))
        drawn = [[float(x), float(y)] for x, y in re.findall(r"\(([\d.]+), ([\d.]+)\)", gear_row)]
        assert [g[0] for g in lay["gears"]] == [p[0] for p in drawn], lay["id"]


def test_stored_orders_are_current():
    text = rt.FILE.read_text(encoding="utf-8")
    assert rt.render(text) == text, "run: python -m another_macro.rucyana_tours --write"


def test_every_stop_stands_on_a_street():
    layouts = rt.layouts()
    assert [lay["id"] for lay in layouts] == [1, 2, 3]
    for lay, chests in zip(layouts, (12, 12, 13)):
        m = rt.layout_map(lay)
        assert len(lay["chests"]) == chests and len(lay["gears"]) == 4
        assert len(lay["switches"]) == 3 and len(lay["rollers"]) == 3
        for p in lay["chests"] + lay["gears"] + lay["blockers"] + lay["switches"] + lay["rollers"] + lay["statues"] + [lay["teleporter"], lay["door"]]:
            assert seg_of(m, tuple(p)) is not None, (lay["id"], p)


def test_the_picture_rooms_boss_is_no_blocker():
    """Each layout has 9 Ruins Undead; the burst beside the Picture Room's pot is not one (the dungeon's page)."""
    for lay, boss in zip(rt.layouts(), ([0.452, 0.467], [0.446, 0.414], [0.459, 0.402])):
        assert len(lay["blockers"]) == 9 and boss not in lay["blockers"], lay["id"]
        assert not any(abs(y - boss[1]) < 0.02 and x1 <= boss[0] <= x2 for y, x1, x2 in lay["segs"]), lay["id"]


def test_every_order_takes_every_chest_once():
    for lay in rt.layouts():
        assert len(lay["tours"]) == len(lay["gears"])
        for order in lay["tours"]:
            assert sorted(order) == list(range(1, len(lay["chests"]) + 1))


def test_the_statues_are_the_pages_and_the_picture_orders_take_them():
    text = PAGE.read_text(encoding="utf-8")
    for lay in rt.layouts():
        section = text.split(f"### Extra: Map variation {lay['id']}")[1].split("### Extra")[0]
        row = next(ln for ln in section.splitlines() if "statue for the Picture Room door" in ln)
        drawn = [float(x) for x, _ in re.findall(r"\(([\d.]+), ([\d.]+)\)", row)]
        assert [s[0] for s in lay["statues"]] == drawn and len(drawn) == 4, lay["id"]
        for key in ("picture_tours", "picture_tours_smashy_hammer"):
            assert len(lay[key]) == len(lay["gears"])
            for order in lay[key]:
                assert sorted(order) == list(range(1, len(lay["chests"]) + len(lay["statues"]) + 1)), (lay["id"], key)


def test_item_stairs_are_the_pages_breakable_passages():
    """`item_links` sit where the page draws a breakable passage, between the two rows it is drawn between."""
    text = PAGE.read_text(encoding="utf-8")
    for lay in rt.layouts():
        section = text.split(f"### Extra: Map variation {lay['id']}")[1].split("### Extra")[0]
        row = next(ln for ln in section.splitlines() if "| breakable passage |" in ln)
        drawn = [(float(x), float(y)) for x, y in re.findall(r"\(([\d.]+), ([\d.]+)\)", row)]
        links = lay["item_links"]["smashy_hammer"]
        assert [ln[0] for ln in links] == [x for x, _ in drawn], lay["id"]
        m = rt.layout_map(lay, "smashy_hammer")
        for (x, y1, y2), (_, y) in zip(links, drawn):
            assert y1 < y < y2 and y2 - y1 < 0.09, (lay["id"], x)
            assert seg_of(m, (x, y1)) is not None and seg_of(m, (x, y2)) is not None, (lay["id"], x)
            assert not any(abs(ln[0] - x) < 0.012 and abs(ln[1] - y1) < 0.02 for ln in lay["links"]), (lay["id"], x)


def test_the_hammers_orders_take_every_chest_and_are_never_slower():
    table = rt.WalkTable.load()
    for lay in rt.layouts():
        plain, hammer = rt.distances(lay, table), rt.distances(lay, table, "smashy_hammer")
        assert len(lay["tours_smashy_hammer"]) == len(lay["gears"])
        for g, order in enumerate(lay["tours_smashy_hammer"]):
            assert sorted(order) == list(range(1, len(lay["chests"]) + 1))
            best = [rt.best_order(b, o[g], [min(x) for x in back])[0] for b, o, back in (plain, hammer)]
            assert best[1] <= best[0]


def test_each_layouts_walk_scale_fits_its_zoom():
    """The layouts are drawn at different zooms: a hold walks as far on each as its street rows are apart."""
    ratios = []
    for lay in rt.layouts():
        rows = sorted({seg[0] for seg in lay["segs"]})
        gap = (rows[-1] - rows[0]) / (len(rows) - 1)
        ratios.append(lay["walk_scale"] / gap)
    assert max(ratios) / min(ratios) < 1.05, ratios
