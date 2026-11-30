# Prompt para Claude: completar Atmo Island

Trabajá sobre la rama `atmo-island-handoff` de `35687/AtmoGlassS26`. Antes de editar, leé `AGENTS.md` si existe, este prompt, `docs/superpowers/specs/2026-11-29-atmo-island-design.md`, el README y la implementación completa. La especificación de diseño es la fuente de requisitos y límites.

## Objetivo

Convertí Atmo Glass S26 en **Atmo Island**: una app Android independiente y configurable, inspirada en Dynamic Island de Apple y HyperIsland de Xiaomi, con identidad visual propia y coherente con One UI. Debe funcionar en Android 12/API 31 o posterior y dar un perfil de configuración especialmente cuidado para Samsung Galaxy S26 Ultra, sin asumir que los datos internos de ese modelo están disponibles en todos los dispositivos.

## Antes de implementar

- Inspeccioná la rama completa y conservá las funciones actuales: fondos animados y playlists, reloj Liquid Glass, perfiles de fondos, asociación de perfiles a paquetes de iconos de Theme Park cuando ya esté implementada, y accesos a rutinas Samsung.
- Prepará un plan breve por etapas en `docs/superpowers/plans/` con componentes, permisos, pruebas y límites técnicos.
- No reviertas ni descartes cambios existentes. No sustituyas la app por un prototipo aislado.
- Implementá por etapas pequeñas. Añadí pruebas antes o junto a cada comportamiento nuevo y ejecutá las verificaciones existentes.

## Experiencia y funciones

- Reorganiza la app como producto **Atmo Island**, con navegación y sistema visual nuevos. La pantalla principal debe explicar el estado, permisos y capacidades activas.
- Implementa una cápsula superior compacta y estados expandidos para actividades detectables por APIs públicas: reproducción multimedia mediante MediaSession y eventos/notificaciones de apps que el usuario seleccione expresamente.
- Permite personalizar tamaño, posición calibrada, forma, tipografía, colores, transparencia, borde/reflejo, animación, gestos y fuentes de actividad. Incluye previsualización interactiva y perfil S26 Ultra con ajuste manual de recorte/cámara.
- Optimiza para bajo consumo: renderiza sólo cuando cambie contenido o estado, detén animaciones en reposo, usa recursos del sistema de forma moderada y permite desactivar cada fuente.
- Mantén la pantalla de bloqueo segura: la isla debe ocultarse sobre el bloqueo seguro y no interferir con huella, notificaciones ni Now Bar.
- Si una app no publica actividad mediante notificación, MediaSession u otra API pública, indícalo en la interfaz y no intentes leer su pantalla.

## Privacidad y seguridad obligatorias

- No agregues `INTERNET`, SDK de anuncios, analítica, rastreadores, compras, telemetría ni conexiones remotas.
- No solicites root, Xposed, Shizuku, captura de pantalla, lectura del contenido de ventanas ni historial de notificaciones.
- No uses accesibilidad para inspeccionar contenido. Si la única alternativa para dibujar sobre la barra de estado requiere un servicio de accesibilidad, debe ser opcional, explicarse con claridad y declararse con `canRetrieveWindowContent=false`; limita eventos al mínimo y no almacenes ni transmitas datos. Si Android/OEM lo bloquea o requiere eludir Play Protect, no lo eludas.
- Solicita consentimiento por separado y con explicación para permisos realmente necesarios; pide acceso a notificaciones sólo si la característica lo requiere, ofrece ocultar contenido sensible y procesa datos efímeramente en memoria.
- La alternativa sin permiso de accesibilidad debe ser una superposición normal, con degradación visible y sin prometer integración sobre SystemUI si Android no lo permite.
- No guardes información sensible ni contenido de notificaciones en disco. No agregues servicios persistentes si no son imprescindibles.
- Conserva el identificador de paquete y la continuidad de firma actuales. Nunca leas, copies, imprimas, subas ni regeneres claves privadas. No incluyas `.signing/`, `local.properties`, archivos de keystore, tokens, datos personales ni APKs de depuración en commits.
- Nunca desactives o evadas Play Protect, permisos especiales, verificaciones del sistema o protecciones de Android.

## Entrega

1. Implementa el producto completo que permita la arquitectura y las APIs públicas; documenta claramente toda limitación inevitable y la degradación elegida.
2. Actualiza README, instrucciones de construcción, permisos y política de privacidad para que describan exactamente el comportamiento real.
3. Añade pruebas unitarias/UI apropiadas y ejecuta pruebas y compilación disponibles. No afirmes pruebas en dispositivo que no hayas realizado.
4. Revisa permisos del manifiesto, dependencias, licencia y contenido del diff. Comprueba que no haya secretos ni funciones de red.
5. Resume archivos principales, pruebas ejecutadas, APK (si se pudo firmar con credenciales locales ya disponibles sin exponerlas) y comprobaciones manuales que faltan.
6. Trabaja en commits claros sobre una rama. No publiques una release ni reemplaces el APK público hasta que el usuario revise y apruebe esa versión concreta.

Si una función no es posible sin permisos privilegiados o una API de Samsung no pública, implementa la alternativa pública más cercana, explícalo en la app y en el README, y continúa con el resto del trabajo.
