# Wyrmrest Isle - Quadra Wastes

What the wiki says about Wyrmrest Isle - Quadra Wastes and where everything sits on its area maps. No macro runs it
yet: read this page before you plan one.

## From the wiki

Source: anothereden.wiki, page "Wyrmrest Isle - Quadra Wastes (Another Dungeon)", revision 319654 (last edited 2025-05-01), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| | |
|---|---|
| Era tab | Antiquity |
| Recommended level | Hard 50, Very Hard 70 |
| Required character | Wryz |
| Story character (Light/Shadow points) | Wryz (Light) |
| Cat Express Ticket (Skip) | yes |
| 3rd reward | light and shadow icons |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |

### Maps

| # | Regular name | Rare name | Chests |
|---|---|---|---|
| 1 | Burning Valley | - | 2 |
| 2 | Misted Wilds | Drowned Wilds | 2 |
| 3 | Blustered Plains | Scoured Plains | 2 |
| 4 | Dragon's Presence (boss) | - | 1 |

### Every item spot

The page does not give the drop rates ("??%"). Each chest holds one of the listed items.

| Map | Chests | Hard | Very Hard |
|---|---|---|---|
| 1 | 1 (left), 2 (top) | Fire Scale, Fire Thickscale or Blazing Jewel x1 | Fire Scale or Fire Thickscale x2, Blazing Jewel x1 |
| 2 and 2 rare | 3 (bottom left), 4 (bottom right) | Water Scale, Water Thickscale or Rushing Jewel x1 (rare: the scales x2) | scales x2, Rushing Jewel x1; rare adds Chant Script |
| 3 and 3 rare | 5 (top), 6 (bottom right) | Wind Scale, Wind Thickscale or Howling Jewel x1 (rare: the scales x2) | scales x2, Howling Jewel x1; rare adds Chant Script |
| 4 | 7 | Murmur Script x2 or x4, or Prayer Script x2 | the same, or Chant Script (0.5%) |

**Sparkle points**: a random number on each map; all 5 on a rare map. Each gives 200 Flamedrake Scales. No
fishing spots are listed.

### Fights

| Enemy | Map | Type | Weak | Resist | HP (Hard / VH) | Speed (Hard / VH) |
|---|---|---|---|---|---|---|
| Flare Zweikopf | 1 | Mob | water | fire, wind | 28,386 / 65,391 | 100 / 138 |
| Flare Heldrago | 1 | Mob | water | fire, wind | 28,386 / 65,391 | 120 / 166 |
| Aqua Cuélebre | 2 | Mob | earth | fire, water | 23,655 / 54,493 | 100 / 138 |
| Aqua Heldrago | 2 | Mob | earth | fire, water | 23,655 / 54,493 | 120 / 166 |
| Gust Cuélebre | 3 | Mob | fire | wind, earth | 28,386 / 65,391 | 100 / 138 |
| Gust Zweikopf | 3 | Mob | fire | wind, earth | 28,386 / 65,391 | 120 / 166 |
| Firewreathed Twotail | 1 | Horror | water | fire, wind, slash | 1.007M / 2.059M | 98 / 128 |
| Waterwreathed White | 2 | Horror | earth | fire, water, blunt | 503,348 / 1.029M | 98 / 128 |
| Windwreathed Violet | 3 | Horror | fire | wind, earth, magic | 838,913 / 1.716M | 159 / 208 |
| Malice Dragon Veilis | 4 | Boss | - | absorbs shade, crystal, thunder | 1.282M / 2.953M | 103 / 141 |

Mobs are level 50 on Hard and 70 on Very Hard, Horrors 60 and 80; the boss's level is "??". No Rare
Horror is listed.

### Special rules

- **Flamedrake Scales** count only if the run is cleared. Mob groups of 2 give 60, groups of 3 give 80, a Horror
  200, the boss 420.
- The page lists mail rewards for collected Flamedrake Scales.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). On Very Hard
  each Opus, Codex and Treatise has 0.1% per reward slot.
- **Materials**: Fated Star Fragment on Very Hard; the page lists none for Hard.
- **Badges**: Main stat INT / PWR / SPD (1st slot), END / INT / SPD (2nd), INT / PWR / SPD (3rd); the page gives no values.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once each**: 10 Chronos Stones for clearing it on Hard, 10 for clearing it on Very Hard.

### Open questions

- Where each chest is: no picture draws one.
- Whether map 1's two sacks are sparkle points or chests.
- Whether Misted Wilds and Blustered Plains are laid out like their rare maps.
- Map 4: no picture.

## Icons on the area maps

Source: the three minimaps (3019 x 1440, and 3014 x 1440 for map 3) on the wiki page above, read 2026-12-23 with a pixel grid laid over them. No
image is saved. Nothing here is checked on the phone yet.

### Conversion

The picture is scaled to 1080 high and centred on the 2400 wide phone screen: phone y = py / height,
phone x = (px x 1080 / height + (2400 - width x 1080 / height) / 2) / 2400. Reading error: +-0.005.
The street rows of these pictures are spaced wider than in the older dungeons (three rows near 0.38 /
0.50 / 0.62, against 0.391 / 0.499 / 0.610 in [Moonlight Forest](moonlight-forest.md#conversion)):
check the scale on the phone before storing any spot.

Icon kinds:

- **Sack with "!"** (grey circle): the game's own pickup icon. The rare maps show five, matching the page's five sparkle points, so we read it as a sparkle point. On map 1 the two could instead be the two chests.
- **Blue star with a triangle**: a Horror and the way it faces.
- **Double arrow** (white, in a box): the game's own walk-through exit icon.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.
- **Faint "!" in a circle** and the "Drakesign" label: background, not map icons.
- **No chest** is drawn on any of the three maps.

### Map 1, Burning Valley

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Gold teardrop | the party's marker when the picture was taken | (0.475, 0.382) | not a stop |
| Double arrow | walk-through exit icon at the east end of the middle row | (0.660, 0.468) | no macro yet |
| Star with a triangle | Horror, facing left, bottom row | (0.615, 0.617) | no macro yet |
| Sack with "!" | pickup spot, middle row, east | (0.539, 0.472) | no macro yet |
| Sack with "!" | pickup spot, bottom row, west | (0.420, 0.586) | no macro yet |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.382 | 0.397 to 0.540 | 0.421, 0.517 |
| 0.499 | 0.350 to 0.667 | 0.373, 0.469, 0.565, 0.629 |
| 0.617 | 0.334 to 0.492; 0.542 to 0.652 | - |

### Map 2, Drowned Wilds (the rare map)

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon at the east end of the top row | (0.661, 0.351) | no macro yet |
| Double arrow | walk-through exit icon at the west end of the bottom row | (0.342, 0.648) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.612, 0.617) | not a stop |
| Star with a triangle | Horror, facing left, top row | (0.461, 0.380) | no macro yet |
| Sack with "!" | sparkle point, top row, east part | (0.581, 0.349) | no macro yet |
| Sack with "!" | sparkle point, middle row, west end | (0.357, 0.469) | no macro yet |
| Sack with "!" | sparkle point, middle row | (0.501, 0.469) | no macro yet |
| Sack with "!" | sparkle point, middle row, east end | (0.661, 0.469) | no macro yet |
| Sack with "!" | sparkle point, bottom row | (0.581, 0.586) | no macro yet |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.380 | 0.351 to 0.493; 0.575 to 0.669 | 0.374, 0.470, 0.598 |
| 0.499 | 0.351 to 0.669 | 0.422, 0.534, 0.645 |
| 0.617 | 0.333 to 0.461; 0.511 to 0.669 | - |

### Map 3, Scoured Plains (the rare map)

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon at the west end of the middle row | (0.349, 0.476) | no macro yet |
| Double arrow | walk-through exit icon at the east end of the top row | (0.638, 0.351) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.515, 0.382) | not a stop |
| Star with a triangle | Horror, facing left, middle row, east part | (0.566, 0.500) | no macro yet |
| Sack with "!" | sparkle point, top row | (0.558, 0.349) | no macro yet |
| Sack with "!" | sparkle point, middle row, west | (0.397, 0.469) | no macro yet |
| Sack with "!" | sparkle point, middle row | (0.477, 0.469) | no macro yet |
| Sack with "!" | sparkle point, bottom row, west | (0.461, 0.586) | no macro yet |
| Sack with "!" | sparkle point, bottom row, east end | (0.653, 0.586) | no macro yet |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.382 | 0.438 to 0.644 | 0.461, 0.589 |
| 0.500 | 0.349 to 0.485; 0.518 to 0.661 | 0.414, 0.541, 0.638 |
| 0.619 | 0.391 to 0.661 | - |

### What this means for a path

- Maps 2 and 3 are pictured as the rare maps; the regular maps' layouts are not shown.
- The chest places are known only as words (the table above): they have to be found on the phone.

### Against the stored data

There is no macro and no stored data to compare with.
