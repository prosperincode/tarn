'use strict';
/* node tools/make_motion.js
   Records how the web game moves, frame by frame, into data/motion.json, and now and then everything it hands to the lake
   to be drawn, into data/picture.json. The Kotlin port replays the same touches and must
   move the same way. data/motion.json also has every sound and vibration, with the frame it came in. The release, the finished
   picture and the way back to the next board are in both. data/wide.json is the same for windows wider than a phone, and for a window
   that changes its size, with the hills beside the board. Run it again after changing any timing, spring, wave or sound in
   view.js or kit.js, or any size or colour in art.js. */
const fs = require('fs'),
  path = require('path');
const load = require('./load.js'),
  loaded = load(),
  { game, outlook, seeded, Sfx, Quiet, phone, world } = loaded,
  /* each run says which kind of board it needs, and takes the first of the path that is one */
  kinds = require('./kinds.js')(loaded);
const PHONE = { w: 390, h: 844, top: 74, foot: 24 },
  D = [
    [1, 0],
    [0, 1],
    [-1, 0],
    [0, -1],
  ];
const r4 = (v) => +v.toFixed(4),
  r6 = (v) => +v.toFixed(6);
/* whether the board can still be finished is worked out between frames, and how long that takes depends on the machine. Here every
   answer comes this many frames after its question */
const ANSWER = 6;
/* boards of the recording's own, so it stays the same when the path changes. On this one, always building the tallest pile ends with 1
   and 8 stones. On p91 two piles leave quickly one after the other, and the first has a long way to go */
const OWN = {
  p90: { w: 5, h: 3, c: [1, 1, 0, 0, 0, 1, 0, 0, 0, 1, 1, 1, 1, 1, 1], sol: [[1, 2], [13, 2], [9, 1], [12, 0], [11, 2], [5, 1], [14, 2], [0, 1]], ends: 1, ring: 10 },
  p91: { w: 5, h: 6, c: [1, 1, 1, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1], sol: [[29, 2], [25, 0], [0, 0], [8, 3], [1, 0], [26, 0], [2, 0], [27, 0], [3, 1]], ends: 4, white: 2, rock: [7, 20, 14] },
};
/* screens refresh at different rates, and sometimes stall. No rate is exact, as on a real screen: 27 frames of exactly 1/60 are
   0.45 s, which is when the release starts, and then rounding would decide in which frame it does */
const DT = [() => 1 / 59.94, () => 1 / 119.9, (i) => [1 / 59.94, 1 / 90.3, 1 / 59.94, 0.05][i % 4]];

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
    /* how much of each of the five shores is in it */
    shores: s.parts,
    light: [...light, L.glow, L.disc, L.star, L.sunY].map(round),
    shade: (s.shade || []).map((m) => m.flat()),
    under: s.under.map((m) => m.flat()),
    over: s.over.map((m) => m.flat()),
    items: s.items.map((t) => [t.x, t.y, t.up, t.a, t.b, t.kind, t.seed, t.rot, ...t.c, t.touch, t.alpha, t.glow]),
  });
}

/* rested: where the cairn of this board has rested before */
function record(key, rate, script, { light = 'dawn', quiet = false, screen = PHONE, rested } = {}) {
  Quiet.matches = quiet;
  const g = game.create({});
  let seen = null;
  g.light = light;
  if (rested) g.done[key] = { ways: rested.map(String) };
  g.glass = { lost: false, render: (s) => (seen = sketch(s)) };
  const pictures = [];
  g.top = screen.top;
  g.foot = screen.foot;
  if (OWN[key]) g.specOf = (k) => OWN[k];
  let f = 0;
  const answers = [];
  g.oracle = (sim, tell) => answers.push([f + ANSWER, sim, tell]);
  g.start(key, 'test');
  g.resize(screen.w, screen.h);
  const events = [],
    frames = [],
    sounds = [];
  hear = (...a) => sounds.push([f, ...a]);
  g.start(key, 'test');
  const home = g.home,
    tall = g.piles.map((p) => r4(p.st.length ? g.seat(p.st, []) : 0));
  const does = {
    down: (x, y) => g.down(x, y),
    move: (x, y) => g.move(x, y),
    up: () => g.up(),
    undo: () => g.undo(),
    undoDown: () => g.undoDown(),
    undoUp: () => g.undoUp(),
    restart: () => g.restart(),
    next: () => g.button('next'),
    again: () => g.button('again'),
    resize: (w, h, top, foot) => {
      g.top = top;
      g.foot = foot;
      g.resize(w, h);
    },
  };
  const act = (name, ...a) => {
    a = a.map(r4);
    events.push([f, name, ...a]);
    does[name](...a);
  };
  const run = (n) => {
    for (let k = 0; k < n; k++, f++) {
      while (answers.length && answers[0][0] <= f) {
        const [, sim, tell] = answers.shift();
        tell(outlook.canFinish(sim));
      }
      g.update(DT[rate](f));
      if (f % 23 === 11) {
        /* the beads of water fly at random, so they cannot be compared */
        g.beads = [];
        g.paintLake();
        /* where the board's box begins and how wide it is, if the window is wider */
        pictures.push({ f, ...(g.left > 0 ? { box: [g.left, g.box] } : {}), ...seen });
      }
      if (f % 3) continue;
      const ht = [];
      for (let i = 57; i < g.ht.length; i += 397) ht.push(r6(g.ht[i]));
      frames.push({
        f,
        phase: g.state,
        /* how far the eye has come down, and the hour */
        mood: [g.mood().e, g.mood().p].map(r4),
        /* only on the way from one shore to another */
        ...(g.walk ? { shores: g.parts.map(r4) } : {}),
        rise: r4(g.rise),
        glow: r4(g.glowU),
        ring: r4(g.ringU),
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
  script({ g, act, run, drag, tap, sol: g.spec.sol, sol2: () => g.spec.sol });
  const end = f;
  hear = () => {};
  Quiet.matches = false;
  const stones = home.map((st) => st.map((s) => [s.id, s.kind, r6(s.s), r6(s.dx)]));
  return { key, board: OWN[key], rested, rate, light, quiet, screen, events, end, stones, tall, sounds, frames, pictures };
}
/* the last pile comes to rest, everything holds still, the release, and the finished picture for a while */
const finish = (o, tail = 60) => {
  while (o.g.state !== 'keep') o.run(3);
  o.run(tail);
};
const until = (o, state, wait) => {
  while (o.g.state !== state || o.g.stateT < wait) o.run(1);
};
const runs = [
  /* a board without pieces, from the first drag to the last, and the first move of the one after it */
  record(kinds.plain(6), 0, (o) => {
    o.run(80);
    o.sol.forEach((m) => o.drag(m));
    finish(o);
    /* the lake goes back to its first hour, and the next board comes up */
    o.act('next');
    o.run(140);
    o.drag(o.sol2()[0]);
  }),
  /* a board with moss: the mossy pile and another refuse, water is touched, and the rest is played by taps */
  record(kinds.moss(), 1, (o) => {
    const { root, c, w, h } = o.g.spec;
    /* another pile, towards a place on the board where nothing stands */
    const no = c.flatMap((v, i) => (v && i !== root ? D.map((d, k) => [i, k, (i % w) + d[0] * v, ((i / w) | 0) + d[1] * v]) : [])).find(([, , x, y]) => x >= 0 && x < w && y >= 0 && y < h && !c[y * w + x]);
    o.run(20);
    o.drag([root, 0], 30);
    o.drag(no.slice(0, 2), 30);
    o.act('down', 30, 700);
    o.act('up');
    o.sol.slice(0, 4).forEach((m) => {
      const to = o.g.sim.land(m[0], m[1]);
      o.tap(m[0], 20);
      o.tap(to, 60);
    });
  }),
  /* the last board of the path: moves made while piles are still in the air, undo in flight, start again */
  record(kinds.at(-1), 2, (o) => {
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
    /* after the path comes an endless board. A thumb on it hurries it up */
    o.act('next');
    o.run(12);
    o.act('down', ...o.g.at(o.sol2()[0][0]));
    o.run(60);
    o.act('up');
    o.run(30);
  }, { light: 'moon' }),
  /* no move left after two */
  record(kinds.trap(2), 0, (o) => {
    const [first, second] = kinds.stuck(o.g.spec, 2);
    o.run(10);
    o.drag(first);
    o.drag(second, 120);
    o.act('undo');
    o.run(40);
  }),
  /* the first board. A tap in the release: too early, then late enough to skip to the end. The same board again, on a small phone */
  record(kinds.at(0), 1, (o) => {
    o.run(150);
    o.sol.forEach((m) => o.drag(m, 80));
    until(o, 'release', 0.6);
    o.act('down', 200, 300);
    o.act('up');
    until(o, 'release', 1.3);
    o.act('down', 200, 300);
    o.act('up');
    o.run(80);
    o.act('again');
    o.run(200);
  }, { screen: { w: 320, h: 568, top: 50, foot: 0 } }),
  /* less motion, on the third board */
  record(kinds.at(2), 0, (o) => {
    o.run(10);
    o.sol.forEach((m) => o.drag(m));
    finish(o);
    o.act('next');
    o.run(30);
  }, { quiet: true, light: 'moon' }),
  /* a daily and a bonus board, on a tall phone */
  ...['d20270104', 'b2'].map((key, i) =>
    record(key, i * 2, (o) => {
      o.run(60);
      o.sol.forEach((m) => o.drag(m, 20));
      finish(o, 20);
    }, { screen: { w: 412, h: 915, top: 86, foot: 48 } }),
  ),
  /* undo held, on a board with spires, quartz and a ring: eight moves, until five are back. Let go in the middle of a glide, one tap, and
     play goes on. Then held until nothing is left, and a little longer. The second time with less motion */
  ...[false, true].map((quiet) =>
    record(kinds.rich(9), quiet ? 2 : 1, (o) => {
      const hold = (left) => {
        o.act('undoDown');
        while (o.g.hist.length > left) o.run(1);
      };
      o.run(60);
      o.sol.slice(0, 8).forEach((m, i) => o.drag(m, i < 5 ? 40 : 4));
      hold(3);
      o.run(10);
      o.act('undoUp');
      o.run(60);
      o.act('undoDown');
      o.run(8);
      o.act('undoUp');
      o.run(50);
      o.sol.slice(2, 6).forEach((m) => o.drag(m, 60));
      hold(0);
      o.run(60);
      o.act('undoUp');
      o.run(20);
      o.drag(o.sol[0]);
    }, { quiet }),
  ),
  /* undo held while a pile is still on a long way: it flies on while the move after it goes home, and then it is its own turn */
  record('p91', 0, (o) => {
    o.run(60);
    [[0, 0], [28, 2], [27, 0], [29, 2], [25, 0]].forEach((m) => o.drag(m, 70));
    o.drag([26, 3], 0);
    o.drag([8, 3], 0);
    o.act('undoDown');
    o.run(75);
    o.act('undoUp');
    o.run(60);
  }),
  /* always the tallest pile. The fifth move loses the board: the light holds, the ring comes with the sixth, and goes when the seventh
     leaves no move. Then undo is held until the board can be finished again, and the light goes on */
  record('p90', 0, (o) => {
    o.run(60);
    [[1, 2], [0, 1], [5, 1], [11, 2], [12, 0], [14, 2], [13, 2]].forEach((m) => o.drag(m, 70));
    o.run(120);
    o.act('undoDown');
    while (o.g.lostAt) o.run(1);
    o.act('undoUp');
    o.run(60);
    o.drag([9, 1]);
    o.drag([13, 2]);
    o.run(60);
  }),
  /* a board that was finished on two places. Both are marked. It is finished on a third, and only when it is
     played again is that marked too */
  record(kinds.many(6), 0, (o) => {
    o.run(80);
    o.sol.forEach((m) => o.drag(m));
    finish(o);
    o.act('again');
    o.run(140);
    o.drag(o.sol[0]);
    o.act('restart');
    o.run(40);
  }, { light: 'moon', rested: kinds.elsewhere(kinds.many(6)) }),
];
/* wider than a phone */
const TABLET = { w: 1280, h: 800, top: 74, foot: 24 },
  wide = [
    /* a tablet on its side: spires, quartz and a ring, the release, the finished picture and the next board */
    record(kinds.rich(9), 0, (o) => {
      o.run(60);
      /* beside the board nothing answers */
      o.act('down', 100, 500);
      o.act('up');
      o.sol.forEach((m, i) => o.drag(m, i % 2 ? 40 : 6));
      finish(o);
      o.act('next');
      o.run(100);
    }, { screen: TABLET }),
    /* a phone that unfolds, turns and folds again: between moves, with a pile held, in the release and on the finished picture */
    record(kinds.moss(), 1, (o) => {
      const [first, second, ...rest] = o.sol,
        size = (w, h, wait = 40) => {
          o.act('resize', w, h, 74, 24);
          o.run(wait);
        };
      o.run(60);
      o.drag(first, 80);
      size(673, 841);
      o.drag(second, 80);
      o.act('down', ...o.g.at(rest[0][0]));
      o.run(12);
      size(841, 673);
      rest.forEach((m, i) => o.drag(m, i < rest.length - 1 ? 60 : 1));
      until(o, 'release', 1.2);
      size(800, 1280);
      finish(o);
      size(390, 844);
      size(960, 480);
      o.act('next');
      o.run(80);
    }, { light: 'moon' }),
  ];
/* where the end line and its buttons stand: window, top, foot, the middle of them and how wide the buttons are */
const ends = [[320, 568], [390, 844], [673, 841], [841, 673], [800, 1280], [1280, 800], [1280, 663], [1280, 665], [700, 690], [640, 360], [639, 360], [800, 360], [915, 412], [1000, 480]].map(([w, h]) => {
  const g = game.create({});
  g.foot = 24;
  g.W = w;
  g.H = h;
  return [w, h, 24, ...g.end].map(r4);
});
/* the finished picture and the small one in the album, as handed to the hidden lake that draws them */
const picture = (light, stones, w, h, shore) => {
  let seen = null;
  world.Lake = { still: () => ({ size() {}, render: (s) => (seen = sketch(s)) }) };
  game.art.keep({ drawImage() {}, getTransform: () => ({ a: 1 }) }, w, h, { light, stones, ...(shore ? { shore } : {}) });
  return { ...seen, name: light, ...(shore ? { shore } : {}), w, h, stones: stones.map((s) => [s.id, s.kind, s.s, s.dx]) };
};
const cairn = (n, f) => [...Array(n)].map((_, i) => ({ id: (i * 11 + n) % 80, kind: f(i), s: r4(0.9 + ((i * 7) % 17) / 100), dx: r4((((i * 5) % 9) - 4) / 100) }));
const kept = [
  picture('dawn', cairn(3, () => 0), 540, 675),
  picture('moon', cairn(13, (i) => (i ? 0 : 2)), 540, 675),
  picture('dawn', cairn(9, (i) => (i === 8 ? 1 : 0)), 240, 300),
  /* one on each of the other shores */
  ...[2, 3, 4, 5].map((n) => picture(n % 2 ? 'moon' : 'dawn', cairn(4 + n, () => 0), 240, 300, n)),
];
const save = (name, data) => {
  const out = path.join(__dirname, '../data', name);
  fs.writeFileSync(out, JSON.stringify({ game: 'tarn', note: 'Made by tools/make_motion.js', ...data }));
  console.log(name, Math.round(fs.statSync(out).size / 1024) + ' KB');
};
/* the hills of all five shores, as lake.js works them out */
const lake = load.lake(seeded),
  hills = lake.ridges().map((d) => Array.from(d, r6));
save('motion.json', { answer: ANSWER, runs: runs.map(({ pictures, ...r }) => r) });
/* those beside the board: two boxes to the left, one, one to the right, two. Of each shore every sixteenth point */
const beside = [-2, -1, 1, 2].map((k) => lake.beside(k).map((d) => Array.from(d.filter((v, i) => (i >> 2) % 16 === 0), r6)));
save('wide.json', { answer: ANSWER, runs: wide, beside, ends });
/* how far the colours of shores 2 to 5 lean, in the order of Light.kt */
const leans = game.art.LEAN.slice(1).map((l) => [...['sky0', 'sky1', 'sky2', 'sun', 'mist', 'deep', 'mid', 'key', 'amb'].map((k) => l[k] || [0, 0, 0]), ...l.hill].flat());
save('picture.json', { runs: runs.map(({ key, pictures }) => ({ key, pictures })), kept, hills, leans });
console.log([...runs, ...wide].map((r) => `${r.key}: ${r.end} frames, ${r.pictures.length} pictures, ${r.sounds.length} sounds and vibrations, ends in ${r.frames.at(-1).phase}`).join('\n'));
