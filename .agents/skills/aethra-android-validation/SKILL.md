---
name: aethra-android-validation
description: Usar al proponer o verificar comportamientos Android de Aethra que involucren Home, widgets, avisos, reproducción, overlays, fondos o compatibilidad entre variantes.
---

# Validación Android de Aethra

Consultar el `AGENTS.md` raíz y `docs/aethra/ROADMAP.md`. Para cambios visuales o de interacción, usar los escenarios de `docs/aethra/design/VISION.md`.

- Distinguir entre API pública, permiso opcional y capacidad exclusiva del launcher o fabricante. No prometer equivalencia con One UI, HyperOS o iOS si la plataforma no la ofrece. Decir qué queda disponible si el permiso no se concede.
- Preservar la independencia de los módulos: cambiar el inicio no es requisito para probar fondos e isla. No tocar la pantalla de bloqueo, Now Bar, firma ni las restricciones del repo.
- Elegir evidencia que corresponda al cambio. Compilar comprueba la compilación; pruebas automatizadas comprueban los casos que ejercitan; ninguna demuestra el aspecto o gesto en hardware real.
- Cuando aplique, revisar Android 12+ y las variantes soportadas, modos oculto y visible, ajustes que se conservan y controles que realmente ejecutan una acción. Si no hay S26 físico, dejar un caso manual breve con resultado esperado y marcarlo pendiente.
- Al informar: qué se revisó, qué pasó y qué no se pudo verificar. No afirmar paridad visual o funcional sin evidencia.
