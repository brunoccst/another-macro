# Dungeon data: the `dungeon:` block of a dungeon macro

Every Another Dungeon macro (`macros/dungeon/<macro>.yaml`) carries the dungeon it runs in a
top-level `dungeon:` block at the end of the file. Its steps are all one action,
`{another_dungeon: <macro>}`, which names the macro itself: the shared engine
(`android/app/src/main/java/anothermacro/logic/AnotherDungeon.kt`) reads that macro's `dungeon:`
block and runs it. The flow every dungeon shares (keys, party, walking, battles, chests,
clearing, rewards) is code, written once; a dungeon is its macro file. The app's macro runner
ignores the block (it only reads the keys it knows), so a dungeon macro is still an ordinary
macro: it can be saved as a draft through the phone connector and run with its data at once.

Game knowledge and mapping notes are not kept here or in the block: see
`docs/knowledge-base/` (`dungeons/<dungeon>.md`: found on the phone; the "From the wiki" section: wiki
facts). Tests: `tests/test_dungeon_data.py`, `tests/test_dungeon_routes.py`.

## The dungeon

| Key | Meaning |
|---|---|
| `name` | the dungeon's name as the Another Dungeon panel lists it |
| `era` | the era tab of the Another Dungeon map (`"???"` for the tab of that name). The stored door list (`templates/another_dungeon/known_doors.yaml`, read by the basic macro `dungeon-door`) wins; `era`, `area` and `label` here are the fallback for a dungeon the list lacks, and a test keeps both the same |
| `area` | a place on the era's map that opens a smaller map holding the dungeon's label |
| `label` | the label's first line when the game wraps the name |
| `requires` | characters the game asks for in the party; the run's stop names a missing one |
| `boss` | the boss's name (the run tells the boss battle by it); `""` = none to tell |
| `key_cost` | keys one run takes (default 1) |
| `very_hard_key` | `green`: a Very Hard run takes green keys too (default `red`); the macro has the switch `very_hard` in place of `red_key` |
| `ticket_cost` | Cat Express Tickets one skip takes (default 1) |
| `tested` | `false`: no run has confirmed the data yet. One run per start, whatever `runs` / `all_keys` say (default `true`) |
| `area_map_scrolls` | every look at the area map lines the layout up again |
| `camera_lags` | the run doesn't count a still first second of a walk as a late start |
| `minimap` | `false`: the party is never read on the minimap in this dungeon; walks go by the hold table and screen anchors (default `true`) |
| `minimap_jump` | on maps whose area map scrolls, the party is read on the minimap too, but a read farther than this (x, share of the map) from where walking can have put the party is dropped and the area map is read; without it the minimap is not read on such maps. On every map, a read on another floor than the party can be on is dropped too. A flick that did not move the view is always checked on the area map there |
| `maps` | the maps in the order the run meets them (below) |
| `routes` | a dungeon where a route is picked: `<name>: {boss, words, maps}`. `maps:` holds the maps every route shares, the route's `maps` follow them; `words` are what names the route on screen. The macro's `route` option picks one (the first listed when unset) |
| `areas` | a dungeon's other areas, picked by the macro's `area` option, else its `world` option (Toto's movie worlds): `<area>: {boss, maps, tested}`; an area's keys replace the dungeon's, the rest stay. An `area` value it doesn't list runs the dungeon's own maps |

## A map

Positions are fractions of the screen as the opened area map shows them.

| Key | Meaning |
|---|---|
| `names` | the area names the run matches in the map's title; one entry covers a map and its rare variant |
| `segs` | streets, `[y, x_from, x_to]` |
| `links` | stairs between two streets, `[x, y_from, y_to]` (the run flicks to take them) |
| `chests` | `[x, y]` of each chest (the run opens the "!" bubble that shows close by) |
| `side_rooms` | `[chest_x, chest_y, door_x]` (a 4th value `1` = the chest is right of the way in; without it, left) for a chest that sits behind a door on its street (the first two are its entry in `chests`). At that stop the run walks to `door_x`, taps the door's sign, walks the room until the chest's "!" shows (the stored side first, then the other), takes the same door out and goes back to the stop, so the next leg starts as planned. No door sign at the spot: the chest is looked for on the street, and the outcome says so. A door that does not open, or a chest not found in the room, is screenshotted and reported; no way back out stops the run |
| `arrival` | `[x, y]` where the party comes in (the run lines the map up from it) |
| `exit` | `[x, y]` where the way on to the next map is |
| `sparkles` / `fish` / `jars` | `[x, y]` of other stops, planned with the chests in one order |
| `decline_boxes` | (dungeon key) `true`: a Yes/No box after a "!" that no rule knows is answered No, logged and told in the run outcome |
| `horrors` | `[x, y]` of each Horror to fight (a map can have several). Stops of `horror_path`, walked only when the macro's option `hunt_horrors` is on |
| `horror_path` | generated with `path`: the same route planned with the Horrors as extra stops (`horror 1`, ...). With `hunt_horrors` off the run follows `path`, unchanged. At a Horror stop the party fights what comes; one that is not there is logged, named in the run outcome ("Horrors fought n, not there: ...") and skipped, with no search |
| `path` | generated by `another-macro dungeon-routes --write` (don't edit by hand: change the layout or `walk.yaml` and run it again). One leg per stop: `R 1180` / `L 2950` = hold right/left that many ms from rest (`walk.yaml` turns time into distance), `U` / `D` = flick up/down at the stairs. The run follows it without opening the area map |
| `path_no_sparkles`, `horror_path_no_sparkles` | generated on a map with `sparkles:`: `path` / `horror_path` without the sparkle stops, walked when the macro's option `sparkles` is off, or when an earlier run saw no sparkle at any stored stop (5 or more; `sparkles_recheck` looks again) |
| `boss` | `true` = the boss map |
| `bosses` | `[x, y]` of each boss spot, in a dungeon with several bosses (no `boss` key, no boss map): stops of the path. The "!" is pressed only there; no fight at a spot is screenshotted and reported. A way taken back to an earlier map stops the run |
| `units` | `picture`: the map's positions are pixels of the wiki's drawing, not screen fractions (only on an unchecked map; no `path`). The first look places them (below); with no sure line-up the run stops there |
| `unchecked` | `true`: no run has confirmed this map (needs the dungeon's `tested: false`). See "First run of an unchecked map" |
| `ways` | `[[x, y], [x, y]]`, instead of `arrival` and `exit` on an unchecked map whose two ways are not told apart |
| `choice`, `choice_count` | the spots at the end of this map where a route is picked, and how many choices are drawn. The run goes to each (the one that was right before first, then beside the first spot when spots are missing), presses the "!" or sign there and answers Yes only to a question naming the chosen route; never more presses than drawn choices, then it stops with a screenshot |
| `enemies` | `false` = the run doesn't clear the map's enemies |
| `steps` | fixed moves for a map without a layout: `bubble` (open the "!" here), `U`/`D` (flick), `L 1000`/`R 1000` (hold), `chest L` (walk until a chest's "!" shows), `boss L` (walk until the boss's question shows, pressing a "!" on the way; past the end without it, walk back once), `gate` (a "!" that asks to travel on: Yes), `yes` (Yes to a travel question), `ask` (tap the "!" and leave its menu open; before a `text` step it checks that the destination list shows, else closes the box and asks again), `shop <item>` (the Souvenir Shop: exchange the item for Toto Medals, allowed spend), `sams` (the Lab: press every "!" walking east from the door, up to four Sams), `leave` (at the exit door: press the "!" bubbles in turn, cancel the mission swap box, answer Yes to the door's question), `tap 0.59 0.28` (tap a fixed screen spot, fractions), `text <words>` (tap that on-screen text, e.g. a menu entry), `ok` (tap away a toast or box), `wait <s>`, `mission` (read the mission book; stops the run when it is not the medal search) |
| `chests_count` | chests on a map without a layout |
| `sparkle_icons` | read the sparkles' spots off the area map. On a map that also has `chests` (and no `mission_sparkles` or `portal`), one look on arrival reads them and one walk is planned through the chests, those sparkles and the exit together (the exact shortest order); an icon at a chest's spot is the chest's. A party not seen on a street: the sparkles first, then the chests |
| `exit_walk` | the way on is walking off the screen's edge at `exit` (no sign) |
| `exit_sign` | only this sign template counts as the exit |
| `bag_icon` | `{sizes: [...], min: 0.87}` on a map whose area map draws the chest sacks at another size: the sizes (against the asset) and the lowest score of the sack look; icons of the top row are then left out. Without it: the default look |
| `sparkle_icon` | with `sparkle_icons`: the area-map icon template (file in `templates/another_dungeon/`) the stops are read off, instead of the bag icon; drawn on the street itself |
| `mission_sparkles` | with `sparkle_icons`: the stops are a mission's spots; after each one the run looks for the voice guide's "Mission accomplished" and leaves the rest out |
| | **Discovery** (macro option `discover_sparkles`, off unless a macro turns it on): on a `sparkle_icons` map the street graph is ignored. Every step reads the live area map, takes the streets and stairs it shows, walks to the nearest spot and picks it up; the exit is walked the same way. Every look is logged and the run outcome says "discovery used" with the party's position, the spot and the stairs planned. A reported fallback: its numbers become the fixed path |
| | **Gaps:** `gaps: [[row y, from x, to x], ...]` on a map lists street gaps the area map draws as one street (icons or the picture hide them). They are cut out of the fixed layout and of every live reading before a plan is made, so no route crosses them |
| | **Statues:** `statues: [[entry name, x, y], ...]` on a map: its warp statues, each by its entry name in the statue's list and its street spot. The discovery walk takes a statue hop (walk to the nearest statue, take the entry of the one nearest the target) when that saves more than 0.3 of path; reported in the run outcome |
| | **Known legs:** `known_legs: [{from: [x, y], to: [x, y], moves: [W x, X x, D x, U x, ...]}]` on a map (W = walk to x, X = walk to x and clear the "!" there, D / U = climb down / up at x): a medal leg that the discovery planned the same in several runs (the log says "ready to fix"). When the live plan starts at `from` and ends at `to`, the party walks the stored moves with no map look; if a battle interrupts it, the live walk takes over and the run outcome says so. The map icons still decide which spots are needed each run |
| | **Fixed tours:** `medal_tour:` / `chest_tour:` / `mimic_tour:` / `enemy_tour:` / `horror_tour:` / `holo_tour:` `{entry, start: [x, y], spots: [{id, at: [x, y], end: 1 or -1}], legs: {"@<statue>>id" / "id>id" / "id>@<statue>": "W x D x U x ..."}}` on a map: for a mission whose spots are the same every run. After the statue `entry` the party stands at `start`; one look at the area map tells which spots are active (a tour with `always: [id, ...]` skips the look: those spots are active in every run); the party walks the stored `legs` to them in the listed order (the first n the mission still needs), no discovery. `end` is the street end's side where a medal's sparkle shows; a chest is pressed by its "!". The way back to the nearest statue is the stored `id>@<statue>` leg. A run that begins inside the map (no statue entry) is located by one look and starts every tour from that spot (entry `here`: the first leg is planned over the map's own streets). A failed walk, an icon that is not stored or a short mission hands over to the live search, reported. `mimic_tour:`, `enemy_tour:` and `horror_tour:` list every triangle (Mimic), field-enemy (white star) or Horror patrol spot and take no icon look: a Mimic can be any triangle and moves, so each spot is visited in order, what comes (at the spot or on the way) is fought and the mission book is read, until its count is reached (a second pass when short; then the run stops, told in the outcome). `holo_tour:` lists the hologram candidates (the 4 hologram spots of the area map): at each, in the stored order of the entry statue, the "!" is pressed and the book read, and the walk stops at the one that works (the live search follows, reported, when none does). A leg may hold a statue hop, `H <statue>` (the party stands at a warp statue and takes that statue's entry; the generator stores one where it saves more than 0.3 map widths); `starts:` is where each entry puts the party; `mixed_orders:` (hunts) is each entry's order with the chest spots of `chest_tour` put in, and the legs between a tour's spots and the chest spots are stored too, so the option `all_chests` walks the chests as stops of the mission's one route. Toto generates the block from the map's streets with `python -m another_macro.toto_tours --write` |
| | **Sam tour:** `sam_tour: {wall: ms, to_door: ms, from_west: ms, stops: [{hold: ms, sams: n, at: [x, y]}, ...]}` on a map with the step `sams` (the Lab): the party walks east until the stair wall stops it (`wall` = the first hold, then short holds while the scene still moves), holds west the stored time to each stop and presses the "!" of the `sams` it reaches by their words (Sam, swap guide closed, door answered No), then holds west `to_door` to the exit door (the "!" furthest east): Yes. In a run that resumed inside the Lab (no key used this run) a Sam with no "!" was pressed by the earlier run and counts as done. Fallbacks, reported in the log and the run outcome: a Sam missing after the stops in a fresh visit = step-by-step search from the stair wall; after that search, or with no door after `to_door`, west until the wall by the swap guide stops the party and `from_west` east to the door. No exit = the run stops |
| | **Lone icons:** `lone_icons: [[x, y, kind], ...]` on a map lists lone "!" icons of the area map and what each answered in earlier runs (`damaged`, `blockage`, `hologram`, `varies`). The hologram search logs each icon's answer next to this list and reports which icon answered (answers change between runs, so no icon is skipped by it) |
| | **Blocked walks:** a walk that stops with no battle and a "!" in front is answered by macro-forge's `BlockedWalk`, with the rules in `game.yaml` `blockers:` (weeds, poison mist, and fireworks only while the macro option `use_fireworks` is on); the run outcome lists what was cleared |
| `measure_start` | on a map whose statues' `starts:` were never measured: after each statue's entry, the first time, one area map look; the party's x replaces the stored start when it is more than 0.01 off, and a party on another street row stops the run with a screenshot |
| `exit_moves` | stored moves `W x` (walk to x) and `U x`/`D x` (climb at x) from the arrival spot to the exit spot, walked with a map look before each climb; replaces the path's timed `exit` leg |
| `exit_steps` | steps run at `exit` instead of looking for a ground arrow (for an exit that is a thing on the field, such as a warp statue); same words as `steps` |
| `area_map_scrolls` | this map's area map scrolls with the party |
| `camera_edge` | the view stops before a street's end while the party walks on: a hold into that end that stands still is walked on with no area-map look |
| `walk_scale` | this area map's zoom against `walk.yaml`'s (default 1): the same hold walks this many times the table's distance on it; the path and the run's walk both use it. Store a measured value only, never one guessed from the drawing |
| `walk_fit` | start value of how far the party really walks against the hold table (default 1; only dungeons with `minimap: false`); the run learns it further |
| `par` | seconds one run of this map should take, from a recording of a run played by hand (`another-macro`'s `docs/dungeon-data.md`). The run outcome has an "Over par:" line naming each map that took more than 1.5 times its par, and Statistics lists them. Without it the map has no par |
| `portal` | a side trip open only some runs: `{sign: [x, y], at: [x, y], what: <name>}`. When the area map (read on arrival with the sparkles) shows a door icon near `sign`, the run plans `at` as one more stop, taps the field's door sign there, taps the "!" on the trip's map, comes back and goes on; the report says `<what>: taken` (or what went wrong) |
| | **Every map with a layout gets an `arrival` and a generated `path`** (the user's rule, 2026-11-24): the run walks fixed steps and never looks its way around, except as a fallback that the run's report lists ("off the fixed path"). Stops that move every run (`sparkle_icons`) are read once on arrival, then walked by steps worked out from that read |

## A selection map behind the door

`portal: {words: [..]}` (on the `dungeon:` block): the door leads to a selection map where one of several portals
leads to the dungeon. After Move the run looks for what names it (a label, or a Yes/No question after pressing a
"!"), taps only that, and goes on when a map of the dungeon is on screen. Before Move the door's box must name the
Vortex or the dungeon. Not found: the run stops with a screenshot, and starting again with the party on map 1 goes
on with no new key.

A map with `chests_unknown: true` and `chests_count: n` has chests whose places are not known. The run does not
enter unless the option `without_chests` is on, and the outcome then says they were left behind.

## Maps picked at random

With `pick: {maps: 3}` the `maps:` list is a set, not an order: the run is the start map, then that many maps
picked at random at their doors, then one boss room. Each map is known by its title, and may come again later.
`present-garulea-continent` uses it (not tested).

`dungeon-draft` writes such a macro when the choices file has `pick` (and `currency`) for the dungeon: each row of
the Maps table is one map, its group read from the Notes cell ("Chest maps", "Junk maps", "Safe maps",
"Boss rooms"; "(start)" after the name), its two doors from the two exit icons of the "Map n, <name>" section.
The macro has no `defeat_all` option, and `from` and `to` count places in the run.

| Key | Where | What it means |
|---|---|---|
| `pick` | dungeon | `{maps: <n>}`: how many maps lie between the start and the boss |
| `currency` | dungeon | names of items only this dungeon pays with: no door question naming one is answered Yes |
| `group` | map | `start`, `chest`, `sparkle`, `safe` or `boss` |
| `exits` | map | two doors, both leading on (a boss map has none) |
| `boss_name` | boss map | that room's boss |

Such a map stores no `arrival`, `exit` or `path`: every map is planned from one look at the area map on arrival,
with the party's spot as the arrival, to the door that makes the shortest walk. A map with stored `sparkles` and
`sparkle_icons` walks the spots that show an icon, or all of them when none does (told in the run outcome).

At the doors the question or list is read (at most 3 presses a map). The destination is the one map or boss it
names. A chest map is taken before a sparkle map, then a safe one; bosses in their listed order. The first door is
taken at once only when nothing can beat it; else the other is read and the better one taken, a tie keeping the
door the party stands at. Yes is answered only when the question has no purchase or premium word, none of
`currency` and none of use, give, trade, exchange, pay, hand over or ticket. More than `pick.maps` + 2 maps
stops the run. At the last place a room whose title matches no map is the boss room the question named. A map
without a layout is never swept, except a boss room.

`from` and `to` count places in the run (1 = the start, `pick.maps` + 2 = the boss); `from` is trusted, and the map
is read by its title. The place is also remembered on the phone.

The trail keeps `door` (the door, the text read, the destination and the answer).

## Free maps

A map with `free: true` can be walked back and forth (a hub, or a map beside it). It is never swept and never cleared
of enemies. Its stops are taken once (`sparkles`, those that show an icon as for picked maps); then the run searches
the way to the next map, one door at a time. `omegapolis`, `future-garulea-continent`, `edax-unigan`, `entrana` and `jasmond` use it (not tested).

| Key | Where | What it means |
|---|---|---|
| `free` | map | `true`: walked back and forth; `enemies: false`; no chests, exit, path or steps; sparkles need `segs` |
| `doors` | map | `[{at: [x, y], to: <map name>}]`; `to` is left out while not known |
| `door_ends` | map | `left`, `right` or `both`: the ends of the live streets on that side are tried as doors too |
| `currency` | dungeon | as above: no door, exit or blockage question naming one is answered Yes, and walks don't answer blockage questions by themselves |

The goal is a free map whose sparkles are not taken (a chest map closes behind the party), else the area's first
chest map (one the boss stands on counts; a boss room with no streets is never a door's target). A known way (a `to`, or one learned earlier) is walked at once. Else, in this order: the doors of this map
not tried yet (stored ones first, nearest first), the door icons the area map shows and the `door_ends` street ends,
then the nearest free map that still has untried doors, last the doors whose question named no map. A map with no
`segs` is walked on the live area map (reported). Yes is answered only to a question that spends nothing and names a
free map or the goal, so another area's chest map is answered No. If a door moves the party into one with no
question, the run goes on as that area and says so. A door known to lead to the goal that only talks stops the run
(the area is not unlocked). At most 8 map changes and 10 minutes without battles; then the run stops with a
screenshot, the party on a free map. When the sparkle map is not found it is left out, told in the outcome.

Every way found is stored on the phone (`door.<dungeon>.<map>.<n>`), written to the trail (`way_found`) and told in
the outcome; `fix-from-trail` prints the `doors:` values to add to the data.

## A ship where the dungeon is picked

With `ship: {title, words}` the door leads to a ship where the dungeon and its level are picked; the macro has the option
`level` (1 to 4). The run knows the ship by its title banner, so it can also start there (no key is spent then). On the
ship it taps only a line naming the dungeon (`words`) or the chosen level, after the ship's "!" when nothing is open,
and answers Yes only to a question naming them that spends nothing. An exchange screen is left. A level that is locked,
not offered or does not open, or anything not found, stops the run with a screenshot, the party still on the ship.
None of this has been seen on the phone yet (ShipPick.kt).

What the Kairos macros assume until a first run shows it (the door survey of 2026-12-24 only saw the four behind one
label, "Temporal Surveillance Ship Kairos", on the Present map, with red keys):

- The ship's title banner reads "Temporal Surveillance Ship Kairos" and the maps' banners do not.
- Where the party arrives, the dungeons are offered at once or by the only "!" there, as lines of text naming the
  dungeon and then "Level <n>" or "Lv <n>", ending in a Yes / No question.
- The fourth map of each is its boss map; its chest and boss are swept for.
- The fourth chest drawn on Ruins of Glory's map 3 is real: the route walks to all four.
- No Cat Express Ticket option: how the door's Skip meets the ship is not known.

## First run of an unchecked map

On arrival the run takes one look at the area map. A party marker at the stored arrival (or at one of the
`ways`), within 0.01 of its x and 0.02 of its y, takes the stored values as they are: walked streets are not needed.
Otherwise it lines the stored layout up with the streets
and the party marker it shows: moved up to 0.05 sideways and 0.03 up or down, and zoomed 0.9 to
1.15 (about the middle of the screen). The area map hides unexplored parts, so a few matching
stairs and street ends are enough, but when they are too few, or two line-ups that fit equally well
disagree, nothing is changed and the run outcome says the stored values were kept (and where the party arrived,
when that is not a stored way in). The walk is
planned over the result. An exit no stored street leads to (a slanted street) is left out of it: the chests
are walked, then the exit is searched by the area map, and both a missing arrival and a missing way are told
in the run outcome. With `ways`, the one the party came in at is the arrival and the other the
exit (remembered on the phone, so a part run that begins there knows).

A map with `units: picture` has no position on the phone at all. The first look finds one scale and shift for
both axes: the street rows' distance on the phone (0.095 to 0.14 of the screen's height) bounds the scale, and
live stairs and street ends are tried against the drawn ones; at least three must meet. The area map draws
only what was walked, so on arrival there is usually too little.

### Picture maps

The game centres a map on the screen ([what was seen](knowledge-base/playing-on-the-phone.md#where-the-area-map-draws-a-map)),
so the party marker on arrival gives the scale: its distance from x 0.5 over the drawn way in's distance from the middle
of the drawn streets. Each way in is tried; the marker's height and the scale's bounds must agree, any walked street
must lie on the result, and ways that fit must agree. The log and the trail say the map was placed this way; it is
**not confirmed on the phone yet**. When no way fits, or the marker is within 0.03 of the middle, the run walks to
place the drawing:

1. The party's street is walked to one end, then to the other, then back to the middle (so the marker covers
   neither end). Battles on the way are fought.
2. If that is not enough to place the drawing, the street's length gives the drawn streets it can be, and so
   where stairs may be. The run walks under one and takes it (at most 6 are tried), and walks that street too.
3. The drawing is placed on both streets by the same rule as above.

No stored position is walked to before the drawing is placed, except to look for a stair. Where the party came
in is remembered on the phone, so a run that begins again on the map can still use it. Placing a drawing does not
set `walk_scale`. With no sure line-up the run stops with a screenshot and the live streets in the log (and the
trail's `placing` events). `fix-from-trail` prints the placed values as screen fractions; store those without
`units`.

So that a wrong value can't loop: at most 3 walks to the exit, 2 looks around that find nothing
(4 in all), 3 goes of fixed steps, and 10 minutes on the map without battles. Then the run stops
with a screenshot and says the map, the party's spot and that the party is still inside; `from`
goes on from there with no key. A title that matches no map, read after the exit of an unchecked
map, is taken as the next map and reported with the text read.

The trail keeps `fit` (stored and live streets, the line-up, the raw title), `stop` (each stop and
whether its chest opened), `exit_taken` and `boss_spot`: what a confirmed map is written from. A party spot in
`stop` and `exit_taken` says `party_from`: `read` (off a map) or `followed` (worked out from hold times). Only a
read spot is a value to store; the log's "stairs taken at" line says the same. When
a run confirmed a map, its `unchecked` and then the dungeon's `tested: false` are removed.

## Drafting a macro from its dungeon page

`another-macro dungeon-draft <id>` reads `docs/knowledge-base/dungeons/<id>.md` (the standard tables of
[docs/templates.md](templates.md)) and writes `macros/dungeon/<id>.yaml` from
`src/another_macro/dungeon_draft_template.yaml.in`, with its paths, its rows in [macros.md](macros.md) and
the progress tables. It never overwrites a macro.

- Read from the page: map names (rare name too), chest counts, the boss, the difficulties (the key
  switches), Cat Express Ticket (`cat_ticket`), required characters, streets, stairs, chests, Horrors,
  arrival and exit (or two `ways`). The era tab, area and label come from the stored door list.
- `portal` in the choices file is copied to the block. `chests_unknown: true` there keeps the Maps table's chest
  count for a map whose picture draws none.
- A way the page only reads ("(our reading)", "arrival or exit") becomes one of `ways`: the run takes the
  one the party came in at as the arrival. A map with no arrival drawn has none: the run takes the party's
  spot and says so.
- A door or stairs icon whose words say no more than where it is counts as one of the two `ways`. On the
  first map a single one is its exit (nothing comes before that map); a boss map's single one is its
  arrival. A blue arrow beside two others is left out.
- In a `pick:` dungeon, a start or safe map with no "Map n" section is stored by name only: the run stops if it
  stands on it. When that is the start map, `start_by_hand: true` makes the macro refuse to run until `from` is 2 or
  higher, so no key is spent to stand there: enter, walk off the start map by hand, then run.
- A boss map whose rows or stairs are not given as y values is treated as one with no picture.
- No `walk_scale` is drafted: the gaps between a drawing's street rows don't tell how far a hold walks.
- A boss map drawn without streets is treated as one with no picture.
- An icon sits on the street row its words name ("... of the top row"), else the nearest row; a chest with
  `the "!" is at (x, y)` is stored there.
- Street rows given as picture pixels make the map `units: picture`, without `path`. A drawn boss map
  with one street row is swept. A stone arch or arch counts as a door; a cooking pot and the icons named in the
  choices file's `skip_icons` are not stops.
- A boss map with no picture is `boss: true, chests_count: 1`: the run sweeps it and says so.
- `random_sparkles: true` in the choices file (the page says a random number of sparkle points spawns on
  each map): every map but the boss's gets `sparkle_icons`, their drawn icons are not stored, and the macro
  gets the `sparkles` option.
- `hunt_horrors: true` in the choices file (a dungeon whose enemies are the stops): the `hunt_horrors` option starts
  on.
- Several rows of type Boss and no map marked `(boss)`: each "boss spot" icon is a stop (`bosses`), their number
  must equal the rows'. "Something to press" and other icons the page can't explain are no stops. The last map's
  one door is its arrival; the portal out has no stored spot, so after its stops the run looks for it, answers Yes
  only to a question about leaving, and says so. With two ways on the last map it leaves by the other one.
- A dungeon of one map with one boss: that map is the boss map.
- A route choice is given in the choices file: `route_after` (how many Maps rows every route shares), `routes` (each one's
  boss, words and own maps) and, on the last shared map, `choice` (the drawn spots, with `choice_count` when more choices
  are drawn than spots are stored). A map's one door on a route's map or a choice map is its arrival.
- `ship: {title, words}` in the choices file is copied to the macro, which gets the `level` option.
- A "Red cross" icon is a chest (a wiki mark).
- "2 green keys" as the entry cost gives `key_cost: 2`, and `very_hard_key: green` when it has Very Hard.
- `areas:` in the choices file (a dungeon with a hub): each area has its `boss` and its `maps` (Maps rows by name,
  the last one its chest map); the first area is the dungeon's own, the others go to `areas:`, and the macro gets the
  `area` option and no `defeat_all`. The names under `free:` become `free` maps: exit icons are their `doors` (or
  what `doors` / `door_ends` say there, or in an area's `doors`), "Sparkle point" icons their `sparkles`; a map with
  no street table has no `segs`. A boss room with no picture is added to each area, named after the boss, then the
  chest map. An area with `boss_on_map: true` has no boss room: its chest map is the boss map (chests, then a sweep
  for the boss), with no exit. A `free:` name with no "Map n" section is a hub no picture draws: it has no doors
  stored, and they are read on the live area map. `maps: {<name>: {arrival, exit}}` answers for a chest map.
- A row the tool can't read for sure stops it and names the page, map and row. The answer goes into
  `src/another_macro/dungeon_choices.yaml` (its header shows the keys), never into a guess.

`another-macro dungeon-draft <id> --questions` writes nothing: it reads on past every gap and lists them all, under
the interview questions of the [map-dungeon skill](../.claude/skills/map-dungeon/SKILL.md), with the page's "Open
questions", required characters and the choices a run has (random sparkles, Horrors, routes, areas, several bosses).
Rows that are only written in a way the tool can't read are listed apart, as no question for the user.

A drafted macro is **not tested**: `tested: false`, every map `unchecked: true`, a description starting
"Not tested yet.", "not tested" in [macros.md](macros.md), "built, not tested" in
[progress.md](progress.md), and it is not offered in the daily routine. While a map is unchecked its values
must equal the page's (a test): a correction goes into both. `another-macro fix-from-trail <trail>` prints
what a first run saw (the line-up applied to the stored values, each stop, where the exit was taken). Once a
fresh run from the door got every chest and beat the boss with no fallback,
`another-macro dungeon-tested <id>` removes every mark (`tested:` stays, as `true`) and offers the macro in the
daily routine; the page's "Route per map" gets the values then.

A drafted macro (one with a `tested:` key) walks a little differently, because its values come from drawings: a
chest at a street's end is walked to into the wall before the first look for its "!", and a party the map already
shows at a chest is not looked up again. An exit within 0.016 of a drawn end is walked into the wall the same way;
one up to 0.036 from it is looked for first, and walked on into the wall when its sign does not show.

At a side room's door the spot is corrected by one minimap read before the sign is looked for. No sign: one area map
read and a walk to the door from there, then the chest's "!" is looked for on the street with no stepping about.

When the next leg's stored steps start at a spot the party is not at (a stop switched off, or a second try at a
chest), the spot is read once and the leg is planned from it.

## Routes

`another-macro dungeon-routes` prints every map's planned route; `--write` writes each map's
`path:` into its macro file (any indent, so an area's maps too), and `--check` fails when one
is out of date (a test runs it).

## The Phantom Crystal Dimension's worlds

The `phantom-crystal` macro has no `dungeon:` block (it isn't an `another_dungeon` run): its
fixed routes are a top-level `worlds:` list, one entry per world, picked by the world's title
banner, each walked from where the party arrives (no area map there).

| Key | Meaning |
|---|---|
| `title` | the world's own words in its title banner, after "Phantom Crystal Dimension" |
| `world` | optional: the world's place in the run (1 = the first world); the route is picked by it only when the title wasn't read (and always for world 1, whose numeral OCR misreads) |
| `bonus` | optional: a bonus world, never counted in the world's number |
| `arrival` | optional: words of the banner on the black of the fade into the world; picks the route before the title |
| `cut_title` | optional: what is left of the name when the title banner is cut; picks the route only when the read is exactly that |
| `route` | the steps from the arrival: `L 1200` / `R 1200` (hold from rest, ms), `U` / `D` (flick), `wait 1.5`, `chest x y` / `cat x y` (tap the "!" nearest that screen spot), `portal x y` (the way on), `stairs x y` (the stairs out of the dimension), `sensationalist` (look for their "!" here: the run stops for the user if it shows), `moves_on` (the world moves on by itself) |

A world with no route, or whose route's "!" doesn't show after a small nudge either way, is
swept (walked end to end in short steps); the app log then has a `route draft for world N:
{title: ..., route: [...]}` line built from that sweep (walls make its holds approximate), to
check on the phone and copy into `worlds:`. Every looked-around world is also named in the run's
outcome ("LOOKED AROUND (no fixed path) in: ...") and in `runs.log` (`looked_around`), so the user
always learns when the run fell back to looking around. Tests: `tests/test_phantom_worlds.py`.

## From a recording to a dungeon map

The user plays one dungeon map by hand while the app records it (macro-forge: `core/docs/recording.md`,
skill `record-run`). `another-macro dungeon-from-recording` turns that recording into a draft of the
map's data (`docs/dungeon-data.md`); `another-macro dungeon-routes --write` then builds the fixed
`path:` as for any mapped map. Recordings stay on the phone and in `/tmp`: never commit one.

```
another-macro dungeon-from-recording /tmp/<name>/recording.json --arrival 0.12 0.45 --name "Area name" [--exit X Y] [--walk-scale S] [--row-step R]
```

### Rules

1. **Arrival** is given (`--arrival`, read off the first area map view): the party's position
   is counted from it.
2. **Position from holds.** A hold right or left moves the party by `walk.yaml`'s distance for that
   many ms, times the map's `walk_scale`. A turn made without lifting the finger (`+L 720`) keeps the
   party's speed: only the extra distance counts. A hold counts from the press, so it fits the table
   when the party stood still (after a tap, a flick or a pause).
3. **Streets and links.** A flick up/down (or a hold up/down, or a turn `+U`/`+D`) is stairs: a link
   at the current x, and a new street one row up or down (`--row-step`, default 0.12, apart). Every
   street's `segs` entry runs from the smallest to the largest x walked on it.
4. **Items are where a banner showed.** A text line from the game profile's `recording.text` (the
   "Obtained ..." banner) puts a stop where the party stood. It is a **fish** or a **jar** when its text
   matches `src/another_macro/scenarios/another_dungeon/templates/recording_rules.yaml`; else a
   **chest** when the move before it was a tap (the chest's "!"), else a **sparkle**. The same
   banner twice at one spot is one stop. Add words to the rules file when the game words an item
   differently.
5. **Exit** is where the recording ended, unless `--exit` says otherwise.
6. Swipes that are not walks and long presses are left out (the draft says how many).
7. The draft's comments list every banner with its time, kind and spot, and every area map view
   (the times to look at).

### What to check (the draft is an estimate)

- Streets' y: the draft's rows are evenly spaced; read the real rows off the map view and set them.
- Drift: battles stop the party and walls stop a hold short, so x is a little off after many holds.
  Compare each item and the exit with the map view and the wiki minimap; fix by hand.
- Items the player skipped, or hidden one-time chests the wiki mentions: decide with the user.
- Then `another-macro dungeon-routes --write`, `python -m pytest -q`, and one check run on the phone
  that collects every item. Say in the pull request that the phone test is still open if it hasn't run.
