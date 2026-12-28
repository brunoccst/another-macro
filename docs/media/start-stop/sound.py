"""Sound of the start and stop demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(21)
s.music(1.6, 8.2, beat=0.28)
s.music(9.8, 16, beat=0.28)
t, i = 8.2, 0
while t < 9.2:  # the made-up advert's own jingle
    s.harp(t, (84, 88, 91, 88, 86, 89, 93, 89)[i % 8], 0.11, 0.35)
    t, i = t + 0.17, i + 1
for t in (0.9, 3.95, 5.2, 5.9, 7.65, 12.35, 15.3):
    s.tap(t)
for t in (9.35, 13.45):  # Back
    s.noise(t, 0.25, 600, 3000, 14, 0.2)
for t in (1.6, 4.6, 6.4, 16.0):
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.14)
s.chime(10.0, (74, 79, 83), 0.1)
s.chime(17.3, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(17.3, n, 3.0)
s.save(sys.argv[1])
