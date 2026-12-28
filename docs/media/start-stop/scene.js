// The start and stop demo: the game is opened up to the field, later closed the clean way. The game is made up.
// The log lines and end messages are the app's own words. Filmed by macro-forge's tools/demo/film.js.
window.DEMO = { seconds: 21, stills: [3.8, 7.6, 15.2, 18.5] };

function loading(t) {
  c.fillStyle = "#070b18";
  c.fillRect(0, 0, W, H);
  inked("Loading" + ".".repeat(1 + (Math.floor(t * 4) % 3)), W / 2, 290, `28px ${SF}`, "#dbe4f5", "center");
  tap(40, 260, seg(t, 5.0, 5.4));
  tap(40, 260, seg(t, 5.7, 6.1));
}
function question(t) {
  fieldTown(t);
  dialog("Close the app?", ["Do you want to close the game?"], [[430, 200, "No"], [650, 200, "Yes", t > 14.9]]);
  tap(750, 351, seg(t, 15.1, 15.55));
}

window.frame = (t) => {
  if (t < 1.6) phoneHome();
  else if (t < 3.0) titleScreen(t, false);
  else if (t < 4.6) {
    titleScreen(t, true);
    tap(W / 2, 414, seg(t, 3.7, 4.2));
  } else if (t < 6.4) loading(t);
  else if (t < 8.2) {
    c.drawImage(town, 0, 0);
    dialog("Login Bonus", ["Watch a video to get more"], [[430, 200, "Don't Watch"], [650, 200, "Watch Video", t > 7.2]]);
    tap(750, 351, seg(t, 7.4, 7.9));
  } else if (t < 9.8) {
    advert(t, seg(t, 8.2, 9.3));
    backKey(seg(t, 9.3, 9.8));
  } else if (t < 14.2) {
    fieldTown(t);
    backKey(seg(t, 13.4, 14.0));
  } else if (t < 16) question(t);
  else phoneHome();
  cuts(t, [1.6, 4.6, 6.4, 16]);
  running(t, {
    macro: "start-game",
    again: [[12.4, "stop-game"]],
    end: 17.2,
    log: [
      [1.3, "opening the game"],
      [1.9, "title screen: waiting for the game's server"],
      [3.5, "title screen: tapping Continue"],
      [4.6, "loading (tapping through the login bonus)"],
      [6.5, "login-bonus ad"],
      [8.2, "watching the commercial (closing it after 45s)"],
      [9.8, "commercial watched: Thank you for watching."],
      [12.55, "on the field: pressing back to close the game (1/5)"],
      [14.3, "'Close the app?': tapping Yes"],
    ],
    captions: [
      [0, "start-game opens the game"],
      [3.0, "Taps through the title and loading screens"],
      [6.4, "Watches the login bonus video"],
      [9.8, "Stops on the field"],
      [12, "stop-game closes it the clean way"],
    ],
    title: "Stop game finished (11s)",
    lines: ["Result: the game is off", "Got: nothing read", "Counted: confirms 1"],
  });
};
