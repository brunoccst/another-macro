"""Sound of the manor and painting demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(32)
s.music(0, 15.9, beat=0.3)
s.music(16.0, 23.6, beat=0.34)
s.music(23.6, 26.6, beat=0.18)
for t in (0.9, 5.2, 7.85, 10.85, 16.0, 17.9, 22.5):
    s.tap(t)
for a, b in ((1.4, 3.0), (6.0, 7.5), (9.0, 10.4), (12.0, 13.3), (16.2, 17.4), (18.4, 22.0)):
    s.steps(a, b)
for t in (8.2, 11.2, 13.8, 14.2, 14.6, 22.8):
    s.chime(t, (79, 83, 88), 0.07, 0.17)
for t in (19.3, 20.0, 20.9):
    s.chime(t, (95, 100), 0.05, 0.12)
for t in (6.0, 12.0, 16.2, 18.4):
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.13)
s.noise(23.45, 0.6, 150, 2500, 6, 0.3)  # the boss
for i in range(4):
    s.noise(24.05 + i * 0.25, 0.18, 300, 4000, 22, 0.35)
s.noise(25.3, 0.7, 120, 1800, 5, 0.3)
s.chime(26.7, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(26.7, n, 4.0)
s.save(sys.argv[1])
