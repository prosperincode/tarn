'use strict';
/* node tools/make_data.js
   Writes the boards that tests and ports are held to: data/levels.json (the path, from game/js/levels.js) and the same list for Kotlin,
   PathBoards.kt, data/boards.json (a month of
   days, 60 endless boards and 12 bonus boards, from game.make) and data/golden.json (random numbers, every step of the path's stored
   answers, and games on the path that end with no move left), and data/keys.json (every key there has been, see keys.js).
   Run it after changing a board, the rules or the way boards are made, then make_outlook.js, then make_motion.js. It says which boards
   are not what they were: those, and no others, should be the ones you meant to change. */
const fs = require('fs'),
  path = require('path');
const keys = require('./keys.js');
const { game, seeded } = require('./load.js')();
const file = (f) => path.join(__dirname, '../data', f),
  read = (f) => JSON.parse(fs.readFileSync(file(f), 'utf8')),
  text = JSON.stringify;
const known = fs.existsSync(file('keys.json')) ? read('keys.json').keys : {},
  taken = keys.wrong(known, game.path);
if (taken.length) {
  console.log(`Nothing written. ${taken.join(' ')}: this key belongs to another board. Give the new board a key of its own.\nOnly if no player has ever had the old one may its line be taken out of data/keys.json.`);
  process.exit(1);
}
const was = { levels: read('levels.json'), boards: read('boards.json'), golden: read('golden.json') };

const levels = { game: 'tarn', note: 'The path, in the order in which it is played. A key belongs to its board for ever. Cells are numbered left to right, top to bottom, from 0.', levels: game.path };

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
const paths = game.path.map(({ key, board: L }) => {
  const s = new game.Sim(L),
    firstMoves = s.moves(),
    steps = [look(s)];
  for (const m of L.sol) {
    s.apply(m);
    steps.push(look(s));
  }
  return { key, sol: L.sol, firstMoves, steps, way: s.way() };
});
/* games on the path that end with no move left, played at random. The seeds come from the key of the board, so a board keeps its games when
   others come and go. One of every board that can be lost, however many there are. If that is fewer than thirty, a second of each, and so on */
const LOST = 30;
function* lost({ key, board }) {
  const seen = new Set();
  for (let seed = 1; seed <= 400; seed++) {
    const s = new game.Sim(board),
      r = seeded(+key.slice(1) * 1000 + seed),
      play = [];
    while (!s.solved() && !s.stuck()) {
      play.push(r.pick(s.moves()));
      s.apply(play[play.length - 1]);
    }
    if (!s.stuck() || seen.has(text(play))) continue;
    seen.add(text(play));
    yield { key, play, end: look(s) };
  }
}
const games = game.path.map((e) => ({ e, more: lost(e), out: [] }));
for (let n = 0, first = true; first || n < LOST; first = false) {
  const from = n;
  for (const g of games) {
    const { value } = first || n < LOST ? g.more.next() : {};
    if (value) n = g.out.push(value) && n + 1;
  }
  if (n === from) break;
}
const deadEnds = games.flatMap((g) => g.out);

/* the path for Kotlin. An answer is written as cell then direction: "102" is cell 10 going left */
const kotlin = `package com.prosperincode.tarn.rules

/* Made from game/js/levels.js by tools/make_data.js. Change it there, then run that. */
val PATH: List<PathBoard> = listOf(
${game.path
  .map(({ key, shore, for: why, board: b }) => {
    const more = [['rock', b.rock && `listOf(${b.rock.join(', ')})`], ['root', b.root], ['white', b.white], ['ring', b.ring]].filter(([, v]) => v !== undefined).map(([k, v]) => `, ${k} = ${v}`);
    return `    /* ${why} */\n    path("${key}", ${shore}, ${b.w}, ${b.h}, listOf(${b.c.join(', ')}), "${b.sol.map((m) => m.join('')).join(' ')}", ends = ${b.ends}${more.join('')}),`;
  })
  .join('\n')}
)
`;

const save = (f, data) => fs.writeFileSync(file(f), text(data));
save('levels.json', levels);
save('boards.json', boards);
fs.writeFileSync(file('keys.json'), JSON.stringify({ game: 'tarn', note: 'Every key a board of the path has ever had, with its board. Written by tools/make_data.js. A key is never used again.', keys: { ...known, ...Object.fromEntries(game.path.map((e) => [e.key, keys.face(e.board)])) } }, null, 1) + '\n');
save('golden.json', { game: 'tarn', rng, paths, deadEnds });
fs.writeFileSync(path.join(__dirname, '../kmp/shared/src/commonMain/kotlin/com/prosperincode/tarn/rules/PathBoards.kt'), kotlin);

const flat = (b) => ({ ...b.daily, ...b.endless, ...b.bonus }),
  now = flat(boards),
  old = flat(was.boards),
  changed = Object.keys(now).filter((k) => text(now[k]) !== text(old[k]));
const before = new Map(was.levels.levels.map((e) => [e.key, text(e.board)])),
  names = (list) => (list.length ? list.join(' ') : 'none');
console.log(
  `${game.path.length} path boards. New: ${names(game.path.filter((e) => !before.has(e.key)).map((e) => e.key))}. Changed: ${names(game.path.filter((e) => before.has(e.key) && before.get(e.key) !== text(e.board)).map((e) => e.key))}. ` +
    `Gone: ${names([...before.keys()].filter((k) => !game.path.some((e) => e.key === k)))}. ${deadEnds.length} lost games`,
);
console.log(`${Object.keys(now).length} made boards, ${changed.length} of them changed${changed.length ? ': ' + changed.join(' ') : ''}`);
