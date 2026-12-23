'use strict';
/* node tools/make_levels.js
   Makes the 16 path boards: builds many candidates per slot, plays each with a random and a greedy bot, keeps the one closest to the
   difficulty wanted. Writes tools/new_levels.json; nothing in the game changes until you copy boards into game/js/levels.js. */
const { rules: T, seeded } = require('./load.js')();
function rate(s, bot, N = 60) {
  let w = 0,
    sum = 0;
  for (let k = 0; k < N; k++) {
    const r = seeded(k * 13 + 5);
    const v = new T.Sim(s);
    let g = 0;
    while (!v.solved()) {
      const m = v.moves();
      if (!m.length) break;
      let p;
      if (bot === 'r') p = r.pick(m);
      else {
        const b = Math.max(...m.map((q) => v.gain(q)));
        p = r.pick(m.filter((q) => v.gain(q) === b));
      }
      v.apply(p);
    }
    w += v.solved();
  }
  return w / N;
}
function ends(s) {
  const e = [];
  let full = true;
  for (let i = 0; i < s.w * s.h; i++) {
    const q = T.solve(new T.Sim(s), 40000, i);
    if (q.sol) e.push(i);
    else if (!q.full) full = false;
  }
  return { e, full };
}
module.exports = { T, rate, ends };
if (require.main === module) {
  const plan = [
    [{ n: 3, w: 3, h: 3 }, 'first'],
    [{ n: 4, w: 4, h: 3 }, ''],
    [{ n: 5, w: 4, h: 4 }, ''],
    [{ n: 6, w: 5, h: 4 }, ''],
    [{ n: 6, w: 5, h: 4, root: 1 }, 'moss'],
    [{ n: 7, w: 5, h: 5, root: 1 }, ''],
    [{ n: 7, w: 5, h: 5 }, ''],
    [{ n: 7, w: 5, h: 5, rock: 3 }, 'rock'],
    [{ n: 8, w: 5, h: 5, rock: 4 }, ''],
    [{ n: 8, w: 5, h: 5, white: 1 }, 'white'],
    [{ n: 9, w: 5, h: 5, white: 1 }, ''],
    [{ n: 8, w: 5, h: 5 }, 'breather'],
    [{ n: 9, w: 5, h: 6, ring: 1 }, 'ring'],
    [{ n: 10, w: 5, h: 6, ring: 1, rock: 3 }, ''],
    [{ n: 10, w: 5, h: 6, white: 1, rock: 3 }, ''],
    [{ n: 12, w: 5, h: 6, white: 1, ring: 1, rock: 3 }, ''],
  ];
  const out = [];
  plan.forEach(([o, tag], L) => {
    let best = null;
    const pool = [];
    for (let k = 1; k <= 260; k++) {
      const s = T.make(L * 1000 + k, o);
      if (!s) continue;
      const used = s.c.filter((v) => v).length;
      const xs = s.c.map((v, i) => (v ? i % s.w : -1)).filter((v) => v >= 0),
        ys = s.c.map((v, i) => (v ? (i / s.w) | 0 : -1)).filter((v) => v >= 0);
      if (L > 2 && (Math.max(...xs) - Math.min(...xs) < 2 || Math.max(...ys) - Math.min(...ys) < 2)) continue;
      const r = rate(s, 'r'),
        g = rate(s, 'g');
      const wantR = [1, 0.6, 0.35, 0.2][L] ?? Math.max(0.0, 0.14 - 0.008 * L);
      const cols = new Set(xs).size,
        rows = new Set(ys).size,
        tall = Math.max(...[0, 1, 2, 3, 4].map((x) => xs.filter((v) => v === x).length));
      let q = (cols - rows) * 0.25 - (tall > 3 ? (tall - 3) * 0.5 : 0) - Math.abs(r - wantR) * 4 - (L >= 3 ? g * 3 : 0);
      if (o.rock) {
        const v = new T.Sim({ ...s, rock: [] }),
          v2 = new T.Sim(s);
        q += v.moves().length !== v2.moves().length ? 0.4 : -0.3;
      }
      if (L === 0)
        q =
          (r === 1 && s.sol.some((m) => m[1] === 0) ? 1 : 0) +
          (s.sol[0][1] === 0 ? 1 : 0) +
          (s.sol[1] && s.sol[1][1] !== s.sol[0][1] ? 0.5 : 0);
      pool.push({ q, s, r, g, k });
    }
    pool.sort((a, b) => b.q - a.q);
    for (const c of pool.slice(0, L < 3 ? 6 : 14)) {
      c.e = ends(c.s);
      if (!o.root && !o.ring) c.q += 0.22 * Math.min(4, c.e.e.length - 1);
      if (!best || c.q > best.q) best = c;
    }
    const e = best.e;
    best.s.ends = e.e.length;
    console.error(
      L + 1,
      tag,
      JSON.stringify(o),
      'random',
      best.r.toFixed(2),
      'greedy',
      best.g.toFixed(2),
      'ends',
      e.e.length,
      e.full ? '' : '(partial)',
      'moves',
      best.s.sol.length,
    );
    out.push(best.s);
  });
  const out_file = require('path').join(__dirname, 'new_levels.json');
  require('fs').writeFileSync(out_file, '[' + out.map((x) => JSON.stringify(T.trim(x))).join(',') + ']');
  console.error('wrote', out_file);
}
