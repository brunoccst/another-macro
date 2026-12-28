// The daily routine demo: frame(t) draws the picture at t seconds. Every place, character, cat and item is made up.
// The log lines and the end message are the app's own words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 19, stills: [2.7, 5.2, 8.0, 17.5] };

const RUN = "daily-routine";
const PARTY_Y = 492;

function party(px, t, walk) {
  for (let i = 3; i >= 0; i--) fighter(px - i * 64, PARTY_Y + (i % 2 ? 7 : -3), P[i], t * 9.5 + i * 1.1, walk, 1.06);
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

// 1.3-3.6: the title screen, then the login bonus and its commercial
function start(t) {
  c.drawImage(town, 0, 0);
  c.fillStyle = "rgba(8,10,34,.45)";
  c.fillRect(0, 0, W, H);
  if (t < 2.1) {
    inked("Starlit Chronicle", W / 2, 200, `bold 58px ${SF}`, "#fff3d0", "center");
    inked("Tap to continue", W / 2, 420, `22px ${SF}`, "#fff", "center");
    tap(W / 2, 410, seg(t, 1.7, 2.1));
  } else {
    panel(390, 150, 500, 250, "Login Bonus");
    inked("Watch a video to get more", W / 2, 240, `19px ${SN}`, "#cfdcf7", "center");
    button(430, 310, 200, "Don't Watch", false);
    button(650, 310, 200, "Watch Video", t > 2.8);
    tap(750, 335, seg(t, 2.8, 3.2));
  }
}
// 3.6-6.6: the dungeon
function dungeon(t) {
  const walk = t < 4.9 ? 1 : 0;
  const k = 250 * seg(t, 3.6, 4.9);
  world(k, t);
  const x = 930 - k,
    open = ez(seg(t, 5.0, 5.35));
  chest(x, PARTY_Y - 12, open);
  if (!open) bang(x, PARTY_Y - 100, t);
  party(520, t, walk);
  c.drawImage(front, -k * 1.3, 0);
  snow(t, k);
  c.drawImage(vig, 0, 0);
  inked("Frostveil Hollow", 34, 52, `30px ${SF}`, "#f6f3e8");
  hud();
  tap(x, PARTY_Y - 100, seg(t, 4.7, 5.05));
  if (t > 5.4) {
    plate(W / 2 - 210, 150, 420, 74);
    inked("Obtained", W / 2, 178, `17px ${SF}`, "#d9cda3", "center");
    inked("Frost Ore ×2", W / 2, 209, `25px ${SF}`, "#fff", "center");
  }
}
// 6.6-8.8: the menu's commercials, one chest per group
function ads(t) {
  fieldTown(t);
  panel(300, 90, 680, 390, "Video Rewards");
  const done = t < 7.4 ? 0 : t < 7.9 ? 1 : t < 8.3 ? 3 : 5;
  for (let i = 0; i < 5; i++) {
    const x = 376 + i * 132;
    c.save();
    c.translate(x, 330);
    c.scale(0.8, 0.8);
    c.translate(-x, -330);
    chest(x, 330, i < done ? 1 : 0);
    c.restore();
    inked(i < done ? "✓" : String(i + 1), x, 368, `bold 22px ${SN}`, i < done ? "#8fe0a8" : "#fff", "center");
  }
  button(540, 400, 200, "Watch Video", t > 6.9 && t < 8.3);
  tap(640, 425, seg(t, 6.95, 7.3));
}
// 8.8-10.4: the shop's one commercial
function shop(t) {
  fieldTown(t);
  panel(260, 80, 760, 420, "Shop");
  const got = t > 9.7;
  for (let i = 0; i < 3; i++) {
    const x = 300 + i * 232;
    plate(x, 170, 210, 250, 10, 0.9);
    crystal(c, x + 105, 320, 90 + i * 16, 46 + i * 8, 0, 1);
    inked(["Small pouch", "Gem chest", "Gem vault"][i], x + 105, 370, `18px ${SF}`, "#fff", "center");
    inked("not touched", x + 105, 400, `14px ${SN}`, "#97a3bc", "center");
  }
  button(286, 100, 90, got ? "✓" : "▶", t > 9.1 && !got);
  tap(331, 125, seg(t, 9.1, 9.5));
  if (got) {
    plate(W / 2 - 250, 440, 500, 48, 9, 0.98);
    inked("You have been rewarded 10 gems", W / 2, 471, `19px ${SF}`, "#ffe9a8", "center");
  }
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
// 10.4-12.4: today's cat
function hunt(t) {
  const q = seg(t, 10.4, 11.5);
  c.drawImage(town, 0, 0);
  cat(890, PARTY_Y + 6, t);
  if (q >= 1) bang(860, PARTY_Y - 100, t);
  party(440 + 290 * q, t, q < 1 ? 1 : 0);
  c.drawImage(vig, 0, 0);
  hud();
  tap(860, PARTY_Y - 100, seg(t, 11.6, 11.95));
  if (t > 11.95) {
    plate(W / 2 - 210, 150, 420, 74);
    inked("Cat found", W / 2, 178, `17px ${SF}`, "#d9cda3", "center");
    inked("Biscuit goes home", W / 2, 209, `25px ${SF}`, "#fff", "center");
  }
}
// 12.4-14.4: the inbox
function inbox(t) {
  fieldTown(t);
  panel(330, 70, 620, 440, "Inbox");
  const opened = Math.floor(cl((t - 12.6) / 0.5, 0, 3));
  ["Login bonus: Star Candy ×1", "Video reward: 10 gems", "Cat thank-you: Silver Bell"].forEach((s, i) => {
    plate(360, 140 + i * 100, 560, 80, 9, 0.92);
    inked(s, 384, 188 + i * 100, `20px ${SF}`);
    inked(i < opened ? "✓" : "New", 892, 188 + i * 100, `bold 20px ${SN}`, i < opened ? "#8fe0a8" : "#ffce5c", "right");
    tap(640, 180 + i * 100, seg(t, 12.6 + i * 0.5 - 0.15, 12.6 + i * 0.5 + 0.15));
  });
}
// 14.4-15.6: the game is closed; the phone's own screen
function home(t) {
  c.fillStyle = lg(c, 0, 0, W, H, [0, "#1c2a52"], [1, "#0b1020"]);
  c.fillRect(0, 0, W, H);
  const colors = ["#c25b45", "#4a69c9", "#3aa0bd", "#b0752f", "#6b4a94", "#2f6b57"];
  colors.forEach((col, i) => {
    c.fillStyle = col;
    c.beginPath();
    c.roundRect(350 + i * 100, 400, 68, 68, 18);
    c.fill();
  });
  inked("18:42", W / 2, 180, `72px ${SN}`, "#eef3ff", "center", 0);
}

/** What the live log shows: the routine's step in front of the running macro's own words. */
const LOG = [
  [1.3, `${RUN} 1/12 · title screen: tapping Continue`],
  [2.1, `${RUN} 1/12 · login-bonus ad: Watch Video (1/3)`],
  [3.6, `${RUN} 3/12 · Map 1: chest 1/1`],
  [6.6, `${RUN} 5/12 · commercial try 1 (0/5 chests)`],
  [7.9, `${RUN} 5/12 · commercial try 3 (3/5 chests)`],
  [8.8, `${RUN} 6/12 · shop commercial try 1/6 (0/3 rewards)`],
  [10.4, `${RUN} 10/12 · cat-scratchbook: Biscuit: following the fixed route to the cat`],
  [11.95, `${RUN} 10/12 · cat-scratchbook: Biscuit: found! (1 found this run)`],
  [12.4, `${RUN} 11/12 · opening inbox item 1`],
  [13.4, `${RUN} 11/12 · opening inbox item 3`],
  [14.4, `${RUN} 12/12 · 'Close the app?': tapping Yes`],
];
const CUTS = [1.3, 3.6, 6.6, 8.8, 10.4, 12.4, 14.4];
const CAPTIONS = [
  [0, "One tap starts the whole daily routine"],
  [1.3, "Opens the game and takes the login bonus"],
  [3.6, "Spends the dungeon keys"],
  [6.6, "Watches the video rewards"],
  [8.8, "Watches the shop's video, buys nothing"],
  [10.4, "Finds today's cat"],
  [12.4, "Claims the inbox"],
  [14.4, "Closes the game and reports"],
];
const last = (list, t) => list.filter(([a]) => t >= a).pop();

window.frame = (t) => {
  if (t < 1.3) fieldTown(t);
  else if (t < 3.6) start(t);
  else if (t < 6.6) dungeon(t);
  else if (t < 8.8) ads(t);
  else if (t < 10.4) shop(t);
  else if (t < 12.4) hunt(t);
  else if (t < 14.4) inbox(t);
  else home(t);
  for (const cut of CUTS) {
    const fl = 1 - Math.abs(t - cut) / 0.18;
    if (fl > 0) {
      c.fillStyle = `rgba(2,4,12,${fl})`;
      c.fillRect(0, 0, W, H);
    }
  }
  const run = t > 1.15 && t < 15.6;
  controls(t, {
    state: run ? "running" : null,
    open: 1 - ez(seg(t, 1.0, 1.3)) + ez(seg(t, 15.6, 15.9)),
    macro: RUN,
    playing: run,
  });
  tap(CX, buttonY(0), seg(t, 0.65, 1.1));
  if (run) logLine((last(LOG, t) || [0, ""])[1]);
  if (t < 15.6) caption(last(CAPTIONS, t)[1]);
  outcome(seg(t, 15.6, 16), "Another Macro", "Daily routine finished (7 step(s), 31m 40s)", [
    "✓ Start game (48s): the game is on and on the field …",
    "✓ Frostveil hollow (24m 05s): 2 run(s), chests 2/2",
    "✓ Daily ads (4m 10s): all of today's commercials …",
    "✓ Shop ad (52s): shop: 1 commercial reward(s) this run …",
    "✓ Cat scratchbook (1m 12s): all cats found today …",
    "✓ Inbox (22s): inbox: 3 item(s) opened",
    "✓ Stop game (11s): the game is off",
    "Skipped (off): Buy weekly keys",
  ]);
};
