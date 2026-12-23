# Former KMS HQ

What the wiki says about Former KMS HQ and where everything sits on its area maps. The macro `former-kms-hq` was drafted
from it and is not tested yet.

## From the wiki
Source: anothereden.wiki, page "Former KMS HQ (Another Dungeon)", revision 319645, read 2026-12-23.
Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Future |
| Recommended level | Hard 65, Very Hard 70 |
| Required character | Galliard and Helena (the page shows both portraits) |
| Story character | Galliard (Shadow) (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |
| 3rd reward | light and shadow icons |
| Bonus characters | Biaka 1.5x; Helena, Cetie, Renri, Galliard, Riica, Amy, Rovella, Krervo, Nonold 1.2x (with their Another and Extra Styles) |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Entrance | - | 2 | - |
| 2 | Office Floor | Satellite Floor | 1 | - |
| 3 | Laboratory Floor | Concealed Floor | 3 | - |
| 4 | Data Center (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3, read icon by icon in [the icons below](#icons-on-the-area-maps);
map 4 has none.

### Every item spot

All chests give Time Layers Force, the dungeon's own currency.

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 1 | Chest 2 | - | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 2 | Chest 3 | - | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 2 rare | Chest 3 | - | x400 (60%), x500 (40%) | x800 (60%), x1000 (40%) |
| 3 | Chest 4 | - | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 3 | Chest 5 | - | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 3 | Chest 6 | - | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 3 rare | Chest 4 | - | x400 (60%), x500 (40%) | x800 (60%), x1000 (40%) |
| 3 rare | Chest 5 | - | x400 (60%), x500 (40%) | x800 (60%), x1000 (40%) |
| 3 rare | Chest 6 | - | x400 (60%), x500 (40%) | x800 (60%), x1000 (40%) |
| 4 | Chest 7 | - | x400 (50%), x500 (50%) | x800 (50%), x1000 (50%) |

No sparkles, fishing spots or one-time items are listed.

### Fights

"Wind" is the icon the wiki names "wing".

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Dino Machina | Mob | - | 65 | 70 | earth | - | - | 20,850 / 25,067 | 130 / 139 | Time Layers Force |
| Old Machine | Mob | - | 65 | 70 | - | - | - | 20,850 / 25,067 | 130 / 139 | Time Layers Force |
| Older Machine | Mob | - | 65 | 70 | blunt | - | - | 23,977 / 28,827 | 131 / 140 | Time Layers Force |
| Pz G.O | Horror | - | 75 | 80 | blunt | - | - | 584,327 / 686,209 | 150 / 160 | Time Layers Force |
| Claidheamh Soluis | Boss | - | ?? | ?? | blunt | - | - | 409,349 / 492,150 | 132 / 141 | Time Layers Force |

No Rare Horror is listed. Every enemy drops Time Layers Force.

### Special rules

The dungeon needs Galliard and Helena in the party. It pays in its own currency, Time Layers Force, so the end of a
run may ask End or Skip ([entry notes](README.md#every-dungeon-seen-on-the-phone); not seen for this dungeon).

### Completion rewards

- **Badges**: 1st slot SPD / LCK, 2nd PWR / SPR, 3rd INT / END. Main stat on Hard 3-5, 6-10, 8-15; on Very Hard
  8-15, 11-20, 13-25. Any sub stat on Hard up to 2, 5, 7; on Very Hard up to 7, 10, 12.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- No tomes, materials or one-time awards are listed.

### Open questions

- What the currency buys and where (the page doesn't say).

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps
Source: the three minimaps (1000 x 500) on the wiki page above, read 2026-12-23 with a grid laid over
them. No image is saved. Nothing here is checked on the phone yet.

### Conversion

The picture is scaled to 1080 high and centred on the 2400 wide phone screen: phone y = py / height,
phone x = (px x 1080 / height + (2400 - width x 1080 / height) / 2) / 2400. Reading error: +-0.005.
These pictures space the three street rows wider than the older dungeons (about 0.363 / 0.499 / 0.632, against
0.391 / 0.499 / 0.610 in [Moonlight Forest](moonlight-forest.md#conversion)): check the scale on the phone
before storing any spot.

Icon kinds:

- **Chest** (small blue box): a chest.
- **Double arrow** (white, in a box): the game's own walk-through exit icon. The pictures don't say which is the
  arrival and which the way on.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.
- **Door in a circle** (faint): background, not a map icon.

### Map 1, Entrance

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, above the top row | (0.476, 0.333) | yes, unchecked |
| Chest | chest, east end of the top west street | (0.546, 0.363) | yes, unchecked |
| Chest | chest, east end of the top east street | (0.698, 0.363) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.473, 0.361) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.363 | 0.367 to 0.552; 0.580 to 0.721 |
| 0.499 | 0.367 to 0.690 |
| 0.632 | 0.384 to 0.707 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.363 and 0.499 | 0.407, 0.511, 0.649 |
| 0.499 and 0.632 | 0.442, 0.580 |

### Map 2, Office Floor

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, above the west end of the top row | (0.382, 0.328) | yes, unchecked |
| Double arrow | walk-through exit icon, under the east end of the bottom row | (0.662, 0.663) | yes, unchecked |
| Chest | chest, east end of the bottom west street | (0.512, 0.629) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.377, 0.361) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.363 | 0.360 to 0.552; 0.575 to 0.685 |
| 0.499 | 0.344 to 0.437; 0.461 to 0.668 |
| 0.632 | 0.344 to 0.516; 0.543 to 0.685 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.363 and 0.499 | 0.415, 0.514, 0.614 |
| 0.499 and 0.632 | 0.382, 0.481, 0.596 |

### Map 3, Laboratory Floor

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | walk-through exit icon, above the west end of the middle row | (0.372, 0.461) | yes, unchecked |
| Double arrow | walk-through exit icon, under the east end of the bottom row | (0.630, 0.663) | yes, unchecked |
| Chest | chest, east end of the top row | (0.686, 0.363) | yes, unchecked |
| Chest | chest, west end of the middle east street | (0.527, 0.497) | yes, unchecked |
| Chest | chest, west end of the bottom row | (0.390, 0.629) | yes, unchecked |
| Gold teardrop | the party's marker when the picture was taken | (0.373, 0.499) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.363 | 0.383 to 0.688 |
| 0.499 | 0.383 to 0.498; 0.517 to 0.706 |
| 0.632 | 0.383 to 0.671 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.363 and 0.499 | 0.424, 0.648 |
| 0.499 and 0.632 | 0.458, 0.579 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Which exit icon is the arrival and which the way on. The party marker sits at one of them, most likely the arrival.
- Map 1 draws only one exit icon.
- Map 4's layout and where its chest is: the page has no picture of it.
