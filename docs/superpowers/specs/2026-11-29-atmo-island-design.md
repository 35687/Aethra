# Atmo Island: diseño de producto

## Intención

Transformar el fork de Atmo Engine en **Atmo Island**, una app Android pública con identidad y experiencia propias. La isla dinámica será la función principal, configurable desde la misma app; las herramientas existentes de fondos, playlists y reloj permanecerán disponibles bajo una nueva navegación y un rediseño integral.

La isla toma referencias de la presentación compacta/expandida y actividades concurrentes de Apple Dynamic Island, y del acceso por cámara, cambios de forma y actividades en vivo de Xiaomi HyperIsland. No copiará marcas, gráficos ni recursos propietarios.

## Lo que hay hoy

- El módulo Android ya tiene Kotlin, Jetpack Compose/Material 3, un lanzador `ProfilesActivity`, una pantalla de ajustes `MainActivity`, y una paleta `AtmoEngineTheme`.
- Atmo Island usa un identificador independiente (`com.personal.atmoisland`) para instalarse junto a Atmo Glass S26.
- El canal previsto, siguiendo la publicación anterior solicitada, es el repo público GitHub `35687/AtmoGlassS26` con APK en GitHub Releases; no se asume publicación en Play Store en esta fase.
- El manifiesto elimina el permiso de Internet y no declara todavía un servicio de isla, superposición, Accesibilidad ni lector de notificaciones.
- El nivel mínimo de los flavors existentes llega a API 33; este diseño propone llevar la compatibilidad mínima a Android 12/API 31, con configuración específica para el S26 Ultra.

## Objetivos

1. Mostrar una isla compacta alineada con el recorte frontal, expandible y táctil, con varias actividades simultáneas y transiciones suaves.
2. Presentar eventos que el sistema o las apps exponen: reproducción multimedia, llamadas/notificaciones con acciones proporcionadas por la app, temporizadores, carga/batería, progreso y actividades en vivo notificadas.
3. Dar configuración completa desde Atmo: activar/desactivar, perfiles, posición y tamaño, forma, transparencia, estilo/color, animaciones, gestos, fuentes de eventos, visibilidad por app y privacidad de previsualizaciones.
4. Adaptarse a Samsung, Xiaomi, Pixel y otros Android 12+ mediante detección de pantalla/recorte y calibración manual. El S26 Ultra tendrá perfil inicial y calibración recomendada.
5. Rediseñar toda la app para separarla visualmente del Atmo Engine original y mantener fondos/efectos shader, playlists, reloj Liquid Glass, perfiles de paquetes de iconos Theme Park y accesos de Modes & Routines donde Samsung los admita.
6. Publicar sin anuncios, rastreadores, compras integradas, telemetría ni transmisión de contenido de notificaciones.

## No objetivos y límites del sistema

- No sustituir System UI ni convertirse en componente privilegiado de One UI, HyperOS o iOS.
- No dibujar sobre la pantalla de bloqueo segura ni cubrir huella, PIN, notificaciones de bloqueo o diálogos del sistema. En estado bloqueado, la isla se oculta y One UI conserva sus notificaciones/Now Bar.
- No leer jerarquías ni texto de otras pantallas, no automatizar toques, y no ocultar ni cancelar notificaciones nativas por defecto.
- No prometer que toda app o evento aparecerá: solo se pueden representar datos publicados mediante notificaciones, `MediaSession` u otras API públicas. La isla no puede inferir procesos internos que una app no expone.
- No usar root, Shizuku, Xposed, acceso a contactos/ubicación/teléfono, `QUERY_ALL_PACKAGES`, grabación de pantalla, ni servicios en nube.
- La app usará overlay de Accesibilidad para poder dibujar sobre la capa de estado y alinearse con el recorte. Android advierte que Accesibilidad puede ser un permiso de alto impacto; el servicio se limitará a eventos de cambio de ventana y `canRetrieveWindowContent=false`. Si la distribución pública no acepta ese uso o Play Protect bloquea el APK, no se evadirá esa protección: la alternativa degradada usa overlay de aplicación y queda debajo de la barra de estado.
- Como la distribución prevista es descarga directa desde GitHub, Android/Play Protect puede mostrar restricciones para APK desconocidas con permisos de Accesibilidad. La publicación documentará el origen, permisos, hash y firma; no se desactivará Play Protect ni se instruirá a evadir el bloqueo.

## Enfoques considerados

| Enfoque | Ventaja | Límite | Decisión |
|---|---|---|---|
| Integrar la isla y su configuración en Atmo Island | Una sola app, una marca y una pantalla de ajustes; reutiliza Compose, preferencias y flujos de fondos existentes. | Requiere servicios nuevos y permisos explícitos. | **Elegido.** |
| Publicar una APK isla separada | Menor acoplamiento con el motor de fondos. | Duplica instalación, identidad, actualización y configuración; no satisface el control unificado pedido. | Descartado. |
| Widget/Quick Settings sin overlay | Evita Accesibilidad y overlay persistente. | No aparece sobre otras apps ni alrededor de la cámara. | Se conserva como alternativa de acceso, no como la isla principal. |

## Experiencia visual y navegación

La primera pantalla será **Isla**: un teléfono de vista previa con la isla compacta y expandida, chips de demostración (música, mensaje, llamada y temporizador), estado de permisos y control principal. Las muestras de demostración nunca generan notificaciones falsas fuera de la vista previa.

La navegación principal tendrá cuatro áreas:

- **Isla:** vista previa, actividad actual, estado/guía de permisos y activación.
- **Fondos:** selector de perfiles y playlists existentes, previsualización inmersiva y acceso al reloj/efectos.
- **Apariencia:** estilo de isla, dimensiones, alineación, tipografía/escala, iconos, paletas, opacidad y borde, intensidad de brillo, animación, gestos y reglas por app.
- **Privacidad y ajustes:** permisos, fuentes permitidas, contenido sensible, batería, diagnóstico local, licencia y versión.

El texto nuevo y las pantallas renovadas tendrán español e inglés y respetarán el idioma del sistema.

La identidad propuesta usa un nombre visible Atmo Island, iconografía original, tipografía y paleta propias (grafito, azul hielo y acento aqua), superficies translúcidas con borde fino, brillos de baja intensidad y jerarquía/espaciado One UI. Todas las pantallas actuales se retematizan; se mantienen los flujos útiles del motor de fondos y se eliminan las referencias de cara de producto a “Atmo Engine/Atmo Glass S26”. El identificador de paquete se conserva para permitir actualización sobre la instalación existente.

## Comportamiento de la isla

- Estado inactivo configurable: oculta o colapsa al recorte. No habrá animación continua ni actualización de alta frecuencia en reposo.
- Estado compacto: actividad prioritaria con icono y texto breve; varios eventos muestran burbujas secundarias y se recorren con deslizamiento horizontal.
- Estado expandido: tarjeta con título, progreso y acciones que la notificación original ofrezca. Tocar una acción reenvía su `PendingIntent`; la app no inventa acciones.
- Gestos configurables: tocar para expandir/abrir, deslizar para cambiar actividad o cerrar y pulsación larga para controles. El área táctil inicial será pequeña para no bloquear la barra de estado ni los gestos de navegación.
- Reglas por app: permitir/bloquear actividad, ocultar texto, mantener solo icono, ocultar durante pantalla completa o no mostrar en pantalla bloqueada.
- Perfil inicial S26 Ultra: detección de recorte y zona segura; un control de calibración permite corregir posición, ancho y alto. Otros dispositivos tienen autodetección y ajuste manual.
- Por seguridad y compatibilidad, la isla se suspende al apagar/pantalla de bloqueo y al mostrar autenticación o superficies seguras del sistema; no replica su contenido.
- Actividades fuente: notificaciones seleccionadas, medios, llamadas representadas mediante notificaciones del sistema, timers, carga/batería y progreso/Live Updates cuando estén disponibles.

## Arquitectura propuesta

- `IslandHomeActivity`/navegación Compose como nueva puerta de entrada; pantallas de isla, fondos, apariencia y privacidad.
- `IslandPreferences` local con perfiles tipados y validación de dimensiones/colores/velocidades.
- `IslandNotificationListener` filtra por paquete y actividad en el callback, entrega datos mínimos a un repositorio de estado en memoria y nunca persiste cuerpo, título, icono de contacto ni historial.
- Adaptadores separados para `MediaSession`, batería/carga, llamadas y tipos de notificación/progreso; parser aislado por fabricante/formato.
- `IslandAccessibilityService` muestra `TYPE_ACCESSIBILITY_OVERLAY`, escucha solo cambios de ventana para ocultar por app si se activa esa opción, declara `canRetrieveWindowContent=false` y no despacha gestos del sistema. La isla atiende los gestos solo dentro de su propia ventana.
- `IslandOverlayController` crea, actualiza y destruye la ventana al cambiar estado/permisos. Sin permiso o con servicio apagado, no deja overlay ni proceso de trabajo activo.
- Animación Compose/RenderNode impulsada por eventos, con reducción de movimiento y pausa al ocultarse. El fondo de vidrio se simula con gradientes, transparencia, borde y sombra; no se captura ni difumina la pantalla de otras apps.
- Sin biblioteca de red nueva. No se añade permiso `INTERNET`; build/release no incluirá claves, `local.properties`, logs privados ni capturas con notificaciones reales.

## Permisos y privacidad

La configuración muestra una explicación antes de abrir cada ajuste del sistema, con conmutadores por función:

1. **Notificaciones:** acceso de sistema necesario para leer eventos seleccionados y las acciones que exponen. Los datos se filtran en memoria; no se guardan, exportan ni envían.
2. **Accesibilidad para la ventana de isla:** no recupera contenido de pantalla, no observa clics ni gestos fuera de la isla; solo recibe el paquete/ventana activa si se habilita ocultación contextual.
3. No se solicita ubicación, agenda/contactos, permiso de teléfono, micrófono, cámara, instalación de paquetes ni acceso total a archivos.

Privacidad inicial: previsualizaciones de texto ocultas hasta que el usuario las active; lista de fuentes vacía/confirmada por el usuario; sin historial. Los datos persistentes son solo ajustes locales. La pantalla “Privacidad” muestra las capacidades activadas, enlaces al código fuente y un botón de apagado global que destruye el overlay y desconecta el procesamiento.

## Rendimiento y compatibilidad

- Compatible con Android 12/API 31+ en marcas Android; compatibilidad de eventos sujeta a lo que publique cada fabricante/app.
- Medición por recorte, densidad, barras de sistema, orientación y ventanas edge-to-edge. Fallback manual en dispositivos plegables, recortes laterales y rotación.
- Sin render por frame mientras esté inactiva; se actualiza solo ante eventos o interacción. No mantiene wake lock ni servicio foreground permanente. El sistema de accesibilidad permanece vinculado solo porque el usuario lo habilitó.
- El estilo respeta modo claro/oscuro, tamaño de texto y “reducir movimiento”; los controles tienen mínimo 48 dp y TalkBack labels.

## Criterios de aceptación

- El APK actualizado conserva el package id y puede instalarse como actualización cuando la firma coincide.
- La app abre directamente en la nueva interfaz Atmo Island, no en una pantalla que parezca Atmo Engine original.
- Usuario puede configurar y previsualizar todos los parámetros descritos sin conceder permisos; el preview no requiere servicios activos.
- La isla funciona sobre apps en dispositivos Android 12+ con permisos concedidos; sobre S26 Ultra se centra en el agujero de cámara y respeta status bar/notificaciones.
- Fuentes configurables muestran eventos/acciones disponibles sin cancelar las notificaciones originales.
- Al desactivar permisos o interruptor maestro, ventana y observadores se detienen. Notificaciones no aparecen en logs ni almacenamiento permanente y no hay tráfico de red.
- El modo reducido de movimiento y el reposo eliminan animación/actualización continua.
- Build público conserva las licencias de Atmo Engine y componentes de terceros; no contiene secretos ni datos del usuario.
- Una futura release de GitHub podrá incluir fuente, avisos de licencia, hash SHA-256 y APK firmada; la clave privada de firma se mantiene fuera del repositorio y de los artifacts públicos. No publicar ni reemplazar la APK hasta que el usuario revise esa versión.

## Fuentes de referencia

- Apple ActivityKit/Live Activities: https://developer.apple.com/documentation/ActivityKit y https://developer.apple.com/design/human-interface-guidelines/live-activities
- Xiaomi HyperOS 3/HyperIsland: https://www.mi.com/global/hyperos?id=137
- Android overlay (`TYPE_APPLICATION_OVERLAY` queda debajo de barra de estado/IME): https://developer.android.com/reference/android/view/WindowManager.LayoutParams
- Android AccessibilityService: https://developer.android.com/guide/topics/ui/accessibility/service
- Android NotificationListenerService: https://developer.android.com/reference/android/service/notification/NotificationListenerService
- Android Live Updates: https://developer.android.com/develop/ui/views/notifications/live-update
- Implementación abierta para referencias de interacción y privacidad: https://github.com/ajitpal/dynamic-island-android
- Implementación abierta con tarjetas expandidas/transparencia/configuración de compatibilidad: https://github.com/POX-project/disland

## Estado

Esta especificación y el prompt asociado son el traspaso para completar la implementación. La rama conserva la app y la APK que ya estaban publicadas; no afirma que Atmo Island esté implementada. La publicación de una nueva APK o release requiere revisar esa versión concreta primero.
