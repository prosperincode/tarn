'use strict';
/* node tests/log.js, or as part of node tests/run.js
   The play log: what a player did is in it, once, and what was wiped does not come back. The
   buttons round it are in shell.js, which no test loads. */
const load = require('../tools/load.js');
const D = [
  [1, 0],
  [0, 1],
  [-1, 0],
  [0, -1],
];

function page(store) {
  const w = load(store);
  for (const k of ['bell', 'tone', 'noise', 'drone']) w.Sfx[k] = () => {};
  Object.assign(w.world, { innerWidth: 390, innerHeight: 844 });
  const g = w.game.create({});
  g.glass = { lost: false, render() {} };
  /* nothing here looks at the water, so it is worked out coarsely */
  g.gw = 12;
  g.resize(390, 844);
  g.start();
  const run = (n) => {
    for (let i = 0; i < n; i++) g.update(1 / 60);
  };
  const play = (n) => {
    for (const m of g.spec.sol.slice(g.hist.length, g.hist.length + n)) {
      const [x, y] = g.at(m[0]);
      g.down(x, y);
      for (let k = 1; k <= 4; k++) g.move(x + D[m[1]][0] * 13 * k, y + D[m[1]][1] * 13 * k);
      g.up();
      run(80);
    }
  };
  const finish = () => {
    play(99);
    while (g.state !== 'keep') run(1);
  };
  return { ...w, g, play, finish, text: () => JSON.parse(w.Log.text()).boards, kept: () => ['log', 'sitting'].flatMap((k) => JSON.parse(store.get('calm.' + k) || '[]')) };
}
const line = (c) => [c.b, c.asked, c.moves, c.undos, c.end];

module.exports = function log(same) {
  const store = new Map(),
    p = page(store),
    { g, Log } = p;

  /* board 1 to its picture. The line must say so before Next is pressed: a person may stop there */
  same('a board nobody has touched', p.text().map(line), [['p101', 'menu', 0, 0, 'open']]);
  p.finish();
  const one = p.text()[0];
  same('finished, the picture stands', p.text().map(line), [['p101', 'menu', 2, 0, 'solved']]);
  same('its times', one.first !== null && one.solve >= one.first && typeof one.secs === 'number' && !('t0' in one), true);
  same('stored with its times', [p.kept()[0].first, p.kept()[0].solve], [one.first, one.solve]);
  same('by drag, not by tap', [one.drag, one.tap], [2, 0]);
  same('and it still goes on', [Log.cur.end, typeof Log.cur.t0], [null, 'number']);

  /* every move taken back by holding is one undo, and the hold is one hold */
  g.button('next');
  g.button('next');
  p.play(1);
  const { first } = p.text()[1];
  Log.cur.t0 -= 1000;
  p.play(2);
  same('the first move stays the first', [first !== null, p.text()[1].first], [true, first]);
  Log.mark('holds');
  for (let i = 0; i < 2; i++) g.takeBack(i + 1);
  same('two boards', p.text().map(line), [
    ['p101', 'menu', 2, 0, 'solved'],
    ['p103', 'next', 3, 2, 'open'],
  ]);

  /* written down as it goes, not only when the page is left */
  same('written down as it stands', p.kept().map(line), p.text().map(line));
  /* the page is hidden, and goes on */
  Log.keep();
  p.play(1);
  same('hidden twice: written down once', p.kept().length, 2);
  /* the phone ends the page, twice */
  const last = new Map(store);
  page(last).play(1);
  const later = page(last);
  same('ended by the phone: nothing is lost', later.text().map(line), [
    ['p101', 'menu', 2, 0, 'solved'],
    ['p103', 'next', 4, 2, 'open'],
    ['p103', 'resume', 1, 0, 'open'],
    ['p103', 'resume', 0, 0, 'open'],
  ]);
  /* the page went on and closed properly */
  Log.shut('left');
  same('closed: the last word counts', p.kept().map(line), [
    ['p101', 'menu', 2, 0, 'solved'],
    ['p103', 'next', 4, 2, 'left'],
  ]);
  Log.keep();
  same('hidden after it was closed', p.kept().length, 2);

  /* the round arrow takes the board back to its start. That is not an undo: EVIDENCE.md says so */
  g.start('p104', 'next');
  p.play(2);
  g.restart();
  same('the round arrow', [g.hist.length, ...line(p.text().at(-1))], [0, 'p104', 'next', 2, 0, 'open']);

  /* a damaged or a very long log */
  for (const text of ['null', '{}', '5', 'nonsense']) same('damaged: ' + text, page(new Map([['calm.log', text]])).text().length, 1);
  const long = new Map([
    ['calm.log', JSON.stringify(Array(400).fill(one))],
    ['calm.sitting', JSON.stringify([{ ...one, b: 'p999' }])],
  ]);
  const full = page(long);
  same('at most 400 lines, the newest kept', [full.Log.list.length, full.Log.list[399].b], [400, 'p999']);

  /* Start again, in the middle of a board and on a finished picture */
  g.start('p104', 'next');
  p.play(1);
  Log.wipe();
  same('start again: nothing of before', p.text().map(line), [['p104', 'next', 0, 0, 'open']]);
  same('and its clock is new', p.text()[0].first, null);
  same('nor on the phone', p.kept(), []);
  p.play(1);
  same('and it goes on', p.text().map(line), [['p104', 'next', 1, 0, 'open']]);
  p.finish();
  Log.wipe();
  same('start again on a finished picture', p.text(), []);
  g.button('next');
  same('and the next board is the first', p.text().map(line), [['p105', 'next', 0, 0, 'open']]);
};

if (require.main === module) {
  let n = 0,
    bad = 0;
  module.exports((what, a, b) => {
    n++;
    if (JSON.stringify(a) !== JSON.stringify(b)) {
      bad++;
      console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
    }
  });
  console.log(bad ? `${bad} of ${n} differ` : `all ${n} checks on the play log pass`);
  process.exitCode = bad ? 1 : 0;
}
