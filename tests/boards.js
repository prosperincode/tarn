'use strict';
/* node tests/boards.js, or as part of node tests/run.js
   Is every stored daily, endless and bonus board worth playing, and is what it says at the end true? The path boards are only reported:
   they are chosen by hand, with tools/workshop.js. What a board is judged by is in tools/measure.js, for both. */
const fs = require('fs'),
  path = require('path');
const load = require('../tools/load.js'),
  measure = require('../tools/measure.js');

module.exports = function boards(same) {
  const loaded = load(),
    { game, rules, maker } = loaded,
    M = measure(loaded),
    /* written here and not taken from what is tested, so that neither the maker nor the workshop can change it for themselves */
    FELT = 0.1,
    stored = JSON.parse(fs.readFileSync(path.join(__dirname, '../data/boards.json'), 'utf8')),
    sum = (b) => b.c.reduce((a, v) => a + v, 0);

  /* how many stones a board may have, from least to most */
  const size = (k, n) => {
    if (k === 'd') return [8, 10];
    if (k === 'b') return size('e', 19 + n);
    return n % 5 === 0 || n <= 10 ? [7, 8] : [8, n <= 20 ? 9 : n <= 30 ? 10 : 11];
  };
  const fits = (key, b) => {
    const [least, most] = size(key[0], +key.slice(1)),
      /* spires alone: nine at most. With quartz: ten */
      top = !b.rock ? most : Math.min(most, b.white === undefined ? 9 : 10);
    return sum(b) >= least && sum(b) <= top;
  };

  const g = game.create({});
  g.resize(390, 844);
  let count = 0,
    one = 0,
    free = 0,
    alone = 0;
  for (const [key, b] of Object.entries({ ...stored.daily, ...stored.endless, ...stored.bonus })) {
    const c = M.chart(b);
    same(key + ' can be played', rules.whole(b), true);
    same(key + ' has a fair size', fits(key, b), true);
    same(key + ' is not finished by always building the tallest pile', maker.easy(b), false);
    same(key + ' can be counted', c.full, true);
    same(key + ' has only pieces that matter', [c.root, c.white, ...c.spires].filter((v) => v !== null && v < FELT), []);
    same(key + ' knows how many places it has', b.ends, c.ends.length);
    count++;
    if (b.ends === 1) one++;
    if (b.root === undefined) {
      free++;
      if (b.ends === 1) alone++;
    }
    /* what it says after its cairn has rested on one place, on two, and so on */
    g.start(key);
    g.spec = b;
    const said = c.ends.map((_, i) => {
      g.done = { [key]: { ways: c.ends.slice(0, i + 1) } };
      return g.line();
    });
    const n = c.ends.length,
      want = c.ends.map((_, i) => (n === 1 ? 'The only place it could rest' : i + 1 < n ? `Resting places found: ${i + 1} of ${n}` : `Every resting place found: ${n}`));
    same(key + ' says what is true', said, want);
  }
  same(`at most a third of the ${free} boards without moss have one resting place`, alone * 3 <= free, true);

  /* one board in five asks for moss, two for quartz, two for spires. A spire may find no place */
  const all = Object.values({ ...stored.daily, ...stored.endless, ...stored.bonus });
  for (const [what, least] of [['root', 10], ['white', 25], ['rock', 25]]) same(`${least} boards or more have ${what}`, all.filter((b) => b[what] !== undefined).length >= least, true);

  /* no work left to count anything: still a board, and it says nothing it does not know */
  const { all: work } = maker.LIMIT;
  maker.LIMIT.all = 0;
  for (const key of ['d20270101', 'e7', 'e33', 'b5']) {
    const b = game.make(key[0], +key.slice(1));
    same(key + ' uncounted', [rules.whole(b), maker.easy(b), b.ends], [true, false, 0]);
  }
  maker.LIMIT.all = work;

  /* past the stored ones. GoldenTest.kt looks at all of them up to 200 */
  for (const n of [61, 65, 100, 137, 200]) {
    const b = game.make('e', n);
    same(`e${n} is there`, [rules.whole(b), fits('e' + n, b), b.ends > 0], [true, true, true]);
  }

  console.log(`${one} of ${count} made boards have one resting place, ${alone} of the ${free} without moss`);
  const path_ = game.levels.map((b, i) => ({ key: 'p' + i, b, c: M.chart(b) })),
    list = (f) => path_.filter(f).map((p) => p.key).join(' ') || 'none';
  console.log(
    `path, only reported. One resting place: ${list((p) => p.c.ends.length === 1 && p.b.ring === undefined && p.b.root === undefined)}. ` +
      `Can be finished by always building the tallest pile: ${list((p) => M.tallest(p.b) > 0)}. A piece that hardly matters: ${list((p) => M.idle(p.b, p.c).length)}. ` +
      `The same as an earlier one, but for turning or spires: ${list((p) => path_.slice(0, path_.indexOf(p)).some((o) => M.looks(o.b) === M.looks(p.b)))}`,
  );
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
