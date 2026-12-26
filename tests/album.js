'use strict';
/* node tests/album.js, or as part of node tests/run.js
   The boards sheet and the pages behind it: every finished board can be found again, any past day can be played and none after today, and
   nothing counts what is missing. The pages are read as HTML. What shell.js does with them needs a browser. */
const load = require('../tools/load.js');

/* a page on which these boards are finished: a list of keys, or keys with the places their cairns rested on */
function page(done = {}, more = {}) {
  if (Array.isArray(done)) done = Object.fromEntries(done.map((k) => [k, ['1']]));
  const store = new Map([['calm.tarn2.done', JSON.stringify(Object.fromEntries(Object.entries(done).map(([k, ways]) => [k, { ways, keep: { stones: [] } }])))]]);
  for (const [k, v] of Object.entries(more)) store.set('calm.tarn2.' + k, JSON.stringify(v));
  const w = load(store),
    g = w.game.create({});
  for (const k of ['bell', 'tone', 'noise', 'drone']) w.Sfx[k] = () => {};
  g.glass = { lost: false, render() {} };
  g.gw = 12;
  g.resize(390, 844);
  g.start();
  return { ...w, g, store, at: (now) => w.album.of(g, now) };
}
const TODAY = 20261226;
/* the tiles of a page: key, label, what a screen reader says, whether it has a picture */
const tiles = (html) =>
  [...html.matchAll(/<button data-b="(\w+)"(?: class="[^"]*")?(?: aria-label="([^"]*)")?>(.*?)<\/button>/g)].map(([, key, say, inner]) => ({ key, say, label: inner.replace(/<[^>]*>/g, ''), picture: inner.includes('<canvas') }));
const keys = (html) => tiles(html).map((t) => t.key);
const text = (html) => html.replace(/<[^>]*>/g, ' ').replace(/\s+/g, ' ');
/* the day of the week by sums of its own, 1 for Monday to 7 for Sunday */
const weekday = (day) => {
  const y = Math.floor(day / 10000) - (Math.floor(day / 100) % 100 < 3 ? 1 : 0),
    m = ((Math.floor(day / 100) % 100) + 9) % 12;
  return ((Math.floor((13 * m + 2) / 5) + (day % 100) + y + Math.floor(y / 4) - Math.floor(y / 100) + Math.floor(y / 400) + 1) % 7) + 1;
};
const long = (y, m) => (m === 2 ? (y % 4 === 0 && (y % 100 !== 0 || y % 400 === 0) ? 29 : 28) : [4, 6, 9, 11].includes(m) ? 30 : 31);

module.exports = function album(same) {
  const PATH = load(new Map()).game.path.map((e) => e.key);

  /* a new player sees one open shore and four names */
  {
    const { g, album, at } = page(),
      a = at(TODAY),
      html = album.sheet(g, a, new Set());
    same('a new sheet: what stands on it', keys(html), ['d20261226', ...PATH.slice(0, 10), 'e1', 'b1']);
    same('the other shores are names', [...html.matchAll(/data-shore="([^"]*)" aria-expanded="false"/g)].map((m) => m[1]), ['Moss', 'Spires', 'Quartz', 'The ring']);
    same('nothing more to show', html.includes('data-all'), false);
    same('all days', /data-m="(\d+)"/.exec(html)[1], '202612');
    same('both lights are open', [...html.matchAll(/<button data-l="(\w+)" class="(\w*)">([^<]*)<\/button>/g)].map((m) => m.slice(1)), [['dawn', 'on', 'First light'], ['moon', '', 'Moonrise']]);
    same('and so is the next bonus board', html.includes('<button data-b="b1">Bonus board 1</button>'), true);
    same('nothing is offered for an ad', /\bads?\b/i.test(text(html)), false);
    const open = album.sheet(g, a, new Set(['Quartz']));
    same('a name that is asked opens its shore, and only that', keys(open).filter((k) => k[0] === 'p'), [...PATH.slice(0, 10), ...PATH.slice(30, 40)]);
    same('and says so', (open.match(/aria-expanded="true"/g) || []).length, 1);
  }

  /* how far the player has come: the shore of the board after the furthest finished one, or of the open one */
  const reached = (done, key) => {
    const { g } = page(done);
    if (key) g.start(key);
    return g.shores.filter((s) => s.open).length;
  };
  same('shores that stand open', [reached(['p101']), reached(['p109']), reached(['p110']), reached(['p103', 'p305']), reached(['p410']), reached(PATH)], [1, 1, 2, 3, 5, 5]);
  same('a board opened further on', [reached([], 'p401'), reached(['p110'], 'p103'), reached(['p110'], 'e4')], [4, 2, 2]);
  same('a key that has gone', reached(['p0', 'p907']), 1);

  /* 250 boards of every kind: each can be found again, with its picture */
  {
    const day = (i) => {
      const t = new Date(2026, 11, 26 - i * 3);
      return 'd' + (t.getFullYear() * 10000 + (t.getMonth() + 1) * 100 + t.getDate());
    };
    const done = [...PATH.slice(0, 30), ...Array.from({ length: 130 }, (_, i) => day(i)), ...Array.from({ length: 70 }, (_, i) => 'e' + (i + 1)), ...Array.from({ length: 20 }, (_, i) => 'b' + (i + 1))],
      { g, album, at } = page(done, { far: 70, bonus: 21 }),
      a = at(TODAY),
      html = album.sheet(g, a, new Set());
    same('today first, then the latest nine', keys(html).slice(0, 10), Array.from({ length: 10 }, (_, i) => day(i)));
    same('a new endless one, then nine', keys(html).filter((k) => k[0] === 'e'), ['e71', ...Array.from({ length: 9 }, (_, i) => 'e' + (70 - i))]);
    same('the next bonus board, then ten', keys(html).filter((k) => k[0] === 'b'), ['b22', ...Array.from({ length: 10 }, (_, i) => 'b' + (21 - i))]);
    same('the rest is one tap further', [...html.matchAll(/data-all="(\w)"/g)].map((m) => m[1]), ['e', 'b']);
    same('every endless board, newest first', keys(album.all(g, a, 'e')), Array.from({ length: 70 }, (_, i) => 'e' + (70 - i)));
    same('every bonus board', keys(album.all(g, a, 'b')), Array.from({ length: 21 }, (_, i) => 'b' + (21 - i)));
    const pages = [html, album.all(g, a, 'e'), album.all(g, a, 'b')];
    let m = album.opening(a, 'p101'),
      steps = 0;
    same('all days begins with this month', m, 202612);
    while (steps < 100) {
      const now = album.calendar(g, a, m);
      pages.push(now);
      const back = /data-m="(\d+)" data-way="-1"/.exec(now);
      if (!back) break;
      same('one month back', +back[1], album.month(m, -1));
      m = +back[1];
      steps++;
    }
    same('back to the month of the first finished day', [m, steps], [+done.filter((k) => k[0] === 'd').at(-1).slice(1, 7), 12]);
    const found = new Map(pages.flatMap(tiles).filter((t) => t.picture).map((t) => [t.key, t]));
    same('every finished board, with its picture', done.filter((k) => !found.has(k)), []);
    same('and no other picture', found.size, done.length);
    same('all days begins with the month of the open day', [album.opening(a, 'd20260214'), album.opening(a, 'd20270104'), album.opening(a, 'e5')], [202602, 202612, 202612]);
  }

  /* with one board more than fits on the sheet there is a way to the rest, and not before. With 10 endless boards the first is behind it */
  for (const n of [0, 1, 9, 10, 11]) {
    const { g, album, at } = page([...Array.from({ length: n }, (_, i) => 'e' + (i + 1)), ...Array.from({ length: n }, (_, i) => 'b' + (i + 1))], { far: n, bonus: n }),
      a = at(TODAY),
      html = album.sheet(g, a, new Set()),
      on = keys(html),
      there = (kind) => (html.includes(`data-all="${kind}"`) ? keys(album.all(g, a, kind)) : on);
    same(`${n} endless and bonus boards: none out of reach`, Object.keys(g.done).filter((k) => !there(k[0]).includes(k)), []);
    same(`${n}: a way to more only if there are more`, [...html.matchAll(/data-all="(\w)"/g)].map((m) => m[1]), n < 10 ? [] : n < 11 ? ['e'] : ['e', 'b']);
  }

  /* a damaged or a lost number: "New" is never a board that was finished, and no list is endless */
  same('the count of endless boards was lost', page(['e1', 'e2']).at(TODAY).new.e, 'e3');
  {
    const a = page(['b2000000000', 'e2000000000', 'e4'], { bonus: 2e9 }).at(TODAY);
    same('numbers no player reaches', [a.b.length < 10000, a.e], [true, ['e4']]);
  }
  {
    const { g, album, at } = page();
    g.done.p101 = {};
    same('a board without its places can still be shown', keys(album.sheet(g, at(TODAY), new Set()))[1], 'p101');
    same('and what is said of it', /^, finished, (every|1 of \d) resting places? found$/.test(g.found('p101')), true);
  }

  /* the open board has its mark, on the sheet and in a month. The week begins as it does where the player lives */
  {
    const { g, album, at, world } = page(['d20261224']),
      marked = (html) => [...html.matchAll(/data-b="(\w+)" class="\w+ on"/g)].map((m) => m[1]),
      a = at(TODAY);
    same('the open board on the sheet', marked(album.sheet(g, a, new Set())), ['p101']);
    g.start('d20261224');
    same('and in its month', marked(album.calendar(g, a, 202612)), ['d20261224']);
    same('today in its month', tiles(album.calendar(g, a, 202612)).filter((t) => /^Today, /.test(t.say)).map((t) => t.key), ['d20261226']);
    const empty = (language) => {
      world.navigator.language = language;
      return /<div class="days">(?:<b.*?<\/b>)*((?:<span><\/span>)*)/.exec(album.calendar(g, a, 202612))[1].length / '<span></span>'.length;
    };
    /* the 1st of December 2026 is a Tuesday */
    same('empty places before a Tuesday, in Germany and in America', [empty('de-DE'), empty('en-US')], [1, 2]);
  }

  /* a month: each day up to today once, under its day of the week. Checked with other sums than the game's */
  {
    const { g, album, at } = page(['d20190115']);
    for (const start of [1, 6, 7])
      for (let m = 201901; m <= 203212; m = album.month(m, 1)) {
        const y = Math.floor(m / 100),
          list = album.days(at(20321231), m, start),
          n = list.findIndex((k) => k);
        same('days of ' + m, list.slice(n), Array.from({ length: long(y, m % 100) }, (_, i) => `d${m * 100 + i + 1}`));
        same('the 1st of ' + m, [((n + start - 1) % 7) + 1, n < 7, list.length <= 42], [weekday(m * 100 + 1), true, true]);
      }
    same('a year back', [album.month(202601, -1), album.month(202512, 1), album.month(202601, -13)], [202512, 202601, 202412]);
    for (const [now, last] of [
      [20260101, 1],
      [20260228, 28],
      [20280229, 29],
      [20261226, 26],
    ]) {
      const a = at(now),
        html = album.calendar(g, a, a.last);
      same(`${now}: the last day shown is today`, keys(html), Array.from({ length: last }, (_, i) => `d${Math.floor(now / 100) * 100 + i + 1}`));
      same(`${now}: and there is no way on`, html.includes('data-way="1"'), false);
    }
    /* as many places in every month, so nothing moves under the thumb */
    for (const m of [202602, 202603, 202608, 202612]) same('six weeks in ' + m, (album.calendar(g, at(TODAY), m).match(/class="day"|<span><\/span>/g) || []).length - 2 + (album.calendar(g, at(TODAY), m).match(/data-way/g) || []).length, 42);
  }

  /* no day after today, not even a finished one. It is there when its day comes. Days that never were are no days */
  {
    const { g, album, at } = page(['d20261224', 'd20270103', 'd20261399', 'd5', 'd20260231', 'dx']),
      all = (now) => {
        const a = at(now),
          months = [];
        for (let m = a.first; m <= a.last && months.length < 100; m = album.month(m, 1)) months.push(m);
        return [album.sheet(g, a, new Set()), ...months.map((m) => album.calendar(g, a, m))].flatMap(keys).filter((k) => k[0] === 'd');
      };
    same('no day after today', all(TODAY).filter((k) => +k.slice(1) > TODAY || !+k.slice(1)), []);
    same('it comes back', all(20270103).filter((k) => k === 'd20270103').length, 2);
    same('days begin in 2026', [at(TODAY).first, at(TODAY).days], [202601, ['d20261224']]);
    const old = page(['d20251130']);
    same('or with an earlier finished one', [old.at(TODAY).first, old.at(TODAY).days], [202511, ['d20251130']]);
    same('a phone that thinks it is 1970', [old.at(19700101).first, old.at(19700101).last, keys(old.album.calendar(old.g, old.at(19700101), 197001))], [197001, 197001, ['d19700101']]);
  }

  /* nothing says what is missing: a day that was not played looks like any other, and there is no number but the names of boards and days */
  {
    const { g, album, at } = page(['d20261224', 'p101', 'p102', 'e1']),
      a = at(TODAY),
      html = album.calendar(g, a, 202612),
      not = tiles(html).filter((t) => !t.picture);
    same('a missed day is a plain number', not.map((t) => t.label), Array.from({ length: 26 }, (_, i) => String(i + 1)).filter((n) => n !== '24'));
    same('and says only its date', not.every((t) => /^(Today, )?\w+[ .]*\w+\.?$/.test(t.say)), true);
    same('nothing else is on the page', text(html).trim().split(' ').filter((q) => !/^\d+$/.test(q)).length, 8);
    for (const p of [html, album.sheet(g, a, new Set()), album.all(g, a, 'e')]) same('no score', /%|\d+ ?(of|\/) ?\d+|streak|in a row|left|missing|locked/i.test(text(p).replace('A day you miss is only a day you missed.', '')), false);
  }

  /* what a screen reader says */
  {
    const three = load(new Map()).game.path.find((e) => e.shore === 2 && e.board.ends === 1),
      many = load(new Map()).game.path.find((e) => e.board.ends === 3),
      { g, album, at } = page({ [three.key]: ['1'], [many.key]: ['1', '2'], d20261224: ['3', '4'], e1: ['1'], b1: [] }, { bonus: 1, far: 1 }),
      a = at(TODAY),
      say = (key) => tiles(album.sheet(g, a, new Set(g.shores.map((s) => s.name)))).filter((t) => t.key === key)[0].say,
      name = (e) => g.shores.flatMap((s) => s.tiles).find((t) => t.key === e.key).say;
    same('all found', say(three.key), name(three) + ', finished, every resting place found');
    same('some found', say(many.key), name(many) + ', finished, 2 of 3 resting places found');
    same('a made board says only what was found', [say('d20261224'), say('e1'), say('b1')].map((t) => t.replace(/^.*?, finished/, 'finished')), ['finished, 2 resting places found', 'finished, 1 resting place found', 'finished, 1 resting place found']);
    same('not finished', [say('p110'), say('e2')], ['Open water, 10', 'New endless board']);
    same('today', /^Today, /.test(say('d20261226')), true);
  }

  /* a board of the past is made in pieces, with the page free in between, and is the same board. Another one takes its place */
  {
    const w = page(['d20261224']),
      { g, world } = w,
      clock = { t: 0 };
    /* a clock on which every look is a millisecond, so this does not depend on the computer */
    world.performance = { now: () => clock.t++ };
    for (const key of ['d20260301', 'd20260718', 'd20261225', 'e44']) {
      same(key + ' is not there', g.ready(key), false);
      let pieces = 1;
      while (!g.foresee(key, 12)) pieces++;
      same(key + ' took more than one piece', pieces > 1, true);
      same(key + ' is the same board', g.ahead.spec, w.game.make(key[0], +key.slice(1)));
      const spec = g.ahead.spec;
      g.start(key, 'menu');
      same(key + ' opens as it was made', [g.key, g.spec === spec, g.hist.length, g.ready(key)], [key, true, 0, true]);
    }
    g.foresee('d20260302', 1);
    g.foresee('d20260303', 1);
    same('only one at a time', g.ahead.key, 'd20260303');
    same('a board of the path is always there', [g.ready('p305'), g.foresee('p305', 0)], [true, true]);
  }

  /* bonus boards that were opened by Next count too, or their tiles would be lost */
  {
    const { g, at, store } = page();
    g.start('b1');
    g.start('b2');
    g.start('b1');
    same('one after the other', g.after('b1'), 'b2');
    same('opened', [store.get('calm.tarn2.bonus'), at(TODAY).b, at(TODAY).new.b], ['2', ['b2', 'b1'], 'b3']);
    same('finished before they were counted', page(['b4'], { bonus: 1 }).at(TODAY).b, ['b4', 'b3', 'b2', 'b1']);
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
