# Another Grave

What the wiki says about Another Grave and where everything sits on its area maps. The macro `another-grave` was drafted
from it and is not tested yet.

## From the wiki
Source: anothereden.wiki, page "Another Grave (Another Dungeon)", revision 344427 (last edited
2026-12-05), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Hard 50, Very Hard 70 |
| Required character | Asellus, Gustave, Polka (the page shows all three) |
| Story character | Asellus (Shadow), Gustave (Shadow), Polka (Light); one of them at random (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |
| 3rd reward | light and shadow icons |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Another Grave 1F | - | - | - |
| 2 | Another Grave 2F | (not named) | - | - |
| 3 | Another Grave 3F | (not named) | - | - |
| 4 | Another Grave - Top Floor (boss) | - | - | - |

### Every item spot

The page has no chest list: its treasure subpage does not exist yet. The area maps mark three red dots on
each of maps 1 to 3, most likely the chests (our reading; see [the icons below](#icons-on-the-area-maps)).

### Fights

The page's enemy tables are empty: no names, levels or affinities.

### Special rules

- There is only one path through the dungeon.
- A rare room keeps its name; it is told apart by being darker.
- From the last room (Top Floor) the party cannot go back.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). On Very Hard
  each Opus, Codex and Treatise has 0.1% per reward slot: 2.2% for any of 22 Opuses, 1.7% for any of 17
  Codices and 9.5% for any of 95 Treatises.
- **Materials**: Fated Star Fragment on Very Hard; the page lists none for Hard.
- **Badges**: the page's badge table is empty.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once each**: 10 Chronos Stones for clearing it on Hard, 10 for clearing it on Very Hard.

### Open questions

- What the chests hold, and whether the red dots are the chests.
- Enemies, Horrors and the boss: nothing on the page.
- Map 4: no picture.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps
Source: the three minimaps (1301 x 731) on the wiki page above, read 2026-12-23 with a pixel grid laid over them. No image is saved. Nothing here is
checked on the phone yet.

### Conversion

Phone x = (px + 240) / 2400, phone y = py / 1080 for the 1920 x 1080 size; smaller pictures are scaled up to
it first (see [Moonlight Forest](moonlight-forest.md#conversion)). Reading error: +-0.005.

Icon kinds:

- **Red dot**: drawn by the wiki. Three per map, at street ends: most likely the chests.
- **Stairs icon** (in a box): the game's own way up (steps falling to the right) or down (bars rising).
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.

No Horror, sparkle or blockage is drawn. A faint chest near the middle of map 2 is part of the background.

Streets and stairs of the maps below:

Each street part is given as the x it is drawn from and to; rows run from top to bottom. The party stops
a little before the drawn end.

### Map 1, Another Grave 1F

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Stairs icon | beside the marker, west end of the top row | (0.388, 0.350) | yes, unchecked |
| Party marker | west end of the top row | (0.368, 0.382) | not a stop |
| Red dot | west end of the top row's east part | (0.502, 0.379) | yes, unchecked |
| Red dot | east end of the middle row | (0.626, 0.498) | yes, unchecked |
| Red dot | west end of the bottom row | (0.354, 0.616) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.38 | 0.379 to 0.430; 0.494 to 0.573 |
| 0.50 | 0.346 to 0.633 |
| 0.62 | 0.346 to 0.526; 0.571 to 0.653 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.38 and 0.50 | 0.404, 0.547 |
| 0.50 and 0.62 | 0.372, 0.500, 0.596 |

### Map 2, Another Grave 2F

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Stairs icon, steps | middle row's west part, east end | (0.412, 0.476) | yes, unchecked |
| Stairs icon, bars | bottom row's east part | (0.619, 0.658) | yes, unchecked |
| Red dot | west end of the top row | (0.330, 0.379) | yes, unchecked |
| Red dot | west end of the top row's east part, under the marker | (0.523, 0.381) | yes, unchecked |
| Red dot | east end of the bottom row's west part | (0.542, 0.616) | yes, unchecked |
| Party marker | on the second red dot | (0.530, 0.381) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.38 | 0.323 to 0.374; 0.514 to 0.597 |
| 0.50 | 0.323 to 0.421; 0.498 to 0.677 |
| 0.62 | 0.355 to 0.550; 0.610 to 0.677 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.38 and 0.50 | 0.348, 0.572 |
| 0.50 and 0.62 | 0.380, 0.523, 0.651 |

### Map 3, Another Grave 3F

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Stairs icon, steps | west end of the top row | (0.372, 0.361) | yes, unchecked |
| Stairs icon, bars | bottom row's east part | (0.596, 0.636) | yes, unchecked |
| Red dot | east end of the top row | (0.517, 0.381) | yes, unchecked |
| Red dot | east end of the middle row's east part | (0.660, 0.498) | yes, unchecked |
| Red dot | west end of the bottom row | (0.338, 0.616) | yes, unchecked |
| Party marker | bottom row | (0.387, 0.618) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.38 | 0.347 to 0.525 |
| 0.50 | 0.331 to 0.573; 0.601 to 0.668 |
| 0.62 | 0.331 to 0.477; 0.506 to 0.652 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.38 and 0.50 | 0.404, 0.500 |
| 0.50 and 0.62 | 0.356, 0.451, 0.547, 0.627 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

No open questions.
