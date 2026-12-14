# Aethra: visión de producto

Aethra es una experiencia de sistema sobre Android, no una ROM. Inicio, fondos e isla comparten una identidad propia y se sienten tan naturales como la interfaz que vino con el teléfono. El inicio es opcional: los fondos y la isla siguen disponibles si el usuario conserva One UI Home. Este documento describe el resultado; el equipo puede elegir cómo llegar a él. La implementación actual y sus límites se registran en el [roadmap](../ROADMAP.md); esta visión no implica que una función esté lista.

## Prioridad inicial: un inicio que se pueda usar todos los días

La primera entrega de esta visión prioriza el launcher. Debe igualar la calidad y la familiaridad de las pantallas de inicio nativas de One UI, HyperOS e iOS en lo que importa para el uso diario: organizar páginas y carpetas, editar iconos y widgets, acceder a favoritos y volver al inicio sin fricción. No se promete paridad con servicios privados ni con funciones del sistema que una app común no puede ofrecer.

Ofrecer opciones suficientes para armar un inicio que se sienta como One UI, HyperOS o iOS, sin forzar un estilo ni exigir copiar su marca o sus activos. Mantener una apariencia Aethra reconocible, sobria y bien resuelta como base. Las opciones de grilla, tamaño, etiquetas, dock y composición son para cambiar el resultado visible, y no deben estorbarle a quien deja los valores iniciales. Evaluar tanto una configuración simple como una personalización completa.

Dejar para después la importación automática del diseño de One UI y cualquier ampliación de la isla o los fondos que no sea necesaria para que el launcher funcione bien. Mantener los módulos existentes; la prioridad no es un recorte de funciones. Este orden expresa el resultado buscado y no prescribe la arquitectura ni los pasos de implementación.

### Prueba principal del primer prototipo

En el Galaxy S26 Ultra, partiendo de Aethra Home, se debe poder armar una composición visualmente cercana a la referencia del dueño: una foto propia como fondo, con el difuminado tipo Frost que el dueño ya usa en el motor de Aethra (Atmos), reproductor ancho arriba con carátula y controles, grilla de iconos monocromos sin nombres, fotos en color inclinadas y separadas de la grilla, y cuatro favoritos abajo sin bandeja. El prototipo debe conservar y mostrar ese fondo del motor existente al activar Aethra Home, sin recrear el efecto en el launcher ni sustituirlo por un fondo gris fijo. Los widgets de foto conservan el encuadre al cambiar el radio de sus esquinas. Las apps y controles de reproducción utilizados para la prueba deben funcionar, no ser parte de una imagen plana.

No tiene que ser el aspecto inicial obligatorio ni una réplica píxel a píxel de Samsung: la prueba demuestra que Aethra brinda las opciones suficientes para llegar a ese aspecto. Usar fotos de muestra y mantener la captura original fuera del repositorio. Esta es la condición de aceptación principal del primer prototipo; nuevos estilos y modos de la isla esperan. Que compile no confirma el resultado visual en el S26.

## Inicio

- El fondo tiene espacio para verse. La misma experiencia permite tener solo el fondo, fondo con favoritos, o un inicio armado con aplicaciones y widgets.
- El dock es opcional. Visible, mantiene los favoritos al pasar de página; su aspecto recomendado es sin bandeja. Oculto, no deja un hueco reservado. Volver a mostrarlo recupera los favoritos y su orden.
- Las aplicaciones se sienten ordenadas en una grilla; tamaño, nombres visibles y edición son decisiones del usuario. Agregar, mover o quitar algo resulta reconocible con gestos de Android. Una página vacía conserva una entrada clara al modo de edición.
- Los widgets de foto permiten variar tamaño, posición y giro. Redondear esquinas no cambia el encuadre elegido ni fuerza zoom o deformación. La libertad visual es opcional: un inicio clásico alineado sigue siendo fácil de armar.
- Un reproductor integrado puede ser una tarjeta ancha con carátula y controles o una opción más discreta. No aparece por obligación. No mostrar acciones de música que el reproductor activo no pueda ejecutar.

## Isla y avisos

Son dos decisiones independientes en ajustes:

| Ajuste | Opciones deseadas |
| --- | --- |
| Cuándo aparece | Apagada (quedan los avisos normales del sistema), solo con actividad elegida (p. ej. música o determinados avisos), o siempre visible. |
| Cómo se ve | Cápsula compacta inspirada en iOS, tarjeta de acciones inspirada en HyperOS o estilo propio de Aethra. |

En modo contextual, un aviso breve se retira solo y la música puede mantenerse compacta mientras se reproduce. Al expandir, mostrar acciones que de verdad sirven, como pausa o siguiente cuando la sesión las admite. La variante Aethra nace junto a la cámara, se abre hacia abajo con el lenguaje visual del reproductor y se retira cuando termina la actividad. Evitar que los avisos dupliquen algo innecesariamente o tapen los controles del sistema.

## Dirección visual

Sereno en reposo, con personalidad al interactuar. Materiales, tipografía, formas, espaciado y animación coherentes entre inicio, fondos e isla. En una composición oscura, iconos sobrios y sin nombres pueden dejar el color para las fotos; esto es una posibilidad, no el único tema. Mantener contraste sobre fondos claros y oscuros, texto legible, blancos táctiles claros y jerarquía visible sin sobrecargar. Ver [sistema de diseño](../DESIGN-SYSTEM.md) y [referencias](REFERENCIAS.md).

## Cómo reconocer un buen resultado

1. Rehacer el ejemplo de inicio con fondo gris oscuro, reproductor ancho, iconos monocromos sin nombres, fotos inclinadas y cuatro favoritos abajo. Usar imágenes de muestra no personales para demostrarlo.
2. Pasar a una página que solo muestre el fondo, volver a mostrar el dock y recuperar sus favoritos.
3. Con One UI Home como inicio, probar la isla apagada y contextual; en modo contextual, iniciar música, expandir, controlar y cerrar. Una notificación excluida sigue el flujo normal del sistema.
4. Comparar los estilos compacto, tarjeta y Aethra sin cambiar la regla de aparición. El estilo Aethra se reconoce como parte del mismo sistema visual aunque cambie el fondo.

Las comprobaciones visuales y de interacción del S26 Ultra no se dan por hechas solo porque el proyecto compile.
