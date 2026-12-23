# Dogma Tower

Everything known about Dogma Tower: what the wiki says, what the project saw on the phone, and the icons on its area maps. Read it before changing `macros/dungeon/dogma-tower.yaml`.

## From the wiki

Source: anothereden.wiki, page "Dogma Tower (Another Dungeon)" (saved 2026-11-20, revision
319644). Facts only; no game art.

### Overview

| | |
|---|---|
| Era tab | Present |
| Required character | none listed on the wiki (the game asks for one: see the mapping notes) |
| Story character (Light/Shadow points) | Nopaew |
| Recommended level | Hard 60, Very Hard 65 |
| Cat Express Ticket (Skip) | yes |
| 3rd reward | light + shadow icons (see [the list](../another-dungeon-list.md)) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |

Bonus characters (also their Another Style / Extra Style): Ilulu, Radica, Nopaew 1.5x; Toova,
Parisa, Breeno, Benedict, Cyrus 1.2x.

### Maps

| # | Regular name | Rare name | Chests |
|---|---|---|---|
| 1 | Dogma Tower - Basement Entrance | - | 2 |
| 2 | Dogma Tower - Gloomy Corridor | Dogma Tower - Secluded Corridor | 1 |
| 3 | Dogma Tower - Desolate Space | Dogma Tower - Remote Space | 3 |
| 4 | Dogma Tower - Basement Mausoleum (boss) | - | 1 |

The wiki has minimaps for maps 1 to 3.

### Fights

Every enemy, the boss included, drops Dark Residue.

| Enemy | Type | Hard lv | Very Hard lv | Weak | Resist |
|---|---|---|---|---|---|
| Dogadillo | Mob | 60 | 65 | | |
| Mammy | Mob | 60 | 65 | fire | blunt |
| Poison Snake | Mob | 60 | 65 | | |
| Mad Roller | Rare Horror | 70 | 75 | slash, pierce, blunt | |
| Ancient Sentry | Boss | ?? | ?? | fire | blunt |

### Every item spot

All Dark Residue.

| Chests | Hard | Very Hard |
|---|---|---|
| 1-6, regular maps | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 3-6, rare maps | x400 (60%), x500 (40%) | x800 (60%), x1000 (40%) |
| 7 (Basement Mausoleum) | x400 / x500 (50% each) | x800 / x1000 (50% each) |

### Completion rewards

- No class change tomes listed.
- Badges: main stats by reward line SPD/LCK, PWR/END, INT/SPR. Hard main 3-5 / 6-10 / 8-15,
  sub 0-2 / 0-5 / 0-7; Very Hard main 8-15 / 11-20 / 13-25, sub 0-7 / 0-10 / 0-12.
- EXP scrolls: High Class Scroll (500,000 EXP), Medium Class Scroll (50,000 EXP).

### Special rules

None listed on the page beyond what the other sections say.

### Open questions

What the page leaves open is named in [the learned page](dogma-tower.md).

## Found on the phone

Macro: `macros/dungeon/dogma-tower.yaml` (its `dungeon:` block).
Last phone check: 2026-12-14. What the project found on the phone; read it before you change this macro.

### How it is entered

- **Reach**: the Present tab of the Another Dungeon map, the "Dogma Tower" label.
- **Party**: the game's "please include: Poporo" box: Poporo must be in the party (the wiki
  doesn't list it). Kept as `requires: [Poporo]`.

### Route per map

The data lives in the macro's `dungeon:` block. Area-map icons (the user's screenshots, 2026-12-14): [dogma-tower-icons.md](dogma-tower.md); they match the stored layouts.

- **Layouts**: map 1 measured on the phone; maps 2 and 3 from the wiki minimaps (1000x507),
  lined up on the phone. Offsets against the wiki: map 1 -0.005, map 2 -0.042, map 3 -0.029.
  - Map 1 (Basement Entrance): stairs bottom→middle taken at x 0.382-0.395, middle→top-left at
    0.353-0.360.
  - Map 2 (Gloomy / Secluded Corridor): arrival measured at 0.643; middle-row stairs up taken
    at 0.370-0.385, bottom→middle at 0.428-0.434, down at 0.597; the chest at 0.372.
  - Map 3 (Desolate / Remote Space): arrival measured at 0.436; the bottom street is split in two.
  - Map 4 (Basement Mausoleum, boss): no minimap; one chest; the run sweeps it.
- **Walking**: the hold-time table `walk.yaml` was measured on map 1 (250 ms → 0.0076,
  1 s → 0.0244, 4 s → 0.097 of the screen width, then ~0.026/s).
- A run takes about 10-17 minutes.
- **End of a run**: an "Items Obtained ... Continue to skip? End / Skip" box (the dungeon has
  its own currency, Dark Residue). End finishes; Skip spends another key and ticket.
- **"The enemies have disappeared"**: shows on map 2 after about 5 fights.

### What the macro's checks are based on

The hold-time table `walk.yaml` and the box texts above (each seen on the phone). Other measurements: see Route per map.

### Fallbacks left

The boss map (map 4) has no minimap or stored steps, so every run sweeps it and says so in the log and the run outcome.

### Open questions

Nothing open on this page. Icons and what is left to check: [dogma-tower-icons.md](dogma-tower.md).

### History

Newest first. No separate run notes yet (a run takes about 10-17 minutes).

## Icons on the area maps

Source: three area-map screenshots (1000 x 507) of Dogma Tower's maps 1 to 3 that the user shared on
2026-12-14. Text only, no images. The boss map (Basement Mausoleum) has no minimap. Mapping notes:
[dogma-tower.md](dogma-tower.md). Data: `macros/dungeon/dogma-tower.yaml`, `dungeon:` block.

### Conversion

Phone y = py / 507 (the three street rows land on 0.367 / 0.499 / 0.635, stored as 0.363 / 0.497 /
0.631). Phone x = 0.889 * px / 1000 + c, with c = 0.049 (map 1), 0.017 (map 2), 0.024 (map 3): the
scale and the offsets were fitted on the stairs' street links the project had already stored,
and they agree on every link to +-0.005. Icon positions were read by eye: +-0.015.

### Icons

The icon kinds: chest (gold), stairs with a gold eye (the way on to the next map), step-shaped
stairs (the way back up, the arrival), and a grey stairs icon with a down arrow below the map
(an entry marker; it is not on a street and is not a stop).

| Map | Chests (phone x, y) | Exit (eye) | Arrival | Entry marker |
|---|---|---|---|---|
| 1 Basement Entrance | (0.393, 0.365), (0.494, 0.363) | (0.629, 0.39), top row's east end | none drawn; bottom street (stored 0.5175, 0.631) | (0.363, 0.797) |
| 2 Gloomy Corridor | (0.369, 0.629), bottom street | (0.428, 0.40), top row | step icon (0.648, 0.465), middle row east | (0.245, 0.793) |
| 3 Desolate Space | (0.634, 0.361), (0.477, 0.631), (0.559, 0.631) | (0.653, 0.533), middle row east | step icon (0.434, 0.462), middle row west | (0.634, 0.793) |

Chest counts (2, 1, 3) match the wiki's table. No enemies, sparkles, fish or doors are drawn.

### Streets (three rows on every map)

Rows: top 0.363, middle 0.497, bottom 0.631. Street links (phone x) between rows:

| Map | Top to middle | Middle to bottom |
|---|---|---|
| 1 | 0.356, 0.516, 0.580 | 0.388, 0.451, 0.612 |
| 2 | 0.378, 0.541 | 0.431, 0.597 |
| 3 | 0.366, 0.485, 0.570 | 0.400, 0.600 |

These are the stored links; the pictures give the same x within 0.015 (picture pixels: map 1 345, 525, 597 and 381, 453, 633; map 2 404, 595 and 461, 652; map 3 384, 518, 613 and 422, 651).

### Against the stored data

Every chest, exit, arrival and link of the three maps matches the stored values within 0.015
(map 1's second chest reads 0.494 against 0.484 stored). Nothing needed changing. Street ends
that differ by up to 0.025 (map 1's bottom row west end, map 2's bottom row west end) are where
the picture's chest icons or the party hide the street; the phone measurements win there.

### Open questions

What is left open is named in the sections above and in the [mapping notes](dogma-tower.md).
