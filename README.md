# Atmo Launcher

Atmo Launcher integra el código de **Dynamic Island Android v2.4.1** (MIT) con la marca Atmo y conserva las herramientas de fondos, reloj y perfiles Theme Park de NOSAtmosphereEffect. La isla negra se alinea con el recorte físico de la cámara frontal; Android y One UI mantienen el control del bloqueo, huella, notificaciones y Now Bar.

## Descargas

Esta versión se distribuye desde la rama principal `main` con el paquete independiente `com.personal.atmoisland`, así que se instala junto a Atmo Glass S26:

- [Atmo Launcher para Galaxy S26 / Android 16+](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Atmo-Launcher-S26.apk) · [SHA-256](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Atmo-Launcher-S26.apk.sha256)
- [Atmo Launcher para Android 12+](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Atmo-Launcher-Android12.apk) · [SHA-256](https://raw.githubusercontent.com/35687/Atmo-Launcher/refs/heads/main/assets/Atmo-Launcher-Android12.apk.sha256)

La versión 7.5.2 abre directamente **Fondos** y comparte una barra de navegación persistente con **Isla**, **Módulos** y **Ajustes**. Corrige el anclaje de la cápsula durante las animaciones, evita reconstruir paneles sin cambios y actualiza el reloj sin reemplazar sus vistas. La isla también se puede ocultar al bloquear desde **Isla → Settings → Behaviour → Hide → Hide Dynamic Island on lock screen**.

## Instalar y configurar fondos en Samsung

Para aplicar un fondo animado no necesitas activar Accesibilidad ni Acceso a notificaciones. Instala Good Lock y los módulos de Samsung solo si quieres personalizar el reloj nativo o los iconos:

1. Desde **Galaxy Store**, instala [Good Lock](https://galaxystore.samsung.com/detail/com.samsung.android.goodlock). En Good Lock, abre la sección para descargar módulos e instala [ClockFace](https://galaxystore.samsung.com/detail/com.samsung.android.app.clockface) y [LockStar](https://galaxystore.samsung.com/detail/com.samsung.systemui.lockstar). Good Lock puede no estar disponible en todas las regiones; consulta la [guía oficial de Samsung](https://developer.samsung.com/watch-face-studio/plugin/goodlock/faq.html).
2. Para crear paquetes de iconos, instala también [Theme Park](https://galaxystore.samsung.com/detail/com.samsung.android.themedesigner). Para vincular su aplicación automática, comprueba que **Modos y Rutinas** de Samsung esté instalado y actualizado.
3. En Atmo Launcher, abre **Fondos**. Si todavía no tienes fondos, pulsa **Elegir fondo**. Atmo abre su editor; selecciona un efecto, elige una imagen con el selector de Android, recórtala y ajusta el reloj si quieres. Pulsa aplicar y confirma el fondo en la vista previa del sistema Samsung, eligiendo **Pantalla de bloqueo** o ambas pantallas.
4. Para guardar más fondos como perfiles, abre **Ajustes de fondos** desde el engranaje, cambia la imagen o el diseño en el editor de Atmo y aplica los cambios. Regresa a **Fondos** y pulsa **Añadir fondo** para guardar el diseño actual como un perfil. Después puedes alternar perfiles con **Usar fondo**. El primer fondo animado debe quedar aplicado desde la vista previa del sistema antes de que los perfiles puedan cambiarlo.

### Reloj integrado en el fondo

El reloj de Atmo se dibuja dentro del fondo animado; el reloj de Samsung es otra capa independiente. Si aparecen los dos, puedes probar un estilo vacío de ClockFace:

1. Abre **Good Lock → ClockFace → Lock screen** y crea un reloj personalizado. En el editor, quita los elementos visibles que no necesites.
2. Para que el reloj personalizado quede visualmente vacío, añade un elemento **Text** y escribe **un solo espacio normal** (U+0020) en su campo: pulsa una vez la barra espaciadora. No dejes el campo vacío; ClockFace puede descartar un elemento sin texto.
3. Guarda y aplica ese estilo a **Lock screen**. Abre **Good Lock → LockStar**, activa la personalización de la pantalla de bloqueo y comprueba la vista previa y la posición del reloj. Los nombres y controles cambian según One UI.

En algunas versiones recientes de One UI, Samsung no ofrece ocultar por completo el reloj del sistema. ClockFace y LockStar pueden cambiar su estilo y posición, pero no garantizan eliminarlo. El reloj en blanco es una alternativa visual; si tu versión no acepta espacios como texto o muestra un reloj duplicado, usa el estilo más pequeño o menos visible que ofrezca Samsung. No es necesario desactivar la pantalla de bloqueo, la huella, las notificaciones ni Now Bar.

### Paquetes de iconos de Theme Park

1. En **Theme Park → Icon → Create new**, elige un paquete de iconos o personaliza los iconos y sus efectos. Guarda cada diseño con un nombre distinto, por ejemplo `Normal` y `Blanco y negro`, e instálalo/aplícalo desde Theme Park. Marca como favorito el paquete que quieras ofrecer a una rutina.
2. En Atmo Launcher, abre el menú **⋮** del perfil de fondo y toca **Asociar paquete de iconos**. Escribe el nombre que guardaste en Theme Park y confirma. Este dato sirve como referencia: Android no permite que Atmo aplique un paquete de Theme Park en segundo plano. Al activar ese fondo, Atmo te ofrece abrir Theme Park para que lo selecciones y pulses **Aplicar**.

### Automatizar los iconos con Modos y Rutinas

1. En Theme Park, crea y guarda un paquete por cada estilo que quieras usar; marca como favorito el que corresponda.
2. Abre **Modos y Rutinas → Rutinas → +** y crea una rutina para ese paquete. Añade la acción de Theme Park que aplica el paquete elegido, ponle un nombre claro y guarda la rutina. En algunos firmwares las acciones disponibles o sus nombres pueden variar.
3. Vuelve a Atmo Launcher. En el menú **⋮** del fondo, toca **Vincular rutina de iconos → Elegir rutina** y selecciona la rutina de Samsung correspondiente. Repite la asociación para cada fondo.

Cada perfil admite **una rutina de iconos vinculada**. Para dos fondos con paquetes diferentes, crea una rutina distinta para cada fondo. Si necesitas encadenar varias acciones al cambiar un fondo, agrúpalas dentro de una sola rutina si One UI lo permite. Una rutina vinculada tiene prioridad sobre el nombre manual del paquete asociado. Al activar otro perfil, Atmo abre el acceso directo de la rutina que guardaste; Samsung puede mostrar su propia confirmación o interfaz. Si una rutina no aparece en el selector, revisa que sea una rutina de Samsung guardada y que Modos y Rutinas esté actualizado. Puedes quitar la asociación desde **⋮ → Desvincular rutina**. Para más información, consulta la [ayuda oficial de Modos y Rutinas](https://www.samsung.com/us/support/answer/ANS10002624/).

### Permisos y privacidad para los fondos

- Para una foto o playlist, Atmo usa el selector de imágenes de Android. Elige solo las imágenes que quieras importar; no hace falta conceder acceso general a todos los archivos.
- Android muestra su propia confirmación al aplicar un fondo animado. Es normal y forma parte del flujo del sistema.
- La pantalla de bloqueo y el motor de fondos funcionan sin **Acceso a notificaciones** y sin el **Servicio de Accesibilidad** de la isla. No concedas esos accesos solo para cambiar fondos.
- Theme Park puede pedir permiso a sus propias pantallas para usar una imagen si creas iconos desde una foto. Ese permiso es de Theme Park, no de Atmo.
- Good Lock y sus módulos están disponibles según el país, el modelo y la versión de One UI. Instálalos desde Galaxy Store; si un módulo no aparece, no uses APK de procedencia desconocida.

Android conserva Play Protect y sus protecciones de instalación. Para mostrar actividades, el usuario debe habilitar Acceso a notificaciones y el servicio de Accesibilidad desde los ajustes del sistema. Accesibilidad está limitada a cambios de ventana (`canRetrieveWindowContent=false`); no lee texto, capturas ni jerarquías de otras apps.

La app no solicita `INTERNET`, no usa anuncios ni rastreadores, y la copia de seguridad Android está desactivada. El Inbox cifrado de notificaciones está **apagado de forma predeterminada**; solo guarda datos si se habilita explícitamente. Se puede seguir usando la isla sin activar el Inbox.

La fuente upstream y avisos MIT están en [`third_party/dynamic-island-android-v2.4.1`](third_party/dynamic-island-android-v2.4.1). Los cambios locales y los pasos de compilación están en [docs/BUILD-TERMUX.md](docs/BUILD-TERMUX.md).
