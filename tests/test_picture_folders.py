"""Every macro loads the folder of each picture and screen it names (the common folder is always loaded)."""
import re
from pathlib import Path

import yaml

from another_macro import macro_pack

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "src/another_macro"
# plugin steps that look for a picture themselves (the Kotlin in android/.../logic)
STEP_PICTURES = {"pick_party": ["menu_party_button"]}


def _libraries():
    libs = {"common": SRC / "assets/templates/library.yaml"}
    libs.update({p.parent.parent.name: p for p in SRC.glob("scenarios/*/templates/library.yaml")})
    return {name: yaml.safe_load(p.read_text(encoding="utf-8")) for name, p in libs.items()}


def test_every_picture_and_screen_is_in_one_folder():
    for key in ("templates", "screens"):
        names = [n for lib in _libraries().values() for n in (lib.get(key) or {})]
        assert sorted(names) == sorted(set(names))


def test_macros_load_the_folders_they_name():
    libs = _libraries()
    pictures = {n: f for f, lib in libs.items() for n in (lib.get("templates") or {})}
    screens = {n: (f, d) for f, lib in libs.items() for n, d in (lib.get("screens") or {}).items()}
    missing = []
    for path in sorted((ROOT / "macros").glob("*/*.yaml")):
        spec = macro_pack.full(path)
        loaded = {"common", *(spec.get("picture_folders") or [])}
        code = yaml.safe_dump(spec)  # no comments
        named = {n for n in pictures if re.search(rf"(?<![A-Za-z_]){n}(?![A-Za-z_])", code)}
        for step, needs in STEP_PICTURES.items():
            if re.search(rf"\b{step}\b", code):
                named.update(needs)
        needed = set()
        for screen in spec.get("screens") or []:
            if screen in screens:
                folder, definition = screens[screen]
                needed.add(folder)
                named.update(definition.get("require", []) + definition.get("reject", []))
        needed.update(pictures[n] for n in named)
        missing += [f"{path.name}: {f}" for f in sorted(needed - loaded)]
    assert not missing
