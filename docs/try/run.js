// The run itself: what the macro does, second by second, and the picture of that moment.
// buildRun(options) lists the steps of a run; drawMoment(run, T, t) draws the game on `c` T seconds into it.
// T is the run's own clock (it stands still while paused); t is the world's (snow, breathing).
const WALK = 215; // pixels a second
const SPARK_X = 960, CHEST_X = 1430, EXIT_X = 1925; // where things stand on the map
const HEAD = 590, Y = 492; // where the first of the party walks on screen
const NAME = "Frostveil Hollow";
const SKILLS = [
  { name: "Attack", mp: "", color: "#7d8597", hit: 6210, share: 0.24 },
  { name: "Moonrift", mp: "MP 28", color: "#4a69c9", hit: 12480, share: 0.42 },
  { name: "Icebreaker", mp: "MP 34", color: "#3aa0bd", hit: 15930, share: 0.55 },
  { name: "Guard Song", mp: "MP 20", color: "#b0752f", hit: 0, share: 0 },
  { name: "Aurora Arc", mp: "MP 40", color: "#6b4a94", hit: 17820, share: 0.6 },
];
const FOE_HP = 29700;

function buildRun(o) {
  const steps = [];
  let T = 0, cam = 0;
  const step = (kind, d, log, more = {}) => {
    steps.push({ kind, at: T, d, log, cam0: cam, cam1: cam, ...more });
    T += d;
    return steps[steps.length - 1];
  };
  const walk = (to, log) => {
    const d = Math.abs(to - cam) / WALK;
    const s = step("walk", d, log, { cam1: to });
    cam = to;
  };
  // the box of the skill list: 0 is the normal attack
  const skill = o.skill === "auto" ? 0 : +o.skill;
  // how long the command screen takes before the blows: picking a skill takes longer than Attack alone
  const lead = skill ? 2.4 : 0.4;
  const battle = () => {
    step("battle", 4 + lead, skill ? `Battle: skills 1:${skill} 2:auto 3:auto 4:auto` : "Battle: Attack", { skill, lead });
  };
  for (let n = 1; n <= o.runs; n++) {
    cam = 0;
    const map = "Map 1: ";
    step("enter", 1.3, `${NAME}: run ${n} of ${o.runs}`);
    if (o.sparkles) {
      walk(SPARK_X - HEAD - 66, map + "sparkle 1");
      step("spark", 1.7, map + "sparkle 1");
    }
    walk(500, map + "chest 1/1");
    battle();
    walk(CHEST_X - HEAD - 155, map + "chest 1/1");
    step("chest", 2.3, map + "chest 1/1");
    if (o.defeatAll) {
      const left = map + "fighting the enemies left (back and forth)";
      walk(910, left);
      walk(760, left);
      battle();
      step("gone", 1.6, left);
    }
    walk(EXIT_X - HEAD - 30, map + "walking to the exit");
    step("leave", 0.8, map + "walking to the exit");
  }
  return { steps, length: T, options: o };
}

const IDLE = { steps: [{ kind: "stand", at: 0, d: 1, cam0: 0, cam1: 0, log: "" }], length: 1, options: {} };

function stepAt(run, T) {
  let i = run.steps.findIndex((s) => T < s.at + s.d);
  if (i < 0) i = run.steps.length - 1;
  return i;
}

// The moments a pause or a stop may freeze: a swing or an opening lid finishes first, as in the game.
function holdPoint(run, T) {
  const s = run.steps[stepAt(run, T)];
  const u = T - s.at;
  if (s.kind === "walk" || s.kind === "stand") return T;
  if (s.kind === "battle" && u < 1) return s.at + 1;
  return Math.min(s.at + s.d, run.length);
}

// What the run has got up to T, for the end message.
function tally(run, T) {
  const r = { runs: 0, chests: 0, battles: 0, items: {}, time: {} };
  const got = (k, n) => (r.items[k] = (r.items[k] || 0) + n);
  for (const s of run.steps) {
    const part = { walk: "walking", battle: "battle", chest: "chests", spark: "sparkles" }[s.kind];
    const spent = cl(T - s.at, 0, s.d);
    if (part && spent) r.time[part] = (r.time[part] || 0) + spent;
    if (s.kind === "spark" && T > s.at + 0.4) got("Ice Shard", 1);
    if (s.kind === "chest" && T > s.at + 0.6) got("Frost Ore", 2), r.chests++;
    if (s.kind === "battle" && T > s.at + 3.1 + s.lead) r.battles++;
    if (s.kind === "leave" && T >= s.at + s.d - 0.01) r.runs++;
  }
  return r;
}

// --- the picture -------------------------------------------------------------------------------

function sparkle(x, y, t, a) {
  if (a <= 0) return;
  c.save();
  c.globalAlpha = a;
  c.globalCompositeOperation = "lighter";
  c.fillStyle = rg(c, x, y, 46, [0, "rgba(130,230,255,.75)"], [1, "rgba(80,170,255,0)"]);
  c.fillRect(x - 50, y - 50, 100, 100);
  for (let i = 0; i < 5; i++) {
    const k = (t * 0.7 + i / 5) % 1, px = x + Math.sin(i * 2.4) * 22, py = y + 8 - k * 58, r = 9 * Math.sin(Math.PI * k);
    c.fillStyle = "#e9fbff";
    c.beginPath();
    c.moveTo(px, py - r);
    c.quadraticCurveTo(px, py, px + r * 0.7, py);
    c.quadraticCurveTo(px, py, px, py + r);
    c.quadraticCurveTo(px, py, px - r * 0.7, py);
    c.quadraticCurveTo(px, py, px, py - r);
    c.fill();
  }
  c.restore();
}

function exitArch(x, t) {
  if (x < -200 || x > W + 200) return;
  const y = Y - 14;
  c.save();
  c.translate(x, y);
  const arch = (w, h) => {
    c.beginPath();
    c.moveTo(-w, 0);
    c.lineTo(-w, -h);
    c.quadraticCurveTo(-w, -h - w * 1.1, 0, -h - w * 1.25);
    c.quadraticCurveTo(w, -h - w * 1.1, w, -h);
    c.lineTo(w, 0);
    c.closePath();
  };
  c.fillStyle = lg(c, -96, 0, 96, 0, [0, "#33597c"], [0.4, "#8fc3de"], [1, "#1d3857"]);
  c.strokeStyle = "#0e1a34";
  c.lineWidth = 3;
  arch(92, 150);
  c.fill();
  c.stroke();
  c.fillStyle = lg(c, 0, -230, 0, 0, [0, "#9fdcff"], [0.6, "#eafaff"], [1, "#ffffff"]);
  arch(62, 140);
  c.fill();
  c.stroke();
  crystal(c, -98, 4, 92, 30, -0.2, 1);
  crystal(c, 104, 4, 74, 26, 0.24, 1);
  c.globalCompositeOperation = "lighter";
  const g = 0.55 + 0.1 * Math.sin(t * 2);
  c.fillStyle = rg(c, 0, -90, 230, [0, `rgba(200,242,255,${g})`], [1, "rgba(120,200,255,0)"]);
  c.fillRect(-230, -320, 460, 460);
  c.restore();
}

function banner(top, main, a) {
  c.globalAlpha = a;
  plate(W / 2 - 230, 150, 460, 74);
  if (top) txt(top, W / 2, 178, `17px ${SF}`, "#d9cda3", "center");
  txt(main, W / 2, top ? 209 : 196, `25px ${SF}`, "#fff", "center");
  c.globalAlpha = 1;
}
const inOut = (u, a, b, f = 0.2) => cl(Math.min((u - a) / f, (b - u) / f));

function drawField(run, i, u, t) {
  const s = run.steps[i];
  const k = s.cam0 + (s.cam1 - s.cam0) * cl(u / s.d);
  const back = s.kind === "walk" && s.cam1 < s.cam0;
  // what earlier steps of this run (not of the one before it) already did
  let first = i;
  while (first > 0 && run.steps[first].kind !== "enter") first--;
  const before = (kind) => run.steps.slice(first, i).some((q) => q.kind === kind);
  world(k, t);
  exitArch(EXIT_X - k, t);
  const lid = before("chest") ? 1 : s.kind === "chest" ? ez(seg(u, 0.45, 0.85)) : 0;
  const chx = CHEST_X - k;
  chest(chx, Y - 12, lid);
  if (!lid && chx < 950) bang(chx, Y - 100, t);
  if (run.options.sparkles !== false) {
    const left = before("spark") ? 0 : s.kind === "spark" ? 1 - seg(u, 0.35, 0.7) : 1;
    sparkle(SPARK_X - k, Y - 16, t, left);
  }
  const stride = s.kind === "walk" ? 1 : 0;
  const away = s.kind === "leave" ? seg(u, 0, 0.6) : 0;
  c.save();
  if (back) {
    c.translate(2 * HEAD - 190, 0);
    c.scale(-1, 1);
  }
  for (let j = 3; j >= 0; j--) hero(HEAD - j * 64 + away * 60, Y + (j % 2 ? 7 : -3), P[j], stride ? u * 9.5 + j * 1.1 : 0, stride, 1.06);
  c.restore();
  c.drawImage(front, -k * 1.3, 0);
  snow(t, k);
  c.drawImage(vig, 0, 0);
  gameBtn(150, 472, 84, "Menu", "m");
  gameBtn(246, 494, 62, "Map", "q");
  if (s.kind === "enter" || (s.kind === "stand" && !u)) {
    const a = s.kind === "enter" ? inOut(u, 0.1, 1.3, 0.3) : 1;
    c.globalAlpha = a;
    txt(NAME, 34, 52, `34px ${SF}`, "#f6f3e8");
    c.fillStyle = lg(c, 0, 0, 430, 0, [0, "#fff"], [0.8, "#fff"], [1, "rgba(255,255,255,0)"]);
    c.fillRect(0, 64, 430, 2.5);
    c.globalAlpha = 1;
  }
  if (s.kind === "spark") {
    tap(SPARK_X - k, Y - 22, seg(u, 0.1, 0.5));
    if (u > 0.5) banner("Obtained", "Ice Shard ×1", inOut(u, 0.5, 1.7));
  }
  if (s.kind === "chest") {
    tap(chx, Y - 100, seg(u, 0.15, 0.55));
    if (u > 0.7) banner("Obtained", "Frost Ore ×2", inOut(u, 0.7, 2.2));
    const q = seg(u, 0.55, 1.7);
    if (q > 0 && q < 1) {
      const r = rng(8);
      c.globalCompositeOperation = "lighter";
      for (let n = 0; n < 22; n++) {
        c.fillStyle = `rgba(255,228,140,${1 - q})`;
        c.beginPath();
        c.arc(chx + (r() - 0.5) * 170 * q, Y - 50 - r() * 150 * q, 1 + r() * 4, 0, 7);
        c.fill();
      }
      c.globalCompositeOperation = "source-over";
    }
  }
  if (s.kind === "gone") banner("", "The enemies have disappeared", inOut(u, 0.1, 1.5));
}

function slash(q, dir, warm) {
  if (q <= 0 || q >= 1) return;
  c.save();
  c.translate(880, 310);
  c.scale(dir, 1);
  c.globalCompositeOperation = "lighter";
  for (let i = 0; i < 3; i++) {
    c.strokeStyle = `rgba(${i ? warm : 255},${i ? 205 : 255},255,${(1 - q) * 0.9})`;
    c.lineWidth = [9, 24, 44][i] * (1 - q * 0.6);
    c.beginPath();
    c.arc(-60, -10, 190, -1.15, -1.15 + 2.2 * ez(q * 2.2));
    c.stroke();
  }
  c.restore();
}
function damage(q, n, x) {
  if (q <= 0 || q >= 1) return;
  c.globalAlpha = 1 - seg(q, 0.7, 1);
  txt(n.toLocaleString("en"), x, 250 - 55 * Math.sin(Math.min(q * 2, 1) * 1.57), `bold italic 54px ${SF}`, "#fff3d0", "center");
  c.globalAlpha = 1;
}

// The command screen of a battle, where the macro's Battle step puts it (Battle.kt): four portraits, the skill row
// that opens above them (the normal attack, then skills 1-4) and the Attack button.
const PORTRAIT_X = [0.161, 0.267, 0.373, 0.479].map((x) => x * W), PORTRAIT_Y = 515;
const SKILL_X = [0.177, 0.346, 0.499, 0.653, 0.807].map((x) => x * W), SKILL_Y = 437;
function skillRow(open, lit, from) {
  if (open <= 0) return;
  c.save();
  c.globalAlpha *= open;
  SKILLS.map((k) => k.name).forEach((name, i) => {
    // each box slides out of the portrait that was tapped
    const x = from + (SKILL_X[i] - from) * ez(open), y = PORTRAIT_Y + (SKILL_Y - PORTRAIT_Y) * ez(open);
    plate(x - 92, y - 27, 184, 54, 6, 0.96);
    if (i === lit) {
      c.strokeStyle = "#ffe28a";
      c.lineWidth = 4;
      c.strokeRect(x - 95, y - 30, 190, 60);
    }
    c.save();
    c.translate(x - 66, y);
    c.rotate(0.785);
    c.fillStyle = ["#7d8597", "#4a69c9", "#3aa0bd", "#b0752f", "#6b4a94"][i];
    c.fillRect(-11, -11, 22, 22);
    c.strokeStyle = "#e9e2c8";
    c.lineWidth = 1.5;
    c.strokeRect(-11, -11, 22, 22);
    c.restore();
    txt(name, x - 42, i ? y - 2 : y + 6, `17px ${SF}`);
    if (i) txt("skill " + i, x - 42, y + 18, `12px ${SN}`, "#9fd4ff");
  });
  c.restore();
}
/** The portraits and Attack: [marked] has the gold frame, [chosen] is the skill shown on the first one. */
function commandBar(marked, chosen) {
  PORTRAIT_X.forEach((x, i) => {
    plate(x - 55, PORTRAIT_Y - 33, 110, 66, 8, 0.96);
    c.save();
    c.beginPath();
    c.roundRect(x - 50, PORTRAIT_Y - 29, 100, 58, 6);
    c.clip();
    hero(x - 4, PORTRAIT_Y + 140, P[i], 0, 0, 1.25);
    c.restore();
    if (i === marked) {
      c.strokeStyle = "#ffd23f";
      c.lineWidth = 5;
      c.strokeRect(x - 55, PORTRAIT_Y - 33, 110, 66);
    }
  });
  if (chosen) {
    plate(PORTRAIT_X[0] - 52, PORTRAIT_Y + 8, 104, 24, 5, 0.95);
    txt("skill " + chosen, PORTRAIT_X[0], PORTRAIT_Y + 25, `14px ${SN}`, "#ffe28a", "center");
  }
  plate(1090, 472, 160, 52, 26, 0.96);
  txt("Attack", 1170, 506, `22px ${SF}`, "#fff", "center");
}
/**
 * The command screen [u] seconds after it came up: slot 1 is tapped, its list opens, [skill] (1-4) is picked and the
 * list closes; then Attack (not with [attack] false). With [skill] 0 (auto) only Attack is tapped.
 */
function commandScreen(u, skill, attack = true) {
  const end = skill ? 2.8 : 0.8, a = skill ? 2.25 : 0.2;
  if (u < 0 || (attack && u >= end)) return;
  c.save();
  c.globalAlpha *= seg(u, 0, 0.2) * (attack ? 1 - seg(u, end - 0.2, end) : 1);
  const open = skill ? seg(u, 0.65, 0.9) * (1 - seg(u, 1.9, 2.1)) : 0;
  commandBar(skill && u > 0.55 && u < 2.1 ? 0 : -1, skill && u > 1.9 ? skill : 0);
  skillRow(open, u > 1.5 ? skill : -1, PORTRAIT_X[0]);
  c.restore();
  if (skill) {
    tap(PORTRAIT_X[0], PORTRAIT_Y, seg(u, 0.3, 0.75));
    tap(SKILL_X[skill], SKILL_Y, seg(u, 1.35, 1.8));
  }
  if (attack) tap(1170, 498, seg(u, a, a + 0.45));
}

function drawBattle(s, now, t) {
  const sk = SKILLS[s.skill];
  // the battle's own clock stands still while the command screen is used
  const u = now < 1.1 ? now : Math.max(1.1, now - s.lead);
  world(s.cam0 * 0.4 + 460, t);
  snow(t, 0);
  c.fillStyle = "rgba(4,8,26,.28)";
  c.fillRect(0, 0, W, H);
  const e = ez(seg(u, 0.1, 0.55)), die = seg(u, 2.9, 3.55);
  const a1 = seg(u, 1.5, 2.2), a2 = seg(u, 2.3, 2.95);
  const struck = (sk.hit && u > 1.8 && u < 2.05) || (u > 2.55 && u < 2.85) ? 1 : 0;
  golem(900 + (1 - e) * 300, 470, 1.28, struck, die, t);
  for (let i = 3; i >= 0; i--) {
    let x = 360 - i * 72 - (1 - e) * 300, swing = 0;
    const y = 430 + (i % 2) * 46;
    if (i === 0 && sk.hit && a1 > 0 && a1 < 1) (x += 300 * Math.sin(Math.PI * a1)), (swing = ez((a1 - 0.25) * 3));
    if (i === 2 && a2 > 0 && a2 < 1) (x += 380 * Math.sin(Math.PI * a2)), (swing = ez((a2 - 0.25) * 3));
    hero(x, y, P[i], t * 3 + i, 0, 1.12, swing);
    if (!sk.hit && a1 > 0 && u < 2.6) {
      const p = seg(u, 1.6, 2.6);
      c.globalCompositeOperation = "lighter";
      c.strokeStyle = `rgba(255,214,130,${1 - p})`;
      c.lineWidth = 5;
      c.beginPath();
      c.ellipse(x, y - 60 * p, 42, 13, 0, 0, 7);
      c.stroke();
      c.globalCompositeOperation = "source-over";
    }
  }
  c.drawImage(vig, 0, 0);
  if (sk.hit) slash(seg(u, 1.75, 2.15), 1, s.skill === 2 ? 60 : 120);
  slash(seg(u, 2.5, 2.9), -1, 120);
  if (sk.hit) damage(seg(u, 1.83, 2.55), sk.hit, 860);
  damage(seg(u, 2.59, 3.45), FOE_HP - sk.hit, 950);
  const hp = 1 - sk.share * ez(seg(u, 1.83, 2.15)) - (1 - sk.share) * ez(seg(u, 2.59, 2.95));
  if (die < 1) {
    c.globalAlpha = e * (1 - die);
    txt("Rime Golem", 430, 58, `20px ${SF}`);
    c.fillStyle = "rgba(6,8,20,.85)";
    c.fillRect(428, 68, 284, 12);
    c.fillStyle = lg(c, 430, 0, 710, 0, [0, "#ffce5c"], [1, "#e5533c"]);
    c.fillRect(430, 70, 280 * hp, 8);
    c.globalAlpha = 1;
  }
  commandScreen(now - 0.45, s.skill);
}

function drawMoment(run, T, t) {
  c.setTransform(1, 0, 0, 1, 0, 0);
  c.globalAlpha = 1;
  const i = stepAt(run, T), s = run.steps[i], u = cl(T - s.at, 0, s.d);
  if (s.kind === "battle" && u < 3.75 + s.lead) drawBattle(s, u, t);
  else drawField(run, i, u, t);
  // the changes of scene: a white flash into a battle, dark out of it and in and out of the map
  const next = run.steps[i + 1];
  let white = 0, dark = 0;
  if (next && next.kind === "battle") white = 1 - (s.d - u) / 0.2;
  if (s.kind === "battle") (white = 1 - u / 0.25), (dark = 1 - Math.abs(u - 3.75 - s.lead) / 0.25);
  if (s.kind === "enter") dark = 1 - u / 0.4;
  if (s.kind === "leave") dark = 0.85 * seg(u, 0.2, s.d);
  if (white > 0 || dark > 0) {
    c.fillStyle = white > 0 ? `rgba(240,250,255,${cl(white)})` : `rgba(2,4,12,${cl(dark)})`;
    c.fillRect(0, 0, W, H);
  }
  txt("Mock-up drawn for this project, not the real game", 14, H - 10, `12px ${SN}`, "rgba(255,255,255,.65)", "left", 0);
}
