"""Shows what a rewrite of knowledge-base pages lost: `python -m another_macro.docs_compare origin/main <page>...`

For each page it lists every coordinate, number, date, name and link that is there fewer times than at the base
ref, and every word that is gone altogether. Each one is restored or explained by hand.
"""
from __future__ import annotations

import re
import subprocess
import sys
from collections import Counter
from pathlib import Path

KINDS = {
    "coordinate": r"\(0\.\d+, 0\.\d+\)",
    "date": r"\d{4}-\d{2}-\d{2}",
    "number": r"\d+(?:[.,]\d+)*",
    "name": r"\b[A-Z][a-z'’]+(?:[ -][A-Z][a-z'’]+)*\b",
    "link": r"\]\(([^)\s]+)\)",
}


def lost(before: str, after: str) -> dict[str, list[str]]:
    out = {}
    for kind, pattern in KINDS.items():
        old, new = Counter(re.findall(pattern, before)), Counter(re.findall(pattern, after))
        gone = [f"{value} ({count} -> {new[value]})" for value, count in sorted(old.items()) if new[value] < count]
        if gone:
            out[kind] = gone
    words = lambda text: set(re.findall(r"[a-z]{2,}", text.lower()))
    gone = sorted(words(before) - words(after))
    if gone:
        out["word"] = gone
    return out


def main(argv: list[str]) -> int:
    base, pages = argv[0], argv[1:]
    for page in pages:
        before = subprocess.run(["git", "show", f"{base}:{page}"], check=True, capture_output=True,
                                encoding="utf-8").stdout
        print(f"== {page}")
        for kind, values in lost(before, Path(page).read_text(encoding="utf-8")).items():
            print(f"  {kind}: {', '.join(values)}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
