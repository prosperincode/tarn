'use strict';
/* Tarn. Stones on still water. A pile skips exactly as many places as it holds stones, and must come down on another pile.
   Gather everything into one cairn. */

/* ===================================================================== RULES (no drawing, no sound) */
const TarnRules = (() => {
  const D = [
    [1, 0],
    [0, 1],
    [-1, 0],
    [0, -1],
  ];
  /* spec: {w, h, c: stones per place, rock: [places a pile cannot skip across], root: mossy pile that never moves,
     white: pile whose top stone is quartz (nothing may land on it), ring: the only place the cairn may stand} */
  class Sim {
    constructor(s) {
      this.s = s;
      this.w = s.w;
      this.h = s.h;
      this.c = Uint8Array.from(s.c);
      this.rock = s.rock || [];
      this.root = s.root === undefined ? -1 : s.root;
      this.wh = s.white === undefined ? -1 : s.white;
      this.ring = s.ring === undefined ? -1 : s.ring;
      this.n = this.c.reduce((a, b) => a + b, 0);
      this.note = 0;
    }
    /* where would pile i land going direction d? -1 if it cannot */
    land(i, d) {
      const q = this.c[i];
      if (!q || i === this.root) return -1;
      const x = (i % this.w) + D[d][0] * q,
        y = ((i / this.w) | 0) + D[d][1] * q;
      if (x < 0 || y < 0 || x >= this.w || y >= this.h) return -1;
      const j = y * this.w + x;
      if (!this.c[j] || j === this.wh) return -1;
      for (let k = 1; k < q; k++) if (this.rock.includes(i + (D[d][0] + D[d][1] * this.w) * k)) return -1;
      return j;
    }
    moves() {
      const m = [];
      for (let i = 0; i < this.c.length; i++) if (this.c[i]) for (let d = 0; d < 4; d++) if (this.land(i, d) >= 0) m.push([i, d]);
      return m;
    }
    legal(m) {
      return this.land(m[0], m[1]) >= 0;
    }
    apply(m) {
      const j = this.land(m[0], m[1]);
      this.c[j] += this.c[m[0]];
      this.c[m[0]] = 0;
      if (this.wh === m[0]) this.wh = j;
      this.last = j;
      this.note = 12 - Math.min(12, this.c[j]);
      return j;
    }
    piles() {
      let k = 0;
      for (const v of this.c) if (v) k++;
      return k;
    }
    solved() {
      return this.piles() === 1 && (this.ring < 0 || this.c[this.ring] > 0);
    }
    stuck() {
      return !this.solved() && !this.moves().length;
    }
    gain(m) {
      const j = this.land(m[0], m[1]);
      return this.c[m[0]] + this.c[j];
    }
    score() {
      return this.n - this.piles();
    }
    way() {
      return '' + this.c.findIndex((v) => v > 0);
    }
    copy() {
      const t = Object.create(Sim.prototype);
      Object.assign(t, this);
      t.c = this.c.slice();
      return t;
    }
    /* one character for each place, then the quartz. Joined numbers would not do: 1,11 and 11,1 would look the same */
    key() {
      return String.fromCharCode.apply(null, this.c) + this.wh;
    }
  }
  /* the stored answer is legal and finishes the board */
  function answered(s) {
    const v = new Sim(s);
    return s.sol.every((m) => v.legal(m) && v.apply(m) >= 0) && v.solved();
  }
  /* a board that was saved is still one that can be played. A damaged save may hold anything */
  function whole(s) {
    const cell = (i) => Number.isInteger(i) && i >= 0 && i < s.c.length;
    try {
      return (
        s.w * s.h === s.c.length &&
        s.c.length <= 30 &&
        s.c.every((v) => Number.isInteger(v) && v >= 0) &&
        s.c.reduce((a, b) => a + b) <= 15 &&
        [s.w, s.h].every((v) => Number.isInteger(v) && v > 0) &&
        (s.rock || []).every((i) => cell(i) && !s.c[i]) &&
        [s.root, s.white].every((i) => i === undefined || (cell(i) && s.c[i] > 0)) &&
        (s.ring === undefined || cell(s.ring)) &&
        (s.ends === undefined || (Number.isInteger(s.ends) && s.ends >= 0)) &&
        answered(s)
      );
    } catch (e) {
      return false;
    }
  }
  /* depth-first search. want: only accept a finish on this place. Gives up after cap positions */
  function solve(sim, cap = 60000, want = -1) {
    const seen = new Set();
    let n = 0,
      out = null;
    (function go(s, path) {
      if (out || n > cap) return;
      const k = s.key();
      if (seen.has(k)) return;
      seen.add(k);
      n++;
      if (s.solved()) {
        if (want < 0 || s.c[want]) out = path;
        return;
      }
      for (const m of s.moves()) {
        if (want >= 0 && m[0] === want && s.piles() < 3) continue;
        const t = s.copy();
        t.apply(m);
        go(t, path.concat([m]));
      }
    })(sim, []);
    return { sol: out, n, full: n <= cap };
  }
  /* un-play a finished cairn: lift the top k stones off and put them k places away. Always gives a board that can be solved */
  function make(seed, o) {
    const r = seeded(seed),
      w = o.w || 5,
      h = o.h || 6,
      N = w * h;
    for (let t = 0; t < 500; t++) {
      const c = new Uint8Array(N),
        end = r.int(0, N);
      c[end] = o.n;
      const sol = [],
        cross = new Set();
      let fail = 0,
        white = o.white ? end : -1,
        root = o.root ? end : -1;
      while (c.some((v, i) => v > (o.start || 1) && !(i === root && v <= 1)) && fail < 260) {
        const i = r.int(0, N),
          v = c[i];
        if (v < 2) {
          fail++;
          continue;
        }
        const top = Math.min(v - 1, 5),
          k = r.int(1, top + 1),
          d = r.int(0, 4),
          x = (i % w) - D[d][0] * k,
          y = ((i / w) | 0) - D[d][1] * k,
          j = y * w + x;
        if (x < 0 || y < 0 || x >= w || y >= h || c[j] || cross.has('at' + j)) {
          fail++;
          continue;
        }
        c[j] = k;
        c[i] -= k;
        if (white === i) white = j;
        sol.unshift([j, d]);
        for (let q = 1; q < k; q++) cross.add(j + (D[d][0] + D[d][1] * w) * q);
        if (o.start && r() < 0.25 && Math.max(...c) <= o.start) break;
      }
      if (c.some((v) => v > (o.start || 1))) continue;
      const s = { w, h, c: [...c], sol };
      if (o.root) s.root = root;
      if (o.white) s.white = white;
      if (o.ring) s.ring = end;
      if (o.rock) {
        const free = [...Array(N).keys()].filter((i) => !c[i] && !cross.has(i));
        r.shuffle(free);
        s.rock = free.slice(0, o.rock);
      }
      const v = new Sim(s);
      let ok = true;
      for (const m of sol) {
        if (!v.legal(m)) {
          ok = false;
          break;
        }
        v.apply(m);
      }
      if (!ok || !v.solved()) continue;
      return s;
    }
    return null;
  }
  /* a pile can only land where stones already stand, so empty outer rows and columns change nothing: cut them off */
  function trim(s) {
    let x0 = 99,
      x1 = 0,
      y0 = 99,
      y1 = 0;
    s.c.forEach((v, i) => {
      if (!v) return;
      const x = i % s.w,
        y = (i / s.w) | 0;
      x0 = Math.min(x0, x);
      x1 = Math.max(x1, x);
      y0 = Math.min(y0, y);
      y1 = Math.max(y1, y);
    });
    const w = x1 - x0 + 1,
      h = y1 - y0 + 1,
      to = (i) => (((i / s.w) | 0) - y0) * w + (i % s.w) - x0,
      c = [];
    for (let y = y0; y <= y1; y++) for (let x = x0; x <= x1; x++) c.push(s.c[y * s.w + x]);
    const o = Object.assign({}, s, { w, h, c, sol: s.sol.map((m) => [to(m[0]), m[1]]) });
    for (const k of ['root', 'white', 'ring']) if (s[k] >= 0) o[k] = to(s[k]);
    if (s.rock)
      o.rock = s.rock
        .filter((i) => {
          const x = i % s.w,
            y = (i / s.w) | 0;
          return x >= x0 && x <= x1 && y >= y0 && y <= y1;
        })
        .map(to);
    return o;
  }
  return { Sim, solve, make, trim, answered, whole, D };
})();
