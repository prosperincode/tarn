'use strict';
/* node tools/fill_album.js [how many] [folder]
   Finishes that many boards in the web game, without a screen, and writes what a player would then have on their phone. For looking at the
   boards sheet with a full album. It lies in tools/, so it is in no app. Writes two files, into tools/sheets/ if no folder is named:
   album.json   for the web game: paste its text into fill(…) in the browser's console, where
                fill = (o) => Object.entries(o).forEach(([k, v]) => localStorage.setItem(k, v)), and load the page again
   tarn2.xml    for the app on an emulator, with the app closed:
                adb push tarn2.xml /data/local/tmp/
                adb shell "run-as com.prosperincode.tarn cp /data/local/tmp/tarn2.xml shared_prefs/tarn2.xml" (a debug build), or as root
                into /data/data/com.prosperincode.tarn/shared_prefs/ (the speed build; the file must belong to the app) */
const fs = require('fs'),
  path = require('path'),
  load = require('./load.js');
const count = +(process.argv[2] || 200),
  folder = process.argv[3] || path.join(__dirname, 'sheets');
const store = new Map(),
  { game, world } = load(store),
  D = [
    [1, 0],
    [0, 1],
    [-1, 0],
    [0, -1],
  ];
world.navigator.vibrate = undefined;
const g = game.create({});
g.glass = { lost: false, render() {} };
g.gw = 12;
g.resize(390, 844);
g.start();

/* an eighth on the path, a third days, every third one from yesterday back, nearly half endless, the rest bonus */
const now = new Date(),
  day = (back) => {
    const t = new Date(now.getFullYear(), now.getMonth(), now.getDate() - back);
    return 'd' + (t.getFullYear() * 10000 + (t.getMonth() + 1) * 100 + t.getDate());
  };
const n = { p: Math.min(game.path.length, Math.round(count * 0.12)), d: Math.round(count * 0.33), e: Math.round(count * 0.45) };
const keys = [
  ...game.path.slice(0, n.p).map((e) => e.key),
  ...Array.from({ length: n.d }, (_, i) => day(i * 3 + 1)),
  ...Array.from({ length: n.e }, (_, i) => 'e' + (i + 1)),
  ...Array.from({ length: Math.max(0, count - n.p - n.d - n.e) }, (_, i) => 'b' + (i + 1)),
];
keys.forEach((key, i) => {
  g.light = game.lights[i % 5 === 4 ? 1 : 0];
  g.start(key);
  for (const m of g.spec.sol) {
    const [x, y] = g.at(m[0]);
    g.down(x, y);
    for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
    g.up();
    for (let k = 0; k < 90; k++) g.update(1 / 60);
  }
  if (!g.done[key]) throw new Error(key + ' was not finished');
});
g.start(game.path[Math.min(n.p, game.path.length - 1)].key);

const s = (k) => JSON.parse(store.get('calm.tarn2.' + k) || 'null'),
  put = { far: s('far') || 0, bonus: s('bonus') || 0 },
  mil = (v) => Math.round(v * 1000);
for (const [key, d] of Object.entries(s('done'))) {
  put['done.' + key] = d.ways.join(' ');
  put['keep.' + key] = [d.keep.light + (d.keep.shore ? ':' + d.keep.shore : ''), ...d.keep.stones.map((t) => [t.id, t.kind, mil(t.s), mil(t.dx)].join(':'))].join(' ');
}
fs.mkdirSync(folder, { recursive: true });
fs.writeFileSync(path.join(folder, 'album.json'), JSON.stringify(Object.fromEntries([...store].filter(([k]) => k.startsWith('calm.tarn2.')))));
fs.writeFileSync(
  path.join(folder, 'tarn2.xml'),
  `<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n${Object.entries(put).map(([k, v]) => `    <string name="${k}">${v}</string>\n`).join('')}</map>\n`,
);
console.log(`${Object.keys(s('done')).length} finished boards in ${folder}`);
