# Dogma Tower

Everything known about Dogma Tower: what the wiki says, what the project saw on the phone, and the icons on its area maps. Read it before changing `macros/dungeon/dogma-tower.yaml`.

## From the wiki

Source: anothereden.wiki, page "Dogma Tower (Another Dungeon)" (saved 2026-11-20, revision
319644). Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Hard 60, Very Hard 65 |
| Required character | none listed on the wiki (the game asks for one: see [How it is entered](#how-it-is-entered)) |
| Story character | Nopaew (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |
| 3rd reward | light + shadow icons (see [the list](../another-dungeon-list.md)) |

Bonus characters (also their Another Style / Extra Style): Ilulu, Radica, Nopaew 1.5x; Toova,
Parisa, Breeno, Benedict, Cyrus 1.2x.

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Dogma Tower - Basement Entrance | - | 2 | - |
| 2 | Dogma Tower - Gloomy Corridor | Dogma Tower - Secluded Corridor | 1 | - |
| 3 | Dogma Tower - Desolate Space | Dogma Tower - Remote Space | 3 | - |
| 4 | Dogma Tower - Basement Mausoleum (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3.

### Every item spot

All Dark Residue.

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | Dark Residue x150 (25%), x200 (50%), x250 (25%) | Dark Residue x300 (25%), x400 (50%), x500 (25%) |
| 1 | Chest 2 | - | Dark Residue x150 (25%), x200 (50%), x250 (25%) | Dark Residue x300 (25%), x400 (50%), x500 (25%) |
| 2 | Chest 3 | - | Dark Residue x150 (25%), x200 (50%), x250 (25%) | Dark Residue x300 (25%), x400 (50%), x500 (25%) |
| 3 | Chest 4 | - | Dark Residue x150 (25%), x200 (50%), x250 (25%) | Dark Residue x300 (25%), x400 (50%), x500 (25%) |
| 3 | Chest 5 | - | Dark Residue x150 (25%), x200 (50%), x250 (25%) | Dark Residue x300 (25%), x400 (50%), x500 (25%) |
| 3 | Chest 6 | - | Dark Residue x150 (25%), x200 (50%), x250 (25%) | Dark Residue x300 (25%), x400 (50%), x500 (25%) |
| 2 rare | Chest 3 | - | Dark Residue x400 (60%), x500 (40%) | Dark Residue x800 (60%), x1000 (40%) |
| 3 rare | Chest 4 | - | Dark Residue x400 (60%), x500 (40%) | Dark Residue x800 (60%), x1000 (40%) |
| 3 rare | Chest 5 | - | Dark Residue x400 (60%), x500 (40%) | Dark Residue x800 (60%), x1000 (40%) |
| 3 rare | Chest 6 | - | Dark Residue x400 (60%), x500 (40%) | Dark Residue x800 (60%), x1000 (40%) |
| 4 | Chest 7 (Basement Mausoleum) | - | Dark Residue x400 / x500 (50% each) | Dark Residue x800 / x1000 (50% each) |

### Fights

Every enemy, the boss included, drops Dark Residue.

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Dogadillo | Mob | - | 60 | 65 | - | - | - | - | - | Dark Residue |
| Mammy | Mob | - | 60 | 65 | fire | blunt | - | - | - | Dark Residue |
| Poison Snake | Mob | - | 60 | 65 | - | - | - | - | - | Dark Residue |
| Mad Roller | Rare Horror | - | 70 | 75 | slash, pierce, blunt | - | - | - | - | Dark Residue |
| Ancient Sentry | Boss | - | ?? | ?? | fire | blunt | - | - | - | Dark Residue |

### Special rules

None listed on the page beyond what the other sections say.

### Completion rewards

- No class change tomes listed.
- Badges: main stats by reward line SPD/LCK, PWR/END, INT/SPR. Hard main 3-5 / 6-10 / 8-15,
  sub 0-2 / 0-5 / 0-7; Very Hard main 8-15 / 11-20 / 13-25, sub 0-7 / 0-10 / 0-12.
- EXP scrolls: High Class Scroll (500,000 EXP), Medium Class Scroll (50,000 EXP).

### Open questions

- What the page leaves open: nothing is named beyond the other sections.

## Found on the phone

Macro: `macros/dungeon/dogma-tower.yaml` (its `dungeon:` block).
Last phone check: 2026-12-14. What the project found on the phone; read it before you change this macro.

### How it is entered

- **Reach**: the Present tab of the Another Dungeon map, the "Dogma Tower" label.
- **Party**: the game's "please include: Poporo" box: Poporo must be in the party (the wiki
  doesn't list it). Kept as `requires: [Poporo]`.

### Route per map

The data lives in the macro's `dungeon:` block. Area-map icons (the user's screenshots, 2026-12-14): [Icons on the area maps](#icons-on-the-area-maps); they match the stored layouts.

| Map | Spot | Phone x, y | Seen | Note |
|---|---|---|---|---|
| 1 | stairs, bottom to middle | (0.382, -) to (0.395, -) | - | - |
| 1 | stairs, middle to top-left | (0.353, -) to (0.360, -) | - | - |
| 2 | arrival | (0.643, -) | - | - |
| 2 | stairs up, middle row | (0.370, -) to (0.385, -) | - | - |
| 2 | stairs, bottom to middle | (0.428, -) to (0.434, -) | - | - |
| 2 | stairs down | (0.597, -) | - | - |
| 2 | chest | (0.372, -) | - | - |
| 3 | arrival | (0.436, -) | - | the bottom street is split in two |

- **Layouts**: map 1 measured on the phone; maps 2 and 3 from the wiki minimaps (1000x507),
  lined up on the phone. Offsets against the wiki: map 1 -0.005, map 2 -0.042, map 3 -0.029.
  - Maps: 1 Basement Entrance, 2 Gloomy / Secluded Corridor, 3 Desolate / Remote Space. The measured
    spots are in the table above.
  - Map 4 (Basement Mausoleum, boss): no minimap; one chest; the run sweeps it.
- **Walking**: the hold-time table `walk.yaml` was measured on map 1 (250 ms → 0.0076,
  1 s → 0.0244, 4 s → 0.097 of the screen width, then ~0.026/s).
- A run takes about 10-17 minutes.
- **End of a run**: an "Items Obtained ... Continue to skip? End / Skip" box (the dungeon has
  its own currency, Dark Residue). End finishes; Skip spends another key and ticket.
- **"The enemies have disappeared"**: shows on map 2 after about 5 fights.

### What the macro's checks are based on

The hold-time table `walk.yaml` and the box texts above (each seen on the phone). Other measurements: see [Route per map](#route-per-map).

### Fallbacks left

The boss map (map 4) has no minimap or stored steps, so every run sweeps it and says so in the log and the run outcome.

### Open questions

- Nothing open here. What is left to check: [Icons on the area maps](#icons-on-the-area-maps).

### History

Newest first. No separate run notes yet (a run takes about 10-17 minutes).

## Icons on the area maps

Source: three area-map screenshots (1000 x 507) of Dogma Tower's maps 1 to 3 that the user shared on
2026-12-14. Text only, no images. The boss map (Basement Mausoleum) has no minimap. Data: `macros/dungeon/dogma-tower.yaml`, `dungeon:` block.

### Conversion

Phone y = py / 507 (the three street rows land on 0.367 / 0.499 / 0.635, stored as 0.363 / 0.497 /
0.631). Phone x = 0.889 * px / 1000 + c, with c = 0.049 (map 1), 0.017 (map 2), 0.024 (map 3): the
scale and the offsets were fitted on the stairs' street links the project had already stored,
and they agree on every link to +-0.005. Icon positions were read by eye: +-0.015.

The icon kinds: chest (gold), stairs with a gold eye (the way on to the next map), step-shaped
stairs (the way back up, the arrival), and a grey stairs icon with a down arrow below the map
(an entry marker; it is not on a street and is not a stop).

Chest counts (2, 1, 3) match the wiki's table. No enemies, sparkles, fish or doors are drawn.

Streets (three rows on every map): Rows: top 0.363, middle 0.497, bottom 0.631. Street links (phone x) between rows:

These are the stored links; the pictures give the same x within 0.015 (picture pixels: map 1 345, 525, 597 and 381, 453, 633; map 2 404, 595 and 461, 652; map 3 384, 518, 613 and 422, 651).

### Map 1, Basement Entrance

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest | chest | (0.393, 0.365) | yes |
| Chest | chest | (0.494, 0.363) | yes |
| Stairs with a gold eye | exit, top row's east end | (0.629, 0.39) | yes |
| Arrival | none drawn; bottom street (stored 0.5175, 0.631) | - | yes |
| Grey stairs with a down arrow | entry marker below the map, not a stop | (0.363, 0.797) | no |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.363 | - |
| 0.497 | - |
| 0.631 | - |

| Between rows (y) | Stairs (x) |
|---|---|
| top to middle | 0.356, 0.516, 0.580 |
| middle to bottom | 0.388, 0.451, 0.612 |

### Map 2, Gloomy Corridor

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest | chest | (0.369, 0.629) | yes |
| Stairs with a gold eye | exit, top row | (0.428, 0.40) | yes |
| Step icon | arrival, middle row east | (0.648, 0.465) | yes |
| Grey stairs with a down arrow | entry marker, not a stop | (0.245, 0.793) | no |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.363 | - |
| 0.497 | - |
| 0.631 | - |

| Between rows (y) | Stairs (x) |
|---|---|
| top to middle | 0.378, 0.541 |
| middle to bottom | 0.431, 0.597 |

### Map 3, Desolate Space

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest | chest | (0.634, 0.361) | yes |
| Chest | chest | (0.477, 0.631) | yes |
| Chest | chest | (0.559, 0.631) | yes |
| Stairs with a gold eye | exit, middle row east | (0.653, 0.533) | yes |
| Step icon | arrival, middle row west | (0.434, 0.462) | yes |
| Grey stairs with a down arrow | entry marker, not a stop | (0.634, 0.793) | no |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.363 | - |
| 0.497 | - |
| 0.631 | - |

| Between rows (y) | Stairs (x) |
|---|---|
| top to middle | 0.366, 0.485, 0.570 |
| middle to bottom | 0.400, 0.600 |

### Against the stored data

Every chest, exit, arrival and link of the three maps matches the stored values within 0.015
(map 1's second chest reads 0.494 against 0.484 stored). Nothing needed changing. Street ends
that differ by up to 0.025 (map 1's bottom row west end, map 2's bottom row west end) are where
the picture's chest icons or the party hide the street; the phone measurements win there.

### Open questions

- Nothing open beyond the sections above.
