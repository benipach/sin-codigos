package com.sincodigos.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.sincodigos.audio.GestorAudio;
import com.sincodigos.pantallas.PantallaMenu;

// Clase principal del juego: crea los recursos compartidos (batch, fuente y audio) y maneja
// el cambio entre pantallas. No dibuja nada por sí misma, de eso se encarga cada Screen.
public class SinCodigosGame extends Game {
    public static final float ANCHO_MUNDO = 640f;
    public static final float ALTO_MUNDO = 480f;

    private SpriteBatch batch;
    private BitmapFont fuente;
    private GestorAudio gestorAudio;

    @Override
    public void create() {

        batch = new SpriteBatch();
        fuente = new BitmapFont();
        gestorAudio = new GestorAudio();
        setScreen(new PantallaMenu(this));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public BitmapFont getFuente() {
        return fuente;
    }

    public GestorAudio getGestorAudio() {
        return gestorAudio;
    }

    @Override
    public void dispose() {
        super.dispose();
        gestorAudio.dispose();
        batch.dispose();
        fuente.dispose();
    }
}
