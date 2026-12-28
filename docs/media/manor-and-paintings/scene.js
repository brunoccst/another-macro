// The demo of two dungeons with rules of their own: a ruined manor whose exit asks for something first, and a
// painting that is entered for its sparkles, chest and boss. All of it is made up. The log lines are the app's own
// words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 32, stills: [5.0, 9.6, 17.4, 24.0] };

const hallway = lay(W, H, (g) => {
  g.fillStyle = lg(g, 0, 0, 0, 420, [0, "#111826"], [1, "#4a5a66"]);
  g.fillRect(0, 0, W, H);
  const r = rng(43);
  for (let i = 0; i < 8; i++) {
    const x = i * 175 - 30;
    g.fillStyle = lg(g, x, 0, x + 54, 0, [0, "#2a3340"], [0.45, "#8d9aa2"], [1, "#252d39"]);
    g.fillRect(x, 60 + (i % 3 ? 0 : 90) * r(), 54, 360);
    g.fillRect(x - 10, 380, 74, 24);
  }
  g.fillStyle = lg(g, 0, 400, 0, H, [0, "#6a6f6a"], [1, "#1c201f"]);
  g.fillRect(0, 400, W, H - 400);
  g.strokeStyle = "rgba(10,14,14,.45)";
  g.lineWidth = 2;
  for (let y = 410, row = 0; y < H; y += 26 + row * 6, row++)
    for (let x = -((row % 2) * 50); x < W; x += 100 + row * 16) g.strokeRect(x, y, 100 + row * 16, 26 + row * 6);
});
function room(px, t, walk, name, dir = 1, things) {
  c.drawImage(hallway, 0, 0);
  if (things) things();
  party(px, t, walk, dir);
  c.drawImage(vig, 0, 0);
  hud();
  inked(name, W - 30, H - 70, `24px ${SF}`, "#e8eef4", "right");
}
function door(x) {
  c.fillStyle = "#1a1410";
  c.beginPath();
  c.roundRect(x - 55, 240, 110, 200, [55, 55, 0, 0]);
  c.fill();
  c.strokeStyle = "#c9a85e";
  c.lineWidth = 4;
  c.stroke();
}
// the manor: 1.4 the exit's inscription, 6 two chests, 12 the treasure room, then out
function manor(t) {
  if (t < 6) {
    const u = t - 1.4;
    room(200 + 500 * ez(u / 1.6), t, u < 1.6 ? 1 : 0, "Manor: exit hall", 1, () => door(880));
    if (u > 2) dialog("Inscription", ["Only the one who holds", "both seals may pass."], [[540, 200, "OK", u > 3.4]]);
    tap(640, 351, seg(u, 3.6, 4.1));
  } else if (t < 12) {
    const u = t - 6;
    const px = u < 1.5 ? 220 + 250 * ez(u / 1.5) : u < 3 ? 470 : u < 4.4 ? 470 + 380 * ez((u - 3) / 1.4) : 850;
    room(px, t, u < 1.5 || (u > 3 && u < 4.4) ? 1 : 0, "Manor: the outer ring", 1, () => {
      chest(590, PARTY_Y + 4, seg(u, 2.0, 2.35));
      chest(970, PARTY_Y + 4, seg(u, 5.0, 5.35));
    });
    if (u > 1.5 && u < 2.0) bang(590, 385, t);
    if (u > 4.4 && u < 5.0) bang(970, 385, t);
    tap(590, 385, seg(u, 1.65, 2.05));
    tap(970, 385, seg(u, 4.65, 5.05));
  } else {
    const u = t - 12;
    room(260 + 320 * ez(u / 1.3), t, u < 1.3 ? 1 : 0, u < 3.4 ? "Manor: treasure room" : "Manor: the exit", 1, () => {
      if (u < 3.4) [760, 880, 1000].forEach((x, i) => chest(x, PARTY_Y + 4, seg(u, 1.6 + i * 0.4, 1.9 + i * 0.4)));
      else door(880);
    });
  }
}
// the painting: 16.2 the gallery, 18.4 inside it
function gallery(t) {
  const u = t - 16.2;
  room(200 + 260 * ez(u / 1.2), t, u < 1.2 ? 1 : 0, "Atelier", 1, () => {
    c.fillStyle = "#c9a85e";
    c.fillRect(640, 130, 320, 250);
    c.fillStyle = lg(c, 0, 145, 0, 365, [0, "#20306a"], [0.6, "#b9607e"], [1, "#e8b070"]);
    c.fillRect(656, 146, 288, 218);
    disc(860, 200, 26, "#ffe9b0");
    inked("Evening Harbor", 800, 412, `20px ${SF}`, "#fff", "center");
  });
  if (u > 1.2) {
    bang(800, 100, t);
    tap(800, 100, seg(u, 1.5, 2.0));
  }
}
const SPARKS = [380, 560, 740];
function painted(t) {
  const u = t - 18.4;
  const px = 200 + 560 * ez(u / 3.6);
  world(0, 0);
  c.fillStyle = "rgba(255,120,130,.34)";
  c.fillRect(0, 0, W, H);
  c.globalCompositeOperation = "lighter";
  for (const x of SPARKS)
    if (px < x - 30) {
      const k = 0.6 + 0.4 * Math.sin(t * 9 + x);
      disc(x, PARTY_Y - 30, 7 * k + 3, "rgba(255,240,160,.95)");
      disc(x, PARTY_Y - 30, 20 * k, "rgba(255,220,120,.25)");
    }
  c.globalCompositeOperation = "source-over";
  chest(900, PARTY_Y + 4, seg(u, 4.3, 4.6));
  if (u > 3.6 && u < 4.3) bang(900, 385, t);
  party(px, t, u < 3.6 ? 1 : 0);
  c.drawImage(vig, 0, 0);
  hud();
  tap(900, 385, seg(u, 3.9, 4.35));
  inked("Evening Harbor", W - 30, H - 70, `24px ${SF}`, "#ffe9c8", "right");
}
function boss(t) {
  const u = t - 23.6,
    die = seg(u, 1.6, 2.3);
  world(0, 0);
  c.fillStyle = "rgba(255,120,130,.34)";
  c.fillRect(0, 0, W, H);
  golem(900, PARTY_Y + 10, 1.15, fade(u, 0.4, 1.8, 0.1), die, t);
  for (let i = 3; i >= 0; i--) {
    const go = fade(u, 0.2 + i * 0.25, 1.0 + i * 0.25, 0.25);
    fighter(470 - i * 90 + go * 270, PARTY_Y + (i % 2 ? 9 : -5), P[i], t * 9, go > 0 && go < 1 ? 1 : 0, 1.08, go === 1 ? seg(u, 0.45 + i * 0.25, 0.75 + i * 0.25) : 0);
  }
  c.drawImage(vig, 0, 0);
  if (u > 2.2) {
    plate(W / 2 - 180, 160, 360, 74);
    inked("Battle won", W / 2, 208, `28px ${SF}`, "#ffe9a8", "center");
  }
}

window.frame = (t) => {
  if (t < 1.4) fieldTown(t);
  else if (t < 16.2) manor(t);
  else if (t < 18.4) gallery(t);
  else if (t < 23.6) painted(t);
  else boss(t);
  cuts(t, [1.4, 6, 12, 15.4, 16.2, 18.4, 23.6]);
  running(t, {
    macro: "sunken-manor",
    again: [[16.6, "painted-halls"]],
    end: 26.6,
    log: [
      [1.3, "Looking for the exit's inscription"],
      [3.5, "Inscription: Only the one who holds both seals may pass."],
      [6.0, "Map 1: chest 1/2"],
      [9.1, "Map 1: chest 2/2"],
      [12.0, "Opening the Treasure Room"],
      [13.6, "Taking the Treasure Room's chests"],
      [15.4, "Leaving by the exit door"],
      [17.0, "Looking for the painting"],
      [19.0, "Map 1: sparkle at (0.412, 0.730)"],
      [22.0, "Map 1: chest 1/1"],
      [23.6, "Map 2: boss 1/1"],
    ],
    captions: [
      [0, "ruins-of-rucyana reads what the exit asks for"],
      [6, "Then every outer chest, in a stored order"],
      [12, "The Treasure Room, then out by the exit"],
      [16.2, "homes-lost-atelier: into a painting"],
      [18.4, "Every sparkle, the chest, then the boss"],
    ],
    title: "Painted halls finished (2m 48s)",
    lines: ["Result: chests 1/1, battles 1; sparkles 3", "Got: Silver Bell ×1, Frost Ore ×2", "Counted: chests 1, sparkles 3, battles 1"],
  });
};
