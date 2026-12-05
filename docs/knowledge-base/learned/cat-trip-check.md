# Cat spot trip check (seen 2026-12-05)

`cat-scratchbook` with `mode: trips` travelled to every spot in `cat_spots.yaml` (73 spots, about
1 h 34 m) without hunting. Result: 50 arrived, 23 failed. Fixed World Map paths were in use
(teleport PR "every trip follows a learned fixed path").

## Arrived after this session's data fixes
Museum - Library (Nilva, panel entry), Light's Fading, Cat Shrine (the start of Inanari Plateau's
way in; the walk to the lower exit is still unmapped).

## Failed: no World Map travel (the place label was not found or gave no travel dialog)
Lake Tiilen, Nuaru Uplands, Zol Plains, Sarupa, Charol Plains, Elzion Airport, Vasu Mountains,
Rucyana Sands, Snake Spine Gabaraki, Snake Liver Damaku, Wasteland, Zero Point - East,
Hokishi Forest.

## Failed: no place at all in the known places (need mapping by hand)
Tower of Time 7F, Xeno-Domain 2F Research Sector, Beast King's Castle Throne Room, Demon's Den Lv 1.

## Failed: the walk across from the travel point did not reach the map
Man-eating Marsh (from Acteul), Route 99 (from Industrial Ruins), Kurochi Cove (from Zami),
Talgana Mountain Trail (from Funeral Cavern), Vermillion Road (from Nagsham), Kunlun Mountains
(from Specter Palace).

Next: look at each failure on the phone one at a time (screenshot of the World Map and the
place's panel), then store the way in `cat_spots.yaml` / `known_places.yaml`.
