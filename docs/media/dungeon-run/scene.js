// Draws the dungeon run demo, frame by frame, on a canvas: frame(t) returns the picture at t seconds.
// Every character, place and enemy is made up for this demo. film.js films it, sound.py makes its sound.
const W = 1280,
  H = 576,
  c = document.getElementById("c").getContext("2d");
const cl = (x, a = 0, b = 1) => Math.max(a, Math.min(b, x)),
  ez = (x) => {
    x = cl(x);
    return x * x * (3 - 2 * x);
  },
  seg = (t, a, b) => cl((t - a) / (b - a));
function rng(s) {
  return () => {
    s = (s * 16807) % 2147483647;
    return s / 2147483647;
  };
}
function lay(w, h, f) {
  const k = document.createElement("canvas");
  k.width = w;
  k.height = h;
  f(k.getContext("2d"), w, h);
  return k;
}
function lg(g, x0, y0, x1, y1, ...s) {
  const q = g.createLinearGradient(x0, y0, x1, y1);
  s.forEach(([o, k]) => q.addColorStop(o, k));
  return q;
}
function rg(g, x, y, r, ...s) {
  const q = g.createRadialGradient(x, y, 0, x, y, r);
  s.forEach(([o, k]) => q.addColorStop(o, k));
  return q;
}
function crystal(g, x, y, h, w, tilt, a) {
  g.save();
  g.translate(x, y);
  g.rotate(tilt);
  g.globalAlpha = a;
  g.fillStyle = lg(g, 0, -h, 0, 0, [0, "#e8fbff"], [0.35, "#7fd0f2"], [1, "#1d4f86"]);
  g.beginPath();
  g.moveTo(0, -h);
  g.lineTo(w * 0.5, -h * 0.72);
  g.lineTo(w * 0.42, 0);
  g.lineTo(0, 0);
  g.fill();
  g.fillStyle = lg(g, 0, -h, 0, 0, [0, "#ffffff"], [0.4, "#b6ecff"], [1, "#3b78b4"]);
  g.beginPath();
  g.moveTo(0, -h);
  g.lineTo(-w * 0.5, -h * 0.7);
  g.lineTo(-w * 0.42, 0);
  g.lineTo(0, 0);
  g.fill();
  g.strokeStyle = "rgba(255,255,255,.55)";
  g.lineWidth = 1.2;
  g.beginPath();
  g.moveTo(0, -h);
  g.lineTo(0, 0);
  g.stroke();
  g.restore();
}
const LW = 2600;
const far = lay(W + 500, H, (g, w, h) => {
  g.fillStyle = lg(g, 0, 0, 0, h, [0, "#0a1430"], [0.45, "#1f4a78"], [0.75, "#3f86ad"], [1, "#17304f"]);
  g.fillRect(0, 0, w, h);
  g.fillStyle = rg(
    g,
    820,
    270,
    430,
    [0, "rgba(205,245,255,.85)"],
    [0.4, "rgba(120,200,235,.35)"],
    [1, "rgba(120,200,235,0)"],
  );
  g.fillRect(0, 0, w, h);
  const r = rng(7);
  for (let i = 0; i < 26; i++) {
    const x = i * 72 + r() * 40,
      b = 230 + r() * 170;
    g.fillStyle = `rgba(${24 + r() * 20},${60 + r() * 30},${105 + r() * 30},.55)`;
    g.beginPath();
    g.moveTo(x - 60, 0);
    g.lineTo(x + 60, 0);
    g.lineTo(x + r() * 20 - 10, b * 0.75);
    g.fill();
    g.beginPath();
    g.moveTo(x - 50, h);
    g.lineTo(x + 60, h);
    g.lineTo(x + r() * 30, h - b * 0.6);
    g.fill();
  }
});
const mid = lay(LW, H, (g, w, h) => {
  const r = rng(31);
  for (let i = 0; i < 17; i++) {
    const x = i * 165 + r() * 60,
      t = 46 + r() * 52;
    g.fillStyle = lg(g, x - t, 0, x + t, 0, [0, "#0f2341"], [0.3, "#3d6c93"], [0.5, "#5f9cc0"], [1, "#0d1d38"]);
    g.beginPath();
    g.moveTo(x - t * 1.5, 0);
    g.bezierCurveTo(x - t * 0.5, 130, x - t * 0.5, 280, x - t * 1.25, 420);
    g.lineTo(x + t * 1.25, 420);
    g.bezierCurveTo(x + t * 0.4, 280, x + t * 0.5, 130, x + t * 1.5, 0);
    g.fill();
    g.strokeStyle = "rgba(190,232,250,.18)";
    g.lineWidth = 2;
    for (let k = 0; k < 5; k++) {
      g.beginPath();
      const y = 60 + k * 66 + r() * 20;
      g.moveTo(x - t * 0.6, y);
      g.quadraticCurveTo(x, y + 16, x + t * 0.55, y - 6);
      g.stroke();
    }
    for (let k = 0; k < 4; k++)
      crystal(g, x + 70 + r() * 70, 418 + r() * 8, 40 + r() * 110, 16 + r() * 20, (r() - 0.5) * 0.7, 0.92);
  }
  g.fillStyle = lg(g, 0, 0, 0, 110, [0, "#050b1c"], [1, "rgba(5,11,28,0)"]);
  g.fillRect(0, 0, w, 110);
  for (let i = 0; i < 80; i++) {
    const x = r() * w,
      l = 30 + r() * 100;
    g.fillStyle = lg(g, 0, 0, 0, l, [0, "#142c4e"], [1, "#8fd0ea"]);
    g.beginPath();
    g.moveTo(x - 9, 0);
    g.lineTo(x + 9, 0);
    g.lineTo(x, l);
    g.fill();
  }
});
const floor = lay(LW, 190, (g, w, h) => {
  const r = rng(5);
  g.fillStyle = lg(g, 0, 0, 0, h, [0, "#6fa9c6"], [0.12, "#3f6f93"], [0.5, "#234567"], [1, "#0b1830"]);
  g.fillRect(0, 0, w, h);
  for (let row = 0, y = 6; row < 5; row++) {
    const rh = 16 + row * 9;
    for (let x = -60 + r() * 40; x < w;) {
      const bw = 60 + row * 22 + r() * 50;
      g.fillStyle = `rgba(${120 + r() * 70},${185 + r() * 40},${215 + r() * 30},${0.1 + r() * 0.15})`;
      g.beginPath();
      g.roundRect(x, y, bw - 4, rh - 3, 6);
      g.fill();
      g.fillStyle = "rgba(230,250,255,.22)";
      g.fillRect(x + 6, y + 1, bw - 18, 1.5);
      x += bw;
    }
    y += rh;
  }
  for (let i = 0; i < 140; i++) {
    g.fillStyle = "rgba(235,250,255," + (0.25 + r() * 0.4) + ")";
    g.beginPath();
    g.ellipse(r() * w, r() * 14, 14 + r() * 40, 3 + r() * 4, 0, 0, 7);
    g.fill();
  }
});
const front = lay((LW * 1.3) | 0, H, (g, w, h) => {
  const r = rng(99);
  g.filter = "blur(3px)";
  for (let i = 0; i < 9; i++) {
    const x = 300 + i * 390 + r() * 120;
    for (let k = 0; k < 5; k++) crystal(g, x + (k - 2) * 32, h + 30, 90 + r() * 80, 34, (k - 2) * 0.17, 0.96);
  }
  g.filter = "none";
  g.globalCompositeOperation = "source-atop";
  g.fillStyle = "rgba(6,16,38,.72)";
  g.fillRect(0, 0, w, h);
});
const img = {};
["bubble", "play", "stop", "restart", "home", "pause"].forEach((n) => {
  img[n] = new Image();
  img[n].src = "../../../android/app/src/main/res/drawable-nodpi/overlay_" + n + ".webp";
});
// original party, tall anime proportions
const P = [
  { hair: "#d8dfe8", hs: "#8e9bb3", coat: "#26345e", trim: "#e6c069", leg: "#1b2238", cape: "#8d2438", wp: "sword" },
  { hair: "#c7502f", hs: "#7c2718", coat: "#f0e7d6", trim: "#b2473c", leg: "#4a3542", skirt: 1, long: 1, wp: "staff" },
  { hair: "#2c3d38", hs: "#121e1d", coat: "#2f6b57", trim: "#d6e0a6", leg: "#26302c", wp: "lance" },
  { hair: "#e6b95c", hs: "#9c6f27", coat: "#6b4a94", trim: "#f0d2ff", leg: "#33264a", skirt: 1, long: 1, wp: "staff" },
];
function hero(x, y, p, ph, walk, s, atk = 0) {
  const g = c,
    sw = Math.sin(ph) * walk,
    bob = Math.abs(Math.cos(ph)) * 3 * walk;
  g.save();
  g.translate(x, y);
  g.scale(s, s);
  g.fillStyle = "rgba(3,8,24,.45)";
  g.beginPath();
  g.ellipse(0, 2, 34, 7, 0, 0, 7);
  g.fill();
  g.translate(0, -bob);
  g.lineJoin = "round";
  g.lineCap = "round";
  const ol = "#141626";
  const limb = (x0, y0, a, l, w, col, boot) => {
    g.save();
    g.translate(x0, y0);
    g.rotate(a);
    g.strokeStyle = ol;
    g.lineWidth = w + 3;
    g.beginPath();
    g.moveTo(0, 0);
    g.lineTo(0, l);
    g.stroke();
    g.strokeStyle = col;
    g.lineWidth = w;
    g.beginPath();
    g.moveTo(0, 0);
    g.lineTo(0, l);
    g.stroke();
    if (boot) {
      g.fillStyle = boot;
      g.strokeStyle = ol;
      g.lineWidth = 1.5;
      g.beginPath();
      g.moveTo(-6, l - 14);
      g.lineTo(6, l - 14);
      g.lineTo(7, l + 1);
      g.lineTo(14, l + 6);
      g.lineTo(-6, l + 6);
      g.closePath();
      g.fill();
      g.stroke();
    }
    g.restore();
  };
  // weapon on the back / in hand
  if (!atk) {
    g.save();
    g.translate(-6, -66);
    g.rotate(0.62);
    g.fillStyle = p.wp == "staff" ? "#7c5a36" : "#b9c8dd";
    g.strokeStyle = ol;
    g.lineWidth = 1.5;
    g.beginPath();
    g.roundRect(-3, -52, p.wp == "sword" ? 8 : 4.5, 98, 2);
    g.fill();
    g.stroke();
    if (p.wp != "sword") {
      g.fillStyle = p.wp == "staff" ? "#7fe3f2" : "#dce8f7";
      g.beginPath();
      g.moveTo(0, -74);
      g.lineTo(8, -56);
      g.lineTo(0, -46);
      g.lineTo(-7, -56);
      g.closePath();
      g.fill();
      g.stroke();
    } else {
      g.fillStyle = p.trim;
      g.fillRect(-9, 22, 20, 5);
    }
    g.restore();
  }
  if (p.cape || p.long) {
    const f = Math.sin(ph * 0.9 + 1) * 5 + walk * 9;
    g.fillStyle = lg(g, 0, -90, 0, -14, [0, p.cape || p.hair], [1, p.cape ? "#4d0f20" : p.hs]);
    g.strokeStyle = ol;
    g.lineWidth = 1.8;
    g.beginPath();
    const ty = p.cape ? -84 : -112;
    g.moveTo(4, ty);
    g.bezierCurveTo(-16, ty + 6, -24 - f * 0.5, -60, -27 - f, p.cape ? -22 : -46);
    g.quadraticCurveTo(-14 - f * 0.6, p.cape ? -26 : -54, p.cape ? -2 : -4, p.cape ? -20 : -62);
    g.closePath();
    g.fill();
    g.stroke();
  }
  limb(-3, -42, -sw * 0.62, 36, 9, p.leg, "#2b2230");
  limb(4, -42, sw * 0.62, 36, 9, p.leg, "#3a2d3d");
  limb(-5, -80, sw * 0.6 + 0.1, 26, 7, p.coat);
  g.strokeStyle = ol;
  g.lineWidth = 2;
  g.fillStyle = lg(g, -14, 0, 15, 0, [0, p.hs + ""], [0.05, p.coat], [1, p.coat]);
  g.beginPath();
  g.moveTo(-10, -86);
  g.quadraticCurveTo(2, -91, 11, -85);
  g.lineTo(9, -60);
  g.lineTo(p.skirt ? 19 : 14, p.skirt ? -32 : -30);
  g.quadraticCurveTo(0, -26, p.skirt ? -19 : -14, -32);
  g.lineTo(-9, -60);
  g.closePath();
  g.fill();
  g.stroke();
  g.fillStyle = "rgba(8,10,34,.25)";
  g.beginPath();
  g.moveTo(-10, -86);
  g.lineTo(-2, -86);
  g.lineTo(-4, -30);
  g.lineTo(-15, -32);
  g.lineTo(-9, -60);
  g.fill();
  g.strokeStyle = p.trim;
  g.lineWidth = 2.2;
  g.beginPath();
  g.moveTo(4, -87);
  g.lineTo(3, -32);
  g.stroke();
  g.lineWidth = 4;
  g.beginPath();
  g.moveTo(-9, -59);
  g.lineTo(9, -59);
  g.stroke();
  g.lineWidth = 2;
  g.beginPath();
  g.moveTo(p.skirt ? -18 : -13, -34);
  g.quadraticCurveTo(0, -29, p.skirt ? 18 : 13, -34);
  g.stroke();
  if (atk) {
    g.save();
    g.translate(8, -78);
    g.rotate(-3.4 + atk * 2.5);
    limb(0, 0, 0, 24, 7, p.coat);
    g.fillStyle = lg(g, 0, 24, 0, 100, [0, "#8ea4c4"], [1, "#ffffff"]);
    g.strokeStyle = ol;
    g.lineWidth = 1.5;
    g.beginPath();
    g.moveTo(-4, 26);
    g.lineTo(5, 26);
    g.lineTo(3, 96);
    g.lineTo(0, 104);
    g.lineTo(-3, 96);
    g.closePath();
    g.fill();
    g.stroke();
    g.fillStyle = p.trim;
    g.fillRect(-10, 24, 20, 5);
    g.restore();
  } else limb(7, -80, -sw * 0.6 - 0.12, 26, 7.5, p.coat);
  // head
  g.fillStyle = "#e9b99b";
  g.fillRect(-1, -94, 7, 9);
  g.strokeStyle = ol;
  g.lineWidth = 1.8;
  g.fillStyle = "#ffe3cf";
  g.beginPath();
  g.moveTo(-10, -112);
  g.quadraticCurveTo(-9, -95, 6, -91);
  g.quadraticCurveTo(16, -94, 16, -106);
  g.quadraticCurveTo(17, -122, 2, -122);
  g.quadraticCurveTo(-10, -121, -10, -112);
  g.fill();
  g.stroke();
  g.fillStyle = "#1c2647";
  g.beginPath();
  g.ellipse(6, -106, 2.1, 4, 0, 0, 7);
  g.ellipse(13, -106, 1.6, 3.7, 0, 0, 7);
  g.fill();
  g.fillStyle = "#fff";
  g.fillRect(5.6, -109, 1.5, 2);
  g.fillRect(12.6, -109, 1.2, 2);
  g.fillStyle = "rgba(235,120,110,.4)";
  g.beginPath();
  g.ellipse(4, -100, 3, 1.6, 0, 0, 7);
  g.fill();
  g.fillStyle = lg(g, 0, -134, 0, -100, [0, p.hair], [1, p.hs]);
  g.beginPath();
  g.moveTo(17, -108);
  g.quadraticCurveTo(21, -131, 2, -133);
  g.quadraticCurveTo(-19, -133, -17, -108);
  g.lineTo(-19, -96);
  g.lineTo(-11, -99);
  g.lineTo(-10, -92);
  g.lineTo(-4, -104);
  g.lineTo(-2, -114);
  g.lineTo(3, -106);
  g.lineTo(6, -116);
  g.lineTo(11, -109);
  g.lineTo(13, -116);
  g.closePath();
  g.fill();
  g.stroke();
  g.strokeStyle = "rgba(255,255,255,.5)";
  g.lineWidth = 2;
  g.beginPath();
  g.arc(1, -114, 13, -2.4, -1.3);
  g.stroke();
  g.restore();
}
function chest(x, y, o) {
  const g = c;
  g.save();
  g.translate(x, y);
  g.fillStyle = "rgba(3,8,24,.5)";
  g.beginPath();
  g.ellipse(0, 2, 44, 8, 0, 0, 7);
  g.fill();
  if (o > 0) {
    g.globalCompositeOperation = "lighter";
    g.fillStyle = rg(g, 0, -40, 130 * o, [0, "rgba(255,236,160,.9)"], [1, "rgba(255,200,80,0)"]);
    g.fillRect(-140, -180, 280, 280);
    g.globalCompositeOperation = "source-over";
  }
  g.strokeStyle = "#1c1010";
  g.lineWidth = 2.5;
  g.fillStyle = lg(g, 0, -36, 0, 0, [0, "#a83a3a"], [1, "#541a26"]);
  g.beginPath();
  g.roundRect(-36, -34, 72, 34, 3);
  g.fill();
  g.stroke();
  g.save();
  g.translate(-36, -34);
  g.rotate(-o * 0.95);
  g.fillStyle = lg(g, 0, -26, 0, 0, [0, "#d2584d"], [1, "#7e2630"]);
  g.beginPath();
  g.moveTo(0, 0);
  g.quadraticCurveTo(2, -26, 20, -27);
  g.lineTo(52, -27);
  g.quadraticCurveTo(70, -26, 72, 0);
  g.closePath();
  g.fill();
  g.stroke();
  g.strokeStyle = "#e8c46a";
  g.lineWidth = 5;
  g.beginPath();
  g.moveTo(13, -2);
  g.quadraticCurveTo(14, -22, 22, -25);
  g.moveTo(59, -2);
  g.quadraticCurveTo(58, -22, 50, -25);
  g.stroke();
  g.restore();
  g.fillStyle = "#e8c46a";
  g.fillRect(-25, -33, 6, 32);
  g.fillRect(19, -33, 6, 32);
  g.fillRect(-36, -5, 72, 4);
  if (o < 0.1) {
    g.beginPath();
    g.roundRect(-8, -42, 16, 17, 3);
    g.fill();
    g.fillStyle = "#3a1a1a";
    g.beginPath();
    g.arc(0, -34, 2.8, 0, 7);
    g.fill();
  }
  g.restore();
}
function bang(x, y, t) {
  const g = c,
    b = Math.sin(t * 7) * 3;
  g.save();
  g.translate(x, y + b);
  g.fillStyle = "rgba(250,252,255,.96)";
  g.strokeStyle = "#33405f";
  g.lineWidth = 2.5;
  g.beginPath();
  g.ellipse(0, 0, 23, 21, 0, 0.42 * Math.PI, 2.58 * Math.PI - 0.36);
  g.lineTo(-1, 33);
  g.closePath();
  g.fill();
  g.stroke();
  g.fillStyle = "#d2452f";
  g.font = 'bold 30px "DejaVu Serif"';
  g.textAlign = "center";
  g.fillText("!", 0, 11);
  g.restore();
}
function plate(x, y, w, h, r = 5, a = 0.8) {
  const g = c;
  g.fillStyle = lg(g, 0, y, 0, y + h, [0, `rgba(28,34,58,${a})`], [1, `rgba(10,13,28,${a})`]);
  g.strokeStyle = "rgba(214,198,150,.85)";
  g.lineWidth = 1.6;
  g.beginPath();
  g.roundRect(x, y, w, h, r);
  g.fill();
  g.stroke();
  g.strokeStyle = "rgba(255,255,255,.12)";
  g.beginPath();
  g.roundRect(x + 3, y + 3, w - 6, h - 6, r);
  g.stroke();
}
function txt(s, x, y, f, col = "#fff", al = "left", sh = 1) {
  const g = c;
  g.font = f;
  g.textAlign = al;
  if (sh) {
    g.strokeStyle = "rgba(8,10,24,.85)";
    g.lineWidth = 4;
    g.lineJoin = "round";
    g.strokeText(s, x, y);
  }
  g.fillStyle = col;
  g.fillText(s, x, y);
}
const SF = '"DejaVu Serif"',
  SN = '"DejaVu Sans"';
function gameBtn(x, y, s, label, ic) {
  const g = c;
  g.save();
  g.translate(x, y);
  const k = s * 0.14;
  g.beginPath();
  g.moveTo(k, 0);
  g.lineTo(s - k, 0);
  g.quadraticCurveTo(s - k, k, s, k);
  g.lineTo(s, s - k);
  g.quadraticCurveTo(s - k, s - k, s - k, s);
  g.lineTo(k, s);
  g.quadraticCurveTo(k, s - k, 0, s - k);
  g.lineTo(0, k);
  g.quadraticCurveTo(k, k, k, 0);
  g.fillStyle = lg(g, 0, 0, 0, s, [0, "#f4f1e6"], [1, "#b7b29e"]);
  g.fill();
  g.strokeStyle = "#4c4a45";
  g.lineWidth = 2;
  g.stroke();
  g.strokeStyle = "#6a675e";
  g.lineWidth = 1;
  g.strokeRect(s * 0.13, s * 0.13, s * 0.74, s * 0.74);
  g.strokeStyle = g.fillStyle = "#4a4a50";
  g.lineWidth = s * 0.05;
  if (ic == "m") {
    for (let i = 0; i < 3; i++) {
      g.beginPath();
      g.moveTo(s * 0.3, s * (0.27 + i * 0.12));
      g.lineTo(s * 0.7, s * (0.27 + i * 0.12));
      g.stroke();
    }
  } else {
    g.beginPath();
    g.arc(s * 0.5, s * 0.4, s * 0.16, 0, 7);
    g.stroke();
    g.beginPath();
    g.moveTo(s * 0.5, s * 0.3);
    g.lineTo(s * 0.5, s * 0.4);
    g.lineTo(s * 0.58, s * 0.45);
    g.stroke();
  }
  txt(label, s / 2, s * 0.83, `bold ${s * 0.22}px ${SF}`, "#fff", "center");
  g.restore();
}
function golem(x, y, s, hit, die, t) {
  const g = c;
  g.save();
  g.translate(x + hit * 10 * Math.sin(t * 70), y);
  g.scale(s, s);
  g.globalAlpha = 1 - die;
  const b = Math.sin(t * 2.6) * 4;
  g.fillStyle = "rgba(3,8,24,.5)";
  g.beginPath();
  g.ellipse(0, 4, 105, 15, 0, 0, 7);
  g.fill();
  const rock = (pts, c1, c2) => {
    g.fillStyle = lg(g, -60, -200, 60, 0, [0, c1], [1, c2]);
    g.strokeStyle = "#0e1a34";
    g.lineWidth = 3;
    g.beginPath();
    pts.forEach(([a, d], i) => (i ? g.lineTo(a, d) : g.moveTo(a, d)));
    g.closePath();
    g.fill();
    g.stroke();
  };
  rock(
    [
      [-62, 0],
      [-66, -46],
      [-34, -62],
      [-14, -40],
      [-18, 0],
    ],
    "#6fa2c4",
    "#1f3b60",
  );
  rock(
    [
      [18, 0],
      [14, -42],
      [38, -62],
      [68, -44],
      [62, 0],
    ],
    "#5b8db1",
    "#182f50",
  );
  g.translate(0, b);
  for (let k = -2; k < 3; k++)
    crystal(g, k * 24 + 14, -165 + Math.abs(k) * 14, 74 - Math.abs(k) * 13, 24, k * 0.26 + 0.1, 1);
  rock(
    [
      [-74, -120],
      [-50, -176],
      [10, -190],
      [66, -168],
      [80, -112],
      [48, -54],
      [-44, -52],
    ],
    "#a3d3ea",
    "#2a4d78",
  );
  rock(
    [
      [-74, -140],
      [-112, -128],
      [-128, -74],
      [-122, -22],
      [-92, -16],
      [-84, -66],
      [-62, -98],
    ],
    "#8cc0db",
    "#234569",
  );
  rock(
    [
      [70, -140],
      [108, -124],
      [118, -72],
      [112, -24],
      [84, -18],
      [80, -68],
      [60, -100],
    ],
    "#79aecd",
    "#1b3759",
  );
  rock(
    [
      [-52, -150],
      [-46, -184],
      [-14, -194],
      [14, -180],
      [16, -148],
      [-18, -130],
    ],
    "#c9ecfa",
    "#46769f",
  );
  const fac = (p, k) => {
    g.fillStyle = k;
    g.beginPath();
    p.forEach(([a, d], i) => (i ? g.lineTo(a, d) : g.moveTo(a, d)));
    g.fill();
  };
  fac(
    [
      [-60, -122],
      [-10, -128],
      [-30, -62],
      [-42, -56],
    ],
    "rgba(255,255,255,.13)",
  );
  fac(
    [
      [20, -146],
      [64, -164],
      [76, -114],
      [30, -104],
    ],
    "rgba(255,255,255,.2)",
  );
  fac(
    [
      [30, -104],
      [76, -114],
      [47, -58],
      [8, -60],
    ],
    "rgba(6,20,52,.3)",
  );
  fac(
    [
      [-108, -122],
      [-88, -132],
      [-92, -70],
      [-118, -60],
    ],
    "rgba(255,255,255,.2)",
  );
  fac(
    [
      [82, -128],
      [106, -120],
      [100, -70],
      [84, -66],
    ],
    "rgba(255,255,255,.16)",
  );
  fac(
    [
      [92, -60],
      [116, -66],
      [110, -26],
      [88, -22],
    ],
    "rgba(6,20,52,.28)",
  );
  fac(
    [
      [-100, -58],
      [-88, -62],
      [-94, -20],
      [-116, -24],
    ],
    "rgba(6,20,52,.28)",
  );
  fac(
    [
      [-46, -182],
      [-14, -192],
      [-18, -164],
    ],
    "rgba(255,255,255,.35)",
  );
  g.strokeStyle = "rgba(225,248,255,.45)";
  g.lineWidth = 1.6;
  g.beginPath();
  g.moveTo(30, -104);
  g.lineTo(8, -60);
  g.moveTo(30, -104);
  g.lineTo(20, -146);
  g.moveTo(-60, -122);
  g.lineTo(-36, -96);
  g.lineTo(-44, -70);
  g.moveTo(-108, -110);
  g.lineTo(-100, -60);
  g.moveTo(104, -110);
  g.lineTo(98, -62);
  g.stroke();
  g.fillStyle = "#ffdf7e";
  g.shadowColor = "#ffb52e";
  g.shadowBlur = 16;
  g.beginPath();
  g.moveTo(-40, -164);
  g.lineTo(-24, -158);
  g.lineTo(-38, -154);
  g.moveTo(4, -166);
  g.lineTo(-10, -158);
  g.lineTo(3, -155);
  g.fill();
  g.beginPath();
  g.moveTo(0, -122);
  g.lineTo(13, -104);
  g.lineTo(0, -84);
  g.lineTo(-13, -104);
  g.fill();
  g.shadowBlur = 0;
  if (hit > 0) {
    g.globalCompositeOperation = "source-atop";
  }
  g.restore();
  if (die > 0 && die < 1) {
    const r = rng(3);
    c.globalCompositeOperation = "lighter";
    for (let i = 0; i < 46; i++) {
      const a = r() * 6.3,
        d = die * (60 + r() * 170);
      c.fillStyle = `rgba(170,235,255,${(1 - die) * 0.9})`;
      c.beginPath();
      c.arc(x + Math.cos(a) * d, y - 110 + Math.sin(a) * d - die * 50, 2 + r() * 6, 0, 7);
      c.fill();
    }
    c.globalCompositeOperation = "source-over";
  }
}
function snow(t, cam) {
  const r = rng(17);
  for (let i = 0; i < 70; i++) {
    const x = ((((r() * 1500 - cam * (0.3 + r() * 0.5) + t * 14) % 1360) + 1360) % 1360) - 40,
      y = (r() * 600 + t * (12 + r() * 24)) % 590;
    c.fillStyle = `rgba(225,246,255,${0.25 + r() * 0.5})`;
    c.beginPath();
    c.arc(x, y, 1 + r() * 2.2, 0, 7);
    c.fill();
  }
}
function world(cam, t) {
  c.drawImage(far, -cam * 0.12 - 60, 0);
  c.drawImage(mid, -cam * 0.55, 0);
  c.save();
  c.globalCompositeOperation = "lighter";
  for (let i = 0; i < 4; i++) {
    const x = 260 + i * 330 - cam * 0.3;
    c.fillStyle = lg(
      c,
      0,
      0,
      0,
      430,
      [0, `rgba(180,232,255,${0.17 + 0.05 * Math.sin(t + i)})`],
      [1, "rgba(180,232,255,0)"],
    );
    c.beginPath();
    c.moveTo(x, 0);
    c.lineTo(x + 80, 0);
    c.lineTo(x - 20, 440);
    c.lineTo(x - 190, 440);
    c.fill();
  }
  c.restore();
  c.drawImage(floor, -cam, 400);
}
const vig = lay(W, H, (g) => {
  g.fillStyle = rg(g, W / 2, H / 2, 780, [0.45, "rgba(4,8,24,0)"], [1, "rgba(4,8,24,.72)"]);
  g.fillRect(0, 0, W, H);
});
function tap(x, y, k) {
  if (k <= 0 || k >= 1) return;
  const g = c;
  g.strokeStyle = `rgba(255,214,92,${1 - k})`;
  g.lineWidth = 5;
  g.beginPath();
  g.arc(x, y, 14 + k * 40, 0, 7);
  g.stroke();
  g.fillStyle = `rgba(255,240,180,${(1 - k) * 0.75})`;
  g.beginPath();
  g.arc(x, y, 13, 0, 7);
  g.fill();
}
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
  for (let i = 3; i >= 0; i--) hero(px - i * 64, Y + (i % 2 ? 7 : -3), P[i], t * 9.5 + i * 1.1, mv, 1.06);
  c.drawImage(front, -k * 1.3, 0);
  snow(t, k);
  c.drawImage(vig, 0, 0);
  // area title
  if (t < 3.2) {
    const a = Math.min(seg(t, 0.1, 0.6), 1 - seg(t, 2.6, 3.2));
    c.globalAlpha = a;
    txt("Frostveil Hollow", 34, 52, `34px ${SF}`, "#f6f3e8");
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
    txt("Obtained", W / 2, 178, `17px ${SF}`, "#d9cda3", "center");
    txt("Frost Ore ×2", W / 2, 209, `25px ${SF}`, "#fff", "center");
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
    hero(x, y, P[i], t * 3 + i, 0, 1.12, a);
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
    txt(n, x, 250 - 55 * Math.sin(Math.min(q * 2, 1) * 1.57), `bold italic 54px ${SF}`, "#fff3d0", "center");
    c.globalAlpha = 1;
  };
  dmg(seg(t, 9.08, 9.9), "12,480", 860);
  dmg(seg(t, 9.84, 10.7), "18,935", 950);
  // enemy bar
  const hp = 1 - 0.42 * ez(seg(t, 9.08, 9.4)) - 0.58 * ez(seg(t, 9.84, 10.2));
  if (die < 1) {
    c.globalAlpha = e * (1 - die);
    txt("Rime Golem", 430, 58, `20px ${SF}`);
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
    txt(N[i], x + 52, 524, `16px ${SF}`);
    txt(i ? "MP " + [0, 28, 34, 20][i] : "", x + 52, 543, `12px ${SN}`, "#9fd4ff");
  }
  c.globalAlpha = 1;
  tap(214 + 192 + 90, 527, seg(t, 8.2, 8.6));
}
function ring(x, y, r, t, col) {
  c.lineCap = "butt";
  c.lineWidth = 6;
  c.strokeStyle = "rgba(156,194,255,.28)";
  c.beginPath();
  c.arc(x, y, r, 0, 7);
  c.stroke();
  for (let i = 0; i < 30; i++) {
    c.strokeStyle = `rgba(156,194,255,${i / 30})`;
    const a = t * 4 + i * 0.17;
    c.beginPath();
    c.arc(x, y, r, a, a + 0.19);
    c.stroke();
  }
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
  const X = 1222,
    S = 62;
  const f = ez(seg(t, 1.25, 1.6)),
    run = t > 1.15 && t < 12.75;
  if (run) ring(X, 58, S / 2 + 4, t);
  c.drawImage(img.bubble, X - S / 2, 58 - S / 2, S, S);
  const un = 1 - f;
  if (un > 0) {
    ["play", "stop", "restart", "home"].forEach((n, i) => {
      c.globalAlpha = un;
      c.drawImage(img[n], X - S / 2, 58 - S / 2 + (i + 1) * (S + 12) * un, S, S);
    });
    c.globalAlpha = 1;
  }
  tap(X, 58 + S + 12, seg(t, 0.85, 1.25));
  const s = logl(t);
  if (s) {
    c.font = `16px ${SN}`;
    const w = c.measureText(s).width + 44;
    c.fillStyle = "rgba(24,32,54,.88)";
    c.beginPath();
    c.roundRect(X - 46 - w, 42, w, 32, 16);
    c.fill();
    c.fillStyle = "#9CC2FF";
    c.beginPath();
    c.arc(X - 46 - w + 17, 58, 4.5, 0, 7);
    c.fill();
    txt(s, X - 46 - w + 30, 64, `16px ${SN}`, "#eef3ff", "left", 0);
  }
  if (t > 12.75) {
    const a = ez(seg(t, 12.75, 13.1));
    c.fillStyle = `rgba(3,6,18,${0.5 * a})`;
    c.fillRect(0, 0, W, H);
    c.globalAlpha = a;
    const y = 150 + (1 - a) * 24;
    c.fillStyle = "#17213c";
    c.strokeStyle = "#9CC2FF";
    c.lineWidth = 2;
    c.beginPath();
    c.roundRect(370, y, 540, 250, 18);
    c.fill();
    c.stroke();
    txt("Frostveil hollow finished (1m 12s)", 402, y + 48, `bold 22px ${SN}`, "#fff", "left", 0);
    [
      ["Result: Frostveil Hollow: 1 run(s) in 1m"],
      ["• Frostveil Hollow · green key · chests 1/1 · battles 1"],
      ["Got: Frost Ore ×2"],
      ["Time went to: walking 41s; battle 19s; chests 6s"],
    ].forEach((q, i) => txt(q[0], 402, y + 92 + i * 36, `18px ${SN}`, "#cfdcf7", "left", 0));
    c.globalAlpha = 1;
  }
}
window.frame = (t) => {
  c.setTransform(1, 0, 0, 1, 0, 0);
  c.globalAlpha = 1;
  if (t < 7.45 || t >= 11.05) field(t);
  else battle(t);
  const fl = t < 9 ? 1 - Math.abs(t - 7.45) / 0.22 : 1 - Math.abs(t - 11.05) / 0.25;
  if (fl > 0) {
    c.fillStyle = t < 9 ? `rgba(240,250,255,${fl})` : `rgba(2,4,12,${fl})`;
    c.fillRect(0, 0, W, H);
  }
  app(t);
  txt("Mock-up drawn for this project, not the real game", 14, H - 10, `12px ${SN}`, "rgba(255,255,255,.6)", "left", 0);
  return document.getElementById("c").toDataURL("image/jpeg", 0.93);
};
