"""Sound of the medal mission demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(28)
s.music(0, 22, beat=0.25)
for t in (0.9, 3.0, 4.6, 6.5, 9.2, 12.9, 14.8, 16.7):
    s.tap(t)
s.chime(4.8, (84, 88, 91), 0.07, 0.17)  # the pass
for a, b in ((1.4, 2.7), (11.6, 12.7), (13.5, 14.6), (15.4, 16.5), (17.3, 21.5)):
    s.steps(a, b)
for t in (13.0, 14.9, 16.8):
    s.chime(t, (83, 90), 0.07, 0.19)
for k, t in enumerate((18.3, 19.1, 19.9, 20.7)):
    s.chime(t, (76 + k * 3,), 0.05, 0.16)
for t in (7.0, 9.9, 11.6, 17.3):
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.13)
s.chime(22.1, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(22.1, n, 4.0)
s.save(sys.argv[1])
