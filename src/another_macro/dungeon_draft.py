"""Drafts a dungeon macro from its knowledge base page (`another-macro dungeon-draft <id>`).

The page's standard tables (docs/templates.md) give the maps, streets, stairs, chests and ways; this
writes `macros/dungeon/<id>.yaml` (from `dungeon_draft_template.yaml.in`) and `dungeons/<id>.yaml`, marked as not tested, adds its
rows to docs/macros.md, and plans the paths. It never overwrites a macro and never guesses: a row it
can't read stops it with the page, map and row, and the answer goes into `dungeon_choices.yaml`.

`another-macro dungeon-tested <id>` removes the not-tested marks once runs confirmed the data.
"""
from __future__ import annotations

import re
from pathlib import Path

import yaml

from . import dungeon_routes, macro_pack, progress

ROOT = Path(__file__).resolve().parents[2]
PAGES = ROOT / "docs/knowledge-base/dungeons"
MACROS = ROOT / "macros/dungeon"
DUNGEONS = ROOT / "dungeons"
BASE = ROOT / "macro-bases/another-dungeon.yaml"
CHOICES = Path(__file__).resolve().parent / "dungeon_choices.yaml"
TEMPLATE = Path(__file__).resolve().parent / "dungeon_draft_template.yaml.in"
DOORS = dungeon_routes.DATA_DIR / "known_doors.yaml"
LIST = ROOT / "docs/macros.md"
ROUTINE = ROOT / "macros/daily/daily-routine.yaml"

NOT_TESTED = "Not tested yet. "
ROW_MARK = ", not tested"


class DraftError(Exception):
    """The page holds something the tool can't read for sure."""


# every gap met so far while `questions` reads a page; None: the first one stops the draft
_GAPS: list[str] | None = None


def _gap(error: DraftError | str) -> None:
    """Stops the draft, or notes the gap and lets `questions` read on."""
    if _GAPS is None:
        raise error if isinstance(error, DraftError) else DraftError(error)
    _GAPS.append(str(error))


def _gap_count() -> int:
    return len(_GAPS or ())


# --- reading the page ---------------------------------------------------------------------
def _sections(lines: list[str], mark: str) -> dict[str, list[str]]:
    out: dict[str, list[str]] = {}
    name = None
    for line in lines:
        if line.startswith(mark + " "):
            name = line[len(mark) + 1:].strip()
            out[name] = []
        elif name is not None:
            out[name].append(line)
    return out


def _tables(lines: list[str]) -> list[list[dict]]:
    """Every table of the lines as its rows, each a {column: cell} dict."""
    out, table = [], []
    for line in lines + [""]:
        if line.strip().startswith("|"):
            table.append([c.strip() for c in line.strip().strip("|").split("|")])
        elif table:
            head = table[0]
            out.append([dict(zip(head, row)) for row in table[2:]])
            table = []
    return out


def _table(lines: list[str], column: str, where: str) -> list[dict]:
    for t in _tables(lines):
        if t and column in t[0]:
            return t
    raise DraftError(f"{where}: no table with the column '{column}'")


XY = re.compile(r"\((0\.\d+|\d+), (0\.\d+|\d+)\)")
NUM = r"(0\.\d+|[1-9]\d+)"  # a share of the screen, or a picture pixel
# how many picture pixels one share of the phone's screen is, roughly: scales the reading tolerances
PICTURE = 1800.0


def _point(cell: str, where: str) -> tuple:
    m = XY.fullmatch(cell)
    if not m:
        raise DraftError(f"{where}: '{cell}' is not one (x, y) spot")
    return _num(m.group(1)), _num(m.group(2))


def _num(v: str):
    return float(v) if "." in v else int(v)


def _in_pixels(segs: list) -> bool:
    return bool(segs) and segs[0][0] > 1


def _streets(part: list[str], where: str) -> tuple[list, list]:
    segs, links, unread = [], [], []
    for row in _table(part, "Street row (y)", where):
        line = f"{where}, street row '{row['Street row (y)']}'"
        if not re.fullmatch(NUM, row["Street row (y)"]):
            _gap(f"{line}: the row is not a y value")
            unread.append(line)
            continue
        y = _num(row["Street row (y)"])
        for piece in re.split(r";|,| and ", row["Parts (x from to)"]):
            m = re.fullmatch(NUM + r"\??(?: to |-)" + NUM + r"\??", piece.strip())
            if not m:
                _gap(f"{line}: can't read the part '{piece.strip()}'")
                unread.append(line)
                continue
            segs.append([y, _num(m.group(1)), _num(m.group(2))])
    # a map with one street row has no stairs, and no table for them
    one_row = len({s[0] for s in segs}) == 1 and not any("Between rows (y)" in t[0] for t in _tables(part) if t)
    for row in [] if one_row else _table(part, "Between rows (y)", where):
        line = f"{where}, stairs between '{row['Between rows (y)']}'"
        m = re.fullmatch(NUM + " and " + NUM, row["Between rows (y)"])
        if not m:
            _gap(f"{line}: the rows are not two y values")
            continue
        y1, y2 = sorted((_num(m.group(1)), _num(m.group(2))))
        unit = PICTURE if _in_pixels(segs) else 1
        tol = dungeon_routes.LINK_TOL * unit
        for x in row["Stairs (x)"].split(","):
            if not re.fullmatch(NUM, x.strip()):
                _gap(f"{line}: can't read the stairs '{x.strip()}'")
                continue
            link = [_num(x.strip()), y1, y2]
            for y in (y1, y2):
                if not unread and not any(abs(s[0] - y) < tol and s[1] - tol <= link[0] <= s[2] + tol for s in segs):
                    _gap(f"{line}: the stairs at {x.strip()} meet no street on row {y}")
            links.append(link)
    return segs, links


def _snap(at: tuple[float, float], meaning: str, segs: list, where: str) -> list[float]:
    """The icon on its street: the row its words name ("... of the top row"), else the nearest row."""
    rows = sorted({s[0] for s in segs})
    words = re.findall(r"\b(top|middle|bottom) row\b", meaning)
    if words:
        word = words[0]
        if word == "middle" and len(rows) != 3:
            raise DraftError(f"{where}: 'middle row' on a map with {len(rows)} rows")
        y = rows[0] if word == "top" else rows[-1] if word == "bottom" else rows[1]
    else:
        y = min(rows, key=lambda r: abs(r - at[1]))
    unit = PICTURE if _in_pixels(segs) else 1
    if abs(y - at[1]) > (0.08 if unit == 1 else 0.025 * unit):
        raise DraftError(f"{where}: ({at[0]}, {at[1]}) is too far from the row at {y}")
    off = lambda s: max(0.0, s[1] - at[0], at[0] - s[2])
    seg = min((s for s in segs if s[0] == y), key=off)
    if off(seg) > 0.04 * unit:
        raise DraftError(f"{where}: ({at[0]}, {at[1]}) is beside no street part of row {y}")
    return [min(max(at[0], seg[1]), seg[2]), y]


WAY_ICON = re.compile(r"double arrow|stairs icon|rising bars|^(stone )?arch$", re.I)
SPARKLE_ICON = re.compile(r'(sack|bag) with (a )?"!"', re.I)


# a `pick:` dungeon's Maps table: what its Notes cell calls each kind of map
GROUPS = {"chest maps": "chest", "junk maps": "sparkle", "femur maps": "sparkle", "safe maps": "safe", "boss rooms": "boss"}
# icon meanings that are no stop of a dungeon with several bosses
NOT_STOPS = ("something to press", "the page does not say what it means", "left over", "a label")


def _icons(part: list[str], segs: list, where: str, given: set[str], sparkles: bool = False, skip: tuple = (),
           several: bool = False, points: bool = False) -> dict:
    """arrival/exit/ways/chests/horrors (and boss spots, with [several] bosses) from the icon table; kinds in [given]
    come from the choices file."""
    out: dict = {"chests": [], "horrors": [], "ways": [], "arrival": [], "exit": [], "bosses": [], "sparkles": []}
    rows = _table(part, "Icon", where)
    # a blue arrow "most likely to the rare map" is a way only when the map draws no two others
    plain = sum(1 for r in rows if WAY_ICON.search(r["Icon"]) and not r["Icon"].startswith(("Blue", "Red")))
    for row in rows:
        icon, meaning = row["Icon"], row["Meaning"]
        line = f"{where}, icon row '{icon} | {meaning}'"
        first = meaning.split(",")[0].strip().lower()
        if (first.startswith("not a stop") or icon in ("Red double arrow", "Party marker", "Gold teardrop", "Gold teardrop or ring", "Gold ring")
                or icon.startswith('Faint "!"') or icon == "Pot" or icon in skip or icon.startswith("Blue double arrow") and plain >= 2):
            continue
        # the route choice's spots come from the choices file
        if "route choice" in first:
            continue
        if several and first.startswith(NOT_STOPS):
            continue
        # sparkles move every run: their drawn places are not stored, the run reads them on arrival
        if sparkles and SPARKLE_ICON.match(icon):
            continue
        way = first.startswith(("arrival", "exit", "way on", "way out"))
        # a page that only reads which way is which (no drawing says it) leaves it to the run
        if several and first.startswith("boss spot"):
            kind = "bosses"
        elif first.startswith(("arrival or exit", "way")) and not first.startswith(("way on", "way out")) or way and "our reading" in first:
            kind = "ways"
        elif way:
            kind = "arrival" if first.startswith("arrival") else "exit"
        elif points and icon == "Sparkle point":
            kind = "sparkles"  # fixed spots, each drawn: stored, and filtered by the run's arrival look
        elif icon == "Red cross" or re.match(r"(gold )?chest\b", icon, re.I) or re.match(r"chest\b", first):
            kind = "chests"
        elif icon.startswith("Horror") or first.startswith(("horror", "a horror")):
            kind = "horrors"
        elif icon == "Red dot" and "chests" in given:
            kind = "chests"  # the wiki's own marks: they count only through the choices file
        elif WAY_ICON.search(icon):
            kind = "ways"
        else:
            _gap(f"{line}: unknown icon")
            continue
        if kind in given:
            continue
        press = re.search(r'the "!" is at \((0\.\d+), (0\.\d+)\)', meaning)
        try:
            at = (float(press.group(1)), float(press.group(2))) if press else _point(row.get("Phone x, y") or row.get("Picture x, y", ""), line)
            out[kind].append(_snap(at, meaning, segs, line) if segs else list(at))
        except DraftError as e:
            _gap(e)
    return out


def _value(rows: list[dict], fact: str) -> str:
    return next((r["Value"] for r in rows if r["Fact"] == fact), "-")


def _placed(part: list[str]) -> bool:
    """Whether every street row and stairs row of the map's tables is given as y values."""
    tables = [t for t in _tables(part) if t]
    streets = [r["Street row (y)"] for t in tables if "Street row (y)" in t[0] for r in t]
    stairs = [r["Between rows (y)"] for t in tables if "Between rows (y)" in t[0] for r in t]
    return bool(streets) and all(re.fullmatch(NUM, y) for y in streets) and all(
        re.fullmatch(NUM + " and " + NUM, y) for y in stairs)


def _map(row: dict, part: list[str] | None, over: dict, where: str, first: bool = False, sparkles: bool = False,
         skip: tuple = (), several: bool = False, last: bool = False, route: bool = False, unknown: bool = False) -> dict:
    """One map's data from its "Maps" row and its icon section [part] (None: no section). [route]: one of a
    route's own maps, whose way on may not be drawn."""
    over = dict(over)
    # the chests the pictures draw, for a page that states no number
    drawn = over.pop("count", None)
    regular = row["Regular name"].replace("(boss)", "").strip()
    boss = "(boss)" in row["Regular name"] or bool(over.get("boss"))
    names = [regular] + ([row["Rare name"]] if row["Rare name"] not in ("", "(not named)") and not row["Rare name"].startswith("-") else [])
    if drawn is not None:
        count = drawn
    elif re.fullmatch(r"\d+", row["Chests"]):
        count = int(row["Chests"])
    elif "chests" in over or "chests_count" in over:
        count = len(over.get("chests", []))
    else:
        raise DraftError(f"{where}: the Maps table's Chests cell is '{row['Chests']}'")
    picture = part is not None and any("Icon" in t[0] for t in _tables(part) if t)
    # a boss map drawn without its streets, or with rows or stairs the picture doesn't place, is
    # swept like one with no picture
    if picture and boss and not _placed(part):
        picture = False
    # a drawn boss map with one street row gives nothing to place it by: swept
    if picture and boss:
        rows = {r["Street row (y)"] for t in _tables(part) if t and "Street row (y)" in t[0] for r in t}
        if len(rows) == 1 and not all(r.startswith("0.") for r in rows):
            picture = False
    out: dict = {"names": names}
    if boss:
        out["boss"] = True
    if not picture and "segs" not in over:
        if not boss:
            raise DraftError(f"{where}: no icon table, and it is not the boss map")
        out.update(chests_count=count, unchecked=True)
        out.update(over)
        return out
    if part is None:
        raise DraftError(f"{where}: no '### Map' section under the icons")
    before = _gap_count()
    segs, links = (over["segs"], over.get("links", [])) if "segs" in over else _streets(part, where)
    icons = _icons(part, segs, where, set(over), sparkles, skip, several)
    unread = _gap_count() > before  # a row left out: counts of what was read say nothing
    if _in_pixels(segs):
        out["units"] = "picture"
    out.update(segs=segs, links=links)
    if "chests" not in over:
        out["chests"] = icons["chests"]
    if icons["horrors"]:
        out["horrors"] = icons["horrors"]
    if icons["bosses"]:
        out["bosses"] = icons["bosses"]
    if sparkles and not boss:
        out["sparkle_icons"] = True
    ways = icons["ways"]
    if len(ways) >= 2:
        # (three or more: the run tries them and learns which one leads on)
        out["ways"] = ways
    elif len(ways) == 1 and (boss or route or "choice" in over or last and several and not first):
        # no way on is drawn (the last map, a route's map, a map that ends in a route choice): the one door is where the party comes in
        out["arrival"] = ways[0]
    elif len(ways) == 1 and first and not icons["exit"] and not icons["arrival"]:
        # nothing comes before the first map, so its one door leads on (where the party comes in is not drawn)
        out["exit"] = ways[0]
    elif ways:
        _gap(f"{where}: {len(ways)} unlabelled ways, need 2 or more")
    elif "ways" not in over:
        for kind in ("arrival", "exit"):
            if kind in over:
                continue
            if len(icons[kind]) == 1:
                out[kind] = icons[kind][0]
            # no arrival drawn: it stays unknown (the first run takes the party's spot and says so)
            elif (icons[kind] or (kind == "exit" and not (boss or route or "choice" in over or last and several))) and not unread:
                _gap(f"{where}: {len(icons[kind])} '{kind}' icons, need one")
    out["unchecked"] = True
    out.update(over)
    out = {k: v for k, v in out.items() if v is not None}
    if unknown and count and not out["chests"]:
        # the pictures draw no chest spot: the number is kept, and the run asks before it spends a key
        out.update(chests_count=count, chests_unknown=True)
    elif len(out["chests"]) != count and not unread:
        _gap(f"{where}: {len(out['chests'])} chest icons, the Maps table says {count}")
    return out


def _picked_map(row: dict, sections: dict, over: dict, where: str) -> dict:
    """One map of a `pick:` dungeon (a set of maps, not an order): its group from the Notes cell, its two doors
    from the icon section headed by its name. Where the party comes in is not stored: the run reads it."""
    regular = re.sub(r"\s*\(.*\)$", "", row["Regular name"])
    group = GROUPS.get(row["Notes"].strip().lower())
    if not group:
        raise DraftError(f"{where}: the Maps table's Notes cell '{row['Notes']}' names no group of maps")
    if "(start)" in row["Regular name"]:
        group = "start"
    count = int(row["Chests"]) if re.fullmatch(r"\d+", row["Chests"]) else 0
    if group == "boss":
        return {"names": [regular], "boss": True, "group": group, "boss_name": regular,
                "chests_count": count, "unchecked": True, **over}
    part = next((body for head, body in sections.items() if re.fullmatch(rf"Map \d+, {re.escape(regular)}", head)), None)
    if part is None:
        # a start or safe map no picture draws: nothing is stored to walk, and the run stops on it
        if group in ("start", "safe") and "segs" not in over:
            return {"names": [regular], "group": group, "enemies": False, "unchecked": True, **over}
        raise DraftError(f"{where}: no '### Map <n>, {regular}' section under the icons")
    before = _gap_count()
    segs, links = (over["segs"], over.get("links", [])) if "segs" in over else _streets(part, where)
    icons = _icons(part, segs, where, set(over), several=True, points=True)
    unread = _gap_count() > before
    if len(icons["exit"]) != 2 and not unread:
        _gap(f"{where}: {len(icons['exit'])} 'exit' icons, need the two doors")
    out: dict = {"names": [regular], "group": group}
    if _in_pixels(segs):
        out["units"] = "picture"
    out.update(segs=segs, links=links, chests=icons["chests"])
    if icons["sparkles"]:
        out.update(sparkles=icons["sparkles"], sparkle_icons=True)
    if icons["horrors"]:
        out["horrors"] = icons["horrors"]
    out.update(exits=icons["exit"], enemies=False, unchecked=True)
    out.update(over)
    if len(out["chests"]) != count and not unread:
        _gap(f"{where}: {len(out['chests'])} chest icons, the Maps table says {count}")
    return out


def _hub_kind(icon: str) -> str | None:
    """What a hub dungeon's drawn icon is to the run; None: nothing it walks to (merchants, gears, "!")."""
    low = icon.lower()
    if low.startswith('"!"'):
        return None
    if re.match(r"chests?\b", low):
        return "chest"
    if low.startswith("horror"):
        return "horror"
    if low.startswith("sparkle point"):
        return "sparkle"
    if low.startswith("arrival"):
        return "arrival"
    return "exit" if "exit" in low or "double arrow" in low else None


def _hub_map(row: dict, sections: dict, over: dict, free: bool, where: str) -> dict:
    """One map of a dungeon with `areas:`. [free]: a hub or the map beside it, walked back and forth (its exits are
    doors the run reads; [over] gives `doors` and `door_ends` where the icons don't). Else a chest map: its chests,
    then its way on. A chest map that holds its boss has no way on: [over] says `boss: true`."""
    name = row["Regular name"]
    names = [name] + ([row["Rare name"]] if row["Rare name"] not in ("", "-") else [])
    part = next((body for head, body in sections.items() if re.fullmatch(rf"Map \d+, {re.escape(name)}", head)), None)
    over = dict(over)
    if part is None:
        if not free:
            raise DraftError(f"{where}: no '### Map <n>, {name}' section under the icons")
        # a hub no picture draws: walked on the live area map, its doors read there
        return {"names": names, "free": True, **over, "enemies": False, "unchecked": True}
    # a hub whose picture gives no streets is walked on the live area map
    segs, links = _streets(part, where) if any("Street row (y)" in t[0] for t in _tables(part) if t) else ([], [])
    found: dict = {"chest": [], "horror": [], "sparkle": [], "arrival": [], "exit": []}
    before = _gap_count()
    for r in _table(part, "Icon", where):
        kind = _hub_kind(r["Icon"])
        if not kind or (free and kind in ("chest", "arrival")) or (not free and kind == "sparkle"):
            continue
        line = f"{where}, icon row '{r['Icon']} | {r['Meaning']}'"
        try:
            at = _point(r.get("Phone x, y", ""), line)
            found[kind].append(_snap(at, r["Meaning"], segs, line) if segs else list(at))
        except DraftError as e:
            _gap(e)
    unread = _gap_count() > before
    out: dict = {"names": names}
    if free:
        out["free"] = True
    if segs:
        out.update(segs=segs, links=links)
    if free:
        if found["sparkle"]:
            out.update(sparkles=found["sparkle"], sparkle_icons=True)
    else:
        out["chests"] = found["chest"]
        if len(out["chests"]) != int(row["Chests"]) and not unread:
            _gap(f"{where}: {len(out['chests'])} chest icons, the Maps table says {row['Chests']}")
    if found["horror"]:
        out["horrors"] = found["horror"]
    if free:
        doors = over.pop("doors", None) or [{"at": at} for at in found["exit"]]
        if doors:
            out["doors"] = doors
    else:
        exits = 0 if over.get("boss") else 1
        if ("exit" not in over and len(found["exit"]) != exits or len(found["arrival"]) > 1) and not unread:
            _gap(f"{where}: {len(found['exit'])} exit and {len(found['arrival'])} arrival icons")
        if found["arrival"]:
            out["arrival"] = found["arrival"][0]
        if found["exit"]:
            out["exit"] = found["exit"][0]
    out.update(over)
    out.update(enemies=False, unchecked=True)
    return out


def _area_maps(dungeon_id: str, rows: list[dict], sections: dict, choices: dict) -> dict[str, dict]:
    """`areas:` of the choices file, in order: each area's boss and maps (the free maps, its chest map, the boss room).
    With `boss_on_map` the boss stands on the chest map itself and there is no room after it."""
    by_name = {r["Regular name"]: r for r in rows}
    free = choices.get("free") or {}
    out = {}
    for key, area in choices["areas"].items():
        maps = []
        for name in area["maps"]:
            where = f"{dungeon_id}.md, area {key}, {name}"
            if name not in by_name:
                raise DraftError(f"{where}: not in the Maps table")
            over = {**((free if name in free else choices.get("maps") or {}).get(name) or {})}
            if name not in free and area.get("boss_on_map"):
                over["boss"] = True
            extra = (area.get("doors") or {}).get(name)
            if extra:
                over["doors"] = extra
            try:
                maps.append(_hub_map(by_name[name], sections, over, name in free, where))
            except DraftError as e:
                _gap(e)
        chest = [m for m in maps if not m.get("free")]
        if len(chest) != 1 or chest[0] is not maps[-1]:
            if _gap_count():
                continue  # a map above was not read
            raise DraftError(f"{dungeon_id}.md, area {key}: its last map, and only it, must be a chest map")
        # the boss room has no picture; it is known by the boss's name, or by the chest map's title when it keeps it
        if not area.get("boss_on_map"):
            maps.append({"names": [area["boss"], chest[0]["names"][0]], "boss": True, "chests_count": 1, "unchecked": True})
        out[key] = {"boss": area["boss"], "maps": maps}
    return out


def draft(dungeon_id: str, pages: Path = PAGES, choices_file: Path = CHOICES, doors_file: Path = DOORS) -> dict:
    """What the page says: {"dungeon": the macro's block, "difficulties": [...], "ticket": bool}."""
    page = pages / f"{dungeon_id}.md"
    if not page.is_file():
        raise DraftError(f"no page dungeons/{dungeon_id}.md")
    choices = (yaml.safe_load(choices_file.read_text(encoding="utf-8")) if choices_file.is_file() else {}) or {}
    choices = choices.get(dungeon_id) or {}
    lines = page.read_text(encoding="utf-8").splitlines()
    name = next(x[2:].strip() for x in lines if x.startswith("# "))
    sections = _sections(lines, "##")
    wiki = _sections(sections.get("From the wiki", []), "###")
    icons = _sections(sections.get("Icons on the area maps", []), "###")
    where = f"{dungeon_id}.md"

    overview = _table(wiki.get("Overview", []), "Fact", f"{where}, Overview")
    doors = yaml.safe_load(doors_file.read_text(encoding="utf-8"))
    door = doors.get(name)
    if not door or not door.get("era"):
        _gap(f"{where}: known_doors.yaml has no era tab for '{name}'")
        door = {**(door or {}), "era": None}

    levels = _value(overview, "Recommended level")
    only = {"Hard only": ["hard"], "Very Hard only": ["very_hard"]}.get(_value(overview, "Difficulties"))
    difficulties = choices.get("difficulties") or (
        (["hard"] if re.search(r"(?<!Very )\bHard \d", levels) else []) + (["very_hard"] if re.search(r"\bVery Hard \d", levels) else [])) or only
    if not difficulties:
        difficulties = []
        _gap(f"{where}, Overview 'Recommended level': can't tell the difficulties from '{levels}'")

    ticket = _value(overview, "Cat Express Ticket")
    if "cat_ticket" in choices:
        eligible = bool(choices["cat_ticket"])
    elif ticket.lower().startswith("yes"):
        eligible = True
    elif ticket.lower().startswith("no") or ticket == "-":
        eligible = False
    else:
        eligible = False
        _gap(f"{where}, Overview 'Cat Express Ticket': can't read '{ticket}'")

    required = _value(overview, "Required character")
    if "requires" in choices:
        requires = choices["requires"]
    elif required in ("-", "none", "none listed"):
        requires = []
    else:
        # "A, B (the page shows both)": the note in brackets is the page's, not a name
        plain = re.sub(r"\s*\(.*\)$", "", required)
        one = r"[A-Z][a-z]+( [A-Z][a-z]+)?"  # a first name, or first and last
        if not re.fullmatch(rf"{one}((, | and ){one})*", plain):
            _gap(f"{where}, Overview 'Required character': can't read '{required}'")
            plain = ""
        requires = re.split(r", | and ", plain) if plain else []

    rows = _table(wiki.get("Maps", []), "Regular name", f"{where}, Maps")
    routes = choices.get("routes")
    pick = choices.get("pick")  # maps picked at random: the Maps table is a set
    if routes:
        # the maps every route shares; each route's own maps come from the choices file
        rows = rows[:choices["route_after"]]
    areas = choices.get("areas")  # hub maps, then one of several chest areas
    if areas:
        built = _area_maps(dungeon_id, rows, icons, choices)
        first_area = next(iter(built))
        rows = []
    boss = built[first_area]["boss"] if areas else choices.get("boss")
    found = []
    if boss is None and not routes and not pick:
        found = [r["Enemy"] for r in _table(wiki.get("Fights", []), "Enemy", f"{where}, Fights") if r["Type"] == "Boss"]
    # several bosses and no map marked (boss): each is fought at its spot on the way, then a portal leads out
    several = len(found) > 1 and not any("(boss)" in r["Regular name"] for r in rows)
    if boss is None and not several and not routes and not pick:
        if len(found) != 1:
            _gap(f"{where}, Fights: {len(found)} rows of type Boss, need one")
        boss = found[0] if found else None

    maps = list(built[first_area]["maps"]) if areas else []
    flags = {"sparkles": bool(choices.get("random_sparkles")), "skip": tuple(choices.get("skip_icons") or ())}
    for n, row in enumerate(rows, 1):
        if pick:
            over = (choices.get("maps") or {}).get(n) or {}
            try:
                maps.append(_picked_map(row, icons, over, f"{where}, map {n} ({row['Regular name']})"))
            except DraftError as e:
                _gap(e)
            continue
        part = next((body for head, body in icons.items() if head.startswith((f"Map {n},", f"Map {n} picture"))), None)
        over = (choices.get("maps") or {}).get(n) or {}
        # a dungeon of one map with its one boss: that map is the boss map
        if len(rows) == 1 and boss and "(boss)" not in row["Regular name"]:
            over = {"boss": True, **over}
        try:
            maps.append(_map(row, part, over, f"{where}, map {n}", first=n == 1, several=several, last=n == len(rows),
                             unknown=bool(choices.get("chests_unknown")), **flags))
        except DraftError as e:
            _gap(e)
    taken = {}
    for key, r in (routes or {}).items():
        own = []
        for over in r["maps"]:
            over = dict(over)
            names, section = over.pop("names"), over.pop("section", None)
            part = None
            if section:
                part = next((body for head, body in icons.items() if head == section), None)
                if part is None:
                    raise DraftError(f"{where}, route {key}: no '### {section}' section under the icons")
            row = {"Regular name": names[0], "Rare name": names[1] if len(names) > 1 else "-",
                   "Chests": str(over.get("chests_count", "-"))}
            own.append(_map(row, part, over, f"{where}, route {key}, {names[0]}", route=True, **flags))
        if sum(bool(m.get("boss")) for m in own) != 1 or not own[-1].get("boss"):
            raise DraftError(f"{where}, route {key}: its last map, and only it, must be the boss map")
        taken[key] = {"boss": r["boss"], "words": r["words"], "maps": own}
    others = {k: a for k, a in built.items() if k != first_area} if areas else {}
    if areas or _gap_count():
        pass  # checked as they were built; with gaps, the whole-dungeon checks would only repeat them
    elif pick:
        if not any(m.get("group") == "start" for m in maps) or not any(m.get("boss") for m in maps):
            raise DraftError(f"{where}, Maps: a picked dungeon needs a start map and a boss room")
    elif routes:
        if not maps[-1].get("choice"):
            raise DraftError(f"{where}: the last shared map has no `choice` spots in the choices file")
    elif several:
        drawn = sum(len(m.get("bosses", [])) for m in maps)
        if drawn != len(found):
            raise DraftError(f"{where}: {drawn} boss spots drawn, the Fights table lists {len(found)} bosses")
    elif not maps or not maps[-1].get("boss") or sum(bool(m.get("boss")) for m in maps) != 1:
        raise DraftError(f"{where}, Maps: the last map, and only it, must be marked (boss)")

    block = {"name": name, "era": door["era"], "tested": False}
    block.update({k: door[k] for k in ("area", "label") if door.get(k)})
    if requires:
        block["requires"] = requires
    if choices.get("ship"):
        block["ship"] = choices["ship"]
    if pick:
        block["pick"] = pick
    if choices.get("portal"):
        block["portal"] = choices["portal"]
    if choices.get("currency"):
        block["currency"] = choices["currency"]
    if boss is not None:
        block["boss"] = boss
    # "2 green keys" (or "2 keys", the page's green key icon): the run takes that many, on Very Hard too
    cost = re.match(r"(\d+) (?:green )?keys\b", _value(overview, "Entry cost"), re.IGNORECASE)
    if cost:
        block["key_cost"] = int(cost.group(1))
        if "very_hard" in difficulties:
            block["very_hard_key"] = "green"
    block.update({k: choices[k] for k in ("key_cost", "ticket_cost") if k in choices})
    block["maps"] = maps
    if others:
        block["areas"] = others
    if taken:
        block["routes"] = taken
    return {"dungeon": block, "difficulties": difficulties, "ticket": eligible,
            "by_hand": bool(choices.get("start_by_hand")),
            "hunt": bool(choices.get("hunt_horrors")),
            "areas": list(choices["areas"]) if areas else []}


# --- every gap at once ---------------------------------------------------------------------
# what a gap's words say it is about -> the question of the map-dungeon skill (0: no question for the user)
ASKS = (
    (("no page ", "no table with the column", "no icon table", "section under the icons"), 1),
    (("known_doors.yaml",), 2),
    (("'Required character'",), 3),
    (("'Cat Express Ticket'", "'Recommended level'", "Notes cell", "can't read", "not a y value", "not two y values"), 0),
)
TITLES = {
    1: "1. Where can I read the maps and rules?",
    2: "2. Is it unlocked, and where is its door?",
    3: "3. Required characters, and which party number?",
    4: "4. What are these spots?",
    5: "5. What should a run collect, and is there anything to skip?",
    0: "Not for the user: settle from what is known, in dungeon_choices.yaml or the page",
}


def _open_questions(page: Path) -> list[str]:
    """The bullets under the page's "Open questions" headings, one line each."""
    out: list[str] = []
    inside = False
    for line in page.read_text(encoding="utf-8").splitlines():
        if line.startswith("#"):
            inside = line.strip() == "### Open questions"
        elif inside and line.startswith("- "):
            out.append(line[2:].strip())
        elif inside and line.startswith("  ") and line.strip() and out:
            out[-1] += " " + line.strip()
    return [q for q in out if not q.lower().startswith("none")]


def questions(dungeon_id: str, pages: Path = PAGES, choices_file: Path = CHOICES,
              doors_file: Path = DOORS) -> dict[int, list[str]]:
    """Everything still open for the dungeon, by the number of the skill's interview question. Writes nothing."""
    global _GAPS
    _GAPS = []
    try:
        try:
            data = draft(dungeon_id, pages, choices_file, doors_file)
        except DraftError as e:
            _GAPS.append(str(e))
            data = None
        gaps = list(_GAPS)
    finally:
        _GAPS = None
    out: dict[int, list[str]] = {}
    for gap in dict.fromkeys(gaps):
        number = next((n for words, n in ASKS if any(w in gap for w in words)), 4)
        out.setdefault(number, []).append(gap)
    page = pages / f"{dungeon_id}.md"
    if page.is_file():
        for q in _open_questions(page):
            out.setdefault(4, []).append(f"open on the page: {q}")
    if data:
        block = data["dungeon"]
        if block.get("requires"):
            out.setdefault(3, []).append(f"the run needs {', '.join(block['requires'])} in the party")
        maps = block["maps"] + [m for a in (block.get("areas") or {}).values() for m in a["maps"]]
        choice = [word for word, there in (
            ("random sparkle points", any(m.get("sparkle_icons") for m in maps)),
            ("Horrors", any(m.get("horrors") for m in maps)),
            (f"routes: {', '.join(block.get('routes') or {})}", block.get("routes")),
            (f"areas: {', '.join(data['areas'])}", data["areas"]),
            ("several bosses", any(m.get("bosses") for m in maps))) if there]
        if choice:
            out.setdefault(5, []).append("there is a choice: " + "; ".join(choice))
    return out


def print_questions(dungeon_id: str) -> int:
    found = questions(dungeon_id)
    if not found:
        print(f"{dungeon_id}: nothing the page leaves open (still ask questions 6 and 7)")
        return 0
    for number in (1, 2, 3, 4, 5, 0):
        if number in found:
            print(TITLES[number])
            for line in found[number]:
                print(f"  - {line}")
    print("Questions 6 (surprises) and 7 (first run and keys) are always open until the user has answered them.")
    return 0


# --- writing the macro ----------------------------------------------------------------------
def _scalar(v) -> str:
    if isinstance(v, bool):
        return "true" if v else "false"
    if isinstance(v, float):
        return f"{v:g}" if len(f"{v:g}") > 4 else f"{v:.3f}"
    if isinstance(v, str):
        return yaml.safe_dump(v, default_flow_style=True, width=1000).removesuffix("\n").removesuffix("\n...")
    return str(v)


def _flow(v) -> str:
    if isinstance(v, dict):
        return "{" + ", ".join(f"{k}: {_flow(x)}" for k, x in v.items()) + "}"
    return "[" + ", ".join(_flow(x) for x in v) + "]" if isinstance(v, list) else _scalar(v)


def _all_maps(d: dict) -> list[dict]:
    return d["maps"] + [m for r in [*d.get("areas", {}).values(), *d.get("routes", {}).values()] for m in r["maps"]]


def _map_lines(maps: list[dict], pad: str) -> list[str]:
    out = []
    for m in maps:
        out.append(f"{pad}- names: {_flow(m['names'])}")
        out += [f"{pad}  {k}: {_flow(v)}" for k, v in m.items() if k != "names"]
    return out


# `start_by_hand:` in the choices file: the start map has no stored streets, so the run must not spend keys to stand on it
BY_HAND = """# nothing recognised for a few seconds (the boss gate's question, the area map left open):
# the run itself looks at the screen's text; the area map closes with a tap at the bottom
setup:
  - set: {unknown_ticks: 0}
  # the start map has no stored streets yet: a run from outside would spend the keys and stop there
  - if: not (from == '2' or from == '3' or from == '4' or from == '5' or from == 'boss')
    then: [{stop: "stopped before any key: the start map is not mapped. Enter the dungeon, walk off the start map by hand, then run with From = 2"}]
  # the run never opens the game: that is the daily routine's or the user's step
  - if: not game_in_front()
    then: [{stop: "failed: the game is not in front: open it first"}]
"""

# the comment above a new data file's dungeon: block
DATA_HEAD = """# The dungeon this macro runs (the another_dungeon step reads it from here: AnotherDungeon.kt):
# @LAYOUT@ The fields: docs/dungeon-data.md. Drafted by
# `another-macro dungeon-draft` from docs/knowledge-base/dungeons/@ID@.md and not checked on the phone
# @PATHS@
"""


def _wording(d: dict, by_hand: bool = False) -> dict[str, str]:
    """The template's sentences that differ for a dungeon with maps picked at random, or with hub maps."""
    if d.get("areas"):
        return {
            "@RUN@": "the sparkles beside the hub, then the chosen area's chests\n# (fighting what "
                     "is touched), then its boss. The way between the maps is searched door by door.",
            "@DOES@": "The chosen area's chests and boss; the way through the hub is searched on the first runs.",
            "@FROM@": "First map of the area to run (number or name). Past map 1 no key is spent.",
            "@TO@": "Last map of the area to run (number or name).",
            "@LAYOUT@": "the default area's maps, then `areas:` with the other areas'.",
            "@PATHS@": "(tested: false, unchecked maps). Paths are generated by `another-macro dungeon-routes --write`.",
        }
    if d.get("portal"):
        unknown = any(m.get("chests_unknown") for m in d["maps"])
        stops = "the sparkles and the chests found by looking" if unknown else "every chest and the sparkles"
        return {
            "@RUN@": "the portal in the selection map, then " + stops + " by each map's walk,\n"
                     "# fighting the battles on the way, then the boss.",
            "@DOES@": "Takes the portal, then " + ("the sparkles and the boss, looking for the chests whose spots are not known."
                                                  if unknown else "all chests (battles on the way) and the boss."),
            "@FROM@": "First map to run (number or name). Past map 1 no key is spent.",
            "@TO@": "Last map to run (number or name).",
            "@LAYOUT@": "each map's layout and fixed walk.",
            "@PATHS@": "(tested: false, unchecked maps). The portal step is unchecked too.",
        }
    if not d.get("pick") and any(m.get("chests_unknown") for m in d["maps"]):
        return {
            "@RUN@": "each map by its fixed walk, looking for the chests whose spots\n# are not known, fighting the "
                     "battles on the way, then the boss.",
            "@DOES@": "Looks for the chests with unknown spots (battles on the way), then the boss.",
            "@FROM@": "First map to run (number or name). Past map 1 no key is spent.",
            "@TO@": "Last map to run (number or name).",
            "@LAYOUT@": "each map's layout and fixed walk.",
            "@PATHS@": "(tested: false, unchecked maps). Paths are generated by `another-macro dungeon-routes --write`.",
        }
    if not d.get("pick"):
        return {
            "@RUN@": "every chest by the map's fixed path, fighting the\n# battles on the way "
                     "(defeat_all on: then the enemies left, until they disappear), then the boss.",
            "@DOES@": "All chests (battles on the way), then the boss.",
            "@FROM@": "First map to run (number or name). Past map 1 no key is spent.",
            "@TO@": "Last map to run (number or name).",
            "@LAYOUT@": "each map's layout and fixed walk.",
            "@PATHS@": "(tested: false, unchecked maps). Paths are generated by `another-macro dungeon-routes --write`.",
        }
    n = d["pick"]["maps"]
    last = n + 2
    out = {
        "@RUN@": f"{n} maps picked at random at their doors (every chest or sparkle\n# spot on "
                 "each, fighting the battles on the way), then one of the bosses.",
        "@DOES@": f"{n} maps picked at their doors (chest maps first), then a boss.",
        "@FROM@": f"First part: 1 = start map, 2 to {last - 1} = picked maps, {last} = boss. Past 1 no key is spent.",
        "@TO@": f"Last part to run (1 to {last}).",
        "@LAYOUT@": "each map's layout; the maps are a set, not an order, and each walk is planned on arrival.",
        "@PATHS@": "(tested: false, unchecked maps).",
    }
    if by_hand:
        out["@DOES@"] += " Enter it and leave the start map by hand, then run with From = 2."
        out["@FROM@"] = f"2 to {last - 1} = picked maps, {last} = boss. Walk off the start map first: empty or 1 stops."
    return out


def _options(dungeon_id: str, data: dict, words: dict[str, str]) -> tuple[list[str], list[str], dict]:
    """The short macro's options:, without: and params:, against macro-bases/another-dungeon.yaml."""
    d = data["dungeon"]
    base = yaml.safe_load(BASE.read_text(encoding="utf-8").replace("$name", dungeon_id))["params"]
    maps = _all_maps(d)
    green = "hard" in data["difficulties"]
    very_hard = d.get("very_hard_key") == "green" and "very_hard" in data["difficulties"]
    red = d.get("very_hard_key") != "green" and "very_hard" in data["difficulties"]
    options = [o for o, there in (
        ("very_hard", very_hard),
        ("level", d.get("ship")),
        ("area", data.get("areas")),
        ("route", d.get("routes")),
        ("sparkles", any(m.get("sparkle_icons") or m.get("sparkles") for m in maps)),
        ("without_chests", any(m.get("chests_unknown") for m in maps))) if there]
    without = [o for o, there in (
        ("green_key", green),
        ("red_key", red),
        ("hunt_horrors", any(m.get("horrors") for m in maps)),
        ("cat_ticket", data["ticket"]),
        # the fights of a picked map never run out, and hub areas leave the enemies alone: nothing to defeat
        ("defeat_all", not (d.get("pick") or data.get("areas"))),
        ("clear_max_battles", not (d.get("pick") or data.get("areas")))) if not there]
    params: dict = {}
    if red and not green:
        params["red_key"] = {"default": True}
    if d.get("routes"):
        routes = list(d["routes"])
        params["route"] = {"default": routes[0], "choices": routes,
                           "help": "Which route to take at the route choice. A locked route stops the run."}
    if data.get("areas"):
        params["area"] = {"default": data["areas"][0], "choices": list(data["areas"]),
                          "help": "Chest area. Only the first is open from the start; a locked one stops the run in the hub."}
    if "hunt_horrors" not in without and data.get("hunt"):
        params["hunt_horrors"] = {"default": True, "help": "Fight the enemies whose spots are stored: they are what this dungeon is for."}
    for option, mark in (("from", "@FROM@"), ("to", "@TO@")):
        if words[mark] != base[option]["help"]:
            params[option] = {"help": words[mark]}
    return options, without, params


def _one_line(v) -> str:
    return yaml.safe_dump(v, default_flow_style=True, sort_keys=False, width=10_000).strip()


def macro_text(dungeon_id: str, data: dict) -> str:
    """The new macro file: short, the rest comes from the base and from [data_text]."""
    d = data["dungeon"]
    words = _wording(d, data.get("by_hand", False))
    options, without, params = _options(dungeon_id, data, words)
    lines = []
    if options:
        lines.append(f"options: {_one_line(options)}")
    if without:
        lines.append(f"without: {_one_line(without)}")
    if params:
        lines.append("params:")
        lines += [f"  {k}: {_one_line(v)}" for k, v in params.items()]
    if data.get("by_hand"):
        lines.append(BY_HAND.rstrip("\n"))
    text = TEMPLATE.read_text(encoding="utf-8").replace("@REST@\n", "".join(f"{x}\n" for x in lines))
    if data.get("by_hand"):
        text = re.sub(r"(?m)^# Start it anywhere on the field .*$", "# Enter it yourself and walk off the start map (it is not mapped yet), then run it with From = 2.", text)
    for mark, line in words.items():
        text = text.replace(mark, line)
    return text.replace("@ID@", dungeon_id).replace("@NAME@", d["name"]).replace("@ERA@", d["era"])


def data_text(dungeon_id: str, data: dict) -> str:
    """The new data file (dungeons/<id>.yaml), without its paths."""
    d = data["dungeon"]
    words = _wording(d, data.get("by_hand", False))
    head = DATA_HEAD.replace("@LAYOUT@", words["@LAYOUT@"]).replace("@PATHS@", words["@PATHS@"]).replace("@ID@", dungeon_id)
    out = ["dungeon:"]
    for k, v in d.items():
        if k not in ("maps", "areas", "routes"):
            out.append(f"  {k}: {_flow(v)}")
    out.append("  maps:")
    out += _map_lines(d["maps"], "    ")
    if d.get("areas"):
        out.append("  areas:")
        for key, a in d["areas"].items():
            out += [f"    {key}:", f"      boss: {_flow(a['boss'])}", "      maps:"]
            out += _map_lines(a["maps"], "        ")
    if d.get("routes"):
        out.append("  routes:")
        for key, r in d["routes"].items():
            out += [f"    {key}:", f"      boss: {_flow(r['boss'])}", f"      words: {_flow(r['words'])}", "      maps:"]
            out += _map_lines(r["maps"], "        ")
    return head + "\n".join(out) + "\n"


def _planned(dungeon_id: str, path: Path) -> str:
    """The macro with its paths; a map with unlabelled ways has none (the run plans it)."""
    try:
        return dungeon_routes.render(path)
    except ValueError as e:
        raise DraftError(f"{dungeon_id}: no walk can be planned: {e}") from None


def _replace(path: Path, old: str, new: str, count: int = 1) -> None:
    text = path.read_text(encoding="utf-8")
    if old not in text:
        raise DraftError(f"{path.name}: '{old}' not found")
    path.write_text(text.replace(old, new, count), encoding="utf-8")


def _list_it(dungeon_id: str, name: str) -> None:
    """The macro's two rows in docs/macros.md."""
    link = f"[{dungeon_id}](../macros/dungeon/{dungeon_id}.yaml)"
    text = LIST.read_text(encoding="utf-8")
    listed = dungeon_id.replace("-", "_")
    text, n = re.subn(rf"(?m)^(\| `{listed}` \| .+? \| \w+ \| )todo \|$", rf"\g<1>{link}{ROW_MARK} |", text)
    if not n:
        raise DraftError(f"docs/macros.md: no 'todo' row for `{listed}`")
    lines = text.split("\n")
    last = max(i for i, x in enumerate(lines) if x.startswith("| Another Dungeon |"))
    lines.insert(last + 1, f"| Another Dungeon | {link} | {name} runs. {NOT_TESTED.strip()} |")
    LIST.write_text("\n".join(lines), encoding="utf-8")


def _mark_hub_icons(text: str, choices: dict) -> str:
    """A hub dungeon's icon tables: each row says whether the macro walks to it."""
    used = {n for a in choices["areas"].values() for n in a["maps"]}
    free = set(choices.get("free") or {})
    name, out = None, []
    for line in text.split("\n"):
        head = re.match(r"### Map \d+, (.+)", line)
        if head:
            name = head.group(1).strip()
        elif line.startswith("## "):
            name = None
        if name and line.endswith("| no macro yet |"):
            kind = _hub_kind(line.strip("| ").split("|")[0].strip())
            walked = ("horror", "exit", "sparkle") if name in free else ("chest", "horror", "exit", "arrival")
            said = "no: map left out" if name not in used else "yes, unchecked" if kind in walked else "not a stop"
            line = line[: -len("no macro yet |")] + said + " |"
        out.append(line)
    return "\n".join(out)


def _update_page(dungeon_id: str, sparkles: bool = False) -> None:
    """The sentences of the page and its index row that say there is no macro."""
    page = PAGES / f"{dungeon_id}.md"
    text = page.read_text(encoding="utf-8")
    text = re.sub(r"No macro runs it\s+yet: read this page before you plan one\.",
                  f"The macro `{dungeon_id}` was drafted\nfrom it and is not tested yet.", text)
    choices = (yaml.safe_load(CHOICES.read_text(encoding="utf-8")) or {}).get(dungeon_id) or {}
    if "areas" in choices:
        text = _mark_hub_icons(text, choices)
    if sparkles:
        text = re.sub(r'(?mi)^(\| (?:sack|bag) with (?:a )?"!".*\| )no macro yet \|$', r"\g<1>no: read off the area map each run |", text)
    text = text.replace("| no macro yet |", "| yes, unchecked |")
    text = re.sub(r'(?m)^(\| (?:White "!"|Green stretch).*\| )yes, unchecked \|$', r"\g<1>not a stop |", text)
    text = re.sub(r"(?m)^(\| Horror.*\| )not a stop \|$", r"\g<1>yes, unchecked (Horror hunt) |", text)
    text = text.replace("There is no macro and no stored data to compare with.",
                        "The macro's data was generated from this section; no run has checked it.")
    page.write_text(text, encoding="utf-8")
    index = PAGES / "README.md"
    text = re.sub(rf"(?m)^(\| .+? \| \[{dungeon_id}\.md\]\({dungeon_id}\.md\) \| )wiki facts only: no macro or phone notes yet \|$",
                  r"\g<1>no phone notes yet (macro not tested) |", index.read_text(encoding="utf-8"))
    index.write_text(text, encoding="utf-8")


def write(dungeon_id: str) -> Path:
    path, block = MACROS / f"{dungeon_id}.yaml", DUNGEONS / f"{dungeon_id}.yaml"
    for f in (path, block):
        if f.exists():
            raise DraftError(f"{f.parent.name}/{f.name} exists: a macro is never overwritten")
    data = draft(dungeon_id)
    path.write_text(macro_text(dungeon_id, data), encoding="utf-8")
    try:
        block.write_text(data_text(dungeon_id, data), encoding="utf-8")
        block.write_text(_planned(dungeon_id, block), encoding="utf-8")
        _list_it(dungeon_id, data["dungeon"]["name"])
    except Exception:
        path.unlink()
        block.unlink(missing_ok=True)
        raise
    _update_page(dungeon_id, any(m.get("sparkle_icons") for m in _all_maps(data["dungeon"])))
    progress.main(write=True)
    return path


# --- after the runs -------------------------------------------------------------------------
def mark_tested(dungeon_id: str) -> None:
    """Every not-tested mark of one macro off, and the macro into the daily routine's lists."""
    path, block = MACROS / f"{dungeon_id}.yaml", DUNGEONS / f"{dungeon_id}.yaml"
    text = block.read_text(encoding="utf-8")
    if "\n  tested: false\n" not in text:
        raise DraftError(f"{dungeon_id}: already marked tested")
    if "units: picture" in text:
        raise DraftError(f"{dungeon_id}: a map is still in picture pixels: store what fix-from-trail prints first")
    # (the key stays, set: it tells the app the data was drafted)
    text = text.replace("\n  tested: false\n", "\n  tested: true\n")
    text = re.sub(r"\n +unchecked: true(?=\n)", "", text)
    text = text.replace(" and not checked on the phone\n# (tested: false, unchecked maps)", "")
    block.write_text(text, encoding="utf-8")
    macro = path.read_text(encoding="utf-8").replace(NOT_TESTED, "")
    path.write_text(macro, encoding="utf-8")

    _replace(LIST, f"{dungeon_id}.yaml){ROW_MARK} |", f"{dungeon_id}.yaml) |")
    loaded = yaml.safe_load(text)
    row = f"{dungeon_id}.yaml) | {loaded['dungeon']['name']} runs."
    _replace(LIST, f"{row} {NOT_TESTED.strip()} |", f"{row} |")

    params = macro_pack.full(path, path.parents[2])["params"]
    for colour in ("red", "green"):
        if f"{colour}_key" not in params:
            continue
        routine = ROUTINE.read_text(encoding="utf-8")
        routine, n = re.subn(rf"(?m)^(  {colour}_dungeon: \{{.*?choices: \[[^\]]*)\]", rf"\g<1>, {dungeon_id}]", routine)
        if n != 1:
            raise DraftError(f"daily-routine.yaml: no {colour}_dungeon choices")
        ROUTINE.write_text(routine, encoding="utf-8")
    progress.main(write=True)


def main(dungeon_id: str, tested: bool = False) -> int:
    try:
        if tested:
            mark_tested(dungeon_id)
            print(f"{dungeon_id}: marked tested and offered in the daily routine")
        else:
            path = write(dungeon_id)
            print(f"wrote {path.relative_to(ROOT)} (not tested); review the diff and run python -m pytest -q")
    except DraftError as e:
        print(f"stopped: {e}")
        return 1
    return 0
