package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// arma tirada en el mapa, se agarra al pisarla si hay lugar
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

    // para cuando cambiás de arma, en el piso queda la que soltaste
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
