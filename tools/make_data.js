'use strict';
/* node tools/make_data.js
   Writes the boards that tests and ports are held to: data/levels.json (the path, from game/js/levels.js), data/boards.json (a month of
   days, 60 endless boards and 12 bonus boards, from game.make) and data/golden.json (random numbers, every step of the path's stored
   answers, and games on the path that end with no move left).
   Run it after changing a board, the rules or the way boards are made, then make_outlook.js, then make_motion.js. It says which boards
   are not what they were: those, and no others, should be the ones you meant to change. */
const fs = require('fs'),
  path = require('path');
const { game, seeded } = require('./load.js')();
const file = (f) => path.join(__dirname, '../data', f),
  read = (f) => JSON.parse(fs.readFileSync(file(f), 'utf8')),
  text = JSON.stringify;
const was = { levels: read('levels.json'), boards: read('boards.json'), golden: read('golden.json') };

const levels = { game: 'tarn', note: was.levels.note, levels: game.levels };

/* n boards of one kind, from the first */
const made = (kind, first, n) => Object.fromEntries([...Array(n)].map((_, i) => [kind + (first + i), game.make(kind, first + i)]));
const boards = { game: 'tarn', note: was.boards.note, daily: made('d', 20270101, 31), endless: made('e', 1, 60), bonus: made('b', 1, 12) };

const rng = [1, 2, 42, 1000, 5000011, 20270101].map((seed) => {
  const r = seeded(seed),
    q = seeded(seed),
    times = (n, f) => [...Array(n)].map(f);
  return {
    seed,
    raw: times(6, () => r()),
    int0to10: times(8, () => q.int(0, 10)),
    shuffle0to7: seeded(seed).shuffle(times(8, (_, i) => i)),
  };
});
const look = (s) => ({ c: [...s.c], white: s.wh, note: s.note, moves: s.moves().length, solved: s.solved(), stuck: s.stuck() });
const paths = game.levels.map((L, i) => {
  const s = new game.Sim(L),
    firstMoves = s.moves(),
    steps = [look(s)];
  for (const m of L.sol) {
    s.apply(m);
    steps.push(look(s));
  }
  return { key: 'p' + i, sol: L.sol, firstMoves, steps, way: s.way() };
});
/* two games on each board of the path that can be lost, played at random until no move is left. The first ones were made before this
   tool and nobody knows from which seeds, so they stay for as long as the path and the rules do */
const still = ({ key, play, end }) => {
  const s = new game.Sim(game.levels[+key.slice(1)]);
  for (const m of play) {
    if (!s.moves().some((o) => text(o) === text(m))) return false;
    s.apply(m);
  }
  return text(look(s)) === text(end);
};
const lost = () =>
  game.levels.flatMap((L, i) => {
    const out = [];
    for (let seed = 1; seed <= 400 && out.length < 2; seed++) {
      const s = new game.Sim(L),
        r = seeded(i * 1000 + seed),
        play = [];
      while (!s.solved() && !s.stuck()) {
        play.push(r.pick(s.moves()));
        s.apply(play[play.length - 1]);
      }
      if (s.stuck() && !out.some((d) => text(d.play) === text(play))) out.push({ key: 'p' + i, play, end: look(s) });
    }
    return out;
  });
const deadEnds = text(was.levels.levels) === text(game.levels) && was.golden.deadEnds.every(still) ? was.golden.deadEnds : lost();

const save = (f, data) => fs.writeFileSync(file(f), text(data));
save('levels.json', levels);
save('boards.json', boards);
save('golden.json', { game: 'tarn', rng, paths, deadEnds });

const flat = (b) => ({ ...b.daily, ...b.endless, ...b.bonus }),
  now = flat(boards),
  old = flat(was.boards),
  changed = Object.keys(now).filter((k) => text(now[k]) !== text(old[k]));
console.log(`${game.levels.length} path boards, ${game.levels.filter((L, i) => text(L) !== text(was.levels.levels[i])).length} of them changed. ${deadEnds.length} lost games, ${deadEnds === was.golden.deadEnds ? 'as they were' : 'made again'}`);
console.log(`${Object.keys(now).length} made boards, ${changed.length} of them changed${changed.length ? ': ' + changed.join(' ') : ''}`);
