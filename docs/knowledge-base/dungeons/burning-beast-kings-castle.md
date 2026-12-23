# Burning Beast King's Castle

Everything known about Burning Beast King's Castle: what the wiki says, what the project saw on the phone, and the icons on its area maps. Read it before changing `macros/dungeon/burning-beast-kings-castle.yaml`.

## From the wiki

Source: anothereden.wiki, page "Burning Beast King's Castle (Another Dungeon)" (saved
2026-11-20, revision 319646). Facts only; no game art.

### Overview

| | |
|---|---|
| Era tab | Present |
| Required character | Deirdre |
| Story character (Light/Shadow points) | Deirdre |
| Recommended level | Hard 65, Very Hard 70 |
| Cat Express Ticket (Skip) | yes |
| 3rd reward | light + shadow icons (see [the list](../another-dungeon-list.md)) |
| Completion reward slots | Hard: 1st 0+, 2nd 24+, 3rd 96+. Very Hard: 24+ / 60+ / 120+ |

Bonus characters: Radias 1.5x; Deirdre, Anabel, Lokido, Guildna, Altena, Bria 1.1x.

### Maps

| # | Regular name | Rare name | Chests |
|---|---|---|---|
| 1 | Beast King's Castle Front Guard Tower | - | 2 |
| 2 | Beast King's Castle Watchtower | Beast King's Castle Watchtower Parapets | 1 |
| 3 | Beast King's Castle King's Tower | Beast King's Castle King's Tower Storage | 3 |
| 4 | Beast King's Castle Throne Room | - | 1 |

The wiki has minimaps for maps 1 to 3.

### Fights

Every enemy drops Ethereal Dewdrop (the boss drops nothing).

| Enemy | Type | Hard lv | Very Hard lv | Weak | Resist |
|---|---|---|---|---|---|
| Tempered Raider | Mob | 60 | 70 | earth | fire, water |
| Tempered Hound | Mob | 60 | 70 | fire, earth | slash |
| Tempered Patroller | Mob | 60 | 70 | wind, pierce | earth |
| Tempered Soldier | Mob | 60 | 70 | slash, fire | blunt, water, wind |
| Tempered Vanguard | Rare Horror | 75 | 80 | fire, earth, slash | blunt, pierce (Hard also water) |
| Concealed Prayer | Boss | ?? | ?? | | |

### Every item spot

All Ethereal Dewdrop.

| Chests | Hard | Very Hard |
|---|---|---|
| 1-6, regular maps | x150 (25%), x200 (50%), x250 (25%) | x300 (25%), x400 (50%), x500 (25%) |
| 3-6, rare maps | x400 (60%), x500 (40%) | x800 (60%), x1000 (40%) |
| 7 (Throne Room) | x400 / x500 (50% each) | x800 / x1000 (50% each) |

### Completion rewards

- Class change tomes (Hard and Very Hard, Very Hard rates much lower): Areth's Diamond Tome,
  Griffin Lance Tome.
- Badges: Broken Club (Hard), Unbending Rod (Very Hard). Main stats by reward line: INT/SPR,
  SPD/LCK, PWR/END. Hard main 8-15 / 11-20 / 13-25, sub 0-7 / 0-10 / 0-12; Very Hard main
  11-20 / 13-25 / 16-30, sub 0-10 / 0-12 / 0-15.
- EXP scrolls: High Class Scroll (500,000 EXP), Medium Class Scroll (50,000 EXP).

### Special rules

None listed on the page beyond what the other sections say.

### Open questions

What the page leaves open is named in [the learned page](burning-beast-kings-castle.md).

## Found on the phone

Macro: `macros/dungeon/burning-beast-kings-castle.yaml` (its `dungeon:` block).
Last phone check: 2026-12-14. What the project found on the phone; read it before you change this macro.

### How it is entered

- **Reach**: the Present tab, "Parallel Time Layer" opens a smaller map with the castle; its
  label wraps onto two lines ("Burning Beast King's").
- **Party**: the game's "please include" box asks for Deirdre (seen 2026-11-18).

### Route per map

The data lives in the macro's `dungeon:` block. Area-map icons (the user's screenshots, 2026-12-14): [burning-beast-kings-castle-icons.md](burning-beast-kings-castle.md); they match the stored layouts.

- **Layouts**: the wiki minimaps (2160x1080) line up with the phone's area map with no offset:
  x = (x_wiki + 120) / 2400, y = y_wiki / 1080. Checked 2026-11-08: map 1 right wall 0.610,
  stairs 0.540 and 0.476; map 2 arrival 0.579, stairs 0.532 / 0.628 / 0.405 / 0.372, chest taken
  at 0.382 (left wall); map 3 arrival 0.388.
- **Way to the next map**: a grand staircase in the background with a round door sign
  (template `door_sign`): tap it. The party arrives in front of the next map's foreground door.
- **Throne Room** (map 4): no enemies. The chest's "!" shows at the arrival; up the middle, a
  pillar of light whose "!" leads to Deliverance Sword (seen 2026-11-08). Its "!" can show only
  ~5 s after arriving.
- **Deliverance Sword** (the boss area): no chest and no enemies. Walk left from the arrival to
  "A major trial awaits you beyond this point. Proceed?" (Yes). The "!" on the right only leads
  back to the Throne Room.

### What the macro's checks are based on

- **Map titles**: the castle's maps carry their own titles ("Beast King's Castle Front Guard
  Tower"), not "<dungeon> - <map>", and share most of their words, so only a whole-title match
  counts. As a map opens its title shows over the field ("HARD" over "Beast King's Castle
  Watchtower").
- **Encounters** (three traces, 2026-11-12): the walking view (change 10-24 a frame) stops dead,
  then a white flash (brightness ~65 → 139) about 2 s after the party stops, then a still screen
  (change 0-6, single shimmer frames of 7-11) for seconds before the battle HUD. An encounter
  started just as a hold ended about every other flick. Waiting for a battle whenever the view
  stood still cost ~3 s at every junction. The party once did nothing for ~1 s right after a
  chest's popup. The followed position stayed within ~0.005 of the area map's, but once was 0.05
  off after three battles in a row (all 2026-11-12).
- **Minimap**: draws the area map's layout at 0.49 of its scale (both axes), streets light grey
  on dark red (castle screenshots 2026-11-12).
- **Throne Room**: the light pillar and fires behind the "!" need the bubble's inside-only
  template; the chest's "!" was missed once in 3 tries over ~5 s (2026-11-12), so the run
  watches up to 8 s. A place's name over a door read twice was taken for a chest banner before
  (2026-11-12).
- **The end**: the boss's result screens took ~25 s (2026-11-12); a 2.0 s wait between reads made
  them take ~1 min.

### Fallbacks left

None planned. A run that leaves its stored path says so in the log and the run outcome.

### Open questions

Nothing open on this page. Icons and what is left to check: [burning-beast-kings-castle-icons.md](burning-beast-kings-castle.md).

### History

Newest first. Dated findings are in the sections above; no separate run notes yet.

## Icons on the area maps

Source: three full-screen area-map screenshots (2160 x 1080) of the castle's maps 1 to 3 (Front Guard
Tower, Watchtower, King's Tower) that the user shared on 2026-12-14. Text only, no images. The
Throne Room and Deliverance Sword have no minimap. Mapping notes:
[burning-beast-kings-castle.md](burning-beast-kings-castle.md). Data:
`macros/dungeon/burning-beast-kings-castle.yaml`, `dungeon:` block.

### Conversion

The conversion already stored in the mapping notes holds: phone x = (px + 120) / 2400, phone y =
py / 1080 (px, py in the 2160 x 1080 picture). The three street rows land on y 0.365 / 0.500 / 0.634
(stored 0.363 / 0.497 / 0.631) and every stored street end and link lands within 0.01-0.02 of the
drawn one, so the layouts agree. Icons were read by eye: +-0.015. Not checked on the phone.
A chest icon is drawn on the street end or a little over it; an exit double arrow is drawn ~0.03
above its street, an entrance double arrow ~0.03 below its street.

### What the pictures show

- The eye (gold marker) is where the party stood when the user took the picture, not always the
  arrival: map 1 it is on the arrival, maps 2 and 3 it is near the exit (the user was at the end of the map).
- Only these icons appear: chests, double arrows, the eye, and one big down arrow. No enemies,
  sparkles, medals, stairs or door signs are drawn on the area maps.
- Chest count 2 + 1 + 3 = 6 on the maps, plus the Throne Room's 1 = 7.

### Map 1, Front Guard Tower

- streets: top row y 0.365 (x 0.405-0.513 and 0.55-0.64 right piece), middle row y 0.500 (x 0.35-0.61), bottom row y 0.634 in two pieces (x 0.35-0.46 and 0.54-0.64); links down from the top row at x 0.412, 0.476, 0.570 and from the middle row at x 0.380 and 0.540
- chests (2): (0.384, 0.365), (0.459, 0.632)
- arrival: the eye at (0.578, 0.633), on the bottom row's right piece
- exit: double arrow (0.444, 0.333), over the top row

### Map 2, Watchtower

- streets: top row y 0.365 (x 0.38-0.60), middle row y 0.500 (x 0.35-0.665), bottom row y 0.634 in two pieces (x 0.335-0.43 and 0.48-0.65); links at x 0.405, 0.500, 0.581 (top to middle) and 0.372, 0.532, 0.628 (middle to bottom)
- chest (1): (0.376, 0.365)
- arrival: double arrow (0.580, 0.664), under the bottom row's right piece
- exit: double arrow (0.419, 0.603), over the bottom row's left piece
- the eye at (0.381, 0.633): the user stood next to the exit

### Map 3, King's Tower

- streets: top row y 0.367 (x 0.34-0.41, 0.51-0.53 and 0.58-0.63 pieces), middle row y 0.500 (x 0.35-0.665), bottom row y 0.634 (x 0.34-0.65); links at x 0.340, 0.386, 0.468, 0.581 and 0.423, 0.516, 0.628
- chests (3): (0.338, 0.367), (0.513, 0.365), (0.485, 0.628)
- arrival: double arrow (0.388, 0.665), under the bottom row's left piece
- exit: double arrow (0.628, 0.333), over the top row's right end
- big down arrow in the background at (0.383, 0.815), right under the arrival: meaning unknown (not an area-map icon of the other dungeons' maps)
- the eye at (0.581, 0.367): the user stood next to the exit

### Against the stored data (2026-12-14)

- **Matches**: all 6 chests (within 0.01), all 3 exits (within 0.01), maps 2 and 3 arrivals, map 1 arrival (eye 0.578, stored 0.586), every street row and link.
- **Left as is**: chest icons of map 1 (0.384) and map 3 (0.338) sit ~0.02 left of where the street's bar starts. The stored street end follows the icon and the chests were taken in every run (7/7), so nothing changes.
- **Nothing the data misses**: the maps carry no extra spots (no sparkles, fish or medals).
- **Open**: what the big down arrow under map 3's arrival means (maybe a hint for the way back to map 2).

### Open questions

What is left open is named in the sections above and in the [mapping notes](burning-beast-kings-castle.md).
