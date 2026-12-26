'use strict';
/* The boards sheet, which is also the album: what stands on it, and its three pages as HTML. Nothing here draws or touches the page, so a
   test can read it all. shell.js puts it on the screen and fills in the pictures.
   A finished board can always be found again, nothing is locked, and nothing here counts or marks what is missing. */
const Album = (() => {
  /* how many boards of one kind stand on the sheet itself: two rows of five, the new one among them. The rest is one tap further */
  const FIT = 10;
  /* the first day that can be played, unless an earlier one was finished */
  const FIRST = 20260101;
  /* endless and bonus boards with a higher number come from a damaged save, and a list of them would never end */
  const MOST = 9999;

  /* ---------- days are numbers like 20261224, months like 202612 ---------- */
  const date = (day) => {
    const t = new Date(2000, 0, 1);
    t.setFullYear(Math.floor(day / 10000), (Math.floor(day / 100) % 100) - 1, day % 100);
    return t;
  };
  const number = (t) => t.getFullYear() * 10000 + (t.getMonth() + 1) * 100 + t.getDate();
  /* a damaged save may name a day that never was */
  const real = (day) => day >= 19700101 && day <= 99991231 && number(date(day)) === day;
  const month = (m, by) => {
    const n = Math.floor(m / 100) * 12 + (m % 100) - 1 + by;
    return Math.floor(n / 12) * 100 + (n % 12) + 1;
  };

  /* ---------- what there is ---------- */
  const at = (key) => +key.slice(1);
  /* everything the sheet offers, as keys, the newest first. now: today's date. A day after today is never offered. If one was finished,
     because the phone's date was wrong, it is there again when that day comes */
  function of(game, now) {
    const done = (kind) =>
        Object.keys(game.done)
          .filter((k) => k[0] === kind && at(k) >= 0 && (kind === 'd' || at(k) <= MOST))
          .sort((a, b) => at(b) - at(a)),
      days = done('d').filter((k) => real(at(k)) && at(k) <= now),
      e = done('e'),
      opened = Math.max(Math.min(game.opened, MOST), ...done('b').map(at)),
      last = Math.floor(now / 100);
    return {
      now,
      today: 'd' + now,
      days: days.filter((k) => at(k) !== now),
      shores: game.shores,
      new: { e: 'e' + (Math.max(Store.get(game.def.saves + '.far', 0), ...e.map(at)) + 1), b: 'b' + (opened + 1) },
      e,
      b: Array.from({ length: opened }, (_, i) => 'b' + (opened - i)),
      first: Math.min(last, Math.floor(FIRST / 100), ...days.map((k) => Math.floor(at(k) / 100))),
      last,
    };
  }
  /* the days of a month up to today, as keys, with an empty place for each day of the week before the 1st. start: the day the week begins
     with here, 1 for Monday to 7 for Sunday */
  function days(a, m, start) {
    const n = number(new Date(Math.floor(m / 100), m % 100, 0)) % 100,
      list = Array((date(m * 100 + 1).getDay() + 7 - start) % 7).fill(null);
    for (let d = 1; d <= n && m * 100 + d <= a.now; d++) list.push('d' + (m * 100 + d));
    return list;
  }
  /* the month to begin with: that of the open day, or this one */
  function opening(a, key) {
    const m = key[0] === 'd' ? Math.floor(at(key) / 100) : a.last;
    return m >= a.first && m <= a.last ? m : a.last;
  }

  /* ---------- how it is written here ---------- */
  const write = (day, o) => date(day).toLocaleDateString(undefined, o);
  const short = (day) => write(day, { day: 'numeric', month: 'short' });
  const title = (m) => write(m * 100 + 1, { month: 'long', year: 'numeric' });
  function week() {
    try {
      const l = new Intl.Locale(navigator.language);
      return (l.getWeekInfo ? l.getWeekInfo() : l.weekInfo).firstDay;
    } catch (e) {
      return 1;
    }
  }

  /* ---------- the pages ---------- */
  /* say is for a screen reader, which reads a tile without the heading above it */
  const tile = (g, k, label, say = label, kind = 'tile') =>
    `<button data-b="${k}" class="${kind}${g.key === k ? ' on' : ''}" aria-label="${say}${g.found(k)}"><i>${g.done[k] ? `<canvas width="120" height="150" data-k="${k}"></canvas>` : ''}<span>${label}</span></i></button>`;
  const tiles = (list) => `<div class="tiles">${list.join('')}</div>`;
  const day = (g, k) => tile(g, k, short(at(k)));
  const many = { e: 'Endless board', b: 'Bonus board' };
  const numbered = (g, kind, list) => list.map((k) => tile(g, k, k.slice(1), `${many[kind]} ${k.slice(1)}`));
  /* shown: those of the list that stand on the sheet */
  const more = (kind, list, shown) => (list.length > shown.length ? `<button class="row" data-all="${kind}">All ${many[kind].toLowerCase()}s</button>` : '');

  /* unfolded: the names of the shores the player has opened by hand */
  function sheet(g, a, unfolded) {
    const { def } = g,
      e = a.e.slice(0, FIT - 1),
      b = a.b.slice(0, FIT),
      shore = (s) =>
        s.open
          ? `<div><h3>${s.name}</h3>${tiles(s.tiles.map((t) => tile(g, t.key, t.label, t.say)))}</div>`
          : `<div><h3 class="fold"><button class="row" data-shore="${s.name}" aria-expanded="${unfolded.has(s.name)}">${s.name}</button></h3>${unfolded.has(s.name) ? tiles(s.tiles.map((t) => tile(g, t.key, t.label, t.say))) : ''}</div>`;
    return `<h2>${def.name}</h2>
      <div><h3>Today</h3>${tiles([tile(g, a.today, short(a.now), 'Today, ' + short(a.now)), ...a.days.slice(0, FIT - 1).map((k) => day(g, k))])}<p class="fine">The same board for everyone. A day you miss is only a day you missed.</p><button class="row" data-m="${opening(a, g.key)}">All days</button></div>
      ${a.shores.map(shore).join('')}
      <div><h3>Endless</h3>${tiles([tile(g, a.new.e, 'New', 'New endless board'), ...numbered(g, 'e', e)])}${more('e', a.e, e)}</div>
      <div><h3>Light</h3><div class="opts two">${def.lights
        .map((l, i) => {
          const own = !i || Store.get(def.saves + '.own.' + l, false);
          return `<button data-l="${l}" class="${g.light === l ? 'on' : ''}">${def.lightNames[l]}${own ? '' : ' <b>AD</b>'}</button>`;
        })
        .join('')}</div></div>
      <div><h3>Something extra</h3><div class="opts"><button data-b="${a.new.b}">Bonus board ${at(a.new.b)} <b>AD</b></button></div>${b.length ? tiles(numbered(g, 'b', b)) : ''}${more('b', a.b, b)}<p class="fine">Buttons marked AD are placeholders and give the reward straight away. They only ever add a light or a board.</p></div>`;
  }
  /* always six weeks high, so that the arrows stay under the thumb from month to month */
  function calendar(g, a, m) {
    const start = week(),
      list = days(a, m, start),
      letters = Array.from({ length: 7 }, (_, i) => `<b aria-hidden="true">${write(20240100 + start + i, { weekday: 'narrow' })}</b>`),
      arrow = (to, word, way) =>
        to < a.first || to > a.last ? '<span></span>' : `<button data-m="${to}" data-way="${way}" aria-label="${word}, ${title(to)}"><svg viewBox="0 0 20 20"><path d="${way < 0 ? 'M12 4 6 10l6 6' : 'M8 4l6 6-6 6'}"/></svg></button>`;
    return `<div class="month">${arrow(month(m, -1), 'Earlier', -1)}<h2>${title(m)}</h2>${arrow(month(m, 1), 'Later', 1)}</div>
      <div class="days">${letters.join('')}${Array.from({ length: 42 }, (_, i) => (list[i] ? tile(g, list[i], String(at(list[i]) % 100), (at(list[i]) === a.now ? 'Today, ' : '') + short(at(list[i])), 'day') : '<span></span>')).join('')}</div>`;
  }
  /* every one of a kind, the newest first */
  const all = (g, a, kind) => `<h2>${many[kind]}s</h2>${tiles(numbered(g, kind, a[kind]))}`;

  return { FIT, FIRST, real, month, of, days, opening, sheet, calendar, all };
})();
