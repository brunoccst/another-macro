# Toto Theater World, Secret Factory: icons on the game's area map (learned)

Source: a screenshot of the game's area map the user shared on 2026-12-14 (Pro Toto Watch icons on). Text only, no image.

Conversion: phone x = (240 + 1.5 px) / 2400, row = nearest street row of py = 1.5 (y+6)/1080 (checked on the 4 statues: x .341/.569/.415/.659 match the stored ones). Icon pixel positions read by eye from a 1280x720 screenshot: +-0.01.

### chest (sack) (8)
(0.348,0.143), (0.496,0.208), (0.455,0.337), (0.438,0.401), (0.422,0.53), (0.348,0.659), (0.504,0.659), (0.634,0.853)

### mimic (triangle !) (10)
(0.406,0.208), (0.479,0.272), (0.594,0.337), (0.537,0.401), (0.586,0.466), (0.544,0.595), (0.447,0.595), (0.618,0.659), (0.561,0.724), (0.569,0.789)

### field enemy (star !) (9)
(0.455,0.208), (0.389,0.272), (0.504,0.337), (0.627,0.466), (0.455,0.53), (0.381,0.595), (0.578,0.595), (0.496,0.724), (0.618,0.789)

### medal hand (3)
(0.341,0.337), (0.429,0.659), (0.518,0.789)

### statue (gear) (4)
(0.341,0.272), (0.569,0.272), (0.414,0.724), (0.659,0.724)

### lone ! (11)
(0.438,0.143), (0.553,0.272), (0.364,0.466), (0.659,0.466), (0.341,0.53), (0.504,0.466), (0.504,0.595), (0.609,0.595), (0.43,0.724), (0.561,0.853), (0.504,0.401)
### Reading notes
- The lone "!" list matches the project's stored `lone_icons`, so the conversion holds.
- The 3 medal hands differ from the stored medal tour (spots A (0.660,0.403) and B (0.464,0.467) are not hands here; (0.341,0.337) and (0.429,0.659) are). The wiki says 6 medal spots, 3 active per run, so the tour must cope with any of them.
- 8 chest sacks fit the wiki's 12 chest spots minus 4 Mimics; 10 triangle icons do not fit 4 Mimics: open question for the user.
