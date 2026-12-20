# Dogma Tower: icons on the game's area maps (learned)

Source: three area-map screenshots (1000 x 507) of Dogma Tower's maps 1 to 3 that the user shared on
2026-12-14. Text only, no images. The boss map (Basement Mausoleum) has no minimap. Mapping notes:
[dogma-tower.md](dogma-tower.md). Data: `macros/dungeon/dogma-tower.yaml`, `dungeon:` block.

## Conversion

Phone y = py / 507 (the three street rows land on 0.367 / 0.499 / 0.635, stored as 0.363 / 0.497 /
0.631). Phone x = 0.889 * px / 1000 + c, with c = 0.049 (map 1), 0.017 (map 2), 0.024 (map 3): the
scale and the offsets were fitted on the stairs' street links the project had already stored,
and they agree on every link to +-0.005. Icon positions were read by eye: +-0.015.

## Icons

The icon kinds: chest (gold), stairs with a gold eye (the way on to the next map), step-shaped
stairs (the way back up, the arrival), and a grey stairs icon with a down arrow below the map
(an entry marker; it is not on a street and is not a stop).

| Map | Chests (phone x, y) | Exit (eye) | Arrival | Entry marker |
|---|---|---|---|---|
| 1 Basement Entrance | (0.393, 0.365), (0.494, 0.363) | (0.629, 0.39), top row's east end | none drawn; bottom street (stored 0.5175, 0.631) | (0.363, 0.797) |
| 2 Gloomy Corridor | (0.369, 0.629), bottom street | (0.428, 0.40), top row | step icon (0.648, 0.465), middle row east | (0.245, 0.793) |
| 3 Desolate Space | (0.634, 0.361), (0.477, 0.631), (0.559, 0.631) | (0.653, 0.533), middle row east | step icon (0.434, 0.462), middle row west | (0.634, 0.793) |

Chest counts (2, 1, 3) match the wiki's table. No enemies, sparkles, fish or doors are drawn.

## Streets (three rows on every map)

Rows: top 0.363, middle 0.497, bottom 0.631. Street links (phone x) between rows:

| Map | Top to middle | Middle to bottom |
|---|---|---|
| 1 | 0.356, 0.516, 0.580 | 0.388, 0.451, 0.612 |
| 2 | 0.378, 0.541 | 0.431, 0.597 |
| 3 | 0.366, 0.485, 0.570 | 0.400, 0.600 |

These are the stored links; the pictures give the same x within 0.015 (picture pixels: map 1 345, 525, 597 and 381, 453, 633; map 2 404, 595 and 461, 652; map 3 384, 518, 613 and 422, 651).

## Against the stored data

Every chest, exit, arrival and link of the three maps matches the stored values within 0.015
(map 1's second chest reads 0.494 against 0.484 stored). Nothing needed changing. Street ends
that differ by up to 0.025 (map 1's bottom row west end, map 2's bottom row west end) are where
the picture's chest icons or the party hide the street; the phone measurements win there.

## Open questions

What is left open is named in the sections above and in the [mapping notes](dogma-tower.md).
