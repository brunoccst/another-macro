// The dungeon run demo: frame(t) draws the picture at t seconds. Every character, place and enemy is made up.
// Filmed by macro-forge's tools/demo/film.js (../shared/art.js has what the demos share), sound.py makes its sound.
window.DEMO = { seconds: 14.8, stills: [3.6, 5.4, 9.12, 13.6] };

const Y = 492,
  walks = [
    [1.7, 4.1, 250],
    [6.3, 7.3, 110],
    [11.3, 12.7, 150],
  ];
function cam(t) {
  let s = 0;
  walks.forEach(([a, b, d]) => (s += d * 2 * ((k) => k)(seg(t, a, b))));
  return s;
}
function moving(t) {
  return walks.some(([a, b]) => t > a && t < b) ? 1 : 0;
}
function field(t) {
  const k = cam(t),
    mv = moving(t),
    px = 590;
  world(k, t);
  const chx = 1245 - k;
  const o = ez(seg(t, 4.75, 5.1));
  chest(chx, Y - 12, o);
  if (o == 0 && t > 2.6) bang(chx, Y - 100, t);
  for (let i = 3; i >= 0; i--) fighter(px - i * 64, Y + (i % 2 ? 7 : -3), P[i], t * 9.5 + i * 1.1, mv, 1.06);
  c.drawImage(front, -k * 1.3, 0);
  snow(t, k);
  c.drawImage(vig, 0, 0);
  // area title
  if (t < 3.2) {
    const a = Math.min(seg(t, 0.1, 0.6), 1 - seg(t, 2.6, 3.2));
    c.globalAlpha = a;
    inked("Frostveil Hollow", 34, 52, `34px ${SF}`, "#f6f3e8");
    c.fillStyle = lg(c, 0, 0, 430, 0, [0, "#fff"], [0.8, "#fff"], [1, "rgba(255,255,255,0)"]);
    c.fillRect(0, 64, 430 * ez(seg(t, 0.2, 0.9)), 2.5);
    c.globalAlpha = 1;
  }
  gameBtn(150, 472, 84, "Menu", "m");
  gameBtn(246, 494, 62, "Map", "q");
  tap(chx, Y - 100, seg(t, 4.35, 4.75));
  if (t > 5 && t < 6.5) {
    const a = Math.min(seg(t, 5, 5.2), 1 - seg(t, 6.3, 6.5));
    c.globalAlpha = a;
    plate(W / 2 - 210, 150, 420, 74);
    inked("Obtained", W / 2, 178, `17px ${SF}`, "#d9cda3", "center");
    inked("Frost Ore ×2", W / 2, 209, `25px ${SF}`, "#fff", "center");
    c.globalAlpha = 1;
    const r = rng(8);
    c.globalCompositeOperation = "lighter";
    for (let i = 0; i < 22; i++) {
      const q = seg(t, 4.85, 6);
      c.fillStyle = `rgba(255,228,140,${1 - q})`;
      c.beginPath();
      c.arc(chx + (r() - 0.5) * 170 * q, Y - 50 - r() * 150 * q, 1 + r() * 4, 0, 7);
      c.fill();
    }
    c.globalCompositeOperation = "source-over";
  }
}
function battle(t) {
  world(660, t);
  snow(t, 0);
  c.fillStyle = "rgba(4,8,26,.28)";
  c.fillRect(0, 0, W, H);
  const e = ez(seg(t, 7.55, 8)),
    die = seg(t, 10.25, 10.9);
  const s1 = t > 8.75 && t < 9.45,
    s2 = t > 9.55 && t < 10.2;
  const h1 = t > 9.05 && t < 9.3 ? 1 : 0,
    h2 = t > 9.8 && t < 10.1 ? 1 : 0;
  golem(900 + (1 - e) * 300, 470, 1.28, h1 || h2, die, t);
  for (let i = 3; i >= 0; i--) {
    let x = 360 - i * 72 - (1 - e) * 300,
      y = 430 + (i % 2) * 46,
      a = 0;
    if (i == 0 && s1) {
      const q = seg(t, 8.75, 9.45);
      x += 300 * Math.sin(Math.PI * q);
      a = ez((q - 0.25) * 3);
    }
    if (i == 2 && s2) {
      const q = seg(t, 9.55, 10.2);
      x += 380 * Math.sin(Math.PI * q);
      a = ez((q - 0.25) * 3);
    }
    fighter(x, y, P[i], t * 3 + i, 0, 1.12, a);
  }
  c.drawImage(vig, 0, 0);
  const slash = (q, f) => {
    if (q <= 0 || q >= 1) return;
    c.save();
    c.translate(880, 310);
    c.scale(f, 1);
    c.globalCompositeOperation = "lighter";
    for (let i = 0; i < 3; i++) {
      c.strokeStyle = `rgba(${i ? 120 : 255},${i ? 205 : 255},255,${(1 - q) * 0.9})`;
      c.lineWidth = [9, 24, 44][i] * (1 - q * 0.6);
      c.beginPath();
      c.arc(-60, -10, 190, -1.15, -1.15 + 2.2 * ez(q * 2.2));
      c.stroke();
    }
    c.restore();
  };
  slash(seg(t, 9, 9.4), 1);
  slash(seg(t, 9.75, 10.15), -1);
  const dmg = (q, n, x) => {
    if (q <= 0 || q >= 1) return;
    c.globalAlpha = 1 - seg(q, 0.7, 1);
    inked(n, x, 250 - 55 * Math.sin(Math.min(q * 2, 1) * 1.57), `bold italic 54px ${SF}`, "#fff3d0", "center");
    c.globalAlpha = 1;
  };
  dmg(seg(t, 9.08, 9.9), "12,480", 860);
  dmg(seg(t, 9.84, 10.7), "18,935", 950);
  // enemy bar
  const hp = 1 - 0.42 * ez(seg(t, 9.08, 9.4)) - 0.58 * ez(seg(t, 9.84, 10.2));
  if (die < 1) {
    c.globalAlpha = e * (1 - die);
    inked("Rime Golem", 430, 58, `20px ${SF}`);
    c.fillStyle = "rgba(6,8,20,.85)";
    c.fillRect(428, 68, 284, 12);
    c.fillStyle = lg(c, 430, 0, 710, 0, [0, "#ffce5c"], [1, "#e5533c"]);
    c.fillRect(430, 70, 280 * hp, 8);
    c.globalAlpha = 1;
  }
  // skill cards
  c.globalAlpha = e * (1 - seg(t, 10.2, 10.5));
  const N = ["Attack", "Moonrift", "Icebreaker", "Guard Song"],
    C = ["#7d8597", "#4a69c9", "#3aa0bd", "#b0752f"];
  for (let i = 0; i < 4; i++) {
    const x = 214 + i * 192,
      on = i == 1 && t > 8.3;
    plate(x, 500, 180, 54, 5, 0.9);
    if (on) {
      c.strokeStyle = "#ffe28a";
      c.lineWidth = 3.5;
      c.strokeRect(x - 2, 498, 184, 58);
    }
    c.fillStyle = C[i];
    c.save();
    c.translate(x + 28, 527);
    c.rotate(0.785);
    c.fillRect(-12, -12, 24, 24);
    c.strokeStyle = "#e9e2c8";
    c.lineWidth = 1.5;
    c.strokeRect(-12, -12, 24, 24);
    c.restore();
    inked(N[i], x + 52, 524, `16px ${SF}`);
    inked(i ? "MP " + [0, 28, 34, 20][i] : "", x + 52, 543, `12px ${SN}`, "#9fd4ff");
  }
  c.globalAlpha = 1;
  tap(214 + 192 + 90, 527, seg(t, 8.2, 8.6));
}
function logl(t) {
  const L = [
    [0, ""],
    [1.2, "Map 1: chest 1/1"],
    [6.3, "Map 1: walking to the exit"],
    [7.6, "Battle: skills 2 1 1 1"],
    [11.3, "Map 1: walking to the exit"],
  ];
  let s = "";
  L.forEach(([a, b]) => {
    if (t >= a) s = b;
  });
  return t > 12.75 ? "" : s;
}
function app(t) {
  const run = t > 1.15 && t < 12.75;
  controls(t, {
    state: run ? "running" : null,
    open: 1 - ez(seg(t, 1.25, 1.6)) + ez(seg(t, 12.75, 13.1)),
    macro: "frostveil-hollow",
    playing: run,
  });
  tap(CX, buttonY(0), seg(t, 0.85, 1.25));
  logLine(logl(t));
  outcome(seg(t, 12.75, 13.1), "Another Macro", "Frostveil hollow finished (1m 12s)", [
    "Result: Frostveil Hollow: 1 run(s) in 1m",
    "• Frostveil Hollow · green key · chests 1/1 · battles 1",
    "Got: Frost Ore ×2",
    "Time went to: walking 41s; battle 19s; chests 6s",
  ]);
}
window.frame = (t) => {
  if (t < 7.45 || t >= 11.05) field(t);
  else battle(t);
  const fl = t < 9 ? 1 - Math.abs(t - 7.45) / 0.22 : 1 - Math.abs(t - 11.05) / 0.25;
  if (fl > 0) {
    c.fillStyle = t < 9 ? `rgba(240,250,255,${fl})` : `rgba(2,4,12,${fl})`;
    c.fillRect(0, 0, W, H);
  }
  app(t);
};
