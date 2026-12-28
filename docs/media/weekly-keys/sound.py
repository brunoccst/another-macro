"""Sound of the weekly keys demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(24)
s.music(0, 20.2, beat=0.28)
for t in (0.9, 6.8, 8.1, 9.2, 10.1, 11.9, 14.1, 16.1, 17.9):
    s.tap(t)
for a, b in ((1.4, 3.4), (4.8, 6.4)):
    s.steps(a, b)
s.noise(3.5, 0.35, 400, 4000, 9, 0.22)  # the flick
for t in (4.55, 7.3):
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.14)
for t in (10.9, 16.9):  # the box reads right
    s.chime(t, (81, 88), 0.09, 0.12)
for t in (12.35, 18.35):
    s.chime(t, (76, 81, 88), 0.08, 0.18)
s.chime(20.3, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(20.3, n, 3.2)
s.save(sys.argv[1])
