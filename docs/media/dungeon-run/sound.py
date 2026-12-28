"""Makes the dungeon run demo's music and sounds (all its own): python sound.py out.wav. Needs numpy, scipy."""

import sys

import numpy as np
from scipy.io import wavfile
from scipy.signal import butter, sosfilt

R = 44100
T = 14.8
N = int(R * T)
m = np.zeros((N, 2))
rs = np.random.RandomState(4)


def add(t, x, g=1, p=0):
    i = int(t * R)
    x = x[: max(0, N - i)]
    m[i : i + len(x), 0] += x * g * np.cos((p + 1) * np.pi / 4)
    m[i : i + len(x), 1] += x * g * np.sin((p + 1) * np.pi / 4)


f = lambda n: 440 * 2 ** ((n - 69) / 12)


def tt(d):
    return np.arange(int(R * d)) / R


def harp(n, d=1.6):
    t = tt(d)
    return sum(
        np.sin(2 * np.pi * f(n) * k * t) * np.exp(-t * (2.2 + k * 1.6)) / k**1.4 for k in range(1, 7)
    ) * np.minimum(1, t / 0.004)


def pad(n, d):
    t = tt(d)
    e = np.minimum(1, t / 0.5) * np.minimum(1, (d - t) / 0.5)
    return (
        sum(np.sin(2 * np.pi * f(n) * k * (1 + dt) * t) / k**2 for k in (1, 2, 3) for dt in (-0.002, 0.0025))
        * e
    )


def noise(d, lo, hi, dec):
    t = tt(d)
    return sosfilt(butter(2, [lo, hi], "band", fs=R, output="sos"), rs.randn(len(t))) * np.exp(-t * dec)


# field theme (own tune): D minor
def fieldm(a, b, off=0):
    ch = [(50, 57, 62, 65, 69), (46, 53, 58, 62, 65), (41, 53, 57, 60, 65), (48, 55, 60, 64, 67)]
    t = a
    i = off
    mel = [74, 77, 76, 72, 74, 69, 72, 70]
    while t < b - 0.2:
        c = ch[(i // 8) % 4]
        if i % 8 == 0:
            for n in c[:3]:
                add(t, pad(n, min(2.5, b - t + 0.4)), 0.045)
        add(t, harp(c[[0, 2, 3, 4, 3, 2, 4, 3][i % 8]]), 0.10, [-0.4, 0.4][i % 2])
        if i % 4 == 0:
            add(t, harp(mel[(i // 4) % 8], 2), 0.13)
        t += 0.27
        i += 1


fieldm(0, 7.4)
fieldm(11.1, 12.7, 8)
# battle: fast ostinato, drums
t = 7.6
i = 0
while t < 10.3:
    r = [45, 45, 41, 43][(i // 8) % 4]
    d = tt(0.16)
    add(t, np.sign(np.sin(2 * np.pi * f(r) * d)) * np.exp(-d * 14), 0.06)
    add(t, harp([69, 72, 76, 72, 71, 72, 77, 76][i % 8], 0.5), 0.12, 0.3)
    if i % 4 == 0:
        d = tt(0.3)
        add(t, np.sin(2 * np.pi * (48 * d + 9 * (1 - np.exp(-d * 30)))) * np.exp(-d * 11), 0.42)
    if i % 4 == 2:
        add(t, noise(0.2, 900, 6000, 22), 0.16)
    if i % 8 == 0:
        for n in (r + 12, r + 19, r + 24):
            add(t, pad(n, 1.2), 0.05)
    t += 0.145
    i += 1


def tapS(t):
    d = tt(0.12)
    add(
        t,
        np.sin(2 * np.pi * 1500 * d) * np.exp(-d * 50) + 0.5 * np.sin(2 * np.pi * 2250 * d) * np.exp(-d * 60),
        0.22,
    )


for x in (0.85, 4.35, 8.2):
    tapS(x)
for a, b in ((1.7, 4.1), (6.3, 7.3), (11.3, 12.6)):
    x = a
    while x < b:
        add(x, noise(0.09, 250, 1500, 55), 0.16, rs.uniform(-0.2, 0.2))
        x += 0.33
add(4.75, noise(0.25, 200, 900, 16), 0.35)
for k, n in enumerate((74, 78, 81, 86, 90, 93)):
    add(4.95 + k * 0.07, harp(n, 1.4), 0.15, k * 0.15 - 0.4)


def sw(t, d, up, g):
    q = tt(d)
    e = np.sin(np.pi * q / d) ** 2
    w = rs.randn(len(q))
    a = sosfilt(butter(2, [500, 2500], "band", fs=R, output="sos"), w)
    b = sosfilt(butter(2, [2500, 9000], "band", fs=R, output="sos"), w)
    k = q / d if up else 1 - q / d
    add(t, (a * (1 - k) + b * k) * e, g)


sw(7.15, 0.5, 1, 0.5)
for t in (8.98, 9.74):
    sw(t, 0.24, 0, 0.75)
    add(t + 0.08, noise(0.35, 120, 1600, 13), 0.55)
    d = tt(0.3)
    add(t + 0.08, np.sin(2 * np.pi * 70 * d) * np.exp(-d * 13), 0.5)
    add(
        t + 0.05,
        sum(np.sin(2 * np.pi * q * tt(0.7)) for q in (2310, 3170, 4405)) * np.exp(-tt(0.7) * 8),
        0.05,
    )
add(10.25, noise(0.8, 1500, 9000, 5), 0.22)
for k in range(9):
    add(10.27 + k * 0.05, harp(98 - k * 2 + rs.randint(3), 0.5), 0.05, rs.uniform(-0.7, 0.7))
for k, n in enumerate((69, 74, 78, 81)):
    add(10.55 + k * 0.1, harp(n, 0.9), 0.13)
for n, t in ((74, 12.8), (81, 12.95), (86, 13.1)):
    add(t, harp(n, 1.7), 0.2)
for n in (50, 57, 62, 66):
    add(12.8, pad(n, 1.9), 0.05)
# cave echo
for dl, g in ((0.19, 0.22), (0.33, 0.13), (0.47, 0.08)):
    k = int(dl * R)
    m[k:] += m[:-k][:, ::-1] * g
m *= np.minimum(1, (T - np.arange(N) / R) / 0.5)[:, None]
m = np.tanh(m * 1.3)
m *= 0.8 / np.abs(m).max()
wavfile.write(sys.argv[1], R, (m * 32767).astype("int16"))
