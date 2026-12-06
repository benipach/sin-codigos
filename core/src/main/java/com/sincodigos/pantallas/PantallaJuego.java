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

// Pantalla de la partida en curso. Por ahora es un placeholder: solo permite
// volver al menú con ESC. Acá se va a ir sumando el mapa, el jugador y el HUD.
public class PantallaJuego extends ScreenAdapter {
    private static final String TEXTO_PROVISORIO = "Partida en curso (placeholder)";
    private static final String TEXTO_VOLVER = "ESC - Volver al menu";

    private final SinCodigosGame juego;
    private final Viewport viewport;

    public PantallaJuego(SinCodigosGame juego) {
        this.juego = juego;
        this.viewport = new FitViewport(SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO);
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            juego.setScreen(new PantallaMenu(juego));
            return;
        }

        ScreenUtils.clear(0.1f, 0.25f, 0.15f, 1f);
        viewport.apply();

        SpriteBatch batch = juego.getBatch();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        juego.getFuente().draw(batch, TEXTO_PROVISORIO, 0f, 260f, SinCodigosGame.ANCHO_MUNDO, Align.center, false);
        juego.getFuente().draw(batch, TEXTO_VOLVER, 0f, 230f, SinCodigosGame.ANCHO_MUNDO, Align.center, false);
        batch.end();
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }
}
