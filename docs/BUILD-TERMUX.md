# Atmo Launcher: compilación y uso

Versión personalizada de NOSAtmosphereEffect, licencia MIT.
Paquete: `com.personal.atmoisland`; es independiente y se instala junto a Atmo Glass S26.

## Compilar en Android ARM64

Instalar herramientas de los repositorios oficiales de Termux. Usa la clave de firma existente:

```sh
pkg install openjdk-21 python aapt2 apksigner aidl shaderc glslang
cd ~/AtmoGlassS26-handoff
ATMOS_SIGNING_DIR=~/NOSAtmosphereEffect/.signing scripts/build-termux.sh
```

El script descarga las plataformas y JAR del SDK desde Google y verifica sus hashes fijados; no ejecuta los binarios Linux x86 del SDK. Gradle utiliza el `aapt2` nativo de Termux y el JDK 21 local. No se necesita root, Shizuku, Xposed, depuración USB ni desactivar ninguna protección de Android. La primera compilación necesita Internet para descargar herramientas y dependencias; la aplicación no solicita acceso a Internet.

El SDK está en `~/.local/share/atmo-android-sdk`. Gradle 9.6.1 tiene fijado su SHA-256 oficial. Se conserva la versión de AGP/Kotlin del proyecto. `package.xml` se deriva de los metadatos oficiales: permite que AGP reconozca el SDK con versión 37.0.

Esta distribución utiliza **OpenGL ES** y previsualización **AGSL**. Vulkan no se ofrece en los controles y su biblioteca no se carga. Los tests originales requieren generar algunos SPIR-V: se compilan con shaderc nativo como fixtures; no habilitan el backend Vulkan. Los símbolos de las bibliotecas de terceros se conservan al no ejecutar el strip x86 del NDK.

El script requiere el almacén de firma existente y su archivo de contraseña. **Nunca genera una clave de reemplazo**: una firma distinta impediría actualizar una instalación previa de Atmo Launcher. Atmo Launcher usa un identificador distinto y no sustituye Atmo Glass S26. No compartas ni subas esos archivos. Los APK firmados son `output/Atmo-Launcher-S26.apk` (S26 Ultra/API 36) y `output/Atmo-Launcher-Android12.apk` (Android 12/API 31). Ambos mantienen el paquete `com.personal.atmoisland` y la misma clave; el script verifica la firma, crea SHA-256 y copia a Descargas si Android lo permite.

El flavor Android 12 usa `minSdk 31`/`targetSdk 33`; el flavor S26 usa `minSdk 36`/`targetSdk 36`. Los versionCodes de cada flavor avanzan sin cambiar el ID de paquete.

## Pruebas

El script ejecuta la suite JVM del flavor API 36 antes de generar las APK. En Termux ARM64 omite solo tres suites Robolectric porque Robolectric 4.17 no publica runtime Linux/aarch64; las demás pruebas JVM, incluida la comprobación del Inbox desactivado y el tema negro, se ejecutan normalmente. Esas suites siguen activas en hosts compatibles.

```sh
python scripts/check-glass-shaders.py
python scripts/test-glass-gpu.py
```

La primera orden valida sintaxis de los 27 shaders GLES. La segunda utiliza EGL con un pbuffer privado para compilar y enlazar los 12 shaders del reloj en la GPU del teléfono; renderiza una imagen de prueba y verifica que la intensidad cambie los píxeles dentro del reloj sin cambiar el exterior. Prueba los tratamientos de cristal clásico y translúcido, y que volver a cero restaure la imagen anterior. No captura la pantalla ni accede al contenido de otras aplicaciones.

## Usar Atmo Launcher

1. Instala la variante adecuada: `Atmo-Launcher-S26.apk` para API 36/S26 Ultra o `Atmo-Launcher-Android12.apk` para Android 12/API 31+.
2. Abre **Privacidad y permisos** desde la app. Lee cada explicación antes de abrir los ajustes de Android.
3. Activa **Acceso a notificaciones** si quieres mostrar actividades. Activa el descubrimiento, recibe una notificación de una app, selecciónala y luego detén el descubrimiento.
4. Activa **Servicio de isla** en Accesibilidad para permitir la cápsula sobre la barra superior. El servicio declara que no puede recuperar contenido de ventanas y solo observa cambios de ventana; la opción Privacy lock oculta contenido privado en bloqueo y Apariencia permite ocultar la isla en pantalla completa.
5. En Inicio, activa Atmo Launcher. En Apariencia puedes ajustar tamaño, posición, fuente, color, transparencia, reflejo, redondez y movimiento. Los textos de notificación permanecen ocultos hasta que los habilites.

La isla puede mostrarse sobre la zona de estado de la pantalla bloqueada; la opción **Privacy lock** oculta el contenido de mensajes mientras el teléfono está bloqueado. No reemplaza ni desbloquea la pantalla nativa Samsung y no controla huella, notificaciones ni Now Bar. El efecto de cristal de la cápsula usa gradientes/reflejos; no captura ni refracta píxeles de otras apps. Las apps que no publiquen actividades mediante notificaciones no pueden ser detectadas.

## Usar el reloj

1. Instalar la APK mediante el instalador de Android. Si el sistema pide autorización a la aplicación que abre el archivo, usar su flujo normal; no desactivar Play Protect ni otras protecciones.
2. Abrir Atmo Glass S26 y seleccionar una imagen con el selector de Android. La aplicación no importa ajustes ni imágenes de la app original.
3. Elegir un efecto que mantenga nítida la foto en bloqueo; Zoom permite mantenerla nítida durante la transición. El perfil inicial activa el reloj translúcido y un desenfoque leve.
4. En Ajuste fino, activa **Mostrar reloj en el fondo** también cuando uses una playlist. La misma posición y estilo se aplican a las imágenes de esa playlist; el color automático se vuelve a calcular cuando cambia la imagen. En ajustes del reloj, mover y redimensionar el cuadro; ajustar tipografía, opacidad, desenfoque e intensidad de refracción en la pestaña de ajustes. 0% elimina el desplazamiento de textura; 100% conserva la intensidad original; hasta 200% aumenta el efecto. El bisel y la iluminación siguen visibles a 0%.
5. Aplicar el fondo con el selector oficial de Samsung. Las opciones de pantalla de bloqueo/inicio dependen de ese selector.

El reloj es parte del fondo animado. One UI mantiene su propio bloqueo, huella, notificaciones y Now Bar. Su posición debe dejar espacio para esos elementos; no se leen ni modifican sus datos. El reloj nativo puede seguir apareciendo. ClockFace y LockStar permiten personalizarlo, pero ocultarlo depende de la versión instalada. La app incluye ayuda sin prometer un control de Samsung que no exista.

No se garantiza integración con AOD ni control de la transición de SystemUI. Las animaciones del fondo responden a los eventos públicos disponibles. La compilación, tests JVM y pruebas EGL no demuestran por sí solos la integración visual de la pantalla de bloqueo ni un consumo de batería medido; requieren comprobación de uso real.

Si Termux no tiene permiso para escribir en Descargas, la exportación puede hacerse con el navegador del mismo teléfono:

```sh
python scripts/serve-apk-local.py
# En otra sesión de Termux, para el S26 Ultra:
termux-open-url http://127.0.0.1:8765/Atmo-Launcher-S26.apk
```

El servidor escucha únicamente en `127.0.0.1` y sirve sólo la APK y su checksum, sin exponer la clave ni el proyecto. El navegador puede pedir confirmar la descarga de un APK; usar su flujo normal y detener el servidor con Ctrl+C al terminar. No se utiliza ningún servidor externo ni se necesita conceder acceso general a los archivos a Termux. Confirmar en Descargas del navegador el destino final.

Para Android 12/API 31, abre `http://127.0.0.1:8765/Atmo-Launcher-Android12.apk` en el navegador.
