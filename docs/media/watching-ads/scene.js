// The ads demo: the login bonus, the daily video chests and the shop's video. Every commercial, place and item is
// made up. The log lines and the end message are the app's own words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 23, stills: [2.4, 5.2, 11.6, 18.0] };

// 0-2.9: the login bonus offers its commercial
function offer(t) {
  c.drawImage(town, 0, 0);
  dialog("Login Bonus", ["Watch a video to get more"], [[430, 200, "Don't Watch"], [650, 200, "Watch Video", t > 2.2]]);
  tap(750, 351, seg(t, 2.3, 2.75));
}
// 7.4-8.8: the reward
function thanks(t) {
  fieldTown(t);
  dialog("Reward", ["Thank you for watching.", "You have been rewarded Star Candy."], [[540, 200, "OK", t > 8.1]]);
  tap(640, 351, seg(t, 8.15, 8.55));
}
// 8.8-14.4: the menu's video chests, one commercial for each
const CHEST_AT = [9.9, 10.9, 11.7, 12.4, 13.1];
function chests(t) {
  fieldTown(t);
  panel(300, 90, 680, 390, "Video Rewards");
  const done = CHEST_AT.filter((a) => t >= a).length;
  CHEST_AT.forEach((a, i) => {
    const x = 376 + i * 132;
    c.save();
    c.translate(x, 310);
    c.scale(0.8, 0.8);
    c.translate(-x, -310);
    chest(x, 310, ez(seg(t, a, a + 0.25)));
    c.restore();
    inked(i < done ? "✓" : String(i + 1), x, 350, `bold 22px ${SN}`, i < done ? "#8fe0a8" : "#fff", "center");
  });
  button(540, 400, 200, "Watch Video", t > 9.2 && done < 5);
  inked(`${5 - done}/5`, 770, 432, `bold 20px ${SN}`, "#ffce5c");
  tap(640, 425, seg(t, 9.25, 9.65));
}
// 14.4-20: the shop, its play button, one commercial
function shop(t) {
  const got = t > 18.1;
  fieldTown(t);
  panel(260, 80, 760, 420, "Shop");
  for (let i = 0; i < 3; i++) {
    const x = 300 + i * 232;
    plate(x, 170, 210, 250, 10, 0.9);
    crystal(c, x + 105, 320, 90 + i * 16, 46 + i * 8, 0, 1);
    inked(["Small pouch", "Gem chest", "Gem vault"][i], x + 105, 370, `18px ${SF}`, "#fff", "center");
    inked("not touched", x + 105, 400, `14px ${SN}`, "#97a3bc", "center");
  }
  if (!got) button(286, 100, 90, "▶", t > 15.1);
  tap(331, 125, seg(t, 15.2, 15.6));
  if (t > 17.6 && !got) {
    dialog("Reward", ["Thank you for watching.", "You have been rewarded 10 Chronos Stones."], [[540, 200, "OK", t > 17.8]]);
    tap(640, 351, seg(t, 17.8, 18.15));
  }
}

window.frame = (t) => {
  if (t < 2.9) offer(t);
  else if (t < 7.4) {
    advert(t, seg(t, 2.9, 6.3));
    backKey(seg(t, 6.6, 7.3));
  } else if (t < 8.8) thanks(t);
  else if (t < 14.4) {
    // the first of the five commercials is shown for a moment, the others are only counted
    if (t > 9.65 && t < 9.9) advert(t, seg(t, 9.65, 9.9));
    else chests(t);
  } else if (t < 20) {
    if (t > 15.6 && t < 17.6) {
      advert(t, seg(t, 15.6, 17));
      backKey(seg(t, 17.1, 17.6));
    } else shop(t);
  } else fieldTown(t);
  cuts(t, [8.8, 14.4]);
  running(t, {
    macro: "start-game",
    again: [[8.95, "daily-ads"], [14.6, "shop-ad"]],
    end: 19.8,
    log: [
      [1.3, "login-bonus ad"],
      [2.9, "watching the commercial (closing it after 45s)"],
      [7.4, "commercial watched: Thank you for watching."],
      [9.4, "commercial try 1/8 (0/5 chests)"],
      [10.3, "commercial try 2/8 (1/5 chests)"],
      [11.2, "commercial try 3/8 (2/5 chests)"],
      [11.95, "commercial try 4/8 (3/5 chests)"],
      [12.65, "commercial try 5/8 (4/5 chests)"],
      [14.7, "shop commercial try 1/6 (0/3 rewards)"],
      [15.6, "watching the commercial (closing it after 45s)"],
      [17.6, "shop commercial watched: You have been rewarded 10 Chronos Stones."],
      [18.7, "closing the shop"],
    ],
    captions: [
      [0, "The login bonus video is always watched"],
      [2.9, "Lets the commercial play, then presses Back"],
      [7.4, "Takes the reward"],
      [8.8, "daily-ads: the five video chests of the day"],
      [14.4, "shop-ad: the shop's video. Nothing is bought"],
    ],
    title: "Shop ad finished (52s)",
    lines: [
      "Result: shop: 1 commercial reward(s) this run",
      "(1 started; none = already watched today)",
      "Got: Chronos Stones ×10",
    ],
  });
};
