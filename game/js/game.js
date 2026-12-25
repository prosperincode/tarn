'use strict';
registerGame({
  id: 'tarn',
  name: 'Tarn',
  hook: 'A pile of stones skips as far as it is tall. Bring them all to rest in one cairn.',
  bg: '#5b7288',
  fg: '#fbf3e8',
  accent: '#f7dcb9',
  accentInk: '#22323f',
  plate: '#22323f',
  face: '"Marcellus", Georgia, serif',
  lights: ['dawn', 'moon'],
  lightNames: { dawn: 'First light', moon: 'Moonrise' },
  art: TarnArt,
  Sim: TarnRules.Sim,
  question: TarnOutlook.question,
  levels: TARN_LEVELS,
  hero: 6,
  tick: (a) => Sfx.bell(Sfx.note(6, 220), 0.05 * a, 0.3, STONE),
  create: function (o) {
    return new Tarn(this, o);
  },
  make(k, n) {
    const e = k === 'd' ? { n: 9 + (n % 3) } : { n: Math.min(13, 7 + ((n * 3) % 5) + Math.min(2, Math.floor(n / 8))) },
      r = seeded(n * 17 + (k === 'd' ? 5 : k === 'b' ? 900001 : 70001)),
      t = r.int(0, 5);
    if (t === 1) e.root = 1;
    if (t === 2) e.white = 1;
    if (t === 3) e.rock = 3;
    if (t === 4) {
      e.white = 1;
      e.rock = 2;
    }
    /* take the first board on which always building the biggest pile does not work */
    let last = null;
    for (let q = 0; q < 40; q++) {
      const s = TarnRules.make(n * 101 + q * 7919 + (k === 'd' ? 0 : k === 'b' ? 5000011 : 900007), e);
      if (!s) continue;
      last = s;
      let wins = 0;
      for (let g = 0; g < 6; g++) {
        const v = new TarnRules.Sim(s),
          p = seeded(g + 3);
        for (;;) {
          const m = v.moves();
          if (!m.length || v.solved()) break;
          const b = Math.max(...m.map((z) => v.gain(z)));
          v.apply(p.pick(m.filter((z) => v.gain(z) === b)));
        }
        wins += v.solved();
      }
      if (!wins) return TarnRules.trim(s);
    }
    return last && TarnRules.trim(last);
  },
  thumb(ctx, W, H) {
    TarnArt.keep(ctx, W, H, {
      stones: [4, 9, 14, 23, 31].map((id, i) => ({ id, kind: i === 4 ? 1 : 0, s: 1.05 - i * 0.06, dx: i % 2 ? 0.03 : -0.03 })),
    });
  },
  notes: {
    'The move':
      'Press a pile and drag it the way you want it to go. One stone skips one place, three stones skip three. It must come down on another pile. You can also tap a pile, then tap a ring.',
    'What it twists': 'Peg solitaire. Here the piece you move changes how far it can go every time you use it.',
    'Closest relatives':
      'The jumping frogs puzzle by Gord Hamilton (MathPickle), and the stacking rule in the board games Focus and DVONN. This version adds a two-dimensional board, spires, a mossy stone and a quartz stone.',
    'What worries me':
      'It asks for counting. A player who does not enjoy looking three skips ahead will feel stuck rather than calm by about board 8. The light now stops rising as soon as a board is lost, but whether players notice that has not been tested with people.',
  },
});
