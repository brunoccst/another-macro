// The battles demo: a party is picked by its number, then each battle is fought with a skill per slot. The enemy,
// the party and the cave are made up. The log lines and end messages are the app's own words. Filmed by
// macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 26, stills: [4.6, 9.9, 19.7, 23.4] };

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
// a battle that starts at [a]: slot 1's skill picked from its list by a + 2, the blows from a + 3.4, won at a + 5.2
function fight(t, a, force) {
  const u = t - a,
    hit = fade(u, 3.6, 4.9, 0.1),
    die = seg(u, 4.8, 5.4);
  world(0, 0);
  golem(900, PARTY_Y + 10, 1.05, hit, die, t);
  for (let i = 3; i >= 0; i--) {
    const go = fade(u, 3.3 + i * 0.25, 4.1 + i * 0.25, 0.25);
    fighter(470 - i * 90 + go * 270, PARTY_Y + (i % 2 ? 9 : -5), P[i], t * 9, go > 0 && go < 1 ? 1 : 0, 1.08, go === 1 ? seg(u, 3.55 + i * 0.25, 3.85 + i * 0.25) : 0);
  }
  c.drawImage(vig, 0, 0);
  // the enemy's life
  plate(760, 90, 280, 22, 8, 0.9);
  c.fillStyle = "#d8564a";
  c.fillRect(764, 94, 272 * cl(1 - (u - 3.6) / 1.2), 14);
  // Another Force is started in place of Attack
  commandScreen(u - 0.3, 3, !force);
  if (force) {
    // the Another Force bar, full enough to start; while it runs, each marked character's skill is tapped
    plate(150, 90, 310, 30, 10, 0.9);
    c.fillStyle = "#59c9ff";
    c.fillRect(155, 95, 300 * cl(u < 3.3 ? u / 1.2 : 1 - (u - 3.3) / 2), 20);
    inked("Another Force", 305, 142, `17px ${SF}`, "#9fe0ff", "center");
    tap(305, 105, seg(u, 2.65, 3.1));
    const k = seg(u, 3.2, 3.35) * (1 - seg(u, 5.0, 5.2));
    if (k > 0) {
      // slot 1 repeats its skill, the others (auto) the normal attack
      const slot = Math.max(0, Math.floor((u - 3.3) / 0.45)) % 4, box = slot ? 0 : 3;
      c.save();
      c.globalAlpha = k;
      commandBar(slot, 3);
      skillRow(1, box, PORTRAIT_X[slot]);
      c.restore();
      for (let n = 0.3; n < 1; n += 0.4) tap(SKILL_X[box], SKILL_Y, seg((u - 3.3) % 0.45, n - 0.3, n));
    }
  }
  if (u > 5.3) {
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
  else if (t < 14.6) fight(t, 8.4, false);
  else if (t < 16) cave(t, 14.6, 16);
  else if (t < 22.2) fight(t, 16, true);
  else cave(t, 22.2, 26);
  cuts(t, [1.3, 5.6, 8.4, 14.6, 16, 22.2]);
  running(t, {
    macro: "pick-party",
    again: [[5.9, "grind-battles"]],
    end: 22.6,
    log: [
      [1.3, "Party: picking party 3"],
      [8.8, "Battle: skills 1:3 2:auto 3:auto 4:auto"],
      [19.0, "Battle: Another Force"],
    ],
    captions: [
      [0, "pick-party: a party by its number in the game's list"],
      [5.6, "grind-battles walks back and forth"],
      [8.4, "Each slot uses the skill you set"],
      [16, "Another Force, when you switch it on"],
    ],
    title: "Grind battles finished (1m 04s)",
    lines: ["Result: 2 battles done", "Got: nothing read", "Counted: battles 2"],
  });
};
