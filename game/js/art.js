'use strict';
/* ===================================================================== PICTURE (no rules) */
const TarnArt = (() => {
  const LIGHTS = {
    dawn: {
      sky0: '#8fa3b8',
      sky1: '#d9c9c3',
      sky2: '#f7dcb9',
      sun: '#fff3dc',
      hill: ['#a3abbc', '#7f8ca2', '#5b6b83'],
      near: '#e9cfb6',
      mid: '#93a4b4',
      deep: '#2f4658',
      mist: '#f0dfd0',
      rim: '#ffe9c9',
      ink: '#22323f',
      ui: '#fdf5ea',
    },
    moon: {
      sky0: '#0f1a30',
      sky1: '#283a5a',
      sky2: '#6d7fa0',
      sun: '#f4f6ff',
      hill: ['#33466a', '#22324f', '#142036'],
      near: '#7f93b5',
      mid: '#2c4164',
      deep: '#0b1426',
      mist: '#8fa3c6',
      rim: '#dfe9ff',
      ink: '#e6edfb',
    },
  };
  const TONES = ['#4a4f57', '#8b8379', '#5d6a70', '#a5998a', '#3b4048', '#74685f', '#9aa0a0', '#a8674c'];
  const mix = (a, b, t) => {
    const p = hexRgb(a),
      q = hexRgb(b);
    return (
      '#' +
      p
        .map((v, i) =>
          Math.round(lerp(v, q[i], t))
            .toString(16)
            .padStart(2, '0'),
        )
        .join('')
    );
  };
  const cache = new Map();
  /* one river pebble, painted once and kept. kind: 0 plain, 1 white quartz (stays on top), 2 mossy (never moves) */
  function stone(seed, w, L, kind = 0, dpr = 2) {
    const key = [seed, Math.round(w), L.rim, kind, dpr].join();
    if (cache.has(key)) return cache.get(key);
    const r = seeded(seed * 31 + 7),
      W = Math.ceil(w * 1.3),
      c = document.createElement('canvas');
    c.width = W * dpr;
    c.height = Math.ceil(W * 0.86) * dpr;
    const g = c.getContext('2d');
    g.scale(dpr, dpr);
    g.translate(W / 2, W * 0.43);
    const base = kind === 1 ? '#e6ded2' : kind === 2 ? '#5a6150' : TONES[seed % TONES.length],
      rx = (w / 2) * r(0.93, 1.04) * (kind === 1 ? 0.74 : 1),
      ry = w * r(0.27, 0.315) * (kind === 1 ? 1.12 : 1),
      n1 = r(TAU),
      n2 = r(TAU),
      pt = [],
      n = 44;
    for (let i = 0; i < n; i++) {
      const a = (i / n) * TAU,
        C = Math.cos(a),
        S = Math.sin(a),
        q = 1 + 0.035 * Math.sin(a * 2 + n1) + 0.022 * Math.sin(a * 3 + n2);
      pt.push([Math.sign(C) * Math.pow(Math.abs(C), 0.86) * rx * q, Math.sign(S) * Math.pow(Math.abs(S), 0.9) * ry * q]);
    }
    const path = () => {
      g.beginPath();
      for (let i = 0; i <= n; i++) {
        const a = pt[i % n],
          b = pt[(i + 1) % n];
        if (!i) g.moveTo((a[0] + b[0]) / 2, (a[1] + b[1]) / 2);
        else g.quadraticCurveTo(a[0], a[1], (a[0] + b[0]) / 2, (a[1] + b[1]) / 2);
      }
    };
    path();
    g.fillStyle = base;
    g.fill();
    g.save();
    g.clip();
    let k = g.createLinearGradient(0, -ry, 0, ry);
    k.addColorStop(0, rgba(L.rim, 0.5));
    k.addColorStop(0.34, rgba(L.rim, 0.14));
    k.addColorStop(0.6, 'rgba(10,16,26,0.12)');
    k.addColorStop(1, 'rgba(8,14,24,0.72)');
    g.fillStyle = k;
    g.fillRect(-rx * 1.2, -ry * 1.2, rx * 2.4, ry * 2.4);
    /* the flat top, seen a little from above */
    g.save();
    g.translate(-rx * 0.06, -ry * 0.34);
    g.scale(1, 0.46);
    k = g.createRadialGradient(-rx * 0.2, -ry * 0.5, 1, 0, 0, rx * 0.92);
    k.addColorStop(0, rgba(L.rim, 0.5));
    k.addColorStop(0.7, rgba(L.rim, 0.16));
    k.addColorStop(1, rgba(L.rim, 0));
    g.fillStyle = k;
    g.beginPath();
    g.arc(0, 0, rx * 0.95, 0, TAU);
    g.fill();
    g.restore();
    for (let i = 0; i < 170; i++) {
      const a = r(TAU),
        q = Math.sqrt(r());
      g.fillStyle = r() < 0.5 ? 'rgba(255,250,240,0.09)' : 'rgba(12,16,24,0.1)';
      g.beginPath();
      g.arc(Math.cos(a) * rx * q, Math.sin(a) * ry * q, r(0.3, w * 0.014), 0, TAU);
      g.fill();
    }
    if (kind === 0 && r() < 0.42)
      for (let v = 0; v < r.int(1, 3); v++) {
        const y = r(-0.5, 0.4) * ry;
        g.strokeStyle = `rgba(245,238,226,${r(0.25, 0.5)})`;
        g.lineWidth = r(0.7, w * 0.03);
        g.beginPath();
        g.moveTo(-rx * 1.1, y + r(-4, 4));
        g.bezierCurveTo(-rx * 0.4, y - r(2, 9), rx * 0.3, y + r(1, 8), rx * 1.1, y + r(-6, 4));
        g.stroke();
      }
    /* quartz: small, tall and cut, so it reads without its colour */
    if (kind === 1) {
      g.lineWidth = Math.max(0.8, w * 0.016);
      for (const [a, b, c, d, e, f, al] of [
        [-1.1, 0.1, -0.35, -0.35, 0.05, -1.2, 0.8],
        [-0.35, -0.35, 0.3, -0.15, 1.1, -0.45, 0.8],
        [0.3, -0.15, 0.2, 0.5, 0.4, 1.2, 0.5],
        [-0.35, -0.35, -0.5, 0.4, -0.3, 1.2, 0.5],
      ]) {
        g.strokeStyle = `rgba(120,128,142,${al * 0.6})`;
        g.beginPath();
        g.moveTo(a * rx, b * ry);
        g.lineTo(c * rx, d * ry);
        g.lineTo(e * rx, f * ry);
        g.stroke();
      }
      g.fillStyle = 'rgba(96,108,128,0.2)';
      g.beginPath();
      g.moveTo(0.3 * rx, -0.15 * ry);
      g.lineTo(1.2 * rx, -0.45 * ry);
      g.lineTo(1.2 * rx, 1.2 * ry);
      g.lineTo(0.4 * rx, 1.2 * ry);
      g.fill();
      g.fillStyle = 'rgba(255,255,255,0.5)';
      g.beginPath();
      g.moveTo(-0.35 * rx, -0.35 * ry);
      g.lineTo(0.05 * rx, -1.2 * ry);
      g.lineTo(1.1 * rx, -0.45 * ry);
      g.lineTo(0.3 * rx, -0.15 * ry);
      g.fill();
    }
    if (kind === 2)
      for (let i = 0; i < 260; i++) {
        const a = r(TAU),
          q = Math.sqrt(r()),
          x = Math.cos(a) * rx * q,
          y = -ry * 0.3 + Math.sin(a) * ry * 0.62 * q;
        g.fillStyle = r.pick(['#6f8a4a', '#8aa35a', '#4f6a3a', '#a9bb6c']);
        g.globalAlpha = 0.75;
        g.beginPath();
        g.arc(x, y, r(0.6, w * 0.035), 0, TAU);
        g.fill();
      }
    g.globalAlpha = 1;
    g.restore();
    /* light from behind catches the far edge */
    k = g.createLinearGradient(0, -ry * 1.05, 0, -ry * 0.1);
    k.addColorStop(0, rgba(L.rim, 0.95));
    k.addColorStop(1, rgba(L.rim, 0));
    g.strokeStyle = k;
    g.lineWidth = Math.max(1, w * 0.026);
    path();
    g.stroke();
    const o = { c, W, H: Math.ceil(W * 0.86), w, rx, ry, cy: W * 0.43 };
    cache.set(key, o);
    if (cache.size > 160) cache.delete(cache.keys().next().value);
    return o;
  }
  const hillY = (x, k, s) => Math.sin(x * 2.1 + s) * 0.5 + Math.sin(x * 4.7 + s * 2.3) * 0.26 + Math.sin(x * 9.1 + s * 5) * 0.1 + k;
  /* far shore, mist and sun. hy = horizon in px, up = 0..1 how far the sun has risen */
  function far(ctx, W, H, hy, L, up, sx = 0.62) {
    let g = ctx.createLinearGradient(0, Math.min(0, hy - H * 0.42), 0, hy);
    g.addColorStop(0, L.sky0);
    g.addColorStop(0.58, L.sky1);
    g.addColorStop(1, L.sky2);
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, Math.max(0, hy + 1));
    const S = W * 0.055,
      sy = hy - H * (0.035 + 0.075 * up),
      X = W * sx;
    g = ctx.createRadialGradient(X, sy, 0, X, sy, W * 0.85);
    g.addColorStop(0, rgba(L.sun, 0.85 * (0.35 + 0.65 * up)));
    g.addColorStop(0.12, rgba(L.sun, 0.45 * (0.35 + 0.65 * up)));
    g.addColorStop(1, rgba(L.sun, 0));
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, Math.max(0, hy));
    ctx.save();
    ctx.beginPath();
    ctx.rect(0, 0, W, Math.max(0, hy));
    ctx.clip();
    ctx.fillStyle = L.sun;
    ctx.globalAlpha = 0.25 + 0.75 * up;
    ctx.beginPath();
    ctx.arc(X, sy, S, 0, TAU);
    ctx.fill();
    ctx.globalAlpha = 1;
    L.hill.forEach((col, i) => {
      const a = H * (0.11 - i * 0.034),
        s = 1.7 + i * 2.4;
      ctx.beginPath();
      ctx.moveTo(0, hy + 2);
      for (let x = 0; x <= W; x += 6) ctx.lineTo(x, hy - a * (0.55 + 0.45 * hillY(x / W, 0, s)));
      ctx.lineTo(W, hy + 2);
      ctx.closePath();
      g = ctx.createLinearGradient(0, hy - a, 0, hy);
      g.addColorStop(0, col);
      g.addColorStop(1, mix(col, L.mist, 0.5));
      ctx.fillStyle = g;
      ctx.fill();
    });
    ctx.restore();
  }
  /* the water under it: hills upside down, a path of light, then the deep */
  function water(ctx, W, H, hy, L, up, time, sx = 0.62) {
    let g = ctx.createLinearGradient(0, hy, 0, H);
    g.addColorStop(0, L.near);
    g.addColorStop(0.2, mix(L.near, L.mid, 0.72));
    g.addColorStop(0.5, L.mid);
    g.addColorStop(1, L.deep);
    ctx.fillStyle = g;
    ctx.fillRect(0, hy, W, H - hy);
    ctx.save();
    ctx.beginPath();
    ctx.rect(0, hy, W, H - hy);
    ctx.clip();
    L.hill.forEach((col, i) => {
      const a = H * (0.095 - i * 0.024),
        s = 1.7 + i * 2.4;
      ctx.globalAlpha = 0.26;
      ctx.fillStyle = col;
      ctx.beginPath();
      ctx.moveTo(0, hy);
      for (let x = 0; x <= W; x += 6) ctx.lineTo(x, hy + a * (0.55 + 0.45 * hillY(x / W, 0, s)) + Math.sin(x * 0.09 + time * 0.8) * 1.2);
      ctx.lineTo(W, hy);
      ctx.closePath();
      ctx.fill();
    });
    /* the sun's path: short level dashes, wider and softer toward us */
    const r = seeded(5),
      X = W * sx,
      n = 130;
    ctx.fillStyle = L.sun;
    for (let i = 0; i < n; i++) {
      const q = Math.pow(i / n, 1.25),
        y = hy + 2 + q * (H - hy) * 0.8,
        sp = W * (0.03 + 0.13 * q),
        x = X + (r() - 0.5) * 2 * sp + Math.sin(time * 0.7 + i * 1.7) * 3,
        w = W * r(0.02, 0.085) * (0.5 + q);
      ctx.globalAlpha = (0.1 + 0.55 * up) * (1 - q) * (0.45 + 0.55 * Math.sin(time * 0.9 + i * 2.3) ** 2);
      ctx.beginPath();
      ctx.ellipse(x, y, w, 0.7 + q * 1.8, 0, 0, TAU);
      ctx.fill();
    }
    ctx.globalAlpha = 1;
    ctx.restore();
  }
  function mist(ctx, W, H, hy, L, a, time) {
    const h = H * 0.13;
    for (let i = 0; i < 3; i++) {
      const y = hy + (i - 1) * h * 0.22,
        x = W * (0.5 + 0.35 * Math.sin(time * 0.05 + i * 2.2));
      ctx.save();
      ctx.translate(x, y);
      ctx.scale(1, 0.13 + i * 0.03);
      const g = ctx.createRadialGradient(0, 0, 0, 0, 0, W * 0.8);
      g.addColorStop(0, rgba(L.mist, 0.75 * a));
      g.addColorStop(1, rgba(L.mist, 0));
      ctx.fillStyle = g;
      ctx.fillRect(-W, -W, W * 2, W * 2);
      ctx.restore();
    }
  }
  /* a stack: list of {id, kind, s}; q = lean, returns the top */
  function stack(ctx, x, y, list, u, L, o = {}) {
    const lean = o.lean || 0,
      sz = o.sz || u,
      f = u / sz,
      gap = o.gap || 0,
      dpr = o.dpr || 2;
    let up = 0;
    const each = (fn, down) => {
      up = 0;
      const todo = [];
      list.forEach((s, i) => {
        const q = stone(s.id, sz * 0.9 * s.s, L, s.kind, dpr),
          p = f === 1 ? q : { c: q.c, W: q.W * f, H: q.H * f, rx: q.rx * f, ry: q.ry * f, cy: q.cy * f },
          step = p.ry * 1.06;
        if (i) up += step * 0.5;
        todo.push([p, x + (s.dx || 0) * u + lean * i * i * 0.5, up + gap * i, i]);
        up += step * 0.5;
      });
      if (down) todo.reverse();
      for (const t of todo) fn(...t);
    };
    if (o.mirror) {
      each((p, X, U, i) => {
        const a = o.mirror * Math.max(0, 1 - U / (u * 4.6));
        if (a <= 0.01) return;
        ctx.save();
        ctx.globalAlpha = a;
        ctx.translate(X + Math.sin((o.time || 0) * 1.6 + U * 0.09) * 1.2, y + u * 0.13 + U * 0.94 + p.ry * 0.5);
        ctx.scale(1, -0.94);
        ctx.drawImage(p.c, -p.W / 2, -p.cy, p.W, p.H);
        ctx.restore();
      }, true);
      return 0;
    }
    /* where stone meets water */
    if (!o.air) {
      const b = list[0],
        w = u * 0.4 * b.s;
      ctx.fillStyle = 'rgba(14,26,40,0.34)';
      ctx.beginPath();
      ctx.ellipse(x, y + u * 0.13, w * 1.04, w * 0.4, 0, 0, TAU);
      ctx.fill();
    }
    each((p, X, U, i) => {
      if (i) {
        ctx.fillStyle = 'rgba(8,14,24,0.34)';
        ctx.beginPath();
        ctx.ellipse(X, y - U + p.ry * 0.62, p.rx * 0.74, p.ry * 0.42, 0, 0, TAU);
        ctx.fill();
      }
      ctx.drawImage(p.c, X - p.W / 2, y - U - p.cy, p.W, p.H);
    });
    return y - up;
  }
  function rings(ctx, x, y, r, a, L, sq = 0.42, w = 1.4) {
    if (a <= 0) return;
    ctx.globalAlpha = a;
    ctx.lineWidth = w;
    ctx.strokeStyle = rgba(L.sun, 0.9);
    ctx.beginPath();
    ctx.ellipse(x, y, r, r * sq, 0, 0, TAU);
    ctx.stroke();
    ctx.strokeStyle = 'rgba(20,36,54,0.35)';
    ctx.beginPath();
    ctx.ellipse(x, y + w, r, r * sq, 0, 0, TAU);
    ctx.stroke();
    ctx.globalAlpha = 1;
  }
  /* the keepsake: the finished cairn, stones in the order this player gathered them */
  function keep(ctx, W, H, d) {
    const L = LIGHTS[d.light || 'dawn'],
      hy = H * 0.4,
      list = d.stones,
      n = list.length;
    let tall = 0;
    for (const s of list) tall += 0.62 * s.s * 0.5;
    const u = Math.min(W * 0.56, (H * 0.56) / Math.max(1.6, tall)),
      x = W * 0.46,
      y = H * 0.735;
    far(ctx, W, H, hy, L, 1);
    water(ctx, W, H, hy, L, 1, 1.3);
    mist(ctx, W, H, hy, L, 0.8, 2);
    stack(ctx, x, y, list, u, L, { mirror: 0.5, time: 1, dpr: 2 });
    for (let i = 0; i < 4; i++) rings(ctx, x, y + u * 0.13, u * (0.56 + i * 0.3), 0.5 - i * 0.12, L, 0.36, 1 + W / 500);
    stack(ctx, x, y, list, u, L, { dpr: 2 });
    const g = ctx.createRadialGradient(W * 0.5, H * 0.45, W * 0.3, W * 0.5, H * 0.5, H * 0.75);
    g.addColorStop(0, 'rgba(10,18,30,0)');
    g.addColorStop(1, 'rgba(10,18,30,0.34)');
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H);
  }
  return { LIGHTS, stone, far, water, mist, stack, rings, keep, mix };
})();
