'use strict';
/* The host for one game: canvas sizing, the frame loop, touch input, the boards sheet (which is also the album), the picture view.
   The film button, the design notes and the play log are for you, not for players. APP.dev in app.js turns them off. */
(function () {
  const $ = (id) => document.getElementById(id);
  const stage = $('stage'),
    wrap = $('wrap'),
    cv = $('cv'),
    ctx = cv.getContext('2d'),
    glass = Lake.on($('gl')); /* null when the device has no WebGL2: the game then draws the flat version on cv */
  const sheetWrap = $('notes'),
    sheet = $('sheet');
  let def = null,
    inst = null,
    mode = '',
    W = 0,
    H = 0,
    dpr = 1,
    last = 0,
    taps = [],
    ttl = [];

  function size() {
    const r = wrap.getBoundingClientRect();
    /* the whole window. Below this there is no room for a board */
    W = Math.max(280, Math.round(r.width));
    H = Math.max(220, Math.round(r.height));
    dpr = Math.min(window.devicePixelRatio || 1, 2);
    cv.width = Math.round(W * dpr);
    cv.height = Math.round(H * dpr);
    /* a phone's screen is often a fraction of a pixel wider than a whole number, so the canvas is stretched to the true edge */
    const w = r.width + 'px',
      h = r.height + 'px';
    cv.style.width = w;
    cv.style.height = h;
    if (!inst) return;
    /* the bar floats over the sky, and the lake runs under the phone's bottom strip */
    const q = getComputedStyle($('bar'));
    inst.foot = parseFloat(q.paddingBottom) || 0;
    inst.top = mode ? 0 : $('bar').offsetHeight - inst.foot;
    inst.resize(W, H);
    if (glass) {
      $('gl').style.width = w;
      $('gl').style.height = h;
      glass.size(W, H, Math.min(window.devicePixelRatio || 1, inst.res), inst.box);
    }
    /* a new size empties the canvas, and nothing is drawn while a sheet is open */
    if (!sheetWrap.hidden) paint();
  }
  /* routes: nothing plays, #film plays itself, #clean is yours to play with no interface */
  function nav(h) {
    if (location.hash.slice(1) === h) route();
    else location.hash = h;
  }
  function open(g, m) {
    if (inst) inst.dispose();
    def = g;
    mode = m;
    sheetWrap.hidden = true;
    stage.classList.toggle('film', m !== '');
    stage.style.setProperty('--bg', g.bg);
    stage.style.setProperty('--fg', g.fg);
    stage.style.setProperty('--plate', g.plate);
    stage.style.setProperty('--ac', g.accent);
    stage.style.setProperty('--acink', g.accentInk);
    stage.style.setProperty('--face', g.face);
    FONT = g.face;
    $('ttl').textContent = g.name;
    inst = g.create({ auto: m === 'film', clean: m === 'clean' });
    inst.onPicture = picture;
    inst.glass = glass;
    inst.onRes = size;
    inst.W = 0;
    size();
    inst.start();
    inst.resize(W, H);
  }
  function route() {
    const m = location.hash.slice(1),
      want = APP.dev && (m === 'film' || m === 'clean') ? m : '';
    if (!(inst && mode === want)) open(Games[0], want);
  }
  function show(html, keep) {
    sheet.innerHTML = html + '<button class="close" data-x="1">Back to the game</button>';
    sheetWrap.hidden = false;
    if (!keep) sheet.scrollTop = 0;
    if (inst) inst.cancel();
  }
  const day = (n) =>
    new Date(Math.floor(n / 10000), (Math.floor(n / 100) % 100) - 1, n % 100).toLocaleDateString(undefined, {
      day: 'numeric',
      month: 'short',
    });
  /* say is for a screen reader, which reads a tile without the heading above it */
  const tile = (k, label, say = label) =>
    `<button data-b="${k}" class="tile${inst.key === k ? ' on' : ''}" aria-label="${say}${inst.done[k] ? ', finished' : ''}">${inst.done[k] ? `<canvas width="120" height="150" data-k="${k}"></canvas>` : ''}<span>${label}</span></button>`;
  /* the boards sheet doubles as the album: a finished board shows the picture you left on it */
  function boards() {
    const T = 'd' + today(),
      days = Object.keys(inst.done)
        .filter((k) => k[0] === 'd' && k !== T)
        .sort()
        .reverse(),
      far = Store.get(def.saves + '.far', 0),
      ends = Object.keys(inst.done)
        .filter((k) => k[0] === 'e')
        .sort((a, b) => +b.slice(1) - +a.slice(1))
        .slice(0, 11),
      bonus = Store.get(def.saves + '.bonus', 0),
      path = inst.shores.map((s) => `<div><h3>${s.name}</h3><div class="tiles">${s.tiles.map((t) => tile(t.key, t.label, t.say)).join('')}</div></div>`).join('');
    show(`<h2>${def.name}</h2><div><h3>Today</h3><div class="tiles">${tile(T, day(today()), 'Today, ' + day(today()))}${days
      .slice(0, 11)
      .map((k) => tile(k, day(+k.slice(1))))
      .join('')}</div><p class="fine">The same board for everyone. A day you miss is only a day you missed.</p></div>
      ${path}
      <div><h3>Endless</h3><div class="tiles">${tile('e' + (far + 1), 'New', 'New endless board')}${ends.map((k) => tile(k, k.slice(1), 'Endless board ' + k.slice(1))).join('')}</div></div>
      <div><h3>Light</h3><div class="opts two">${def.lights
        .map((l, i) => {
          const own = !i || Store.get(def.saves + '.own.' + l, false);
          return `<button data-l="${l}" class="${inst.light === l ? 'on' : ''}">${def.lightNames[l]}${own ? '' : ' <b>AD</b>'}</button>`;
        })
        .join('')}</div></div>
      <div><h3>Something extra</h3><div class="opts"><button data-ad="bonus">Bonus board ${bonus + 1} <b>AD</b></button></div><p class="fine">Buttons marked AD are placeholders and give the reward straight away. They only ever add a light or a board.</p></div>`);
    sheet.querySelectorAll('canvas[data-k]').forEach((c) => {
      const g = c.getContext('2d');
      try {
        g.scale(0.5, 0.5);
        def.art.keep(g, 240, 300, inst.done[c.dataset.k].keep);
      } catch (e) {
        /* an old picture that no longer draws */
      }
    });
  }
  const EXP = [
    ['sign', 'Say when no move is left', 'Off: nothing is shown. On: undo warms up.'],
    ['honest', 'The light tells the truth', 'Off: the sun rises with every move. On: it waits once the board is lost, and going on brings a ring round undo.'],
    ['snap', 'Notes wait for the beat', 'Off: a note plays the instant you act.'],
    ['long', 'Long settle', 'Off: things come to rest quickly.'],
  ];
  function notes() {
    show(
      `<h2>${def.name}</h2>` +
        Object.entries(def.notes)
          .map(([k, v]) => `<div><h3>${k}</h3><p>${v}</p></div>`)
          .join('') +
        `<div><h3>Try it both ways</h3><div class="sw">${EXP.map(([k, n, d]) => `<button data-p="${k}" role="switch" aria-checked="${!!Prefs[k]}"><span>${n}<small>${d}</small></span><i></i></button>`).join('')}</div><p class="fine">Drag and tap both work at all times, so there is no switch for them.</p></div>`,
      sheetWrap.dataset.v === 'notes' && !sheetWrap.hidden,
    );
    sheetWrap.dataset.v = 'notes';
  }
  function film() {
    show(
      `<h2>Film ${def.name}</h2><p>Both modes hide the bar and the buttons. Start your screen recorder first. Double-tap the top edge of the screen to come back.</p><div class="opts"><button data-go="film">Play itself</button><button data-go="clean">I play, clean screen</button></div>`,
    );
  }
  function log() {
    show(
      `<h2>Play log</h2><p>${Log.list.length} boards on this device. Times are in milliseconds from the moment a board opened.</p><div class="opts two"><button data-log="copy">Copy</button><button data-log="wipe">Start again</button></div><textarea readonly rows="10" id="logtext"></textarea>`,
    );
    $('logtext').value = Log.text();
  }
  function picture(d) {
    const c = document.createElement('canvas');
    c.width = 1080;
    c.height = 1350;
    const g = c.getContext('2d');
    g.scale(2, 2);
    d.light = d.light || inst.light;
    def.art.keep(g, 540, 675, d);
    show(
      `<h2>Your picture</h2><img id="pic" alt="The picture you made in ${def.name}" width="1080" height="1350"><p>Press and hold the picture to save or share it.</p>`,
    );
    $('pic').src = c.toDataURL('image/jpeg', 0.92);
  }
  sheet.addEventListener('click', (e) => {
    const b = e.target.closest('button');
    if (!b) return;
    const d = b.dataset;
    if (d.x) sheetWrap.hidden = true;
    else if (d.b) {
      sheetWrap.hidden = true;
      inst.start(d.b);
    } else if (d.go) nav(d.go);
    else if (d.p) {
      setPref(d.p, !Prefs[d.p]);
      notes();
    } else if (d.l) {
      Store.set(def.saves + '.own.' + d.l, true);
      inst.light = d.l;
      Store.set(def.saves + '.light', d.l);
      inst.kept = null;
      if (inst.relight) inst.relight();
      boards();
    } else if (d.ad) {
      const n = Store.get(def.saves + '.bonus', 0) + 1;
      Store.set(def.saves + '.bonus', n);
      sheetWrap.hidden = true;
      inst.start('b' + n);
    } else if (d.log === 'copy') {
      const t = $('logtext');
      t.select();
      const say = (ok) => {
        b.textContent = ok ? 'Copied' : 'Select the text and copy it';
      };
      const old = () => say(document.execCommand('copy'));
      /* a page from a home address, http://192.168…, is not given a clipboard. The old way still works there */
      if (navigator.clipboard) navigator.clipboard.writeText(t.value).then(() => say(true), old);
      else old();
    } else if (d.log === 'wipe') {
      Log.wipe();
      log();
    }
  });
  function paint() {
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    inst.draw(ctx);
  }
  function frame(t) {
    requestAnimationFrame(frame);
    if (APP.maxFps && t - last < 1000 / APP.maxFps - 3) return;
    let dt = (t - last) / 1000;
    last = t;
    if (!inst || !sheetWrap.hidden || window.__hold) return;
    if (dt > 0.05) dt = 0.05;
    if (dt <= 0) return;
    if (inst.pacing) inst.pacing(dt);
    inst.update(dt);
    paint();
  }
  const pos = (e) => {
    const r = cv.getBoundingClientRect();
    return [e.clientX - r.left, e.clientY - r.top];
  };
  /* one finger or mouse plays at a time: the first that comes down on the board or a button is the only one that is heard until it goes.
     One that rests beside the board is none */
  let hand = null;
  const mine = (e) => inst && hand === e.pointerId;
  cv.addEventListener('pointerdown', (e) => {
    Sfx.unlock();
    if (hand !== null && hand !== e.pointerId) return;
    try {
      cv.setPointerCapture(e.pointerId);
    } catch (x) {
      /* fine */
    }
    const p = pos(e);
    e.preventDefault();
    if (mode && p[1] < 60) {
      const n = performance.now();
      taps = taps.filter((q) => n - q < 450);
      taps.push(n);
      if (taps.length > 1) {
        taps = [];
        nav('');
      }
      return;
    }
    if (inst && inst.near(...p)) {
      hand = e.pointerId;
      inst.down(...p);
    }
  });
  cv.addEventListener('pointermove', (e) => {
    if (mine(e)) {
      const L = e.getCoalescedEvents ? e.getCoalescedEvents() : [];
      if (L.length > 1) for (const q of L) inst.move(...pos(q));
      else inst.move(...pos(e));
    }
  });
  const end = (e) => {
    if (mine(e)) inst.up(...pos(e));
    if (hand === e.pointerId) hand = null;
  };
  const gone = (e) => {
    if (mine(e)) inst.cancel();
    if (hand === e.pointerId) hand = null;
  };
  cv.addEventListener('pointerup', end);
  cv.addEventListener('pointercancel', gone);
  /* after a pointerup this comes too, and finds nothing left to do */
  cv.addEventListener('lostpointercapture', gone);
  cv.addEventListener('contextmenu', (e) => e.preventDefault());
  window.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      if (!sheetWrap.hidden) sheetWrap.hidden = true;
      else if (mode) nav('');
    } else if (inst && sheetWrap.hidden && (e.key === 'z' || e.key === 'u' || e.key === 'Backspace')) inst.undo();
  });
  $('again').addEventListener('click', () => {
    if (inst) inst.restart();
  });
  $('list').addEventListener('click', () => {
    if (sheetWrap.hidden) boards();
    else sheetWrap.hidden = true;
  });
  $('info').addEventListener('click', () => {
    if (sheetWrap.hidden) notes();
    else sheetWrap.hidden = true;
  });
  $('film').addEventListener('click', () => {
    if (sheetWrap.hidden) film();
    else sheetWrap.hidden = true;
  });
  $('ttl').addEventListener('click', () => {
    const n = performance.now();
    ttl = ttl.filter((q) => n - q < 700);
    ttl.push(n);
    if (ttl.length > 2) {
      ttl = [];
      if (APP.dev) log();
    }
  });
  sheetWrap.addEventListener('click', (e) => {
    if (e.target === sheetWrap) sheetWrap.hidden = true;
  });
  const mute = () => {
    $('mute').setAttribute('aria-pressed', !Sfx.muted);
    $('mute').style.opacity = Sfx.muted ? 0.4 : 1;
  };
  $('mute').addEventListener('click', () => {
    Sfx.muted = !Sfx.muted;
    mute();
    if (!Sfx.muted) Sfx.unlock();
  });
  mute();
  window.addEventListener('resize', () => {
    if (inst) size();
  });
  document.addEventListener('visibilitychange', () => {
    Sfx.sleep(document.hidden);
    if (document.hidden && inst) {
      inst.leave();
      Log.keep();
    }
  });
  window.addEventListener('pagehide', () => {
    if (inst) {
      inst.leave();
      Log.shut('left');
    }
  });
  /* after the phone's back gesture a page can come back out of memory as it was. Its sitting was closed, and somebody else may have played
     since, so it is loaded anew. By then the page that was left has written its last line. The old game is dropped without a word, or it
     would write itself down */
  window.addEventListener('pageshow', (e) => {
    if (!e.persisted) return;
    inst = null;
    location.reload();
  });
  window.addEventListener('hashchange', route);
  /* what was written before the letters were ready is written again */
  const lettered = () => {
    if (inst) inst.sig = '';
  };
  if (document.fonts && document.fonts.load) Games.forEach((g) => document.fonts.load('20px ' + g.face).then(lettered, () => {}));

  /* the phone's back button: close an open sheet, leave film mode, otherwise let the system have it */
  window.appBack = () => {
    if (!sheetWrap.hidden) {
      sheetWrap.hidden = true;
      return true;
    }
    if (mode) {
      nav('');
      return true;
    }
    if (inst) inst.leave();
    return false;
  };
  if (!APP.dev) for (const id of ['film', 'info']) $(id).hidden = true;

  /* test hook: lets a script step the open game without waiting for real time */
  window.__lab = {
    get game() {
      return inst;
    },
    step(n = 1, dt = 1 / 60) {
      for (let i = 0; i < n; i++) inst.update(dt);
    },
    paint() {
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      inst.draw(ctx);
    },
    Log,
    Prefs,
    setPref,
  };
  route();
  requestAnimationFrame(frame);
})();
