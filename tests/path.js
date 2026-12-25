'use strict';
/* node tests/path.js, or as part of node tests/run.js
   The path is a list, and the key of a board does not say where it stands. So a board can be put in, moved or taken out, and everything a
   player has found stays with the board it was found on. */
const load = require('../tools/load.js');
const D = [
  [1, 0],
  [0, 1],
  [-1, 0],
  [0, -1],
];

/* a page with the game open on it, with the path that change makes of today's */
function page(store, change = (p) => p) {
  const w = load(store);
  w.game.path = change(w.game.path);
  for (const k of ['bell', 'tone', 'noise', 'drone']) w.Sfx[k] = () => {};
  const open = (opts = {}) => {
    const g = w.game.create(opts);
    g.glass = { lost: false, render() {} };
    /* nothing here looks at the water, so it is worked out coarsely */
    g.gw = 12;
    g.top = 74;
    g.foot = 24;
    g.resize(390, 844);
    g.start();
    g.resize(390, 844);
    return g;
  };
  return { ...w, open };
}
const drag = (g, m) => {
  const [x, y] = g.at(m[0]);
  g.down(x, y);
  for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
  g.up();
};
const finish = (g) => {
  for (const m of g.spec.sol) {
    drag(g, m);
    for (let i = 0; i < 90; i++) g.update(1 / 60);
  }
  while (g.state !== 'keep') g.update(1 / 60);
};
const saved = (store, k) => JSON.parse(store.get('calm.tarn2.' + k) || 'null');

module.exports = function path(same) {
  const made = { key: 'p999', shore: 1, for: 'A board made up for this test.', board: { w: 2, h: 1, c: [1, 1], sol: [[0, 0]], ends: 2 } },
    into = (at) => (p) => [...p.slice(0, at), made, ...p.slice(at)];
  const keys = page(new Map()).game.path.map((e) => e.key);

  /* finish the first six boards with today's path, and stop in the middle of the seventh */
  const store = new Map(),
    g = page(store).open();
  for (let i = 0; i < 6; i++) {
    same('board ' + (i + 1), g.key, keys[i]);
    finish(g);
    g.button('next');
  }
  drag(g, g.spec.sol[0]);
  const done = saved(store, 'done'),
    now = saved(store, 'now');
  same('six are found', Object.keys(done), keys.slice(0, 6));

  for (const [what, change] of [
    ['a board put in the middle', into(3)],
    ['a board put first', into(0)],
    ['two boards the other way round', (p) => [p[1], p[0], ...p.slice(2)]],
    ['a finished board taken out', (p) => p.filter((e) => e.key !== keys[2])],
  ]) {
    const kept = new Map(store),
      w = page(kept, change),
      r = w.open(),
      list = w.game.path;
    same(what + ': places and pictures', saved(kept, 'done'), done);
    same(what + ': the open board, at the same move', [r.key, r.hist, [...r.sim.c]], [keys[6], now.hist, [...g.sim.c]]);
    /* every found picture has as many stones as the board it now stands on, and every place is a place of that board */
    for (const e of list.filter((o) => done[o.key])) {
      const d = r.done[e.key];
      same(`${what}: ${e.key} is still its own`, [d.keep.stones.length, d.ways.every((i) => e.board.c[i] > 0)], [e.board.c.reduce((a, v) => a + v, 0), true]);
    }
    same(what + ': the first that is not finished', r.nextPath(), list.find((e) => !done[e.key]).key);
    same(what + ': one after the other', list.map((e) => r.after(e.key)), [...list.slice(1).map((e) => e.key), 'e1']);
    same(what + ': the hints', list.filter((e) => (r.start(e.key), r.hints)).map((e) => e.key), list.slice(0, 2).map((e) => e.key));
    r.start(keys[0]);
    same(what + ': and nothing was lost on the way', saved(kept, 'done'), done);
  }

  /* a save that names a board that has gone opens the first one, and what was found on it stays in the store */
  {
    const kept = new Map(store),
      r = page(kept, (p) => p.filter((e) => e.key !== keys[6])).open();
    same('the open board has gone', [r.key, r.state, r.hist, saved(kept, 'done')], [keys[0], 'play', [], done]);
  }

  /* from a daily to the path, and from a finished path to endless */
  {
    const w = page(new Map(store), into(3)),
      r = w.open();
    r.start('d20270104');
    finish(r);
    r.button('next');
    same('from a daily to the first that is not finished', r.key, 'p999');
    for (const e of w.game.path) r.done[e.key] = { ways: [0] };
    same('or to an endless one', r.after('d20270104'), 'e1');
  }

  /* film mode begins with its own board and walks the whole list, then begins again */
  {
    const w = page(new Map()),
      f = w.open({ auto: true });
    same('film mode begins with a board of the path', keys.includes(w.game.hero) && f.key === w.game.hero, true);
    const met = [];
    f.start(keys[0]);
    for (let i = 0; i <= keys.length; i++) {
      met.push(f.key);
      f.state = 'keep';
      f.stateT = 3;
      f.bot(0.01);
    }
    same('and walks the list', met, [...keys, keys[0]]);
  }

  /* the first two boards draw a thumb that goes the way of the next move, over and over, and no other board does. On the second one the
     pile is two high */
  {
    const h = page(new Map()).open(),
      ctx = new Proxy({}, { get: (t, k) => t[k] ?? (() => ({ addColorStop() {} })) });
    let hands = [];
    same('a page that draws the lake', !!h.lake, true);
    h.paintLake = () => {};
    h.hand = (_, x, y) => hands.push([x, y]);
    const showing = keys.filter((k) => {
      h.start(k);
      hands = [];
      for (let i = 0; i < 240; i++) {
        h.update(1 / 60);
        h.draw(ctx);
      }
      const [cell, dir] = h.spec.sol[0],
        [x, y] = h.at(cell),
        far = Math.max(0, ...hands.map((p) => (p[0] - x) * D[dir][0] + (p[1] - y) * D[dir][1]));
      if (hands.length) same(k + ': a thumb, drawn again as it goes', [hands.length > 60, far > 40], [true, true]);
      return hands.length > 0;
    });
    same('the first two boards show the next move', showing, keys.slice(0, 2));
    h.start(keys[1]);
    same('and on the second it is a pile of two', h.sim.c[h.spec.sol[0][0]], 2);
  }

  /* the boards sheet: every board of the path once, in order, under its shore, and no two tiles with the same name for a screen reader */
  {
    const w = page(new Map(), into(3)),
      shores = w.open().shores,
      tiles = shores.flatMap((s) => s.tiles);
    same('every board is on the sheet', tiles.map((t) => t.key), w.game.path.map((e) => e.key));
    same('the first shore comes first', [shores[0].name, shores[0].tiles[3]], ['Open water', { key: 'p999', label: '4', say: 'Open water, 4' }]);
    same('each shore has its name', page(new Map()).open().shores.map((s) => [s.name, s.tiles[0].key]), [['Open water', 'p101'], ['Moss', 'p201'], ['Spires', 'p301'], ['Quartz', 'p401'], ['The ring', 'p501']]);
    same('and the last board is the tenth of the ring', shores.at(-1).tiles.at(-1), { key: 'p510', label: '10', say: 'The ring, 10' });
    same('no name twice', new Set(tiles.map((t) => t.say)).size, tiles.length);
  }
};

if (require.main === module) {
  let n = 0,
    bad = 0;
  module.exports((what, a, b) => {
    n++;
    if (JSON.stringify(a) === JSON.stringify(b)) return;
    bad++;
    console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
  });
  console.log(bad ? `${bad} of ${n} checks FAILED` : `all ${n} checks pass`);
  process.exitCode = bad ? 1 : 0;
}
