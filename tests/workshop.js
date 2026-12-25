'use strict';
/* node tests/workshop.js, or as part of node tests/run.js
   Are the numbers true by which boards for the path are chosen? Each is found again here in another way. And does the workshop refuse
   what it must, and make the same sheet twice? */
const { search, sheet, judge, facts, picture, trail, M } = require('../tools/workshop.js');
const load = require('../tools/load.js');

module.exports = function workshop(same) {
  const { rules: T, outlook } = load(),
    path = Object.fromEntries(trail),
    old = require('./old_path.js');

  /* ---------- what it refuses ---------- */
  const faults = (key, others) => M.faults(old[key], M.chart(old[key]), others.map((k) => [k, old[k]]));
  same('old7 alone is good', faults('old7', []), []);
  same('old7 beside old8 is refused', faults('old7', ['old8']), ['the same as old8']);
  same('old8 beside old7 is refused', faults('old8', ['old7']).slice(1), ['the same as old7']);
  same('old8 alone is refused for its spire', faults('old8', []), ['spire at 6 changes the moves in 0% of positions']);
  same('of the old path only old7 and old8 are the same', new Set(Object.values(old).map(M.looks)).size, 15);
  same('of the path no two', new Set(trail.map(([, b]) => M.looks(b))).size, trail.length);

  same('old13 needs its ring', faults('old13', []), []);
  same('a tenth is the line: old14 has spires at 4% and at 0', faults('old14', []).slice(0, 2), ['spire at 17 changes the moves in 4% of positions', 'spire at 8 changes the moves in 0% of positions']);
  same('and a ring for nothing', faults('old14', [])[2], M.NO_RING);
  same('the line itself', [M.idle({ root: 3 }, { root: 0.0999, white: null, spires: [] }).length, M.idle({ root: 3 }, { root: 0.1, white: null, spires: [] }).length], [1, 0]);

  /* turned and mirrored by its own rule here: every place of the new board says where it was */
  const turned = (b, w, h, was) => {
    const to = (i) => (i === undefined ? undefined : [...Array(w * h).keys()].find((j) => was(j % w, (j / w) | 0) === i));
    return { w, h, c: [...Array(w * h).keys()].map((j) => b.c[was(j % w, (j / w) | 0)]), root: to(b.root), white: to(b.white), ring: to(b.ring), rock: (b.rock || []).map(to) };
  };
  for (const key of ['old6', 'old15', 'old16']) {
    const b = old[key],
      quarter = (o) => turned(o, o.h, o.w, (x, y) => (o.h - 1 - x) * o.w + y),
      mirror = turned(b, b.w, b.h, (x, y) => y * b.w + b.w - 1 - x);
    for (let o = b, q = mirror, i = 0; i < 4; i++, o = quarter(o), q = quarter(q)) same(`${key} turned ${i} times, and in a mirror`, [M.looks(o), M.looks(q)], [M.looks(b), M.looks(b)]);
    const wide = { w: b.w + 1, h: b.h, c: [], root: undefined };
    for (let y = 0; y < b.h; y++) wide.c.push(...b.c.slice(y * b.w, (y + 1) * b.w), 0);
    const at = (i) => (i === undefined ? undefined : ((i / b.w) | 0) * wide.w + (i % b.w));
    same(key + ' with an empty column', M.looks({ ...wide, root: at(b.root), white: at(b.white), ring: at(b.ring) }), M.looks(b));
    same(key + ' without spires', M.looks({ ...b, rock: undefined }), M.looks(b));
    const first = b.c.findIndex((v, i) => v && ![b.root, b.white, b.ring].includes(i));
    same(key + ' with one stone more is another', M.looks({ ...b, c: b.c.map((v, i) => v + (i === first)) }) === M.looks(b), false);
    for (const k of ['root', 'white', 'ring']) if (b[k] !== undefined) same(`${key} with its ${k} elsewhere is another`, M.looks({ ...b, [k]: first }) === M.looks(b), false);
  }

  /* ---------- its numbers, in another way: every game that can be played, one after another, with nothing remembered ---------- */
  function all(b) {
    const out = { chance: 0, answers: [], rests: new Set(), tallest: 0 };
    (function tall(s, chance) {
      if (s.solved()) return void (out.tallest += chance);
      const m = s.moves(),
        height = (one) => {
          const t = s.copy();
          return t.c[t.apply(one)];
        },
        top = m.filter((one) => m.every((other) => height(other) <= height(one)));
      for (const one of top) {
        const t = s.copy();
        t.apply(one);
        tall(t, chance / top.length);
      }
    })(new T.Sim(b), 1);
    (function go(s, chance, play) {
      if (s.piles() === 1) out.rests.add(+s.way());
      if (s.solved()) {
        out.chance += chance;
        out.answers.push(play);
        return;
      }
      const m = s.moves();
      for (const one of m) {
        const t = s.copy();
        t.apply(one);
        go(t, chance / m.length, [...play, one]);
      }
    })(new T.Sim(b), 1, []);
    return out;
  }
  const far = (b, sol) => {
    const s = new T.Sim(b);
    return sol.filter((m) => {
      const q = s.c[m[0]];
      s.apply(m);
      return q > 1;
    }).length;
  };
  /* the move that loses a random game, on average over the lost games: exactly, and how widely it is spread */
  function losing(b) {
    const at = [],
      known = new Map(),
      can = (s) => {
        const k = s.key();
        if (!known.has(k)) known.set(k, outlook.canFinish(s, 200000));
        return known.get(k);
      };
    (function go(s, chance, k) {
      if (s.solved()) return;
      const m = s.moves();
      for (const one of m) {
        const t = s.copy();
        t.apply(one);
        if (can(t)) go(t, chance / m.length, k + 1);
        else at[k] = (at[k] || 0) + chance / m.length;
      }
    })(new T.Sim(b), 1, 1);
    const all = at.reduce((a, v) => a + v, 0),
      mean = at.reduce((a, v, k) => a + v * k, 0) / all;
    return { all, mean, wide: Math.sqrt(at.reduce((a, v, k) => a + v * (k - mean) ** 2, 0) / all) };
  }
  const near = (v) => Math.round(v * 1e9) / 1e9;
  function numbers(key, b) {
    const { n, c } = judge(b),
      t = M.tree(b),
      best = M.answer(b, t),
      s = new T.Sim(b),
      can = (m) => {
        const next = s.copy();
        next.apply(m);
        return outlook.canFinish(next, 200000);
      };
    same(key + ' first moves', [n.first, n.firsts], [s.moves().filter(can).length, s.moves().length]);
    let thin = 1;
    for (const m of b.sol) {
      thin = Math.min(thin, s.moves().filter(can).length / s.moves().length);
      s.apply(m);
    }
    same(key + ' narrowest point', near(n.narrow), near(thin));
    same(key + ' positions and places', [n.positions, n.ends], [c.positions, c.ends.length]);
    same(key + ' its best answer finishes it', T.answered({ ...b, sol: best }), true);
    /* 400 games, 4 times the usual error and a little for small chances */
    same(key + ' random games agree with the exact chance', Math.abs(n.wins - n.chance) < 0.005 + 0.2 * Math.sqrt(n.chance * (1 - n.chance)), true);
    if (n.moves > 6) return;
    const a = all(b);
    same(key + ' exact chance', near(n.chance), near(a.chance));
    same(key + ' places in the ring or not', n.rests, a.rests.size);
    same(key + ' always the tallest', near(n.tallest), near(a.tallest));
    if (n.lost !== null) {
      const l = losing(b);
      same(key + ' the move that loses', Math.abs(n.lost - l.mean) < 0.01 + (4 * l.wide) / Math.sqrt(M.GAMES * l.all), true);
    }
    same(key + ' no answer has more long moves', far(b, best), Math.max(...a.answers.map((sol) => far(b, sol))));
  }
  for (const [key, b] of [...Object.entries(old), ...trail.filter(([, b]) => !Object.values(old).some((o) => JSON.stringify(o) === JSON.stringify(b)))]) numbers(key, b);
  same('never lost', judge(old.old1).n.lost, null);
  /* a tie that the dice decide is not "fails" */
  const lucky = { w: 5, h: 4, c: [0, 0, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 1, 1, 1, 0, 1] };
  same('the tallest pile finishes this one half the time', near(M.tallest(lucky)), 0.5);
  const shares = Object.values(old).map((b) => judge(b).n.wins);
  same('a share of games is a whole number of games', shares, shares.map((v) => Math.round(v * M.GAMES) / M.GAMES));
  same('more positions than allowed are not counted', M.tree(old.old4, 111), null);
  same('just enough', M.tree(old.old4, 112).at.size, 112);

  /* one card, word for word. Its numbers were found by a program in Python that shares nothing with these files */
  const known = { w: 4, h: 3, c: [1, 2, 0, 2, 0, 0, 0, 1, 1, 1, 0, 1], sol: [[1, 0], [7, 1], [11, 3], [9, 2], [8, 3], [0, 0]], ends: 1, rock: [5, 10] },
    { n, c } = judge(known);
  same(
    'a whole card',
    facts({ board: known, n: { ...n, wins: 0.06, lost: 1.44 }, felt: M.pieces(known, c) }).map((v) => v.join(': ')),
    [
      'Random player finishes: 6% of 400 games. Exactly: 1 in 20.2',
      'When it loses: on move 1.4 of 6',
      'First moves that keep it alive: 3 of 9',
      'Narrowest point of the answer: 33% of the moves live',
      'Spire, column 2, row 2: changes 28% of positions',
      'Spire, column 3, row 3: changes 26% of positions',
      'Resting places: 1',
      'Moves further than one place: 4 of 6',
      'Tallest pile at the start: 2',
      'Always the tallest pile: fails',
      'Positions: 104',
    ],
  );
  const ten = judge(old.old10);
  same('where a piece stands', facts({ board: old.old10, n: ten.n, felt: M.pieces(old.old10, ten.c) })[4][0], 'Quartz, column 2, row 1');
  same('the numbers that only an idea asks for', [n.stones, n.moves, n.across, n.down, n.tall, n.talls, n.shut, n.step, near(n.open), near(n.long), near(n.felt)], [9, 6, 4, 3, 2, 2, 1, 2, near(3 / 9), near(4 / 6), near(c.spires[1])]);
  same('two sets of three', M.together([{ tall: 1, long: 0 }, { tall: 2, long: 0.5 }, { tall: 3, long: 1 }]), { boards: 3, tall: 2, long: 0.5 });
  /* what stands where on the picture: each shape with its middle */
  const drawn = (b, m) => [...picture(b, m).matchAll(/class="(ring|spire|pile moss|pile|quartz|move)"(?: cx="(\d+)" cy="(\d+)"| d="M(\d+) (\d+))/g)].map((v) => [v[1], +(v[2] ?? v[4]), +(v[3] ?? v[5])].join(' '));
  same('a picture', drawn({ w: 3, h: 2, c: [2, 0, 1, 1, 0, 1], root: 2, white: 3, ring: 5, rock: [4] }, [0, 0]), ['pile 20 20', 'pile moss 100 20', 'pile 20 60', 'quartz 20 47', 'spire 60 46', 'ring 100 60', 'pile 100 60', 'move 32 20']);
  same('and its counts', [...picture(known).matchAll(/>(\d+)<\/text>/g)].map((v) => +v[1]), known.c.filter((v) => v));

  /* the old path rose, with a rest on board 12. The measure of difficulty must say so too */
  const hard = Object.values(old).map((b) => M.hard(judge(b).n)),
    mean = (a, b) => hard.slice(a, b).reduce((x, v) => x + v, 0) / (b - a);
  same('the old path gets harder, four boards at a time', [mean(0, 4) < mean(4, 8), mean(4, 8) < mean(8, 12), mean(8, 12) < mean(12, 16)], [true, true, true]);
  same('board 12 is a rest', hard[11] < hard[10] && hard[11] < hard[12], true);

  /* ---------- a whole search ---------- */
  const ideas = {
    plain: { for: 'A <test>', stones: [5, 6], start: 2, aim: 0.3, seeds: [1, 600], show: { tall: [2, 2], wins: [0.1, 0.6] } },
    pieces: { for: 'A test', stones: 8, start: 3, quartz: true, spires: 1, ring: true, aim: 0.05, seeds: [1, 90] },
    two: { for: 'A test', stones: 9, start: 3, spires: 2, aim: 0.05, seeds: [609, 616] },
    quartz: { for: 'A test', stones: 7, start: 2, quartz: true, aim: 0.1, seeds: [1, 120], show: { tall: [2, 2] } },
    moss: { for: 'A test', stones: 7, start: 2, moss: true, aim: 0.2, seeds: [1, 120] },
  };
  for (const [name, idea] of Object.entries(ideas)) {
    const found = search(idea),
      page = sheet(name, idea, found);
    same(name + ' finds boards', found.best.length > 2, true);
    same(name + ' gives the same sheet again', sheet(name, idea, search(idea)) === page, true);
    same(name + ' needs no network and runs nothing', /https?:|<script|<link|src=/.test(page), false);
    same(name + ' shows what its boards are for, as text', [page.includes(idea.for.replace('<', '&lt;').replace('>', '&gt;')), page.includes('<test>')], [true, false]);
    const off = found.best.map(({ n }) => Math.abs(Math.log2(n.chance / idea.aim)) - n.far / n.moves);
    same(name + ' begins with the nearest to what is wanted', off.map(near), off.map(near).sort((a, b) => a - b));
    same(name + ' has no two that look alike', new Set([...found.best.map((o) => M.looks(o.board)), ...trail.map(([, b]) => M.looks(b))]).size, found.best.length + trail.length);
    for (const { seed, board, n } of found.best) {
      const key = `${name} ${seed}`,
        [least, most] = [idea.stones, idea.stones].flat();
      same(key + ' can be played', T.whole(board), true);
      same(key + ' has only pieces that matter', M.faults(board, M.chart(board), trail, idea.felt), []);
      same(key + ' has the pieces of the idea', ['root', 'white', 'ring'].map((k) => board[k] !== undefined).concat((board.rock || []).length), [!!idea.moss, !!idea.quartz, !!idea.ring, idea.spires || 0]);
      same(key + ' says its places', board.ends, outlook.chart(board).ends.length);
      same(key + ' has the stones and piles of the idea', [n.stones >= least && n.stones <= (most ?? least), n.tall <= idea.start], [true, true]);
      for (const [k, [a, b]] of Object.entries(idea.show || {})) same(`${key} shows ${k}`, n[k] >= a && n[k] <= b, true);
      numbers(key, board);
    }
  }
  /* a board of the path may be taken again only when it makes room */
  const five = { for: 'A test', stones: 5, aim: 0.7, seeds: [1, 300] },
    has = (idea) => search(idea).best.some((o) => M.looks(o.board) === M.looks(path.p103));
  same('p103 is not offered again, unless instead of itself', [has(five), has({ ...five, instead: ['p103'] })], [false, true]);
  const short = search({ ...ideas.pieces, work: 5000 });
  same('it stops when the work is done', [short.all, short.looked < 5000 + 2 * M.ONE], [false, true]);

  same('seeds that give no board cost work too', search({ for: 'A test', stones: 8, size: [4, 2], aim: 0.5, work: 9000, seeds: [1, 150] }).all, false);

  /* a slip of the pen is said, and not passed over */
  for (const slip of [{ stone: 5 }, { stones: 20 }, { start: 5 }, { aim: 0 }, { felt: 0.05 }, { show: { tal: [1, 2] } }, { show: { tall: [3, 2] } }, { instead: ['p99'] }, { spires: 1.5 }, { aim: '0.5' }, { stones: 5, size: [2, 2] }, { show: { constructor: [0, 1] } }]) {
    let said = '';
    try {
      search({ for: 'A test', stones: 5, aim: 0.5, ...slip });
    } catch (e) {
      said = e.message;
    }
    same('refused: ' + JSON.stringify(slip), said.includes(Object.keys(slip.show || slip)[0]), true);
  }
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
