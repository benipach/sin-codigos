package com.sincodigos.vista;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.sincodigos.modelo.Enemigo;
import com.sincodigos.modelo.Item;
import com.sincodigos.modelo.Jugador;
import com.sincodigos.modelo.Mundo;
import com.sincodigos.modelo.Puerta;

// Dibuja el contenido del Mundo (puertas, ítems, enemigos y jugador) usando las texturas.
// Es la única parte que conoce los sprites: el modelo solo tiene posiciones y reglas.
public class VistaMundo {
    private static final float TAMANIO_SPRITE = 32f;
    private static final float DESFASE_SPRITE = (TAMANIO_SPRITE - Jugador.TAMANIO) / 2f;
    private static final float FRECUENCIA_PARPADEO = 12f;

    private final Texture texturaEnemigo = cargarTextura("sprites/enemigo.png");
    private final Texture texturaItem = cargarTextura("sprites/item.png");
    private final Texture texturaPuertaCerrada = cargarTextura("sprites/puerta_cerrada.png");
    private final Texture texturaPuertaAbierta = cargarTextura("sprites/puerta_abierta.png");
    private final AnimacionJugador animacionJugador = new AnimacionJugador();

    private Texture cargarTextura(String ruta) {
        Texture textura = new Texture(ruta);
        textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return textura;
    }

    // Se llama con el batch ya iniciado (batch.begin()).
    public void dibujar(SpriteBatch batch, Mundo mundo, float tiempoAnimacion) {

        for (Puerta puerta : mundo.getPuertas()) {
            Texture textura = puerta.estaAbierta() ? texturaPuertaAbierta : texturaPuertaCerrada;
            batch.draw(textura, puerta.getLimites().x, puerta.getLimites().y);
        }

        for (Item item : mundo.getItems()) {
            if (!item.estaRecogido()) {
                batch.draw(texturaItem, item.getLimites().x, item.getLimites().y);
            }
        }

        for (Enemigo enemigo : mundo.getEnemigos()) {
            batch.draw(texturaEnemigo, enemigo.getPosicionX() - DESFASE_SPRITE, enemigo.getPosicionY() - DESFASE_SPRITE);
        }

        dibujarJugador(batch, mundo.getJugador(), tiempoAnimacion);
    }

    private void dibujarJugador(SpriteBatch batch, Jugador jugador, float tiempoAnimacion) {

        // Mientras es invulnerable (después de un golpe) parpadea: se dibuja un cuadro sí y otro no.
        boolean parpadeoOculto = jugador.estaInvulnerable()
            && ((int) (tiempoAnimacion * FRECUENCIA_PARPADEO)) % 2 == 0;
        if (parpadeoOculto) {
            return;
        }

        batch.draw(
            animacionJugador.getCuadro(jugador.getDireccion(), jugador.estaMoviendose(), tiempoAnimacion),
            jugador.getPosicionX() - DESFASE_SPRITE,
            jugador.getPosicionY() - DESFASE_SPRITE);
    }

    public void dispose() {
        texturaEnemigo.dispose();
        texturaItem.dispose();
        texturaPuertaCerrada.dispose();
        texturaPuertaAbierta.dispose();
        animacionJugador.dispose();
    }
}
