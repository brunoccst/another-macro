# Edge of Contradiction

What the wiki says about Edge of Contradiction and where everything sits on its area maps. The macro `edge-of-contradiction` was drafted
from it and is not tested yet.

## From the wiki
Source: anothereden.wiki, page "Edge of Contradiction (Another Dungeon)", revision 338924 (last edited
2026-07-11), read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Hard 50, Very Hard 70 |
| Required character | Empel, Klaudia, Ryza (the page shows all three) |
| Story character | Empel (Shadow), Klaudia (Light), Ryza (Light); one of them at random (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |
| 3rd reward | light and shadow icons |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Edge of Contradiction | - | 3 | - |
| 2 | Edge of Contradiction - The Transient Road | ... The Transient Alley | 3 | - |
| 3 | Edge of Contradiction - The Purposeful Road | ... The Purposeful Alley | 3 | - |
| 4 | Edge of Contradiction - The Rejected Lands (boss) | - | 1 | - |

### Every item spot

Every chest holds Blended Wisdom.

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | 100 | 200 |
| 1 | Chest 2 | - | 100 | 200 |
| 1 | Chest 3 | - | 100 | 200 |
| 2 | Chest 4 | - | 100 | 200 |
| 2 | Chest 5 | - | 100 | 200 |
| 2 | Chest 6 | - | 100 | 200 |
| 2 rare | Chest 4 | - | 200 | 600 |
| 2 rare | Chest 5 | - | 200 | 600 |
| 2 rare | Chest 6 | - | 200 | 600 |
| 3 | Chest 7 | - | 100 | 200 |
| 3 | Chest 8 | - | 100 | 200 |
| 3 | Chest 9 | - | 100 | 200 |
| 3 rare | Chest 7 | - | 200 | 600 |
| 3 rare | Chest 8 | - | 200 | 600 |
| 3 rare | Chest 9 | - | 200 | 600 |
| 4 | Chest 10 | - | 200 | 600 |

No sparkles or fishing spots are listed.

### Fights

The page lists no Rare Horror. The boss's level is "??", and Hard gives it no HP or speed.

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Eltz Licht | Mob | - | 50 | 70 | thunder | water, wind, shade, crystal | - | 30,470 / 70,188 | 10 / 14 | Blended Wisdom |
| Eltz Lumina | Mob | - | 50 | 70 | slash, pierce, blunt, crystal | water, wind, thunder, shade | - | 54,410 / 125,335 | 101 / 139 | Blended Wisdom |
| Eltz Lux | Mob | - | 50 | 70 | wind | slash | - | 48,969 / 112,802 | 51 / 70 | Blended Wisdom |
| Ephemeral Monster | Horror | - | 60 | 80 | earth, crystal | fire, water, wind, shade, thunder | - | 469,791 / 960,692 | 12 / 16 | Blended Wisdom |
| Karna Genesis | Boss | - | ?? | ?? | - | - | - | - / 1.372M | - / 144 | Blended Wisdom |

Every enemy drops Blended Wisdom.

### Special rules

- There is only one path through the dungeon.
- From the last room (The Rejected Lands) the party cannot go back.
- **Ephemeral Monster**: taken below 50% HP without dying, and left to attack, it uses "Gather" and calls 3
  mobs. That raises the Blended Wisdom from 180-360 to 720-1440, by difficulty.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). On Very Hard
  each Opus, Codex and Treatise has 0.1% per reward slot: 2.2% for any of 22 Opuses, 1.7% for any of 17
  Codices and 9.5% for any of 95 Treatises.
- **Materials**: Fated Star Fragment on Very Hard; the page lists none for Hard.
- **Badges**: the page's badge table is empty.
- **EXP scrolls**: High Class (500,000), Medium Class (50,000).
- **Awards, once each**: 10 Chronos Stones for clearing it on Hard, 10 for clearing it on Very Hard.

### Open questions

- Which drawn chest is which chest number.
- Which double arrow on maps 2 and 3 is the arrival and which the exit.
- Map 4: no picture.

## Found on the phone

Not checked on the phone yet.

## Icons on the area maps
Source: the three minimaps (1920 x 1080) on the wiki page above, read 2026-12-23 with a pixel grid laid over them. No image is saved. Nothing here is
checked on the phone yet.

### Conversion

Phone x = (px + 240) / 2400, phone y = py / 1080 for the 1920 x 1080 size; smaller pictures are scaled up to
it first (see [Moonlight Forest](moonlight-forest.md#conversion)). Reading error: +-0.005.

Icon kinds:

- **Gold chest**: a chest, drawn by the wiki.
- **Orange star with a triangle**: a Horror and the way it faces.
- **Double arrow** (white, in a box): the game's own walk-through exit icon. The wiki draws no arrival or exit colours here.
- **Gold teardrop**: the party's own marker when the picture was taken. Not a stop.
- **Door in a circle** (faint), and a large chest at the right of map 1: background, not map icons.

Streets and stairs of the maps below:

Each street part is given as the x it is drawn from and to; rows run from top to bottom. The party stops
a little before the drawn end.

### Map 1, Edge of Contradiction

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Horror, facing left | top row | (0.512, 0.389) | yes, unchecked |
| Chest | west end of the middle row | (0.374, 0.498) | yes, unchecked |
| Chest | east end of the middle row | (0.614, 0.498) | yes, unchecked |
| Chest | bottom row | (0.444, 0.610) | yes, unchecked |
| Double arrow | west end of the bottom row | (0.364, 0.586) | yes, unchecked |
| Party marker | middle row, east | (0.592, 0.499) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.39 | 0.421 to 0.561 |
| 0.50 | 0.363 to 0.620 |
| 0.61 | 0.343 to 0.513; 0.567 to 0.657 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.39 and 0.50 | 0.444, 0.540 |
| 0.50 and 0.61 | 0.396, 0.492, 0.588 |

### Map 2, The Transient Road

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Horror, facing right | top row | (0.495, 0.389) | yes, unchecked |
| Chest | west end of the middle row | (0.392, 0.498) | yes, unchecked |
| Chest | middle row | (0.545, 0.498) | yes, unchecked |
| Chest | bottom row, east part | (0.566, 0.610) | yes, unchecked |
| Double arrow | bottom row, west | (0.371, 0.587) | yes, unchecked |
| Double arrow | above the east end of the middle row | (0.641, 0.476) | yes, unchecked |
| Party marker | middle row, east end | (0.630, 0.501) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.39 | 0.446 to 0.584 |
| 0.50 | 0.389 to 0.632 |
| 0.61 | 0.350 to 0.440; 0.493 to 0.632 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.39 and 0.50 | 0.467, 0.562 |
| 0.50 and 0.61 | 0.419, 0.514, 0.610 |

### Map 3, The Purposeful Road

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest | top row | (0.502, 0.389) | yes, unchecked |
| Chest | middle row | (0.481, 0.498) | yes, unchecked |
| Chest | west end of the bottom row | (0.389, 0.608) | yes, unchecked |
| Horror, facing right | bottom row | (0.450, 0.610) | yes, unchecked |
| Double arrow | west end of the middle row | (0.388, 0.477) | yes, unchecked |
| Double arrow | east end of the top row | (0.611, 0.365) | yes, unchecked |
| Party marker | east end of the top row | (0.605, 0.389) | not a stop |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.39 | 0.447 to 0.633 |
| 0.50 | 0.367 to 0.584 |
| 0.61 | 0.376 to 0.537 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.39 and 0.50 | 0.467, 0.564 |
| 0.50 and 0.61 | 0.420, 0.516 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

No open questions.
