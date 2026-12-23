"""Every dungeon macro has one page with its wiki facts, phone notes and map icons, or says "not shared yet"."""
import re
from pathlib import Path

from another_macro import progress

ROOT = Path(__file__).resolve().parents[1]
KB = ROOT / "docs/knowledge-base"
DUNGEONS = KB / "dungeons"
TABLE = DUNGEONS / "README.md"
NOT_SHARED = "not shared yet"
WIKI, PHONE, ICONS = "## From the wiki", "## Found on the phone", "## Icons on the area maps"


def table_rows():
    """The per-dungeon table: macro stem -> what is still not shared."""
    rows = {}
    for line in TABLE.read_text(encoding="utf-8").splitlines():
        cells = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cells) != 3:
            continue
        m = re.match(r"\[([a-z0-9-]+)\.md\]\(\1\.md\)", cells[1])
        if m:
            rows[m.group(1)] = cells[2]
    return rows


def dungeon_stems():
    return sorted(p.stem for p in (ROOT / "macros/dungeon").glob("*.yaml"))


def test_every_dungeon_has_a_table_row():
    rows = table_rows()
    missing = [d for d in dungeon_stems() if d not in rows]
    assert not missing, f"add a row to {TABLE.relative_to(ROOT)}: {missing}"


def test_every_dungeon_has_its_page_with_each_section_or_says_not_shared():
    rows = table_rows()
    for d in dungeon_stems():
        page = DUNGEONS / f"{d}.md"
        assert page.is_file(), f"missing dungeons/{d}.md"
        lines = page.read_text(encoding="utf-8").splitlines()
        assert PHONE in lines, f"{d}: no '{PHONE}' section"
        for section in (WIKI, ICONS):
            assert section in lines or NOT_SHARED in rows[d], (
                f"{d}: no '{section}' section and the table does not say '{NOT_SHARED}'")


def test_wiki_sections_name_their_source():
    for page in sorted(KB.rglob("*.md")):
        lines = page.read_text(encoding="utf-8").splitlines()
        if page == KB / "README.md":
            continue
        for i, line in enumerate(lines):
            if not line.startswith(WIKI):
                continue
            end = next((j for j in range(i + 1, len(lines)) if lines[j].startswith("## ")), len(lines))
            assert any(x.startswith("Source:") for x in lines[i + 1:end]), (
                f"{page.relative_to(ROOT)}: '{line}' has no 'Source:' line")


TEMPLATE = {
    WIKI: ["Overview", "Maps", "Every item spot", "Fights", "Special rules", "Completion rewards",
           "Open questions"],
    PHONE: ["How it is entered", "Route per map", "What the macro's checks are based on", "Fallbacks left",
            "Open questions", "History"],
    ICONS: ["Conversion", None, "Against the stored data", "Open questions"],  # None: one section per map
}
# the columns of the one table a template section may hold; sections not named here hold no table
COLUMNS = {
    (WIKI, "Overview"): ["Fact", "Value"],
    (WIKI, "Maps"): ["#", "Regular name", "Rare name", "Chests", "Notes"],
    (WIKI, "Every item spot"): ["Map", "Spot", "Where", "Hard", "Very Hard"],
    (WIKI, "Fights"): ["Enemy", "Type", "Map", "Hard lv", "Very Hard lv", "Weak", "Resist", "Absorb", "HP",
                       "Speed", "Drops"],
    (PHONE, "Route per map"): ["Map", "Spot", "Phone x, y", "Seen", "Note"],
}
OVERVIEW_ROWS = ["Era tab", "Recommended level", "Required character", "Story character", "Entry cost",
                 "Cat Express Ticket", "Completion reward slots"]
ICON_TABLES = [["Icon", "Meaning", "Phone x, y", "Stored in the yaml?"], ["Street row (y)", "Parts (x from to)"],
               ["Between rows (y)", "Stairs (x)"]]
MAP_HEADING = re.compile(r"^(Map \d|World)")
FAMILY_PAGES = ["otherlands", "mysterious-vortex", "temporal-surveillance-ship-kairos"]
# pages still in the old layout: take a page off once converted; the list goes with the last one
NOT_CONVERTED = """
another-grave antiquity-garulea-continent antiquity-zerberiya-continent-crystal
antiquity-zerberiya-continent-shade antiquity-zerberiya-continent-thunder astral-ruins beast-kings-castle
burning-kurosagi-castle city-of-lost-paradise corridor-of-time-layers darkrealm-wyrmkings-domain dragon-palace
dream-flower dreamslip-tower-of-time edax-unigan edge-of-contradiction entrana ephemeral-time-space
evils-nest-arena forest-of-forgetfulness forgotten-tale-unborn-visions former-kms-hq future-garulea-continent
hanging-garden homes-lost-atelier industrial-ruins iscariot jasmond man-eating-marsh mayus-dream-world meigoku
mementos miglance-castle miglance-labyrinth mysterious-vortex mysterious-vortex-dust-city
mysterious-vortex-isle-of-gospel mysterious-vortex-land-of-ro mysterious-vortex-the-tower-argentauri
mysterious-vortex-thundering-fortress mysterious-vortex-tower-of-selection mysterious-vortex-warped-cochlea
nadara-volcano omegapolis otherlands otherlands-baruoki-area-1 otherlands-baruoki-area-2
otherlands-baruoki-area-3 otherlands-baruoki-area-4 otherlands-elzion-area-1 otherlands-elzion-area-2
otherlands-elzion-area-3 otherlands-elzion-area-4 otherlands-ratle-area-1 otherlands-ratle-area-2
otherlands-ratle-area-3 otherlands-ratle-area-4 path-of-avarice present-garulea-continent proto-eden
riftbreaker-ark ruins-of-rucyana sakis-dream-world sapient-complex-midnight snake-liver-damaku
temporal-surveillance-ship-kairos temporal-surveillance-ship-kairos-blood-ritual-site
temporal-surveillance-ship-kairos-holy-meadow temporal-surveillance-ship-kairos-institute-of-despair
temporal-surveillance-ship-kairos-ruins-of-glory the-riftbreaker toto-dreamland toto-theater-world
tower-of-stars tower-of-time transitory-time-space underworld what-the-planet-dreamt
wyrmrest-isle-dragons-depths wyrmrest-isle-quadra-wastes xeno-domain
""".split()


def tables(lines):
    """Every table in the lines: a list of rows, each a list of cells."""
    out, table = [], []
    for line in lines + [""]:
        if line.strip().startswith("|"):
            table.append([c.strip() for c in line.strip().strip("|").split("|")])
        elif table:
            out.append(table)
            table = []
    return out


def split(lines, mark):
    """(heading, body) for each heading of one level."""
    heads = [i for i, x in enumerate(lines) if x.startswith(mark + " ")]
    return [(lines[i], lines[i + 1:j]) for i, j in zip(heads, heads[1:] + [len(lines)])]


def template_problems(text):
    """What keeps a dungeon page from following docs/templates.md."""
    lines = text.splitlines()
    bad = []
    sections = split(lines, "##")
    if [h for h, _ in sections] != list(TEMPLATE):
        return [f"'##' headings must be {list(TEMPLATE)}"]
    for section, body in sections:
        subs = split(body, "###")
        if progress.EMPTY.get(section) in (x.strip() for x in body):
            if subs or [x for x in body if x.strip()] != [progress.EMPTY[section]]:
                bad.append(f"{section}: '{progress.EMPTY[section]}' must be the only line")
            continue
        names = [h[4:] for h, _ in subs]
        extra = [i for i, n in enumerate(names) if n.startswith("Extra:")]
        if extra and extra != list(range(extra[0], len(names))):
            bad.append(f"{section}: 'Extra:' sections go last")
        core = [n for n in names if not n.startswith("Extra:")]
        if section == ICONS:
            maps = [n for n in core if MAP_HEADING.match(n)]
            want = ["Conversion", *maps, "Against the stored data", "Open questions"]
        else:
            want = TEMPLATE[section]
        if core != want:
            bad.append(f"{section}: '###' headings are {core}, want {want}")
        lead = body[:next((i for i, x in enumerate(body) if x.startswith("### ")), len(body))]
        if tables(lead):
            bad.append(f"{section}: table before the first heading")
        if section == WIKI and not any(x.startswith("Source:") for x in lead):
            bad.append(f"{section}: no 'Source:' line")
        for heading, part in subs:
            name = heading[4:]
            if name.startswith("Extra:"):
                continue
            if not any(x.strip() for x in part):
                bad.append(f"{section} / {name}: empty, say so in one line")
            heads = [t[0] for t in tables(part)]
            if section == ICONS and MAP_HEADING.match(name):
                bad += map_problems(name, part, heads)
                continue
            allowed = COLUMNS.get((section, name))
            for head in heads:
                if head != allowed:
                    bad.append(f"{section} / {name}: table columns {head}, want {allowed}")
            if (section, name) == (WIKI, "Overview"):
                first = [row[0] for t in tables(part) for row in t[2:]]
                if first[:len(OVERVIEW_ROWS)] != OVERVIEW_ROWS:
                    bad.append(f"Overview rows must start {OVERVIEW_ROWS}")
    return bad


def map_problems(name, part, heads):
    bad = []
    for head in heads:
        picture = [c.replace("Picture x, y", "Phone x, y") for c in head]
        if picture not in ICON_TABLES:
            bad.append(f"{name}: table columns {head}")
    if any(re.match(r"\s*[-*] .*\(0\.\d+, 0\.\d+\)", x) for x in part):
        bad.append(f"{name}: coordinates in a bullet, use the icon table")
    if heads:
        if heads[0][:2] != ICON_TABLES[0][:2]:
            bad.append(f"{name}: the icon table comes first")
        for word, head in (("Streets", ICON_TABLES[1]), ("Stairs", ICON_TABLES[2])):
            if head not in heads and not any(x.startswith(word) for x in part):
                bad.append(f"{name}: no {word.lower()} table and no line starting '{word}:'")
    return bad


def template_pages():
    stems = dungeon_stems() + FAMILY_PAGES
    stems += [p.stem for p in DUNGEONS.glob("*.md") if p.stem != "README"]
    return sorted(set(stems))


def test_dungeon_pages_follow_the_template():
    bad = {}
    for stem in template_pages():
        if stem in NOT_CONVERTED:
            continue
        found = template_problems((DUNGEONS / f"{stem}.md").read_text(encoding="utf-8"))
        if found:
            bad[stem] = found
    assert not bad, "\n".join(f"{k}: {x}" for k, v in bad.items() for x in v)


def test_the_not_converted_list_only_holds_old_pages():
    for stem in NOT_CONVERTED:
        assert (DUNGEONS / f"{stem}.md").is_file(), f"{stem}: no such page"
        assert template_problems((DUNGEONS / f"{stem}.md").read_text(encoding="utf-8")), (
            f"{stem} follows the template: take it off NOT_CONVERTED")


def anchors(path):
    """The section names a link can point to, the way GitHub makes them."""
    seen, out = {}, set()
    for line in path.read_text(encoding="utf-8").splitlines():
        m = re.match(r"#{1,6} (.*)", line)
        if m:
            slug = re.sub(r"[^\w\- ]", "", re.sub(r"\[([^\]]*)\]\([^)]*\)", r"\1", m.group(1)).strip().lower())
            slug = slug.replace(" ", "-")
            n = seen.get(slug, 0)
            seen[slug] = n + 1
            out.add(f"{slug}-{n}" if n else slug)
    return out


def test_doc_links_point_to_a_page_and_section_that_exist():
    broken = []
    for page in sorted((ROOT / "docs").rglob("*.md")):
        text = re.sub(r"```.*?```", "", page.read_text(encoding="utf-8"), flags=re.S)
        for target in re.findall(r"\]\(([^)\s]+)\)", text):
            if "://" in target or target.startswith("mailto:") or "<" in target:
                continue
            path, _, anchor = target.partition("#")
            file = (page.parent / path).resolve() if path else page
            if path and not file.is_relative_to(ROOT):
                continue  # a GitHub web link out of the repository
            if not file.exists() or (anchor and file.suffix == ".md" and anchor not in anchors(file)):
                broken.append(f"{page.relative_to(ROOT)}: {target}")
    assert not broken, "\n".join(broken)
