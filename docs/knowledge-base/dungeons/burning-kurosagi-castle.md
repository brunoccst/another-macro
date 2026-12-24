# Burning Kurosagi Castle

What the wiki says about Burning Kurosagi Castle and where everything sits on its area maps. The macro `burning-kurosagi-castle` was drafted
from it and is not tested yet.

## From the wiki
Source: anothereden.wiki, page "Burning Kurosagi Castle (Another Dungeon)", revision 319662 (last edited
2025-05-01), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Very Hard 70 (no Hard) |
| Required character | none listed |
| Story character | Senya (Shadow) (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Very Hard: 1st 24+, 2nd 60+, 3rd 120+ |
| 3rd reward | light and shadow icons |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Central Keep Inferno - Courtyard | - | 2 | - |
| 2 | Central Keep Inferno - Middle Floors | Middle Floors of Central Keep Inferno | 2 | - |
| 3 | Central Keep Inferno - Upper Floors | Upper Floors of Central Keep Inferno | 2 | - |
| 4 | Burning Castle Tower (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3, read icon by icon in [the icons below](#icons-on-the-area-maps);
map 4 has none.

### Every item spot

Very Hard contents, with the place the page names for each chest. It gives no chest drop rates ("??%") except
the Chant Script's.

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | top right | - | Stalwart Cursed Core x4, Pasty Tooth |
| 1 | Chest 2 | bottom left | - | Creepy Glowing Bullet x4, Crushed Cannon |
| 2 | Chest 3 | bottom left | - | Haunted Vestige x4, Broken Claw |
| 2 | Chest 4 | bottom right | - | Haunted Vestige x4, Broken Claw, Bloody Kimono |
| 2 rare | Chest 3 | bottom left | - | Prayer Script x1 or x2 |
| 2 rare | Chest 4 | bottom right | - | Haunted Vestige x8, Broken Claw x2, Bloody Kimono x2 |
| 3 | Chest 5 | left | - | Stalwart Cursed Core x4, Creepy Glowing Bullet x4, Bloody Kimono |
| 3 | Chest 6 | top right | - | Pasty Tooth, Crushed Cannon, Bloody Kimono |
| 3 rare | Chest 5 | left | - | Prayer Script |
| 3 rare | Chest 6 | top right | - | Pasty Tooth x2, Bloody Kimono x2 |
| 4 | Chest 7 | - | - | High Class Scroll x5, Murmur Script x3, Prayer Script x3, Chant Script (0.5%) |

Moonstruck Obsidian sparkles are listed below; no fishing spots or one-time items.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Vile Mandible | Mob | - | - | 80 | water, crystal | earth, magic | - | 91,176 | 126 | Stalwart Cursed Core, Pasty Tooth |
| Cannonfeeder | Mob | - | - | 80 | shade, slash | wind, blunt | - | 45,588 | 196 | Creepy Glowing Bullet, Crushed Cannon |
| Soulshucker | Mob | - | - | 80 | thunder, blunt | fire, shade, pierce | - | 45,588 | 157 | Haunted Vestige, Broken Claw |
| Clawed Face Rasetsu | Horror | - | - | 90 | thunder, blunt | fire, shade, pierce | - | 1.38 M | 178 | Bloody Kimono |
| Karakuri War Demon - Type Mi | Boss | - | - | ?? | blunt | earth, crystal, pierce, magic | - | 4.117 M | 125 | Moonstruck Obsidian |

No Rare Horror is listed. The boss gives Moonstruck Obsidian.

### Special rules

- **Moonstruck Obsidian** are the dungeon's own count, kept only if the run is cleared: 100 x 1-3 per sparkling point
  (200 x 4 on a rare map, as the page writes it), nothing per regular enemy or Horror, 600 for the boss.
- **Sparkles**: besides the chests, a random number of sparkling points spawns on each map.
- **Moonstruck Obsidian awards, once each**: at steps from 1,200 to 52,500 collected. They hold Chronos Stones, High Class
  Scrolls, weapons, badges and orbs.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops).
- **Materials**: Fated Star Fragment.
- **Badges**: the page's table is empty.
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

### Map 1, Courtyard

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, top row | (0.355, 0.382) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row (the arrival, on most maps) | (0.650, 0.618) | not a stop |
| Gold chest | chest, top row | (0.558, 0.382) | yes, unchecked |
| Gold chest | chest, bottom row | (0.353, 0.618) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.340, 0.382) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, middle row | (0.444, 0.499) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, bottom row | (0.563, 0.618) | no: read off the area map each run |
| Star, facing right | Horror, middle row | (0.544, 0.499) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.336 to 0.544 |
| 0.499 | 0.351 to 0.488; 0.527 to 0.632 |
| 0.618 | 0.365 to 0.665 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.404, 0.548 |
| 0.499 and 0.618 | 0.372, 0.468, 0.612 |

### Map 2, Middle Floors

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, top row | (0.644, 0.382) | yes, unchecked |
| Box, double arrow | arrival, bottom row | (0.357, 0.618) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row | (0.357, 0.618) | not a stop |
| Gold chest | chest, bottom row | (0.429, 0.618) | yes, unchecked |
| Gold chest | chest, bottom row | (0.641, 0.618) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.500, 0.382) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, middle row | (0.486, 0.499) | no: read off the area map each run |
| Star, facing left | Horror, middle row | (0.607, 0.499) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.431 to 0.664 |
| 0.499 | 0.384 to 0.648 |
| 0.618 | 0.336 to 0.415; 0.536 to 0.636 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.453, 0.597 |
| 0.499 and 0.618 | 0.405, 0.549, 0.629 |

### Map 3, Upper Floors

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | arrival, top row | (0.355, 0.382) | yes, unchecked |
| Box, double arrow | way on to the next map, bottom row | (0.643, 0.618) | yes, unchecked |
| Party marker | where the party stood in the picture, top row | (0.358, 0.382) | not a stop |
| Gold chest | chest, top row | (0.660, 0.382) | yes, unchecked |
| Gold chest | chest, middle row | (0.359, 0.499) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.404, 0.382) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, middle row | (0.583, 0.499) | no: read off the area map each run |
| Star, facing left | Horror, bottom row | (0.431, 0.618) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.335 to 0.505; 0.543 to 0.651 |
| 0.499 | 0.365 to 0.665 |
| 0.618 | 0.444 to 0.569; 0.591 to 0.665 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.388, 0.485, 0.564, 0.644 |
| 0.499 and 0.618 | 0.436, 0.532, 0.612 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Whether the sacks are all of the sparkling points, and how many are there in one run.
