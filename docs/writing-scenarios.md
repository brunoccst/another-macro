# This game's macros

The macro format, "How it works", inner macros' options and templates are the same for every game
and are documented in macro-forge: **[writing macros](../../../../macro-forge/blob/main/docs/writing-macros.md)**
(`core/docs/writing-macros.md` in a checkout). This page holds what is particular to Another Eden.
The list of macros and the basic macros to reuse are in [The macro library](#the-macro-library) below.

## How a macro works

The short version, for reading a macro file. Each part links to the page with the details.

How the files point to each other:

```mermaid
flowchart LR
    macro["macros/&lt;group&gt;/&lt;name&gt;.yaml<br/>screens, handlers, options"]
    base["macros/shared/<br/>what dungeon macros share"]
    templates["macros/pictures/&lt;folder&gt;/<br/>library.yaml, PNG crops, data files"]
    other["other macros"]
    game["game.yaml"]
    plugin["AnotherEdenPlugin.kt"]
    steps["AnotherDungeon.kt,<br/>Teleport.kt, ..."]
    macro -- "picture_folders:" --> templates
    macro -- "run:" --> other
    game -- "plugin:" --> plugin
    macro -- "game step, by name" --> plugin
    plugin --> steps
    macro -- "shared:" --> base
    steps -- "reads the dungeon block" --> macro
```

How they reach the phone:

```mermaid
flowchart LR
    subgraph repo["Repositories"]
        yaml["Macros and templates"]
        kt["Kotlin steps (.kt)"]
    end
    subgraph phone["On the phone (app)"]
        runner["Runner: runs any macro"]
        game["Game steps"]
    end
    yaml -- "CI: macro pack" --> runner
    kt -- "CI: logic pack" --> game
    runner -- "calls a step" --> game
```

### Screens and handlers

A macro is a YAML file in `macros/<group>/`. The app takes a screenshot, finds the first screen in `screens:` that
matches it, runs that screen's `handlers:`, and repeats until a handler stops the run. A screen is recognised by
**templates**: small crops of buttons or icons, kept in the `macros/pictures/` folders the macro lists (`common` always). A handler does one small step
(tap, wait, run another macro), and the next screenshot decides what comes after. If nothing matches, `unknown:` runs.

```mermaid
flowchart TD
    start["setup:"] --> shot["Take a screenshot"]
    shot --> match{"First screen in screens:<br/>whose templates are visible?"}
    match -- "one matches" --> handler["Run its handlers:"]
    match -- "none" --> unknown["Run unknown:"]
    handler --> done{"stop:, a safety rule<br/>or the stop button?"}
    unknown --> done
    done -- "no" --> shot
    done -- "yes" --> over["Run ends"]
```

A macro also has **options** (`params:`, shown in the app), and it can reuse other macros with `run:`, whose options
come along. A routine such as `daily-routine` has only `steps:`, a list of macros run one after another. The format:
[writing macros](../../../../macro-forge/blob/main/docs/writing-macros.md) (macro-forge). The shared macros:
[basic macros](#basic-macros-reuse-them-dont-copy-them).

### YAML files and Kotlin files

The `.yaml` file says **which** steps run and with what settings. The `.kt` files say **how** a step works. They meet
by name: each step a macro can use is either built into the app or listed in `actions` in `AnotherEdenPlugin.kt`.

| Step in a macro | Who runs it |
|---|---|
| `tap`, `wait`, `run`, `if`, ... | the generic runner (macro-forge, `logic/FlowRun.kt`) |
| `another_dungeon`, `teleport`, `pick_party`, ... | this game's plugin, which calls the step's Kotlin file (`AnotherDungeon.kt`, `Teleport.kt`, `Party.kt`, ...) |

For example, `- another_dungeon: astral-ruins` in a handler goes this way:

1. The runner sees a step that is not built in and hands it to the plugin (`game.yaml` `plugin:`).
2. The plugin calls `AnotherDungeon.run` with the name.
3. `AnotherDungeon.kt` reads that macro's `dungeon:` block (`macros/dungeon/<name>.yaml`), and the options chosen in the app.
4. It plays the whole run, then returns why it stopped, which ends the macro.

So a Kotlin step can use other macros and data too: `another_dungeon` runs `battle` and `pick-party`, and takes over
their options. A change to a map is a YAML change. A change to behaviour is a Kotlin change. Neither needs an app
install: macros download as a pack, and these Kotlin files as the logic pack. The list of steps:
[the game's own steps](#the-games-own-steps).

### Dungeon macros

A dungeon macro's handlers all call one Kotlin step, `another_dungeon: <name>`, so a run can start on the field or in
a battle. The step is the same code for every dungeon (`AnotherDungeon.kt`): entering, walking, battles, chests and
the boss. What differs is the options and the `dungeon:` block, the **map data**, both in that dungeon's one file,
`macros/dungeon/<name>.yaml`. The options and handlers all dungeons share are in `macros/shared/another-dungeon.yaml`;
the macro pack puts the two together. The Phantom Crystal
Dimension has its own step and data ([dungeon data](dungeon-data.md#the-phantom-crystal-dimensions-worlds)).

Per map, the data holds the streets (`segs`), the stairs (`links`), the stops (`chests`, `sparkles`, `fish`, ...),
where the party arrives and where the exit is. Some maps are done by fixed moves (`steps`) instead, and most boss
maps have no layout: they are swept. All fields: [dungeon data](dungeon-data.md#a-map).

### What a dungeon run looks like

![A dungeon run from the tap on ▶ to the result message](media/dungeon-run.webp)

[▶ Play it with sound](https://brunoccst.github.io/another-macro/#dungeon-run). The demo is a mock-up drawn for this project; "Frostveil Hollow" is a
made-up dungeon with one map and one chest.

| | What the app does |
|---|---|
| ![The party walks to a chest with a "!" over it](media/dungeon-run-1.jpg) | **Walks to the stop.** ▶ starts the macro and the buttons fold away. The ring turns blue, and the line beside it names the map and the stop. The walk is the map's stored `path:`. |
| ![The chest is open and a banner names the item](media/dungeon-run-2.jpg) | **Opens the chest.** It finds the "!" on the screen and taps it, never a guessed spot. The "Obtained" banner is read for the result message. |
| ![A character strikes an enemy; four skills are shown below](media/dungeon-run-3.jpg) | **Fights.** A battle can start on the way. It uses the skills set in the macro's options, then walks on from where the party stands. |
| ![A message lists the result, chests, battles and items](media/dungeon-run-4.jpg) | **Reports.** The message lists the chests, battles, items and where the time went. A missed chest or a search for the way is named here too. |

The [clickable page](https://brunoccst.github.io/another-macro/try/) plays a mock run like this in the browser:

| | |
|---|---|
| ![The floating menu is open and the macro list shows](media/try-a-macro-1.jpg) | Pick the macro from the floating menu. |
| ![The party walks and the log line names the stop](media/try-a-macro-2.jpg) | ▶ starts it. |
| ![A battle against a made-up enemy](media/try-a-macro-3.jpg) | It fights on the way. |
| ![The message that lists the result](media/try-a-macro-4.jpg) | It reports what it got. |

### Where the walk comes from

```mermaid
flowchart TD
    source["Wiki page or recording"] -- "dungeon-draft,<br/>dungeon-from-recording" --> data["Map data in macros/dungeon/*.yaml<br/>segs, links, chests, arrival, exit"]
    data -- "dungeon-routes --write<br/>(once, on a computer)" --> path["Stored path:"]
    path --> usable{"Can the phone use<br/>the stored path?"}
    usable -- "yes" --> follow["Follow the holds and flicks"]
    usable -- "no, or there is none" --> plan["Plan the walk on the phone<br/>from the map data and the area map"]
```

A map's `path:` is a walk calculated once from that data (`another-macro dungeon-routes --write`) and stored in the
file: hold right or left for so many milliseconds, flick up or down. On a confirmed map the app follows it without
opening the area map. It is calculated again only when the map data is corrected.

Many maps have no stored `path:`, and some stored ones are replaced. The phone then works out the way during the run:

| Case | Why nothing fixed can be used |
|---|---|
| No stored arrival | The source does not say which way the party comes in (`ways`), or draws none, or maps are picked at random |
| `units: picture` | The positions are pixels of a wiki drawing: the first look at the area map places them |
| `warps` | Only the phone's planner walks "!" pairs |
| Sparkles that move | They are read on arrival, then visited with the chests in one order |
| Unchecked map | One look on arrival. The stored path is kept only if the map is where the data says, and the run has just come in |

**Missed chests are named.** When a dungeon run ends with fewer chests than its maps store, the outcome lists each missed
one: map, chest number (the order the map stores them), stored spot, why (no "!", the side room's door, the walk given up,
never reached) and, when it is certain, what the wiki lists in it. A chest counted after a "!" with no "Obtained" message
is listed under `check:`. Fish are named the same way. A map walked by `steps` has a count and no spots, so its missed
chests carry a number only. The rewards come from `macros/pictures/another_dungeon/chest_loot.yaml`, generated from the
dungeon pages by `another-macro chest-loot --write` (a test keeps it current): a reward is certain when the map has one
chest, all its chests list the same, or the page says which of two is left and which right.

A battle does not end the path: the app reads where the party is and walks the rest. A missed chest gets a second
try by the area map. When a run leaves the fixed path or searches, the run outcome says so.

A dungeon that no run has confirmed has `tested: false`, and its maps `unchecked: true`. Which ones are confirmed:
[progress](progress.md). How a map's data is made, from a wiki page or a recording:
[drafting](dungeon-data.md#drafting-a-macro-from-its-dungeon-page) and
[recordings](dungeon-data.md#from-a-recording-to-a-dungeon-map).

## Where they live here

- Library macros: `macros/<group>/<name>.yaml`, groups `daily`, `dungeon`, `farm`, `game`,
  `basic`, `other` (game.yaml `groups:`). `.github/workflows/macros.yml` packs them
  (macro-forge's `core/tools/macroforge_pack.py`, with game.yaml `pack:` and `plugin_steps:`) as
  `macros-<branch>`.
- Pictures (templates) and data files: `macros/pictures/common/` (always loaded) and
  `macros/pictures/<folder>/` (a folder a macro lists in `picture_folders:`), each with its
  `library.yaml`.
- `python -m pytest -q tests/test_macro_pack.py` checks every library macro: YAML, names, groups,
  picture folders, that every `run:` names a macro that exists, and each macro's "How it works".
- `macros/basic/grind-battles.yaml` is a complete example.

## The game's own steps

The game plugin (`android/app/src/main/java/anothermacro/logic/AnotherEdenPlugin.kt`, game.yaml
`plugin:`) adds the steps written in Kotlin:

| Step | |
|---|---|
| `fight: skill_` | fight the battle on screen with `skill_1`..`skill_4` and the Another Force options |
| `another_dungeon: <id>` | run that Another Dungeon (`AnotherDungeon.kt`) |
| `phantom_crystal: true` | the Phantom Crystal Dimension with a White Key (`PhantomCrystal.kt`) |
| `find_feather`, `read_cat_clues`, `cat_daily` | the cat scratchbook (`CatDaily.kt`, `CatRoute.kt`) |

They describe themselves under "How it works" (`HowItWorks.kt`: a dungeon's maps, chests,
sparkles, fish, jars, its route, the boss, and what keys, runs, party, clear first, cat ticket,
White Key and the collect switches change). Change what such a step does, change its words there
too. `another_dungeon` and `cat_daily` fight with the basic macro `battle`, so macros using them
take over `battle`'s options (`stepUses`).

## Macro notes for this game

How the game behaves on the phone (walking, battles, ads, closing the game) is in the knowledge
base: [playing-on-the-phone.md](knowledge-base/playing-on-the-phone.md).

- **Another Dungeons:** see `.claude/skills/map-dungeon/SKILL.md` and
  [dungeons/](knowledge-base/dungeons/README.md) (entry, Skip, the "Continue to
  skip?" box, the boss gate, the area map's quirks, what never to tap).
- **Cat Scratchbook routes:** `macros/pictures/cat_scratchbook/cat_spots.yaml` holds, per
  clue location, the era, continent, place, sub-location, and on the area map the arrival spot,
  the streets, the cat's start and drift, and the map's `walk_scale`. A dark map whose view barely changes while walking
  takes `camera_lags: true` (the walk's lagging-camera mode, as in dungeon data). Trips start at point zero
  (World Map on Present with Baruoki on screen), then the era tab, Expand → continent where
  needed, and the label by OCR. `another-macro cat-routes --write` turns the area data into each
  spot's fixed `path`; `--todo` lists what each spot still needs measured. The app
  (`CatRoute.kt`) falls back to the feather steering for any spot or step that doesn't match.
  A cat on a map that isn't a travel point can have `enter` (flicks right after the trip) and
  `approach` (holds in ms and flicks, e.g. `[R 2000, D, R 10000, L 1000, D]`) for the maps in
  between that have no area map to walk by; both run before the spot's own `area`. Its `area`
  is then measured on the cat's map, from where the approach ends.
  A spot with an `approach` that ends by the cat and no area map at all (Hot Springs) adds
  `sweep_ms: [left, right]`: the app counts it as a fixed route, walks the approach, and sweeps only
  that many ms of walking each side before looking around (logged and listed as LOOKED AROUND).
  A spot with no route yet is measured by the app itself the first time its cat shows up
  (`CatSurvey.kt`, before the hunt): streets and stairs read from the area map, the arrival,
  the feather, a 3000 ms hold for `walk_scale` and a few feather reads for the drift. It logs one
  `MEASURED cat spot: {...}` line (`macro_status` with `find: "MEASURED cat spot"`, `lines: 600`)
  and the run's outcome names the spot. The log is short, so the lines can scroll away: the
  app keeps every measurement, and `cat-scratchbook` with `mode: measured` logs them all again
  at any time (no game needed). Save those lines to a file and run
  `another-macro cat-routes --import <file>`: it adds the areas (hand-measured ones are kept
  unless `--force`) and writes their paths. Check the imported streets against a look at the
  area map; the street reading is approximate.
  Right after that cat is caught, the app opens the area map once more and keeps where the party
  stands as `found_at` in the same measurement (and logs the line again): the import takes it as
  the cat's spot before the survey's feather read, which a quest marker can hide. A saved
  measurement whose arrival or cat is on no street is measured again next time. A measurement
  with no streets or arrival (only `found_at`) is skipped by the import: measure that map by hand.
- **Lists:** the inbox macro opens `text_row_without('utc', 'opened', 0.15, 0.86)`, the first
  item not opened yet.

## The macro library

These are the macros of the Another Macro app. They are **not built into the app**: on every
push, CI (`.github/workflows/macros.yml`) packs this folder (macros, pictures and data)
(macro-forge's pack tool, `core/tools/macroforge_pack.py`) and publishes it as the pre-release `macros-<branch>`. The
app downloads the pack of the branch it follows (`main` for releases) and updates it by itself,
so a change here reaches phones without an app update.

One folder per group, the same as the app's tabs (a macro's `group:` must match its folder).
Every macro is listed once, in [macros.md](macros.md#all-macros).

### Basic macros: reuse them, don't copy them

A macro runs another one with `run:` and goes on when it ends:

```yaml
- tap: shop_watch_button
- wait: 3
- run: {macro: watch-ad, until: [shop]}
- log: "the commercial: {result}"     # result = how it ended ("rewarded", "back to shop", ...)
```

- `params:` are expressions of the calling macro, for what the caller decides itself (e.g.
  `run: {macro: grind-battles, params: {until_cleared: true}}`); missing ones take the basic
  macro's options. Don't pass on an option of your own just to set the basic macro's: its options
  come along by themselves (below).
- `until:` names screens of the calling macro: the basic macro also ends when one of them shows
  (after the caller's screen was gone once, or 12 s). Its own screens are checked first.
- Its counters (`stats`) are added to the caller's. A stop request or a safety stop ends both.

| Basic macro | What it does | Used by |
|---|---|---|
| `watch-ad` | waits out the commercial that just started, presses Back to close it (again if needed), taps the reward dialog's OK (or the premium thank-you's Close) | `start-game`, `daily-ads`, `shop-ad` |
| `battle` | fights the battle on screen to its end; `skill_1`..`skill_4` = auto or skill 1-4 per party slot (all auto = plain Attack every turn); `another_force` (off), `af_start` (half or full) and `af_skill_1`..`4` (same, attack, 1-4) say when to use Another Force and what each slot repeats in it (never changes the battle speed; a lost battle's "Do you wish to continue?" is answered Quit, never Continue); ends with `won` / `none` / `failed: party lost` | `grind-battles`, the cat hunt's and the cat routine's encounters; the Another Dungeon fights use its skills (the boss: the dungeon's boss skills when set) |
| `grind-battles` | walks back and forth and runs `battle` for every encounter, until `battles` are won | for clearing a map |
| `open-menu` | from the field, opens the game's menu | `open-menu-page`, `pick-party` |
| `open-menu-page` | opens one page of the menu (`page`: `ads` = the commercials chest, `shop`, `inbox`) with the game open (it never opens it): runs `open-menu` on the field, then taps the page's button; ends with `<page> open` (or `no commercials left today` for `ads`) | `daily-ads`, `shop-ad`, `inbox` |
| `pick-party` | runs `open-menu`, then Menu → Party: puts party `party` (1-10, its number in the game's list; never a name) in front, then runs `back-to-field`; ends with `party N picked` | every dungeon macro's `party` option |
| `back-to-field` | presses Back until the field shows | `stop-game` |
| `teleport` | travels by the World Map: `era` tab (another continent first when that tab is greyed out), Expand → `continent` (left out when the view is already on it), the `area` label when the place sits in its panel or mini map (islands by themselves), the `place`'s label (the view is found by its labels and panned straight there; else the stored path, else every Expand entry, remembering where it was found), the `destination` in its panel, Yes; ends on the field with `arrived at <place>` | the cat scratchbook's trips, every dungeon macro's way to the Spacetime Rift (`go_to_door`) |
| `dungeon-door` | goes to the Another Dungeon door and opens one dungeon's panel: the Rift trip and the door's "!" (`go_to_door`), the era tab, the stored `continent`/`area`/`label` of the dungeon (`macros/pictures/another_dungeon/known_doors.yaml`; the view is located by its labels and panned straight to the label's stored spot; a label not found that way is searched for, the nearest parts first and never a part twice, its spot is remembered, and the stop reason says so; a trip that takes more drags than needed is reported as a fallback; an entry's `difficulty` sets an icon screen's switch when none is asked for); `mode: map_doors` checks every confirmed door (entries not marked `unchecked`); `mode: survey` (`logic/DoorSurvey.kt`) sweeps every era tab (or the `era` option only) and continent, opens each panel, taps Hard / Very Hard only to read the box, and saves one line per panel to the list "Door survey" (connector `read_list`) and the log; neither spends a key; ends with `at <dungeon>'s door panel`, or `white key held` | every dungeon macro (the 7 Another Dungeon macros and the Phantom Crystal Dimension) |
| `start-game` (Game) | opens the game, takes the login-bonus ad, stops on the field | the daily routine; `daily-ads` and `shop-ad`, only to bring the game back after a commercial took it away |

**The caller takes over the basic macro's options.** A macro that runs a basic macro (with
`run:`, as a routine step, or through a Kotlin step such as the dungeon fights) gets that macro's
options among its own, as `<macro>.<option>` (`battle.skill_1`), without declaring them: every
dungeon macro has its own battle skills, set in its own options under "Battle options". Unset,
they are the basic macro's own setting, and that starts as "Global": the Global parameters'
skill (System → Settings, game.yaml `globals:`). The dungeons' `party` follows the Global
parameters' party the same way (`global: party`) when set to "Global"; all dungeons start on Global. System → Settings → Global parameters has "Reset all to Global" per setting and "Reset every macro to Global", to put every macro's own value back on the global. Options the caller always passes in `params:`, or has
itself under the same name, are left out. Details: [writing macros](../../../../macro-forge/blob/main/docs/writing-macros.md#inner-macros-options-come-along-by-themselves).
So a basic macro runs with its own options as the user set them, then the caller's settings for
it, then the caller's `params:`.

The Another Dungeon map clearing (after a map's stops, the enemies left until "The enemies have
disappeared", like grind-battles with `until_cleared`; the `defeat_all` option) stays inside `AnotherDungeon.kt`: it walks
by the map's layout to keep the party's position for the fixed chest paths, which plain
grind-battles walking would lose. Its fights are the battle macro's step with the dungeon macro's Battle options, the boss with the
dungeon's boss skills when set; the dungeon runs that step itself (not the macro) because it
must tell the boss by its name on the first turn and read the White Key off the results.

![Travel by the World Map to the dungeon door, then the dungeon's panel](media/travel.webp)

`teleport` and `dungeon-door` in one run ([▶ with sound](https://brunoccst.github.io/another-macro/#travel)). The demo is a mock-up drawn for this project.

| | What the app does |
|---|---|
| ![A made-up world map with the "???" tab picked](media/travel-1.jpg) | **Picks the era and the place** on the World Map. |
| ![The party stands by a glowing door with a "!" over it](media/travel-2.jpg) | **Walks to the door** from where the trip ends, until its "!" shows. |
| ![The door's own map with three made-up dungeons](media/travel-3.jpg) | **Picks the dungeon** on the door's map. |
| ![The end message: at the dungeon's door panel](media/travel-4.jpg) | **Stops with the dungeon's panel open** and says so. |

`daily-routine` chains them with the daily macros ([▶ with sound](https://brunoccst.github.io/another-macro/#daily-routine)):

![The daily routine from one tap to its end message](media/daily-routine.webp)

| | Step |
|---|---|
| ![The login bonus box with a Watch Video button](media/daily-routine-1.jpg) | Opens the game and takes the login bonus. |
| ![A dungeon chest being opened](media/daily-routine-2.jpg) | Spends the dungeon keys. |
| ![The video rewards, three of five chests open](media/daily-routine-3.jpg) | Watches the video rewards. |
| ![The message that lists every step of the routine](media/daily-routine-4.jpg) | Reports every step. |

### Library macros and custom macros

What Claude and the user make is for every user, so it belongs here. A macro Claude saves on the
phone with the connector's `save_macro` lands under **My macros** as a draft for trying it out; once
it works and fits a category (Daily, Another Dungeon, Farming, Game, Basic), publish it here in
`macros/<group>/` (a PR), built from the basic macros, and delete the phone copy
(`delete_macro`). My macros stays for exceptional one-offs and, later, macros users make themselves.

### Rules

- Options screen: an option's `help:` is at most two short sentences (100 characters). What a run
  always needs (keys, runs, party, White Key, Defeat all) is shown; the rest goes in a `section:`:
  `What to collect`, `Items it may use`, `Boss fight` or `Test runs`.
- Reuse: before writing steps into a macro, check whether that part is (or should be) a basic
  macro, and run it. Never copy a basic macro's options into the caller: they come along by
  themselves.
- A `set:` value is an expression: write `''` for empty text, never an empty value (it crashes
  the macro; the pack check refuses it).
- Generic: party slots and skill numbers, never character names. A user's own choices
  (e.g. skill 4 for slot 1) are options they set in the app, which keeps them per macro.
- Never spend premium currency or confirm a purchase (the app refuses taps in the shop anyway).
- `python -m pytest -q tests/test_macro_pack.py` checks the set: YAML, names, groups, template
  folders, and that every `run:` / routine step names a macro that exists.

## Calibrating walks

Dungeon, Toto and cat walks hold and follow by the same hold-time formula (`WalkModel.kt`), so what this macro
measures is what they use, and they look for a pause in the view's scroll in the same way
([dungeon data](dungeon-data.md#pauses-in-a-walk)).

The macro `calibrate-walk` checks how well the time the finger was down predicts where a walk ends.
Start it on the field, in the middle of a long street of a town (no battles, no keys). `span`
(default 0.1 of the map's width) is how far left and right of the start the party may walk; walls
end the range. Use `from` and `to` to run one part (holds, swipes, stroke, goals, freezes), and `reps`, `goals` and `freezes` to set its size.

The prediction, in seconds and map widths: `0.0292 x held - 0.0050 x planned slide x (0.1 / reach) -
0.0023`, times a scale measured in the town as the run goes. The area map after each walk is the
truth; the marker nearest the predicted spot is taken. Gold map icons look like the party marker, so the
run first walks a little and takes the blob that moved; blobs that did not move are icons. A walk that ends at a street's end is left out.
The game sometimes pauses for a second or two while the finger is down (about every 60 s), so the
walk ends short. The macro reads the view's scroll over time: a walk was paused when the view starts to
move later than 0.9 s, or stands still for more than 0.9 s on the way. A view that walks scrolls on for
a moment after the finger lifts, so a pause that runs into the lift shows too: the view already stood
for 0.15 s or more and does not scroll on. A short walk whose view never moved, also after the lift, was
paused all of it. The paused time's distance is
taken off the predicted spot (no map is read for that), and a goal walk that ended short is closed with
a short walk. A walk with a gap of over 0.5 s between frames is reported as unsure. Part `freezes` starts
walks just before the next expected pause and saves a screenshot during one (that walk is not scored).

Each walk is logged and saved in the trail as `calib_walk`: asked and held time, the scroll over
time, the spot before and after, the prediction, the pauses found and every marker seen. The gate,
before dungeons walk this way, counts normal walks (those that did not stop more than 0.010 short):
80 of 100 within 0.003 and 99 of 100 within 0.005, at most 5 in 100 wrongly taken as paused, and at
least 15 short stops, every one noticed and ended within 0.005 without the area map. To judge it, run
`from: goals`, `goals: 50` and `freezes: 10` in two towns and add the two results.

## Run trails: what this game adds

macro-forge keeps a trail of every run (`core/docs/recording.md`: taps, holds, screens, log, fallbacks;
connector tools `list_trails`, `read_trail`, `list_fallbacks`). This game's steps add (logic pack
`Trail.kt`; an app without the trail API skips them):

| Kind | From | Fields |
|---|---|---|
| `arrival` | dungeon map read | dungeon, map, title |
| `leg`, `leg_end` | each walked leg | map, target, from, goal, steps / pos |
| `pickup` | rewards read | map, items |
| `exit` | leaving a map | dungeon, map, exit |
| `teleport` | World Map trip | place, era, searched, hop, arrived |
| `note` | a choice told in the outcome (nothing bought, a box cancelled) | kind, text |

**Fallbacks.** Every entry a dungeon run reports as `searched`, `discovered` or `missed`, every World
Map search, every Phantom Crystal world looked around and every cat spot looked around is a fallback
with its map, dungeon and followed position. The same spot gets the same key whatever made the run
leave the fixed path; when the fixed leg, trip or cat route works, a `fixed` event closes it.

**Fixing them.** Save the trails with `read_trail` (outside the repository: they hold positions and the
log), then `another-macro fix-from-trail trail.jsonl ...` prints a draft per spot: how often, its
fields, and where the run was right after. A thread then corrects the macro's `dungeon:` block, the cat
spot list or the place list in one pull request.
