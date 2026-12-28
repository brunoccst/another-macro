// What this app's demos share, loaded after the tool's kit.js (which has the canvas `c`, cl, ez, seg, rng, tap and
// the app's own controls): the painted cave, the party, the enemy and game-style panels. All made up here.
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
// original party, tall anime proportions
const P = [
  { hair: "#d8dfe8", hs: "#8e9bb3", coat: "#26345e", trim: "#e6c069", leg: "#1b2238", cape: "#8d2438", wp: "sword" },
  { hair: "#c7502f", hs: "#7c2718", coat: "#f0e7d6", trim: "#b2473c", leg: "#4a3542", skirt: 1, long: 1, wp: "staff" },
  { hair: "#2c3d38", hs: "#121e1d", coat: "#2f6b57", trim: "#d6e0a6", leg: "#26302c", wp: "lance" },
  { hair: "#e6b95c", hs: "#9c6f27", coat: "#6b4a94", trim: "#f0d2ff", leg: "#33264a", skirt: 1, long: 1, wp: "staff" },
];
function fighter(x, y, p, ph, walk, s, atk = 0) {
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
function inked(s, x, y, f, col = "#fff", al = "left", sh = 1) {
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
  inked(label, s / 2, s * 0.83, `bold ${s * 0.22}px ${SF}`, "#fff", "center");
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
const PARTY_Y = 492;
/** The party, its leader at px, facing [dir]. */
function party(px, t, walk, dir = 1) {
  c.save();
  c.translate(px, 0);
  c.scale(dir, 1);
  for (let i = 3; i >= 0; i--) fighter(-i * 64, PARTY_Y + (i % 2 ? 7 : -3), P[i], t * 9.5 + i * 1.1, walk, 1.06);
  c.restore();
}
function hud() {
  gameBtn(150, 472, 84, "Menu", "m");
  gameBtn(246, 494, 62, "Map", "q");
}
/** The made-up town the field steps stand in. */
const town = lay(W, H, (g) => {
  g.fillStyle = lg(g, 0, 0, 0, 400, [0, "#2a3f7c"], [0.6, "#c07a8e"], [1, "#f2b984"]);
  g.fillRect(0, 0, W, H);
  const r = rng(61);
  for (let i = 0; i < 60; i++) {
    g.fillStyle = `rgba(255,255,255,${r() * 0.6})`;
    g.fillRect(r() * W, r() * 170, 2, 2);
  }
  for (let i = 0; i < 9; i++) {
    const x = i * 160 - 40 + r() * 40,
      w = 110 + r() * 50,
      y = 210 + r() * 70;
    g.fillStyle = lg(g, 0, y, 0, 410, [0, "#e8d3b4"], [1, "#9b7f78"]);
    g.fillRect(x, y, w, 420 - y);
    g.fillStyle = ["#8c3f4c", "#4a5a86", "#7a5436"][i % 3];
    g.beginPath();
    g.moveTo(x - 16, y + 6);
    g.lineTo(x + w / 2, y - 62);
    g.lineTo(x + w + 16, y + 6);
    g.fill();
    g.fillStyle = "#ffd98a";
    for (let k = 0; k < 2; k++) g.fillRect(x + 18 + k * (w - 62), y + 34, 26, 34);
  }
  g.fillStyle = lg(g, 0, 400, 0, H, [0, "#b39a86"], [1, "#3b2f3f"]);
  g.fillRect(0, 400, W, H - 400);
  g.strokeStyle = "rgba(40,28,40,.35)";
  g.lineWidth = 2;
  for (let y = 420, row = 0; y < H; y += 24 + row * 6, row++)
    for (let x = -((row % 2) * 40); x < W; x += 80 + row * 14) g.strokeRect(x, y, 80 + row * 14, 24 + row * 6);
});
/** The party standing (or walking) in the town. */
function fieldTown(t, walk = 0, px = 560) {
  c.drawImage(town, 0, 0);
  party(px, t, walk);
  c.drawImage(vig, 0, 0);
  hud();
}
function panel(x, y, w, h, title) {
  c.fillStyle = "rgba(4,8,24,.55)";
  c.fillRect(0, 0, W, H);
  plate(x, y, w, h, 12, 0.96);
  inked(title, x + w / 2, y + 40, `24px ${SF}`, "#f6f3e8", "center");
}
function button(x, y, w, s, on) {
  plate(x, y, w, 50, 9, 0.95);
  if (on) {
    c.strokeStyle = "#ffe28a";
    c.lineWidth = 3;
    c.strokeRect(x - 2, y - 2, w + 4, 54);
  }
  inked(s, x + w / 2, y + 32, `18px ${SF}`, "#fff", "center");
}

// The command screen of a battle, where the macro's Battle step puts it (Battle.kt): four portraits, the skill row
// that opens above them (the normal attack, then skills 1-4) and the Attack button.
const PORTRAIT_X = [0.161, 0.267, 0.373, 0.479].map((x) => x * W), PORTRAIT_Y = 515;
const SKILL_X = [0.177, 0.346, 0.499, 0.653, 0.807].map((x) => x * W), SKILL_Y = 437;
function skillRow(open, lit, from) {
  if (open <= 0) return;
  c.save();
  c.globalAlpha *= open;
  ["Attack", "Moonrift", "Icebreaker", "Guard Song", "Aurora Arc"].forEach((name, i) => {
    // each box slides out of the portrait that was tapped
    const x = from + (SKILL_X[i] - from) * ez(open), y = PORTRAIT_Y + (SKILL_Y - PORTRAIT_Y) * ez(open);
    plate(x - 92, y - 27, 184, 54, 6, 0.96);
    if (i === lit) {
      c.strokeStyle = "#ffe28a";
      c.lineWidth = 4;
      c.strokeRect(x - 95, y - 30, 190, 60);
    }
    c.save();
    c.translate(x - 66, y);
    c.rotate(0.785);
    c.fillStyle = ["#7d8597", "#4a69c9", "#3aa0bd", "#b0752f", "#6b4a94"][i];
    c.fillRect(-11, -11, 22, 22);
    c.strokeStyle = "#e9e2c8";
    c.lineWidth = 1.5;
    c.strokeRect(-11, -11, 22, 22);
    c.restore();
    inked(name, x - 42, i ? y - 2 : y + 6, `17px ${SF}`);
    if (i) inked("skill " + i, x - 42, y + 18, `12px ${SN}`, "#9fd4ff");
  });
  c.restore();
}
/** The portraits and Attack: [marked] has the gold frame, [chosen] is the skill shown on the first one. */
function commandBar(marked, chosen) {
  PORTRAIT_X.forEach((x, i) => {
    plate(x - 55, PORTRAIT_Y - 33, 110, 66, 8, 0.96);
    c.save();
    c.beginPath();
    c.roundRect(x - 50, PORTRAIT_Y - 29, 100, 58, 6);
    c.clip();
    fighter(x - 4, PORTRAIT_Y + 140, P[i], 0, 0, 1.25);
    c.restore();
    if (i === marked) {
      c.strokeStyle = "#ffd23f";
      c.lineWidth = 5;
      c.strokeRect(x - 55, PORTRAIT_Y - 33, 110, 66);
    }
  });
  if (chosen) {
    plate(PORTRAIT_X[0] - 52, PORTRAIT_Y + 8, 104, 24, 5, 0.95);
    inked("skill " + chosen, PORTRAIT_X[0], PORTRAIT_Y + 25, `14px ${SN}`, "#ffe28a", "center");
  }
  plate(1090, 472, 160, 52, 26, 0.96);
  inked("Attack", 1170, 506, `22px ${SF}`, "#fff", "center");
}
/**
 * The command screen [u] seconds after it came up: slot 1 is tapped, its list opens, [skill] (1-4) is picked and the
 * list closes; then Attack (not with [attack] false). With [skill] 0 (auto) only Attack is tapped.
 */
function commandScreen(u, skill, attack = true) {
  const end = skill ? 2.8 : 0.8, a = skill ? 2.25 : 0.2;
  if (u < 0 || (attack && u >= end)) return;
  c.save();
  c.globalAlpha *= seg(u, 0, 0.2) * (attack ? 1 - seg(u, end - 0.2, end) : 1);
  const open = skill ? seg(u, 0.65, 0.9) * (1 - seg(u, 1.9, 2.1)) : 0;
  commandBar(skill && u > 0.55 && u < 2.1 ? 0 : -1, skill && u > 1.9 ? skill : 0);
  skillRow(open, u > 1.5 ? skill : -1, PORTRAIT_X[0]);
  c.restore();
  if (skill) {
    tap(PORTRAIT_X[0], PORTRAIT_Y, seg(u, 0.3, 0.75));
    tap(SKILL_X[skill], SKILL_Y, seg(u, 1.35, 1.8));
  }
  if (attack) tap(1170, 498, seg(u, a, a + 0.45));
}

function cat(x, y, t) {
  c.save();
  c.translate(x, y);
  c.fillStyle = "#e9a04e";
  c.strokeStyle = "#3a2116";
  c.lineWidth = 2.5;
  c.beginPath();
  c.ellipse(0, -20, 30, 21, 0, 0, 7);
  c.fill();
  c.stroke();
  c.beginPath();
  c.moveTo(-44, -44);
  c.lineTo(-42, -66);
  c.lineTo(-31, -55);
  c.lineTo(-19, -66);
  c.lineTo(-16, -44);
  c.quadraticCurveTo(-30, -24, -44, -44);
  c.fill();
  c.stroke();
  c.fillStyle = "#20172f";
  c.fillRect(-37, -47, 4, 6);
  c.fillRect(-27, -47, 4, 6);
  c.lineWidth = 8;
  c.strokeStyle = "#e9a04e";
  c.beginPath();
  c.moveTo(27, -22);
  c.quadraticCurveTo(54, -30 - Math.sin(t * 5) * 6, 44, -58);
  c.stroke();
  c.restore();
}
/** A dip to dark around each cut. */
function cuts(t, list) {
  for (const at of list) {
    const fl = 1 - Math.abs(t - at) / 0.18;
    if (fl > 0) {
      c.fillStyle = `rgba(2,4,12,${fl})`;
      c.fillRect(0, 0, W, H);
    }
  }
}
/**
 * The app over a scene: ▶ is tapped at 0.65 s, the controls close while [macro] runs until [end], the live log and
 * the captions follow their [at, text] lists, then the end message [title, lines] fades in.
 */
function running(t, { macro, end, log, captions, title, lines, again = [] }) {
  // [again]: [from, macro] for a further macro started by hand in the same demo
  const run = again.filter(([a]) => t >= a - 0.6).pop();
  const on = (t > 1.15 && t < end) && !again.some(([a]) => t >= a - 0.9 && t < a + 0.15);
  const last = (list) => list.filter(([a]) => t >= a).pop();
  let open = 1 - ez(seg(t, 1.0, 1.3)) + ez(seg(t, end, end + 0.3));
  for (const [a] of again) open = Math.max(open, fade(t, a - 0.9, a + 0.35));
  controls(t, { state: on ? "running" : null, open, macro: run ? run[1] : macro, playing: on });
  tap(CX, buttonY(0), seg(t, 0.65, 1.1));
  for (const [a] of again) tap(CX, buttonY(0), seg(t, a - 0.25, a + 0.2));
  if (on) logLine((last(log) || [0, ""])[1]);
  if (t < end) caption(last(captions)[1]);
  outcome(seg(t, end + 0.1, end + 0.5), "Another Macro", title, lines);
}
/** A message box of the game with its buttons: [buttons] = [x, width, text, lit]. */
function dialog(title, lines, buttons) {
  panel(370, 130, 540, 300, title);
  lines.forEach((s, i) => inked(s, W / 2, 220 + i * 32, `19px ${SN}`, "#cfdcf7", "center"));
  for (const [x, w, s, on] of buttons) button(x, 326, w, s, on);
}
/** The made-up game's title screen. */
function titleScreen(t, ready) {
  c.drawImage(town, 0, 0);
  c.fillStyle = "rgba(8,10,34,.45)";
  c.fillRect(0, 0, W, H);
  inked("Starlit Chronicle", W / 2, 200, `bold 58px ${SF}`, "#fff3d0", "center");
  inked(ready ? "Tap to continue" : "Connecting...", W / 2, 420, `22px ${SF}`, "#fff", "center");
}
/** The phone's own screen, the game closed. */
function phoneHome() {
  c.fillStyle = lg(c, 0, 0, W, H, [0, "#1c2a52"], [1, "#0b1020"]);
  c.fillRect(0, 0, W, H);
  ["#c25b45", "#4a69c9", "#3aa0bd", "#b0752f", "#6b4a94", "#2f6b57"].forEach((col, i) => {
    c.fillStyle = col;
    c.beginPath();
    c.roundRect(350 + i * 100, 400, 68, 68, 18);
    c.fill();
  });
  inked("18:42", W / 2, 180, `72px ${SN}`, "#eef3ff", "center", 0);
}
/** A commercial for something that does not exist: [k] 0..1 of the way through it. */
function advert(t, k) {
  c.fillStyle = lg(c, 0, 0, 0, H, [0, "#ff8a5c"], [1, "#b8306b"]);
  c.fillRect(0, 0, W, H);
  c.fillStyle = "rgba(255,255,255,.18)";
  for (let i = 0; i < 12; i++) {
    c.save();
    c.translate(W / 2, 300);
    c.rotate(i * 0.524 + t * 0.4);
    c.fillRect(120, -14, 620, 28);
    c.restore();
  }
  c.save();
  c.translate(W / 2, 290 + Math.sin(t * 6) * 12);
  c.rotate(Math.sin(t * 3) * 0.08);
  c.fillStyle = "#ffe9a8";
  c.strokeStyle = "#5a1a3c";
  c.lineWidth = 6;
  c.beginPath();
  c.roundRect(-60, -110, 120, 220, 34);
  c.fill();
  c.stroke();
  c.fillStyle = "#3aa0bd";
  c.fillRect(-60, -30, 120, 80);
  inked("FIZZ", 0, 22, `bold 34px ${SN}`, "#fff", "center");
  c.restore();
  inked("Cloudberry Fizz!", W / 2, 130, `bold 52px ${SN}`, "#fff", "center");
  inked("An advert for nothing real", W / 2, 470, `20px ${SN}`, "#ffe3ee", "center");
  c.fillStyle = "rgba(0,0,0,.35)";
  c.fillRect(0, 0, W, 8);
  c.fillStyle = "#fff";
  c.fillRect(0, 0, W * cl(k), 8);
  plate(W - 270, 84, 240, 40, 20, 0.85);
  inked(k < 1 ? `Reward in ${Math.ceil((1 - k) * 15)} seconds` : "Reward granted", W - 150, 111, `18px ${SN}`, "#fff", "center");
}
/** Android's Back, pressed by the app: an arrow at the left edge, [k] 0..1. */
function backKey(k) {
  if (k <= 0 || k >= 1) return;
  c.save();
  c.globalAlpha = 1 - k * k;
  plate(30 + k * 30, H / 2 - 34, 130, 68, 34, 0.95);
  inked("◀ Back", 95 + k * 30, H / 2 + 8, `bold 24px ${SN}`, "#ffe28a", "center");
  c.restore();
}
