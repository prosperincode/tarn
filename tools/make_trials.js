'use strict';
/* node tools/make_trials.js
   Makes the trial sounds of task 016 in kmp/androidApp/src/debug/assets/trial: water, and the octave above the two drones and the
   refused tone. Only debug builds have them, and there they are off until somebody turns them on. Every run writes the same bytes.
   Each file peaks at -1 dB. How loud each is played is in Trial.kt, and this prints what that must be. */
const fs = require('fs'),
  path = require('path');
const { seeded } = require('./load.js')();
const root = path.join(__dirname, '..'),
  out = path.join(root, 'kmp/androidApp/src/debug/assets/trial'),
  { sounds } = JSON.parse(fs.readFileSync(path.join(root, 'sounds/sounds.json'), 'utf8')),
  TAU = 2 * Math.PI,
  TOP = 10 ** (-1 / 20);

/* our own files all have the plain 44-byte header */
function read(file) {
  const b = fs.readFileSync(path.join(root, 'sounds', file));
  if (b.toString('latin1', 36, 40) !== 'data') throw new Error(file + ' has another header');
  return { rate: b.readUInt32LE(24), x: Float64Array.from({ length: b.readUInt32LE(40) / 2 }, (_, i) => b.readInt16LE(44 + i * 2) / 32768) };
}
/* returns what it had to multiply by */
function write(file, x, rate) {
  const k = TOP / x.reduce((m, v) => Math.max(m, Math.abs(v)), 0),
    b = Buffer.alloc(44 + x.length * 2);
  b.write('RIFF', 0, 'latin1');
  b.writeUInt32LE(36 + x.length * 2, 4);
  b.write('WAVEfmt ', 8, 'latin1');
  b.writeUInt32LE(16, 16);
  b.writeUInt16LE(1, 20);
  b.writeUInt16LE(1, 22);
  b.writeUInt32LE(rate, 24);
  b.writeUInt32LE(rate * 2, 28);
  b.writeUInt16LE(2, 32);
  b.writeUInt16LE(16, 34);
  b.write('data', 36, 'latin1');
  b.writeUInt32LE(x.length * 2, 40);
  x.forEach((v, i) => b.writeInt16LE(Math.round(v * k * 32767), 44 + i * 2));
  fs.writeFileSync(path.join(out, file), b);
  return k;
}
/* how strong one partial is over the whole of a loop, its slow swelling included */
function strength({ x, rate }, hz) {
  let sum = 0;
  const n = x.length;
  for (let k = Math.round(((hz - 0.4) * n) / rate); k <= Math.round(((hz + 0.4) * n) / rate); k++) {
    let c = 0,
      s = 0;
    for (let i = 0; i < n; i++) {
      c += x[i] * Math.cos((TAU * k * i) / n);
      s += x[i] * Math.sin((TAU * k * i) / n);
    }
    sum += (c * c + s * s) * (4 / n / n);
  }
  return Math.sqrt(sum);
}

fs.mkdirSync(out, { recursive: true });

/* every partial of a drone an octave higher and half as strong as it is in the file. Each swells by half, as in core.js. All go round a
   whole number of times in 30 seconds, so the end meets the beginning */
for (const file of ['drone_play.wav', 'drone_release.wav']) {
  const { params, playAtGain } = sounds.find((s) => s.file === file),
    from = read(file),
    rate = 11025,
    n = rate * 30,
    x = new Float64Array(n);
  params.freqs.forEach((f, i) => {
    const a = strength(from, f) / 2 / Math.sqrt(1.125),
      turns = Math.round(f * 2 * 30),
      swells = Math.round((0.07 + i * 0.03) * 30);
    for (let j = 0; j < n; j++) x[j] += a * (1 + 0.5 * Math.sin((TAU * swells * j) / n)) * Math.sin((TAU * turns * j) / n);
  });
  const k = write(file.replace('drone', 'octave'), x, rate);
  console.log(file.replace('drone', 'octave'), 'plays at', (playAtGain / k).toFixed(5));
}

/* the refused tone, as Sfx.tone in core.js makes it. The same sums at 104 Hz give refuse.wav */
{
  const { params: p, playAtGain } = sounds.find((s) => s.file === 'refuse.wav'),
    from = read('refuse.wav'),
    tone = (hz) =>
      from.x.map((_, i) => {
        const t = i / from.rate,
          c = Math.log(p.slide) / p.dur;
        const g = t < 0.01 ? 1e-4 * (p.vol / 1e-4) ** (t / 0.01) : p.vol * (1e-4 / p.vol) ** ((t - 0.01) / (p.dur - 0.01));
        return (g * Math.sin((TAU * hz * (Math.exp(c * t) - 1)) / c)) / p.vol;
      }),
    peak = (x) => x.reduce((m, v) => Math.max(m, Math.abs(v)), 0),
    same = tone(p.freq),
    k = peak(from.x) / peak(same),
    off = same.reduce((m, v, i) => Math.max(m, Math.abs(v * k - from.x[i])), 0);
  if (off > 0.01) throw new Error('refuse.wav is no longer made this way, off by ' + off);
  const up = write('octave_refuse.wav', tone(p.freq * 2), from.rate);
  console.log('octave_refuse.wav plays at', ((playAtGain * k) / 2 / up).toFixed(5), '(at 104 Hz the same sums miss refuse.wav by', off.toFixed(4) + ')');
}

/* Water: noise through three soft bands. Each band comes and goes by itself, every 2 to 11 seconds, as small waves do. It lasts 64
   seconds, so nothing in it comes back within a minute. The filters run round the loop once before it is kept, so the end meets the beginning */
{
  const rate = 11025,
    n = rate * 64,
    x = new Float64Array(n);
  [
    [320, 1, 0.45],
    [640, 0.55, 0.65],
    [1250, 0.22, 0.8],
  ].forEach(([hz, level, depth], band) => {
    const r = seeded(1600 + band),
      noise = Float64Array.from({ length: n }, () => r() * 2 - 1),
      waves = Array.from({ length: 27 }, (_, i) => [6 + i, r() * TAU]),
      w = (TAU * hz) / rate,
      al = Math.sin(w) / 2 / 0.8,
      a0 = 1 + al,
      a1 = (-2 * Math.cos(w)) / a0,
      a2 = (1 - al) / a0,
      b = al / a0;
    let x1 = 0,
      x2 = 0,
      y1 = 0,
      y2 = 0,
      first = 0;
    for (let i = 0; i < n * 2; i++) {
      const j = i % n,
        y = b * (noise[j] - x2) - a1 * y1 - a2 * y2;
      x2 = x1;
      x1 = noise[j];
      y2 = y1;
      y1 = y;
      if (i < n) continue;
      if (i === n) first = y;
      let s = 0;
      for (const [turns, at] of waves) s += Math.sin((TAU * turns * j) / n + at);
      /* 27 waves add up to less than 3.7 most of the time, and tanh holds down the rest. So no wave stands out, and no band quite goes away */
      x[j] += (level / Math.sqrt(hz)) * y * Math.exp(1.3 * depth * Math.tanh(s / 3.7));
    }
    /* one step more must give the first one again, or there is a cut where the loop begins anew */
    if (Math.abs(b * (noise[0] - x2) - a1 * y1 - a2 * y2 - first) > 1e-9) throw new Error('the water does not go round');
  });
  write('water.wav', x, rate);
  const ms = x.reduce((m, v) => m + v * v, 0) / n,
    peak = x.reduce((m, v) => Math.max(m, Math.abs(v)), 0);
  console.log('water.wav is on average', (10 * Math.log10(ms) - 20 * Math.log10(peak) - 1).toFixed(1), 'dB in the file');
}
