'use strict';
/* What a board is like in numbers, and whether it may be used. The board workshop and tests/boards.js both ask here, so that they judge
   alike. Give it what load.js returns. */

/* the least share of positions in which a piece must change the moves (D-004). Written here and not taken from the maker, so that the
   maker cannot change it for the tests */
const FELT = 0.1;
/* a board with more positions than this is not counted. The light gives up at the same number, so on a counted board it always knows */
const ONE = 20000;
const GAMES = 400;

module.exports = ({ rules: T, outlook, seeded }) => {
  const mean = (list) => list.reduce((a, v) => a + v, 0) / list.length;
  const after = (s, m) => {
    const t = s.copy();
    t.apply(m);
    return t;
  };

  /* the pieces of a board with the share of positions in which each changes the moves, from its chart */
  const pieces = (b, c) => [
    ...(c.root === null ? [] : [{ what: 'moss', at: b.root, share: c.root }]),
    ...(c.white === null ? [] : [{ what: 'quartz', at: b.white, share: c.white }]),
    ...c.spires.map((share, i) => ({ what: 'spire', at: b.rock[i], share })),
  ];
  const idle = (b, c, least = FELT) => pieces(b, c).filter((p) => p.share < least);

  /* the same text for every board that differs only by turning, mirroring, empty edges or spires. Spires do not count because a board
     that is another one with a spire added is not a new board: that was old board 8 */
  function looks(board) {
    const b = T.trim({ sol: [], ...board }),
      all = [];
    for (let turn = 0; turn < 8; turn++) {
      const w = turn & 1 ? b.h : b.w,
        h = turn & 1 ? b.w : b.h,
        from = (i) => {
          let x = i % w,
            y = (i / w) | 0;
          if (turn & 2) x = w - 1 - x;
          if (turn & 4) y = h - 1 - y;
          return turn & 1 ? x * b.w + y : y * b.w + x;
        };
      let t = w + 'x' + h;
      for (let i = 0; i < b.c.length; i++) {
        const j = from(i);
        t += ' ' + b.c[j] + (j === b.root ? 'm' : '') + (j === b.white ? 'q' : '') + (j === b.ring ? 'r' : '');
      }
      all.push(t);
    }
    return all.sort()[0];
  }

  /* the last pile can stand in one place only, so the ring asks for nothing. With moss it is always so */
  const NO_RING = 'the ring decides nothing: the cairn can stand nowhere else';
  /* why a board may not be used, in words: too large to count, rule 1, a piece that hardly matters, and rule 2, a board that is there already. others: a list
     of [key, board] */
  const faults = (b, c, others = [], least = FELT) => [
    ...(c.full ? [] : [`more than ${ONE} positions`]),
    ...idle(b, c, least).map((p) => `${p.what} at ${p.at} changes the moves in ${Math.round(p.share * 100)}% of positions`),
    ...(b.ring === undefined || tree(b, Infinity).rests.size > 1 ? [] : [NO_RING]),
    ...others.filter(([, o]) => looks(o) === looks(b)).map(([key]) => `the same as ${key}`),
  ];

  /* Every position of a board, by its key, each with
     chance: how likely a player who moves at random finishes from here
     long: the most moves of more than one place that a finish from here can have, or -1 if there is none
     next: the move that begins such a finish. Among equals the longest move, then the first.
     rests: the places where a last pile can stand, in the ring or not. null if there are more than cap positions */
  function tree(b, cap = ONE) {
    const at = new Map(),
      rests = new Set();
    let full = true;
    const visit = (s) => {
      const k = s.key(),
        known = at.get(k);
      if (known) return known;
      if (at.size >= cap) full = false;
      const here = { chance: 0, long: -1, next: null };
      if (!full) return here;
      at.set(k, here);
      if (s.piles() === 1) rests.add(+s.way());
      if (s.solved()) {
        here.chance = 1;
        here.long = 0;
        return here;
      }
      const moves = s.moves();
      let step = 0;
      for (const m of moves) {
        const then = visit(after(s, m)),
          q = s.c[m[0]],
          long = then.long + (q > 1);
        here.chance += then.chance / moves.length;
        if (then.long < 0 || long < here.long || (long === here.long && q <= step)) continue;
        here.long = long;
        here.next = m;
        step = q;
      }
      return here;
    };
    visit(new T.Sim(b));
    return full ? { at, rests, of: (s) => at.get(s.key()) } : null;
  }
  /* the finish with the most long moves: what hints and tests play */
  function answer(b, t) {
    const sol = [];
    for (const s = new T.Sim(b); !s.solved(); s.apply(sol[sol.length - 1])) sol.push(t.of(s).next);
    return sol;
  }

  /* a player who moves at random: the share of games won, and in the others, which move lost the board, on average */
  function random(b, t) {
    const lost = [];
    for (let g = 0; g < GAMES; g++) {
      const s = new T.Sim(b),
        r = seeded(g * 13 + 5);
      for (let k = 1; !s.solved(); k++) {
        s.apply(r.pick(s.moves()));
        if (t.of(s).long >= 0) continue;
        lost.push(k);
        break;
      }
    }
    return { wins: (GAMES - lost.length) / GAMES, lost: lost.length ? mean(lost) : null };
  }

  /* the chance that always building the tallest pile finishes the board, when the dice choose among equals. The maker asks something
     smaller, easy(), which only tries six games */
  function tallest(b) {
    const at = new Map();
    const go = (s) => {
      if (s.solved()) return 1;
      const k = s.key(),
        moves = s.moves();
      if (!moves.length) return 0;
      if (at.has(k)) return at.get(k);
      const top = Math.max(...moves.map((m) => s.gain(m))),
        v = mean(moves.filter((m) => s.gain(m) === top).map((m) => go(after(s, m))));
      at.set(k, v);
      return v;
    };
    return go(new T.Sim(b));
  }

  /* what can be said of a board without looking further than its first position */
  function opening(b) {
    const s = new T.Sim(b),
      piles = b.c.filter((v) => v);
    return {
      stones: s.n,
      moves: piles.length - 1,
      across: b.w,
      down: b.h,
      tall: Math.max(...piles),
      talls: piles.filter((v) => v > 1).length,
      firsts: s.moves().length,
      shut: new T.Sim({ w: b.w, h: b.h, c: b.c }).moves().length - s.moves().length,
    };
  }
  /* every other number the workshop shows, and that an idea may ask for. t: its tree, c: its chart, or null if it has no pieces.
     random() is apart because its 400 games are the slow part */
  function numbers(b, t, c) {
    const s = new T.Sim(b),
      start = t.of(s),
      living = () => s.moves().filter((m) => t.of(after(s, m)).long >= 0).length,
      first = living(),
      steps = b.sol.map((m) => {
        const seen = { share: living() / s.moves().length, q: s.c[m[0]] };
        s.apply(m);
        return seen;
      }),
      far = steps.filter((v) => v.q > 1).length,
      felt = c ? pieces(b, c).map((p) => p.share) : [];
    return {
      ...opening(b),
      chance: start.chance,
      first,
      open: first / opening(b).firsts,
      narrow: Math.min(...steps.map((v) => v.share)),
      felt: felt.length ? Math.min(...felt) : null,
      ends: b.ring === undefined ? t.rests.size : +t.rests.has(b.ring),
      rests: t.rests.size,
      far,
      long: far / b.sol.length,
      step: steps[0].q,
      positions: t.at.size,
      tallest: tallest(b),
    };
  }
  /* how hard a board is, as one number: how many times in a row a coin must fall right to be as lucky as the random player who finishes it */
  const hard = (n) => -Math.log2(n.chance);

  /* rules 4 and 5 are about a whole set of boards: how many begin with a taller pile, and how long the moves of their answers are */
  const together = (list) => ({
    boards: list.length,
    tall: list.filter((n) => n.tall > 1).length,
    long: list.length ? mean(list.map((n) => n.long)) : 0,
  });

  return { pieces, idle, looks, faults, tree, answer, random, tallest, opening, numbers, hard, together, chart: (b) => outlook.chart(b, ONE), FELT, ONE, GAMES, NO_RING };
};
