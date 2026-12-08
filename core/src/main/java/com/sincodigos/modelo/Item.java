package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Objeto que el jugador recoge al pisarlo. Cuando se recogen todos, se gana la partida.
public class Item {
    private final Rectangle limites;
    private boolean recogido;

    public Item(Rectangle limites) {
        this.limites = limites;
    }

    public Rectangle getLimites() {
        return limites;
    }

    public boolean estaRecogido() {
        return recogido;
    }

    public void recoger() {
        recogido = true;
    }
}
