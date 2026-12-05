# From a recording to a dungeon map

The user plays one dungeon map by hand while the app records it (macro-forge: `core/docs/recording.md`,
skill `record-run`). `another-macro dungeon-from-recording` turns that recording into a draft of the
map's data (`docs/dungeon-data.md`); `another-macro dungeon-routes --write` then builds the fixed
`path:` as for any mapped map. Recordings stay on the phone and in `/tmp`: never commit one.

```
another-macro dungeon-from-recording /tmp/<name>/recording.json --arrival 0.12 0.45 --name "Area name" [--exit X Y] [--walk-scale S] [--row-step R]
```

## Rules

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

## What to check (the draft is an estimate)

- Streets' y: the draft's rows are evenly spaced; read the real rows off the map view and set them.
- Drift: battles stop the party and walls stop a hold short, so x is a little off after many holds.
  Compare each item and the exit with the map view and the wiki minimap; fix by hand.
- Items the player skipped, or hidden one-time chests the wiki mentions: decide with the user.
- Then `another-macro dungeon-routes --write`, `python -m pytest -q`, and one check run on the phone
  that collects every item. Say in the pull request that the phone test is still open if it hasn't run.
