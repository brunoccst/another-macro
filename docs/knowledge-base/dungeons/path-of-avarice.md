# Path of Avarice

What the wiki says about Path of Avarice and where everything sits on its area maps. No macro runs it
yet: read this page before you plan one.

## From the wiki

Source: anothereden.wiki, page "Path of Avarice (Another Dungeon)", revision 319661 (last edited 2025-05-01), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| | |
|---|---|
| Era tab | Antiquity |
| Recommended level | Hard 50, Very Hard 70 |
| Required character | Cyrus Albright, Partitio, Tithi (the page shows all three) |
| Story character (Light/Shadow points) | Cyrus Albright (Shadow), Partitio, Tithi (Light); the one whose route is picked |
| Cat Express Ticket (Skip) | yes |
| 3rd reward | light and shadow icons |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |

### Maps

| # | Regular name | Rare name | Chests |
|---|---|---|---|
| 1 | Path of the Wealth-Hungry | - | 3 |
| 2 | Path of the Power-Hungry | Tyrant's Path | 3 |
| 3 | Path of the Fame-Hungry | - (none named) | 3 |
| 4 | Tyrant's Demise (Cyrus Albright), Destitution (Partitio) or Ignominious End (Tithi): boss | - | 1 |

### Every item spot

Every chest holds Traveler's Log.

| Map | Chests | Hard | Very Hard |
|---|---|---|---|
| 1 | 1, 2, 3 | 100 each | 200 each |
| 2 | 4, 5, 6 | 100 each | 200 each |
| 2 rare | 4, 5, 6 | 200 each | 600 each |
| 3 | 7, 8, 9 | 100 each | 200 each |
| 4 | 10 | 200 | 600 |

No sparkles or fishing spots are listed.

### Fights

| Enemy | Map | Type | Weak | Resist | HP (Hard / VH) | Speed (Hard / VH) |
|---|---|---|---|---|---|---|
| Yorzavelg | 1 | Mob | pierce, fire | wind | 24,684 / 56,862 | 99 / 137 |
| Chloro Slime | 1 | Mob | pierce | wind | 24,684 / 56,862 | 99 / 137 |
| Jewel Mimic | 1 | Mob | fire | slash | 37,542 / 86,481 | 102 / 140 |
| Vampire Bat | 2 | Mob | magic | - | 24,684 / 56,862 | 99 / 137 |
| Malice | 2 | Mob | water | absorbs fire | 28,386 / 65,391 | 100 / 138 |
| Ripper Bear | 2 | Mob | water, magic | earth | 37,542 / 86,481 | 102 / 140 |
| Guard Bot | 3 | Mob | thunder | - | 28,386 / 65,391 | 100 / 138 |
| Guard Drone | 3 | Mob | thunder | - | 24,684 / 56,862 | 99 / 137 |
| Stinger Bit | 3 | Mob | thunder, blunt | - | 37,542 / 86,481 | 102 / 140 |
| Manifested Greed | 1 | Horror | fire, pierce | slash | 1.007M / 2.059M | 122 / 160 |
| Starving Beast | 2 | Horror | water, magic | - | 1.007M / 2.059M | 122 / 160 |
| Keen Slaughterer | 3 | Horror | thunder, blunt | - | 1.007M / 2.059M | 122 / 160 |
| Transformed Guardy | 4, Cyrus Albright | Boss | magic | - | 384,565 / 1.235M | 103 / 160 |
| Transformed Ricketts | 4, Partitio | Boss | fire | - | 448,659 / 1.441M | 103 / 160 |
| Transformed Sunny | 4, Tithi | Boss | thunder | - | 512,753 / 1.647M | 82 / 128 |

Mobs are level 50 on Hard and 70 on Very Hard, Horrors 60 and 80; the bosses' level is "??". No Rare
Horror is listed. Every enemy drops Traveler's Log.

### Special rules

- The first three maps are the same for every run.
- At the end of map 3 the player picks one of three routes, one per character. The picked route's character
  can get the Light or Shadow points if in the party. A route can be picked without having its character.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). On Very Hard
  each Opus, Codex and Treatise has 0.1% per reward slot.
- **Materials**: Fated Star Fragment on Very Hard; the page lists none for Hard.
- **Badges**: The page's badge table is empty.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once each**: 10 Chronos Stones for clearing it on Hard, 10 for clearing it on Very Hard.

### Open questions

- Which drawn chest is which chest number.
- What the blue and white arrow colours mean: the pictures have no legend.
- Whether Path of the Power-Hungry is laid out like Tyrant's Path.
- Map 4: no picture.

## Icons on the area maps

Source: the three minimaps (1920 x 1080, 1920 x 1078 and 1920 x 1080) on the wiki page above, read 2026-12-23 with a pixel grid laid over them. No
image is saved. Nothing here is checked on the phone yet.

### Conversion

The picture is scaled to 1080 high and centred on the 2400 wide phone screen: phone y = py / height,
phone x = (px x 1080 / height + (2400 - width x 1080 / height) / 2) / 2400. Reading error: +-0.005.
The street rows of these pictures are spaced wider than in the older dungeons (three rows near 0.38 /
0.50 / 0.62, against 0.391 / 0.499 / 0.610 in [Moonlight Forest](moonlight-forest.md#conversion)):
check the scale on the phone before storing any spot.

Icon kinds:

- **Gold chest**: a chest.
- **Red star with a triangle**: a Horror and the way it faces.
- **Double arrow** in a box: the game's own walk-through exit icon, white or blue.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.
- **Door in a circle** (faint) and large faint arrows: background, not map icons.

### Map 1, Path of the Wealth-Hungry

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon at the west end of the bottom row, beside the party: likely the arrival | (0.347, 0.584) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.336, 0.615) | not a stop |
| Star with a triangle | Horror, facing right, middle row | (0.449, 0.497) | no macro yet |
| Gold chest | west end of the top row | (0.419, 0.379) | no macro yet |
| Gold chest | east end of the top row | (0.658, 0.381) | no macro yet |
| Gold chest | bottom row, west part | (0.483, 0.615) | no macro yet |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.382 | 0.431 to 0.575; 0.617 to 0.644 | 0.443, 0.556, 0.636 |
| 0.499 | 0.376 to 0.495; 0.536 to 0.656 | 0.395, 0.476, 0.603 |
| 0.619 | 0.348 to 0.496; 0.536 to 0.639 | - |

### Map 2, Tyrant's Path (the rare map)

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | white arrow at the west end of the bottom row, beside the party: likely the arrival | (0.372, 0.667) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.382, 0.700) | not a stop |
| Double arrow | blue arrow at the bottom row's east part: likely the way on | (0.595, 0.734) | no macro yet |
| Gold chest | west end of the top row | (0.391, 0.304) | no macro yet |
| Gold chest | east end of the top row | (0.624, 0.300) | no macro yet |
| Gold chest | third row, east part | (0.534, 0.572) | no macro yet |
| Star with a triangle | Horror, facing right, second row | (0.465, 0.432) | no macro yet |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.300 | 0.414 to 0.525; 0.555 to 0.628 | 0.420, 0.500, 0.580 |
| 0.434 | 0.395 to 0.637 | 0.468, 0.612 |
| 0.568 | 0.395 to 0.493; 0.549 to 0.652 | 0.420, 0.563 |
| 0.702 | 0.347 to 0.461; 0.539 to 0.620 | - |

### Map 3, Path of the Fame-Hungry

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Red, green and yellow "!" | the three route choices, on the top row (red, green, yellow from the west; a character portrait over each) | (0.492, 0.289) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.489, 0.319) | not a stop |
| Double arrow | blue arrow at the east end of the second row; the route choices lead on, so likely the arrival | (0.647, 0.480) | no macro yet |
| Gold chest | second row, middle | (0.516, 0.449) | no macro yet |
| Gold chest | east end of the third row | (0.624, 0.583) | no macro yet |
| Gold chest | west end of the bottom row | (0.342, 0.711) | no macro yet |
| Star with a triangle | Horror, facing right, third row | (0.419, 0.580) | no macro yet |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.318 | 0.440 to 0.544 | 0.492 |
| 0.448 | 0.363 to 0.508; 0.580 to 0.668 | 0.398, 0.601 |
| 0.577 | 0.333 to 0.502; 0.518 to 0.610 | 0.351, 0.460, 0.538 |
| 0.707 | 0.354 to 0.575 | - |

### What this means for a path

- Maps 2 and 3 have four street rows.
- Map 2's picture is the rare map (Tyrant's Path); the regular map's layout is not shown.
- Map 3 ends in three route choices: a macro needs an option for the route.

### Against the stored data

There is no macro and no stored data to compare with.
