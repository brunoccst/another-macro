# Toto Theater World: what the project saw on the phone

Wiki facts: [knowledge base](../../external/dungeons/toto-theater-world.md). Everything here was
seen on the phone on 2026-12-01 (run 1, Very Hard, Red Key, party 10, Secret Factory, hand-driven)
unless it says "not seen yet". Nothing here is a route yet.

## How it is entered

- Era tab Future → label "Toto Theater World" → Very Hard → Red Key (Move). The macro cannot read
  anything before paying the key: the medal count and the shop only show inside.
- The map titles on the phone read "Toto Dreamland - <map>" (Central Theater, Toto's Research Lab, Secret Factory); the Another Dungeon list calls it Toto Theater World. Seen 2026-12-01 (macro run).
- Central Theater (start map): the party starts a little left of the middle with the guide's "!" (How to Play / Mission Book / Toto Medal / Cancel) right next to it and the portal vortex at the far right; the first "!" bubble found from the start spot is the guide's, so walk right first. A guide "!" (How to Play / Mission Book / Toto Medal / Cancel), the
  portal "!" ("Which movie world": Magical Forest / Secret Factory / Cancel, then "Upon entering
  you will not be able to return" Yes/No) and the Souvenir Shop "!" right of the portal. At the
  start the shop sold only the Souvenir Pass (10 medals), so every other item was already bought.
  The user held 14 Toto Medals before run 1.
- Item bar on top: 7 passive items plus the mission book (rightmost). Tapping an item shows its text
  and an OK; the mission book shows "[Mission] ... (Total: n/m)" and an OK.

## Safe zone: Toto's Research Lab (Factory)

- Arrival text "Welcome to Toto's Secret Factory", "Here's your mission!", "Obtained Mission Book".
  The party shows as the leader plus the cat only here.
- Three streets: the top street (the Toto statue), the middle street (the exit door at its far west,
  the glass-orb mission swap pedestal just east of it, then four Souvenir Sam machines), and a lower
  street (the cafe door). A door symbol left of the statue leads into a hall with the scientist
  guide, a big robot and the medal vendor machine; its way back is the door symbol at the hall's
  lower left. A stair arrow at the statue's x leads from the top street down to the middle street.
- The statue ("!" bubble) opens "Select a destination": Secret Factory Northwest, Southwest,
  Southeast (the 4th corner is "Current Location" wherever the party stands), Toto's Research Lab,
  Cancel. All four corners were usable on the user's account at once. Choosing the Lab fades
  straight to the statue street of the Lab. The statue is also the way back after the mission.
- Souvenir Sams: four pink dog machines, each with a hat (red, black, purple, black in run 1). Stand
  in front so the leader is under the machine, then a "!" bubble shows; tap it and the item shows at
  once. Run 1 gave: red hat Toto Medal x2, black Murmur Script x3, purple High Class Scroll x3,
  black Prayer Script x2. No prompt appeared although a Souvenir Pass from a chest was held, so it is
  unclear whether the pass was used. After a Sam's item the next tap dismisses the toast; a toast
  that stays blocks walking until it is tapped.
- Exit: the "!" over the glowing door at the middle street's far west → toast "You can return to the
  Spacetime Rift through here." (tap it) → "Leave the dungeon?" No / Yes (Yes). Then: Voice Guide
  "Mission cleared. Nice work!" → "Obtained Toto Medal x5." → "Back for more, eh?" → black
  "Connecting" → "Congratulations" (counters and 3 halved Badges x1) → "A Gate Has Appeared:
  Obtained White Key." (a White Key dropped; one run is not enough to give a rate) → the Spacetime
  Rift town. About 6 taps from the exit door's question.

## Exploration map: Secret Factory

- A grid of 12 street rows (area-map y about 66 + 29.75 × row), joined by short stair links. The area
  map shifts a few tens of pixels between visits, so read marker and icons relative to each other.
  The extracted row runs and link x's of the first picture are in the project notes, not here: icons
  cover parts of the streets and links, so that graph is incomplete.
- Stairs are ground arrows (down arrow at the bottom of the screen, up arrow in the background). Stand
  on the arrow (0 to 100 px past the leader) and flick: drag x 0.5 from y 0.42 to 0.74 for down and
  from 0.74 to 0.42 for up, 150 ms. The `walk` tool's up/down talks to NPCs instead.
- A new row's arrows only show within about one screen. Walking is slower than it looks on the map:
  count in seconds from a known arrow, not in map pixels.
- Area-map icons (as seen): bag with "!" = chest or Mimic (tap its "!" bubble: a chest gives an item
  banner, a Mimic starts a battle); plain "!" circle = an NPC or event; spiky "!" = an enemy robot;
  triangle = a moving actor; blue spiky arrow = medal spot; gear = warp statue; hand = hologram; the
  "!" robots walk the streets and come at the party; poison mist stands on a street behind the
  party's street (not on the walked one in this run).
- Medal spot (3 shown): the sparkle shows in the scene near the street end; tap the sparkle ("Obtained
  Toto Medal x2" at the first spot, x1 at the second). The mission book counts at once. One blue star
  vanished on arrival without any sparkle (row 6 east end): not collectable, reason unknown.
- Robots: walk into them or let them come; the battle screen appears a few seconds later. The `battle`
  macro won each fight in one turn (about 7 s). Mimic (Level 80): won in one turn, 7 s.
- Chests seen: one at the west end of row 6 (Souvenir Pass x1), one at the east end of row 5 (a Mimic).
- Real gaps: some streets end at a platform edge or crates with another piece of the same row beyond;
  such pieces connect only through stairs elsewhere (row 5 has a west piece and an east piece, joined
  through rows 4 and 6).
- Mission 2 of 2 ended with the Voice Guide "Mission accomplished! The exit to Toto's Research Lab has
  been unlocked." The item bar and minimap hide for a few seconds after it.
- Menu on the field: Party / Food / Quit / Other. Quit leaves the dungeon (never used by the macro).
- A walk-back worked by this order: row 5 west piece, down arrow, row 6 east, up arrow, row 5 east
  piece west end, up arrow, row 4, up arrow about 3 s from it, row 3, up arrow, row 2, statue.

- Weeds block streets in the Secret Factory (seen 12-01, the middle of rows 2 to 4 around x 0.45): the
  party stops in front, a "!" shows above a patch of glowing blue weeds, and tapping it asks "Use T.
  Toto's Sabre to cut the weeds?" (No / Yes). Yes clears them for the rest of the run, at no cost. The
  area map shows nothing there, so a stalled walk at a spot with no visible gap means weeds. A chest at
  a street's end also showed a "!" on the same spot (Gold Lump x4 seen in the row 4 pocket).
- The macro answers such questions by the phrases in `game.yaml` `blockers:` (12-02): "cut the weeds"
  was read on the phone; "blow away" (Handy Fan, poison mist) and "firework" (guards, rubble) are taken
  from the wiki's item list and NOT seen on the phone yet: the exact question text is still to be noted
  the first time one shows (the run log says "a \"!\" where the walk stopped: ..." for a question no
  rule matched).
- Wiki Factory legend: cats, wood, hologram, poisonous mist and strong poisonous mist marks; no gate or
  switch is listed (external page).

## Not seen yet

- The Forest as a whole, Horror fights, hologram, "open chests" and "defeat Mimics" missions, the
  mission swap machine, buying anything with medals, the Pro Toto Watch, hidden one-time items.
- Whether the Sams need the Souvenir Pass; whether the other missions' exits behave the same.

## Area map street colour (seen 2026-12-02)

The area map's street grey changes tint from look to look: measured saturation on the Secret Factory streets was 17 to 32 (hue about 100). A street mask limited to saturation 25 lost whole rows (two of eleven) and the party looked stranded on a short piece. The reader now accepts saturation up to 48.

## Warp statue at the Factory's north-west corner (seen 2026-12-02)

The walk by the live map ends about 0.013 of the map's width short of the statue (the street as read starts there), and the statue's "!" only shows when the party stands close: a push of about 2 s further west brought it up. The "ask" step now pushes toward the exit when no "!" shows.

## Mission swap machine and the second Lab visit (seen 2026-12-02)

- The machine in the Lab (west of the exit door's street, a "!" over it) opens the Voice Guide: "Here, you can swap out the mission you received for a new one. What'll it be?", then a box "Spend 5 Toto Medals to swap missions? (Currently held: x24)" with Swap and Cancel. Cancel closes it, nothing is spent. It was never confirmed; what a swap offers is not known yet.
- Walking west along the Lab's lower street from the arrival point runs into this machine; the macro's old exit path (west 3390 ms) opened its box. The user wants swapping left alone for now and made a parameter later (the user picks which missions may be swapped). Not built.
- Medals held after the first Factory visit: 24. The mission book still read "Find Toto Medals at 2 areas (Total 0/2)" after the discovery passes, although both blue stars had left the map: reaching the star's spot alone does not count; the sparkle in the scene has to be tapped (not yet confirmed on the phone).

## Factory street graph facts the live reader needs (seen 2026-12-02)

- Row 5 (area-map y about 0.466) is three pieces: west (x 0.353 to 0.445), middle (0.471 to 0.617) and a short east stub (0.634 to 0.651). The party arrives at the west end of the middle piece. The icons sitting in the gaps make the live reader see one street.
- The way from the middle piece to the west piece: down at x 0.479 to row 6, west, up at x 0.439.

## Medal spots are the hand icons (the user, seen on the phone 2026-12-02)

- The three active medal spots of a Factory run show as white hand icons on the area map. The blue star icons are not the spots (the macro followed them first and never got a medal).
- At a spot's street end a blue sparkle shows in the scene; tapping it gives "Obtained Toto Medal x1" and the mission book count goes up (0/2 to 1/2 at the first spot, same day). Its hand leaves the map afterwards.
- A hand may be reachable over open streets, or behind a blocker: poison mist (Handy Fan, walk into the cloud), grass or trees (Sabre), or nothing at all. Clouds are not tied to hands. Plan over open streets first and use an item only when a walk is blocked.
- First spot found: the west end of the second-lowest street row, reached from the south-east corner statue by going down one stair, then west along the row (a cloud stood on it, cleared by the Handy Fan).
- A guard robot with a "!" walks the south rows (seen once; it was gone after one tap on its "!" without a fight screen: not understood yet).
- Later item (the user, 2026-12-02): swapping missions becomes an option chosen by a parameter, with the user choosing which missions may be swapped. Not now.

## Area map icons with an exclamation mark (user, 2026-12-02)

- A lone exclamation mark: an area that is blocked and needs an item to open (the Fan, the holograms).
- A sack with an exclamation mark: a chest with items.
- A triangle with an exclamation mark: a chest that is really a mimic (an enemy).
- A star-like icon with an exclamation mark: an in-field enemy that starts a battle when approached. With the bomb item owned, the bomb is used and the enemy is killed at once.
- Not yet checked against live screens; confirm each when first seen.

## Factory row 6 east gap (user, 2026-12-02)

- On the middle street of row 6 the party cannot go right past about x 0.59 (a street gap, just before the stair at x 0.61). The hand on the east end of row 5 is reached the long way: left and down at the first junction, right and up at the first junction, left and up at the first junction, then right to the hand.
- The user's red rectangles are rough references, not exact sizes. Positions in the dungeon data are read from them and corrected with live runs.

## Medal sparkle at a street end, mission finished (seen 2026-12-02)

- A hand icon sits at a street's end on the area map. The blue sparkle shows in the scene only once the party stands at the very end of that street: about 1.5 s of walking (0.04 map units) past where the map marker shows the party. Tap the sparkle then: "Obtained Toto Medal x1".
- The mission "Find Toto Medals at 2 areas" ended at 2/2 with the second medal. The Voice Guide then says "Mission accomplished! Nice work! The exit to Toto's Research Lab has been unlocked." The scene fades to white once before it shows. Two medals were enough: the third hand (west end of the middle street of row 6) is not needed for the mission.
- Walking speed on the area map is about 0.027 map units per second.
- The hand on the west end of row 6 sits where its icon overlaps the white street line; the icon matcher at its old threshold (0.88) did not see it. The threshold is now 0.82 (to confirm on the phone).
- Route to the east hand from the north-east statue corner: down the stairs at x 0.61 (row 3 to 4), east, down at x 0.643 to row 5, east to the end.

## Hand icon matching (seen 2026-12-02)

- The whole-icon hand template scored only 0.76 to 0.81 on a hand sitting on a street line, against about 0.85 for the "!" circle icons. A template of just the white palm scores 0.89 to 1.0 on every hand and at most 0.82 on anything else on the map; it also matches the app's round buttons at the right edge (x above 0.88), which the macro ignores. The macro now uses the palm with a threshold of 0.86 (to confirm on the phone).

## West hand collected, and what the live run showed (seen 2026-12-02)

- The palm template found the west hand (spot x 0.464 on the middle street of row 6 west end). The route from the north-east statue corner: down at x 0.610 and x 0.643, then up at x 0.569 and west to 0.464.
- Arriving at the spot's x (party 0.463), no sparkle showed. After walking left another 1.5 s the blue sparkle appeared at the party's left; tapping it gave "Obtained Toto Medal x1" (the third medal; the mission was already complete at 2/2, so extra medals still count as items).
- The macro dropped the spot from its list once the party stood on it and never searched for the sparkle: the discovery step must keep pushing west at a street end and look for the sparkle before giving up (not done yet).
- Still not mapped: blocked "!" areas (Fan/holograms), the chests and mimics, the in-field enemy icons, the guard robot, and the other icons on the north rows. The first Factory visit ended before they were visited.

## Hologram mission: the lone "!" icons (seen 2026-12-02, run 2)

- Hands are the medal spots in a hologram-mission run too (the east hand gave "Obtained Toto Medal x1" and its sparkle stood by crates at the street end).
- A lone "!" icon at the east end of row 5 is a machine with a book on top; its "!" says "There is no response. It appears to be damaged." The mission "Find 1 undamaged hologram" needs one machine that reacts differently.
- The user says: not every lone "!" icon is a machine (some are blockages that need an item, like weeds or trees, cut with the Sabre); only 3 or 4 are holograms, one per quarter of the map (north, south, west, east); nothing tells them apart, so each is tried until one lights up and says something else.
- The area map showed 10 lone "!" circles in this run. A match on the disc only (street behind it left out) finds all ten.
- A guard robot with a "!" stood on the row 4 street; tapping its "!" made it vanish without a battle (the bomb item, as the user said for in-field enemies).
- The macro now visits the lone "!" icons one by one in a hologram run, taps each "!", logs the answer, and stops at the mission's "accomplished" (to confirm on the phone).

## Lone "!" positions, run 2 (seen 2026-12-02)

- Area-map positions (fraction of the screen, x then y, read from the picture; the map shifts a few tens of pixels between looks) of the 10 lone "!" circles on the Secret Factory map of run 2: (0.438, 0.134), (0.553, 0.273), (0.365, 0.434), (0.504, 0.434), (0.659, 0.456), (0.341, 0.521), (0.504, 0.562), (0.610, 0.564), (0.431, 0.725), (0.561, 0.844).
- Kept to compare with the next runs: whether the icons (and which are holograms) stay in the same place from run to run is not known yet (the user thinks they stay, maybe not).
- The one at (0.659, 0.456) (east end of row 5) is a machine and said "damaged".

## A lone "!" that is a tree (seen 2026-12-02, run 2)

- Somewhere in the Factory a lone "!" stood before glowing blue trees: "Use T. Toto's Sabre to cut the tree?" (No / Yes). Yes cleared the tree for the rest of the run at no cost and showed a stair down behind it. The profile's blocker rule lists "cut the weeds" only; the hologram step answers "cut the" questions itself.

### Hologram search, first live results (2026-12-02)

Lone "!" icons tried in the Factory so far: one answered with the weeds question (Sabre), one with the tree question (Sabre), one with "There is no response. It appears to be damaged.", and one had no "!" in reach. None was the working hologram yet; the search is still going. The search loop had a budget of 20 steps that failed walks also used up, so it ended before all icons were tried; for the hologram search the budget is now 80.

### Hologram mission solved, and leaving (2026-12-02)

- The working hologram was the lone "!" icon at the bottom of the Factory's area map (about x 0.56, y 0.855 on the map, the last of the icons the search visited). Pressing it did not say "damaged": it showed the mission book at 1/1. Other icons visited: a damaged machine twice, a weeds blockage and a tree blockage (both asked to use the Sabre), and one with no "!" in reach.
- Back in the Research Lab the exit door glowed. Its "!" sits beside the mission swap machine's "!": the machine asks "Spend 5 Toto Medals to swap missions?" with Swap / Cancel (always Cancel). The door's "!" (screen x 0.59, y 0.28 when the party stands in front of it) says "You can return to the Spacetime Rift through here", then "Leave the dungeon?" Yes.
- After Yes: "Mission cleared" and 5 Toto Medals, then the guide's spell raised a character's Shadow by 1 ("<name>'s Shadow has raised by 1!"; the Light/Shadow gain is announced as a line here), then the Congratulations screen (rewards that run: Gold Lump, a PWR+/SPD Halved Badge, a Hecatoncheires Codex), then the party is back at the Spacetime Rift.

### Souvenir Shop (seen 2026-12-02)

- Central Theater: the shop is the stall with the chef-like mascot right of the portal (its "!" bubble over the stall). The "!" opens the Souvenir Shop screen: "Welcome to the Souvenir Shop" (tap), then a list with one item, the Souvenir Pass, Held 0, "Allows you to get rewards from souvenir vending machines. Disappears when you Quit or Clear.", Required Materials Toto Medal x 10 (held count shown), and an Exchange button at the lower left (screen about x 0.26, y 0.88). The X at the top right closes the shop.
- The app asks the user on the phone before the Exchange tap (a spend); the question moves to a notification when nobody answers, so a macro buying the Pass stops there until the user allows it.
- The Pass only lasts for the run (it disappears on Quit or Clear), so it is bought once per run.
- User 2026-12-02: Toto Medals are not real currency, so the macro may buy the Souvenir Pass with them (an exception to the no-spending rule). The phone connector (Claude's own taps) still asks the user before an "Exchange" tap; the macro's own taps are not expected to go through that question (to be confirmed by the first run of the shop step).

### Souvenir Sams without the Pass (2026-12-02)

- The four Sams stand east of the swap pedestal on the Lab's middle street; the hats this run, west to east: red, purple, black, purple. A "!" shows over a Sam only while the party is within about a screen width of it, and not over a Sam already used; the party walks to the machine by itself after the tap. The camera follows the party, so one 700 ms walk step moves the view by hundreds of pixels: steps of 250 ms are needed to catch each "!".
- Without a Pass: the red-hat Sam gave Toto Medal x2 and the black-hat Sam gave Murmur Script x3. The two purple-hat Sams showed no "!" (nothing on tapping the machine), probably because the Pass is needed for them, not confirmed.
- A walk east past the Sams ends at the hall with the scientist guide (a different scene). From there the exit door is reached again with a long walk west (the street ends at the door).

## East hand: the sparkle stands far past the map marker (seen 2026-12-02, night)
- On the east hand (east end of the fifth street row) the party stops at a steel tower where the map marker meets the hand; the street goes on past it. The sparkle stood by blue crates about 3.5 s of walking further east, and showed first at the screen's right edge behind the app's round buttons. Walking 1.5 s was not enough.
- The sparkle there looks blue-white on a dark blue background, not green-white: the star finder's colour ranges were widened (core hue up to 115, glow up to 125).
- The party can stand right at the crates and hide the sparkle: a short step back west shows it. Tapping it gave "Obtained Toto Medal x1".
- The macro's search now walks up to six steps toward the street's end, then back the other way (to confirm on the phone).

## The shop's "!" is not the nearest one (seen 2026-12-02, night)
- Run with the shop step: from the spot after walking right, the nearest "!" was the portal's ("Which movie world"), not the shop's, so no Pass was bought. The step now cancels a "!" that asks something else (portal, guide) and steps right, then left, to make the next bubble the nearest.
- The Pass is lost on Clear, so each run buys it again.
- A sparkle far from the party (seen at the screen's right third) is not picked up by a tap: the tap did nothing until the party stood beside it. The macro walks toward the sparkle in short steps until it is close to the party, then taps.

## Sams without the Pass, and the result screen (seen 2026-12-03)
- A Souvenir Sam talks for three lines ("I'm Souvenir Sam", "hold up your pass") and then says "Oh? It looks like you don't have a pass yet. Come back when you have one": nothing is given. The Sams give items only with the run's Pass.
- The exit door's "!" shows only at the west end (a Sam's "!" can be the nearest bubble a little east of it); the door says "You can return to the Spacetime Rift through here", then asks "Leave the dungeon?" (Yes). Mission cleared, the medals line, then the Congratulations screen with the Light and Shadow totals (412 and 95 that night) and, on some runs, the Another Bonus line.

## Walls the area map hides (seen 2026-12-03, Secret Factory)

- The area map draws some street pieces joined where the game has a wall: the party stops short (seen at the west end of the second street, x about 0.418, and at the east end of the lowest street, x about 0.435). A walk toward a stair there looks stuck for about 90 s before the run learns the wall.
- Walls are per map and are forgotten when the map changes. When the cut street does not change the plan, the plan's first stairs are marked out of reach from that spot and left out.

## The "Open 2 chests" mission (seen 2026-12-03)
- The mission book can say "Open 2 chests Containing items" instead of the medal search. The exit stays locked until both chests are opened; a run seen that day stopped there and the user opened them by hand.
- The macro reads the book, then visits the sack icons of the live area map one by one (a discovery, reported in the log and the run outcome) and opens the "!" at each, checking for "Mission accomplished" after each spot. Not yet seen working on the phone.

## Lab layout at the exit (seen 2026-12-05)
- West to east in the Lab: the mission swap pedestal, then the exit door (its "!" shows when the party stands under it, about the middle of the screen), then the four Souvenir Sams further east.
- With the mission done the voice guide at the pedestal says "You've already completed your mission? Hot dog!" and the door glows open. A walk west ends left of the pedestal, where the nearest "!" is the pedestal's: from there a walk east of about 0.8 s (a 0.6 s hop was too short on 12-05) puts the party under the door. The door says "You can return to the Spacetime Rift through here", asks "Leave the dungeon?", then "Mission cleared" with 5 Toto Medals and the Congratulations screen (417 and 97 that day).
- The Factory's second medal spot was found by a second search after the first pass ended with the area map unreadable (the fix in the macro searches again when "Mission accomplished" was not seen).

## Mission book and locked door (2026-12-06)
- The mission book is the rightmost of the 8 item-bar icons (x about 0.317 to 0.684, 0.052 apart, y 0.082). Its box starts "[Mission]" and ends "Total n/m"; the words type out, so a read has to repeat itself before it is trusted. Other items' boxes can also contain "medal", so only a box with "[Mission]" and "Total n/m" is the book.
- A run missed one of the mission's items because a spot was marked done without a pickup banner and the required count was never read. The book's count is the truth after every item.
- The locked exit door says "A path leading to the exit. Clear the mission to unlock it." The pedestal's talk starts "Toto's Voice Guide Hey there! Here, you can swap out the mission...". The two "!" signs were seen about 0.08 apart (door x about 0.39, pedestal about 0.47 with the party at the west end), so a "!" is told by its words, not its place.
- Phone check 2026-12-06: the door's "!" is about 0.27 of the width east of the pedestal's, both at y 0.28. The pedestal talks in a bottom box ("Toto's Voice Guide", swap question, Swap/Cancel); the door talks in a top banner without a name tag. The book reads "(Total: n/m)"; the area count in its text can be misread by OCR, so the need is taken from the total only.
- 2026-12-06: a mission of 3 medals ended 2/3 because the third hand icon was never matched by the icon finder (threshold 0.86). The medal's sparkle sat at the right end of the middle-low street (row y 0.661, x 0.532 to 0.662, party marker about (0.66, 0.66)); walking right about 700 ms past the map marker and tapping the sparkle at the party's feet gave "Obtained Toto Medal x1" and "Mission accomplished". The macro now, when the book is short and no icon is left in the second search, tries that known end first and then the other street ends not visited, and says so in the run outcome.

## Run end and exit (2026-12-06, from the user's phone run)

- After "Leave the dungeon?" Yes the run is over: the Congratulations screen and the results follow. Walking
  steps of the map must stop at once (they ran on over that screen before).
- The warp statue's "Select a destination" list can already be open when its "!" is not found on the
  screen; the list's words, not the "!", tell that the statue answered.
- The Factory's walk to its exit statue took about 7 minutes on the live area map and stuck near
  (0.559, 0.402); the fixed street graph is used first, the live map is a fallback of at most 2 minutes.

## Hologram spots and run 2026-12-06 (logic pack 0.0.1294)

- The lone "!" icons keep their place from run to run (2026-12-02 and 2026-12-06 read the same positions within about 0.01). What each answers:
  - damaged ("There is no response. It appears to be damaged."): (0.439, 0.144), (0.659, 0.456); (0.561, 0.855) was damaged on 12-06 but the working hologram on 12-02, so the working one changes between runs.
  - Sabre blockages (weeds or trees, cut at no cost): (0.553, 0.273), (0.431, 0.726), (0.504, 0.596), (0.610, 0.596).
  - never answered "damaged" or a blockage yet, the candidates: (0.365, 0.434), (0.504, 0.434), (0.341, 0.521). The 12-06 hologram answered inside x 0.34 to 0.46, y 0.47 to 0.73.
- The run's hologram search took 26 of 35 minutes (two passes, about 11 icons, about 190 looks at the area map) because icons were visited by distance only. The data is `lone_icons:` of the Factory map; the search tries the candidates first and the log names the icon that answered.
- Shop on the start map: the shop's "!" was not found on 12-06 (no log of the screen), so no Pass was bought and the Sams gave nothing. The shop step now steps right and left in turns (up to 8 tries) and logs what each "!" or empty try showed.
- The Factory exit's fixed walk gave up near the stairs at x 0.559, y 0.402 (the live map then did it in 1 min 29 s). Cause not known yet; the log lines of that walk are needed.
- The macro did not open the game: it stalled 2 minutes on an unknown screen with the game off. Dungeon macros now open the game first when it is not in front.

## Stairs at x 0.561 on the Factory exit walk (seen 2026-12-06)

- The exit walk from (0.610, 0.467) climbs at x 0.610, then walks west along the street at y 0.403 to the stairs at x 0.561. Each walk of 0.049 moved the party only about 0.026 (look at 0.584, then 0.557), so the walk needed three looks before the party stood on the stairs; the fourth look flicked up and the look budget of 4 ended right after it, reported as "gave up". The next plan, from (0.561, 0.340), worked: the climb itself was fine.
- The look budget of the discovery walks is now 8, and the give-up line says the last move may have been a climb. Why the walk covers only about half the planned distance at that spot is not known.

## A hand-played run (recording "toto-run-1", 2026-12-06, 3 min 13 s)

- The mission was the hologram search. The player went from the Central Theater to the Factory, took the warp statue's "Secret Factory - Southeast" entry at once (the statue stands at the south-east corner of the Factory) and found the hologram about 20 s later: 4 climbs up from the lowest street (stairs at about x 0.594, 0.643, 0.602, 0.561), then one tap on the machine's "!" on the second-lowest street row that has a gap (y about 0.595), a little west of the last stair. The machine then showed a hologram figure, the book said "(Total: 1/1)" and the guide said the exit to the Lab was unlocked. A poison mist stood on that street behind the machine.
- Position read from the climbs and the hold lengths (about 0.027 map units per second), not from an area-map picture (the recording saw no area-map view): about (0.50 to 0.56, 0.58 to 0.60), the lone icons at (0.504, 0.562) / (0.504, 0.596). The 12-06 macro run listed (0.504, 0.596) as a Sabre blockage, so what an icon answers changes between runs, as (0.561, 0.855) did on 12-02 and 12-06. The hologram is one per quarter of the map, so the search can stay inside the quarter the party starts in.
- The quickest way found: the statue's list is the fast travel (a corner right away, no walking from the portal); the whole Factory part took about 50 s (the 3-minute run in total, the Sams and the exit included).

## Recorded legs and timings of the hand-played run (2026-12-06, read from the gestures of "toto-run-1")

Times are seconds into the 193 s run; "hold" = a drag held in place (the walk), "flick" = a quick drag up or down on a stair arrow.

- Central Theater (17 to 52 s): hold right 2.0 s, tap the shop's "!", Exchange (the Pass), the shop's X, hold left 0.9 s, tap the portal's "!", Secret Factory, Yes. Gaps between moves 0.4 to 1.5 s.
- Lab, first visit (52 to 72 s): taps through the welcome, reads the book, hold right 2.8 s, flick up, statue "!", the list's "Southeast" entry (the list is the fast way: no walking from the portal).
- Secret Factory (72 to 125 s), one area-map look at the start (the player opened the map to find where the hologram was; the recording saw no map view, so the look is not in the picture data): hold left 1.0 s, flick down, hold left 1.8 s, tap a guard robot's "!", hold left 1.9 s, flick down, hold left 1.9 s, tap the machine's "!" (the hologram), the book counts 1/1. Back: hold right 1.9 s, flick up, hold right 3.3 s, flick up, hold right 1.0 s, tap the statue's "!", the list's Lab entry. The flicks were two down and two up, so the machine lies two stairs below the south-east statue; another thread's reading of the same run was four climbs up to y about 0.595. The macro's recorded walk uses the first reading (the bottom lone icon at about x 0.56, y 0.855); a phone run tells which is right. The working machine can change between runs (the user looked at the map to find it).
- Lab, second visit (131 to 158 s): flick down (the stair at the statue), then west in holds of 0.74, 0.42, 0.35, 0.40 and 0.8 s; each hold ended with a "!" tapped: four Souvenir Sams (Murmur Script x3 twice, Gold Lump x3, Toto Medal x2; one banner tap each), then the exit door's "!" and Yes. The pedestal's "!" was never pressed.
- Mission done, Toto Medal x5, back at the Rift: 158 to 193 s.
- The macro's 12-06 run took 35 min: about 190 area-map looks and 11 icons visited, the corner always north-west, the Lab street walked three times. The macro now takes the recorded legs (another-macro #291) and uses the live search only as a reported fallback, limited to 240 s a pass.

## Warp statues and the item bar (seen 2026-12-06, macro run on the phone)

- The Secret Factory's area map shows the four warp statues as gear icons at the street ends: north-west (x 0.341, y 0.272), north-east (0.569, 0.272), south-west (0.415, 0.724), south-east (0.659, 0.724). The statue's list names them Northwest, Northeast, Southwest, Southeast, and "Current Location" for the one the party stands at. The recorded south-east walk (left 1.0, down, left 1.8, down, left 1.9 s) fits these numbers: it ends on the lowest street at x about 0.56, where the bottom lone icon stands.
- The item bar on top (8 items, the mission book rightmost at x about 0.684) shows after the area map closes and hides again a few seconds later; a tap on it while hidden opens nothing.
- A medal run seen live: Central Theater took 37 s, the Lab arrival 17 s, the corner walk to the statue 7 s; then the live search took over 20 minutes for 1 of 3 medal areas (the user's hand-played hologram run needed 53 s in the Factory). Medal missions have no recorded walk yet.

## Hand-played medal run, 2 areas (recorded 2026-12-07, "toto-run-2")

- Whole run 214.8 s (the Factory part about 100 s). The user entered the Factory from the Southeast statue, opened the area map at 64.7 s (3 hand icons showed), took the first medal at 86.7 s, then hopped to the Northeast statue at about 108 s and took the second medal at 138.3 s. Back to the Lab by statue at 157.8 s; Sams from about 164 s; the pass items at 186.8 s.
- Walks between statue and medal were short holds (0.5 to 2.3 s, a few of 3.7 to 3.8 s) with one flick each. A second map look at 91.7 s showed the remaining hands near (0.46, 0.46) and (0.66, 0.39).
- Missions are assigned at random (user, 2026-12-07), so one recording per mission type cannot be planned for; medal walks go by the hand icons on the area map.

## Weeds stopped the medal walk (phone run 2026-12-07)

- From the Northwest statue entry the walk right along the top street stopped at x 0.551 in front of the weeds (the blockage at (0.553, 0.273) above): each look planned the same walk and the party did not move, for 8 looks twice. A "!" showed above the weeds; pressing it asks to cut them with the Sabre. This is also the likely cause of the 12-06 loop on the third medal.
- The user (2026-12-07): the first Factory map is always entered at the same place, so no area map look is needed to start; medal spots move, so one look is still needed to read the hand icons.

## Chests, mimics and map icons (the user, 2026-12-07)

- Chests can be collected on every mission, not only on "open chests" missions: a medal or hologram run can still pick up all chests.
- The area map shows chest, mimic and blockage icons only while the party holds the Pro Toto Watch. A sack of money with an exclamation mark in the middle is a chest. A triangle with an exclamation mark is a mimic, but the same icon can also mean a blockage, for example the purple cloud in the Secret Factory. A triangle is therefore not a chest and must not be walked to as one.
- Planned use: an option to collect every chest that is not a mimic adds the sack icons to the stops of the one planned route, next to the mission targets.

## Hand-played 2-area medal run from the Lab ("toto-run-3", recorded 2026-12-07)

- From the Lab's statue to the end of the run: 173 s. Timeline (seconds from the recording's start): statue ask at 12.7 (Northwest entry), area map opened twice at 20.5 and 22.0 (no walking before it), Northeast statue entry at 24.6, first medal at 41.5 (about 17 s after the Northeast arrival: walks of 2.9, 2.3, 0.9 s and short taps), Southeast statue entry at 59.2, second medal at 85 (about 26 s after arrival: walks of 1.0, 1.5, 3.5, 3.6 s), statue back to the Lab at about 106 to 110.
- The user took the Northwest entry first only because the macro's first area entry is always the first one offered; from there one look at the map was enough to see the medal icons and to hop to the nearest statue instead of walking.
- Sams from 120 s: Prayer Script x2 at 122, Murmur Script x3 at 128, Gold Lump x2 at 135, exit door "Yes" at 146.9, Toto Medal x5 at 151 (the last Sam's reward), then the closing screens (dungeon items banner at 163) and two taps (165 and 169) to leave.
- Whole Factory part about 80 s with two statue hops; the run played here needed no fight.

## Hologram walk stopped short (phone run 2026-12-07)

- The recorded walk from the Southeast statue ended with the party at about (0.570, 0.854), just right of the bottom lone icon at (0.561, 0.855), and no "!" showed; the live search then stood at (0.570, 0.854) again with the same result. The machine's "!" shows only when the party stands within a short step of it. After a walk the macro now takes up to six short steps (two left, then four right) with a look after each before it calls the icon out of reach.

## Lone icons seen in the phone run 2026-12-07 (hologram mission)

- With the exact last walk (within 0.005) the party stood at x 0.502 for the icon at 0.504 and the "!" showed at once.
- (0.504, 0.596): a tree (Sabre question). (0.504, 0.467): a tree, not seen before. (0.341, 0.532): the "!" was pressed and nothing was read, answer unknown (mission stayed 0/1). The bottom icon (0.561, 0.855) never showed a "!" when the party stood at 0.570; it was tried only before the exact walk existed.
- A walk that stopped in front of a chest's "!" pressed it and picked the chest up (Medium Class Scroll x4); the weed rule's press also collects chests that stand in the way.
- A walk to (0.365, 0.467) from (0.418, 0.530) did not move the party at the street's stair x 0.398 for several looks (cause not found).
- The 4-minute limit of one hologram pass ended the search after 4 icons; the walks between icons cost 30 to 60 s each.

## Why Toto is planned from icons (the user, 2026-12-07)

- The Toto Theater World area map draws icons for the things to collect (medal hands, chests, lone "!" machines and blockages), so its macro reads the icons on the area map, keeps the ones the mission needs (plus chests when the option is on), plans one route and walks it. This differs from the fixed-path rule for ordinary dungeons.
- Dungeons whose area map shows only exits and entrances, not collectibles (for example Dogma Tower), keep fixed pre-mapped paths. Icon-driven planning does not carry over to them.
- What may carry over: a run that picks up from wherever the party stands (read the map title, then continue from there), where the dungeon's data lets it.
- The user (2026-12-07, corrected): the icons keep their places from run to run; what changes is the reward (the same chest can give different items) and which hologram works (one can be broken in one run and fine in the next). Stored icon spots and fixed legs to them are therefore fine, but each run still reads the map to see which icons are present, and a hologram is never skipped for good because it was broken in an earlier run.

## Legs that repeat become fixed-leg candidates (2026-12-07)
- The user asked that a path the macro plans again and again becomes fixed. The macro keeps, in its store (app-private, per macro), the last planned leg for each map, kind (hologram, chest, medal) and start spot. A leg that comes back identical (same spot, same moves) in 3 runs in a row is reported as "ready to fix: ..." in the log and the run outcome. A different leg from the same start resets the count. Nothing is added to the data automatically: the user or a thread adds the leg by hand. Needs the app build that has the store (macro-forge #43).

## One look for every icon kind, chests in the same route, nearest statue out (2026-12-07)
- With the option `all_chests`, a look at the area map reads the mission's icons and the chest icons (sack with "!") from the same picture. The chests join the mission's spots and the route takes whatever is cheapest next; once the mission is done only the chests are left. Mimic icons (triangle) are never read. The hologram mission's recorded walk (no area-map look) does not collect chests: its way back to the statue is kept for the exit.
- The Factory exit now goes to the warp statue with the shortest walk from where the party stands (all four statues list the Lab; not yet seen on the phone from the north-east and south-west statues), and the run outcome says when it was not the north-west one.

## The stair at x 0.398 on the Factory's middle street (2026-12-07, phone)
- From (0.418, 0.531) the party did not move left, so the planned route to the icon at (0.365, 0.467) (left to the stair at x 0.398, up, left) looped through 19 area-map looks in one minute until stopped. The macro now leaves a spot after two failed walks when no statue shortens it, and says so in the run outcome. Cause of the blocked way is not known yet (a pillar at the screen's left edge was in view).

## The Factory's middle street stops at x 0.418, not 0.344 (2026-12-07, phone)
- On the row at y 0.531 the party stops at x 0.418 when walking left, though the stored street runs to 0.344. The icons at (0.341, 0.532) and (0.365, 0.467) lie beyond that stop, so the walk that "trusted" the street's end counted the first one as reached and the hologram try found no "!" there. A final walk to an icon now ends with a look at the area map, so a wall the street data does not know is seen. Their real way in is not known yet (the stair at x 0.396-0.398 left of the stop).

## Recording "toto-holo": all holograms by hand (2026-12-07, 144 s)
- The user played from the Factory's top street through eight lone "!" icons and pressed each; the last one, the bottom icon at (0.561, 0.855), was the one that worked (the same one as on 2026-12-06). Reading the area map at 142 s shows the party on it. Another icon was the tree/blockage kind (the Sabre question appeared at 70 s) and a guard fight started at 44 s. The icons at (0.341, 0.532) (map view at 89 s) and the bottom one were both reached on foot.
- The stored street layout and walk table do not reproduce the recorded holds (the simulation drifted by more than a street at the first stairs), so the walks are not turned into fixed legs yet; the macro lets an icon that worked before win only a near tie (the nearest icon still goes first).

## Known medal legs (seen 2026-12-13)

- Four runs in a row planned the same two Secret Factory medal legs, both reached the spot: from the north-west statue street (0.340, 0.272) to the medal spot (0.660, 0.403), and from there to the spot (0.464, 0.467). They are stored as `known_legs:` in the macro's dungeon data and walked without a map look; the map icons still decide which spots a run needs.
- The leg to the spot (0.520, 0.790) was planned the same too, but the party never reached it (a Guard Drone stopped it at x 0.418, then the walk stalled), so it is not stored.
- Run of 12-13 (21 min 53 s): 99 map looks took 6 min of the 9 min 18 s spent on the medal search.


## The spot (0.520, 0.790) stalls on a different stair each run (2026-12-13, phone)
- Run 1 reached row 0.726 at x 0.455 and then did not move on the stair at x 0.537 (4 tries). Run 2 stopped at (0.354, 0.531) on the stair at x 0.357 (3 tries). Both gave the spot up after about 6 minutes of map looks and the mission stayed 1/2, so the exit stayed locked.
- The south-west statue (0.415, 0.724) lies about 0.2 of path from that spot, so a statue hop after a failed walk is the way round the stalled stairs. Cause of the stalls not found.

## Party standing on the medal icon (2026-12-13, phone)
- Resuming a run with the party on the south-west medal spot (0.536, 0.789): the area map showed the gold party marker exactly over the blue medal icon, so the run read "no party marker" in every look and could not go on. On screen a sparkle ring showed for a moment under the party; a tap on it did nothing. The mission stayed 1/2.

- 2026-12-14 run: a lone "!" at (0.342, 0.338) of the Secret Factory area map was a blockage (weeds), now in `lone_icons`. The medal leg from (0.550, 0.274) to (0.660, 0.403) came back the same in 4 runs in a row (W 0.610, D 0.610, W 0.643, D 0.643, W 0.660) and is now in `known_legs`.

- 2026-12-14 (runs of 13:12 and 13:21): more Secret Factory medal legs came back the same in 3 to 6 runs and are now in `known_legs`: (0.418, 0.532), (0.355, 0.532) and (0.463, 0.467) to the spot (0.520, 0.790). A lone "!" at (0.463, 0.467) was a blockage (weeds), now in `lone_icons`. Known legs ended off target because a blind walk stopped in front of a "!" (weeds at about (0.423, 0.273) on the north-west street; the climb at x 0.520 then stayed on the row): the walk now presses a "!" in front of a failed climb and tries the climb again. The map title after the Central Theater exit "Yes" was read empty four times and the run ended "done" with the party in the Lab: a run still inside the dungeon with no title read now waits and looks about 20 times, then stops with "map title not read".
- 2026-12-14 (run of 16:14): three known legs ended "the climb at x ... did not change the row" with the party 0.005 off the stair x (0.615 vs 0.610, 0.564 vs 0.569) or far short (0.386 vs 0.520). The stairs take the party only within about 0.005. The known-leg walk now corrects x with looks up to 4 times (halved steps after an overshoot, a "!" in the way is pressed when a step does not move the party) and retries a missed climb up to 3 times with a small shuffle either side, as the live walk does. Phone-untested.

## Four Souvenir Sams: one free, three with the Pass (user, 2026-12-14)

- After the mission is finished there are 4 Sam rewards: one is always given, the other 3 only with the Souvenir Pass. The macro must press all 4 machines; a run that logs 3 (or 2) missed one.
- Which of the four machines gives the free one is not known (the 2026-12-02 no-Pass run gave items from 2 machines before the mission was done).
- The exit door's "!" can show before the last Sam was pressed; the macro then answers No and walks back east for the missing Sams.

## Lab layout, fixed Sams path (user, 2026-12-14; corrected by the phone the same day)
- The user first described the Lab as: spawn at the exit door, Sams to its right. The phone shows the opposite order: from the stair arrival the four Sams come first (west), then the door. See "Sam stops, measured on the phone" below; that section is the layout the macro follows.

## Medal spots are the same every run (trails, 2026-12-14)
- The runs of 12-14 (five medal runs, missions of 1 and 2 areas) all listed the same three hand icons on the Secret Factory area map ("3 on the map"): (0.660, 0.403), (0.464, 0.467) and (0.520, 0.790). The mission needs 1, 2 or 3 of them; which ones was never the question, the rest vanish when the mission is done. Where the sparkle shows: east end of the first spot's street, west end of the other two.
- The user (2026-12-14): where the items stay the same from run to run, no discovery; the known path is walked. A medal run now takes the three spots in the fixed order (Northeast statue entry, spot 1, spot 2, spot 3), as many as the book needs, with a stored way back to the nearest statue (spot 1 the Northeast one, spots 2 and 3 the Southwest one). The legs are the ones the live plan repeated in 4 to 7 runs; the last climbs of the way back and the Southwest statue walk are derived from the stored streets and not walked yet. Phone-untested.
- Still varying per run (not fixed): the mission itself, the rewards, and which hologram works. Chest, Mimic and Horror missions have no stored icon spots yet: a run of those still uses the live area map, reported, until their spots are read once.

## Sam stops, measured on the phone (2026-12-14)
- Toto's Research Lab, east to west on the middle street: the stair arrival (the party stands on the stair arrow), then four pink dog-faced vending machines (the Souvenir Sams), then the crystal-ball pedestal, the glowing exit door, and the mission swap machine at the far west. The "!" shows above a machine only when the party is within about a machine's width; pressing it walks the party to the machine and the item banner follows (tap the lower middle to close it).
- Machines are about 0.15 of the screen width apart (one 350 ms hold); the gap between the third and fourth is larger (about 0.25, one 600 to 700 ms hold). From the fourth Sam to the door about 1400 ms. The "!" showed at screen x 0.34, 0.43, 0.38 and 0.45 (y 0.26) after each hold.
- Rewards seen: High Class Scroll x5, Murmur Script x3, High Class Scroll x5, Toto Medal x2 (all four gave, a Souvenir Pass was held).
- This replaces the user's note about spawning at the door and the Sams to its right: the door lies west of all four. The trail 20261214-161433 agrees (hops 400/350/350/700 ms to the Sams, 1400 ms on to the door). `sam_tour:` stores these holds. Phone-untested as a macro run.
- 2026-12-14 phone run (hologram mission): the timed recorded walk from the Southeast statue went left past the first junction (x 0.643) and stopped at x about 0.572 where a figure stands on the lowest-but-one street, so the party never reached the bottom icon (0.561, 0.855); the log still said the machine had no "!". The stored walk is now by stairs: left to x 0.643, down, left to x 0.594, down, left to x 0.561 (the street layout's links), back by the same stairs. Phone-untested.

## Central Theater: the shop walk is 2.4 s right (trails 2026-12-14)
- Seen 2026-12-14 in 4 runs (trail 20261214-182451, 164159, 161433, 123443): after the recorded 2.0 s right, the nearest "!" was not the shop's (the tap read nothing or the portal's question); one 0.4 s step right made the shop's "!" the nearest, and the shop opened on the first try each time. The stored walk is now 2.4 s right, then 0.9 s left to the portal as before (same end spot as the old nudge path). A shop that still does not open on the first "!" stays a reported fallback.
- The "Menu Rewards" text some "!" reads show is the bottom bar read by a full-screen read after a "!" that opened nothing; it is not a tap on the bar (trail 20261214-210258: tap at (0.516, 0.348)).

## The Lab's wiki minimap against the phone data (2026-12-14)
- The wiki places the mission change, the exit and the 4 Souvenir Sams at the west end of the middle row, the statue on the top row above the arrival, and the story NPCs (marks 3 to 9) on the top, right and lower rows. This agrees with the stored Lab layout (arrival on the middle row, the exit's stair up to the statue row at x 0.509) and with the phone-measured Sam stops west of the stair (`sam_tour`, 2026-12-14). Nothing in marks 3 to 9 is needed by a run, so no stops are added for them.

## all_chests uses the stored chest tour (2026-12-14, user request, phone-untested)
- The user wants an option that gets every chest when they choose it. `all_chests` (default off) now runs the stored `chest_tour:` of the Secret Factory first when the party entered at the tour's statue (north-west): one look at the area map, then the stored legs to each sack that shows, an open of each, and the stored leg back to the entry statue; the mission's own tour or search then starts from the statue. A leg that fails, a chest that did not open or a sack not in the tour is told in the log and in the run outcome. From any other statue, or for the "open chests" mission (which has its own tour), the earlier live icon search stays. Other dungeons' macros already collect every chest on their fixed paths.
- 2026-12-15 (user rule: no blind taps): the Lab Sam walk presses a Sam only where its "!" is seen. After each hop it looks up to 1.2 s (fresh frame every 0.2 s), then takes 150 ms steps west twice and east four times (past the stop), looking after each. A used Sam shows no "!", so any "!" in the row is the next Sam; the door's "!" gets No. Both bubble template scores are logged on each miss. A Sam not found is reported in the log and the run outcome. Why: the 12-15 run missed Sam 3 with blind taps while the party moved past it.

### Lab Sams: only the "!" near the stored spot is pressed (2026-12-15)
- A run on 2026-12-15 pressed Sam 3 as Sam 2 and skipped Sam 4: the walk took any "!" in the row. Each stop in `sam_tour:` now has a stored screen x for its "!" (the `at:` value); the walk taps only a "!" within 0.06 of it, shifted by about 0.0005 per ms of west step. A "!" farther away is logged and not tapped; the steps west and east go on, and a Sam still missing is reported.

## A run that begins inside the Factory (trail 2026-12-20 night, phone-untested fixes)
- The run began with the party at (0.610, 0.530), no statue entry. Every tour needed a statue entry and the mission book was unread, so the medals went to discovery (about 5 min on the Factory) and all_chests opened 0 chests, silently.
- The exit's stair at x 0.610 (row 0.337 to 0.272) missed again (also seen 2026-12-15); the "ask" then pressed a Mimic spot's "!" (a reward box) and the destination text was searched blind.
- Fixes: tours start from the located spot (entry "here"), the book is read first, the exit "ask" needs the destination list, the climb retries at x +-0.010, the leg (0.463, 0.467) to (0.660, 0.403) is already stored as `m3>m2`. To see on the phone: where the 0.610 stair stops.
