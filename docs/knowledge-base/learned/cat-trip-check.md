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

## Mapped by hand on the phone (2026-12-05, evening)

Each failure was looked at on the phone (World Map, the place's panel, the area map title after
the walk). What was found, and what `cat_spots.yaml` now holds:

- **Tower of Time 7F**: Tower of Time's panel has "Tower of Time" and "8F Room of Time". From the
  8F arrival, the floor door just below the party leads down to "Tower of Time 7F" (tapping its
  bubble worked; the data flicks down). `sub: 8F Room of Time`, `enter: [D]`.
- **Beast King's Castle Throne Room**: an entry of Beast King's Castle's panel ("Beast King's
  Castle Throne Room"). `place: Beast King's Castle`, `sub` = that entry.
- **Demon's Den Lv 1**: the trip lands on "Demon's Den" (a short strip); about 3.5 s of walking
  left there is a floor door down; it leads to "Demon's Den Level 1". `approach: [L 3500, D]`.
- **Man-eating Marsh**: a travel point itself; the trip arrives there directly.
- **Kuruchi Cove** (the clue writes "Kurochi"; the map title is "Kuruchi Cove"): no travel dialog.
  From Zami's arrival: left about 2.7 s, up to the street above, then left past Zami's west end.
  `approach: [L 2700, U, L 10000, L 6000]`.
- **Talgana Mountain Trail**: no travel dialog. Funeral Cavern's arrival has a door just below the
  party; a flick down comes out on Talgana Mountain Trail. `enter: [D]`.
- **Route 99**: Industrial Ruins' trip lands on "Industrial Ruins Area A" by a door below the
  party; it opens onto Route 99 (top-left). `enter: [D]`.
- **Wasteland**: Angal Settlement's arrival street runs out west into Wasteland (about 16 s of
  walking left in all). `approach: [L 10000, L 6000]`.
- **Nuaru Uplands**: Moonlight Forest's trip lands on "Moonlight Forest Entrance" by a door below
  the party; it opens onto Nuaru Uplands. `enter: [D]`.
- **Snake Spine Gabaraki**: no travel dialog. Snake Liver Damaku's arrival has a door below the
  party; it opens onto Snake Spine Gabaraki. `enter: [D]`.
- **Rucyana Sands**: from Zarbo's arrival street, left about 2 s to the stairs, down one street,
  then left past Zarbo's west end. `approach: [L 2000, D, L 10000, L 6000]`.
- **Sarupa** and **Snake Liver Damaku** travelled fine when tried alone (the check's failure
  there didn't repeat); no change.
- The walks and flicks were done by hand; their hold times are estimates, and the next trip check
  confirms them.

Still open (need more mapping, or the user's help):

- **Xeno-Domain 2F Research Sector**: the Xeno-Domain label has no panel; the trip lands on
  "Xeno-Domain Entrance" and the way up to the research floors wasn't found.
- **Vermillion Road** (map title "Vermilion Road"): south of Nagsham on the World Map; Nagsham's
  area map is big, and the way out south wasn't found by hand.
- **Kunlun Mountains**: not a travel point; the way in (from Specter Palace's outside street, R
  3000 then the exit bubble, see cat-scratchbook.md) needs a tap step the approach doesn't have.
- **Lake Tiilen, Zol Plains, Charol Plains, Vasu Mountains, Hokishi Forest, Elzion Airport,
  Zero Point - East**: field names on the World Map (plain text labels); each needs a neighbouring
  travel point and a walk-in. Seen: Charol Plains lies between Vega Forest and Sarupa, Vasu
  Mountains by Nadara Volcano and Purgatory, Zol Plains south of Ratle, Lake Tiilen by Man-eating
  Marsh, Hokishi Forest north of Gadaro, Elzion Airport east of Elzion, Zero Point west of
  Nazrik. Sarupa's way west wasn't found by hand (its streets need flicks at the right spots).
