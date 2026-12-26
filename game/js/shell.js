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
  /* how long a frame may work on a board the player waits for, in ms. The game stands still under the sheet */
  const MAKE = 12;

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
    close();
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
  /* what the sheet shows: '' for the boards sheet or one of the pages for you, or a page behind the boards sheet: a month like 202612, or
     e or b for every board of that kind. far: how far down the boards sheet was when it was left */
  let page = '',
    far = 0;
  /* the board the player waits for while it is being made, and the shores opened by hand since the sheet was */
  let wanted = null;
  const unfolded = new Set();
  function show(html, keep) {
    wanted = null;
    sheet.innerHTML = html + `<button class="close" data-x="1">Back to the ${page ? 'boards' : 'game'}</button>`;
    sheetWrap.hidden = false;
    if (!keep) sheet.scrollTop = 0;
    if (inst) inst.cancel();
  }
  function close() {
    wanted = null;
    page = '';
    unfolded.clear();
    prints.clear();
    sheetWrap.hidden = true;
  }
  /* one step: from a page behind the boards sheet to the sheet, where it was left, and from any sheet to the game */
  function back() {
    if (!page) return close();
    const from = page > 0 ? '.row[data-m]' : `[data-all="${page}"]`;
    page = '';
    wanted = null;
    boards(true);
    sheet.scrollTop = far;
    /* a key goes on from the button that led away */
    sheet.querySelector(from).focus({ preventScroll: true });
  }
  /* the pictures are drawn when their tiles come into sight, so a thousand of them cost nothing until then, and a few in every frame, so
     a sheet full of them holds nothing up */
  const due = [];
  /* those that are drawn, by board, until the sheet closes: a page that is written anew takes them over, so no picture goes and comes back.
     Only the last ones are kept, and that is more than the boards sheet has */
  const prints = new Map();
  const eye = new IntersectionObserver(
    (seen) => {
      for (const { target, isIntersecting } of seen) {
        if (!isIntersecting) continue;
        eye.unobserve(target);
        due.push(target);
      }
    },
    { root: sheet, rootMargin: '150px' },
  );
  function develop() {
    for (const end = performance.now() + MAKE; due.length && performance.now() < end; ) {
      const c = due.shift(),
        g = c.getContext('2d');
      try {
        g.scale(0.5, 0.5);
        def.art.keep(g, 240, 300, inst.done[c.dataset.k].keep);
      } catch (e) {
        /* an old picture that no longer draws */
      }
      prints.set(c.dataset.k, c);
      if (prints.size > 100) prints.delete(prints.keys().next().value);
    }
  }
  /* the boards sheet, or the page behind it. It is also the album: a finished board shows the picture you left on it */
  function boards(keep) {
    const a = Album.of(inst, today()),
      w = keep && wanted;
    eye.disconnect();
    due.length = 0;
    show(!page ? Album.sheet(inst, a, unfolded) : page > 0 ? Album.calendar(inst, a, page) : Album.all(inst, a, page), keep);
    sheet.querySelectorAll('canvas[data-k]').forEach((c) => {
      const print = prints.get(c.dataset.k);
      if (print) c.replaceWith(print);
      else eye.observe(c);
    });
    /* the name of a month stands in one line between its arrows, in any language */
    const name = sheet.querySelector('.month h2');
    if (name && name.scrollWidth > name.clientWidth) name.style.fontSize = Math.floor((30 * name.clientWidth) / name.scrollWidth) + 'px';
    /* the same page written anew is no reason to stop waiting for a board */
    if (w) ask(sheet.querySelector(`[data-b="${w}"]`), w);
  }
  /* way: the arrow that was used, so that a key goes on from the same one. Else it goes on from the top of the new page */
  function turn(to, way) {
    if (!page) far = sheet.scrollTop;
    page = to;
    boards();
    const top = sheet.querySelector('h2');
    top.tabIndex = -1;
    ((way && sheet.querySelector(`[data-way="${way}"]`)) || top).focus();
  }
  /* opens a board. One that has to be made first is made in small pieces while the sheet stays, and its tile waits, a little dimmed. Until
     then nothing else can be asked for */
  function ask(b, key) {
    if (wanted) return;
    if (inst.ready(key)) {
      close();
      inst.start(key);
      return;
    }
    wanted = key;
    b.classList.add('wait');
    b.setAttribute('aria-busy', 'true');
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
    if (d.x) back();
    else if (d.b) ask(b, d.b);
    else if (d.m) turn(+d.m, d.way);
    else if (d.all) turn(d.all);
    else if (d.shore) {
      if (!unfolded.delete(d.shore)) unfolded.add(d.shore);
      boards(true);
      sheet.querySelector(`[data-shore="${d.shore}"]`).focus({ preventScroll: true });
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
      boards(true);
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
    if (!inst) return;
    if (!sheetWrap.hidden) {
      develop();
      if (wanted && inst.foresee(wanted, MAKE)) {
        const key = wanted;
        close();
        inst.start(key);
      }
      return;
    }
    if (window.__hold) return;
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
      if (!sheetWrap.hidden) back();
      else if (mode) nav('');
    } else if (inst && sheetWrap.hidden && (e.key === 'z' || e.key === 'u' || e.key === 'Backspace')) inst.undo();
  });
  $('again').addEventListener('click', () => {
    if (inst) inst.restart();
  });
  $('list').addEventListener('click', () => {
    if (sheetWrap.hidden) boards();
    else close();
  });
  $('info').addEventListener('click', () => {
    if (sheetWrap.hidden) notes();
    else close();
  });
  $('film').addEventListener('click', () => {
    if (sheetWrap.hidden) film();
    else close();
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
    if (e.target === sheetWrap) close();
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

  /* the phone's back button: one step back in an open sheet, leave film mode, otherwise let the system have it */
  window.appBack = () => {
    if (!sheetWrap.hidden) {
      back();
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
