# QA Design Review — Nothing × Niagara Launcher Mockups

Reviewed files:
- `m1_niagara_pure.html` (1468 lines)
- `m2_glyph_layers.html` (1445 lines)
- `m3_dot_intelligence.html` (1624 lines)

---

## 1. Scorecard (Requirement × Mockup)

| Requirement | m1_niagara_pure | m2_glyph_layers | m3_dot_intelligence | Notes |
|---|:---:|:---:|:---:|---|
| **9:20 Frame (390×867) + Demo Panel** | OK | OK | OK | All three render a 390×867 screen with realistic bezel, punch-hole, and side control panel. |
| **CSP Compliance (only Tailwind script)** | OK | OK | OK | Verified: only `https://www.gstatic.com/antigravity/web/dev/tailwindcss.min.js` is external. |
| **JS Syntax (`node --check`)** | OK | OK | OK | Zero syntax errors before and after fixes. |
| **Dot-Matrix 5×7 Font (JS/SVG)** | OK | OK | OK | All three use custom 5×7 hex bitmap font rendered as SVG `<circle>`/`<rect>`. Fixed missing `+` glyph in `m3`. |
| **Nothing Aesthetic Fidelity** | OK | OK | OK | Monochrome palette (`#000`/`#F2F2F2`), `#D71921` used sparingly, dot-grid textures, no icon grid. `m1` has the purest negative space; `m2` adds subtle Glyph strips & dot rings. |
| **Light / Dark / Auto + Animated Reveal** | OK | OK | OK | All three implement circular `clipPath` dot-grid reveal + `system`/`schedule` (19h–07h) auto modes. |
| **Niagara Vertical List + Temp Apps** | OK | OK | OK | Text-only favorites, red dot + rotating inline preview, temporary non-favorite apps on notification. |
| **Swipe-Right Expand + Swipe-Left Dismiss** | OK | OK | OK | All three support swipe-right accordion expand, swipe-left card dismiss, and Reply / Mark read actions. |
| **Inline Media Player (Dotted Waveform)** | OK | OK | OK | All three include inline media row with dotted waveform & play/pause. |
| **A–Z Edge Scroller + Wave Bulge + Bubble** | OK | OK | OK | All three use Pointer Events (mouse + touch) with Gaussian wave bulge and dot-matrix letter bubble. `m2`/`m3` apply wave to the app list; `m1` applies wave to the A–Z rail itself. |
| **Gemini Entry + Chat + Long-Press** | OK | OK | OK | `m1`: bottom pill (tap/swipe up/long-press). `m2`: bottom pill + widget card. `m3`: clock hold/swipe-up orb morph + summary line + official app button. |
| **Gemini Streaming + Voice + Chips** | OK | OK | OK | All three stream replies (instant when `Off`), include voice input simulation and suggestion chips. |
| **Motion Presets + Sliders Live-Change** | OK | OK | OK | All 5 presets (`Calm`, `Nothing`, `Snappy`, `Minimal`, `Off`), spring stiffness/damping, speed 0.5x–2x, wave, stagger, open style, haptics, 144 Hz lock. |
| **Target < 1600 Lines** | OK | OK | partial | `m1` (1468) and `m2` (1445) are under 1600; `m3` is 1624 lines. |

---

## 2. Fixes Made Directly in Files

### `m1_niagara_pure.html`
1. **Demo panel theme button state**: Added `[data-demo-theme]` active border/text highlighting inside `syncSettingsUI()` so the external Light/Dark/Auto buttons reflect the current theme.
2. **A–Z bubble overlap**: Changed `.az-bubble` from `left: 28px` to `right: 52px` so the floating dot-matrix letter bubble no longer covers the left-aligned app names in `#azAppList` after releasing the scroller.

### `m2_glyph_layers.html`
1. **Motion `Off` waveform**: Updated `initWaveforms()` so waveform bars stop animating when `Motion.off` is true.
2. **Settings checkbox sync**: Updated `syncControlsUI()` to sync `#chkHaptics` and `#chk144` when switching motion presets (e.g. `Minimal` or `Off` sets `haptics: false`).

### `m3_dot_intelligence.html`
1. **Missing `+` dot-matrix glyph**: Added `'+' : '0004041F040400'` to `DOT_FONT` so `MOTION + THEME` renders the `+` character instead of a blank space.
2. **Motion `Off` CSS animations**: Added `root.dataset.motion = this.off ? 'off' : 'on'` in `Motion.apply()` and CSS `[data-motion="off"] .orb-pulsing, [data-motion="off"] .wave-bar { animation: none !important; }`.
3. **Stale close animation guard**: Added an early return in `closeGeminiChat()` when `#geminiSheetWrap` is already hidden.
4. **Settings checkbox sync**: Updated `updateSettingsUI()` to sync `#chkHaptics` and `#chk144` with `Motion.t.haptics` and `Motion.lock144`.

---

## 3. Recommendation: Best Fit for the Brief

**`m1_niagara_pure.html`** best fits the brief overall:
- It stays truest to **Niagara Launcher's single-screen minimalism** (generous negative space, zero extra cards or second pages) fused cleanly with **Nothing OS** dot-matrix typography and `#D71921` restraint.
- Every requirement is `OK`, including `< 1600` lines, live 144 Hz status bar readout, rotating inline notifications, A–Z wave scroller, and a clean bottom "Ask Gemini" pill with tap, swipe-up, and long-press support.
- `m2_glyph_layers.html` is a strong runner-up if you want a second horizontal widget layer and Glyph edge strips, while `m3_dot_intelligence.html` has the most inventive Gemini clock-to-orb morph but slightly exceeds the 1600-line target.
