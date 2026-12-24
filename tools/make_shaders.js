'use strict';
/* Copies the lake's shaders out of game/js/lake.js for the Android app, so the web game and the app draw with the same words.
   Run it after changing a shader: node tools/make_shaders.js */
const fs = require('fs'),
  path = require('path');
const root = path.join(__dirname, '..');
const seen = [];
/* a graphics chip that only remembers the shaders it is given */
const chip = new Proxy(
  {},
  {
    get: (t, k) =>
      k === 'shaderSource' ? (h, s) => seen.push(s) : k === 'getProgramParameter' ? (p, q) => (q === 'LINK' ? true : 0) : k === 'LINK_STATUS' ? 'LINK' : () => ({}),
  },
);
new Function(fs.readFileSync(path.join(root, 'game/js/lake.js'), 'utf8') + ';return Lake;')().on({ addEventListener() {}, getContext: () => chip });
/* each program is a vertex shader and then a fragment shader. The noise and the scene share their first one */
const names = ['WHOLE_SCREEN', 'NOISE', null, 'SCENE', 'SOLID_CORNERS', 'SOLID', 'MARK_CORNERS', 'MARK'];
if (seen.length !== names.length || seen[0] !== seen[2]) throw new Error('lake.js no longer builds four programs in the order this script expects');
const parts = names.flatMap((n, i) => {
  if (!n) return [];
  if (seen[i].includes('$') || seen[i].includes('"""')) throw new Error(n + ' cannot be written as a raw Kotlin string');
  return [`    const val ${n} = """${seen[i]}"""`];
});
const out = path.join(root, 'kmp/ui/src/androidMain/kotlin/com/prosperincode/tarn/ui/Shaders.kt');
fs.mkdirSync(path.dirname(out), { recursive: true });
fs.writeFileSync(out, `package com.prosperincode.tarn.ui\n\n/* Made from game/js/lake.js by tools/make_shaders.js. Change it there, then run that. */\ninternal object Shaders {\n${parts.join('\n\n')}\n}\n`);
console.log('Shaders.kt', Math.round(fs.statSync(out).size / 1024) + ' KB');
