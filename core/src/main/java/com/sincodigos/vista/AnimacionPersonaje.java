package com.sincodigos.vista;

import java.util.EnumMap;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.sincodigos.modelo.Direccion;

// Animación de un personaje (caminar o atacar), cortada de un spritesheet.
// El spritesheet tiene 4 filas (una por dirección) y cuadros de 32x32. El de caminar tiene
// 3 columnas (paso izquierdo, parado y paso derecho); el de atacar tiene 4.
public class AnimacionPersonaje {
    private static final int TAMANIO_CUADRO = 32;
    private static final float DURACION_CUADRO = 0.125f;
    private static final int CUADRO_QUIETO = 1;

    private final Texture hojaDeSprites;
    private final EnumMap<Direccion, Animation<TextureRegion>> animaciones = new EnumMap<>(Direccion.class);

    public AnimacionPersonaje(String rutaSpritesheet) {

        hojaDeSprites = new Texture(rutaSpritesheet);
        hojaDeSprites.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        // split() corta la hoja en una matriz [fila][columna] de cuadros.
        TextureRegion[][] cuadros = TextureRegion.split(hojaDeSprites, TAMANIO_CUADRO, TAMANIO_CUADRO);

        for (Direccion direccion : Direccion.values()) {
            Animation<TextureRegion> animacion = new Animation<>(DURACION_CUADRO, cuadros[filaDe(direccion)]);
            // Ida y vuelta (0, 1, 2, 1, 0...) para que el paso se vea continuo.
            animacion.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);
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

    // Si camina, devuelve el cuadro que toca según el tiempo; si está quieto, el del medio.
    public TextureRegion getCuadro(Direccion direccion, boolean moviendose, float tiempoAnimacion) {

        Animation<TextureRegion> animacion = animaciones.get(direccion);
        if (!moviendose) {
            return animacion.getKeyFrames()[CUADRO_QUIETO];
        }
        return animacion.getKeyFrame(tiempoAnimacion);
    }

    // Para animaciones que se reproducen una sola vez (el ataque): progreso va de 0 a 1.
    public TextureRegion getCuadroPorProgreso(Direccion direccion, float progreso) {

        TextureRegion[] cuadros = animaciones.get(direccion).getKeyFrames();
        int indice = Math.min((int) (progreso * cuadros.length), cuadros.length - 1);
        return cuadros[indice];
    }

    public void dispose() {
        hojaDeSprites.dispose();
    }
}
