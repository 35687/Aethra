# Aethra

Suite de personalización para Android, de código abierto: fondos animados con reloj, perfiles y una isla dinámica
alrededor de la cámara. Con especial atención a Samsung One UI. Está en desarrollo (versión alfa).

## Descargas

| Variante | Android | APK | Checksum |
|---|---|---|---|
| Galaxy S26 y Android 16 o superior | 16+ | [Aethra-S26.apk](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Aethra-S26.apk) | [SHA-256](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Aethra-S26.apk.sha256) |
| Android 12 o superior | 12+ | [Aethra-Android12.apk](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Aethra-Android12.apk) | [SHA-256](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Aethra-Android12.apk.sha256) |

Sobre estos APK:

- Son compilaciones de **prueba (debug)**, solo para procesadores ARM de 64 bits. No son una versión final.
- Usan el paquete `com.personal.atmoisland.debug`, así que se instalan aparte de Atmo Launcher.
- Están firmados con una clave de prueba. Un APK compilado en otro equipo no se instala encima: hay que desinstalar
  antes, y se pierden los fondos y ajustes guardados.
- La variante para S26 se probó a mano en un Galaxy S26 Ultra en versiones alfa anteriores. La variante para
  Android 12 compila y pasa los tests, pero no se probó en un dispositivo.

## Qué incluye

- **Fondos:** biblioteca de perfiles con vista previa, efectos animados, ajuste fino, playlists y reloj integrado en el
  fondo, con cristal y profundidad.
- **Capas:** separa sujeto y fondo y los mueve al inclinar el teléfono, sobre cualquier efecto salvo Zoom. Se activa en
  Ajuste fino, pestaña Efecto. Es experimental y el resultado visual todavía necesita ajustes.
- **Island:** actividades en vivo alrededor de la cámara, módulos y bandeja de notificaciones cifrada.
- **Apariencia:** diseño propio (Aethra Design System), temas Sistema, Oscuro, AMOLED y Claro, y acento según el fondo.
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
