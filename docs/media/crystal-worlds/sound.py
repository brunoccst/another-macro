"""Sound of the side dimension demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(27)
s.music(0, 20, beat=0.26)
s.tap(0.9)
for a in (1.4, 7.4, 13.4):
    s.noise(a - 0.2, 0.7, 500, 7000, 6, 0.18)  # a new world
    s.chime(a, (83, 90, 95), 0.08, 0.13)
    s.steps(a, a + 1.5)
    s.steps(a + 2.6, a + 3.5)
    s.tap(a + 1.75)
    s.chime(a + 2.2, (79, 83, 88), 0.07, 0.18)
    if a < 13:
        s.steps(a + 4.6, a + 5.8)
        s.tap(a + 3.7)
        s.chime(a + 4.0, (91, 95), 0.08, 0.17)
s.chime(20.1, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(20.1, n, 4.0)
s.save(sys.argv[1])
