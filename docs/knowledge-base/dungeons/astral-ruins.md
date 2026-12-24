# Astral Ruins

What the wiki says about Astral Ruins and where everything sits on its area maps. The macro `astral-ruins` was drafted
from it and is not tested yet.

## From the wiki
Source: anothereden.wiki, page "Astral Ruins (Another Dungeon)", revision 327078 (last edited
2025-12-04), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Very Hard 70 (no Hard) |
| Required character | Guildna |
| Story character | Guildna (Shadow) (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Very Hard: 1st 24+, 2nd 60+, 3rd 120+ |
| 3rd reward | light and shadow icons |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Astral Ruins - Terranean Chamber | - | 2 | - |
| 2 | Astral Ruins - Marine Chamber | Astral Ruins - Lepidote Chamber | 2 | - |
| 3 | Astral Ruins - Heavenly Chamber | Astral Ruins - Winged Chamber | 2 | - |
| 4 | Astral Ruins - Observatory (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3, read icon by icon in [the icons below](#icons-on-the-area-maps);
map 4 has none.

### Every item spot

Very Hard contents, with the place the page names for each chest. It gives no chest drop rates ("??%") except
the Chant Script's.

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | top right | - | Red Eye x4, Red Luminous Eye |
| 1 | Chest 2 | middle left | - | Honed Fang Scale, Sharp Fang Scale x4 |
| 2 | Chest 3 | middle right | - | Toxic Stinger x4, Sinister Stinger |
| 2 | Chest 4 | bottom left | - | Astra Malignexus, Honed Fang Scale, Red Luminous Eye |
| 2 rare | Chest 3 | middle right | - | Prayer Script, Chant Script (0.5%) |
| 2 rare | Chest 4 | bottom left | - | Astra Malignexus x2, Red Luminous Eye x2 |
| 3 | Chest 5 | top right | - | Red Eye x4, Toxic Stinger x4, Sharp Fang Scale x4 |
| 3 | Chest 6 | bottom left | - | Astra Malignexus, Sinister Stinger, Red Luminous Eye |
| 3 rare | Chest 5 | top right | - | Prayer Script, Chant Script (0.5%) |
| 3 rare | Chest 6 | bottom left | - | Astra Malignexus x2, Sinister Stinger x2 |
| 4 | Chest 7 | - | - | High Class Scroll x5, Murmur Script x3, Prayer Script x3, Chant Script (0.5%) |

Chaos Fragment sparkles are listed below; no fishing spots or one-time items.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Fangbrute | Mob | - | - | 80 | fire, shade | wind | - | - | - | Chaos Fragments, Red Eye, Red Luminous Eye |
| Cerberangst | Mob | - | - | 80 | fire, slash | - | - | - | - | Chaos Fragments, Honed and Sharp Fang Scale |
| Killmera | Mob | - | - | 80-81 | fire | wind, thunder, crystal | - | - | - | Chaos Fragments, Toxic and Sinister Stinger |
| Ferocerberous | Horror | - | - | 90 | fire, slash | - | - | - | - | Chaos Fragments, Astra Malignexus |
| Berserk Zestah | Boss | - | - | ?? | fire | magic | - | 88.35 M | 160 | Chaos Fragments |

No Rare Horror is listed. Every enemy gives Chaos Fragments. Drops are in the table.

### Special rules

- **Chaos Fragments** are the dungeon's own count, kept only if the run is cleared: 100 x 1-3 per sparkling point
  (200 x 4 on a rare map, as the page writes it), 20 per regular enemy, 100 per Horror, 400 for the boss.
- **Sparkles**: besides the chests, a random number of sparkling points spawns on each map.
- **Chaos Fragments awards, once each**: at steps from 1,200 to 52,500 collected. They hold Chronos Stones, High Class
  Scrolls, weapons, badges and orbs.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops).
- **Badges**: main stat types: 1st slot INT, SPR, SPR/SPD or INT/SPD; 2nd END or LCK; 3rd PWR or PWR/INT.
  Main stat 16-22, 17-23, 17-22. Any sub stat up to 2, 2, 3.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once each**: 10 Chronos Stones for clearing it on Very Hard.

### Open questions

- Where map 4's chest is: the page has no picture of the map.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps
Source: the three minimaps (1920 x 1080) on the wiki page above, read 2026-12-23 with a pixel grid laid
over them. No image is saved. Nothing here is checked on the phone yet.

### Conversion

Phone x = (px + 240) / 2400 and phone y = py / 1080, where px and py are pixels of the picture scaled to
1920 x 1080, as for [Moonlight Forest](moonlight-forest.md#conversion).

An icon is listed with the x of its middle and the y of the street it sits on or just above. Reading
error: +-0.005.

Icon kinds:

- **Box with a double arrow**: a walk-through entrance or exit.
- **Gold chest**.
- **Sack with "!"**: not in the chest table. The page says sparkling points spawn on each map, so these are
  most likely the places they can be (our reading, the page doesn't say).
- **Star with a triangle**: a Horror and the way it faces.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.

Streets and stairs of the maps below:

Each street part is given as the x it is drawn from and to. The party stops a little before the drawn
end. The rows are drawn at y 0.382, 0.499, 0.618 (map 1). An end hidden under an icon is estimated.

A row with two parts has a gap: the way across is over another row.

### Map 1, Terranean Chamber

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, top row | (0.348, 0.382) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row (the arrival, on most maps) | (0.615, 0.618) | not a stop |
| Gold chest | chest, top row | (0.607, 0.382) | yes, unchecked |
| Gold chest | chest, middle row | (0.356, 0.499) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.444, 0.382) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, middle row | (0.636, 0.499) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, bottom row | (0.556, 0.618) | no: read off the area map each run |
| Star, facing left | Horror, bottom row | (0.477, 0.618) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.332 to 0.396; 0.444 to 0.607 |
| 0.499 | 0.349 to 0.636 |
| 0.618 | 0.412 to 0.556; 0.613 to 0.668 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.380, 0.460, 0.588 |
| 0.499 and 0.618 | 0.428, 0.540, 0.620 |

### Map 2, Marine Chamber

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, middle row | (0.356, 0.499) | yes, unchecked |
| Box, double arrow | arrival, bottom row | (0.644, 0.618) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row | (0.643, 0.618) | not a stop |
| Gold chest | chest, middle row | (0.618, 0.499) | yes, unchecked |
| Gold chest | chest, bottom row | (0.413, 0.618) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.388, 0.382) | no: read off the area map each run |
| Star, facing left | Horror, middle row | (0.551, 0.499) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.388 to 0.566 |
| 0.499 | 0.340 to 0.452; 0.500 to 0.628 |
| 0.618 | 0.429 to 0.660 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.404, 0.548 |
| 0.499 and 0.618 | 0.436, 0.516, 0.596 |

### Map 3, Heavenly Chamber

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, bottom row | (0.356, 0.618) | yes, unchecked |
| Box, double arrow | arrival, bottom row | (0.644, 0.618) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row | (0.642, 0.618) | not a stop |
| Gold chest | chest, top row | (0.570, 0.382) | yes, unchecked |
| Gold chest | chest, bottom row | (0.426, 0.618) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.420, 0.382) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, middle row | (0.612, 0.499) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, bottom row | (0.500, 0.618) | no: read off the area map each run |
| Star, facing right | Horror, middle row | (0.548, 0.499) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.420 to 0.580 |
| 0.499 | 0.388 to 0.612 |
| 0.618 | 0.340 to 0.439; 0.500 to 0.660 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.436, 0.548 |
| 0.499 and 0.618 | 0.404, 0.516, 0.596 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Whether the sacks are all of the sparkling points, and how many are there in one run.
