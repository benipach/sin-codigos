package com.sincodigos.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.sincodigos.game.SinCodigosGame;

// Pantalla del menú principal: muestra el título y espera que el jugador elija
// entre empezar a jugar (ENTER) o cerrar el juego (ESC).
public class PantallaMenu extends ScreenAdapter {
    private static final String TITULO = "SIN CODIGOS";
    private static final String OPCION_JUGAR = "ENTER - Jugar";
    private static final String OPCION_SALIR = "ESC - Salir";

    private final SinCodigosGame juego;
    private final Viewport viewport;

    public PantallaMenu(SinCodigosGame juego) {
        this.juego = juego;
        this.viewport = new FitViewport(SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO);
    }

    @Override
    public void render(float delta) {

        procesarEntrada();

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);
        viewport.apply();

        SpriteBatch batch = juego.getBatch();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        dibujarTextoCentrado(batch, TITULO, 320f);
        dibujarTextoCentrado(batch, OPCION_JUGAR, 200f);
        dibujarTextoCentrado(batch, OPCION_SALIR, 170f);
        batch.end();
    }

    private void procesarEntrada() {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            juego.setScreen(new PantallaJuego(juego));
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    private void dibujarTextoCentrado(SpriteBatch batch, String texto, float posicionY) {
        juego.getFuente().draw(batch, texto, 0f, posicionY, SinCodigosGame.ANCHO_MUNDO, Align.center, false);
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }
}
