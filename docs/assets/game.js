// Same rules as the FLAMES Android app. Everything runs here in the browser; names are never sent anywhere.
(function (root) {
  var R = {
    F: ['Friends', '🤝', 'Trust, laughter and someone who picks up at 2 am.'],
    L: ['Lovers', '❤️', 'Sparks on paper. Now go and say hello.'],
    A: ['Affection', '🥰', 'A soft spot that neither of you says out loud.'],
    M: ['Marriage', '💍', 'The notebook has already printed the cards.'],
    E: ['Enemy', '⚡', 'Playful rivals. Every good film starts this way.'],
    S: ['Siblings', '🫂', 'You fight like family and you share like family.']
  };
  function letters(s) { return Array.from(s.toLowerCase()).filter(function (c) { return /\p{L}/u.test(c); }); }
  function flames(a, b) {
    var x = letters(a), y = letters(b), cutX = [], cutY = [];
    x.forEach(function (c, i) {
      for (var j = 0; j < y.length; j++) if (y[j] === c && cutY.indexOf(j) < 0) { cutX.push(i); cutY.push(j); return; }
    });
    var count = x.length + y.length - cutX.length * 2, n = count || 1;
    var left = ['F', 'L', 'A', 'M', 'E', 'S'], order = [], i = 0;
    while (left.length > 1) { i = (i + n - 1) % left.length; order.push(left.splice(i, 1)[0]); }
    return { x: x, y: y, cutX: cutX, cutY: cutY, count: count, order: order, result: left[0] };
  }
  function digits(n) { return String(n).split('').map(Number); }
  function flat(a) { return a.reduce(function (p, n) { return p.concat(digits(n)); }, []); }
  function love(a, b) {
    var s = letters(a + 'loves' + b);
    var row = flat(s.filter(function (c, i) { return s.indexOf(c) === i; }).map(function (c) { return s.filter(function (d) { return d === c; }).length; }));
    var rows = [row], seen = {}; seen[row] = 1;
    while (row.length > 2 && row.join() !== '1,0,0') {
      var h = Math.floor(row.length / 2), t = [];
      for (var i = 0; i < h; i++) t.push(row[i] + row[row.length - 1 - i]);
      if (row.length % 2) t.push(row[h]);
      row = flat(t);
      if (seen[row]) { row = row.slice(0, 2); rows.push(row); break; }
      seen[row] = 1; rows.push(row);
    }
    return { rows: rows, percent: Math.min(100, Number(row.join(''))) };
  }
  if (typeof module !== 'undefined') { module.exports = { flames: flames, love: love }; return; }

  var form = document.getElementById('game'); if (!form) return;
  var mode = form.dataset.mode, out = document.getElementById('out'), said = document.getElementById('said');
  var calm = matchMedia('(prefers-reduced-motion: reduce)').matches, run = 0;
  function el(tag, cls, text) { var e = document.createElement(tag); if (cls) e.className = cls; if (text != null) e.textContent = text; return e; }
  function wait(ms) { return new Promise(function (r) { setTimeout(r, calm ? 0 : ms); }); }
  function nameRow(chars) { var p = el('p', 'letters'); chars.forEach(function (c) { p.appendChild(el('span', '', c)); }); return p; }
  function finish(a, b, big, title, line) {
    var card = el('div', 'result'); card.appendChild(el('p', 'who', a + ' & ' + b));
    card.appendChild(el('p', 'big', big)); card.appendChild(el('p', 'title', title)); card.appendChild(el('p', 'line', line));
    var bar = el('div', 'actions'), share = el('button', 'btn small', 'Share result'); share.type = 'button';
    share.onclick = function () {
      var text = a + ' & ' + b + ': ' + (mode === 'flames' ? title + ' ' + big : big + ' ' + title) + '\nTry your names: ' + location.origin + location.pathname;
      if (navigator.share) navigator.share({ text: text }).catch(function () {});
      else if (navigator.clipboard) navigator.clipboard.writeText(text).then(function () { share.textContent = 'Copied, now paste it'; });
    };
    var again = el('button', 'btn ghost small', 'Try another name'); again.type = 'button';
    again.onclick = function () { form.b.value = ''; form.b.focus(); };
    bar.appendChild(share); bar.appendChild(again); card.appendChild(bar);
    var get = el('p', 'getapp'), link = el('a', '', 'Play it in the free Android app'); link.href = form.dataset.app; get.appendChild(link); card.appendChild(get); out.appendChild(card);
    said.textContent = a + ' and ' + b + ': ' + (mode === 'love' ? big + ' ' : '') + title;
    card.scrollIntoView({ block: 'nearest', behavior: calm ? 'auto' : 'smooth' });
  }
  form.addEventListener('submit', async function (ev) {
    ev.preventDefault();
    var a = form.a.value.trim(), b = form.b.value.trim(), me = ++run;
    out.textContent = ''; said.textContent = '';
    if (!letters(a).length || !letters(b).length) { out.appendChild(el('p', 'note', 'Write both names first, using letters.')); return; }
    if (mode === 'flames') {
      var g = flames(a, b), r1 = nameRow(g.x), r2 = nameRow(g.y);
      out.appendChild(r1); out.appendChild(r2);
      for (var i = 0; i < g.cutX.length; i++) { await wait(260); if (me !== run) return; r1.children[g.cutX[i]].className = 'cut'; r2.children[g.cutY[i]].className = 'cut'; }
      await wait(300); if (me !== run) return;
      out.appendChild(el('p', 'note', g.count ? 'Letters left: ' + g.count : 'Every letter matched, so we count 1'));
      var f = el('p', 'letters flames'); 'FLAMES'.split('').forEach(function (c) { f.appendChild(el('span', '', c)); }); out.appendChild(f);
      for (var k = 0; k < g.order.length; k++) { await wait(420); if (me !== run) return; f.children['FLAMES'.indexOf(g.order[k])].className = 'cut'; }
      f.children['FLAMES'.indexOf(g.result)].className = 'win';
      await wait(350); if (me !== run) return;
      finish(a, b, R[g.result][1], R[g.result][0], R[g.result][2]);
    } else {
      var l = love(a, b); out.appendChild(el('p', 'note', a + ' loves ' + b));
      for (var m = 0; m < l.rows.length; m++) { await wait(380); if (me !== run) return; out.appendChild(el('p', 'digits', l.rows[m].join(' '))); }
      await wait(300); if (me !== run) return;
      var p = l.percent, band = p >= 85 ? ['Soulmates', 'Some names just belong in the same sentence.'] : p >= 70 ? ['Strong match', 'There is a real spark here.'] : p >= 50 ? ['Promising', 'A good start. The best stories grow slowly.'] : p >= 30 ? ['Worth a try', "Not obvious on paper, but hearts don't read paper."] : ['Opposites', 'Opposites can surprise you. Try your nicknames.'];
      finish(a, b, p + '%', band[0], band[1]);
    }
  });
})(this);
