package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// El lugar del refugio (la cama) donde se recibe la misión.
public class PuntoDeMision implements Interactuable {
    private final Rectangle area;
    private final Mision mision;

    public PuntoDeMision(Rectangle area, Mision mision) {
        this.area = area;
        this.mision = mision;
    }

    @Override
    public Rectangle getAreaInteraccion() {
        return area;
    }

    @Override
    public void interactuar() {
        mision.activar();
    }

    @Override
    public boolean estaDisponible() {
        return !mision.estaActiva() && !mision.estaCompletada();
    }

    @Override
    public String getTextoIndicacion() {
        return "E - Recibir mision";
    }
}
