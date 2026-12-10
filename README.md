# Aethra

Suite de personalización para Android, de código abierto: fondos animados con reloj, perfiles y una isla dinámica
alrededor de la cámara. Con especial atención a Samsung One UI. Está en desarrollo (versión alfa).

## Descargas

| Variante | Android | APK | Checksum |
|---|---|---|---|
| Galaxy S26 y Android 16 o superior | 16+ | [Aethra-Launcher-7.5.7-S26.apk](https://github.com/35687/Aethra/releases/download/v7.5.7/Aethra-Launcher-7.5.7-S26.apk) | [SHA-256](https://github.com/35687/Aethra/releases/download/v7.5.7/Aethra-Launcher-7.5.7-S26.apk.sha256) |
| Android 12 o superior | 12+ | [Aethra-Launcher-7.5.7-Android12.apk](https://github.com/35687/Aethra/releases/download/v7.5.7/Aethra-Launcher-7.5.7-Android12.apk) | [SHA-256](https://github.com/35687/Aethra/releases/download/v7.5.7/Aethra-Launcher-7.5.7-Android12.apk.sha256) |

Sobre estos APK:

- Son compilaciones **release firmadas** para ARM64, con el paquete `com.personal.atmoisland` y la firma de publicación
  existente. La versión 7.5.7 instala como actualización sobre la 7.5.6 de Aethra.
- La variante S26 requiere API 36. La variante Android 12 funciona desde API 31.
- El launcher incluye dock transparente, puntos de páginas, cajón de apps con búsqueda y cuadrículas/tamaño de iconos
  ajustables. Compila para ambas variantes, pero todavía no se verificó visualmente en un dispositivo físico.

## Qué incluye

- **Fondos:** biblioteca de perfiles con vista previa, efectos animados, ajuste fino, playlists y reloj integrado en el
  fondo, con cristal y profundidad.
- **Capas:** separa sujeto y fondo y los mueve al inclinar el teléfono, sobre cualquier efecto salvo Zoom. Se activa en
  Ajuste fino, pestaña Efecto. Es experimental y el resultado visual todavía necesita ajustes.
- **Island:** actividades en vivo alrededor de la cámara, módulos y bandeja de notificaciones cifrada.
- **Apariencia:** diseño propio (Aethra Design System), temas Sistema, Oscuro, AMOLED y Claro, y acento según el fondo.
- **Inicio opcional:** páginas, carpetas, cajón de apps, cuadrículas independientes de 4/5 columnas, tamaño de iconos,
  widgets Android redimensionables y reordenamiento de iconos por arrastre. Se activa desde
  **Personalizar → Launcher** y luego se elige Aethra en el selector de pantalla de inicio de Android. No necesita
  Good Lock para organizar apps ni para aplicar los tintes de iconos de Aethra.
- **Idiomas:** español e inglés.

La hoja de ruta, con lo que falta, está en [docs/aethra/ROADMAP.md](docs/aethra/ROADMAP.md).

## Primeros pasos

1. Instala el APK con el instalador de Android.
2. Abre Aethra. Arranca en **Fondos**: pulsa **Configurar fondo**, elige un efecto y una imagen, y aplícalo en la vista
   previa del sistema.
3. Para guardar más diseños, usa **Añadir fondo**. Cambia entre ellos con **Usar fondo**.
4. La isla es opcional. En **Island** puedes conceder el acceso a notificaciones y el servicio de accesibilidad.

### Samsung: reloj, iconos y rutinas

- Aethra dibuja su reloj dentro del fondo. El reloj de Samsung es otra capa; puedes cambiar su estilo con Good Lock
  (ClockFace y LockStar), según tu versión de One UI.
- Cada perfil puede asociarse a un paquete de iconos de Theme Park o a una rutina de **Modos y Rutinas**, desde las
  opciones del fondo. Android no permite que Aethra aplique por sí sola un paquete de Theme Park.

## Privacidad y permisos

La app no pide el permiso de Internet, no tiene anuncios, rastreadores ni telemetría, y no requiere root, Shizuku ni
ADB. Los fondos funcionan sin acceso a notificaciones ni accesibilidad; esos permisos solo los usa la isla. No
reemplaza la pantalla de bloqueo, la huella ni Now Bar.

El tintado de iconos solo afecta a los iconos que dibuja Aethra cuando se usa como pantalla de inicio. No cambia los
iconos de One UI Home. Los widgets se eligen con el selector del sistema y Android puede pedir confirmación del
proveedor. Aethra no puede reproducir funciones privadas de Samsung como Good Lock, Now Brief o algunos gestos de One UI.

## Compilar

Requiere JDK 21 y el Android SDK (`platforms;android-37.0`, build-tools 36.0.0 y 37.0.0).

    ./gradlew assembleV36FdroidDebug
    ./gradlew testV36FdroidDebugUnitTest

Para Termux, ver [docs/BUILD-TERMUX.md](docs/BUILD-TERMUX.md) y la sección correspondiente de [AGENTS.md](AGENTS.md).
Esa vía no se probó con los cambios de Aethra.

## Origen y licencias

Aethra se basa en proyectos de código abierto, con licencia MIT:

- El motor de fondos viene de **NOSAtmosphereEffect** (ver [LICENSE](LICENSE)), a través de Atmo Launcher.
- La isla viene de [Dynamic Island for Android](https://github.com/ajitpal/dynamic-island-android) v2.4.1
  ([atribución](third_party/dynamic-island-android-v2.4.1/SOURCE.md)).

Los componentes de terceros y sus licencias están en [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
