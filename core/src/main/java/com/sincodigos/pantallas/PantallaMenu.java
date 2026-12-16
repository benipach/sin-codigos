package com.sincodigos.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.sincodigos.game.SinCodigosGame;

// menú principal con tres botones (jugar, controles y salir). se elige con las flechas o W/S
// y se acepta con ENTER. "Controles" muestra un panel con las teclas
public class PantallaMenu extends ScreenAdapter {
    private static final String[] OPCIONES = {"JUGAR", "CONTROLES", "SALIR"};
    private static final int OPCION_JUGAR = 0;
    private static final int OPCION_CONTROLES = 1;
    private static final int OPCION_SALIR = 2;
    // los botones miden 80x24 y se dibujan al triple
    private static final float ANCHO_BOTON = 240f;
    private static final float ALTO_BOTON = 72f;
    private static final float PRIMER_BOTON_Y = 240f;
    private static final float SEPARACION = 84f;
    private static final String[][] CONTROLES = {
        {"WASD o flechas", "Moverse"},
        {"ESPACIO", "Atacar"},
        {"1, 2, 3", "Elegir arma"},
        {"Q", "Soltar el arma"},
        {"E", "Usar y recibir la misión"},
        {"ESC", "Pausa"},
        {"Q en pausa", "Volver al menú"},
        {"M", "Silenciar"},
        {"-  /  +", "Volumen"}
    };

    private final SinCodigosGame juego;
    private final Viewport viewport;
    private final Texture titulo = cargarTextura("sprites/titulo.png");
    private final Texture boton = cargarTextura("ui/boton.png");
    private final Texture botonElegido = cargarTextura("ui/boton_seleccionado.png");
    // NinePatch agranda el botón sin deformar los bordes, así sirve también de panel
    private final NinePatch panel = new NinePatch(boton, 6, 6, 6, 6);

    private int elegida = OPCION_JUGAR;
    private boolean viendoControles;

    public PantallaMenu(SinCodigosGame juego) {
        this.juego = juego;
        this.viewport = new FitViewport(SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO);
        panel.scale(2f, 2f);
    }

    private static Texture cargarTextura(String ruta) {
        Texture textura = new Texture(ruta);
        textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return textura;
    }

    @Override
    public void render(float delta) {

        // si se pasó a la partida ya se liberaron las imágenes, no se dibuja más
        if (procesarEntrada()) {
            return;
        }

        ScreenUtils.clear(0.09f, 0.09f, 0.13f, 1f);
        viewport.apply();

        SpriteBatch batch = juego.getBatch();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        batch.draw(titulo, (SinCodigosGame.ANCHO_MUNDO - titulo.getWidth()) / 2f, 360f);
        if (viendoControles) {
            dibujarControles(batch);
        } else {
            dibujarBotones(batch);
        }

        batch.end();
    }

    private void dibujarBotones(SpriteBatch batch) {

        BitmapFont fuente = juego.getFuente();
        fuente.getData().setScale(1.5f);
        float x = (SinCodigosGame.ANCHO_MUNDO - ANCHO_BOTON) / 2f;
        for (int i = 0; i < OPCIONES.length; i++) {
            float y = PRIMER_BOTON_Y - i * SEPARACION;
            batch.draw(i == elegida ? botonElegido : boton, x, y, ANCHO_BOTON, ALTO_BOTON);
            dibujarTextoCentrado(batch, OPCIONES[i], y + 45f);
        }
        fuente.getData().setScale(1f);
        dibujarTextoCentrado(batch, "Flechas o W/S para elegir  -  ENTER para aceptar", 34f);
    }

    private void dibujarControles(SpriteBatch batch) {

        panel.draw(batch, 100f, 55f, 440f, 285f);
        float y = 315f;
        for (String[] control : CONTROLES) {
            juego.getFuente().draw(batch, control[0], 140f, y);
            juego.getFuente().draw(batch, control[1], 330f, y);
            y -= 28f;
        }
        dibujarTextoCentrado(batch, "ENTER o ESC para volver", 34f);
    }

    // true si se cambió de pantalla
    private boolean procesarEntrada() {

        boolean enter = Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        boolean escape = Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE);

        if (viendoControles) {
            if (enter || escape) {
                viendoControles = false;
            }
            return false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            elegida = Math.max(0, elegida - 1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            elegida = Math.min(OPCIONES.length - 1, elegida + 1);
        }

        if (escape) {
            Gdx.app.exit();
        } else if (enter) {
            if (elegida == OPCION_JUGAR) {
                juego.setScreen(new PantallaJuego(juego));
                return true;
            } else if (elegida == OPCION_CONTROLES) {
                viendoControles = true;
            } else if (elegida == OPCION_SALIR) {
                Gdx.app.exit();
            }
        }
        return false;
    }

    private void dibujarTextoCentrado(SpriteBatch batch, String texto, float posicionY) {
        juego.getFuente().draw(batch, texto, 0f, posicionY, SinCodigosGame.ANCHO_MUNDO, Align.center, false);
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    // el menú se crea de nuevo cada vez, por eso al salir se liberan sus imágenes
    @Override
    public void hide() {
        titulo.dispose();
        boton.dispose();
        botonElegido.dispose();
    }
}
