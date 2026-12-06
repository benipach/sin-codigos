package com.sincodigos.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.sincodigos.pantallas.PantallaMenu;

// Clase principal del juego: crea los recursos compartidos (batch y fuente) y maneja
// el cambio entre pantallas. No dibuja nada por sí misma, de eso se encarga cada Screen.
public class SinCodigosGame extends Game {
    public static final float ANCHO_MUNDO = 640f;
    public static final float ALTO_MUNDO = 480f;

    private SpriteBatch batch;
    private BitmapFont fuente;

    @Override
    public void create() {

        batch = new SpriteBatch();
        fuente = new BitmapFont();
        setScreen(new PantallaMenu(this));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public BitmapFont getFuente() {
        return fuente;
    }

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        fuente.dispose();
    }
}
