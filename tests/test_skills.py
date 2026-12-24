"""Every file, section and command a skill names exists."""
import re
from pathlib import Path

from another_macro.cli import build_parser

ROOT = Path(__file__).resolve().parents[1]
SKILLS = ROOT / ".claude/skills"
PAGES = sorted(SKILLS.rglob("*.md"))
CONNECTOR_PREFIXES = (".claude/", "core/", "docs/", "macros/", "src/", "android/", "tests/")


def commands():
    sub = next(a for a in build_parser()._actions if a.dest == "command")
    return set(sub.choices)


def anchors(path):
    heads = re.findall(r"^#{1,6} (.+)$", path.read_text(encoding="utf-8"), re.M)
    return {re.sub(r"[^a-z0-9 _-]", "", h.lower()).replace(" ", "-") for h in heads}


def test_links_in_skills_lead_somewhere():
    bad = []
    for page in PAGES:
        for target in re.findall(r"\]\(([^)\s]+)\)", page.read_text(encoding="utf-8")):
            if "://" in target:
                continue
            file, _, anchor = target.partition("#")
            path = (page.parent / file).resolve() if file else page
            if not path.exists() or (anchor and anchor not in anchors(path)):
                bad.append(f"{page.relative_to(ROOT)}: {target}")
    assert not bad


def test_paths_named_in_skills_exist():
    bad = []
    for page in PAGES:
        for name in re.findall(r"`([^`\n ]+)`", page.read_text(encoding="utf-8")):
            if name.startswith(CONNECTOR_PREFIXES) and not re.search(r"[<*{]", name):
                if not (ROOT / name.rstrip("/")).exists():
                    bad.append(f"{page.relative_to(ROOT)}: {name}")
    assert not bad


def test_tool_commands_named_in_skills_exist():
    known = commands()
    bad = []
    for page in PAGES:
        text = page.read_text(encoding="utf-8")
        code = re.findall(r"`([^`]+)`", text) + re.findall(r"^another-macro .*$", text, re.M)
        for chunk in code:
            for cmd in re.findall(r"(?<![\w./-])another-macro (\S+)", chunk):
                if cmd not in known:
                    bad.append(f"{page.relative_to(ROOT)}: another-macro {cmd}")
    assert not bad
