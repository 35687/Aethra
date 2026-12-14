---
name: aethra-hig-review
description: Usar para una revisión de calidad visual y de interacción de Aethra inspirada en los criterios de Apple HIG, sin copiar la apariencia de iOS ni cambiar las convenciones de Android.
---

# Revisión de diseño Aethra

Esta skill es propia de Aethra. Su objetivo es revisar el resultado, no dictar una implementación, agregar dependencias ni traducir una interfaz de iOS literalmente. Tomar como punto de partida la visión de Aethra y el componente real. Mantener la estética y los hábitos Android elegidos para el proyecto.

## Criterios

- **Jerarquía y claridad:** en cada estado se entiende cuál es la acción principal, qué es contenido y qué se puede tocar. Los nombres y controles explican su efecto; los materiales y bordes no compiten con las fotos ni con la actividad.
- **Contexto y respuesta:** al abrir, mover, expandir u ocultar algo, el usuario reconoce qué cambió y cómo recuperar el estado anterior. Dar alternativas a los gestos que no son fáciles de descubrir.
- **Movimiento con propósito:** la animación muestra continuidad, como una actividad compacta que se abre cerca de la cámara. Comprobar que el resultado se entiende con menos movimiento y respetar los ajustes Android que aplican.
- **Lectura y uso real:** evaluar contraste sobre fondos claros, oscuros y cargados; escala de texto, blancos táctiles, etiquetas accesibles y foco de TalkBack. Los valores y comportamientos de referencia son los de Android, no medidas de iOS.
- **Coherencia sin clonación:** revisar si inicio, dock, reproductor e isla parecen de Aethra al lado de una captura de One UI, HyperOS, Pixel o iOS. No trasladar marcas, assets ni APIs privadas. Evaluar opciones avanzadas sin cargar el estado por defecto.

Comparar un inicio vacío y uno personalizado. Si corresponde, revisar la transición entre isla compacta y expandida, y entre modo estático y edición. Informar qué se observó, el problema más visible y qué falta confirmar en el S26; no declarar resultados físicos usando solo capturas o builds.

## Referencias

- [Apple: principios de diseño](https://developer.apple.com/design/human-interface-guidelines/design-principles), como criterio, no como contrato de plataforma.
- [Android: accesibilidad en diseño](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility), como referencia para los controles y pruebas Android.
- [Frontend Design](https://github.com/anthropics/skills/tree/main/skills/frontend-design): referencia opcional para jerarquía, tipografía e identidad. No trasladar patrones, frameworks ni reglas de páginas web al launcher.
