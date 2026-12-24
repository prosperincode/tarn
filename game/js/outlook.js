'use strict';
/* What can still become of a position. It only answers questions: it changes nothing and keeps nothing. */
const TarnOutlook = (() => {
  /* visits the positions that can be reached from sim, each once, deep first, moves in the order of moves(). It has its own list of what
     is left to do, so a deep board cannot overflow a phone's stack. look(position) returns true to stop.
     It gives up after cap positions, or when goOn(), asked every 256, says no. all: nothing was left unvisited */
  function walk(sim, cap, goOn, look) {
    const seen = new Set(),
      todo = [sim];
    while (todo.length) {
      const s = todo.pop(),
        k = s.key();
      if (seen.has(k)) continue;
      if (seen.size >= cap || (seen.size % 256 === 0 && !goOn())) return { looked: seen.size, all: false };
      seen.add(k);
      if (look(s)) return { looked: seen.size, all: false };
      const m = s.moves();
      for (let i = m.length - 1; i >= 0; i--) {
        const t = s.copy();
        t.apply(m[i]);
        todo.push(t);
      }
    }
    return { looked: seen.size, all: true };
  }
  const always = () => true;
  /* can: true, false, or null when it gave up before it knew. Treat null as "it can": a wrong "lost" would be a lie.
     looked: how many positions that took */
  function ask(sim, cap = 20000, goOn = always) {
    let can = false;
    const { looked, all } = walk(sim, cap, goOn, (s) => (can = s.solved()));
    return { can: can || (all ? false : null), looked };
  }
  const canFinish = (sim, cap, goOn) => ask(sim, cap, goOn).can;
  /* everything that can happen on a board.
     ends: the places where the cairn can rest, sorted. positions: how many there are.
     rock, root, white: the share of unfinished positions in which taking the spires, the moss or the quartz away changes the list of
     moves, or null if the board has none. full: false if it gave up, and then the rest is only what was seen so far */
  function chart(board, cap = 200000, goOn = always) {
    const start = new TarnRules.Sim(board),
      without = {};
    if (start.rock.length) without.rock = { rock: [] };
    if (start.root >= 0) without.root = { root: -1 };
    if (start.wh >= 0) without.white = { wh: -1 };
    const kinds = Object.keys(without),
      felt = { rock: 0, root: 0, white: 0 },
      ends = new Set();
    let open = 0;
    const { looked, all } = walk(start, cap, goOn, (s) => {
      if (s.solved()) {
        ends.add(+s.way());
        return;
      }
      open++;
      const now = String(s.moves());
      for (const k of kinds) if (String(Object.assign(s.copy(), without[k]).moves()) !== now) felt[k]++;
    });
    const share = (k) => (without[k] ? felt[k] / Math.max(1, open) : null);
    return {
      ends: [...ends].sort((a, b) => a - b),
      positions: looked,
      rock: share('rock'),
      root: share('root'),
      white: share('white'),
      full: all,
    };
  }
  return { ask, canFinish, chart };
})();
