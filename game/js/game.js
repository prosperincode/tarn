'use strict';
registerGame({
  id: 'tarn',
  /* the name its saves are kept under. The 2: since December 2026 boards are made in another way, so what was saved under tarn belongs to
     boards that are no longer made */
  saves: 'tarn2',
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
  whole: TarnRules.whole,
  question: TarnOutlook.question,
  path: TARN_PATH,
  /* the board that film mode begins with */
  hero: 'p110',
  tick: (a) => Sfx.bell(Sfx.note(6, 220), 0.05 * a, 0.3, STONE),
  create: function (o) {
    return new Tarn(this, o);
  },
  make: TarnMaker.make,
  making: TarnMaker.making,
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
      'It asks for counting. A player who does not enjoy looking three skips ahead will feel stuck rather than calm once a board is easily lost. The light now stops rising as soon as a board is lost, but whether players notice that has not been tested with people.',
  },
});
