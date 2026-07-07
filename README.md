# Andolol Mod

Mod Fabric para Minecraft 26.2 enfocado en equipo que evoluciona con el jugador.

## Primera versión jugable

La primera build para jugar con amigos es `0.1.0`.

Para generar el `.jar`:

```bash
./gradlew build
```

Comparte el archivo `build/libs/andolol-0.1.0.jar`. Todos los jugadores y el servidor deben usar:

- Minecraft `26.2`
- Fabric Loader `0.18.4` o superior
- Fabric API `0.154.2+26.2` o superior
- Java `25`

En servidor dedicado, copia `andolol-0.1.0.jar` y Fabric API en la carpeta `mods/`. El primer arranque pedirá aceptar la EULA de Minecraft en `eula.txt`.

## Base actual

- Minecraft `26.2`
- Fabric Loader `0.18.4`
- Fabric API `0.154.2+26.2`
- Fabric Loom `1.16.2`
- Java para ejecutar `25`; bytecode del mod objetivo `22` para compatibilidad con Mixin.

Ejecuta Gradle con Java 25.

```bash
./gradlew build
./gradlew runClient
```

En Wayland, si GLFW falla al iniciar ventana, ejecuta el cliente con:

```bash
GLFW_PLATFORM=x11 ./gradlew runClient
```

## Equipo LoL desde el inicio

Las armas, herramientas y armaduras vanilla se infunden automáticamente al entrar al inventario. Siguen siendo objetos vanilla para mantener compatibilidad con recetas, loot y otros mods, pero ya usan progresión Andolol desde la primera espada de madera.

Equipo soportado por ahora:

- Espadas, picos, hachas, palas y azadas vanilla.
- Armaduras vanilla.
- Arco, ballesta, tridente, escudo, caña de pescar y tijeras.

## Tinta Mágica

La `Tinta Mágica` se crea combinando tinta de calamar con experiencia:

1. Sostén `Ink Sac`.
2. Agáchate.
3. Clic derecho.
4. Consume 1 `Ink Sac` y 1 nivel de XP para crear 1 `Tinta Mágica`.

## Yunque Andolol

La personalización de objetos vive en el `Yunque Andolol`, un bloque basado en el yunque vanilla con textura más oscura.

Receta actual:

```text
 B
BAB
III

B = Blackstone
A = Anvil
I = Iron Ingot
```

Pon un objeto en el primer slot y `Tinta Mágica` en el segundo slot. Los campos de la derecha aplican cambios al objeto.

- `Nombre`: nombre especial del objeto.
- `Descripción`: lore del objeto. Usa `|` para separar líneas.
- `Fotogramas animados`: nombres separados por `|`, por ejemplo `&6Espada|&bEspada|&dEspada`.
- `Ticks`: velocidad de la animación. `20` ticks equivale a 1 segundo.

Los códigos con `&` siguen el estilo clásico de Minecraft: `&6`, `&b`, `&l`, `&o`, `&r`, etc.

Costos actuales:

- Nombre: 1 `Tinta Mágica` + 1 nivel.
- Descripción: 1 `Tinta Mágica` + 1 nivel por línea, máximo 4 líneas.
- Nombre animado: 2 `Tinta Mágica` + 3 niveles, máximo 8 fotogramas.
- Borrar personalización: 1 nivel.

El yunque valida los cambios en servidor, limita textos/intervalos y no cobra por borrar si el objeto no tiene personalización.

## Progresión

- Armas y herramientas ganan XP al dañar enemigos y al derrotarlos.
- El nivel máximo actual es 50 y la curva inicial es más rápida para que cada mejora se sienta antes.
- Herramientas aumentan suavemente la velocidad de minado con cada nivel.
- Armas aumentan suavemente el daño con cada nivel usando el objeto real del daño cuando Minecraft lo informa.
- Armaduras ganan XP al protegerte y reducen poco a poco el daño recibido.
- El equipo LoL ya no se pierde al romperse: al llegar al límite de durabilidad pasa a estado `Desgastado`, conserva el objeto y reduce fuertemente sus atributos Andolol hasta repararlo.

## Encantamientos

- `Aspecto Ígneo` ahora llega a nivel III. En nivel III aplica fuego de almas visual, duplica el daño de quemadura del fuego aplicado y guarda la fuente del fuego.
- `Chupavida` tiene 4 niveles y cura 25%, 35%, 45% y 60% del daño final provocado.
- `Trueno` invoca un rayo real al golpear directamente una entidad con el arma encantada. El rayo no afecta al usuario que lo invocó.
- `Brazo fuerte` funciona sólo en lanzas: evita el cansancio al levantar la lanza y convierte el gasto de hambre de `Impulso` en un pequeño gasto extra de durabilidad.
- `Flechas relámpago` funciona sólo en arcos y ballestas: las flechas vuelan rectas, sin caída, y salen con más velocidad.
- `Peonza` funciona sólo en arcos y ballestas: aumenta el daño según la velocidad y la distancia recorrida por la flecha.
- `Densidad` del mazo queda deslimitada hasta nivel 255 para que el daño de caída pueda seguir creciendo por combinación de libros o contenido modded.
- Chupavida también cuenta daño indirecto ligado al arma, como el daño de quemadura del Aspecto Ígneo III y el daño de Trueno.
