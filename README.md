# Atmo Launcher

Atmo Launcher integra el código de **Dynamic Island Android v2.4.1** (MIT) con la marca Atmo y conserva las herramientas de fondos, reloj y perfiles Theme Park de NOSAtmosphereEffect. La isla negra se alinea con el recorte físico de la cámara frontal; Android y One UI mantienen el control del bloqueo, huella, notificaciones y Now Bar.

## Descargas

Esta versión se distribuye en la rama `atmo-island-handoff` con el paquete independiente `com.personal.atmoisland`, así que se instala junto a Atmo Glass S26:

- [Atmo Launcher para Galaxy S26 / Android 16+](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Launcher-S26.apk) · [SHA-256](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Launcher-S26.apk.sha256)
- [Atmo Launcher para Android 12+](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Launcher-Android12.apk) · [SHA-256](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Launcher-Android12.apk.sha256)

La versión 7.5.1 abre directamente **Mis fondos**, conserva su interfaz oscura y minimalista y ofrece el acceso **Isla** a la configuración. Corrige el anclaje de la cápsula durante las animaciones, evita reconstruir paneles sin cambios y actualiza el reloj sin reemplazar sus vistas. La isla ahora se puede ocultar al bloquear el teléfono desde **Isla → Settings → Behaviour → Hide → Hide Dynamic Island on lock screen**.

Android conserva Play Protect y sus protecciones de instalación. Para mostrar actividades, el usuario debe habilitar Acceso a notificaciones y el servicio de Accesibilidad desde los ajustes del sistema. Accesibilidad está limitada a cambios de ventana (`canRetrieveWindowContent=false`); no lee texto, capturas ni jerarquías de otras apps.

La app no solicita `INTERNET`, no usa anuncios ni rastreadores, y la copia de seguridad Android está desactivada. El Inbox cifrado de notificaciones está **apagado de forma predeterminada**; solo guarda datos si se habilita explícitamente. Se puede seguir usando la isla sin activar el Inbox.

La fuente upstream y avisos MIT están en [`third_party/dynamic-island-android-v2.4.1`](third_party/dynamic-island-android-v2.4.1). Los cambios locales y los pasos de compilación están en [docs/BUILD-TERMUX.md](docs/BUILD-TERMUX.md).
