# Atmo Island

Atmo Island es una app Android comunitaria basada en NOSAtmosphereEffect. Conserva los fondos animados, el reloj de cristal y los perfiles de Atmo Glass S26, con una cápsula de actividades opcional y una identidad visual propia.

## Estado de esta rama

La rama `atmo-island-handoff` contiene el trabajo de Atmo Island. La APK de `main` todavía es la versión anterior Atmo Glass S26; no la instales esperando la isla. La compilación de esta rama usa el mismo ID de paquete `com.personal.atmoglass.s26` para conservar la continuidad de actualización y firma.

## Descargar

La APK firmada actualmente publicada en `main` es la versión anterior:

[Descargar Atmo-Glass-S26.apk](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/main/assets/Atmo-Glass-S26.apk)

Las nuevas APK firmadas están en esta rama para descarga desde otros dispositivos:

- [Atmo Island para Galaxy S26 / Android 16+](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Island-S26.apk) · [SHA-256](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Island-S26.apk.sha256)
- [Atmo Island para Android 12+](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Island-Android12.apk) · [SHA-256](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/atmo-island-handoff/assets/Atmo-Island-Android12.apk.sha256)

La publicación de `main` se conserva hasta revisar esta versión. Android mantiene sus protecciones habituales al instalar APKs.

## Atmo Island

- Cápsula compacta y expandida con controles que las propias notificaciones exponen.
- Ajustes para tamaño, posición, tipografía, color, transparencia, borde de cristal, intensidad de reflejo y movimiento.
- La vista previa no requiere permisos; la isla real empieza apagada y necesita acceso a notificaciones, selección manual de apps y el servicio opcional de Accesibilidad.
- Los textos y acciones de notificaciones están ocultos hasta que el usuario los active. El contenido se mantiene solo en memoria y desaparece al retirar la notificación, apagar la función o bloquear la pantalla.
- Accesibilidad recibe cambios de ventana únicamente, declara `canRetrieveWindowContent=false` y no lee jerarquías, texto, capturas, clics ni gestos de otras apps.
- No solicita Internet, root, Xposed ni Shizuku; no incluye anuncios, rastreadores ni compras.
- Conserva la pantalla de bloqueo nativa, huella, notificaciones y Now Bar. La isla se oculta en la pantalla bloqueada.

Android no permite que una ventana normal se dibuje sobre la barra de estado. Para alinear la cápsula con la cámara, Atmo Island ofrece voluntariamente el servicio de Accesibilidad limitado indicado arriba. Android/OEM puede restringirlo y no hay garantía de que todas las apps expongan sus actividades. No se elude Play Protect ni se cubren superficies seguras. El fondo de cristal usa gradientes, reflejos y transparencias: no captura ni refracta píxeles de otras apps.

Los fondos, reloj Liquid Glass, playlists, perfiles Theme Park y accesos a rutinas Samsung siguen en **Fondos**. El reloj del sistema y las funciones de Good Lock siguen bajo control de Samsung. Consulta la [especificación](docs/superpowers/specs/2026-11-29-atmo-island-design.md) y [compilación en Termux](docs/BUILD-TERMUX.md).

## Compilar en Termux (Android ARM64)

Consulta [docs/BUILD-TERMUX.md](docs/BUILD-TERMUX.md). El proceso usa las herramientas nativas de Termux y genera una firma de desarrollo local. No compartas `.signing/` ni claves privadas.

## Licencia

MIT. Conserva los avisos y licencias de terceros incluidos en el repositorio.
