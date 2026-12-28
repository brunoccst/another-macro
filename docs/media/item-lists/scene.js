// The item lists demo: the Items menu's lists are read and saved, then searched on the macro's page. Every item is
// made up. The log lines, end message and the app's page words are the app's own. Filmed by macro-forge's
// tools/demo/film.js.
window.DEMO = { seconds: 26, stills: [3.4, 6.4, 17.2, 23.6] };

const CATS = ["Currencies", "Key Item", "Materials", "Weapons", "Armor", "Charm"];
const MATS = [
  ["Frost Ore", 42], ["Silver Bell", 7], ["Moon Shard", 3], ["Ember Pebble", 118], ["River Silk", 26], ["Old Gear", 9],
  ["Star Candy", 64], ["Glass Feather", 2], ["Iron Acorn", 31], ["Mist Pearl", 5], ["Sun Thread", 17], ["Cave Salt", 88],
];
const SWORDS = [["Tin Sabre", 1], ["River Blade", 2], ["Frost Edge", 1], ["Lantern Sword", 1], ["Silver Needle", 1]];
function menu(t) {
  fieldTown(t);
  panel(390, 110, 500, 340, "Menu");
  ["Party", "Items", "Inbox"].forEach((s, i) => button(490, 190 + i * 74, 300, s, i === 1 && t > 1.7));
  tap(640, 289, seg(t, 1.8, 2.2));
}
function categories(t, hi) {
  fieldTown(t);
  panel(240, 70, 800, 440, "Items");
  CATS.forEach((s, i) => button(300 + (i % 2) * 350, 140 + Math.floor(i / 2) * 76, 330, s, i === hi));
}
function list(t, title, rows, at, dur) {
  fieldTown(t);
  panel(330, 50, 620, 480, title);
  const gap = 58,
    scroll = Math.max(0, rows.length * gap - 400) * ez(seg(t, at + 0.6, at + dur));
  c.save();
  c.beginPath();
  c.rect(340, 108, 600, 408);
  c.clip();
  rows.forEach(([name, n], i) => {
    const y = 112 + i * gap - scroll;
    if (y > 520 || y < 50) return;
    plate(360, y, 560, 50, 8, 0.92);
    inked(name, 384, y + 33, `20px ${SF}`);
    inked(`× ${n}`, 896, y + 33, `bold 20px ${SN}`, "#ffce5c", "right");
  });
  c.restore();
}
// the macro's page in the app, drawn in the app's colors
function appPage(t) {
  c.fillStyle = "#0D1426";
  c.fillRect(0, 0, W, H);
  txt("list-items", 290, 70, 32, "#EEF0F4", "left", true);
  txt("Read the Items menu's lists (pick which) and save every name and amount on the phone.", 290, 104, 17, "#B4C8F0");
  box(290, 130, 700, 130, 18, "#1A2440");
  txt("Saved list", 316, 168, 21, "#EEF0F4", "left", true);
  txt("23 entries in 3 list(s) · read today", 316, 196, 16, "#B4C8F0");
  box(316, 210, 220, 36, 18, "#F7F6F2", "#182656", 3);
  txt("Show and search", 426, 234, 17, "#0A1230", "center", true);
  tap(426, 228, seg(t, 19.0, 19.5));
}
function search(t) {
  appPage(0);
  c.fillStyle = "rgba(3,6,18,.6)";
  c.fillRect(0, 0, W, H);
  box(340, 74, 600, 466, 20, "#0D1426", "#B4C8F0", 2);
  const typed = "silver".slice(0, Math.max(0, Math.floor((t - 20.6) * 5)));
  box(366, 92, 548, 48, 12, "#1A2440");
  txt(typed || "Search", 384, 123, 20, typed ? "#EEF0F4" : "#7d8aa8");
  const rows = [
    ["MATERIALS · read today", null],
    ...MATS.slice(0, 6),
    ["WEAPONS: SWORD · read today", null],
    ...SWORDS,
  ].filter(([name, n]) => !typed || n === null || name.toLowerCase().includes(typed));
  rows.slice(0, 10).forEach(([name, n], i) => {
    const y = 176 + i * 38;
    if (n === null) txt(name, 372, y, 15, "#6FCF97", "left", true);
    else {
      txt(name, 372, y, 19, "#EEF0F4");
      txt(String(n), 908, y, 19, "#B4C8F0", "right");
    }
  });
}

window.frame = (t) => {
  if (t < 2.4) menu(t);
  else if (t < 4.6) categories(t, t > 3.8 ? 2 : -1);
  else if (t < 9.6) list(t, "Materials", MATS, 4.6, 4.4);
  else if (t < 11.4) categories(t, t > 10.5 ? 3 : -1);
  else if (t < 14) list(t, "Weapons: Sword", SWORDS, 11.4, 2.2);
  else if (t < 18.2) fieldTown(t);
  else if (t < 20) appPage(t);
  else search(t);
  tap(825, 241, seg(t, 3.9, 4.35));
  tap(825, 241, seg(t, 9.7, 10.0));
  tap(475, 317, seg(t, 10.6, 11.1));
  cuts(t, [2.4, 4.6, 9.6, 11.4, 14, 18.2]);
  // the run's part of the demo; the app's page follows it
  if (t >= 18.2)
    return caption(t < 20 ? "Later, on the macro's page in the app" : "Search every saved list, without opening the game");
  running(t, {
    macro: "list-items",
    end: 14.2,
    log: [
      [1.3, "Items: opening the Items page"],
      [4.6, "Items: reading Materials"],
      [6.2, "Items: reading Materials (5 so far)"],
      [7.8, "Items: reading Materials (10 so far)"],
      [9.6, "Items: opening the Items page"],
      [11.4, "Items: reading Weapons: Sword"],
    ],
    captions: [
      [0, "Reads the lists of the game's Items menu"],
      [4.6, "Scrolls each list and reads every name and amount"],
      [11.4, "You pick which lists it reads"],
    ],
    title: "List items finished (1m 36s)",
    lines: [
      "Result: lists saved: Currencies 6, Materials 12,",
      "Weapons: Sword 5",
      "Counted: items_read 23",
    ],
  });
};
