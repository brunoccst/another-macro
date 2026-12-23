"""Every dungeon macro has one page with its wiki facts, phone notes and map icons, or says "not shared yet"."""
import re
from pathlib import Path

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
