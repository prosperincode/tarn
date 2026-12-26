'use strict';
/* node tests/wide.js, or as part of node tests/run.js
   Windows wider than a phone. The board stands in a box in the middle that looks exactly like a phone of 520, and the lake goes on beside it.
   Changing the size in any phase of a board loses nothing. On a phone nothing is different, and tests/shores.js and data/picture.json say so too. */
const load = require('../tools/load.js');
const D = [[1, 0], [0, 1], [-1, 0], [0, -1]],
  BOX = 520,
  BAR = 74,
  STRIP = 24,
  r3 = (v) => (Array.isArray(v) ? v.map(r3) : typeof v === 'number' ? +v.toFixed(3) : v);

function page({ store = new Map(), w = 390, h = 844, key, gw = 12 } = {}) {
  const world = load(store),
    seen = {};
  for (const k of ['bell', 'tone', 'noise', 'drone']) world.Sfx[k] = () => {};
  const g = world.game.create({});
  g.glass = { lost: false, render: (s) => Object.assign(seen, { hy: s.hy, sx: s.sx, items: s.items.map((t) => [t.x, t.y, t.up, t.a]), under: s.under.map((m) => m.slice(0, 4)), over: s.over.map((m) => m.slice(0, 4)) }) };
  /* the water is worked out coarsely unless somebody looks at it */
  g.gw = gw;
  g.top = BAR;
  g.foot = STRIP;
  g.resize(w, h);
  g.start(key);
  g.resize(w, h);
  const pen = world.world.document.createElement('canvas').getContext('2d');
  return { world, g, seen, store, draw: () => g.draw(pen) };
}
const run = (g, n) => {
  for (let i = 0; i < n; i++) g.update(1 / 60);
};
const drag = (g, m) => {
  const [x, y] = g.at(m[0]);
  g.down(x, y);
  for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
  g.up();
};
const keep = (g) => {
  for (const m of g.spec.sol.slice(g.hist.length)) {
    drag(g, m);
    run(g, 40);
  }
  for (let i = 0; i < 1500 && g.state !== 'keep'; i++) g.update(1 / 60);
  run(g, 90);
};
/* the same picture so far to the left */
const moved = (list, by) => r3(list.map(([x, ...rest]) => [x - by, ...rest]));

module.exports = function wide(same) {
  const w0 = load(),
    { game } = w0,
    kinds = require('../tools/kinds.js')(w0),
    keys = game.path.map((e) => e.key);

  /* ---------- the box */
  for (const [w, h] of [[320, 568], [390, 844], [412, 915], [520, 900]]) {
    const { g } = page({ w, h });
    same(`${w}: the box is the whole phone`, [g.box, g.left], [w, 0]);
  }
  for (const [w, h] of [[673, 841], [800, 1280], [1280, 800], [2560, 1080]]) {
    const a = page({ w, h, key: keys[0] }),
      b = page({ w: BOX, h, key: keys[0] }),
      by = (w - BOX) / 2;
    same(`${w}: 520 in the middle`, [a.g.box, a.g.left], [BOX, by]);
    for (const key of keys) {
      a.g.start(key);
      b.g.start(key);
      const all = (g) => g.spec.c.map((_, i) => g.at(i));
      same(`${w}, ${key}: the board as on a phone of 520`, moved(all(a.g), by), r3(all(b.g)));
      same(`${w}, ${key}: and in the middle`, r3(a.g.at(0)[0] + a.g.at(a.g.spec.w - 1)[0]), r3(w));
      same(`${w}, ${key}: its spires break the waves in the same places`, a.g.dam.every((v, i) => v === b.g.dam[i]), true);
    }
  }

  /* ---------- a whole board there is the same one, moved to the middle: every stone, mark and wave */
  for (const [key, w, h] of [[kinds.plain(6), 1280, 800], [kinds.at(-1), 800, 1280]]) {
    const a = page({ w, h, key, gw: 112 }),
      b = page({ w: BOX, h, key, gw: 112 }),
      by = (w - BOX) / 2,
      look = (when) => {
        for (const p of [a, b]) {
          p.g.beads = [];
          p.g.paintLake();
        }
        for (const k of ['items', 'under', 'over']) same(`${key} at ${w}, ${when}: ${k}`, moved(a.seen[k], by), r3(b.seen[k]));
        same(`${key} at ${w}, ${when}: horizon and sun`, [a.seen.hy, a.seen.sx], [b.seen.hy, b.seen.sx]);
        same(`${key} at ${w}, ${when}: waves`, a.g.ht.every((v, i) => Math.abs(v - b.g.ht[i]) < 1e-4), true);
      };
    for (const m of a.g.spec.sol) {
      for (const p of [a, b]) {
        run(p.g, 20);
        drag(p.g, m);
        run(p.g, 7);
      }
      look('move ' + a.g.hist.length);
    }
    for (const p of [a, b]) while (p.g.state !== 'release' || p.g.stateT < 1.5) p.g.update(1 / 60);
    look('release');
    for (const p of [a, b]) keep(p.g);
    look('finished picture');
    same(`${key} at ${w}: nothing but the picture is kept`, a.g.done[key].keep, b.g.done[key].keep);
  }

  /* ---------- touch: the box as ever, beside it nothing */
  {
    const { g } = page({ w: 1280, h: 800, key: kinds.plain(6) }),
      m = g.spec.sol[0],
      [, y] = g.at(m[0]);
    run(g, 100);
    for (const x of [5, 379, 901, 1275]) {
      const was = [g.idle, g.pick, g.live, g.hist.length];
      g.down(x, y);
      same(`a touch at ${x} is not a touch`, [g.holding || false, g.hold, g.idle, g.pick, g.live, g.hist.length], [false, null, ...was]);
      g.move(x + 60, y);
      g.up();
      same(`nor is a drag from ${x}`, g.hist.length, 0);
    }
    g.down(g.left + 2, 700);
    same('water inside the box answers', g.live > 0, true);
    g.up();
    same('a hand beside the board is not one that plays', [5, g.left - 1, g.left, g.left + 520, g.left + 521].map((x) => g.near(x, y)), [false, false, true, true, false]);
    /* a thumb that began on the board may end anywhere */
    const [x, y2] = g.at(m[0]);
    g.down(x, y2);
    g.move(x + D[m[1]][0] * 600, y2 + D[m[1]][1] * 600);
    g.up();
    same('a drag may leave the box', g.hist.length, 1);
  }

  /* ---------- undo, the end line and the buttons */
  const LINE = 20; /* half as high as the end line and its letters need, and a little air */
  for (const [w, h] of [[320, 568], [360, 640], [412, 915], [673, 841], [841, 673], [800, 1280], [1280, 800], [640, 360], [800, 360], [915, 412], [1000, 480], [1280, 540], [1280, 600]]) {
    const p = page({ w, h, key: keys[0] }),
      { g } = p;
    let over = 0,
      out = 0;
    for (const key of keys) {
      g.start(key);
      const { w: across, c } = g.spec;
      /* the count under a pile and the round button may touch at the rim, as they do on a phone. The stones stay well clear of it */
      for (let i = 0; i < c.length; i++) {
        const [x, y] = g.at(i),
          far = Math.hypot(x - w / 2, y + g.u * 0.45 - (h - STRIP - 46)) - 25;
        if (far < g.countSize() / 2 - 1 || Math.hypot(x - w / 2, y - (h - STRIP - 46)) - 25 < g.u * 0.45 + 10) over++;
      }
      if (g.at(0)[0] - g.u * 0.5 < g.left || g.at(across - 1)[0] + g.u * 0.5 > g.left + g.box) out++;
    }
    same(`${w} x ${h}: undo covers no board`, over, 0);
    same(`${w} x ${h}: every board is inside its box`, out, 0);
    g.start(keys[0]);
    keep(g);
    p.draw();
    const b = g.btns,
      [m] = g.end;
    same(`${w} x ${h}: three buttons`, b.map((q) => q.id), ['again', 'next', 'pic']);
    same(`${w} x ${h}: inside the window`, b.every((q) => q.x >= 0 && q.x + q.w <= w && q.y + q.h <= h - STRIP), true);
    same(`${w} x ${h}: under the line`, r3(b[0].x + b[2].x + b[2].w), r3(2 * m));
    /* beside the cairn in a low and wide window, and otherwise in the middle, at the foot of it */
    const aside = m !== w / 2;
    same(`${w} x ${h}: ${aside ? 'aside' : 'in the middle'}`, aside, w > h && w >= 640 && h - STRIP < 640);
    if (aside) {
      same(`${w} x ${h}: and they can be pressed there`, b.every((q) => g.near(q.x + q.w / 2, q.y + 26)), true);
      g.paintLake();
      same(`${w} x ${h}: clear of the cairn`, Math.max(...p.seen.items.map(([x, , , a]) => x + a * 1.1)) < b[0].x, true);
    } else if (w > 412) {
      g.paintLake();
      same(`${w} x ${h}: clear of the cairn`, p.seen.items[0][1] < h - STRIP - 128 - LINE, true);
    }
  }

  /* ---------- the end line can be read: 4.5 to 1 or more, even over water as bright as its own letters */
  {
    const { g } = page({ key: keys[0] }),
      drawn = [],
      brush = { addColorStop: (at, c) => drawn.at(-1).stops.push([at, c.match(/[\d.]+/g).map(Number)]) },
      pen = new Proxy({}, {
        get: (t, k) => (k === 'createRadialGradient' ? (a, b, c, d, f, r) => (drawn.push({ stops: [], r }), brush) : k === 'measureText' ? () => ({ width: 240 })
          : k === 'translate' ? (...a) => drawn.length && (drawn.at(-1).at ||= a) : k === 'scale' ? (x, y) => drawn.length && (drawn.at(-1).high ||= drawn.at(-1).r * y) : k === 'fillText' ? (s, x, y) => drawn.push({ s, x, y }) : () => ({ addColorStop() {} })),
        set: (t, k, v) => (k === 'fillStyle' && !v.addColorStop && drawn.push({ ink: v }), true),
      }),
      bright = (c) => c.reduce((s, v, i) => s + [0.2126, 0.7152, 0.0722][i] * (v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4), 0);
    keep(g);
    for (const light of ['dawn', 'moon'])
      for (let shore = 0; shore < 5; shore++) {
        g.light = light;
        g.parts = [0, 1, 2, 3, 4].map((n) => (n === shore ? 1 : 0));
        /* the layer over the lake is only drawn again when something on it is different */
        g.sig = '';
        drawn.length = 0;
        g.draw(pen);
        const i = drawn.findIndex((d) => d.s === g.line()),
          shade = drawn.slice(0, i).find((d) => d.stops && d.high),
          ink = drawn.slice(0, i).findLast((d) => d.ink).ink,
          what = `${light}, shore ${shore + 1}: the shade`;
        same(`${what} is there, behind the words`, [!!shade, shade && shade.at], [true, [drawn[i].x, drawn[i].y]]);
        if (!shade) continue;
        const [core, [r, gr, b, a]] = shade.stops[0],
          letters = (ink[0] === '#' ? [1, 3, 5].map((k) => parseInt(ink.slice(k, k + 2), 16)) : ink.match(/[\d.]+/g).slice(0, 3).map(Number)).map((v) => v / 255),
          water = letters.map((v, k) => v * (1 - a) + ([r, gr, b][k] / 255) * a);
        same(`${what} is dark enough`, (bright(letters) + 0.05) / (bright(water) + 0.05) >= 4.5, true);
        same(`${what} is all dark behind every letter`, [shade.r * core >= 122, shade.high * core >= 19], [true, true]);
        same(`${what} has no edge`, [shade.stops.at(-1)[0], shade.stops.at(-1)[1][3], shade.stops.every(([, c], k, all) => !k || c[3] <= all[k - 1][1][3])], [1, 0, true]);
      }

  }

  /* ---------- another size, in every phase. A phone that is folded and unfolded, a tablet that is turned, a window's edge that is dragged */
  const SIZES = [[673, 841], [390, 844], [1280, 800], [800, 1280], [700, 500], [521, 700], [519, 700], [960, 360], [390, 844], [673, 841]],
    MOMENTS = [
      ['before a move', () => {}],
      ['pile held', (g) => g.down(...g.at(g.spec.sol[g.hist.length][0]))],
      ['pile chosen', (g) => (g.down(...g.at(g.spec.sol[g.hist.length][0])), g.up())],
      ['in the air', (g) => (drag(g, g.spec.sol[g.hist.length]), run(g, 4))],
      ['undo pressed', (g) => (drag(g, g.spec.sol[g.hist.length]), run(g, 60), g.undoDown(), run(g, 5))],
      ['last pile in the air', (g) => (g.spec.sol.slice(g.hist.length).forEach((m, i, all) => (drag(g, m), run(g, i < all.length - 1 ? 40 : 3))))],
      ['release', (g) => { MOMENTS[5][1](g); while (g.state !== 'release' || g.stateT < 1) g.update(1 / 60); }],
      ['finished picture', keep],
      ['on the way to the next', (g) => { keep(g); g.button('next'); run(g, 12); }],
    ];
  for (const key of [kinds.at(-1), kinds.moss(), 'd20270104'])
    for (const [when, get] of MOMENTS) {
      const p = page({ key }),
        { g } = p,
        what = `${key}, ${when}, ten sizes:`;
      for (const m of g.spec.sol.slice(0, 2)) {
        drag(g, m);
        run(g, 60);
      }
      get(g);
      const now = () => [g.key, g.state, g.hist, g.piles.map((q) => q.st.length + g.fl.filter((f) => f.to === q.i).reduce((n, f) => n + f.st.length, 0)), p.store.get('calm.tarn2.now'), g.done[key]],
        was = JSON.stringify(now()),
        hour = g.mood();
      for (const [w, h] of SIZES) {
        g.resize(w, h);
        const { left } = g;
        same(`${what} ${w} the thumb is let go`, [g.hold, g.undoing, g.marks.length, g.beads.length], [null, null, 0, 0]);
        same(`${what} ${w} still the same light`, g.mood(), hour);
        p.draw();
        same(`${what} ${w} drawn in the middle`, g.piles.filter((q) => q.st.length).every((q) => { const x = g.at(q.i)[0]; return x > left && x < left + g.box; }), true);
        if (g.state === 'keep') {
          const [x] = p.seen.items[0];
          same(`${what} ${w} the cairn has its place at once`, Math.abs(x - (left + g.box * 0.46)) < g.box * 0.04, true);
        }
      }
      same(`${what} nothing is lost`, JSON.stringify(now()), was);
      if (g.state === 'play') g.up();
      keep(g);
      same(`${what} and it can be finished`, [g.state, g.sim.solved()], ['keep', true]);
    }

  /* ---------- how finely it is drawn */
  {
    const { g, store } = page();
    same('a phone starts at two dots', g.res, 2);
    g.resize(673, 841);
    same('so does an unfolded one', g.res, 2);
    for (const [w, h] of [[1280, 800], [800, 1280]]) {
      g.resize(390, 844);
      g.resize(w, h);
      same(`${w} x ${h} starts coarser`, g.res, 1.3);
    }
    /* it runs late, and a coarser picture helps */
    run(g, 100);
    for (let i = 0; i < 91; i++) g.pacing(0.03);
    for (let i = 0; i < 91; i++) g.pacing(0.016);
    same('it finds one that keeps up', [g.res, g.slow.done], [1, true]);
    g.resize(390, 844);
    same('a phone keeps its own', g.res, 2);
    g.resize(800, 1280);
    same('and the large window what was found for it', [g.res, store.get('calm.res'), store.get('calm.wide')], [1, undefined, '1']);
  }

  /* ---------- the hills beside the box */
  const Lake = load.lake(w0.seeded),
    mid = Lake.ridges();
  for (let n = 0; n < 5; n++) {
    const row = [-2, -1, 0, 1, 2].map((k) => (k ? Lake.beside(k)[n] : mid[n]));
    same(`shore ${n + 1}: no hill is taller than the shader looks for`, row.every((d) => d.length === 4096 && d.every((v) => v > 0 && v <= (n ? 0.2051 : 0.21))), true);
    /* from one box to the next no more than from one point to the next inside them */
    for (let ridge = 0; ridge < 4; ridge++) {
      const step = (a, b) => Math.abs(a - b);
      let most = 0;
      for (const d of row) for (let i = 1; i < 1024; i++) most = Math.max(most, step(d[i * 4 + ridge], d[(i - 1) * 4 + ridge]));
      const seams = [0, 1, 2, 3].map((k) => step(row[k][1023 * 4 + ridge], row[k + 1][ridge]));
      same(`shore ${n + 1}, ridge ${ridge + 1}: no step where two boxes meet`, seams.every((s) => s <= most), true);
    }
    same(`shore ${n + 1}: no box is a copy of another`, new Set(row.map((d) => d.slice(0, 400).join())).size, 5);
  }
  {
    const sent = [],
      told = {},
      chip = new Proxy({}, {
        get: (t, k) =>
          k === 'texSubImage2D' ? (...a) => a[4] === 1024 && sent.push(a[3]) : k === 'uniform3f' ? (u, ...a) => (told[u] = a)
            : k === 'getProgramParameter' ? (p, q) => (q === 'LINK' ? true : q === 'COUNT' ? 1 : 0) : k === 'LINK_STATUS' ? 'LINK' : k === 'ACTIVE_UNIFORMS' ? 'COUNT'
              : k === 'getActiveUniform' ? () => ({ name: 'uBox' }) : k === 'getUniformLocation' ? (p, name) => name : () => ({}),
      }),
      lake = load.lake(w0.seeded).on({ addEventListener() {}, getContext: () => chip });
    for (const [w, box, rows, sides] of [[390, 390, [2], 0], [673, 520, [1, 2, 3], 1], [1280, 520, [], 1], [2560, 520, [0, 1, 2, 3, 4], 2], [5120, 520, [], 2], [540, 540, [2], 0]]) {
      sent.length = 0;
      lake.size(w, 800, 1, box);
      lake.shore([1, 0, 0, 0, 0]);
      lake.uniforms(lake.pMark, { L: {}, phi: 0 });
      same(`${w}: only the hills that can be seen are sent, and only once`, sent, rows);
      same(`${w}: and the shader knows the box`, told.uBox, [(w - box) / 2, box, sides]);
    }
  }
};

if (require.main === module) {
  let n = 0,
    bad = 0;
  module.exports((what, a, b) => {
    n++;
    if (JSON.stringify(a) !== JSON.stringify(b)) {
      if (bad++ < 20) console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
    }
  });
  console.log(bad ? `${bad} of ${n} differ` : `all ${n} checks on wide windows pass`);
  process.exitCode = bad ? 1 : 0;
}
