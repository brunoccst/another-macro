# Temporal Surveillance Ship Kairos - Blood Ritual Site

What the wiki says about the Kairos dungeon Blood Ritual Site and where everything sits on its area maps. The macro `temporal-surveillance-ship-kairos-blood-ritual-site` was drafted
from it and is not tested yet: read this page and [the shared Kairos page](temporal-surveillance-ship-kairos.md) too.

## From the wiki

Source: anothereden.wiki, page "Kairos (Another Dungeon)/Blood Ritual Site", revision 343350, read 2026-12-23. Text under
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
| Currency | Bloody Memory (543,000 buys every limited item) |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Blood Ritual Site - Entry Path | - | 3 | - |
| 2 | Blood Ritual Site - Back Path | - | 3 | - |
| 3 | Blood Ritual Site - Shrine Grounds | - | 3 | - |
| 4 | Blood Ritual Site - Bottom of the Deep Well | - | 1 | - |

No rare map name is listed. The wiki has minimaps for maps 1 to 3.

### Every item spot

Three chests on each of maps 1 to 3 and one on map 4, all holding Bloody Memory
([amounts](temporal-surveillance-ship-kairos.md#every-item-spot)). No sparkles, fishing spots or one-time items are
listed.

### Fights

The page's enemy tables are empty ("No results"): no mob, Horror or boss is listed.

### Special rules

The dungeon's own shop entries are not recorded here. The rest is in [the shared page](temporal-surveillance-ship-kairos.md).

### Completion rewards

See [the shared page](temporal-surveillance-ship-kairos.md#completion-rewards).

### Open questions

- Map 4's layout and where its chest is: no picture.
- Which drawn chest is which chest number.
- Which exit box is the arrival.
- Every enemy of the dungeon.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps

Source: the three minimaps (1920 x 1080) on the wiki page above, read 2026-12-23 with a grid laid over them. No
image is saved. Nothing here is checked on the phone yet.

### Conversion

Phone x = (picture x + 240) / 2400, phone y = picture y / 1080. The three street rows land on 0.40 / 0.51 / 0.63 on maps 1 and 2, 0.38 / 0.50 / 0.62 on map 3: the rows are spaced wider than on older dungeons, so check
the scale on the phone first. Reading error: +-0.007. "?" marks a street end hidden under an icon.

### Map 1, Blood Ritual Site - Entry Path

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way in or out | (0.337, 0.478) | yes, unchecked |
| Chest | chest | (0.382, 0.397) | yes, unchecked |
| Chest | chest | (0.630, 0.512) | yes, unchecked |
| Chest | chest | (0.347, 0.632) | yes, unchecked |
| Orange star | Horror, facing right | (0.427, 0.399) | yes, unchecked |
| Party marker | where the party was | (0.644, 0.627) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.398 | 0.395? to 0.563 |
| 0.512 | 0.327 to 0.429; 0.467 to 0.641 |
| 0.630 | 0.343? to 0.511; 0.576 to 0.672 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.398 and 0.512 | 0.414, 0.539 |
| 0.512 and 0.630 | 0.383, 0.492, 0.600 |

### Map 2, Blood Ritual Site - Back Path

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way in or out | (0.631, 0.363) | yes, unchecked |
| Box, double arrow | way in or out | (0.383, 0.663) | yes, unchecked |
| Chest | chest | (0.360, 0.397) | yes, unchecked |
| Chest | chest | (0.536, 0.629) | yes, unchecked |
| Chest | chest | (0.633, 0.631) | yes, unchecked |
| Orange star | Horror, facing left | (0.463, 0.398) | yes, unchecked |
| Party marker | where the party was | (0.384, 0.629) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.398 | 0.360? to 0.641 |
| 0.512 | 0.383 to 0.625 |
| 0.630 | 0.358 to 0.547; 0.576 to 0.646 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.398 and 0.512 | 0.399, 0.477, 0.569 |
| 0.512 and 0.630 | 0.430, 0.507, 0.600 |

### Map 3, Blood Ritual Site - Shrine Grounds

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way in or out | (0.404, 0.347) | yes, unchecked |
| Box, double arrow | way in or out | (0.643, 0.654) | yes, unchecked |
| Chest | chest | (0.448, 0.382) | yes, unchecked |
| Chest | chest | (0.639, 0.500) | yes, unchecked |
| Chest | chest | (0.449, 0.621) | yes, unchecked |
| Orange star | Horror, facing right | (0.500, 0.383) | yes, unchecked |
| Party marker | where the party was | (0.642, 0.619) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.331 to 0.414; 0.434 to 0.605 |
| 0.500 | 0.331 to 0.653 |
| 0.621 | 0.388 to 0.461?; 0.506 to 0.669 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.500 | 0.357, 0.484, 0.580 |
| 0.500 and 0.621 | 0.404, 0.532, 0.612 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.
- A faded door and a large arrow below the streets belong to the previous door, not to the map.

### Open questions

No open questions.
