"""Sound of the part runs demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(24)
s.music(0, 19.2, beat=0.28)
for t in (1.9, 2.6, 3.3, 3.9, 4.45):
    s.tap(t)
for a, b in ((5.2, 6.8), (8.1, 9.7), (11.0, 12.6), (12.8, 14.4), (15.7, 17.3)):
    s.steps(a, b)
for t in (6.8, 9.7, 14.4, 17.3):
    s.chime(t, (86, 91), 0.07, 0.16)
s.noise(5.05, 0.3, 700, 5000, 12, 0.14)
s.chime(19.3, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(19.3, n, 3.2)
s.save(sys.argv[1])
