// The travel demo: the World Map, then the walk to the Another Dungeon door and its map. Every place on the maps is
// made up, except the names the app itself writes in its log. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 17, stills: [3.6, 8.6, 11.6, 14.4] };

const MACRO = "dungeon-door";
const PARTY_Y = 492;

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
const village = lay(W, H, (g) => {
  g.fillStyle = lg(g, 0, 0, 0, 400, [0, "#4f8fd8"], [1, "#d8efff"]);
  g.fillRect(0, 0, W, H);
  const r = rng(23);
  for (let i = 0; i < 9; i++) {
    g.fillStyle = "rgba(255,255,255,.8)";
    g.beginPath();
    g.ellipse(r() * W, 50 + r() * 120, 50 + r() * 60, 16 + r() * 10, 0, 0, 7);
    g.fill();
  }
  for (let i = 0; i < 12; i++) {
    g.fillStyle = ["#5d9a55", "#4c8a49"][i % 2];
    g.beginPath();
    g.arc(i * 120 + r() * 50, 380, 90 + r() * 60, Math.PI, 0);
    g.fill();
  }
  for (const [x, y] of [[90, 220], [830, 200], [1080, 240]]) {
    g.fillStyle = "#f0dfbc";
    g.fillRect(x, y, 150, 420 - y);
    g.fillStyle = "#a9523f";
    g.beginPath();
    g.moveTo(x - 24, y + 8);
    g.lineTo(x + 75, y - 70);
    g.lineTo(x + 174, y + 8);
    g.fill();
    g.fillStyle = "#6b4a32";
    g.fillRect(x + 58, y + 80, 36, 420 - y - 80);
    g.fillStyle = "#ffe7a3";
    g.fillRect(x + 18, y + 34, 28, 32);
    g.fillRect(x + 106, y + 34, 28, 32);
  }
  g.fillStyle = lg(g, 0, 400, 0, H, [0, "#cdb184"], [1, "#6a5136"]);
  g.fillRect(0, 400, W, H - 400);
  for (let i = 0; i < 300; i++) {
    g.fillStyle = `rgba(70,50,30,${r() * 0.35})`;
    g.beginPath();
    g.ellipse(r() * W, 410 + r() * 170, 3 + r() * 9, 2 + r() * 3, 0, 0, 7);
    g.fill();
  }
});

/** A parchment map (or, [dark], the map outside time), with its islands. */
function chart(seed, sea, land, edge) {
  return lay(W, H, (g) => {
    g.fillStyle = sea;
    g.fillRect(0, 0, W, H);
    const r = rng(seed);
    g.strokeStyle = "rgba(255,255,255,.14)";
    g.lineWidth = 1.5;
    for (let x = 40; x < W; x += 90) {
      g.beginPath();
      g.moveTo(x, 0);
      g.lineTo(x, H);
      g.stroke();
    }
    for (let y = 30; y < H; y += 90) {
      g.beginPath();
      g.moveTo(0, y);
      g.lineTo(W, y);
      g.stroke();
    }
    for (const [cx, cy, rx, ry] of [[360, 300, 210, 130], [830, 240, 190, 120], [760, 450, 150, 80]]) {
      g.fillStyle = land;
      g.strokeStyle = edge;
      g.lineWidth = 5;
      g.beginPath();
      for (let i = 0; i <= 40; i++) {
        const a = (i / 40) * 6.2832,
          k = 0.82 + r() * 0.3;
        g[i ? "lineTo" : "moveTo"](cx + Math.cos(a) * rx * k, cy + Math.sin(a) * ry * k);
      }
      g.closePath();
      g.fill();
      g.stroke();
      for (let i = 0; i < 16; i++) {
        const x = cx + (r() - 0.5) * rx * 1.2,
          y = cy + (r() - 0.5) * ry;
        g.fillStyle = "rgba(60,44,30,.35)";
        g.beginPath();
        g.moveTo(x - 14, y + 10);
        g.lineTo(x, y - 12);
        g.lineTo(x + 14, y + 10);
        g.fill();
      }
    }
  });
}
const worldMap = chart(12, "#3f7fae", "#e3cd98", "#8a6a3c");
const outside = chart(44, "#171236", "#5b4c8a", "#b9a7f0");
const doorMap = chart(71, "#2b4c6e", "#cbbf9a", "#6b5a3a");

function tabs(on) {
  ["Antiquity", "Present", "Future", "???"].forEach((s, i) => {
    plate(150 + i * 170, 74, 160, 44, 8, 0.95);
    if (s === on) {
      c.strokeStyle = "#ffe28a";
      c.lineWidth = 3;
      c.strokeRect(148 + i * 170, 72, 164, 48);
    }
    inked(s, 230 + i * 170, 103, `18px ${SF}`, "#fff", "center");
  });
}
/** A place on a map: a marker with its name under it. */
function place(x, y, name, t) {
  const pulse = Math.sin(t * 6 + x) * 2;
  c.fillStyle = "#fff3d0";
  c.strokeStyle = "#5a3d16";
  c.lineWidth = 3;
  c.beginPath();
  c.arc(x, y, 11 + pulse * 0.6, 0, 7);
  c.fill();
  c.stroke();
  plate(x - 100, y + 18, 200, 34, 7, 0.92);
  inked(name, x, y + 41, `16px ${SF}`, "#fff", "center");
}
function ask(t, k) {
  c.fillStyle = "rgba(4,8,24,.55)";
  c.fillRect(0, 0, W, H);
  plate(390, 180, 500, 210, 12, 0.97);
  inked("Travel to Spacetime Rift?", W / 2, 240, `22px ${SF}`, "#fff", "center");
  [["No", 430], ["Yes", 650]].forEach(([s, x]) => {
    plate(x, 296, 200, 54, 9, 0.95);
    if (s === "Yes" && k > 0) {
      c.strokeStyle = "#ffe28a";
      c.lineWidth = 3;
      c.strokeRect(x - 2, 294, 204, 58);
    }
    inked(s, x + 100, 330, `20px ${SF}`, "#fff", "center");
  });
}

// 1.3-4.6: the World Map, the "???" tab, the place
function travel(t) {
  const era = t < 2.8 ? "Present" : "???";
  c.drawImage(t < 2.8 ? worldMap : outside, 0, 0);
  if (t < 2.8) {
    place(360, 280, "Mossbrook", t);
    place(830, 220, "Cinder Pass", t);
    place(760, 420, "Gull Harbor", t);
  } else {
    place(820, 260, "Spacetime Rift", t);
    place(380, 300, "Silent Archive", t);
  }
  tabs(era);
  tap(740, 96, seg(t, 2.45, 2.85));
  tap(820, 260, seg(t, 3.7, 4.1));
  if (t > 4.1) ask(t, seg(t, 4.55, 4.9));
  tap(750, 323, seg(t, 4.55, 4.95));
}
// 5.2-9.6: the rift; the door is a short walk to the left
function rift(t) {
  const w = seg(t, 5.8, 7.6),
    k = 320 * (1 - w);
  world(k, t);
  const door = 250 - (k - 0) * 1 + 80;
  c.save();
  c.translate(door, 0);
  c.globalCompositeOperation = "lighter";
  c.fillStyle = rg(c, 0, 350, 170, [0, "rgba(190,150,255,.95)"], [0.5, "rgba(120,80,220,.45)"], [1, "rgba(80,40,200,0)"]);
  c.fillRect(-180, 160, 360, 340);
  c.globalCompositeOperation = "source-over";
  c.strokeStyle = "#cbb8ff";
  c.lineWidth = 9;
  c.beginPath();
  c.moveTo(-70, 490);
  c.lineTo(-70, 330);
  c.arc(0, 330, 70, Math.PI, 0);
  c.lineTo(70, 490);
  c.stroke();
  c.restore();
  if (w >= 1) bang(door, 232, t);
  party(470 + 300 * (1 - w), t, w > 0 && w < 1 ? 1 : 0, -1);
  c.fillStyle = "rgba(60,20,110,.22)";
  c.fillRect(0, 0, W, H);
  c.drawImage(vig, 0, 0);
  hud();
  tap(door, 232, seg(t, 8.1, 8.5));
}
// 9-13.4: the door's own map
function doors(t) {
  c.drawImage(doorMap, 0, 0);
  const present = t > 10.1;
  if (present) {
    place(360, 280, "Frostveil Hollow", t);
    place(830, 220, "Amber Vault", t);
    place(760, 420, "Thorn Keep", t);
  }
  tabs(present ? "Present" : "Future");
  tap(400, 96, seg(t, 9.75, 10.15));
  tap(360, 280, seg(t, 11.6, 12));
}
// 12.1 on: the dungeon's panel
function panel(t) {
  doors(t);
  c.fillStyle = "rgba(4,8,24,.6)";
  c.fillRect(0, 0, W, H);
  plate(340, 130, 600, 320, 12, 0.97);
  inked("Frostveil Hollow", W / 2, 190, `30px ${SF}`, "#f6f3e8", "center");
  crystal(c, W / 2, 300, 80, 44, 0, 1);
  [["Hard", 390], ["Very Hard", 670]].forEach(([s, x]) => {
    plate(x, 340, 220, 70, 9, 0.95);
    inked(s, x + 110, 383, `22px ${SF}`, "#fff", "center");
  });
}

const LOG = [
  [1.1, "teleport: opening the world map"],
  [1.8, "teleport: on the world map: ???"],
  [3.0, "teleport: looking for Spacetime Rift on Illusion World"],
  [4.0, "teleport: travelling to Spacetime Rift"],
  [5.4, "Going to the Another Dungeon door (Spacetime Rift)"],
  [9.6, "Door map: Present tab"],
  [11.2, "Door map: Frostveil Hollow's panel"],
];
const CAPTIONS = [
  [0, "Every dungeon macro walks to its door by itself"],
  [1.3, "Travels by the World Map"],
  [5.2, "Walks to the Another Dungeon door"],
  [9, "Picks the dungeon on the door's map"],
  [12.1, "Stops with the dungeon's panel open"],
];
const CUTS = [1.3, 5.2, 9];
const last = (list, t) => list.filter(([a]) => t >= a).pop();

window.frame = (t) => {
  if (t < 1.3) {
    c.drawImage(village, 0, 0);
    party(560, t, 0);
    c.drawImage(vig, 0, 0);
    hud();
  } else if (t < 5.2) travel(t);
  else if (t < 9) rift(t);
  else if (t < 12.1) doors(t);
  else panel(t);
  for (const cut of CUTS) {
    const fl = 1 - Math.abs(t - cut) / 0.18;
    if (fl > 0) {
      c.fillStyle = `rgba(2,4,12,${fl})`;
      c.fillRect(0, 0, W, H);
    }
  }
  const run = t > 1.1 && t < 13.6;
  controls(t, {
    state: run ? "running" : null,
    open: 1 - ez(seg(t, 1.0, 1.3)) + ez(seg(t, 13.6, 13.9)),
    macro: MACRO,
    playing: run,
  });
  tap(CX, buttonY(0), seg(t, 0.65, 1.1));
  if (run) logLine((last(LOG, t) || [0, ""])[1]);
  if (t < 13.6) caption(last(CAPTIONS, t)[1]);
  outcome(seg(t, 13.7, 14.1), "Another Macro", "Dungeon door finished (38s)", [
    "Result: at Frostveil Hollow's door panel",
    "Time went to: walking 14s; world map 11s",
  ]);
};
