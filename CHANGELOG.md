# Registro de Actualizaciones y Cambios — Nothing × Niagara Launcher

**Proyecto:** `NothingNiagaraLauncher` (`com.laura.launcher`)  
**Dispositivo objetivo:** Motorola Edge 50 Ultra (6.7" pOLED, 1220×2712, 144 Hz, Android 14+)  
**Stack:** Kotlin + Jetpack Compose + Material 3 + Hilt + Coroutines/Flow + KSP (`compileSdk = 36`, `minSdk = 34`, `targetSdk = 36`, JDK 17)

---

## Arquitectura Modular
- `:app` — `MainActivity`, `LauncherViewModel`, navegación y conexión de servicios.
- `:core:designsystem` — Paletas Claro/Oscuro/Auto, 13 pieles visuales Nothing OS, 5 packs tipográficos (`Ndot57`, `NType82`, `NType82Mono`, `LetteraMono`, `Ubuntu`, `San Francisco`, `OnePlus Sans`, `Space Grotesk`, `Doto`), motor de movimiento (`MotionConfig`, `MotionPreset`, `WaveAnimationStyle`) y componentes (`DotMatrixText`, `DotGridBackground`, `DotMatrixSparkle`, `GlyphEdgeOverlay`).
- `:core:data` — Repositorio de apps instaladas con `sourceBounds`, `PreferencesRepository`, `SecureApiKeyStore` (clave cifrada), `WeatherRepository` (Open-Meteo sin API key) y `DeviceBatteryMonitor` (batería local + periféricos Bluetooth como reloj y audífonos).
- `:feature:home` — Pantalla principal estilo Niagara × Nothing OS, barra A–Z de 144 Hz, notificaciones integradas en favoritos, carpetas pop-up, widgets CMF redimensionables y widget dinámico `NothingKineticAccordionWidget`.
- `:feature:drawer` — Componentes del cajón/búsqueda.
- `:feature:notifications` — `NiagaraNotificationListener` con respuesta rápida inline (`RemoteInput`), descarte y agrupación por app.
- `:feature:gemini` — Integración directa con Gemini (chat/voz con clave gratuita de AI Studio o lanzamiento automático de la app oficial de Gemini si no hay clave configurada).
- `:feature:settings` — Menú de ajustes por pestañas con tarjeta de vista previa en vivo.

---

## Historial Cronológico de Mejoras Implementadas

### 1. Base Visual Nothing OS × Ergonomía Niagara
- Diseño 100% en español adaptado al Motorola Edge 50 Ultra con soporte **Modo Oscuro (OLED puro)**, **Modo Claro (Cerámica Mate `#EFEFEF`)** y **Automático (Sistema / Horario)**.
- **13 pieles visuales Nothing OS** (`NothingSkin`) y **5 packs de tipografía** con fuentes reales empaquetadas en `core/designsystem/src/main/res/font/`.
- **Bordes Glyph Visuales (`GlyphEdgeOverlay`)** en los laterales de la pantalla pOLED para notificaciones y reproducción multimedia.

### 2. Pantalla Principal (Niagara Pure) & Notificaciones
- **Solo favoritos en el Inicio**: las notificaciones aparecen agrupadas directamente bajo sus apps favoritas (más apps temporales opcionales si reciben notificaciones), con acordeón al expandir, descarte por deslizamiento y respuesta rápida inline (`RemoteInput`).
- **Carpetas Pop-Up y alias de apps**: creación de carpetas en el Inicio, conteo de apps y renombrado personalizado.
- **Reproductor multimedia dinámico**: aparece **únicamente cuando hay contenido en reproducción activa** (`isPlaying == true`) y desaparece sin dejar espacio muerto (`0dp`) cuando no hay música.

### 3. Integración Directa con Gemini
- Cápsula inferior **"Preguntar a Gemini"** que se expande al tocar en dos acciones directas: **`ESCRIBIR`** y **`DICTAR`** (micrófono).
- **Gestos laterales en la cápsula inferior**:
  - Deslizar a la **izquierda**: abre la Búsqueda Universal / Calculadora instantánea.
  - Deslizar a la **derecha**: despliega accesos rápidos (`BUSCAR`, `CLIMA/BT`, `AJUSTES`).
- Si no hay API key configurada, abre automáticamente la app oficial de Gemini de forma gratuita.

### 4. Reloj Interactivo con 4 Caras Nothing OS 3.0
- Mantener pulsado el reloj del Inicio alterna entre 4 estilos con háptica:
  1. **Dot-Matrix Clásico** (`6.2dp`)
  2. **Doble Línea Apilada** (Nothing OS 3.0)
  3. **Editorial Gigante con segundos en rojo** (`#D71921`)
  4. **Mono Compacto**

### 5. Widgets CMF Redimensionables + Propuesta 3 (`NothingKineticAccordionWidget`)
- **Widgets CMF A y B (`CmfWidgets.kt`)**:
  - Propuesta A (`CmfTelemetryDockWidget`): dock de telemetría con barrido naranja CMF (`#FF4D00`), clima y barras LED de teléfono/Watch/Buds.
  - Propuesta B (`CmfKineticSplitWidget`): tarjetas divididas cinéticas de clima y flota Bluetooth.
  - Contenedor **`PixelResizableWidgetContainer`**: mantén pulsado cualquier widget para entrar en modo edición estilo Pixel (cambiar alto `120–280dp`, ancho `65%–100%`, reordenar o ocultar).
- **Propuesta 3 (`NothingKineticAccordionWidget.kt`)**:
  - Dos cápsulas con **matrices LED animadas de 9×7 puntos** (Clima y Energía/Bluetooth).
  - **Acordeón cinético automático**: crece a ~75% con barras LED segmentadas de 12 puntos ante contingencias (lluvia ≥ 50%, batería ≤ 20% o Bluetooth conectado) o al tocarla, y se encoge automáticamente mientras arrastras la barra A–Z.

### 6. Motor A–Z de 144 Hz (7 Estilos de Animación)
- **7 estilos en `WaveAnimationStyle`**:
  - `NIAGARA_SILK` (Niagara Silk)
  - `NOTHING_DOT_MATRIX` (Nothing Dot-Matrix)
  - `WINDOWS_METRO` (Windows Metro Pivot 3D)
  - `MINIMAL_HORIZON` (Minimal Horizon)
  - `GLYPH_SNAP` (Glyph Snap)
  - `KINETIC_LENS_3D` (Kinetic Lens 3D)
  - `PULSE_RIBBON` (Pulse Ribbon)
- **Barra A–Z completa y ergonómica**: las 26 letras distribuidas con `weight(1f)` en el 72% lateral, una sola burbuja flotante roja (`48dp`) a la izquierda del pulgar para evitar superposiciones y margen dinámico (`108dp`) al arrastrar.
- **Tamaños estilo Niagara original**: iconos circulares de `46dp`, nombres de app a `25sp` y encabezados a `15sp`.
- **Pipeline sin trabas a 144 Hz**:
  - Pre-decodificación de todos los íconos de apps en segundo plano (`Dispatchers.Default` → `iconCache`) para eliminar bloqueos del hilo principal.
  - Lectura de `azDragYState` y `waveActiveState` únicamente dentro de `graphicsLayer { ... }` y `.offset { ... }` (cero recomposiciones durante el arrastre).
  - Gesto crudo sin *touch slop* (`awaitEachGesture` + `awaitFirstDown`) y scroll continuo sub-píxel (`scrollToItem(scrollIdx, scrollOffsetPx)`).

### 7. Menú de Ajustes Optimizado con Vista Previa en Vivo
- Rediseño de `SettingsScreen.kt` con **tarjeta fija "VISTA PREVIA EN VIVO"** que muestra en tiempo real el reloj dot-matrix, la piel/tema, la tipografía y una mini lista A–Z animada con los **11 estilos** y deslizadores de rapidez (`0.5x–2.0x`) e intensidad (`0.0x–1.6x`).
- Organizado en **4 pestañas**: `APARIENCIA`, `MOTION`, `INICIO`, `IA & DATOS` (incluye respaldo/restauración JSON por portapapeles).

### 8. Estética Avanzada, Reproductor Vinyl 3D, Triple Pill Dock y 144 Hz Puros
- **Iconos Unificados "Nothing Matrix" + Retícula Suiza**: marcos circulares mate (`1dp` borde) en Favoritos y lista A–Z, capitulares de sección (`26sp`) con regla punteada y etiqueta `AURA // 144HZ`.
- **Reproductor *Vinyl Bluetooth Capsule* (`MediaMonitor.kt` + `HomeScreen.kt`)**:
  - Cápsula invertida minimalista con disco giratorio, **anillo circular rojo de progreso en vivo** y chip Bluetooth (`EAR (A) 92%`).
  - Al maximizar, deslizar sobre el disco lo gira 180° en 3D (`rotationY`) para revelar la **carátula real** junto a un ecualizador LED `5×15` y barra segmentada.
- **Reloj *Particle Dissolve Morph* (`DotMatrixText.kt`)**: dispersión y convergencia *spring* con destello rojo al cambiar de minuto + dos puntos `:` LED pulsantes.
- **Triple Pill Dock Inferior**: acceso directo a la app oficial de IA elegida (**DeepSeek / Gemini / ChatGPT / Perplexity**), **Linterna Nothing** con selector dinámico de intensidades reales (`OFF`, `25%`, `50%`, `75%`, `MÁX`) y **Calculadora Nothing**.
- **Widgets Estilo Nova + Info Profunda**: arrastre vertical directo para reordenar widgets, Clima Opción 3 (recomendación contextual + `LLUVIA`, `VIENTO`, `HUMEDAD`) y Batería Opción 1 (autonomía estimada, temperatura real `°C` y periféricos BT).
- **Depth Blur + Scroll 144 Hz Cero-Asignaciones**: desenfoque por hardware (`12dp`) al abrir A–Z, `preferredRefreshRate` bloqueado en `MainActivity.kt`, `contentPadding` constante y cero asignaciones de `Rect` en `onGloballyPositioned`.
- **4 Nuevos Estilos A–Z Nothing OS (`MotionSpec.kt`)**: `Typewriter Snap`, `Glyph Inversion`, `Oscilloscope Wave` y `Hardware Brackets`.

---

## Prototipos HTML de Referencia (`design/mockups/`)
- `m1_niagara_pure.html`
- `weather_options.html`
- `nothing_motion_lab.html`
- `proposals_3_4_5.html`
- `nothing_widgets_5.html`
- `cmf_widgets_variants.html`
- `az_6_styles_lab.html`
- `az_and_dynamic_widgets_5.html`
- `proposal3_nothing_dots_v2.html`
- `media_center_nothing_3.html`
- `media_player_5_proposals.html`
- `media_4_5_fusion.html`
- `bold_proposals_3_4_5.html`
- `aesthetic_proposals_5_v3.html`
- `clock_4_dynamic_proposals.html`
- `kinetic_widgets_5_proposals.html`
- `weather_adaptive_3_options.html`
- `bottom_ai_dock_3_ideas.html`
- `widgets_expand_3_options.html`
- `aesthetic_5_next_gen.html`
- `aesthetic_5_more.html`
- `az_5_nothing_styles.html`
