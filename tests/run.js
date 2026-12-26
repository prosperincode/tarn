'use strict';
/* node tests/run.js
   Replays data/golden.json and data/boards.json against the rules in game/js. A port should pass the same data: see docs/PORTING.md.
   Then runs boards.js: whether the boards of the path and the made boards are worth playing, and whether what they say at the end is true.
   And path.js: that nothing a player has found moves when a board is put into the path.
   And outlook.js: what can still become of a position. And phases.js: closing and reopening the game in every phase.
   And undo.js: taking back by tap and by hold. And light.js: the light that waits when the board is lost, and the ring round undo.
   And ahead.js: the sums at each landing, that no number lies on another, and the aim near a diagonal.
   And shores.js: five places on one lake, and the way from one to the next.
   And wide.js: windows wider than a phone, and another size in every phase.
   And rested.js: the marks where a cairn has rested before, on a board that is played again.
   And album.js: the boards sheet and what lies behind it, where every finished board can be found again.
   And log.js: the play log, which holds what a player did.
   And workshop.js: the numbers by which path boards are chosen, and which boards are refused. */
const fs = require('fs'),
  path = require('path');
const { game, seeded } = require('../tools/load.js')();
const read = (f) => JSON.parse(fs.readFileSync(path.join(__dirname, '../data', f), 'utf8'));
const gold = read('golden.json'),
  boards = read('boards.json'),
  levels = read('levels.json').levels;
const state = (s) => ({ c: [...s.c], white: s.wh });
let checks = 0,
  bad = 0;
const same = (what, a, b) => {
  checks++;
  if (JSON.stringify(a) !== JSON.stringify(b)) {
    bad++;
    if (bad < 10) console.log('DIFFERENT', what, '\n  want', JSON.stringify(b), '\n  got ', JSON.stringify(a));
  }
};
const look = (what, s, want) => {
  const now = { ...state(s), note: s.note, moves: s.moves().length, solved: s.solved(), stuck: s.stuck() };
  for (const k of Object.keys(want)) same(what + ' ' + k, now[k], want[k]);
};
for (const t of gold.rng) {
  const r = seeded(t.seed),
    q = seeded(t.seed);
  same(
    'rng ' + t.seed,
    t.raw.map(() => r()),
    t.raw,
  );
  same(
    'rng int ' + t.seed,
    t.int0to10.map(() => q.int(0, 10)),
    t.int0to10,
  );
  same('rng shuffle ' + t.seed, seeded(t.seed).shuffle([0, 1, 2, 3, 4, 5, 6, 7]), t.shuffle0to7);
}
same('levels.json', levels, game.path);
const board = (key) => levels.find((e) => e.key === key).board;
for (const p of gold.paths) {
  const s = new game.Sim(board(p.key));
  look(p.key + ' start', s, p.steps[0]);
  p.sol.forEach((m, i) => {
    same(p.key + ' legal', s.legal(m), true);
    s.apply(m);
    look(p.key + ' after move ' + (i + 1), s, p.steps[i + 1]);
  });
  same(p.key + ' way', s.way(), p.way);
}
for (const d of gold.deadEnds) {
  const s = new game.Sim(board(d.key));
  d.play.forEach((m) => s.apply(m));
  look(d.key + ' dead end', s, d.end);
}
let made = 0;
for (const kind of ['daily', 'endless', 'bonus'])
  for (const [key, want] of Object.entries(boards[kind])) {
    if (made++ % 1 === 0) same('generator ' + key, game.make(key[0], +key.slice(1)), want);
    const s = new game.Sim(want);
    for (const m of want.sol) s.apply(m);
    same(key + ' solved by its stored answer', s.solved(), true);
  }
require('./boards.js')(same);
require('./path.js')(same);
require('./outlook.js')(same);
require('./phases.js')(same);
require('./undo.js')(same);
require('./light.js')(same);
require('./ahead.js')(same);
require('./shores.js')(same);
require('./wide.js')(same);
require('./rested.js')(same);
require('./album.js')(same);
require('./log.js')(same);
require('./workshop.js')(same);
console.log(bad ? `${bad} of ${checks} checks FAILED` : `all ${checks} checks pass`);
process.exitCode = bad ? 1 : 0;
