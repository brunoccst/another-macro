// The page's dungeon: what menu.js (the app's controls, which knows no game) needs to know to run frostveil-hollow.
// run.js decides what happens in a run, scene.js draws it.
{
  const MACRO = "frostveil-hollow";
  const manual = new URLSearchParams(location.search).has("film");
  const secs = (s) => (s >= 60 ? `${Math.floor(s / 60)}m ${String(Math.floor(s % 60)).padStart(2, "0")}s` : `${Math.floor(s)}s`);

  function build(options) {
    const run = buildRun(options);
    const step = (T) => run.steps[stepAt(run, T)];
    return {
      steps: run.steps,
      options: run.options,
      length: run.length,
      sounds: run.steps.flatMap((s) => s.sounds.map(([at, clip]) => [s.at + at, clip])),
      log: (T) => step(T).log,
      music: (T) => (step(T).kind === "battle" && T - step(T).at < 3.1 ? "battle" : "field"),
      hold: (T) => holdPoint(run, T),
      result(T, stopped) {
        const r = tally(run, T);
        const time = Object.entries(r.time).sort((a, b) => b[1] - a[1]).filter(([, s]) => s >= 1).slice(0, 3);
        const items = Object.entries(r.items).map(([k, n]) => `${k} ×${n}`).join(", ");
        const lines = stopped
          ? ["Why: stop requested", `Where: doing "${step(T).log}"`]
          : [`Result: ${NAME}: ${r.runs} run(s) in ${secs(T)}`, `• ${NAME} · green key · chests ${r.chests}/${run.options.runs} · battles ${r.battles}`];
        lines.push(items ? "Got: " + items : "Got: nothing read");
        if (time.length) lines.push("Time went to: " + time.map(([k, s]) => `${k} ${secs(s)}`).join("; "));
        const title = `Frostveil hollow ${stopped ? "stopped by you" : "finished"} (${secs(T)})`;
        return { title, lines, stat: `${secs(T)} · ${items || "nothing yet"}` };
      },
    };
  }

  function draw(ctx, run, T, t) {
    c = ctx;
    drawMoment(run || IDLE, run ? T : 0, t);
  }

  // the film drives the clock itself and notes what would be heard, and when
  const heard = [];
  let clock = 0, playing = null;
  const recorder = {
    on: true,
    start() {},
    set(on) { this.on = on; },
    play: (name) => heard.push([clock, name]),
    tune: (name) => name !== playing && heard.push([clock, "tune", (playing = name)]),
  };

  const menu = DemoMenu(document.getElementById("demo"), {
    appName: "Another Macro",
    lead: "Macros · Another Dungeon",
    macro: MACRO,
    description: "Another Dungeon: Frostveil Hollow. The chest and the sparkle, then the exit.",
    // other names in the picker show what the app has; only the dungeon plays here
    groups: [["Another Dungeon", [MACRO]], ["Daily", ["daily-routine", "cat-scratchbook"]], ["Basic", ["teleport"]]],
    tabs: ["In use", "Dungeon", "Daily"],
    options: [
      { key: "runs", name: "Runs", help: "How many runs in a row.", value: 1, choices: [[1, "1"], [2, "2"], [3, "3"]] },
      { key: "sparkles", name: "Sparkles", help: "Pick up the sparkles on the way.", value: true, choices: [[false, "Off"], [true, "On"]] },
      { key: "defeatAll", name: "Defeat all", help: "After the chest, fight the remaining enemies before leaving. Off is faster.", value: false, choices: [[false, "Off"], [true, "On"]] },
      { key: "skill", name: "Skill 1", help: "Battle, party slot 1: auto or skill 1-4.", value: "2", choices: [["auto", "Auto"], ["1", "1"], ["2", "2"], ["3", "3"], ["4", "4"]] },
    ],
    art: { dir: "art/", ext: "webp" },
    screen: { width: W, height: H, label: "A mock game: a party of four in an ice cave" },
    draw,
    build,
    done: "done",
    music: "field",
    sound: manual
      ? recorder
      : DemoSound({
          dir: "sound/",
          clips: ["step", "tap", "swoosh", "chest", "spark", "hit", "guard", "won", "done"],
          loops: { field: 8.64, battle: 4.64 },
        }),
    manual,
  });
  if (manual) window.filming = { heard, tap: () => heard.push([clock, "tap"]), step: (dt) => ((clock += dt), menu.step(dt)) };
}
