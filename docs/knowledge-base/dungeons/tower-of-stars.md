# Tower of Stars

What the wiki says about Tower of Stars and where everything sits on its area maps. The macro `tower-of-stars` was drafted
from it and is not tested yet.

## From the wiki

Source: anothereden.wiki, page "Tower of Stars (Another Dungeon)", revision 319635, read 2026-12-23.
Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Antiquity |
| Recommended level | Hard 55 (no Very Hard) |
| Required character | none listed |
| Story character | none listed |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | 1st 0+, 2nd 24+, 3rd 96+ |
| 3rd reward | shadow icon |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Beginner Floor | - | 2 | - |
| 2 | Life Floor | Unknown Life Floor | 1 | - |
| 3 | Research Floor | High Research Floor | 3 | - |
| 4 | Top Floor (boss) | - | 1 | - |

The wiki has minimaps for all four maps, read icon by icon in [the icons below](#icons-on-the-area-maps).

### Every item spot

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | Shooting Star Piece x3 (54%), Sinister Luminous Body (31%), Stardust Fragment x2 (11%), Murmur Script x2 (3%) or x3 (1%) | - |
| 1 | Chest 2 | - | Synth Eye Ball x3 (55%), Warped Heart (30%), Moonlight Drops (5%), Meteorite (5%), Molecule Wire (5%) | - |
| 2 | Chest 3 | - | Ancient Pit x3 (54%), Drive Gear (31%), Stardust Fragment (11%), Murmur Script x2 (3%) or x3 (1%) | - |
| 2 rare | Chest 3 | - | Prayer Script x1 (75%) or x2 (25%) | - |
| 3 | Chest 4 | - | Shooting Star Piece x3 (50%), Sinister Luminous Body (35%), Moonlight Drops (15%) | - |
| 3 | Chest 5 | - | Synth Eye Ball x3 (50%), Warped Heart (35%), Meteorite (15%) | - |
| 3 | Chest 6 | - | Ancient Pit x3 (50%), Drive Gear (35%), Molecule Wire (15%) | - |
| 3 rare | Chest 4 | - | Prayer Script x1 (75%) or x2 (25%) | - |
| 3 rare | Chest 5 | - | Stardust Fragment x2 (55%), Moonlight Drops (15%), Meteorite (15%), Molecule Wire (15%) | - |
| 3 rare | Chest 6 | - | Stardust Fragment x2 (55%), Moonlight Drops (15%), Meteorite (15%), Molecule Wire (15%) | - |
| 4 | Chest 7 | - | Murmur Script x1 (50%) or x2 (25%), Prayer Script (25%) | - |

No sparkles, fishing spots or one-time items are listed.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Iatro | Mob | - | 55 | - | - | - | - | - | - | Shooting Star Piece, Dark Matter Residue, Sinister Luminous Body |
| Subject 1493 | Mob | - | 55 | - | - | - | - | - | - | Synth Eye Ball, Oval Arm, Warped Heart |
| Reproduced Galliard | Mob | - | 55 | - | pierce | - | - | - | - | Ancient Pit, Exoskeleton, Drive Gear |
| Alchemist Clone | Horror | - | 65 | - | - | - | - | - | - | Synthetic Stone |
| King Palsifal | Boss | - | ?? | - | wind | earth | - | - | - | nothing |

"Wind" is the icon the wiki names "wing".

### Special rules

None listed on the page beyond what the other sections say.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops).
- **Materials**: Molecule Wire, Meteorite, Moonlight Drops, Stardust Fragment.
- **Badges**: 1st slot SPD / LCK, 2nd PWR / END, 3rd INT / SPR. Main stat 8-15, 11-20, 13-25; any sub stat up to
  7, 10, 12.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once**: 10 Chronos Stones for clearing it on Hard.

### Open questions

None on the wiki facts.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps

Source: the four minimaps (692 x 399) on the wiki page above, read 2026-12-23 with a grid laid over
them. No image is saved. Nothing here is checked on the phone yet.

### Conversion

These pictures are drawn diagrams of each map, not phone screenshots, so their positions are picture pixels, not
phone coordinates. Read the layout from them (which streets, stairs and ends), then measure on the phone before
storing any spot. Reading error: +-4 px.

Icon kinds:

- **Chest with a green number**: the chest of that number in the table above.
- **Star with a triangle** (red): a Horror and the way it faces. **Blue dots** beside it on map 2: most likely the stretch it walks (our reading).
- **Double arrow** (white, in a box): the game's own walk-through exit icon. The pictures don't say which is the
  arrival and which the way on.
- **Arch**: a doorway icon on map 1, most likely where the party arrives (our reading).
- **"!" in a red shield**: at the end of map 4's street, most likely the boss (our reading).

### Map 1, Beginner Floor

| Icon | Meaning | Picture x, y | Stored in the yaml? |
|---|---|---|---|
| Arch | doorway, west end of the bottom east street | (400, 300) | yes, unchecked |
| Double arrow | walk-through exit icon, above the west end of the middle row | (81, 198) | yes, unchecked |
| Chest 1 | east end of the middle row | (594, 201) | yes, unchecked |
| Chest 2 | west end of the top row | (183, 100) | yes, unchecked |
| Star with a triangle | Horror, facing left, bottom west street | (246, 309) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 112 | 166 to 583 |
| 218 | 56 to 292; 377 to 609 |
| 315 | 79 to 280; 362 to 546 |

| Between rows (y) | Stairs (x) |
|---|---|
| 112 and 218 | 233, 416, 543 |
| 218 and 315 | 124, 486 |

### Map 2, Life Floor

| Icon | Meaning | Picture x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, top row, west part | (227, 79) | yes, unchecked |
| Double arrow | walk-through exit icon, under the east end of the middle row | (615, 222) | yes, unchecked |
| Chest 3 | top row, east part | (387, 80) | yes, unchecked |
| Star with a triangle | Horror, facing left, middle row, west part; blue dots from x 110 to it | (249, 206) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 93 | 99 to 268; 354 to 475 |
| 207 | 51 to 269; 340 to 647 |
| 315 | 47 to 550 |

| Between rows (y) | Stairs (x) |
|---|---|
| 93 and 207 | 158, 430 |
| 207 and 315 | 91, 224, 381, 520 |

### Map 3, Research Floor

| Icon | Meaning | Picture x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, above the top west street | (137, 66) | yes, unchecked |
| Double arrow | walk-through exit icon, under the east end of the right middle street | (626, 202) | yes, unchecked |
| Chest 4 | west end of the bottom east street | (448, 278) | yes, unchecked |
| Chest 5 | east end of the bottom west street | (331, 278) | yes, unchecked |
| Chest 6 | west end of the middle row | (52, 167) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 86 | 74 to 220; 296 to 576 |
| 186 | 37 to 389; 485 to 676 |
| 292 | 62 to 346; 433 to 540 |

| Between rows (y) | Stairs (x) |
|---|---|
| 86 and 186 | 176, 349, 527 |
| 186 and 292 | 101, 264, 497 |

### Map 4, Top Floor

| Icon | Meaning | Picture x, y | Stored in the yaml? |
|---|---|---|---|
| "!" in a red shield | west end of the street | (259, 181) | yes, unchecked |
| Chest 7 | west part of the street | (351, 189) | yes, unchecked |
| Double arrow | walk-through exit icon, under the street | (414, 222) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 206 | 265 to 469 |

Stairs: the picture has one street row, so none.

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Phone positions: nothing in these pictures gives them.
- Which exit icon is the arrival and which the way on. The party marker sits at one of them, most likely the arrival.
