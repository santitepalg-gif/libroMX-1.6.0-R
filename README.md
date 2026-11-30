# Libro MX 1.6.0 (Forge 1.20.1)

Compilar sin instalar nada: sube esta carpeta a un repositorio de GitHub (rama main), ve a la pestana
Actions > "Build Libro MX" y descarga el artefacto `libromx-jar` (el .jar listo para /mods).

Localmente: `gradle build` con JDK 17 -> `build/libs/libromx-1.6.0.jar`.

## Novedades
- Recompensas con items CUSTOM (NBT completo: nombre, lore, CustomModelData, encantamientos...).
  En el editor de misiones, modo Recompensas > boton "Inventario": clic en un item de tu inventario lo agrega
  (Ctrl+clic = x1). Tambien por texto: `mod:espada{CustomModelData:5}*1`.
- Mobs de otros mods: la lista incluye todas las entidades de todos los mods (boton "Todas ent." para ver tambien las MISC).
- Sin retícula (cuadricula de puntos) en la pantalla de misiones.
- Optimizacion: iconos/nombres en cache, sin recalcular listas por frame, nombres de items cargados bajo demanda.
- Fix: conteo de kills ignora muertes canceladas por otros mods (jefes con fases); layout del editor corregido.
