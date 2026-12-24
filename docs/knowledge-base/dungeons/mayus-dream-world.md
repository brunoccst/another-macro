# Mayu's Dream World

What the wiki says about Mayu's Dream World and where everything sits on its area maps. The macro `mayus-dream-world` was drafted
from it and is not tested yet.

## From the wiki

Source: anothereden.wiki, page "Mayu's Dream World (Another Dungeon)", revision 319642, read 2026-12-23.
Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Future |
| Recommended level | Hard 52, Very Hard 62 |
| Required character | Saki |
| Story character | Saki (Light) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |
| 3rd reward | light icon |
| Bonus characters (normal / other dungeons) | Saki, Claude +2x / +1.2x; Isuka, Ruina, Sevyn, Mighty, Foran, Cerrine, Jade +1x / +1x (with their Another and Extra Styles) |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Garden of IDA | - | 2 | - |
| 2 | Medical Realm | Hospital Front | 1 | - |
| 3 | General Ward | Exam Ward | 3 | - |
| 4 | Sickroom (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3, read icon by icon in [the icons below](#icons-on-the-area-maps);
map 4 has none.

### Every item spot

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | x100 (25%), x150 (50%), x200 (25%) | x200 (25%), x300 (50%), x400 (25%) |
| 1 | Chest 2 | - | x100 (25%), x150 (50%), x200 (25%) | x200 (25%), x300 (50%), x400 (25%) |
| 2 | Chest 3 | - | x100 (25%), x150 (50%), x200 (25%) | x200 (25%), x300 (50%), x400 (25%) |
| 2 rare | Chest 3 | - | x250 (60%), x300 (40%) | x500 (60%), x600 (40%) |
| 3 | Chest 4 | - | x100 (25%), x150 (50%), x200 (25%) | x200 (25%), x300 (50%), x400 (25%) |
| 3 | Chest 5 | - | x100 (25%), x150 (50%), x200 (25%) | x200 (25%), x300 (50%), x400 (25%) |
| 3 | Chest 6 | - | x100 (25%), x150 (50%), x200 (25%) | x200 (25%), x300 (50%), x400 (25%) |
| 3 rare | Chest 4 | - | x250 (60%), x300 (40%) | x500 (60%), x600 (40%) |
| 3 rare | Chest 5 | - | x250 (60%), x300 (40%) | x500 (60%), x600 (40%) |
| 3 rare | Chest 6 | - | x250 (60%), x300 (40%) | x500 (60%), x600 (40%) |
| 4 | Chest 7 | - | x150 (50%), x200 (50%) | x300 (50%), x400 (50%) |

All chests give Cocoon's Dream, the dungeon's own currency.

No sparkles, fishing spots or one-time items are listed.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Johari | Mob | - | 52 | 62 | wind | earth | - | 11,989 / 18,541 | 105 / 124 | Cocoon's Dream |
| Todestrieb | Mob | - | 52 | 62 | - | - | - | 10,425 / 16,123 | 104 / 123 | Cocoon's Dream |
| Little Albert | Mob | - | 52 | 62 | - | - | - | 10,425 / 16,123 | 104 / 123 | Cocoon's Dream |
| Oedipus | Mob | - | 52 | 62 | water | - | - | 10,425 / 16,123 | 104 / 123 | Cocoon's Dream |
| Milgram | Rare Horror (Hospital Front only) | - | 62 | 72 | wind | earth | - | - | - | Cocoon's Dream |
| Zimbardo | Boss | - | ?? | ?? | wind | - | - | 235,385 / 364,021 | 107 / 126 | Cocoon's Dream |

"Wind" is the icon the wiki names "wing".

No ordinary Horror is listed.

### Special rules

The dungeon needs Saki in the party. It pays in its own currency, Cocoon's Dream, so the end of a run may ask
End or Skip ([entry notes](README.md#every-dungeon-seen-on-the-phone); not seen for this dungeon).

### Completion rewards

- **Badges**: 1st slot PWR / END, 2nd INT / SPR, 3rd SPD / LCK. The page shows no stat ranges.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- No tomes, materials or one-time awards are listed.

### Open questions

- What the currency buys and where (the page doesn't say).

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps

Source: the three minimaps (about 1590 x 900) on the wiki page above, read 2026-12-23 with a grid laid over
them. No image is saved. Nothing here is checked on the phone yet.

### Conversion

The picture is scaled to 1080 high and centred on the 2400 wide phone screen: phone y = py / height,
phone x = (px x 1080 / height + (2400 - width x 1080 / height) / 2) / 2400. Reading error: +-0.005.
These pictures space the three street rows wider than the older dungeons (about 0.379 / 0.498 / 0.616, map 3 0.355 / 0.498 / 0.641, against
0.391 / 0.499 / 0.610 in [Moonlight Forest](moonlight-forest.md#conversion)): check the scale on the phone
before storing any spot.

Icon kinds:

- **Chest**: a chest, in this dungeon's own art.
- **Double arrow** (white, in a box): the game's own walk-through exit icon. The pictures don't say which is the
  arrival and which the way on.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.
- **Door in a circle** (faint): background, not a map icon.

### Map 1, Garden of IDA

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, top row, west | (0.356, 0.345) | yes, unchecked |
| Chest | chest, east end of the top row | (0.599, 0.355) | yes, unchecked |
| Chest | chest, west end of the bottom row | (0.385, 0.593) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.354, 0.378) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.379 | 0.333 to 0.396; 0.444 to 0.612 |
| 0.498 | 0.349 to 0.668 |
| 0.616 | 0.373 to 0.636 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.379 and 0.498 | 0.372, 0.452, 0.580 |
| 0.498 and 0.616 | 0.420, 0.613 |

### Map 2, Medical Realm

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, top row, west | (0.440, 0.344) | yes, unchecked |
| Double arrow | walk-through exit icon, under the bottom row | (0.568, 0.651) | yes, unchecked |
| Chest | chest, east end of the top row | (0.651, 0.358) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.444, 0.379) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.379 | 0.352 to 0.464; 0.512 to 0.663 |
| 0.499 | 0.337 to 0.639 |
| 0.615 | 0.385 to 0.464; 0.497 to 0.624 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.379 and 0.499 | 0.376, 0.568 |
| 0.499 and 0.615 | 0.440, 0.536, 0.600 |

### Map 3, General Ward

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, above the east end of the top row | (0.644, 0.320) | yes, unchecked |
| Double arrow | walk-through exit icon, under the west end of the bottom row | (0.420, 0.676) | yes, unchecked |
| Chest | chest, west end of the middle row | (0.353, 0.478) | yes, unchecked |
| Chest | chest, middle row, east part | (0.529, 0.478) | yes, unchecked |
| Chest | chest, east end of the bottom row | (0.630, 0.619) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.647, 0.355) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.355 | 0.372 to 0.564; 0.596 to 0.660 |
| 0.499 | 0.340 to 0.467; 0.516 to 0.628 |
| 0.641 | 0.372 to 0.642 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.355 and 0.499 | 0.404, 0.548, 0.612 |
| 0.499 and 0.641 | 0.452, 0.580 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Which exit icon is the arrival and which the way on. The party marker sits at one of them, most likely the arrival.
- Map 1 draws only one exit icon.
- Map 4's layout and where its chest is: the page has no picture of it.
