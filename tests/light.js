'use strict';
/* node tests/light.js, or as part of node tests/run.js
   The light moves on only while the board can still be finished, and a ring comes round undo when the player goes on in vain. Whatever the
   answers do, late, missing or about moves that are gone, no move changes and nobody is told "lost" on a board that can be finished.
   node tests/light.js all: the random games on every stored board, which takes about a minute. Otherwise the largest are left out. */
const fs = require('fs'),
  path = require('path'),
  load = require('../tools/load.js'),
  kinds = require('../tools/kinds.js')(load());
const D = [
  [1, 0],
  [0, 1],
  [-1, 0],
  [0, -1],
];
/* two boards of the old path, kept here because the path will change. Always building the tallest pile can end with 1 and 7 stones on
   the first and with 1 and 8 on the second. lost: the move that loses it */
const BREATHER = { w: 5, h: 3, c: [1, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0], sol: [[10, 3], [0, 1], [8, 2], [7, 0], [6, 2], [4, 1], [5, 0]], ends: 2 },
  RINGED = { w: 5, h: 3, c: [1, 1, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 1, 1, 1], sol: [[1, 2], [13, 2], [9, 1], [12, 0], [11, 2], [5, 1], [14, 2], [0, 1]], ends: 1, ring: 10 },
  TALLEST = [
    { board: BREATHER, play: [[0, 1], [5, 0], [6, 0], [8, 2], [4, 1], [9, 2]], lost: 2, end: [1, 7] },
    { board: BREATHER, play: [[0, 1], [6, 2], [10, 3], [5, 0], [8, 0], [4, 1]], lost: 5, end: [1, 7] },
    { board: RINGED, play: [[1, 2], [0, 1], [5, 1], [11, 2], [12, 0], [14, 2], [13, 2]], lost: 5, end: [1, 8] },
  ];

/* oracle: what stands where the search does, or nothing for the game's own */
function page(board, { oracle, store = new Map(), honest = true, world = load(store) } = {}) {
  const w = world,
    sounds = [];
  for (const k of ['bell', 'tone', 'noise', 'drone']) w.Sfx[k] = () => sounds.push(k);
  w.phone.vibrate = () => sounds.push('buzz');
  w.Prefs.honest = honest;
  const g = w.game.create({}),
    ctx = w.world.document.createElement('canvas').getContext('2d');
  g.glass = { lost: false, render() {} };
  /* nothing here looks at the water, so it is worked out coarsely */
  g.gw = 12;
  g.top = 74;
  g.foot = 24;
  if (oracle) g.oracle = oracle;
  if (typeof board !== 'string') {
    g.specOf = () => board;
    g.known = () => true;
  }
  g.resize(390, 844);
  g.start(typeof board === 'string' ? board : store.size ? undefined : 'p90');
  g.resize(390, 844);
  const run = (n, dt = 1 / 60) => {
    for (let i = 0; i < n; i++) g.update(dt);
    g.draw(ctx);
  };
  const drag = (m) => {
    const [x, y] = g.at(m[0]);
    g.down(x, y);
    for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
    g.up();
  };
  return { ...w, g, run, drag, sounds };
}
const joins = (g) => g.homes.length - 1;

module.exports = function light(same, all = false) {
  const near = (what, a, b, off = 1e-3) => same(what, Math.abs(a - b) <= off ? b : a, b);
  const W = load(),
    { game, outlook, seeded } = W;
  const at = (board, play) => {
    const s = new game.Sim(board);
    for (const m of play) s.apply(m);
    return s;
  };
  const now = (sim, tell) => tell(outlook.canFinish(sim));

  /* always the tallest pile */
  for (const { board, play, lost, end } of TALLEST)
    for (const honest of [true, false]) {
      const p = page(board, { honest }),
        g = p.g,
        what = `tallest, ${end} left, lost at ${lost}, honest ${honest}:`;
      let top = 0;
      play.forEach((m, i) => {
        same(what + ' it is the tallest', g.sim.gain(m), Math.max(...g.sim.moves().map((q) => g.sim.gain(q))));
        p.drag(m);
        const n = i + 1,
          before = g.prog;
        for (let k = 0; k < 300; k++) {
          p.run(1);
          top = Math.max(top, g.prog);
        }
        const want = honest ? Math.min(n, lost - 1) : n;
        near(`${what} the light after move ${n}`, g.prog, want / joins(g));
        if (honest && n >= lost) same(`${what} it holds after move ${n}`, g.prog >= before - 1e-3, true);
        same(`${what} the ring after move ${n}`, g.ringU, honest && n > lost && n < play.length ? 1 : 0);
        near(`${what} undo is warm after move ${n}`, g.glowU, n === play.length ? 1 : 0);
      });
      same(what + ' what is left', [...g.sim.c].filter((v) => v).sort((a, b) => a - b), end);
      same(what + ' how far it ever rose', top <= (honest ? lost - 1 : play.length) / joins(g), true);
      if (!honest) continue;
      /* back again. The ring stays until the board can be finished, also after the first lost move, and then the light goes on */
      for (let n = play.length - 1; n >= lost - 1; n--) {
        g.undo();
        p.run(60);
        same(`${what} the ring, back at ${n}`, [g.hist.length, g.ringU], [n, n >= lost ? 1 : 0]);
      }
      const on = p.rules.solve(g.sim).sol[0];
      p.drag(on);
      p.run(300);
      near(what + ' the light goes on', g.prog, lost / joins(g));
      same(what + ' and says nothing', [g.lostAt, g.ringU], [0, 0]);
    }

  /* how long the ring takes, and that nothing is heard or felt */
  {
    const { board, play } = TALLEST[2],
      p = page(board, { oracle: now }),
      g = p.g;
    for (const m of play.slice(0, 5)) {
      p.drag(m);
      p.run(120);
    }
    p.drag(play[5]);
    p.run(18);
    near('the ring half way in', g.ringU, 0.5, 0.03);
    p.run(100);
    p.sounds.length = 0;
    p.run(300);
    same('nothing is heard while the light holds', p.sounds, []);
    g.undo();
    g.undo();
    p.run(9);
    near('the ring half way out', g.ringU, 0.5, 0.06);
  }

  /* answers at once, after some frames, too late and never. Every frame is looked at */
  const { board, play, lost } = TALLEST[2];
  for (const [name, wait] of [['at once', 0], ['after 6 frames', 6], ['after 29 frames', 29], ['after 50 frames', 50], ['never', Infinity]]) {
    let f = 0;
    const box = [],
      p = page(board, { oracle: (sim, tell) => (wait ? box.push([f + wait, sim, tell]) : now(sim, tell)) }),
      g = p.g,
      full = joins(g);
    let back = 0,
      most = 0;
    const go = (n) => {
      for (let k = 0; k < n; k++, f++) {
        while (box.length && box[0][0] <= f) now(...box.shift().slice(1));
        const was = g.prog;
        p.run(1);
        back += g.prog < was - 1e-9;
        most = Math.max(most, g.prog * full);
      }
    };
    play.forEach((m, i) => {
      p.drag(m);
      same(`answers ${name}: the move counts at once`, g.hist.length, i + 1);
      const was = g.prog;
      go(28);
      /* until then it waits, and never longer than half a second */
      if (wait > 28 && i < lost - 1) near(`answers ${name}: the light waits`, g.prog, was, 0.02);
      go(5);
      if (wait > 28 && i < lost - 1) same(`answers ${name}: but not for ever`, g.prog > was + 1e-4, true);
      go(120);
    });
    same(`answers ${name}: the light went back`, back > 0, wait === 50);
    go(400);
    const know = wait < Infinity;
    near(`answers ${name}: in the end`, g.prog * full, know ? lost - 1 : play.length, 0.01);
    same(`answers ${name}: how far it rose`, most > lost - 1 + 1e-6, wait >= 50);
    same(`answers ${name}: lost at`, g.lostAt, know ? lost : 0);
    same(`answers ${name}: stones`, [...g.sim.c], [...at(board, play).c]);
    /* the next answer puts right what a missing one left */
    if (!know) {
      g.restart();
      g.oracle = now;
      for (const m of play) p.drag(m);
      p.run(300);
      near('an answer after a missing one', g.prog * full, lost - 1, 0.01);
    }
  }
  /* a finished board has the full light, whatever is known */
  for (const oracle of [now, () => {}, (sim, tell) => tell(null)]) {
    const p = page(board, { oracle });
    for (const m of board.sol) {
      p.drag(m);
      p.run(1);
    }
    same('the winning move does not wait for an answer', p.g.goal(), 1);
    p.g.undo();
    p.g.undo();
    p.run(100);
    near('taken back, it is as far as it was', p.g.goal() * joins(p.g), 6);
  }

  /* answers about moves that are gone */
  {
    const said = (go, more = () => {}) => {
      const box = [],
        p = page(board, { oracle: (sim, tell) => box.push(tell) }),
        g = p.g;
      p.drag(play[0]);
      go(p);
      const asked = box.length;
      box[0](false);
      const out = [g.lostAt, g.sure];
      more(p, box, asked);
      return out;
    };
    same('an answer that fits', said(() => {}), [1, 0]);
    same('after an undo', said((p) => p.g.undo()), [0, 0]);
    same('after a restart', said((p) => p.g.restart()), [0, 0]);
    same('on another board', said((p) => p.g.start('p91')), [0, 0]);
    same('after another first move', said((p) => {
      p.g.undo();
      p.drag(play[1]);
    }, (p, box, asked) => {
      same('the other move is asked about too', asked, 2);
      box[1](true);
      same('and its own answer counts', [p.g.lostAt, p.g.sure], [0, 1]);
      box[1](false);
      same('once', [p.g.lostAt, p.g.sure], [0, 1]);
    }), [0, 0]);
    same('the same move again', said((p) => {
      p.g.undo();
      p.drag(play[0]);
    }), [1, 0]);
    same('the same first move on another board', said((p) => {
      p.g.start('p91');
      p.drag(play[0]);
    }), [0, 0]);
    same('one more move does not make it old', said((p) => p.drag(play[1]), (p, box, asked) => same('nor asks again', asked, 1)), [1, 0]);
  }

  /* a board that was left open. It opens in its own light */
  for (const n of [4, 5, 6, 7]) {
    const store = new Map([['calm.tarn2.now', JSON.stringify({ key: 'p90', hist: play.slice(0, n), over: false })]]),
      p = page(board, { store }),
      g = p.g;
    same(`left at move ${n}`, [g.hist.length, g.state], [n, 'play']);
    for (let i = 0; i < 300 && g.asked > g.sure && !g.lostAt; i++) p.run(1);
    same(`left at move ${n}: lost at`, g.lostAt, n < lost ? 0 : lost);
    p.run(300);
    near(`left at move ${n}: light`, g.prog, Math.min(n, lost - 1) / joins(g));
    same(`left at move ${n}: ring`, g.ringU, n === 6 ? 1 : 0);
    same(`left at move ${n}: nothing new is saved`, Object.keys(JSON.parse(store.get('calm.tarn2.now'))), ['key', 'hist', 'over']);
    const q = page(board, { store: new Map(store), oracle: now });
    near(`left at move ${n}: the first picture`, q.g.prog, Math.min(n, lost - 1) / joins(g));
    near(`left at move ${n}: and it stays`, (q.run(100), q.g.prog), Math.min(n, lost - 1) / joins(g));
  }

  /* the board really opens in its own light, with the game's own search */
  {
    const p = page(board, { store: new Map([['calm.tarn2.now', JSON.stringify({ key: 'p90', hist: play.slice(0, 6), over: false })]]) });
    near('opened again: the first picture, by its own search', p.g.prog, (lost - 1) / joins(p.g));
    p.run(60);
    p.g.start('p91');
    same('another board has no ring from the last one', p.g.ringU, 0);
  }

  /* the ring is really drawn, also when time was moved on without a picture, and gone when it should be */
  {
    const p = page(board, { oracle: now }),
      arcs = [],
      ctx = new Proxy({}, { get: (t, k) => (k === 'arc' ? (x, y, r) => arcs.push(r) : k in t ? t[k] : () => ({ addColorStop() {} })), set: (t, k, v) => ((t[k] = v), true) }),
      drawn = () => ((arcs.length = 0), p.g.draw(ctx), arcs.includes(30)),
      go = (n) => {
        for (let i = 0; i < n; i++) p.g.update(1 / 60);
      };
    for (const m of play.slice(0, 5)) {
      p.drag(m);
      go(90);
    }
    same('no ring is drawn at the first lost move', drawn(), false);
    p.drag(play[5]);
    go(10);
    same('the ring is drawn while it comes', drawn(), true);
    go(90);
    same('and when it is there', drawn(), true);
    p.g.undo();
    p.g.undo();
    drawn();
    go(90);
    drawn();
    p.g.sig = '';
    same('and not when it has gone', drawn(), false);
    p.drag(play[4]);
    go(90);
    drawn();
    p.drag(play[5]);
    go(120);
    same('it is drawn even if no picture was made on the way', drawn(), true);
  }

  /* held from lost to open: the ring is there as long as it is lost */
  {
    const p = page(board, { oracle: now }),
      g = p.g;
    for (const m of play.slice(0, 6)) {
      p.drag(m);
      p.run(80);
    }
    g.undoDown();
    let wrong = 0;
    for (let i = 0; i < 200 && g.hist.length > 2; i++) {
      const was = g.ringU,
        gone = g.hist.length >= lost;
      p.run(1);
      wrong += gone ? g.ringU !== 1 : g.ringU >= was && was > 0;
    }
    g.undoUp();
    same('held from lost to open', [g.hist.length, wrong, g.lostAt, g.ringU], [2, 0, 0, 0]);
  }

  /* random games on the stored boards. What is true is worked out here, by looking at everything that can follow */
  const stored = JSON.parse(fs.readFileSync(path.join(__dirname, '../data/boards.json'), 'utf8')),
    { own, charts } = JSON.parse(fs.readFileSync(path.join(__dirname, '../data/outlook.json'), 'utf8')),
    boards = { ...Object.fromEntries(game.path.map((e) => [e.key, e.board])), ...stored.daily, ...stored.endless, ...stored.bonus };
  let games = 0,
    holds = 0,
    missed = 0;
  for (const [key, spec] of Object.entries(boards)) {
    if (!all && charts.find((c) => c.key === key).positions > 3000) continue;
    const memo = new Map();
    const can = (s) => {
      const k = s.key();
      if (memo.has(k)) return memo.get(k);
      const v = s.solved() || s.moves().some((m) => {
        const t = s.copy();
        t.apply(m);
        return can(t);
      });
      memo.set(k, v);
      return v;
    };
    const p = page(spec, { oracle: now, world: W }),
      g = p.g,
      r = seeded(key.length * 13 + spec.sol.length);
    let bad = 0;
    for (let n = 0; n < 6; n++, games++) {
      g.start('p90');
      let gone = 0;
      for (let step = 0; step < 40 && !g.over; step++) {
        const m = g.sim.moves();
        if (!m.length || r() < 0.15) g.undo();
        else p.drag(r.pick(m));
        p.run(r.int(1, 4), 0.05);
        if (g.over) break;
        const fine = can(g.sim);
        gone = fine ? 0 : gone || g.hist.length;
        if (g.hist.length < gone) gone = g.hist.length;
        if (fine && (g.lostAt || g.vain || g.lit() !== g.hist.length)) bad++;
        if (!fine && !g.lostAt) missed++;
        if (!fine && g.lostAt) {
          holds++;
          const before = at(spec, g.hist.slice(0, g.lostAt - 1));
          /* on the largest boards the position before may be lost as well, if the search could not tell */
          bad += g.lit() !== g.lostAt - 1 || (!can(before) && outlook.canFinish(before) !== null);
        }
      }
    }
    same(`${key}: the light and the ring are true`, bad, 0);
  }
  same('random games met lost boards', holds > 300, true);

  /* a hard question never holds up a frame: 256 positions at least, and then only until the time is up. After this move 20,000 are not
     enough */
  {
    const p = page(own.x1),
      g = p.g;
    let t = 0,
      tick = 0;
    p.world.performance = { now: () => (t += tick) };
    for (const [ms, least, most] of [[100, 256, 256], [1, 320, 512]]) {
      tick = ms;
      p.drag([11, 3]);
      const q = g.work.q;
      let was = 0,
        few = Infinity,
        many = 0;
      for (let i = 0; i < 20; i++) {
        g.update(1 / 60);
        few = Math.min(few, q.looked - was);
        many = Math.max(many, q.looked - was);
        was = q.looked;
      }
      same(`${ms} ms a look: positions in a frame`, [few >= least, many <= most], [true, true]);
      same(`${ms} ms a look: it is one question`, g.work && g.work.q === q, true);
      g.undo();
      same('an undo stops the search', g.work, null);
    }
  }

  /* anything at all, with answers that come when they like, in any order, or not at all */
  /* the first board with moss cannot be lost, so one with six moves */
  for (const key of [kinds.moss(6), kinds.ring(), kinds.quartz(), 'e9']) {
    const spec = boards[key],
      box = [],
      p = page(spec, { world: W, oracle: (sim, tell) => box.push(() => now(sim, tell)) }),
      g = p.g,
      r = seeded(key.length + 5);
    let bad = 0;
    for (let i = 0; i < 1500; i++) {
      const q = r(),
        m = g.sim.moves();
      if (q < 0.35) {
        if (m.length) p.drag(r.pick(m));
      } else if (q < 0.5) g.undo();
      else if (q < 0.55) g.undoDown();
      else if (q < 0.6) g.undoUp();
      else if (q < 0.61) g.restart();
      else if (q < 0.62) g.leave();
      else if (q < 0.72 && box.length) box.splice(r.int(0, box.length), 1)[0]();
      else if (q < 0.74) box.splice(r.int(0, box.length), 1);
      else p.run(r.int(1, 30), r(0.002, 0.05));
      if (g.state !== 'play') g.start('p90');
      const n = g.hist.length,
        lit = g.lit();
      bad += JSON.stringify([...g.sim.c]) !== JSON.stringify([...at(spec, g.hist).c]);
      bad += lit > n || g.sure > n || g.lostAt > n || (g.lostAt > 0 && outlook.canFinish(at(spec, g.hist.slice(0, g.lostAt))) !== false);
      bad += (g.vain && !g.lostAt) || g.sent.length !== n;
    }
    /* and when the next answers come, everything is right again */
    g.undoUp();
    g.start('p90');
    g.oracle = now;
    for (const m of spec.sol.slice(0, 3)) p.drag(m);
    same(`${key}: any mix of answers`, [bad, g.lostAt, g.lit()], [0, 0, 3]);
  }
  return { games, holds, missed };
};

if (require.main === module) {
  let checks = 0,
    bad = 0;
  const same = (what, a, b) => {
    checks++;
    if (JSON.stringify(a) === JSON.stringify(b)) return;
    if (++bad < 15) console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
  };
  console.log(module.exports(same, process.argv[2] === 'all'));
  console.log(bad ? `${bad} of ${checks} checks FAILED` : `all ${checks} checks pass`);
  process.exitCode = bad ? 1 : 0;
}
