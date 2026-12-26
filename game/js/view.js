'use strict';
/* ===================================================================== VIEW */
/* How a skip loses energy. Filmed skipping stones keep their forward speed and only fly lower each time (Clanet and Bocquet,
   2005), so every skip here takes the same time and the arcs get flatter. The beat stays even, which keeps it easy to count. */
const HOP = { time: 0.185, long: 0.3, rise: 0.5, keep: 0.8 };
/* how many times as long the other axis must be to take over the aim, so a thumb near a diagonal does not flicker */
const AIM = 1.2;
/* a held pile follows the thumb by this part of the way, and no further than the thumb has gone after so many px */
const PULL = { part: 0.32, far: 70 };
/* seconds in which the hills and the light of one shore turn into those of another. A thumb on the lake hurries them, as it hurries the
   eye on its way back up. No stone rises before they are there */
const WALK = { time: 0.6, held: 0.2 };
/* a window of more than so many square px, such as a tablet's, is drawn with fewer dots to the px from the start */
const VAST = { from: 700000, res: 1.3 };
/* the soft dark behind the end line: how dark it is, how far up and down it goes, in px, and the part of the way that is all dark */
const SHADE = { dark: 0.76, high: 90, core: 0.24 };
/* where the cairn of this board has rested before, a small flat stone lies just under the water: how far to the left and in front of the middle
   of the place, and how large, in cells. A pile stands on every such place when the board opens, so in the middle nobody would see it */
const BED = { left: 0.3, down: 0.28, r: 0.18 };
class Tarn extends Show {
  constructor(def, o) {
    super(def, o);
    this.releaseT = Quiet.matches ? 2.2 : 4.2;
    this.pace = 0.42;
    this.fl = [];
    this.piles = [];
    this.gw = 112;
    this.top = 0; /* height of the bar, which floats over the sky */
    this.foot = 0; /* the phone's own strip at the bottom */
    this.tilt = 0;
    this.come = 0;
    this.prog = 0;
    this.parts = null; /* how much of each of the five shores is in the picture */
    this.walk = null; /* on the way from one to another: { from, there, t } */
    this.glass = null; /* the lake from lake.js, if this device can draw one */
    this.lists = { shade: [], items: [], under: [], over: [] };
    this.vast = false; /* the window has many more dots than a phone's */
    this.res = Store.get('res', 2);
    this.slow = { n: 0, t: 0, was: 0 };
  }
  get lake() {
    return this.glass && !this.glass.lost ? this.glass : null;
  }
  start(key, asked) {
    const from = this.state === 'keep' && !Quiet.matches;
    super.start(key, asked);
    /* most answers about a board that was left open are there at once, so it opens in its own light */
    this.think();
    this.prog = this.goal();
    this.come = from ? 1 : 0;
    this.rise = Quiet.matches ? 1 : 0;
    this.sig = '';
    /* to the shore of this board. At once if nothing was on screen yet, or with less motion */
    const there = [1, 2, 3, 4, 5].map((n) => (n === this.bank() ? 1 : 0));
    if (this.parts && this.time > 0 && !Quiet.matches && this.parts.some((v, i) => v !== there[i])) this.walk = { from: this.parts, there, t: 0 };
    else {
      this.parts = there;
      this.walk = null;
    }
  }
  resize(W, H) {
    const other = W !== this.W || H !== this.H;
    /* how finely a large window is drawn is found out and kept for itself, so a phone that is unfolded and folded again is as sharp as before */
    if (W * H > VAST.from !== this.vast) {
      this.vast = !this.vast;
      this.res = Store.get(this.vast ? 'wide' : 'res', this.vast ? VAST.res : 2);
      this.slow = { n: 0, t: 0, was: 0 };
    }
    super.resize(W, H);
    /* every pile stands where the moves have brought it. They are counted when the thumb lets go, so nothing in the air is lost */
    if (other && this.home) {
      this.marks = [];
      this.beads = [];
      this.sync(true);
    }
  }
  /* how far the board has come, 0 to 1. The dawn follows it, and undo takes it back. Once the board is lost it stays where it was */
  goal() {
    return this.homes ? this.lit() / Math.max(1, this.homes.length - 1) : 0;
  }
  layout() {
    const W = this.box,
      H = this.H - this.top - this.foot,
      s = this.spec;
    this.hy = this.top + H * 0.135;
    this.u = Math.min(W / (s.w + 0.62), (H * 0.6) / (s.h * 0.8 + 0.4), 104);
    const room = Math.max(20, H - H * 0.135 - 150);
    this.u = Math.min(this.u, room / (0.8 * Math.max(1, s.h - 1) + 0.6));
    this.sq = clamp(room / (Math.max(1, s.h - 0.4) * this.u), 0.78, 1.08);
    this.ox = this.W / 2 - ((s.w - 1) * this.u) / 2;
    this.oy = this.hy + (H * 0.865 - 78) / 2 - ((s.h - 1) * this.u * this.sq) / 2 + Math.min(this.u * 0.2, 14);
    this.gx = W / this.gw;
    this.gy = this.gx * 0.62;
    this.gh = Math.ceil((this.H - this.hy) / this.gy) + 1;
    const w = this.gw,
      h = this.gh,
      n = w * h;
    /* the same arrays serve every board. Making new ones, or working out the edges again, would cost a late frame */
    if (!this.ht || this.ht.length !== n) {
      this.ht = new Float32Array(n);
      this.vl = new Float32Array(n);
      this.wave = { w, h, data: new Float32Array(n * 2), fresh: true };
      /* waves fade before the edge */
      this.rim = new Float32Array(n);
      for (let y = 0, i = 0; y < h; y++)
        for (let x = 0; x < w; x++, i++) {
          const e = 1 - Math.min(x, w - 1 - x, y * 0.7, (h - 1 - y) * 0.7) / 9;
          this.rim[i] = 0.988 - (e > 0 ? 0.1 * e * e : 0);
        }
      this.dam = new Float32Array(n);
    }
    this.ht.fill(0);
    this.vl.fill(0);
    this.wave.data.fill(0);
    this.wave.fresh = true;
    /* and break around a spire */
    this.dam.set(this.rim);
    for (const r of s.rock || []) {
      const a = this.at(r),
        R = this.u * 0.25,
        cx = (a[0] - this.left) / this.gx,
        cy = (a[1] + this.u * 0.1 - this.hy) / this.gy;
      for (let y = Math.ceil(cy - (R * 0.5) / this.gy); y <= cy + (R * 0.5) / this.gy; y++)
        for (let x = Math.ceil(cx - R / this.gx); x <= cx + R / this.gx; x++)
          if (((x - cx) * this.gx) ** 2 + ((y - cy) * this.gy * 2) ** 2 < R * R && x >= 0 && x < w && y >= 0 && y < h) this.dam[y * w + x] = 0;
    }
    this.wc = null;
    this.live = 0;
    this.bg = null;
    this.sig = '';
    this.spires = (s.rock || []).map((i) => this.crag(i));
  }
  at(i) {
    return [this.ox + (i % this.spec.w) * this.u, this.oy + ((i / this.spec.w) | 0) * this.u * this.sq];
  }
  setup() {
    this.fl = [];
    this.marks = [];
    this.beads = [];
    this.hold = null;
    this.pick = -1;
    const s = this.spec,
      r = seeded(s.c.join('').length * 31 + s.sol.length * 7 + (+this.key.slice(1) || 0));
    const deck = [];
    for (let q = 0; q < 4; q++) deck.push(...r.shuffle(q % 2 ? [0, 1, 2, 3, 4, 5, 6] : [0, 1, 2, 3, 4, 5, 6, 7]));
    let dk = 0; /* tones are dealt, so neighbours rarely match */
    this.home = s.c.map((v, i) =>
      [...Array(v)].map((_, k) => ({
        id: deck[dk++ % deck.length] + 8 * r.int(0, 9),
        kind: s.white === i && k === v - 1 ? 1 : s.root === i && k === 0 ? 2 : 0,
        s: s.root === i && k === 0 ? 1.16 : r(0.9, 1.07),
        dx: r(-0.045, 0.045),
      })),
    );
    if (this.state === 'play') Sfx.drone([73.42, 110, 146.83], 0.028);
    this.homes = s.c.map((v, i) => (v ? i : -1)).filter((i) => i >= 0);
  }
  /* the stones of every pile, worked out from the move list, so undo and resume always agree with the rules */
  gather() {
    const P = this.home.map((a) => a.slice()),
      s = new TarnRules.Sim(this.spec);
    for (const m of this.hist) {
      const j = s.apply(m);
      P[j] = P[j].concat(P[m[0]]);
      P[m[0]] = [];
    }
    return P;
  }
  sync(now) {
    if (this.rewinding) return;
    const old = this.piles;
    this.piles = this.gather().map((st, i) => ({ st, i, z: 0, vz: 0, q: 0, vq: 0, dx: 0, dy: 0, h: 0 }));
    this.fl = [];
    this.hold = null;
    this.pick = -1;
    if (!now && old && !this.gentle)
      this.piles.forEach((p, i) => {
        const o = old[i];
        if (!o || o.st.length === p.st.length) return;
        if (p.st.length) {
          p.z = -5;
          p.vz = 90;
          this.drop(...this.at(i), 0.5);
        }
      });
  }
  /* undo shows the pile gliding home. The rules have already gone back, so nothing waits for it */
  /* late: seconds since the pile was due to leave */
  takeBack(nth = 0, late = 0) {
    const m = this.hist[this.hist.length - 1];
    if (this.state !== 'play' || !m) return;
    this.gentle = true;
    this.rewinding = nth > 0;
    super.takeBack(nth);
    this.gentle = this.rewinding = false;
    const [i, d] = m,
      p = this.piles[i],
      to = this.sim.land(i, d);
    if (nth) this.keepUp(to);
    if (to < 0 || Quiet.matches) return;
    const back = nth ? UNDO.step : 0.3;
    this.fl.push({ st: p.st, i: to, to: i, d: (d + 2) % 4, n: this.sim.c[i], k: 0, t: late / back, back, sx: 0, sy: 0, z0: this.seat(this.piles[to].st, p.st) });
    p.st = [];
  }
  /* in a rewind the other piles stay in the air and go on bobbing. Only the stones are dealt again */
  keepUp(to) {
    this.hold = null;
    this.pick = -1;
    this.finish(to);
    while (this.fl.length > 2) this.finish(this.fl[0].to);
    this.gather().forEach((st, i) => (this.piles[i].st = st));
    for (const f of this.fl) {
      const p = this.piles[f.to];
      p.st = p.st.slice(0, -f.st.length);
    }
  }
  drop(x, y, a) {
    const cx = (x - this.left) / this.gx,
      cy = (y + this.u * 0.1 - this.hy) / this.gy,
      g = this.u * 0.115,
      sx = Math.max(1, g / this.gx),
      sy = Math.max(1, (g * 0.62) / this.gy),
      R = Math.ceil(sx * 3),
      Q = Math.ceil(sy * 3);
    for (let j = -Q; j <= Q; j++)
      for (let i = -R; i <= R; i++) {
        const X = Math.round(cx) + i,
          Y = Math.round(cy) + j;
        if (X > 0 && Y > 0 && X < this.gw - 1 && Y < this.gh - 1) {
          const q = ((X - cx) / sx) ** 2 + ((Y - cy) / sy) ** 2;
          this.vl[Y * this.gw + X] -= a * 1.5 * (1 - q * 0.36) * Math.exp(-q * 0.6);
        }
      }
    this.live = 4.5;
  }
  /* a few beads of water where a stone touches */
  splash(x, y, a, far) {
    if (Quiet.matches) return;
    for (let i = 0; i < 5; i++) {
      const t = rnd(-0.2, Math.PI + 0.2),
        o = far ? this.u * 0.42 : this.u * 0.1;
      this.beads.push({ x: x + Math.cos(t) * o, y: y + this.u * 0.1 + Math.sin(t) * o * 0.45, z: 2, vx: Math.cos(t) * rnd(14, 40) * a, vy: Math.sin(t) * rnd(6, 16) * a, vz: rnd(60, 125) * a, r: rnd(0.8, 1.7) });
    }
  }
  find(x, y) {
    let b = -1,
      m = this.u * 0.66;
    for (let i = 0; i < this.sim.c.length; i++) {
      if (!this.sim.c[i]) continue;
      const p = this.at(i),
        up = Math.min(this.u * 0.75, (this.sim.c[i] - 1) * this.u * 0.2),
        d = Math.hypot(p[0] - x, Math.max(0, Math.abs(p[1] - up / 2 - y) - up / 2));
      if (d < m) {
        m = d;
        b = i;
      }
    }
    return b;
  }
  finish(to) {
    for (const f of this.fl.filter((q) => to === undefined || q.to === to)) {
      this.fl.splice(this.fl.indexOf(f), 1);
      this.put(f, true);
    }
  }
  press(x, y) {
    const i = this.find(x, y);
    /* tap to choose, tap again to send: the same board also takes a drag */
    if (this.pick >= 0) {
      for (let d = 0; d < 4; d++) {
        const j = this.sim.land(this.pick, d);
        if (j >= 0) {
          const p = this.at(j);
          if (Math.hypot(p[0] - x, p[1] - y - 4) < this.u * 0.55 && i !== this.pick) {
            const k = this.pick;
            this.pick = -1;
            this.hold = null;
            this.send([k, d], 'tap', 0, 0);
            return;
          }
        }
      }
    }
    this.pick = -1;
    if (i < 0) {
      this.drop(x, y, 0.35);
      Sfx.bell(Sfx.note(9, 220), 0.03, 0.3, [[1, 1, 1]]);
      return;
    }
    /* other piles may still be in the air. Only one on its way to this pile has to come down now */
    this.finish(i);
    this.hold = { i, x, y, dx: 0, dy: 0, d: -1, t: 0 };
    if (i !== this.spec.root) this.drop(...this.at(i), 0.42);
    Sfx.bell(Sfx.note(12 - Math.min(12, this.sim.c[i]), 147), 0.045, 0.25, STONE);
    buzz(5);
  }
  drag(x, y) {
    const h = this.hold;
    if (!h) return;
    h.dx = x - h.x;
    h.dy = y - h.y;
    const L = Math.hypot(h.dx, h.dy);
    let d = -1;
    if (L > 14) {
      /* the longer axis wins, but the one being aimed along only gives way to one clearly longer */
      const X = Math.abs(h.dx),
        Y = Math.abs(h.dy),
        across = h.d < 0 ? X > Y : h.d % 2 ? X >= Y * AIM : Y < X * AIM;
      d = across ? (h.dx > 0 ? 0 : 2) : h.dy > 0 ? 1 : 3;
    }
    if (d !== h.d) {
      h.d = d;
      if (d >= 0 && this.sim.land(h.i, d) >= 0) {
        Sfx.bell(Sfx.note(8, 220), 0.022, 0.12, [[1, 1, 1]]);
        buzz(4);
      }
    }
  }
  release() {
    const h = this.hold;
    if (!h) return;
    this.hold = null;
    const L = Math.hypot(h.dx, h.dy);
    if (L < 12) {
      this.pick = h.i;
      return;
    }
    if (h.d >= 0 && L > 16 && this.sim.land(h.i, h.d) >= 0) {
      this.send([h.i, h.d], 'drag', h.dx, h.dy);
      return;
    }
    /* it cannot land there: it leans that way, and comes back */
    const p = this.piles[h.i];
    p.dx = clamp(h.dx * 0.3, -14, 14);
    p.dy = clamp(h.dy * 0.3, -10, 10);
    p.vq = clamp(h.dx * 0.05, -3, 3) || 1.5;
    Log.mark('refused');
    Sfx.tone(104, 0.16, 'sine', 0.09, 0.8);
  }
  putDown() {
    this.hold = null;
  }
  /* how high a pile must be held to rest on what is already there, in px */
  seat(below, st) {
    return TarnArt.top(below, this.u) + (st.length ? TarnArt.top([st[0]], this.u) * 0.3 : 0);
  }
  send(m, how, dx, dy) {
    const [i, d] = m,
      to = this.sim.land(i, d);
    this.finish(i);
    this.finish(to);
    const p = this.piles[i],
      a = this.at(i);
    this.piles[i] = { st: [], i, z: 0, vz: 0, q: 0, vq: 0, dx: 0, dy: 0, h: 0 };
    this.fl.push({ st: p.st, i, d, n: this.sim.c[i], k: 0, t: 0, sx: p.dx, sy: p.dy, z0: p.h, q: p.q, to });
    this.drop(a[0], a[1], 0.8);
    this.splash(a[0], a[1], 0.6);
    this.commit(m, how);
  }
  put(f, quick) {
    const p = this.piles[f.to],
      a = this.at(f.to),
      n = p.st.length + f.st.length;
    p.st = p.st.concat(f.st);
    if (f.back) {
      p.vz = -60;
      if (!quick) this.drop(a[0], a[1], 0.6);
      return;
    }
    /* a taller pile pushes deeper into the water and takes longer to come back up */
    p.vz = -(105 + Math.min(12, n) * 9);
    p.vq += TarnRules.D[f.d][0] * (2.4 + n * 0.1) || 0.9;
    this.drop(a[0], a[1], 1.25 + n * 0.09);
    this.splash(a[0], a[1], 0.7, true);
    if (!quick) {
      const k = 12 - Math.min(12, n);
      Sfx.bell(Sfx.note(k, 147), 0.26, 1.25, STONE);
      Sfx.noise(0.05, 0.12, 1900 - n * 90, 1.4);
      if (n > 3) Sfx.bell(Sfx.note(k, 73.5), 0.13, 1.6, [[1, 1, 1]]);
      buzz(8 + Math.min(16, n * 2));
    }
  }
  settled() {
    if (this.fl.length) return false;
    const p = this.piles[this.sim.last];
    return Math.abs(p.vz) < 6 && Math.abs(p.vq) < 0.12 && Math.abs(p.q) < 0.05;
  }
  cell(f, k) {
    return f.i + (TarnRules.D[f.d][0] + TarnRules.D[f.d][1] * this.spec.w) * k;
  }
  /* where a flying pile is: a true arc between the things it touches, lower with every skip */
  arc(f) {
    const a = this.at(f.i),
      D = TarnRules.D[f.d],
      u = this.u,
      sy = u * this.sq;
    if (f.back) {
      const t = Ease.inOut(f.t),
        b = this.at(f.to);
      return [lerp(a[0], b[0], t), lerp(a[1], b[1], t), lerp(f.z0, 0, t) + 4 * t * (1 - t) * u * (1.4 * f.back)]; /* a quicker glide is a lower one */
    }
    const q = f.k + f.t,
      o = f.k ? 0 : 1 - f.t,
      z0 = f.k ? this.seat(this.piles[this.cell(f, f.k)].st, f.st) : f.z0,
      z1 = this.seat(this.piles[this.cell(f, f.k + 1)].st, f.st),
      h = u * HOP.rise * Math.pow(HOP.keep, f.k) * (1 - Math.min(0.24, f.n * 0.02)) + Math.abs(z1 - z0) * 0.35;
    return [a[0] + D[0] * u * q + f.sx * o, a[1] + D[1] * sy * q + f.sy * o, lerp(z0, z1, f.t) + 4 * f.t * (1 - f.t) * h];
  }
  tick(dt) {
    const T = Prefs.long ? HOP.long : HOP.time;
    for (const f of this.fl.slice()) {
      f.t += dt / (f.back || T);
      while (f.t >= 1) {
        f.t -= 1;
        f.k++;
        if (f.back || f.k >= f.n) {
          this.fl.splice(this.fl.indexOf(f), 1);
          this.put(f);
          break;
        }
        const c = this.cell(f, f.k),
          a = this.at(c),
          hit = this.piles[c].st.length;
        this.marks.push([a[0], a[1] + this.u * 0.1, 0]);
        if (hit) this.piles[c].vz = -50;
        else this.splash(a[0], a[1], 0.8);
        this.drop(a[0], a[1], (hit ? 0.4 : 1) * Math.pow(0.93, f.k - 1));
        Sfx.bell(Sfx.note(12 - f.n + f.k + 1, 220), 0.1, 0.55, hit ? STONE : DROP);
      }
    }
    for (const p of this.piles) {
      if (!p.st.length) continue;
      const n = p.st.length,
        K = (Prefs.long ? 150 : 330) / (1 + Math.min(12, n) * 0.022),
        C = Prefs.long ? 11 : 19;
      p.vz += (-p.z * K - p.vz * C) * dt;
      p.z += p.vz * dt;
      p.vq += (-p.q * (210 / (1 + n * 0.06)) - p.vq * (Prefs.long ? 5 : 10)) * dt;
      p.q += p.vq * dt;
      const e = Math.exp(-dt * 13);
      p.dx *= e;
      p.dy *= e;
      /* lifted while held or chosen. A taller pile comes up a little slower and not as far */
      const up = p.i === this.spec.root ? 0 : this.hold && this.hold.i === p.i ? 1 : this.pick === p.i ? 0.8 : 0;
      p.h += (up * this.u * (0.24 - Math.min(8, n) * 0.008) - p.h) * Math.min(1, dt * (up ? 20 - Math.min(10, n) * 0.7 : 12));
    }
    if (this.hold) {
      this.hold.t += dt;
      const p = this.piles[this.hold.i],
        h = this.hold,
        r = this.spec.root === h.i ? 0.06 : PULL.part,
        l = Math.hypot(h.dx, h.dy) || 1,
        k = (Math.min(l, PULL.far) / l) * r;
      p.dx = lerp(p.dx, h.dx * k, Math.min(1, dt * 26));
      p.dy = lerp(p.dy, h.dy * k, Math.min(1, dt * 26));
      if (this.spec.root !== h.i) p.q = lerp(p.q, clamp(h.dx * 0.004, -0.25, 0.25), Math.min(1, dt * 14));
    }
    for (const m of this.marks) m[2] += dt;
    this.marks = this.marks.filter((m) => m[2] < 1.3);
    for (const b of this.beads) {
      b.x += b.vx * dt;
      b.y += b.vy * dt;
      b.vz -= 520 * dt;
      b.z += b.vz * dt;
    }
    if (this.beads.length) this.beads = this.beads.filter((b) => b.z > 0);
    if (this.live > 0) {
      this.live -= dt;
      this.acc = Math.min(2.5, (this.acc || 0) + dt * 60);
      const was = this.acc;
      while (this.acc >= 1) {
        this.acc--;
        this.ripple();
      }
      if (was >= 1) this.slopes();
    }
    this.prog += (this.goal() - this.prog) * Math.min(1, dt * 1.5);
    if (this.walk) {
      const w = this.walk;
      w.t += dt / (this.holding ? WALK.held : WALK.time);
      const q = w.t * w.t * (3 - 2 * w.t);
      this.parts = w.t < 1 ? w.from.map((v, i) => lerp(v, w.there[i], q)) : w.there;
      if (w.t >= 1) this.walk = null;
    }
    if (this.come > 0) this.come = Math.max(0, this.come - dt / (this.holding ? 0.35 : 1.1));
    else if (!this.walk && this.rise < 1) this.rise = Math.min(1, this.rise + dt / (this.holding ? 0.15 : 0.8));
    if (!this.lake && (this.state === 'hush' || (this.state === 'release' && !this.tilt))) {
      const st = (this.piles.find((p) => p.st.length === this.sim.n) || { st: [] }).st;
      if (st.length) {
        this.big = this.keepShape(st);
        const q = st[(this.warm = (this.warm || 0) + 1) % st.length];
        TarnArt.stone(q.id, this.big * 0.9 * q.s, TarnArt.LIGHTS[this.light], q.kind, 2);
      }
    }
    if (this.state === 'release') this.rel();
  }
  /* the water: a plain wave equation. Rings leave a touch at about 120 px a second, which is the slowest a real ripple can go
     (23 cm a second) if a stone is 12 cm across */
  ripple() {
    const w = this.gw,
      h = this.gh,
      A = this.ht,
      V = this.vl,
      Q = this.dam;
    for (let y = 1; y < h - 1; y++)
      for (let i = y * w + 1, end = i + w - 2; i < end; i++) V[i] = (V[i] + (A[i - 1] + A[i + 1] + A[i - w] + A[i + w] - 4 * A[i]) * 0.32) * Q[i];
    for (let i = w; i < A.length - w; i++) A[i] = (A[i] + V[i]) * 0.993;
  }
  /* the slope of the water, which is all the lake needs to know */
  slopes() {
    const w = this.gw,
      h = this.gh,
      A = this.ht,
      D = this.wave.data,
      k = 1.15 * Math.min(1, Math.max(0, this.live));
    for (let y = 1; y < h - 1; y++)
      for (let i = y * w + 1, end = i + w - 2; i < end; i++) {
        const a = (A[i - 1] - A[i + 1]) * k,
          b = (A[i - w] - A[i + w]) * k;
        D[i * 2] = a / (1 + (a < 0 ? -a : a));
        D[i * 2 + 1] = b / (1 + (b < 0 ? -b : b));
      }
    this.wave.fresh = true;
  }
  /* ---------- the release: one last ring of water, then the eye comes down to the lake as the sun lifts */
  letGo() {
    this.evt = 0;
    this.from = this.at(this.sim.last);
    Sfx.bell(Sfx.note(0, 73.5), 0.26, 4.5, [
      [1, 1, 1],
      [2, 0.3, 0.7],
      [3, 0.12, 0.5],
    ]);
    Sfx.drone([73.42, 110, 146.83, 220], 0.03);
    const p = this.phrase;
    p.forEach((n, i) => Sfx.bell(Sfx.note(n, 294), 0.12, 1.5, STONE, 0.25 + i * 0.17));
    [0, 2, 4, 7].forEach((s, i) =>
      Sfx.bell(
        Sfx.note(s + 5, 147),
        0.09,
        3.2,
        [
          [1, 1, 1],
          [2, 0.2, 0.5],
        ],
        0.5 + p.length * 0.17 + i * 0.09,
      ),
    );
  }
  rel() {
    if (!this.evt) {
      this.evt = 1;
      this.drop(this.from[0], this.from[1], 2);
    }
    const t = clamp(this.stateT / (Quiet.matches ? 1.5 : 3.1), 0, 1);
    this.tilt = t * t * t * (t * (t * 6 - 15) + 10);
  }
  keepData() {
    const st = this.piles.find((p) => p.st.length === this.sim.n) || { st: [] };
    let L = st.st;
    if (this.fl.length) {
      const f = this.fl[0];
      L = this.piles[f.to].st.concat(f.st);
    }
    const shore = this.bank();
    return { light: this.light, ...(shore > 1 ? { shore } : {}), stones: L.map((s) => ({ id: s.id, kind: s.kind, s: +s.s.toFixed(3), dx: +s.dx.toFixed(3) })) };
  }
  line() {
    const d = this.done[this.key],
      n = d ? d.ways.length : 1,
      t = this.spec.ends;
    /* 0: nobody has counted them, so only what was found is said */
    if (!t) return `Resting places found: ${n}`;
    return t === 1 ? 'The only place it could rest' : n >= t ? `Every resting place found: ${t}` : `Resting places found: ${n} of ${t}`;
  }
  gesture(m) {
    const a = this.at(m[0]),
      d = TarnRules.D[m[1]];
    return [
      [a[0], a[1], 0],
      [a[0], a[1], 0.16],
      [a[0] + d[0] * 52, a[1] + d[1] * 46, 0.52],
      [a[0] + d[0] * 54, a[1] + d[1] * 48, 0.66],
    ];
  }
  /* the hour on the lake right now, and how far the eye has come down to it */
  mood() {
    const c = this.come * this.come * (3 - 2 * this.come),
      e = Math.max(this.state === 'play' || this.state === 'hush' ? 0 : this.state === 'keep' ? 1 : this.tilt, c),
      p = lerp(clamp(this.prog, 0, 1) * LOOK.dawn, 1, e);
    return { e, p };
  }
  draw(ctx) {
    if (!this.lake) return super.draw(ctx);
    this.paintLake();
    /* the canvas on top holds only the buttons and the ghost thumb, and is redrawn only when they change */
    const hint = !this.clean && this.hints && this.state === 'play' && this.idle > 1,
      moving = hint || (this.auto && this.gest) || this.glowU > 0.02 || (this.ringU > 0 && this.ringU < 1) || (this.state === 'keep' && this.stateT < 1.3),
      sig = this.key + this.state + !!this.hist.length + (this.ringU > 0) + this.light + !!this.gest + this.W + 'x' + this.H + FONT;
    if (!moving && sig === this.sig) return;
    this.sig = moving ? '' : sig;
    this.btns.length = 0;
    ctx.globalAlpha = 1;
    ctx.clearRect(0, 0, this.W, this.H);
    this.hint(ctx);
    if (this.auto && this.gest) this.hand(ctx, this.gest.x, this.gest.y, true, 0.9);
    if (!this.clean) this.bottom(ctx);
  }
  paintLake() {
    const { e, p } = this.mood(),
      A = TarnArt,
      L = A.light(this.light, p, this.parts),
      { shade, items, under, over } = this.lists,
      H = this.H,
      W = this.box,
      mid = this.left + W * 0.46,
      u = this.u,
      fade = 1 - clamp(e * 3, 0, 1),
      keep = this.state === 'release' || this.state === 'keep';
    shade.length = items.length = under.length = over.length = 0;
    const pen = {
      ring: (x, y, r, a, q, w, glow = 0) => under.push([x, y, r, q, w, 0, glow, a, L.cSun, r < u * 0.2 ? 0.25 : 1]),
      disc: (x, y, r, a, q, c, hi) => (hi ? over : under).push([x, y, r, q, 0, 1, 0, a, c || L.cSun, hi ? 0 : 0.15]),
      bed: (x, y, r, a, q, c) => under.push([x, y, r, q, 0, 1, 0, a, L[c], 1]),
      num: (x, y, n, size, a, c) => over.push([x, y, size / 1.32, 1, 0, 3, n, a, c || L.cSun, 0]),
    };
    if (fade > 0) this.water(pen, fade);
    const y0 = u * 0.1,
      row = [];
    if (fade > 0) for (const c of this.spires) row.push([c.y, 0, c]);
    const fin = this.sim.last;
    for (const q of this.piles) {
      if (!q.st.length) continue;
      const a = this.at(q.i);
      row.push([a[1], 1, q, a]);
    }
    for (const f of this.fl) {
      const z = this.arc(f);
      row.push([z[1] + 0.5, 2, f, z]);
    }
    row.sort((a, b) => a[0] - b[0]);
    let n = 0;
    for (const [, t, q, a] of row) {
      if (t === 0) {
        for (const c of q.list) items.push({ ...c, alpha: fade });
        continue;
      }
      if (t === 2) {
        const g = Math.sin(f01(q.t) * Math.PI);
        shade.push([a[0], a[1] + y0, u * 0.62, 0.42, 0, 2, 0, 0.42, L.cDeep, 0]);
        A.pile(items, a[0], a[1] + y0, q.st, u, {
          lift: a[2],
          gap: g * 1.1,
          lean: q.back ? 0 : -TarnRules.D[q.d][0] * 0.55 * Math.cos(q.t * Math.PI) + (q.k ? 0 : (q.q || 0) * u * 0.05 * (1 - q.t)),
          rot: q.back ? 0 : -TarnRules.D[q.d][0] * 0.1 * g,
        });
        continue;
      }
      let x = a[0] + q.dx,
        y = a[1] + q.dy,
        uu = u;
      const one = keep && q.i === fin;
      if (one) {
        x = lerp(x, mid, e);
        y = lerp(y, H * A.FOOT - y0, e);
        uu = lerp(u, A.keepSize(W, H, q.st), e);
      }
      /* a new board rises out of the lake */
      const r = this.come > 0 ? 0 : clamp(this.rise * 1.7 - n++ * (0.7 / Math.max(1, this.homes.length)), 0, 1),
        rz = keep ? 0 : -(1 - Ease.outCubic(r)) * (uu * 0.42 + A.top(q.st, uu));
      const lift = q.h + q.z * 0.8 + rz + (this.pick === q.i ? Math.sin(this.time * 2.6) * 1.1 : 0);
      shade.push([x, y + y0 + uu * 0.03, uu * 0.66, 0.42, 0, 2, 0, (0.5 - clamp(q.h / uu, 0, 0.25)) * (keep ? 1 : r), L.cDeep, 0]);
      A.pile(items, x, y + y0, q.st, uu, { lift, lean: q.q * u * 0.05, glow: q.h / (u * 0.24), gap: clamp(q.z * 0.1, 0, 2) });
      if (one) {
        const s = Quiet.matches ? 0 : this.time * 0.11;
        for (let k = 0; k < 3; k++) {
          const f = (s + k / 3) % 1;
          under.push([x, y + y0, uu * (0.5 + f * 1.05), lerp(0.42, 0.2, e), 1.4, 0, 0, 0.36 * Math.sin(f * Math.PI) * e, L.cSun, 1]);
        }
      }
      if (fade > 0 && q.st.length > 1 && r > 0.9 && !this.within(q.i)) this.count(pen, ...this.label(q.i, x, y), q.st.length, fade);
    }
    for (const b of this.beads) over.push([b.x, b.y - b.z, b.r, 1, 0, 1, 0, 0.8 * fade, L.cSun, 0]);
    this.lake.render({
      L,
      hy: lerp(this.hy, H * A.SKY, e),
      e,
      phi: lerp(A.CAM[0], A.CAM[1], e),
      sx: 0.66,
      time: this.time * (Quiet.matches ? 0.25 : 1),
      wave: this.live > 0 ? this.wave : null,
      shade,
      items,
      under,
      over,
      paint: LOOK.paint,
      parts: this.parts,
    });
    this.wave.fresh = false;
  }
  /* which of the five shores this board is played at, 1 to 5. Everything that is not on the path stays at the first */
  bank() {
    const e = LOOK.shore === 'five' && this.def.path.find((o) => o.key === this.key);
    return e ? e.shore : 1;
  }
  /* a spire is two or three pieces of the same rock */
  crag(i) {
    const a = this.at(i),
      r = seeded(i + 40),
      u = this.u,
      y = a[1] + u * 0.1,
      one = (dx, dy, w, b) => ({ x: a[0] + dx * u, y: y + dy * u, up: 0, a: w * u, b, kind: 3, seed: r(1, 50), rot: r(-0.13, 0.13), c: [0.36, 0.38, 0.42], touch: 0, alpha: 1, glow: 0 }),
      s = r() < 0.5 ? -1 : 1;
    return { y: a[1], list: [one(-s * 0.17, -0.05, 0.3, 1.5), one(s * 0.02, 0, 0.42, 2.15), one(s * 0.23, 0.05, 0.22, 1.35)] };
  }
  /* ---------- marks on the water. pen draws them on the lake or, in the flat version, on the canvas ---------- */
  water(pen, fade) {
    const S = this.spec,
      u = this.u;
    for (const i of this.rested) {
      const a = this.at(i),
        x = a[0] - u * BED.left,
        y = a[1] + u * BED.down;
      pen.bed(x, y + u * 0.02, u * (BED.r + 0.01), 0.65 * fade, 0.46, 'cDeep');
      pen.bed(x, y, u * BED.r, 0.4 * fade, 0.44, 'cAmb');
    }
    for (let i = 0; i < S.c.length; i++) {
      if ((S.rock || []).includes(i) || this.piles[i].st.length) continue;
      const a = this.at(i);
      pen.ring(a[0], a[1] + u * 0.1, u * 0.11, 0.86 * fade, 0.5, 1.9);
    }
    if (S.ring !== undefined && S.ring >= 0) {
      const a = this.at(S.ring),
        b = 0.8 + 0.2 * Math.sin(this.time * 1.4);
      for (const [r, q] of [
        [0.54, 0.95],
        [0.63, 0.5],
        [0.72, 0.24],
      ])
        pen.ring(a[0], a[1] + u * 0.1, u * r, q * b * fade, 0.5, 2.2);
    }
    for (const m of this.marks) {
      const q = 1 - m[2] / 1.3;
      pen.disc(m[0], m[1], u * 0.1 * (0.7 + 0.3 * q), q * fade * 0.9, 0.6);
    }
    const act = this.active;
    if (act >= 0) this.reach(pen, act);
  }
  /* the pile whose landings are shown, or -1 */
  get active() {
    return this.state !== 'play' ? -1 : this.hold ? this.hold.i : this.pick;
  }
  /* the held or picked pile can land here, so the place shows the sum and not its own count */
  within(j) {
    const i = this.active;
    if (i >= 0) for (let d = 0; d < 4; d++) if (this.sim.land(i, d) === j) return true;
    return false;
  }
  /* the number stands in the water under its pile. If a tall pile in front would cover it, or a skip is numbered there, it moves to
     the side, and to the other side if that one is taken. x, y: where the pile is drawn. The place is chosen for where it rests, or for
     as far as it can be pulled the way it is aimed, so the number does not jump about while the thumb moves. Pulled down, towards the
     first skip number, it stays under its pile and stops short of that number */
  label(i, x, y) {
    const u = this.u,
      w = this.spec.w,
      s = u * (i % w === w - 1 ? -0.47 : 0.47),
      h = this.hold,
      d = h && h.i === i ? h.d : -1,
      D = d < 0 ? [0, 0] : TarnRules.D[d],
      a = this.at(i),
      X = a[0] + D[0] * PULL.part * PULL.far,
      Y = a[1] + D[1] * PULL.part * PULL.far;
    let hid = false;
    for (let j = i + w, far = this.sq; j < this.piles.length && far < 4; j += w, far += this.sq) {
      const t = this.piles[j].st;
      if (t.length > 1 && TarnArt.top(t, u) * 0.92 > (far - 0.52) * u) hid = true;
    }
    if (!hid && d === 1 && this.sim.land(i, 1) >= 0) return [x, Math.min(y + u * 0.45, a[1] + u * (this.sq + 0.1 - 0.19) - this.countSize() * 0.43 - 1)];
    if (!hid && !this.taken(X, Y + u * 0.45)) return [x, y + u * 0.45];
    return [this.taken(X + s, Y + u * 0.12) ? x - s : x + s, y + u * 0.12];
  }
  /* a count here would lie on the number of a skip, or under it. Their discs may meet at the rim */
  taken(x, y) {
    const h = this.hold,
      n = h ? this.sim.c[h.i] : 0;
    if (n < 2 || h.d < 0 || this.sim.land(h.i, h.d) < 0) return false;
    const r = this.u * 0.19,
      R = this.countSize() / 2;
    for (let k = 1; k <= n; k++) {
      const a = this.stepAt(h.i, h.d, k, n);
      if (((a[0] - x) / (R + r)) ** 2 + ((a[1] - y) / (R * 0.86 + r)) ** 2 < 1) return true;
    }
    return false;
  }
  countSize() {
    return Math.max(18, this.u * 0.31);
  }
  count(pen, x, y, n, a) {
    const r = Math.max(11, this.u * 0.17);
    pen.disc(x, y, r * 1.3, 0.88 * a, 0.86, [0.07, 0.115, 0.17], true);
    pen.num(x, y + 0.5, n, this.countSize(), a, [1, 0.97, 0.91]);
  }
  /* what this pile could do: a mark for every skip, and a ring round each place it could come down */
  reach(pen, i) {
    const n = this.sim.c[i],
      h = this.hold,
      u = this.u,
      S = this.spec;
    if (i === S.root) return;
    for (let d = 0; d < 4; d++) {
      const j = this.sim.land(i, d),
        on = h && h.d === d,
        D = TarnRules.D[d],
        x0 = i % S.w,
        y0 = (i / S.w) | 0;
      for (let k = 1; k <= n; k++) {
        const X = x0 + D[0] * k,
          Y = y0 + D[1] * k;
        if (X < 0 || Y < 0 || X >= S.w || Y >= S.h) break;
        if ((S.rock || []).includes(Y * S.w + X)) break;
        const a = this.at(Y * S.w + X);
        if (k < n) {
          pen.disc(a[0], a[1] + u * 0.1, u * 0.1, j >= 0 ? (on ? 0.95 : 0.55) : 0.18, 0.6);
          if (on && j >= 0) this.step(pen, ...this.stepAt(i, d, k, n), k);
        } else if (j >= 0) {
          pen.ring(a[0], a[1] + u * 0.1, u * (on ? 0.55 : 0.5), on ? 1 : 0.68 + 0.1 * Math.sin(this.time * 2.6), 0.5, on ? 3.4 : 2.2, on ? 0.5 : 0);
          if (on && n > 1) this.step(pen, ...this.stepAt(i, d, n, n), n);
          /* how tall the two would be together, in place of the pile's own count */
          const p = this.piles[j];
          this.count(pen, ...this.label(j, a[0] + p.dx, a[1] + p.dy), n + this.sim.c[j], on ? 1 : 0.68);
        }
      }
    }
  }
  /* where the number of skip k of n stands. The last one sits on top of the pile it reaches, so it cannot be read as one place
     further. On a pile so tall that it would cover the number before it, it sits a little lower */
  stepAt(i, d, k, n) {
    const u = this.u,
      c = i + (TarnRules.D[d][0] + TarnRules.D[d][1] * this.spec.w) * k,
      a = this.at(c);
    if (k < n) return [a[0], a[1] + u * 0.1];
    const y = a[1] - TarnArt.top(this.piles[c].st, u) - u * 0.12;
    return [a[0], d === 1 ? Math.max(y, a[1] - u * (this.sq - 0.5)) : y];
  }
  /* the skips are numbered while you aim, which ties the height of the pile to how far it goes */
  step(pen, x, y, k) {
    const r = this.u * 0.19;
    pen.disc(x, y, r, 1, 1, null, true);
    pen.num(x, y + 0.5, k, r * 1.55, 1, [0.13, 0.2, 0.25]);
  }
  /* the picture's own dark, lying over the water behind the words. It has no edge: it is all dark behind the letters and fades out round them */
  shade(ctx, x, y, wide) {
    const dark = TarnArt.light(this.light, 1, this.parts).deep,
      w = (wide / 2 + 4) / SHADE.core,
      g = ctx.createRadialGradient(0, 0, 0, 0, 0, w);
    for (let i = 0; i <= 8; i++) g.addColorStop(SHADE.core + ((1 - SHADE.core) * i) / 8, rgba(dark, SHADE.dark * (1 - Ease.inOut(i / 8))));
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(1, SHADE.high / w);
    ctx.fillStyle = g;
    ctx.fillRect(-w, -w, w * 2, w * 2);
    ctx.restore();
  }
  /* ---------- if frames run late, draw a little coarser. It stops as soon as that does not help ---------- */
  pacing(dt) {
    const s = this.slow;
    if (!this.lake || s.done || dt >= 0.05 || this.time < 1.5) return;
    s.n++;
    s.t += dt;
    if (s.n < 90) return;
    const m = s.t / s.n;
    s.n = s.t = 0;
    if (s.was && m > s.was * 0.93) {
      s.done = true;
      this.res = s.from;
    } else if (m > 0.0195 && this.res > 1) {
      s.was = m;
      s.from = this.res;
      this.res = this.res > 1.6 ? 1.6 : this.res > 1.3 ? 1.3 : 1;
    } else {
      if (s.was) Store.set(this.vast ? 'wide' : 'res', this.res);
      s.done = true;
      return;
    }
    if (this.onRes) this.onRes();
  }
  /* ===================================================================== THE FLAT VERSION, for a device without WebGL2 */
  paint(ctx) {
    /* the scene is as wide as the box, and goes on for so far on each side */
    const W = this.box,
      side = this.left,
      H = this.H,
      A = TarnArt,
      u = this.u,
      T = this.time,
      { e, p: hour } = this.mood(),
      L = A.light(this.light, Math.round(hour * 24) / 24, this.parts),
      up = lerp(0.12, 1, hour),
      hy = lerp(this.hy, H * A.SKY, e),
      dpr = 2;
    if (this.state === 'keep' && this.come === 0) {
      if (!this.kept) {
        const d = this.keepData(),
          c = document.createElement('canvas');
        c.width = this.W * 2;
        c.height = H * 2;
        const g = c.getContext('2d');
        g.scale(2, 2);
        g.translate(side, 0);
        A.flat(g, W, H, d, side);
        this.kept = c;
      }
      ctx.drawImage(this.kept, 0, 0, this.W, H);
      return;
    }
    if (e > 0) {
      ctx.save();
      ctx.translate(side, 0);
      A.far(ctx, W, H, hy, L, up, side);
      A.water(ctx, W, H, hy, L, up, T, side);
      A.mist(ctx, W, H, hy, L, 0.8, T, side);
      ctx.restore();
    } else {
      if (!this.bg || this.bgL !== L) {
        const c = this.bg || document.createElement('canvas');
        c.width = this.W * 2;
        c.height = H * 2;
        const g = c.getContext('2d');
        g.scale(2, 2);
        g.translate(side, 0);
        A.far(g, W, H, hy, L, up, side);
        A.water(g, W, H, hy, L, up, 0, side);
        A.mist(g, W, H, hy, L, 0.8, 1, side);
        const k = g.createLinearGradient(0, 0, 0, W * 0.24);
        k.addColorStop(0, rgba(L.sky0, 0.8));
        k.addColorStop(1, rgba(L.sky0, 0));
        g.fillStyle = k;
        g.fillRect(-side, 0, this.W, W * 0.24);
        this.bg = c;
        this.bgL = L;
      }
      ctx.drawImage(this.bg, 0, 0, this.W, H);
    }
    if (this.live > 0 && e < 0.9) this.flatWave(ctx, hy, L, 1 - e);
    if (e < 1) this.glints(ctx, hy, L, 0.25 + 0.75 * e);
    const S = this.spec,
      fade = 1 - clamp(e * 3, 0, 1),
      late = [],
      pen = {
        ring: (x, y, r, a, q, w) => A.rings(ctx, x, y, r, a, L, q, w),
        disc: (x, y, r, a, q, c, hi) => {
          const f = () => {
            ctx.globalAlpha = a;
            ctx.fillStyle = c ? `rgb(${c.map((v) => Math.round(v * 255))})` : L.sun;
            ctx.beginPath();
            ctx.ellipse(x, y, r, r * q, 0, 0, TAU);
            ctx.fill();
            ctx.globalAlpha = 1;
          };
          if (hi) late.push(f);
          else f();
        },
        /* this water is plainer and as bright as the stone would be, so the stone is a little stronger here */
        bed: (x, y, r, a, q, c) => pen.disc(x, y, r, c === 'cAmb' ? a * 1.4 : a, q, L[c]),
        num: (x, y, n, size, a, c) =>
          late.push(() => {
            ctx.globalAlpha = a;
            ctx.font = font(size, 400);
            ctx.textAlign = 'center';
            ctx.textBaseline = 'middle';
            ctx.fillStyle = c ? `rgb(${c.map((v) => Math.round(v * 255))})` : L.sun;
            ctx.fillText(n, x, y + 0.5);
            ctx.globalAlpha = 1;
          }),
      };
    if (fade > 0) this.water(pen, fade);
    const fin = this.sim.last,
      one = this.state === 'release',
      row = [];
    if (fade > 0) for (const i of S.rock || []) row.push([this.at(i)[1], () => this.pillar(ctx, ...this.at(i), L, fade, i)]);
    for (const p of this.piles) {
      if (!p.st.length) continue;
      const a = this.at(p.i),
        big = one && p.i === fin;
      let x = a[0] + p.dx,
        y = a[1] + p.dy,
        uu = u;
      if (big) {
        x = lerp(a[0], side + W * 0.46, e);
        y = lerp(a[1], H * A.FOOT, e);
        uu = lerp(u, this.keepShape(p.st), e);
      }
      A.stack(ctx, x, y, p.st, uu, L, { mirror: lerp(0.36, 0.5, e), time: T, dpr, sz: big ? this.big : 0 });
      row.push([
        a[1],
        () => {
          if (big) for (let k = 0; k < 4; k++) A.rings(ctx, x, y + uu * 0.13, uu * (0.56 + k * 0.3), (0.5 - k * 0.12) * e, L, 0.36, 1 + W / 500);
          A.stack(ctx, x, y - p.h * 0.6 - p.z * 0.5, p.st, uu, L, { lean: p.q * u * 0.05, gap: clamp(p.z * 0.1, 0, 2), dpr, sz: big ? this.big : 0 });
        },
      ]);
      if (fade > 0 && p.st.length > 1 && !this.within(p.i)) this.count(pen, ...this.label(p.i, x, y), p.st.length, fade);
    }
    for (const f of this.fl) {
      const z = this.arc(f);
      row.push([
        z[1] + 0.5,
        () => {
          ctx.fillStyle = 'rgba(12,24,38,0.24)';
          ctx.beginPath();
          ctx.ellipse(z[0], z[1] + u * 0.13, u * 0.33, u * 0.13, 0, 0, TAU);
          ctx.fill();
          A.stack(ctx, z[0], z[1] - z[2] * 0.9, f.st, u, L, { air: true, lean: f.back ? 0 : -TarnRules.D[f.d][0] * 0.7 * Math.cos(f.t * Math.PI), gap: Math.sin(f01(f.t) * Math.PI) * 0.9, dpr });
        },
      ]);
    }
    row.sort((a, b) => a[0] - b[0]);
    for (const r of row) r[1]();
    for (const f of late) f();
    if (e > 0) {
      ctx.save();
      ctx.translate(side, 0);
      A.dusk(ctx, W, H, 0.34 * e, side);
      ctx.restore();
    }
  }
  flatWave(ctx, hy, L, a) {
    const w = this.gw,
      h = this.gh;
    if (!this.wc) {
      this.wc = document.createElement('canvas');
      this.wc.width = w;
      this.wc.height = h;
      this.wx = this.wc.getContext('2d');
      this.im = this.wx.createImageData(w, h);
    }
    const D = this.im.data,
      V = this.wave.data,
      l = hexRgb(L.sun);
    for (let i = 0; i < w * h; i++) {
      const x = i % w,
        s = (V[i * 2 + 1] + V[i * 2] * 0.5) * (this.left ? f01(Math.min(x, w - 1 - x) / (w * Math.min(0.24, (this.left / this.box) * 2))) : 1),
        p = i * 4,
        up = s > 0;
      D[p] = up ? l[0] : 22;
      D[p + 1] = up ? l[1] : 38;
      D[p + 2] = up ? l[2] : 58;
      D[p + 3] = Math.min(up ? 105 : 80, Math.abs(s) * 190) * a;
    }
    this.wx.putImageData(this.im, 0, 0);
    ctx.imageSmoothingEnabled = true;
    ctx.imageSmoothingQuality = 'high';
    ctx.drawImage(this.wc, this.left, hy, this.box, h * this.gy);
  }
  keepShape(st) {
    let tall = 0;
    for (const s of st) tall += 0.31 * s.s;
    return Math.min(this.box * 0.56, (this.H * 0.56) / Math.max(1.6, tall));
  }
  glints(ctx, hy, L, a) {
    const W = this.box,
      H = this.H,
      r = seeded(11);
    ctx.fillStyle = L.sun;
    for (let i = 0; i < 26; i++) {
      const q = r() ** 1.6,
        x = this.left + W * 0.62 + (r() - 0.5) * 2 * W * (0.05 + 0.12 * q),
        y = hy + 3 + q * H * 0.4;
      ctx.globalAlpha = a * (1 - q) * Math.max(0, Math.sin(this.time * r(0.7, 1.5) + i * 2.1)) * 0.8;
      ctx.beginPath();
      ctx.ellipse(x, y, W * r(0.01, 0.045), 0.7 + q * 1.4, 0, 0, TAU);
      ctx.fill();
    }
    ctx.globalAlpha = 1;
  }
  pillar(ctx, x, y, L, a, i) {
    const u = this.u,
      r = seeded(i + 40),
      h = u * r(0.72, 0.9),
      w = u * 0.36;
    ctx.save();
    ctx.globalAlpha = a * 0.3;
    ctx.translate(x, y + u * 0.13);
    ctx.scale(1, -0.8);
    this.spire(ctx, w, h, L, r(0, 9));
    ctx.restore();
    ctx.save();
    ctx.globalAlpha = a;
    ctx.translate(x, y + u * 0.13);
    this.spire(ctx, w, h, L, i);
    ctx.restore();
  }
  spire(ctx, w, h, L, s) {
    const g = ctx.createLinearGradient(0, -h, 0, 0);
    g.addColorStop(0, TarnArt.mix(L.hill[2], L.rim, 0.42));
    g.addColorStop(0.3, L.hill[2]);
    g.addColorStop(1, TarnArt.mix(L.hill[2], '#10202e', 0.62));
    ctx.fillStyle = g;
    ctx.beginPath();
    ctx.moveTo(-w, 2);
    ctx.lineTo(-w * 0.78, -h * 0.42);
    ctx.lineTo(-w * 0.4, -h * 0.74);
    ctx.lineTo(w * 0.04, -h);
    ctx.lineTo(w * 0.36, -h * 0.8);
    ctx.lineTo(w * 0.66, -h * 0.4);
    ctx.lineTo(w, 2);
    ctx.quadraticCurveTo(0, w * 0.42, -w, 2);
    ctx.fill();
    ctx.strokeStyle = rgba(L.rim, 0.75);
    ctx.lineWidth = 1.3;
    ctx.lineJoin = 'round';
    ctx.beginPath();
    ctx.moveTo(-w * 0.4, -h * 0.74);
    ctx.lineTo(w * 0.04, -h);
    ctx.lineTo(w * 0.36, -h * 0.8);
    ctx.lineTo(w * 0.66, -h * 0.4);
    ctx.stroke();
    ctx.fillStyle = 'rgba(12,22,34,0.3)';
    ctx.beginPath();
    ctx.moveTo(-w, 2);
    ctx.lineTo(-w * 0.78, -h * 0.42);
    ctx.lineTo(-w * 0.4, -h * 0.74);
    ctx.lineTo(-w * 0.12, -h * 0.4);
    ctx.lineTo(-w * 0.3, 4);
    ctx.fill();
  }
}
const f01 = (t) => clamp(t, 0, 1);
/* struck pebble: partials of a free bar, as in a lithophone. Dropped into water: one soft partial */
const STONE = [
    [1, 1, 1],
    [2.76, 0.34, 0.32],
    [5.4, 0.13, 0.14],
  ],
  DROP = [
    [1, 1, 1],
    [2, 0.18, 0.4],
  ];
