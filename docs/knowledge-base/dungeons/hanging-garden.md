# Hanging Garden

What the wiki says about Hanging Garden and where everything sits on its area maps. The macro `hanging-garden` was drafted
from it and is not tested yet.

## From the wiki
Source: anothereden.wiki, page "Hanging Garden (Another Dungeon)", revision 325531 (last edited
2025-10-16), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Future |
| Recommended level | Very Hard 67 (no Hard) |
| Required character | none listed |
| Story character | none listed (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Very Hard: 1st 24+, 2nd 60+, 3rd 120+ |
| 3rd reward | light icon |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Hanging Garden - Garden of Freedom | - | 2 | - |
| 2 | Hanging Garden - Art Plaza | Hanging Garden - Music Plaza | 1 | - |
| 3 | Hanging Garden - Pristine Mountain Garden | Hanging Garden - Dense Mountain Garden | 3 | - |
| 4 | Hanging Garden - Grotto (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3, read icon by icon in [the icons below](#icons-on-the-area-maps);
map 4 has none.

### Every item spot

Very Hard contents.

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | - | Collision Safety Body x3 (59%), Steel Dog Tooth (31%), Murmur Script x1-3 (10%) |
| 1 | Chest 2 | - | - | Artificial Grass x3 (59%), Gravity Device (31%), Murmur Script x1-3 (10%) |
| 2 | Chest 3 | - | - | Eye Infrared Sensor x3 (59%), Collision Safety Body (31%), Murmur Script x1-3 (10%) |
| 2 rare | Chest 3 | - | - | Prayer Script x1 (70%) or x2 (25%), Chant Script (5%) |
| 3 | Chest 4 | - | - | Steel Dog Tooth x3 (59%), Artificial Grass (31%), Murmur Script x1-3 (10%) |
| 3 | Chest 5 | - | - | Gravity Device x3 (60%), Eye Infrared Sensor (40%) |
| 3 | Chest 6 | - | - | Collision Safety Body x3 (60%), Steel Dog Tooth (40%) |
| 3 rare | Chest 4 | - | - | Prayer Script x1 (70%) or x2 (25%), Chant Script (5%) |
| 3 rare | Chest 5 | - | - | Artificial Grass x2 (60%), High Speed Gear x2 (40%) |
| 3 rare | Chest 6 | - | - | Eye Infrared Sensor x2 (60%), Water Pump x2 (40%) |
| 4 | Chest 7 | - | - | Murmur Script x1 (49%) or x2 (25.5%), Prayer Script (25%), Chant Script (0.5%) |

No sparkles, fishing spots or one-time items are listed.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Sharjar | Mob | - | - | 67 | - | - | - | 19,548 | 132 | Steel Dog Tooth |
| Roister | Mob | - | - | 67 | - | - | - | 22,480 | 133 | Eye Infrared Sensor |
| Killer Fang | Mob | - | - | 67 | - | magic | - | 19,548 | 132 | Collision Safety Body, High Speed Gear |
| Botany | Mob | - | - | 67 | slash, fire | earth | water | 19,548 | 132 | Artificial Grass, Water Pump |
| Koo-ku | Mob | - | - | 67 | pierce, fire | wind | - | 16,998 | 131 | Gravity Device |
| Alarmed Botany | Shiny | - | - | 67 | slash, fire | earth | water | 97,740 | 999 | Gold Turf |
| Garden Guard Dog | Horror | - | - | 77 | - | magic | - | 623,891 | 154 | Rush Booster |
| Garden Guard Roister | Boss | - | - | ?? | pierce | magic | - | 441,358 | 135 | nothing |

No Rare Horror is listed. Drops are in the table. The boss drops nothing.

### Special rules

- **Metallic Maiden's Bone**: one after the fifth Very Hard clear, then every fourth run (5, 9, 13 ... 45), 11 in all.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops).
- **Badges**: 1st slot PWR / END, 2nd INT / SPR, 3rd SPD / LCK. Main stat 11-20, 13-25, 16-30. Any sub stat up to
  10, 12, 15.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once each**: 10 Chronos Stones for clearing it on Very Hard.

### Open questions

- Which drawn chest is which chest number: the pictures don't number them.
- Map 4's layout, and where its chest is: the page has no picture of it.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps
Source: the three minimaps (1330 x 660) on the wiki page above, read 2026-12-23 with a pixel grid laid
over them. No image is saved. Nothing here is checked on the phone yet.

### Conversion

The pictures are 1330 x 660, a wide shot as tall as the phone screen. Scaled to 1080 px high they are
2176 px wide, so phone x = (scaled x + 112) / 2400 and phone y = scaled y / 1080.

An icon is listed with the x of its middle and the y of the street it sits on or just above. Reading
error: +-0.005.

Icon kinds:

- **Box with a double arrow**: a walk-through entrance or exit.
- **Gold chest**.
- **Star with a triangle**: a Horror and the way it faces.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.

Streets and stairs of the maps below:

Each street part is given as the x it is drawn from and to. The party stops a little before the drawn
end. The rows are drawn at y 0.382, 0.499, 0.618 (map 1). An end hidden under an icon is estimated.

A row with two parts has a gap: the way across is over another row.

### Map 1, Garden of Freedom

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, top row | (0.444, 0.382) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row (the arrival, on most maps) | (0.577, 0.618) | not a stop |
| Gold chest | chest, middle row | (0.353, 0.499) | yes, unchecked |
| Gold chest | chest, bottom row | (0.468, 0.618) | yes, unchecked |
| Star, facing right | Horror, top row | (0.525, 0.382) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.345 to 0.483; 0.533 to 0.627 |
| 0.499 | 0.345 to 0.656 |
| 0.618 | 0.457 to 0.515; 0.570 to 0.656 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.396, 0.460, 0.540, 0.604 |
| 0.499 and 0.618 | 0.492, 0.634 |

### Map 2, Art Plaza

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | arrival or exit (the picture doesn't say), middle row | (0.380, 0.499) | yes, unchecked |
| Box, double arrow | arrival or exit (the picture doesn't say), bottom row | (0.636, 0.618) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row | (0.600, 0.618) | not a stop |
| Gold chest | chest, top row | (0.622, 0.382) | yes, unchecked |
| Star, facing right | Horror, top row | (0.523, 0.382) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.421 to 0.659 |
| 0.499 | 0.342 to 0.468; 0.486 to 0.659 |
| 0.618 | 0.342 to 0.560; 0.585 to 0.656 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.444, 0.508, 0.636 |
| 0.499 and 0.618 | 0.365, 0.541, 0.605 |

### Map 3, Pristine Mountain Garden

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, top row | (0.436, 0.382) | yes, unchecked |
| Box, double arrow | arrival, middle row | (0.644, 0.499) | yes, unchecked |
| Party marker | where the party stood in the picture, middle row | (0.612, 0.499) | not a stop |
| Gold chest | chest, top row | (0.594, 0.382) | yes, unchecked |
| Gold chest | chest, middle row | (0.506, 0.499) | yes, unchecked |
| Gold chest | chest, bottom row | (0.394, 0.618) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.365 to 0.603 |
| 0.499 | 0.350 to 0.444; 0.497 to 0.658 |
| 0.618 | 0.385 to 0.568 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.388, 0.580 |
| 0.499 and 0.618 | 0.420, 0.532 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Whether maps 1 to 3 look the same on a rare map.
