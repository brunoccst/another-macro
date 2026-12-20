# Toto Theater World, Magical Forest: icons on the game's area map (learned)

Source: a screenshot of the game's area map of the Magical Forest that the user shared on
2026-12-14 (Pro Toto Watch icons on). Text only, no image. The macro does not walk this map yet;
this page is the base for its fixed paths (AGENTS.md 6.9a). Same method as
[toto-theater-world-secret-factory-icons.md](toto-theater-world-secret-factory-icons.md). The village hub:
[toto-theater-world-village.md](../../external/dungeons/toto-theater-world-village.md).

## Conversion

Phone x = (240 + 1.5 px) / 2400 and phone y = 1.5 (py + 6) / 1080, where px/py are pixels of the
1280x720 screenshot. This is the conversion checked on the Secret Factory's 4 statues. Icon
positions were read by eye: +-0.01. Not yet checked on the phone for this map: the first
mapping run should walk to one corner statue and one chest and confirm.

## Layout of the streets

The grid has 9 street rows and runs from x 0.296 to 0.704 (the Secret Factory has 12 rows and
runs from x 0.341 to 0.659). The Magical Forest is therefore wider and shorter.

Street rows (phone y): 0.164, 0.247, 0.335, 0.421, 0.506, 0.592, 0.679, 0.765, 0.851.

Vertical connectors between two rows (phone x), measured from the picture:

| Between rows | Connectors at x |
|---|---|
| 1 - 2 | 0.382, 0.453, 0.556, 0.607, 0.679 |
| 2 - 3 | 0.331, 0.412, 0.525, 0.638 |
| 3 - 4 | 0.382, 0.484, 0.576, 0.679 |
| 4 - 5 | 0.321, 0.433, 0.525, 0.638 |
| 5 - 6 | 0.361, 0.464, 0.556, 0.607 |
| 6 - 7 | 0.310, 0.403, 0.504, 0.658 |
| 7 - 8 | 0.464, 0.587, 0.679 |
| 8 - 9 | 0.321, 0.382, 0.433, 0.546, 0.638 |

Some row 1 to 9 streets are broken into pieces by short gaps (for example row 1 between x about
0.43 and 0.45 and again near 0.58): walk the connectors above, not straight along a row, and
confirm every gap on the phone. Icons hide parts of the streets in the picture, so a gap that
is only an icon may not be a real break.

## Icons (phone coordinates)

### corner statue (gear) (4)
(0.320,0.147), (0.699,0.147), (0.300,0.828), (0.689,0.832)

The party marker sits next to the bottom-left statue in the picture: the run was at that corner
(0.300,0.851).

### chest (sack) (8)
(0.597,0.143), (0.300,0.314), (0.443,0.312), (0.546,0.401), (0.433,0.571), (0.372,0.657), (0.546,0.657), (0.402,0.831)

### possible Mimic (triangle !) (10)
(0.423,0.143), (0.637,0.163), (0.351,0.247), (0.556,0.335), (0.617,0.312), (0.382,0.592), (0.484,0.592), (0.699,0.657), (0.657,0.765), (0.607,0.831)

### field enemy (star !) (9)
(0.433,0.250), (0.586,0.251), (0.362,0.421), (0.504,0.421), (0.658,0.421), (0.331,0.592), (0.627,0.592), (0.443,0.679), (0.566,0.765)

### medal hand (3)
(0.311,0.228), (0.586,0.489), (0.699,0.746)

### lone ! (10)
(0.504,0.163), (0.525,0.143), (0.638,0.289), (0.402,0.421), (0.300,0.487), (0.688,0.489), (0.586,0.592), (0.351,0.721), (0.463,0.829), (0.484,0.850)

### Horror (cyan star) (3)
(0.403,0.338), (0.659,0.679), (0.361,0.765)

The user said on 2026-12-14 that the cyan stars are Horrors.

### Left out of the lists
- The big "!" at the top centre is the background statue showing through the semi-transparent
  map; it is not part of the map (user, 2026-12-14).
- The two double arrows, at (0.501,0.476) and (0.515,0.818), are entrances to another area; the
  project does not use them (user, 2026-12-14).

## Reading notes

- The counts match the Secret Factory icon map exactly: 8 chests, 10 triangles, 9 stars, 3 hands,
  4 statues. So the two maps share the rules. A Mimic can be any of the 10 triangles and
  Mimics change position between runs (user, 2026-12-14; the same holds in the Secret Factory),
  so no triangle is a fixed Mimic spot.
- The 3 hands are the 3 active medal spots of this run; the wiki says 6 medal spots exist and
  3 are active per run, so a stored medal tour must cope with any of the 6.
- Chest and enemy spots on the Factory repeated across runs (user, 2026-12-14); assume the
  same here until a second screenshot shows otherwise.

## Base plan for fixed paths (not built)

1. Start corner is random (one of the 4 statues); the three other corner statues must be
   touched once before they can be used (wiki). Plan one tour per start corner.
2. For every start corner, plan one order that visits all 3 hands, all 8 chests and every
   Mimic and field enemy needed by the mission, using the connectors above.
3. Missions decide what to visit: medals (hands), open chests (sacks), Horrors (cyan stars),
   Mimics (any triangle), hologram (lone "!"). Store one fixed path per mission kind, as for
   the Factory.
4. Discovery is only a reported fallback.
5. Before any macro code: map the Forest on the phone with the user's recording and check the
   conversion on one statue and one chest.

## Open questions

What is left open is named in the sections above and in the [mapping notes](toto-theater-world.md).
