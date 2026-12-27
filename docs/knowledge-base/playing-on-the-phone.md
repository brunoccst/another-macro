# Playing the game on the phone

How the game behaves under the app's taps, holds and screen reads: input, battles, menus, commercials and the Items menu.

## Input, menus and walking

How Another Eden behaves under the app's taps, holds and screen reads, found while building and
testing macros. Per-dungeon notes: [dungeons/](dungeons/README.md); the cat routine:
[cat-scratchbook.md](cat-scratchbook.md); the Phantom Crystal Dimension:
[phantom-crystal.md](dungeons/phantom-crystal.md).

### Input, battles and ads

- **Walking is a virtual stick.** The party walks in the direction a held finger *slides*, not
  toward the side of the screen you press. Press mid-screen and slide a little left or right
  (`walk:` or `drag:`); a hold that drifts the wrong way walks the wrong way.
- **Battles start with an intro animation** with no HUD; it shows as `unknown` for a second or
  two before the command screen.
- **Closing the game:** Android back on the field opens "Close the app?"; Yes exits cleanly
  (`stop-game`). Starting: splash → title ("Game Id..." while connecting, then "Continue") → tap
  → field (`start-game`).
- **Ads:** the first `start-game` of the day always takes "Watch Video" on the login-bonus ad
  offer; that reward goes to the inbox. Each watch button (login, the 5 daily chests, the shop)
  can play 1-3 commercials before the reward. Some end with "Reward granted", others only with a
  progress bar; `watch-ad` closes them with Back (also a Google Play sheet a commercial opens)
  and takes the reward dialog. With the premium subscription a "Thank you for subscribing"
  dialog replaces the ad (Close). Skipping the login ad (Don't Watch) loses that day's ad (20
  Chronos Stones to the inbox), and restarting the game while its popup is up does too (the
  user, 2026-11-26): the popup comes back after a restart, so a commercial that won't close is
  retried (force-close, start, Watch Video again).
- **The daily reset with the game open** (seen 2026-12-24): the login-bonus ad offer comes up
  in the running game, with no restart, some seconds after a screen change (here after a daily
  chest, on a field with no buttons yet). `daily-ads`, which did not know the screen then, had
  tapped the middle three times while it was coming up. The menu macros now watch it (`login-ad`), and so do
  the dungeon and cat steps, which check for a box over the field before a walk or a search.
- **A tap on an ad button is not a watched ad** (2026-11-30): on that day one of the 5 daily
  groups hit a commercial that wouldn't close; the game was force-closed and no chest came, so
  the game's counter still showed 1/5 left, while a macro that counted taps said "done". Every
  ad macro stops only on the game's own sign (the daily counter reads 0/5, the video icon's red
  "!" is gone, the shop's play button is gone). A commercial that was left or force-closed never
  counts; the group is tried again, with a loop guard that ends the run as a failure naming how
  many ads are left. `start-game`'s login ad already works this way (retried up to 3 times).
- **Battles (`Battle.kt`):** each front-row character's skill row is 5 boxes: normal attack,
  then skills 1-4 (x 0.177 / 0.346 / 0.499 / 0.653 / 0.807, y 0.759 on a 20:9 screen). Not every
  character has 4 skills; a missing or unusable one leaves the list open, and the normal attack
  closes it. Tapping the portrait again does not close it.

### Walking and encounters (behind `Route.kt` and `walk.yaml`)

- The party accelerates from rest, so distance isn't time × speed (the table in `walk.yaml`).
  After a battle the party stands still, so the rest of a walk starts from rest again.
- The party can start walking late (after a chest's popup a hold did nothing for ~1 s,
  2026-11-12); a walk usually shows on screen by 0.5-0.9 s.
- A battle is told by its own look (the screen going dark, the battle HUD), never by the
  field's buttons: the game hides them while the party walks. The encounter sequence and the
  frame-change numbers are in [the castle's notes](dungeons/burning-beast-kings-castle.md); dark
  scenes where the camera lags are in [Sea of Ice's](dungeons/sea-of-ice.md).
- A hold right after a flick onto a street can walk nothing: it is held again, pressed a little
  higher.
- The walk table for the cat maps was measured in Unigan.

### Menus

- **Party page** (Menu → Party, 2026-11-15): one party at a time, a big arrow at each side
  (drawn, not text), a row of dots at the bottom, one per party (10), the one in front marked.
  The arrows wrap around (right of the last party is the first). The party left in front is the
  active one: Back needs no confirmation. The dots were measured on a 2400x1080 phone
  (2026-11-16): small grey discs ~0.017 of the width apart at y ~0.948; the party in front is a
  grey ring with a white middle. Inside a dungeon the menu has no party list (Party / Food /
  Quit / Other).
- **Inbox**: no "receive all" button; opened items stay in the list for 90 days, marked
  "Opened"; the items not opened yet come first when the inbox opens. Opening an item asks the
  game server first (a dimmed "Connecting..." overlay for a few seconds).
- **Shop**: often opens under a "Connecting" overlay that hides the play button. Its daily
  commercial gives 10 Chronos Stones.
- **Starting**: a game data update asks "Confirming Downloaded Data ... Download Size: Approx.
  644.5 MB" (seen once). Some popups ignore taps (after the login-bonus ad when the game stayed
  open over the daily reset) and only Back closes them; a cold start's loading screens can take
  ~40 s of taps. The field can come up between a macro's look and its tap, so loading taps go to
  the left edge: on 2026-12-23 a tap in the upper middle opened the dungeon door the party stood
  at, and the taps after it opened a dungeon panel on that map.
- **Commercials**: a commercial that opens a Google Play app sheet by itself does so often ~45 s
  in, and tapping its X only pulled down the status bar. Once left with Home, a commercial still
  on 20 s later came back by itself. A blind Back after the commercials once reached the field
  and left "Close the app?" open for the next macro.

### Where the area map draws a map

The game centres each dungeon map on the screen: the middle of the box around all its streets sits at x 0.500,
y 0.499 (2026-12-24, on the three Man-eating Marsh maps the walks placed; 144 of 170 drafted maps have their x within
0.01). The party's arrival marker is within 0.002 (x) of the stored arrival on the four maps checked.

## Another Force

### From the wiki

Source: anothereden.wiki, page "Another_Force", revision 330817, saved 2026-12-25. Facts only; no game art.

- The gauge is at the top right of the battle screen. From 50% (it glows white) its button can be tapped.
- While it runs the enemies don't move, skills cost 0 MP and are used one after another in real time. The
  battle speed setting has no effect on it.
- It drains 10% a second (5 seconds from half a bar, 10 from a full one). A hit adds 1.5%, a hit on a weakness
  3.5%, an absorbed hit nothing; in a zone it adds per move, not per hit.
- What is left is carried to the next battle, which starts with at most 50% (a few effects allow more).
- Characters are selected left to right as each one's cooldown ends; a tap on a portrait picks another one.
- Only a full bar can end with a joint special attack.

### Found on the phone

- 2026-12-25, 20:9 screen: the gauge fills from the right end (x 0.82) to the left (x 0.51); half is near x 0.67,
  and its middle is at y 0.052. Below half the emblem right of it is grey, from half it glows white.
- 2026-12-26: a tap with the gauge at about the half mark and the emblem still grey did nothing. The macro tries again
  a turn later when Another Force does not open (3 times a battle).
  While it runs, the macro waits 0.05 s between skill taps and looks for the end screens only every 2 s, or once no
  character has been marked for 0.5 s (11 taps in 10 s before, on 2026-12-25).
- 2026-12-27: 21 taps in 18 s. In a burst the taps were 0.25 s apart (the macro's own time), with pauses of 1 to 2.4 s
  between bursts. Not known yet whether no character was ready then or the macro missed the mark: the run log now says
  how long no character was marked, and a dungeon run keeps a picture of its first long pause.
- 2026-12-27 (second run): 27 taps in 17 s, 0.18 s apart in a burst; no character marked for 9.3 s (longest 2.5 s),
  end screen checks 1.1 s.
- 2026-12-26: a battle that starts with the carried 50% fills the gauge from x 0.667, with a pale tip up to 0.672.
  The emblem glows white and Another Force starts. The macro reads half at x 0.676 (it read 0.664 before, past that
  fill, so a battle of one turn never started Another Force).
- 2026-12-27: two taps on the emblem did nothing with the command screen up: one 0.55 s after the last skill list
  closed, one 0.5 s after the Attack press (the turn was already under way). The macro now taps once more when nobody
  is marked after 1.2 s and the command screen still shows, and does not start Another Force within 1.5 s of an Attack
  press. In that run no tap was made at the boss: the log did not say why, and now logs the gauge's colours on each
  turn it reads as not ready. Not run on the phone yet.
- 2026-12-26: an open area map hides the field menu, so a macro started then found no screen it knows. A macro now
  closes it first, told by the mark under the map's name.
- 2026-12-25: one tap on the emblem (x 0.855, y 0.098) starts Another Force. The skill row is in the same five
  places as the normal one, and the character it is for has a gold frame and an arrow over the portrait.
  Attack and the top bar are gone while it runs. No "Switch" box was shown.

## Commercials: the "Google Play" chip and the end screen

Seen on the phone 2026-12-14 (daily-ads), told by the user:

- Some commercials (an AppLovin activity) show a small "Google Play" chip in the top-left corner
  for a few seconds. Back does nothing on them; tapping the chip is how they end.
- Tapping the chip opens Google Play: once as the Play app itself (the user had to go back to the
  game), once as a modal in the middle of the screen with the commercial visible behind it.
- Back from Play returns to the commercial, which then shows an end screen: an "Interested" and a
  "Not interested" button (bottom centre), a "GET" bubble in the middle, and a round X top right,
  about 96% across and 8% down the screen.
- Without the chip tap, the commercial stayed up until watch-ad left it (Home) and force-closed
  the game, and the group gave no chest.

Macro use: `macros/basic/watch-ad.yaml` (option `tap_chip`).

## The Items menu

What the item list macros (`list-items` and one `list-…` per page) run on. Seen 2026-12-23.

### Category list

Menu → Items. 26 categories, in order: Key Item, Materials, Weapons, Armor, Badge, Fish Cooling Box,
Cooling Box (Harpoon Fishing), Fishing Goods, Fishing Gear, Memoirs, Enhancement Items, Coal Mining
Item, Construct Item, Alchemy Item, Sidekick Item, Grasta, Grasta Piece, Cat Equipment, Cat Materials,
Straw Dummy Items, Grasta Upgrade Item, Cooking Ingredients, Element, OOPArt, Charm, Spt Abl Gear.
Back from a category returns to this list, scrolled to the top.

Beside it are six totals shown with an icon and no name: a gold coin, a Chronos Stone, a blue fish,
a pink orb, a cat medal and a blue flame. The macro's names for the last four are by their icon.

### Rows

- Key Item, Materials and Enhancement Items: name and "Held: n", 7 whole rows a screen.
- A count the game caps shows as "999+" (the user about Key Item, and seen in Coal Mining Item); it is saved as "999 or more". The totals
  beside the category list are not capped: Gold shows in full, with "," between groups of three.
- No amounts, one card per copy (two of the same item are two cards): Weapons, Armor, Badge, Fish
  Cooling Box, Grasta, Element, Spt Abl Gear, and Alchemy Item, Cat Equipment and Cooling Box
  (Harpoon Fishing). The list macros count the copies.
- Weapons has 8 side tabs of icons (staff, sword, katana, axe, lance, bow, fist, hammer), Armor 3
  (bracelet, necklace, ring), Grasta 4 (attack, life, support, special; names by the icons); none
  shows everything.
- A card list has a thin scroll bar at its right (about 0.87 of the screen's width, from 0.09 to 0.96 of its
  height) with a light thumb that says how far down the list is; at the list's top the thumb starts at the
  track's top, and a few rows of a long list move it less than 0.01 (seen 2026-12-25). The app's log line
  lies over the track's foot (seen 2026-12-26); the macro reads the bar above it and only scrolls long while
  the thumb stays above it.
- A slow drag moves a card list 1.2 times the finger's way, to within a few thousandths of the screen's
  height (measured in a run's trail 2026-12-25).
- Page Down and Page Up do nothing on a list: Page Down was sent to the Grasta list and it did not move
  (2026-12-25). The mouse wheel is untried: the command sent did not point at the list.
- Gear and Grasta cards are 0.181 of the screen's height apart. A card shows the name, who has it (a
  tag at the right, when anyone does), and a line with the level and, for some, "+n"; an upgraded
  one can show a second "Lv" ribbon.
- Alchemy Item and Cat Equipment cards show the name only (Alchemy Item about 0.12 of the screen's
  height apart, Cat Equipment 0.16). Cat Equipment has 6 side tabs of icons.
- A holder's tag covers the end of a long Grasta name.
- Some Grasta cards show the name only, no stats line; the app's log line lies over a name that stands lower
  than about 0.91 of the screen's height (seen 2026-12-26).
- Some Grasta cards show no line under the name; a whole screen can be such cards (seen 2026-12-25).
- Badge and Spt Abl Gear cards show the name and the effect; Fish Cooling Box cards the name, size
  letter and length. Element cards show the whole effect text, so their heights differ
  (name to name about 0.33 of the screen's height with five lines of text, seen 2026-12-27).
- An empty category (Cat Materials, Charm) shows "Not held." and no rows.
- In the menu, the word "Items" can be read as one line with its neighbour buttons; the macro reads
  the button's own area.

### Scrolling and reading

- A slow swipe (400 to 120 px of 461, 2.5 s) moves 6 rows exactly, so one row repeats. A quick one
  flings past a full screen.
- A list moves about 1.2 times the finger's way, on short slow drags too (measured on 40 to 250 px).
- On-device text recognition misses single digits ("1", "9") of some rows and can merge a long name
  with "Held:". The macro reads the columns apart, looks again at a missed number enlarged and marks
  what it is not sure of.

### History

- 2026-12-25: why card lists did not join: names that differ in a few letters ("(Ax)", "(Bow)") fitted a
  long scroll two ways, and a holder's tag or the app's log line was read as part of a name.
- 2026-12-25: first `list-items` run on the card lists: 13 saved (440 items; Weapons about 1 to 2
  minutes a tab). Badge ran 13 minutes and did not finish. In Grasta, Badge and Spt Abl Gear screens
  did not join, or were read as empty.
- 2026-12-25: the card lists and their side tabs looked at on the phone.
- 2026-12-23: Grasta Upgrade Item read on its own gave all 31 rows, so the skip is not every time. The likely
  cause is one row read wrong at the end of the list; an unmoved screen may now differ in one row.
- 2026-12-23: a full run read every count of 16 lists, "999+" and Gold included, with none unsure. Grasta
  Upgrade Item was not read: a scroll passed rows over twice, and the list read before was kept.
- 2026-12-23: the user says Key Item counts above 999 show as "999+"; a Coal Mining Item row showing
  "999+" was seen on the phone, and text recognition read it as written.
- 2026-12-23: first macro run: the reading took 16 minutes for 17 lists and 608 entries.
- 2026-12-23: first read on the phone.
