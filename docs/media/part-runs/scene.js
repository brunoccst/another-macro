// The part runs demo: one map of a dungeon is run alone, as a dry run, twice. The dungeon is made up.
// The option names, log lines and end message are the app's own words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 24, stills: [3.6, 7.6, 12.4, 22.0] };

const OPTS = [
  ["From", "1", "3", 1.9],
  ["To", "5", "3", 2.6],
  ["Repeat", "1", "2", 3.9],
  ["Dry run", "off", "on", 3.3],
];
function options(t) {
  fieldTown(t);
  panel(340, 90, 600, 400, "frostveil-hollow: options");
  OPTS.forEach(([name, was, now, at], i) => {
    const y = 160 + i * 72,
      set = t >= at + 0.2;
    inked(name, 390, y + 34, `22px ${SF}`);
    button(690, y, 190, set ? now : was, set);
    tap(785, y + 25, seg(t, at, at + 0.4));
  });
}
// one pass: in from the left, a stop at each of the two chests, neither opened
function pass(t, a) {
  const u = t - a,
    px = u < 1.6 ? 260 + 190 * ez(u / 1.6) : u < 2.9 ? 450 : u < 4.5 ? 450 + 370 * ez((u - 2.9) / 1.6) : 820,
    walk = u < 1.6 || (u > 2.9 && u < 4.5) ? 1 : 0;
  world(0, 0);
  chest(600, PARTY_Y + 4, 0);
  chest(970, PARTY_Y + 4, 0);
  if (u > 1.5) bang(600, 385, t);
  if (u > 4.4) bang(970, 385, t);
  party(px, t, walk);
  c.drawImage(front, 0, 0);
  c.drawImage(vig, 0, 0);
  hud();
  for (const [from, x] of [
    [1.7, 600],
    [4.6, 970],
  ])
    if (u > from) {
      plate(x - 62, 300, 124, 40, 9, 0.95);
      inked("not tapped", x, 326, `17px ${SF}`, "#ffe28a", "center");
    }
}
function back(t, a) {
  const u = seg(t, a, a + 1.6);
  world(0, 0);
  chest(600, PARTY_Y + 4, 0);
  chest(970, PARTY_Y + 4, 0);
  party(820 - 560 * ez(u), t, 1, -1);
  c.drawImage(front, 0, 0);
  c.drawImage(vig, 0, 0);
  hud();
}

window.frame = (t) => {
  if (t < 5.2) options(t);
  else if (t < 11) pass(t, 5.2);
  else if (t < 12.8) back(t, 11);
  else if (t < 18.6) pass(t, 12.8);
  else {
    pass(18.6, 12.8);
  }
  cuts(t, [5.2]);
  // the options are set first, then ▶ is tapped
  const run = t - 3.6;
  if (t < 4.2) return caption(t < 1.2 ? "A run can be only some maps of a dungeon" : "Map 3 to map 3, twice, without opening anything");
  running(run, {
    macro: "frostveil-hollow",
    end: 15.6,
    log: [
      [1.6, "Map 3: chest 1/2"],
      [3.3, "dry run: chest 1/2 at (0.470, 0.700): ! seen"],
      [6.2, "dry run: chest 2/2 at (0.760, 0.700): ! seen"],
      [7.4, "Map 3: pass 1/2 done, walking back to the arrival spot"],
      [9.2, "Map 3: chest 1/2"],
      [10.9, "dry run: chest 1/2 at (0.470, 0.700): ! seen"],
      [13.8, "dry run: chest 2/2 at (0.760, 0.700): ! seen"],
      [15, "Map 3: part run done, stopped before the exit"],
    ],
    captions: [
      [0, "From past map 1: no key is spent"],
      [3, "Dry run: walks to each stop and taps no chest"],
      [7.3, "Repeat: walks back and does the map again"],
      [14.6, "Stops on the map, before its exit"],
    ],
    title: "Frostveil hollow finished (48s)",
    lines: ["Result: part run: maps 3-3, pass 2/2, dry run", "Got: nothing read", "Not counted in par times or Statistics"],
  });
};
