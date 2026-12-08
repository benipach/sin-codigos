package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Un arma tirada en el mapa. El jugador la agarra al pisarla, si le queda lugar.
public class ArmaEnElPiso {
    private Arma arma;
    private final Rectangle limites;
    private boolean recogida;
    private boolean recienSoltada;

    public ArmaEnElPiso(Arma arma, Rectangle limites) {
        this.arma = arma;
        this.limites = limites;
    }

    public Arma getArma() {
        return arma;
    }

    // Se usa al cambiar armas: en el piso queda la que el jugador soltó.
    public void setArma(Arma arma) {
        this.arma = arma;
    }

    public Rectangle getLimites() {
        return limites;
    }

    public boolean estaRecogida() {
        return recogida;
    }

    public boolean esRecienSoltada() {
        return recienSoltada;
    }

    public void setRecienSoltada(boolean recienSoltada) {
        this.recienSoltada = recienSoltada;
    }

    public void recoger() {
        recogida = true;
    }
}
