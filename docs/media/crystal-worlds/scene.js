// The side dimension demo: after a white key, every chest and paw stamp of each world is taken, and the run stops
// before the free book in the last world. Worlds, people and items are made up. The log lines are the app's own
// words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 27, stills: [3.0, 8.2, 14.4, 25.0] };

const TINT = ["rgba(150,90,255,.42)", "rgba(40,210,150,.38)", "rgba(255,120,90,.38)"];
// a way on: a ring of light on the floor
function portal(x, t) {
  c.save();
  c.translate(x, PARTY_Y - 70);
  c.globalCompositeOperation = "lighter";
  for (let i = 0; i < 4; i++) {
    c.strokeStyle = `rgba(150,230,255,${0.75 - i * 0.16})`;
    c.lineWidth = 6 - i;
    c.beginPath();
    c.ellipse(0, 0, 40 + i * 12 + Math.sin(t * 5 + i) * 3, 78 + i * 14, 0, 0, 7);
    c.stroke();
  }
  c.restore();
}
function paw(x, y) {
  c.fillStyle = "#ffd9a0";
  disc(x, y, 17, "#ffd9a0");
  for (const [dx, dy] of [
    [-20, -18],
    [-7, -28],
    [8, -28],
    [21, -18],
  ])
    disc(x + dx, y + dy, 7, "#ffd9a0");
}
function got(s, u) {
  const k = fade(u, 0, 1.7, 0.2);
  if (k <= 0) return;
  c.save();
  c.globalAlpha = k;
  plate(W / 2 - 190, 110, 380, 54);
  inked(s, W / 2, 145, `22px ${SF}`, "#ffe9a8", "center");
  c.restore();
}
// world n, entered at a: chest tapped at a+1.8, paw stamp at a+3.6 (worlds 1 and 2), then the way on
function level(t, a, n, item) {
  const u = t - a,
    stamp = n < 2;
  const px = u < 1.5 ? 180 + 250 * ez(u / 1.5) : u < 2.6 ? 430 : u < 3.5 ? 430 + 230 * ez((u - 2.6) / 0.9) : u < 4.6 ? 660 : 660 + 370 * ez((u - 4.6) / 1.2);
  world(n * 90, t);
  c.fillStyle = TINT[n];
  c.fillRect(0, 0, W, H);
  chest(560, PARTY_Y + 4, seg(u, 1.95, 2.3));
  if (stamp) {
    if (u < 3.9) cat(790, PARTY_Y + 6, t);
    else paw(775, PARTY_Y - 20);
  }
  if (n < 2) portal(1090, t);
  if (u > 1.4 && u < 1.95) bang(560, 385, t);
  if (stamp && u > 3.4 && u < 3.9) bang(760, 385, t);
  party(px, t, (u < 1.5 || (u > 2.6 && u < 3.5) || (u > 4.6 && u < 5.8) ? 1 : 0));
  c.drawImage(vig, 0, 0);
  hud();
  tap(560, 385, seg(u, 1.6, 2.0));
  if (stamp) tap(760, 385, seg(u, 3.55, 3.95));
  got(item, u - 2.2);
  got("Paw stamp", stamp ? u - 4.0 : -1);
  inked(n < 2 ? `World ${n + 1}` : "Last World", W - 30, H - 70, `24px ${SF}`, "#fff", "right");
}
// the storyteller of the last world, left alone
function keeper(t, a) {
  level(Math.min(t, a + 3.3), a, 2, "Sage Scroll ×1");
  if (t > a + 3.3) {
    fighter(900, PARTY_Y, P[3], 0, 0, 1.15);
    bang(900, 340, t);
  }
}

window.frame = (t) => {
  if (t < 1.4) fieldTown(t);
  else if (t < 7.4) level(t, 1.4, 0, "Moon Shard ×1");
  else if (t < 13.4) level(t, 7.4, 1, "Star Candy ×3");
  else keeper(t, 13.4);
  cuts(t, [1.4, 7.4, 13.4]);
  running(t, {
    macro: "prism-dimension",
    end: 20,
    log: [
      [1.3, "Entering the Prism Dimension"],
      [2.4, "Prism Dimension: world 1, fixed route"],
      [5.9, "World 1: taking the way on"],
      [7.5, "Prism Dimension: world 2, fixed route"],
      [11.9, "World 2: taking the way on"],
      [13.5, "Prism Dimension: world 3, fixed route"],
      [17.0, "Last World: the storyteller is left for you"],
    ],
    captions: [
      [0, "phantom-crystal: the side dimension a White Key opens"],
      [2.4, "Each world has its own stored route"],
      [7.4, "Every chest and paw stamp, then the way on"],
      [16.8, "It stops before the free book: you choose it"],
    ],
    title: "Prism dimension finished (3m 12s)",
    lines: [
      "Result: Last World: chests taken; the choice is yours",
      "Got: Moon Shard, Star Candy ×3, Sage Scroll",
      "Counted: chests 3, paw stamps 2, worlds 3",
    ],
  });
};
