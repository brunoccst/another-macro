// The cat scratchbook demo: the clues, the trip and the fixed route to today's cats. Every place and cat is made
// up. The log lines and the end message are the app's own words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 22, stills: [3.6, 7.0, 10.9, 12.6] };

function diary(on) {
  plate(360, 500, 130, 46, 9, 0.95);
  if (on) {
    c.strokeStyle = "#ffe28a";
    c.lineWidth = 3;
    c.strokeRect(358, 498, 134, 50);
  }
  inked("Diary", 425, 530, `19px ${SF}`, "#fff", "center");
}
function book(t) {
  fieldTown(t);
  panel(300, 80, 680, 410, "Cat Scratchbook");
  [["Maple Square", "“Naps beside the old fountain.”"], ["Lantern Pier", "“Watches the boats come in.”"]].forEach(
    ([place, clue], i) => {
      const y = 150 + i * 140;
      plate(340, y, 600, 118, 10, 0.92);
      cat(440, y + 96, t + i);
      inked(place, 500, y + 48, `bold 24px ${SF}`, "#ffe9a8");
      inked(clue, 500, y + 86, `18px ${SN}`, "#dbe4f5");
    });
  plate(914, 90, 52, 46, 9, 0.95);
  inked("✕", 940, 122, `24px ${SN}`, "#fff", "center");
  tap(940, 113, seg(t, 4.3, 4.75));
}
const PLACES = [["Frost Gate", 310, 220], ["Maple Square", 640, 300], ["Lantern Pier", 950, 230]];
function map(t, pick, at) {
  c.fillStyle = lg(c, 0, 0, W, H, [0, "#e9d9ae"], [1, "#b99f6c"]);
  c.fillRect(0, 0, W, H);
  c.fillStyle = "#8fbf7a";
  c.strokeStyle = "#6b5a34";
  c.lineWidth = 3;
  for (const [x, y, rx, ry] of [[360, 260, 170, 110], [660, 330, 190, 120], [950, 240, 160, 100]]) {
    c.beginPath();
    c.ellipse(x, y, rx, ry, 0.2, 0, 7);
    c.fill();
    c.stroke();
  }
  inked("World Map", 40, 100, `bold 32px ${SF}`, "#fff3d0");
  PLACES.forEach(([name, x, y], i) => {
    plate(x - 95, y - 24, 190, 48, 24, 0.92);
    if (i === pick && t > at - 0.4) {
      c.strokeStyle = "#ffe28a";
      c.lineWidth = 3;
      c.strokeRect(x - 97, y - 26, 194, 52);
    }
    inked(name, x, y + 7, `19px ${SF}`, "#fff", "center");
  });
  tap(PLACES[pick][1], PLACES[pick][2], seg(t, at, at + 0.45));
}
// the walk along the stored route to the cat: from [a] to [b] the party walks, then the cat's bubble is tapped
function route(t, a, b, pier) {
  const q = seg(t, a, b),
    x = pier ? 360 - 0 : 360;
  c.drawImage(town, 0, 0);
  if (pier) {
    c.fillStyle = "rgba(20,50,110,.35)";
    c.fillRect(0, 0, W, H);
  }
  // the route, stored for this cat
  c.setLineDash([14, 12]);
  c.strokeStyle = "rgba(255,226,138,.85)";
  c.lineWidth = 4;
  c.beginPath();
  c.moveTo(330, PARTY_Y + 16);
  c.lineTo(860, PARTY_Y + 16);
  c.stroke();
  c.setLineDash([]);
  cat(940, PARTY_Y + 6, t);
  if (q >= 1 && t < b + 0.7) bang(910, PARTY_Y - 100, t);
  party(x + 430 * q, t, q > 0 && q < 1 ? 1 : 0);
  c.drawImage(vig, 0, 0);
  hud();
  inked(pier ? "Lantern Pier" : "Maple Square", 34, 100, `28px ${SF}`, "#f6f3e8");
  tap(910, PARTY_Y - 100, seg(t, b + 0.25, b + 0.7));
  if (t > b + 0.7) {
    plate(W / 2 - 210, 150, 420, 74);
    inked("Cat found", W / 2, 178, `17px ${SF}`, "#d9cda3", "center");
    inked(pier ? "Pebble goes home" : "Biscuit goes home", W / 2, 209, `25px ${SF}`, "#fff", "center");
  }
}

window.frame = (t) => {
  if (t < 2.6) {
    fieldTown(t);
    diary(t > 1.6);
    tap(425, 523, seg(t, 1.8, 2.25));
  } else if (t < 4.8) book(t);
  else if (t < 7.6) map(t, 1, 6.4);
  else if (t < 11.6) route(t, 8.0, 10.2, false);
  else if (t < 14) map(t, 2, 12.9);
  else if (t < 18) route(t, 14.4, 16.4, true);
  else fieldTown(t);
  cuts(t, [2.6, 4.8, 7.6, 11.6, 14]);
  running(t, {
    macro: "cat-scratchbook",
    end: 18.4,
    log: [
      [1.3, "cat-scratchbook: reading today's clues"],
      [4.8, "cat-scratchbook: cat 1 · Maple Square (Present): going there (clue: \"Naps beside the old fountain.\")"],
      [8, "cat-scratchbook: cat 1 · Maple Square (Present): following the fixed route to the cat"],
      [10.9, "cat-scratchbook: cat 1 · Maple Square (Present): found! (1 found this run)"],
      [11.6, "cat-scratchbook: reading the clues again (1 found so far)"],
      [12.4, "cat-scratchbook: cat 2 · Lantern Pier (Present): going there (clue: \"Watches the boats come in.\")"],
      [14.4, "cat-scratchbook: cat 2 · Lantern Pier (Present): following the fixed route to the cat"],
      [17.1, "cat-scratchbook: cat 2 · Lantern Pier (Present): found! (2 found this run)"],
    ],
    captions: [
      [0, "Reads today's cat clues from the Diary"],
      [4.8, "Travels to the first cat"],
      [7.6, "Walks a stored route to it"],
      [11.6, "Then the next cat"],
      [14, "Until every cat of the day is found"],
    ],
    title: "Cat scratchbook finished (2m 05s)",
    lines: ["Result: all cats found today (2 this run)", "Got: nothing read", "Counted: fixed routes 2, cats found 2"],
  });
};
