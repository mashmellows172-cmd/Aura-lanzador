# Especificación de Tokens Visuales y Motion — AURA CMF (Jetpack Compose)

Referencia de ingeniería para implementar las 3 variantes CMF en `NothingColors.kt`, `MotionSpec.kt` y `HomeScreen.kt` (objetivo **144 Hz**, Moto Edge 50 Ultra).

---

## 1. Paleta de Color (`NothingColors.kt`)

Valores exactos `Color(0xAARRGGBB)` y alfa especular (`specularAlpha`, aplicado en borde superior `1.dp` con `Brush.verticalGradient`).

| Token | CMF-01 Anodized Tactile | CMF-02 Braun Gallery | CMF-03 Stealth Avionics |
| :--- | :--- | :--- | :--- |
| **Dark · `background`** | `Color(0xFF0A0B0D)` | `Color(0xFF111110)` | `Color(0xFF000000)` |
| **Dark · `surface`** | `Color(0xFF14161A)` | `Color(0xFF1A1A18)` | `Color(0xFF0C0D10)` |
| **Dark · `surfaceElevated`** | `Color(0xFF1E2127)` | `Color(0xFF242421)` | `Color(0xFF15181E)` |
| **Dark · `accent`** | `Color(0xFFFF4D1A)` | `Color(0xFFD71921)` | `Color(0xFFFF2E2E)` |
| **Dark · `border`** | `Color(0x1FFFFFFF)` | `Color(0x1AFFFFFF)` | `Color(0x26FFFFFF)` |
| **Dark · `specularAlpha`** | `0.10f` | `0.06f` | `0.14f` |
| **Light · `background`** | `Color(0xFFEAECEF)` | `Color(0xFFF4F2EC)` | `Color(0xFFE4E7EC)` |
| **Light · `surface`** | `Color(0xFFF7F8FA)` | `Color(0xFFFAF9F5)` | `Color(0xFFF1F3F6)` |
| **Light · `surfaceElevated`** | `Color(0xFFFFFFFF)` | `Color(0xFFFFFFFF)` | `Color(0xFFFFFFFF)` |
| **Light · `accent`** | `Color(0xFFE03E10)` | `Color(0xFFD71921)` | `Color(0xFFC8141C)` |
| **Light · `border`** | `Color(0x1A000000)` | `Color(0x14000000)` | `Color(0x24000000)` |
| **Light · `specularAlpha`** | `0.65f` | `0.40f` | `0.50f` |

> Imágenes/carátulas (`better-ui`): contorno `1.dp` neutro puro `Color(0x1AFFFFFF)` (Dark) / `Color(0x1A000000)` (Light), nunca teñido con el acento.

---

## 2. Lenguaje de Movimiento (`MotionSpec.kt`)

Una sola familia de curvas por variante (máx. 2 curvas: entrada *ease-out*, salida *ease-in*). Duraciones múltiplos de la unidad base (`baseMs`).

| Parámetro Compose | CMF-01 Anodized Tactile | CMF-02 Braun Gallery | CMF-03 Stealth Avionics |
| :--- | :--- | :--- | :--- |
| **Eje Tone Matrix** | Cinético · Preciso (*Tactile*) | Calma · Suave (*Editorial*) | Calma · Preciso (*HUD*) |
| **Entrada (`CubicBezierEasing`)** | `CubicBezierEasing(0.18f, 1.0f, 0.30f, 1.0f)` | `CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)` | `CubicBezierEasing(0.16f, 1.0f, 0.24f, 1.0f)` |
| **Salida (`CubicBezierEasing`)** | `CubicBezierEasing(0.70f, 0.0f, 0.84f, 0.0f)` | `CubicBezierEasing(0.60f, 0.0f, 0.80f, 0.0f)` | `CubicBezierEasing(0.76f, 0.0f, 0.88f, 0.0f)` |
| **Duración Micro / UI / Hero** | `120 / 240 / 360 ms` | `180 / 360 / 540 ms` | `90 / 180 / 270 ms` |
| **`staggerMs` (tope grupo)** | `24 ms` (`≤ 480 ms`) | `40 ms` (`≤ 640 ms`) | `14 ms` (`≤ 320 ms`) |
| **`spring` (`dampingRatio` / `stiffness`)** | `0.78f` / `480f` | `0.94f` / `280f` | `0.98f` / `720f` |
| **Overshoot permitido** | `≤ 2%` (detente táctil) | `0%` (asentado puro) | `0%` (bloqueo instrumental) |
| **Presupuesto de recorrido (Travel)** | `≤ 18.dp`, escala `0.96f → 1f` | `≤ 24.dp`, escala `0.97f → 1f` | `≤ 10.dp`, escala `0.985f → 1f` |
| **Disciplina de pausa (*Hold*)** | `≥ 220 ms` | `≥ 320 ms` | `≥ 160 ms` |

---

## 3. Radios Concéntricos (`better-ui` · `HomeScreen.kt`)

Regla exacta: `outer = inner + padding + border (1.dp)`. A partir de `padding ≥ 24.dp` se aplica corte de superficie independiente.

| Superficie (Contenedor → Hijo) | Borde | CMF-01 (`out / pad / in`) | CMF-02 (`out / pad / in`) | CMF-03 (`out / pad / in`) |
| :--- | :---: | :---: | :---: | :---: |
| **Widget Card → Sub-tile** | `1.dp` | `24 / 11 / 12 dp` | `20 / 11 / 8 dp` | `14 / 7 / 6 dp` |
| **Triple Pill Dock → Botón** | `1.dp` | `28 / 5 / 22 dp` | `24 / 5 / 18 dp` | `16 / 5 / 10 dp` |
| **Vinyl Capsule → Carátula / Chip** | `1.dp` | `26 / 7 / 18 dp` | `22 / 7 / 14 dp` | `14 / 5 / 8 dp` |
| **Sheet / Modal → Botón** *(corte)* | `1.dp` | `32 / 24* / 14 dp` | `24 / 24* / 10 dp` | `16 / 24* / 6 dp` |

*\*Corte `better-ui`: con `padding ≥ 24.dp`, el hijo conserva su propio token de radio.*

---

## 4. Reglas de Integración en `HomeScreen.kt` (144 Hz)

- **Cero recomposiciones por frame:** leer `azDragYState`, `waveActiveState` y progresos de gesto **solo** dentro de `Modifier.graphicsLayer { ... }` o `Modifier.offset { ... }`.
- **Jerarquía de 3 capas (Regla 1/3):** máximo 1 elemento **Héroe** (reloj, widget activo o carátula Vinyl) + **Soporte** (chips/etiquetas con `staggerMs`) + **Textura** (dot-grid ambiental estático o deriva `< 0.05` alpha). Nunca animar todo el encuadre a la vez.
- **Sin espacio muerto:** `VinylCapsule` se inserta en el `LazyColumn` únicamente cuando `activeMedia?.isPlaying == true` (`0.dp` en reposo).
- **Respeto a `MotionPreset.OFF`:** cuando `motionConfig.isOff == true`, sustituir todo `tween`/`spring` por `snap()` y `staggerMs = 0`.
