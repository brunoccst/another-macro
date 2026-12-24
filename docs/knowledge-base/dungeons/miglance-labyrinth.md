# Miglance Labyrinth

What the wiki says about Miglance Labyrinth and where everything sits on its area maps. The macro `miglance-labyrinth` was drafted
from it and is not tested yet.

## From the wiki

Source: anothereden.wiki, page "Miglance Labyrinth (Another Dungeon)", revision 319640, read 2026-12-23. Text under CC BY-SA 4.0. Facts only;
no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Hard 33, Very Hard 40 |
| Required character | Deirdre |
| Story character | Deirdre |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |
| 3rd reward | light and shadow icons |
| Bonus characters | Anabel 2x, Deirdre 1.5x, Nero 1.2x, Miyu 1.2x, Soira 1.2x |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Miglance Labyrinth Exit | - | 2 | - |
| 2 | Miglance Labyrinth Underground Path | Miglance Labyrinth Tunnel | 1 | - |
| 3 | Miglance Labyrinth Confined Path | Miglance Labyrinth Forbidden Path | 3 | - |
| 4 | Miglance Labyrinth Prisoner's Cell (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3, read icon by icon in [the icons below](#icons-on-the-area-maps);
map 4 has none.

### Every item spot

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | Miglancian Magic x250 | Miglancian Magic x500 |
| 1 | Chest 2 | - | Miglancian Magic x250 | Miglancian Magic x500 |
| 2 and 2 rare | Chest 3 | - | Miglancian Magic x250 | Miglancian Magic x500 |
| 3 and 3 rare | Chest 4 | - | Miglancian Magic x250 | Miglancian Magic x500 |
| 3 and 3 rare | Chest 5 | - | Miglancian Magic x250 | Miglancian Magic x500 |
| 3 and 3 rare | Chest 6 | - | Miglancian Magic x250 | Miglancian Magic x500 |
| 4 | Chest 7 | - | Miglancian Magic x250 | Miglancian Magic x500 |

No sparkles, fishing spots or one-time items are listed.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Envenomed Lizzy | Mob | - | 33 | 40 | earth | water | - | 3,933 / 6,283 | 69 / 82 | Miglancian Magic |
| Cube Ghost | Mob | - | 33 | 40 | - | - | - | 3,420 / 5,463 | 68 / 81 | Miglancian Magic |
| Envenomed Plant | Mob | - | 33 | 40 | slash | wind | - | 2,586 / 4,131 | 66 / 79 | Miglancian Magic |
| Zombie | Mob | - | 33 | 40 | - | - | - | 3,420 / 5,463 | 68 / 81 | Miglancian Magic |
| Labyrinth Monster | Rare Horror | - | 43 | 50 | water, earth | fire, pierce, wind | - | - | - | Miglancian Magic |
| Gate Trial | Boss | - | ?? | ?? | earth | fire | - | 77,218 / 123,351 | 71 / 84 | nothing |

Unlike most pages, HP and speed are given for both difficulties: Hard / Very Hard.

"Wind" is the icon the wiki names "wing". The Rare Horror appears in the Tunnel, the rare map 2. No Horror is listed.

### Special rules

Deirdre must be in the party.

### Completion rewards

- **Tomes and materials**: none listed.
- **Badges**: 1st slot PWR / INT, 2nd SPD / LCK, 3rd SPR / END. Main stat on Hard 3-5, 6-10, 8-15; on Very Hard 6-10,
  8-15, 11-20. Any sub stat on Hard up to 2, 5, 7; on Very Hard up to 5, 7, 10.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards**: the section is empty.

### Open questions

- Which drawn chest is which chest number: the pictures don't number them.
- Map 4's layout, and where its chest is: the page has no picture of it.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps

Source: the three minimaps (692 x 399) on the wiki page above, read 2026-12-23 with a pixel grid laid over
them. No image is saved. Nothing here is checked on the phone yet.

The street rows' y are the y of the chest and Horror icons drawn on each row: the distances between rows
hold, the absolute height may be off by the icons' own offset (the first phone look places the drawing).

### Conversion

None. These pictures are drawn street plans on a flat grey background, not pictures of the phone's screen,
so where they sit on the phone's area map is unknown. Every position below is in picture pixels (x from
the left, y from the top). The first phone look at a map fixes its scale and offset. Reading error: +-3 px.

Icon kinds:

- **Double arrow**: a walk-through door. The picture doesn't say which way it leads.
- **Stone arch**: a second kind of door, drawn only on map 1. Most likely the way back out, so the party arrives there.
- **Red chest**: a chest.
- **Red star with a triangle**: a Horror and the way it faces.
- **Blue dots**: drawn from the Horror along its street, most likely the stretch it walks (our reading).

### Map 1, Miglance Labyrinth Exit

| Icon | Meaning | Picture x, y | Stored in the yaml? |
|---|---|---|---|
| Stone arch | door, above the top row's east part; likely the arrival | (532, 102) | yes, unchecked |
| Double arrow | door, above the east end of the top row's west part; likely the exit | (338, 105) | yes, unchecked |
| Chest | west end of the bottom row | (160, 282) | yes, unchecked |
| Chest | east end of the bottom row | (555, 282) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 125 | 182 to 367; 410 to 574 |
| 203 | 203 to 513 |
| 282 | 145 to 284; 329 to 570 |

| Between rows (y) | Stairs (x) |
|---|---|
| 125 and 203 | 254, 440 |
| 203 and 282 | 211, 357, 502 |

### Map 2, Miglance Labyrinth Underground Path

| Icon | Meaning | Picture x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | door, below the east end of the top row | (553, 142) | yes, unchecked |
| Double arrow | door, below the middle of the bottom row | (346, 298) | yes, unchecked |
| Chest | east end of the top row's west part | (192, 125) | yes, unchecked |
| Horror, facing right | west end of the middle row's east part, dots to x 513 | (370, 203) | yes, unchecked (Horror hunt) |

The Horror here matches the Rare Horror of the Tunnel.

| Street row (y) | Parts (x from to) |
|---|---|
| 125 | 131 to 207; 256 to 418; 462 to 563 |
| 203 | 132 to 314; 382 to 521 |
| 282 | 194 to 563 |

| Between rows (y) | Stairs (x) |
|---|---|
| 125 and 203 | 161, 285, 387, 492 |
| 203 and 282 | 222, 450 |

### Map 3, Miglance Labyrinth Confined Path

| Icon | Meaning | Picture x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | door, above the west end of the bottom row | (144, 261) | yes, unchecked |
| Double arrow | door, above the bottom row's east part | (482, 261) | yes, unchecked |
| Chest | west end of the top row | (192, 125) | yes, unchecked |
| Chest | east end of the top row | (510, 125) | yes, unchecked |
| Chest | west end of the middle row's east part | (494, 203) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 125 | 177 to 528 |
| 203 | 213 to 430; 478 to 572 |
| 282 | 131 to 311; 353 to 571 |

| Between rows (y) | Stairs (x) |
|---|---|
| 125 and 203 | 222, 342 |
| 203 and 282 | 282, 402, 542 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Which double arrow is the arrival on maps 2 and 3.

### Extra: What this means for a path

Each street part is given as the picture x it is drawn from and to. The party stops a little before the drawn end.

- Map 1: the two chests are at the two ends of the bottom row, which has a gap: the west one needs the stairs at x 211, the east one the stairs at x 357 or 502.
- Map 2: one chest, at the top left, reached by the stairs at x 161. The Horror is on the other side of the middle row's gap.
- Map 3: the middle row's east part (one chest) joins only the bottom row's east part, by the stairs at x 542.
