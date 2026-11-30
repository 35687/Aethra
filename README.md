# Atmo Glass S26

Una personalización comunitaria de Atmo Engine para Samsung Galaxy S26 Ultra, basada en NOSAtmosphereEffect y publicada bajo la licencia MIT del proyecto original.

## Próximo rediseño: Atmo Island

La propuesta y los límites técnicos/de privacidad están en la [especificación de Atmo Island](docs/superpowers/specs/2026-11-29-atmo-island-design.md). Para continuar la implementación con Claude, usá el [prompt de trabajo](docs/prompts/PROMPT_CLAUDE_ATMO_ISLAND.md). Estos documentos no afirman que la isla ya esté implementada.

## Descargar

La APK firmada está en la carpeta `assets/` del repo. El enlace directo para la última versión es:

[Descargar Atmo-Glass-S26.apk](https://raw.githubusercontent.com/35687/AtmoGlassS26/refs/heads/main/assets/Atmo-Glass-S26.apk)

El repositorio es público para permitir la descarga desde otros dispositivos y cuentas sin iniciar sesión. Android conserva sus protecciones habituales al instalar APKs.

## Funciones de esta versión

- Reloj de bloqueo con efecto de cristal, refracción del fondo, controles de profundidad y vista previa.
- El reloj se puede activar en playlists; mantiene su posición y actualiza el color automático con cada fondo.
- Perfiles de fondos e integración de acceso rápido para seleccionar/aplicar perfiles.
- Compatibilidad con imágenes elegidas mediante el selector del sistema.
- Conserva el bloqueo nativo de One UI, las notificaciones, la huella y Now Bar.
- Sin root, Xposed, Shizuku ni permisos para leer notificaciones.

La app no puede reemplazar el reloj de SystemUI ni cambiar por sí sola los paquetes de iconos de Theme Park; estas funciones dependen de Samsung/Good Lock y sus rutinas. Consulta `docs/BUILD-TERMUX.md` para detalles y límites.

## Compilar en Termux (Android ARM64)

Consulta [docs/BUILD-TERMUX.md](docs/BUILD-TERMUX.md). El proceso usa las herramientas nativas de Termux y genera una firma de desarrollo local. No compartas `.signing/` ni claves privadas.

## Licencia

MIT. Conserva los avisos y licencias de terceros incluidos en el repositorio.
