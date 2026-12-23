'use strict';
/* ===================================================================== VIEW */
class Tarn extends Show {
  constructor(def, o) {
    super(def, o);
    this.releaseT = Quiet.matches ? 2.2 : 4.2;
    this.pace = 0.42;
    this.fl = [];
    this.gw = 72;
  }
  layout() {
    const W = this.W,
      H = this.H,
      s = this.spec;
    this.hy = H * 0.135;
    this.u = Math.min(W / (s.w + 0.62), (H * 0.6) / (s.h * 0.8 + 0.4), 104);
    this.hy = H * 0.135;
    const room = H - this.hy - 150;
    this.u = Math.min(this.u, room / (0.8 * Math.max(1, s.h - 1) + 0.6));
    this.sq = clamp(room / (Math.max(1, s.h - 0.4) * this.u), 0.78, 1.08);
    this.ox = W / 2 - ((s.w - 1) * this.u) / 2;
    this.oy = this.hy + (H - this.hy - 78) / 2 - ((s.h - 1) * this.u * this.sq) / 2 + Math.min(this.u * 0.2, 14);
    this.gx = W / this.gw;
    this.gy = this.gx * 0.62;
    this.gh = Math.ceil((H - this.hy) / this.gy) + 1;
    const n = this.gw * this.gh;
    this.ht = new Float32Array(n);
    this.vl = new Float32Array(n);
    this.wc = document.createElement('canvas');
    this.wc.width = this.gw;
    this.wc.height = this.gh;
    this.wx = this.wc.getContext('2d');
    this.im = this.wx.createImageData(this.gw, this.gh);
    this.live = 1;
    this.bg = null;
  }
  at(i) {
    return [this.ox + (i % this.spec.w) * this.u, this.oy + ((i / this.spec.w) | 0) * this.u * this.sq];
  }
  setup() {
    this.over = false;
    this.fl = [];
    this.marks = [];
    this.hold = null;
    this.pick = -1;
    this.tilt = 0;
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
  /* rebuild the piles from the move list, so undo and resume always agree with the rules */
  sync(now) {
    const P = this.home.map((a) => a.slice()),
      s = new TarnRules.Sim(this.spec);
    for (const m of this.hist) {
      const j = s.apply(m);
      P[j] = P[j].concat(P[m[0]]);
      P[m[0]] = [];
    }
    const old = this.piles;
    this.piles = P.map((st, i) => ({ st, z: 0, vz: 0, q: 0, vq: 0, dx: 0, dy: 0 }));
    this.fl = [];
    this.hold = null;
    this.pick = -1;
    if (!now && old)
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
  drop(x, y, a) {
    const cx = Math.round(x / this.gx),
      cy = Math.round((y + this.u * 0.13 - this.hy) / this.gy);
    for (let j = -3; j <= 3; j++)
      for (let i = -3; i <= 3; i++) {
        const X = cx + i,
          Y = cy + j;
        if (X > 0 && Y > 0 && X < this.gw - 1 && Y < this.gh - 1) this.vl[Y * this.gw + X] -= a * 13 * Math.exp(-(i * i + j * j) / 3);
      }
    this.live = 2.6;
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
  finish() {
    for (const f of this.fl.splice(0)) this.put(f, true);
  }
  press(x, y) {
    if (this.fl.length) this.finish();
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
    this.hold = { i, x, y, dx: 0, dy: 0, d: -1, t: 0 };
    const p = this.piles[i];
    p.vz = i === this.spec.root ? 0 : 70;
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
    if (L > 14) d = Math.abs(h.dx) > Math.abs(h.dy) ? (h.dx > 0 ? 0 : 2) : h.dy > 0 ? 1 : 3;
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
      this.piles[h.i].hx = 0;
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
  send(m, how, dx, dy) {
    const [i, d] = m,
      p = this.piles[i],
      n = this.sim.c[i],
      a = this.at(i);
    this.piles[i] = { st: [], z: 0, vz: 0, q: 0, vq: 0, dx: 0, dy: 0 };
    this.fl.push({
      st: p.st,
      i,
      d,
      n,
      k: 0,
      t: 0,
      sx: clamp(dx * 0.3, -16, 16),
      sy: clamp(dy * 0.3, -12, 12) - 9,
      to: this.sim.land(i, d),
    });
    this.drop(a[0], a[1], 0.9);
    this.commit(m, how);
  }
  put(f, quick) {
    const p = this.piles[f.to],
      a = this.at(f.to),
      n = p.st.length + f.st.length;
    p.st = p.st.concat(f.st);
    p.vz = -130;
    p.z = 5;
    p.vq += TarnRules.D[f.d][0] * (2.6 + n * 0.1) || 0.9;
    this.drop(a[0], a[1], 1.4 + n * 0.12);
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
  tick(dt) {
    const HOP = Prefs.long ? 0.3 : 0.185;
    for (let q = this.fl.length - 1; q >= 0; q--) {
      const f = this.fl[q];
      f.t += dt / HOP;
      while (f.t >= 1) {
        f.t -= 1;
        f.k++;
        if (f.k >= f.n) {
          this.fl.splice(q, 1);
          this.put(f);
          break;
        }
        const c = f.i + (TarnRules.D[f.d][0] + TarnRules.D[f.d][1] * this.spec.w) * f.k,
          a = this.at(c),
          hit = this.piles[c].st.length;
        this.marks.push([a[0], a[1] + this.u * 0.12, 0]);
        if (hit) this.piles[c].vz = -50;
        this.drop(a[0], a[1], hit ? 0.4 : 1);
        Sfx.bell(Sfx.note(12 - f.n + f.k + 1, 220), 0.1, 0.55, hit ? STONE : DROP);
      }
    }
    const K = Prefs.long ? 150 : 330,
      C = Prefs.long ? 11 : 21;
    for (const p of this.piles) {
      if (!p.st.length) continue;
      p.vz += (-p.z * K - p.vz * C) * dt;
      p.z += p.vz * dt;
      const n = p.st.length;
      p.vq += (-p.q * (210 / (1 + n * 0.06)) - p.vq * (Prefs.long ? 5 : 10)) * dt;
      p.q += p.vq * dt;
      const e = Math.exp(-dt * 13);
      p.dx *= e;
      p.dy *= e;
    }
    if (this.hold) {
      this.hold.t += dt;
      const p = this.piles[this.hold.i],
        h = this.hold,
        r = this.spec.root === h.i ? 0.06 : 0.32,
        l = Math.hypot(h.dx, h.dy) || 1,
        k = (Math.min(l, 70) / l) * r;
      p.dx = lerp(p.dx, h.dx * k, Math.min(1, dt * 26));
      p.dy = lerp(p.dy, h.dy * k, Math.min(1, dt * 26));
    }
    for (const m of this.marks) m[2] += dt;
    this.marks = this.marks.filter((m) => m[2] < 1.3);
    if (this.live > 0) {
      this.live -= dt;
      this.acc = Math.min(3, (this.acc || 0) + dt * 60);
      while (this.acc >= 1) {
        this.acc--;
        this.wave();
      }
    }
    if (this.state === 'hush' || (this.state === 'release' && !this.tilt)) {
      const st = (this.piles.find((p) => p.st.length === this.sim.n) || { st: [] }).st;
      if (st.length) {
        this.big = this.keepShape(st);
        const q = st[(this.warm = (this.warm || 0) + 1) % st.length];
        TarnArt.stone(q.id, this.big * 0.9 * q.s, TarnArt.LIGHTS[this.light], q.kind, 2);
      }
    }
    if (this.state === 'release') this.rel();
  }
  wave() {
    const w = this.gw,
      h = this.gh,
      H = this.ht,
      V = this.vl;
    for (let y = 1; y < h - 1; y++)
      for (let x = 1, i = y * w + 1; x < w - 1; x++, i++)
        V[i] = (V[i] + (H[i - 1] + H[i + 1] + H[i - w] + H[i + w] - 4 * H[i]) * 0.2) * 0.965;
    for (let i = 0; i < H.length; i++) H[i] = (H[i] + V[i]) * 0.985;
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
      this.drop(this.from[0], this.from[1], 2.2);
    }
    this.tilt = Quiet.matches ? Ease.inOut(clamp(this.stateT / 1.5, 0, 1)) : Ease.inOut(clamp(this.stateT / 2.7, 0, 1));
  }
  keepData() {
    const st = this.piles.find((p) => p.st.length === this.sim.n) || { st: [] };
    let L = st.st;
    if (this.fl.length) {
      const f = this.fl[0];
      L = this.piles[f.to].st.concat(f.st);
    }
    return { light: this.light, stones: L.map((s) => ({ id: s.id, kind: s.kind, s: +s.s.toFixed(3), dx: +s.dx.toFixed(3) })) };
  }
  line() {
    const d = this.done[this.key],
      n = d ? d.ways.length : 1,
      t = this.spec.ends;
    if (!t) return n > 1 ? `It has rested in ${n} places` : 'Come back and rest it somewhere else';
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
  paint(ctx) {
    const W = this.W,
      H = this.H,
      A = TarnArt,
      L = A.LIGHTS[this.light],
      u = this.u,
      T = this.time,
      dpr = 2;
    if (this.state === 'keep' || (this.state === 'release' && this.tilt >= 1)) {
      if (!this.kept) {
        const d = this.done[this.key] && !this.auto ? this.done[this.key].keep : this.keepData();
        d.light = this.light;
        const c = document.createElement('canvas');
        c.width = W * 2;
        c.height = H * 2;
        const g = c.getContext('2d');
        g.scale(2, 2);
        A.keep(g, W, H, d);
        this.kept = c;
      }
      ctx.drawImage(this.kept, 0, 0, W, H);
      this.glints(ctx, H * 0.4, L, 1);
      return;
    }
    const e = this.tilt || 0,
      hy = lerp(this.hy, H * 0.4, e),
      up = lerp(0.12, 1, e);
    if (e > 0) {
      A.far(ctx, W, H, hy, L, up);
      A.water(ctx, W, H, hy, L, up, T);
      A.mist(ctx, W, H, hy, L, 0.8, T);
    } else {
      if (!this.bg || this.bgL !== this.light) {
        const c = document.createElement('canvas');
        c.width = W * 2;
        c.height = H * 2;
        const g = c.getContext('2d');
        g.scale(2, 2);
        A.far(g, W, H, hy, L, up);
        A.water(g, W, H, hy, L, up, 0);
        A.mist(g, W, H, hy, L, 0.8, 1);
        this.bg = c;
        this.bgL = this.light;
      }
      ctx.drawImage(this.bg, 0, 0, W, H);
    }
    if (this.live > 0 && e < 0.9) {
      const D = this.im.data,
        h = this.ht,
        w = this.gw,
        l = hexRgb(L.sun),
        k = Math.min(1, this.live) * (1 - e);
      for (let y = 0, i = 0; y < this.gh; y++)
        for (let x = 0; x < w; x++, i++) {
          const s = ((h[i - w] || 0) - (h[i + w] || 0)) * 0.8 + ((h[i - 1] || 0) - (h[i + 1] || 0)) * 0.45,
            p = i * 4;
          if (s > 0) {
            D[p] = l[0];
            D[p + 1] = l[1];
            D[p + 2] = l[2];
            D[p + 3] = Math.min(105, s * 50) * k;
          } else {
            D[p] = 22;
            D[p + 1] = 38;
            D[p + 2] = 58;
            D[p + 3] = Math.min(80, -s * 36) * k;
          }
        }
      this.wx.putImageData(this.im, 0, 0);
      ctx.imageSmoothingEnabled = true;
      ctx.imageSmoothingQuality = 'high';
      ctx.drawImage(this.wc, 0, hy, W, this.gh * this.gy);
    }
    const S = this.spec,
      fade = 1 - clamp(e * 3, 0, 1);
    /* places: a faint ring on the water where a stone could stand */
    if (fade > 0) {
      for (let i = 0; i < S.c.length; i++) {
        const a = this.at(i);
        if ((S.rock || []).includes(i)) continue;
        if (!this.piles[i].st.length) A.rings(ctx, a[0], a[1] + u * 0.1, u * 0.085, 0.55 * fade, L, 0.5, 1.4);
      }
      if (S.ring !== undefined && S.ring >= 0) {
        const a = this.at(S.ring),
          b = 0.7 + 0.3 * Math.sin(T * 1.4);
        for (const [r, q] of [
          [0.54, 0.9],
          [0.63, 0.45],
          [0.72, 0.2],
        ])
          A.rings(ctx, a[0], a[1] + u * 0.12, u * r, q * b * fade, L, 0.52, 2.2);
      }
    }
    for (const m of this.marks) {
      const q = 1 - m[2] / 1.3;
      ctx.globalAlpha = q * fade;
      ctx.fillStyle = L.sun;
      ctx.beginPath();
      ctx.ellipse(m[0], m[1], u * 0.11 * (0.7 + 0.3 * q), u * 0.065, 0, 0, TAU);
      ctx.fill();
      ctx.globalAlpha = 1;
      A.rings(ctx, m[0], m[1], u * (0.14 + 0.2 * (1 - q)), q * 0.9 * fade, L, 0.55, 2);
    }
    const act = this.hold ? this.hold.i : this.pick;
    if (act >= 0 && this.state === 'play') this.reach(ctx, act, L);
    const rocks = new Set(S.rock || []),
      order = [...this.piles.keys()].filter((i) => this.piles[i].st.length);
    const fin = this.sim.last,
      one = e > 0;
    for (const i of order) {
      const p = this.piles[i],
        a = this.at(i);
      let x = a[0] + p.dx,
        y = a[1] + p.dy,
        uu = u;
      if (one && i === fin) {
        const d = this.keepShape(p.st);
        x = lerp(a[0], W * 0.46, e);
        y = lerp(a[1], H * 0.735, e);
        uu = lerp(u, d, e);
      }
      p.X = x;
      p.Y = y;
      p.U = uu;
      A.stack(ctx, x, y, p.st, uu, L, { mirror: lerp(0.36, 0.5, e), time: T, dpr, sz: one && i === fin ? this.big : 0 });
    }
    let fi = 0;
    for (let i = 0; i < S.c.length; i++) {
      if (rocks.has(i) && fade > 0) {
        this.pillar(ctx, ...this.at(i), L, fade, i);
        continue;
      }
      const p = this.piles[i];
      if (!p.st.length) continue;
      while (fi < 1 && this.fl.length && this.fl[0].d === 3 && this.at(i)[1] > this.flyY(this.fl[0])) {
        this.fly(ctx, this.fl[0], L, dpr);
        fi++;
      }
      const held =
        this.hold && this.hold.i === i && i !== S.root
          ? Math.min(1, this.hold.t * 9) * 7
          : this.pick === i && i !== S.root
            ? 6 + Math.sin(T * 3) * 1.2
            : 0;
      if (one && i === fin)
        for (let k = 0; k < 4; k++) A.rings(ctx, p.X, p.Y + p.U * 0.13, p.U * (0.56 + k * 0.3), (0.5 - k * 0.12) * e, L, 0.36, 1 + W / 500);
      A.stack(ctx, p.X, p.Y - held, p.st, p.U, L, {
        lean: p.q * u * 0.05,
        gap: clamp(p.z * 0.1, -0.8, 2),
        dpr,
        sz: one && i === fin ? this.big : 0,
      });
      if (fade > 0 && p.st.length > 1) this.count(ctx, p.X, p.Y + u * 0.44, p.st.length, L, fade);
    }
    for (; fi < this.fl.length; fi++) this.fly(ctx, this.fl[fi], L, dpr);
    if (e < 1) this.glints(ctx, hy, L, 0.25 + 0.75 * e);
    if (e > 0) {
      const g = ctx.createRadialGradient(W * 0.5, H * 0.45, W * 0.3, W * 0.5, H * 0.5, H * 0.75);
      g.addColorStop(0, 'rgba(10,18,30,0)');
      g.addColorStop(1, `rgba(10,18,30,${0.34 * e})`);
      ctx.fillStyle = g;
      ctx.fillRect(0, 0, W, H);
    }
  }
  keepShape(st) {
    let tall = 0;
    for (const s of st) tall += 0.31 * s.s;
    return Math.min(this.W * 0.56, (this.H * 0.56) / Math.max(1.6, tall));
  }
  glints(ctx, hy, L, a) {
    const W = this.W,
      H = this.H,
      r = seeded(11);
    ctx.fillStyle = L.sun;
    for (let i = 0; i < 26; i++) {
      const q = r() ** 1.6,
        x = W * 0.62 + (r() - 0.5) * 2 * W * (0.05 + 0.12 * q),
        y = hy + 3 + q * H * 0.4;
      ctx.globalAlpha = a * (1 - q) * Math.max(0, Math.sin(this.time * r(0.7, 1.5) + i * 2.1)) * 0.8;
      ctx.beginPath();
      ctx.ellipse(x, y, W * r(0.01, 0.045), 0.7 + q * 1.4, 0, 0, TAU);
      ctx.fill();
    }
    ctx.globalAlpha = 1;
  }
  count(ctx, x, y, n, L, a) {
    const r = Math.max(11, this.u * 0.17);
    ctx.globalAlpha = 0.5 * a;
    ctx.fillStyle = '#1d3040';
    ctx.beginPath();
    ctx.ellipse(x, y, r * 1.25, r * 0.92, 0, 0, TAU);
    ctx.fill();
    ctx.globalAlpha = a;
    ctx.font = font(Math.max(17, this.u * 0.28), 400);
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = L.sun;
    ctx.fillText(n, x, y + 1);
    ctx.globalAlpha = 1;
  }
  /* what this pile could do: a mark for every skip, and a ring round each place it could come down */
  reach(ctx, i, L) {
    const n = this.sim.c[i],
      h = this.hold,
      u = this.u;
    if (i === this.spec.root) return;
    for (let d = 0; d < 4; d++) {
      const j = this.sim.land(i, d),
        on = h && h.d === d,
        D = TarnRules.D[d],
        x0 = i % this.spec.w,
        y0 = (i / this.spec.w) | 0;
      for (let k = 1; k <= n; k++) {
        const X = x0 + D[0] * k,
          Y = y0 + D[1] * k;
        if (X < 0 || Y < 0 || X >= this.spec.w || Y >= this.spec.h) break;
        if ((this.spec.rock || []).includes(Y * this.spec.w + X)) break;
        const a = this.at(Y * this.spec.w + X);
        if (k < n) {
          ctx.globalAlpha = j >= 0 ? (on ? 0.95 : 0.5) : 0.16;
          ctx.fillStyle = L.sun;
          ctx.beginPath();
          ctx.ellipse(a[0], a[1] + u * 0.12, u * 0.1, u * 0.06, 0, 0, TAU);
          ctx.fill();
          if (on && j >= 0) this.step(ctx, a[0], a[1] + u * 0.12, k, L);
        } else if (j >= 0) {
          const b = on ? 1 : 0.62 + 0.12 * Math.sin(this.time * 4);
          TarnArt.rings(ctx, a[0], a[1] + u * 0.12, u * (on ? 0.54 : 0.5), b, L, 0.52, on ? 3.4 : 2.2);
          if (on && n > 1) this.step(ctx, a[0] + u * 0.46, a[1] + u * 0.36, n, L);
        }
      }
    }
    ctx.globalAlpha = 1;
  }
  /* the skips are numbered while you aim, which ties the height of the pile to how far it goes */
  step(ctx, x, y, k, L) {
    const r = this.u * 0.19;
    ctx.globalAlpha = 1;
    ctx.fillStyle = L.sun;
    ctx.beginPath();
    ctx.arc(x, y, r, 0, TAU);
    ctx.fill();
    ctx.fillStyle = '#22323f';
    ctx.font = font(r * 1.55, 400);
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(k, x, y + 1);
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
  flyY(f) {
    const a = this.at(f.i),
      D = TarnRules.D[f.d];
    return a[1] + D[1] * this.u * this.sq * (f.k + f.t);
  }
  fly(ctx, f, L, dpr) {
    const a = this.at(f.i),
      D = TarnRules.D[f.d],
      q = f.k + f.t,
      o = f.k ? 0 : 1 - f.t,
      x = a[0] + D[0] * this.u * q + f.sx * o,
      y = a[1] + D[1] * this.u * this.sq * q,
      z = Math.sin(f.t * Math.PI) * this.u * (0.44 + 0.02 * f.n) - f.sy * o;
    ctx.fillStyle = 'rgba(12,24,38,0.24)';
    ctx.beginPath();
    ctx.ellipse(x, y + this.u * 0.13, this.u * 0.33, this.u * 0.13, 0, 0, TAU);
    ctx.fill();
    TarnArt.stack(ctx, x, y - z, f.st, this.u, L, {
      air: true,
      lean: -D[0] * 0.7 * Math.cos(f.t * Math.PI),
      gap: Math.sin(f.t * Math.PI) * 0.9,
      dpr,
    });
  }
}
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
