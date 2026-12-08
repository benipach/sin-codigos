package com.sincodigos.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.sincodigos.audio.GestorAudio;
import com.sincodigos.entrada.EntradaJugador;
import com.sincodigos.game.SinCodigosGame;
import com.sincodigos.hud.Hud;
import com.sincodigos.mapa.Mapa;
import com.sincodigos.modelo.EstadoPartida;
import com.sincodigos.modelo.EventoMundo;
import com.sincodigos.modelo.Mundo;
import com.sincodigos.vista.VistaMundo;

// Pantalla de la partida en curso. Une las piezas: lee la entrada, actualiza el Mundo,
// mueve la cámara detrás del jugador, dibuja el mapa y el mundo, y por último el HUD.
// Tiene dos estados internos: JUGANDO y PAUSADO. Al terminar la partida pasa a PantallaFin.
public class PantallaJuego extends ScreenAdapter {
    private static final String RUTA_MAPA = "mapas/mapa1.tmx";
    // Evita que un tirón de rendimiento haga "saltar" a los personajes a través de las paredes.
    private static final float DELTA_MAXIMO = 0.05f;

    private enum EstadoJuego {
        JUGANDO,
        PAUSADO
    }

    private final SinCodigosGame juego;
    private final GestorAudio audio;
    private final OrthographicCamera camara;
    private final Viewport viewport;
    private final Mapa mapa;
    private final Mundo mundo;
    private final VistaMundo vistaMundo;
    private final Hud hud;
    private final EntradaJugador entrada;

    private EstadoJuego estado = EstadoJuego.JUGANDO;
    private float tiempoAnimacion;
    private boolean cerrada;

    public PantallaJuego(SinCodigosGame juego) {

        this.juego = juego;
        this.audio = juego.getGestorAudio();

        camara = new OrthographicCamera();
        viewport = new FitViewport(SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO, camara);
        mapa = new Mapa(RUTA_MAPA, juego.getBatch());
        mundo = new Mundo(mapa);
        vistaMundo = new VistaMundo();
        hud = new Hud(juego.getBatch(), juego.getFuente());
        entrada = new EntradaJugador();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(entrada);
        audio.reproducirMusica();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
        audio.detenerMusica();
    }

    @Override
    public void render(float delta) {

        procesarControlesGenerales();

        if (!cerrada && estado == EstadoJuego.JUGANDO) {
            actualizar(Math.min(delta, DELTA_MAXIMO));
        }

        // Si se cambió de pantalla, los recursos ya se liberaron y no hay nada más que dibujar.
        if (!cerrada) {
            dibujar();
        }
    }

    // Teclas que funcionan siempre (aunque esté en pausa): pausa, salir al menú y volumen.
    private void procesarControlesGenerales() {

        if (entrada.consumirSilencio()) {
            audio.alternarSilencio();
        }
        if (entrada.consumirSubirVolumen()) {
            audio.subirVolumen();
        }
        if (entrada.consumirBajarVolumen()) {
            audio.bajarVolumen();
        }
        if (entrada.consumirPausa()) {
            alternarPausa();
        }
        if (entrada.consumirTeclaQ()) {
            if (estado == EstadoJuego.PAUSADO) {
                cambiarPantalla(new PantallaMenu(juego));
            } else {
                mundo.soltarArma();
            }
        }
    }

    private void alternarPausa() {

        if (estado == EstadoJuego.JUGANDO) {
            estado = EstadoJuego.PAUSADO;
            audio.pausarMusica();
            hud.mostrarPausa(true);
        } else {
            estado = EstadoJuego.JUGANDO;
            audio.reproducirMusica();
            hud.mostrarPausa(false);
        }
    }

    private void actualizar(float delta) {

        tiempoAnimacion += delta;

        int casilla = entrada.consumirCasilla();
        if (casilla >= 0) {
            mundo.getJugador().elegirCasilla(casilla);
        }

        mundo.actualizar(
            delta,
            entrada.getDireccionX(),
            entrada.getDireccionY(),
            entrada.consumirAtaque(),
            entrada.consumirInteraccion());

        reproducirSonidosDeEventos();
        comprobarFinDePartida();
    }

    // El mundo avisa qué pasó y acá se decide qué sonido corresponde a cada cosa.
    private void reproducirSonidosDeEventos() {

        for (EventoMundo evento : mundo.getEventos()) {
            switch (evento) {
                case ITEM_RECOGIDO:
                    audio.reproducirRecoger();
                    break;
                case PUERTA_ABIERTA:
                    audio.reproducirPuerta();
                    break;
                case ATAQUE:
                    audio.reproducirAtaque();
                    break;
                case DISPARO:
                    audio.reproducirDisparo();
                    break;
                case DANIO_RECIBIDO:
                    audio.reproducirDanio();
                    break;
                case ENEMIGO_DERROTADO:
                default:
                    break;
            }
        }
        mundo.limpiarEventos();
    }

    private void comprobarFinDePartida() {

        EstadoPartida estadoPartida = mundo.getEstadoPartida();
        if (estadoPartida == EstadoPartida.EN_CURSO) {
            return;
        }

        boolean victoria = estadoPartida == EstadoPartida.VICTORIA;
        cambiarPantalla(new PantallaFin(
            juego,
            victoria,
            mundo.getJugador().getItemsRecogidos(),
            mundo.getItemsTotales()));
    }

    // La cámara sigue al jugador, pero sin salirse de los bordes del mapa.
    private void actualizarCamara() {

        float mitadAncho = viewport.getWorldWidth() / 2f;
        float mitadAlto = viewport.getWorldHeight() / 2f;

        camara.position.x = MathUtils.clamp(mundo.getJugador().getCentroX(), mitadAncho,
            mapa.getAnchoEnPixeles() - mitadAncho);
        camara.position.y = MathUtils.clamp(mundo.getJugador().getCentroY(), mitadAlto,
            mapa.getAltoEnPixeles() - mitadAlto);
        camara.update();
    }

    private void dibujar() {

        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // Primero el mundo, con la cámara que sigue al jugador...
        viewport.apply();
        actualizarCamara();
        mapa.dibujar(camara);

        SpriteBatch batch = juego.getBatch();
        batch.setProjectionMatrix(camara.combined);
        batch.begin();
        vistaMundo.dibujar(batch, mundo, tiempoAnimacion);
        batch.end();

        // ...y después el HUD, que tiene su propio viewport y queda fijo en pantalla.
        hud.actualizar(mundo, audio.getTextoVolumen());
        hud.dibujar();
    }

    // Cambia de pantalla y libera los recursos de esta (el Game no llama a dispose por su cuenta).
    private void cambiarPantalla(Screen nuevaPantalla) {
        cerrada = true;
        juego.setScreen(nuevaPantalla);
        dispose();
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto);
        hud.redimensionar(ancho, alto);
    }

    @Override
    public void dispose() {
        mapa.dispose();
        vistaMundo.dispose();
        hud.dispose();
    }
}
