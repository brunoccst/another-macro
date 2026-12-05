"""Every trip by the World Map starts from a real World Map place (known_places.yaml)."""
import re
from pathlib import Path

import yaml

from another_macro import cat_routes as cr

ROOT = Path(__file__).resolve().parent.parent
KNOWN = cr.SPOTS.parent / "known_places.yaml"

# Cat spots whose place has no World Map label (yet): each needs a walk-in mapped on the phone
# (`enter`, `approach` or `walk_to` in cat_spots.yaml), then leaves this list. Never add to it.
UNMAPPED = {
    "Tower of Time 7F",
    "Xeno-Domain 2F Research Sector (1F below Xianhua's Lab)",
    "Beast King-s Castle, Throne Room",
    "Demon's Den Lv 1",
}


def known():
    data = yaml.safe_load(KNOWN.read_text(encoding="utf-8"))
    return {k: v if isinstance(v, list) else [v] for k, v in data.items()}


def test_every_cat_spot_starts_from_a_world_map_place():
    places, bad = known(), []
    for name, s in cr.load_spots().items():
        walks_in = s.get("walk_to") or s.get("enter") or s.get("approach")
        if s["place"] in places:
            assert s["era"] in [p["era"] for p in places[s["place"]]], f"{name}: {s['place']} is not on the {s['era']} map"
        elif not walks_in:
            bad.append(name)
    assert set(bad) == UNMAPPED, f"unmapped spots changed: {sorted(set(bad) ^ UNMAPPED)}"


def test_code_trips_start_from_a_world_map_place():
    places = known()
    for f in (ROOT / "android").rglob("*.kt"):
        if "/test/" in str(f):
            continue
        for era, place in re.findall(r'Trip\("([^"]+)",\s*"([^"]+)"', f.read_text(encoding="utf-8")):
            assert place in places and era in [p["era"] for p in places[place]], f"{f.name}: {place}"
