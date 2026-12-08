# Sin Codigos

## Integrantes

- Benicio Pacheco
- Valentino Lenoci

## Tutor

Prof. Pablo Jasinski

## Descripcion

Sin Codigos es un videojuego de accion 2D con vista cenital, ambientado en un barrio
ficticio dividido en tres zonas controladas por distintas bandas. Esta disenado para dos
jugadores en red local y combina movimiento, misiones, combate e IA de enemigos.

La propuesta completa esta disponible en la
[pagina de la propuesta](https://github.com/benipach/sin-codigos/wiki/Propuesta-del-Proyecto-%E2%80%90-Sin-Codigos).

## Tecnologias

- Java 21
- LibGDX 1.14.2
- Gradle
- LWJGL3 para escritorio
- Git y GitHub

Plataforma objetivo de esta entrega: escritorio.

## Estado actual

Prototipo jugable (segunda pre-entrega). Todavia es una partida offline para un jugador;
el modo en red local queda para las proximas etapas.

### Caracteristicas implementadas

- **Pantallas y estados** (`Game` y `Screen`): menu, partida, pausa y pantalla final
  (victoria o derrota). Se cambia entre ellas sin cerrar la aplicacion.
- **Entradas**: clase dedicada `EntradaJugador` (`InputAdapter`) para el teclado.
- **Animacion**: caminata del jugador cortada de un spritesheet con `Animation`.
- **Mapa**: mapa de Tiled (`.tmx`) con capa de paredes solidas y capas de objetos
  (inicio, items, enemigos y puertas).
- **Elemento interactivo**: una puerta que bloquea el paso hasta abrirla con la tecla E.
- **Camara y viewport**: la camara sigue al jugador sin salirse del mapa y el `FitViewport`
  evita deformar la imagen al cambiar el tamano de la ventana.
- **Colisiones**: el jugador y los enemigos chocan contra paredes y puerta cerrada; el jugador
  recoge monedas al pisarlas y recibe dano de los enemigos.
- **Enemigos**: IA con estados `IDLE`, `CHASE` y `ATTACK` basada en la distancia al jugador.
- **Combate**: ataque cuerpo a cuerpo con enfriamiento.
- **HUD**: `Stage` con viewport propio (vida, monedas, volumen e indicaciones).
- **Audio**: musica de fondo y efectos (`Music` y `Sound`), con volumen y silencio.

### Controles

| Tecla | Accion |
| --- | --- |
| W A S D o flechas | Moverse |
| Espacio | Atacar |
| E | Interactuar (abrir la puerta) |
| ESC | Pausa / reanudar |
| Q (en pausa) | Volver al menu |
| M | Silenciar |
| - / + | Bajar / subir el volumen |

Objetivo: juntar todas las monedas sin quedarse sin vida.

### Recursos

Los sprites, el tileset y los sonidos actuales son provisorios (generados para el prototipo).
Se reemplazaran por los definitivos manteniendo los mismos nombres de archivo en `assets/`.

## Compilar y ejecutar

Requisitos:

- JDK 21
- Git

Clonar y entrar al proyecto:

```bash
git clone https://github.com/benipach/sin-codigos.git
cd sin-codigos
```

Compilar el proyecto:

```bash
./gradlew build
```

En Windows:

```bat
gradlew.bat build
```

Ejecutar la version de escritorio:

```bash
./gradlew lwjgl3:run
```

En Windows:

```bat
gradlew.bat lwjgl3:run
```
