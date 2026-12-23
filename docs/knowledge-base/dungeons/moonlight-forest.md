# Moonlight Forest

Everything known about Moonlight Forest: what the wiki says, what the project saw on the phone, and the icons on its area maps. Read it before changing `macros/dungeon/moonlight-forest.yaml`.

## From the wiki

Source: anothereden.wiki, page "Moonlight Forest (Another Dungeon)" (saved 2026-11-20, revision
319627). Facts only; no game art.

### Overview

| Fact | Value |
|---|---|
| Era tab | Present |
| Recommended level | Hard 21, Very Hard 58 |
| Required character | - |
| Story character | - |
| Entry cost | - |
| Cat Express Ticket | yes (Skip) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+ shadow points. Very Hard: 24+ / 60+ / 120+ |
| Light/Shadow | shadow |

### Maps

| # | Regular name | Rare name | Chests | Notes |
|---|---|---|---|---|
| 1 | Moonlight Forest Entrance | - | 2 | - |
| 2 | Moonlight Forest Beast Road | Moonlight Forest Thorn Road | 1 | - |
| 3 | Moonlight Forest Natural Path | Moonlight Forest Mysterious Path | 3 | - |
| 4 | Moonlight Forest Center (boss) | - | 1 | - |

The wiki has minimaps for maps 1 to 3 (1200x675 screenshots of the area map); map 4 has none.
Minimap 1 also shows a large chest by the way out.

### Every item spot

Most regular chests: three of a material (~59-60%), one of a second material (31-40%), and on
some a Murmur Script x1-3 (10%). Rare maps swap in Prayer Scripts.

| Map | Spot | Where | Hard | Very Hard |
|---|---|---|---|---|
| 1 | Chest 1 | - | Oregano x3 / Oregano Seed / Murmur Script | Marjoram x3 / Marjoram Seed / Murmur Script |
| 1 | Chest 2 | - | Blue Wild Beast Skin x3 / Walnut Branch / Murmur Script | Beast Tail Skin x3 / Maple / Murmur Script |
| 2 | Chest 3 | - | Hardened Giant Skin x3 / Black Lightstone / Murmur Script | Giant Blood x3 / Black Obsidian / Murmur Script |
| 2 rare (Thorn Road) | Chest 3 | - | Prayer Script x1 (75%) or x2 (25%) | Prayer Script x1 (70%) / x2 (25%), Chant Script (5%) |
| 3 | Chest 4 | - | Oregano x3 / Oregano Seed / Murmur Script | Marjoram x3 / Marjoram Seed / Murmur Script |
| 3 | Chest 5 | - | Blue Wild Beast Skin x3 / Walnut Branch | Beast Tail Skin x3 / Maple |
| 3 | Chest 6 | - | Hardened Giant Skin x3 / Black Lightstone | Giant Blood x3 / Black Obsidian |
| 3 rare (Mysterious Path) | Chest 4 | - | Prayer Script x1-2 | Prayer Script x1-2, Chant Script (5%) |
| 3 rare | Chest 5 | - | Black Lightstone x3 / Black Skin | Black Obsidian x2 / Dark Skin x2 |
| 3 rare | Chest 6 | - | Oregano Seed x3 / Wooden Club | Marjoram Seed x2 / Wooden Hammer x2 |
| 4 | Chest 7 | - | Murmur Script x1 (50%) / x2 (25%), Prayer Script (25%) | the same, plus Chant Script (0.5%) |

### Fights

| Enemy | Type | Map | Hard lv | Very Hard lv | Weak | Resist | Absorb | HP | Speed | Drops |
|---|---|---|---|---|---|---|---|---|---|---|
| Plum Goblin | Mob | - | 20-21 | 57-58 | slash, fire | wind | - | - | - | Hard: Oregano, Oregano Fruit, Oregano Seed. Very Hard: Marjoram, Marjoram Seed, Marjoram Roots |
| Abbetos | Mob | - | 20-21 | 58 | - | - | - | - | - | Hard: Hardened Giant Skin, Wooden Club, Black Lightstone. Very Hard: Giant Blood, Black Obsidian, Wooden Hammer |
| Elite Goblin | Mob | - | 20-21 | 58 | - | - | - | - | - | Hard: Blue Wild Beast Skin, Walnut Branch, Black Skin. Very Hard: Beast Tail Skin, Maple, Dark Skin |
| Forest Guardian | Horror | - | 31 | 68 | - | - | - | - | - | Hard: Forest's Secret. Very Hard: Golden Fruit |
| Beast Vares | Boss | - | ?? | ?? | fire | wind (Very Hard also earth) | - | - | - | nothing |

### Special rules

None listed on the page beyond what the other sections say.

### Completion rewards

Class change tomes (Hard and Very Hard): Yaobikuni, Raven Tengu, Wenefica, Golden Flower Cat,
Utsutahime, Shadow Lord, Murasame, Lapin, Sun Goddess, Titan, plus the 4★ job tomes listed in
[the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). Very Hard adds Treatises, Codices and Opuses (Opuses on the page include
Fantasist, Nightmare, Yin-Yang Cat, Daikokuten, Voleur, Ame-no-Uzume, Bête Théâtrale, Felis Lord,
Briar Rose, Enforcer, Muse, Takuhatachiji).

### Open questions

- What the page leaves open: nothing is named beyond the other sections.

## Found on the phone

Macro: `macros/dungeon/moonlight-forest.yaml` (its `dungeon:` block).
Last phone check: 2026-12-14. What the project found on the phone; read it before you change this macro.

### How it is entered

- **Reach**: the Present tab shows its label straight away (no sub-map), on one line. Hard = 1
  green key, Very Hard = 1 red key. No "please include" box (seen 2026-11-20). The user runs it
  with party 1.

### Route per map

The data lives in the macro's `dungeon:` block. Every icon of the three wiki minimaps in phone coordinates: [Icons on the area maps](#icons-on-the-area-maps).

| Map | Spot | Phone x, y | Seen | Note |
|---|---|---|---|---|
| 1 | chest 1 | (0.488, -) | 2026-11-20 | at the left part's right end (opened with the party at 0.488), reached by the stairs up from the bottom street at 0.467 |
| 3 | stairs down to the bottom-left street | (0.436, -), (0.430, -), (0.427, -) | 2026-11-20 | taken at these x |
| 3 | top-right stairs | (0.558, -), (0.567, -) | 2026-11-20 | taken at these x |
| 3 | door sign (the way on) | (0.357, -) | 2026-11-20 | the bottom-left street runs on to 0.335; at 0.374 the sign was out of sight and the run stalled |

- **Stairs** take a quick flick; a slow hold up only turns the party around.
- **Wiki minimaps** are 1200x675 (16:9) shots of the area map: x = (1.6 x_wiki + 240) / 2400,
  y = 1.6 y_wiki / 1080. Checked 2026-11-20: map 1's arrival marker at 0.609 (wiki 0.610) and its
  Horror icon matched to the pixel. On the wiki pictures the blue box is where the party arrives
  and the red box the way on; the blue star icons are Horrors (Forest Guardian, fought only when
  met). Map 1's big open chest by the arrival is scenery.
- **The way on**: map 1 a door sign over the ground arrow at the top-left street's left end;
  maps 2 and 3 a ground arrow.
- Map 1 (Entrance): the middle street is two parts (the right one starts at 0.525, a wall,
  seen 2026-11-20).
- Map 3 is Natural / Mysterious Path.
- Map 4 (Center, boss; no wiki minimap): the chest a short walk left of the arrival, then on
  left past the glowing pond to "A major trial awaits you beyond this point. Proceed?".

### What the macro's checks are based on

The minimap conversion and stair x values above, each measured on the phone on 2026-11-20.

### Fallbacks left

None planned. A run that leaves its stored path says so in the log and the run outcome.

### Open questions

- Nothing open here. What is left to check: [Icons on the area maps](#icons-on-the-area-maps).

### History

Newest first.

- 2026-12-22: the walk to map 1's chest at (0.407, 0.609) ran into it, and its "Obtained" banner came
  after the macro's read: counted as missed although open (6/7 reported, 7/7 got). The walk now waits
  for the banner and counts the chest.
- 2026-11-20: Hard 7/7 chests in 7m09s, Very Hard 7/7 in 7m06s and, with every fix, 6m28s.

## Icons on the area maps

Source: three area-map screenshots (1200 x 675) of Moonlight Forest's maps 1 to 3 (Entrance, Beast
Road, Natural Path) that the user shared on 2026-12-14. Text only, no images. The boss map (Center)
has no minimap. Data: `macros/dungeon/moonlight-forest.yaml`,
`dungeon:` block.

### Conversion

Phone x = (1.6 px + 240) / 2400, phone y = 1.6 py / 1080 (the formula in
[moonlight-forest.md](moonlight-forest.md); the three street rows land on 0.39 / 0.50 / 0.61,
stored as 0.391 / 0.499 / 0.609). Icon positions were read by eye: +-0.015. Every icon below agrees
with the stored layout to that margin, so no macro data changed.

The icon kinds seen: chest (gold), blue box (where the party arrives), red box (the way on: a
white double arrow), blue star with a triangle (a Horror, the Forest Guardian), a red double arrow
(see the open question), a gold teardrop (the party's own marker in the screenshot, not a stop).

Chest counts (2, 1, 3) match the wiki's table. The art behind map 1 shows a big beast; it is
background, not an icon. No sparkles, fish, jars or doors are drawn.

### Map 1, Entrance

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest | middle row, right end of its left part | (0.492, 0.502) | yes |
| Chest | bottom row | (0.397, 0.606) | yes |
| Red box | exit, above the top row's left end | (0.370, 0.356) | yes |
| Blue box | arrival, bottom row's east end | (0.616, 0.607) | yes |
| Blue star | Horror, top row, left end of its right part | (0.515, 0.393) | as a `horrors:` spot |
| Big open chest by the arrival | scenery | - | no |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.391 | - |
| 0.499 | - |
| 0.609 | - |

Stairs: not listed per street here; the stored `links` match the pictures within 0.015.

### Map 2, Beast Road

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest | top row | (0.489, 0.388) | yes |
| Red box | exit, above the top row's left end | (0.340, 0.356) | yes |
| Blue box | arrival, below the bottom row's east end | (0.627, 0.647) | yes |
| Blue star | Horror, middle row, left part | (0.379, 0.499) | as a `horrors:` spot |
| Red double arrow | see Open questions | (0.381, 0.449) | no |
| Gold teardrop | party marker in the screenshot, not a stop | (0.490, 0.609) | no |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.391 | - |
| 0.499 | - |
| 0.609 | - |

Stairs: not listed per street here; the stored `links` match the pictures within 0.015.

### Map 3, Natural Path

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| Chest | top row | (0.380, 0.388) | yes |
| Chest | top row | (0.543, 0.388) | yes |
| Chest | bottom row | (0.585, 0.613) | yes |
| Red box | exit, above the bottom-left street's west end | (0.355, 0.575) | yes |
| Blue box | arrival, right of the middle row's east end | (0.645, 0.536) | yes |
| Horror | none drawn | - | no |
| Gold teardrop | party marker | (0.335, 0.609) | no |

| Street row (y) | Parts (x from to) |
|---|---|
| 0.391 | - |
| 0.499 | - |
| 0.609 | - |

Stairs: not listed per street here; the stored `links` match the pictures within 0.015.

### Against the stored data

- Chests: all six within 0.01 of the stored chest spots.
- Exits and arrivals: the x of every red and blue box is within 0.01 of the stored `exit` and
  `arrival` x; the icons sit a little above or below the street (the boxes are drawn off the street).
- Streets: the row heights and the left and right ends of the street parts read off the wiki match
  the stored `segs` and `links` within 0.015.
- Horrors (2, maps 1 and 2) are not stops in the stored routes. They drop Forest's Secret (Hard)
  and Golden Fruit (Very Hard) (see the wiki facts).

Horror spots stored (2026-12-14): The data's `horrors:` holds map 1 (0.515, 0.391) and map 2 (0.379, 0.499), both on stored streets, walked only with the macro option `hunt_horrors`. Not checked on the phone; a Horror that does not come is reported in the run outcome and skipped.

### Open questions

- The red double arrow on map 2 sits on the stairs between the top and middle rows (stored link at
  0.373, icon at 0.381), right above the Horror. [Industrial Ruins](industrial-ruins.md#icons-on-the-area-maps)
  draws the same arrow beside both its Horrors, so it most likely marks the stretch the Horror walks. Not confirmed.
- Whether the macro should hunt the two Horrors for their drops.
