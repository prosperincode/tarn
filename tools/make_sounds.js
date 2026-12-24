'use strict';
/* node tools/make_sounds.js
   Copies the list in sounds/sounds.json into the Kotlin port, so the app knows every file without reading anything while it plays.
   Run it again after changing a sound file or its playAtGain. */
const fs = require('fs'),
  path = require('path');
const root = path.join(__dirname, '..'),
  { sounds } = JSON.parse(fs.readFileSync(path.join(root, 'sounds/sounds.json'), 'utf8'));
const timbre = (file) => (file === 'drone_release.wav' ? 'FULL_DRONE' : file.split(/[_.]/)[0].toUpperCase());
const rows = sounds.map(({ file, params: p, playAtGain }) => {
  if (!fs.existsSync(path.join(root, 'sounds', file))) throw new Error(file + ' is missing');
  return `    SoundFile("${file}", Timbre.${timbre(file)}, ${(p.freq || p.centreHz || p.freqs[0]).toFixed(6)}, ${p.vol}f, ${p.dur || 0}f, ${playAtGain}f),`;
});
const out = path.join(root, 'kmp/shared/src/commonMain/kotlin/com/prosperincode/tarn/sound/SoundFiles.kt');
fs.writeFileSync(
  out,
  `package com.prosperincode.tarn.sound\n\n/* Made from sounds/sounds.json by tools/make_sounds.js. Change it there, then run that. */\ninternal fun soundFiles() = listOf(\n${rows.join('\n')}\n)\n`,
);
console.log('SoundFiles.kt', rows.length + ' files');
