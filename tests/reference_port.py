"""python3 tests/reference_port.py
The rules of Tarn written again in another language, from docs/GAME_SPEC.md, and checked against data/golden.json.
Nothing here is used by the game. It is the shortest complete example of what a Kotlin or TypeScript port of the rules must do. No packages needed."""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
load = lambda f: json.load(open(os.path.join(HERE, '..', 'data', f), encoding='utf8'))
M32 = 0xFFFFFFFF


class Rng:
    """xorshift32. The seed is multiplied as a 64-bit float (it rounds above 2^53, and that rounding is part of the result)."""

    def __init__(self, seed):
        self.s = (int(float(seed) * 2654435761.0) & M32) or 1
        for _ in range(5):
            self.next()

    def next(self):
        s = self.s
        s = (s ^ (s << 13)) & M32
        s ^= s >> 17
        s = (s ^ (s << 5)) & M32
        self.s = s
        return s / 4294967296.0

    def int(self, a, b):
        return int(a + self.next() * (b - a) // 1)

    def shuffle(self, a):
        for i in range(len(a) - 1, 0, -1):
            j = int(self.next() * (i + 1))
            a[i], a[j] = a[j], a[i]
        return a


DIRS = [(1, 0), (0, 1), (-1, 0), (0, -1)]  # right, down, left, up


class Sim:
    def __init__(self, s):
        self.w, self.h, self.c = s['w'], s['h'], list(s['c'])
        self.rock, self.root = s.get('rock', []), s.get('root', -1)
        self.white, self.ring, self.note = s.get('white', -1), s.get('ring', -1), 0

    def land(self, i, d):
        """where pile i comes down going direction d, or -1"""
        q = self.c[i]
        if not q or i == self.root:
            return -1
        dx, dy = DIRS[d]
        x, y = i % self.w + dx * q, i // self.w + dy * q
        if not (0 <= x < self.w and 0 <= y < self.h):
            return -1
        j = y * self.w + x
        if not self.c[j] or j == self.white:
            return -1
        if any(i + (dx + dy * self.w) * k in self.rock for k in range(1, q)):
            return -1
        return j

    def legal(self, m):
        return self.land(*m) >= 0

    def moves(self):
        return [[i, d] for i in range(len(self.c)) if self.c[i] for d in range(4) if self.land(i, d) >= 0]

    def apply(self, m):
        j = self.land(*m)
        self.c[j] += self.c[m[0]]
        self.c[m[0]] = 0
        if self.white == m[0]:
            self.white = j
        self.note = 12 - min(12, self.c[j])

    def solved(self):
        return sum(1 for v in self.c if v) == 1 and (self.ring < 0 or self.c[self.ring] > 0)

    def stuck(self):
        return not self.solved() and not self.moves()

    def state(self):
        return {'c': self.c[:], 'white': self.white}


def main():
    bad = n = 0

    def same(what, a, b):
        nonlocal bad, n
        n += 1
        if a != b:
            bad += 1
            print('DIFFERENT', what, 'want', b, 'got', a)

    gold, boards = load('golden.json'), {e['key']: e['board'] for e in load('levels.json')['levels']}
    for t in gold['rng']:
        r, q = Rng(t['seed']), Rng(t['seed'])
        same('rng', [r.next() for _ in t['raw']], t['raw'])
        same('int', [q.int(0, 10) for _ in t['int0to10']], t['int0to10'])
        same('shuffle', Rng(t['seed']).shuffle(list(range(8))), t['shuffle0to7'])

    def look(what, s, want):
        got = s.state()
        got.update(note=s.note, moves=len(s.moves()), solved=s.solved(), stuck=s.stuck())
        for k, v in want.items():
            same(what + ' ' + k, got[k], v)

    for p in gold['paths']:
        s = Sim(boards[p['key']])
        look(p['key'] + ' start', s, p['steps'][0])
        same(p['key'] + ' first moves', s.moves(), p['firstMoves'])
        for i, m in enumerate(p['sol']):
            assert s.legal(m)
            s.apply(m)
            look('%s after move %d' % (p['key'], i + 1), s, p['steps'][i + 1])
    for d in gold['deadEnds']:
        s = Sim(boards[d['key']])
        for m in d['play']:
            s.apply(m)
        look(d['key'] + ' dead end', s, d['end'])
    print('%d of %d checks FAILED' % (bad, n) if bad else 'all %d checks pass' % n)
    raise SystemExit(1 if bad else 0)


main()
