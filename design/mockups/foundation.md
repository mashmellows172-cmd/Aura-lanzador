# NOTHING × NIAGARA — Shared Mockup Foundation

Paste blocks **a** in `<style>` and **b–d** in one `<script>` (order b → c → d). No external deps.
Phone screen root = `.screen` (390×867, aspect 1220:2712). Theme lives on `data-theme` of the screen root
(or `<html>`); motion vars are written by `Motion.apply()` on the same element.

## a) CSS tokens

```css
:root{
  --accent:#D71921; --accent-ink:#FFFFFF;           /* Nothing red: ONLY accent, use sparingly */
  --font-dot:ui-monospace,"SF Mono",Menlo,Consolas,monospace; /* fallback; real dot type = renderDots */
  --font-mono:ui-monospace,"SF Mono","Cascadia Mono",Menlo,Consolas,monospace;
  --font-sans:ui-sans-serif,system-ui,-apple-system,"Segoe UI",Roboto,sans-serif;
  /* type scale (px, 1.2 ratio-ish) */
  --fs-10:10px; --fs-12:12px; --fs-14:14px; --fs-16:16px; --fs-20:20px; --fs-24:24px; --fs-32:32px; --fs-48:48px;
  --lh-tight:1.1; --lh:1.4; --tracking-caps:.12em;  /* labels: mono, uppercase, wide tracking */
  /* 8pt grid (4 = half step) */
  --s-0:0; --s-05:4px; --s-1:8px; --s-2:16px; --s-3:24px; --s-4:32px; --s-5:40px; --s-6:48px; --s-8:64px;
  /* radii */
  --r-xs:4px; --r-sm:8px; --r-md:16px; --r-lg:24px; --r-xl:32px; --r-pill:999px; --r-phone:52px;
  --dot-grid-size:16px; --dot-size:1px;
  /* motion (overwritten live by Motion.apply) */
  --dur-fast:150ms; --dur:300ms; --dur-slow:520ms; --stagger:28ms; --wave:1;
  --ease:cubic-bezier(.2,.8,.2,1); --ease-spring:cubic-bezier(.2,.8,.2,1);
}
[data-theme="dark"],:root:not([data-theme]){
  --bg:#000000; --surface-1:#111111; --surface-2:#1A1A1A; --text:#FFFFFF; --text-2:#8A8A8A;
  --text-3:#4D4D4D; --line:#262626; --dot:rgba(255,255,255,.14); --dot-off:rgba(255,255,255,.08);
  --scrim:rgba(0,0,0,.6); color-scheme:dark;
}
[data-theme="light"]{
  --bg:#F2F2F2; --surface-1:#FFFFFF; --surface-2:#E6E6E6; --text:#000000; --text-2:#6B6B6B;
  --text-3:#A8A8A8; --line:#D6D6D6; --dot:rgba(0,0,0,.14); --dot-off:rgba(0,0,0,.07);
  --scrim:rgba(0,0,0,.25); color-scheme:light;
}
.screen{background:var(--bg);color:var(--text);font-family:var(--font-sans);
  transition:background-color var(--dur) var(--ease),color var(--dur) var(--ease);}
.dot-grid{background-image:radial-gradient(var(--dot) var(--dot-size),transparent calc(var(--dot-size) + .5px));
  background-size:var(--dot-grid-size) var(--dot-grid-size);background-position:center;}
.dot-grid-fade{-webkit-mask-image:linear-gradient(#000,transparent 70%);mask-image:linear-gradient(#000,transparent 70%);}
.surface{background:var(--surface-1);border:1px solid var(--line);border-radius:var(--r-md);}
.label{font-family:var(--font-mono);font-size:var(--fs-10);letter-spacing:var(--tracking-caps);
  text-transform:uppercase;color:var(--text-2);}
.row-title{font-size:var(--fs-24);line-height:var(--lh-tight);font-weight:400;letter-spacing:-.01em;}
.notif-dot{width:6px;height:6px;border-radius:50%;background:var(--accent);}
.glyph-line{height:2px;border-radius:2px;background:var(--text);box-shadow:0 0 8px currentColor;opacity:.9;}
.dots svg{display:block;overflow:visible} .dots{line-height:0;color:var(--text)}
@media (prefers-reduced-motion:reduce){:root{--dur-fast:0ms;--dur:0ms;--dur-slow:0ms;--stagger:0ms}}
/* theme reveal (View Transitions) */
::view-transition-old(root),::view-transition-new(root){animation:none;mix-blend-mode:normal;}
```

## b) 5×7 dot-matrix font + `renderDots`

```js
// Each glyph: 7 rows × 2 hex chars (5 bits, MSB = left column).
const DOT_FONT = {
  '0':'0E11131519110E','1':'040C040404040E','2':'0E11010204081F','3':'1F020402011 10E'.replace(' ',''),
  '4':'02060A121F0202','5':'1F101E0101110E','6':'0608101E11110E','7':'1F010204080808',
  '8':'0E11110E11110E','9':'0E11110F01020C',
  A:'0E11111F111111',B:'1E11111E11111E',C:'0E11101010110E',D:'1C121111111 21C'.replace(' ',''),
  E:'1F10101E10101F',F:'1F10101E101010',G:'0E1110171111 0F'.replace(' ',''),H:'1111111F111111',
  I:'0E04040404040E',J:'07020202021 20C'.replace(' ',''),K:'11121418141211',L:'1010101010101F',
  M:'111B1515111111',N:'11111915131111',O:'0E11111111110E',P:'1E11111E101010',
  Q:'0E111111151 20D'.replace(' ',''),R:'1E11111E141211',S:'0F10100E01011E',T:'1F040404040404',
  U:'1111111111110E',V:'1111111111 0A04'.replace(' ',''),W:'1111111515150A',X:'11110A040A1111',
  Y:'1111110A040404',Z:'1F01020408101F',
  ':':'000C0C000C0C00','°':'0C12120C000000','%':'18190204081303','.':'0000000000 0C0C'.replace(' ',''),
  '-':'0000001F000000',' ':'00000000000000'
};
// Decode once → rows of bit arrays; punctuation is trimmed to its used columns (tighter kerning).
const DOT_GLYPHS = {};
for (const [ch, hex] of Object.entries(DOT_FONT)) {
  let rows = Array.from({length:7}, (_, r) => {
    const v = parseInt(hex.substr(r*2, 2), 16);
    return [4,3,2,1,0].map(b => (v >> b) & 1);
  });
  if (!/[0-9A-Z]/.test(ch)) {
    if (ch === ' ') rows = rows.map(r => r.slice(0, 3));
    else {
      const used = [0,1,2,3,4].filter(c => rows.some(r => r[c]));
      const a = Math.min(...used), b = Math.max(...used);
      rows = rows.map(r => r.slice(a, b + 1));
    }
  }
  DOT_GLYPHS[ch] = rows;
}
/** Pure: returns an SVG string. opts: dot (diameter px), gap (px between dots), color,
 *  ghost (opacity of unlit dots, 0 = hidden), tracking (empty columns between chars),
 *  lineGap (empty rows between lines; '\n' splits lines), square (true = square pixels). */
function dotsSVG(text, opts = {}) {
  const {dot = 4, gap = 2, color = 'currentColor', ghost = 0, tracking = 1, lineGap = 2, square = false} = opts;
  const pitch = dot + gap, rad = dot / 2;
  const lines = String(text).toUpperCase().split('\n');
  let out = '', maxCols = 0;
  lines.forEach((line, li) => {
    let col = 0;
    const y0 = li * (7 + lineGap);
    [...line].forEach((ch, i) => {
      const g = DOT_GLYPHS[ch] || DOT_GLYPHS[' '];
      if (i) col += tracking;
      g.forEach((row, r) => row.forEach((on, c) => {
        if (!on && !ghost) return;
        const cx = (col + c) * pitch + rad, cy = (y0 + r) * pitch + rad;
        const op = on ? '' : ` opacity="${ghost}"`;
        out += square
          ? `<rect x="${cx - rad}" y="${cy - rad}" width="${dot}" height="${dot}"${op}/>`
          : `<circle cx="${cx}" cy="${cy}" r="${rad}"${op}/>`;
      }));
      col += g[0].length;
    });
    maxCols = Math.max(maxCols, col);
  });
  const w = Math.max(0, maxCols * pitch - gap), h = (lines.length * (7 + lineGap) - lineGap) * pitch - gap;
  return `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" ` +
         `fill="${color}" role="img" aria-label="${String(text).replace(/"/g, '')}">${out}</svg>`;
}
/** DOM helper: renderDots(el, '12:45', {dot:6, gap:2, color:'var(--text)'}) → returns the <svg>. */
function renderDots(el, text, opts) {
  el.innerHTML = dotsSVG(text, opts);
  el.classList.add('dots');
  return el.firstElementChild;
}
```

Sizes: clock `{dot:7,gap:2}` (≈ 300px for "12:45"), A–Z bubble letter `{dot:10,gap:3,ghost:.12}`,
headings `{dot:3,gap:1.5}`, labels/badges `{dot:2,gap:1}`.

## c) Motion tokens + spring + speed scale

```js
const MOTION_PRESETS = {
  calm:    {label:'Calm',    dur:420, ease:'cubic-bezier(.4,0,.2,1)',  stiffness:120, damping:20, stagger:40, wave:.6, haptics:true},
  nothing: {label:'Nothing', dur:300, ease:'cubic-bezier(.2,.8,.2,1)', stiffness:220, damping:22, stagger:28, wave:1,  haptics:true},
  snappy:  {label:'Snappy',  dur:180, ease:'cubic-bezier(.2,.9,.1,1)', stiffness:400, damping:30, stagger:16, wave:1.2,haptics:true},
  minimal: {label:'Minimal', dur:200, ease:'cubic-bezier(.25,.1,.25,1)',stiffness:300, damping:35, stagger:0,  wave:.4, haptics:false},
  off:     {label:'Off',     dur:0,   ease:'linear',                   stiffness:300, damping:35, stagger:0,  wave:0,  haptics:false},
};
/** Damped spring (mass 1) simulated at 240 Hz → CSS linear() easing + natural duration (ms). */
function springEasing(stiffness = 220, damping = 22, mass = 1, samples = 40) {
  let x = 0, v = 0, t = 0; const dt = 1 / 240, pts = [];
  while (t < 3) {
    const a = (-stiffness * (x - 1) - damping * v) / mass;
    v += a * dt; x += v * dt; t += dt; pts.push(x);
    if (Math.abs(1 - x) < 0.001 && Math.abs(v) < 0.01) break;
  }
  const out = [0];
  for (let i = 1; i < samples; i++) out.push(+pts[Math.round(i / samples * (pts.length - 1))].toFixed(3));
  out.push(1);
  return {easing: `linear(${out.join(', ')})`, duration: Math.round(t * 1000)};
}
const supportsLinear = typeof CSS !== 'undefined' && CSS.supports && CSS.supports('transition-timing-function', 'linear(0, 1)');
const Motion = {
  preset: 'nothing', speed: 1, overrides: {}, lock144: true, _subs: [],
  get t() { return {...MOTION_PRESETS[this.preset], ...this.overrides}; },
  get off() { return this.preset === 'off' || this.speed <= 0; },
  /** Scale any base duration by global speed (0.5x–2x): 2x speed = half duration. Off → 0. */
  d(ms = this.t.dur) { return this.off ? 0 : Math.round(ms / this.speed); },
  stagger(i) { return this.off ? 0 : Math.round(i * this.t.stagger / this.speed); },
  wave() { return this.off ? 0 : this.t.wave; },
  /** Spring easing + duration for the current stiffness/damping (falls back to the preset bezier). */
  spring() {
    const s = springEasing(this.t.stiffness, this.t.damping);
    return {easing: supportsLinear ? s.easing : this.t.ease, duration: this.d(s.duration)};
  },
  setPreset(p) { if (MOTION_PRESETS[p]) { this.preset = p; this.overrides = {}; this._emit(); } },
  setSpeed(s) { this.speed = Math.min(2, Math.max(0.5, +s)); this._emit(); },
  set(k, v) { this.overrides[k] = v; this._emit(); },   // e.g. Motion.set('stiffness', 300)
  onChange(fn) { this._subs.push(fn); },
  _emit() { this._subs.forEach(f => f(this)); if (typeof document !== 'undefined') this.apply(this._root); },
  /** Write CSS vars on root (default <html>) so pure-CSS transitions follow the preset. */
  apply(root) {
    if (typeof document === 'undefined') return;
    this._root = root = root || document.documentElement;
    const sp = this.spring(), st = root.style;
    st.setProperty('--dur-fast', this.d(this.t.dur * .5) + 'ms');
    st.setProperty('--dur', this.d() + 'ms');
    st.setProperty('--dur-slow', this.d(this.t.dur * 1.75) + 'ms');
    st.setProperty('--stagger', this.stagger(1) + 'ms');
    st.setProperty('--wave', this.wave());
    st.setProperty('--ease', this.t.ease);
    st.setProperty('--ease-spring', sp.easing);
  },
  /** WAAPI wrapper. opts.spring=true uses spring easing/duration. Off → jumps to final frame. */
  animate(el, frames, opts = {}) {
    const sp = opts.spring ? this.spring() : null;
    const duration = sp ? sp.duration : this.d(opts.duration ?? this.t.dur);
    const delay = this.off ? 0 : Math.round((opts.delay || 0) / this.speed);
    return el.animate(frames, {fill: 'both', ...opts, duration, delay, easing: sp ? sp.easing : (opts.easing || this.t.ease)});
  },
  haptic(ms = 8) { if (this.t.haptics && typeof navigator !== 'undefined' && navigator.vibrate) navigator.vibrate(ms); },
};
```

Usage: `Motion.apply(screenEl)`; rows: `Motion.animate(row,[{opacity:0,transform:'translateY(12px)'},{opacity:1,transform:'none'}],{spring:true,delay:i*Motion.t.stagger})`;
wave bulge offset per row: `maxShift * Motion.wave() * Math.exp(-(dy*dy)/(2*sigma*sigma))`.

## d) Animated theme switch (circular reveal)

```js
const Theme = {
  mode: 'dark',               // 'light' | 'dark' | 'auto'
  schedule: {dark: 19, light: 7}, autoSource: 'system', // 'system' | 'schedule'
  resolve(mode = this.mode, now = new Date()) {
    if (mode !== 'auto') return mode;
    if (this.autoSource === 'schedule') {
      const h = now.getHours();
      return (h >= this.schedule.dark || h < this.schedule.light) ? 'dark' : 'light';
    }
    return (typeof matchMedia !== 'undefined' && matchMedia('(prefers-color-scheme: light)').matches) ? 'light' : 'dark';
  },
  /** setTheme(screenEl, 'light', {x, y}) — x/y in viewport px (e.g. from the click event). */
  set(root, mode, origin) {
    this.mode = mode;
    const next = this.resolve(mode);
    if (root.dataset.theme === next) return Promise.resolve();
    const r = root.getBoundingClientRect();
    const x = origin ? origin.x : r.left + r.width / 2, y = origin ? origin.y : r.top + r.height / 2;
    const R = Math.hypot(Math.max(x - r.left, r.right - x), Math.max(y - r.top, r.bottom - y));
    const dur = Motion.d(Motion.t.dur * 2);
    const apply = () => { root.dataset.theme = next; };
    if (!dur) { apply(); return Promise.resolve(); }
    const clipFrames = [{clipPath: `circle(0px at ${x - r.left}px ${y - r.top}px)`},
                        {clipPath: `circle(${R}px at ${x - r.left}px ${y - r.top}px)`}];
    // Fallback-only path (no View Transitions): a dotted disc of the NEW bg expands, then theme flips.
    const overlay = document.createElement('div');
    overlay.style.cssText = 'position:absolute;inset:0;z-index:9999;pointer-events:none;border-radius:inherit';
    overlay.dataset.theme = next;
    overlay.className = 'dot-grid';
    overlay.style.backgroundColor = 'var(--bg)';
    if (getComputedStyle(root).position === 'static') root.style.position = 'relative';
    root.appendChild(overlay);
    return overlay.animate(clipFrames, {duration: dur, easing: Motion.t.ease, fill: 'both'}).finished
      .then(() => { apply(); return overlay.animate([{opacity: 1}, {opacity: 0}], {duration: Motion.d(160)}).finished; })
      .finally(() => overlay.remove());
  },
};
// Auto mode: react to system changes and re-check the schedule every minute.
if (typeof matchMedia !== 'undefined') {
  matchMedia('(prefers-color-scheme: dark)').addEventListener('change', () => {
    const s = document.querySelector('.screen'); if (Theme.mode === 'auto' && s) Theme.set(s, 'auto');
  });
  setInterval(() => { const s = document.querySelector('.screen'); if (Theme.mode === 'auto' && s) Theme.set(s, 'auto'); }, 60000);
}
```

Notes: the reveal is scoped to the phone screen (works without View Transitions, so no page-wide flash);
call `Theme.set(screen, 'auto')` once on load. Haptic on switch: `Motion.haptic(12)`.
