'use strict';
/* node tools/workshop.js tools/ideas/two-spires.json
   Turns an idea for a path board into a sheet with the best 12 candidates: a picture, their numbers and the text to paste into
   game/js/levels.js. The sheet goes to tools/sheets/, which git ignores: the same idea always makes the same sheet.
   node tools/workshop.js
   The numbers of the path as it is, and what is wrong with it. Changes nothing. */
const fs = require('fs'),
  path = require('path');
const loaded = require('./load.js')(),
  { game, rules: T, seeded } = loaded,
  M = require('./measure.js')(loaded);

/* the path as it is now: [key, board] */
const trail = game.path.map((e) => [e.key, e.board]);
const BEST = 12;
/* positions one idea may look at, about half a minute. Counted and not timed, so that a slow computer makes the same sheet */
const WORK = 1000000;
/* what a seed counts for that gives no board: make() has then tried 500 times, as long as so many positions take */
const NONE = 3000;

/* what an idea may hold. All but the first three may be left out */
const IDEA = {
  for: 'one sentence: what the board is for',
  stones: 'how many: 7, or [6, 7]',
  aim: 'how often a player who moves at random should finish it: 0.4 is 40 in 100',
  size: '[columns, rows], at most. [5, 6] if left out',
  start: 'the tallest pile that may stand at the beginning. 1 if left out',
  moss: 'true for a mossy pile',
  quartz: 'true for a quartz',
  ring: 'true for a ring',
  spires: 'how many',
  felt: 'the least share of positions in which each piece must change the moves. 0.1 if left out, 0.3 on the board that introduces it',
  seeds: '[first, last]. [1, 4000] if left out',
  work: 'how many positions may be looked at. 1000000 if left out, about half a minute. Large boards with spires need more',
  show: 'what the board must show: {name: [least, most]}, with the names below',
  instead: 'boards of the path that this one takes the place of, as ["p103"]. It may look like them',
};
const SHOW = {
  stones: 'stones',
  moves: 'moves to the end',
  across: 'columns',
  down: 'rows',
  tall: 'tallest pile at the start',
  talls: 'piles of two or more at the start',
  firsts: 'first moves',
  first: 'first moves that keep the board alive',
  open: 'the same as a share of all first moves',
  shut: 'first moves that a piece forbids',
  wins: 'share of 400 random games won',
  lost: 'the move on which a random player loses the board, on average',
  chance: 'the exact chance of a random player',
  narrow: 'smallest share of living moves on the way of the stored answer',
  felt: 'the share of positions changed by the piece that matters least',
  ends: 'resting places that finish the board',
  rests: 'resting places in the ring or not. With a ring at least 2, unless this says otherwise',
  far: 'moves of the stored answer that go further than one place',
  long: 'the same as a share of its moves',
  step: 'places the first move of the stored answer goes',
  positions: 'positions',
  tallest: 'the chance that always building the tallest pile finishes it',
};

function check(idea) {
  if (!idea || typeof idea !== 'object') throw new Error('An idea is an object, as in tools/ideas/.');
  const wrong = [],
    whole = (v, a, b) => Number.isInteger(v) && v >= a && v <= b,
    pair = (v, ok) => Array.isArray(v) && v.length === 2 && v.every(ok) && v[0] <= v[1],
    number = (v) => typeof v === 'number' && v >= 0;
  const need = (key, ok) => ok || wrong.push(`"${key}": ${IDEA[key]}`),
    may = (key, ok) => need(key, idea[key] === undefined || ok(idea[key]));
  for (const key of Object.keys(idea)) if (!Object.hasOwn(IDEA, key)) wrong.push(`"${key}" means nothing here`);
  need('for', typeof idea.for === 'string' && idea.for.trim());
  need('stones', whole(idea.stones, 2, 15) || pair(idea.stones, (v) => whole(v, 2, 15)));
  need('aim', typeof idea.aim === 'number' && idea.aim > 0 && idea.aim <= 1);
  may('size', (v) => Array.isArray(v) && v.length === 2 && whole(v[0], 1, 5) && whole(v[1], 1, 6));
  may('start', (v) => whole(v, 1, 14) && v < Math.min(...[idea.stones].flat()));
  const [w, h] = Array.isArray(idea.size) ? idea.size : [5, 6];
  if (!(Math.max(...[idea.stones].flat()) <= w * h * (idea.start || 1))) wrong.push('"stones": more than the places can hold');
  for (const key of ['moss', 'quartz', 'ring']) may(key, (v) => typeof v === 'boolean');
  may('spires', (v) => whole(v, 0, 6));
  may('felt', (v) => v >= M.FELT && v <= 1);
  may('seeds', (v) => pair(v, (n) => whole(n, 0, 1e9)));
  may('work', (v) => whole(v, 1, 1e9));
  may('instead', (v) => Array.isArray(v) && v.every((key) => trail.some(([k]) => k === key)));
  may('show', (v) => v && typeof v === 'object');
  for (const [key, v] of Object.entries(idea.show || {})) if (!Object.hasOwn(SHOW, key) || !pair(v, number)) wrong.push(`"show": "${key}" must be [least, most], and one of: ${Object.keys(SHOW).join(', ')}`);
  if (wrong.length) throw new Error('This idea cannot be used.\n  ' + wrong.join('\n  '));
}

/* make() stops taking a cairn apart as soon as no pile is too tall, so with a tall pile allowed there would be hardly any single stones
   beside it. This goes on for as many moves as the dice say: lifts the top k stones off a pile and puts them k places away */
function apart(b, r) {
  const c = b.c.slice(),
    piles = () => c.filter((v) => v).length,
    stones = c.reduce((a, v) => a + v),
    want = r.int(piles(), stones + 1);
  let white = b.white;
  for (let t = 0; t < 400 && piles() < want; t++) {
    const i = r.int(0, c.length),
      k = r.int(1, Math.max(2, c[i])),
      [dx, dy] = T.D[r.int(0, 4)],
      x = (i % b.w) + dx * k,
      y = ((i / b.w) | 0) + dy * k,
      j = y * b.w + x;
    if (c[i] <= k || x < 0 || y < 0 || x >= b.w || y >= b.h || c[j]) continue;
    c[j] = k;
    c[i] -= k;
    if (white === i) white = j;
  }
  return { ...b, c, white };
}

/* the 12 best boards for an idea, and what became of all the others */
function search(idea) {
  check(idea);
  const { size: [w, h] = [5, 6], start = 1, spires = 0, felt = M.FELT, seeds: [from, to] = [1, 4000], show = {}, instead = [], work = WORK } = idea,
    [least, most = least] = [idea.stones].flat(),
    others = trail.filter(([key]) => !instead.includes(key)),
    /* of two that look alike the first gives its name */
    taken = new Map(others.map(([key, b]) => [M.looks(b), key]).reverse()),
    seen = new Set(),
    kept = new Map(),
    why = {};
  let left = work,
    looked = 0,
    seed = from;
  const drop = (reason) => void (why[reason] = (why[reason] || 0) + 1);
  const spend = (n) => {
    left -= n;
    looked += n;
  };
  const chart = (b) => {
    const c = M.chart(b);
    spend(c.positions);
    return c;
  };
  /* what is not as the idea wants it, among the numbers that are there already */
  const amiss = (n) => Object.keys(show).find((key) => key in n && !(n[key] !== null && n[key] >= show[key][0] && n[key] <= show[key][1]));

  /* stands the spires in the way one at a time, each where some pile can still skip across, and takes one back when the next finds no
     place beside it. All of them must matter. Few boards have room for two */
  function stand(b, c, r, tried = new Set()) {
    if (b.rock && b.rock.length === spires) return [b, c];
    for (const at of r.shuffle(c.crossed.slice())) {
      if (left <= 0) return null;
      const more = { ...b, rock: [...(b.rock || []), at] },
        all = more.rock.slice().sort((a, b) => a - b).join();
      if (tried.has(all)) continue;
      tried.add(all);
      const next = chart(more);
      if (!next.full || !next.ends.length || M.idle(more, next, felt).length) continue;
      const done = stand(more, next, r, tried);
      if (done) return done;
    }
    return null;
  }

  function look(seed) {
    let b = T.make(seed, { n: least + (seed % (most - least + 1)), w, h, start, root: idea.moss, white: idea.quartz, ring: idea.ring });
    if (!b) return (left -= NONE), drop('no board from this seed');
    b = T.trim({ ...apart(b, seeded(seed + 77)), sol: [] });
    const at = M.looks(b);
    if (taken.has(at)) return drop('the same as ' + taken.get(at));
    if (seen.has(at)) return drop('the same as an earlier one');
    /* where spires found a place, the same stones may be tried again: they may stand elsewhere */
    if (!spires) seen.add(at);
    /* a spire may still change these two */
    const { shut, firsts, ...sure } = M.opening(b);
    let off = amiss(spires ? sure : { ...sure, shut, firsts });
    if (off) return drop(`"${off}" is not as wanted`);
    let c = null;
    if (spires || idea.moss || idea.quartz) {
      c = chart(b);
      if (!c.full) return drop(`more than ${M.ONE} positions`);
      if (M.idle(b, c, felt).length) return drop('a piece that hardly matters');
      if (spires) {
        const s = stand(b, c, seeded(seed + 31));
        if (!s && left <= 0) return drop('the work was over before its spires stood');
        if (!s) return seen.add(at), drop('no place for the spires');
        [b, c] = s;
      }
    }
    const t = M.tree(b);
    spend(t ? t.at.size : M.ONE);
    if (!t) return drop(`more than ${M.ONE} positions`);
    b.sol = M.answer(b, t);
    const n = M.numbers(b, t, c);
    if (idea.ring && !show.rests && n.rests < 2) return drop(M.NO_RING);
    off = amiss(n) || amiss(Object.assign(n, M.random(b, t)));
    if (off) return drop(`"${off}" is not as wanted`);
    b.ends = n.ends;
    /* twice as hard or as easy as wanted weighs as much as an answer that has only long moves instead of none */
    const far = Math.abs(M.hard(n) + Math.log2(idea.aim)) - n.long,
      old = kept.get(at);
    if (old) drop('the same as an earlier one');
    if (!old || far < old.far) kept.set(at, { seed, board: tidy(b), n, far, felt: c ? M.pieces(b, c) : [] });
  }
  for (; seed <= to && left > 0; seed++) look(seed);
  return {
    best: [...kept.values()].sort((a, b) => a.far - b.far || a.seed - b.seed).slice(0, BEST),
    fit: kept.size,
    seeds: [from, seed - 1],
    all: seed > to,
    looked,
    why: Object.entries(why).sort((a, b) => b[1] - a[1] || (a[0] < b[0] ? -1 : 1)),
    path: M.together(others.map(([, b]) => judge(b).n)),
  };
}
/* the fields in the order of levels.js */
const tidy = ({ w, h, c, sol, ends, root, white, ring, rock }) => JSON.parse(JSON.stringify({ w, h, c, sol, ends, root, white, ring, rock }));
/* all numbers of a board. Remembered, because every search looks at the whole path */
const judged = new WeakMap();
function judge(b) {
  if (!judged.has(b)) {
    const c = M.chart(b),
      t = M.tree(b, Infinity);
    judged.set(b, { n: { ...M.numbers(b, t, c), ...M.random(b, t) }, c });
  }
  return judged.get(b);
}

/* ---------- words ---------- */
const part = (v) => (v === null ? 'none' : v > 0 && v < 0.01 ? 'under 1%' : Math.round(v * 100) + '%');
const NAMES = { moss: 'Moss', quartz: 'Quartz', spire: 'Spire' };
const spot = (b, i) => `column ${(i % b.w) + 1}, row ${((i / b.w) | 0) + 1}`;
function facts({ board: b, n, felt }) {
  return [
    ['Random player finishes', `${part(n.wins)} of ${M.GAMES} games. Exactly: ${n.chance > 0.995 ? 'always' : '1 in ' + (1 / n.chance).toFixed(1)}`],
    ['When it loses', n.lost === null ? 'never' : `on move ${n.lost.toFixed(1)} of ${n.moves}`],
    ['First moves that keep it alive', `${n.first} of ${n.firsts}`],
    ['Narrowest point of the answer', `${part(n.narrow)} of the moves live`],
    ...felt.map((p) => [`${NAMES[p.what]}, ${spot(b, p.at)}`, `changes ${part(p.share)} of positions`]),
    ['Resting places', b.ring === undefined ? n.ends : `the ring. Without it: ${n.rests}`],
    ['Moves further than one place', `${n.far} of ${n.moves}`],
    ['Tallest pile at the start', n.tall],
    ['Always the tallest pile', n.tallest === 0 ? 'fails' : `finishes ${part(n.tallest)} of the time`],
    ['Positions', n.positions],
  ];
}
const set = (p) => `${p.tall} of ${p.boards} begin with a taller pile (wanted: a third). ${part(p.long)} of the moves of a stored answer go further than one place, on average (wanted: half).`;

/* ---------- the sheet ---------- */
const safe = (s) => String(s).replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' })[c]);
/* the board from above. Each piece has a shape of its own, so that colour is never the only difference. m: a move, as an arrow */
function picture(b, m) {
  const s = new T.Sim(b),
    Z = 40,
    mid = (i) => [(i % b.w) * Z + Z / 2, ((i / b.w) | 0) * Z + Z / 2],
    out = [];
  b.c.forEach((v, i) => {
    const [x, y] = mid(i);
    if (i === s.ring) out.push(`<circle class="ring" cx="${x}" cy="${y}" r="18.5"/>`);
    if (s.rock.includes(i)) out.push(`<path class="spire" d="M${x} ${y - 14}L${x + 11} ${y + 12}H${x - 11}Z"/>`);
    else if (!v) out.push(`<circle class="water" cx="${x}" cy="${y}" r="2"/>`);
    else {
      const r = Math.min(15, 10 + v);
      out.push(`<circle class="pile${i === s.root ? ' moss' : ''}" cx="${x}" cy="${y}" r="${r}"/>`);
      if (i === s.wh) out.push(`<path class="quartz" d="M${x} ${y - 13}L${x + 13} ${y}L${x} ${y + 13}L${x - 13} ${y}Z"/>`);
      out.push(`<text class="${i === s.wh ? 'dark' : ''}" x="${x}" y="${y + 5}">${v}</text>`);
    }
  });
  if (m) {
    const [x, y] = mid(m[0]),
      [X, Y] = mid(s.land(m[0], m[1])),
      [dx, dy] = T.D[m[1]];
    out.push(`<path class="move" d="M${x + dx * 12} ${y + dy * 12}L${X - dx * 14} ${Y - dy * 14}m${-dx * 6 - dy * 5} ${-dy * 6 - dx * 5}l${dx * 6 + dy * 5} ${dy * 6 + dx * 5}l${-dx * 6 + dy * 5} ${-dy * 6 + dx * 5}"/>`);
  }
  return `<svg viewBox="0 0 ${b.w * Z} ${b.h * Z}" width="${b.w * Z}" height="${b.h * Z}" role="img" aria-label="${b.w} by ${b.h} places: ${b.c.join(' ')}">${out.join('')}</svg>`;
}
/* the stored answer, one small board for each move */
function steps(b) {
  const s = new T.Sim(b);
  return b.sol.map((m) => {
    const now = { ...b, c: [...s.c], ...(s.wh < 0 ? {} : { white: s.wh }) };
    s.apply(m);
    return picture(now, m);
  });
}
const STYLE = `:root{color-scheme:light dark;--page:#f4f2ee;--card:#fff;--ink:#23262b;--soft:#5d626a;--line:#d9d5cd;--pile:#4d5964;--moss:#4c6b3c;--rock:#1d2024;--move:#b4451f}
@media (prefers-color-scheme:dark){:root{--page:#17191c;--card:#212429;--ink:#eceae6;--soft:#a9adb4;--line:#3a3e45;--pile:#66737f;--moss:#5a7c48;--rock:#c9ccd1;--move:#ff9a70}}
body{margin:0 auto;max-width:1240px;padding:28px 20px 60px;background:var(--page);color:var(--ink);font:16px/1.5 system-ui,sans-serif}
h1{font-size:28px;line-height:1.2;margin:0 0 6px}h2{font-size:18px;margin:0}p{margin:0 0 8px;max-width:80ch}
.soft{color:var(--soft)}main{display:grid;grid-template-columns:repeat(auto-fill,minmax(min(100%,370px),1fr));gap:16px;margin:22px 0}
article{background:var(--card);border:1px solid var(--line);border-radius:12px;padding:16px;display:flex;flex-direction:column;gap:12px;min-width:0}
.look{min-height:160px;display:grid;place-items:center}
dl{display:grid;grid-template-columns:1fr auto;gap:2px 14px;margin:0;font-size:14px}dt{color:var(--soft)}dd{margin:0;text-align:right;font-variant-numeric:tabular-nums}
code{display:block;user-select:all;-webkit-user-select:all;font:12px/1.5 ui-monospace,Consolas,monospace;overflow-wrap:anywhere;background:var(--page);border-radius:8px;padding:8px}
summary{cursor:pointer;font-size:14px;padding:6px 0}.steps{display:flex;flex-wrap:wrap;gap:14px;padding-top:6px}.steps svg{width:auto;height:auto;max-width:130px;max-height:130px;border:1px solid var(--line);border-radius:6px}
svg{max-width:100%}.water{fill:var(--line)}.pile{fill:var(--pile)}.moss{fill:var(--moss);stroke:var(--moss);stroke-width:5;stroke-dasharray:3 4}.quartz{fill:#fff;stroke:var(--rock);stroke-width:1.5}
.spire{fill:var(--rock)}.ring{fill:none;stroke:var(--ink);stroke-width:2}.move{fill:none;stroke:var(--move);stroke-width:3;stroke-linecap:round;stroke-linejoin:round}
text{fill:#fff;font:600 15px system-ui,sans-serif;text-anchor:middle}text.dark{fill:#1d2024}li{font-size:14px}`;
function sheet(name, idea, found) {
  const card = (one, i) => `<article>
<h2>${i + 1} <span class="soft">seed ${one.seed}</span></h2>
<div class="look">${picture(one.board)}</div>
<dl>${facts(one).map(([a, v]) => `<dt>${safe(a)}</dt><dd>${safe(v)}</dd>`).join('')}</dl>
<details><summary>The stored answer</summary><div class="steps">${steps(one.board).join('')}</div></details>
<code>${safe(JSON.stringify(one.board))},</code>
</article>`;
  return `<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Tarn workshop: ${safe(name)}</title><style>${STYLE}</style></head><body>
<h1>${safe(idea.for)}</h1>
<p class="soft">Best first: near the wanted difficulty (a random player finishes 1 in ${+(1 / idea.aim).toFixed(1)}), and with long moves in the stored answer. The numbers find boards that are fair, not boards that are lovely. Play each one before you choose.</p>
<p class="soft">Numbers are stones in a pile. Broken rim: moss. White diamond: quartz. Triangle: spire. Ring: the only place to finish. One click on the grey text selects the whole board, for game/js/levels.js.</p>
<main>
${found.best.map(card).join('\n') || '<p>No board fits this idea. Below is what stood in the way.</p>'}
</main>
<h2>The path without this board</h2>
<p>${set(found.path)}</p>
<h2>What was looked at</h2>
<p>Seeds ${found.seeds.join(' to ')}${found.all ? '' : ', then the limit on work was reached'}. ${found.looked} positions. ${found.fit} boards fit. The others:</p>
<ul>${found.why.map(([reason, n]) => `<li>${n}: ${safe(reason)}</li>`).join('')}</ul>
<details><summary>The idea</summary><code>${safe(JSON.stringify(idea))}</code></details>
</body></html>
`;
}

/* ---------- the path as it is ---------- */
function path_() {
  const list = trail.map(([key, b], i) => {
    const { n, c } = judge(b);
    /* of two boards that look alike the later one is the copy */
    return { key, n, wrong: M.faults(b, c, trail.slice(0, i)) };
  });
  const row = (v) => v.map((x, i) => String(x)[i ? 'padStart' : 'padEnd']([5, 7, 6, 9, 9, 9, 6, 7, 6, 6, 6, 10][i] || 0)).join('');
  console.log(row(['board', 'stones', 'wins', '1 in', 'lost on', 'first', 'thin', 'least', 'ends', 'long', 'tall', 'positions']));
  for (const { key, n, wrong } of list)
    console.log(row([key, n.stones, part(n.wins).replace('under ', '<'), (1 / n.chance).toFixed(1), n.lost === null ? 'never' : `${n.lost.toFixed(1)}/${n.moves}`, `${n.first}/${n.firsts}`, part(n.narrow), n.felt === null ? '-' : part(n.felt), n.ends, `${n.far}/${n.moves}`, n.tall, n.positions]) + (wrong.length ? '   REFUSED: ' + wrong.join('; ') : ''));
  console.log('\nwins: random games. 1 in: the same, exactly. lost on: the move that loses a random game. first: first moves that keep the board alive.');
  console.log('thin: the narrowest point of the stored answer. least: positions changed by the piece that matters least. long: moves further than one place.');
  console.log('\n' + set(M.together(list.map((v) => v.n))));
}

module.exports = { search, sheet, judge, facts, picture, trail, M };

if (require.main === module) {
  const file = process.argv[2];
  if (!file) path_();
  else {
    const name = path.basename(file, '.json'),
      began = Date.now();
    let idea, found;
    try {
      idea = JSON.parse(fs.readFileSync(file, 'utf8'));
      found = search(idea);
    } catch (e) {
      console.error(e.message);
      process.exit(1);
    }
    const to = path.join(__dirname, 'sheets', name + '.html');
    fs.mkdirSync(path.dirname(to), { recursive: true });
    fs.writeFileSync(to, sheet(name, idea, found));
    for (const [i, one] of found.best.entries()) console.log(`${String(i + 1).padStart(2)}. seed ${one.seed}  ${JSON.stringify(one.board)}\n    ${facts(one).map(([a, v]) => `${a}: ${v}`).join('. ')}`);
    console.log(`\n${found.fit} boards fit, the best ${found.best.length} are in ${to}`);
    console.log(`Seeds ${found.seeds.join(' to ')}${found.all ? '' : ', then the limit on work was reached'}. ${found.looked} positions in ${((Date.now() - began) / 1000).toFixed(1)} s. Left out:`);
    for (const [reason, n] of found.why) console.log(`  ${n}: ${reason}`);
  }
}
