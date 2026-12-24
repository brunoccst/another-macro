"""A dungeon macro starts with only the options it declares: the shared dungeon code must not require more."""
import re
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[1]
LOGIC = ROOT / "android/app/src/main/java/anothermacro/logic"
# the code every `another_dungeon` run goes through
SHARED = ["AnotherDungeon.kt", "Rucyana.kt", "FieldCheck.kt"]
# `ctx.bool("x")` and its siblings throw when the macro has no option `x`
STRICT = re.compile(r'\bctx\.(?:bool|str|int|double)\("([a-z0-9_]+)"\)')


def dungeon_macros():
    for path in sorted((ROOT / "macros/dungeon").glob("*.yaml")):
        macro = yaml.safe_load(path.read_text(encoding="utf-8")) or {}
        if "another_dungeon:" in path.read_text(encoding="utf-8"):
            yield path.name, macro.get("params") or {}


def test_shared_dungeon_code_needs_no_undeclared_option():
    read = {name for file in SHARED for name in STRICT.findall((LOGIC / file).read_text(encoding="utf-8"))}
    missing = {f"{macro}: {name}" for macro, params in dungeon_macros() for name in read if name not in params}
    assert not missing, f"read an undeclared option with option(ctx, ...), not ctx.bool: {sorted(missing)[:10]}"
