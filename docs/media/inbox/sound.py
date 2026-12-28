"""Sound of the inbox demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(19)
s.music(0, 14.4, beat=0.28)
for t in (0.9, 2.0, 4.0, 5.05, 6.8, 7.85, 9.6, 10.65, 12.8):
    s.tap(t)
for t in (4.3, 7.1, 9.9):
    s.chime(t, (79, 83, 88), 0.07, 0.16)
s.noise(2.25, 0.3, 700, 5000, 12, 0.14)
s.chime(14.5, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(14.5, n, 3.0)
s.save(sys.argv[1])
