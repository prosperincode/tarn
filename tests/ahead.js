'use strict';
/* node tests/ahead.js, or as part of node tests/run.js
   While a pile is held or picked, every place it can land shows how tall the two would be together, and no number lies on another.
   And the aim: a thumb near a diagonal keeps the direction it has. */
const load = require('../tools/load.js'),
  kinds = require('../tools/kinds.js')(load());
const D = [
    [1, 0],
    [0, 1],
    [-1, 0],
    [0, -1],
  ],
  SCREENS = [
    [320, 568, 50, 0],
    [390, 844, 74, 24],
  ];
/* more rows than any stored board, so they stand closer together. Every pile of two has places to go on all sides */
const TIGHT = { w: 5, h: 8, c: [...Array(40)].map((_, i) => ([2, 10, 14, 20, 24, 32].includes(i) ? 1 : [12, 17, 22].includes(i) ? 2 : 0)), sol: [[12, 1]], ends: 1 };

function page(world = load()) {
  const { game, Sfx, phone } = world,
    heard = [],
    g = game.create({});
  for (const k of ['tone', 'noise', 'drone']) Sfx[k] = () => {};
  Sfx.bell = (f, vol) => heard.push(vol);
  phone.vibrate = (ms) => heard.push('buzz ' + ms);
  /* what the lake is given to write: number, x, y, size, alpha, alpha of its disc, how far across and down its disc reaches */
  let over = [];
  g.glass = { lost: false, render: (s) => (over = s.over.map((m) => [...m])) };
  g.gw = 12;
  const numbers = () => {
    g.beads = [];
    g.paintLake();
    const N = [];
    over.forEach((m, i) => {
      const o = over[i - 1];
      if (m[5] === 3) N.push({ n: m[6], x: m[0], y: m[1] - 0.5, size: m[2] * 1.32, a: m[7], disc: o[7], w: o[2], h: o[2] * o[3], step: o[3] === 1 });
    });
    return N;
  };
  const show = (key, [w, h, top, foot], hist = []) => {
    if (typeof key !== 'string') g.specOf = () => key;
    g.top = top;
    g.foot = foot;
    g.start(typeof key === 'string' ? key : 'p90');
    g.resize(w, h);
    g.hist = hist.slice();
    g.rebuild();
    g.sync(true);
    g.rise = 1;
  };
  /* takes hold of pile i and pulls it far in direction d, long enough for it to follow */
  const pull = (i, d, far) => {
    g.cancel();
    g.pick = -1;
    const [x, y] = g.at(i);
    g.down(x, y);
    g.move(x + D[d][0] * far, y + D[d][1] * far);
    for (const p of g.piles) p.dx = p.dy = 0;
    const p = g.piles[i],
      k = Math.min(far, 70) * (g.spec.root === i ? 0.06 : 0.32);
    p.dx = D[d][0] * k;
    p.dy = D[d][1] * k;
  };
  return { ...world, g, heard, numbers, show, pull };
}
/* a disc of one covers part of a figure of the other */
const covers = (a, b) => {
  const x = Math.max(0, Math.abs(a.x - b.x) - 0.27 * b.size * String(b.n).length),
    y = Math.max(0, Math.abs(a.y - b.y) - 0.36 * b.size);
  return Math.hypot(x / a.w, y / a.h) < 1;
};
const clash = (N) => N.some((a, i) => N.some((b, k) => k !== i && covers(a, b)));
/* the stored answer and a few games at random, as lists of positions */
function games(world, spec, key) {
  const r = world.seeded(key.length * 31 + spec.c.length * 7 + spec.sol.length),
    out = [spec.sol];
  for (let q = 0; q < 4; q++) {
    const s = new world.game.Sim(spec),
      play = [];
    for (let m = s.moves(); m.length; m = s.moves()) {
      play.push(m[r.int(0, m.length)]);
      s.apply(play[play.length - 1]);
    }
    out.push(play);
  }
  return out;
}

/* every number a held or picked pile should bring up, and the counts that stay, each beside its own pile */
function sums(same) {
  const p = page(),
    { g } = p;
  let shown = 0;
  const wrong = [],
    lying = [];
  for (const { key, board } of p.game.path) {
    for (const screen of SCREENS)
      for (const play of games(p, board, key))
        for (let n = 0; n < play.length; n++) {
          p.show(key, screen, play.slice(0, n));
          for (let i = 0; i < g.sim.c.length; i++) {
            if (!g.sim.c[i]) continue;
            for (let d = -1; d < 4; d++)
              for (const far of d < 0 ? [0] : [15, 52, 90]) {
                if (d < 0) {
                  g.cancel();
                  g.pick = i;
                  for (const q of g.piles) q.dx = q.dy = 0;
                } else p.pull(i, d, far);
                g.time += 0.37;
                const where = `${key} ${screen[0]} after ${n}, pile ${i}, ${d < 0 ? 'picked' : 'aimed ' + d}`,
                  N = p.numbers(),
                  want = new Map();
                g.sim.c.forEach((v, j) => v > 1 && want.set(j, [v, 1]));
                for (let q = 0; q < 4; q++) {
                  const s = new p.game.Sim(g.spec);
                  for (const m of g.hist) s.apply(m);
                  if (!s.legal([i, q])) continue;
                  const j = s.apply([i, q]);
                  want.set(j, [s.c[j], q === d ? 1 : 0.68]);
                  shown++;
                }
                for (const [j, [v, a]] of want) {
                  const [x, y] = g.at(j),
                    q = g.piles[j],
                    k = N.findIndex((m) => !m.step && !m.met && m.n === v && Math.abs(m.x - x - q.dx) < g.u * 0.48 && m.y > y + q.dy && m.y - y - q.dy < g.u * 0.46);
                  if (k < 0 || N[k].a !== a || Math.abs(N[k].disc - 0.88 * a) > 1e-9) wrong.push(where + ` place ${j} should say ${v}`);
                  else N[k].met = true;
                }
                if (N.some((m) => !m.step && !m.met)) wrong.push(where + ' has a number too many');
                if (clash(N)) lying.push(where);
              }
          }
        }
  }
  same('every landing shows the height after the move, and every other pile its own', wrong.slice(0, 3), []);
  same('no number lies on another', lying.slice(0, 3), []);
  same('sums were shown', shown > 5000, true);
}

function places(same) {
  const p = page(),
    { g } = p,
    said = () => p.numbers().filter((m) => !m.step).map((m) => m.n);
  /* one stone each: no counts at rest, two sums while the pile is picked or held, and none in the frame it is put down */
  p.show(kinds.at(0), SCREENS[1]);
  const [m] = g.sim.moves(),
    rest = said();
  same('no count on single stones', rest, []);
  const [x, y] = g.at(m[0]);
  g.down(x, y);
  same('held: a sum at each landing', said(), g.sim.moves().filter((q) => q[0] === m[0]).map(() => 2));
  g.cancel();
  same('put down: gone at once', said(), rest);
  g.down(x, y);
  g.up();
  same('picked: still there', [g.pick, said().length > 0], [m[0], true]);
  g.down(5, 830);
  g.up();
  same('dropped: gone', said(), rest);
  p.pull(m[0], m[1], 52);
  g.up();
  same('sent: only what lies on the lake', [g.hist.length, said()], [1, []]);
  /* the rules are ahead of the picture: the sum counts stones that are still in the air, also where nothing stands yet */
  p.show(kinds.rich(), SCREENS[1], kinds.board(kinds.rich()).sol.slice(0, 1));
  const [from] = g.hist[0];
  g.undo();
  same('a pile is gliding home', [g.fl.length, g.piles[from].st.length], [1, 0]);
  const near = g.sim.moves().find((q) => g.sim.land(...q) === from);
  if (near) {
    g.pick = near[0];
    const [X, Y] = g.at(from),
      N = p.numbers().filter((q) => Math.abs(q.x - X) < g.u / 2 && q.y > Y && q.y < Y + g.u / 2);
    same('and its place already says the sum', N.map((q) => q.n), [g.sim.c[near[0]] + g.sim.c[from]]);
  }
  same('there is such a move', !!near, true);
  /* the mossy pile goes nowhere */
  p.show(kinds.moss(), SCREENS[1]);
  const before = said();
  g.pick = g.spec.root;
  same('moss: no sums', said(), before);
  p.show(TIGHT, SCREENS[0]);
  same('the rows are close', g.sq < 0.87, true);
  let close = 0;
  for (const i of [12, 22])
    for (let d = 0; d < 4; d++)
      if (g.sim.land(i, d) >= 0) {
        p.pull(i, d, 52);
        same(`close rows, pile ${i} aimed ${d}`, clash(p.numbers()), false);
        close++;
      }
  same('close rows were tried on all sides', close, 8);
  /* a skip number that would lie on a count: the count steps aside, and is back afterwards. Seen on made boards, where piles are taller */
  let aside = 0,
    lower = 0;
  delete g.specOf;
  for (const key of ['d20270105', 'e38', 'e47'])
    for (const play of games(p, g.specOf(key), key))
      for (let n = 0; n < play.length; n++) {
        p.show(key, SCREENS[0], play.slice(0, n));
        const at = () => g.piles.map((q) => (q.st.length > 1 ? g.label(q.i, ...g.at(q.i)).join() : ''));
        const low = at();
        for (const [i, d] of g.sim.moves()) {
          p.pull(i, d, 15);
          same('nothing lies on anything on ' + key, clash(p.numbers()), false);
          if (at().join('|') !== low.join('|')) aside++;
          const k = g.sim.c[i],
            j = g.sim.land(i, d);
          if (k > 1 && d === 1 && g.stepAt(i, d, k, k)[1] > g.at(j)[1] - p.game.art.top(g.piles[j].st, g.u) - g.u * 0.12 + 0.01) lower++;
          g.cancel();
          g.pick = -1;
          if (at().join('|') !== low.join('|')) aside = -1e9;
        }
      }
  same('counts stepped aside and came back', aside > 0, true);
  same('the last skip number moved down a very tall pile', lower > 0, true);
}

/* which side a count stands on, and that it stays there */
function sides(same) {
  const p = page(),
    { g } = p,
    top = (j) => p.game.art.top(g.piles[j].st, g.u),
    /* how far across from its pile a count or sum stands, in cells */
    off = (i) => {
      const [x, y] = g.at(i),
        q = g.piles[i];
      return +((g.label(i, x + q.dx, y + q.dy)[0] - x - q.dx) / g.u).toFixed(3);
    },
    seen = { under: 0, right: 0, left: 0, pulled: 0, down: 0 },
    wrong = [];
  for (const key of ['d20270105', 'd20270117', 'e32', 'e38', 'e47', kinds.rich()])
    for (const play of games(p, g.specOf(key), key))
      for (let n = 0; n < play.length; n++) {
        p.show(key, SCREENS[0], play.slice(0, n));
        const { w } = g.spec;
        for (const q of g.piles) {
          if (q.st.length < 2) continue;
          let tall = false;
          for (let j = q.i + w, k = 1; j < g.piles.length; j += w, k++) if (g.piles[j].st.length > 1 && top(j) * 0.92 > (k * g.sq - 0.52) * g.u) tall = true;
          const want = !tall ? 'under' : q.i % w === w - 1 ? 'left' : 'right';
          seen[want]++;
          if (off(q.i) !== { under: 0, right: 0.47, left: -0.47 }[want]) wrong.push(`${key} after ${n}, pile ${q.i} should stand ${want}`);
        }
        for (const [i, d] of g.sim.moves()) {
          /* pulled down, it stays where it stood */
          const got = new Set(d === 1 ? [off(i)] : []);
          for (let far = 15; far <= 90; far += 5) {
            p.pull(i, d, far);
            got.add(off(i));
            /* the thumb is never quite straight */
            g.piles[i].dx += d % 2 ? 4 : 0;
            g.piles[i].dy += d % 2 ? 0 : 4;
            got.add(off(i));
          }
          seen.pulled++;
          if (got.size > 1) wrong.push(`${key} after ${n}, pile ${i} pulled ${d}: its number jumps ${[...got]}`);
          const k = g.sim.c[i],
            j = g.sim.land(i, d);
          if (k > 1 && d !== 1 && Math.abs(g.stepAt(i, d, k, k)[1] - (g.at(j)[1] - top(j) - g.u * 0.12)) > 1e-9) wrong.push(`${key} after ${n}, ${i},${d}: the last skip number is not on top`);
          if (k > 1 && d !== 1) seen.down++;
          g.cancel();
          g.pick = -1;
        }
      }
  same('counts stand under, or beside if a tall pile is in front, and do not jump while a pile is pulled', wrong.slice(0, 3), []);
  same('all of it was seen', Object.keys(seen).filter((k) => !seen[k]), []);
  /* beside its pile, and pulled that way: it stands on the other side from the start */
  for (const [key, hist, i, d] of [
    ['e47', [[22, 2], [13, 1]], 17, 0],
    ['d20270127', [[8, 0], [13, 0]], 9, 2],
    ['e40', [[9, 2], [19, 3], [7, 3], [3, 1]], 11, 2],
  ]) {
    p.show(key, SCREENS[0], hist);
    const rest = off(i),
      got = new Set();
    for (let far = 15; far <= 90; far += 5) {
      p.pull(i, d, far);
      got.add(off(i));
    }
    same(`${key}, pile ${i} pulled towards its number`, [rest, ...got], d ? [-0.47, 0.47] : [0.47, -0.47]);
  }
  /* the sum goes with the pile it belongs to */
  p.show(kinds.rich(), SCREENS[1]);
  const [i, d] = g.sim.moves()[0],
    j = g.sim.land(i, d);
  g.pick = i;
  const before = p.numbers();
  g.piles[j].dx = 6;
  g.piles[j].dy = -5;
  const moved = p.numbers().map((m, k) => [Math.round(m.x - before[k].x), Math.round(m.y - before[k].y)]).filter((m) => m[0] || m[1]);
  same('a sum moves with its pile', moved, [[6, -5]]);
  /* a count gives way when a figure would be covered, and not because two discs meet */
  p.show(TIGHT, SCREENS[1]);
  p.pull(12, 0, 52);
  const [x, y] = g.stepAt(12, 0, 1, 2),
    reach = Math.max(18, g.u * 0.31) / 2 + g.u * 0.19;
  same('where a count gives way', [g.taken(x - reach + 0.5, y), g.taken(x - reach - 0.5, y)], [true, false]);
}

/* the version without WebGL2 writes the same numbers */
function flat(same) {
  const p = page(),
    { g } = p;
  p.show(kinds.rich(), SCREENS[1], kinds.board(kinds.rich()).sol.slice(0, 3));
  let texts = [];
  const ctx = new Proxy({}, { get: (t, k) => (k in t ? t[k] : k === 'fillText' ? (n) => texts.push(+n) : () => ({ addColorStop() {} })), set: (t, k, v) => ((t[k] = v), true) });
  for (const m of g.sim.moves()) {
    p.pull(m[0], m[1], 52);
    const want = p.numbers().map((q) => q.n).sort();
    texts = [];
    g.paint(ctx);
    same('flat version, move ' + m, texts.sort(), want);
  }
}

function aim(same) {
  const p = page(),
    { g } = p;
  p.show(kinds.corner(), SCREENS[1]);
  const i = g.sim.c.findIndex((v, j) => v && g.sim.land(j, 0) >= 0 && g.sim.land(j, 1) >= 0),
    [x, y] = g.at(i),
    turn = (deg, far = 52) => {
      const t = (deg * Math.PI) / 180;
      g.move(x + Math.cos(t) * far, y + Math.sin(t) * far);
      return g.hold.d;
    },
    press = () => {
      g.cancel();
      g.pick = -1;
      g.down(x, y);
      if (g.hold.i !== i) throw new Error('another pile was taken');
    };
  /* near each of the four diagonals, coming from either side: the direction it had stays */
  for (const diagonal of [45, 135, 225, 315])
    for (const side of [-1, 1]) {
      press();
      const first = turn(diagonal + side * 30),
        got = new Set();
      p.heard.length = 0;
      for (let k = 0; k <= 360; k += 5) got.add(turn(diagonal + 5 * Math.sin((k * Math.PI) / 30), 40 + 12 * Math.cos((k * Math.PI) / 180)));
      same(`a wobble at ${diagonal}, from ${side}`, [[...got], p.heard.length], [[first], 0]);
      same(`clearly past ${diagonal}, from ${side}`, turn(diagonal - side * 6) !== first, true);
    }
  /* with no direction yet the longer axis wins, by however little */
  for (const [deg, d] of [[44, 0], [46, 1], [134, 1], [136, 2], [224, 2], [226, 3], [314, 3], [316, 0]]) {
    press();
    same('first aim at ' + deg, turn(deg), d);
  }
  const to = (dx, dy) => (g.move(x + dx, y + dy), g.hold.d);
  press();
  same('just under 1.2 times', [to(40, 0), to(40, 47.9)], [0, 0]);
  same('1.2 times is enough', to(40, 48), 1);
  same('and the same the other way', [to(47.9, 40), to(48, 40)], [1, 0]);
  same('turning round is at once', [to(30, 0), to(-15, 0), to(0, 30), to(0, -15)], [0, 2, 1, 3]);
  same('close to the start there is no direction', to(3, 13), -1);
  same('and none is remembered', to(20, 19), 0);
  g.cancel();
  g.down(x, y);
  same('nor from the hold before', [g.hold.d, to(19, 20)], [-1, 1]);
  /* one tick for each new direction it can land in, and none between */
  press();
  p.heard.length = 0;
  for (const deg of [0, 20, 40, 49, 80, 90, 50, 41]) turn(deg);
  same('ticks', p.heard.filter((h) => h === 'buzz 4').length, 2);
}

module.exports = function ahead(same) {
  sums(same);
  places(same);
  sides(same);
  flat(same);
  aim(same);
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
  console.log(bad ? `${bad} of ${n} checks FAILED` : `all ${n} checks pass`);
  process.exitCode = bad ? 1 : 0;
}
