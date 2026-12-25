'use strict';
/* node tests/phases.js, or as part of node tests/run.js
   Hides, closes and reopens the web game in every phase of a board, with a store that remembers, and looks at what comes back:
   the same move of an unfinished board, or the finished picture of a finished one. */
const load = require('../tools/load.js');
const loaded = load(),
  /* boards are asked for by what they are, so that the path may change */
  kinds = require('../tools/kinds.js')(loaded);
const KEYS = loaded.game.path.map((e) => e.key),
  FIRST = KEYS[0];
const PHONE = { w: 390, h: 844, top: 74, foot: 24 },
  D = [
    [1, 0],
    [0, 1],
    [-1, 0],
    [0, -1],
  ];

/* a page with the game open on it. sounds: every note, drone and vibration it asked for */
function page(store) {
  const world = load(store),
    sounds = [];
  for (const k of ['bell', 'tone', 'noise', 'drone']) world.Sfx[k] = () => sounds.push(k);
  world.phone.vibrate = () => sounds.push('buzz');
  /* what shell.js does when it opens the game */
  const open = () => {
    const g = world.game.create({});
    g.glass = { lost: false, render: (s) => (g.seen = { e: s.e, piles: g.piles.filter((p) => p.st.length).length }) };
    /* nothing here looks at the water, so it is worked out coarsely */
    g.gw = 12;
    g.top = PHONE.top;
    g.foot = PHONE.foot;
    g.resize(PHONE.w, PHONE.h);
    g.start();
    g.resize(PHONE.w, PHONE.h);
    return g;
  };
  return { ...world, sounds, open };
}
const run = (g, n) => {
  for (let i = 0; i < n; i++) g.update(1 / 60);
};
const drag = (g, m) => {
  const [x, y] = g.at(m[0]);
  g.down(x, y);
  for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
  g.up();
};
const saved = (store, k) => JSON.parse(store.get('calm.tarn2.' + k) || 'null');
/* a finished board may be in play only while its last pile is in the air or still settling */
const adrift = (g) => g.state === 'play' && g.sim.solved() && !g.fl.length && g.settled();
const until = (state, wait) => (g) => {
  while (g.state !== state || g.stateT < wait) run(g, 1);
};

const MOMENTS = [
  ['in the air', (g) => run(g, 2)],
  ['still settling', (g) => { while (g.fl.length) run(g, 1); }],
  ['hush', until('hush', 0.1)],
  ['release', until('release', 1)],
  ['keep, before the buttons', until('keep', 0)],
  ['keep', until('keep', 2)],
];
/* hidden first, as a phone does, or gone at once, as in a crash */
const WAYS = [
  ['hidden', (g) => g.leave()],
  ['killed', () => {}],
];

module.exports = function phases(same) {
  for (const key of [FIRST, kinds.at(-1), 'd20270104', 'e3', 'b2'])
    for (const [when, get] of MOMENTS)
      for (const [how, go] of WAYS) {
        const what = `${key} ${how}, ${when}:`,
          store = new Map(),
          a = page(store),
          g = a.open();
        g.start(key);
        g.spec.sol.forEach((m, i, all) => {
          drag(g, m);
          if (i < all.length - 1) run(g, 60);
        });
        get(g);
        go(g);
        const done = saved(store, 'done'),
          b = page(store),
          r = b.open();
        same(what + ' board', r.key, key);
        same(what + ' phase', r.state, 'keep');
        same(what + ' moves', r.hist, g.hist);
        same(what + ' silent', b.sounds, []);
        /* the first picture is the finished one, and the buttons are there */
        r.draw(b.world.document.createElement('canvas').getContext('2d'));
        same(what + ' picture', r.seen, { e: 1, piles: 1 });
        same(what + ' buttons', r.btns.map((q) => q.id), ['again', 'next', 'pic']);
        run(r, 120);
        same(what + ' silent later', b.sounds, []);
        same(what + ' still there', r.state, 'keep');
        same(what + ' nothing counted twice', saved(store, 'done'), done);
        same(what + ' not a new line in the play log', b.Log.cur, null);
        r.leave();
        /* and closing it again changes nothing */
        same(what + ' again', page(store).open().state, 'keep');
        /* the buttons work at once */
        let pic = null;
        const n = page(store).open(),
          next = n.after(key);
        n.onPicture = (d) => (pic = d);
        n.button('pic');
        same(what + ' its picture', pic, done && done[key].keep);
        n.button('next');
        same(what + ' next', [n.key, n.state, n.hist], [next, 'play', []]);
        const o = page(new Map([...store, ['calm.tarn2.now', JSON.stringify({ key, hist: g.hist, over: false })]])).open();
        same(what + ' the stored flag is not believed', o.state, 'keep');
        o.button('again');
        same(what + ' once more', [o.key, o.state, o.hist], [key, 'play', []]);
      }

  /* an unfinished board comes back at the same move, whatever the flag says */
  for (const key of [kinds.moss(), kinds.rich(), 'd20270104', 'e7'])
    for (const [how, go] of WAYS) {
      const store = new Map(),
        g = page(store).open();
      g.start(key);
      for (const m of g.spec.sol.slice(0, -1)) {
        drag(g, m);
        go(g);
        for (const over of [false, true]) {
          store.set('calm.tarn2.now', JSON.stringify({ ...saved(store, 'now'), over }));
          const r = page(store).open();
          same(`${key} ${how} after move ${g.hist.length}`, [r.key, r.state, r.hist, [...r.sim.c]], [key, 'play', g.hist, [...g.sim.c]]);
        }
      }
    }

  /* a clean screen has no buttons, so there a finished picture would be the end of the road. It opens the next board instead */
  {
    const store = new Map(),
      p = page(store),
      g = p.open();
    g.start(KEYS[2]);
    for (const m of g.spec.sol) drag(g, m);
    const c = p.game.create({ clean: true });
    c.resize(PHONE.w, PHONE.h);
    c.start();
    same('clean screen after a finished board', [c.key, c.state, c.hist], [KEYS[3], 'play', []]);
  }

  /* a finished board whose record was lost gets it back. One that has it is left alone */
  {
    const store = new Map(),
      g = page(store).open();
    g.start(KEYS[3]);
    for (const m of g.spec.sol) drag(g, m);
    const done = saved(store, 'done');
    store.delete('calm.tarn2.done');
    page(store).open();
    same('a lost record is made again', saved(store, 'done'), done);
  }

  /* damaged moves: as many as can be read */
  for (const [hist, n] of [[undefined, 0], [null, 0], [{}, 0], ['x', 0], [[null], 0], [[[0, 9]], 0], [[[999, 0]], 0], [[[0, 0], 'x', [2, 2]], 1]])
    for (const over of [false, true]) {
      const g = page(new Map([['calm.tarn2.now', JSON.stringify({ key: FIRST, hist, over })]])).open();
      same('damaged moves ' + JSON.stringify(hist), [g.key, g.state, g.hist.length], [FIRST, 'play', n]);
    }

  /* making a board can take a while, so the open one is saved whole and nothing makes it again */
  for (const key of ['d20270104', 'e7', 'e31', 'b3']) {
    const spec = page(new Map()).game.make(key[0], +key.slice(1)),
      now = (more) => new Map([['calm.tarn2.now', JSON.stringify({ key, hist: spec.sol.slice(0, 2), over: false, ...more })]]),
      open = (store) => {
        const p = page(store),
          asked = [],
          { make, making } = p.game;
        p.game.make = (k, n) => (asked.push(k + n), make(k, n));
        p.game.making = (k, n, goOn) => (asked.push('ahead ' + k + n), making(k, n, goOn));
        return { g: p.open(), asked };
      };
    const store = now({ board: spec }),
      { g, asked } = open(store);
    same(key + ' comes back as it was saved', [g.key, g.spec, g.hist], [key, spec, spec.sol.slice(0, 2)]);
    g.undo();
    same(key + ' undo', g.hist, spec.sol.slice(0, 1));
    g.restart();
    same(key + ' restart', [...g.sim.c], spec.c);
    for (const m of spec.sol) drag(g, m);
    until('hush', 0)(g);
    same(key + ' made nothing', asked, []);
    const b = open(store);
    b.g.button('again');
    b.g.start(key);
    same(key + ' again makes nothing', [b.g.state, b.g.hist, b.g.spec, b.asked], ['play', [], spec, []]);
    /* a save without its board, or with a damaged one, still opens at the same move */
    if (key === 'e7')
    for (const board of [undefined, null, 5, {}, { ...spec, c: spec.c.slice(1) }, { ...spec, sol: spec.sol.slice(1) }, { ...spec, w: 0 }, { ...spec, rock: [99] }, { ...spec, white: 'x' }, { ...spec, ends: -1 }, { ...spec, ends: 'x' }]) {
      const kept = now({ board }),
        r = open(kept);
      same(`${key} without its board, ${JSON.stringify(board)}`, [r.g.key, r.g.spec, r.g.hist, r.asked], [key, spec, spec.sol.slice(0, 2), [key]]);
      same(key + ' is saved whole from then on', saved(kept, 'now').board, spec);
    }
  }

  /* the next board is made while the finished picture stands, a little in each frame, and is the same board */
  {
    const p = page(new Map()),
      { game } = p,
      g = p.open(),
      asked = [];
    let frames = 0;
    g.start('e12');
    for (const m of g.spec.sol) drag(g, m);
    until('keep', 0)(g);
    const make = game.make;
    game.make = (k, n) => (asked.push(k + n), make(k, n));
    /* a clock that goes on by 1 ms each time it is read: 4 ms are over after a few looks */
    const real = p.world.performance;
    let t = 0,
      most = 0;
    p.world.performance = { now: () => ++t };
    while (!g.ahead || !g.ahead.spec) {
      const from = t;
      run(g, 1);
      most = Math.max(most, t - from);
      frames++;
    }
    p.world.performance = real;
    same('a little in each frame', [most <= 8, frames > 1], [true, true]);
    const ahead = g.ahead.spec;
    g.button('next');
    same('next opens the board that was made ahead', [g.key, g.spec === ahead, asked], ['e13', true, []]);
    same('and it is the board', g.spec, make('e', 13));
    same('nothing is left over', g.ahead, null);
    /* however often it is interrupted */
    for (const key of ['e13', 'e33', 'd20270102', 'b5']) {
      let n = 0;
      const w = game.making(key[0], +key.slice(1), () => n++ % 3 !== 0);
      let r = w.next(),
        stops = 0;
      while (!r.done) {
        stops++;
        r = w.next();
      }
      /* it can stop once before each of its 24 tries. More than that means that charts were put down half way too */
      same(`${key} made in many steps`, [r.value, stops > (key === 'b5' ? 0 : 24)], [make(key[0], +key.slice(1)), true]);
    }
    /* half made when the player goes on: it is finished at once */
    for (const m of g.spec.sol) drag(g, m);
    until('keep', 0)(g);
    g.ahead = null;
    const a = { key: 'e14', end: 0, spec: null };
    a.work = game.making('e', 14, () => performance.now() < a.end);
    a.work.next();
    g.ahead = a;
    g.button('next');
    same('half made', [g.key, g.spec, asked], ['e14', make('e', 14), []]);
  }

  /* boards are made in another way since December 2026. What was saved before is left where it is, and not used */
  {
    const old = [['calm.tarn.now', JSON.stringify({ key: 'e5', hist: [[1, 1]] })], ['calm.tarn.done', '{"e5":{"ways":[3]}}'], ['calm.tarn.light', '"moon"']],
      store = new Map(old),
      g = page(store).open();
    for (const m of g.spec.sol) drag(g, m);
    same('the old store', [g.key, Object.keys(g.done), old.map(([k]) => store.get(k))], [FIRST, [FIRST], old.map(([, v]) => v)]);
  }

  /* what a finished board says */
  for (const [ends, found, want] of [
    [0, 1, 'Resting places found: 1'],
    [0, 4, 'Resting places found: 4'],
    [1, 1, 'The only place it could rest'],
    [2, 1, 'Resting places found: 1 of 2'],
    [3, 2, 'Resting places found: 2 of 3'],
    [2, 2, 'Every resting place found: 2'],
  ]) {
    const g = page(new Map()).open();
    g.start('e1');
    g.spec = { ...g.spec, ends };
    g.done = { e1: { ways: [...Array(found)].map((_, i) => 100 + i) } };
    same(`${found} of ${ends}`, g.line(), want);
  }

  /* a save that cannot be read opens the first board. So does one from before December 2026, when the boards were p0 to p15 */
  for (const now of [{ key: 'p0', hist: [[0, 0]] }, { key: 'p5', hist: [], over: false }, { key: 'p15', hist: [], over: true }, { key: 'p99', hist: [], over: true }, { key: 'x3', hist: [], over: false }, { key: 'p', hist: [] }, { key: 'p-1', hist: [] }, {}])
    same('unknown board ' + now.key, page(new Map([['calm.tarn2.now', JSON.stringify(now)]])).open().key, FIRST);

  /* everything a player can do, at random */
  const store = new Map(),
    p = page(store),
    r = p.seeded(11),
    met = {};
  let g = p.open(),
    lost = 0,
    solves = 0;
  const ways = () => Object.values(saved(store, 'done') || {}).reduce((n, d) => n + d.ways.length, 0);
  for (let i = 0; i < 12000; i++) {
    const was = g.sim.solved(),
      q = r();
    let did = 'wait';
    if (q < 0.45) {
      did = 'move';
      const n = g.hist.length,
        s = g.spec.sol,
        all = g.sim.moves(),
        m = g.hist.every((h, k) => String(h) === String(s[k])) && r() < 0.95 ? s[n] : all.length ? r.pick(all) : null;
      if (m) drag(g, m);
      if (!was && g.sim.solved()) solves++;
    } else if (q < 0.5) {
      did = 'undo';
      g.undo();
    } else if (q < 0.51) {
      did = 'restart';
      g.restart();
    } else if (q < 0.55) {
      did = 'hide';
      g.leave();
    } else if (q < 0.62) {
      did = 'reopen';
      const at = g.state === 'play' && was ? 'landing' : g.state,
        found = ways(),
        want = [g.key, g.hist, g.sim.solved() ? 'keep' : 'play'];
      met[at] = (met[at] || 0) + 1;
      if (r() < 0.5) g.leave();
      /* a thumb is never down here, so hiding makes no move */
      g = p.open();
      same(`random step ${i}, reopened in ${at}`, [g.key, g.hist, g.state, ways()], [...want, found]);
    } else if (q < 0.65) {
      did = 'next';
      if (g.state === 'keep') g.button(r() < 0.8 ? 'next' : 'again');
      /* the made boards take longest to open, so not too many of them */
      if (g.key[0] !== 'p' && r() < 0.5) g.start(r.pick(KEYS));
    } else run(g, r.int(1, 60));
    if (adrift(g)) {
      lost++;
      if (lost < 4) same(`random step ${i}, ${did}: finished, but still in play`, g.key + ' ' + g.state, 'on its way to keep');
    }
  }
  same('a finished board was never left in play', lost, 0);
  /* the test itself: every phase was met often enough to mean something */
  same('random play met everything', solves > 100 && ['play', 'landing', 'hush', 'release', 'keep'].every((k) => met[k] >= 5), true);
  return { solves, met };
};

if (require.main === module) {
  let checks = 0,
    bad = 0;
  const same = (what, a, b) => {
    checks++;
    if (JSON.stringify(a) === JSON.stringify(b)) return;
    if (++bad < 15) console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
  };
  console.log(module.exports(same));
  console.log(bad ? `${bad} of ${checks} checks FAILED` : `all ${checks} checks pass`);
  process.exitCode = bad ? 1 : 0;
}
