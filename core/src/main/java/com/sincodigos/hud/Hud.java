package com.sincodigos.hud;

import java.util.EnumMap;
import java.util.Locale;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.sincodigos.game.SinCodigosGame;
import com.sincodigos.modelo.Arma;
import com.sincodigos.modelo.Banda;
import com.sincodigos.modelo.Interactuable;
import com.sincodigos.modelo.Jugador;
import com.sincodigos.modelo.Mundo;
import com.sincodigos.modelo.NivelReputacion;
import com.sincodigos.modelo.Reputacion;

// Interfaz fija sobre la pantalla (vida, ítems, volumen, mensajes y menú de pausa).
// Usa un Stage con su propio Viewport, separado de la cámara del mundo, por eso no se
// mueve cuando la cámara sigue al jugador.
public class Hud {
    private static final float ANCHO_BARRA_VIDA = 200f;
    private static final float ALTO_BARRA_VIDA = 14f;
    private static final String TEXTO_AYUDA =
        "WASD | ESPACIO: atacar | 1-3: armas | Q: soltar | E: usar | M: mute | -/+ | ESC: pausa";
    private static final float TAMANIO_CASILLA = 40f;
    private static final float SEPARACION_CASILLAS = 6f;
    private static final float CASILLAS_Y = 44f;
    // Medidas de barra_reputacion.png: 148x14, con un borde de 2 px.
    private static final float ANCHO_BARRA_REPUTACION = 148f;
    private static final float BORDE_BARRA = 2f;
    private static final float REPUTACION_X = 482f;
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
    private final Label etiquetaArma;
    private final Image marcoElegido;
    private final Image barraRojos;
    private final Image barraAmarillos;
    private final Label etiquetaRojos;
    private final Label etiquetaAmarillos;
    private final Texture texturaBarra = cargarTextura("sprites/barra_reputacion.png");
    private final Texture texturaRelleno = cargarTextura("sprites/barra_relleno.png");
    private final Texture texturaIconoRojos = cargarTextura("sprites/icono_rojos.png");
    private final Texture texturaIconoAmarillos = cargarTextura("sprites/icono_amarillos.png");
    private final Image[] iconosCasillas = new Image[Jugador.CANTIDAD_CASILLAS];
    private final EnumMap<Arma, TextureRegionDrawable> iconosArmas = new EnumMap<>(Arma.class);

    public Hud(SpriteBatch batch, BitmapFont fuente) {

        escenario = new Stage(new FitViewport(SinCodigosGame.ANCHO_MUNDO, SinCodigosGame.ALTO_MUNDO), batch);

        // Textura de 1x1 pixel blanco: se estira y se tiñe para dibujar barras y fondos sin usar imágenes.
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        texturaPixel = new Texture(pixmap);
        pixmap.dispose();

        Label.LabelStyle estilo = new Label.LabelStyle(fuente, Color.WHITE);

        Image fondoBarra = crearRectangulo(Color.DARK_GRAY, 10f, 434f, ANCHO_BARRA_VIDA, ALTO_BARRA_VIDA);
        barraVida = crearRectangulo(Color.RED, 10f, 434f, ANCHO_BARRA_VIDA, ALTO_BARRA_VIDA);
        etiquetaVida = crearEtiqueta(estilo, 10f, 454f, 300f, Align.left);
        etiquetaItems = crearEtiqueta(estilo, 10f, 408f, 300f, Align.left);
        etiquetaVolumen = crearEtiqueta(estilo, 330f, 454f, 300f, Align.right);
        etiquetaIndicacion = crearEtiqueta(estilo, 0f, 96f, SinCodigosGame.ANCHO_MUNDO, Align.center);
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

        // Marco amarillo que va detrás de la casilla elegida.
        marcoElegido = crearRectangulo(Color.YELLOW, 0f, CASILLAS_Y - 3f,
            TAMANIO_CASILLA + 6f, TAMANIO_CASILLA + 6f);
        escenario.addActor(marcoElegido);
        crearHotbar(estilo);
        etiquetaArma = crearEtiqueta(estilo, 10f, 388f, 300f, Align.left);
        escenario.addActor(etiquetaArma);

        // Reputación con cada banda, arriba a la derecha.
        etiquetaRojos = crearEtiqueta(estilo, REPUTACION_X, 428f, ANCHO_BARRA_REPUTACION, Align.right);
        etiquetaAmarillos = crearEtiqueta(estilo, REPUTACION_X, 390f, ANCHO_BARRA_REPUTACION, Align.right);
        escenario.addActor(etiquetaRojos);
        escenario.addActor(etiquetaAmarillos);
        barraRojos = crearBarraReputacion(texturaIconoRojos, 414f);
        barraAmarillos = crearBarraReputacion(texturaIconoAmarillos, 376f);

        escenario.addActor(fondoPausa);
        escenario.addActor(etiquetaPausa);
    }

    private Texture cargarTextura(String ruta) {
        Texture textura = new Texture(ruta);
        textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return textura;
    }

    // Arma una barra: ícono, fondo con los tres tercios y relleno. Devuelve el relleno.
    private Image crearBarraReputacion(Texture icono, float y) {

        Image imagenIcono = new Image(icono);
        imagenIcono.setPosition(REPUTACION_X - icono.getWidth() - 4f, y);
        escenario.addActor(imagenIcono);

        Image fondo = new Image(texturaBarra);
        fondo.setPosition(REPUTACION_X, y);
        escenario.addActor(fondo);

        Image relleno = new Image(texturaRelleno);
        relleno.setPosition(REPUTACION_X + BORDE_BARRA, y + BORDE_BARRA);
        escenario.addActor(relleno);
        return relleno;
    }

    // El largo del relleno sale del número y el color sale del nivel.
    private void mostrarReputacion(Image relleno, Label etiqueta, String banda, Reputacion reputacion) {

        float anchoInterior = ANCHO_BARRA_REPUTACION - 2f * BORDE_BARRA;
        relleno.setWidth(anchoInterior * reputacion.getValor() / Reputacion.MAXIMA);
        relleno.setColor(colorDe(reputacion.getNivel()));
        etiqueta.setText(banda + ": " + reputacion.getNivel().getNombre());
    }

    private Color colorDe(NivelReputacion nivel) {
        switch (nivel) {
            case AMENAZA:
                return Color.SCARLET;
            case AMIGABLE:
                return Color.LIME;
            default:
                return Color.GOLD;
        }
    }

    // Tres casillas centradas abajo, cada una con su número y el lugar para el ícono del arma.
    private void crearHotbar(Label.LabelStyle estilo) {

        for (Arma arma : Arma.values()) {
            if (arma != Arma.PUNIO) {
                Texture textura = new Texture("sprites/arma_" + arma.name().toLowerCase(Locale.ROOT) + ".png");
                textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                iconosArmas.put(arma, new TextureRegionDrawable(new TextureRegion(textura)));
            }
        }

        for (int i = 0; i < Jugador.CANTIDAD_CASILLAS; i++) {
            float x = getCasillaX(i);
            escenario.addActor(crearRectangulo(new Color(0.1f, 0.1f, 0.1f, 0.8f), x, CASILLAS_Y,
                TAMANIO_CASILLA, TAMANIO_CASILLA));

            iconosCasillas[i] = new Image();
            iconosCasillas[i].setBounds(x + 4f, CASILLAS_Y + 4f, 32f, 32f);
            escenario.addActor(iconosCasillas[i]);

            Label numero = crearEtiqueta(estilo, x + 3f, CASILLAS_Y + 22f, 12f, Align.left);
            numero.setText(String.valueOf(i + 1));
            escenario.addActor(numero);
        }
    }

    private float getCasillaX(int casilla) {
        float anchoTotal = Jugador.CANTIDAD_CASILLAS * TAMANIO_CASILLA
            + (Jugador.CANTIDAD_CASILLAS - 1) * SEPARACION_CASILLAS;
        float inicio = (SinCodigosGame.ANCHO_MUNDO - anchoTotal) / 2f;
        return inicio + casilla * (TAMANIO_CASILLA + SEPARACION_CASILLAS);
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
        etiquetaArma.setText("Arma: " + jugador.getArma().getNombre());
        mostrarReputacion(barraRojos, etiquetaRojos, "Rojos", mundo.getReputacion(Banda.QUISPE));
        mostrarReputacion(barraAmarillos, etiquetaAmarillos, "Amarillos", mundo.getReputacion(Banda.TERCERA));

        for (int i = 0; i < Jugador.CANTIDAD_CASILLAS; i++) {
            Arma arma = jugador.getArmaDeCasilla(i);
            iconosCasillas[i].setDrawable(arma == null ? null : iconosArmas.get(arma));
        }
        marcoElegido.setVisible(jugador.getCasillaElegida() >= 0);
        if (jugador.getCasillaElegida() >= 0) {
            marcoElegido.setX(getCasillaX(jugador.getCasillaElegida()) - 3f);
        }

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
        // El batch es compartido con el mundo y queda con el color del último rectángulo
        // dibujado (la barra roja). Se vuelve a blanco para no teñir el mapa.
        escenario.getBatch().setColor(Color.WHITE);
    }

    public void redimensionar(int ancho, int alto) {
        escenario.getViewport().update(ancho, alto, true);
    }

    public void dispose() {
        escenario.dispose();
        texturaPixel.dispose();
        texturaBarra.dispose();
        texturaRelleno.dispose();
        texturaIconoRojos.dispose();
        texturaIconoAmarillos.dispose();
        for (TextureRegionDrawable icono : iconosArmas.values()) {
            icono.getRegion().getTexture().dispose();
        }
    }
}
