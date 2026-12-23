# Underworld: icons on nine area maps, as phone coordinates (learned)

Source: nine pictures the user shared on 2026-12-14: Zero Point, Demon's Den (labels "Key" and a
mushroom), Dimensional Cathedral (labels "Key" and a mirror), Ark of the Underworld (a note "only
accessible after opening wooden chest"), Mark of God's Tomb, and four of Nazrik, City of Shadows
(two with red numbers 1-3 and 1-5). Text only, no image saved. They are the pictures of the wiki page
"Underworld (Another Dungeon)", revision 319653 ([facts](../../external/dungeons/underworld.md), shared
2026-12-23).
Compared against `macros/dungeon/underworld.yaml` (AGENTS.md 6.9a). Not checked on the phone.

## Conversion

Streets are lined up with the stored layout; an icon is drawn a little above its spot, so each
number below is the spot ON the street (icon moved down to the nearest stored row).
Precision: Zero Point, Tomb, Nazrik +-0.02; Den, Cathedral +-0.03; Ark +-0.05 in x (rows exact).

- Full screenshots (Zero Point, Tomb, Nazrik): x = px / width, y = py / height (checked: Zero
  Point arrival eye 0.328 vs stored 0.330, rows 0.278 / 0.390 / 0.499 / 0.610 / 0.720; Tomb
  arrival ring (0.506, 0.638) vs stored (0.508, 0.631)). The two numbered Nazrik pictures are
  1280x598: y = py / 598.
- Den: x = 0.420 + (px - 178) / 1040 from the chests (stored 0.420 / 0.672), rows 0.322, 0.441,
  0.558, 0.677. Cathedral: x = 0.384 + (px - 115) / 1010, rows 0.322, 0.440, 0.558, 0.677.
  Ark: x = 0.411 + (px - 218) / 1216 from the bottom street's left end, rows 0.275, 0.386, 0.499,
  0.609, 0.718.
- Meaning of the marks (from how the stored data lines up, plus the labels): pink or blue chest =
  one of the 4 chests; red star = Horror; double arrow = a door to the next map; round "!" =
  something to take or open at that spot (the wiki calls one in the Den and one in the Cathedral
  "Key"); bars sign = ladder or stairs sign on the ground.

## Zero Point

Rows (y) top stub 0.278, A 0.390, B 0.499, C 0.610, D 0.720. Arrival eye (0.328, 0.496).
- bags with "!" (4): (0.422, 0.390), (0.651, 0.499), (0.506, 0.720), (0.642, 0.720)
- Horror (red star): (0.469, 0.390)
- lone "!" at the east end of row D: (0.686, 0.720)
- double arrow (the Den door): (0.680, 0.754) icon; street end (0.65, 0.720)
- no door icon on the top stub's tip (no snow, no Cat Dogu portal)
- Sparkle spots (fixed, confirmed 2026-12-23): (0.478, 0.278), (0.565, 0.390), (0.491, 0.610),
  (0.615, 0.720). See [underworld.md](underworld.md).

## Demon's Den

- chests (4): (0.420, 0.322), (0.552, 0.441), (0.672, 0.558), (0.412, 0.677)
- "!" (5): (0.364, 0.441) labelled "Key"; (0.414, 0.441); (0.499, 0.322); (0.531, 0.441); (0.549, 0.558)
- mushroom ring (red arrow "mushroom"): (0.641, 0.322) on the top street's right part
- big gold-edged chest: (0.703, 0.312), just past the top street's right end
- Horror: (0.568, 0.677); exit double arrow: (0.318, 0.558)

## Dimensional Cathedral

- chests (4): (0.384, 0.322), (0.574, 0.322), (0.513, 0.440), (0.493, 0.558)
- "!" (5): (0.332, 0.440) labelled "Key"; (0.451, 0.558); (0.557, 0.440); (0.589, 0.558); (0.419, 0.677)
- exit double arrow (to the boss): (0.505, 0.322)
- Horror: (0.634, 0.558)
- dark wooden chest: (0.675, 0.558), row 3's right end
- mirror ring (red arrow "mirror"): (0.699, 0.322); gold-edged chest beside it: (0.717, 0.310), top-right stub

## Ark of the Underworld

Rows: top stub 0.275, row 2 0.386, row 3 0.499, row 4 0.609, row 5 0.718.
- chests (5 pink): row 2 (0.630, 0.386); row 3 (0.417, 0.499) and (0.465, 0.499); row 4 (0.568, 0.609);
  the 5th in a red (locked) street at the top right (0.72, 0.386)
- the red street: a bar at the right of row 2 and a stem down to row 3's right end (about x 0.73);
  the note says it is only accessible after the wooden chest is opened
- wooden chest: top stub, (0.584, 0.262); a "!" at the stub's base (0.557, 0.386)
- "!" (5): (0.557, 0.386); row 4 (0.389, 0.609), (0.490, 0.609), (0.629, 0.609); row 5 (0.568, 0.718)
- door double arrow: (0.472, 0.386); Horror: (0.363, 0.386)

## Mark of God's Tomb

Rows: top 0.368, middle 0.502, bottom 0.638.
- chests (4): (0.453, 0.368), (0.620, 0.497), (0.442, 0.638), (0.580, 0.635)
- Horror: (0.387, 0.502); arrival ring (cyan): (0.506, 0.638)
- door double arrow: (0.508, 0.317), with a second, faded round icon behind it at (0.494, 0.300)
- a large down arrow at the bottom (0.497, 0.825): the way back

## Nazrik, City of Shadows (four pictures, three maps)

Pictures 1 and 2 are one map (the first dungeon map), pictures 3 and 4 another (the upper floor).
- Map 1 (stored map 1; rows 0.382, 0.497, 0.607): steps sign (0.492, 0.357) = the top-street ladder
  the cathedral and ark routes use (stored exit (0.493, 0.382)); a second steps sign far up on a
  faint street (0.392, 0.247); heart icon (0.573, 0.469); door with "!" (0.574, 0.343), drawn as a gear
  in the numbered picture; a bars sign at (0.512, 0.719) on a lower left street the stored layout
  does not have. Red marks: 1 on the heart, 2 at the top street's right end (0.60, 0.39), 3 on the door.
- Upper floor (stored cathedral/ark map 2; rows 0.330, 0.440, 0.556, 0.651): bars signs at (0.356, 0.476)
  (ladder down, stored exit (0.394, 0.440)), (0.456, 0.594) (just under the arrival), and a large one
  below the screen (0.50, 0.86) with a down arrow; house doors (0.500, 0.264), (0.396, 0.407),
  (0.455, 0.517); "!" (0.602, 0.528) beside the door double arrow (0.637, 0.528), both at the middle
  street's right end (the keyhole "!" and the Ark portal). The numbered picture shows doors 1-5
  (1 (0.464, 0.515), 2 (0.531, 0.406), 3 (0.414, 0.406), 4 (0.531, 0.622), 5 (0.516, 0.298)), two
  bars signs and a gear where the "!" is.
- The numbers are the wiki's merchant list. Map 1: 1 Lost Traveler, 2 Nopaew Clan, 3 Child of Chaos.
  Upper floor: 1 Present Man, 2 Future Beast Lady, 3 Antiquity Lady, 4 Future Old Man, 5 Present
  Specter Boy.

## Against the stored data (2026-12-14)

- **Matches**: Den chests (4, within 0.02), Cathedral chests (4, within 0.023), Tomb chests (4: the
  icons sit 0.02-0.03 outside the stored x, the stored spots are where the "!" shows), Ark chests on
  rows 2, 3, 3, 4, every Horror row, every door/exit row, the Zero Point rows, Nazrik map 1 and the
  upper floor's rows, arrival and the two exits (ladder up, ladder down).
- **Ark: a 5th chest the macro does not take.** The wiki picture shows 5 pink chests; the data keeps 4.
  The 5th is in a red street at the top right, reached only after the wooden chest at the top stub is
  opened (wiki: the way there is cleared with a bought tool). The wiki counts 4 chests for the Ark, so the
  data is not changed. Not checked on the phone.
- **Wooden and gold-edged chests**: Cathedral row 3's right end (dark wooden), Cathedral top-right and
  Den top-right (gold-edged), Ark top stub (wooden). The notes already say two one-time chests are
  skipped in the Cathedral (hidden room above row 2's left end, top-right stub): the "Key" "!" at
  (0.332, 0.440) is at that hidden room's entrance. Whether the dark wooden chest on row 3 is a third
  one is not known.
- **"Key", mushroom and mirror** (Den, Cathedral; wiki): the "Key" "!" is the mark that needs the
  Crooked-Tailed Cat Key (one-time armor). The mushroom (Aged Mushroom) and mirror (Prayer Mirror) are
  tools bought to clear a barricade on the way to the wooden chest. The macro takes none of them.
- **Zero Point's lone "!"** next to the Den door (0.686, 0.720) is not a bag: not in the data.
- **Nazrik**: a heart icon, a door with "!"/gear and a lower left street with a bars sign are not in
  the stored map 1. The upper floor has three house doors; the data uses none.
- Nothing in the stored data was changed: every difference needs the user or the phone first.

## Horror spots stored (2026-12-14)
The data's `horrors:` holds Demon's Den (0.568, 0.677), Dimensional Cathedral (0.634, 0.558), Ark of the Underworld (0.363, 0.386) and Mark of God's Tomb (0.412, 0.499), all on stored streets, walked only with the macro option `hunt_horrors`. The Tomb icon (0.387, 0.502) is 0.025 off the stored street, so the spot is the street's west end: unverified. Zero Point's Horror (0.469, 0.390) is not stored: that map has no stored layout (it is swept at run time), so no fixed leg can reach it. A Horror that does not come is reported in the run outcome and skipped. Not checked on the phone.

## Open questions

What is left open is named in the sections above and in the [mapping notes](underworld.md).
