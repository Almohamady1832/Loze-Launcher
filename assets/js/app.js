/* =========================================================
   Loze Launcher — site behaviour
   - voxel hero scene (canvas 2D, isometric, no libraries)
   - segmented scroll progress, scroll reveals
   - sticky feature switcher, drag-scroll screenshot rail
   - cursor + magnetic buttons on fine pointers
   Degrades: reduced motion renders one static frame,
   low-end devices drop dust and halve the frame rate.
   ========================================================= */
(function () {
  'use strict';

  var root = document.documentElement;
  var reducedQuery = window.matchMedia('(prefers-reduced-motion: reduce)');
  var reduced = reducedQuery.matches;
  var cores = navigator.hardwareConcurrency || 4;
  var mem = navigator.deviceMemory || 4;
  var lowEnd = cores <= 4 || mem <= 3;

  reducedQuery.addEventListener && reducedQuery.addEventListener('change', function (e) {
    reduced = e.matches;
    if (reduced) { stopScene(); drawScene(0, true); }
    else { startScene(); }
  });

  /* ---------------------------------------------------------
     Hero: isometric voxel island, drawn with the app's palette
     --------------------------------------------------------- */
  var cvs = document.getElementById('scene');
  var scene = null;

  function startScene() { if (scene) scene.start(); }
  function stopScene() { if (scene) scene.stop(); }
  function drawScene(t, still) { if (scene) scene.frame(t, still); }

  function buildScene(canvas) {
    var ctx = canvas.getContext('2d');
    var W = 0, H = 0, dpr = 1;
    var raf = 0, last = 0, visible = true, stopped = true;
    var angle = -0.62, angleTarget = -0.62;
    var pointerX = 0, pointerY = 0, targetPX = 0, targetPY = 0;
    var scrollP = 0;
    var FPS = lowEnd ? 32 : 60;

    // island height map (5 x 5, tallest in the middle)
    var MAP = [
      [0, 1, 1, 0, 0],
      [1, 2, 3, 1, 0],
      [1, 3, 4, 2, 1],
      [0, 1, 2, 1, 0],
      [0, 0, 1, 0, 0]
    ];

    var blocks = [];
    for (var i = 0; i < 5; i++) {
      for (var j = 0; j < 5; j++) {
        var h = MAP[j][i];
        for (var y = 0; y < h; y++) {
          blocks.push({
            x: i - 2.5, y: y, z: j - 2.5, s: 1,
            kind: y === h - 1 ? 'grass' : 'dirt',
            bob: 0, phase: 0
          });
        }
      }
    }

    // floating accent blocks (cyan), plus a couple of loose grass blocks
    var floaters = [
      { x: -2.9, y: 2.1, z: 0.9, s: 0.66, kind: 'cyan', amp: 0.34, phase: 0.0, speed: 0.55 },
      { x: 2.3, y: 2.8, z: -0.7, s: 0.58, kind: 'cyan', amp: 0.28, phase: 1.9, speed: 0.47 },
      { x: 0.5, y: 3.9, z: 1.7, s: 0.48, kind: 'cyan', amp: 0.4, phase: 3.4, speed: 0.62 },
      { x: -1.8, y: 3.4, z: -1.9, s: 0.5, kind: 'grass', amp: 0.3, phase: 2.4, speed: 0.5 },
      { x: 2.2, y: 1.5, z: 2.3, s: 0.44, kind: 'grass', amp: 0.26, phase: 4.1, speed: 0.68 }
    ];
    for (var f = 0; f < floaters.length; f++) {
      var fl = floaters[f];
      blocks.push({
        x: fl.x, y: fl.y, z: fl.z, s: fl.s, kind: fl.kind,
        bob: 0, phase: fl.phase, amp: fl.amp, speed: fl.speed
      });
    }

    var dust = [];
    var DUST_N = lowEnd ? 0 : 34;
    var copyRight = 0, copyBottom = 0, heroHeight = 0;

    function measureCopy() {
      var title = document.querySelector('.hero__title');
      var inner = document.querySelector('.hero__inner');
      if (title) {
        var tr = title.getBoundingClientRect();
        copyRight = tr.right;
      }
      if (inner) {
        var ir = inner.getBoundingClientRect();
        copyBottom = ir.bottom + window.scrollY;
      }
      if (!copyBottom) copyBottom = H * 0.55;
      var heroEl = document.querySelector('.hero');
      heroHeight = heroEl ? heroEl.offsetHeight : H;
    }

    var COL = {
      grassTop: '#7ED957',
      grassTopDark: '#6CC647',
      dirtTop: '#8B5E33',
      right: '#8B5E33',
      rightLip: '#5DAF3C',
      left: '#6B4526',
      leftLip: '#3E7F26',
      cyanTop: '#7BE8F8',
      cyanRight: '#12DCF2',
      cyanLeft: '#0A7E92'
    };

    function resize() {
      measureCopy();
      var rect = canvas.getBoundingClientRect();
      W = Math.max(1, rect.width);
      H = Math.max(1, rect.height);
      dpr = Math.min(window.devicePixelRatio || 1, lowEnd ? 1.35 : 2);
      canvas.width = Math.round(W * dpr);
      canvas.height = Math.round(H * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      seedDust();
    }

    function seedDust() {
      dust.length = 0;
      for (var n = 0; n < DUST_N; n++) {
        dust.push({
          x: Math.random() * W,
          y: Math.random() * H,
          r: Math.random() * 1.6 + 0.6,
          sp: Math.random() * 9 + 5,
          sw: Math.random() * Math.PI * 2,
          a: Math.random() * 0.22 + 0.06
        });
      }
    }

    function project(x, y, z, cos, sin) {
      var rx = x * cos - z * sin;
      var rz = x * sin + z * cos;
      return [(rx - rz) * 0.8660254, (rx + rz) * 0.5 - y];
    }

    function frame(t, still) {
      if (!W) resize();

      var time = t / 1000;
      var heroH = heroHeight || H || 1;
      var isWide = W > 900;

      // camera
      var ease = still ? 1 : 0.055;
      angle += (angleTarget - angle) * ease;
      pointerX += (targetPX - pointerX) * ease;
      pointerY += (targetPY - pointerY) * ease;

      var unit, cx, cy;
      if (isWide) {
        var left = Math.max(copyRight + 44, W * 0.60);
        unit = Math.min(W * 0.036, H * 0.062, (W * 1.07 - left) / 10.4);
        unit *= 1 - scrollP * 0.1;
        cx = left + 5.2 * unit + pointerX * 26;
        cy = H * 0.575 - scrollP * heroH * 0.12 + pointerY * 20;
      } else {
        unit = Math.min(W * 0.078, H * 0.145);
        cx = W * 0.5 + pointerX * 18;
        cy = H * 0.525 - scrollP * heroH * 0.06 + pointerY * 12;
      }

      var cos = Math.cos(angle);
      var sin = Math.sin(angle);

      ctx.clearRect(0, 0, W, H);

      // soft cyan bloom behind the island
      var bloom = ctx.createRadialGradient(cx, cy, 0, cx, cy, Math.max(W, H) * 0.46);
      bloom.addColorStop(0, 'rgba(18,220,242,0.115)');
      bloom.addColorStop(0.45, 'rgba(18,220,242,0.035)');
      bloom.addColorStop(1, 'rgba(18,220,242,0)');
      ctx.fillStyle = bloom;
      ctx.fillRect(0, 0, W, H);

      // dust motes
      if (DUST_N) {
        for (var d = 0; d < dust.length; d++) {
          var p = dust[d];
          var dy = still ? 0 : (time * p.sp) % (H + 40);
          var y = p.y - dy;
          if (y < -20) y += H + 40;
          var x = p.x + Math.sin(time * 0.6 + p.sw) * 8;
          ctx.globalAlpha = p.a;
          ctx.fillStyle = '#12DCF2';
          ctx.fillRect(x, y, p.r, p.r);
        }
        ctx.globalAlpha = 1;
      }

      // depth sort: far to near
      var draw = [];
      for (var b = 0; b < blocks.length; b++) {
        var blk = blocks[b];
        var by = blk.y;
        if (blk.amp) {
          by += still ? 0 : Math.sin(time * blk.speed + blk.phase) * blk.amp;
        }
        var hx = blk.x + blk.s / 2, hz = blk.z + blk.s / 2;
        var rcx = hx * cos - hz * sin;
        var rcz = hx * sin + hz * cos;
        draw.push({
          blk: blk,
          y: by,
          depth: rcx + by + blk.s / 2 + rcz
        });
      }
      draw.sort(function (a, b2) { return a.depth - b.depth; });

      for (var k = 0; k < draw.length; k++) {
        var item = draw[k];
        var bl = item.blk;
        var s = bl.s;
        var x0 = bl.x, x1 = bl.x + s;
        var y0 = item.y, y1 = item.y + s;
        var z0 = bl.z, z1 = bl.z + s;

        var top = [
          project(x0, y1, z0, cos, sin),
          project(x1, y1, z0, cos, sin),
          project(x1, y1, z1, cos, sin),
          project(x0, y1, z1, cos, sin)
        ];
        var right = [
          project(x1, y0, z0, cos, sin),
          project(x1, y1, z0, cos, sin),
          project(x1, y1, z1, cos, sin),
          project(x1, y0, z1, cos, sin)
        ];
        var left = [
          project(x0, y0, z1, cos, sin),
          project(x1, y0, z1, cos, sin),
          project(x1, y1, z1, cos, sin),
          project(x0, y1, z1, cos, sin)
        ];

        var kind = bl.kind;
        var topCol = kind === 'grass' ? COL.grassTop : kind === 'cyan' ? COL.cyanTop : COL.dirtTop;
        var rightCol = kind === 'grass' ? COL.right : kind === 'cyan' ? COL.cyanRight : COL.right;
        var leftCol = kind === 'grass' ? COL.left : kind === 'cyan' ? COL.cyanLeft : COL.left;

        ctx.save();
        ctx.translate(cx, cy);
        ctx.scale(unit, unit);

        poly(top, topCol);
        poly(right, rightCol);
        poly(left, leftCol);

        // grass lip on both visible side faces
        if (kind === 'grass') {
          var lip = s * 0.24;
          poly([
            project(x1, y1, z0, cos, sin),
            project(x1, y1, z1, cos, sin),
            project(x1, y1 - lip, z1, cos, sin),
            project(x1, y1 - lip, z0, cos, sin)
          ], COL.rightLip);
          poly([
            project(x0, y1, z1, cos, sin),
            project(x1, y1, z1, cos, sin),
            project(x1, y1 - lip, z1, cos, sin),
            project(x0, y1 - lip, z1, cos, sin)
          ], COL.leftLip);
        }
        ctx.restore();
      }

    }

    function poly(pts, fill) {
      ctx.beginPath();
      ctx.moveTo(pts[0][0], pts[0][1]);
      for (var i = 1; i < pts.length; i++) ctx.lineTo(pts[i][0], pts[i][1]);
      ctx.closePath();
      ctx.fillStyle = fill;
      ctx.fill();
    }

    function loop(t) {
      if (stopped) return;
      raf = requestAnimationFrame(loop);
      var step = 1000 / FPS;
      if (t - last < step - 1) return;
      last = t;
      scrollP = Math.min(1, Math.max(0, window.scrollY / (H || 1)));
      angleTarget = -0.62 + pointerX * 0.3 + scrollP * 0.55;
      frame(t, false);
    }

    function start() {
      if (stopped) {
        stopped = false;
        last = 0;
        raf = requestAnimationFrame(loop);
      }
    }
    function stop() {
      stopped = true;
      if (raf) cancelAnimationFrame(raf);
      raf = 0;
    }

    resize();
    if (document.fonts && document.fonts.ready) {
      document.fonts.ready.then(function () { measureCopy(); });
    }
    window.addEventListener('load', measureCopy);
    window.addEventListener('resize', function () {
      resize();
      if (reduced) frame(0, true);
    });

    if ('ResizeObserver' in window) {
      new ResizeObserver(function () { resize(); if (reduced) frame(0, true); }).observe(canvas);
    }

    if (window.PointerEvent) {
      window.addEventListener('pointermove', function (e) {
        targetPX = (e.clientX / window.innerWidth - 0.5) * 2;
        targetPY = (e.clientY / window.innerHeight - 0.5) * 2;
      }, { passive: true });
    }

    if ('IntersectionObserver' in window) {
      new IntersectionObserver(function (entries) {
        visible = entries[0].isIntersecting;
        if (visible && !reduced) start(); else stop();
      }, { threshold: 0.02 }).observe(canvas);
    }

    document.addEventListener('visibilitychange', function () {
      if (document.hidden) stop();
      else if (visible && !reduced) start();
    });

    return { start: start, stop: stop, frame: frame };
  }

  if (cvs) {
    scene = buildScene(cvs);
    if (reduced) scene.frame(0, true);
    else scene.start();
  }

  /* ---------------------------------------------------------
     Segmented scroll progress (15 cells, like the app)
     --------------------------------------------------------- */
  var cells = document.getElementById('progressCells');
  if (cells) {
    for (var c = 0; c < 15; c++) cells.appendChild(document.createElement('i'));
    var cellNodes = cells.children;
    var lastFilled = -1;
    var updateProgress = function () {
      var max = document.documentElement.scrollHeight - window.innerHeight;
      var p = max > 0 ? Math.min(1, Math.max(0, window.scrollY / max)) : 0;
      var filled = Math.round(p * 15);
      if (filled !== lastFilled) {
        for (var i = 0; i < 15; i++) cellNodes[i].className = i < filled ? 'on' : '';
        lastFilled = filled;
      }
    };
    window.addEventListener('scroll', updateProgress, { passive: true });
    window.addEventListener('resize', updateProgress);
    updateProgress();
  }

  /* ---------------------------------------------------------
     Nav state
     --------------------------------------------------------- */
  var nav = document.getElementById('nav');
  if (nav) {
    var onScroll = function () {
      nav.classList.toggle('is-stuck', window.scrollY > 24);
    };
    window.addEventListener('scroll', onScroll, { passive: true });
    onScroll();
  }

  /* ---------------------------------------------------------
     Scroll reveals
     --------------------------------------------------------- */
  var revealables = document.querySelectorAll('.reveal, .swatch');
  var pending = [];
  for (var r = 0; r < revealables.length; r++) pending.push(revealables[r]);

  // Belt and braces: a scroll check runs alongside the observer, so a missed
  // callback can never leave a section stuck at opacity 0.
  var checkReveals = function () {
    if (!pending.length) return;
    var limit = window.innerHeight * 0.92;
    var keep = [];
    for (var i = 0; i < pending.length; i++) {
      var el = pending[i];
      var rect = el.getBoundingClientRect();
      if (rect.top < limit && rect.bottom > -40) el.classList.add('in');
      else keep.push(el);
    }
    pending = keep;
  };

  if ('IntersectionObserver' in window) {
    var revealIO = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add('in');
          revealIO.unobserve(entry.target);
        }
      });
    }, { rootMargin: '0px 0px -8% 0px', threshold: 0.05 });
    for (var r2 = 0; r2 < revealables.length; r2++) revealIO.observe(revealables[r2]);
  }

  var revealTick = 0;
  var onRevealScroll = function () {
    if (revealTick) return;
    revealTick = requestAnimationFrame(function () {
      revealTick = 0;
      checkReveals();
    });
  };
  window.addEventListener('scroll', onRevealScroll, { passive: true });
  window.addEventListener('resize', onRevealScroll);
  window.addEventListener('load', checkReveals);
  setTimeout(checkReveals, 900);
  checkReveals();

  /* ---------------------------------------------------------
     Feature switcher (sticky visual follows the step in view)
     --------------------------------------------------------- */
  var steps = document.querySelectorAll('.step');
  var shots = document.querySelectorAll('.shot');
  if (steps.length && 'IntersectionObserver' in window) {
    var setShot = function (name) {
      for (var i = 0; i < shots.length; i++) {
        shots[i].classList.toggle('is-on', shots[i].getAttribute('data-shot') === name);
      }
      for (var j = 0; j < steps.length; j++) {
        steps[j].classList.toggle('is-on', steps[j].getAttribute('data-shot') === name);
      }
    };
    var stepIO = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) setShot(entry.target.getAttribute('data-shot'));
      });
    }, { rootMargin: '-46% 0px -46% 0px', threshold: 0 });
    for (var s = 0; s < steps.length; s++) stepIO.observe(steps[s]);
  }

  /* ---------------------------------------------------------
     Screenshot rail: buttons, drag, progress
     --------------------------------------------------------- */
  var rail = document.getElementById('rail');
  if (rail) {
    var bar = document.getElementById('railBar');
    var prev = document.getElementById('railPrev');
    var next = document.getElementById('railNext');
    var cardStep = function () {
      var card = rail.querySelector('.card');
      if (!card) return 320;
      var gap = parseFloat(getComputedStyle(rail).columnGap || '20') || 20;
      return card.getBoundingClientRect().width + gap;
    };
    var updateRailBar = function () {
      var max = rail.scrollWidth - rail.clientWidth;
      var p = max > 0 ? rail.scrollLeft / max : 0;
      if (bar) {
        var trackW = rail.clientWidth;
        var ratio = Math.min(1, rail.clientWidth / rail.scrollWidth);
        var thumb = Math.max(12, ratio * 100);
        bar.style.width = thumb + '%';
        bar.style.transform = 'translateX(' + (p * (100 - thumb) / thumb * 100) + '%)';
      }
      if (prev) prev.disabled = rail.scrollLeft < 8;
      if (next) next.disabled = rail.scrollLeft > max - 8;
    };
    rail.addEventListener('scroll', updateRailBar, { passive: true });
    window.addEventListener('resize', updateRailBar);
    if (prev) prev.addEventListener('click', function () { rail.scrollBy({ left: -cardStep(), behavior: reduced ? 'auto' : 'smooth' }); });
    if (next) next.addEventListener('click', function () { rail.scrollBy({ left: cardStep(), behavior: reduced ? 'auto' : 'smooth' }); });

    // pointer drag (mouse only; touch already scrolls natively)
    var dragging = false, startX = 0, startLeft = 0, moved = 0;
    rail.addEventListener('pointerdown', function (e) {
      if (e.pointerType !== 'mouse') return;
      dragging = true; moved = 0;
      startX = e.clientX;
      startLeft = rail.scrollLeft;
      rail.classList.add('is-dragging');
    });
    rail.addEventListener('pointermove', function (e) {
      if (!dragging) return;
      var dx = e.clientX - startX;
      moved = Math.max(moved, Math.abs(dx));
      rail.scrollLeft = startLeft - dx;
    });
    var endDrag = function () {
      if (!dragging) return;
      dragging = false;
      rail.classList.remove('is-dragging');
      if (moved < 6) return;
      rail.scrollTo({ left: Math.round(rail.scrollLeft / cardStep()) * cardStep(), behavior: reduced ? 'auto' : 'smooth' });
    };
    rail.addEventListener('pointerup', endDrag);
    rail.addEventListener('pointerleave', endDrag);
    rail.addEventListener('pointercancel', endDrag);
    rail.addEventListener('keydown', function (e) {
      if (e.key === 'ArrowRight') { rail.scrollBy({ left: cardStep(), behavior: 'smooth' }); e.preventDefault(); }
      if (e.key === 'ArrowLeft') { rail.scrollBy({ left: -cardStep(), behavior: 'smooth' }); e.preventDefault(); }
    });
    updateRailBar();
    setTimeout(updateRailBar, 300);
  }

  /* ---------------------------------------------------------
     Cursor + magnetic buttons (fine pointers only)
     --------------------------------------------------------- */
  if (window.matchMedia('(pointer: fine)').matches && !reduced) {
    var cursor = document.querySelector('.cursor');
    if (cursor) {
      var cx2 = window.innerWidth / 2, cy2 = window.innerHeight / 2;
      var tx = cx2, ty = cy2;
      var cursorOn = false;
      var render = function () {
        cx2 += (tx - cx2) * 0.22;
        cy2 += (ty - cy2) * 0.22;
        cursor.style.transform = 'translate3d(' + cx2 + 'px,' + cy2 + 'px,0)';
        requestAnimationFrame(render);
      };
      window.addEventListener('pointermove', function (e) {
        tx = e.clientX; ty = e.clientY;
        if (!cursorOn) { cursorOn = true; cursor.classList.add('is-on'); }
      }, { passive: true });
      document.addEventListener('pointerleave', function () {
        cursorOn = false; cursor.classList.remove('is-on');
      });
      var hotTargets = 'a, button, .card, .swatch, .step__media img';
      document.addEventListener('pointerover', function (e) {
        if (e.target.closest && e.target.closest(hotTargets)) cursor.classList.add('is-hot');
      });
      document.addEventListener('pointerout', function (e) {
        if (e.target.closest && e.target.closest(hotTargets)) cursor.classList.remove('is-hot');
      });
      render();
    }

    var magnets = document.querySelectorAll('.magnet');
    Array.prototype.forEach.call(magnets, function (el) {
      el.addEventListener('pointermove', function (e) {
        var rect = el.getBoundingClientRect();
        var dx = (e.clientX - (rect.left + rect.width / 2)) / rect.width;
        var dy = (e.clientY - (rect.top + rect.height / 2)) / rect.height;
        el.style.transform = 'translate(' + (dx * 7).toFixed(2) + 'px,' + (dy * 5).toFixed(2) + 'px)';
      });
      el.addEventListener('pointerleave', function () {
        el.style.transform = '';
      });
    });
  }
})();
