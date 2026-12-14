# Moonlight Forest: icons on the game's area maps (learned)

Source: three area-map screenshots (1200 x 675) of Moonlight Forest's maps 1 to 3 (Entrance, Beast
Road, Natural Path) that the user shared on 2026-12-14. Text only, no images. The boss map (Center)
has no minimap. Mapping notes: [moonlight-forest.md](moonlight-forest.md). Wiki facts:
[knowledge base](../../external/dungeons/moonlight-forest.md). Data: `macros/dungeon/moonlight-forest.yaml`,
`dungeon:` block.

## Conversion

Phone x = (1.6 px + 240) / 2400, phone y = 1.6 py / 1080 (the formula in
[moonlight-forest.md](moonlight-forest.md); the three street rows land on 0.39 / 0.50 / 0.61,
stored as 0.391 / 0.499 / 0.609). Icon positions were read by eye: +-0.015. Every icon below agrees
with the stored layout to that margin, so no macro data changed.

## Icons

The icon kinds seen: chest (gold), blue box (where the party arrives), red box (the way on: a
white double arrow), blue star with a triangle (a Horror, the Forest Guardian), a red double arrow
(see the open question), a gold teardrop (the party's own marker in the screenshot, not a stop).

| Map | Chests (phone x, y) | Exit (red box) | Arrival (blue box) | Horror | Other |
|---|---|---|---|---|---|
| 1 Entrance | (0.492, 0.502) middle row, right end of its left part; (0.397, 0.606) bottom row | (0.370, 0.356), above the top row's left end | (0.616, 0.607), bottom row's east end | (0.515, 0.393), top row, left end of its right part | a big open chest by the arrival is scenery |
| 2 Beast Road | (0.489, 0.388), top row | (0.340, 0.356), above the top row's left end | (0.627, 0.647), below the bottom row's east end | (0.379, 0.499), middle row, left part | red double arrow (0.381, 0.449); party marker (0.490, 0.609) |
| 3 Natural Path | (0.380, 0.388) and (0.543, 0.388), top row; (0.585, 0.613), bottom row | (0.355, 0.575), above the bottom-left street's west end | (0.645, 0.536), right of the middle row's east end | none drawn | party marker (0.335, 0.609) |

Chest counts (2, 1, 3) match the wiki's table. The art behind map 1 shows a big beast; it is
background, not an icon. No sparkles, fish, jars or doors are drawn.

## Against the stored data

- Chests: all six within 0.01 of the stored chest spots.
- Exits and arrivals: the x of every red and blue box is within 0.01 of the stored `exit` and
  `arrival` x; the icons sit a little above or below the street (the boxes are drawn off the street).
- Streets: the row heights and the left and right ends of the street parts read off the wiki match
  the stored `segs` and `links` within 0.015.
- Horrors (2, maps 1 and 2) are not stops in the stored routes. They drop Forest's Secret (Hard)
  and Golden Fruit (Very Hard) (see the wiki facts).

## Open

- The red double arrow on map 2 sits on the stairs between the top and middle rows (stored link at
  0.373, icon at 0.381). Not confirmed what it marks (Magical Forest's double arrows were
  entrances to other areas, ignored).
- Whether the macro should hunt the two Horrors for their drops.

## Horror spots stored (2026-12-14)
The data's `horrors:` holds map 1 (0.515, 0.391) and map 2 (0.379, 0.499), both on stored streets, walked only with the macro option `hunt_horrors`. Not checked on the phone; a Horror that does not come is reported in the run outcome and skipped.
