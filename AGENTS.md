# Guía de Continuación para Agentes y Desarrolladores (OpenCode, Codex y Antigravity)

Este archivo contiene el contexto técnico completo, la estructura de trabajo del modelo, los requisitos para retomar el proyecto desde **cualquier otro ordenador** y los comandos exactos de compilación, pruebas y despliegue para **`NothingNiagaraLauncher` (Aura Lanzador)**.

---

## 1. Resumen del Proyecto
- **App:** Aura Lanzador (`NothingNiagaraLauncher`) — Launcher Android personal minimalista (estética **Nothing OS / CMF** + ergonomía **Niagara Launcher**).
- **Repositorio:** `https://github.com/mashmellows172-cmd/Aura-lanzador` (rama `main`).
- **Idioma de la UI:** 100% Español.
- **Dispositivo objetivo:** Motorola Edge 50 Ultra (6.7" pOLED, 1220×2712, **144 Hz**, Android 14+).
- **Package ID:** `com.laura.launcher`
- **Stack:** Kotlin `2.1.0`, AGP `8.7.3`, Gradle `8.13`, Jetpack Compose BOM `2025.02.00`, Material 3, Hilt `2.54`, KSP `2.1.0-1.0.29`, Coroutines `1.9.0`, DataStore `1.1.2` (`compileSdk = 36`, `minSdk = 34`, `targetSdk = 36`, **JDK 17**).

### Estado Actual de Funcionalidades
1. **Reloj Interactivo (4 Caras Nothing OS 3.0):** pulsación larga alterna entre Dot-Matrix Clásico (*Particle Dissolve Morph* + dos puntos LED pulsantes), Doble Línea Apilada, Editorial con segundos en rojo (`#D71921`) y Mono Compacto.
2. **Widgets Dinámicos + Edición estilo Nova:**
   - `NothingKineticAccordionWidget` (Propuesta 3): matrices LED 9×7 animadas para **Clima** (Opción 3: humedad, sensación térmica y consejos contextuales) y **Energía/Bluetooth** (Opción 1: autonomía estimada, temperatura real de batería y niveles BT).
   - Widgets CMF A y B (`CmfWidgets.kt`).
   - Pulsación larga sobre cualquier widget para arrastrar arriba/abajo, redimensionar (`96–280dp` alto, `60%–100%` ancho) u ocultar.
3. **Reproductor Multimedia *Vinyl Bluetooth Capsule*:** solo se inserta cuando `activeMedia?.isPlaying == true` (`0dp` de espacio muerto en reposo). Minimizado muestra disco giratorio con anillo circular de progreso y chip BT (`EAR (A) 92%`); maximizado permite **deslizar el disco horizontalmente** para girarlo 180° en 3D y mostrar carátula + ecualizador LED `5×15`.
4. **Motor A–Z de 144 Hz (11 Estilos Nothing OS):** `Typewriter Snap`, `Glyph Inversion`, `Oscilloscope Wave`, `Hardware Brackets`, `Niagara Silk`, `Nothing Dot-Matrix`, `Windows Metro`, `Minimal Horizon`, `Glyph Snap`, `Kinetic Lens 3D` y `Pulse Ribbon`, con desenfoque progresivo de fondo (*Depth Blur*), iconos *Nothing Matrix*, retícula editorial suiza y sliders de rapidez/intensidad con vista previa en vivo.
5. **Triple Pill Dock Inferior:** acceso directo configurable a app oficial de IA (**DeepSeek, Gemini, ChatGPT o Perplexity**), **Linterna Nothing** con selector de intensidades reales (`OFF`, `25%`, `50%`, `75%`, `MÁX`) y **Calculadora Nothing**.
6. **Ajustes en 4 Pestañas:** `APARIENCIA`, `MOTION`, `INICIO`, `IA & DATOS` con 13 pieles, 5 packs de fuentes empaquetadas y respaldo JSON.

---

## 2. Arquitectura y Estructura de Trabajo del Modelo

### Mapa de Módulos y Archivos Clave
- `app/src/main/kotlin/com/laura/launcher/`
  - `LauncherApplication.kt`, `MainActivity.kt` (`preferredRefreshRate` bloqueado a 144 Hz), `LauncherViewModel.kt` (estado centralizado `StateFlow`).
- `core/designsystem/src/main/kotlin/com/laura/launcher/core/designsystem/`
  - `theme/NothingColors.kt`, `NothingTheme.kt` (13 pieles, 5 fuentes en `res/font/`).
  - `motion/MotionSpec.kt` (`MotionConfig`, `MotionPreset`, `WaveAnimationStyle`).
  - `components/` (`DotMatrixText.kt`, `DotGridBackground.kt`, `DotMatrixSparkle.kt`, `GlyphEdgeOverlay.kt`).
- `core/data/src/main/kotlin/com/laura/launcher/core/data/`
  - `apps/AppsRepository.kt`, `prefs/PreferencesRepository.kt`, `prefs/SecureApiKeyStore.kt`, `weather/WeatherRepository.kt`, `battery/DeviceBatteryMonitor.kt`, `model/AppEntry.kt`.
- `feature/home/src/main/kotlin/com/laura/launcher/feature/home/`
  - `HomeScreen.kt` (pantalla principal, barra A–Z 144 Hz, Vinyl Capsule, Triple Pill Dock, edición Nova de widgets).
  - `NothingKineticAccordionWidget.kt`, `CmfWidgets.kt`, `AtmosphericWeatherStrip.kt`, `GlyphWeatherRing.kt`, `TactileHardwareDials.kt`, `WaveCurve.kt`, `MathEvaluator.kt`.
- `feature/drawer/` (`AlphabetDrawerScreen.kt`)
- `feature/notifications/` (`NiagaraNotificationListener.kt`, `MediaMonitor.kt`)
- `feature/gemini/` (`GeminiClient.kt`, `GeminiSheet.kt`)
- `feature/settings/` (`SettingsScreen.kt`)
- `design/mockups/` — 22 prototipos HTML interactivos de referencia visual.
- `.agents/skills/better-ui/SKILL.md` — reglas de diseño táctil (radios concéntricos, bordes `1dp`, alineación óptica).

### Flujo de Trabajo del Modelo (Cómo se construye cada cambio)
1. **Diseño visual en HTML primero:** ante nuevas propuestas o rediseños, se generan prototipos interactivos en `design/mockups/*.html` para validar estética y movimiento antes de implementarlos en Compose.
2. **Flujo de datos unidireccional:** `PreferencesRepository` (DataStore) + monitores (`AppsRepository`, `WeatherRepository`, `DeviceBatteryMonitor`, `MediaMonitor`, `NiagaraNotificationListener`) → `LauncherViewModel` (`StateFlow`) → Composables (`HomeScreen`, `SettingsScreen`).
3. **Reglas Inquebrantables de Ingeniería (144 Hz & UX):**
   - **Cero recomposiciones durante gestos continuos:** nunca leas estados que cambian por frame (`azDragYState`, `waveActiveState`, etc.) en el cuerpo composable de las filas o letras; léelos únicamente dentro de `Modifier.graphicsLayer { ... }` o `Modifier.offset { ... }`.
   - **Cero decodificación de bitmaps en el hilo principal:** usa `iconCache` precargado en `Dispatchers.Default`.
   - **Sin espacio muerto en reposo:** el reproductor multimedia solo se inserta en el `LazyColumn` cuando `activeMedia?.isPlaying == true`.
   - **Cero superposición en A–Z:** burbuja flotante única (`48dp`) y `dynamicEndPad` activo cuando `azDragging == true`.
   - **UI 100% en español** y apego estricto a `.agents/skills/better-ui/SKILL.md`.
4. **Verificación obligatoria antes de cerrar cada tarea:** ejecutar pruebas unitarias + `assembleDebug` y desplegar por ADB cuando haya dispositivo conectado.

---

## 3. Configuración desde Cero en Otro Ordenador

### Requisitos Previos
- **Git**
- **JDK 17** (configurado en `JAVA_HOME`)
- **Android SDK** con `platforms;android-36`, `build-tools;35.0.0` (o superior) y `platform-tools` (`adb`)
- No es necesario instalar Gradle manualmente: el repo incluye el wrapper (`gradlew.bat` / `./gradlew`, Gradle `8.13`).

### Pasos tras Clonar el Repositorio
```powershell
git clone https://github.com/mashmellows172-cmd/Aura-lanzador.git
cd Aura-lanzador
```

1. **Crear `local.properties` en la raíz** (este archivo está en `.gitignore` porque depende de cada PC):
   - En Windows:
     ```properties
     sdk.dir=C\:\\Users\\<TU_USUARIO>\\AppData\\Local\\Android\\Sdk
     ```
   - En macOS / Linux:
     ```properties
     sdk.dir=/Users/<tu_usuario>/Library/Android/sdk
     ```
2. *(Solo si Git en Windows muestra error de `dubious ownership`)*:
   ```powershell
   git config --global --add safe.directory "<RUTA_AL_REPO>"
   ```
3. **Verificar compilación y tests:**
   ```powershell
   .\gradlew.bat :core:designsystem:testDebugUnitTest :core:data:testDebugUnitTest :feature:home:testDebugUnitTest assembleDebug --no-daemon
   ```

---

## 4. Comandos de Compilación, Pruebas y Despliegue ADB (Windows PowerShell)

### Ejecutar pruebas unitarias y compilar APK Debug
```powershell
.\gradlew.bat :core:designsystem:testDebugUnitTest :core:data:testDebugUnitTest :feature:home:testDebugUnitTest assembleDebug --no-daemon
```
*Nota en Antigravity (Windows Sandbox):* ejecutar comandos de Gradle, Git push y ADB con `BypassSandbox: true`.

### Instalar por ADB Inalámbrico y otorgar permisos requeridos
Android 14+ bloquea `NotificationListenerService` en APKs instalados manualmente (*Restricted Settings*). Usa estos comandos en secuencia después de conectar el puerto actual de depuración inalámbrica:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$target = "<IP_DEL_TELEFONO>:<PUERTO>"
& $adb connect $target
& $adb -s $target install -r "app\build\outputs\apk\debug\app-debug.apk"
& $adb -s $target shell pm grant com.laura.launcher android.permission.BLUETOOTH_CONNECT
& $adb -s $target shell appops set com.laura.launcher ACCESS_RESTRICTED_SETTINGS allow
& $adb -s $target shell cmd notification allow_listener com.laura.launcher/com.laura.launcher.feature.notifications.NiagaraNotificationListener
& $adb -s $target shell am start -n com.laura.launcher/.MainActivity
```

---

## 5. Instrucciones Específicas por Agente

### Para OpenCode
- Lee `AGENTS.md` y `CHANGELOG.md` al iniciar sesión.
- Antes de editar UI, revisa `.agents/skills/better-ui/SKILL.md`.
- Verifica siempre con `.\gradlew.bat :feature:home:testDebugUnitTest assembleDebug --no-daemon`.

### Para Codex
- Usa `AGENTS.md` como contexto raíz del repositorio.
- Para cambios en animaciones A–Z, edita `WaveAnimationStyle` en `core/designsystem/.../MotionSpec.kt`, `WaveCurve.kt` y su renderizado en `feature/home/.../HomeScreen.kt`.
- Para nuevos widgets en el Inicio, regístralos en `CmfWidgets.kt` / `NothingKineticAccordionWidget.kt`, `LauncherViewModel.kt`, `PreferencesRepository.kt` y `HomeScreen.kt`.

### Para Antigravity
- Usa `BypassSandbox: true` para Gradle, `git push` y ADB inalámbrico.
- Consulta `design/mockups/*.html` antes de rediseñar componentes visuales para mantener coherencia con las propuestas aprobadas.
- Al finalizar cambios de código, corre pruebas unitarias + `assembleDebug` + despliegue por ADB inalámbrico cuando el dispositivo esté conectado, y actualiza `CHANGELOG.md` / `README.md` si se añaden funciones nuevas.
