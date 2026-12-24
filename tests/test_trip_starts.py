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
    "Xeno-Domain 2F Research Sector (1F below Xianhua's Lab)",
}

# Cat spots whose trip still goes to a field's name (`travel: false` in known_places.yaml: not a travel point), which
# has no travel dialog: each needs a neighbouring place and a walk-in mapped on the phone, then
# leaves this list. Never add to it.
TO_FIELD = {
    "Zero Point - East",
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


def test_no_cat_trip_goes_to_a_field_name():
    places, bad = known(), []
    for name, s in cr.load_spots().items():
        entries = [p for p in places.get(s["place"], []) if p["era"] == s["era"]]
        if any(p.get("travel") is False for p in entries):
            bad.append(name)
    assert set(bad) == TO_FIELD, f"trips to a field name changed: {sorted(set(bad) ^ TO_FIELD)}"


def test_code_trips_start_from_a_world_map_place():
    places = known()
    for f in (ROOT / "android").rglob("*.kt"):
        if "/test/" in str(f):
            continue
        for era, place in re.findall(r'Trip\("([^"]+)",\s*"([^"]+)"', f.read_text(encoding="utf-8")):
            assert place in places and era in [p["era"] for p in places[place]], f"{f.name}: {place}"


# Places with no stored way yet: the run saw them only by the map's buttons or in an island's panel (a first trip
# learns the way). Never add to it.
NO_PATH = {
    "Snake Bone Island", "Temporal Surveillance Ship Kairos", "Snake Tail Corabel", "Snake Spine Gabaraki", "Konium",
    "Konium Bridge", "Snake Liver Damaku", "Snake Neck Igoma", "Snake Dream", "Snake Skull Mescita",
}


def test_every_unlocked_place_has_a_stored_way():
    bad = {name for name, entries in known().items() for e in entries if e.get("unlocked") is not False and "path" not in e}
    assert bad == NO_PATH, f"places without a stored way changed: {sorted(bad ^ NO_PATH)}"
    for name, entries in known().items():
        for e in entries:
            assert ("path" in e) == ("spot" in e), name
            assert not (e.get("unlocked") is False and "path" in e), name
