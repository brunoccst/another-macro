// The weekly keys demo: the walk to the key merchant and the two buys. The shop, the merchant and the street are
// made up. The log lines and the end message are the app's own words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 24, stills: [3.0, 9.4, 12.4, 14.0] };

function floorArrow(x, y, t) {
  c.fillStyle = "#ffe28a";
  c.strokeStyle = "#3a2116";
  c.lineWidth = 3;
  const b = Math.sin(t * 6) * 5;
  c.beginPath();
  c.moveTo(x - 30, y + b);
  c.lineTo(x + 30, y + b);
  c.lineTo(x, y + 30 + b);
  c.closePath();
  c.fill();
  c.stroke();
}
// 1.3-4.6: the upper street, walking left onto the arrow, then the flick down
function street(t) {
  const q = seg(t, 1.4, 3.4),
    down = ez(seg(t, 3.9, 4.5));
  c.drawImage(town, 0, 0);
  floorArrow(520, PARTY_Y + 26, t);
  c.save();
  c.translate(0, down * 140);
  party(980 - 460 * q, t, q > 0 && q < 1 ? 1 : 0, -1);
  c.restore();
  c.drawImage(vig, 0, 0);
  hud();
  // the flick: a short fast swipe down
  const f = seg(t, 3.5, 3.85);
  if (f > 0 && f < 1) {
    c.strokeStyle = "rgba(255,226,138,.8)";
    c.lineWidth = 16;
    c.lineCap = "round";
    c.beginPath();
    c.moveTo(760, 250);
    c.lineTo(760, 250 + 190 * f);
    c.stroke();
  }
}
function merchant(t) {
  c.fillStyle = "#6b4a94";
  c.strokeStyle = "#1c1430";
  c.lineWidth = 3;
  c.beginPath();
  c.roundRect(250, PARTY_Y - 80, 60, 82, 18);
  c.fill();
  c.stroke();
  c.fillStyle = "#ffe3cf";
  c.beginPath();
  c.arc(280, PARTY_Y - 104, 26, 0, 7);
  c.fill();
  c.stroke();
  bang(318, PARTY_Y - 160, t);
}
// 4.6-7.4: the lower floor, left to the merchant
function cellar(t) {
  const q = seg(t, 4.8, 6.4);
  c.drawImage(town, 0, 0);
  c.fillStyle = "rgba(30,14,40,.45)";
  c.fillRect(0, 0, W, H);
  merchant(t);
  party(820 - 370 * q, t, q < 1 ? 1 : 0, -1);
  c.drawImage(vig, 0, 0);
  hud();
  tap(318, PARTY_Y - 160, seg(t, 6.6, 7.1));
}
// 7.4-19: the exchange. Green first, then red
const BUYS = [
  { name: "Green Key", col: "#3fae68", at: 7.6, n: 2, held: 3, max: 10, left: 10 },
  { name: "Red Key", col: "#c8483c", at: 13.6, n: 1, held: 4, max: 5, left: 10 },
];
function key(x, y, col) {
  c.strokeStyle = col;
  c.lineWidth = 9;
  c.beginPath();
  c.arc(x, y, 15, 0, 7);
  c.moveTo(x + 15, y);
  c.lineTo(x + 66, y);
  c.moveTo(x + 50, y);
  c.lineTo(x + 50, y + 16);
  c.moveTo(x + 66, y);
  c.lineTo(x + 66, y + 18);
  c.stroke();
}
function exchange(t) {
  const i = t < BUYS[1].at ? 0 : 1,
    b = BUYS[i],
    u = t - b.at,
    bought = u > 4.7,
    n = b.n > 1 && u > 1.7 ? 2 : 1;
  cellar(7.4);
  panel(150, 74, 980, 440, "Key Exchange");
  inked(`Gems held: ${40 - (i === 0 ? (bought ? 10 : 0) : 10 + (bought ? 5 : 0))}`, 1104, 106, `bold 19px ${SN}`, "#9fe0ff", "right");
  // the list on the right
  ["Sweet Bun", "Green Key", "Red Key", "Old Lantern"].forEach((s, k) => {
    const y = 140 + k * 82,
      on = s === b.name && u > 0.7;
    plate(660, y, 440, 68, 9, 0.92);
    if (on) {
      c.strokeStyle = "#ffe28a";
      c.lineWidth = 3;
      c.strokeRect(658, y - 2, 444, 72);
    }
    inked(s, 690, y + 42, `21px ${SF}`);
    inked(s.endsWith("Key") ? "5 gems" : "not touched", 1076, y + 42, `17px ${SN}`, "#c9d4ea", "right");
  });
  const row = 140 + (i + 1) * 82 + 34;
  tap(880, row, seg(u, 0.3, 0.75));
  if (u > 0.7) {
    plate(180, 130, 450, 364, 10, 0.92);
    inked(b.name, 405, 172, `bold 26px ${SF}`, "#ffe9a8", "center");
    key(370, 220, b.col);
    inked(`Held: ${b.held + (bought ? b.n : 0)}/${b.max}`, 405, 286, `19px ${SN}`, "#fff", "center");
    inked(`Left: ${b.left - (bought ? b.n : 0)}`, 405, 318, `19px ${SN}`, "#fff", "center");
    inked(String(bought ? 1 : n), 405, 384, `bold 34px ${SN}`, "#fff", "center");
    inked("◀", 330, 383, `24px ${SN}`, "#c9d4ea", "center");
    inked("▶", 480, 383, `24px ${SN}`, "#c9d4ea", "center");
    if (b.n > 1) tap(480, 374, seg(u, 1.4, 1.85));
    if (!bought) button(305, 416, 200, `Exchange  ${5 * n}`, u > 2.2);
    tap(405, 441, seg(u, 2.3, 2.75));
  }
  // the confirm box is read before the yes button is tapped
  if (u > 2.8 && u < 4.7) {
    dialog("Confirm", [`Exchange ${5 * b.n} gems for ${b.name} ×${b.n}?`], [[430, 200, "Cancel"], [650, 200, "Exchange", u > 3.9]]);
    if (u > 3.3) {
      plate(440, 252, 400, 58, 10, 0.95);
      inked(`✓ ${b.name}   ✓ ${5 * b.n} gems   ✓ nothing else`, 640, 288, `17px ${SN}`, "#8fe0a8", "center");
    }
    tap(750, 351, seg(u, 4.1, 4.6));
  }
  if (bought) {
    plate(215, 418, 380, 48, 9, 0.98);
    inked(`Bought: ${b.name} ×${b.n}`, 405, 449, `21px ${SF}`, "#ffe9a8", "center");
  }
}

window.frame = (t) => {
  if (t < 4.55) street(t);
  else if (t < 7.3) cellar(t);
  else if (t < 19.4) exchange(Math.max(t, 7.6));
  else cellar(7.4);
  cuts(t, [4.55, 7.3, 19.4]);
  const say = (s) => "weekly keys: " + s;
  running(t, {
    macro: "buy-weekly-keys",
    end: 20.2,
    log: [
      [1.3, say("walking left to the way down")],
      [3.5, say("flicking down to the lower floor")],
      [4.55, say("walking left to the key merchant")],
      [6.6, say("talking to the key merchant")],
      [7.6, say("looking for the Green Key")],
      [9.9, say("exchanging 2 Green Key for 10 Tsubura's Gems")],
      [13.6, say("looking for the Red Key")],
      [15.9, say("exchanging 1 Red Key for 5 Tsubura's Gems")],
    ],
    captions: [
      [0, "Buys this week's keys with Tsubura's Gems"],
      [4.55, "Walks to the key merchant"],
      [7.3, "Picks the key by its name"],
      [10.4, "Reads the confirm box before saying yes"],
      [13.6, "Only as many as can be held"],
      [19.4, "Nothing else is bought, and no Chronos Stones are spent"],
    ],
    title: "Buy weekly keys finished (48s)",
    lines: [
      "Result: weekly keys:",
      "Green Key: bought 2 for 10 Tsubura's Gems (8 left this week)",
      "Red Key: bought 1 for 5 Tsubura's Gems (9 left this week)",
      "Got: Green Key ×2, Red Key ×1",
    ],
  });
};
