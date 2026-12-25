'use strict';
/* What can still become of a position. It only answers questions: it changes nothing and keeps nothing. */
const TarnOutlook = (() => {
  /* visits the positions that can be reached from sim, each once, deep first, moves in the order of moves(). It has its own list of what
     is left to do, so a deep board cannot overflow a phone's stack. look(position) returns true to stop.
     on(goOn): goes on until goOn(), asked every 64, says no, and next time from there. It gives up after cap positions.
     over: it is at an end. all: nothing was left unvisited */
  function walk(sim, cap, look) {
    const seen = new Set(),
      todo = [sim],
      w = { looked: 0, over: false, all: false, on };
    const end = (all) => {
      w.over = true;
      w.all = all;
    };
    function on(goOn) {
      while (!w.over) {
        if (!todo.length) return end(true);
        const s = todo[todo.length - 1],
          k = s.key();
        if (seen.has(k)) {
          todo.pop();
          continue;
        }
        if (seen.size >= cap) return end(false);
        if (seen.size % 64 === 0 && !goOn()) return;
        todo.pop();
        seen.add(k);
        w.looked = seen.size;
        if (look(s)) return end(false);
        const m = s.moves();
        for (let i = m.length - 1; i >= 0; i--) {
          const t = s.copy();
          t.apply(m[i]);
          todo.push(t);
        }
      }
    }
    return w;
  }
  const always = () => true;
  /* one question that can be put down and taken up again: can sim still be finished? sim must not change until it is answered.
     on(goOn) works on it, over says that it is answered, and answer() is
     can: true, false, or null when it gave up before it knew. Treat null as "it can": a wrong "lost" would be a lie.
     looked: how many positions that took */
  function question(sim, cap = 20000) {
    let can = false;
    const w = walk(sim, cap, (s) => (can = s.solved()));
    w.answer = () => ({ can: can || (w.all ? false : null), looked: w.looked });
    return w;
  }
  /* the whole answer at once */
  function ask(sim, cap, goOn = always) {
    const q = question(sim, cap);
    q.on(goOn);
    return q.answer();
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
    const w = walk(start, cap, (s) => {
      if (s.solved()) {
        ends.add(+s.way());
        return;
      }
      open++;
      const now = String(s.moves());
      for (const k of kinds) if (String(Object.assign(s.copy(), without[k]).moves()) !== now) felt[k]++;
    });
    w.on(goOn);
    const share = (k) => (without[k] ? felt[k] / Math.max(1, open) : null);
    return {
      ends: [...ends].sort((a, b) => a - b),
      positions: w.looked,
      rock: share('rock'),
      root: share('root'),
      white: share('white'),
      full: w.all,
    };
  }
  return { question, ask, canFinish, chart };
})();
