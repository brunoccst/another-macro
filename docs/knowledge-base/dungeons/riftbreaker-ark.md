# Riftbreaker Ark

What the wiki says about Riftbreaker Ark and where everything sits on its area maps. The macro `riftbreaker-ark` was drafted
from it and is not tested yet.

## From the wiki

Source: anothereden.wiki, page "Riftbreaker Ark (Another Dungeon)", revision 338925 (last edited 2026-07-11), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Future |
| Recommended level | Hard 50, Very Hard 70 |
| Required character | Garnet, Steiner, Vivi, Zidane (the page shows all four) |
| Story character | Garnet, Steiner, Zidane (Light), Vivi (Shadow); one of them at random |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |
| 3rd reward | light and shadow icons |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Riftbreaker Ark - Bow Area | - | 3 | - |
| 2 | Riftbreaker Ark - Control Area | Riftbreaker Ark - Controls Annex | 3 | - |
| 3 | Riftbreaker Ark - Inner Area | Riftbreaker Ark - Inner Annex | 3 | - |
| 4 | Riftbreaker Ark - Innermost Deck (boss) | - | 1 | - |

### Every item spot

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | 100 each | 200 each |
| 1 | Chest 2 | - | 100 each | 200 each |
| 1 | Chest 3 | - | 100 each | 200 each |
| 2 | Chest 4 | - | 100 each | 200 each |
| 2 | Chest 5 | - | 100 each | 200 each |
| 2 | Chest 6 | - | 100 each | 200 each |
| 2 rare | Chest 4 | - | 200 each | 600 each |
| 2 rare | Chest 5 | - | 200 each | 600 each |
| 2 rare | Chest 6 | - | 200 each | 600 each |
| 3 | Chest 7 | - | 100 each | 200 each |
| 3 | Chest 8 | - | 100 each | 200 each |
| 3 | Chest 9 | - | 100 each | 200 each |
| 3 rare | Chest 7 | - | 200 each | 600 each |
| 3 rare | Chest 8 | - | 200 each | 600 each |
| 3 rare | Chest 9 | - | 200 each | 600 each |
| 4 | Chest 10 | - | 200 | 600 |

Every chest holds Jewel.

No sparkles or fishing spots are listed.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Synth Human | Mob | - | 50 | 70 | thunder | fire, earth, slash, pierce, blunt | - | 32,646 / 75,201 | 152 / 209 | Jewel |
| Dragomachine | Mob | - | 50 | 70 | thunder | fire, wind | - | 43,528 / 100,268 | 51 / 70 | Jewel |
| Machina Wyrm Ark Gaze | Horror | - | 60 | 80 | thunder | fire, wind | - | 2.738M / 5.599M | 49 / 64 | Jewel |
| Eternal Ruler | Boss | - | ?? | ?? | fire, water, wind, thunder | - | - | - / 13.674M | - / 150 | Jewel |

The page gives the boss no Hard numbers. No Rare Horror is listed.

### Special rules

- There is only one path through the dungeon.
- From the last room (Innermost Deck) the party cannot go back.
- A rare map has a yellowish tint.
- From version 3.16 every enemy also gives SAP (Support Ability Gear points).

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
- Whether a chest template for the game's gold chest also finds these cyan boxes.
- Map 4: no picture.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps

Source: the three minimaps (1600 x 900) on the wiki page above, read 2026-12-23 with a pixel grid laid over them. No
image is saved. Nothing here is checked on the phone yet.

### Conversion

The picture is scaled to 1080 high and centred on the 2400 wide phone screen: phone y = py / height,
phone x = (px x 1080 / height + (2400 - width x 1080 / height) / 2) / 2400. Reading error: +-0.005.
The street rows of these pictures are spaced wider than in the older dungeons (three rows near 0.38 /
0.50 / 0.62, against 0.391 / 0.499 / 0.610 in [Moonlight Forest](moonlight-forest.md#conversion)):
check the scale on the phone before storing any spot.

Icon kinds:

- **Chest (cyan box)**: a chest, in this dungeon's own art.
- **Blue star with a triangle**: a Horror and the way it faces.
- **Double arrow** (white, in a box): the game's own walk-through exit icon. The pictures don't say which is the arrival and which the exit.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.
- **Door in a circle** (faint): background, not a map icon.

### Map 1, Bow Area

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest (cyan box) | top row | (0.556, 0.358) | yes, unchecked |
| Chest (cyan box) | middle row, east part | (0.580, 0.484) | yes, unchecked |
| Chest (cyan box) | bottom row | (0.456, 0.597) | yes, unchecked |
| Star with a triangle | Horror, facing right, middle row, west part | (0.413, 0.499) | yes, unchecked |
| Double arrow | walk-through exit icon at the west end of the bottom row | (0.356, 0.597) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.565, 0.617) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.436 to 0.628 |
| 0.499 | 0.357 to 0.468; 0.500 to 0.658 |
| 0.619 | 0.342 to 0.597 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.452, 0.612 |
| 0.499 and 0.619 | 0.388, 0.548 |

### Map 2, Control Area

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, above the west end of the top row | (0.363, 0.343) | yes, unchecked |
| Double arrow | walk-through exit icon at the east end of the middle row | (0.635, 0.480) | yes, unchecked |
| Chest (cyan box) | top row | (0.493, 0.358) | yes, unchecked |
| Chest (cyan box) | west end of the middle row | (0.386, 0.476) | yes, unchecked |
| Chest (cyan box) | middle row | (0.535, 0.476) | yes, unchecked |
| Star with a triangle | Horror, facing right, bottom row | (0.535, 0.618) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.599, 0.499) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.381 | 0.349 to 0.443; 0.479 to 0.616 |
| 0.499 | 0.366 to 0.651 |
| 0.619 | 0.430 to 0.583 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.381 and 0.499 | 0.411, 0.507, 0.587 |
| 0.499 and 0.619 | 0.458, 0.555 |

### Map 3, Inner Area

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon at the west end of the middle row | (0.380, 0.476) | yes, unchecked |
| Double arrow | walk-through exit icon at the east end of the bottom row | (0.620, 0.584) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.623, 0.618) | not a stop |
| Chest (cyan box) | west end of the top row | (0.381, 0.356) | yes, unchecked |
| Chest (cyan box) | middle row | (0.482, 0.478) | yes, unchecked |
| Chest (cyan box) | bottom row | (0.497, 0.593) | yes, unchecked |
| Star with a triangle | Horror, facing left, top row | (0.487, 0.382) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.365 to 0.537 |
| 0.499 | 0.364 to 0.586 |
| 0.619 | 0.446 to 0.636 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.411, 0.507 |
| 0.499 and 0.619 | 0.458, 0.556 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

No open questions.

### Extra: What this means for a path

- The top row of map 2 is split in two: the parts are joined only over the middle row.
