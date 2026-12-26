'use strict';
/* node tests/rested.js, or as part of node tests/run.js
   The marks where a cairn has rested before: on the right places, taken when the board opens and never during it, not on a board that has
   only one such place or was never finished, not in the finished picture, and weaker than everything else that is marked. */
const load = require('../tools/load.js');
const loaded = load(),
  kinds = require('../tools/kinds.js')(loaded),
  D = loaded.rules.D;

/* the game on a page of its own, with a store that remembers. seen: what the lake was last told to draw */
function page(store = new Map(), [w, h] = [390, 844]) {
  const world = load(store);
  for (const k of ['tone', 'noise', 'drone', 'bell']) world.Sfx[k] = () => {};
  const g = world.game.create({});
  g.glass = { lost: false, render: (s) => (g.seen = JSON.stringify(['under', 'over', 'shade', 'items'].map((k) => s[k]))) };
  g.gw = 12;
  g.resize(w, h);
  g.start();
  return { g, world };
}
const run = (g, n = 1) => {
  for (let i = 0; i < n; i++) g.update(1 / 60);
};
const drag = (g, m) => {
  const [x, y] = g.at(m[0]);
  g.down(x, y);
  for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
  g.up();
};
/* what is drawn now. The beads of water fly at random */
const drawn = (g) => {
  g.beads = [];
  g.paintLake();
  return JSON.parse(g.seen);
};
const near = (a, b) => Math.abs(a - b) < 1e-6;
/* the places that are marked, found again from the picture and not from what the game says: a mark is a disc in the colour of the sky's light */
const marked = (g) => {
  const u = g.u,
    { p } = g.mood(),
    amb = g.def.art.light(g.light, p, g.parts).cAmb;
  return drawn(g)[0]
    .filter((m) => m[5] === 1 && JSON.stringify(m[8]) === JSON.stringify(amb))
    .map(([x, y]) => g.spec.c.findIndex((v, i) => near(g.at(i)[1] + u * 0.28, y) && near(g.at(i)[0] - u * 0.3, x)));
};
const finish = (g, sol) => {
  for (const m of sol) {
    run(g, 40);
    drag(g, m);
  }
};
const kept = (g) => {
  for (let i = 0; i < 1500 && g.state !== 'keep'; i++) run(g);
  run(g, 90);
};
/* moves that bring the cairn to rest there */
const to = (g, place) => loaded.rules.solve(new loaded.rules.Sim(g.spec), 200000, place).sol;

module.exports = (same) => {
  const key = kinds.many(6),
    { g, world } = page(),
    last = (sol) => +sol.reduce((s, m) => (s.apply(m), s), new loaded.rules.Sim(g.spec)).way();

  /* ---------- one place, then two */
  g.start(key);
  run(g, 90);
  same('a board that was never finished has no mark', [g.rested, marked(g)], [[], []]);
  const [a, b] = kinds.elsewhere(key),
    ways = [to(g, a), to(g, b)];
  same('two ways to two places', ways.map(last), [a, b]);
  finish(g, ways[0]);
  same('the cairn that has just come to rest is not marked', [g.over, g.rested, marked(g)], [true, [], []]);
  kept(g);
  g.button('again');
  run(g, 200);
  same('played again, its place is marked', marked(g), [a]);
  let all = true;
  for (const m of ways[1]) {
    drag(g, m);
    for (let i = 0; i < 40; i++) {
      run(g);
      if (String(marked(g)) !== String(a)) all = false;
    }
  }
  same('and only that one, in every frame up to the last move', [all, g.over], [true, true]);
  let late = 0,
    many = 0;
  const thin = [];
  for (let i = 0; i < 1500 && g.state !== 'keep'; i++) {
    run(g);
    const n = marked(g),
      fade = 1 - 3 * g.mood().e;
    if (n.length && fade < 1) thin.push([fade, ...drawn(g)[0].slice(0, 2).map((m) => m[7])]);
    many = Math.max(many, n.length);
    if (g.mood().e >= 1 / 3 && n.length) late++;
  }
  same('the second place is not marked under the cairn that has just found it', many, 1);
  same('the marks are gone before the cairn stands in its picture', late, 0);
  same('they go evenly, stone and edge alike', [thin.length > 20, thin.filter(([k, p, q]) => !near(p, 0.65 * k) || !near(q, 0.4 * k))], [true, []]);
  run(g, 90);
  same('the finished picture has none', [g.rested, marked(g)], [[a], []]);
  const colours = [];
  world.world.Lake = { still: () => ({ size() {}, render: (s) => colours.push(s.under.map((m) => m[5])) }) };
  g.def.art.keep({ drawImage() {}, getTransform: () => ({ a: 1 }) }, 240, 300, g.done[key].keep);
  same('nor the saved one: only its three rings', colours, [[0, 0, 0]]);
  g.button('again');
  run(g, 200);
  const both = [a, b].sort((x, y) => x - y);
  same('played once more, both are marked', marked(g), both);

  /* ---------- they stay through whatever happens on the board */
  drag(g, ways[0][0]);
  run(g, 60);
  same('after a move', marked(g), both);
  g.undo();
  run(g, 60);
  same('after undo', marked(g), both);
  drag(g, ways[0][0]);
  g.restart();
  run(g, 60);
  same('after starting again', marked(g), both);
  g.resize(1280, 800);
  run(g, 2);
  same('in a window of another size', marked(g), both);
  g.resize(390, 844);

  /* ---------- opened again in the middle, and from the start */
  const store = new Map(),
    one = page(store).g;
  one.start(key);
  finish(one, ways[0]);
  kept(one);
  const closed = page(store).g;
  run(closed, 60);
  same('opened again on its finished picture: none', [closed.state, marked(closed)], ['keep', []]);
  closed.button('again');
  run(closed, 200);
  drag(closed, ways[1][0]);
  run(closed, 120);
  const back = page(store).g;
  run(back, 200);
  same('opened again in the middle: the same', [back.hist.length, marked(back), marked(closed)], [1, [a], [a]]);
  /* the last move is taken back while the board waits: it has been found, but the mark waits for the next time */
  finish(back, ways[1].slice(1));
  back.undoDown();
  run(back, 30);
  back.undoUp();
  run(back, 60);
  same('a last move that is taken back brings no mark', [back.over, back.done[key].ways.length, marked(back)], [false, 2, [a]]);
  same('until the board is opened again', ((q) => (run(q, 200), marked(q)))(page(store).g), both);

  /* ---------- where there is nothing to say, the picture is as it was, value for value */
  const plain = page().g,
    found = page().g,
    boards = [...g.def.path.map((e) => e.key), 'd20270104', 'd20270110', 'e3', 'e7', 'b2', 'b4'];
  let ones = 0,
    more = 0;
  for (const k of boards) {
    plain.start(k);
    const { c, ends } = plain.spec;
    /* as if it had rested wherever stones stand */
    found.done[k] = { ways: c.map((v, i) => (v ? String(i) : '')).filter(Boolean) };
    found.start(k);
    /* both clocks and both seas go on from board to board, so they are the same at every step */
    const look = () => [plain, found].map((q) => (run(q, 20), drawn(q)));
    const steps = [look()];
    drag(plain, plain.spec.sol[0]);
    drag(found, found.spec.sol[0]);
    steps.push(look());
    if (ends === 1) {
      ones++;
      same(`${k}: one place to rest, and nothing else is drawn`, steps.map(([p, q]) => JSON.stringify(p) === JSON.stringify(q)), [true, true]);
    } else {
      more++;
      const n = c.filter(Boolean).length * 2;
      same(`${k}: the marks come first, and all the rest is the same`, steps.map(([p, q]) => q[0].length - p[0].length === n && JSON.stringify([q[0].slice(n), ...q.slice(1)]) === JSON.stringify(p)), [true, true]);
    }
  }
  same('boards of both kinds were looked at', [ones > 10, more > 10], [true, true]);

  /* ---------- what a save may say */
  const says = (w, spec) => {
    const q = page().g;
    if (spec) q.specOf = () => spec;
    q.done[key] = w;
    q.start(key);
    return q.rested;
  };
  const { c, ends, ...rest } = g.spec,
    empty = c.findIndex((v) => !v);
  same('nobody has counted the places: marked', says({ ways: [String(a)] }, { c, ...rest }), [a]);
  same('counted as 0 is the same', says({ ways: [String(a)] }, { c, ...rest, ends: 0 }), [a]);
  same('one place: not marked', says({ ways: [String(a)] }, { c, ...rest, ends: 1 }), []);
  /* and the board can still be finished on such a save, and what is found then counts */
  for (const bad of [{}, { ways: null }, { ways: 'x' }]) {
    const q = page().g;
    q.done[key] = bad;
    q.start(key);
    finish(q, ways[0]);
    same(`finished on a damaged save, ${JSON.stringify(bad)}`, [q.over, q.done[key].ways], [true, [String(a)]]);
  }
  /* a film shows what everybody sees who plays the board for the first time */
  for (const opts of [{ auto: true }, { clean: true }]) {
    const q = world.game.create(opts);
    q.glass = { lost: false, render() {} };
    q.gw = 12;
    q.resize(390, 844);
    q.done[key] = { ways: [String(a), String(b)] };
    q.start(key);
    same(`${JSON.stringify(opts)}: no marks in a film`, [q.key, q.rested], [key, []]);
  }
  for (const bad of [undefined, {}, { ways: null }, { ways: 'x' }, { ways: 7 }, { ways: ['99', '-1', 'x', null, '', {}] }, { ways: [String(empty)] }]) same(`a damaged save, ${JSON.stringify(bad)}`, says(bad), []);
  same('and what is sound in it still counts', says({ ways: ['99', String(b), null, String(b)] }), [b]);

  /* ---------- where they lie: on every board with more than one place, with all its piles marked */
  for (const size of [[320, 568], [390, 844], [1280, 800]]) {
    const q = page(new Map(), size).g,
      off = [];
    for (const k of boards) {
      q.start(k);
      if (q.spec.ends === 1) continue;
      const { c } = q.spec,
        u = q.u;
      q.done[k] = { ways: c.map((v, i) => String(i)) };
      q.start(k);
      const beds = drawn(q)[0].slice(0, q.rested.length * 2);
      if (q.rested.length !== c.filter(Boolean).length) off.push(k + ' not all');
      beds.forEach(([x, y, r, squash], n) => {
        const own = q.rested[n >> 1],
          far = (i) => Math.hypot(q.at(i)[0] - x, q.at(i)[1] + u * 0.1 - y);
        if (Math.abs(r - (n % 2 ? 0.18 : 0.19) * u) > 1e-6) off.push(`${k} ${own} has another size`);
        if (x - r < q.left || x + r > q.left + q.box) off.push(`${k} ${own} outside`);
        c.forEach((v, i) => {
          /* nearer to its own place than to any other, by half as much again */
          if (i !== own && far(i) < far(own) * 1.5) off.push(`${k} ${own} could be of ${i}`);
          /* clear of the ring of every place that can be empty, with its dark edge */
          const [X, Y] = q.at(i);
          if (((X - x) / (r + u * 0.11 + 1.5)) ** 2 + ((Y + u * 0.1 - y) / (r * squash + u * 0.055 + 1.5)) ** 2 < 1) off.push(`${k} ${own} on the ring of ${i}`);
        });
        beds.forEach(([X, Y], m) => {
          if (m >> 1 !== n >> 1 && Math.hypot(X - x, (Y - y) / squash) < r * 2) off.push(`${k} two on each other`);
        });
      });
    }
    same(`${size}: every mark lies at its own place and touches no ring`, off, []);
  }

  /* ---------- the version without WebGL2 draws the same discs, on its own water a little stronger */
  {
    const q = page().g,
      discs = [];
    let shape = null;
    const own = {
      beginPath: () => (shape = null),
      ellipse: (...to) => (shape = to.slice(0, 4)),
      fill: () => shape && discs.push([...shape, ctx.globalAlpha, ctx.fillStyle]),
    };
    const ctx = new Proxy({}, { get: (t, k) => t[k] ?? own[k] ?? (() => ({ addColorStop() {} })), set: (t, k, v) => ((t[k] = v), true) });
    const flat = (found) => {
      q.done[key] = { ways: found.map(String) };
      q.start(key);
      run(q, 200);
      discs.length = 0;
      q.paint(ctx);
      const L = q.def.art.light(q.light, Math.round(q.mood().p * 24) / 24, q.parts),
        css = (c) => `rgb(${c.map((v) => Math.round(v * 255))})`;
      return discs.filter((d) => d[5] === css(L.cDeep) || d[5] === css(L.cAmb)).map((d) => [...d.slice(0, 5), d[5] === css(L.cAmb)]);
    };
    const round = (l) => l.map((d) => d.map((v) => (typeof v === 'number' ? +v.toFixed(4) : v)));
    same('the flat version, never finished', flat([]), []);
    const got = flat(both);
    const want = both.flatMap((i) => [
      [q.at(i)[0] - q.u * 0.3, q.at(i)[1] + q.u * 0.3, q.u * 0.19, q.u * 0.19 * 0.46, 0.65, false],
      [q.at(i)[0] - q.u * 0.3, q.at(i)[1] + q.u * 0.28, q.u * 0.18, q.u * 0.18 * 0.44, 0.56, true],
    ]);
    same('the flat version marks both places', round(got), round(want));
  }

  /* ---------- weaker than a ring and a number, on bright water and on dark, at every hour and on every shore, and still there */
  const lit = (c) => {
      const lin = (v) => (v <= 0.03928 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4);
      return 0.2126 * lin(c[0]) + 0.7152 * lin(c[1]) + 0.0722 * lin(c[2]);
    },
    contrast = (p, q) => ((x, y) => (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05))(lit(p), lit(q)),
    over = (under, c, a) => under.map((v, i) => v + (c[i] - v) * a);
  g.done[key] = { ways: [String(a)] };
  g.start(key);
  const [edge, top] = drawn(g)[0],
    ring = drawn(g)[0].find((m) => m[5] === 0);
  same('the two discs of a mark, and the ring of an empty place', [edge[7], top[7], ring[7]], [0.65, 0.4, 0.86]);
  for (const light of ['dawn', 'moon'])
    for (let shore = 1; shore <= 5; shore++) {
      let weak = true,
        least = 9;
      for (let hour = 0; hour <= 0.55; hour += 0.05) {
        const L = g.def.art.light(light, hour, shore);
        for (const water of [L.cMid, L.cDeep, over(L.cMid, L.cSky2, 0.5)]) {
          const stone = over(over(water, L.cDeep, edge[7]), L.cAmb, top[7]),
            mark = contrast(stone, water);
          /* on some water the stone is as bright as the water itself: there its dark edge has to show it, on dark water the stone */
          least = Math.min(least, Math.max(mark, contrast(over(water, L.cDeep, edge[7]), water)));
          /* a ring is a light line in a dark edge, see FS_MARK in lake.js */
          const dark = over(water, L.cDeep.map((v) => v * 0.7), 0.4 * ring[7]);
          if (mark > contrast(over(water, L.cSun, ring[7]), dark) * 0.75) weak = false;
        }
      }
      same(`${light}, shore ${shore}: a mark is weaker than the ring of an empty place, and not nothing`, [weak, least > 1.2], [true, true]);
    }
};

if (require.main === module) {
  let n = 0,
    bad = 0;
  module.exports((what, a, b) => {
    n++;
    if (JSON.stringify(a) === JSON.stringify(b)) return;
    bad++;
    console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
  });
  console.log(bad ? `${bad} of ${n} checks FAILED` : `all ${n} checks pass`);
  process.exitCode = bad ? 1 : 0;
}
