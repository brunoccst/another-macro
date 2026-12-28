// Films scene.js: writes ../dungeon-run.webp (no sound), ../dungeon-run.mp4 (with sound) and the
// stills ../dungeon-run-1.jpg to -4.jpg. Run: node film.js. Needs Playwright, ffmpeg, python (sound.py).
const { chromium } = require("playwright");
const { execFileSync } = require("child_process");
const fs = require("fs");
const os = require("os");
const path = require("path");

const SECONDS = 14.8;
const FPS = 24;
const STILLS = [3.6, 5.4, 9.12, 13.6];

(async () => {
  const out = path.join(__dirname, "..", "dungeon-run");
  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), "demo-"));
  const browser = await chromium.launch({ args: ["--allow-file-access-from-files"] });
  const page = await browser.newPage();
  await page.goto("file://" + path.join(__dirname, "index.html"), { waitUntil: "load" });
  const shoot = async (t, file) => {
    const url = await page.evaluate((t) => frame(t), t);
    fs.writeFileSync(file, Buffer.from(url.split(",")[1], "base64"));
  };
  const count = Math.round(SECONDS * FPS);
  for (let i = 0; i < count; i++) await shoot(i / FPS, path.join(tmp, String(i).padStart(4, "0") + ".jpg"));
  for (const [i, t] of STILLS.entries()) await shoot(t, path.join(tmp, `still${i + 1}.jpg`));
  await browser.close();

  const ff = (...args) => execFileSync("ffmpeg", ["-v", "error", "-y", ...args], { stdio: "inherit" });
  const frames = ["-framerate", String(FPS), "-i", path.join(tmp, "%04d.jpg")];
  const wav = path.join(tmp, "sound.wav");
  execFileSync("python3", [path.join(__dirname, "sound.py"), wav], { stdio: "inherit" });
  ff(...frames, "-vf", "fps=12,scale=800:-1:flags=lanczos", "-c:v", "libwebp_anim", "-q:v", "55",
    "-compression_level", "5", "-loop", "0", out + ".webp");
  ff(...frames, "-i", wav, "-vf", "scale=960:-2", "-c:v", "libx264", "-crf", "26", "-preset", "slow",
    "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "96k", "-movflags", "+faststart", "-shortest", out + ".mp4");
  STILLS.forEach((_, i) =>
    ff("-i", path.join(tmp, `still${i + 1}.jpg`), "-vf", "scale=640:-1:flags=lanczos", "-q:v", "4", `${out}-${i + 1}.jpg`));
  fs.rmSync(tmp, { recursive: true });
})();
