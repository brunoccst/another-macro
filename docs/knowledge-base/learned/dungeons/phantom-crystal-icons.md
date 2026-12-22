# Phantom Crystal Dimension: spots on the phone

Source: no picture. The wiki page (revision 334997, shared 2026-12-22) has no area maps, and the
dimension has no area map in the game, so every spot here comes from phone runs (screen x, y fractions
of the "!" as seen after the stored holds). Wiki facts: [external page](../../external/dungeons/phantom-crystal.md).
Stored data compared against: `macros/dungeon/phantom-crystal.yaml` (`worlds:`). Read it before you
change a world's route.

## Conversion

None: there is no map picture. A spot is the screen position of the "!" after the holds before it,
starting where the party arrives. Holds drift, so each "!" found re-sets the party's offset.

## World I (Aldo's Room)

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| "!" on the drawer / window / bed | portal (any one: the outcome is fixed) | (0.64, 0.56) after R 1450 | yes |
| "!" on the kingly-looking cat, notice board | paw stamp album menu (cancel) | not stored | no (skipped) |

## World II (Zol Plains)

Left to right (the user, 2026-12-22): portal, portal, chest 1, chest 2, chest 3, cat. Arrival between
chest 3 and the cat.

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| chest "!" | chest (3) | 0.56, 0.50, 0.54 (y 0.34-0.36), 2026-12-22 | yes (third as 0.50) |
| cat "!" | paw stamp (walks about) | (0.67, 0.37) | yes |
| portal "!" (lake, plant) | way on | (0.44, 0.37) | yes |

## World III (Industrial Ruins)

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| blue-grey chest "!" | chest (3) | 0.33, 0.31, 0.43 (y 0.32) | yes |
| cat "!" | paw stamp (walks about) | (0.33, 0.32) | yes |
| ladder "!" | way on | (0.48, 0.33) | yes (last hold a guess) |

## World IV (Acteul), World V (Baruoki), Final World (Elzion)

Not walked as fixed routes yet (seen 2026-11-11 and 2026-11-26 only): IV = water palace (3 chests on
the right, cat, door "!" shows only close); V = village (3 chests, way on at the crystal pedestal);
Final = 4 blue-grey chests, Sensationalist at the far right, stairs "!" at x 0.58.

## World's Cape (Palsifal Dungeon)

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| chest "!" | chest (4) | 0.50, 0.63, 0.64, 0.64 (y 0.26-0.28) | yes |
| cat "!" | paw stamp (sits still) | x 0.17-0.34 (drifts), y 0.29-0.30 | yes (0.17) |
| stairs "!" | way out (y about 0.234) | (0.46-0.48, 0.24) | yes |

## Nuaru Uplands (bonus world, many cats)

Arrival: cats gather, black screen, "You got 20 stamps" banner. No portal: it moves on by itself after
the third cat.

| Icon | Meaning | Phone x, y | Stored in the yaml? |
|---|---|---|---|
| cat "!" | item | (0.66, 0.22) after R 1450 | no |
| cat "!" | item | (0.38, 0.44) after a further L 500 | no |
| hill cat "!" (shows only close) | item | (0.27, 0.13) after about R 1200 from the left wall | no |

## Ratle shop and Izana building (bonus worlds)

Three straw dummies (Ratle) or, likely, three Cat Daruma (Izana: see the open questions), each with a
"!". No spots stored.

## Against the stored data

- World II: the third chest showed at x 0.54 (yaml 0.50). The stored order walks back and forth; one
  pass right then left is shorter.
- Nuaru Uplands: no route stored; the run looked around (2026-12-22).
- Worlds IV, V, Final: no route stored.

## Open questions

- Exact holds between every stop of Nuaru Uplands and World II (measure on the next White Key).
- Whether the tatami room with three Cat Daruma is the Izana bonus world.
