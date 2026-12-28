"""Sound of the daily routine demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(19)
s.music(0, 15.6, beat=0.28)
for t in (0.9, 1.9, 3.0, 4.85, 7.1, 9.3, 11.75, 12.6, 13.1, 13.6):
    s.tap(t)
for a, b in ((3.7, 4.9), (10.45, 11.45)):
    s.steps(a, b)
for t in (1.3, 3.6, 6.6, 8.8, 10.4, 12.4, 14.4):  # one step of the routine to the next
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.14)
s.noise(5.0, 0.25, 200, 900, 16, 0.35)  # the chest
s.chime(5.15, (74, 78, 81, 86), 0.07)
for t in (7.4, 7.9, 8.3):
    s.chime(t, (79, 86), 0.08, 0.13)
s.chime(9.7, (76, 81, 88), 0.08, 0.16)
for k in range(2):  # the cat
    s.harp(11.55 + k * 0.18, 93 - k * 5, 0.09, 0.4)
s.chime(12.0, (74, 79, 83), 0.1)
s.chime(15.65, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(15.65, n, 3.2)
s.save(sys.argv[1])
