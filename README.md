# NexRes

**NexRes** (`com.nexun.nexres`) es una app Android en Kotlin + Jetpack Compose (Material 3) para gestionar la resolución (`wm size`) y densidad (`wm density`) de pantalla usando **Root** o **Shizuku**.

## Características
- Detección automática y reactiva de privilegios (prioriza Root, luego Shizuku).
- Lectura real de `wm size` y `wm density` (físico vs override).
- Aplicación de resolución, densidad o ambas.
- Protección anti-brick: confirmación con cuenta regresiva de 15s y reversión automática.
- Perfiles guardados (presets + personalizados) con DataStore.
- UI Material 3 compacta, 2 pestañas (Pantalla / Ajustes).
- Temas: Sistema, Claro, Oscuro, AMOLED (negro puro real).
- Modo opcional **LiquidGlass** (translúcido + degradado; blur suave solo en Android 12+).
- 6 acentos (Dinámico en Android 12+ con fallback seguro, Cobalto, Esmeralda, Púrpura, Ámbar, Carmesí).
- Cambio de idioma instantáneo sin recrear la Activity (ES/EN/PT).
- Icono adaptativo + monocromático (themed icon) sin aspecto de IA.

## Requisitos
- Android 7.0+ (minSdk 24)
- Root **o** Shizuku con permiso concedido

## Compilación
El proyecto incluye workflow de GitHub Actions (`.github/workflows/build.yml`) que compila un APK Release firmado (keystore temporal en CI) y lo sube como artifact.

Local (si tienes Android SDK/Gradle):
```bash
./gradlew assembleRelease
```

## Nota de seguridad
Cambiar resolución/densidad puede dejar la UI incómoda en algunos dispositivos. NexRes incluye reversión automática a los 15s si no confirmas el cambio.
