# NexScale

**NexScale** (`nx.scale`) es una app Android en Kotlin + Jetpack Compose (Material 3) para gestionar la resolución (`wm size`) y densidad (`wm density`) de pantalla usando **Root** o **Shizuku**.

## Características
- Detección automática y reactiva de privilegios (prioriza Root, luego Shizuku).
- Lectura real de `wm size` y `wm density` (físico vs override).
- Aplicación de resolución, densidad o ambas.
- Protección anti-brick: confirmación con cuenta regresiva de 7s y reversión automática.
- Perfiles guardados (vacíos al inicio, creados por el usuario) con DataStore.
- UI Material 3 compacta, 2 pestañas (Pantalla / Ajustes) con Navigation Compose.
- Temas: Sistema, Claro, Oscuro, AMOLED (negro puro real).
- Modo opcional **LiquidGlass** (translúcido + degradado; blur/efectos pesados solo cuando aplica por API).
- 12 acentos (Dinámico en Android 12+ con fallback seguro a Azul Cobalto en Android 7–11).
- 8 idiomas con cambio instantáneo sin recrear la Activity (ES/EN/PT/FR/DE/IT/JA/KO).
- Estilos de fuente seleccionables.
- Icono adaptativo + monocromático (themed icon) sin PNGs huérfanos.

## Requisitos
- Android 7.0+ (minSdk 24)
- Root **o** Shizuku con permiso concedido

## Compilación
El proyecto incluye workflow de GitHub Actions (`.github/workflows/build.yml`) que compila un APK Release firmado y lo sube como artifact.

Local (si tienes Android SDK/Gradle):
```bash
./gradlew assembleRelease
```

## Nota de seguridad
Cambiar resolución/densidad puede dejar la UI incómoda en algunos dispositivos. NexScale incluye reversión automática a los 7s si no confirmas el cambio.
