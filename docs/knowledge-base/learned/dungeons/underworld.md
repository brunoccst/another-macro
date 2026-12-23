# Underworld: mapping notes

Links: macro `macros/dungeon/underworld.yaml` (its `dungeon:` block with the `cathedral`, `tomb` and
`ark` areas); wiki facts: [external page](../../external/dungeons/underworld.md). Everything here
comes from the phone unless it says wiki; icons [underworld-icons.md](underworld-icons.md) (nine area maps the
user shared on 2026-12-14). Last phone check: 2026-11-28. Read it before you change this macro.

## How it is entered

- The "???" tab of the Another Dungeon map, its right-hand continent. The tab has no text OCR
  can read: it is tapped by its place (it glows with a White Key).
- Hard only; one run takes 2 green keys. Party 1 by the user's choice.
- Bosses: Demon's Den - Titan Ogre; Dimensional Cathedral - Haunted Queen Himika; Ark of the
  Underworld - Dimensional Destroyer Himika; Mark of God's Tomb - Phantom Eden.

## Route per map

The data lives in the macro's `dungeon:` block; these are the facts behind it.

### Demon's Den (mapped 2026-11-15, Hard)

A run: Nazrik (a safe hub, no enemies; every few runs a new merchant walks up and talks) → east
off the screen into Zero Point → the door sign at its lower-right end, "Go to Demon's Den? *You
cannot return..." Yes → Demon's Den (4 chests; the area map shows no chest icons) → the door
sign at the west end of its third street → the boss area (also titled "Demon's Den"): its chest
~1.5 s right of the arrival, the boss's question ~3 s left.

- **Nazrik**: the area map scrolls with the party; Zero Point is east off the bottom street.
- **Zero Point**: enemies come back without end ("The enemies have disappeared" never showed:
  15 fights in 10 min), so they are only fought as met. Horrors = the red star icon, which moves.
  Rows from the top: a short top street, A, B (the party comes in on its left part, ~0.427), C, D
  (the door sign to Demon's Den at its right end). Lined up on the phone; the wiki screenshot the
  user showed matched within ~0.005.
- **Sea-Drift sparkles** in Zero Point are at four fixed spots, the same every run (five run trails,
  and all four picked by hand on 2026-12-23): (0.478, 0.278), (0.565, 0.390), (0.491, 0.610),
  (0.615, 0.720). They gave 1, 1, 2 and 2 Sea-drift. The macro reads them off the area map's bag
  icons. A wiki screenshot showed four others, (0.438, A), (0.621, B), (0.505, D) and (0.614, D),
  never seen on the phone. The macro never spends Sea-Drifts (the user does).
- **Demon's Den map 3** (seen 2026-12-14): after a flick on the stairs at x≈0.452 the area map once showed a marker at (0.453, 0.678), a row the party was not on; it was a misread. The flick is repeated instead of leaving the fixed path.
- **Demon's Den map 3 exit** (seen 2026-12-14, two runs): the walk ends at the street's left end x≈0.309; the exit sign shows only a little to the right, at x≈0.317. A short step right finds it.
- **Tapping a sparkle** (by hand, 2026-12-23): the party must stand on the spot (map x within about
  0.008; from 0.03 away a tap does nothing). Tap the middle of the twinkle at screen y about 0.527
  (px 243 of 461); y 248 or 258, or x 10 px off, missed, and the twinkle's bits move. Its screen x
  was 0.46, 0.46, 0.58 and 0.47 (the camera lags; it is not 0.5). Other lights are scenery (one by
  (0.500, 0.278), one at screen (0.60, 0.62)). The party can hide the twinkle. A banner ("Obtained
  Sea-drift x1") blocks walking until tapped, and the spot's bag icon then leaves the area map. A
  Horror walks street y 0.390.
- **Demon's Den**: measured 2026-11-15; no barricades in the way. Its enemies didn't run out
  either (15 fights, ~9 min, no banner).

### Dimensional Cathedral (the user's route, measured 2026-11-18)

Nazrik's top-street ladder up → the upper floor's upper street to its left end → the ladder
down to Nazrik's west part → walk left into Zero Point (West) → its left end, up → the door
sign at the upper street's right end ("Go to The Dimensional Cathedral?" Yes). It needs the
ladder the Present Man installs (Embedded Ladder, a path item kept for good).

- Nazrik's upper floor (same title): the party comes up on the middle street (~0.465); the
  ladder down (a bars sign on the ground) is at the upper street's left end, next to a house
  door (its sign nearer the middle took the party indoors).
- Nazrik's west part (same title again): the party comes down a ladder; Zero Point (West) is off
  the screen's left edge (5 s of walking left got there).
- Zero Point (West): the lower street (the party comes in on its right part, ~0.52), up at its
  left end. Enemies come back without end.
- Dimensional Cathedral: endless enemies too (15 fights, ~11.5 min, no banner). Four streets in
  a brick pattern; no chest icons on the area map (chests show up close). Left out: the hidden
  room above row 2's left end (link ~0.332) and the stub at the top street's right end, each
  with a one-time chest (exclusive equipment). A Horror (red star) walks row 3's right part.
  Chest 3: walking right from chest 2, the party stops short at its chest (~0.470) and the "!"
  opens it. The stairs (door sign) to the boss are on the top street.
- Boss area (same title): the chest up right of the arrival, then up to the altar's "!" ("A
  major trial awaits you beyond this point. Proceed?" Yes).
- Run 2026-11-18: 5/5 chests in 6m15s.

### Mark of God's Tomb (mapped 2026-11-17, 2 runs; not yet run by the macro)

- The game's gate reads "Dark Lord's Tomb": the seal in Nazrik's basement takes 1 Mural
  Fragment a run ("... *Uses 1 Mural Fragment." Yes). The user buys them from the Lost Traveler
  for 30 Sea-Drifts; the macro never does. No Zero Point on this route.
- Nazrik: the arrival is the left part of the second street (~0.476, 0.499; walking here is
  slow, ~18 px of area map a second). The way down: the stairs at its right part (0.554, R 4700
  from the arrival) to the third street, its left end (wall) and 600 ms back right, the stairs
  down to a short fourth street, its right end (wall) and 700 ms back left to the manhole
  (basement stairs, up). Measured by hand 2026-11-18.
  The Den run's fixed path out of Nazrik (2026-11-24): a first try with walk_scale 0.68 (from the
  R 4700 above) overshot: R 4680 took the party from 0.476 to 0.602, about what walk.yaml's table
  gives (the party started walking ~1 s late). Walking in Nazrik is at the table's speed.
- Nazrik's basement (same title): a street with the seal's "!" behind an opening near its left end.
- The Tomb: three streets; no chest icons on the area map. A Horror (red star) at the middle
  street's left end. The way on: the door above the top street's middle.
- Boss area: its chest's "!" right by the arrival (a Jadeite once), the boss's question to the left.

### Nazrik from the World Map (2026-11-24)

A World Map trip to Nazrik, City of Shadows (no key) lands in a different part of the town than a
dungeon run (a room with a door sign), and its area map shows the whole town (six rows of
streets) instead of the dungeon's three. The dungeon's Nazrik maps can't be measured from it: their
arrivals come from a dungeon run.

### Ark of the Underworld (mapped by hand 2026-11-18, 1 run; not yet run by the macro)

- The portal at the right end of Nazrik's upper floor (Nazrik's top street, the ladder near its
  left end). No item was asked for: "Go to The Ark of the Underworld?" Yes (wiki: it
  is opened once with a Genesis Dogu). Fixed steps in Nazrik
  missed the stairs (holds walk different lengths), so Nazrik is walked by its area map; the
  portal is the ⇔ near the upper floor's middle-street right end. How its question is answered
  (a flick up opens it) is untested.
- Skip the keyhole "!" at the right end of the middle street: a one-time chest behind a Hooked
  Tail Cat Key (the wiki calls it the Crooked-Tailed Cat Key).
- The Ark: the same endless enemies; five streets in a brick pattern; no chest icons on the area
  map, chests show only when close. A Horror (red star) at row 2's left end (beaten in 1 turn).
  The door (⇔) on row 2.
- Boss area "Ark of the Underworld - Depths": its chest right of the arrival, the boss's
  question left. Its title holds the dungeon's name, so the map is matched by "Depths".

### Fixed paths on the cathedral and ark routes (2026-11-25/26)

- Arrivals measured on a cathedral run (2026-11-25): Nazrik's upper floor (0.465, 0.556), Zero
  Point (West) (0.486, 0.553). Nazrik's first map arrives where the den run does.
- First runs on the fixed paths (2026-11-26): ark 5/5 in 6m16s, cathedral 5/5 in 5m22s; all of
  Nazrik and Zero Point (West) walked without the area map. The upper floor's ladder-down sign
  showed only after a short step right of 0.386 (exit moved to 0.394). In the Ark, chest 4's "!"
  showed a little left of the party at 0.578, and the walk to the door missed its sign once (the
  area map then found it at the data's spot).

### Snow in Nazrik: the Cat Shrine (2026-11-24)

The user (from a wiki screenshot, 2026-11-24): some runs it snows in Nazrik (about 5% of runs);
then the glowing blue portal on Zero Point's north side leads to a Cat Shrine that gives a Cat
Dogu. Taken by hand on the phone on 2026-11-24, in a Demon's Den run:

- The portal is at the top of the short stub above Zero Point's top street (about x 0.48 on the
  area map, the stub drawn with a "!" and a two-arrow sign at its top, y ~0.25). The party went
  up a stairs from the row below onto the top street's left part, walked right to ~0.48 and
  flicked up onto the stub. A door bubble then shows over the portal on the field; tapping it
  travels at once (no question, short black loading screen).
- Cat Shrine: a small floating island. The party arrives under the shrine; its "!" is right
  above. Tapping it plays a short scene with a cat and the Cat Dogu (a golden cat figure, x1)
  shows in the run's reward strip at the top. No question, no cost.
- The way back: the door bubble below the party, back to the portal in Zero Point. The run then
  goes on as usual (a macro started inside picked it up).
- Without snow the portal isn't there (not checked on the phone yet).

## What the macro's checks are based on

- **Shared titles**: Demon's Den and its boss area share a title, as do Nazrik and its upper
  floor, west part and basement: the run expects the map an exit was just taken toward.
- **Talk mid-run**: a specter walks up and talks on the way to the Ark (2026-11-18), and a new
  merchant every few runs in Nazrik: the run taps through talk.
- **Questions**: "Go to Demon's Den? *You cannot return once you travel to the dungeon." (Yes);
  the seal "Go to Dark Lord's Tomb? ... *Uses 1 Mural Fragment." (Yes), and without one "Not
  enough Mural Fragments" | Cancel: Back doesn't close that box and the purchase guard refuses a
  tap on its Cancel, so the user closes it; the Ark's portal "Go to The Ark of the Underworld?
  ... No / Yes".
- **Sparkle bag icons** are drawn ~0.027 above their spot on the street (2026-11-15). Without the
  party on the spot, green plants and other lights look like sparkles (2026-11-15), and the camera
  doesn't keep the party in the middle near a street's end. OCR reads "Obtained" as "Obtalned" at
  times.
- **Ladder-down sign** in Nazrik matches its template at 0.86 at scale 1.1, 0.44 at 1.0 (2026-11-18).
- **Spare-key run 2026-11-27 (cathedral map 5)**: a long walk right ended with a battle starting
  as the party stopped; the chest's "!" is hidden during a fight, so the chest looked missing
  though it was there afterwards (the macro now fights and looks again). On the exit sign's walk
  the party started walking about 1 s late; that second was taken off the walk but never made up,
  so it stopped short (a late start is now walked in full). The chest and exit data are correct.

## Fallbacks left

See [fixed-paths-audit.md](../../../fixed-paths-audit.md). Zero Point is walked by its area map (its
sparkles are read off its bag icons); the Tomb route was not yet run by the macro.

## Open questions

- How the Ark portal's question is answered by a flick up (untested).
- Whether the Cat Shrine portal exists without snow (not checked).

## History

Newest first.

### Sparkle stars (2026-12-23, evening run: 0 of 4, then the finder changed; not yet run on the phone)

The run's four miss screenshots showed why: the finder looked for a teal glow (made for another
dungeon's medals). Here the sparkle is several small four-pointed stars with rays on the diagonals,
green-white or blue-white, coming and going round the spot: seen at screen x 0.436 to 0.500, y 0.516
to 0.561, next to the party. The taps had gone to bits of the party's sprites instead, and the fourth
spot got none. The finder now looks for that shape over a few frames, at y 0.48 to 0.565, and taps at
y 0.527 in the middle of the stars seen, then beside it. On the same four screenshots it finds the
stars in the three that show them and nothing in the fourth, which shows none.

### Sparkle pickups (2026-12-23, the new tapping not yet run on the phone)

5 of 18 sparkle spots gave a banner in five earlier runs: the macro tapped scenery lights and
walked after them. It now taps only by the party, steps to both sides of the spot, and checks the
bag icon after a miss (where and what it taps: the newer note above).

### Fewer area-map looks (2026-12-22, not yet run on the phone)

From the run trails of 2026-12-14: Nazrik's view stops before its east edge while the party walks
on, so the walk now goes on to the street's end with no look; Zero Point takes one look on arrival;
a stairs flick that does not move the view is tried twice to the side first; a chest with no "!"
is checked on the minimap first; a lower minimap score counts when no second fit comes near.

### Ark run 2026-11-28 (2 green keys, party 1)

- Ark 5/5 in 4m43s. Chest 4's "!" showed with the party at about 0.569 (data said 0.573): the
  chest data is now 0.569 and the path was generated again.
