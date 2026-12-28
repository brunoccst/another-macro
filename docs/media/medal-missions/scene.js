// The medal mission demo: a pass is bought, the mission is read, the medals are found, four keepers are greeted and
// the exit is taken. The theater, its people and items are made up. The log lines are the app's own words. Filmed
// by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 28, stills: [3.4, 9.0, 13.6, 19.6] };

const stage = lay(W, H, (g) => {
  g.fillStyle = lg(g, 0, 0, 0, 420, [0, "#1a0d2e"], [1, "#5a2c55"]);
  g.fillRect(0, 0, W, H);
  for (let i = 0; i < 14; i++) {
    const x = i * 98 - 20;
    g.fillStyle = lg(g, x, 0, x + 98, 0, [0, "#4a0f22"], [0.5, "#a02b45"], [1, "#4a0f22"]);
    g.beginPath();
    g.moveTo(x, 0);
    g.lineTo(x + 98, 0);
    g.quadraticCurveTo(x + 50, 120, x + 98, i < 3 || i > 10 ? 420 : 90);
    g.lineTo(x, i < 3 || i > 10 ? 420 : 90);
    g.fill();
  }
  g.fillStyle = lg(g, 0, 400, 0, H, [0, "#b9844f"], [1, "#3d2318"]);
  g.fillRect(0, 400, W, H - 400);
  g.strokeStyle = "rgba(40,20,10,.45)";
  g.lineWidth = 2;
  for (let x = -600; x < W + 600; x += 110) {
    g.beginPath();
    g.moveTo(W / 2 + (x - W / 2) * 0.5, 400);
    g.lineTo(x, H);
    g.stroke();
  }
});
function room(px, t, walk, dir = 1, name = "") {
  c.drawImage(stage, 0, 0);
  party(px, t, walk, dir);
  c.drawImage(vig, 0, 0);
  hud();
  inked(name, W - 30, H - 70, `24px ${SF}`, "#ffe9c8", "right");
}
// 1.4-7: the hall, the pass bought from the stall, then the way through
function hall(t) {
  const u = t - 1.4;
  room(u < 1.3 ? 360 + 300 * ez(u / 1.3) : 660, t, u < 1.3 ? 1 : 0, 1, "Theater Hall");
  if (u > 1.3 && u < 1.9) {
    bang(760, 370, t);
    tap(760, 370, seg(u, 1.4, 1.85));
  }
  if (u > 1.9 && u < 4) {
    dialog("Medal shop", ["Keeper's Pass: 10 Theater Medals", "Held: 24"], [
      [420, 200, "Exchange", u > 2.9],
      [660, 200, "Cancel", false],
    ]);
    tap(520, 351, seg(u, 3.0, 3.5));
  }
  if (u > 4.1) dialog("Portal", ["Which act will you watch?"], [[540, 200, "Yes", u > 4.8]]);
  tap(640, 351, seg(u, 4.9, 5.4));
}
// 7-10: the mission book
function book(t) {
  room(520, t, 0, 1, "Workshop");
  dialog("Mission", ["Find Theater Medals", "Total: 0/3"], [[540, 200, "OK", t > 8.9]]);
  tap(640, 351, seg(t, 9.0, 9.5));
}
// the area map with its three medal stars; [n] of them taken
function areaMap(n, hi) {
  c.fillStyle = "#0f1730";
  c.fillRect(0, 0, W, H);
  plate(200, 80, 880, 430, 12, 0.96);
  inked("Area map: Workshop", W / 2, 118, `22px ${SF}`, "#f6f3e8", "center");
  c.strokeStyle = "#8fa4d0";
  c.lineWidth = 26;
  c.lineJoin = "round";
  c.beginPath();
  c.moveTo(280, 420);
  c.lineTo(470, 420);
  c.lineTo(470, 240);
  c.lineTo(800, 240);
  c.lineTo(800, 380);
  c.lineTo(1000, 380);
  c.stroke();
  MEDALS.forEach(([x, y], i) => {
    if (i < n) return;
    c.fillStyle = i === hi ? "#ffe28a" : "#6fc3ff";
    c.beginPath();
    for (let k = 0; k < 10; k++) {
      const a = -Math.PI / 2 + (k * Math.PI) / 5,
        r = k % 2 ? 9 : 22;
      c[k ? "lineTo" : "moveTo"](x + Math.cos(a) * r, y + Math.sin(a) * r);
    }
    c.fill();
  });
}
const MEDALS = [
  [470, 320],
  [660, 240],
  [950, 380],
];
function medals(t) {
  // one look at the map, then each spot walked to
  if (t < 11.6) return areaMap(0, -1);
  const n = Math.min(2, Math.floor((t - 11.6) / 1.9)),
    u = t - 11.6 - n * 1.9;
  const dir = n === 1 ? -1 : 1;
  room(640 + dir * (-330 + 250 * ez(u / 1.1)), t, u < 1.1 ? 1 : 0, dir, "Workshop");
  if (u < 1.35) {
    c.globalCompositeOperation = "lighter";
    disc(640 + dir * 40, PARTY_Y - 30, 10 + Math.sin(t * 12) * 4, "rgba(120,200,255,.95)");
    c.globalCompositeOperation = "source-over";
  }
  tap(640 + dir * 40, PARTY_Y - 30, seg(u, 1.1, 1.5));
  if (u > 1.35) {
    plate(W / 2 - 190, 110, 380, 54);
    inked(`Theater Medal  ${n + 1}/3`, W / 2, 145, `22px ${SF}`, "#ffe9a8", "center");
  }
}
// 17.3-22: the four keepers on the way to the exit door
function keepers(t) {
  const u = t - 17.3,
    at = [380, 560, 740, 920];
  const px = 200 + 830 * ez(u / 4.2);
  c.drawImage(stage, 0, 0);
  // the exit door
  c.fillStyle = "#2a160e";
  c.fillRect(1130, 260, 90, 190);
  c.strokeStyle = "#e8c46a";
  c.lineWidth = 4;
  c.strokeRect(1130, 260, 90, 190);
  at.forEach((x, i) => {
    fighter(x, 450, P[(i + 1) % 4], 0, 0, 0.8);
    if (px < x - 20) bang(x, 330, t);
  });
  party(px, t, u < 4.2 ? 1 : 0);
  c.drawImage(vig, 0, 0);
  hud();
  inked("Workshop", W - 30, H - 70, `24px ${SF}`, "#ffe9c8", "right");
}

window.frame = (t) => {
  if (t < 1.4) fieldTown(t);
  else if (t < 7) hall(t);
  else if (t < 9.9) book(t);
  else if (t < 17.3) medals(t);
  else keepers(t);
  cuts(t, [1.4, 7, 9.9, 11.6, 17.3]);
  running(t, {
    macro: "puppet-theater",
    end: 22,
    log: [
      [1.3, "Map 1: Theater Hall"],
      [3.3, "shop: Keeper's Pass exchanged for Theater Medals"],
      [7.1, "Map 2: Workshop"],
      [9.9, "Map 3: reading which medal spots are active (one look)"],
      [11.6, "Map 3: fixed walk to medal spot 1 of 3"],
      [13.5, "Map 3: fixed walk to medal spot 2 of 3"],
      [15.4, "Map 3: fixed walk to medal spot 3 of 3"],
      [17.3, "Map 4: walking to Keeper stop (4 keepers)"],
      [21.5, "Map 4: walking to the exit door (fixed path)"],
    ],
    captions: [
      [0, "toto-theater-world: the medal missions first"],
      [2.9, "Buys the run's pass with medals, after reading its price"],
      [7, "Reads the mission"],
      [9.9, "One look at the area map, then fixed walks"],
      [17.3, "Then the four keepers and the exit"],
    ],
    title: "Puppet theater finished (4m 36s)",
    lines: [
      "Result: done; keepers greeted: 4 of 4",
      "Theater Medals spent: Keeper's Pass for 10",
      "Counted: medals 3, keepers 4",
    ],
  });
};
