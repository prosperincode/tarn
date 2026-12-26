'use strict';
/* What the three calm games share on top of core.js. From the Smash lab's kit: seeded(), the Show base class and its thumb.
   Rebuilt for calm: undo is free and endless, every move is saved, there is no losing, and finishing leaves a picture instead of a score card. */

/* seeded random, so a board is the same every time and a bot run can be repeated */
function seeded(seed) {
  let s = (seed * 2654435761) >>> 0 || 1;
  const f = () => {
    s ^= s << 13;
    s >>>= 0;
    s ^= s >>> 17;
    s ^= s << 5;
    s >>>= 0;
    return s / 4294967296;
  };
  for (let i = 0; i < 5; i++) f();
  const r = (a = 1, b) => (b === undefined ? f() * a : a + f() * (b - a));
  r.int = (a, b) => Math.floor(r(a, b));
  r.pick = (arr) => arr[Math.floor(f() * arr.length)];
  r.shuffle = (a) => {
    for (let i = a.length - 1; i > 0; i--) {
      const j = Math.floor(f() * (i + 1));
      [a[i], a[j]] = [a[j], a[i]];
    }
    return a;
  };
  return r;
}

/* the four experiments. Each switch changes one thing in all three games */
const Prefs = Object.assign({ sign: true, honest: true, snap: false, long: false }, Store.get('prefs', {}));
function setPref(k, v) {
  Prefs[k] = v;
  Store.set('prefs', Prefs);
  if (k === 'snap') Sfx.snap = v;
}
Sfx.snap = Prefs.snap;
const Quiet = (() => {
  try {
    return matchMedia('(prefers-reduced-motion: reduce)');
  } catch (e) {
    return { matches: false };
  }
})();
const today = () => {
  const d = new Date();
  return d.getFullYear() * 10000 + (d.getMonth() + 1) * 100 + d.getDate();
};

/* hidden play log: one line per sitting with a board. Triple-tap a game's name to read and copy it */
const Log = {
  list: [],
  cur: null,
  /* what is stored. A sitting that nobody closed, because the phone ended the page, gets its line now */
  read() {
    const lines = (k) => [Store.get(k, [])].filter(Array.isArray).flat();
    this.list = [...lines('log'), ...lines('sitting')].slice(-400);
    this.store();
  },
  store() {
    Store.set('log', this.list);
    Store.set('sitting', []);
  },
  open(g, key, asked) {
    this.shut('left');
    this.cur = {
      g,
      b: key,
      at: new Date().toISOString().slice(0, 19),
      t0: performance.now(),
      first: null,
      solve: null,
      moves: 0,
      undos: 0,
      holds: 0,
      refused: 0,
      drag: 0,
      tap: 0,
      end: null,
      asked,
      sign: Prefs.sign,
      honest: Prefs.honest,
      snap: Prefs.snap,
      long: Prefs.long,
    };
  },
  move(how) {
    const c = this.cur;
    if (!c) return;
    c.moves++;
    if (c.first === null) c.first = Math.round(performance.now() - c.t0);
    if (how) c[how]++;
    this.keep();
  },
  mark(k) {
    if (!this.cur) return;
    this.cur[k]++;
    this.keep();
  },
  solved() {
    const c = this.cur;
    if (!c || c.solve !== null) return;
    c.solve = Math.round(performance.now() - c.t0);
    this.keep();
  },
  shut(how) {
    const c = this.cur;
    if (!c) return;
    this.cur = null;
    this.end(c, how);
    if (this.counts(c)) {
      this.list.push(c);
      if (this.list.length > 400) this.list.shift();
    }
    this.store();
  },
  end(c, how) {
    c.end = c.solve !== null ? 'solved' : how;
    c.secs = Math.round((performance.now() - c.t0) / 1000);
    delete c.t0;
    return c;
  },
  counts: (c) => c.moves > 0 || c.secs > 3,
  /* the sitting that goes on, as it stands now */
  going() {
    return this.cur ? [this.end({ ...this.cur }, 'open')] : [];
  },
  /* the sitting is written down as it stands, at every move and when the page is hidden: the phone may end a page without another word.
     It has a key of its own, so that a long log need not be written again each time */
  keep() {
    Store.set('sitting', this.going().filter(this.counts));
  },
  /* forgets everything. The sitting that goes on begins anew, unless its board is finished */
  wipe() {
    const c = this.cur;
    this.list = [];
    this.cur = null;
    this.store();
    if (c && c.solve === null) this.open(c.g, c.b, c.asked);
  },
  text() {
    return JSON.stringify({
      lab: 'calm-1',
      screen: [innerWidth, innerHeight, window.devicePixelRatio],
      ua: navigator.userAgent,
      boards: this.list.concat(this.going()),
    });
  },
};
Log.read();

/* undo, in seconds and px: held this long it goes on by itself, taking back a move this often, until the thumb is this far off the button */
const UNDO = { hold: 0.35, step: 0.22, off: 24 };
/* whether the board can still be finished. wait: how long the light waits for the answer to a move, in seconds. work: how long a frame
   may look for it, in ms. The ring round undo comes in `come` seconds and goes in `go` */
const HOPE = { wait: 0.5, work: 3, come: 0.6, go: 0.3 };
/* how long a frame may work on the next board while the finished picture stands, in ms */
const AHEAD = 4;
/* the board and everything that belongs to it stands in a box in the middle, never wider than this, in px. The lake fills the window */
const BOX = 520;
/* in a window lower than this the finished cairn, the end line and the buttons have no room under one another. If it is at least so wide, and
   wider than high, the line and the buttons stand beside the cairn, this far from the edge */
const LOW = { high: 640, wide: 640, off: 22 };
/* ---------- the base class every game view extends ----------
   A game supplies: sim (rules, no drawing), question(sim), making(kind, n, goOn), whole(board), setup(), sync(), press/drag/release, paint(ctx), gesture(move), keepData(), releaseT, noteLine() */
class Show {
  constructor(def, opts) {
    this.def = def;
    this.id = def.id;
    this.auto = !!opts.auto;
    this.clean = !!opts.clean || this.auto;
    this.light = Store.get(def.saves + '.light', def.lights[0]);
    this.done = Store.get(def.saves + '.done', {});
    this.W = 360;
    this.H = 640;
    this.btns = [];
    this.time = 0;
    this.state = 'play';
    this.stateT = 0;
    this.idle = 0;
    this.hist = [];
    this.phrase = [];
    this.glowU = 0;
    this.ringU = 0;
    this.sure = 0; /* after this many moves the board could still be finished, as far as anybody can tell */
    this.lostAt = 0; /* how many moves had been made when it could first not be finished any more, or 0. Never saved */
    this.vain = false; /* the player went on after that, and has not come back to a board that can be finished */
    this.sent = []; /* when each move was made */
    this.rested = []; /* the places marked on this board, see restedOn() */
    this.asked = 0; /* the position that is being looked at, by its number of moves, or 0 */
    this.work = null;
    this.ahead = null; /* the next board while it is made, or when it is there: key, work, spec */
    this.undoing = null; /* while undo is pressed: t, how long, and n, how many moves it has taken back */
    this.kept = null;
    this.taps = 0;
  }
  resize(W, H) {
    /* the lake's own change of sharpness comes this way too, with the same size */
    if (W !== this.W || H !== this.H) this.cancel();
    this.W = W;
    this.H = H;
    this.kept = null;
    if (this.spec) this.layout();
  }
  /* the board's box: how wide it is, and where it begins */
  get box() {
    return Math.min(this.W, BOX);
  }
  get left() {
    return (this.W - this.box) / 2;
  }
  /* where the end line and its buttons stand: the middle of the line, and how wide the buttons are together */
  get end() {
    const { W, H } = this;
    if (W <= H || W < LOW.wide || H - (this.foot || 0) >= LOW.high) return [W / 2, Math.min(W - 44, 330)];
    const w = Math.min(330, W / 2 - 90);
    return [W - LOW.off - w / 2, w];
  }
  /* where a board stands on the path, from 0, or -1. Its key does not say */
  place(key) {
    return this.def.path.findIndex((e) => e.key === key);
  }
  /* boards: p101 is on the path, which is a list in levels.js, d20261222 is a day, e5 is the fifth endless board, b7 a bonus board */
  specOf(key) {
    if (key[0] === 'p') return this.def.path[this.place(key)].board;
    return this.def.make(key[0], +key.slice(1));
  }
  /* the board to open. Making one can take a while, so the one that is open, the one that was saved and the one that was made ahead are
     used as they are */
  take(key, saved) {
    if (key[0] === 'p') return this.specOf(key);
    if (key === this.key) return this.spec;
    if (saved && this.def.whole(saved)) return saved;
    if (this.ahead && this.ahead.key === key) return this.build(Infinity);
    return this.specOf(key);
  }
  /* opening the board with this key makes nothing */
  ready(key) {
    return key[0] === 'p' || key === this.key || !!(this.ahead && this.ahead.key === key && this.ahead.spec);
  }
  /* works for so many ms on a board that will be opened, the one of Next or one the player asked for. True when it is there. Only one is
     made at a time: another key drops the one before */
  foresee(key = this.after(this.key), ms = AHEAD) {
    if (this.ready(key)) return true;
    if (!this.ahead || this.ahead.key !== key) {
      const a = { key, end: 0, spec: null };
      a.work = this.def.making(key[0], +key.slice(1), () => performance.now() < a.end);
      this.ahead = a;
    }
    return !!this.build(ms);
  }
  /* goes on with it for so many ms, and returns it when it is there */
  build(ms) {
    const a = this.ahead;
    a.end = performance.now() + ms;
    if (!a.spec) a.spec = a.work.next().value || null;
    return a.spec;
  }
  /* a board with this key exists. A save may name one that does not */
  known(key) {
    return /^[deb]\d+$/.test(key) || this.place(key) >= 0;
  }
  /* the last pile has been sent: the board is finished, though it may still be landing. Worked out from the moves, never stored */
  get over() {
    return this.sim.solved();
  }
  /* without a key: the saved board at the same move, or on its finished picture if the moves finish it */
  start(key, asked = 'menu') {
    let hist = [],
      saved = null;
    if (!key) {
      const now = Store.get(this.def.saves + '.now', null);
      key = this.def.path[0].key;
      if (this.auto) key = this.def.hero;
      else if (now && this.known(now.key)) {
        key = now.key;
        if (Array.isArray(now.hist)) hist = now.hist;
        saved = now.board;
        asked = 'resume';
      }
    }
    this.undoing = null;
    this.spec = this.take(key, saved);
    this.key = key;
    this.rested = this.restedOn();
    this.ahead = null;
    this.sim = new this.def.Sim(this.spec);
    this.hist = [];
    this.phrase = [];
    for (const h of hist) {
      /* a damaged save may hold anything */
      const m = this.sim.moves().find((q) => String(q) === String(h));
      if (!m) break;
      this.sim.apply(m);
      this.hist.push(m);
      this.phrase.push(this.sim.note);
    }
    /* a clean screen has no buttons to leave a finished picture with */
    if (this.clean && this.over) return this.start(this.after(key), 'next');
    /* a finished picture that comes back has its buttons at once */
    this.state = this.over ? 'keep' : 'play';
    this.stateT = this.over ? 1.3 : 0;
    this.idle = 0;
    this.kept = null;
    this.stuck = this.hist.length > 0 && this.sim.stuck();
    this.gest = null;
    this.wait = 0.9;
    this.ringU = this.sure = this.lostAt = this.asked = 0;
    this.vain = false;
    this.work = null;
    this.sent = this.hist.map(() => this.time);
    this.layout();
    this.setup();
    this.sync(true);
    this.wonder();
    if (!this.auto) {
      /* looking at a finished picture again is not a sitting with a board. It was counted when it was finished */
      if (!this.over) Log.open(this.id, key, asked);
      else if (!this.done[key]) this.record();
      if (key[0] === 'b') Store.set(this.def.saves + '.bonus', Math.max(this.opened, +key.slice(1)));
      this.save();
    }
  }
  /* the places where the cairn of this board has rested, to be marked when it is played again. Asked once, when it opens, so that none comes
     while it is played. Where it can only rest in one place a mark would say nothing. A pile only lands on stones, so it never rests where
     none stood at first: that comes from a damaged save. A film shows the board as it is for everybody, without them */
  restedOn() {
    const { c, ends } = this.spec,
      { ways } = this.done[this.key] || {};
    return this.clean || ends === 1 || !Array.isArray(ways) ? [] : [...c.keys()].filter((i) => c[i] && ways.includes(String(i)));
  }
  after(key) {
    if (key[0] === 'p') {
      const next = this.def.path[this.place(key) + 1];
      return next ? next.key : 'e1';
    }
    if (key[0] === 'd') return this.nextPath();
    return key[0] + (+key.slice(1) + 1);
  }
  /* the first board of the path that is not finished, in the order of the list */
  nextPath() {
    const next = this.def.path.find((e) => !this.done[e.key]);
    return next ? next.key : 'e' + (Store.get(this.def.saves + '.far', 0) + 1);
  }
  /* the highest bonus board that was ever opened */
  get opened() {
    return Store.get(this.def.saves + '.bonus', 0);
  }
  /* the path as the boards sheet shows it. A tile says how far along its shore a board stands. The names only say what a shore is about,
     until the owner chooses others. open: the player has come this far, to the board after the furthest finished one or by opening one
     there. The others show their name until they are asked for more. Kotlin has the same in Album.kt */
  get shores() {
    const path = this.def.path,
      far = path.reduce((a, e, i) => (this.done[e.key] ? Math.min(i + 1, path.length - 1) : a), 0),
      here = Math.max(far, this.place(this.key));
    return [...new Set(path.map((e) => e.shore))].map((n) => {
      const name = ['Open water', 'Moss', 'Spires', 'Quartz', 'The ring'][n - 1] || `Shore ${n}`;
      return {
        name,
        open: path.findIndex((e) => e.shore === n) <= here,
        tiles: path.filter((e) => e.shore === n).map((e, i) => ({ key: e.key, label: String(i + 1), say: `${name}, ${i + 1}` })),
      };
    });
  }
  /* what a screen reader adds to the name of a finished board. How many places there are is only said of the path, where it is known without
     making the board */
  found(key) {
    const d = this.done[key];
    if (!d) return '';
    const n = Math.max(1, (d.ways || []).length),
      all = this.place(key) < 0 ? 0 : this.def.path[this.place(key)].board.ends;
    if (!all) return `, finished, ${n} resting place${n > 1 ? 's' : ''} found`;
    return n >= all ? ', finished, every resting place found' : `, finished, ${n} of ${all} resting places found`;
  }
  /* over is only a note for whoever reads the storage: start() works it out again. A made board is saved whole, so that opening the game
     never has to make it */
  save() {
    if (this.auto) return;
    const now = { key: this.key, hist: this.hist, over: this.over };
    if (this.key[0] !== 'p') now.board = this.spec;
    Store.set(this.def.saves + '.now', now);
  }
  restart() {
    this.undoing = null;
    if (this.state === 'play' && this.hist.length) {
      while (this.hist.length) {
        this.hist.pop();
        this.phrase.pop();
      }
      this.rebuild();
    } else if (this.state !== 'play') this.start(this.key, 'again');
  }
  rebuild() {
    this.sim = new this.def.Sim(this.spec);
    for (const m of this.hist) this.sim.apply(m);
    this.stuck = false;
    this.sync(false);
    this.save();
    const n = this.hist.length;
    this.sent.length = n;
    this.sure = Math.min(this.sure, n);
    if (this.asked > n) {
      this.asked = 0;
      this.work = null;
    }
    if (this.lostAt > n) {
      this.lostAt = 0;
      this.vain = false;
    }
    this.wonder();
  }
  /* ---------- can it still be finished? The rules never wait for the answer, and a late one changes nothing but the light ---------- */
  /* asks about the first position nobody has looked at. Nothing is asked about a lost board, because it stays lost, or a finished one */
  wonder() {
    const n = this.sure + 1;
    if (this.lostAt || this.over || n > this.hist.length || n === this.asked) return;
    this.asked = n;
    const key = this.key,
      hist = this.hist.slice(0, n),
      sim = new this.def.Sim(this.spec);
    for (const m of hist) sim.apply(m);
    this.oracle(sim, (can) => this.hear(key, hist, can));
  }
  /* looks for the answer between frames. A newer question takes the place of the one before */
  oracle(sim, tell) {
    this.work = { q: this.def.question(sim), tell };
  }
  think() {
    const end = performance.now() + HOPE.work;
    /* 256 positions whatever the time, so that a slow phone gets there too */
    let least = 4;
    const goOn = () => least-- > 0 || performance.now() < end;
    while (this.work && !this.over) {
      const { q, tell } = this.work;
      q.on(goOn);
      if (!q.over) return;
      this.work = null;
      tell(q.answer().can);
    }
  }
  /* can: true, false, or null for not known, which counts as true. An answer about moves that have changed is thrown away */
  hear(key, hist, can) {
    const n = hist.length;
    if (this.lostAt || key !== this.key || n !== this.sure + 1 || n > this.hist.length || hist.some((m, i) => String(m) !== String(this.hist[i]))) return;
    if (can === false) {
      this.lostAt = n;
      this.vain = this.hist.length > n;
    } else this.sure = n;
    this.wonder();
  }
  /* how many moves the light may count: those after which the board can still be finished, and those that have waited too long for an answer */
  lit() {
    const n = this.hist.length;
    if (this.over || !Prefs.honest) return n;
    if (this.lostAt) return this.lostAt - 1;
    let k = this.sure;
    while (k < n && this.time - this.sent[k] >= HOPE.wait) k++;
    return k;
  }
  /* one move at once, for a key. Not while the button is pressed */
  undo() {
    if (!this.undoing) this.takeBack();
  }
  /* the button. A tap takes back one move when it is let go. Held, it takes back one after the other until it is let go */
  undoDown() {
    if (this.undoing || this.holding || this.state !== 'play' || !this.hist.length) return;
    this.undoing = { t: 0, n: 0 };
  }
  undoUp() {
    const h = this.undoing;
    this.undoing = null;
    if (h && !h.n) this.takeBack();
  }
  /* on the game's own clock, so it waits when the game does */
  rewind(dt) {
    const h = this.undoing;
    if (!h) return;
    h.t += dt;
    const late = h.t - UNDO.hold - h.n * UNDO.step;
    if (late < 0) return;
    if (!h.n++) Log.mark('holds');
    this.takeBack(h.n, late);
    if (!this.hist.length) this.undoing = null;
  }
  /* nth: which move of a rewind this is, or 0 for a single one */
  takeBack(nth = 0) {
    if (this.state !== 'play' || !this.hist.length) return;
    this.hist.pop();
    this.phrase.pop();
    Log.mark('undos');
    this.idle = 0;
    this.rebuild();
    /* a rewind gets softer, down to half */
    this.def.tick(0.5 * Math.max(0.5, Math.pow(0.9, Math.max(0, nth - 1))));
    buzz(6);
  }
  /* every game calls this once per move, the moment the thumb lets go */
  commit(m, how) {
    this.sim.apply(m);
    this.hist.push(m);
    this.phrase.push(this.sim.note);
    this.sent.push(this.time);
    if (this.lostAt) this.vain = true;
    this.idle = 0;
    if (!this.auto) Log.move(how);
    if (this.over) {
      if (!this.auto) {
        Log.solved();
        this.record();
      }
    } else this.stuck = this.sim.stuck();
    this.save();
    this.wonder();
  }
  record() {
    const d = this.done[this.key] || {},
      w = this.sim.way();
    if (!Array.isArray(d.ways)) d.ways = []; /* or a damaged save */
    d.fresh = !d.ways.includes(w);
    if (d.fresh) d.ways.push(w);
    d.keep = this.keepData();
    d.best = this.sim.merit ? Math.max(d.best || 0, this.sim.merit()) : 0;
    this.done[this.key] = d;
    Store.set(this.def.saves + '.done', this.done);
    if (this.key[0] === 'e') Store.set(this.def.saves + '.far', Math.max(Store.get(this.def.saves + '.far', 0), +this.key.slice(1)));
  }
  /* the board is finished and has come to rest: hold still, then let go */
  hush() {
    if (this.state !== 'play') return;
    this.state = 'hush';
    this.stateT = 0;
    Sfx.hushDrone(0.5);
  }
  update(dt) {
    this.time += dt;
    this.stateT += dt;
    this.idle += dt;
    if (this.state === 'hush' && this.stateT > (Quiet.matches ? 0.3 : 0.45)) {
      this.state = 'release';
      this.stateT = 0;
      this.letGo();
      buzz([12, 60, 18]);
    }
    if (this.state === 'release' && this.stateT > this.releaseT) {
      this.state = 'keep';
      this.stateT = 0;
    }
    this.think();
    if (this.state === 'keep' && !this.clean) this.foresee();
    this.glowU += ((this.stuck && Prefs.sign ? 1 : 0) - this.glowU) * Math.min(1, dt * 2.5);
    this.ringU = clamp(this.ringU + (this.vain && !this.stuck && Prefs.honest ? dt / HOPE.come : -dt / HOPE.go), 0, 1);
    if (this.auto) this.bot(dt);
    this.tick(dt);
    this.rewind(dt);
    /* a finished board waits while undo is pressed, so whoever pressed it in time gets the move back */
    if (this.state === 'play' && this.over && !this.undoing && this.settled()) this.hush();
  }
  /* film mode: play the stored answer through the same press, drag and release a thumb would use */
  bot(dt) {
    if (this.state === 'keep' && this.stateT > 2.4) {
      const { path } = this.def;
      this.start(this.key[0] === 'p' ? path[(this.place(this.key) + 1) % path.length].key : this.after(this.key));
      return;
    }
    if (this.state !== 'play' || this.over) {
      if (this.gest) {
        this.gest = null;
        this.release();
      }
      return;
    }
    this.wait -= dt;
    if (this.wait > 0) return;
    if (!this.gest) {
      const m = this.spec.sol[this.hist.length];
      if (!m) return;
      this.gest = { p: this.gesture(m), t: 0, on: false };
    }
    const g = this.gest,
      P = g.p;
    g.t += dt;
    const end = P[P.length - 1][2];
    let i = 0;
    while (i < P.length - 2 && P[i + 1][2] < g.t) i++;
    const a = P[i],
      b = P[i + 1],
      q = Ease.inOut(clamp((g.t - a[2]) / Math.max(0.01, b[2] - a[2]), 0, 1)),
      x = lerp(a[0], b[0], q),
      y = lerp(a[1], b[1], q);
    g.x = x;
    g.y = y;
    if (!g.on) {
      g.on = true;
      this.press(P[0][0], P[0][1]);
    } else this.drag(x, y);
    if (g.t >= end) {
      const n = this.hist.length;
      this.release();
      this.gest = null;
      this.wait = this.hist.length > n ? this.pace || 0.75 : 0.4;
    }
  }
  /* the first two boards of the path show the next stroke with a ghost thumb after a short wait, and never insist */
  get hints() {
    return this.key === this.def.path[0].key || this.key === this.def.path[1].key;
  }
  hint(ctx) {
    if (
      this.clean ||
      this.state !== 'play' ||
      this.over ||
      !this.hints ||
      this.idle < (this.hist.length ? 3.2 : 1.1) ||
      this.holding
    )
      return;
    const s = this.spec.sol,
      n = this.hist.length;
    if (this.hist.some((m, i) => String(m) !== String(s[i])) || !s[n]) return;
    const P = this.gesture(s[n]),
      end = P[P.length - 1][2],
      t = (this.idle * 0.8) % (end + 1.1),
      k = Math.min(1, t * 4) * (1 - clamp((t - end) / 0.5, 0, 1));
    if (t > end + 0.5) return;
    let i = 0;
    while (i < P.length - 2 && P[i + 1][2] < t) i++;
    const a = P[i],
      b = P[i + 1],
      q = Ease.inOut(clamp((t - a[2]) / Math.max(0.01, b[2] - a[2]), 0, 1));
    this.hand(ctx, lerp(a[0], b[0], q), lerp(a[1], b[1], q), t < end, 0.85 * k);
  }
  inside(x) {
    return x >= this.left && x <= this.left + this.box;
  }
  /* a hand that only holds the device, beside the board, is not one that plays */
  near(x, y) {
    return this.inside(x) || UI.hit(this.btns, x, y) !== null;
  }
  down(x, y) {
    if (this.undoing) return;
    const id = UI.hit(this.btns, x, y);
    if (id === 'undo') {
      this.undoDown();
      return;
    }
    if (id) {
      this.button(id);
      return;
    }
    if (this.auto || !this.inside(x)) return;
    this.idle = 0;
    if (this.state === 'keep') return;
    if (this.state === 'release') {
      if (this.stateT > 1.2 && this.hist.length) this.stateT = Math.max(this.stateT, this.releaseT);
      return;
    }
    if (this.state === 'play' && !this.over) {
      this.holding = true;
      this.press(x, y);
    }
  }
  move(x, y) {
    if (this.undoing) {
      const b = this.btns.find((q) => q.id === 'undo');
      if (b && Math.max(b.x - x, x - b.x - b.w, b.y - y, y - b.y - b.h) >= UNDO.off) this.undoing = null;
      return;
    }
    if (this.auto || !this.holding) return;
    this.idle = 0;
    this.drag(x, y);
  }
  up() {
    if (this.undoing) {
      this.undoUp();
      return;
    }
    if (this.auto || !this.holding) return;
    this.holding = false;
    this.idle = 0;
    this.release();
  }
  /* the touch was taken away, so it is neither a move nor an undo */
  cancel() {
    this.undoing = null;
    if (!this.holding) return;
    this.holding = false;
    this.putDown();
  }
  button(id) {
    Sfx.unlock();
    if (id === 'next') this.start(this.after(this.key), 'next');
    else if (id === 'again') this.start(this.key, 'again');
    else if (id === 'pic' && this.onPicture) this.onPicture(this.done[this.key] ? this.done[this.key].keep : this.keepData());
  }
  press() {}
  drag() {}
  release() {}
  putDown() {}
  settled() {
    return true;
  }
  letGo() {}
  /* the page is hidden or closed, or another game takes its place */
  leave() {
    this.cancel();
    this.save();
  }
  dispose() {
    this.leave();
    Log.shut('left');
    Sfx.hushDrone(0.4);
  }
  draw(ctx) {
    this.btns.length = 0;
    ctx.globalAlpha = 1;
    ctx.globalCompositeOperation = 'source-over';
    this.paint(ctx);
    ctx.globalAlpha = 1;
    ctx.globalCompositeOperation = 'source-over';
    this.hint(ctx);
    if (this.auto && this.gest) this.hand(ctx, this.gest.x, this.gest.y, true, 0.9);
    if (this.clean) return;
    this.bottom(ctx);
  }
  /* one quiet control while playing: undo, under the thumb. A thin ring stands round it when the player goes on after the board
     was lost, and it warms when no move is left */
  bottom(ctx) {
    const W = this.W,
      H = this.H - (this.foot || 0),
      A = this.def.art.LIGHTS[this.light],
      ink = A.ui || A.ink;
    if (this.state === 'play') {
      const x = this.def.undoX ? this.def.undoX(this) : W / 2,
        y = H - 46,
        r = 25,
        n = this.hist.length,
        a = n ? 0.82 : 0.24,
        g = this.glowU * (0.7 + 0.3 * Math.sin(this.time * 2.2));
      if (g > 0.02) {
        const q = ctx.createRadialGradient(x, y, r * 0.6, x, y, r * 2.6);
        q.addColorStop(0, rgba(ink, 0.5 * g));
        q.addColorStop(1, rgba(ink, 0));
        ctx.fillStyle = q;
        ctx.fillRect(x - r * 3, y - r * 3, r * 6, r * 6);
      }
      ctx.fillStyle = rgba(this.def.plate, 0.34);
      ctx.beginPath();
      ctx.arc(x, y, r, 0, TAU);
      ctx.fill();
      ctx.strokeStyle = ink;
      if (this.ringU > 0) {
        ctx.globalAlpha = 0.55 * this.ringU;
        ctx.lineWidth = 1.5;
        ctx.beginPath();
        ctx.arc(x, y, r + 5, 0, TAU);
        ctx.stroke();
      }
      ctx.globalAlpha = a;
      ctx.lineWidth = 2.1;
      ctx.lineCap = 'round';
      ctx.lineJoin = 'round';
      ctx.beginPath();
      ctx.arc(x + 0.5, y + 1.5, 8.5, -Math.PI * 0.86, Math.PI * 0.62);
      ctx.stroke();
      ctx.beginPath();
      ctx.moveTo(x - 8.6, y - 9.5);
      ctx.lineTo(x - 8, y - 2.6);
      ctx.lineTo(x - 1.2, y - 3.4);
      ctx.stroke();
      ctx.globalAlpha = 1;
      if (n) this.btns.push({ id: 'undo', x: x - 30, y: y - 30, w: 60, h: 60 });
    } else if (this.state === 'keep') {
      const t = Ease.outCubic(clamp((this.stateT - 0.35) / 0.8, 0, 1));
      if (t <= 0) return;
      ctx.globalAlpha = t;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.font = font(19, 400);
      const line = this.line(),
        [m, w] = this.end,
        x = m - w / 2,
        y = H - 98,
        o = { bg: rgba(ink, 0.94), fg: this.def.plate, size: 19 },
        q = { bg: rgba(this.def.plate, 0.45), fg: ink, size: 17 },
        s = (w - 16) / 3;
      this.shade(ctx, m, H - 128, ctx.measureText(line).width);
      ctx.fillStyle = ink;
      ctx.fillText(line, m, H - 128);
      UI.button(ctx, this.btns, 'again', 'Again', x, y, s, 52, q);
      UI.button(ctx, this.btns, 'next', 'Next', x + s + 8, y, s, 52, o);
      UI.button(ctx, this.btns, 'pic', 'Picture', x + (s + 8) * 2, y, s, 52, q);
      ctx.globalAlpha = 1;
    }
  }
  line() {
    return '';
  }
  /* what lies behind the end line, so that it can be read over the sun's path */
  shade() {}
  /* a thumb, for the wordless hint and for self-play recordings */
  hand(ctx, x, y, down, a = 1) {
    ctx.save();
    ctx.globalAlpha = a;
    ctx.translate(x, y);
    const s = down ? 0.92 : 1.06;
    ctx.scale(s, s);
    if (down) {
      ctx.fillStyle = 'rgba(255,255,255,0.26)';
      ctx.beginPath();
      ctx.arc(0, 0, 25, 0, TAU);
      ctx.fill();
    }
    ctx.rotate(-0.35);
    ctx.fillStyle = 'rgba(0,0,0,0.2)';
    rr(ctx, -9, -8, 25, 64, 12);
    ctx.fill();
    ctx.fillStyle = '#fff';
    rr(ctx, -12, -12, 24, 62, 12);
    ctx.fill();
    ctx.fillStyle = 'rgba(0,0,0,0.10)';
    rr(ctx, -7, -8, 14, 15, 7);
    ctx.fill();
    ctx.restore();
  }
}
