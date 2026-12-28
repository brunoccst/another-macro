"""Sound of the battles demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(24)
s.music(0, 8.4, beat=0.28)
s.music(8.4, 20.6, beat=0.2)
for t in (0.9, 3.4, 4.2, 6.15, 9.7, 10.45, 16.3, 17.05):
    s.tap(t)
for a, b in ((6.3, 8.3), (13.7, 14.9)):
    s.steps(a, b)
for t in (1.3, 5.6, 13.6):
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.14)
for a in (8.4, 15.0):
    s.noise(a - 0.15, 0.6, 150, 2500, 6, 0.3)  # the battle starts
    for i in range(4):
        s.noise(a + 2.65 + i * 0.25, 0.18, 300, 4000, 22, 0.35)
    s.noise(a + 3.85, 0.7, 120, 1800, 5, 0.3)
    s.chime(a + 4.3, (74, 79, 83, 86), 0.09, 0.18)
s.chime(16.85, (86, 90, 93, 98), 0.05, 0.14)  # Another Force
s.chime(20.7, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(20.7, n, 3.2)
s.save(sys.argv[1])
