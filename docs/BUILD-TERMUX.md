# Atmo Glass S26: compilación y uso

Versión personalizada de NOSAtmosphereEffect (base 7455bc3), licencia MIT.
Paquete: `com.personal.atmoglass.s26`; las clases internas conservan el namespace original por compatibilidad. Puede coexistir con Atmo Engine.

## Compilar en Android ARM64

Instalar herramientas de los repositorios oficiales de Termux:

```sh
pkg install openjdk-21 python aapt2 apksigner shaderc glslang
cd ~/NOSAtmosphereEffect
scripts/build-termux.sh
```

El script descarga las plataformas y JAR del SDK desde Google y verifica sus hashes fijados; no ejecuta los binarios Linux x86 del SDK. Gradle utiliza el `aapt2` nativo de Termux y el JDK 21 local. No se necesita root, Shizuku, Xposed, depuración USB ni desactivar ninguna protección de Android. La primera compilación necesita Internet para descargar herramientas y dependencias; la aplicación no solicita acceso a Internet.

El SDK está en `~/.local/share/atmo-android-sdk`. Gradle 9.6.1 tiene fijado su SHA-256 oficial. Se conserva la versión de AGP/Kotlin del proyecto. `package.xml` se deriva de los metadatos oficiales: permite que AGP reconozca el SDK con versión 37.0.

Esta distribución utiliza **OpenGL ES** y previsualización **AGSL**. Vulkan no se ofrece en los controles y su biblioteca no se carga. Los tests originales requieren generar algunos SPIR-V: se compilan con shaderc nativo como fixtures; no habilitan el backend Vulkan. Los símbolos de las bibliotecas de terceros se conservan al no ejecutar el strip x86 del NDK.

La firma se genera la primera vez en `.signing/s26-release.p12`. La contraseña aleatoria se conserva en `.signing/store-password`, con acceso privado. **Conservar ambos archivos para futuras actualizaciones; no compartirlos ni subirlos a Git.** La APK final está en `output/Atmo-Glass-S26.apk`. El script verifica su firma y crea un SHA-256; copia ambos a Descargas si Android concede a Termux acceso a esa carpeta.

## Pruebas

El script ejecuta los tests JVM originales y nuevos antes de generar la APK. Los nuevos prueban rangos y valores no finitos de refracción, reconstrucción del campo de distancia en la vista alternativa del editor y conservación de intensidad al pasar por el estado de Atmosphere.

```sh
python scripts/check-glass-shaders.py
python scripts/test-glass-gpu.py
```

La primera orden valida sintaxis de los 27 shaders GLES. La segunda utiliza EGL con un pbuffer privado para compilar y enlazar los 12 shaders del reloj en la GPU del teléfono; renderiza una imagen de prueba y verifica que la intensidad cambie los píxeles dentro del reloj sin cambiar el exterior. Prueba los tratamientos de cristal clásico y translúcido, y que volver a cero restaure la imagen anterior. No captura la pantalla ni accede al contenido de otras aplicaciones.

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
# En otra sesión de Termux:
termux-open-url http://127.0.0.1:8765/Atmo-Glass-S26.apk
```

El servidor escucha únicamente en `127.0.0.1` y sirve sólo la APK y su checksum, sin exponer la clave ni el proyecto. El navegador puede pedir confirmar la descarga de un APK; usar su flujo normal y detener el servidor con Ctrl+C al terminar. No se utiliza ningún servidor externo ni se necesita conceder acceso general a los archivos a Termux. Confirmar en Descargas del navegador el destino final.

La actualización s26.2 incluye el control de profundidad siempre visible en el editor. Para comprobar la composición de su vista previa en Android, ejecutar `scripts/test-preview-agsl.sh`: utiliza RenderNode, HardwareRenderer e ImageReader con una superficie privada, sin capturar la pantalla ni acceder a otras aplicaciones.
