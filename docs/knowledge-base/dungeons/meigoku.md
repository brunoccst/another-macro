# Meigoku

What the wiki says about Meigoku and where everything sits on its area maps. The macro `meigoku` was drafted
from it and is not tested yet.

## From the wiki

Source: anothereden.wiki, page "Meigoku (Another Dungeon)", revision 319664 (last edited
2025-05-01), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Very Hard 70 (no Hard) |
| Required character | none listed |
| Story character | Senya (Shadow) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Very Hard: 1st 24+, 2nd 60+, 3rd 120+ |
| 3rd reward | light and shadow icons |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Meigoku - Sanzu River | - | 2 | - |
| 2 | Meigoku - Hell of Spike Mounds | Meigoku - Samghāta | 2 | - |
| 3 | Meigoku - Hell of Blood Ponds | Meigoku - Pratāpana | 2 | - |
| 4 | Meigoku - Avici (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3, read icon by icon in [the icons below](#icons-on-the-area-maps);
map 4 has none.

### Every item spot

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | top right | - | Screeching Claw x4, Eternal Burning Claw |
| 1 | Chest 2 | bottom left | - | Wailing Blade Shard x4, Scorched Hell Blade |
| 2 | Chest 3 | right | - | Howling Darkness Scale x4, Ash Crystal: Ember, Vivid Burnt Scale |
| 2 | Chest 4 | left | - | Howling Darkness Scale x4, Vivid Burnt Scale |
| 2 rare | Chest 3 | right | - | Howling Darkness Scale x8, Ash Crystal: Ember x2, Vivid Burnt Scale x2 |
| 2 rare | Chest 4 | left | - | Prayer Script x1 or x2, Chant Script (0.5%) |
| 3 | Chest 5 | top | - | Wailing Blade Shard x4, Screeching Claw x4, Ash Crystal: Ember |
| 3 | Chest 6 | bottom | - | Scorched Hell Blade, Eternal Burning Claw, Ash Crystal: Ember |
| 3 rare | Chest 5 | top | - | Prayer Script x1 or x2, Chant Script (0.5%) |
| 3 rare | Chest 6 | bottom | - | Scorched Hell Blade x2, Eternal Burning Claw x2, Ash Crystal: Ember x2 |
| 4 | Chest 7 | - | - | High Class Scroll x5, Murmur Script x3, Prayer Script x3, Chant Script (0.5%) |

Very Hard contents, with the place the page names for each chest. It gives no chest drop rates ("??%") except
the Chant Script's.

Sunstruck Alabaster sparkles are listed below; no fishing spots or one-time items.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Billimar | Mob | - | - | 80 | water | blunt, earth | - | 121,568 | 126 | Screeching Claw, Eternal Burning Claw |
| Ripfall | Mob | - | - | 80 | slash | wind, shade, crystal | - | 60,784 | 181 | Wailing Blade Shard, Scorched Hell Blade |
| Tenevora | Mob | - | - | 80 | fire | magic, slash, wind | - | 54,706 | 157 | Howling Darkness Scale, Vivid Burnt Scale |
| Hellshaker | Horror | - | - | 90 | blunt | magic, pierce, water, earth | - | 1.841 M | 214 | Ash Crystal: Ember |
| Heavenly Tsukuyomi | Boss | - | - | ?? | - | - | - | 3.458 M | 178 | - |

No Rare Horror is listed.

### Special rules

- **Sunstruck Alabaster** are the dungeon's own count, kept only if the run is cleared: 100 x 1-3 per sparkling point
  (200 x 4 on a rare map, as the page writes it), nothing per regular enemy or Horror, 600 for the boss.
- **Sparkles**: besides the chests, a random number of sparkling points spawns on each map.
- **Sunstruck Alabaster awards, once each**: at steps from 1,200 to 52,500 collected. They hold Chronos Stones, High Class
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

Source: the three minimaps (1000 x 563 and 1920 x 1080) on the wiki page above, read 2026-12-23 with a pixel grid laid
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

Each street part is given as the x it is drawn from and to. The party stops a little before the drawn
end. The rows are drawn at y 0.382, 0.499, 0.618 (map 1). An end hidden under an icon is estimated.

A row with two parts has a gap: the way across is over another row.

### Map 1, Sanzu River

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, top row | (0.363, 0.382) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row (the arrival, on most maps) | (0.626, 0.618) | not a stop |
| Gold chest | chest, top row | (0.582, 0.382) | yes, unchecked |
| Gold chest | chest, bottom row | (0.404, 0.618) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.415, 0.382) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, middle row | (0.624, 0.499) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, bottom row | (0.547, 0.618) | no: read off the area map each run |
| Star, facing left | Horror, middle row | (0.381, 0.499) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.342 to 0.597 |
| 0.499 | 0.388 to 0.453; 0.536 to 0.639 |
| 0.618 | 0.420 to 0.657 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.395, 0.555 |
| 0.499 and 0.618 | 0.427, 0.603 |

### Map 2, Hell of Spike Mounds

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, top row | (0.383, 0.382) | yes, unchecked |
| Box, double arrow | arrival, bottom row | (0.623, 0.618) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row | (0.620, 0.618) | not a stop |
| Gold chest | chest, top row | (0.467, 0.382) | yes, unchecked |
| Gold chest | chest, top row | (0.615, 0.382) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, top row | (0.409, 0.382) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, bottom row | (0.388, 0.618) | no: read off the area map each run |
| Star, facing right | Horror, middle row | (0.467, 0.499) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.361 to 0.479; 0.559 to 0.612 |
| 0.499 | 0.384 to 0.627 |
| 0.618 | 0.384 to 0.639 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.447, 0.591 |
| 0.499 and 0.618 | 0.415, 0.559 |

### Map 3, Hell of Blood Ponds (the picture is titled Pratāpana, its rare name)

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Box, double arrow | way on to the next map, middle row | (0.385, 0.499) | yes, unchecked |
| Box, double arrow | arrival, bottom row | (0.605, 0.618) | yes, unchecked |
| Party marker | where the party stood in the picture, bottom row | (0.605, 0.618) | not a stop |
| Gold chest | chest, top row | (0.449, 0.382) | yes, unchecked |
| Gold chest | chest, bottom row | (0.399, 0.618) | yes, unchecked |
| Sack with "!" | most likely a sparkling point, middle row | (0.415, 0.499) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, middle row | (0.585, 0.499) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, bottom row | (0.468, 0.618) | no: read off the area map each run |
| Sack with "!" | most likely a sparkling point, bottom row | (0.575, 0.618) | no: read off the area map each run |
| Star, facing left | Horror, top row | (0.476, 0.382) | yes, unchecked |

The top row's west end is stored at its stairs (0.481): the end was read at 0.488, within the reading error.

| Street row (y) | Parts (x from to) |
|---|---|
| 0.382 | 0.481 to 0.600 |
| 0.499 | 0.364 to 0.592 |
| 0.618 | 0.411 to 0.636 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.382 and 0.499 | 0.481, 0.577 |
| 0.499 and 0.618 | 0.433, 0.544 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

- Whether the sacks are all of the sparkling points, and how many are there in one run.
- Whether map 3 looks the same on a normal (not rare) map.
