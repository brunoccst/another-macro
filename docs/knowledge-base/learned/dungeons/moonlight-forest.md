# Moonlight Forest: mapping notes

Links: macro `macros/dungeon/moonlight-forest.yaml` (its `dungeon:` block); wiki facts
[external page](../../external/dungeons/moonlight-forest.md); icons [moonlight-forest-icons.md](moonlight-forest-icons.md).
Last phone check: 2026-12-14. What the project found on the phone; read it before you change this macro.

## How it is entered

- **Reach**: the Present tab shows its label straight away (no sub-map), on one line. Hard = 1
  green key, Very Hard = 1 red key. No "please include" box (seen 2026-11-20). The user runs it
  with party 1.

## Route per map

The data lives in the macro's `dungeon:` block. Every icon of the three wiki minimaps in phone coordinates: [moonlight-forest-icons.md](moonlight-forest-icons.md).

- **Stairs** take a quick flick; a slow hold up only turns the party around.
- **Wiki minimaps** are 1200x675 (16:9) shots of the area map: x = (1.6 x_wiki + 240) / 2400,
  y = 1.6 y_wiki / 1080. Checked 2026-11-20: map 1's arrival marker at 0.609 (wiki 0.610) and its
  Horror icon matched to the pixel. On the wiki pictures the blue box is where the party arrives
  and the red box the way on; the blue star icons are Horrors (Forest Guardian, fought only when
  met). Map 1's big open chest by the arrival is scenery.
- **The way on**: map 1 a door sign over the ground arrow at the top-left street's left end;
  maps 2 and 3 a ground arrow.
- Map 1 (Entrance): the middle street is two parts (the right one starts at 0.525, a wall,
  seen 2026-11-20). Chest 1 sits at the left part's right end (opened with the party at 0.488),
  reached by the stairs up from the bottom street at 0.467.
- Map 3 (Natural / Mysterious Path), measured 2026-11-20: the stairs down to the bottom-left
  street taken at 0.436, 0.430 and 0.427, the top-right stairs at 0.558 and 0.567. The
  bottom-left street runs on to 0.335 and its door sign (the way on) is at 0.357 (at 0.374 the
  sign was out of sight and the run stalled).
- Map 4 (Center, boss; no wiki minimap): the chest a short walk left of the arrival, then on
  left past the glowing pond to "A major trial awaits you beyond this point. Proceed?".

## What the macro's checks are based on

The minimap conversion and stair x values above, each measured on the phone on 2026-11-20.

## Fallbacks left

See [fixed-paths-audit.md](../../../fixed-paths-audit.md).

## Open questions

Nothing open on this page. Icons and what is left to check: [moonlight-forest-icons.md](moonlight-forest-icons.md).

## History

Newest first.

- 2026-12-22: the walk to map 1's chest at (0.407, 0.609) ran into it, and its "Obtained" banner came
  after the macro's read: counted as missed although open (6/7 reported, 7/7 got). The walk now waits
  for the banner and counts the chest.
- 2026-11-20: Hard 7/7 chests in 7m09s, Very Hard 7/7 in 7m06s and, with every fix, 6m28s.
