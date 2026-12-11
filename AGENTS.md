# Guía de Continuación para Agentes (OpenCode, Codex y Antigravity)

Este archivo contiene el contexto técnico, reglas de arquitectura, comandos exactos de compilación/despliegue y puntos de entrada para que **OpenCode**, **Codex** o **Antigravity** puedan retomar el desarrollo de `NothingNiagaraLauncher` sin pérdida de contexto.

---

## 1. Resumen del Proyecto
- **App:** Launcher Android personal minimalista (estética **Nothing OS / CMF** + ergonomía **Niagara Launcher**).
- **Idioma de la UI:** 100% Español.
- **Dispositivo objetivo:** Motorola Edge 50 Ultra (6.7" pOLED, 1220×2712, 144 Hz, Android 14+).
- **Package ID:** `com.laura.launcher`
- **Módulos:**
  - `app/` (`MainActivity.kt`, `LauncherViewModel.kt`)
  - `core/designsystem/` (temas, 13 pieles, 5 fuentes, `MotionSpec.kt`, componentes Dot-Matrix y Glyph)
  - `core/data/` (`AppsRepository`, `PreferencesRepository`, `WeatherRepository`, `DeviceBatteryMonitor`, `SecureApiKeyStore`)
  - `feature/home/` (`HomeScreen.kt`, `CmfWidgets.kt`, `NothingKineticAccordionWidget.kt`)
  - `feature/drawer/`
  - `feature/notifications/` (`NiagaraNotificationListener.kt`)
  - `feature/gemini/`
  - `feature/settings/` (`SettingsScreen.kt`)

---

## 2. Reglas Inquebrantables de Ingeniería (144 Hz & UX)
1. **Cero recomposiciones durante gestos continuos:** nunca leas estados que cambian por frame (como `azDragYState.floatValue` o `waveActiveState.value`) en el cuerpo composable de las filas o letras. Léelos únicamente dentro de `Modifier.graphicsLayer { ... }` o `Modifier.offset { ... }`.
2. **Nunca decodifiques bitmaps en el hilo principal durante scroll/drag:** usa `iconCache` precargado en `Dispatchers.Default`.
3. **Sin espacio muerto cuando no hay multimedia:** `InlineMediaRow` solo se inserta en el `LazyColumn` cuando `activeMedia?.isPlaying == true`.
4. **Cero superposición en A–Z:** mantén una única burbuja flotante (`48dp`) y `dynamicEndPad = 108.dp` cuando `azDragging == true`.
5. **Preserva la UI 100% en español** y aplica la skill `.agents/skills/better-ui/SKILL.md` (radios concéntricos, bordes de `1dp`, alineación óptica).

---

## 3. Comandos de Compilación, Pruebas y Despliegue ADB (Windows PowerShell)

### Ejecutar pruebas unitarias y compilar APK Debug
```powershell
.\gradlew.bat :core:designsystem:testDebugUnitTest :core:data:testDebugUnitTest :feature:home:testDebugUnitTest assembleDebug --no-daemon
```
*Nota en Antigravity (Windows Sandbox):* ejecutar comandos de Gradle y ADB con `BypassSandbox: true`.

### Instalar por ADB Inalámbrico y otorgar permisos requeridos
Android 14+ bloquea `NotificationListenerService` en APKs instalados manualmente (*Restricted Settings*). Usa estos comandos en secuencia después de conectar el puerto actual de depuración inalámbrica:

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
$target = "192.168.1.47:<PUERTO>"
& $adb connect $target
& $adb -s $target install -r "app\build\outputs\apk\debug\app-debug.apk"
& $adb -s $target shell pm grant com.laura.launcher android.permission.BLUETOOTH_CONNECT
& $adb -s $target shell appops set com.laura.launcher ACCESS_RESTRICTED_SETTINGS allow
& $adb -s $target shell cmd notification allow_listener com.laura.launcher/com.laura.launcher.feature.notifications.NiagaraNotificationListener
& $adb -s $target shell am start -n com.laura.launcher/.MainActivity
```

---

## 4. Instrucciones por Agente

### Para OpenCode
- Lee `AGENTS.md` y `CHANGELOG.md` al iniciar sesión.
- Antes de editar UI, revisa `.agents/skills/better-ui/SKILL.md`.
- Verifica siempre con `.\gradlew.bat :feature:home:testDebugUnitTest assembleDebug --no-daemon`.

### Para Codex
- Usa `AGENTS.md` como contexto raíz del repositorio.
- Para cambios en animaciones A–Z, edita `WaveAnimationStyle` en `core/designsystem/.../MotionSpec.kt` y su renderizado en `feature/home/.../HomeScreen.kt`.
- Para nuevos widgets en el Inicio, regístralos en `HomeWidgetSpec` (`CmfWidgets.kt`), `LauncherViewModel.kt` y `HomeScreen.kt`.

### Para Antigravity
- Usa `BypassSandbox: true` para Gradle y ADB inalámbrico.
- Consulta `design/mockups/*.html` antes de rediseñar componentes visuales para mantener coherencia con las propuestas aprobadas.
- Al finalizar cambios de código, corre pruebas unitarias + `assembleDebug` + despliegue por ADB inalámbrico cuando el dispositivo esté conectado.
