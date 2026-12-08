package com.sincodigos.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.sincodigos.game.SinCodigosGame;
import com.sincodigos.modelo.Interactuable;
import com.sincodigos.modelo.Jugador;
import com.sincodigos.modelo.Mundo;

// Interfaz fija sobre la pantalla (vida, ítems, volumen, mensajes y menú de pausa).
// Usa un Stage con su propio Viewport, separado de la cámara del mundo, por eso no se
// mueve cuando la cámara sigue al jugador.
public class Hud {
    private static final float ANCHO_BARRA_VIDA = 200f;
    private static final float ALTO_BARRA_VIDA = 14f;
    private static final String TEXTO_AYUDA =
        "WASD: mover | ESPACIO: atacar | E: interactuar | M: silenciar | -/+: volumen | ESC: pausa";
    private static final String TEXTO_PAUSA = "PAUSA\n\nESC - Reanudar\nQ - Volver al menu";

    private final Stage escenario;
    private final Texture texturaPixel;
    private final Image barraVida;
    private final Label etiquetaVida;
    private final Label etiquetaItems;
    private final Label etiquetaVolumen;
    private final Label etiquetaIndicacion;
    private final Label etiquetaPausa;
    private final Image fondoPausa;

    public Hud(SpriteBatch batch, BitmapFont fuente) {

        escenario = new Stage(new FitViewport(SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO), batch);

        // Textura de 1x1 pixel blanco: se estira y se tiñe para dibujar barras y fondos sin usar imágenes.
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        texturaPixel = new Texture(pixmap);
        pixmap.dispose();

        Label.LabelStyle estilo = new Label.LabelStyle(fuente, Color.WHITE);

        Image fondoBarra = crearRectangulo(Color.DARK_GRAY, 10f, 430f, ANCHO_BARRA_VIDA, ALTO_BARRA_VIDA);
        barraVida = crearRectangulo(Color.RED, 10f, 430f, ANCHO_BARRA_VIDA, ALTO_BARRA_VIDA);
        etiquetaVida = crearEtiqueta(estilo, 10f, 465f, 300f, Align.left);
        etiquetaItems = crearEtiqueta(estilo, 10f, 415f, 300f, Align.left);
        etiquetaVolumen = crearEtiqueta(estilo, 330f, 465f, 300f, Align.right);
        etiquetaIndicacion = crearEtiqueta(estilo, 0f, 70f, SinCodigosGame.ANCHO_MUNDO, Align.center);
        Label etiquetaAyuda = crearEtiqueta(estilo, 10f, 20f, 620f, Align.left);
        etiquetaAyuda.setText(TEXTO_AYUDA);

        fondoPausa = crearRectangulo(new Color(0f, 0f, 0f, 0.6f), 0f, 0f,
            SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO);
        etiquetaPausa = crearEtiqueta(estilo, 0f, 280f, SinCodigosGame.ANCHO_MUNDO, Align.center);
        etiquetaPausa.setText(TEXTO_PAUSA);
        mostrarPausa(false);

        // El orden en que se agregan define qué queda arriba de qué.
        escenario.addActor(fondoBarra);
        escenario.addActor(barraVida);
        escenario.addActor(etiquetaVida);
        escenario.addActor(etiquetaItems);
        escenario.addActor(etiquetaVolumen);
        escenario.addActor(etiquetaIndicacion);
        escenario.addActor(etiquetaAyuda);
        escenario.addActor(fondoPausa);
        escenario.addActor(etiquetaPausa);
    }

    private Image crearRectangulo(Color color, float x, float y, float ancho, float alto) {
        Image imagen = new Image(texturaPixel);
        imagen.setColor(color);
        imagen.setBounds(x, y, ancho, alto);
        return imagen;
    }

    private Label crearEtiqueta(Label.LabelStyle estilo, float x, float y, float ancho, int alineacion) {
        Label etiqueta = new Label("", estilo);
        etiqueta.setBounds(x, y, ancho, 20f);
        etiqueta.setAlignment(alineacion);
        return etiqueta;
    }

    // Actualiza los textos y la barra con el estado actual del mundo.
    public void actualizar(Mundo mundo, String textoVolumen) {

        Jugador jugador = mundo.getJugador();
        float proporcionVida = (float) jugador.getVida() / jugador.getVidaMaxima();

        barraVida.setWidth(ANCHO_BARRA_VIDA * proporcionVida);
        etiquetaVida.setText("Vida: " + jugador.getVida() + " / " + jugador.getVidaMaxima());
        etiquetaItems.setText("Monedas: " + jugador.getItemsRecogidos() + " / " + mundo.getItemsTotales());
        etiquetaVolumen.setText(textoVolumen);

        Interactuable cercano = mundo.getInteractuableCercano();
        etiquetaIndicacion.setText(cercano != null ? cercano.getTextoIndicacion() : "");
    }

    public void mostrarPausa(boolean visible) {
        fondoPausa.setVisible(visible);
        etiquetaPausa.setVisible(visible);
    }

    public void dibujar() {
        escenario.getViewport().apply();
        escenario.draw();
    }

    public void redimensionar(int ancho, int alto) {
        escenario.getViewport().update(ancho, alto, true);
    }

    public void dispose() {
        escenario.dispose();
        texturaPixel.dispose();
    }
}
