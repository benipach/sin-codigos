package com.sincodigos.vista;

import java.util.EnumMap;
import java.util.Locale;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.sincodigos.modelo.Arma;
import com.sincodigos.modelo.ArmaEnElPiso;
import com.sincodigos.modelo.Bala;
import com.sincodigos.modelo.Banda;
import com.sincodigos.modelo.Enemigo;
import com.sincodigos.modelo.Entidad;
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
    private static final float ANCHO_BARRA = 24f;
    private static final float ALTO_BARRA = 4f;
    private static final float DISTANCIA_MANO = 12f;
    private static final float ARCO_TAJO = 120f;

    private final Texture texturaPixel = crearPixel();

    private final Texture texturaItem = cargarTextura("sprites/item.png");
    private final Texture texturaPuertaCerrada = cargarTextura("sprites/puerta_cerrada.png");
    private final Texture texturaPuertaAbierta = cargarTextura("sprites/puerta_abierta.png");
    private final AnimacionPersonaje animacionJugador = new AnimacionPersonaje("sprites/jugador.png");
    private final AnimacionPersonaje animacionAtaque = new AnimacionPersonaje("sprites/jugador_ataque.png");
    private final Texture texturaBala = cargarTextura("sprites/bala.png");
    private final AnimacionPersonaje animacionEnemigo = new AnimacionPersonaje("sprites/enemigo.png");
    private final AnimacionPersonaje animacionTercera = new AnimacionPersonaje("sprites/enemigo_tercera.png");

    private final EnumMap<Arma, Texture> texturasArmas = new EnumMap<>(Arma.class);
    private final EnumMap<Arma, TextureRegion> armasEnMano = new EnumMap<>(Arma.class);

    public VistaMundo() {
        // El puño no tiene imagen. Cada arma tiene dos: arma_... (piso e inventario) y
        // mano_... (vista desde arriba y apuntando a la derecha).
        for (Arma arma : Arma.values()) {
            if (arma != Arma.PUNIO) {
                String nombre = arma.name().toLowerCase(Locale.ROOT);
                texturasArmas.put(arma, cargarTextura("sprites/arma_" + nombre + ".png"));
                armasEnMano.put(arma, new TextureRegion(cargarTextura("sprites/mano_" + nombre + ".png")));
            }
        }
    }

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

        for (ArmaEnElPiso armaEnElPiso : mundo.getArmas()) {
            if (!armaEnElPiso.estaRecogida()) {
                batch.draw(texturasArmas.get(armaEnElPiso.getArma()),
                    armaEnElPiso.getLimites().x, armaEnElPiso.getLimites().y);
            }
        }

        for (Enemigo enemigo : mundo.getEnemigos()) {
            AnimacionPersonaje animacion = enemigo.getBanda() == Banda.TERCERA ? animacionTercera : animacionEnemigo;
            batch.draw(
                animacion.getCuadro(enemigo.getDireccion(), enemigo.estaMoviendose(), tiempoAnimacion),
                enemigo.getPosicionX() - DESFASE_SPRITE,
                enemigo.getPosicionY() - DESFASE_SPRITE);
            dibujarBarraVida(batch, enemigo);
        }

        dibujarJugador(batch, mundo.getJugador(), tiempoAnimacion);

        for (Bala bala : mundo.getBalas()) {
            // La imagen es un poco más grande que la bala, así que se centra sobre ella.
            batch.draw(texturaBala,
                bala.getLimites().x - (texturaBala.getWidth() - Bala.TAMANIO) / 2f,
                bala.getLimites().y - (texturaBala.getHeight() - Bala.TAMANIO) / 2f);
        }
    }

    // Barra sobre la cabeza: fondo oscuro y, encima, la parte roja según la vida que le queda.
    // El jugador no la tiene porque su vida ya se ve en el HUD.
    private void dibujarBarraVida(SpriteBatch batch, Entidad personaje) {

        float x = personaje.getCentroX() - ANCHO_BARRA / 2f;
        float y = personaje.getPosicionY() - DESFASE_SPRITE + TAMANIO_SPRITE + 2f;
        float proporcion = (float) personaje.getVida() / personaje.getVidaMaxima();

        batch.setColor(Color.BLACK);
        batch.draw(texturaPixel, x - 1f, y - 1f, ANCHO_BARRA + 2f, ALTO_BARRA + 2f);
        batch.setColor(Color.RED);
        batch.draw(texturaPixel, x, y, ANCHO_BARRA * proporcion, ALTO_BARRA);
        // El color queda puesto en el batch: hay que volver a blanco para no teñir lo que sigue.
        batch.setColor(Color.WHITE);
    }

    // Textura de 1x1 pixel blanco, que se estira y se tiñe para dibujar las barras.
    private Texture crearPixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture textura = new Texture(pixmap);
        pixmap.dispose();
        return textura;
    }

    private void dibujarJugador(SpriteBatch batch, Jugador jugador, float tiempoAnimacion) {

        // Mientras es invulnerable (después de un golpe) parpadea: se dibuja un cuadro sí y otro no.
        boolean parpadeoOculto = jugador.estaInvulnerable()
            && ((int) (tiempoAnimacion * FRECUENCIA_PARPADEO)) % 2 == 0;
        if (parpadeoOculto) {
            return;
        }

        // El cuerpo hace la animación de golpe con el puño, el cuchillo y el machete.
        Arma arma = jugador.getArma();
        TextureRegion cuerpo = jugador.estaAtacando() && !arma.esDeFuego()
            ? animacionAtaque.getCuadroPorProgreso(jugador.getDireccion(), jugador.getProgresoAtaque())
            : animacionJugador.getCuadro(jugador.getDireccion(), jugador.estaMoviendose(), tiempoAnimacion);

        batch.draw(cuerpo, jugador.getPosicionX() - DESFASE_SPRITE, jugador.getPosicionY() - DESFASE_SPRITE);

        if (arma != Arma.PUNIO) {
            dibujarArmaEnMano(batch, jugador);
        }
    }

    // El arma es una capa aparte: se dibuja encima, un poco adelante y girada hacia donde mira.
    private void dibujarArmaEnMano(SpriteBatch batch, Jugador jugador) {

        float angulo = 0f;
        float adelanteX = 0f;
        float adelanteY = 0f;
        switch (jugador.getDireccion()) {
            case DERECHA:
                angulo = 0f;
                adelanteX = DISTANCIA_MANO;
                break;
            case ARRIBA:
                angulo = 90f;
                adelanteY = DISTANCIA_MANO;
                break;
            case IZQUIERDA:
                angulo = 180f;
                adelanteX = -DISTANCIA_MANO;
                break;
            case ABAJO:
                angulo = 270f;
                adelanteY = -DISTANCIA_MANO;
                break;
        }

        // Tajo: el cuchillo y el machete barren un arco mientras dura el ataque.
        if (jugador.estaAtacando() && !jugador.getArma().esDeFuego()) {
            angulo += ARCO_TAJO / 2f - ARCO_TAJO * jugador.getProgresoAtaque();
        }

        float mitad = TAMANIO_SPRITE / 2f;
        // Los parámetros de draw: región, x, y, centro de giro, tamaño, escala y ángulo.
        batch.draw(armasEnMano.get(jugador.getArma()),
            jugador.getCentroX() + adelanteX - mitad, jugador.getCentroY() + adelanteY - mitad,
            mitad, mitad, TAMANIO_SPRITE, TAMANIO_SPRITE, 1f, 1f, angulo);
    }

    public void dispose() {
        texturaItem.dispose();
        texturaPuertaCerrada.dispose();
        texturaPuertaAbierta.dispose();
        animacionJugador.dispose();
        animacionEnemigo.dispose();
        animacionTercera.dispose();
        animacionAtaque.dispose();
        texturaBala.dispose();
        for (TextureRegion region : armasEnMano.values()) {
            region.getTexture().dispose();
        }
        texturaPixel.dispose();
        for (Texture textura : texturasArmas.values()) {
            textura.dispose();
        }
    }
}
