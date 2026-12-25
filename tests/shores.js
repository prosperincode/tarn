'use strict';
/* node tests/shores.js, or as part of node tests/run.js
   Five places on one lake: the first shore stays as it was, no lean makes the water brighter or the sun darker, the hills of one shore
   turn into those of the next before a stone is above the water, and a finished picture remembers where it was made. */
const crypto = require('crypto');
const load = require('../tools/load.js');
const FRAME = 1 / 60,
  print = (x) => crypto.createHash('sha1').update(JSON.stringify(x)).digest('hex').slice(0, 12),
  lit = (c) => {
    const lin = (v) => (v <= 0.03928 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4);
    return 0.2126 * lin(c[0]) + 0.7152 * lin(c[1]) + 0.0722 * lin(c[2]);
  };

function page({ quiet = false, store = new Map(), key } = {}) {
  const w = load(store);
  w.Quiet.matches = quiet;
  for (const k of ['tone', 'noise', 'drone', 'bell']) w.Sfx[k] = () => {};
  const g = w.game.create({}),
    seen = { s: null };
  g.glass = { lost: false, render: (s) => (seen.s = { ...s, parts: [...s.parts] }) };
  g.gw = 12;
  if (key) g.start(key);
  g.resize(390, 844);
  if (key) g.start(key);
  const run = (n) => {
    for (let i = 0; i < n; i++) g.update(FRAME);
  };
  const finish = () => {
    for (const m of g.spec.sol) {
      run(40);
      const [a, b] = [g.at(m[0]), [[1, 0], [0, 1], [-1, 0], [0, -1]][m[1]]];
      g.down(a[0], a[1]);
      for (let k = 1; k <= 4; k++) g.move(a[0] + b[0] * 13 * k, a[1] + b[1] * 13 * k);
      g.up();
    }
    for (let i = 0; i < 2000 && g.state !== 'keep'; i++) g.update(FRAME);
    run(90);
  };
  return { w, g, seen, run, finish, store };
}
const one = (n) => [1, 2, 3, 4, 5].map((i) => (i === n ? 1 : 0));

module.exports = (same) => {
  const w = load(),
    A = w.game.art,
    hills = load.lake(w.seeded).ridges();

  /* ---------- the first shore. Prints of the game before there were five, taken on 25 December 2026 */
  const words = ['sky0', 'sky1', 'sky2', 'sun', 'mist', 'deep', 'mid', 'key', 'amb', 'hill', 'glow', 'disc', 'star', 'sunY'],
    all = (shore) => ['dawn', 'moon'].flatMap((n) => [...Array(41)].map((_, i) => ((L) => words.map((k) => L[k]))(A.light(n, i / 40, shore))));
  same('the hills of the first shore are as they were', print([...hills[0]].map((v) => +v.toFixed(6))), '273e4130a6c7');
  same('its light too', print(all(undefined)), '25bc0fc2668a');
  same('by its number', print(all(1)), '25bc0fc2668a');
  same('and as the only part of the picture', print(all(one(1))), '25bc0fc2668a');

  /* ---------- the hills and the leans */
  same('five sets of hills', hills.map((d) => d.length), Array(5).fill(4096));
  same('no hill is taller than the shader looks for', hills.map((d) => d.every((v) => v > 0 && v <= (d === hills[0] ? 0.21 : 0.2051))), Array(5).fill(true));
  same('no two alike', new Set(hills.map((d) => print([...d]))).size, 5);
  same('five leans, and the first shore has none', [A.LEAN.length, A.LEAN[0]], [5, null]);
  for (let n = 2; n <= 5; n++) {
    const by = Object.values(A.LEAN[n - 1]).flat(2);
    same(`shore ${n}: at most 15 of 255`, Math.max(...by.map(Math.abs)) <= 15, true);
    for (const name of ['dawn', 'moon'])
      for (let i = 0; i <= 20; i++) {
        const here = A.light(name, i / 20, n),
          home = A.light(name, i / 20);
        /* rounding to whole steps can make up for less than half a step */
        const over = ['cSky0', 'cSky1', 'cSky2', 'cMist', 'cMid', 'cDeep'].filter((k) => lit(here[k]) > lit(home[k].map((v) => v + 0.5 / 255)));
        same(`shore ${n}, ${name} ${i / 20}: neither sky nor water is brighter`, over, []);
        same(`shore ${n}, ${name} ${i / 20}: the sun is no darker`, lit(here.cSun.map((v) => v + 0.5 / 255)) >= lit(home.cSun), true);
        same(`shore ${n}, ${name} ${i / 20}: sun, stars and glow are the same`, ['glow', 'disc', 'star', 'sunY', 'ink', 'ui', 'rim'].filter((k) => here[k] !== home[k]), []);
      }
  }
  const half = A.light('dawn', 0.3, [0, 0.5, 0, 0, 0.5]),
    ends = [A.light('dawn', 0.3, 2), A.light('dawn', 0.3, 5)];
  same('halfway is the middle of the two', half.cSky1.every((v, i) => Math.abs(v - (ends[0].cSky1[i] + ends[1].cSky1[i]) / 2) <= 0.51 / 255), true);
  same('in the hills too', half.cHill.every((v, i) => Math.abs(v - (ends[0].cHill[i] + ends[1].cHill[i]) / 2) <= 0.51 / 255), true);
  same('and nothing is missing from it', Object.keys(half).sort(), Object.keys(ends[0]).sort());

  /* ---------- what the chip is given */
  {
    const sent = [],
      chip = new Proxy({}, {
        get: (t, k) =>
          k === 'texSubImage2D' ? (...a) => a[4] === 1024 && sent.push({ d: a[8], copy: a[8].slice() }) : k === 'getProgramParameter' ? (p, q) => (q === 'LINK' ? true : 0) : k === 'LINK_STATUS' ? 'LINK' : () => ({}),
      }),
      lake = load.lake(w.seeded).on({ addEventListener() {}, getContext: () => chip });
    lake.shore(one(3));
    lake.shore(one(3));
    same('the same shore is sent once', sent.length, 1);
    same('and it is that shore', sent[0].copy.every((v, i) => v === hills[2][i]), true);
    lake.shore([0, 0, 0.75, 0.25, 0]);
    lake.shore([0, 0, 0.5, 0.5, 0]);
    same('halfway is between the two', sent[2].copy.every((v, i) => Math.abs(v - (hills[2][i] + hills[3][i]) / 2) < 1e-6), true);
    same('nothing new is made on the way', sent[1].d === sent[2].d, true);
    lake.build();
    lake.shore([0, 0, 0.5, 0.5, 0]);
    same('after lost graphics the hills are sent again', sent.length, 4);
  }

  /* ---------- which shore a board is on */
  for (const e of w.game.path) same(`${e.key} is on its own shore`, page({ key: e.key }).g.parts, one(e.shore));
  for (const key of ['d20270104', 'e1', 'b2']) same(`${key} is on the first`, page({ key }).g.parts, one(1));

  /* ---------- the live lake is lit like its shore, at rest and on the way */
  const at = require('../tools/kinds.js')(w).shore;
  const near = (L, want) => ['cSky1', 'cMid', 'cSun', 'cHill'].every((k) => L[k].every((v, i) => Math.abs(v - want[k][i]) <= 1.01 / 255));
  for (let n = 1; n <= 5; n++) {
    const p = page({ key: at(n) });
    p.run(1);
    p.g.paintLake();
    same(`shore ${n}: the lake has its light`, near(p.seen.s.L, A.light(p.g.light, p.g.mood().p, n)), true);
    const flat = [],
      real = p.w.game.art.light;
    p.w.game.art.light = (...a) => (flat.push(a[2]), real(...a));
    p.g.glass = null;
    try {
      p.g.paint(new Proxy({}, { get: () => () => ({ addColorStop() {} }), set: () => true }));
    } catch (e) {
      /* a page without a screen cannot paint it to the end. The light is asked for first */
    }
    same(`shore ${n}: and so has the flat version`, flat[0], one(n));
  }

  /* ---------- a board opened from the sheet, with no picture to come back from */
  for (const [from, to] of [[at(1), at(3)], [at(4), 'e1']]) {
    const p = page({ key: from });
    p.run(120);
    p.g.start(to);
    let wet = true,
      lit = true;
    while (p.g.walk) {
      p.run(1);
      p.g.paintLake();
      wet &&= p.g.rise === 0 || !p.g.walk;
      lit &&= near(p.seen.s.L, A.light(p.g.light, p.g.mood().p, p.g.parts));
    }
    same(`${from} to ${to}: no stone rises before the hills are there`, wet, true);
    same(`${from} to ${to}: the light goes with the hills`, lit, true);
    p.run(60);
    same(`${from} to ${to}: then they rise`, p.g.rise, 1);
  }
  {
    const p = page({ key: at(2, 0) });
    p.run(30);
    p.g.start(at(2, 1));
    p.run(1);
    same('on the same shore they rise at once, as before', p.g.rise > 0, true);
  }

  /* ---------- from one shore to the next */
  const last = w.game.path.filter((e) => e.shore === 1).at(-1).key;
  {
    const p = page({ key: last });
    p.finish();
    same('the last board of the first shore is finished', [p.g.state, p.g.parts], ['keep', one(1)]);
    p.g.button('next');
    p.g.paintLake();
    same('nothing jumps: the first picture is still the old shore', p.seen.s.parts, one(1));
    let frames = 0,
      was = 0,
      most = 0,
      wet = true,
      whole = true;
    while (p.g.walk && frames < 300) {
      p.run(1);
      p.g.paintLake();
      const s = p.seen.s.parts;
      whole &&= Math.abs(s.reduce((a, v) => a + v, 0) - 1) < 1e-9 && s[1] >= was;
      most = Math.max(most, s[1] - was);
      was = s[1];
      wet &&= p.g.rise === 0;
      frames++;
    }
    same('it takes 0.6 s', Math.abs(frames * FRAME - 0.6) <= FRAME * 1.01, true);
    same('always one lake, and never back', whole, true);
    same('in small steps', most < 0.05, true);
    same('no stone is above the water before it is done', [wet, p.g.come > 0], [true, true]);
    same('then it is the second shore, and only that', [p.g.key, p.g.parts], [at(2), one(2)]);
  }
  {
    const p = page({ key: last });
    p.finish();
    p.g.button('next');
    p.g.holding = true;
    let n = 0;
    while (p.g.walk && n++ < 100) p.run(1);
    same('a thumb hurries it, and it is still there before the stones', [n < 14, p.g.rise, p.g.parts], [true, 0, one(2)]);
  }
  {
    const p = page({ key: last, quiet: true });
    p.finish();
    p.g.button('next');
    p.g.paintLake();
    same('with less motion it changes at once', [p.g.walk, p.seen.s.parts], [null, one(2)]);
  }
  {
    const p = page({ key: at(4) });
    p.run(1);
    p.g.start(at(5));
    p.run(12);
    const now = [...p.g.parts];
    p.g.start(at(3));
    p.g.paintLake();
    same('another board on the way: it goes on from where it is', p.seen.s.parts, now);
    p.run(60);
    same('and arrives', [p.g.walk, p.g.parts], [null, one(3)]);
    p.g.start(at(3, 1));
    same('the same shore: nothing to do', [p.g.walk, p.g.parts], [null, one(3)]);
  }

  /* ---------- the finished picture */
  for (const [key, shore] of [[at(1), undefined], [at(2), 2], [at(5), 5], ['e1', undefined]]) {
    const p = page({ key });
    p.finish();
    same(`${key}: the picture knows its shore`, p.g.done[key].keep.shore, shore);
    let kept = null;
    p.w.world.Lake = { still: () => ({ size() {}, render: (s) => (kept = s) }) };
    const show = (d) => (p.w.game.art.keep({ drawImage() {}, getTransform: () => ({ a: 1 }) }, 240, 300, d), kept);
    const d = p.g.done[key].keep;
    same(`${key}: and is drawn there`, [show(d).parts, kept.L.sky1], [one(shore || 1), A.light(d.light, 1, shore || 1).sky1]);
    const { shore: gone, ...old } = d;
    same(`${key}: a picture from before is on the first shore`, [show(old).parts, kept.L.sky1], [one(1), A.light(d.light, 1).sky1]);
    for (const bad of [0, 6, -1, 2.5, '3', null, 'x']) same(`${key}: a damaged shore, ${JSON.stringify(bad)}, is the first`, [show({ ...d, shore: bad }).parts, kept.L.sky1], [one(1), A.light(d.light, 1).sky1]);
    /* closed and opened again on the finished picture */
    const again = page({ store: p.store, key });
    same(`${key}: opened again it is on its shore at once`, [again.g.walk, again.g.parts], [null, one(shore || 1)]);
  }
};

if (require.main === module) {
  let n = 0,
    bad = 0;
  module.exports((what, a, b) => {
    n++;
    if (JSON.stringify(a) !== JSON.stringify(b)) {
      bad++;
      console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
    }
  });
  console.log(bad ? `${bad} of ${n} differ` : `all ${n} checks on the shores pass`);
  process.exitCode = bad ? 1 : 0;
}
