"""Every dungeon macro has its wiki page, phone notes and icons page, or says "not shared yet"."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
KB = ROOT / "docs/knowledge-base"
LEARNED = KB / "learned/dungeons"
EXTERNAL = KB / "external"
TABLE = LEARNED / "README.md"
NOT_SHARED = "not shared yet"


def table_rows():
    """The per-dungeon table: macro stem -> (mapping cell, wiki cell)."""
    rows = {}
    for line in TABLE.read_text(encoding="utf-8").splitlines():
        cells = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cells) != 3:
            continue
        m = re.match(r"\[([a-z0-9-]+)\.md\]\(\1\.md\)", cells[1])
        if m:
            rows[m.group(1)] = (cells[1], cells[2])
    return rows


def dungeon_stems():
    return sorted(p.stem for p in (ROOT / "macros/dungeon").glob("*.yaml"))


def test_every_dungeon_has_a_table_row():
    rows = table_rows()
    missing = [d for d in dungeon_stems() if d not in rows]
    assert not missing, f"add a row to {TABLE.relative_to(ROOT)}: {missing}"


def test_every_dungeon_has_its_learned_page():
    for d in dungeon_stems():
        assert (LEARNED / f"{d}.md").is_file(), f"missing learned/dungeons/{d}.md"


def test_every_dungeon_has_its_wiki_page_or_says_not_shared():
    rows = table_rows()
    for d in dungeon_stems():
        wiki = rows[d][1]
        if (EXTERNAL / "dungeons" / f"{d}.md").is_file():
            continue
        assert NOT_SHARED in wiki, f"{d}: no external/dungeons/{d}.md and the table does not say '{NOT_SHARED}'"


def test_every_dungeon_has_icons_or_says_not_shared():
    rows = table_rows()
    for d in dungeon_stems():
        icons = list(LEARNED.glob(f"{d}-icons.md")) + list(LEARNED.glob(f"{d}-*-icons.md"))
        if icons:
            continue
        assert NOT_SHARED in rows[d][0], f"{d}: no icons page and the table does not say '{NOT_SHARED}'"


def test_table_links_resolve():
    text = TABLE.read_text(encoding="utf-8")
    for target in re.findall(r"\]\(([^)#]+\.md)(?:#[^)]*)?\)", text):
        assert (LEARNED / target).resolve().is_file(), f"broken link in the table: {target}"


def test_external_pages_start_with_a_source_line():
    for page in sorted(EXTERNAL.rglob("*.md")):
        if page.name == "README.md":
            continue
        head = page.read_text(encoding="utf-8").splitlines()[:6]
        assert any(line.startswith("Source:") for line in head), f"{page.relative_to(ROOT)}: no 'Source:' line"
