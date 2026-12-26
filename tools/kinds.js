'use strict';
/* Boards of the path by what they are, for recordings and tests. The path may change at any time: whoever needs the first board with moss
   asks for that, and never for a key. Give it what load.js returns. */
module.exports = ({ game, rules: T, outlook }) => {
  const { path } = game;
  const find = (what, fits) => {
    const e = path.find((one) => fits(one.board));
    if (!e) throw new Error(`the path has no ${what} any more. Whatever needs one needs a board of its own`);
    return e.key;
  };
  const plain = (b) => [b.root, b.white, b.ring].every((v) => v === undefined) && !(b.rock || []).length;
  /* the first way to be left without a move after n moves, or null */
  const stuck = (b, n) => {
    const look = (s, play) => {
      if (play.length === n) return s.stuck() ? play : null;
      for (const m of s.moves()) {
        const t = s.copy();
        t.apply(m);
        const found = look(t, [...play, m]);
        if (found) return found;
      }
      return null;
    };
    return look(new T.Sim(b), []);
  };
  return {
    board: (key) => path.find((e) => e.key === key).board,
    /* 0 is the first, -1 the last */
    at: (n) => path.at(n).key,
    /* the same within a shore, 1 to 5 */
    shore: (s, n = 0) => path.filter((e) => e.shore === s).at(n).key,
    moss: (moves = 0) => find(`board with moss and ${moves} moves`, (b) => b.root !== undefined && b.sol.length >= moves),
    quartz: () => find('board with quartz', (b) => b.white !== undefined),
    ring: () => find('board with a ring', (b) => b.ring !== undefined),
    /* everything at once */
    rich: (moves = 0) => find(`board with spires, quartz and a ring and ${moves} moves`, (b) => (b.rock || []).length && b.white !== undefined && b.ring !== undefined && b.sol.length >= moves),
    plain: (moves) => find(`board without pieces and with ${moves} moves`, (b) => plain(b) && b.sol.length >= moves),
    /* a pile that can go right and down at once */
    corner: () =>
      find('board with a pile that can go right and down', (b) => {
        const s = new T.Sim(b);
        return b.c.some((v, i) => v && s.land(i, 0) >= 0 && s.land(i, 1) >= 0);
      }),
    /* the cairn can rest on so many places or more */
    many: (n) => find(`board with ${n} resting places`, (b) => b.ends >= n),
    /* the first and the last of these places that is not the one of the stored answer */
    elsewhere: (key) => {
      const b = path.find((e) => e.key === key).board,
        s = new T.Sim(b);
      b.sol.forEach((m) => s.apply(m));
      const others = outlook.chart(b).ends.filter((i) => String(i) !== s.way());
      return [others[0], others.at(-1)];
    },
    stuck,
    /* the first that can be stuck after n moves */
    trap: (n) => find(`board that is stuck after ${n} moves`, (b) => stuck(b, n)),
  };
};
