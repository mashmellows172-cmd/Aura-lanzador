# Aura Lanzador (`NothingNiagaraLauncher`)

Launcher Android personal minimalista 100% en español, diseñado para el **Motorola Edge 50 Ultra** (6.7" pOLED, 1220×2712, **144 Hz**, Android 14+) fusionando la ergonomía a una mano de **Niagara Launcher** con la estética industrial **Nothing OS / CMF**.

---

## Características Principales
- **Reloj Interactivo (4 Caras Nothing OS 3.0):** Mantén pulsado el reloj del Inicio para alternar entre Dot-Matrix Clásico (con animación *Particle Dissolve Morph* y dos puntos LED pulsantes), Doble Línea Apilada, Editorial con segundos en rojo y Mono Compacto.
- **Widgets Dinámicos en el Inicio (Estilo Nova + Pixel):**
  - **Propuesta 3 (`NothingKineticAccordionWidget`):** Dos cápsulas con matrices LED animadas de 9×7 puntos (Clima con alertas contextuales + Energía/Bluetooth con autonomía estimada, temperatura real de batería y niveles BT). Se expande ante contingencias o al tocar, y se encoge al usar A–Z.
  - **Widgets CMF A y B:** Dock de Telemetría CMF y Tarjetas Cinéticas CMF.
  - **Edición directa estilo Nova:** Mantén pulsado cualquier widget para arrastrarlo arriba/abajo, cambiar su tamaño (`96–280dp` alto, `60%–100%` ancho) u ocultarlo.
- **Reproductor Multimedia *Vinyl Bluetooth Capsule*:**
  - Solo aparece cuando hay reproducción activa (`0dp` de espacio muerto en reposo).
  - En modo minimizado muestra disco giratorio con **anillo circular de progreso** y chip de salida Bluetooth (`EAR (A) 92%`).
  - Al maximizar, **desliza el disco horizontalmente** para girarlo 180° en 3D y revelar la carátula real + ecualizador LED de `5×15` puntos y controles táctiles.
- **Motor A–Z de 144 Hz (11 Estilos Nothing OS):**
  - Barra lateral completa A–Z con burbuja flotante minimalista, desenfoque progresivo de fondo (*Depth Blur* por hardware), iconos unificados *Nothing Matrix*, retícula editorial suiza y pre-decodificación de íconos en `Dispatchers.Default` sin asignaciones por cuadro.
  - Incluye: `Typewriter Snap`, `Glyph Inversion`, `Oscilloscope Wave`, `Hardware Brackets`, `Niagara Silk`, `Nothing Dot-Matrix`, `Windows Metro`, `Minimal Horizon`, `Glyph Snap`, `Kinetic Lens 3D` y `Pulse Ribbon`.
- **Triple Pill Dock Inferior:**
  - Acceso directo a tu **app oficial de IA elegida** (**DeepSeek, Gemini, ChatGPT o Perplexity**, configurable con `⇄` o pulsación larga).
  - **Linterna Nothing** con selector dinámico de intensidades reales (`OFF`, `25%`, `50%`, `75%`, `MÁX`) vía Android 14+ `turnOnTorchWithStrengthLevel`.
  - **Calculadora Nothing** con acceso directo.
- **Ajustes con Vista Previa en Vivo:** 4 pestañas (`APARIENCIA`, `MOTION`, `INICIO`, `IA & DATOS`), 13 pieles Nothing, 5 tipografías reales empaquetadas, controles de rapidez/intensidad y respaldo JSON.

---

## Documentación Técnica
- Registro detallado de cambios: [`CHANGELOG.md`](CHANGELOG.md)
- Guía para agentes (**OpenCode**, **Codex** y **Antigravity**): [`AGENTS.md`](AGENTS.md)
- Prototipos interactivos HTML: [`design/mockups/`](design/mockups/)

---

## Compilación y Despliegue Rápido
```powershell
.\gradlew.bat :core:designsystem:testDebugUnitTest :core:data:testDebugUnitTest :feature:home:testDebugUnitTest assembleDebug --no-daemon
```
