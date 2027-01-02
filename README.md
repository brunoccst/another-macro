# Another Macro

An Android app that plays parts of **Another Eden** for you: the daily routine (login ad,
ad chests, shop ad, cat scratchbook, inbox), Another Dungeon runs, the Phantom Crystal
Dimension and battle grinding. Everything runs **on the phone itself**, with no PC and no
root. The app reads the game screen (screen capture, OpenCV template matching and on-device
OCR), taps through an accessibility service, and follows small YAML macros.

You can also let **your own Claude chat** (claude.ai or the Claude apps) drive the game and
write new macros, through the app's phone connector.

[![Download for Android](https://img.shields.io/badge/Download_for-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/brunoccst/another-macro/releases/latest/download/another-macro.apk)

The button always downloads the latest release. Then follow the [setup guide](docs/setup-android.md).

> **Disclaimer.** This is a personal, educational project, and you use it at your own
> risk. It is not affiliated with Wright Flyer Studios, Gumi or Square Enix. It only
> reads the screen and sends taps, like a macro, and never touches game memory,
> files or network traffic. Automation may be against the game's terms of service.

## See it in action

**A dungeon run.** One tap on ▶, and the app walks the party to the chest, opens it, wins the battle on the way
and reports what it got. The line at the bottom right says what it is doing.

![A dungeon run: ▶ is tapped, the party walks to a chest, opens it, wins a battle, and a message lists the result](docs/media/dungeon-run.webp)

[How a dungeon run works, step by step](docs/writing-scenarios.md#what-a-dungeon-run-looks-like)

**The daily routine.** One tap, and it opens the game, spends the dungeon keys, watches the videos, finds today's
cat, claims the inbox, closes the game and reports each step.

![The daily routine: the game opens, a dungeon key is spent, videos are watched, a cat is found, the inbox is claimed and a message lists every step](docs/media/daily-routine.webp)

[Every macro](docs/macros.md)

**Travel to a dungeon.** The app opens the World Map, goes to the Spacetime Rift, walks to the door and opens the
dungeon's panel.

![Travel: the World Map opens, the party goes to the rift, walks to a glowing door and picks a dungeon on the door's map](docs/media/travel.webp)

[The basic macros](docs/writing-scenarios.md#basic-macros-reuse-them-dont-copy-them)

**Try it yourself.** A clickable page: pick a dungeon macro from the floating menu, set its options, then start,
pause and stop it.

[![The clickable page: the floating menu is opened, frostveil-hollow is picked and started, and the party walks, fights and opens a chest](docs/media/try-a-macro.webp)](https://brunoccst.github.io/another-macro/try/)

[▶ Try a macro in your browser](https://brunoccst.github.io/another-macro/try/)

**More demos**, one per task: [watching the ads](docs/macros.md#watching-the-ads), [the cat scratchbook](docs/macros.md#the-cat-scratchbook), [the inbox](docs/macros.md#the-inbox), [the weekly keys](docs/macros.md#the-weekly-keys), [battles and parties](docs/macros.md#battles-and-parties), [starting and stopping the game](docs/macros.md#starting-and-stopping-the-game).

<sub>The demos are mock-ups drawn for this project: the places, characters and enemy are made up, not the game's.</sub>

## Quick start

1. **Install the app** and turn on taps and screen capture:
   [docs/setup-android.md](docs/setup-android.md).
2. **Pick a macro.** In the app, open **Macros**, tap a macro, set its options and tap
   **Select this macro**. The macros download by themselves.
3. **Play it** from the floating buttons over the game: ▶ start, ❚❚ pause, ■ stop, ↻ restart.
4. **Optional: Claude.** Set up the phone connector (System → Claude) to let Claude play or
   build macros from your chat: [the relay guide](../../../macro-forge/blob/main/relay/README.md) (in macro-forge).

## How it works

```
Claude chat ──(custom connector)──> relay (your Cloudflare Worker) <──WebSocket── Another Macro app
                                                                                     │
                                       screen capture + OCR + templates  ◄───────────┤
                                       accessibility taps / walking      ◄───────────┘
                                                                                  Another Eden
```

- **The app** (`android/`) holds the permissions, capture, vision, the macro runner, the
  floating buttons and the phone connector. Its UI has a sidebar with four pages: **Home**,
  **Macros** (tabs: In use, Daily, Another Dungeon, Items, Farming, Game, Basic, Other, Custom),
  **Statistics** (every macro run, with totals and graphs) and
  **System** (Setup, Claude, Settings, Updates, Log).
- **The macros** (`macros/`) are YAML files. They are not built into the app: CI packs them
  with their templates and data and the app downloads the pack, so a macro fix reaches the
  phone without an app update. See [the macro library](docs/writing-scenarios.md#the-macro-library).
  What is inside one, and how a dungeon is walked: [how a macro works](docs/writing-scenarios.md#how-a-macro-works).
- **The logic** (battles, Another Dungeons, routes, cat scratchbook, Phantom Crystal) ships as a
  downloadable logic pack, so most app changes also arrive without an install. See
  [the Android app](../../../macro-forge/blob/main/docs/android-app.md) (macro-forge).
- **The phone connector** turns the app into an MCP server that you add in claude.ai as a
  custom connector. A small Cloudflare Worker on your own account relays it (macro-forge's `relay/`, at `core/relay/` here).

## Macros

The app shows its macros in groups, one tab each (Macros page). The full list, with a link to
each macro's file, is in [docs/macros.md](docs/macros.md).

- **Daily**: the things the game resets every day: the 5 menu ad chests, the shop ad, the cat
  scratchbook and the inbox, each on its own, or all of them in one go with `daily-routine`
  (which also starts and closes the game, and spends the dungeon keys before and after the ads
  in the dungeon picked for each key colour). The app's Daily schedule can run one by itself after
  the game's daily reset.
- **Another Dungeon**: one macro per dungeon. Each does one or more runs: it enters with the
  chosen key (or skips with a Cat Express Ticket), walks a fixed route to every chest (fighting
  on the way), optionally clears the enemies left, then the boss. It stops at 0 keys (never
  buys) and reports a White Key; the Phantom Crystal Dimension a White Key opens has a macro
  too. Which dungeons have one so far: [docs/macros.md](docs/macros.md#all-dungeons).
- **Items**: one macro per page of the Items menu, and `list-items`, which runs the ones you
  switch on. What they read is saved on the phone, searchable on the macro's page.
- **Farming**: repeated grinding of one thing (empty for now; `grind-battles` in Basic walks a
  map and fights every encounter).
- **Game**: turning the game on (with the daily login-bonus ad) and off the clean way.
- **Basic**: building blocks the other macros run (one battle, watching an ad, opening a menu
  page, picking a party...). Some, like `grind-battles`, also work on their own.
- **Other**: macros that fit no group above (none yet).
- **Custom**: drafts Claude saves on the phone while making a new macro; ones that work move to
  the library for everyone.

Battles use one skill choice per party slot (`skill_1`..`skill_4` = auto or skill 1-4), and the
dungeons a party by its number. Both are **Global parameters** (System → Settings), set once and
used by every macro that fights; each macro's own option starts as "Global" and can be set to its
own value instead. Macro options save as soon as you change them.

### Safety

- **Never spends premium currency or confirms a purchase.** Every tap goes through a purchase
  guard, and purchase screens are refused.
- Taps happen only while Another Eden is in front.
- Through the connector, anything that can't be undone (selling, discarding, exchanging...)
  asks you on the phone first.

## Writing macros

Ask Claude in a chat with the phone connector ("make a macro that ..."): it captures the
templates it needs, saves the macro as a **Custom** draft and tries it. Macros that work are
then added to `macros/<group>/` here, for everyone. The format is in
[writing macros](../../../macro-forge/blob/main/docs/writing-macros.md) (macro-forge) and this game's notes in [docs/writing-scenarios.md](docs/writing-scenarios.md).

## Progress

What is done and what is left, per process and task (every dungeon, every cat):
[docs/progress.md](docs/progress.md).

## Docs

- [docs/setup-android.md](docs/setup-android.md): install and set up the app
- [Relay guide](../../../macro-forge/blob/main/relay/README.md): the Claude phone connector and its relay (macro-forge)
- [docs/writing-scenarios.md](docs/writing-scenarios.md): this game's macros, the macro library and basic macros, its Kotlin steps, input notes, run trails
- macro-forge: [writing macros](../../../macro-forge/blob/main/docs/writing-macros.md), [the Android app](../../../macro-forge/blob/main/docs/android-app.md), [the game profile](../../../macro-forge/blob/main/docs/game-profile.md)
- [docs/progress.md](docs/progress.md): progress per process and task
- [docs/macros.md](docs/macros.md): every macro, every Another Dungeon and the plan for their macros
- [docs/knowledge-base/](docs/knowledge-base/README.md): everything known about the game, one page per dungeon or topic, with the wiki's facts and the project's own findings in separate sections
- [docs/dungeon-data.md](docs/dungeon-data.md): dungeon map data and how a recording becomes a map

## Development

```bash
pip install -e '.[dev]'
python -m pytest -q                      # macro pack and routes (no phone)
gradle -p android testDebugUnitTest      # app unit tests
cd core/relay && npm test                # relay (macro-forge)
```

CI builds every pushed branch: the APK, the logic pack and the macro pack go to the pre-release
`dev-<branch>`. Phones on a dev build follow their branch (normally `main`) and update
themselves. An official release `vX.Y.Z` carries its own macro pack.

Screen templates and data files are in `macros/pictures/`. The Python package (`src/another_macro`)
holds the data tools, such as `another-macro dungeon-routes` / `cat-routes`, which plan the fixed
walking routes the macros follow.

### The Android app

The app is macro-forge's Android core (the `core/` submodule, Gradle module `:core`) with this
game's parts in `android/app`. How the app works (screens, phone connector and its safety layer,
updates, the macro library, templates) is documented in macro-forge:
**[the Android app](../../../macro-forge/blob/main/docs/android-app.md)**, and
[the game profile](../../../macro-forge/blob/main/docs/game-profile.md) (`core/docs/` in a checkout).

#### What this app adds

- `game.yaml` (repo root): Another Eden's package and activity, safety words (Chronos Stones,
  Tsubura, paid stones), macro groups (Daily, Another Dungeon, Farming, Game, Basic, Other,
  Custom), Claude notes, the dungeon run report fields, the app id `anothermacro.app`.
- `android/app/src/main/java/anothermacro/logic/`: the game plugin `AnotherEdenPlugin` and its
  steps (battles, Another Dungeons, routes, area navigation, the cat scratchbook, the Phantom
  Crystal). It ships in the logic pack with the core's logic, so most changes reach the phone
  without an install.
- `android/app/src/main/res/`: the app's name, launcher icon and floating-button art.
- `android/app/src/test/`: the unit tests (`gradle -p android testDebugUnitTest`, no device).

#### Build

`git submodule update --init`, then `gradle -p android assembleDebug logicPack`. CI
(`.github/workflows/android.yml`, which calls macro-forge's `app-build.yml`) builds the APK and the logic pack and publishes each pushed
branch as the pre-release `dev-<branch>`. It is signed with the permanent key from the
`ANDROID_KEYSTORE_B64` / `ANDROID_KEYSTORE_PASSWORD` secrets, so updates install over an
existing copy. Keep a backup of that key: without it installed apps can't be updated.

Releases: run `.github/workflows/release.yml` (macro-forge's `app-release.yml`) by hand on main with the version (it creates the
tag). It publishes the signed APK as `another-macro.apk` and its macro pack `macros.zip`, with
`docs/releases/<tag>.md` above the generated notes. The releases page keeps the latest official
release, main's dev build and the builds of open pull requests
(`.github/workflows/release-cleanup.yml`).

#### Install / first run

See [docs/setup-android.md](docs/setup-android.md).

#### Testing from a computer

`adb shell am start -n anothermacro.app/macroforge.MainActivity --es run grind-battles --es params "battles=3"`
and `adb logcat -s MacroForge` for the log.

## License

MIT, see [LICENSE](LICENSE).
