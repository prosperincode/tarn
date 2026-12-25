'use strict';
/* node tests/undo.js, or as part of node tests/run.js
   Undo by tap and by hold, everything that ends a hold, and whether the picture and the rules still agree after any mix of them. */
const load = require('../tools/load.js');
const loaded = load(),
  /* boards are asked for by what they are, so that the path may change */
  kinds = require('../tools/kinds.js')(loaded);
/* on this one, four piles can be sent quickly one after the other */
const QUICK = require('./old_path.js').old9;
const FRAME = 1 / 60,
  D = [
    [1, 0],
    [0, 1],
    [-1, 0],
    [0, -1],
  ];

function page(board, { quiet = false, store = new Map() } = {}) {
  const w = load(store),
    heard = [];
  w.Quiet.matches = quiet;
  for (const k of ['tone', 'noise', 'drone']) w.Sfx[k] = () => {};
  w.Sfx.bell = (f, vol) => heard.push(vol);
  w.phone.vibrate = (ms) => heard.push('buzz ' + ms);
  const g = w.game.create({}),
    ctx = w.world.document.createElement('canvas').getContext('2d');
  g.glass = { lost: false, render() {} };
  /* nothing here looks at the water, so it is worked out coarsely */
  g.gw = 12;
  g.top = 74;
  g.foot = 24;
  const key = typeof board === 'string' ? board : 'p90';
  if (key !== board) g.specOf = () => board;
  g.resize(390, 844);
  g.start(key);
  g.resize(390, 844);
  const run = (n, dt = FRAME) => {
    for (let i = 0; i < n; i++) g.update(dt);
    g.draw(ctx);
  };
  const press = (m) => {
    const [x, y] = g.at(m[0]);
    g.down(x, y);
    for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
  };
  const play = (n, wait) => {
    for (const m of g.spec.sol.slice(g.hist.length, g.hist.length + n)) {
      press(m);
      g.up();
      run(wait);
    }
  };
  return { ...w, g, heard, run, press, play, x: 195, y: 844 - 24 - 46 };
}
/* the stones on the lake, those on their way counted where they will land, and the stones the moves ask for */
const seen = (g) => {
  const P = g.piles.map((p) => p.st.map((s) => s.id));
  for (const f of g.fl) P[f.to].push(...f.st.map((s) => s.id));
  return P;
};
const wanted = (g) => g.gather().map((st) => st.map((s) => s.id));

module.exports = function undo(same) {
  /* a tap: nothing when it goes down, one move when it is let go */
  {
    const p = page(kinds.rich(9)),
      g = p.g;
    p.play(3, 80);
    g.down(p.x, p.y);
    p.run(20);
    same('undo goes down', g.hist.length, 3);
    g.up();
    same('undo is let go', [g.hist.length, g.fl.length, g.fl[0].t], [2, 1, 0]);
    p.run(120);
    same('and that was all', [g.hist.length, g.fl.length], [2, 0]);
    same('play log after a tap', [p.Log.cur.undos, p.Log.cur.holds], [1, 0]);
    g.down(p.x, p.y);
    g.up();
    same('a tap shorter than a frame', g.hist.length, 1);
  }

  /* held with eight moves made, in uneven frames as well */
  for (const quiet of [false, true])
    for (const dt of [FRAME, 1 / 120, 0.013, 0.05]) {
      const p = page(kinds.rich(9), { quiet }),
        g = p.g,
        what = `held, frames of ${dt.toFixed(3)} s, less motion ${quiet}:`;
      p.play(8, 80);
      p.heard.length = 0;
      g.down(p.x, p.y);
      const at = [];
      let air = 0;
      for (let t = dt; t < 2.5; t += dt) {
        const n = g.hist.length;
        g.update(dt);
        for (let k = g.hist.length; k < n; k++) at.push(t);
        air = Math.max(air, g.fl.length);
        same(what + ' picture', seen(g), wanted(g));
      }
      same(what + ' all eight', [g.hist.length, at.length], [0, 8]);
      same(what + ' each in its frame', at.every((t, i) => t - (0.35 + 0.22 * i) > -1e-6 && t - (0.35 + 0.22 * i) < dt + 1e-6), true);
      same(what + ' in the air', air, quiet ? 0 : 1);
      const loud = p.heard.filter((v) => typeof v === 'number');
      same(what + ' heard', loud.length, 8);
      same(what + ' softer and softer, never under half', loud.every((v, i) => v >= loud[0] / 2 && (!i || v <= loud[i - 1])) && loud[0] === 0.025, true);
      same(what + ' felt', p.heard.filter((v) => v === 'buzz 6').length, 8);
      same(what + ' play log', [p.Log.cur.undos, p.Log.cur.holds], [8, 1]);
      g.up();
      same(what + ' letting go does no more', g.hist.length, 0);
    }

  /* letting go stops it at once, and a glide that has begun may land */
  {
    const p = page(kinds.rich(9)),
      g = p.g;
    p.play(8, 80);
    g.down(p.x, p.y);
    while (g.hist.length > 3) p.run(1);
    p.run(5);
    g.up();
    same('let go in the middle of a glide', [g.hist.length, g.fl.length], [3, 1]);
    p.run(120);
    same('it lands, and nothing more goes', [g.hist.length, g.fl.length], [3, 0]);
  }

  /* four piles in the air at once. They are held up there by hand, because on a real board they land before the first is back */
  {
    const p = page(QUICK),
      g = p.g,
      M = [[3, 0], [13, 2], [0, 0], [10, 0]];
    p.run(80);
    for (const m of M) {
      p.press(m);
      g.up();
    }
    for (const f of g.fl) f.t = -99;
    same('four in the air', g.fl.map((f) => f.i), [3, 13, 0, 10]);
    g.undoDown();
    p.run(22);
    /* the last move's own pile came down and went home, and the oldest came down to make room */
    same('three in the air', g.fl.map((f) => [f.i, !!f.back]), [[13, false], [0, false], [11, true]]);
    same('four quick moves, one back, picture', seen(g), wanted(g));
    p.run(13);
    same('and again', [g.hist.length, g.fl.map((f) => [f.i, !!f.back]), seen(g)], [2, [[13, false], [1, true]], wanted(g)]);
    p.run(60);
    same('all back', [g.hist.length, g.fl.length, seen(g)], [0, 0, wanted(g)]);
  }

  /* a pile chosen by a tap is put down, and a hold is over when nothing is left */
  {
    const p = page(kinds.rich(9)),
      g = p.g;
    p.play(1, 80);
    const [x, y] = g.at(g.spec.sol[1][0]);
    g.down(x, y);
    g.up();
    same('chosen', g.pick, g.spec.sol[1][0]);
    g.down(p.x, p.y);
    p.run(22);
    same('put down, and the hold is over', [g.pick, g.hist.length, g.undoing], [-1, 0, null]);
  }

  /* what ends it. before: frames held, 10 is still waiting and 30 has taken back one */
  const ENDS = {
    'slid off': (p) => p.g.move(p.x + 30 + 24, p.y),
    'slid up': (p) => p.g.move(p.x, p.y - 54),
    'taken away': (p) => p.g.cancel(),
    'hidden': (p) => p.g.leave(),
    'another size': (p) => p.g.resize(400, 800),
  };
  for (const [name, end] of Object.entries(ENDS))
    for (const [before, left] of [[10, 5], [30, 4]]) {
      const p = page(kinds.rich(9)),
        g = p.g;
      p.play(5, 80);
      g.down(p.x, p.y);
      g.move(p.x + 53, p.y);
      p.run(before);
      same(`${name} after ${before} frames: held until then`, [g.hist.length, !!g.undoing], [left, true]);
      end(p);
      p.run(60);
      g.move(p.x, p.y);
      p.run(60);
      g.up();
      p.run(60);
      same(`${name} after ${before} frames`, [g.hist.length, g.undoing], [left, null]);
    }
  for (const [name, go, key] of [['start again', (g) => g.restart(), kinds.rich(9)], ['another board', (g) => g.start(kinds.moss()), kinds.moss()]]) {
    const p = page(kinds.rich(9)),
      g = p.g;
    p.play(5, 80);
    g.down(p.x, p.y);
    p.run(30);
    go(g);
    same(name, [g.key, g.hist, g.undoing], [key, [], null]);
    p.play(1, 80);
    p.run(60);
    g.up();
    same(name + ', and a move after it stays', g.hist.length, 1);
  }

  /* only one thing at a time */
  {
    const p = page(kinds.rich(9)),
      g = p.g;
    p.play(4, 80);
    p.press(g.spec.sol[4]);
    g.undoDown();
    same('undo while a pile is held', g.undoing, null);
    g.up();
    same('and the pile goes', g.hist.length, 5);
    p.run(80);
    g.down(p.x, p.y);
    p.run(30);
    g.down(...g.at(g.spec.sol[4][0]));
    same('a pile while undo is held', [g.hold, g.holding], [null, false]);
    g.undo();
    same('a key while undo is held', g.hist.length, 4);
    g.up();
  }

  /* the winning move, by tap and by hold, until everything holds still */
  for (const hold of [false, true]) {
    const p = page(kinds.at(0)),
      g = p.g;
    p.play(g.spec.sol.length, 1);
    const n = g.hist.length;
    same('finished, and in the air', [g.over, g.state], [true, 'play']);
    g.down(p.x, p.y);
    p.run(hold ? 22 : 1);
    g.up();
    p.run(200);
    same(`the winning move is taken back, held ${hold}`, [g.hist.length, g.state], [n - 1, 'play']);
  }
  /* pressed at the last moment. The board waits for it: the move comes back, or if the thumb slides off, the board is finished */
  for (const [how, frames, end, left, state] of [
    ['a tap', 6, (p) => p.g.up(), 1, 'play'],
    ['a hold', 25, (p) => p.g.up(), 1, 'play'],
    ['slid off', 6, (p) => p.g.move(p.x + 60, p.y), 0, 'hush'],
  ]) {
    const calm = page(kinds.at(0)),
      p = page(kinds.at(0)),
      g = p.g;
    let rest = 0;
    calm.play(g.spec.sol.length, 1);
    while (calm.g.state === 'play') {
      calm.run(1);
      rest++;
    }
    p.play(g.spec.sol.length, 1);
    p.run(rest - 2);
    const n = g.hist.length;
    g.down(p.x, p.y);
    p.run(frames);
    end(p);
    p.run(20);
    same(`${how} just before everything holds still`, [n - g.hist.length, g.state], [left, state]);
  }

  /* a touch that is taken away is not a move, as in the app */
  for (const [name, go] of [['hidden', (g) => g.leave()], ['taken away', (g) => g.cancel()]]) {
    const p = page(kinds.moss()),
      g = p.g;
    p.press(g.spec.sol[0]);
    go(g);
    g.up();
    p.run(60);
    const at = g.piles[g.spec.sol[0][0]];
    same(name + ' while a pile is aimed', [g.hist.length, g.fl.length, g.hold, Math.abs(at.dx) + Math.abs(at.dy) < 0.1], [0, 0, null, true]);
  }

  /* any mix of holding, tapping, dragging and hiding */
  let held = 0,
    flew = 0;
  for (const key of [kinds.moss(), kinds.quartz(), kinds.rich(9), 'e9'])
    for (const quiet of [false, true]) {
      const p = page(key, { quiet }),
        g = p.g,
        r = p.seeded(key.length * 7 + g.spec.sol.length);
      let apart = 0,
        most = 0;
      for (let i = 0; i < 2500; i++) {
        const q = r(),
          all = g.sim.moves();
        if (q < 0.3) {
          if (all.length) p.press(r.pick(all));
          if (r() < 0.9) g.up();
        } else if (q < 0.34) g.down(r(390), r(844));
        else if (q < 0.38) g.move(r(390), r(844));
        else if (q < 0.42) g.up();
        else if (q < 0.55) g.undoDown();
        else if (q < 0.6) g.undoUp();
        else if (q < 0.62) g.undo();
        else if (q < 0.63) g.cancel();
        else if (q < 0.64) g.leave();
        else if (q < 0.645) g.restart();
        else p.run(r.int(1, 30), r(0.002, 0.05));
        if (g.state === 'keep') g.start(key);
        if (g.undoing && g.undoing.n) {
          held++;
          most = Math.max(most, g.fl.length);
        }
        flew += g.fl.length > 1;
        if (JSON.stringify(seen(g)) !== JSON.stringify(wanted(g)) || JSON.stringify([...g.sim.c]) !== JSON.stringify(seen(g).map((s) => s.length))) apart++;
      }
      same(`${key}, less motion ${quiet}: picture and rules agree`, apart, 0);
      same(`${key}, less motion ${quiet}: at most three in the air in a rewind`, most <= 3, true);
    }
  same('random play met rewinds and full skies', held > 300 && flew > 300, true);
  return { held, flew };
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
