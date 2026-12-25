'use strict';
/* Can a position still be finished, and where can the cairn rest? Holds game/js/outlook.js to data/outlook.json, and to the solver, which
   finds its answers in another way. run.js runs this. */
const fs = require('fs'),
  path = require('path');
module.exports = function (same) {
  const loaded = require('../tools/load.js')(),
    { game, rules, outlook } = loaded,
    kinds = require('../tools/kinds.js')(loaded);
  const read = (f) => JSON.parse(fs.readFileSync(path.join(__dirname, '../data', f), 'utf8'));
  const { own, asked, charts } = read('outlook.json'),
    stored = read('boards.json'),
    boards = { ...Object.fromEntries(game.path.map((e) => [e.key, e.board])), ...stored.daily, ...stored.endless, ...stored.bonus, ...own };
  const at = (key, play) => {
    const s = new game.Sim(boards[key]);
    for (const m of play) s.apply(m);
    return s;
  };

  for (const { key, play, can, looked } of asked) {
    const s = at(key, play),
      what = `outlook ${key} after ${JSON.stringify(play)}`,
      before = s.key();
    same(what, outlook.ask(s), { can, looked });
    same(what + ' changes nothing', s.key(), before);
    if (can === null || looked > 2000) continue;
    /* with one position less it cannot know, and must not say no */
    same(what + ', just enough', outlook.ask(s, looked), { can, looked });
    same(what + ', one too few', outlook.ask(s, looked - 1), { can: null, looked: looked - 1 });
  }
  same('outlook positions that are not known', asked.filter((a) => a.can === null).length >= 5, true);

  /* the Kotlin test does all of them. Here the largest would take half a minute */
  for (const { key, ...want } of charts) if (want.positions < 10000) same('chart ' + key, outlook.chart(boards[key], 10000), want);
  same('every board has a chart', charts.map((c) => c.key).sort(), Object.keys(boards).sort());
  const chart = (key) => charts.find((c) => c.key === key);
  for (const e of game.path) same(e.key + ' ends', chart(e.key).ends.length, e.board.ends);
  same('a board of its own that is too large to know', [chart('x1').positions, chart('x1').full], [163298, true]);
  same('the spire of old board 8 was never in the way', outlook.chart(require('./old_path.js').old8).rock, 0);

  for (const { key, ends, positions } of charts) {
    if (positions >= 3000) continue;
    const found = boards[key].c.map((v, i) => i).filter((i) => boards[key].c[i] && rules.solve(new game.Sim(boards[key]), 60000, i).sol);
    same('the solver finds the same places on ' + key, found, ends);
  }

  /* these two piles are 1,11 and 11,1. Joined without a mark between them they looked the same, and hid a finish */
  const two = (c) => new game.Sim({ w: 2, h: 1, c }).key();
  same('two positions never share a key', two([1, 11]) === two([11, 1]) || two([1, 10]) === two([11, 0]), false);

  /* stopped from outside: it does not know, and says so */
  const hard = asked.find((a) => a.can === null);
  let left = 3;
  same('stopped', outlook.ask(at(hard.key, hard.play), 20000, () => left-- > 0), { can: null, looked: 192 });
  same('stopped before it began', outlook.canFinish(at(kinds.at(0), []), 20000, () => false), null);
  /* put down after every 64 positions and taken up again, it looks at the same positions and gives the same answer */
  for (const { key, play, ...want } of asked.filter((a) => a.looked > 64)) {
    const q = outlook.question(at(key, play));
    let turns = 0;
    while (!q.over && turns < 400) {
      let first = true;
      q.on(() => first && !(first = false));
      turns++;
    }
    same(`outlook ${key} after ${JSON.stringify(play)}, bit by bit`, { ...q.answer(), turns }, { ...want, turns: Math.ceil(want.looked / 64) });
  }
  same('a stopped chart is not full', outlook.chart(boards[kinds.rich(9)], 20000, () => false).full, false);
};
