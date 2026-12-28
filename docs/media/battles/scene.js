// The battles demo: a party is picked by its number, then each battle is fought with a skill per slot. The enemy,
// the party and the cave are made up. The log lines and end messages are the app's own words. Filmed by
// macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 24, stills: [4.6, 11.0, 17.3, 21.4] };

// 1.3-6.2: Menu → Party, the arrows until party 3 is in front
function parties(t) {
  const n = t < 3.6 ? 1 : t < 4.4 ? 2 : 3;
  fieldTown(t);
  panel(240, 80, 800, 430, "Organize Party");
  for (let i = 0; i < 4; i++) {
    const x = 340 + i * 160;
    plate(x, 140, 130, 270, 10, 0.9);
    fighter(x + 65, 370, P[(i + n - 1) % 4], 0, 0, 1.25);
  }
  inked("◀", 280, 290, `40px ${SN}`, "#ffe28a", "center");
  inked("▶", 1000, 290, `40px ${SN}`, "#ffe28a", "center");
  for (let i = 1; i <= 5; i++) {
    c.strokeStyle = c.fillStyle = "#e9eefc";
    c.lineWidth = 3;
    c.beginPath();
    c.arc(560 + i * 27, 440, 8, 0, 7);
    i === n ? c.stroke() : c.fill();
  }
  inked(`Party ${n}`, W / 2, 486, `bold 22px ${SF}`, "#fff", "center");
  tap(1000, 278, seg(t, 3.2, 3.6));
  tap(1000, 278, seg(t, 4.0, 4.4));
}
// a battle that starts at [a]: the skill chosen at a + 1.6, the blows from a + 2.4, won at a + 4.2
function fight(t, a, force) {
  const u = t - a,
    hit = fade(u, 2.6, 3.9, 0.1),
    die = seg(u, 3.8, 4.4);
  world(0, 0);
  golem(900, PARTY_Y + 10, 1.05, hit, die, t);
  for (let i = 3; i >= 0; i--) {
    const go = fade(u, 2.3 + i * 0.25, 3.1 + i * 0.25, 0.25);
    fighter(470 - i * 90 + go * 270, PARTY_Y + (i % 2 ? 9 : -5), P[i], t * 9, go > 0 && go < 1 ? 1 : 0, 1.08, go === 1 ? seg(u, 2.55 + i * 0.25, 2.85 + i * 0.25) : 0);
  }
  c.drawImage(vig, 0, 0);
  // the enemy's life
  plate(760, 90, 280, 22, 8, 0.9);
  c.fillStyle = "#d8564a";
  c.fillRect(764, 94, 272 * cl(1 - (u - 2.6) / 1.2), 14);
  if (u < 2.3) {
    ["Skill 3", "Attack", "Attack", "Attack"].forEach((s, i) => {
      button(150 + i * 190, 100, 170, s, i === 0 && u > 1.1);
      inked("slot " + (i + 1), 235 + i * 190, 176, `15px ${SN}`, "#c9d4ea", "center");
    });
    button(980, 470, 160, "Attack", u > 1.8);
    tap(235, 125, seg(u, 1.1, 1.55));
    tap(1060, 495, seg(u, 1.85, 2.3));
  }
  if (force) {
    // the Another Force bar, full enough to start
    plate(150, 210, 310, 30, 10, 0.9);
    c.fillStyle = "#59c9ff";
    c.fillRect(155, 215, 300 * cl(u < 2.3 ? u / 1.2 : 1 - (u - 2.3) / 1.8), 20);
    inked("Another Force", 305, 262, `17px ${SF}`, "#9fe0ff", "center");
    tap(305, 225, seg(u, 1.8, 2.25));
  }
  if (u > 4.3) {
    plate(W / 2 - 180, 160, 360, 74);
    inked("Battle won", W / 2, 208, `28px ${SF}`, "#ffe9a8", "center");
  }
}
function cave(t, a, b) {
  const q = seg(t, a, b);
  world(0, 0);
  party(400 + 120 * Math.sin(q * Math.PI), t, 1, q < 0.5 ? 1 : -1);
  c.drawImage(front, 0, 0);
  c.drawImage(vig, 0, 0);
  hud();
}

window.frame = (t) => {
  if (t < 1.3) fieldTown(t);
  else if (t < 5.6) parties(t);
  else if (t < 8.4) cave(t, 5.6, 8.4);
  else if (t < 13.6) fight(t, 8.4, false);
  else if (t < 15) cave(t, 13.6, 15);
  else if (t < 20.2) fight(t, 15, true);
  else cave(t, 20.2, 24);
  cuts(t, [1.3, 5.6, 8.4, 13.6, 15, 20.2]);
  running(t, {
    macro: "pick-party",
    again: [[5.9, "grind-battles"]],
    end: 20.6,
    log: [
      [1.3, "Party: picking party 3"],
      [9.5, "Battle: skills 1:3 2:auto 3:auto 4:auto"],
      [16.8, "Battle: Another Force"],
    ],
    captions: [
      [0, "pick-party: a party by its number in the game's list"],
      [5.6, "grind-battles walks back and forth"],
      [8.4, "Each slot uses the skill you set"],
      [15, "Another Force, when you switch it on"],
    ],
    title: "Grind battles finished (1m 04s)",
    lines: ["Result: 2 battles done", "Got: nothing read", "Counted: battles 2"],
  });
};
