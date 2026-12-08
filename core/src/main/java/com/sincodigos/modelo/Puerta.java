package com.sincodigos.modelo;

import com.badlogic.gdx.math.Rectangle;

// Puerta que bloquea el paso hasta que el jugador la abre con E. Es lo que hace que el mapa
// influya en las reglas: sin abrirla no se puede llegar a los ítems del otro lado.
public class Puerta implements Interactuable {
    private static final float MARGEN_INTERACCION = 24f;

    private final Rectangle limites;
    private boolean abierta;

    public Puerta(Rectangle limites) {
        this.limites = limites;
    }

    // Una puerta cerrada es sólida; abierta, se puede atravesar.
    public boolean bloqueaElPaso() {
        return !abierta;
    }

    @Override
    public Rectangle getAreaInteraccion() {
        return new Rectangle(
            limites.x - MARGEN_INTERACCION,
            limites.y - MARGEN_INTERACCION,
            limites.width + MARGEN_INTERACCION * 2f,
            limites.height + MARGEN_INTERACCION * 2f);
    }

    @Override
    public void interactuar() {
        abierta = true;
    }

    @Override
    public boolean estaDisponible() {
        return !abierta;
    }

    @Override
    public String getTextoIndicacion() {
        return "E - Abrir puerta";
    }

    public Rectangle getLimites() {
        return limites;
    }

    public boolean estaAbierta() {
        return abierta;
    }
}
