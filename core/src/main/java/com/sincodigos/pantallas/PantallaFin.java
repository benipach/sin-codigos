package com.sincodigos.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.sincodigos.game.SinCodigosGame;

// Pantalla final de la partida. Sirve para las dos situaciones: victoria (juntó todas las
// monedas) o derrota (se quedó sin vida). Permite reintentar (R) o volver al menú (ENTER).
public class PantallaFin extends ScreenAdapter {
    private final SinCodigosGame juego;
    private final Viewport viewport;
    private final boolean victoria;
    private final int itemsRecogidos;
    private final int itemsTotales;

    public PantallaFin(SinCodigosGame juego, boolean victoria, int itemsRecogidos, int itemsTotales) {
        this.juego = juego;
        this.victoria = victoria;
        this.itemsRecogidos = itemsRecogidos;
        this.itemsTotales = itemsTotales;
        this.viewport = new FitViewport(SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO);
    }

    @Override
    public void show() {
        if (victoria) {
            juego.getGestorAudio().reproducirVictoria();
        } else {
            juego.getGestorAudio().reproducirDerrota();
        }
    }

    @Override
    public void render(float delta) {

        procesarEntrada();

        if (victoria) {
            ScreenUtils.clear(0.1f, 0.3f, 0.15f, 1f);
        } else {
            ScreenUtils.clear(0.3f, 0.08f, 0.08f, 1f);
        }
        viewport.apply();

        SpriteBatch batch = juego.getBatch();
        BitmapFont fuente = juego.getFuente();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        fuente.getData().setScale(2.5f);
        dibujarTextoCentrado(batch, victoria ? "VICTORIA" : "DERROTA", 340f);
        fuente.getData().setScale(1.2f);
        dibujarTextoCentrado(batch, "Monedas: " + itemsRecogidos + " / " + itemsTotales, 270f);
        dibujarTextoCentrado(batch, "R - Reintentar", 200f);
        dibujarTextoCentrado(batch, "ENTER - Volver al menu", 170f);
        fuente.getData().setScale(1f);

        batch.end();
    }

    private void procesarEntrada() {

        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            juego.setScreen(new PantallaJuego(juego));
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            juego.setScreen(new PantallaMenu(juego));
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
