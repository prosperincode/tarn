'use strict';
/* ===================================================================== PICTURE (no rules) */
/* Three matters of taste, kept in one place so they are easy to change.
   dawn: how much of the sunrise happens while you play, 0 (none, as before) to 1. The rest is kept for the release
   paint: 0 is a natural lake, 1 a painted one
   shore: 'five' gives every shore of the path its own hills and a small lean in the light, 'same' is one lake for every board */
const LOOK = { dawn: 0.55, paint: 0, shore: 'five' };
const TarnArt = (() => {
  /* A light is three moments: before the board is touched (0), the last pile but one (about 0.55), and the sun or moon up (1).
     light(name, p) blends between them, so the sky, the water and the stones always agree on the hour. */
  const LIGHTS = {
    dawn: {
      ink: '#22323f',
      ui: '#fdf5ea',
      rim: '#ffe9c9',
      at: [
        {
          sky0: '#4d6283', sky1: '#a59fb8', sky2: '#e6bda8', sun: '#ffd3a4', mist: '#d8c0bf', deep: '#22384c', mid: '#7089a0',
          key: '#c9b4bd', amb: '#93a5c2', hill: ['#a3a0ba', '#7f86a5', '#56668a', '#33455f'], glow: 0.34, disc: 0, star: 0, sunY: 0.03,
        },
        {
          sky0: '#5a7599', sky1: '#d0b3b5', sky2: '#fccb98', sun: '#ffdca6', mist: '#efd0b6', deep: '#254052', mid: '#8297a6',
          key: '#f3c49c', amb: '#a0b1c8', hill: ['#b9a7b4', '#8f8da4', '#616d8b', '#364a60'], glow: 0.66, disc: 0.5, star: 0, sunY: 0.085,
        },
        {
          sky0: '#6288b0', sky1: '#e8bfb0', sky2: '#ffd2a0', sun: '#ffecd2', mist: '#fcdcc2', deep: '#26495c', mid: '#8ea4ae',
          key: '#ffdcae', amb: '#a9bcd0', hill: ['#cbb0ac', '#a1969f', '#6e788d', '#3a5062'], glow: 1, disc: 1, star: 0, sunY: 0.262,
        },
      ],
    },
    moon: {
      ink: '#e6edfb',
      rim: '#dfe9ff',
      at: [
        {
          sky0: '#131d3a', sky1: '#2f3b66', sky2: '#6a658f', sun: '#c9d3f2', mist: '#5f6890', deep: '#13213c', mid: '#3b507c',
          key: '#7683ab', amb: '#7e92c0', hill: ['#454f7c', '#323d66', '#212c4d', '#111a30'], glow: 0.26, disc: 0, star: 0.45, sunY: 0.03,
        },
        {
          sky0: '#111d39', sky1: '#2d4169', sky2: '#6b7ea6', sun: '#dbe5fc', mist: '#7588ae', deep: '#13233f', mid: '#3f5e88',
          key: '#94a7cd', amb: '#8096c3', hill: ['#4a5c86', '#34466e', '#213152', '#101c31'], glow: 0.48, disc: 0.55, star: 0.75, sunY: 0.09,
        },
        {
          sky0: '#10203d', sky1: '#30507a', sky2: '#86a0c2', sun: '#f3f7ff', mist: '#93a9c9', deep: '#142743', mid: '#456a93',
          key: '#bccfee', amb: '#7e98c4', hill: ['#5a7199', '#3e557d', '#263a5c', '#122036'], glow: 0.78, disc: 1, star: 1, sunY: 0.29,
        },
      ],
    },
  };
  /* five places on one lake. How far each colour leans on each shore, in steps of 255, the same at all three moments and in both lights.
     Never more than 15, which is 6%. The first shore does not lean. hill is far to near. The marks are light on darker water, so the sky
     and the water change their hue and never get brighter, and the sun never gets darker. tests/shores.js holds the numbers to that */
  const LEAN = [
    null,
    /* Moss: green in the shade and in the mist */
    { sky0: [-6, 0, -5], sky1: [-8, 0, -7], sky2: [-5, 0, -2], mist: [-9, 1, -5], mid: [-8, 0, -8], deep: [-7, 0, -7], amb: [-3, 3, -3], hill: [[-8, 2, -8], [-11, 4, -15], [-14, 4, -15], [-11, 3, -15]] },
    /* Spires: cool and clear */
    { sky0: [-10, -2, 8], sky1: [-15, -2, 10], sky2: [-15, -2, 14], mist: [-15, -4, 10], mid: [-8, 0, 6], sun: [-4, 2, 14], amb: [-6, 0, 6], hill: [[-14, -4, 8], [-14, -5, 6], [-10, -5, 4], [-6, -4, 2]] },
    /* Quartz: pale hills, a whiter sun, but no brighter one: its path lies behind the end line */
    { sky0: [-1, -1, -5], sky1: [-5, -1, -3], sky2: [-12, 0, 3], mist: [-10, 0, 1], mid: [-3, -1, -3], deep: [-1, -1, -1], sun: [-5, 1, 13], key: [-6, 1, 9], hill: [[14, 15, 12], [14, 15, 12], [12, 14, 10], [8, 10, 8]] },
    /* The ring: the deepest gold */
    { sky0: [6, -2, -10], sky1: [11, -4, -15], sky2: [8, -3, -15], mist: [9, -3, -15], mid: [5, -1, -9], sun: [7, 1, -8], key: [6, -2, -12], hill: [[11, -3, -15], [12, -3, -12], [10, -3, -10], [6, -3, -8]] },
  ];
  const lean = (hex, by) => (by ? mix('#' + hexRgb(hex).map((v, i) => clamp(v + by[i], 0, 255).toString(16).padStart(2, '0')).join(''), hex, 0) : hex);
  const places = new Map();
  /* the three moments of a light as they are on this shore, 1 to 5 */
  function moments(name, shore) {
    const by = LEAN[shore - 1];
    if (!by) return LIGHTS[name].at;
    const id = name + shore;
    if (!places.has(id))
      places.set(
        id,
        LIGHTS[name].at.map((m) => {
          const o = { ...m };
          for (const k in by) o[k] = k === 'hill' ? m.hill.map((c, i) => lean(c, by.hill[i])) : lean(m[k], by[k]);
          return o;
        }),
      );
    return places.get(id);
  }
  const lit = new Map();
  /* the light between two shores. parts says how much of each of the five is there, and they add up to 1 */
  function between(name, p, parts) {
    const some = parts.map((v, i) => [v, i + 1]).filter(([v]) => v > 0);
    if (some.length < 2) return light(name, p, some.length ? some[0][1] : 1);
    const at = some.map(([v, shore]) => [v, light(name, p, shore)]),
      sum = (of) => '#' + [0, 1, 2].map((i) => Math.round(at.reduce((a, [v, L]) => a + v * hexRgb(of(L))[i], 0)).toString(16).padStart(2, '0')).join(''),
      o = { ...at[0][1] };
    for (const k of Object.keys(LIGHTS.dawn.at[0]))
      if (k === 'hill') o.hill = o.hill.map((_, j) => sum((L) => L.hill[j]));
      else if (typeof o[k] === 'string') o[k] = sum((L) => L[k]);
    return finish(o);
  }
  /* the same colours as the lake takes them, 0 to 1 */
  function finish(o) {
    for (const k of Object.keys(LIGHTS.dawn.at[0])) if (typeof o[k] === 'string') o['c' + k[0].toUpperCase() + k.slice(1)] = hexRgb(o[k]).map((v) => v / 255);
    o.cHill = o.hill.flatMap((c) => hexRgb(c).map((v) => v / 255));
    o.near = mix(o.sky2, o.mid, 0.35);
    return o;
  }
  /* shore: 1 to 5, or how much of each of the five */
  function light(name, p, shore = 1) {
    if (Array.isArray(shore)) return between(name, p, shore);
    p = Math.round(clamp(p, 0, 1) * 400) / 400;
    const id = name + p + (LEAN[shore - 1] ? '/' + shore : '');
    if (lit.has(id)) return lit.get(id);
    const D = LIGHTS[name],
      i = p < 0.55 ? 0 : 1,
      at = moments(name, shore),
      a = at[i],
      b = at[i + 1],
      t = i ? (p - 0.55) / 0.45 : p / 0.55,
      o = { ink: D.ink, ui: D.ui, rim: D.rim, name };
    for (const k in a)
      if (typeof a[k] === 'number') o[k] = lerp(a[k], b[k], t);
      else if (k === 'hill') o.hill = a.hill.map((c, j) => mix(c, b.hill[j], t));
      else o[k] = mix(a[k], b[k], t);
    finish(o);
    if (lit.size > 900) lit.clear();
    lit.set(id, o);
    return o;
  }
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
  /* far shore, mist and sun. hy = horizon in px, up = 0..1 how far the sun has risen, side = how far it goes on beyond 0 and W */
  function far(ctx, W, H, hy, L, up, side = 0, sx = 0.62) {
    let g = ctx.createLinearGradient(0, Math.min(0, hy - H * 0.42), 0, hy);
    g.addColorStop(0, L.sky0);
    g.addColorStop(0.58, L.sky1);
    g.addColorStop(1, L.sky2);
    ctx.fillStyle = g;
    ctx.fillRect(-side, 0, W + side * 2, Math.max(0, hy + 1));
    const S = W * 0.055,
      sy = hy - H * (0.035 + 0.075 * up),
      X = W * sx;
    g = ctx.createRadialGradient(X, sy, 0, X, sy, W * 0.85);
    g.addColorStop(0, rgba(L.sun, 0.85 * (0.35 + 0.65 * up)));
    g.addColorStop(0.12, rgba(L.sun, 0.45 * (0.35 + 0.65 * up)));
    g.addColorStop(1, rgba(L.sun, 0));
    ctx.fillStyle = g;
    ctx.fillRect(-side, 0, W + side * 2, Math.max(0, hy));
    ctx.save();
    ctx.beginPath();
    ctx.rect(-side, 0, W + side * 2, Math.max(0, hy));
    ctx.clip();
    ctx.fillStyle = L.sun;
    ctx.globalAlpha = 0.25 + 0.75 * up;
    ctx.beginPath();
    ctx.arc(X, sy, S, 0, TAU);
    ctx.fill();
    ctx.globalAlpha = 1;
    L.hill.slice(0, 3).forEach((col, i) => {
      const a = H * (0.11 - i * 0.034),
        s = 1.7 + i * 2.4;
      ctx.beginPath();
      ctx.moveTo(-side, hy + 2);
      for (let x = -side; x <= W + side; x += 6) ctx.lineTo(x, hy - a * (0.55 + 0.45 * hillY(x / W, 0, s)));
      ctx.lineTo(W + side, hy + 2);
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
  function water(ctx, W, H, hy, L, up, time, side = 0, sx = 0.62) {
    let g = ctx.createLinearGradient(0, hy, 0, H);
    g.addColorStop(0, L.near);
    g.addColorStop(0.2, mix(L.near, L.mid, 0.72));
    g.addColorStop(0.5, L.mid);
    g.addColorStop(1, L.deep);
    ctx.fillStyle = g;
    ctx.fillRect(-side, hy, W + side * 2, H - hy);
    ctx.save();
    ctx.beginPath();
    ctx.rect(-side, hy, W + side * 2, H - hy);
    ctx.clip();
    L.hill.slice(0, 3).forEach((col, i) => {
      const a = H * (0.095 - i * 0.024),
        s = 1.7 + i * 2.4;
      ctx.globalAlpha = 0.26;
      ctx.fillStyle = col;
      ctx.beginPath();
      ctx.moveTo(-side, hy);
      for (let x = -side; x <= W + side; x += 6) ctx.lineTo(x, hy + a * (0.55 + 0.45 * hillY(x / W, 0, s)) + Math.sin(x * 0.09 + time * 0.8) * 1.2);
      ctx.lineTo(W + side, hy);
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
  function mist(ctx, W, H, hy, L, a, time, side = 0) {
    const h = H * 0.13,
      long = 1 + side / (W * 0.8);
    for (let i = 0; i < 3; i++) {
      const y = hy + (i - 1) * h * 0.22,
        x = W * (0.5 + 0.35 * Math.sin(time * 0.05 + i * 2.2));
      ctx.save();
      ctx.translate(x, y);
      ctx.scale(long, 0.13 + i * 0.03);
      const g = ctx.createRadialGradient(0, 0, 0, 0, 0, W * 0.8);
      g.addColorStop(0, rgba(L.mist, 0.75 * a));
      g.addColorStop(1, rgba(L.mist, 0));
      ctx.fillStyle = g;
      ctx.fillRect(-W, -W, W * 2, W * 2);
      ctx.restore();
    }
  }
  /* the corners are darker once the eye is down at the lake */
  function dusk(ctx, W, H, a, side = 0) {
    const r = W * 0.3 + side,
      g = ctx.createRadialGradient(W * 0.5, H * 0.45, r, W * 0.5, H * 0.5, side ? Math.max(H * 0.75, r * 1.6) : H * 0.75);
    g.addColorStop(0, 'rgba(10,18,30,0)');
    g.addColorStop(1, `rgba(10,18,30,${a})`);
    ctx.fillStyle = g;
    ctx.fillRect(-side, 0, W + side * 2, H);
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
  /* ---------- the same stones, described for the lake in lake.js ---------- */
  const CAM = [0.44, 0.13]; /* how far the eye looks down, in radians: while playing, and in the release */
  const STONE_A = 0.45;
  const shape = (s) => {
    const h = seeded(s.id * 13 + 3);
    return { b: s.kind === 1 ? 0.92 : s.kind === 2 ? 0.44 : h(0.345, 0.43), rot: s.kind === 1 ? 0 : h(-0.07, 0.07), k: s.kind === 1 ? 0.68 : s.kind === 2 ? 1.04 : h(0.95, 1.05) };
  };
  const toneOf = (s) => hexRgb(s.kind === 1 ? '#e6ded2' : s.kind === 2 ? '#5f665a' : TONES[s.id % TONES.length]).map((v) => v / 255);
  /* adds a pile to out. y is the water line, lift how far it is held above it in px. Returns the height of the top in px */
  function pile(out, x, y, list, u, o = {}) {
    let up = 0;
    const lean = o.lean || 0,
      n = list.length;
    list.forEach((s, i) => {
      const q = s.shape || (s.shape = shape(s)),
        a = u * STONE_A * s.s * q.k,
        b = a * q.b;
      up += i ? b * 0.93 : b * 0.5;
      out.push({
        x: x + (s.dx || 0) * u + lean * i * i * 0.5,
        y,
        up: up + (o.lift || 0) + (o.gap || 0) * i,
        a,
        b: q.b,
        kind: s.kind,
        seed: (s.id * 1.37 + 0.5) % 61,
        rot: q.rot + (o.rot || 0) + lean * i * 0.012,
        c: s.tone || (s.tone = toneOf(s)),
        touch: (i ? 1 : 0) + (i < n - 1 ? 2 : 0),
        alpha: o.alpha === undefined ? 1 : o.alpha,
        glow: o.glow || 0,
      });
      up += b * 0.93;
    });
    return up;
  }
  /* the height of a pile's top above the water, in px, for the rule "land on the pile, not in it" */
  function top(list, u) {
    let up = 0;
    list.forEach((s, i) => {
      const q = s.shape || (s.shape = shape(s)),
        b = u * STONE_A * s.s * q.k * q.b;
      up += (i ? 0.93 : 0.5) * b + 0.93 * b;
    });
    return up;
  }
  const keepSize = (W, H, list) => Math.min(W * 0.56, (H * 0.53) / Math.max(1.4, top(list, 1)));
  const FOOT = 0.735,
    SKY = 0.4;
  /* a picture's own shore, as parts. One without a shore, or with a damaged one, is on the first */
  const shoreOf = (d) => LEAN.map((_, i) => (i + 1 === ([2, 3, 4, 5].includes(d.shore) ? d.shore : 1) ? 1 : 0));
  /* the keepsake: the finished cairn, stones in the order this player gathered them */
  function keep(ctx, W, H, d) {
    const lake = Lake.still();
    if (!lake) return flat(ctx, W, H, d);
    const items = [],
      list = d.stones.map((s) => ({ ...s })),
      u = keepSize(W, H, list),
      y = H * FOOT,
      sc = Math.min(3, Math.abs(ctx.getTransform().a) || 1);
    pile(items, W * 0.46, y, list, u);
    lake.size(W, H, sc);
    lake.render({
      L: light(d.light || 'dawn', 1, shoreOf(d)),
      hy: H * SKY,
      e: 1,
      phi: CAM[1],
      sx: 0.66,
      time: 14,
      wave: null,
      items,
      under: [0, 1, 2].map((i) => [W * 0.46, y, u * (0.62 + i * 0.34), 0.2, 1 + W / 600, 0, 0, 0.3 - i * 0.09, [1, 0.96, 0.88]]),
      over: [],
      paint: LOOK.paint,
      parts: shoreOf(d),
    });
    ctx.drawImage(lake.cv, 0, 0, W, H);
  }
  /* the flat version of the same picture, for a device without WebGL2 */
  function flat(ctx, W, H, d, side = 0) {
    const L = light(d.light || 'dawn', 1, shoreOf(d)),
      hy = H * SKY,
      list = d.stones,
      n = list.length;
    let tall = 0;
    for (const s of list) tall += 0.62 * s.s * 0.5;
    const u = Math.min(W * 0.56, (H * 0.56) / Math.max(1.6, tall)),
      x = W * 0.46,
      y = H * FOOT;
    far(ctx, W, H, hy, L, 1, side);
    water(ctx, W, H, hy, L, 1, 1.3, side);
    mist(ctx, W, H, hy, L, 0.8, 2, side);
    stack(ctx, x, y, list, u, L, { mirror: 0.5, time: 1, dpr: 2 });
    for (let i = 0; i < 4; i++) rings(ctx, x, y + u * 0.13, u * (0.56 + i * 0.3), 0.5 - i * 0.12, L, 0.36, 1 + W / 500);
    stack(ctx, x, y, list, u, L, { dpr: 2 });
    dusk(ctx, W, H, 0.34, side);
  }
  return { LIGHTS, LEAN, CAM, SKY, FOOT, light, stone, far, water, mist, dusk, stack, rings, keep, flat, pile, top, keepSize, mix };
})();
