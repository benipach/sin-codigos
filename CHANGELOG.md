# Changelog

Todos los cambios importantes de este proyecto se documentaran en este archivo.

El formato se basa en Keep a Changelog.

## [0.2.1] - 2026-12-07

### Added

- Barrio de 144 x 96 tiles con las tres zonas y capa de colisiones.
- Mapas de los interiores (refugio, escondite, taller y final), todavia sin usar en el juego.
- Animacion de caminata y direccion para los enemigos.
- Creditos de los recursos en `assets/CREDITOS.txt`.
- Barra de vida sobre los enemigos.
- Menu con botones (jugar, controles y salir); los controles ya no se muestran durante la partida.
- Plata en montos de pesos argentinos, sorteada dentro de un rango segun la banda (mision: $160.000).
- Al cumplir la mision aparece el cartel de mision completada y se sigue jugando.
- Carteles en pixel art para mision completada y muerte; el de muerte reemplaza a la pantalla final.
- Al morir se puede revivir en el refugio (R), perdiendo la plata, las armas y la mision en curso.
- Nuestra banda (verde) con los otros dos protagonistas, paseo sin rumbo para todos los personajes
  y cada banda apareciendo solo en su zona.
- Refugio jugable (se entra y se sale con E), modo libre al empezar y mision recibida en la cama.
- Algunos enemigos aparecen armados. Al morir dejan un billete y su arma; ya no hay monedas ni armas sueltas en el barrio.
- Tercera banda (amarilla), neutral hasta que se la ataca, y barras de reputacion con las dos bandas
  (amenaza, neutral y amigable).
- Armas (cuchillo, machete y armas de fuego (calibre 22, 9 mm y revolver)) con hotbar de 3 casillas (teclas 1 a 3),
  balas, cambio de arma con E y soltarla con Q.
- Arma visible en la mano (capa aparte girada segun la direccion), tajo con cuchillo y machete,
  animacion de golpe, sprite de bala y sonido de disparo.

### Changed

- Sprites, sonidos y musica provisorios reemplazados por los del juego.
- `AnimacionJugador` pasa a llamarse `AnimacionPersonaje` y sirve para jugador y enemigos.

### Fixed

- El mapa y los personajes se veian tenidos de rojo por el color que dejaba el HUD en el batch.
- Textos del HUD cortados en el borde superior.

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
