package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Una bala disparada por el jugador. Avanza en línea recta hasta chocar con una pared o con un
// enemigo. El borde del mapa cuenta como pared, así que siempre termina en algún lado.
public class Bala {
    public static final float TAMANIO = 6f;
    private static final float VELOCIDAD = 450f;

    private final Rectangle limites;
    private final float direccionX;
    private final float direccionY;
    private final int danio;

    public Bala(float centroX, float centroY, Direccion direccion, Arma arma) {

        limites = new Rectangle(centroX - TAMANIO / 2f, centroY - TAMANIO / 2f, TAMANIO, TAMANIO);
        direccionX = direccion == Direccion.DERECHA ? 1f : direccion == Direccion.IZQUIERDA ? -1f : 0f;
        direccionY = direccion == Direccion.ARRIBA ? 1f : direccion == Direccion.ABAJO ? -1f : 0f;
        danio = arma.getDanio();
    }

    public void actualizar(float delta) {
        float paso = VELOCIDAD * delta;
        limites.x += direccionX * paso;
        limites.y += direccionY * paso;
    }

    public Rectangle getLimites() {
        return limites;
    }

    public int getDanio() {
        return danio;
    }
}
