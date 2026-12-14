# Run trails: what this game adds

macro-forge keeps a trail of every run (`core/docs/run-trails.md`: taps, holds, screens, log, fallbacks;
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
