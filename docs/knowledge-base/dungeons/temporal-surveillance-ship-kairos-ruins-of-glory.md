# Temporal Surveillance Ship Kairos - Ruins of Glory

What the wiki says about the Kairos dungeon Ruins of Glory and where everything sits on its area maps. The macro `temporal-surveillance-ship-kairos-ruins-of-glory` was drafted
from it and is not tested yet: read this page and [the shared Kairos page](temporal-surveillance-ship-kairos.md) too.

## From the wiki

Source: anothereden.wiki, page "Kairos (Another Dungeon)/Ruins of Glory", revision 340914, read 2026-12-23. Text under
CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Very Hard 80 (no Hard); four levels, see [the shared page](temporal-surveillance-ship-kairos.md#extra-difficulty-levels) |
| Required character | none listed |
| Story character | Ruvi (Shadow) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip), after a level 4 clear |
| Completion reward slots | - |
| Currency | Glorious Memory (501,500 buys every limited item) |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Ruins of Glory - Trying Training Grounds | - | 3 | - |
| 2 | Ruins of Glory - Tumultuous Stands | - | 3 | - |
| 3 | Ruins of Glory - Unflinching Underground | - | 3 | - |
| 4 | Ruins of Glory - Annihilation Arena | - | 1 | - |

No rare map name is listed. The wiki has minimaps for maps 1 to 3.

### Every item spot

Three chests on each of maps 1 to 3 and one on map 4, all holding Glorious Memory
([amounts](temporal-surveillance-ship-kairos.md#every-item-spot)). No sparkles, fishing spots or one-time items are
listed.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Ursus Ferus | Mob | - | - | 80-130 | earth | - | - | - | - | Ample Meat, Bulky Bone, Broken Fang, Willpower Extract |
| Bulky Raptor | Mob | - | - | 80-130 | - | fire, water | - | - | - | the same |
| Sentry Rex | Mob | - | - | 80-130 | earth | pierce, magic | - | - | - | the same |
| Touch-Me-Not | Mob | - | - | 80-130 | blunt | wind, water | - | - | - | the same |
| Venatorius Rex | Horror | - | - | 90-140 | earth | pierce, magic | - | - | - | Bloody Dragon Hide, Crystal of Remorse |
| Severed Tiodore | Boss | - | - | ?? | earth, blunt | pierce, magic | - | - | - | - |

No HP or speed is listed.

The boss also pays Glorious Memory and the key "Glory" that opens levels 2 to 4.

### Special rules

The dungeon's own shop entries are not recorded here. The rest is in [the shared page](temporal-surveillance-ship-kairos.md).

### Completion rewards

See [the shared page](temporal-surveillance-ship-kairos.md#completion-rewards).

### Open questions

- Map 4's layout and where its chest is: no picture.
- Which drawn chest is which chest number.
- Which exit box is the arrival.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps

Source: the three minimaps (1920 x 1080 (maps 1 and 2) and 1866 x 1054 (map 3)) on the wiki page above, read 2026-12-23 with a grid laid over them. No
image is saved. Nothing here is checked on the phone yet.

### Conversion

Maps 1 and 2: phone x = (picture x + 240) / 2400, phone y = picture y / 1080. Map 3: the same after scaling the picture by 1080 / 1054 (x offset 244). The three street rows land on 0.38 to 0.39 / 0.50 / 0.61 to 0.62: the rows are spaced wider than on older dungeons, so check
the scale on the phone first. Reading error: +-0.007. "?" marks a street end hidden under an icon.

### Map 1, Ruins of Glory - Trying Training Grounds

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way in or out | (0.360, 0.354) | yes, unchecked |
| Chest | chest | (0.491, 0.382) | yes, unchecked |
| Chest | chest | (0.601, 0.381) | yes, unchecked |
| Chest | chest | (0.380, 0.621) | yes, unchecked |
| Blue star | Horror, facing right | (0.503, 0.500) | yes, unchecked |
| Party marker | where the party was | (0.603, 0.499) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.334 to 0.495?; 0.532 to 0.615? |
| 0.500 | 0.356 to 0.631 |
| 0.621 | 0.380? to 0.519; 0.580 to 0.666 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.500 | 0.381, 0.461, 0.557 |
| 0.500 and 0.621 | 0.413, 0.493, 0.605 |

### Map 2, Ruins of Glory - Tumultuous Stands

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, stairs, bars rising | way in or out | (0.396, 0.355) | yes, unchecked |
| Box, double arrow | way in or out | (0.588, 0.644) | yes, unchecked |
| Chest | chest | (0.461, 0.388) | yes, unchecked |
| Chest | chest | (0.650, 0.504) | yes, unchecked |
| Chest | chest | (0.457, 0.611) | yes, unchecked |
| Blue star | Horror, facing right | (0.504, 0.374) | yes, unchecked |
| Party marker | where the party was | (0.587, 0.609) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.385 | 0.341 to 0.419; 0.461? to 0.611 |
| 0.504 | 0.341 to 0.650 |
| 0.611 | 0.389 to 0.460?; 0.517 to 0.643 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.385 and 0.504 | 0.364, 0.492, 0.587 |
| 0.504 and 0.611 | 0.413, 0.540, 0.620 |

### Map 3, Ruins of Glory - Unflinching Underground

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, stairs, bars falling | way in or out | (0.397, 0.582) | yes, unchecked |
| Box, double arrow | way in or out | (0.661, 0.358) | yes, unchecked |
| Chest | chest | (0.478, 0.389) | yes, unchecked |
| Chest | chest | (0.628, 0.388) | yes, unchecked |
| Chest | chest | (0.327, 0.500) | yes, unchecked |
| Chest | chest | (0.665, 0.615) | yes, unchecked |
| Blue star | Horror, facing left | (0.504, 0.500) | yes, unchecked |
| Party marker | where the party was | (0.396, 0.611) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.388 | 0.372 to 0.540; 0.574 to 0.678 |
| 0.500 | 0.339? to 0.420; 0.455 to 0.661 |
| 0.615 | 0.350 to 0.478; 0.540 to 0.665 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.388 and 0.500 | 0.397, 0.524, 0.604 |
| 0.500 and 0.615 | 0.365, 0.477, 0.555, 0.636 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.
- Map 3 draws four chests, but the chest table gives it three (7, 8 and 9). The fourth is not explained.
- Faded stairs icons and a large arrow outside the streets belong to the previous door, not to the map.

### Open questions

No open questions.
