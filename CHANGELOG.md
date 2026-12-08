# Changelog

Todos los cambios importantes de este proyecto se documentaran en este archivo.

El formato se basa en Keep a Changelog.

## [0.2.0] - 2026-12-06

Prototipo jugable (segunda pre-entrega).

### Added

- Pantallas con `Game` y `Screen`: menu principal, partida y pantalla final de victoria o derrota.
- Pausa dentro de la partida, con reanudacion y vuelta al menu.
- Clase `EntradaJugador` (`InputAdapter`) para procesar el teclado: movimiento con WASD o flechas,
  ataque, interaccion, pausa, silencio y volumen.
- Jugador con movimiento en 8 direcciones, ataque cuerpo a cuerpo, vida y breve invulnerabilidad
  despues de recibir dano.
- Animacion de caminata del jugador a partir de un spritesheet (`AnimacionJugador`).
- Mapa de Tiled (`mapa1.tmx`) cargado con `TmxMapLoader` y dibujado con `OrthogonalTiledMapRenderer`.
- Colisiones contra la capa de paredes del mapa.
- Puerta interactiva (tecla E) que bloquea el paso hasta abrirla.
- Monedas para recoger; la partida se gana al juntarlas todas.
- Enemigos con IA de estados `IDLE`, `CHASE` y `ATTACK`; la partida se pierde al quedarse sin vida.
- Camara que sigue al jugador sin salirse del mapa y `FitViewport` para no deformar la imagen.
- HUD con `Stage` y viewport propio: barra de vida, monedas, volumen e indicaciones.
- Musica de fondo y efectos de sonido (`GestorAudio`), con volumen y silencio.
- Recursos provisorios en `assets/` (sprites, tileset, mapa y audio).

### Changed

- `SinCodigosGame` pasa de `ApplicationAdapter` a `Game`, para poder cambiar entre pantallas.
  Se elimina el dibujo del logo de LibGDX.
- README actualizado con las caracteristicas implementadas y los controles.
- Codigo organizado en paquetes por responsabilidad: `game`, `pantallas`, `entrada`, `modelo`,
  `mapa`, `vista`, `hud` y `audio`. La logica (`modelo`) queda separada del dibujo (`vista`).

## [0.1.0]

### Added

- Creacion inicial del proyecto Sin Codigos con gdx-liftoff.
- Configuracion de los modulos `core` y `lwjgl3`.
- Configuracion de LibGDX 1.14.2 para escritorio.
- Documentacion inicial del proyecto en `README.md`.

### Changed

- Reorganizacion del paquete del lanzador para eliminar el segmento `.name`.
