# Toto Theater World: mapping notes

Links: macro `macros/dungeon/toto-theater-world.yaml` (its `dungeon:` block); wiki facts
[external page](../../external/dungeons/toto-theater-world.md); Village hub
[toto-theater-world-village.md](../../external/dungeons/toto-theater-world-village.md); icons per area:
[Secret Factory](toto-theater-world-secret-factory-icons.md),
[Magical Forest](toto-theater-world-magical-forest-icons.md), [Lab](toto-theater-world-lab-icons.md).
Last phone check: 2026-12-20. Read this page before you change the Toto macro. Dated run notes are at
the end (History); a note a later one replaced was cut on 2026-12-20.

## How it is entered

- Era tab Future, label "Toto Theater World", Very Hard, Red Key (Move). Nothing about the medal count
  or the shop can be read before the key is paid; they show only inside (seen 2026-12-01).
- Map titles on the phone read "Toto Dreamland - <map>": Central Theater, Toto's Research Lab, Secret
  Factory. The Another Dungeon list calls the dungeon Toto Theater World.
- Central Theater (start map): the party starts a little left of the middle. Three "!" bubbles: the guide
  (How to Play / Mission Book / Toto Medal / Cancel) next to the start; the portal at the far right
  ("Which movie world": Magical Forest / Secret Factory / Cancel, then "Upon entering you will not be able
  to return" Yes/No); the Souvenir Shop stall right of the portal. The first "!" found from the start is
  the guide's, so walk right first.
- Item bar on top: 7 passive items plus the mission book (rightmost, x about 0.684, items 0.052 apart,
  y 0.082). The book's box starts "[Mission]" and ends "(Total: n/m)"; the words type out, so a read
  repeats until stable. Other items' boxes can say "medal" too: only "[Mission]" plus "Total n/m" is the
  book. The need is taken from the total only (OCR misreads the area count). The bar hides a few seconds
  after the area map closes; a tap on it while hidden opens nothing.
- Menu on the field: Party / Food / Quit / Other. Quit leaves the dungeon (the macro never uses it).

## Route per map

### Central Theater (shop and portal)

- Stored walk: 2.4 s right, then 0.9 s left to the portal. The shop's "!" is the nearest one after the
  2.4 s; at 2.0 s the nearest was the portal's (4 runs, 2026-12-14). A shop that does not open on the
  first "!" is a reported fallback.
- Shop: the "!" opens "Welcome to the Souvenir Shop" (tap), then one item, the Souvenir Pass (Held 0,
  Required Materials Toto Medal x 10, Exchange at about x 0.26, y 0.88; the X at the top right closes).
  The Pass disappears on Quit or Clear, so it is bought once per run. A "!" that asks something else
  (portal, guide) is cancelled. The user (2026-12-02): Toto Medals are not real currency, so the macro
  may buy the Pass (AGENTS.md 5.3). The phone connector's own Exchange tap still asks the user.
- Portal: Secret Factory, Yes.

### Toto's Research Lab (Factory safe zone)

- Arrival: "Welcome to Toto's Secret Factory", "Here's your mission!", "Obtained Mission Book". The party
  shows as the leader plus the cat only.
- Three streets: top (the Toto statue), middle (exit, mission swap, Sams) and a lower street (the cafe
  door). A door symbol left of the statue leads to a hall with the scientist guide, a robot and the medal
  vendor machine; the way back is the door symbol at the hall's lower left. A stair arrow at the statue's x
  joins the top street to the middle street.
- Middle street, east to west (measured 2026-12-14): the stair arrival, four Souvenir Sams, the
  crystal-ball pedestal (mission swap), the glowing exit door. The first description of the user (spawn at
  the door, Sams to its right) was the opposite; the phone order is the one the macro follows. Walking
  east past the Sams ends at the hall; the way back is a long walk west.
- The statue ("!" bubble) opens "Select a destination": Secret Factory Northwest, Northeast (the one the
  party stands at reads "Current Location"), Southwest, Southeast, Toto's Research Lab, Cancel. All four
  corners were usable at once. It is the fast travel into the Factory and the way back after the mission.
  The list's words, not the "!", tell that the statue answered.
- Souvenir Sams: four pink dog machines with hats. After the mission there are 4 rewards: one is given
  without the Pass, the other 3 need the Pass (user, 2026-12-14); a Sam without a Pass talks three lines
  and gives nothing. Which one is free is not known. A "!" shows over a Sam only within about a machine's
  width and not over a used Sam; pressing it does not move the party, who only turn their backs to the camera
  (user, 2026-12-22), and the banner follows (tap
  the lower middle to close it; a toast that stays blocks walking).
- Sam path (2026-12-22): the Sams and the exit door are walked from the stair wall with stored holds; see the [Lab icons page](toto-theater-world-lab-icons.md). Older note: Sam sweep (`sam_tour:`, 2026-12-21): dead reckoning by stored holds missed Sams (trail 20261221-171239: Sams 1 and 2 pressed
  by "!" at screen x 0.49 and 0.32, the third not found in 10 looks over only 300 ms west of Sam 2 plus 900 ms east; the 4th found
  3 of 4 times; scores of a "!" are 0.86 to 0.87, with no "!" 0.80 to 0.81). Machines are about 0.15 of the screen width apart (one
  350 ms hold), the gap between the third and fourth about 0.25, from the fourth Sam to the door about 1400 ms; a "!" shows only
  within about a machine's width and not over a used Sam. So the macro now sweeps west in 150 ms steps with a look after each and
  presses every "!" by its words (Sam, pedestal, door). The door says No until all 4 Sams are pressed; a door reached early sends
  the party back east once. The old exit walk tapped a "!" at x 0.53 whose words were neither door nor pedestal and walked on
  with its box open (a Sam's box): every unknown "!" is now talked through. No blind taps (user rule, 2026-12-15).
- Mission swap machine (west of the door's street): its "!" opens "Here, you can swap out the mission...",
  then "Spend 5 Toto Medals to swap missions? (Currently held: x24)" with Swap and Cancel. Always Cancel.
  The user wants swapping left alone for now and later a parameter that picks which missions may be
  swapped. Pedestal talk is a bottom box ("Toto's Voice Guide"); the door talks in a top banner without a
  name tag. The door's "!" sits about 0.27 of the width east of the pedestal's, both at y 0.28, so a "!"
  is told by its words, not its place.
- Exit: with the mission done the pedestal says "You've already completed your mission? Hot dog!" and the
  door glows. A locked door says "A path leading to the exit. Clear the mission to unlock it." The door's
  "!" shows only at the west end of the street: "You can return to the Spacetime Rift through here", then
  "Leave the dungeon?" Yes. Then the Voice Guide "Mission cleared", Toto Medal x5, "Back for more, eh?",
  "Connecting", the Congratulations screen (counters, Halved Badges, sometimes the Another Bonus line and
  an announced Light/Shadow gain), "A Gate Has Appeared: Obtained White Key" on some runs, and the
  Spacetime Rift town. About 6 taps from the exit question. Walking steps must stop at once after Yes.
- The wiki's Lab minimap (mission change, exit and 4 Sams at the west end of the middle row, statue above
  the arrival, story NPCs on the other rows) agrees with the stored layout (arrival on the middle row, the
  exit's stair up to the statue row at x 0.509). Marks 3 to 9 are not needed by a run.

### Secret Factory

- Layout: 12 street rows (area-map y about 66 + 29.75 x row, in picture pixels) joined by short stair
  links; the area map shifts a few tens of pixels between looks, so read the marker and icons relative to
  each other. Street grey changes tint between looks: the street mask accepts saturation up to 48.
- Warp statues (gear icons) at the four street ends: north-west (0.341, 0.272), north-east (0.569, 0.272),
  south-west (0.415, 0.724), south-east (0.659, 0.724). The north-west statue's "!" shows only within
  about 2 s of walking past the street's start. The Factory is always entered at the same place, so no
  map look is needed to start (user, 2026-12-07); medal spots move on the picture only by the mission, so
  one look still reads which hands are present.
- Stairs are ground arrows (down arrow at the screen bottom, up arrow in the background). Stand on the
  arrow and flick: drag x 0.5 from y 0.42 to 0.74 for down, 0.74 to 0.42 for up, 150 ms. The stairs take
  the party only within about 0.005 of the stair x. The `walk` tool's up/down talks to NPCs. A new row's
  arrows show within about one screen. Walking speed is about 0.027 map units per second; count in
  seconds from a known arrow.
- Real gaps and walls: some streets end at a platform edge or crates with another piece of the same row
  beyond; row 5 is three pieces (west 0.353 to 0.445, middle 0.471 to 0.617, east stub 0.634 to 0.651),
  joined through rows 4 and 6 (down at x 0.479, west, up at x 0.439). The area map draws some pieces
  joined where the game has a wall: the party stops short at about x 0.418 (second street and the
  middle street at y 0.531, though the stored street runs to 0.344) and at x 0.435 (lowest street's east
  end); on row 6 it cannot pass about x 0.59 (just before the stair at x 0.61). Walls are per map and
  forgotten when the map changes. A final walk to an icon ends with an area-map look so such a wall shows.
- Blockers on streets, answered by the phrases in `game.yaml` `blockers:`: weeds or trees (a "!" above
  glowing blue plants; "Use T. Toto's Sabre to cut the weeds?" or "...the tree?" No/Yes; Yes clears them
  for the run at no cost, a stair may show behind a tree). "Blow away" (Handy Fan, poison mist) and
  "firework" (guards, rubble) come from the wiki's item list and were not seen on the phone yet. A stalled
  walk with no visible gap means a blocker; a walk stopped in front of a chest's "!" presses it and picks
  the chest up. Wiki legend: cats, wood, hologram, poisonous mist, strong poisonous mist; no gate or
  switch.
- Robots with a "!" walk the streets; walking into them starts a battle won by the `battle` macro in one
  turn (about 7 s; a Mimic, Level 80, also one turn). A guard robot's "!" tapped once made it vanish
  without a fight (the bomb item, as the user said for field enemies).
- Icons on the area map (user, 2026-12-02/07/14/15; shown only with the Pro Toto Watch): sack with "!" is
  a chest; triangle with "!" is a Mimic, but the same icon can be a blockage (purple cloud), so a triangle
  is never walked to as a chest; star with "!" is a field enemy that starts a battle; lone "!" is a
  blockage or a hologram machine; hand is a medal spot; gear is a statue. Chests can be collected on any
  mission.

#### Medals

- The three medal spots are the hand icons (the blue stars are not): (0.660, 0.403), (0.464, 0.467),
  (0.520, 0.790). They stood the same in five runs (2026-12-14); the mission needs 1, 2 or 3 of them and
  the rest vanish when it is done. Mission, rewards and which hologram works vary per run.
- At a spot the blue sparkle shows in the scene only at the very end of the street: east end for the
  first spot, west end for the other two. The first spot's sparkle stood about 3.5 s past the map marker
  by blue crates and first showed behind the app's round buttons at the right edge; the second about
  1.5 s past the marker. Tap the sparkle (a tap does nothing until the party stands beside it; step back
  if the party hides it): "Obtained Toto Medal x1" (x2 at one spot on 2026-12-01). The book counts at
  once. Reaching the spot alone does not count. A blue star vanished on arrival without a sparkle (row 6
  east end).
- Mission "Find Toto Medals at N areas" ends at N/N with the guide "Mission accomplished! ... The exit to
  Toto's Research Lab has been unlocked." (the scene fades white once). Extra medals still count as
  items. The sparkle finder's colour ranges were widened (core hue up to 115, glow up to 125) for the
  blue-white sparkle.
- Fixed order (PR 370, `medal_tour:`): Northeast statue entry, spot 1, spot 2, spot 3, as many as the
  book needs, with a stored way back (spot 1 the Northeast statue, spots 2 and 3 the Southwest one). The
  legs are those the live plan repeated in 4 to 7 runs (`known_legs:`: from (0.340, 0.272) to (0.660,
  0.403) and on to (0.464, 0.467); (0.550, 0.274) to (0.660, 0.403) via W 0.610, D 0.610, W 0.643, D
  0.643, W 0.660; (0.418, 0.532), (0.355, 0.532) and (0.463, 0.467) to (0.520, 0.790)). The last climbs
  of the way back and the Southwest statue walk are derived from the stored streets. Known-leg walks
  correct x with up to 4 looks (halved steps after an overshoot, a "!" in the way is pressed) and retry
  a missed climb up to 3 times with a small shuffle either side. Phone-untested.
- Recorded hand runs for speed: toto-run-2 took the Southeast entry, one map look, first medal at 22 s
  into the Factory, a hop to the Northeast statue, second medal about 50 s in (Factory part about 100
  s); toto-run-3 (Lab statue to the end, 173 s) took the Northeast and Southeast entries, one map look
  was enough to see the icons and hop to the nearest statue, about 17 s and 26 s from arrival to each
  medal.

#### Holograms

- Only 4 holograms, the lone "!" at Secret Factory map px (813,145), (1341,494), (577,563), (1107,910) of
  1920x1080 (user, 2026-12-15; fractions in the icons page). All other lone "!" are blockages opened by a
  tool like the Sabre; one is a machine that says "There is no response. It appears to be damaged." The
  working one pressed shows the mission book at 1/1 and the guide says the exit is unlocked. Icons keep
  their place from run to run; which one works changes (the bottom one at (0.561, 0.855) worked on
  2026-12-02 and in "toto-holo" 2026-12-07 but was damaged on 2026-12-06), so a hologram is never skipped
  for good because it was broken once.
- The machine's "!" shows only when the party stands within a short step (the exact last walk within
  0.005 puts the party at x 0.502 for the icon at 0.504 and the "!" shows at once). After a walk the macro
  takes up to six short steps (two left, four right) with a look after each before it calls the icon out
  of reach.
- Hand-played hologram run (toto-run-1, 193 s total): Central Theater to the Southeast statue entry,
  hologram about 20 s into the Factory, the whole Factory part about 50 s. Legs: hold left 1.0 s, flick
  down, hold left 1.8, tap a guard robot's "!", hold left 1.9, flick down, hold left 1.9, tap the
  machine; back: hold right 1.9, flick up, hold right 3.3, flick up, hold right 1.0, statue, Lab entry.
  Another reading of the same run is four climbs up to y about 0.595 (stairs at about x 0.594, 0.643,
  0.602, 0.561); a phone run tells which is right. The macro stores the stair-based walk: from the
  Southeast statue left to x 0.643, down, left to x 0.594, down, left to x 0.561 (the street layout's
  links), back by the same stairs. Phone-untested.
- Lone "!" answers seen: damaged at (0.439, 0.144) and (0.659, 0.456); Sabre blockages at (0.553, 0.273),
  (0.431, 0.726), (0.504, 0.596), (0.610, 0.596), (0.504, 0.467), (0.342, 0.338), (0.463, 0.467).
  The 12-06 hologram answered inside x 0.34 to 0.46, y 0.47 to 0.73. The old live search ran 26 of 35
  minutes (about 190 map looks); it is now a reported fallback of at most 240 s a pass.

#### Chests, Mimics, Horrors

- `all_chests` (default off): when the party entered at the north-west statue it runs the stored
  `chest_tour:` first: one look at the area map, the stored legs to each sack that shows, an open at each,
  and the stored leg back to the entry statue; the mission's own tour starts from the statue. A leg that
  fails, a chest that did not open or a sack outside the tour is reported in the log and the run outcome.
  From another statue, or for the "open chests" mission (own tour), the live icon search stays. A chest's
  "!" gave Gold Lump x4 (row 4 pocket), Souvenir Pass x1 (row 6 west end) and Medium Class Scroll x4.
- "Open 2 chests" mission: the exit stays locked until both are opened. Mimic and Horror hunt tours
  (`hunt_horrors`, PR 381/388): see [macros.md](../../../macros.md) and the icons pages.
  The icon spots of the chest, Mimic and Horror missions are read once on the area map and stored.

#### Leaving the Factory

- Exit by the warp statue with the shortest walk from where the party stands (all four statues list the
  Lab; the north-east and south-west ones are not seen on the phone yet); the run outcome says when it was
  not the north-west one. The fixed street graph is used first; the live map is a fallback of at most 2
  minutes. The walk from (0.610, 0.467) climbs at x 0.610, west along y 0.403 to the stairs at x 0.561
  (each 0.049 walk moved the party only about 0.026; the look budget of the discovery walks is 8).

## What the macro's checks are based on

- Medal spots and the 4 hologram spots are the same every run (trails, 2026-12-14; user 2026-12-15). The
  user (2026-12-14): where items stay the same, no discovery; the known path is walked.
- Chests, Mimics and Horrors are planned from the icons on the live area map until their spots are read
  once and stored (reported).
- A leg that comes back identical in 3 runs in a row is logged "ready to fix: ..." (macro-forge #43);
  nothing is added to the data automatically.
- A run still inside the dungeon with no map title read waits and looks about 20 times, then stops with
  "map title not read" (a read after the exit "Yes" was empty four times on 2026-12-14).
- Hand icon match: the white palm template, threshold 0.86 (the whole-icon template scored 0.76 to 0.81 on
  a street line); it also matches the app's round buttons at x above 0.88, which the macro ignores. One
  hand sat on the street line at threshold 0.88; the palm template scored 0.89 to 1.0 on every hand and at
  most 0.82 on anything else.
- Lone "!" disc match (street behind it left out) finds all ten icons.
- Run end: the Factory exit is judged by the book, not by a pickup banner: the book's count is the truth
  after every item (a spot marked done with no banner once left a medal short).
- Time per run in a macro run on 2026-12-06 was 35 min against 3 min 13 s by hand; stored legs replaced
  most of it.

## Fallbacks left

See [fixed-paths-audit.md](../../../fixed-paths-audit.md). Still discovery, each reported in the log and the run outcome:
chest, Mimic and Horror missions without stored spots; the live hologram search after a stored walk
fails; a shop that does not open on the first "!"; a medal spot whose sparkle is not found at the stored
street end (the macro then tries the known end first and the other street ends not visited).

## Open questions

- Which Sam gives the free reward; what a mission swap offers.
- The exact question text of "blow away" and "firework" blockers.
- Why the spot (0.520, 0.790) stalls on a different stair each run (stairs at x 0.537 and 0.357 seen),
  and why a walk from (0.418, 0.530) toward (0.365, 0.467) did not move at the stair x 0.398 (a pillar
  at the screen's left edge was in view). A statue hop (the south-west statue lies about 0.2 of path from
  that spot) is the way round.
- Which of the two readings of the hologram recording (two stairs or four) is right.
- Phone-untested: the stored medal tour, the stored hologram stair walk, the chest tour, the Sam `at:`
  rule.
- Not seen yet: the Forest as a whole, Horror fights on the phone, the Pro Toto Watch, hidden one-time
  items.

## History

- 2026-12-22 (trail 20261222-180950): a battle started as the party reached the statue; the short final hold showed no walking frame, so the run opened the area map, which had the party 0.002 from its goal. Change (phone-untested): after a cut walk to a statue the statue's "!" is looked for on screen, the walk is taken once more when it does not show, and the map is the last fallback. It only shows when a battle cuts that walk.
- 2026-12-22 (trails 20261222-173230, 134030, 125343): the climbs at x 0.643 and x 0.536 missed because the wall anchor started from wrong street ends. Row 0.401 ends east at x 0.663, not 0.651 (measured: the looks of two runs gave 0.6633 and 0.6632). Row 0.789 ends west at about x 0.515, not 0.524 (**inferred** from which flicks hit and which missed; no look there). A flick takes the party within 0.0038 of a stair and misses from 0.0047. In run 173230 a 3348 ms hold from x 0.496 to 0.536 was also cut (party at about 0.493) and counted as walked: probably the field enemy at (0.496, 0.724), **not proven** (the screen was not recorded). Changes (phone-untested): the two ends; a stored hold that something cuts is waited out and only the rest is walked; the stair search flicks 0.006 and 0.012 away from the wall and 0.006 toward it; no second look without a move; a way back to a statue ends at its "!" with no look; trail events `climb` (stair, wall, try that hit) and `cut_hold` (hold, last walking frame, time without the menu button, screen text). To see: "anchor:" lines at x 0.643 and 0.536 with no look, "hold was cut" lines.
- 2026-12-22 (trail 20261222-125343, PR 437 test, fresh key): 53 area-map looks (202 s of 15m54s). The PR 437 anchor code never ran: the phone used the macro pack from before it (minimap still read, linear holds, `fit` 1.0 in every `look` event). Hold table fit from 13 hold/look pairs: Factory real/table 0.50 (0.50-0.54 over 1.1-3.7 s holds, 0.34-0.60 under 1 s), Lab 1.03. The Factory's area map is drawn at about half the scale walk.yaml was measured on, so the Factory's `walk_fit` is 0.50 (Lab 1.0). A stair takes the party within about +-0.004 (climbed 0.0024-0.0039 off, missed at 0.0048-0.0050). Row 0.789 stalled at the field enemy (0.618, 0.789) and the Mimic triangle (0.569, 0.789): stored legs now clear every field enemy and Mimic spot on a walked row with an `X` step.
- 2026-12-22 (trail 20261222-120818, PR 436 test, fresh key): 118 area-map looks in 25m14s (462 s). The minimap gives no clear fit on a fresh Factory entry (score 0.21-0.61, next one 0.01-0.07 lower); only 4 of ~100 reads gave a spot and one was on the wrong row. m1 and m3 "gave nothing" because the pick tap missed: the only tap that picked a star was at screen x 0.548; taps at 0.647, 0.654, 0.48 missed (reach about 0.06 around screen x 0.55). An approach step from 0.40-0.42 or 0.57 puts the party on the star (it "vanishes"); the old tap at (0.50, y) then missed. m1's star shows at screen 0.65 from the stored stop (out of reach); the stored stop may need to move about 0.03 east (to be confirmed by the first test's "sparkle in reach" line). Changes (phone-untested): a star out of reach gets one short step sized to bring it to 0.55 (at most 2 once within 0.2), a vanished star is tapped at its last screen spot, look steps go first toward the side it was last seen; `minimap: false` on the dungeon (no position read); walks use walk.yaml's hold table times a per-map fit (`walk_fit` 0.75 start: 2222 ms planned for 0.06 needed 753 ms more in the 12-21/12-22 pairs); a stored climb is flicked from the stored x (stairs by a street end: held into the wall first) and counts when the view changes, a look only when it does not; a medal stop's last walk takes no look. New trail event `look` (followed spot, party spot, hold ms and direction, fit) to fit the table from real pairs. Open: whether the Factory field shows a stair sign for a screen anchor (not built); statue stops, the Lab exit wall and battle-cut resumes still read the map. To see: "anchor:" and "sparkle in reach" lines, "area map looks: n".
- 2026-12-22 (trail 20261222-082709, fresh run): medal spots "gave nothing" were not battle-cut legs (the rest of the leg was walked and ended within 0.01 of the spot). At m1 (0.660, 0.403) a star at screen x ~0.63 is scenery (tap gives no banner, both visits); the real sparkle sat under the party (~0.55) and showed only after a step. At m5 (0.464, 0.467) the hold to x 0.504 stopped short, so the blockage "!" was out of reach ("0 press(es)") and later no-progress walks never pressed it. At m3 the sparkle vanished after one approach step (under the party) and 14 blind look steps followed. The exit way back was cut by a box and went to the live map. Fixes (phone-untested): no-banner positions stay out of every read on star maps, no step away from a star near the party centre, look steps go on after a no-banner tap, a vanished sparkle gets one tap at the party centre and a half step back; a clear step looks onto its x before pressing, a no-progress walk presses the "!" (3 presses, then the leg fails and is reported); the stored way back resumes after a cut. To see: "a \"!\" in the way to x ... was pressed", "the way back to the statue was cut at ...; walking the rest".
- 2026-12-21 (trail 20261221-135156, afternoon run with PR 417): the stored leg to the third medal spot (0.520, 0.790) went west along row 0.532 past the chest sack at (0.422, 0.530). The party stopped at x 0.418 in front of the sack, "!" pressed (the chest popup, the chest opened), yet the street stayed shut: "the climb at x 0.357 did not change the row" 5 times in 27 min, and discovery planned the same leg. Cause: the generator used the street graph only. Now the generator treats a chest sack as a wall (a walk may end in front of it, never pass it) and a lone "!" blockage as passable at a cost: the leg then has an `X x` step (walk to x, press the "!", answer the tool prompt). A climb that fails after every try is never walked again in that map (stored leg, discovery plan), and is reported. A test fails when a stored leg passes a chest or a blockage without a clear step. Open: whether an opened chest ever clears the street (it did not here); whether the blockages other than (0.504, 0.466) and (0.430, 0.724), which runs walked through, open with the Sabre.
- 2026-12-21 (trail 20261221-110620): the medal stop m5 at (0.520, 0.790) found no sparkle for about 100 s ("no sparkle in sight" steps), then the party was read at (0.593, 0.791), the position the look-around steps had left it at, not where the walk ended. One weeds "!" on the row-0.724 street held the party back for three long holds; the walk speed the tour learns dropped to its floor from those blocked holds, so later holds ran about 3 times too long. Fix (phone-untested): a hold that moved under a third of its expected distance no longer teaches the speed, and the last walk of a stored leg logs the party's read x and the speed. To see: the "last walk to x" log line at the next m5 stop.
- 2026-12-20 (night, trail 214322): a run that began inside the Factory (party at (0.610, 0.530), no statue entry) fell to discovery for the medals and opened 0 chests (every tour needed a statue entry, the mission book was unread). The exit stair at x 0.610 (row 0.337 to 0.272) missed again and the exit "ask" pressed a Mimic spot's "!" (a reward box), then the destination text was searched blind. Fixes (phone-untested): tours start from the located spot, the book is read first, the "ask" needs the destination list, the climb retries at x +-0.010. To see: where the 0.610 stair stops.

Newest first.

- 2026-12-20: a run hung 15 min on the question "Use T. Toto's Sabre to cut the tree?" (Yes/No) during leg m2 to m3;
  the profile rule only knew "cut the weeds". Any "cut the ..." question is now answered Yes.
- 2026-12-20: Central Theater shop walk 2.4 s right, tested in 4 trail runs; leftover fallbacks planned
  from trail 20261220-100009.
- 2026-12-15: Lab Sam rule "only the "!" near the stored spot" after a run pressed Sam 3 as Sam 2 and
  skipped Sam 4; blind taps removed (user rule).
- 2026-12-14: medal spots confirmed the same every run; four Souvenir Sams measured; wiki Lab minimap
  checked; `all_chests` tour added; known legs extended; party standing on a medal icon read as "no party
  marker" on 2026-12-13 (the gold marker sat exactly over the blue icon; the run could not go on).
- 2026-12-13: four runs planned the same two medal legs (stored as `known_legs:`); a Guard Drone stopped
  the walk to (0.520, 0.790) at x 0.418; a run took 21 min 53 s, 99 map looks took 6 of 9 min 18 s.
- 2026-12-07: Weeds stopped the medal walk from the north-west entry at x 0.551 (8 looks twice, a
  likely cause of the 12-06 loop on the third medal); the user said icons keep their places and the
  reward and working hologram vary; "toto-holo" recording (8 icons pressed, the bottom one worked).
- 2026-12-06: macro run took 35 min (hologram search 26 min); mission of 3 medals ended 2/3 (third hand
  not matched at threshold 0.86; the sparkle sat at the right end of the middle-low street, row y 0.661,
  x 0.532 to 0.662); the shop's "!" not found, no Pass, the Sams gave nothing; the macro stalled 2
  minutes with the game off (dungeon macros now open the game first).
- 2026-12-03: Sams without a Pass give nothing; exit door text; area map hides walls; "Open 2 chests"
  mission seen (the user opened them by hand).
- 2026-12-02: second Factory visit; swap machine found; hand icons found to be the medal spots; hologram
  mission solved (bottom icon) and exit seen; the Souvenir Shop seen; user's icon meanings given.
- 2026-12-01: run 1, Very Hard, Red Key, party 10, hand-driven; the user held 14 Toto Medals (24 after
  the first Factory visit). The Lab's Sams gave Toto Medal x2, Murmur Script x3, High Class Scroll x3,
  Prayer Script x2; four Sams later gave High Class Scroll x5, Murmur Script x3, High Class Scroll x5,
  Toto Medal x2 with a Pass held. Light and Shadow totals were 412 and 95 (2026-12-03) and 417 and 97
  (2026-12-05).

- 2026-12-22: the Lab's holds were measured with the connector walk tool's old gesture (press (0.5, 0.55), slide 0.06). Game logic's gesture
  (press (0.5, 0.65), slide 0.1) walks about 1.13x farther per hold. The shared `Stick` helper now gives both tools the logic gesture; the
  Lab's `stickHold` keeps the old one until its stops are measured again with the new one.
