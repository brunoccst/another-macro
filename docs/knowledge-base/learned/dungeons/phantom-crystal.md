# Phantom Crystal Dimension: what the project learned

Links: macro `macros/dungeon/phantom-crystal.yaml` (its `worlds:` data, steps in `PhantomCrystal.kt`);
wiki facts: [external/dungeons/phantom-crystal.md](../../external/dungeons/phantom-crystal.md); spots on the
phone: [phantom-crystal-icons.md](phantom-crystal-icons.md). Last phone check: 2026-12-22. Everything here comes from the phone and from the user. Read it
before you change this macro.

## How it is entered

Seen live on 2026-11-02: door "!" → "???" tab (glows) → "Phantom Crystal Dimension" → Hard
("Using White Key×1", Back / Skip / Move: never Skip) → Move. The White Key can drop from a finished
Another Dungeon run (10%, also with Skip). Skip on the entry panel would spend a Cat Express Ticket.

## Route per map

Each world has a fixed route in the macro's data; which worlds a run visits varies (below).

### Seen on the phone

Seen live on 2026-11-02: no enemies, no area map; the
bottom bar has only Menu and Rewards. World I (the first room): no chests; the king cat and the
notice board open the paw stamp menu (Cancel); drawer/window/bed are portals (no
confirmation, a white fade). Other worlds: the standard red-and-gold chests (their "!" shows
only when close), one cat with a "!" (a paw stamp), and portals (a "!" on scenery). The Cape:
4 chests (10,000 Git, Medium Class Scroll ×5, Broken Club, Cat Express Ticket ×1-5), a cat,
and a "!" on the stairs out → Congratulations → autosave → the Another Dungeon map. "!"
bubbles are drawn at different sizes per world (scales 0.8-1.35 of the template).

- **Fixed layouts** (the user, 2026-11-24): which worlds a run visits varies, but each world's
  layout never changes: its chests and cats are always in the same places, so each world can have
  a fixed route (no looking around). Run of 2026-11-24 (from a Sea of Ice White Key, 4m41s): world 1
  had only the portal (its "!" at screen (0.64, 0.56) after ~30 s of looking around); world 2 the
  jungle (chests at screen x 0.56 and 0.49 near the arrival, then the walking cat's stamp at 0.67
  and a chest at 0.53 after a sweep, the portal at 0.44); world 3 the World's Cape (chests at
  0.50, 0.63, 0.62 near the arrival, one more at 0.65 after a sweep, the cat at 0.54, no
  Sensationalist, stairs "!" at y 0.24). Screen x only: where the party stood isn't logged yet.
- **Two runs on 2026-11-25** (two White Keys from the daily routine's Sea of Ice runs): both
  visited the same first worlds. World 1 (title read "World I", OCR also gave "World!I" and
  "world r") had only the portal; world 2 was the jungle (3 chests, the walking cat, the
  portal) and world 3 the blue-grey chest world (3 chests, the cat, the portal at the left);
  run 1 then ended in the World's Cape (4 chests, the cat, no Sensationalist, the stairs).
  Run 2 stopped in world 3 with "no way out" 14 s after the cat's stamp: the party didn't move
  for three steps in a row (most likely the stamp banner still open). The titles of worlds 2 and
  later were never read: the run read them only once the field's buttons were back, and the
  title banner hides those buttons, so it was gone by then.
- A run that stops inside the dimension leaves the game there: on 2026-11-25 every later step of
  the daily routine (Underworld, ads, shop ad, inbox, cats) failed on the dimension's screen.

### How a run goes

- Every world: chests show a "!" when the party is close; each cat gives a paw stamp; a portal
  is any other "!". Which portal is taken doesn't matter: the outcome was decided when the key
  dropped. World I has no chests; its king cat and notice board open the paw stamp menu
  (claiming is left to the user).
- Bonus worlds (the Ratle shop, Nuaru Uplands, Izana) move on by themselves once emptied. The
  last straw dummy of a bonus room once moved the party on with no fade the run saw (an autosave
  on arrival), and the run went on in the jungle as "world 2" until it stopped with "no way out"
  (2026-11-16): the run checks the world's title too.
- The Cape or the final world ends it: its chests, then the "!" on the stairs out,
  Congratulations.
- **The Sensationalist** offers a free Treatise/Codex/Opus of the user's choice. Always in the
  Last World; only sometimes in the World's Cape (the user, 2026-11-12; on 2026-11-18 the run
  stopped for them when they weren't there). In the Cape they stand just right of the cat. "!"
  heights there: the stairs out ~0.234 (measured 2026-11-18; the Cape's stairs have no up arrow
  under their "!"), the Sensationalist ~0.26 (from the user's picture, scaled by the cat's "!"),
  the cat ~0.29-0.30. The Cape's cat sits still, so the walking-cat check never took it (the
  user got its stamp by hand, 2026-11-16).

## What the macro's checks are based on

- A world's title or an item banner hides the field's buttons for a few seconds: twice the
  "door" tapped was a chest inside (2026-11-12). "MenuRewards" was read as one word (world V,
  2026-11-12).
- Chest banners can take ~3 s (read at 2 s one was blank, and the run then waited for a new world
  with the banner open, 2026-11-12). With the app's own "AM" badge counted as text, most chests'
  banners were only caught 2-5 s later (2026-11-16). OCR split "Obtained Cat Express Ticket" |
  "x3." (2026-11-16).
- A tap low on the screen left an item banner open in the World's Cape for minutes (2026-11-12);
  a tap on the banner closes it.
- A door's "!" shows only when the party stands close (the water palace, 2026-11-12: walks of
  2.5 s went past it).
- The teal pipe world uses blue-grey metal chests that never matched the red chest template, so
  its chests were walked past (2026-11-12): a second template.
- Full-size template search took a world step ~20 s (2026-11-12): searched at half size.
- Which worlds a run meets varies, but each world's layout never changes: its chests and cat
  are always in the same spots (the user, 2026-11-24). So each world gets a fixed route, picked
  by its title banner (the macro's `worlds:` data); looking around is only the fallback for a
  world with no route yet.

## Fallbacks left

See [fixed-paths-audit.md](../../../fixed-paths-audit.md). A world with no route yet is looked at by
sweeping, reported in the log and the run outcome. A run that stops inside resumes from where the party
stands (see History, 2026-11-26).

## Open questions

- Nuaru Uplands: the real holds between its three cats and from the left wall to the hill cat (stored first guesses; the run logs the wall and nudge lines).
- World II: the holds from chest 2 to chest 1 and on to the portal (first guesses).

- What the dimension's Menu offers (the first stuck run that reaches the last resort logs its words).
- How far one hold moves a "!" on screen (the "nudge moved a "!" from x ... to x ..." log lines).
- The wiki page (shared 2026-12-22) has no area maps: every spot comes from phone runs.

## History

Dated run notes. Newest first.

### 2026-12-22 Restarting inside a world
An opened chest or a taken cat shows no "!" again. A rerun of an emptied world looked for the cat, found the
portal's "!" during its nudges and left the world. World I's title does not show again once the party is inside.

### 2026-12-22 Nuaru Uplands bonus world and World II
- The cat world is the wiki's Nuaru Uplands bonus world. On arrival: cats gather round the party, the
  screen goes black, then the banner "You got 20 stamps. Stamps collected: N", then the party can move.
  Three cats have a "!" (each gives an item: Guiding Light (Staff), Luring Shadow (Hammer), Luring
  Shadow (Sword)); after the third the world moves on by itself. About two screens wide. Cat "!" seen
  at screen (0.66, 0.22) after a 1450 ms right hold from arrival and (0.38, 0.44) after a further 500 ms
  left; the third cat stands on a hill at the left and its "!" (screen (0.27, 0.13)) showed only after
  about 1200 ms right from the left wall. Holds were not measured exactly.
- Its title banner read "HARD Phantom Crystal Dimens" (cut), so the run picked no route and looked
  around. It counted the bonus world as world 2, so the `world:` place of later worlds was off by one.
- World II (Zol Plains) seen by the user, left to right: portal, portal, chest, chest, chest, cat; the
  party arrives between the third chest and the cat. Chest "!" taken at x 0.56, 0.50 and 0.54, the cat
  at 0.67, the portal at 0.44.

### 2026-12-22 (build) Stamp world identity, Nuaru Uplands route, World II one pass
The user's White Key run showed the stamp world (Nuaru Uplands, a bonus world: 1% between two worlds, three cats, no portal)
and its title banner read cut ("... Dimens"), so no route matched and the run looked around and resumed twice (about 2 minutes).
Wiki and user answers: the portal taken plays no role (the run's end is fixed when the key drops), so World II takes the nearest
portal; bonus worlds do not count in the world number. The macro now knows the stamp world by the banner on the black of its
fade ("You got 20 stamps"), walks right to cat 1 (0.66, 0.22), left to cat 2 (0.38, 0.44), left to the wall, then right to the
hill cat (0.27, 0.13, its "!" shows only when close), and waits for the world to move on. World II is one pass: right to the cat,
then left over chest 3 (0.54), 2 (0.50), 1 (0.56), then the portal at 0.44. The outcome lists the chests per world against the
stored count. Untested on the phone: needs the next White Key.

### 2026-12-14 World III walked (the user watching)
World III: chests at x 0.33, 0.31 and 0.43 (all y 0.32) after left holds of 350 ms each, the cat's "!" at x 0.33 after a further left hold, and the way on (a ladder at the left end, the last "!" tapped) at (0.48, 0.33), about 500 ms further left (exact hold not measured). The cat walks about, so its "!" position says nothing about where the party stands; the Cape's cat showed at x 0.17 with no nudge.

### World changes the run missed (2026-12-01 log, fixed 2026-12-05)

- A bonus world (the cat world) can open with a stamp banner ("You got 20 stamps") right after the
  screen goes dark. That banner is the arrival in a new world, not a late banner of the old one.
- Some worlds (the cat world, the Cat Daruma room) move on by themselves while the party looks
  around: the screen fades with no tap. The look-around now checks for a dark screen each step.
- A restart inside the dimension keeps the world's name when no fade happened since it was read.

### First fixed-route run (2026-11-30)

A Monday White Key run entered by itself (go_to_door) and walked every world by its fixed route,
with no looking around: World I (title read "World I"), World II ("World II"), then World's Cape
(no Sensationalist), 7 chests, 2 stamps, 2m52s. Titles were read on arrival in every world. Off
the planned spots: World II's last chest showed at x 0.50 (planned 0.55) and its portal needed a
300 ms nudge left; the Cape's cat showed at x 0.23 after a 300 ms nudge left, and the stairs at
x 0.48 after a net 600 ms right. The routes were tuned to those spots.

### Where the party ends up on a fixed route (2026-11-28)

- Each walk of a route is a timed hold, so the party ends a little off the expected spot, and
  the Phantom worlds have no area map to correct it. In the World's Cape run of 2026-11-28 the
  four chests were taken, but the cat's "!" showed at x 0.26 where the route said 0.32 (it only
  showed after 3 nudges of 300 ms), and the stairs' "!" (route 0.53, 0.24) never showed in 4
  nudges of 300 ms: the stairs' "!" shows only when the party is close. The stairs were then
  found at (0.49, 0.24) after a full re-sweep of the world (~2 min).
- So the route now: takes each "!" seen away from its spot as the party's offset (logged as
  "off by"), searches with nudges of 300, 600 and 900 ms starting on the side the offset points
  to, and, when only the way out is left, looks for the way out alone instead of re-sweeping.
- How far one hold moves a "!" on screen is not measured yet: the log lines "a ... ms nudge moved
  a "!" from x ... to x ..." record it on the next run; copy the numbers here.

### A run that stops inside (2026-11-26, user's decision)

The game stays in the dimension across closing and reopening it, so a run that ends inside
leaves every later routine step failing on that screen (2026-11-25). The macro now starts again
from where the party stands, up to 3 times in 10 minutes, when it stops for a reason of its own
(not the Last World / Sensationalist stops, not a stop the user asked for); each resume is in the
outcome ("RESUMED") and `runs.log` (`resumed`). After the 3 resumes the user chose Menu → Quit as
the last resort. What the dimension's Menu offers is not known yet: the first stuck run that
reaches the last resort logs the Menu's words ("the dimension's Menu shows: ..."); add them here.
Test hook (never in the macro's options): param `test_stuck_world` = N stops the run once with
"no way out" in world N of the run, to exercise the resume path.

### Finishing the stuck run (2026-11-26)

The run left in world 3 on 2026-11-25 was finished by starting the macro inside, several times:
world 3 → a bonus world of many cats ("You got 20 stamps" on black on arrival; cats with "!"
give items and a stamp; it moved on by itself) → the water palace (its 3 red-and-gold chests on
the right were walked past: no "!" seen) → a world with no items → a tatami room with three
Cat Daruma (a "!" on each: "The Cat Daruma's eyes gleam brightly.", then an item banner after a
tap; the room moves on once all three are done) → the Last World (4 blue-grey chests: Cat
Express Ticket ×5, Chant Script ×3, High Class Scroll ×25, one not taken; the Sensationalist at
the far right; the stairs "!" at screen x 0.58). The run was restarted while the Last World's
title banner still showed, the run read the title only after it was gone, so it didn't know it
was the Last World, took the stairs out and skipped the Sensationalist.
