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
  /* everything that can happen on a board, as work that can be put down and taken up again, like a question. answer() is
     ends: the places where the cairn can rest, sorted. positions: how many there are.
     rock, root, white: the share of unfinished positions in which taking the spires, the moss or the quartz away changes the list of
     moves, or null if the board has none. spires: the same for each spire alone, in the order of the board. crossed: the empty places some move skips across, sorted, where a spire would be in the way.
     full: false if it gave up, and then the rest is only what was seen so far */
  function charting(board, cap = 200000) {
    const start = new TarnRules.Sim(board),
      { w, h, c: stones } = start,
      D = TarnRules.D,
      felt = { rock: 0, root: 0, white: 0 },
      alone = start.rock.map(() => 0),
      ends = new Set(),
      crossed = new Set();
    let open = 0;
    /* a piece only ever forbids moves. So it is enough to find one move that this piece alone forbids */
    function feel(s) {
      const only = new Set();
      let rock = 0,
        root = 0,
        white = 0;
      for (let i = 0; i < s.c.length; i++) {
        const q = s.c[i];
        if (!q) continue;
        for (let d = 0; d < 4; d++) {
          const x = (i % w) + D[d][0] * q,
            y = ((i / w) | 0) + D[d][1] * q;
          if (x < 0 || y < 0 || x >= w || y >= h || !s.c[y * w + x]) continue;
          const step = D[d][0] + D[d][1] * w,
            moss = i === s.root,
            quartz = y * w + x === s.wh;
          let shut = 0,
            by = -1;
          for (let k = 1; k < q; k++) {
            const r = s.rock.indexOf(i + step * k);
            if (r < 0) continue;
            shut++;
            by = r;
          }
          if (moss + quartz + (shut > 0) > 1) continue;
          if (shut) {
            rock = 1;
            if (shut === 1) only.add(by);
          }
          else if (moss) root = 1;
          else if (quartz) white = 1;
          else for (let k = 1; k < q; k++) if (!stones[i + step * k]) crossed.add(i + step * k);
        }
      }
      felt.rock += rock;
      felt.root += root;
      felt.white += white;
      for (const r of only) alone[r]++;
    }
    const walked = walk(start, cap, (s) => {
      if (s.solved()) {
        ends.add(+s.way());
        return;
      }
      open++;
      feel(s);
    });
    const part = (n) => n / Math.max(1, open),
      share = (has, k) => (has ? part(felt[k]) : null),
      sorted = (set) => [...set].sort((a, b) => a - b);
    walked.answer = () => ({
      ends: sorted(ends),
      positions: walked.looked,
      rock: share(start.rock.length > 0, 'rock'),
      root: share(start.root >= 0, 'root'),
      white: share(start.wh >= 0, 'white'),
      spires: alone.map(part),
      crossed: sorted(crossed),
      full: walked.all,
    });
    return walked;
  }
  /* the whole chart at once */
  function chart(board, cap, goOn = always) {
    const c = charting(board, cap);
    c.on(goOn);
    return c.answer();
  }
  return { question, ask, canFinish, charting, chart };
})();
