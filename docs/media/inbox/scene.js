// The inbox demo: every item not opened yet is opened and its rewards are read. Every item is made up.
// The log lines and the end message are the app's own words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 19, stills: [2.1, 4.6, 6.0, 15.5] };

const ITEMS = [
  ["Login bonus", "Star Candy ×3"],
  ["Video reward", "Silver Bell ×1"],
  ["Cat thank-you", "Frost Ore ×2"],
];
const OPEN_AT = [3.8, 6.6, 9.4]; // each row is tapped, its box shows 0.5 s later and OK is tapped 1.4 s later
function menu(t) {
  fieldTown(t);
  panel(390, 110, 500, 340, "Menu");
  ["Party", "Shop", "Inbox"].forEach((s, i) => button(490, 190 + i * 74, 300, s, i === 2 && t > 1.7));
  tap(640, 363, seg(t, 1.8, 2.2));
}
function inbox(t) {
  const opened = OPEN_AT.filter((a) => t >= a + 1.5).length;
  fieldTown(t);
  panel(330, 60, 620, 460, "Inbox");
  // the ones not opened yet are listed before the opened ones
  const order = [0, 1, 2].filter((i) => i >= opened).concat([0, 1, 2].filter((i) => i < opened));
  order.forEach((n, row) => {
    const y = 130 + row * 104,
      done = n < opened;
    plate(360, y, 560, 86, 9, 0.92);
    inked(ITEMS[n][0], 384, y + 36, `21px ${SF}`);
    inked("12-05 15:00 UTC", 384, y + 66, `14px ${SN}`, "#97a3bc");
    inked(done ? "Opened" : "New", 896, y + 52, `bold 20px ${SN}`, done ? "#8fa0bd" : "#ffce5c", "right");
  });
  plate(884, 70, 52, 46, 9, 0.95);
  inked("✕", 910, 102, `24px ${SN}`, "#fff", "center");
  for (const [i, a] of OPEN_AT.entries()) {
    tap(640, 173, seg(t, a, a + 0.4));
    if (t > a + 0.5 && t < a + 1.5) {
      dialog("Received", ["The items below have been received", ITEMS[i][1]], [[540, 200, "OK", t > a + 1]]);
      tap(640, 351, seg(t, a + 1.05, a + 1.45));
    }
  }
  tap(910, 93, seg(t, 12.6, 13.0));
}

window.frame = (t) => {
  if (t < 2.4) menu(t);
  else if (t < 13.1) inbox(t);
  else fieldTown(t);
  cuts(t, [2.4]);
  running(t, {
    macro: "inbox",
    end: 14.4,
    log: [
      [1.3, "opening menu page: inbox"],
      [2.4, "waiting for the inbox list to show"],
      [3.7, "opening inbox item 1"],
      [6.5, "opening inbox item 2"],
      [9.3, "opening inbox item 3"],
      [11.0, "checking the inbox list again"],
      [12.4, "closing the inbox"],
    ],
    captions: [
      [0, "Opens the inbox from the game's menu"],
      [2.4, "Opens every item not opened yet"],
      [10.9, "Stops when only opened items are left"],
    ],
    title: "Inbox finished (22s)",
    lines: [
      "Result: inbox: 3 item(s) opened",
      "Got: Star Candy ×3, Silver Bell ×1, Frost Ore ×2",
      "Counted: items opened 3",
    ],
  });
};
