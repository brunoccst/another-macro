"""Fills the generated tables of docs/progress.md from the repo's own files.

The dungeon list is the "All dungeons" table of docs/macros.md, the docs columns are the sections of the
dungeon pages under docs/knowledge-base/dungeons/, and the cat list is cat_spots.yaml, so no status is kept in two places.
Text outside the `<!-- generated:NAME -->` blocks is written by hand and left alone.
"""
from __future__ import annotations

import re
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[2]
PAGE = ROOT / "docs/progress.md"
PLAN = ROOT / "docs/macros.md"
KNOWLEDGE = ROOT / "docs/knowledge-base"
CATS = ROOT / "src/another_macro/scenarios/cat_scratchbook/templates/cat_spots.yaml"


WIKI, PHONE, ICONS = "## From the wiki", "## Found on the phone", "## Icons on the area maps"
# the one line a section holds when there is nothing in it yet (docs/templates.md)
EMPTY = {PHONE: "Not checked on the phone yet.", ICONS: "No picture of the area maps yet."}


def has_section(lines: list[str], heading: str) -> bool:
    """True when the page has the section and it holds more than its "nothing yet" line."""
    if heading not in lines:
        return False
    start = lines.index(heading) + 1
    end = next((i for i in range(start, len(lines)) if lines[i].startswith("## ")), len(lines))
    body = [x.strip() for x in lines[start:end] if x.strip()]
    return body != [EMPTY.get(heading)]


def dungeons() -> list[dict]:
    """One dict per row of the "All dungeons" table: what exists for that dungeon."""
    out = []
    for line in PLAN.read_text(encoding="utf-8").splitlines():
        m = re.match(r"\| `([a-z0-9_]+)` \| (.+?) \| \w+ \| (.+?) \|$", line)
        if not m:
            continue
        slug = m.group(1).replace("_", "-")
        page = KNOWLEDGE / f"dungeons/{slug}.md"
        sections = page.read_text(encoding="utf-8").splitlines() if page.exists() else []
        out.append({
            "name": m.group(2),
            "macro": m.group(3) != "todo",
            "untested": m.group(3).endswith(", not tested"),
            "wiki": has_section(sections, WIKI),
            "notes": has_section(sections, PHONE),
            "icons": has_section(sections, ICONS),
        })
    return out


def cats() -> list[dict]:
    """One dict per cat spot: its place and how far its fixed route is."""
    spots = yaml.safe_load(CATS.read_text(encoding="utf-8"))
    out = []
    for name, spot in spots.items():
        if spot.get("path"):
            state = "stored"
        elif spot.get("sweep_ms"):
            state = "short sweep"
        else:
            state = "to do"
        out.append({"name": name, "era": spot.get("era") or "", "state": state})
    return out


def _mark(done: bool) -> str:
    return "✅" if done else "-"


def blocks() -> dict[str, str]:
    d = dungeons()
    c = cats()
    summary = ["| Process | Done |", "|---|---|"]
    for label, key in (("Dungeons with a macro", "macro"), ("Dungeons with wiki facts stored", "wiki"),
                       ("Dungeons with phone notes", "notes"), ("Dungeons with icon maps", "icons")):
        summary.append(f"| {label} | {sum(x[key] for x in d)} / {len(d)} |")
    summary.append(f"| Dungeon macros not tested yet | {sum(x['untested'] for x in d)} / {sum(x['macro'] for x in d)} |")
    for label, state in (("Cats with a stored route", "stored"), ("Cats found by a short sweep", "short sweep")):
        summary.append(f"| {label} | {sum(x['state'] == state for x in c)} / {len(c)} |")

    # dungeons with the most done first, then the order of the full list
    order = sorted(d, key=lambda x: -(2 * x["macro"] + x["wiki"] + x["notes"] + x["icons"]))
    dungeon_rows = ["| Dungeon | Macro | Wiki facts | Phone notes | Icon maps |", "|---|---|---|---|---|"]
    dungeon_rows += [f"| {x['name']} | {'built, not tested' if x['untested'] else _mark(x['macro'])} | {_mark(x['wiki'])} | {_mark(x['notes'])} | {_mark(x['icons'])} |"
                     for x in order]

    cat_rows = ["| Cat | Era | Fixed route |", "|---|---|---|"]
    rank = {"stored": 0, "short sweep": 1, "to do": 2}
    cat_rows += [f"| {x['name']} | {x['era']} | {x['state']} |" for x in sorted(c, key=lambda x: rank[x["state"]])]

    return {"summary": "\n".join(summary), "dungeons": "\n".join(dungeon_rows), "cats": "\n".join(cat_rows)}


def render(text: str) -> str:
    """The page with every generated block filled in again."""
    for name, body in blocks().items():
        start, end = f"<!-- generated:{name} -->", f"<!-- /generated:{name} -->"
        head, found, rest = text.partition(start)
        _, closed, tail = rest.partition(end)
        if not found or not closed:
            raise ValueError(f"docs/progress.md has no {name} block")
        text = f"{head}{start}\n{body}\n{end}{tail}"
    return text


def main(write: bool = False) -> int:
    text = PAGE.read_text(encoding="utf-8")
    new = render(text)
    if write:
        PAGE.write_text(new, encoding="utf-8")
        return 0
    if new != text:
        print("docs/progress.md is out of date: run `another-macro progress --write`")
        return 1
    return 0
