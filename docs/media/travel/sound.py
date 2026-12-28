"""Sound of the travel demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(17)
s.music(0, 13.6)
for t in (0.9, 2.65, 3.9, 4.75, 8.3, 9.95, 11.8):
    s.tap(t)
for t in (1.3, 9.0):  # a map opens
    s.noise(t - 0.1, 0.35, 900, 7000, 10, 0.16)
s.noise(5.0, 0.7, 300, 3000, 4, 0.22)  # the trip
s.chime(5.15, (69, 76, 81, 88), 0.09, 0.14)
s.steps(5.85, 7.55)
s.chime(8.55, (62, 69, 74, 81), 0.1, 0.16)  # the door
s.chime(12.15, (74, 79, 83), 0.1)
s.chime(13.75, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(13.75, n, 3.1)
s.save(sys.argv[1])
