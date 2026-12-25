'use strict';
/* Makes the daily, endless and bonus boards, each from its number, the same on every device. How much work it may be is counted in
   positions and not in time, so that a slow phone stops at the same place as a fast one. */
const TarnMaker = (() => {
  /* one: positions a chart may look at. all: positions for one board, over all its tries. solve: positions in which a new answer must be
     found when a spire has closed the old one. felt: the share of positions in which a piece must change the moves */
  const LIMIT = { tries: 24, one: 20000, all: 60000, solve: 1000, felt: 0.1 };
  const SEED = { d: [5, 0], e: [70001, 900007], b: [900001, 5000011] };

  /* endless boards grow from 7 or 8 stones to 11, and every fifth is an easy one */
  function size(k, n) {
    if (k === 'd') return 8 + (n % 3);
    if (k === 'b') return size('e', 19 + n);
    if (n % 5 === 0 || n <= 10) return 7 + (n % 2);
    return n <= 20 ? 8 + (n % 2) : n <= 30 ? 8 + (n % 3) : 9 + (n % 3);
  }
  /* spires leave so much open that a larger board could not be charted */
  function recipe(k, n) {
    const t = seeded(n * 17 + SEED[k][0]).int(0, 5),
      o = { n: size(k, n), rock: 0 };
    if (t === 1) o.root = 1;
    if (t === 2 || t === 4) o.white = 1;
    if (t === 3) {
      o.n = Math.min(9, o.n);
      o.rock = 3;
    }
    if (t === 4) {
      o.n = Math.min(10, o.n);
      o.rock = 2;
    }
    return o;
  }
  /* always building the tallest pile finishes the board */
  function easy(b) {
    for (let g = 0; g < 6; g++) {
      const v = new TarnRules.Sim(b),
        p = seeded(g + 3);
      for (let m = v.moves(); m.length && !v.solved(); m = v.moves()) {
        const top = Math.max(...m.map((z) => v.gain(z)));
        v.apply(p.pick(m.filter((z) => v.gain(z) === top)));
      }
      if (v.solved()) return true;
    }
    return false;
  }

  /* Yields whenever goOn says no, and goes on from there when it is asked again. Returns the board.
     In this order, cheapest first: always building the tallest pile fails, the chart is complete, every piece changes the moves often
     enough, and without moss the cairn has two places to rest or more. The first board that passes everything is taken, or else the one
     with most places among those that pass all but the last. If no spire can be placed at all, it goes without */
  function* making(k, n, goOn) {
    const want = recipe(k, n),
      seed = (q) => n * 101 + q * 7919 + SEED[k][1];
    let left = LIMIT.all;
    const bare = (q, o) => {
      const s = TarnRules.make(seed(q), o);
      return s && TarnRules.trim(s);
    };
    function* chart(b) {
      const c = TarnOutlook.charting(b, Math.min(LIMIT.one, left));
      while ((c.on(goOn), !c.over)) yield;
      const a = c.answer();
      left -= a.positions;
      return a;
    }
    const felt = (c) => [c.root, c.white, ...c.spires].every((v) => v === null || v >= LIMIT.felt);
    /* stands spires in the way, one at a time, four places tried for each. Fewer than wanted is fine, none is not */
    function* spires(b, c, r) {
      const places = r.shuffle(c.crossed.slice());
      for (let i = 0; i < want.rock; i++)
        for (let t = 0; t < 4 && places.length; ) {
          const at = places.pop();
          /* no pile gets this far any more, since an earlier spire */
          if (!c.crossed.includes(at)) continue;
          t++;
          const more = { ...b, rock: [...(b.rock || []), at] },
            seen = yield* chart(more);
          if (!seen.full || !seen.ends.length || !felt(seen)) continue;
          b = more;
          c = seen;
          break;
        }
      if (!b.rock) return null;
      if (!TarnRules.answered(b)) {
        const a = TarnRules.solve(new TarnRules.Sim(b), Math.min(LIMIT.solve, left));
        left -= a.n;
        if (!a.sol) return null;
        b.sol = a.sol;
      }
      return [b, c];
    }
    let best = null,
      spare = null; /* the best one without the spires it should have had */
    for (let q = 0; q < LIMIT.tries && left > 0; q++) {
      if (!goOn()) yield;
      let b = bare(q, { n: want.n, root: want.root, white: want.white });
      if (!b || easy(b)) continue;
      let c = yield* chart(b);
      /* a spire never adds a place to rest */
      if (!c.full || !felt(c) || (best && c.ends.length <= best.ends)) continue;
      if (want.rock) {
        if (!spare || c.ends.length > spare.ends) spare = { ...b, ends: c.ends.length };
        const s = yield* spires(b, c, seeded(seed(q) + 31));
        if (!s || easy(s[0])) continue;
        [b, c] = s;
      }
      b.ends = c.ends.length;
      if (want.root || b.ends > 1) return b;
      if (!best || b.ends > best.ends) best = b;
    }
    if (best || spare) return best || spare;
    /* no work was left to count its places */
    let last = null;
    for (let q = 0; q < LIMIT.tries; q++) {
      const b = bare(q, { n: want.n });
      if (!b) continue;
      last = { ...b, ends: 0 };
      if (!easy(b)) break;
    }
    return last;
  }
  /* the whole board at once */
  function make(k, n) {
    return making(k, n, () => true).next().value;
  }
  return { make, making, easy, LIMIT };
})();
