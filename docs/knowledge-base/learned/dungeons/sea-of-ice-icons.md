# Sea of Ice: icons on the maps' area maps (learned)

Source: three screenshots of the wiki's area-map pictures (Sea of Rigor, Sea of Heat, Sea of
Splendor) that the user shared on 2026-12-14. Text only, no image. Wiki labels on them: START,
FEAR (a Horror), BOSS, and red arrows for the way between maps. Sea of Splendor is map 3's rare
name (the same layout as Sea of Color). Wiki facts: [external page](../../external/dungeons/sea-of-ice.md).
Stored data compared against: `macros/dungeon/sea-of-ice.yaml` (AGENTS.md 6.9a).

## Conversion

Each wiki picture is ~1000 px wide. Phone coordinates (x, y = fractions of the screen) were fitted to
the stored streets: x = x0 + (px - px0) / 1235 and y = y0 + (py - py0) / 560, with anchors
Rigor (307,188) = (0.345,0.334); Heat (415,270) = (0.428,0.474); Splendor (365,175) = (0.389,0.310).
Check: every stored chest, street end and exit lands within 0.02 of its icon, so the layouts agree.
Icons for a bag, fish, jar or Horror are drawn ~0.03-0.05 above their street spot; the numbers
below are the spot ON the street (icon position moved down). Chests sit on the street. Read by
eye, +-0.015. Not checked on the phone.

## Map 1, Sea of Rigor

- START label and a lone "!" at (0.400, 0.283); arrival eye at (0.430, 0.334) on the top street's right end.
- chests (2): (0.360, 0.590), (0.674, 0.728)
- bags with "!" (3): (0.418, 0.475), (0.449, 0.586), (0.658, 0.618)
- jar (shrimp icon) (1): (0.514, 0.475)
- fish (1): (0.612, 0.618)
- exit (double arrow, red arrow in): under the last street's left end, (0.610, 0.790); the street end is (0.590-0.615, 0.727)
- no FEAR mark, no door sign

## Map 2, Sea of Heat

- arrival: double arrow (0.585, 0.284) with the eye on (0.584, 0.333) (top right, red arrow in)
- chests (2): (0.581, 0.474), (0.426, 0.686)
- bags with "!" (3): (0.605, 0.333), (0.503, 0.474), (0.503, 0.672)
- fish (2): (0.424, 0.474), (0.521, 0.586)
- FEAR fish icon on the short stub above the second street: (0.473, 0.333)
- door sign at the top (0.499, 0.333), a down arrow just below it at (0.499, 0.405)
- exit: double arrow at the bottom (0.473, 0.735), red arrow in

## Map 3, Sea of Splendor (Color)

- arrival: double arrow (0.610, 0.239) with the eye on (0.610, 0.289) (top right, red arrow in)
- chests (2): (0.389, 0.310), (0.548, 0.530)
- bags with "!" (5): (0.577, 0.405), (0.450, 0.405), (0.517, 0.530), (0.404, 0.642), (0.577, 0.783)
- fish (2): (0.514, 0.279), (0.610, 0.642)
- FEAR mark on a white sprite on the third street: (0.478, 0.642)
- door sign at the top (0.498, 0.346), a down arrow below it at (0.498, 0.405)
- exit: double arrow at the bottom (0.476, 0.790), labelled BOSS (leads to The Abyss)

## Against the stored data (2026-12-14)

- **Matches**: all 6 chests, all fish icons except the FEAR ones below, map 1's jar, both sparkle spots on maps 1 and 3 that the data keeps, map 2's two bag spots, every exit, every street end.
- **FEAR = the "fish" icons the macro left out**: map 2's stub icon (0.476) and map 3's (0.483, 0.642) are the Horror marked FEAR, not a catchable common fish (notes: [sea-of-ice.md](sea-of-ice.md)). Keep them out of the fish list; a Horror is a battle, not a harpoon stop.
- **Bags = sparkle spots (user, 2026-12-14)**: the wiki's 3, 3 and 5 bag spots per map are all sparkle spots.
  The data now stores them all (2026-12-14): map 1 added (0.449, 0.586); map 2 added (0.508, 0.474);
  map 3 added (0.450, 0.405), (0.404, 0.642), (0.577, 0.783). Only as many show per run as the Pip count, so
  the run walks every spot and a spot with no sparkle is reported as missed. Not run on the phone yet.
- **Map 1 arrival**: the eye sits at (0.430, 0.334); the data's arrival is (0.366, 0.334). Maps 2 and 3 agree within 0.02. The START "!" is at (0.400, 0.283); the data's fish 1 is at (0.436, 0.334), whose icon would be at about (0.436, 0.29): possibly the START "!" is that fish icon covered by the label. Not resolved.
- **Door sign and down arrow (user, 2026-12-14)**: not map icons. They are the see-through overlay of the actual door of the previous area. Ignore them.
- Map 1 chest 2: icon (0.674) vs data (0.652): the street ends at 0.655, the icon overhangs it.
- **Horror spots stored (2026-12-14)**: the data's `horrors:` holds map 2 (0.473, 0.474) and map 3 (0.478, 0.642), walked only with the macro option `hunt_horrors`. Map 3's spot is on a stored street. Map 2's wiki icon sits on a short stub above the second street that the stored layout does not have (its top street starts at x 0.536), so the spot is taken on the street right under the stub. Whether the Horror starts its battle from there is not checked on the phone; a Horror that does not come is reported in the run outcome and skipped.

## Open questions

What is left open is named in the sections above and in the [mapping notes](sea-of-ice.md).
