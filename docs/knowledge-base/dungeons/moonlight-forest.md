# Moonlight Forest

Everything known about Moonlight Forest: what the wiki says, what the project saw on the phone, and the icons on its area maps. Read it before changing `macros/dungeon/moonlight-forest.yaml`.

## From the wiki

Source: anothereden.wiki, page "Moonlight Forest (Another Dungeon)" (saved 2026-11-20, revision
319627). Facts only; no game art.

### Overview

| | |
|---|---|
| Era tab | Present |
| Recommended level | Hard 21, Very Hard 58 |
| Cat Express Ticket (Skip) | yes |
| Light/Shadow | shadow |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+ shadow points. Very Hard: 24+ / 60+ / 120+ |

### Maps

| # | Regular name | Rare name | Chests |
|---|---|---|---|
| 1 | Moonlight Forest Entrance | - | 2 |
| 2 | Moonlight Forest Beast Road | Moonlight Forest Thorn Road | 1 |
| 3 | Moonlight Forest Natural Path | Moonlight Forest Mysterious Path | 3 |
| 4 | Moonlight Forest Center (boss) | - | 1 |

The wiki has minimaps for maps 1 to 3 (1200x675 screenshots of the area map); map 4 has none.
Minimap 1 also shows a large chest by the way out.

### Fights

| Enemy | Type | Hard lv | Very Hard lv | Weak | Resist |
|---|---|---|---|---|---|
| Plum Goblin | Mob | 20-21 | 57-58 | slash, fire | wind |
| Abbetos | Mob | 20-21 | 58 | | |
| Elite Goblin | Mob | 20-21 | 58 | | |
| Forest Guardian | Horror | 31 | 68 | | |
| Beast Vares | Boss | ?? | ?? | fire | wind (Very Hard also earth) |

Horror drops: Forest's Secret (Hard), Golden Fruit (Very Hard). The boss drops nothing.

Mob drops (Hard / Very Hard):
- Plum Goblin: Oregano, Oregano Fruit, Oregano Seed / Marjoram, Marjoram Seed, Marjoram Roots
- Abbetos: Hardened Giant Skin, Wooden Club, Black Lightstone / Giant Blood, Black Obsidian, Wooden Hammer
- Elite Goblin: Blue Wild Beast Skin, Walnut Branch, Black Skin / Beast Tail Skin, Maple, Dark Skin

### Every item spot

Most regular chests: three of a material (~59-60%), one of a second material (31-40%), and on
some a Murmur Script x1-3 (10%). Rare maps swap in Prayer Scripts.

| Map | Chest | Hard | Very Hard |
|---|---|---|---|
| 1 | 1 | Oregano x3 / Oregano Seed / Murmur Script | Marjoram x3 / Marjoram Seed / Murmur Script |
| 1 | 2 | Blue Wild Beast Skin x3 / Walnut Branch / Murmur Script | Beast Tail Skin x3 / Maple / Murmur Script |
| 2 | 3 | Hardened Giant Skin x3 / Black Lightstone / Murmur Script | Giant Blood x3 / Black Obsidian / Murmur Script |
| 2 rare (Thorn Road) | 3 | Prayer Script x1 (75%) or x2 (25%) | Prayer Script x1 (70%) / x2 (25%), Chant Script (5%) |
| 3 | 4 | Oregano x3 / Oregano Seed / Murmur Script | Marjoram x3 / Marjoram Seed / Murmur Script |
| 3 | 5 | Blue Wild Beast Skin x3 / Walnut Branch | Beast Tail Skin x3 / Maple |
| 3 | 6 | Hardened Giant Skin x3 / Black Lightstone | Giant Blood x3 / Black Obsidian |
| 3 rare (Mysterious Path) | 4 | Prayer Script x1-2 | Prayer Script x1-2, Chant Script (5%) |
| 3 rare | 5 | Black Lightstone x3 / Black Skin | Black Obsidian x2 / Dark Skin x2 |
| 3 rare | 6 | Oregano Seed x3 / Wooden Club | Marjoram Seed x2 / Wooden Hammer x2 |
| 4 | 7 | Murmur Script x1 (50%) / x2 (25%), Prayer Script (25%) | the same, plus Chant Script (0.5%) |

### Completion rewards

Class change tomes (Hard and Very Hard): Yaobikuni, Raven Tengu, Wenefica, Golden Flower Cat,
Utsutahime, Shadow Lord, Murasame, Lapin, Sun Goddess, Titan, plus the 4★ job tomes listed in
[the dungeon list](../another-dungeon-list.md#tomes-each-dungeon-drops). Very Hard adds Treatises, Codices and Opuses (Opuses on the page include
Fantasist, Nightmare, Yin-Yang Cat, Daikokuten, Voleur, Ame-no-Uzume, Bête Théâtrale, Felis Lord,
Briar Rose, Enforcer, Muse, Takuhatachiji).

### Special rules

None listed on the page beyond what the other sections say.

### Open questions

What the page leaves open is named in [the learned page](moonlight-forest.md).

## Found on the phone

Macro: `macros/dungeon/moonlight-forest.yaml` (its `dungeon:` block).
Last phone check: 2026-12-14. What the project found on the phone; read it before you change this macro.

### How it is entered

- **Reach**: the Present tab shows its label straight away (no sub-map), on one line. Hard = 1
  green key, Very Hard = 1 red key. No "please include" box (seen 2026-11-20). The user runs it
  with party 1.

### Route per map

The data lives in the macro's `dungeon:` block. Every icon of the three wiki minimaps in phone coordinates: [moonlight-forest-icons.md](moonlight-forest.md).

- **Stairs** take a quick flick; a slow hold up only turns the party around.
- **Wiki minimaps** are 1200x675 (16:9) shots of the area map: x = (1.6 x_wiki + 240) / 2400,
  y = 1.6 y_wiki / 1080. Checked 2026-11-20: map 1's arrival marker at 0.609 (wiki 0.610) and its
  Horror icon matched to the pixel. On the wiki pictures the blue box is where the party arrives
  and the red box the way on; the blue star icons are Horrors (Forest Guardian, fought only when
  met). Map 1's big open chest by the arrival is scenery.
- **The way on**: map 1 a door sign over the ground arrow at the top-left street's left end;
  maps 2 and 3 a ground arrow.
- Map 1 (Entrance): the middle street is two parts (the right one starts at 0.525, a wall,
  seen 2026-11-20). Chest 1 sits at the left part's right end (opened with the party at 0.488),
  reached by the stairs up from the bottom street at 0.467.
- Map 3 (Natural / Mysterious Path), measured 2026-11-20: the stairs down to the bottom-left
  street taken at 0.436, 0.430 and 0.427, the top-right stairs at 0.558 and 0.567. The
  bottom-left street runs on to 0.335 and its door sign (the way on) is at 0.357 (at 0.374 the
  sign was out of sight and the run stalled).
- Map 4 (Center, boss; no wiki minimap): the chest a short walk left of the arrival, then on
  left past the glowing pond to "A major trial awaits you beyond this point. Proceed?".

### What the macro's checks are based on

The minimap conversion and stair x values above, each measured on the phone on 2026-11-20.

### Fallbacks left

None planned. A run that leaves its stored path says so in the log and the run outcome.

### Open questions

Nothing open on this page. Icons and what is left to check: [moonlight-forest-icons.md](moonlight-forest.md).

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

### Icons

The icon kinds seen: chest (gold), blue box (where the party arrives), red box (the way on: a
white double arrow), blue star with a triangle (a Horror, the Forest Guardian), a red double arrow
(see the open question), a gold teardrop (the party's own marker in the screenshot, not a stop).

| Map | Chests (phone x, y) | Exit (red box) | Arrival (blue box) | Horror | Other |
|---|---|---|---|---|---|
| 1 Entrance | (0.492, 0.502) middle row, right end of its left part; (0.397, 0.606) bottom row | (0.370, 0.356), above the top row's left end | (0.616, 0.607), bottom row's east end | (0.515, 0.393), top row, left end of its right part | a big open chest by the arrival is scenery |
| 2 Beast Road | (0.489, 0.388), top row | (0.340, 0.356), above the top row's left end | (0.627, 0.647), below the bottom row's east end | (0.379, 0.499), middle row, left part | red double arrow (0.381, 0.449); party marker (0.490, 0.609) |
| 3 Natural Path | (0.380, 0.388) and (0.543, 0.388), top row; (0.585, 0.613), bottom row | (0.355, 0.575), above the bottom-left street's west end | (0.645, 0.536), right of the middle row's east end | none drawn | party marker (0.335, 0.609) |

Chest counts (2, 1, 3) match the wiki's table. The art behind map 1 shows a big beast; it is
background, not an icon. No sparkles, fish, jars or doors are drawn.

### Against the stored data

- Chests: all six within 0.01 of the stored chest spots.
- Exits and arrivals: the x of every red and blue box is within 0.01 of the stored `exit` and
  `arrival` x; the icons sit a little above or below the street (the boxes are drawn off the street).
- Streets: the row heights and the left and right ends of the street parts read off the wiki match
  the stored `segs` and `links` within 0.015.
- Horrors (2, maps 1 and 2) are not stops in the stored routes. They drop Forest's Secret (Hard)
  and Golden Fruit (Very Hard) (see the wiki facts).

### Open

- The red double arrow on map 2 sits on the stairs between the top and middle rows (stored link at
  0.373, icon at 0.381), right above the Horror. [Industrial Ruins](industrial-ruins.md#icons-on-the-area-maps)
  draws the same arrow beside both its Horrors, so it most likely marks the stretch the Horror walks. Not confirmed.
- Whether the macro should hunt the two Horrors for their drops.

### Horror spots stored (2026-12-14)
The data's `horrors:` holds map 1 (0.515, 0.391) and map 2 (0.379, 0.499), both on stored streets, walked only with the macro option `hunt_horrors`. Not checked on the phone; a Horror that does not come is reported in the run outcome and skipped.
