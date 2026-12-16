package com.sincodigos.pantallas;

import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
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
import com.sincodigos.modelo.Partida;
import com.sincodigos.vista.VistaMundo;

// pantalla de la partida. junta todo: lee la entrada, actualiza el Mundo,
// mueve la cámara detrás del jugador, dibuja mapa y mundo, y al final el HUD
// tiene tres estados: JUGANDO, PAUSADO y MUERTO (el mundo queda quieto con el cartel)
public class PantallaJuego extends ScreenAdapter {
    private static final String BARRIO = "barrio";
    private static final String REFUGIO = "refugio";
    private static final String RUTA_BARRIO = "mapas/mapa1.tmx";
    // así un tirón de rendimiento no hace "saltar" a los personajes por las paredes
    private static final float DELTA_MAXIMO = 0.05f;
    // cuánto puede bajar la cámara más allá del mapa, para que el hud no tape al jugador
    private static final float MARGEN_HUD = 68f;

    private enum EstadoJuego {
        JUGANDO,
        PAUSADO,
        MUERTO
    }

    private final SinCodigosGame juego;
    private final GestorAudio audio;
    private final OrthographicCamera camara;
    private final Viewport viewport;
    private final Partida partida = new Partida();
    // cada lugar se carga la primera vez y queda guardado, al volver está como lo dejaste
    private final Map<String, Mapa> mapas = new HashMap<>();
    private final Map<String, Mundo> mundos = new HashMap<>();
    private Mapa mapa;
    private Mundo mundo;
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
        irA(BARRIO);
        vistaMundo = new VistaMundo();
        hud = new Hud(juego.getBatch(), juego.getFuente());
        entrada = new EntradaJugador();
    }

    // pasa a otro mapa (barrio o interior) conservando al jugador
    private void irA(String lugar) {

        if (!mundos.containsKey(lugar)) {
            String ruta = BARRIO.equals(lugar) ? RUTA_BARRIO : "mapas/" + lugar + ".tmx";
            Mapa nuevo = new Mapa(ruta, juego.getBatch());
            mapas.put(lugar, nuevo);
            mundos.put(lugar, new Mundo(nuevo, partida));
        }
        mapa = mapas.get(lugar);
        mundo = mundos.get(lugar);
        mundo.entrar();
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

        // si se cambió de pantalla ya se liberó todo, no hay nada más que dibujar
        if (!cerrada) {
            dibujar();
        }
    }

    // teclas que andan siempre, hasta en pausa (pausa, salir al menú y volumen)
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
        // muerto solo se puede revivir o volver al menú
        if (estado == EstadoJuego.MUERTO) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
                revivir();
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                cambiarPantalla(new PantallaMenu(juego));
            }
            return;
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

    // se revive en el refugio, que es la base y no tiene enemigos
    private void revivir() {
        mundo.revivirJugador();
        irA(REFUGIO);
        estado = EstadoJuego.JUGANDO;
        hud.ocultarMuerte();
        audio.reproducirMusica();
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
        hud.pasarTiempo(delta);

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

        String destino = mundo.consumirDestino();
        if (!cerrada && destino != null) {
            irA(destino);
        }
    }

    // el mundo avisa qué pasó y acá se elige el sonido de cada cosa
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
                case MISION_COMPLETADA:
                    audio.reproducirVictoria();
                    hud.mostrarMisionCompletada();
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

        if (mundo.getEstadoPartida() == EstadoPartida.DERROTA) {
            estado = EstadoJuego.MUERTO;
            audio.detenerMusica();
            audio.reproducirDerrota();
            hud.mostrarMuerte();
        }
    }

    // la cámara sigue al jugador pero sin salirse de los bordes del mapa
    private void actualizarCamara() {

        float mitadAncho = viewport.getWorldWidth() / 2f;
        float mitadAlto = viewport.getWorldHeight() / 2f;

        camara.position.x = MathUtils.clamp(mundo.getJugador().getCentroX(), mitadAncho,
            mapa.getAnchoEnPixeles() - mitadAncho);
        camara.position.y = MathUtils.clamp(mundo.getJugador().getCentroY(), mitadAlto - MARGEN_HUD,
            mapa.getAltoEnPixeles() - mitadAlto);
        camara.update();
    }

    private void dibujar() {

        ScreenUtils.clear(0f, 0f, 0f, 1f);

        // primero el mundo, con la cámara que sigue al jugador...
        viewport.apply();
        actualizarCamara();
        mapa.dibujar(camara);

        SpriteBatch batch = juego.getBatch();
        batch.setProjectionMatrix(camara.combined);
        batch.begin();
        vistaMundo.dibujar(batch, mundo, tiempoAnimacion);
        batch.end();

        // ...y después el hud, que tiene su propio viewport y queda fijo
        hud.actualizar(mundo, audio.getTextoVolumen());
        hud.dibujar();
    }

    // cambia de pantalla y libera los recursos de esta (el Game no llama a dispose solo)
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
        for (Mapa cargado : mapas.values()) {
            cargado.dispose();
        }
        vistaMundo.dispose();
        hud.dispose();
    }
}
