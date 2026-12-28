"""Sound of the cat scratchbook demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(22)
s.music(0, 18.4, beat=0.28)
for t in (0.9, 2.0, 4.5, 6.6, 10.6, 13.1, 16.8):
    s.tap(t)
for a, b in ((8.0, 10.2), (14.4, 16.4)):
    s.steps(a, b)
for t in (2.6, 4.8, 7.6, 11.6, 14.0):
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.14)
for t in (3.2, 10.25, 16.45):  # meow: two sliding notes
    for k in range(2):
        s.harp(t + k * 0.18, 93 - k * 5, 0.09, 0.4)
for t in (10.95, 17.15):
    s.chime(t, (74, 79, 83), 0.1)
s.chime(18.5, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(18.5, n, 3.0)
s.save(sys.argv[1])
