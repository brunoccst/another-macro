"""Sound of the ads demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(23)
s.music(0, 2.9, beat=0.28)
s.music(7.4, 9.6, beat=0.28)
s.music(10.0, 15.6, beat=0.28)
s.music(17.6, 19.8, beat=0.28)
for a, b in ((2.9, 6.4), (9.65, 9.9), (15.6, 17.1)):  # the made-up advert's own jingle
    t, i = a, 0
    while t < b - 0.1:
        s.harp(t, (84, 88, 91, 88, 86, 89, 93, 89)[i % 8], 0.11, 0.35)
        t, i = t + 0.17, i + 1
for t in (0.9, 2.5, 8.35, 9.45, 15.4, 18.0):
    s.tap(t)
for t in (6.6, 17.1):  # Back
    s.noise(t, 0.25, 600, 3000, 14, 0.2)
s.chime(7.5, (76, 81, 88), 0.08, 0.16)
for t in (9.9, 10.9, 11.7, 12.4, 13.1):
    s.noise(t, 0.2, 200, 900, 18, 0.25)
    s.chime(t + 0.08, (79, 86), 0.07, 0.14)
s.chime(17.65, (76, 81, 88), 0.08, 0.16)
s.chime(19.9, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(19.9, n, 3.0)
s.save(sys.argv[1])
