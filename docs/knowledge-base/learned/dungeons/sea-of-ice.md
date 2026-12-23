# Sea of Ice: mapping notes

Links: macro `macros/dungeon/sea-of-ice.yaml` (its `dungeon:` block); wiki facts
[external page](../../external/dungeons/sea-of-ice.md); icons [sea-of-ice-icons.md](sea-of-ice-icons.md).
Last phone check: 2026-11-28. What the project found on the phone; read it before you change this macro.

## How it is entered

- **Reach**: top left of the Migleina continent on the Antiquity map: "Glacial Place" opens a
  box with "Sea of Ice". Very Hard only (red key). The game asks for Sheila in the party.
## Route per map

The data lives in the macro's `dungeon:` block; these are the facts behind it.

- **Area map**: a see-through overlay that scrolls up and down with the party (it draws ~0.035
  higher with the party two streets down), so each look lines the layout up with the streets
  it shows (`area_map_scrolls`). The streets are a see-through grey-blue over a dark sea.
- **Camera**: the scene is dark and the camera waits before following: a walk's first second
  looks still on screen (`camera_lags`; it was taken for a late start and holds overshot a
  stairs flick, 2026-11-15).
- **Camera at a map's edge** (2026-11-30 routine): the camera stops at the map's edge while the
  party walks on, so the view stands still for the last part of a hold. A battle can start in
  that part; the party marker is then not on the area map until the battle is fought.
- **Layouts** measured on the phone 2026-11-15 (Very Hard), y as the area map shows it with the
  party on the arrival street.
- **The way on**: a round sign with an open door (template `door_sign_round`) over a ground
  arrow; map 3's is over a glowing portal. On map 1 the sign shows with the party a little
  right of the stairs down.
- **Pickups** (read off the area map 2026-11-17): sparkles = T. Black Pearls (as many show as
  the Pip count at the map's start; a bag icon on the area map); fish = the area map's fish
  icons (a black fish in a coloured glow, one harpoon throw each); jars = its jar/shrimp icons,
  bait spots the user sets (the macro only empties a full jar, never sets or buys bait).
  - Map 2: a third fish icon on a short stub above the second street at 0.476 never had a fish
    from that street in two runs (2026-11-17): left out. The bottom street is split in two; its
    left part is reached only from the middle street's stairs at 0.411.
  - Map 3: the second street is two parts joined by a slope (right part 0.390, left 0.419),
    taken as one street. The right part of the third street is reached only from below (stairs
    at 0.580). The stairs up to chest 1's short street were taken at x 0.414 and 0.415 in two
    runs (2026-11-18); the 0.420 set on 2026-11-27 was wrong and the data is back at 0.415 (taken at 0.414 again on 2026-11-27). A fish icon at (0.483, 0.642) never had a fish in two runs.
- **The Abyss** (boss): no area map and no enemies. The chest's small "!" is ~3 s of walking left
  of the arrival, the boss's question ("A major trial awaits you beyond this point. Proceed?") a
  little further. Short steps with a look each took ~16 s to the chest (2026-11-15), so one 2 s
  walk goes first.
- **Boss**: skill 4 of party slot 1 beat the Abyssal Queen in 4 of 4 runs (2026-11-17), about
  14-15 min a run.

## What the macro's checks are based on

Measurements and sightings behind thresholds in the code (`AnotherDungeon.kt`, `Route.kt`,
`AreaNav.kt`, `MiniMap.kt`).

- **Dark field**: brightness ~35, dimming to 29-30 in places with no battle (the castle's field
  is ~65), so the "dark screen" battle check is relative. With a 450 ms "stood still" limit,
  long holds ended early 4 times in one run (2026-11-15), with 900 ms twice (5150 and 5813 ms
  holds), hence 1.5 s here. A short hold can show no walking frame at all; a ~1 s hold onto a
  chest waited ~2.5 s for a battle about every other time until early stops were counted only
  near the end. A dark-scene walk can also stop short of a fish's spot (a false "stood still",
  2026-11-17).
- **Area map streets** read from S 20/V 135 grey to S 90/V 80 blue; the right layout fits
  0.89-0.95, another map's up to 0.65 (2026-11-15). The see-through minimap gave a wrong
  "clear" read after a flick that missed the stairs (2026-11-15), so the minimap is read only
  within `minimap_jump` of where the party can be, and never to decide a flick.
- **Minimap against area map** (2026-12-22, one full run with the check option): at the 11 area
  map looks the minimap gave 8 reads, all within 0.007 x of the area map, and none 3 times.
  Correct reads were at most 0.029 from the followed spot (after a battle). At map 1's stairs at
  x 0.559 it read 0.479 and 0.481 (0.08 off) as a clear fit, twice; the area map then showed
  0.574. Hence the 0.04 limit. A read can also land on the wrong floor inside that limit
  (2026-12-23, map 2 after a battle: a clear read at (0.397, 0.586), the area map right after
  showed (0.436, 0.476)), so a read on a floor the party can't be on is dropped.
- **Sparkles** (T. Black Pearls): only as many show as the map's Pip count. The star finder
  (near-white green core in a teal glow) was measured on 15 screenshots of Sea of Ice and Zero
  Point (2026-11-15): every sparkle sat at y 0.53-0.58; a green thing at y 0.33 was no sparkle.
  After all 5 pickups of a run the map showed the party within ~0.01 of the data (2026-11-15).
  From 2026-11-17 on, runs found none at all (see the History note of 2026-12-23).
- **Fish misses are the harpoon (user, 2026-11-25)**: "It nimbly dodged the harpoon!" is a
  harpoon that is too slow for that fish, not bad aim; a better harpoon lowers the chance (see
  [harpoon-fishing](../../external/harpoon-fishing.md)). Runs on 2026-11-25 caught 6 of 6 and then
  2 of 6 with the same code: the chance is per throw, so misses vary run to run.
- **Fish**: a tap from far off threw nothing (2026-11-17). A miss says "It nimbly dodged the
  harpoon!", a catch shows a card with the fish's name over "Size ... cm"; a "Double Get" shows a
  second card. The throw doesn't move the party (within ~0.009, 2026-11-17). The fish finder was
  measured on 6 screenshots with a fish and 16 without (2026-11-17): fish blobs had area 900-1530
  (1024-wide units), fill 0.53-0.57, ring saturation 157-197; dark scenery filled under 0.4.
  On 2026-11-24 the map 2 fish by (0.524, 0.586) was on screen (the user saw it) but turned down:
  area 820-1558, fill 0.58-0.62, ring saturation only 84-85 (a dimmer glow over that water). The
  finder now also takes a ring of 70+ when the blob fills 0.53+ of its box. The same day the user
  saw the map 2 fish by (0.430, 0.474) on screen while the macro reported none.
- **Proof level-up**: fishing in this dungeon levels up an item the game calls "the proof" (the
  user, 2026-11-23). After a catch the game can show a line of talk such as "Leveled the proof
  14 -> 15!" over the field, which waits for a tap. In the scheduled run of 2026-11-23 it came
  right after closing a catch card on map 1; the macro walked behind it for ~8 minutes (area map
  unreadable), skipped map 1's second chest and only tapped it away at the exit.
- **Bait jars**: the user sets bait at a shrimp icon and the jar fills in about a day. Standing
  by the jar shows a round bubble with a jar icon (2026-11-18); the party pulls it up (~2 s),
  then "You've caught a total of N fish." (maybe a catch card first).
- **Hold error** (2026-11-25 run): after a sparkle stop's look-around (a step left, two right) the party stood ~0.02 right of where the path
  followed it, so the next stairs' first flick missed and the chest after them was ~0.013 out of range of its "!". Holds also
  end 0.01-0.02 short or long of their target on their own (map 1 stairs 0.383, map 2 stairs 0.556 took 2 tries).
- **Misses seen**: a missed flick left the party a street above a chest (2026-11-15); the exit
  sign showed only a moment after the party stopped and was lost by the holds into the street's
  end (2026-11-15).
- **The Abyss**: drawn zoomed out, so its "!" is small (a smaller bubble template). Its chest step
  once met the boss's question first, and a "!" tapped then was a travel point outside
  (2026-11-16). After the boss, back outside, a "Travel to <place>? No / Yes" box came from a "!"
  next to the party (2026-11-16): the macro answers No.
- **Spare-key runs 2026-11-27**: three "no fish in view" misses on maps 1 and 2, each because a
  random battle started just as the macro looked, so the fish was hidden by the battle screen
  (the macro now fights it and looks again at the same spot). Run 2 took four stairs about 0.005
  off their data spots (map 1: 0.432 -> 0.428 and 0.383 -> 0.388; map 2: 0.411 -> 0.416; map 3:
  map 3's 0.415 -> 0.420 was a mistake, see above).
- **Overshoot on map 2, fish 2 (2026-11-27 test run)**: a battle cut a walk in a dark scene, no walking frame showed before
  the battle's flash, so the walk counted as 0 ms and the whole distance was walked again: the party ended at x 0.558 against
  the fish at 0.524 (0.034 past). The party stops about 2 s before the flash, and in the dark scene it started about 1.4 s
  after the hold began, so the walk is now estimated as the time up to the flash less those two. The same 0 ms miscount
  happened 3 more times (map 1 jar, map 2 fish 1 twice), harmless there as those walks ended at a wall. The area map read
  after the battle once showed no party marker; it is now looked at a second time before falling back.
- **Chest 2 on map 2 (0.428, 0.697)**: the last short walk (820 ms) moved the party only to 0.413; a read of the area map and
  one more step found it. A chest at a street's end with no "!" now gets one short walk into the wall and another look
  before the look-around. Map 2's stairs down on the first street were taken at 0.550 (data 0.556, now 0.550); the
  other 0.556 stairs (third street) are not measured yet.

## Fallbacks left

See [fixed-paths-audit.md](../../../fixed-paths-audit.md). Stairs that miss their data spot by about
0.005 still take the stairs fallback offsets; a fish or sparkle not found on its stored spot is
reported.

## Open questions

- The other 0.556 stairs on map 2 (third street) are not measured yet.
- Fish icons that never had a fish (map 2 stub at 0.476, map 3 at (0.483, 0.642)) are left out; two
  runs only.

## History

Dated run notes, newest first (the facts above hold the lasting findings; superseded notes were cut).

### No sparkles since 2026-11-17 (explained 2026-12-23)

The game stops showing T. Black Pearls once 50 have been collected (see the
[wiki facts page](../../external/dungeons/sea-of-ice.md)). A run that sees no light at any of 5 or
more stored stops now makes later runs walk the route without them (`sparkles_recheck` looks again).

### Runs 2026-12-22 (trails 21:20 and 23:04, party 10)

- Exit of map 1 not found at once (23:04): the back and forth had ended against the street's east end (x 0.655), then
  the minimap read 0.646 there, so the walk to the exit (0.615) stopped about 0.009 short and the sign did not show.
  The 21:20 run walked from 0.655 and took the sign at once. The macro now holds into that wall and reads no spot.
- Minimap reads can be about 0.01 off. In the 23:04 run a 0.544 read before map 2's third-street stairs replaced a
  followed 0.556 that was right, and the first flick missed.
- Map 2's stairs at 0.556 stay as they are: both took on the first try from 0.556-0.557 in the 21:20 run. The "taken at
  0.550" lines of the 23:04 run are the retry's aimed offset after a missed first flick, not a measured spot.

### Key run 2026-11-28 (1 red key, party 10)

- All chests and fish were collected; two stairs-data warnings and one stairs fallback came from
  stairs spots about 0.006 off their data: map 2's first stairs were taken at 0.556 (data said
  0.550), map 3's stairs at 0.442 (data said 0.436), and map 2's other stairs down the second
  street at 0.443 (data said 0.445). The data now holds these spots and the paths were generated
  again.
- A stairs try where the party stopped more than ~0.004 off its aimed spot (a battle or a short
  walk) used up one of the 5 offsets (0, -0.006, +0.006, -0.012, +0.012) without testing it. Such
  a try now aims at the same spot again, with up to 7 tries in all.
