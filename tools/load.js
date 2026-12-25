'use strict';
/* Loads the game's own files in Node with a stub page, so tests and tools always use exactly the rules players use.
   store: a Map that stands in for the phone's storage. Without one, nothing is remembered. */
const fs = require('fs'),
  vm = require('vm'),
  path = require('path');
module.exports = function load(store) {
  const canvas = () => ({
    getContext: () =>
      new Proxy(
        {},
        {
          get: (t, k) => (k === 'createImageData' ? (w, h) => ({ data: new Uint8ClampedArray(w * h * 4) }) : () => ({ addColorStop() {} })),
        },
      ),
    style: {},
    width: 0,
    height: 0,
  });
  const box = {
    console,
    performance,
    setTimeout,
    window: {},
    navigator: {},
    document: { createElement: canvas },
    localStorage: store
      ? { getItem: (k) => (store.has(k) ? store.get(k) : null), setItem: (k, v) => void store.set(k, String(v)) }
      : { getItem: () => null, setItem() {} },
  };
  vm.createContext(box);
  return game().runInContext(box);
};
/* read once: the tests open hundreds of pages */
let script = null;
const game = () => (script ||= new vm.Script(
  ['core', 'kit', 'rules', 'outlook', 'maker', 'art', 'view', 'levels', 'game']
    .map((f) => fs.readFileSync(path.join(__dirname, '../game/js', f + '.js'), 'utf8').replace("'use strict';", ''))
    .join('\n') + '\n;({ game: Games[0], Log, Prefs, rules: TarnRules, outlook: TarnOutlook, maker: TarnMaker, seeded, Sfx, Quiet, phone: navigator, world: globalThis })',
));
