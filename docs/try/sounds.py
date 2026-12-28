"""The page's sounds: the dungeon run demo's own instruments and tune (docs/media/dungeon-run/sound.py), cut into
clips. Needs numpy, scipy and ffmpeg: `python docs/try/sounds.py` writes sound/*.mp3;
`python docs/try/sounds.py mix heard.json out.wav` puts the sounds the page reported on one track, for the film."""

import json
import os
import subprocess
import sys
import tempfile
from pathlib import Path

import numpy as np
from scipy.io import wavfile

HERE = Path(__file__).parent
src = (HERE.parent / "media" / "dungeon-run" / "sound.py").read_text()
exec(src[: src.index("fieldm(0, 7.4)")], globals())  # the instruments and the field tune
exec("def tapS" + src.split("def tapS")[1].split("\n\n\n")[0], globals())
exec("def sw" + src.split("def sw")[1].split("\n\n\n")[0], globals())
PAD = 0.3
LOOPS = {"field": 32 * 0.27, "battle": 32 * 0.145}  # seconds, as frostveil.js says


def clip(name, make, seconds, loop=False):
    global m, N, T
    T = seconds + (3 if loop else 0.6)
    N = int(R * T)
    m = np.zeros((N, 2))
    make()
    for dl, g in ((0.19, 0.22), (0.33, 0.13), (0.47, 0.08)):
        k = int(dl * R)
        m[k:] += m[:-k][:, ::-1] * g
    if loop:  # what rings on past the end goes over the start; a little of both ends is kept for the seam
        n = int(R * seconds)
        x = m[:n].copy()
        x[: N - n] += m[n:]
        p = int(PAD * R)
        m = np.concatenate([x[-p:], x, x[:p]])
    else:
        m *= np.minimum(1, (N - np.arange(N)) / R / 0.2)[:, None]
    m = np.tanh(m * 1.3) * 0.8
    with tempfile.TemporaryDirectory() as d:
        w = os.path.join(d, "a.wav")
        wavfile.write(w, R, (m * 32767).astype("int16"))
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", w, "-b:a", "96k", HERE / "sound" / f"{name}.mp3"], check=True)


def battle():
    for i in range(32):
        t = i * 0.145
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


def chest():
    add(0, noise(0.25, 200, 900, 16), 0.35)
    for k, n in enumerate((74, 78, 81, 86, 90, 93)):
        add(0.2 + k * 0.07, harp(n, 1.4), 0.15, k * 0.15 - 0.4)


def spark():
    for k, n in enumerate((86, 90, 93, 98)):
        add(k * 0.06, harp(n, 1), 0.12, k * 0.2 - 0.3)


def hit():
    sw(0, 0.24, 0, 0.75)
    add(0.08, noise(0.35, 120, 1600, 13), 0.55)
    d = tt(0.3)
    add(0.08, np.sin(2 * np.pi * 70 * d) * np.exp(-d * 13), 0.5)
    add(0.05, sum(np.sin(2 * np.pi * q * tt(0.7)) for q in (2310, 3170, 4405)) * np.exp(-tt(0.7) * 8), 0.05)


def guard():
    for k, n in enumerate((62, 69, 74, 81)):
        add(k * 0.05, harp(n, 1.2), 0.14)
    add(0, pad(62, 1.2), 0.06)


def won():
    add(0, noise(0.8, 1500, 9000, 5), 0.22)
    for k in range(9):
        add(0.02 + k * 0.05, harp(98 - k * 2 + rs.randint(3), 0.5), 0.05, rs.uniform(-0.7, 0.7))
    for k, n in enumerate((69, 74, 78, 81)):
        add(0.3 + k * 0.1, harp(n, 0.9), 0.13)


def done():
    for n, t in ((74, 0), (81, 0.15), (86, 0.3)):
        add(t, harp(n, 1.7), 0.2)
    for n in (50, 57, 62, 66):
        add(0, pad(n, 1.9), 0.05)


def make():
    # the field tune writes into the clip through add(), 32 notes of 0.27 s
    clip("field", lambda: fieldm(0, 32 * 0.27 + 0.1), 32 * 0.27, True)
    clip("battle", battle, 32 * 0.145, True)
    clip("step", lambda: add(0, noise(0.09, 250, 1500, 55), 0.16), 0.1)
    clip("tap", lambda: tapS(0), 0.2)
    clip("swoosh", lambda: sw(0, 0.5, 1, 0.5), 0.5)
    clip("chest", chest, 1.6)
    clip("spark", spark, 1)
    clip("hit", hit, 0.7)
    clip("guard", guard, 1.2)
    clip("won", won, 1.2)
    clip("done", done, 1.9)


def mix(heard, out):
    """Puts what the page reported on one track, for the film."""

    def load(name):
        raw = subprocess.run(
            ["ffmpeg", "-v", "error", "-i", HERE / "sound" / f"{name}.mp3", "-f", "s16le", "-ac", "2", "-ar", str(R), "-"],
            check=True, capture_output=True,
        ).stdout
        return np.frombuffer(raw, "int16").reshape(-1, 2) / 32767

    m = np.zeros((int(R * heard[-1][0]), 2))
    tunes = [e for e in heard if e[1] in ("tune", "end")]
    for (start, _, name), after in zip(tunes, tunes[1:]):
        if name:
            x = load(name)[int(PAD * R) : int((PAD + LOOPS[name]) * R)]
            a, b = int(start * R), int(after[0] * R)
            piece = np.resize(x, (b - a, 2))
            ramp = np.minimum(1, np.minimum(np.arange(b - a), np.arange(b - a)[::-1]) / (0.25 * R))
            m[a:b] += piece * ramp[:, None]
    for at, name, *_ in heard:
        if name not in ("tune", "end"):
            a = int(at * R)
            x = load(name)[: len(m) - a]
            m[a : a + len(x)] += x
    wavfile.write(out, R, (np.clip(m, -1, 1) * 32767).astype("int16"))


if __name__ == "__main__":
    if sys.argv[1:2] == ["mix"]:
        mix(json.loads(Path(sys.argv[2]).read_text()), sys.argv[3])
    else:
        (HERE / "sound").mkdir(exist_ok=True)
        make()
