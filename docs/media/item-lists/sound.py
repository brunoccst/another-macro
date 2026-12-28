"""Sound of the item lists demo: python sound.py out.wav (macro-forge's tools/demo on PYTHONPATH)."""

import sys

from demo_sound import Track

s = Track(26)
s.music(0, 14.2, beat=0.28)
s.music(18.2, 26, beat=0.36)
for t in (0.9, 2.0, 4.1, 9.85, 10.85, 19.2):
    s.tap(t)
for a, b in ((5.3, 9.0), (12.1, 13.4)):
    t = a
    while t < b:
        s.noise(t, 0.04, 2000, 7000, 80, 0.12)  # the list scrolls
        t += 0.22
for i in range(6):
    s.tap(20.75 + i * 0.2)
for t in (2.4, 4.6, 9.6, 11.4, 18.2):
    s.noise(t - 0.15, 0.3, 700, 5000, 12, 0.13)
s.chime(14.3, (74, 78, 81, 86), 0.13, 0.22)
for n in (55, 62, 67, 71):
    s.pad(14.3, n, 3.0)
s.chime(22.2, (81, 86), 0.1, 0.16)
s.save(sys.argv[1])
