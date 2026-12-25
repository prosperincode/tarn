'use strict';
/* node tools/make_outlook.js
   Records what game/js/outlook.js answers into data/outlook.json: whether a position can still be finished, and what can happen on a
   whole board. The Kotlin port must give the same answers and look at the same number of positions. Run it again after changing the
   rules, outlook.js, or any board in levels.js or data/boards.json: make_data.js comes first. */
const fs = require('fs'),
  path = require('path');
const { game, seeded, outlook } = require('./load.js')();
const file = (f) => path.join(__dirname, '../data', f),
  read = (f) => JSON.parse(fs.readFileSync(file(f), 'utf8'));
const stored = read('boards.json'),
  made = { ...stored.daily, ...stored.endless, ...stored.bonus },
  /* a board of this file's own, with 163,298 positions. The game makes none on which 20,000 would not be enough, but an answer that is not
     known must still be right */
  own = {
    x1: {"w":5,"h":5,"c":[0,0,1,0,0,1,1,1,1,1,1,1,1,0,1,0,1,1,0,0,0,0,1,0,0],"sol":[[11,0],[14,3],[16,0],[17,3],[12,1],[22,3],[8,2],[2,1],[10,3],[5,0],[9,2],[6,0]]},
  },
  boards = { ...Object.fromEntries(game.levels.map((s, i) => ['p' + i, s])), ...made, ...own };

const charts = Object.entries(boards).map(([key, s]) => ({ key, ...outlook.chart(s, 1e6) }));

const asked = [],
  seen = new Set();
function note(key, sim, play, only) {
  const id = key + JSON.stringify(play);
  if (seen.has(id)) return;
  seen.add(id);
  const a = outlook.ask(sim);
  if (only === undefined || a.can === only) asked.push({ key, play: [...play], ...a });
}
/* a game of random moves, asked about after every move */
function wander(key, seed, only) {
  const s = new game.Sim(boards[key]),
    r = seeded(seed),
    play = [];
  for (;;) {
    const m = s.moves();
    if (!m.length || s.solved()) return;
    play.push(r.pick(m));
    s.apply(play[play.length - 1]);
    note(key, s, play, only);
  }
}
const some = [...Object.keys(boards).filter((k) => k[0] === 'p'), ...Object.keys(made).filter((k, i) => i % 3 === 0).slice(0, 30)];
for (const key of some) note(key, new game.Sim(boards[key]), []);
for (let seed = 1; asked.length < 290; seed++) wander(some[(seed * 7) % some.length], seed);
/* and some where 20,000 positions are not enough */
for (let seed = 1; seed <= 200 && asked.filter((a) => a.can === null).length < 8; seed++) wander('x1', seed, null);

fs.writeFileSync(file('outlook.json'), JSON.stringify({ game: 'tarn', note: 'Made by tools/make_outlook.js', own, asked, charts }) + '\n');
const count = (v) => asked.filter((a) => a.can === v).length;
console.log(`${asked.length} positions: ${count(true)} can be finished, ${count(false)} cannot, ${count(null)} not known`);
console.log(`${charts.length} boards, ${charts.filter((c) => made[c.key] && c.ends.length === 1).length} of ${Object.keys(made).length} made boards have one resting place`);
