package com.sincodigos.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.sincodigos.audio.GestorAudio;
import com.sincodigos.pantallas.PantallaMenu;

// clase principal: crea lo compartido (batch, fuente, audio) y cambia de pantalla
// no dibuja nada, de eso se encarga cada Screen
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
