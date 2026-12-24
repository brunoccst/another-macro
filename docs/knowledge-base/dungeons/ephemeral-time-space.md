# Ephemeral Time Space

What the wiki says about Ephemeral Time Space (a Sealed Realm dungeon) and where everything sits on its one
area map. The macro `ephemeral-time-space` was drafted
from it and is not tested yet.

## From the wiki
Source: anothereden.wiki, page "Sealed Realm/Ephemeral Time Space (Another Dungeon)", revision 311640, read 2026-12-23. Text under CC BY-SA 4.0. Facts only; no game art.

Second source: Altema, [https://altema.jp/anaden/utakata](https://altema.jp/anaden/utakata), read 2026-12-24 (a stored copy, no revision given): every
enemy on the map is a FEAR symbol (a strong enemy), where the party starts changes on every run, and the boss floor
holds the dungeon's one chest, before the boss. How the boss floor is reached is not said.

### Overview

| Fact | Value |
|---|---|
| Era tab | none (Sealed Realm) |
| Recommended level | Very Hard 75 (no other difficulty listed) |
| Required character | none listed |
| Story character | none listed; the 3rd reward shows both light and shadow (Light/Shadow points) |
| Entry cost | - |
| Cat Express Ticket | no (Skip) |
| Completion reward slots | 1st 24+, 2nd 60+, 3rd 120+ points |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Ephemeral Time Space | - | 0 | the pages name no map; the enemies are on it |
| 2 | Time Layer Distortion (boss) | - | 1 | the boss floor, not pictured |

The page has one minimap and no map names. It says the dungeon is meant for earning Git: 20,000 for each
mob, 100,000 for a Horror and 100,000 for the boss (Very Hard).

### Every item spot

A Very Hard treasure chest holds a Gold Lump x3, x4 or x5 (rates not given). How many chests there are
is not said on the wiki, and the minimap draws none; Altema counts one, on the boss floor.

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Iron Giant | Mob | - | - | 75 | - | - | - | - | - | - |
| Phantom Dust | Mob | - | - | 75 | - | - | - | - | - | - |
| Chimedes | Mob | - | - | 75 | - | - | - | - | - | - |
| Time Layer Crystal | Horror | - | - | 75 | - | - | - | - | - | - |
| Time Layer Distortion | Boss | - | - | ?? | - | - | - | - | - | - |

No HP, speed or weakness is listed.

### Special rules

None listed beyond the Git rewards above.

### Completion rewards

- **Tomes**: see [the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). Each Opus, Codex
  and Treatise has 0.1% per reward slot.
- **Materials**: Gold Lump, Fated Star Fragment.
- **Badges**: the page's stat table is empty.
- **Award, once**: 10 Chronos Stones for clearing it on Very Hard.

### Open questions

- How the boss floor is reached (the boss floor is not pictured).

## Found on the phone

Last phone check: 2026-12-24.

### How it is entered

- 2026-12-24: under the door map's Sealed Realm icon the tile only shows on Very Hard (red x1).

### Route per map

| Map | Spot | Phone x, y | Seen | Note |
|---|---|---|---|---|
| - | - | - | - | not walked yet |

### What the macro's checks are based on

Nothing checked yet.

### Fallbacks left

Nothing checked yet.

### Open questions

Nothing checked yet.

### History

Nothing checked yet.

## Icons on the area maps
Source: the one minimap (2560 x 1440) on the wiki page above, read 2026-12-23 with a grid laid over it.
No image is saved. Nothing here is checked on the phone yet.

### Conversion

The picture is a full screenshot: phone x = (picture x * 0.75 + 240) / 2400, phone y = picture y / 1440.
Reading error: +-0.008. This map is taller and wider than usual: six street rows from y 0.243 to 0.757.

### Map 1, the only minimap

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Double arrow | exit (our reading: the start changes every run, so this fixed door is the way to the boss floor) | (0.283, 0.451) | yes, unchecked |
| Red star | Horror, top row | (0.385, 0.243) | yes, unchecked |
| Red star | Horror, bottom row | (0.397, 0.756) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.243 | (0.525, 0.243) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.346 | (0.460, 0.345) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.346 | (0.555, 0.345) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.449 | (0.428, 0.449) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.449 | (0.572, 0.449) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.551 | (0.365, 0.550) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.551 | (0.477, 0.550) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.654 | (0.444, 0.654) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.654 | (0.540, 0.654) | yes, unchecked |
| Blue star | Horror or enemy, on row 0.757 | (0.588, 0.756) | yes, unchecked |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.243 | 0.396 to 0.642 |
| 0.346 | 0.342 to 0.680 |
| 0.449 | 0.300 to 0.706 |
| 0.551 | 0.372 to 0.658 |
| 0.654 | 0.311 to 0.665 |
| 0.757 | 0.375 to 0.450; 0.496 to 0.690 |

| Between rows (y) | Stairs (x) |
|---|---|
| 0.243 and 0.346 | 0.412, 0.492, 0.604 |
| 0.346 and 0.449 | 0.380, 0.524, 0.636 |
| 0.449 and 0.551 | 0.460, 0.604 |
| 0.551 and 0.654 | 0.380, 0.572 |
| 0.654 and 0.757 | 0.412, 0.524, 0.619 |

### Against the stored data

The macro's data was generated from this section; no run has checked it.

### Open questions

No open questions.
