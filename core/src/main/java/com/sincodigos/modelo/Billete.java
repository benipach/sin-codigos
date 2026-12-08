package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Plata que deja un enemigo al morir. Se junta al pisarla.
public class Billete {
    private final Rectangle limites;
    private final int plata;
    private boolean recogido;

    public Billete(Rectangle limites, int plata) {
        this.limites = limites;
        this.plata = plata;
    }

    public Rectangle getLimites() {
        return limites;
    }

    public int getPlata() {
        return plata;
    }

    public boolean estaRecogido() {
        return recogido;
    }

    public void recoger() {
        recogido = true;
    }
}
