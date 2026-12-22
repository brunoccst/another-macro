# Toto's Research Lab: the wiki minimap's marks as phone coordinates (user's screenshot, 2026-12-14)

Source: the wiki page's minimap picture of the Lab (marks 1 to 9 over a street sketch; no scale). Marks 1 to 8 are drawn, 9 has no number on the sketch (its inset shows a door-and-arrow mark). Facts about each person: [external page](../../external/dungeons/toto-theater-world.md).

## Conversion

 the sketch's streets are lined up with the stored Lab layout (`macros/dungeon/toto-theater-world.yaml`, Lab map): top row y 0.361 (statue), middle row y 0.499, lower row y 0.640; stairs at x 0.508 (top to middle) and x 0.540 (middle to lower). On the 1280-pixel screenshot the stair at 0.508 stands at px x 650, the stair at 0.540 at px x 685; the rows sit at px y 205 / 295 / 380. So x = 0.508 + (px - 650) / 1094 and y = 0.361 + (py - 205) / 652. The two ends agree with the stored segments within about 0.02, the statue gear lands on the stored exit spot (0.509, 0.361). Marks hover a little above their street: each is put on the street under it. Precision: about +-0.02.

## Marks

| mark | what | street spot (x, y) |
|---|---|---|
| 1 | mission change machine and the exit door (the same spot as 2) | (0.43, 0.499) west part of the middle row |
| 2 | the 4 Souvenir Sams, a row of machines | (0.40 to 0.45, 0.499), matches the stored Sam stops (0.344 to 0.449 on the screen) |
| 3 | robot research staff | (0.45, 0.361) top row, west of the statue |
| 4 | boy (membership card) | (0.485, 0.361) top row, left of the statue |
| 5 | cat-swipe and cat-toy researchers | (0.525, 0.361) top row, right of the statue |
| statue | warp statue (gear) | (0.509, 0.361), the stored exit spot |
| 6 | research staff (special metal detector) | (0.557, 0.499) east end of the middle row |
| 7 | janitor | (0.57, 0.640) lower row |
| 8 | research staff (incinerator) | (0.50, 0.640) west end of the lower row |
| 9 | guard at the cafe door | not placed on the sketch; the lower row's east end (0.597, 0.640) is a guess |
| stairs | top to middle / middle to lower | x 0.508 / x 0.540 |

The party marker on the sketch (an eye symbol) sits at about (0.49, 0.50) next to marks 1 and 2.

A run needs only marks 1 and 2 (the Sam stops and the door) and the statue; marks 3 to 9 are story people and stay unvisited.

## Sam "!" by sight (2026-12-15, phone trails)

- The "!" over a Sam shows only when the party is close, so the Lab macro walks to the middle of the 3 Pass Sams (user design 12-15), presses all 3 "!" from there by sight, then the 4th Sam near the door; fixed holds alone do not give a reliable position (a 150 ms hop moves the scene less than linearly).
- A real "!" at a Sam scored 0.87 on the bubble's inside but was rejected by the bright/dim check, probably because the pink machine behind it is bright; the full bubble scored 0.77 there. Scores along the Sam row are 0.80 to 0.83, east of it 0.56.
- The Lab's own template variant (`field_interact_bubble_core_lab`, band y 0.17 to 0.35) drops the dim check. Still to confirm on the phone.

## Seen 2026-12-20 (trail 20261220-100009)
- Hits score 0.85 to 0.88 on a Lab "!", misses 0.80 to 0.81 (threshold 0.85). A "!" seen for one frame below 0.85 was lost.
- The stair start varies: the stored 750 ms hold ended east of a Sam on 2026-12-15 and right under one (x 0.50) on 2026-12-20. Search hops left the party east of the stored spot, so the stored holds to the 4th Sam and to the door fell short. The search hops are now walked back before each stored hold, and after a press both ways are scanned.
- 2026-12-22 (user): the Sams are found by sight first: from the stair wall west in short steps, look after each (only the Sam beside the party shows its "!"); the stored stops are the fallback (replaced the same day, see "Shorter walk").
- 2026-12-22: the 4th Sam's "!" scored 0.83-0.84 on the inside template at the stored stops (3 of 4 Sams, two passes); the Lab inside template now takes 0.82. Other spots of the band score 0.41-0.55.
- Frames with a best score of 0.82 to 0.85 are saved in the app's debug folder (`lab-near-miss-N.png`) for a template capture.

## Seen 2026-12-21 (phone look for the fixed path)

- Layout of the middle street, east to west: the stair wall at the east end (where the vertical street with the stairs meets it; holding east there moves nothing), a passage north with a statue window, then the 4 Sams in a row (purple, black, green, pink beret), the crystal-ball pedestal, the exit door (a glowing portal with a "!"), and the mission swap guide (a book machine) at the west end. The 4 Sams are on this street, not on the vertical street.
- Walking speed on long holds: about 0.33 of the screen width per second, close to linear. Measured holds west from the stair wall (the party's leader under the machine): purple 3270 ms, black +460, green +450, pink +700, then the exit door +1150. A "!" shows within about 0.25 of the screen width of the leader.
- The 0 of 4 Sams in the evening tests was no detection problem: the runs resumed in the same Lab visit where 3 Sams had been pressed at 17:12 (trail 20261221-171239), and a used Sam shows no "!". The black-beret Sam still showed its "!" at 20:05. The resumed runs also started at the west end (the guide), so a west sweep could not move.
- The holds above were measured with the connector's walk tool (a drag of 0.06 of the screen width). The macro's usual hop (a drag of 0.1) walks about 1.13 times as far: the first run of the fixed path (20:50, logic pack main@19dd7aa) overshot the door to the swap guide. The Lab path now holds the stick like the walk tool.
- Retest 21:03 (main@84b9c97): the stops and the door were reached. Two things failed: the black-beret Sam's "!" was plainly on screen but every bubble template missed it (best scores 0.80 to 0.81), and the door's first words read "You can return to the Spacetime through here." (no "Rift"), so the door was taken for something unknown. A template cut from that Sam's bubble (`field_interact_bubble_sam`) matches it at 1.00 and finds nothing over a used Sam; the door is now known by "return to the spacetime". Tapping the door again opens "Leave the dungeon?" with No / Yes.
- Retest 21:28 (main@5091594): the new template found the black-beret Sam's "!" (0.98) and the Sam was pressed. The door hold overshot to the swap guide again (this note first blamed the Sam press for moving the party; that was wrong: the party does not move, they only turn their backs to the camera, user 2026-12-22; the cause of the overshoot is not known); the door's words were also read as "Spacetim". The street's west end is a wall too (the guide's end): from it, a hold east of 1300 ms puts the party's leader at about x 0.45 with the door's "!" just east of it and the guide's "!" at about x 0.28. So the door is now walked from that wall, and the "!" nearest the party is pressed.
- So the macro walks east to the stair wall first (the start mark, wherever the party stands), then the stored holds west; a Sam that shows no "!" at its stop counts as done when the run resumed inside the Lab (the user, 2026-12-21: Sams pressed by an earlier run stay done in the same visit), and is reported as missed in a fresh visit.

## Seen 2026-12-21 (phone test of the west sweep)

- The Toto's Voice Guide (the mission swap machine, "swap out the mission you received") has a "!" at about (0.46, 0.28), west of the stair. It is no Sam. The sweep pressed it 10 times and never moved on; now it is pressed once, its box closed (the mission is never swapped), and the same "!" is skipped while it drifts across the screen.
- Second test (trail 20261221-192745): after the guide was skipped, 41 steps all saw the guide's "!" at x 0.46 and the run found 0 of 4 Sams. The guide stays in view and scores best, and a look returned only that one match, so a Sam's "!" next to it was never seen. Not proven on the phone (the trail has no party position). Now the guide's "!" is blanked out of a copy of the frame and the search runs again, so any other "!" in view is found; the fallback search walk does the same.
- The `MISSING` line saved no screenshot because the installed app was older than the screenshot API; the logic now saves the last frame itself in that case.

## Shorter walk (2026-12-22, from trails; not yet tested on the phone)

- A full Lab visit took 97 s (trail 20261222-173230). In 5 of 5 runs with the step search, the first "!" showed only at step 9 or 10.
- Sams pressed from one spot: the 08:27 run pressed 3 at the first stop and the 4th at the next stop that showed one; the 10:22 run pressed 2 there, with a third "!" at 0.83 (under the limit of that time). The last Sam's "!" stood at screen x 0.44.
- The door "overshoot" of the 21:27 run was none: the guide's "!" (x 0.40) was pressed instead of the door's (about 0.57). The door is east of the guide, so the "!" furthest east is taken.
- The walk now: stair wall, hold 3270 ms west (3 Sams), about 950 ms (4th Sam), about 1450 ms (door). The 950 and 1450 ms holds are calculated from the measured ones, not measured. The step search and the walk from the west wall are the fallbacks.
- The item box is closed once the field's menu button is back; the field's own "Menu" and "Rewards" were read as more box text.

## Open questions

What is left open is named in the sections above and in the [mapping notes](toto-theater-world.md).
