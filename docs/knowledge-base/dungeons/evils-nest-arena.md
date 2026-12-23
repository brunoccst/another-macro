# Evil's Nest Arena

What the wiki says about Evil's Nest Arena and where everything sits on its area maps. No macro runs it
yet: read this page before you plan one.

## From the wiki

Source: anothereden.wiki, page "Evil's Nest Arena (Another Dungeon)", revision 338923 (last edited 2026-07-11), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| | |
|---|---|
| Era tab | Future |
| Recommended level | Hard 50, Very Hard 70 |
| Required character | Kula, Kyo, Mai, Terry (the page shows all four) |
| Story character (Light/Shadow points) | Kula, Kyo, Mai, Terry (all Light); one of them at random |
| Cat Express Ticket (Skip) | yes |
| 3rd reward | light and shadow icons |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |

### Maps

| # | Regular name | Rare name | Chests |
|---|---|---|---|
| 1 | Evil's Nest Arena - District 1 | - | 3 |
| 2 | Evil's Nest Arena - District 2 | Evil's Nest Arena - Sp. District | 3 |
| 3 | Evil's Nest Arena - District 3 | Evil's Nest Arena - Locked District | 3 |
| 4 | Evil's Nest Arena - Main Arena (boss) | - | 1 |

### Every item spot

Every chest holds Fighting Spirit.

| Map | Chests | Hard | Very Hard |
|---|---|---|---|
| 1 | 1, 2, 3 | 100 each | 200 each |
| 2 | 4, 5, 6 | 100 each | 200 each |
| 2 rare | 4, 5, 6 | 200 each | 600 each |
| 3 | 7, 8, 9 | 100 each | 200 each |
| 3 rare | 7, 8, 9 | 200 each | 600 each |
| 4 | 10 | 200 | 600 |

No sparkles or fishing spots are listed.

### Fights

| Enemy | Type | Hard lv | Very Hard lv | Weak | Resist | HP (Hard / VH) | Speed (Hard / VH) |
|---|---|---|---|---|---|---|---|
| Plasma Hound | Mob | 50 | 70 | blunt, fire | pierce | 43,528 / 100,268 | 152 / 209 |
| Hard Knuckler | Mob | 50 | 70 | blunt, water | pierce | 37,542 / 86,481 | 102 / 140 |
| Jamming Robot | Mob | 50 | 70 | blunt, earth | pierce | 18,924 / 43,594 | 100 / 138 |
| Lightning Hound | Horror | 60 | 80 | blunt, fire | pierce | 1.342M / 2.745M | 183 / 240 |
| Phantom Rugal | Boss | ?? | ?? | blunt | slash, pierce | 671,130 / 1.372M | 122 / 160 |

Every enemy drops Fighting Spirit. No Rare Horror is listed.

### Special rules

- There is only one path through the dungeon.
- From the last room (Main Arena) the party cannot go back.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). On Very Hard
  each Opus, Codex and Treatise has 0.1% per reward slot.
- **Materials**: Fated Star Fragment on Very Hard; the page lists none for Hard.
- **Badges**: The page's badge table is empty.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once each**: 10 Chronos Stones for clearing it on Hard, 10 for clearing it on Very Hard.

### Open questions

- Which drawn chest is which chest number.
- Which double arrow is the arrival and which the exit.
- Map 4: no picture.

## Icons on the area maps

Source: the three minimaps (1920 x 1080, 1868 x 1040 and 1870 x 1034) on the wiki page above, read 2026-12-23 with a pixel grid laid over them. No
image is saved. Nothing here is checked on the phone yet.

### Conversion

The picture is scaled to 1080 high and centred on the 2400 wide phone screen: phone y = py / height,
phone x = (px x 1080 / height + (2400 - width x 1080 / height) / 2) / 2400. Reading error: +-0.005.
The street rows of these pictures are spaced wider than in the older dungeons (three rows near 0.38 /
0.50 / 0.62, against 0.391 / 0.499 / 0.610 in [Moonlight Forest](moonlight-forest.md#conversion)):
check the scale on the phone before storing any spot.

Icon kinds:

- **Gold chest**: a chest.
- **Star with a triangle** (blue): a Horror and the way it faces.
- **Double arrow** (white, in a box): the game's own walk-through exit icon. The pictures don't say which is the arrival and which the exit.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.

### Map 1, District 1

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, west end of the middle row | (0.356, 0.478) | no macro yet |
| Star with a triangle | Horror, facing left, top row | (0.569, 0.382) | no macro yet |
| Gold chest | middle row | (0.483, 0.495) | no macro yet |
| Gold chest | west end of the bottom row | (0.375, 0.629) | no macro yet |
| Gold chest | bottom row, east part | (0.483, 0.629) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.455, 0.501) | not a stop |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.382 | 0.431 to 0.601 | 0.452, 0.580 |
| 0.499 | 0.335 to 0.665 | 0.404, 0.515 |
| 0.619 | 0.367 to 0.425; 0.479 to 0.537 | - |

### Map 2, District 2

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, above the top row | (0.422, 0.300) | no macro yet |
| Gold chest | east end of the top row | (0.481, 0.328) | no macro yet |
| Gold chest | west end of the third row | (0.375, 0.571) | no macro yet |
| Gold chest | third row, middle | (0.529, 0.570) | no macro yet |
| Double arrow | walk-through exit icon, east part of the third row | (0.614, 0.585) | no macro yet |
| Star with a triangle | Horror, bottom row; the way it faces can't be read | (0.562, 0.680) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.461, 0.561) | not a stop |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.323 | 0.400 to 0.479 | 0.454 |
| 0.442 | 0.384 to 0.524 | 0.405, 0.502 |
| 0.561 | 0.368 to 0.636 | 0.454, 0.550 |
| 0.681 | 0.432 to 0.561 | - |

### Map 3, District 3

The west end of the bottom row is hidden under the chest and the Horror (estimated).

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, top row, west part | (0.434, 0.362) | no macro yet |
| Double arrow | walk-through exit icon, top row, east part | (0.629, 0.410) | no macro yet |
| Gold chest | west end of the middle row | (0.356, 0.510) | no macro yet |
| Gold chest | east end of the middle row | (0.605, 0.511) | no macro yet |
| Gold chest | west end of the bottom row | (0.394, 0.632) | no macro yet |
| Star with a triangle | Horror, facing left, bottom row | (0.416, 0.624) | no macro yet |
| Gold teardrop | the party's marker when the picture was taken | (0.601, 0.386) | not a stop |

| Street row (y) | Street parts (x, from to) | Stairs down to the next row (x) |
|---|---|---|
| 0.386 | 0.364 to 0.505; 0.559 to 0.650 | 0.386, 0.483, 0.581 |
| 0.505 | 0.343 to 0.614 | 0.435, 0.532 |
| 0.626 | 0.394 to 0.553 | - |

### What this means for a path

- Map 2 has four street rows, not three.
- Map 3's top row is split in two: the two parts are joined only over the middle row.

### Against the stored data

There is no macro and no stored data to compare with.
