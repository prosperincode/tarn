'use strict';
/* node tests/boards.js, or as part of node tests/run.js
   Is every stored daily, endless and bonus board worth playing, and is what it says at the end true? And does the path keep the rules of
   quality (D-004 in docs/game-overhaul/DECISIONS.md)? Whether a board of the path is also lovely is judged by hand, with
   tools/workshop.js. What a board is judged by is in tools/measure.js, for both. */
const fs = require('fs'),
  path = require('path');
const load = require('../tools/load.js'),
  keys = require('../tools/keys.js'),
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

  /* ---------- the path ---------- */
  /* piles the player must read stand behind lower ones. The lake is seen from low down, so a pile of six hides what is behind it */
  const HIGH = 6;
  const hidden = (b) => {
    const s = new rules.Sim(b);
    return b.sol.filter((m) => {
      const bad = [...s.c].some((v, i) => v >= HIGH && [...s.c].some((q, j) => q && j < i && (i - j) % b.w === 0));
      s.apply(m);
      return bad;
    });
  };
  /* everything that is wrong with a path, in words */
  function wrongs(list) {
    const out = [],
      say = (key, what) => out.push(key + ': ' + what);
    for (const e of list) {
      const { key, board: b } = e;
      if (!/^p\d+$/.test(key) || list.filter((o) => o.key === key).length > 1) say(key, 'is not a key of its own');
      if (!rules.whole(b)) say(key, 'cannot be played');
      if (M.chart(b).ends.length !== b.ends) say(key, 'does not know how many places it has');
      if (typeof e.for !== 'string' || !/^[A-Z].{10,}\.$/.test(e.for)) say(key, 'does not say what it is for');
    }
    /* a board that cannot be played has been named above, and has no numbers */
    const numbers = list.filter((e) => rules.whole(e.board)).map(({ key, board: b }) => {
      const others = list.filter((o) => o.key !== key).map((o) => [o.key, o.board]);
      for (const f of M.faults(b, M.chart(b), others, FELT)) say(key, f);
      if (hidden(b).length) say(key, 'its answer has a pile behind one of six or more');
      return M.numbers(b, M.tree(b, Infinity), null);
    });
    const all = M.together(numbers);
    if (all.tall * 3 < all.boards) say('path', 'too few boards begin with a taller pile');
    if (all.long < 0.5) say('path', 'too many moves of its answers go one place only');
    return out;
  }
  same('nothing is wrong with the path', wrongs(game.path), []);
  same('five shores of ten boards', [1, 2, 3, 4, 5].map((n) => game.path.filter((o) => o.shore === n).length), [10, 10, 10, 10, 10]);
  same('and nothing else', game.path.length, 50);

  /* a key belongs to its board for ever. data/keys.json remembers every key there has been, also those that have left the path */
  const known = JSON.parse(fs.readFileSync(path.join(__dirname, '../data/keys.json'), 'utf8')).keys,
    moved = (change) => {
      const list = JSON.parse(JSON.stringify(game.path));
      change(list);
      return keys.wrong(known, list);
    };
  same('every key still has the board it was given', moved(() => {}), []);
  same('and is written down', game.path.filter((o) => !known[o.key]).map((o) => o.key), []);
  same('two boards that exchange keys', moved((p) => ([p[3].key, p[4].key] = [p[4].key, p[3].key])), ['p105', 'p104']);
  same('a stone moved', moved((p) => (p[9].board.c = [...p[9].board.c].reverse())), ['p110']);
  same('a spire taken away', moved((p) => delete p.find((o) => o.board.rock?.length).board.rock).length, 1);
  same('another answer, or a new place in the list, is fine', moved((p) => (p.reverse(), (p[0].board.sol = []))), []);

  /* and the rules bite */
  const old = require('./old_path.js'),
    spoil = (change) => {
      const list = JSON.parse(JSON.stringify(game.path));
      change(list);
      return wrongs(list);
    },
    e = (key, board) => ({ key, shore: 1, for: 'A board that must not come back.', board });
  same('old board 8 may not come back', spoil((p) => p.splice(7, 0, e('p199', old.old8))).includes('p199: spire at 6 changes the moves in 0% of positions'), true);
  same('nor a board in a mirror', spoil((p) => p.splice(7, 0, e('p199', old.old7), e('p198', { ...old.old8, rock: undefined }))).includes('p198: the same as p199'), true);
  same('nor a ring that decides nothing', spoil((p) => p.splice(7, 0, e('p199', old.old14))).includes('p199: ' + M.NO_RING), true);
  same('a board without its sentence', spoil((p) => delete p[2].for), ['p103: does not say what it is for']);
  same('an answer that is not one', spoil((p) => (p[47].board.sol[0] = [0, 0])).includes('p508: cannot be played'), true);
  same('a key twice', spoil((p) => (p[3].key = 'p105')).slice(0, 2), ['p105: is not a key of its own', 'p105: is not a key of its own']);
  same('a board that counts its places wrong', spoil((p) => p[6].board.ends--), ['p107: does not know how many places it has']);
  /* six stones, then one behind them that has to come forward */
  same('a pile behind a tall one', spoil((p) => p.splice(7, 0, e('p199', { w: 2, h: 3, c: [1, 1, 0, 0, 5, 1], sol: [[5, 2], [1, 2], [0, 1]], ends: 1 }))).includes('p199: its answer has a pile behind one of six or more'), true);
  same(
    'only low boards, and only short moves',
    spoil((p) => p.forEach((o, i) => Object.assign(o, { key: 'p' + (601 + i), board: old.old1 }))).filter((w) => w.startsWith('path')),
    ['path: too few boards begin with a taller pile', 'path: too many moves of its answers go one place only'],
  );

  /* the first shore: 1 cannot be lost, 2 and 3 seldom, 4 half the time, then it gets harder, with a rest on 7. In hundredths */
  const shore = game.path.filter((o) => o.shore === 1),
    judged = shore.map(({ board: b }) => M.numbers(b, M.tree(b, Infinity), null)),
    luck = judged.map((n) => n.chance);
  const RANGE = [[1, 1], [0.7, 1], [0.7, 1], [0.4, 0.5], [0.3, 0.4], [0.2, 0.3], [0.3, 0.45], [0.18, 0.25], [0.12, 0.18], [0.06, 0.1]];
  same('the first shore has ten boards', shore.length, 10);
  same('each is as hard as it should be', luck.map((v, i) => v >= RANGE[i][0] && v <= RANGE[i][1]), RANGE.map(() => true));
  same('the rest is easier than its neighbours', luck[6] > luck[5] && luck[6] > luck[7], true);
  same('the hardest is the last, and easier than old board 9', [Math.min(...luck) === luck[9], luck[9] > M.tree(old.old9, Infinity).of(new rules.Sim(old.old9)).chance], [true, true]);
  same('no pieces yet', shore.filter(({ board: b }) => b.rock || [b.root, b.white, b.ring].some((v) => v !== undefined)), []);
  same('four or more begin with a taller pile, and half of the moves are long', [M.together(judged).tall >= 4, M.together(judged).long >= 0.5], [true, true]);
  same('the first move of board 2 goes two places', judged[1].step, 2);
  same('the rest can end in two places or more', shore[6].board.ends >= 2, true);

  /* the other shores. Each begins easier than the shore before it ended, gets harder, and rests on 7, or on 6. shows: what the first board
     has to show, by its numbers */
  const chances = [luck],
    first30 = (v) => v.felt >= 0.3 && v.shut > 0,
    has = (b) => [b.root !== undefined && 'moss', !!b.rock?.length && 'spire', b.white !== undefined && 'quartz', b.ring !== undefined && 'ring'].filter(Boolean).join(' ');
  for (const { n, shows, kinds, stones, rest, range } of [
    {
      n: 2,
      shows: first30,
      kinds: Array(10).fill('moss'),
      stones: [6, 9],
      rest: 6,
      range: [[1, 1], [0.4, 0.6], [0.4, 0.5], [0.3, 0.4], [0.22, 0.3], [0.17, 0.22], [0.4, 0.5], [0.1, 0.15], [0.07, 0.1], [0.03, 0.06]],
    },
    {
      n: 3,
      shows: first30,
      kinds: Array(10).fill('spire'),
      stones: [7, 9],
      rest: 6,
      range: [[0.3, 0.4], [0.22, 0.3], [0.14, 0.2], [0.1, 0.14], [0.06, 0.1], [0.05, 0.06], [0.2, 0.3], [0.04, 0.05], [0.025, 0.04], [0.01, 0.025]],
    },
    {
      n: 4,
      shows: first30,
      kinds: [...Array(7).fill('quartz'), ...Array(3).fill('spire quartz')],
      stones: [7, 10],
      rest: 5,
      range: [[0.2, 0.3], [0.2, 0.25], [0.15, 0.2], [0.1, 0.15], [0.05, 0.1], [0.3, 0.4], [0.04, 0.05], [0.02, 0.03], [0.012, 0.02], [0.007, 0.012]],
    },
    {
      n: 5,
      shows: (v, b) => v.rests === 2 && b.anywhere === 1 && v.chance >= 0.4,
      kinds: [...Array(6).fill('ring'), 'spire ring', 'quartz ring', 'spire ring', 'spire quartz ring'],
      stones: [7, 12],
      rest: 5,
      range: [[0.4, 0.6], [0.2, 0.3], [0.13, 0.2], [0.1, 0.13], [0.05, 0.1], [0.25, 0.4], [0.03, 0.05], [0.02, 0.03], [0.01, 0.02], [0.002, 0.007]],
    },
  ]) {
    const list = game.path.filter((o) => o.shore === n).map((o) => o.board),
      nums = list.map((b) => M.numbers(b, M.tree(b, Infinity), M.chart(b))),
      ch = nums.map((v) => v.chance),
      last = chances.at(-1),
      { ring, ...free } = list[0];
    chances.push(ch);
    same(`shore ${n}: ten boards, each with the pieces it should have and no other`, list.map(has), kinds);
    same(`shore ${n}: neither too few stones nor too many`, nums.every((v) => v.stones >= stones[0] && v.stones <= stones[1]), true);
    same(`shore ${n}: each is as hard as it should be`, ch.map((v, i) => v >= range[i][0] && v <= range[i][1]), range.map(() => true));
    same(`shore ${n}: harder from board to board, but for the rest`, ch.every((v, i) => !i || i === rest || v < ch[i === rest + 1 ? rest - 1 : i - 1]), true);
    same(`shore ${n}: begins easier than the shore before it ended, and ends harder`, [ch[0] > last[9], ch[9] < last[9]], [true, true]);
    same(`shore ${n}: its first board shows what is new`, shows(nums[0], { anywhere: M.tree(free, Infinity).of(new rules.Sim(free)).chance }), true);
    same(`shore ${n}: a third begin with a taller pile, and half of the moves are long`, [M.together(nums).tall >= 4, M.together(nums).long >= 0.5], [true, true]);
  }
  const moss = game.path.find((o) => o.shore === 2).board,
    [mx, my] = [moss.root % moss.w, (moss.root / moss.w) | 0];
  same('the first moss stands inside the board, not on its edge', [mx > 0 && mx < moss.w - 1, my > 0 && my < moss.h - 1], [true, true]);
  same('one spire, then two', game.path.filter((o) => o.shore === 3).map((o) => o.board.rock.length), [1, 1, 1, 1, 2, 2, 1, 2, 2, 2]);

  /* quartz. Nothing can land on it, so its pile always makes the last move. On the first board it also has to make the first one. On 2 to 5
     it moves in time as well, and on 7 to 10 it is kept free: it moves once, at the end */
  const quartz = game.path.filter((o) => o.shore === 4).map((o) => o.board),
    walks = quartz.map((b) => {
      const s = new rules.Sim(b);
      return b.sol.flatMap((m, i) => (m[0] === s.wh ? (s.apply(m), [b.sol.length - i]) : (s.apply(m), [])));
    }),
    start = new rules.Sim(quartz[0]),
    lives = M.tree(quartz[0], Infinity);
  same(
    'the first quartz has to move first',
    start.moves().filter((m) => {
      const s = start.copy();
      s.apply(m);
      return lives.of(s).chance > 0;
    }).map((m) => m[0]),
    [quartz[0].white],
  );
  same('the quartz always makes the last move', walks.map((l) => l.at(-1)), Array(10).fill(1));
  same('it moves in time, then it is kept free', [walks.slice(1, 5).every((l) => l.length > 1), walks.slice(6).every((l) => l.length === 1)], [true, true]);

  /* the ring. Everywhere it is easier to build a cairn than to build it in the ring (M.faults asks for a second place to stand) */
  const last = game.path.at(-1).board;
  same('the last board is the hardest, with twelve stones', [Math.min(...chances.flat()) === chances[4][9], sum(last)], [true, 12]);

  console.log(`path: ${game.path.length} boards. Random games won on each shore: ${chances.map((l) => l.map((v) => (v < 0.1 ? +(v * 100).toFixed(1) : Math.round(v * 100)) + '%').join(' ')).join(' | ')}`);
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
