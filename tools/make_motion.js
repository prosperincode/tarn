'use strict';
/* node tools/make_motion.js
   Records how the web game moves, frame by frame, into data/motion.json, and now and then everything it hands to the lake
   to be drawn, into data/picture.json. The Kotlin port replays the same touches and must
   move the same way. data/motion.json also has every sound and vibration, with the frame it came in. Run it again after
   changing any timing, spring, wave or sound in view.js or kit.js, or any size or colour in art.js. */
const fs = require('fs'),
  path = require('path');
const { game, seeded, Sfx, phone } = require('./load.js')();
const W = 390,
  H = 844,
  top = 74,
  foot = 24,
  D = [
    [1, 0],
    [0, 1],
    [-1, 0],
    [0, -1],
  ];
const r4 = (v) => +v.toFixed(4),
  r6 = (v) => +v.toFixed(6);
/* screens refresh at different rates, and sometimes stall */
const DT = [() => 1 / 60, () => 1 / 120, (i) => [1 / 60, 1 / 90, 1 / 60, 0.05][i % 4]];

/* stands where the speaker and the motor would, and writes down what they are asked for:
   [timbre, pitch, level, seconds, seconds to wait], ['drone', pitches, level], ['hush', seconds] or ['buzz', ms on, ms off, ms on] */
let hear = () => {};
const TIMBRE = { 1: 'pure', '1,2.76,5.4': 'stone', '1,2': 'chord', '1,2,3': 'deep' };
Sfx.bell = (freq, vol, dur, parts, wait = 0) => {
  /* a drop and a chord have the same two partials, one shorter and quieter than the other */
  const t = parts.length === 2 && parts[1][1] === 0.18 ? 'drop' : TIMBRE[parts.map((p) => p[0])];
  if (!t) throw new Error('a new timbre: ' + JSON.stringify(parts));
  hear(t, r6(freq), vol, dur, r6(wait));
};
Sfx.tone = (freq, dur, type, vol) => hear('refuse', freq, vol, dur, 0);
Sfx.noise = (dur, vol, freq) => hear('click', freq, vol, dur, 0);
Sfx.drone = (freqs, vol) => hear('drone', freqs, vol);
Sfx.hushDrone = (s) => hear('hush', s);
phone.vibrate = (ms) => hear('buzz', ...[ms].flat());

/* stands where the lake would, and keeps what it is told to draw */
function sketch(s) {
  const round = (v) => (Array.isArray(v) ? v.map(round) : typeof v === 'number' ? r4(v) : v),
    L = s.L,
    light = ['cSky0', 'cSky1', 'cSky2', 'cSun', 'cMist', 'cDeep', 'cMid', 'cKey', 'cAmb', 'cHill'].flatMap((k) => L[k]);
  return round({
    view: [s.hy, s.e, s.phi, s.sx, s.time],
    light: [...light, L.glow, L.disc, L.star, L.sunY].map(round),
    shade: s.shade.map((m) => m.flat()),
    under: s.under.map((m) => m.flat()),
    over: s.over.map((m) => m.flat()),
    items: s.items.map((t) => [t.x, t.y, t.up, t.a, t.b, t.kind, t.seed, t.rot, ...t.c, t.touch, t.alpha, t.glow]),
  });
}

function record(key, rate, script, light = 'dawn') {
  const g = game.create({});
  let seen = null;
  g.light = light;
  g.glass = { lost: false, render: (s) => (seen = sketch(s)) };
  const pictures = [];
  g.top = top;
  g.foot = foot;
  g.start(key, 'test');
  g.resize(W, H);
  let f = 0;
  const events = [],
    frames = [],
    sounds = [],
    ending = [];
  hear = (...a) => sounds.push([f, ...a]);
  g.start(key, 'test');
  const does = {
    down: (x, y) => g.down(x, y),
    move: (x, y) => g.move(x, y),
    up: () => g.up(),
    undo: () => g.undo(),
    restart: () => g.restart(),
  };
  const act = (name, ...a) => {
    a = a.map(r4);
    events.push([f, name, ...a]);
    does[name](...a);
  };
  const run = (n) => {
    for (let k = 0; k < n; k++, f++) {
      g.update(DT[rate](f));
      if (f % 23 === 11) {
        /* the beads of water fly at random, so they cannot be compared */
        g.beads = [];
        g.paintLake();
        pictures.push({ f, ...seen });
      }
      if (f % 3) continue;
      const ht = [];
      for (let i = 57; i < g.ht.length; i += 397) ht.push(r6(g.ht[i]));
      frames.push({
        f,
        phase: g.state,
        rise: r4(g.rise),
        glow: r4(g.glowU),
        air: g.fl.map((q) => [q.k, ...g.arc(q).map(r4)]),
        piles: g.piles.filter((p) => p.st.length).map((p) => [p.i, p.st.length, r4(p.z), r4(p.q), r4(p.dx), r4(p.dy), r4(p.h)]),
        marks: g.marks.length,
        water: ht,
      });
    }
  };
  const drag = (m, wait = 40, far = 52) => {
    const [x, y] = g.at(m[0]),
      d = D[m[1]];
    act('down', x + 2, y - 3);
    run(5);
    for (let k = 1; k <= 4; k++) {
      act('move', x + 2 + (d[0] * far * k) / 4, y - 3 + (d[1] * far * k) / 4);
      run(2);
    }
    act('up');
    run(wait);
  };
  const tap = (c, wait) => {
    act('down', ...g.at(c));
    run(3);
    act('up');
    run(wait);
  };
  script({ g, act, run, drag, tap, sol: g.spec.sol });
  const end = f;
  /* the release belongs to the ending, not to a frame. Its own waits say when each part comes */
  if (g.state === 'hush') {
    hear = (...a) => ending.push(a);
    while (g.state === 'hush') g.update(1 / 60);
  }
  hear = () => {};
  const stones = g.home.map((st) => st.map((s) => [s.id, s.kind, r6(s.s), r6(s.dx)]));
  const tall = g.piles.map((p) => r4(p.st.length ? g.seat(p.st, []) : 0));
  return { key, rate, light, events, end, stones, tall, sounds, ending, frames, pictures };
}
const finish = (o) => {
  while (o.g.state === 'play') o.run(3);
  o.run(12);
};
const runs = [
  record('p6', 0, (o) => {
    o.run(80);
    o.sol.forEach((m) => o.drag(m));
    finish(o);
  }),
  /* mossy pile, taps, refused moves, water touched */
  record('p5', 1, (o) => {
    o.run(20);
    o.drag([21, 0], 30);
    o.drag([1, 3], 30);
    o.act('down', 30, 700);
    o.act('up');
    o.sol.slice(0, 4).forEach((m) => {
      const to = o.g.sim.land(m[0], m[1]);
      o.tap(m[0], 20);
      o.tap(to, 60);
    });
  }),
  /* spires, quartz and ring, moves made while piles are still in the air, undo in flight, start again */
  record('p15', 2, (o) => {
    o.run(30);
    o.act('down', ...o.g.at(o.sol[0][0]));
    o.act('up');
    o.run(40);
    o.sol.slice(0, 6).forEach((m) => o.drag(m, 2));
    for (let i = 0; i < 3; i++) {
      o.act('undo');
      o.run(7);
    }
    o.run(40);
    o.act('restart');
    o.run(40);
    o.sol.forEach((m) => o.drag(m, 4));
    o.act('undo');
    o.run(30);
    o.drag(o.sol[o.sol.length - 1], 1);
    finish(o);
  }, 'moon'),
  /* no move left */
  record('p1', 0, (o) => {
    o.run(10);
    o.drag([2, 2]);
    o.drag([0, 0], 120);
    o.act('undo');
    o.run(40);
  }),
];
const save = (name, data) => {
  const out = path.join(__dirname, '../data', name);
  fs.writeFileSync(out, JSON.stringify({ game: 'tarn', note: 'Made by tools/make_motion.js', ...data }));
  console.log(name, Math.round(fs.statSync(out).size / 1024) + ' KB');
};
/* the hills, as lake.js works them out. It is given a graphics chip that only remembers the last picture it was sent */
let hills = null;
const chip = new Proxy(
    {},
    { get: (t, k) => (k === 'texImage2D' ? (...a) => (hills = a[8]) : k === 'getProgramParameter' ? (p, q) => (q === 'LINK' ? true : 0) : k === 'LINK_STATUS' ? 'LINK' : () => ({})) },
  ),
  Lake = new Function('seeded', 'TAU', 'hexRgb', fs.readFileSync(path.join(__dirname, '../game/js/lake.js'), 'utf8') + ';return Lake;')(seeded, Math.PI * 2, () => [0, 0, 0]);
const cv = { addEventListener() {}, getContext: () => chip };
Lake.on(cv).shore(0);
save('motion.json', { screen: { w: W, h: H, top, foot }, runs: runs.map(({ pictures, ...r }) => r) });
save('picture.json', { runs: runs.map(({ key, pictures }) => ({ key, pictures })), hills: Array.from(hills, r6) });
console.log(runs.map((r) => `${r.key}: ${r.end} frames, ${r.pictures.length} pictures, ${r.sounds.length} sounds and vibrations, ends in ${r.frames.at(-1).phase}`).join('\n'));
