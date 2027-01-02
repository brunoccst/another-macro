// A release is published, the releases page is cleaned up to two entries, and the download gets the new app.
window.DEMO = { seconds: 16, stills: [1.5, 6.2, 8.4, 14.6] };

const ENTRIES_R = [
  // name, what it holds, when it leaves (0: it stays)
  ["Another Macro v2.1.0", "official · app + macros", 0],
  ["Dev build: main", "app + logic + macros", 0],
  ["Another Macro v2.0.0", "older official release", 7.2],
  ["Dev build: closed-branch", "its pull request is closed", 5.6],
  ["Dev build: old-idea", "no pull request", 6.1],
  ["Macros: closed-branch", "its pull request is closed", 6.6],
];
const relPanel = (x, y, w, h, title) => {
  box(x, y, w, h, 14, "#0D1426", "#3b4666", 2);
  for (let i = 0; i < 3; i++) disc(x + 22 + i * 18, y + 22, 5, ["#EB5757", "#E6B85C", "#6FCF97"][i]);
  txt(title, x + 82, y + 28, 16, "#97A3BC");
};
function relRow(t, [name, what, gone], i, y) {
  const k = gone ? 1 - ez(seg(t, gone, gone + 0.6)) : 1;
  const show = i === 0 ? ez(seg(t, 2.6, 3.2)) : 1;
  if (k <= 0 || show <= 0) return 0;
  c.save();
  c.globalAlpha = k * show;
  box(76, y, 520, 46, 10, i === 0 ? "rgba(111,207,151,.18)" : "#1A2440");
  txt(name, 92, y + 29, 18, i === 0 ? "#6FCF97" : "#EEF0F4", "left", true);
  txt(what, 580, y + 29, 15, gone && t > gone - 0.6 ? "#EB5757" : "#B4C8F0", "right");
  if (i === 0) {
    box(340, y + 12, 66, 22, 11, "#6FCF97");
    txt("Latest", 373, y + 28, 13, "#0A1230", "center", true);
  }
  c.restore();
  return 54 * k * show;
}
window.frame = (t) => {
  c.fillStyle = "#05070d";
  c.fillRect(0, 0, W, H);
  relPanel(50, 92, 572, 420, "Releases");
  let y = 150;
  ENTRIES_R.forEach((e, i) => (y += relRow(t, e, i, y)));
  relPanel(700, 92, 530, 420, "docs/setup-android.md");
  txt("Another Macro", 724, 178, 28, "#EEF0F4", "left", true);
  box(724, 206, 360, 54, 27, "#c9d4ea");
  box(727, 209, 354, 48, 24, "#182656");
  box(729, 211, 350, 44, 22, "#F7F6F2");
  txt("⬇  Download the latest release", 904, 239, 16, "#0A1230", "center", true);
  tap(900, 233, seg(t, 9, 9.6));
  const got = ez(seg(t, 9.6, 10.2));
  if (got > 0) {
    c.save();
    c.globalAlpha = got;
    box(724, 300, 482, 132, 14, "#0D1426", "#6FCF97", 2);
    txt("another-macro.apk", 748, 340, 20, "#EEF0F4", "left", true);
    txt("from v2.1.0, the latest official release", 748, 374, 17, "#6FCF97");
    txt("its macros come from the same release", 748, 406, 17, "#B4C8F0");
    c.restore();
  }
  caption(
    t < 2.6 ? "The releases page before" : t < 5.4 ? "A new official release carries its app and its macros"
      : t < 9 ? "The cleanup leaves the latest release and the dev build" : "The download always gets the latest"
  );
};
