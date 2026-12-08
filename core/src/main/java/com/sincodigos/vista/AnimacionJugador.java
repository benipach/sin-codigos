package com.sincodigos.vista;

import java.util.EnumMap;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.sincodigos.modelo.Direccion;

// Animaciones de caminar del jugador, cortadas de un spritesheet (assets/sprites/jugador.png).
// El spritesheet tiene 4 filas (una por dirección) y 4 columnas (los cuadros de la caminata),
// con cuadros de 32x32. Si se cambia el spritesheet por uno definitivo, se ajustan las constantes.
public class AnimacionJugador {
    private static final String RUTA_SPRITESHEET = "sprites/jugador.png";
    private static final int TAMANIO_CUADRO = 32;
    private static final float DURACION_CUADRO = 0.12f;

    private final Texture hojaDeSprites;
    private final EnumMap<Direccion, Animation<TextureRegion>> animaciones = new EnumMap<>(Direccion.class);

    public AnimacionJugador() {

        hojaDeSprites = new Texture(RUTA_SPRITESHEET);
        hojaDeSprites.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        // split() corta la hoja en una matriz [fila][columna] de cuadros.
        TextureRegion[][] cuadros = TextureRegion.split(hojaDeSprites, TAMANIO_CUADRO, TAMANIO_CUADRO);

        for (Direccion direccion : Direccion.values()) {
            Animation<TextureRegion> animacion = new Animation<>(DURACION_CUADRO, cuadros[filaDe(direccion)]);
            animacion.setPlayMode(Animation.PlayMode.LOOP);
            animaciones.put(direccion, animacion);
        }
    }

    // Qué fila del spritesheet corresponde a cada dirección.
    private int filaDe(Direccion direccion) {

        switch (direccion) {
            case IZQUIERDA:
                return 1;
            case DERECHA:
                return 2;
            case ARRIBA:
                return 3;
            case ABAJO:
            default:
                return 0;
        }
    }

    // Si camina, devuelve el cuadro que toca según el tiempo; si está quieto, el primer cuadro.
    public TextureRegion getCuadro(Direccion direccion, boolean moviendose, float tiempoAnimacion) {

        Animation<TextureRegion> animacion = animaciones.get(direccion);
        if (!moviendose) {
            return animacion.getKeyFrames()[0];
        }
        return animacion.getKeyFrame(tiempoAnimacion);
    }

    public void dispose() {
        hojaDeSprites.dispose();
    }
}
