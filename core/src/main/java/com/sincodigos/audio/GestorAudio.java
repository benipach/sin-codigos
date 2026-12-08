package com.sincodigos.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

// Maneja toda la música y los efectos de sonido, con volumen general y silencio.
// Los archivos de audio están en assets/audio/. Hay un solo gestor para todo el juego
// (lo crea SinCodigosGame) para que la configuración de volumen se conserve entre pantallas.
public class GestorAudio {
    private static final float VOLUMEN_INICIAL = 0.5f;
    private static final float PASO_VOLUMEN = 0.1f;
    private static final float FACTOR_MUSICA = 0.6f;

    private final Music musicaFondo;
    private final Sound sonidoRecoger;
    private final Sound sonidoPuerta;
    private final Sound sonidoAtaque;
    private final Sound sonidoDisparo;
    private final Sound sonidoDanio;
    private final Sound sonidoVictoria;
    private final Sound sonidoDerrota;

    private float volumen = VOLUMEN_INICIAL;
    private boolean silenciado;

    public GestorAudio() {

        musicaFondo = Gdx.audio.newMusic(Gdx.files.internal("audio/musica_fondo.ogg"));
        musicaFondo.setLooping(true);

        sonidoRecoger = Gdx.audio.newSound(Gdx.files.internal("audio/recoger.wav"));
        sonidoPuerta = Gdx.audio.newSound(Gdx.files.internal("audio/puerta.wav"));
        sonidoAtaque = Gdx.audio.newSound(Gdx.files.internal("audio/ataque.wav"));
        sonidoDisparo = Gdx.audio.newSound(Gdx.files.internal("audio/disparo.wav"));
        sonidoDanio = Gdx.audio.newSound(Gdx.files.internal("audio/danio.wav"));
        sonidoVictoria = Gdx.audio.newSound(Gdx.files.internal("audio/victoria.wav"));
        sonidoDerrota = Gdx.audio.newSound(Gdx.files.internal("audio/derrota.wav"));

        aplicarVolumenMusica();
    }

    public void reproducirMusica() {
        aplicarVolumenMusica();
        if (!musicaFondo.isPlaying()) {
            musicaFondo.play();
        }
    }

    public void pausarMusica() {
        musicaFondo.pause();
    }

    public void detenerMusica() {
        musicaFondo.stop();
    }

    public void reproducirRecoger() {
        reproducirEfecto(sonidoRecoger);
    }

    public void reproducirPuerta() {
        reproducirEfecto(sonidoPuerta);
    }

    public void reproducirAtaque() {
        reproducirEfecto(sonidoAtaque);
    }

    public void reproducirDisparo() {
        reproducirEfecto(sonidoDisparo);
    }

    public void reproducirDanio() {
        reproducirEfecto(sonidoDanio);
    }

    public void reproducirVictoria() {
        reproducirEfecto(sonidoVictoria);
    }

    public void reproducirDerrota() {
        reproducirEfecto(sonidoDerrota);
    }

    private void reproducirEfecto(Sound efecto) {
        if (!silenciado) {
            efecto.play(volumen);
        }
    }

    public void alternarSilencio() {
        silenciado = !silenciado;
        aplicarVolumenMusica();
    }

    public void subirVolumen() {
        volumen = Math.min(1f, volumen + PASO_VOLUMEN);
        aplicarVolumenMusica();
    }

    public void bajarVolumen() {
        volumen = Math.max(0f, volumen - PASO_VOLUMEN);
        aplicarVolumenMusica();
    }

    private void aplicarVolumenMusica() {
        musicaFondo.setVolume(silenciado ? 0f : volumen * FACTOR_MUSICA);
    }

    // Texto para mostrar en el HUD, por ejemplo "Volumen: 50%" o "Volumen: SILENCIO".
    public String getTextoVolumen() {
        if (silenciado) {
            return "Volumen: SILENCIO";
        }
        return "Volumen: " + Math.round(volumen * 100f) + "%";
    }

    public void dispose() {
        musicaFondo.dispose();
        sonidoRecoger.dispose();
        sonidoPuerta.dispose();
        sonidoAtaque.dispose();
        sonidoDisparo.dispose();
        sonidoDanio.dispose();
        sonidoVictoria.dispose();
        sonidoDerrota.dispose();
    }
}
